package com.asiradnan.cocupgradetracker.ui

import android.Manifest
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.repeatOnLifecycle
import com.asiradnan.cocupgradetracker.data.repository.VillageRepository
import com.asiradnan.cocupgradetracker.notifications.UpgradeNotificationScheduler
import com.asiradnan.cocupgradetracker.ui.components.AboutDialog
import com.asiradnan.cocupgradetracker.ui.components.AddVillageDialog
import com.asiradnan.cocupgradetracker.ui.components.ClashBevelButton
import com.asiradnan.cocupgradetracker.ui.components.ClashButtonStyle
import com.asiradnan.cocupgradetracker.ui.components.ClashSnackbarHost
import com.asiradnan.cocupgradetracker.ui.components.DeleteVillageConfirmDialog
import com.asiradnan.cocupgradetracker.ui.components.HomeTopAppBar
import com.asiradnan.cocupgradetracker.ui.components.VillageDetailTopAppBar
import com.asiradnan.cocupgradetracker.ui.components.VillageNameDialog
import com.asiradnan.cocupgradetracker.ui.detail.VillageDetailScreen
import com.asiradnan.cocupgradetracker.ui.home.HomeScreen
import com.asiradnan.cocupgradetracker.ui.theme.COCUpgradeTrackerTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LOOP_PAGER_COUNT = 10_000

@Composable
fun TrackerScreen() {
    val context = LocalContext.current
    val viewModel = remember(context) {
        val activity = context as? ComponentActivity
        if (activity != null) {
            ViewModelProvider(activity, TrackerViewModel.Factory(context))[TrackerViewModel::class.java]
        } else {
            TrackerViewModel(VillageRepository(context))
        }
    }

    val uiState by viewModel.uiState.collectAsState()

    COCUpgradeTrackerTheme(themeMode = uiState.preferences.themeMode) {
        TrackerScreenContent(
            uiState = uiState,
            viewModel = viewModel
        )
    }
}

@Composable
private fun TrackerScreenContent(
    uiState: TrackerUiState,
    viewModel: TrackerViewModel
) {
    val context = LocalContext.current
    val windowInfo = LocalWindowInfo.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val is24Hour = DateFormat.is24HourFormat(context)

    val activity = context as? ComponentActivity
    val lifecycle = activity?.lifecycle

    var nowEpochSeconds by remember { mutableLongStateOf(System.currentTimeMillis() / 1000L) }

    LaunchedEffect(lifecycle, uiState.villages) {
        if (lifecycle != null) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    val now = System.currentTimeMillis() / 1000L
                    nowEpochSeconds = now
                    val needsSecondPrecision = uiState.villages.any { v ->
                        v.hasAnySubHourCountdown(now) ||
                            (v.pastedAtEpochSeconds > 0L && (now - v.pastedAtEpochSeconds) < 120L)
                    }
                    delay(if (needsSecondPrecision) 1000L else 15_000L)
                }
            }
        } else {
            while (true) {
                nowEpochSeconds = System.currentTimeMillis() / 1000L
                delay(1000L)
            }
        }
    }

    val villages = uiState.villages
    val safeIndex = uiState.safeIndex
    val currentVillage = uiState.currentVillage
    val isHomePage = uiState.isHomePage

    fun showMessage(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = if (actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onAction?.invoke()
            } else if (actionLabel != null) {
                viewModel.clearUndoBackup()
            }
        }
    }

    fun readClipboardText(requirePlainTextHint: Boolean = false): String? {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return null
            if (requirePlainTextHint) {
                val desc = clipboard.primaryClipDescription ?: return null
                val hasText = desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) ||
                    desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_HTML)
                if (!hasText) return null
            }
            clipboard.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(context)
                ?.toString()
        } catch (_: Exception) {
            null
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Scheduled alarms will post notifications once granted */ }
    )

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun showOutcomeFeedback(outcome: PasteOutcome) {
        when (outcome) {
            is PasteOutcome.Success -> {
                showMessage(outcome.message)
                if (outcome.isFirstVillage) {
                    requestNotificationPermissionIfNeeded()
                }
            }
            is PasteOutcome.Error -> showMessage(outcome.message)
        }
    }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val targetTag = activity?.intent?.getStringExtra(
                    UpgradeNotificationScheduler.EXTRA_VILLAGE_TAG
                )
                if (!targetTag.isNullOrBlank()) {
                    activity.intent?.removeExtra(UpgradeNotificationScheduler.EXTRA_VILLAGE_TAG)
                    viewModel.selectVillageByTag(targetTag)
                }
            }
        }
        lifecycle?.addObserver(observer)
        onDispose {
            lifecycle?.removeObserver(observer)
        }
    }

    LaunchedEffect(windowInfo.isWindowFocused, uiState.isLoading, uiState.preferences.autoDetectClipboard) {
        if (windowInfo.isWindowFocused && !uiState.isLoading && uiState.preferences.autoDetectClipboard) {
            val clip = readClipboardText(requirePlainTextHint = true)
            val nowSec = System.currentTimeMillis() / 1000L
            val outcome = viewModel.autoPasteClipboardIfNew(clip, nowSec)
            if (outcome is PasteOutcome.Success) {
                showOutcomeFeedback(outcome)
            }
        }
    }

    val villageCount = villages.size
    val pagerPageCount = if (villageCount > 1) LOOP_PAGER_COUNT else 1
    val initialPagerPage = remember(villageCount, isHomePage) {
        if (villageCount > 1) {
            val mid = LOOP_PAGER_COUNT / 2
            val alignedBase = mid - (mid % villageCount)
            alignedBase + safeIndex
        } else {
            0
        }
    }

    val pagerState = rememberPagerState(
        initialPage = initialPagerPage,
        pageCount = { pagerPageCount }
    )

    var wasHomePage by remember { mutableStateOf(isHomePage) }

    LaunchedEffect(safeIndex, isHomePage, villageCount) {
        if (!isHomePage && villageCount > 1) {
            val currentMod = Math.floorMod(pagerState.currentPage, villageCount)
            if (currentMod != safeIndex) {
                val forwardDelta = Math.floorMod(safeIndex - currentMod, villageCount)
                val targetPage = pagerState.currentPage + forwardDelta
                if (wasHomePage) {
                    pagerState.scrollToPage(targetPage)
                } else if (!pagerState.isScrollInProgress) {
                    pagerState.animateScrollToPage(targetPage)
                }
            }
        }
        wasHomePage = isHomePage
    }

    val latestUiState by rememberUpdatedState(uiState)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .collect { settledPage ->
                val state = latestUiState
                if (!state.isHomePage && state.villages.isNotEmpty()) {
                    val resolvedIdx = Math.floorMod(settledPage, state.villages.size)
                    viewModel.onPageSettled(resolvedIdx)
                }
            }
    }

    val showingHome = isHomePage || villages.isEmpty()
    val displayedDetailIndex = if (!showingHome && villageCount > 1) {
        Math.floorMod(pagerState.currentPage, villageCount)
    } else {
        safeIndex
    }
    val displayedVillage = villages.getOrNull(displayedDetailIndex) ?: currentVillage
    val colorScheme = MaterialTheme.colorScheme
    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        snackbarHost = { ClashSnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (showingHome) {
                HomeTopAppBar(
                    onAboutClick = { showAboutDialog = true }
                )
            } else {
                VillageDetailTopAppBar(
                    villageName = displayedVillage?.username ?: "Village",
                    selectedIndex = displayedDetailIndex,
                    totalVillages = villages.size,
                    onHomeClick = { viewModel.navigateHome() },
                    onNextVillageClick = {
                        if (villages.size > 1) {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    onEditNameClick = { viewModel.requestRename(displayedDetailIndex) },
                    onSelectVillageClick = { targetIdx ->
                        if (villages.size > 1 && targetIdx in villages.indices) {
                            viewModel.selectVillage(targetIdx)
                            val currentMod = Math.floorMod(pagerState.currentPage, villages.size)
                            if (currentMod != targetIdx) {
                                val forwardDelta = Math.floorMod(targetIdx - currentMod, villages.size)
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + forwardDelta)
                                }
                            }
                        }
                    }
                )
            }
        },
        floatingActionButton = {
            if (showingHome && villages.isNotEmpty()) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ClashBevelButton(
                        text = "Add Village",
                        leadingIcon = Icons.Default.Add,
                        onClick = { viewModel.setShowAddVillageDialog(true) },
                        style = ClashButtonStyle.BLUE,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    )
                    ClashBevelButton(
                        text = "Paste Update",
                        onClick = {
                            val nowSec = System.currentTimeMillis() / 1000L
                            val outcome = viewModel.pasteUpdateIntelligent(
                                clipText = readClipboardText(),
                                nowEpochSeconds = nowSec
                            )
                            showOutcomeFeedback(outcome)
                        },
                        style = ClashButtonStyle.GREEN,
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = showingHome,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                if (!targetState) {
                    (slideInHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ) { it / 5 } + fadeIn(tween(200))) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally { -it / 8 })
                } else {
                    (slideInHorizontally(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ) { -it / 6 } + fadeIn(tween(200))) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally { it / 5 })
                }
            },
            label = "homeDetailTransition"
        ) { isHome ->
            if (isHome) {
                HomeScreen(
                    villages = villages,
                    nowEpochSeconds = nowEpochSeconds,
                    is24Hour = is24Hour,
                    trackedDepartments = uiState.preferences.trackedDepartments,
                    modifier = Modifier.fillMaxSize(),
                    onSelectVillage = { idx -> viewModel.selectVillage(idx) },
                    onDeleteVillageClick = { idx -> viewModel.requestDeleteVillage(idx) },
                    onPasteFromClipboardClick = {
                        val nowSec = System.currentTimeMillis() / 1000L
                        val outcome = viewModel.pasteUpdateIntelligent(
                            clipText = readClipboardText(),
                            nowEpochSeconds = nowSec
                        )
                        showOutcomeFeedback(outcome)
                    },
                    onAddManualClick = { viewModel.setShowAddVillageDialog(true) },
                    onReorderVillages = { newOrder -> viewModel.reorderVillages(newOrder) }
                )
            } else {
                BackHandler(enabled = true) {
                    viewModel.navigateHome()
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val vIdx = Math.floorMod(page, villages.size)
                    val pageVillage = villages.getOrNull(vIdx)

                    if (pageVillage != null) {
                        VillageDetailScreen(
                            village = pageVillage,
                            nowEpochSeconds = nowEpochSeconds,
                            is24Hour = is24Hour,
                            trackedDepartments = uiState.preferences.trackedDepartments,
                            onPasteClick = {
                                val nowSec = System.currentTimeMillis() / 1000L
                                val outcome = viewModel.pasteUpdateIntelligent(
                                    clipText = readClipboardText(),
                                    nowEpochSeconds = nowSec,
                                    preferredVillageIdx = vIdx
                                )
                                showOutcomeFeedback(outcome)
                            },
                            onDeleteClick = { viewModel.requestDeleteVillage(vIdx) }
                        )
                    }
                }
            }
        }
    }

    if (uiState.showAddVillageDialog) {
        AddVillageDialog(
            defaultName = "Village ${villages.size + 1}",
            onDismiss = { viewModel.setShowAddVillageDialog(false) },
            onSave = { enteredName, rawJson ->
                val nowSec = System.currentTimeMillis() / 1000L
                when (val outcome = viewModel.addVillage(enteredName, rawJson, nowSec)) {
                    is PasteOutcome.Success -> {
                        showOutcomeFeedback(outcome)
                        null
                    }
                    is PasteOutcome.Error -> outcome.message
                }
            }
        )
    }

    val renameIdx = uiState.renameIndex
    if (renameIdx != null && renameIdx in villages.indices) {
        VillageNameDialog(
            title = "Rename Village",
            initialName = villages[renameIdx].username,
            confirmText = "Save",
            onDismiss = { viewModel.requestRename(null) },
            onConfirm = { newName ->
                val saved = viewModel.renameVillage(renameIdx, newName)
                if (saved != null) {
                    showMessage("Renamed to $saved")
                }
            }
        )
    }

    if (uiState.pendingNewVillageJson != null) {
        VillageNameDialog(
            title = "New Village Detected",
            message = "New village found in clipboard. Name it to add it.",
            initialName = uiState.pendingNewVillageSuggestedName,
            confirmText = "Add",
            dismissText = "Not now",
            onDismiss = { viewModel.dismissNewVillagePrompt() },
            onConfirm = { chosenName ->
                val nowSec = System.currentTimeMillis() / 1000L
                val outcome = viewModel.confirmNewVillage(chosenName, nowSec)
                if (outcome != null) showOutcomeFeedback(outcome)
            }
        )
    }

    val deleteIdx = uiState.pendingDeleteIndex
    if (deleteIdx != null && deleteIdx in villages.indices) {
        val targetVillage = villages[deleteIdx]
        DeleteVillageConfirmDialog(
            villageName = targetVillage.username,
            onDismiss = { viewModel.requestDeleteVillage(null) },
            onConfirmDelete = {
                val removedName = viewModel.confirmDeleteVillage(deleteIdx)
                if (removedName != null) {
                    showMessage(
                        message = "Deleted $removedName",
                        actionLabel = "Undo",
                        onAction = {
                            val restored = viewModel.undoDeleteVillage()
                            if (restored != null) {
                                showMessage("Restored $restored")
                            }
                        }
                    )
                }
            }
        )
    }

    if (showAboutDialog) {
        AboutDialog(
            themeMode = uiState.preferences.themeMode,
            onThemeModeSelected = { mode -> viewModel.setThemeMode(mode) },
            trackedDepartments = uiState.preferences.trackedDepartments,
            onTrackedDepartmentsChanged = { tracked -> viewModel.setTrackedDepartments(tracked) },
            onDismiss = { showAboutDialog = false }
        )
    }
}
