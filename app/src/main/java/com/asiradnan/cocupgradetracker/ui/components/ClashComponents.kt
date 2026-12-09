package com.asiradnan.cocupgradetracker.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.asiradnan.cocupgradetracker.R
import com.asiradnan.cocupgradetracker.ui.theme.ButtonBlueBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonBlueGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonBlueGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonBlueLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonBlueTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonDisabledBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonDisabledLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonDisabledTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonGoldBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonGoldGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonGoldGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonGoldLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonGoldTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonLimeBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonLimeGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonLimeGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonLimeLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonLimeTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralDarkBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralDarkGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralDarkGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralDarkLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralDarkTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonNeutralTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonRedBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonRedGlossBottom
import com.asiradnan.cocupgradetracker.ui.theme.ButtonRedGlossTop
import com.asiradnan.cocupgradetracker.ui.theme.ButtonRedLip
import com.asiradnan.cocupgradetracker.ui.theme.ButtonRedTop
import com.asiradnan.cocupgradetracker.ui.theme.ClashGoldBright
import com.asiradnan.cocupgradetracker.ui.theme.ClashInkOutline
import com.asiradnan.cocupgradetracker.ui.theme.ClashTheme
import com.asiradnan.cocupgradetracker.ui.theme.OnButtonDisabled
import com.asiradnan.cocupgradetracker.ui.theme.OnButtonNeutral
import com.asiradnan.cocupgradetracker.ui.theme.OnButtonNeutralDark
import com.asiradnan.cocupgradetracker.ui.theme.PanelHeaderStone

enum class ClashButtonStyle {
    GREEN,
    BLUE,
    GOLD,
    RED,
    NEUTRAL
}

private data class BevelPalette(
    val glossTop: Color,
    val glossBottom: Color,
    val topGradient: Color,
    val bottomGradient: Color,
    val bottomLip: Color,
    val border: Color = ClashInkOutline,
    val contentColor: Color = Color.White,
    val useDarkShadow: Boolean = true
)

private fun ClashButtonStyle.toPalette(isDark: Boolean): BevelPalette = when (this) {
    ClashButtonStyle.GREEN -> BevelPalette(
        glossTop = ButtonLimeGlossTop,
        glossBottom = ButtonLimeGlossBottom,
        topGradient = ButtonLimeTop,
        bottomGradient = ButtonLimeBottom,
        bottomLip = ButtonLimeLip
    )
    ClashButtonStyle.BLUE -> BevelPalette(
        glossTop = ButtonBlueGlossTop,
        glossBottom = ButtonBlueGlossBottom,
        topGradient = ButtonBlueTop,
        bottomGradient = ButtonBlueBottom,
        bottomLip = ButtonBlueLip
    )
    ClashButtonStyle.GOLD -> BevelPalette(
        glossTop = ButtonGoldGlossTop,
        glossBottom = ButtonGoldGlossBottom,
        topGradient = ButtonGoldTop,
        bottomGradient = ButtonGoldBottom,
        bottomLip = ButtonGoldLip
    )
    ClashButtonStyle.RED -> BevelPalette(
        glossTop = ButtonRedGlossTop,
        glossBottom = ButtonRedGlossBottom,
        topGradient = ButtonRedTop,
        bottomGradient = ButtonRedBottom,
        bottomLip = ButtonRedLip
    )
    ClashButtonStyle.NEUTRAL -> if (isDark) {
        BevelPalette(
            glossTop = ButtonNeutralDarkGlossTop,
            glossBottom = ButtonNeutralDarkGlossBottom,
            topGradient = ButtonNeutralDarkTop,
            bottomGradient = ButtonNeutralDarkBottom,
            bottomLip = ButtonNeutralDarkLip,
            border = Color(0xFF0C0E14),
            contentColor = OnButtonNeutralDark,
            useDarkShadow = false
        )
    } else {
        BevelPalette(
            glossTop = ButtonNeutralGlossTop,
            glossBottom = ButtonNeutralGlossBottom,
            topGradient = ButtonNeutralTop,
            bottomGradient = ButtonNeutralBottom,
            bottomLip = ButtonNeutralLip,
            contentColor = OnButtonNeutral,
            useDarkShadow = false
        )
    }
}

private val DisabledBevelPalette = BevelPalette(
    glossTop = ButtonDisabledTop,
    glossBottom = ButtonDisabledTop,
    topGradient = ButtonDisabledTop,
    bottomGradient = ButtonDisabledBottom,
    bottomLip = ButtonDisabledLip,
    contentColor = OnButtonDisabled,
    useDarkShadow = false
)

private val PressSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessHigh
)

/**
 * Clash-style text: colored fill with dark outline and subtle downward shadow.
 * The background stroked layer is excluded from TalkBack semantics so screen readers
 * announce the text once.
 */
@Composable
fun ClashOutlinedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: Color = Color.White,
    outlineColor: Color = ClashInkOutline,
    outlineWidth: Dp = Dp.Unspecified,
    dropShadow: Boolean = true,
    shadowOffset: Dp = 0.6.dp,
    shadowAlpha: Float = 0.28f,
    shadowBlurRadius: Dp = 0.6.dp,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    textAlign: TextAlign? = null
) {
    val density = LocalDensity.current
    val (strokeWidthPx, extrudedShadow) = with(density) {
        val visibleOutlinePx = if (outlineWidth.isSpecified) {
            outlineWidth.toPx()
        } else {
            val fontSize = if (style.fontSize.isSpecified) style.fontSize else 14.sp
            (fontSize.toPx() * 0.09f).coerceIn(1.0.dp.toPx(), 1.8.dp.toPx())
        }
        val shadow = Shadow(
            color = outlineColor.copy(alpha = shadowAlpha),
            offset = Offset(0f, shadowOffset.toPx()),
            blurRadius = shadowBlurRadius.toPx()
        )
        (visibleOutlinePx * 2f) to shadow
    }

    Box(modifier = modifier, propagateMinConstraints = true) {
        Text(
            text = text,
            modifier = Modifier.clearAndSetSemantics {},
            style = style.copy(
                drawStyle = Stroke(
                    width = strokeWidthPx,
                    join = StrokeJoin.Round,
                    cap = StrokeCap.Round
                ),
                shadow = if (dropShadow) extrudedShadow else null
            ),
            color = outlineColor,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign
        )
        Text(
            text = text,
            style = style.copy(drawStyle = Fill, shadow = null),
            color = color,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign
        )
    }
}

@Composable
fun ClashEtchedDivider(
    modifier: Modifier = Modifier
) {
    val clashColors = ClashTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(clashColors.dividerShadow)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(clashColors.dividerHighlight)
        )
    }
}

private fun Modifier.clashBevelBackground(
    palette: BevelPalette,
    isPressed: Boolean,
    enabled: Boolean,
    cornerRadiusDp: Dp = 10.dp,
    showGlossPill: Boolean = true,
    shadowOffsetDp: Dp = 1.5.dp,
    shadowAlpha: Float = 0.16f
): Modifier = this.drawWithContent {
    val cornerPx = cornerRadiusDp.toPx()
    val strokePx = 2.dp.toPx()
    val halfStroke = strokePx / 2f
    val lipPx = if (isPressed || !enabled) 1.5.dp.toPx() else 3.5.dp.toPx()

    if (!isPressed) {
        drawRoundRect(
            color = Color.Black.copy(alpha = shadowAlpha),
            topLeft = Offset(0f, shadowOffsetDp.toPx()),
            size = size,
            cornerRadius = CornerRadius(cornerPx, cornerPx)
        )
    }

    drawRoundRect(
        color = palette.bottomLip,
        topLeft = Offset(halfStroke, halfStroke),
        size = Size(size.width - strokePx, size.height - strokePx),
        cornerRadius = CornerRadius(cornerPx, cornerPx)
    )

    val bodyHeight = (size.height - strokePx - lipPx).coerceAtLeast(0f)
    val bodyCorner = (cornerPx - halfStroke).coerceAtLeast(2f)
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(palette.topGradient, palette.bottomGradient),
            startY = halfStroke,
            endY = halfStroke + bodyHeight
        ),
        topLeft = Offset(halfStroke, halfStroke),
        size = Size(size.width - strokePx, bodyHeight),
        cornerRadius = CornerRadius(bodyCorner, bodyCorner)
    )

    if (enabled && bodyHeight > 4f) {
        if (showGlossPill) {
            val glossInsetX = 3.5.dp.toPx()
            val glossInsetTop = 2.5.dp.toPx()
            val glossWidth = (size.width - strokePx - glossInsetX * 2f).coerceAtLeast(0f)
            val glossHeight = (bodyHeight * 0.46f).coerceAtLeast(0f)
            val glossCorner = (bodyCorner - 2.dp.toPx()).coerceAtLeast(2f)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.glossTop, palette.glossBottom),
                    startY = halfStroke + glossInsetTop,
                    endY = halfStroke + glossInsetTop + glossHeight
                ),
                topLeft = Offset(halfStroke + glossInsetX, halfStroke + glossInsetTop),
                size = Size(glossWidth, glossHeight),
                cornerRadius = CornerRadius(glossCorner, glossCorner)
            )
        } else {
            val highlightHeight = 3.dp.toPx().coerceAtMost(bodyHeight * 0.25f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    startY = halfStroke,
                    endY = halfStroke + highlightHeight
                ),
                topLeft = Offset(halfStroke, halfStroke),
                size = Size(size.width - strokePx, highlightHeight),
                cornerRadius = CornerRadius(bodyCorner, bodyCorner)
            )
        }
    }

    drawRoundRect(
        color = palette.border,
        topLeft = Offset(halfStroke, halfStroke),
        size = Size(size.width - strokePx, size.height - strokePx),
        cornerRadius = CornerRadius(cornerPx, cornerPx),
        style = Stroke(width = strokePx)
    )

    drawContent()
}

@Composable
fun ClashBevelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ClashButtonStyle = ClashButtonStyle.GREEN,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 9.dp)
) {
    val isDark = ClashTheme.colors.isDark
    val palette = if (enabled) style.toPalette(isDark) else DisabledBevelPalette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val shape = RoundedCornerShape(10.dp)

    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = PressSpring,
        label = "bevelButtonPress"
    )
    val pressOffsetPx = with(density) { 2.dp.toPx() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer {
                translationY = pressFraction * pressOffsetPx
                val scale = 1f - (pressFraction * 0.02f)
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clashBevelBackground(
                palette = palette,
                isPressed = isPressed,
                enabled = enabled,
                cornerRadiusDp = 10.dp
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(bottom = 2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = palette.contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (palette.useDarkShadow) {
                ClashOutlinedText(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ClashBevelIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ClashButtonStyle = ClashButtonStyle.BLUE,
    enabled: Boolean = true,
    buttonSize: Dp = 40.dp
) {
    val isDark = ClashTheme.colors.isDark
    val palette = if (enabled) style.toPalette(isDark) else DisabledBevelPalette
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val shape = RoundedCornerShape(10.dp)

    val pressFraction by animateFloatAsState(
        targetValue = if (isPressed && enabled) 1f else 0f,
        animationSpec = PressSpring,
        label = "bevelIconPress"
    )
    val pressOffsetPx = with(density) { 2.dp.toPx() }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(buttonSize)
            .graphicsLayer {
                translationY = pressFraction * pressOffsetPx
                val scale = 1f - (pressFraction * 0.03f)
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clashBevelBackground(
                palette = palette,
                isPressed = isPressed,
                enabled = enabled,
                cornerRadiusDp = 10.dp,
                showGlossPill = false,
                shadowOffsetDp = 1.0.dp,
                shadowAlpha = 0.12f
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(bottom = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0x4D000000),
            modifier = Modifier
                .size(20.dp)
                .padding(top = 1.dp)
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = palette.contentColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClashBevelCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    backgroundColor: Color = ClashTheme.colors.cardFace,
    bottomLipColor: Color = ClashTheme.colors.cardLip,
    borderColor: Color = ClashTheme.colors.cardBorder,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable RowScope.() -> Unit
) {
    val clashColors = ClashTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val actualPressed = enabled && isPressed
    val pressFraction by animateFloatAsState(
        targetValue = if (actualPressed) 1f else 0f,
        animationSpec = PressSpring,
        label = "bevelCardPress"
    )
    val pressOffsetPx = with(density) { 2.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationY = pressFraction * pressOffsetPx
            }
            .clip(shape)
            .drawWithContent {
                val cornerPx = 12.dp.toPx()
                val strokePx = 2.dp.toPx()
                val halfStroke = strokePx / 2f
                val lipPx = if (actualPressed) 1.5.dp.toPx() else 3.5.dp.toPx()

                if (!actualPressed) {
                    drawRoundRect(
                        color = Color(0x22000000),
                        topLeft = Offset(0f, 2.dp.toPx()),
                        size = size,
                        cornerRadius = CornerRadius(cornerPx, cornerPx)
                    )
                }

                drawRoundRect(
                    color = bottomLipColor,
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(cornerPx, cornerPx)
                )

                val bodyHeight = (size.height - strokePx - lipPx).coerceAtLeast(0f)
                val bodyCorner = (cornerPx - halfStroke).coerceAtLeast(2f)
                drawRoundRect(
                    color = backgroundColor,
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokePx, bodyHeight),
                    cornerRadius = CornerRadius(bodyCorner, bodyCorner)
                )

                if (bodyHeight > 4f) {
                    drawRoundRect(
                        color = clashColors.cardTopHighlight,
                        topLeft = Offset(halfStroke + 2.dp.toPx(), halfStroke + 1.dp.toPx()),
                        size = Size((size.width - strokePx - 4.dp.toPx()).coerceAtLeast(0f), 2.5.dp.toPx()),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                    )
                }

                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = strokePx)
                )

                drawContent()
            }
            .then(
                if (enabled) {
                    Modifier.combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick,
                        onLongClick = onLongClick?.let { longAction ->
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                longAction()
                            }
                        }
                    )
                } else {
                    Modifier
                }
            )
            .padding(bottom = 3.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun ClashPanelCard(
    modifier: Modifier = Modifier,
    headerTitle: String? = null,
    headerColor: Color = PanelHeaderStone,
    headerTrailingContent: (@Composable RowScope.() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = ClashTheme.colors.cardBorder,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (headerTitle != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    headerColor,
                                    headerColor.copy(
                                        red = (headerColor.red * 0.85f).coerceIn(0f, 1f),
                                        green = (headerColor.green * 0.85f).coerceIn(0f, 1f),
                                        blue = (headerColor.blue * 0.85f).coerceIn(0f, 1f)
                                    )
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ClashOutlinedText(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        outlineWidth = 1.2.dp,
                        shadowOffset = 0.6.dp,
                        shadowAlpha = 0.28f,
                        shadowBlurRadius = 0.6.dp
                    )
                    if (headerTrailingContent != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            content = headerTrailingContent
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                        .background(borderColor)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun ClashCrestBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
    shadowText: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor,
        border = BorderStroke(1.2.dp, borderColor)
    ) {
        if (shadowText) {
            ClashOutlinedText(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = contentColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }
    }
}

fun getTownHallDrawableRes(townHallLevel: Int): Int {
    return when (townHallLevel.coerceIn(1, 19)) {
        1 -> R.drawable.th_1
        2 -> R.drawable.th_2
        3 -> R.drawable.th_3
        4 -> R.drawable.th_4
        5 -> R.drawable.th_5
        6 -> R.drawable.th_6
        7 -> R.drawable.th_7
        8 -> R.drawable.th_8
        9 -> R.drawable.th_9
        10 -> R.drawable.th_10
        11 -> R.drawable.th_11
        12 -> R.drawable.th_12
        13 -> R.drawable.th_13
        14 -> R.drawable.th_14
        15 -> R.drawable.th_15
        16 -> R.drawable.th_16
        17 -> R.drawable.th_17
        18 -> R.drawable.th_18
        19 -> R.drawable.th_19
        else -> R.drawable.th_1
    }
}

@Composable
fun ClashTownHallImage(
    townHallLevel: Int,
    modifier: Modifier = Modifier,
    contentDescription: String? = "Town Hall $townHallLevel"
) {
    Image(
        painter = painterResource(getTownHallDrawableRes(townHallLevel)),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

@Composable
fun ClashStopwatchIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w * 0.5f, h * 0.54f)
        val radius = w * 0.38f

        drawCircle(
            color = Color(0xFF1A120B),
            radius = w * 0.12f,
            center = Offset(w * 0.5f, h * 0.13f)
        )
        drawCircle(
            color = Color(0xFFF5B82E),
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.13f)
        )

        drawCircle(
            color = Color(0xFF1A120B),
            radius = radius + 2.dp.toPx(),
            center = center
        )

        drawCircle(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFDF70), Color(0xFFD98A16)),
                startY = center.y - radius,
                endY = center.y + radius
            ),
            radius = radius,
            center = center
        )

        val faceRadius = radius * 0.76f
        drawCircle(
            color = Color(0xFFFCF2D9),
            radius = faceRadius,
            center = center
        )

        drawCircle(
            color = Color(0xFFB87914),
            radius = faceRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        drawLine(
            color = Color(0xFF2B1E14),
            start = center,
            end = Offset(center.x, center.y - faceRadius * 0.62f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF2B1E14),
            start = center,
            end = Offset(center.x - faceRadius * 0.4f, center.y + faceRadius * 0.25f),
            strokeWidth = 1.8.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawCircle(
            color = Color(0xFF2B1E14),
            radius = 1.6.dp.toPx(),
            center = center
        )
    }
}

enum class ClashCapsuleFillStyle {
    GREEN,
    ELIXIR,
    GOLD,
    BLUE,
    TEAL
}

@Composable
fun ClashUpgradeCapsuleBar(
    titleText: String,
    rightText: String,
    progress: Float,
    modifier: Modifier = Modifier,
    rightPrefixText: String? = null,
    isActive: Boolean = true,
    showStopwatch: Boolean = isActive,
    fillStyle: ClashCapsuleFillStyle = ClashCapsuleFillStyle.GREEN,
    titleColor: Color = Color.White,
    rightTextColor: Color = Color.White,
    height: Dp = 36.dp
) {
    val shape = RoundedCornerShape(8.dp)
    val targetProgress = if (isActive) progress.coerceIn(0.04f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "capsuleProgress"
    )

    val topFillColors = when (fillStyle) {
        ClashCapsuleFillStyle.GREEN -> listOf(Color(0xFF84F040), Color(0xFF6CD62B))
        ClashCapsuleFillStyle.ELIXIR -> listOf(Color(0xFFF564E8), Color(0xFFDE42CF))
        ClashCapsuleFillStyle.GOLD -> listOf(Color(0xFFFFDD44), Color(0xFFFFAE19))
        ClashCapsuleFillStyle.BLUE -> listOf(Color(0xFF66C8FF), Color(0xFF269DFF))
        ClashCapsuleFillStyle.TEAL -> listOf(Color(0xFF4CE4D4), Color(0xFF20B8AE))
    }
    val bottomFillColors = when (fillStyle) {
        ClashCapsuleFillStyle.GREEN -> listOf(Color(0xFF4EB31B), Color(0xFF3D9412))
        ClashCapsuleFillStyle.ELIXIR -> listOf(Color(0xFFB825AB), Color(0xFF8F1484))
        ClashCapsuleFillStyle.GOLD -> listOf(Color(0xFFE59412), Color(0xFFB86E00))
        ClashCapsuleFillStyle.BLUE -> listOf(Color(0xFF1976D2), Color(0xFF0F56A4))
        ClashCapsuleFillStyle.TEAL -> listOf(Color(0xFF138F89), Color(0xFF0D6E6B))
    }
    val edgeHighlightColor = when (fillStyle) {
        ClashCapsuleFillStyle.GREEN -> Color(0x66B8FF5C)
        ClashCapsuleFillStyle.ELIXIR -> Color(0x66FF99F6)
        ClashCapsuleFillStyle.GOLD -> Color(0x66FFF199)
        ClashCapsuleFillStyle.BLUE -> Color(0x66A6E3FF)
        ClashCapsuleFillStyle.TEAL -> Color(0x669CFBF0)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .border(2.dp, Color(0xFF17110C), shape)
            .padding(2.dp)
            .clip(RoundedCornerShape(6.dp))
    ) {
        // Recessed espresso track
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f)
                    .background(Color(0xFF3B2B20))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f)
                    .background(Color(0xFF4F3B2D))
            )
        }

        // Glossy Clash progress fill
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.46f)
                            .background(Brush.verticalGradient(topFillColors))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.54f)
                            .background(Brush.verticalGradient(bottomFillColors))
                    )
                }

                if (animatedProgress < 0.99f) {
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .fillMaxHeight()
                            .background(edgeHighlightColor)
                            .align(Alignment.CenterEnd)
                    )
                }
            }
        }

        // Clean in-game overlaid text + pocket watch icon
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ClashOutlinedText(
                text = titleText,
                style = MaterialTheme.typography.titleSmall,
                color = titleColor,
                outlineWidth = 1.1.dp,
                shadowOffset = 0.5.dp,
                shadowAlpha = 0.28f,
                shadowBlurRadius = 0.5.dp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!rightPrefixText.isNullOrBlank()) {
                        ClashOutlinedText(
                            text = rightPrefixText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = rightTextColor.copy(alpha = 0.9f),
                            outlineWidth = 0.9.dp,
                            shadowOffset = 0.4.dp,
                            shadowAlpha = 0.28f,
                            shadowBlurRadius = 0.4.dp,
                            maxLines = 1,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                    ClashOutlinedText(
                        text = rightText,
                        style = MaterialTheme.typography.titleSmall,
                        color = rightTextColor,
                        outlineWidth = 1.2.dp,
                        shadowOffset = 0.6.dp,
                        shadowAlpha = 0.35f,
                        shadowBlurRadius = 0.6.dp,
                        maxLines = 1
                    )
                }
                if (showStopwatch) {
                    ClashStopwatchIcon(size = 20.dp)
                }
            }
        }
    }
}

@Composable
fun ClashSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val clashColors = ClashTheme.colors
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    ) { data ->
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = clashColors.snackbarBackground,
            border = BorderStroke(2.dp, clashColors.snackbarBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = Color.White,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val actionLabel = data.visuals.actionLabel
                if (!actionLabel.isNullOrBlank()) {
                    Text(
                        text = actionLabel.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = ClashGoldBright,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { data.performAction() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
