package com.asiradnan.cocupgradetracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.SystemClock
import android.text.format.DateFormat
import android.view.View
import android.widget.RemoteViews
import com.asiradnan.cocupgradetracker.MainActivity
import com.asiradnan.cocupgradetracker.R
import com.asiradnan.cocupgradetracker.data.TimeFormatters
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.VillageData
import com.asiradnan.cocupgradetracker.data.repository.VillageRepository
import com.asiradnan.cocupgradetracker.notifications.UpgradeNotificationScheduler
import com.asiradnan.cocupgradetracker.ui.components.getTownHallDrawableRes

class TrackerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateWidgets(context, appWidgetManager, appWidgetIds)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_VILLAGE) {
            val repo = VillageRepository(context.applicationContext)
            val snapshot = repo.loadVillages(syncExternal = false)
            if (snapshot.villages.size > 1) {
                val nextIndex = (snapshot.selectedIndex + 1) % snapshot.villages.size
                repo.saveSelectedIndex(nextIndex)
            } else {
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_NEXT_VILLAGE = "com.asiradnan.cocupgradetracker.ACTION_WIDGET_NEXT_VILLAGE"

        private const val LIVE_CHRONOMETER_LIMIT_SECONDS = 86_400L // 24 hours

        private val COLOR_GREEN_BRIGHT = Color.parseColor("#84E038")
        private val COLOR_RED_ALERT = Color.parseColor("#FF6B5E")
        private val COLOR_GOLD_BRIGHT = Color.parseColor("#FFC933")
        private val COLOR_LABEL_WARM = Color.parseColor("#E0D3C3")

        fun updateAllWidgets(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val component = ComponentName(appContext, TrackerWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids != null && ids.isNotEmpty()) {
                updateWidgets(appContext, manager, ids)
            }
        }

        private fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val appContext = context.applicationContext
            val snapshot = VillageRepository(appContext).loadVillages(syncExternal = false)
            val villages = snapshot.villages
            val selectedIndex = snapshot.selectedIndex.coerceIn(
                0,
                (villages.size - 1).coerceAtLeast(0)
            )
            val village = villages.getOrNull(selectedIndex)
            val tracked = snapshot.preferences.trackedDepartments
            val nowEpochSeconds = System.currentTimeMillis() / 1000L

            for (widgetId in appWidgetIds) {
                val views = buildRemoteViews(
                    context = appContext,
                    widgetId = widgetId,
                    village = village,
                    totalVillages = villages.size,
                    nowEpochSeconds = nowEpochSeconds,
                    tracked = tracked
                )
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun showStaticStatusValue(views: RemoteViews, text: String, color: Int) {
            views.setChronometer(
                R.id.widget_status_chronometer,
                SystemClock.elapsedRealtime(),
                null,
                false
            )
            views.setViewVisibility(R.id.widget_status_chronometer, View.GONE)
            views.setViewVisibility(R.id.widget_status_value, View.VISIBLE)
            views.setTextViewText(R.id.widget_status_value, text)
            views.setTextColor(R.id.widget_status_value, color)
        }

        private fun showLiveChronometer(
            views: RemoteViews,
            baseElapsedRealtimeMillis: Long,
            countDown: Boolean,
            color: Int
        ) {
            views.setViewVisibility(R.id.widget_status_value, View.GONE)
            views.setViewVisibility(R.id.widget_status_chronometer, View.VISIBLE)
            views.setChronometerCountDown(R.id.widget_status_chronometer, countDown)
            views.setChronometer(
                R.id.widget_status_chronometer,
                baseElapsedRealtimeMillis,
                null,
                true
            )
            views.setTextColor(R.id.widget_status_chronometer, color)
        }

        private fun buildRemoteViews(
            context: Context,
            widgetId: Int,
            village: VillageData?,
            totalVillages: Int,
            nowEpochSeconds: Long,
            tracked: TrackedDepartments = TrackedDepartments()
        ): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_village_next_free)

            if (village == null) {
                views.setImageViewResource(R.id.widget_th_image, R.drawable.th_1)
                views.setTextViewText(R.id.widget_village_name, "No village yet")
                views.setTextViewText(R.id.widget_village_subtitle, "Tap to add your village")
                views.setTextViewText(R.id.widget_status_label, "Status")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                showStaticStatusValue(views, "Add", COLOR_GOLD_BRIGHT)
                views.setViewVisibility(R.id.widget_next_village_btn, View.GONE)

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val openPending = PendingIntent.getActivity(
                    context,
                    widgetId,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_root, openPending)
                return views
            }

            val baseEpoch = village.effectiveBaseEpochSeconds
            val freeDurationSeconds = village.getFreeDurationSeconds(nowEpochSeconds, tracked)
            val freeSlotCount = village.getFreeSlotCount(nowEpochSeconds, tracked)
            val activeBoosts = village.activeBoostCount(nowEpochSeconds)
            val earliest = village.earliestActiveUpgrade(nowEpochSeconds, tracked)
            val isUninitialized = village.pastedAtEpochSeconds == 0L && village.rawJson.isBlank()
            val is24Hour = DateFormat.is24HourFormat(context)
            val elapsedNowMs = SystemClock.elapsedRealtime()

            val boostSuffix = when {
                activeBoosts == 1 -> " • 1 boost"
                activeBoosts > 1 -> " • $activeBoosts boosts"
                else -> ""
            }

            views.setImageViewResource(
                R.id.widget_th_image,
                getTownHallDrawableRes(village.townHallLevel)
            )
            views.setTextViewText(R.id.widget_village_name, village.username)

            if (isUninitialized) {
                views.setTextViewText(R.id.widget_village_subtitle, "Tap to paste JSON")
                views.setTextViewText(R.id.widget_status_label, "Setup")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                showStaticStatusValue(views, "Paste", COLOR_GOLD_BRIGHT)
            } else if (freeDurationSeconds != null) {
                val freeSlots = village.getFreeSlotDescriptions(nowEpochSeconds, tracked)
                val firstSlot = freeSlots.firstOrNull()
                val slotDetail = when {
                    freeSlotCount > 1 && !firstSlot.isNullOrBlank() -> "$freeSlotCount free ($firstSlot)"
                    freeSlotCount > 1 -> "$freeSlotCount free"
                    !firstSlot.isNullOrBlank() -> firstSlot
                    else -> null
                }
                val subtitle = buildString {
                    append("TH ${village.townHallLevel}")
                    if (!slotDetail.isNullOrBlank()) append(" • $slotDetail")
                    append(boostSuffix)
                }
                views.setTextViewText(R.id.widget_village_subtitle, subtitle)

                views.setTextViewText(R.id.widget_status_label, "Idle")
                views.setTextColor(R.id.widget_status_label, COLOR_RED_ALERT)

                if (freeDurationSeconds < LIVE_CHRONOMETER_LIMIT_SECONDS) {
                    val idleBaseMs = elapsedNowMs - (freeDurationSeconds * 1000L)
                    showLiveChronometer(
                        views = views,
                        baseElapsedRealtimeMillis = idleBaseMs,
                        countDown = false,
                        color = COLOR_RED_ALERT
                    )
                } else {
                    showStaticStatusValue(
                        views = views,
                        text = TimeFormatters.formatCompactDuration(freeDurationSeconds),
                        color = COLOR_RED_ALERT
                    )
                }
            } else if (earliest != null) {
                val finishEpoch = earliest.finishEpochSeconds(baseEpoch)
                val formattedClock = TimeFormatters.formatShortClockTime(
                    finishEpochSeconds = finishEpoch,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
                views.setTextViewText(
                    R.id.widget_village_subtitle,
                    "TH ${village.townHallLevel} • ${earliest.name}$boostSuffix"
                )
                views.setTextViewText(R.id.widget_status_label, "Earliest free")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                // Always render static exact finish time for active upgrades so aggressive OEM
                // battery savers (e.g. FlymeOS) can never cause a countdown Chronometer to go negative.
                showStaticStatusValue(views, formattedClock, COLOR_GREEN_BRIGHT)
            } else if (!tracked.hasAnyEnabled) {
                views.setTextViewText(
                    R.id.widget_village_subtitle,
                    "TH ${village.townHallLevel}$boostSuffix"
                )
                views.setTextViewText(R.id.widget_status_label, "Tracking")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                showStaticStatusValue(views, "Paused", COLOR_LABEL_WARM)
            } else if (!village.hasAnyTrackedIdleSlot(tracked)) {
                views.setTextViewText(
                    R.id.widget_village_subtitle,
                    "TH ${village.townHallLevel}$boostSuffix"
                )
                views.setTextViewText(R.id.widget_status_label, "Tracked")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                showStaticStatusValue(views, "None", COLOR_LABEL_WARM)
            } else {
                views.setTextViewText(
                    R.id.widget_village_subtitle,
                    "TH ${village.townHallLevel}$boostSuffix"
                )
                views.setTextViewText(R.id.widget_status_label, "Status")
                views.setTextColor(R.id.widget_status_label, COLOR_LABEL_WARM)
                showStaticStatusValue(views, "Maxed", COLOR_GOLD_BRIGHT)
            }

            val openVillageIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(UpgradeNotificationScheduler.EXTRA_VILLAGE_TAG, village.tag)
            }
            val openPending = PendingIntent.getActivity(
                context,
                widgetId,
                openVillageIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            if (totalVillages > 1) {
                views.setViewVisibility(R.id.widget_next_village_btn, View.VISIBLE)
                val nextIntent = Intent(context, TrackerWidgetProvider::class.java).apply {
                    action = ACTION_NEXT_VILLAGE
                }
                val nextPending = PendingIntent.getBroadcast(
                    context,
                    widgetId + 10_000,
                    nextIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.widget_next_village_btn, nextPending)
            } else {
                views.setViewVisibility(R.id.widget_next_village_btn, View.GONE)
            }

            return views
        }
    }
}
