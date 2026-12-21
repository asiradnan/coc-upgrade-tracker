package com.asiradnan.cocupgradetracker

import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.VillageData
import com.asiradnan.cocupgradetracker.data.repository.AppPreferences
import com.asiradnan.cocupgradetracker.data.repository.StoredVillagesSnapshot
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode
import com.asiradnan.cocupgradetracker.data.repository.VillageStore
import com.asiradnan.cocupgradetracker.ui.PasteOutcome
import com.asiradnan.cocupgradetracker.ui.TrackerViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackerViewModelTest {

    private class FakeVillageStore(
        initialVillages: List<VillageData> = emptyList(),
        initialIndex: Int = 0,
        initialPrefs: AppPreferences = AppPreferences()
    ) : VillageStore {
        var villages: List<VillageData> = initialVillages
        var selectedIndex: Int = initialIndex
        var preferences: AppPreferences = initialPrefs
        var saveVillagesCalls = 0
        var saveSelectedIndexCalls = 0

        override fun loadVillages(syncExternal: Boolean): StoredVillagesSnapshot =
            StoredVillagesSnapshot(villages, selectedIndex, preferences)

        override fun saveVillages(list: List<VillageData>, selectedIndex: Int) {
            saveVillagesCalls++
            this.villages = list
            this.selectedIndex = selectedIndex
        }

        override fun saveSelectedIndex(selectedIndex: Int) {
            saveSelectedIndexCalls++
            this.selectedIndex = selectedIndex
        }

        override fun saveThemeMode(themeMode: ThemeMode) {
            preferences = preferences.copy(themeMode = themeMode)
        }

        override fun saveAutoDetectClipboard(enabled: Boolean) {
            preferences = preferences.copy(autoDetectClipboard = enabled)
        }

        override fun saveTrackedDepartments(tracked: TrackedDepartments) {
            preferences = preferences.copy(trackedDepartments = tracked)
        }
    }

    private fun createViewModel(store: FakeVillageStore): TrackerViewModel =
        TrackerViewModel(
            store = store,
            ioDispatcher = Dispatchers.Unconfined,
            externalScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        )

    @Test
    fun freshInstall_startsEmptyWithNoPreloadedSampleVillages() {
        val store = FakeVillageStore()
        val vm = createViewModel(store)

        val state = vm.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.villages.isEmpty())
        assertTrue(state.isHomePage)
        assertEquals(0, store.saveVillagesCalls)
    }

    @Test
    fun addVillageAndTagMatchedPaste_updatesRightVillageWithoutOverwritingOther() {
        val now = 1793633644L
        val store = FakeVillageStore()
        val vm = createViewModel(store)

        val v1Json = CocVillageParser.generateSampleVillageJson(now)
        val v2Json = CocVillageParser.generateSecondSampleVillageJson(now)

        val firstAdd = vm.addVillage("Main", v1Json, now) as PasteOutcome.Success
        assertTrue(firstAdd.isFirstVillage)
        assertEquals(1, vm.uiState.value.villages.size)
        assertFalse(vm.uiState.value.isHomePage)

        val secondAdd = vm.addVillage("Mini", v2Json, now) as PasteOutcome.Success
        assertFalse(secondAdd.isFirstVillage)
        assertEquals(2, vm.uiState.value.villages.size)
        assertEquals(1, vm.uiState.value.currentIndex)

        // While viewing Mini (index 1), paste Main's updated JSON -> must update index 0 and preserve name "Main"
        val updatedV1Json = CocVillageParser.generateSampleVillageJson(now + 120L)
        val pasteRes = vm.pasteUpdateIntelligent(updatedV1Json, now + 120L, preferredVillageIdx = 1)
        assertTrue(pasteRes is PasteOutcome.Success)
        assertEquals(0, vm.uiState.value.currentIndex)
        assertEquals("Main", vm.uiState.value.villages[0].username)
        assertEquals("Mini", vm.uiState.value.villages[1].username)
    }

    @Test
    fun deleteAndUndoDelete_restoresVillageAtOriginalPosition() {
        val now = 1793633644L
        val store = FakeVillageStore()
        val vm = createViewModel(store)

        vm.addVillage("Main", CocVillageParser.generateSampleVillageJson(now), now)
        vm.addVillage("Mini", CocVillageParser.generateSecondSampleVillageJson(now), now)

        val removed = vm.confirmDeleteVillage(0)
        assertEquals("Main", removed)
        assertEquals(1, vm.uiState.value.villages.size)
        assertEquals("Mini", vm.uiState.value.villages[0].username)

        val restored = vm.undoDeleteVillage()
        assertEquals("Main", restored)
        assertEquals(2, vm.uiState.value.villages.size)
        assertEquals("Main", vm.uiState.value.villages[0].username)
        assertEquals("Mini", vm.uiState.value.villages[1].username)
    }

    @Test
    fun pageSettle_usesLightweightIndexSaveInsteadOfFullAlarmResync() {
        val now = 1793633644L
        val store = FakeVillageStore()
        val vm = createViewModel(store)

        vm.addVillage("Main", CocVillageParser.generateSampleVillageJson(now), now)
        vm.addVillage("Mini", CocVillageParser.generateSecondSampleVillageJson(now), now)
        val fullSavesBeforeSwipe = store.saveVillagesCalls

        vm.onPageSettled(0)
        assertEquals(fullSavesBeforeSwipe, store.saveVillagesCalls)
        assertEquals(1, store.saveSelectedIndexCalls)
    }

    @Test
    fun autoDetectClipboardPreference_andDismissSuppressDuplicatePrompt() {
        val now = 1793633644L
        val store = FakeVillageStore()
        val vm = createViewModel(store)
        val json = CocVillageParser.generateSampleVillageJson(now)

        // Disable auto-detect -> clipboard should be ignored
        vm.setAutoDetectClipboard(false)
        assertNull(vm.autoPasteClipboardIfNew(json, now))
        assertNull(vm.uiState.value.pendingNewVillageJson)

        // Enable auto-detect -> new village prompts for name
        vm.setAutoDetectClipboard(true)
        vm.autoPasteClipboardIfNew(json, now)
        assertNotNull(vm.uiState.value.pendingNewVillageJson)

        // Dismiss -> same export is not re-prompted
        vm.dismissNewVillagePrompt()
        assertNull(vm.uiState.value.pendingNewVillageJson)
        vm.autoPasteClipboardIfNew(json, now)
        assertNull(vm.uiState.value.pendingNewVillageJson)
    }

    @Test
    fun cycleThemeMode_cyclesAndPersists() {
        val store = FakeVillageStore()
        val vm = createViewModel(store)

        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.preferences.themeMode)
        assertEquals(ThemeMode.DARK, vm.cycleThemeMode())
        assertEquals(ThemeMode.DARK, store.preferences.themeMode)
        assertEquals(ThemeMode.LIGHT, vm.cycleThemeMode())
        assertEquals(ThemeMode.SYSTEM, vm.cycleThemeMode())
    }
}
