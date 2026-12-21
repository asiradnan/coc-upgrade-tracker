package com.asiradnan.cocupgradetracker.ui.components

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.asiradnan.cocupgradetracker.data.CocVillageParser
import com.asiradnan.cocupgradetracker.data.ParseResult
import com.asiradnan.cocupgradetracker.data.TrackedDepartments
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode
import com.asiradnan.cocupgradetracker.ui.theme.ClashGreen
import com.asiradnan.cocupgradetracker.ui.theme.ClashGreenBright
import com.asiradnan.cocupgradetracker.ui.theme.ClashTheme
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderDanger
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderStone

@Composable
fun DeleteVillageConfirmDialog(
    villageName: String,
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ClashPanelCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp),
            headerTitle = "Delete Village?",
            headerColor = PanelHeaderDanger
        ) {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "\"$villageName\" and its tracked upgrade timers will be removed from this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClashBevelButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        style = ClashButtonStyle.NEUTRAL
                    )
                    ClashBevelButton(
                        text = "Delete",
                        onClick = onConfirmDelete,
                        style = ClashButtonStyle.RED
                    )
                }
            }
        }
    }
}

@Composable
fun AddVillageDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onSave: (name: String, rawJson: String) -> String?
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val clashColors = ClashTheme.colors
    val focusManager = LocalFocusManager.current

    var nameText by rememberSaveable { mutableStateOf("") }
    var jsonText by rememberSaveable { mutableStateOf("") }
    var errorMsg by rememberSaveable { mutableStateOf<String?>(null) }
    var showRawJson by rememberSaveable { mutableStateOf(false) }

    fun readClipboardText(): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        return clipboard?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(context)
            ?.toString()
    }

    LaunchedEffect(Unit) {
        if (jsonText.isBlank()) {
            val clip = readClipboardText()
            if (CocVillageParser.looksLikeCocExport(clip)) {
                jsonText = clip.orEmpty()
            }
        }
    }

    val parsedResult = remember(jsonText) {
        if (jsonText.isBlank()) null
        else CocVillageParser.parse(jsonText, System.currentTimeMillis() / 1000L)
    }

    val parsedVillage = (parsedResult as? ParseResult.Success)?.village

    LaunchedEffect(parsedVillage?.username) {
        if (parsedVillage != null && nameText.isBlank()) {
            nameText = parsedVillage.username
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ClashPanelCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp),
            headerTitle = "Add Village",
            headerColor = PanelHeaderStone
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Where to get your village JSON",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colorScheme.primary
                        )
                        Text(
                            text = "In Clash of Clans, open Settings → More Settings → scroll down to Data Export and tap Copy to Clipboard.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = nameText,
                    onValueChange = { if (it.length <= 30) nameText = it },
                    label = { Text("Village name") },
                    placeholder = {
                        Text(
                            text = parsedVillage?.username ?: defaultName,
                            color = colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = colorScheme.surfaceContainerLow,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.5f),
                        focusedLabelColor = colorScheme.primary,
                        unfocusedLabelColor = colorScheme.onSurfaceVariant,
                        cursorColor = colorScheme.primary
                    )
                )

                if (parsedVillage != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.5.dp, ClashGreen)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(ClashGreenBright)
                                    )
                                    Text(
                                        text = "Valid Export Detected",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (clashColors.isDark) ClashGreenBright else Color(0xFF2E6B08)
                                    )
                                }
                                Text(
                                    text = if (showRawJson) "Hide raw" else "Change",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = clashColors.linkColor
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .clickable {
                                            if (showRawJson) {
                                                showRawJson = false
                                            } else {
                                                jsonText = ""
                                                errorMsg = null
                                            }
                                        }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }

                            val builderCount = parsedVillage.totalHomeBuilders
                            val activeCount = parsedVillage.allTrackedUpgrades.size
                            val builderText = "$builderCount Builder" + if (builderCount == 1) "" else "s"
                            val upgradeText = "$activeCount Active Upgrade" + if (activeCount == 1) "" else "s"
                            val summary = "${parsedVillage.tag} • TH ${parsedVillage.townHallLevel} • $builderText • $upgradeText"

                            Text(
                                text = summary,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                ),
                                color = clashColors.primaryText
                            )
                        }
                    }

                    if (showRawJson) {
                        OutlinedTextField(
                            value = jsonText,
                            onValueChange = {
                                jsonText = it
                                errorMsg = null
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = colorScheme.onSurface
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = colorScheme.surfaceContainerLow,
                                focusedBorderColor = colorScheme.primary,
                                unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.5f),
                                cursorColor = colorScheme.primary
                            )
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Village export JSON",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colorScheme.onSurface
                        )
                        ClashBevelButton(
                            text = "Paste Clipboard",
                            onClick = {
                                val clip = readClipboardText()
                                if (!clip.isNullOrBlank()) {
                                    jsonText = clip
                                    errorMsg = null
                                } else {
                                    errorMsg = "Clipboard is empty"
                                }
                            },
                            style = ClashButtonStyle.BLUE,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    if (jsonText.isBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val clip = readClipboardText()
                                    if (!clip.isNullOrBlank()) {
                                        jsonText = clip
                                        errorMsg = null
                                    } else {
                                        errorMsg = "Clipboard is empty"
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp, horizontal = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Tap to paste from clipboard",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary
                                )
                                Text(
                                    text = "Export will be verified & summarized automatically",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = jsonText,
                            onValueChange = {
                                jsonText = it
                                errorMsg = null
                            },
                            placeholder = {
                                Text(
                                    text = """{"tag": "#...", "timestamp": 1730000000, ...}""",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            },
                            isError = errorMsg != null || parsedResult is ParseResult.Error,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp),
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = colorScheme.onSurface
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = colorScheme.surfaceContainerLow,
                                errorContainerColor = colorScheme.surfaceContainerLow,
                                focusedBorderColor = colorScheme.primary,
                                unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.5f),
                                errorBorderColor = colorScheme.error,
                                cursorColor = colorScheme.primary
                            )
                        )
                    }
                }

                val effectiveError = errorMsg ?: (parsedResult as? ParseResult.Error)?.message
                if (effectiveError != null) {
                    Text(
                        text = effectiveError,
                        color = colorScheme.error,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClashBevelButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        style = ClashButtonStyle.NEUTRAL
                    )
                    ClashBevelButton(
                        text = "Add Village",
                        onClick = {
                            val effectiveJson = if (jsonText.isBlank()) {
                                readClipboardText().orEmpty().also {
                                    if (it.isNotBlank()) jsonText = it
                                }
                            } else {
                                jsonText
                            }
                            val err = onSave(nameText.ifBlank { parsedVillage?.username ?: defaultName }, effectiveJson)
                            if (err != null) {
                                errorMsg = err
                            }
                        },
                        style = ClashButtonStyle.GREEN
                    )
                }
            }
        }
    }
}

@Composable
fun VillageNameDialog(
    title: String,
    initialName: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    message: String? = null,
    dismissText: String = "Cancel",
    maxLength: Int = 30
) {
    val colorScheme = MaterialTheme.colorScheme
    val focusRequester = remember { FocusRequester() }

    var field by remember {
        mutableStateOf(TextFieldValue(initialName, TextRange(0, initialName.length)))
    }
    val canConfirm = field.text.isNotBlank()

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ClashPanelCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp),
            headerTitle = title,
            headerColor = PanelHeaderStone
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (message != null) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurface
                    )
                }

                OutlinedTextField(
                    value = field,
                    onValueChange = { if (it.text.length <= maxLength) field = it },
                    label = { Text("Village name") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (canConfirm) onConfirm(field.text) }
                    ),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = colorScheme.surfaceContainerLow,
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outline.copy(alpha = 0.5f),
                        focusedLabelColor = colorScheme.primary,
                        unfocusedLabelColor = colorScheme.onSurfaceVariant,
                        cursorColor = colorScheme.primary
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClashBevelButton(
                        text = dismissText,
                        onClick = onDismiss,
                        style = ClashButtonStyle.NEUTRAL
                    )
                    ClashBevelButton(
                        text = confirmText,
                        onClick = { onConfirm(field.text) },
                        enabled = canConfirm,
                        style = ClashButtonStyle.GREEN
                    )
                }
            }
        }
    }
}

private const val SUPERCELL_FAN_POLICY_URL = "https://www.supercell.com/fan-content-policy"
private const val DEVELOPER_WEBSITE_URL = "https://asiradnan.com"

@Composable
fun AboutDialog(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    trackedDepartments: TrackedDepartments = TrackedDepartments(),
    onTrackedDepartmentsChanged: (TrackedDepartments) -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val clashColors = ClashTheme.colors
    val versionName = remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "2.2"
        } catch (_: Exception) {
            "2.2"
        }
    }

    fun openUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            // No browser installed
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ClashPanelCard(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp),
            headerTitle = "Settings",
            headerColor = PanelHeaderStone
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "COC Upgrade Tracker",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp
                        ),
                        color = clashColors.primaryText
                    )
                    Text(
                        text = "Version $versionName",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = clashColors.secondaryText
                    )
                }

                ClashEtchedDivider()

                // Theme selector using native Clash bevel buttons
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = clashColors.secondaryText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val isSelected = themeMode == mode
                            ClashBevelButton(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> "Auto"
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.DARK -> "Dark"
                                },
                                onClick = { onThemeModeSelected(mode) },
                                style = if (isSelected) ClashButtonStyle.GREEN else ClashButtonStyle.NEUTRAL,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Supercell (CoC) style ON / OFF department toggle rows
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Track Idle & Alerts",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = clashColors.secondaryText
                    )
                    Text(
                        text = "Turn off sections you don't want counted as idle or alerted.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp
                        ),
                        color = clashColors.secondaryText
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            ClashSettingToggleRow(
                                label = "Home Builders",
                                enabled = trackedDepartments.homeBuilders,
                                onToggle = {
                                    onTrackedDepartmentsChanged(
                                        trackedDepartments.copy(homeBuilders = !trackedDepartments.homeBuilders)
                                    )
                                }
                            )
                            ClashEtchedDivider()
                            ClashSettingToggleRow(
                                label = "Laboratory",
                                enabled = trackedDepartments.homeLab,
                                onToggle = {
                                    onTrackedDepartmentsChanged(
                                        trackedDepartments.copy(homeLab = !trackedDepartments.homeLab)
                                    )
                                }
                            )
                            ClashEtchedDivider()
                            ClashSettingToggleRow(
                                label = "Pet House",
                                enabled = trackedDepartments.petHouse,
                                onToggle = {
                                    onTrackedDepartmentsChanged(
                                        trackedDepartments.copy(petHouse = !trackedDepartments.petHouse)
                                    )
                                }
                            )
                            ClashEtchedDivider()
                            ClashSettingToggleRow(
                                label = "Builder Base",
                                enabled = trackedDepartments.builderBaseBuilders,
                                onToggle = {
                                    onTrackedDepartmentsChanged(
                                        trackedDepartments.copy(builderBaseBuilders = !trackedDepartments.builderBaseBuilders)
                                    )
                                }
                            )
                            ClashEtchedDivider()
                            ClashSettingToggleRow(
                                label = "Star Laboratory",
                                enabled = trackedDepartments.starLab,
                                onToggle = {
                                    onTrackedDepartmentsChanged(
                                        trackedDepartments.copy(starLab = !trackedDepartments.starLab)
                                    )
                                }
                            )
                        }
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { openUrl(DEVELOPER_WEBSITE_URL) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "DEVELOPER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = clashColors.secondaryText
                        )
                        Text(
                            text = "Asir Adnan",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 15.5.sp
                            ),
                            color = clashColors.linkColor
                        )
                    }
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { openUrl(SUPERCELL_FAN_POLICY_URL) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "DISCLAIMER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = clashColors.secondaryText
                        )
                        val disclaimerText = buildAnnotatedString {
                            append("This material is unofficial and is not endorsed by Supercell. For more information see Supercell's Fan Content Policy: ")
                            withStyle(
                                SpanStyle(
                                    color = clashColors.linkColor,
                                    fontWeight = FontWeight.ExtraBold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ) {
                                append("www.supercell.com/fan-content-policy")
                            }
                            append(".")
                        }
                        Text(
                            text = disclaimerText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 16.sp
                            ),
                            color = clashColors.primaryText
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClashBevelButton(
                        text = "Close",
                        onClick = onDismiss,
                        style = ClashButtonStyle.BLUE
                    )
                }
            }
        }
    }
}

@Composable
private fun ClashSettingToggleRow(
    label: String,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val clashColors = ClashTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.5.sp
            ),
            color = if (enabled) clashColors.primaryText else clashColors.secondaryText
        )
        ClashBevelButton(
            text = if (enabled) "ON" else "OFF",
            onClick = onToggle,
            style = if (enabled) ClashButtonStyle.GREEN else ClashButtonStyle.RED,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.width(68.dp)
        )
    }
}
