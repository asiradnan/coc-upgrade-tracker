package com.asiradnan.cocupgradetracker.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.asiradnan.cocupgradetracker.data.HelperStatus
import com.asiradnan.cocupgradetracker.data.TimeFormatters
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.UpgradeItem
import com.asiradnan.cocupgradetracker.data.VillageData
import com.asiradnan.cocupgradetracker.ui.components.ClashBevelButton
import com.asiradnan.cocupgradetracker.ui.components.ClashButtonStyle
import com.asiradnan.cocupgradetracker.ui.components.ClashCapsuleFillStyle
import com.asiradnan.cocupgradetracker.ui.components.ClashCrestBadge
import com.asiradnan.cocupgradetracker.ui.components.ClashEtchedDivider
import com.asiradnan.cocupgradetracker.ui.components.ClashOutlinedText
import com.asiradnan.cocupgradetracker.ui.components.ClashPanelCard
import com.asiradnan.cocupgradetracker.ui.components.ClashUpgradeCapsuleBar
import com.asiradnan.cocupgradetracker.ui.theme.ClashGold
import com.asiradnan.cocupgradetracker.ui.theme.ClashGoldBright
import com.asiradnan.cocupgradetracker.ui.theme.ClashGreenBright
import com.asiradnan.cocupgradetracker.ui.theme.ClashRed
import com.asiradnan.cocupgradetracker.ui.theme.ClashTheme
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderBoosts
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderBuilderBase
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderHelperHut
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderPetHouse
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderTownHall
import kotlin.math.max

@Composable
fun VillageDetailScreen(
    village: VillageData,
    nowEpochSeconds: Long,
    is24Hour: Boolean,
    trackedDepartments: TrackedDepartments = TrackedDepartments(),
    onPasteClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 8.dp,
                    bottom = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LastUpdatedAndPasteRow(
                pastedAtEpochSeconds = village.pastedAtEpochSeconds,
                nowEpochSeconds = nowEpochSeconds,
                is24Hour = is24Hour,
                onPasteClick = onPasteClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            val baseEpoch = village.effectiveBaseEpochSeconds

            EarliestFreeOrAlreadyFreeBox(
                village = village,
                baseEpochSeconds = baseEpoch,
                nowEpochSeconds = nowEpochSeconds,
                is24Hour = is24Hour,
                trackedDepartments = trackedDepartments
            )

            val activeBoosts = getActiveBoostList(
                village = village,
                baseEpochSeconds = baseEpoch,
                nowEpochSeconds = nowEpochSeconds
            )

            if (activeBoosts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                ClashEtchedDivider()
                Spacer(modifier = Modifier.height(14.dp))

                ActiveBoostsSectionCard(
                    activeBoosts = activeBoosts,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            ClashEtchedDivider()
            Spacer(modifier = Modifier.height(14.dp))

            BaseSectionCard(
                title = "Town Hall",
                headerColor = PanelHeaderTownHall,
                levelBadge = if (village.pastedAtEpochSeconds > 0L) "TH ${village.townHallLevel}" else null,
                totalBuilders = village.totalHomeBuilders,
                builderUpgrades = village.builderUpgrades,
                labUpgrades = village.labUpgrades,
                baseEpochSeconds = baseEpoch,
                pastedAtEpochSeconds = village.pastedAtEpochSeconds,
                nowEpochSeconds = nowEpochSeconds,
                is24Hour = is24Hour,
                showLab = village.townHallLevel >= 3,
                isLabMaxed = village.isLabMaxed
            )

            if (village.petUpgrades.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                ClashEtchedDivider()
                Spacer(modifier = Modifier.height(14.dp))

                PetHouseSectionCard(
                    petUpgrades = village.petUpgrades,
                    baseEpochSeconds = baseEpoch,
                    pastedAtEpochSeconds = village.pastedAtEpochSeconds,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
            }

            if (village.helpers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                ClashEtchedDivider()
                Spacer(modifier = Modifier.height(14.dp))

                HelpersSectionCard(
                    helpers = village.helpers,
                    baseEpochSeconds = baseEpoch,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            ClashEtchedDivider()

            if (village.townHallLevel >= 6) {
                Spacer(modifier = Modifier.height(14.dp))

                BaseSectionCard(
                    title = "Builder Base",
                    headerColor = PanelHeaderBuilderBase,
                    levelBadge = if (village.pastedAtEpochSeconds > 0L && village.builderHallLevel != null) {
                        "BH ${village.builderHallLevel}"
                    } else {
                        null
                    },
                    totalBuilders = village.totalBuilderBaseBuilders,
                    builderUpgrades = village.builderBaseUpgrades,
                    labUpgrades = village.starLabUpgrades,
                    baseEpochSeconds = baseEpoch,
                    pastedAtEpochSeconds = village.pastedAtEpochSeconds,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour,
                    isLabMaxed = village.isStarLabMaxed
                )
                Spacer(modifier = Modifier.height(14.dp))
                ClashEtchedDivider()
            }

            Spacer(modifier = Modifier.height(18.dp))

            ClashBevelButton(
                text = "Delete Village",
                leadingIcon = Icons.Default.Delete,
                onClick = onDeleteClick,
                style = ClashButtonStyle.RED
            )
        }
    }
}

@Composable
private fun LastUpdatedAndPasteRow(
    pastedAtEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean,
    onPasteClick: () -> Unit
) {
    val clashColors = ClashTheme.colors
    val isUpdated = pastedAtEpochSeconds > 0L
    val elapsed = if (isUpdated) max(0L, nowEpochSeconds - pastedAtEpochSeconds) else 0L

    val statusDotColor = when {
        !isUpdated -> Color(0xFF9E9E9E)
        elapsed < 3600L * 4 -> ClashGreenBright
        elapsed < 86400L -> Color(0xFFE59412)
        else -> Color(0xFF88847C)
    }

    val primaryText = if (isUpdated) {
        "Updated ${TimeFormatters.formatRelativeAgo(elapsed)}"
    } else {
        "Not updated yet"
    }

    val secondaryText = if (isUpdated) {
        TimeFormatters.formatPastedClockTime(
            pastedAtEpochSeconds = pastedAtEpochSeconds,
            nowEpochSeconds = nowEpochSeconds,
            is24Hour = is24Hour
        )
    } else {
        "Paste village JSON to start"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(statusDotColor)
            )

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = primaryText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    color = clashColors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = secondaryText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp
                    ),
                    color = clashColors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        ClashBevelButton(
            text = "Paste Update",
            onClick = onPasteClick,
            style = ClashButtonStyle.GREEN,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun EarliestFreeOrAlreadyFreeBox(
    village: VillageData,
    baseEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean,
    trackedDepartments: TrackedDepartments = TrackedDepartments()
) {
    val clashColors = ClashTheme.colors
    val freeDurationSeconds = village.getFreeDurationSeconds(nowEpochSeconds, trackedDepartments)
    val earliest = village.earliestActiveUpgrade(nowEpochSeconds, trackedDepartments)

    ClashPanelCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (freeDurationSeconds != null) {
                val isFresh = freeDurationSeconds < 60L
                val (freeLabel, timeLabel) = if (isFresh) {
                    "Free" to "Now"
                } else {
                    "Idle For" to TimeFormatters.formatCompactDuration(freeDurationSeconds)
                }
                ClashOutlinedText(
                    text = freeLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = ClashRed,
                    outlineWidth = 1.0.dp,
                    shadowOffset = 0.5.dp,
                    shadowAlpha = 0.22f,
                    shadowBlurRadius = 0.5.dp
                )
                ClashOutlinedText(
                    text = timeLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = ClashRed,
                    outlineWidth = 1.1.dp,
                    shadowOffset = 0.5.dp,
                    shadowAlpha = 0.22f,
                    shadowBlurRadius = 0.5.dp
                )
            } else if (earliest != null) {
                val finishEpoch = earliest.finishEpochSeconds(baseEpochSeconds)
                val timeParts = TimeFormatters.formatFinishTimeParts(
                    finishEpochSeconds = finishEpoch,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
                if (clashColors.isDark) {
                    ClashOutlinedText(
                        text = "Earliest Free",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        outlineWidth = 1.0.dp,
                        shadowOffset = 0.5.dp,
                        shadowAlpha = 0.22f,
                        shadowBlurRadius = 0.5.dp
                    )
                } else {
                    Text(
                        text = "Earliest Free",
                        style = MaterialTheme.typography.titleMedium,
                        color = clashColors.primaryText
                    )
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (timeParts.dateLabel != null) {
                        ClashOutlinedText(
                            text = timeParts.dateLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ClashGreenBright,
                            outlineWidth = 0.9.dp,
                            shadowOffset = 0.4.dp,
                            shadowAlpha = 0.22f,
                            shadowBlurRadius = 0.4.dp,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    ClashOutlinedText(
                        text = timeParts.timeText,
                        style = MaterialTheme.typography.titleLarge,
                        color = ClashGreenBright,
                        outlineWidth = 1.1.dp,
                        shadowOffset = 0.5.dp,
                        shadowAlpha = 0.22f,
                        shadowBlurRadius = 0.5.dp
                    )
                }
            } else if (!trackedDepartments.hasAnyEnabled) {
                Text(
                    text = "Tracking",
                    style = MaterialTheme.typography.titleMedium,
                    color = clashColors.secondaryText
                )
                Text(
                    text = "Paused",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = clashColors.secondaryText
                )
            } else if (!village.hasAnyTrackedIdleSlot(trackedDepartments)) {
                Text(
                    text = "Tracked",
                    style = MaterialTheme.typography.titleMedium,
                    color = clashColors.secondaryText
                )
                Text(
                    text = "No Active",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = clashColors.secondaryText
                )
            } else {
                if (clashColors.isDark) {
                    ClashOutlinedText(
                        text = "All Slots",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        outlineWidth = 1.0.dp
                    )
                } else {
                    Text(
                        text = "All Slots",
                        style = MaterialTheme.typography.titleMedium,
                        color = clashColors.primaryText
                    )
                }
                ClashOutlinedText(
                    text = "Maxed",
                    style = MaterialTheme.typography.titleLarge,
                    color = ClashGoldBright,
                    outlineWidth = 1.1.dp
                )
            }
        }
    }
}

private data class DisplayActiveBoost(
    val id: String,
    val title: String,
    val remainingSeconds: Long,
    val totalDurationSeconds: Long,
    val fillStyle: ClashCapsuleFillStyle
)

private fun getActiveBoostList(
    village: VillageData,
    baseEpochSeconds: Long,
    nowEpochSeconds: Long
): List<DisplayActiveBoost> {
    val boosts = village.boosts
    if (!boosts.hasAnyActiveBoost) return emptyList()

    val elapsed = if (baseEpochSeconds > 0L) max(0L, nowEpochSeconds - baseEpochSeconds) else 0L
    val result = mutableListOf<DisplayActiveBoost>()

    val builderPotionRem = max(0L, boosts.builderPotionSeconds - elapsed)
    if (builderPotionRem > 0L) {
        result.add(
            DisplayActiveBoost(
                id = "boost_builder_potion",
                title = "Builder Potion (10x)",
                remainingSeconds = builderPotionRem,
                totalDurationSeconds = boosts.builderPotionSeconds,
                fillStyle = ClashCapsuleFillStyle.GOLD
            )
        )
    }

    val labPotionRem = max(0L, boosts.labPotionSeconds - elapsed)
    if (labPotionRem > 0L) {
        result.add(
            DisplayActiveBoost(
                id = "boost_lab_potion",
                title = "Research Potion (24x)",
                remainingSeconds = labPotionRem,
                totalDurationSeconds = boosts.labPotionSeconds,
                fillStyle = ClashCapsuleFillStyle.ELIXIR
            )
        )
    }

    val builderSnackRem = max(0L, boosts.builderSnackSeconds - elapsed)
    if (builderSnackRem > 0L) {
        result.add(
            DisplayActiveBoost(
                id = "boost_builder_bite",
                title = "Builder Bite (2x)",
                remainingSeconds = builderSnackRem,
                totalDurationSeconds = boosts.builderSnackSeconds,
                fillStyle = ClashCapsuleFillStyle.GOLD
            )
        )
    }

    val labSnackRem = max(0L, boosts.labSnackSeconds - elapsed)
    if (labSnackRem > 0L) {
        result.add(
            DisplayActiveBoost(
                id = "boost_study_soup",
                title = "Study Soup (4x)",
                remainingSeconds = labSnackRem,
                totalDurationSeconds = boosts.labSnackSeconds,
                fillStyle = ClashCapsuleFillStyle.ELIXIR
            )
        )
    }

    val clockTowerRem = max(0L, boosts.clockTowerBoostSeconds - elapsed)
    if (clockTowerRem > 0L) {
        result.add(
            DisplayActiveBoost(
                id = "boost_clock_tower",
                title = "Clock Tower Boost (10x)",
                remainingSeconds = clockTowerRem,
                totalDurationSeconds = boosts.clockTowerBoostSeconds,
                fillStyle = ClashCapsuleFillStyle.BLUE
            )
        )
    }

    return result
}

@Composable
private fun ActiveBoostsSectionCard(
    activeBoosts: List<DisplayActiveBoost>,
    nowEpochSeconds: Long,
    is24Hour: Boolean
) {
    val clashColors = ClashTheme.colors
    ClashPanelCard(
        headerTitle = "Active Boosts",
        headerColor = PanelHeaderBoosts,
        containerColor = clashColors.panelBody,
        borderColor = clashColors.panelBorder,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        headerTrailingContent = {
            ClashCrestBadge(
                text = "${activeBoosts.size} Active",
                containerColor = ClashGold,
                contentColor = Color.White,
                borderColor = Color(0xFF4A2B00),
                shadowText = true
            )
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            activeBoosts.forEach { boost ->
                val progress = if (boost.totalDurationSeconds > 0L) {
                    (boost.remainingSeconds.toFloat() / boost.totalDurationSeconds.toFloat()).coerceIn(0.04f, 1f)
                } else {
                    1f
                }
                val endsAtEpoch = nowEpochSeconds + boost.remainingSeconds
                val timeParts = TimeFormatters.formatFinishTimeParts(
                    finishEpochSeconds = endsAtEpoch,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour
                )
                ClashUpgradeCapsuleBar(
                    titleText = boost.title,
                    rightPrefixText = timeParts.dateLabel,
                    rightText = timeParts.timeText,
                    progress = progress,
                    isActive = true,
                    showStopwatch = true,
                    fillStyle = boost.fillStyle
                )
            }
        }
    }
}

@Composable
private fun BaseSectionCard(
    title: String,
    headerColor: Color,
    levelBadge: String?,
    totalBuilders: Int,
    builderUpgrades: List<UpgradeItem>,
    labUpgrades: List<UpgradeItem>,
    baseEpochSeconds: Long,
    pastedAtEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean,
    showLab: Boolean = true,
    isLabMaxed: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme
    val clashColors = ClashTheme.colors
    val regularBuilders = builderUpgrades.filter { !it.isGoblinHelper }
    val goblinBuilders = builderUpgrades.filter { it.isGoblinHelper }
    val builderSlotCount = max(totalBuilders, regularBuilders.size)

    val regularLab = labUpgrades.firstOrNull { !it.isGoblinHelper }
    val goblinLabs = labUpgrades.filter { it.isGoblinHelper }

    val sectionMaxDuration = (builderUpgrades + labUpgrades)
        .filter { it.remainingSeconds(baseEpochSeconds, nowEpochSeconds) > 0L }
        .maxOfOrNull { it.durationSecondsAtExport } ?: 0L

    ClashPanelCard(
        headerTitle = title,
        headerColor = headerColor,
        containerColor = clashColors.panelBody,
        borderColor = clashColors.panelBorder,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        headerTrailingContent = {
            if (levelBadge != null) {
                ClashCrestBadge(
                    text = levelBadge,
                    containerColor = colorScheme.primary,
                    contentColor = Color.White,
                    borderColor = Color(0xFF4A2B00),
                    shadowText = true
                )
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (slotIdx in 0 until builderSlotCount) {
                val builderNumber = slotIdx + 1
                val upgrade = regularBuilders.getOrNull(slotIdx)

                UpgradeSlotRow(
                    slotLabel = "Builder $builderNumber",
                    upgrade = upgrade,
                    baseEpochSeconds = baseEpochSeconds,
                    pastedAtEpochSeconds = pastedAtEpochSeconds,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour,
                    referenceMaxSeconds = sectionMaxDuration,
                    fillStyle = ClashCapsuleFillStyle.GREEN
                )
            }

            goblinBuilders.forEach { goblinUpgrade ->
                UpgradeSlotRow(
                    slotLabel = "Goblin Builder",
                    upgrade = goblinUpgrade,
                    baseEpochSeconds = baseEpochSeconds,
                    pastedAtEpochSeconds = pastedAtEpochSeconds,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour,
                    referenceMaxSeconds = sectionMaxDuration,
                    fillStyle = ClashCapsuleFillStyle.GREEN
                )
            }

            if (showLab) {
                UpgradeSlotRow(
                    slotLabel = "Laboratory",
                    upgrade = regularLab,
                    baseEpochSeconds = baseEpochSeconds,
                    pastedAtEpochSeconds = pastedAtEpochSeconds,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour,
                    referenceMaxSeconds = sectionMaxDuration,
                    fillStyle = ClashCapsuleFillStyle.ELIXIR,
                    isMaxed = isLabMaxed
                )

                goblinLabs.forEach { goblinLab ->
                    UpgradeSlotRow(
                        slotLabel = "Goblin Researcher",
                        upgrade = goblinLab,
                        baseEpochSeconds = baseEpochSeconds,
                        pastedAtEpochSeconds = pastedAtEpochSeconds,
                        nowEpochSeconds = nowEpochSeconds,
                        is24Hour = is24Hour,
                        referenceMaxSeconds = sectionMaxDuration,
                        fillStyle = ClashCapsuleFillStyle.ELIXIR
                    )
                }
            }
        }
    }
}

@Composable
private fun PetHouseSectionCard(
    petUpgrades: List<UpgradeItem>,
    baseEpochSeconds: Long,
    pastedAtEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean
) {
    val clashColors = ClashTheme.colors
    val activePet = petUpgrades.firstOrNull()
    val maxDuration = petUpgrades
        .filter { it.remainingSeconds(baseEpochSeconds, nowEpochSeconds) > 0L }
        .maxOfOrNull { it.durationSecondsAtExport } ?: 0L

    ClashPanelCard(
        headerTitle = "Pet House",
        headerColor = PanelHeaderPetHouse,
        containerColor = clashColors.panelBody,
        borderColor = clashColors.panelBorder,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        UpgradeSlotRow(
            slotLabel = "Pet House",
            upgrade = activePet,
            baseEpochSeconds = baseEpochSeconds,
            pastedAtEpochSeconds = pastedAtEpochSeconds,
            nowEpochSeconds = nowEpochSeconds,
            is24Hour = is24Hour,
            referenceMaxSeconds = maxDuration,
            fillStyle = ClashCapsuleFillStyle.TEAL
        )
    }
}

@Composable
private fun HelpersSectionCard(
    helpers: List<HelperStatus>,
    baseEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean
) {
    val clashColors = ClashTheme.colors

    ClashPanelCard(
        headerTitle = "Helper Hut",
        headerColor = PanelHeaderHelperHut,
        containerColor = clashColors.panelBody,
        borderColor = clashColors.panelBorder,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            helpers.forEach { helper ->
                val remaining = helper.remainingCooldown(baseEpochSeconds, nowEpochSeconds)
                val isReady = remaining <= 0L
                val progress = if (!isReady && helper.cooldownSecondsAtExport > 0L) {
                    (1f - remaining.toFloat() / max(helper.cooldownSecondsAtExport, 82800L).toFloat())
                        .coerceIn(0.06f, 0.98f)
                } else {
                    0f
                }
                val timeParts = if (!isReady) {
                    TimeFormatters.formatFinishTimeParts(
                        finishEpochSeconds = helper.readyEpochSeconds(baseEpochSeconds),
                        nowEpochSeconds = nowEpochSeconds,
                        is24Hour = is24Hour
                    )
                } else {
                    null
                }

                ClashUpgradeCapsuleBar(
                    titleText = "${helper.name} (Lv ${helper.level})",
                    rightPrefixText = timeParts?.dateLabel,
                    rightText = timeParts?.timeText ?: "Ready",
                    progress = progress,
                    isActive = !isReady,
                    showStopwatch = !isReady,
                    fillStyle = ClashCapsuleFillStyle.BLUE,
                    titleColor = if (isReady) Color(0xFFE0D3C3) else Color.White,
                    rightTextColor = if (isReady) ClashGreenBright else Color.White
                )
            }
        }
    }
}

@Composable
private fun UpgradeSlotRow(
    slotLabel: String,
    upgrade: UpgradeItem?,
    baseEpochSeconds: Long,
    pastedAtEpochSeconds: Long,
    nowEpochSeconds: Long,
    is24Hour: Boolean,
    referenceMaxSeconds: Long,
    fillStyle: ClashCapsuleFillStyle = ClashCapsuleFillStyle.GREEN,
    isMaxed: Boolean = false
) {
    val remaining = upgrade?.remainingSeconds(baseEpochSeconds, nowEpochSeconds) ?: 0L

    if (upgrade != null && remaining > 0L) {
        val progress = upgrade.progressFraction(
            baseEpochSeconds = baseEpochSeconds,
            nowEpochSeconds = nowEpochSeconds,
            referenceMaxSeconds = referenceMaxSeconds
        )
        val finishEpoch = upgrade.finishEpochSeconds(baseEpochSeconds)
        val timeParts = TimeFormatters.formatFinishTimeParts(
            finishEpochSeconds = finishEpoch,
            nowEpochSeconds = nowEpochSeconds,
            is24Hour = is24Hour
        )

        ClashUpgradeCapsuleBar(
            titleText = upgrade.name,
            rightPrefixText = timeParts.dateLabel,
            rightText = timeParts.timeText,
            progress = progress,
            isActive = true,
            showStopwatch = true,
            fillStyle = fillStyle
        )
    } else if (isMaxed) {
        val titleText = upgrade?.name ?: slotLabel
        ClashUpgradeCapsuleBar(
            titleText = titleText,
            rightText = "Maxed",
            progress = 0f,
            isActive = false,
            showStopwatch = false,
            titleColor = Color(0xFFE0D3C3),
            rightTextColor = ClashGoldBright
        )
    } else {
        val titleText = upgrade?.name ?: slotLabel
        val freedEpoch = when {
            upgrade != null -> upgrade.finishEpochSeconds(baseEpochSeconds)
            baseEpochSeconds > 0L -> baseEpochSeconds
            pastedAtEpochSeconds > 0L -> pastedAtEpochSeconds
            else -> 0L
        }
        val freeText = if (freedEpoch > 0L) {
            val elapsedFree = max(0L, nowEpochSeconds - freedEpoch)
            if (elapsedFree >= 60L) {
                "Idle ${TimeFormatters.formatCompactDuration(elapsedFree)}"
            } else {
                "Free Now"
            }
        } else {
            "Free Now"
        }

        ClashUpgradeCapsuleBar(
            titleText = titleText,
            rightText = freeText,
            progress = 0f,
            isActive = false,
            showStopwatch = false,
            titleColor = Color(0xFFE0D3C3),
            rightTextColor = Color(0xFFFF6B5E)
        )
    }
}
