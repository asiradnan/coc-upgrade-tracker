package com.asiradnan.cocupgradetracker.data.repository

import android.content.Context
import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.ParseResult
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.VillageData
import com.asiradnan.cocupgradetracker.notifications.UpgradeNotificationScheduler
import com.asiradnan.cocupgradetracker.widget.TrackerWidgetProvider

enum class ThemeMode(val storageValue: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Daylight"),
    DARK("dark", "Night Village");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val autoDetectClipboard: Boolean = true,
    val trackedDepartments: TrackedDepartments = TrackedDepartments()
)

data class StoredVillagesSnapshot(
    val villages: List<VillageData>,
    val selectedIndex: Int,
    val preferences: AppPreferences = AppPreferences()
)

/**
 * Persistence contract for villages and lightweight app preferences (SharedPreferences-backed;
 * no database required). Abstracted so [com.asiradnan.cocupgradetracker.ui.TrackerViewModel]
 * can be thoroughly unit-tested with an in-memory fake.
 */
interface VillageStore {
    fun loadVillages(syncExternal: Boolean = true): StoredVillagesSnapshot
    fun saveVillages(list: List<VillageData>, selectedIndex: Int)
    fun saveSelectedIndex(selectedIndex: Int)
    fun saveThemeMode(themeMode: ThemeMode)
    fun saveAutoDetectClipboard(enabled: Boolean)
    fun saveTrackedDepartments(tracked: TrackedDepartments)
}

class VillageRepository(context: Context) : VillageStore {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadVillages(syncExternal: Boolean): StoredVillagesSnapshot {
        val count = prefs.getInt(KEY_VILLAGE_COUNT, 0)
        val loaded = mutableListOf<VillageData>()
        val nowSec = System.currentTimeMillis() / 1000L

        for (i in 0 until count) {
            val name = prefs.getString("v_${i}_name", null)
            val json = prefs.getString("v_${i}_json", null)
            val pasteSec = prefs.getLong("v_${i}_paste", nowSec)
            if (json.isNullOrBlank()) {
                if (!name.isNullOrBlank()) {
                    loaded.add(VillageData.createEmpty(name))
                }
            } else {
                val res = CocVillageParser.parse(json, pasteSec, name)
                if (res is ParseResult.Success) {
                    loaded.add(res.village)
                }
            }
        }

        val selectedIdx = prefs.getInt(KEY_SELECTED_INDEX, 0)
            .coerceIn(0, (loaded.size - 1).coerceAtLeast(0))

        val preferences = AppPreferences(
            themeMode = ThemeMode.fromStorage(prefs.getString(KEY_THEME_MODE, null)),
            autoDetectClipboard = prefs.getBoolean(KEY_AUTO_DETECT_CLIPBOARD, true),
            trackedDepartments = readTrackedDepartments()
        )

        if (syncExternal) {
            UpgradeNotificationScheduler.syncVillages(
                appContext,
                loaded,
                preferences.trackedDepartments
            )
            TrackerWidgetProvider.updateAllWidgets(appContext)
        }

        return StoredVillagesSnapshot(
            villages = loaded,
            selectedIndex = selectedIdx,
            preferences = preferences
        )
    }

    override fun saveVillages(list: List<VillageData>, selectedIndex: Int) {
        val previousCount = prefs.getInt(KEY_VILLAGE_COUNT, 0)
        val editor = prefs.edit()
        editor.putInt(KEY_VILLAGE_COUNT, list.size)
        editor.putInt(KEY_SELECTED_INDEX, selectedIndex)
        list.forEachIndexed { idx, v ->
            editor.putString("v_${idx}_name", v.username)
            editor.putString("v_${idx}_json", v.rawJson)
            editor.putLong("v_${idx}_paste", v.pastedAtEpochSeconds)
        }
        // Remove only stale trailing village keys instead of clearing user preferences
        for (staleIdx in list.size until previousCount) {
            editor.remove("v_${staleIdx}_name")
            editor.remove("v_${staleIdx}_json")
            editor.remove("v_${staleIdx}_paste")
        }
        editor.apply()

        UpgradeNotificationScheduler.syncVillages(appContext, list, readTrackedDepartments())
        TrackerWidgetProvider.updateAllWidgets(appContext)
    }

    /**
     * Lightweight selection update used on village switch/swipe: persists selected index
     * and refreshes widgets without needlessly cancelling/re-scheduling every AlarmManager alarm.
     */
    override fun saveSelectedIndex(selectedIndex: Int) {
        prefs.edit().putInt(KEY_SELECTED_INDEX, selectedIndex).apply()
        TrackerWidgetProvider.updateAllWidgets(appContext)
    }

    override fun saveThemeMode(themeMode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, themeMode.storageValue).apply()
    }

    override fun saveAutoDetectClipboard(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_DETECT_CLIPBOARD, enabled).apply()
    }

    override fun saveTrackedDepartments(tracked: TrackedDepartments) {
        prefs.edit()
            .putBoolean(KEY_TRACK_HOME_BUILDERS, tracked.homeBuilders)
            .putBoolean(KEY_TRACK_HOME_LAB, tracked.homeLab)
            .putBoolean(KEY_TRACK_PET_HOUSE, tracked.petHouse)
            .putBoolean(KEY_TRACK_BB_BUILDERS, tracked.builderBaseBuilders)
            .putBoolean(KEY_TRACK_STAR_LAB, tracked.starLab)
            .apply()
        val snapshot = loadVillages(syncExternal = false)
        UpgradeNotificationScheduler.syncVillages(appContext, snapshot.villages, tracked)
        TrackerWidgetProvider.updateAllWidgets(appContext)
    }

    private fun readTrackedDepartments(): TrackedDepartments = TrackedDepartments(
        homeBuilders = prefs.getBoolean(KEY_TRACK_HOME_BUILDERS, true),
        homeLab = prefs.getBoolean(KEY_TRACK_HOME_LAB, true),
        petHouse = prefs.getBoolean(KEY_TRACK_PET_HOUSE, true),
        builderBaseBuilders = prefs.getBoolean(KEY_TRACK_BB_BUILDERS, true),
        starLab = prefs.getBoolean(KEY_TRACK_STAR_LAB, true)
    )

    companion object {
        private const val PREFS_NAME = "coc_upgrade_tracker_prefs_v2"
        private const val KEY_VILLAGE_COUNT = "village_count"
        private const val KEY_SELECTED_INDEX = "selected_village_index"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_AUTO_DETECT_CLIPBOARD = "auto_detect_clipboard"
        private const val KEY_TRACK_HOME_BUILDERS = "track_home_builders"
        private const val KEY_TRACK_HOME_LAB = "track_home_lab"
        private const val KEY_TRACK_PET_HOUSE = "track_pet_house"
        private const val KEY_TRACK_BB_BUILDERS = "track_bb_builders"
        private const val KEY_TRACK_STAR_LAB = "track_star_lab"
    }
}
