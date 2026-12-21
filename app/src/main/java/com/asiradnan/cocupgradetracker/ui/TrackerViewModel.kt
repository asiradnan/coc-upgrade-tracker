package com.asiradnan.cocupgradetracker.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.ParseResult
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.VillageData
import com.asiradnan.cocupgradetracker.data.repository.AppPreferences
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode
import com.asiradnan.cocupgradetracker.data.repository.VillageRepository
import com.asiradnan.cocupgradetracker.data.repository.VillageStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeletedVillageBackup(
    val village: VillageData,
    val originalIndex: Int,
    val wasHomePage: Boolean
)

data class TrackerUiState(
    val isLoading: Boolean = true,
    val villages: List<VillageData> = emptyList(),
    val currentIndex: Int = 0,
    val isHomePage: Boolean = true,
    val preferences: AppPreferences = AppPreferences(),
    val showAddVillageDialog: Boolean = false,
    val pendingDeleteIndex: Int? = null,
    /** Index of the village currently being renamed, or null when no rename dialog is open. */
    val renameIndex: Int? = null,
    /** Clipboard export of a brand-new village awaiting the user to name it. */
    val pendingNewVillageJson: String? = null,
    val pendingNewVillageSuggestedName: String = "",
    /** Holds the most recently deleted village so the snackbar Undo action can restore it. */
    val recentlyDeleted: DeletedVillageBackup? = null
) {
    val safeIndex: Int
        get() = currentIndex.coerceIn(0, (villages.size - 1).coerceAtLeast(0))

    val currentVillage: VillageData?
        get() = villages.getOrNull(safeIndex)
}

sealed class PasteOutcome {
    data class Success(val message: String, val isFirstVillage: Boolean = false) : PasteOutcome()
    data class Error(val message: String) : PasteOutcome()
}

class TrackerViewModel(
    private val store: VillageStore,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val externalScope: CoroutineScope? = null
) : ViewModel() {

    private val workScope: CoroutineScope
        get() = externalScope ?: viewModelScope

    private var dismissedAutoJson: String? = null
    private var pendingDeepLinkTag: String? = null

    private val _uiState = MutableStateFlow(TrackerUiState())
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()

    init {
        workScope.launch(ioDispatcher) {
            val snapshot = store.loadVillages(syncExternal = true)
            _uiState.update { state ->
                val deepLinkIdx = pendingDeepLinkTag?.let { tag ->
                    snapshot.villages.indexOfFirst { it.tag.equals(tag, ignoreCase = true) }
                        .takeIf { it >= 0 }
                }
                pendingDeepLinkTag = null
                state.copy(
                    isLoading = false,
                    villages = snapshot.villages,
                    currentIndex = deepLinkIdx ?: snapshot.selectedIndex,
                    isHomePage = if (deepLinkIdx != null) false else state.isHomePage,
                    preferences = snapshot.preferences
                )
            }
        }
    }

    private fun persistVillagesAsync(villages: List<VillageData>, selectedIndex: Int) {
        workScope.launch(ioDispatcher) {
            store.saveVillages(villages, selectedIndex)
        }
    }

    private fun persistSelectedIndexAsync(selectedIndex: Int) {
        workScope.launch(ioDispatcher) {
            store.saveSelectedIndex(selectedIndex)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(preferences = it.preferences.copy(themeMode = mode)) }
        workScope.launch(ioDispatcher) {
            store.saveThemeMode(mode)
        }
    }

    fun cycleThemeMode(): ThemeMode {
        val next = when (_uiState.value.preferences.themeMode) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
        return next
    }

    fun setAutoDetectClipboard(enabled: Boolean) {
        _uiState.update {
            it.copy(preferences = it.preferences.copy(autoDetectClipboard = enabled))
        }
        workScope.launch(ioDispatcher) {
            store.saveAutoDetectClipboard(enabled)
        }
    }

    fun setTrackedDepartments(tracked: TrackedDepartments) {
        _uiState.update {
            it.copy(preferences = it.preferences.copy(trackedDepartments = tracked))
        }
        workScope.launch(ioDispatcher) {
            store.saveTrackedDepartments(tracked)
        }
    }

    fun selectVillage(index: Int) {
        val currentList = _uiState.value.villages
        if (index !in currentList.indices) return
        persistSelectedIndexAsync(index)
        _uiState.update {
            it.copy(
                currentIndex = index,
                isHomePage = false
            )
        }
    }

    fun selectVillageByTag(tag: String?) {
        if (tag.isNullOrBlank()) return
        if (_uiState.value.isLoading) {
            pendingDeepLinkTag = tag
            return
        }
        val idx = _uiState.value.villages.indexOfFirst { it.tag.equals(tag, ignoreCase = true) }
        if (idx >= 0) {
            selectVillage(idx)
        }
    }

    fun navigateHome() {
        _uiState.update { it.copy(isHomePage = true) }
    }

    fun reorderVillages(newOrder: List<VillageData>) {
        if (newOrder.isEmpty()) return
        val currentTag = _uiState.value.currentVillage?.tag
        val newIndex = if (currentTag != null) {
            val idx = newOrder.indexOfFirst { it.tag == currentTag }
            if (idx >= 0) idx else 0
        } else {
            0
        }
        persistVillagesAsync(newOrder, newIndex)
        _uiState.update {
            it.copy(
                villages = newOrder,
                currentIndex = newIndex
            )
        }
    }

    fun onPageSettled(resolvedIndex: Int) {
        val state = _uiState.value
        if (resolvedIndex in state.villages.indices && resolvedIndex != state.currentIndex) {
            persistSelectedIndexAsync(resolvedIndex)
            _uiState.update { it.copy(currentIndex = resolvedIndex) }
        }
    }

    fun setShowAddVillageDialog(show: Boolean) {
        _uiState.update { it.copy(showAddVillageDialog = show) }
    }

    fun requestDeleteVillage(index: Int?) {
        _uiState.update { it.copy(pendingDeleteIndex = index) }
    }

    fun requestRename(index: Int?) {
        _uiState.update { it.copy(renameIndex = index) }
    }

    /** Renames the village at [index]. Returns the saved name, or null if the name/index was invalid. */
    fun renameVillage(index: Int, newName: String): String? {
        val name = newName.trim().take(MAX_VILLAGE_NAME_LENGTH)
        val currentList = _uiState.value.villages
        if (name.isEmpty() || index !in currentList.indices) {
            _uiState.update { it.copy(renameIndex = null) }
            return null
        }
        val updatedList = currentList.toMutableList()
        updatedList[index] = updatedList[index].copy(username = name)
        persistVillagesAsync(updatedList, _uiState.value.safeIndex)
        _uiState.update { it.copy(villages = updatedList, renameIndex = null) }
        return name
    }

    /** Adds the clipboard village that was waiting for a name. */
    fun confirmNewVillage(name: String, nowEpochSeconds: Long): PasteOutcome? {
        val state = _uiState.value
        val json = state.pendingNewVillageJson ?: return null
        val finalName = name.trim().take(MAX_VILLAGE_NAME_LENGTH)
            .ifEmpty { state.pendingNewVillageSuggestedName }
        _uiState.update { it.copy(pendingNewVillageJson = null, pendingNewVillageSuggestedName = "") }
        return addVillage(finalName, json, nowEpochSeconds)
    }

    /** User declined to add the detected clipboard village; don't ask again for the same export. */
    fun dismissNewVillagePrompt() {
        dismissedAutoJson = _uiState.value.pendingNewVillageJson?.trim()
        _uiState.update { it.copy(pendingNewVillageJson = null, pendingNewVillageSuggestedName = "") }
    }

    fun confirmDeleteVillage(indexToDelete: Int): String? {
        val state = _uiState.value
        val currentList = state.villages
        if (indexToDelete !in currentList.indices) {
            _uiState.update { it.copy(pendingDeleteIndex = null) }
            return null
        }

        val removed = currentList[indexToDelete]
        val backup = DeletedVillageBackup(
            village = removed,
            originalIndex = indexToDelete,
            wasHomePage = state.isHomePage
        )
        val updatedList = currentList.toMutableList().also { it.removeAt(indexToDelete) }

        if (updatedList.isEmpty()) {
            persistVillagesAsync(emptyList(), 0)
            _uiState.update {
                it.copy(
                    villages = emptyList(),
                    currentIndex = 0,
                    isHomePage = true,
                    pendingDeleteIndex = null,
                    recentlyDeleted = backup
                )
            }
        } else {
            val nextIdx = indexToDelete % updatedList.size
            persistVillagesAsync(updatedList, nextIdx)
            _uiState.update {
                it.copy(
                    villages = updatedList,
                    currentIndex = nextIdx,
                    pendingDeleteIndex = null,
                    recentlyDeleted = backup
                )
            }
        }
        return removed.username
    }

    fun undoDeleteVillage(): String? {
        val backup = _uiState.value.recentlyDeleted ?: return null
        val currentList = _uiState.value.villages.toMutableList()
        val insertIdx = backup.originalIndex.coerceIn(0, currentList.size)
        currentList.add(insertIdx, backup.village)
        persistVillagesAsync(currentList, insertIdx)
        _uiState.update {
            it.copy(
                villages = currentList,
                currentIndex = insertIdx,
                isHomePage = backup.wasHomePage,
                recentlyDeleted = null
            )
        }
        return backup.village.username
    }

    fun clearUndoBackup() {
        _uiState.update { it.copy(recentlyDeleted = null) }
    }

    fun addVillage(
        enteredName: String,
        rawJson: String,
        nowEpochSeconds: Long
    ): PasteOutcome {
        val state = _uiState.value
        val wasEmpty = state.villages.isEmpty()
        val trimmedCustomName = enteredName.trim().take(MAX_VILLAGE_NAME_LENGTH)
        val fallbackName = trimmedCustomName.ifEmpty { "Village ${state.villages.size + 1}" }

        return when (val result = CocVillageParser.parse(rawJson, nowEpochSeconds, fallbackName)) {
            is ParseResult.Success -> {
                val parsed = result.village
                val updatedList = state.villages.toMutableList()
                val existingTagIdx = updatedList.indexOfFirst {
                    hasValidTag(it.tag) && it.tag.equals(parsed.tag, ignoreCase = true)
                }

                if (existingTagIdx >= 0) {
                    val existing = updatedList[existingTagIdx]
                    val resolvedName = trimmedCustomName.ifEmpty { existing.username }
                    val updatedVillage = parsed.copy(username = resolvedName)
                    updatedList[existingTagIdx] = updatedVillage
                    persistVillagesAsync(updatedList, existingTagIdx)
                    _uiState.update {
                        it.copy(
                            villages = updatedList,
                            currentIndex = existingTagIdx,
                            showAddVillageDialog = false,
                            isHomePage = false
                        )
                    }
                    PasteOutcome.Success("Updated ${updatedVillage.username} (${parsed.tag})")
                } else {
                    val newVillage = parsed.copy(username = fallbackName)
                    updatedList.add(newVillage)
                    val newIdx = updatedList.lastIndex
                    persistVillagesAsync(updatedList, newIdx)
                    _uiState.update {
                        it.copy(
                            villages = updatedList,
                            currentIndex = newIdx,
                            showAddVillageDialog = false,
                            isHomePage = false
                        )
                    }
                    PasteOutcome.Success("Added ${newVillage.username}", isFirstVillage = wasEmpty)
                }
            }
            is ParseResult.Error -> PasteOutcome.Error(result.message)
        }
    }

    /**
     * Intelligently updates a village by matching the JSON's player tag against all saved villages,
     * preventing accidental overwrites when pasting on a different village's screen.
     * If the user has no villages yet and pastes a valid export, prompts them to name and add it.
     */
    fun pasteUpdateIntelligent(
        clipText: String?,
        nowEpochSeconds: Long,
        preferredVillageIdx: Int? = null
    ): PasteOutcome {
        if (clipText.isNullOrBlank()) {
            return PasteOutcome.Error("Clipboard is empty")
        }

        val currentList = _uiState.value.villages
        return when (val result = CocVillageParser.parse(clipText, nowEpochSeconds)) {
            is ParseResult.Success -> {
                val parsed = result.village
                val updatedList = currentList.toMutableList()

                // 1. Always match by village tag first so we never overwrite the wrong village
                val matchingTagIdx = if (hasValidTag(parsed.tag)) {
                    updatedList.indexOfFirst { it.tag.equals(parsed.tag, ignoreCase = true) }
                } else {
                    -1
                }

                if (matchingTagIdx >= 0) {
                    val existing = updatedList[matchingTagIdx]
                    val preservedName = existing.username.ifBlank { parsed.username }
                    val updatedVillage = parsed.copy(username = preservedName)
                    updatedList[matchingTagIdx] = updatedVillage
                    persistVillagesAsync(updatedList, matchingTagIdx)
                    _uiState.update {
                        it.copy(
                            villages = updatedList,
                            currentIndex = matchingTagIdx
                        )
                    }
                    return PasteOutcome.Success("Updated ${updatedVillage.username} (${parsed.tag})")
                }

                // 2. If preferred village is an uninitialized slot (#NEW), initialize it
                if (preferredVillageIdx != null && preferredVillageIdx in updatedList.indices) {
                    val preferred = updatedList[preferredVillageIdx]
                    if (!hasValidTag(preferred.tag) && preferred.rawJson.isBlank()) {
                        val preservedName = preferred.username.ifBlank { parsed.username }
                        val updatedVillage = parsed.copy(username = preservedName)
                        updatedList[preferredVillageIdx] = updatedVillage
                        persistVillagesAsync(updatedList, preferredVillageIdx)
                        _uiState.update {
                            it.copy(
                                villages = updatedList,
                                currentIndex = preferredVillageIdx
                            )
                        }
                        return PasteOutcome.Success("Updated ${updatedVillage.username} (${parsed.tag})")
                    }
                }

                // 3. If any uninitialized slot (#NEW) exists, initialize it
                val uninitializedIdx = updatedList.indexOfFirst { !hasValidTag(it.tag) && it.rawJson.isBlank() }
                if (uninitializedIdx >= 0) {
                    val preservedName = updatedList[uninitializedIdx].username.ifBlank { parsed.username }
                    val updatedVillage = parsed.copy(username = preservedName)
                    updatedList[uninitializedIdx] = updatedVillage
                    persistVillagesAsync(updatedList, uninitializedIdx)
                    _uiState.update {
                        it.copy(
                            villages = updatedList,
                            currentIndex = uninitializedIdx
                        )
                    }
                    return PasteOutcome.Success("Updated ${updatedVillage.username} (${parsed.tag})")
                }

                // 4. First-time user or brand-new village tag: open the quick name prompt!
                _uiState.update {
                    it.copy(
                        pendingNewVillageJson = clipText,
                        pendingNewVillageSuggestedName = parsed.username
                    )
                }
                PasteOutcome.Success("New village (${parsed.tag}) ready to add")
            }
            is ParseResult.Error -> PasteOutcome.Error(result.message)
        }
    }

    /**
     * Silently inspects the clipboard when app gains focus (if enabled in preferences).
     * - Export for a known village (or an empty placeholder slot): updated automatically.
     * - Export for a brand-new village: raises a quick name prompt instead of silently adding.
     */
    fun autoPasteClipboardIfNew(
        clipText: String?,
        nowEpochSeconds: Long
    ): PasteOutcome? {
        val state = _uiState.value
        if (state.isLoading || !state.preferences.autoDetectClipboard) return null
        if (clipText.isNullOrBlank()) return null
        if (!CocVillageParser.looksLikeCocExport(clipText)) return null

        val trimmed = clipText.trim()
        val currentList = state.villages

        if (currentList.any { it.rawJson.trim() == trimmed }) return null
        if (trimmed == dismissedAutoJson) return null
        if (state.pendingNewVillageJson?.trim() == trimmed || state.showAddVillageDialog) return null

        val parsed = (CocVillageParser.parse(clipText, nowEpochSeconds) as? ParseResult.Success)
            ?.village ?: return null

        val matchesExisting = hasValidTag(parsed.tag) &&
            currentList.any { it.tag.equals(parsed.tag, ignoreCase = true) }
        val hasPlaceholderSlot = currentList.any { !hasValidTag(it.tag) && it.rawJson.isBlank() }

        if (matchesExisting || hasPlaceholderSlot) {
            return pasteUpdateIntelligent(clipText, nowEpochSeconds) as? PasteOutcome.Success
        }

        _uiState.update {
            it.copy(
                pendingNewVillageJson = clipText,
                pendingNewVillageSuggestedName = parsed.username
            )
        }
        return null
    }

    private fun hasValidTag(tag: String): Boolean =
        tag.isNotBlank() && tag != "#VILLAGE" && tag != "#NEW"

    companion object {
        const val MAX_VILLAGE_NAME_LENGTH = 30
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TrackerViewModel(VillageRepository(context.applicationContext)) as T
        }
    }
}
