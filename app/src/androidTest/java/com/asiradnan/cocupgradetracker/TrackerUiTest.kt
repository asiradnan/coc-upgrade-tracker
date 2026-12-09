package com.asiradnan.cocupgradetracker

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.ParseResult
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode
import com.asiradnan.cocupgradetracker.ui.components.AboutDialog
import com.asiradnan.cocupgradetracker.ui.detail.VillageDetailScreen
import com.asiradnan.cocupgradetracker.ui.home.HomeScreen
import com.asiradnan.cocupgradetracker.ui.theme.COCUpgradeTrackerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TrackerUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_emptyState_showsFirstInstallPromptAndActions() {
        var addClicked = false
        var pasteClicked = false

        composeRule.setContent {
            COCUpgradeTrackerTheme(themeMode = ThemeMode.LIGHT) {
                HomeScreen(
                    villages = emptyList(),
                    nowEpochSeconds = 1793633644L,
                    is24Hour = false,
                    onSelectVillage = {},
                    onDeleteVillageClick = {},
                    onPasteFromClipboardClick = { pasteClicked = true },
                    onAddManualClick = { addClicked = true }
                )
            }
        }

        // Regression check: ClashOutlinedText exposes a single semantics node (no TalkBack double-read)
        composeRule.onAllNodesWithText("No villages yet").assertCountEquals(1)
        composeRule.onNodeWithText("Add Village").performClick()
        composeRule.onNodeWithText("Paste Update").performClick()

        assertTrue(addClicked)
        assertTrue(pasteClicked)
    }

    @Test
    fun homeScreen_populatedVillages_rendersAndSelectsVillage() {
        val now = 1793633644L
        val v1 = (CocVillageParser.parse(
            CocVillageParser.generateSampleVillageJson(now),
            now,
            "Chief Asir"
        ) as ParseResult.Success).village
        val v2 = (CocVillageParser.parse(
            CocVillageParser.generateSecondSampleVillageJson(now),
            now,
            "Mini Village"
        ) as ParseResult.Success).village

        var selectedIdx = -1

        composeRule.setContent {
            COCUpgradeTrackerTheme(themeMode = ThemeMode.DARK) {
                HomeScreen(
                    villages = listOf(v1, v2),
                    nowEpochSeconds = now,
                    is24Hour = false,
                    onSelectVillage = { selectedIdx = it },
                    onDeleteVillageClick = {},
                    onPasteFromClipboardClick = {},
                    onAddManualClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Chief Asir").assertIsDisplayed()
        composeRule.onNodeWithText("TH 16").assertIsDisplayed()
        composeRule.onNodeWithText("Mini Village").performClick()
        assertEquals(1, selectedIdx)
    }

    @Test
    fun detailScreen_rendersSectionsAndExactFinishTimes() {
        val now = 1793633644L
        val village = (CocVillageParser.parse(
            CocVillageParser.generateSampleVillageJson(now),
            now,
            "Chief Asir"
        ) as ParseResult.Success).village

        composeRule.setContent {
            COCUpgradeTrackerTheme(themeMode = ThemeMode.LIGHT) {
                VillageDetailScreen(
                    village = village,
                    nowEpochSeconds = now,
                    is24Hour = true,
                    onPasteClick = {},
                    onDeleteClick = {}
                )
            }
        }

        composeRule.onNodeWithText("Active Boosts").assertIsDisplayed()
        composeRule.onNodeWithText("Town Hall").assertIsDisplayed()
        composeRule.onNodeWithText("Tornado Trap").assertIsDisplayed()
        composeRule.onAllNodesWithText("Tomorrow").onFirst().assertIsDisplayed()
    }

    @Test
    fun aboutDialog_themeButtonsTriggerSelection() {
        var selectedTheme: ThemeMode? = null

        composeRule.setContent {
            COCUpgradeTrackerTheme(themeMode = ThemeMode.LIGHT) {
                AboutDialog(
                    themeMode = ThemeMode.SYSTEM,
                    onThemeModeSelected = { selectedTheme = it },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Dark").performClick()
        assertEquals(ThemeMode.DARK, selectedTheme)
    }
}
