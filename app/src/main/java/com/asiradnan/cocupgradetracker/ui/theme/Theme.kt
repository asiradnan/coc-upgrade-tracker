package com.asiradnan.cocupgradetracker.ui.theme

import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import com.asiradnan.cocupgradetracker.data.repository.ThemeMode

@Immutable
data class ClashColors(
    val isDark: Boolean,
    val cardFace: Color,
    val cardLip: Color,
    val cardDragFace: Color,
    val cardDragLip: Color,
    val cardBorder: Color,
    val cardTopHighlight: Color,
    val panelBody: Color,
    val panelBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val subtleChipBackground: Color,
    val subtleChipBorder: Color,
    val dividerShadow: Color,
    val dividerHighlight: Color,
    val linkColor: Color,
    val dragHandleBar: Color,
    val dragHandleHighlight: Color,
    val pagerDotInactive: Color,
    val snackbarBackground: Color,
    val snackbarBorder: Color
)

private val LightClashColors = ClashColors(
    isDark = false,
    cardFace = LightCardFace,
    cardLip = LightCardLip,
    cardDragFace = LightCardDragFace,
    cardDragLip = LightCardDragLip,
    cardBorder = ClashInkOutline,
    cardTopHighlight = Color(0x4DFFFFFF),
    panelBody = LightPanelBody,
    panelBorder = LightPanelBorder,
    primaryText = Color(0xFF261D15),
    secondaryText = Color(0xFF6B6256),
    subtleChipBackground = Color(0xFFEBE7DF),
    subtleChipBorder = Color(0xFFCFC8BA),
    dividerShadow = MenuDivider,
    dividerHighlight = MenuDividerHighlight,
    linkColor = Color(0xFF1F74CC),
    dragHandleBar = Color(0xFF9E978C),
    dragHandleHighlight = Color(0xFFDCD6CC),
    pagerDotInactive = Color(0x47261D15),
    snackbarBackground = Color(0xFF2C231B),
    snackbarBorder = Color(0xFF140F0B)
)

private val DarkClashColors = ClashColors(
    isDark = true,
    cardFace = NightCardFace,
    cardLip = NightCardLip,
    cardDragFace = NightCardDragFace,
    cardDragLip = NightCardDragLip,
    cardBorder = Color(0xFF120F0C),
    cardTopHighlight = Color(0x1EFFFFFF),
    panelBody = NightPanelBody,
    panelBorder = NightPanelBorder,
    primaryText = NightText,
    secondaryText = NightCaptionText,
    subtleChipBackground = Color(0xFF26211D),
    subtleChipBorder = Color(0xFF4C4339),
    dividerShadow = NightDivider,
    dividerHighlight = NightDividerHighlight,
    linkColor = ClashBlueBright,
    dragHandleBar = Color(0xFF9C9184),
    dragHandleHighlight = Color(0xFFC4B9AC),
    pagerDotInactive = Color(0x55F3EFE8),
    snackbarBackground = Color(0xFF362F28),
    snackbarBorder = Color(0xFF120F0C)
)

val LocalClashColors = staticCompositionLocalOf { LightClashColors }

object ClashTheme {
    val colors: ClashColors
        @Composable get() = LocalClashColors.current
}

private val ClashDaylightColorScheme = lightColorScheme(
    primary = ClashGold,
    onPrimary = OnClashGold,
    primaryContainer = ClashGoldContainer,
    onPrimaryContainer = OnClashGoldContainer,
    secondary = ElixirPurple,
    onSecondary = OnElixirPurple,
    secondaryContainer = ElixirContainer,
    onSecondaryContainer = OnElixirContainer,
    tertiary = ClashGreen,
    onTertiary = OnClashGreen,
    tertiaryContainer = ClashGreenContainer,
    onTertiaryContainer = OnClashGreenContainer,
    error = ClashRed,
    onError = OnClashRed,
    errorContainer = ClashRedContainer,
    onErrorContainer = OnClashRedContainer,
    background = MenuBackground,
    onBackground = MenuText,
    surface = MenuSurface,
    onSurface = MenuText,
    surfaceVariant = MenuSurfaceVariant,
    onSurfaceVariant = MenuCaptionText,
    surfaceContainerLowest = SlateSurfaceLowest,
    surfaceContainerLow = MenuSurfaceLow,
    surfaceContainer = MenuSurface,
    surfaceContainerHigh = MenuSurfaceVariant,
    surfaceContainerHighest = MenuSurfaceHighest,
    outline = MenuOutline,
    outlineVariant = MenuDivider
)

private val ClashNightVillageColorScheme = darkColorScheme(
    primary = ClashGoldBright,
    onPrimary = OnClashGold,
    primaryContainer = Color(0xFF5A3B08),
    onPrimaryContainer = Color(0xFFFFE5A6),
    secondary = Color(0xFFE362C0),
    onSecondary = Color(0xFF2D0420),
    secondaryContainer = Color(0xFF571746),
    onSecondaryContainer = Color(0xFFFFD8F2),
    tertiary = ClashGreenBright,
    onTertiary = Color(0xFF143602),
    tertiaryContainer = Color(0xFF234D0A),
    onTertiaryContainer = Color(0xFFD4F8BD),
    error = ClashRedSoft,
    onError = Color(0xFF3E0804),
    errorContainer = Color(0xFF66140E),
    onErrorContainer = Color(0xFFFFDAD6),
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightCaptionText,
    surfaceContainerLowest = NightSurfaceLowest,
    surfaceContainerLow = NightSurfaceLow,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceVariant,
    surfaceContainerHighest = NightSurfaceHighest,
    outline = NightOutline,
    outlineVariant = NightDividerHighlight
)

@Composable
fun COCUpgradeTrackerTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? ComponentActivity ?: return@SideEffect
            val barStyle = if (isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
            activity.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle
            )
        }
    }

    val colorScheme = if (isDark) ClashNightVillageColorScheme else ClashDaylightColorScheme
    val clashColors = if (isDark) DarkClashColors else LightClashColors

    CompositionLocalProvider(LocalClashColors provides clashColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
