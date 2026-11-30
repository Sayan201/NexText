package com.nextext.sms.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nextext.sms.data.preferences.MenuHandedness

/** Same corner language as the navigation capsule (30 dp capsule, 28 dp droplet). */
private val MenuCornerRadius = 22.dp
private val MenuShape = RoundedCornerShape(MenuCornerRadius)

/** Menus stay narrow: they are a flyout, not a sheet. */
private val MenuMaxWidth = 300.dp

/** Set once at the app root from the saved preference; menus read it, callers never pass it. */
val LocalMenuHandedness = compositionLocalOf { MenuHandedness.RIGHT }

/**
 * The flyout every press-and-hold gesture opens, wearing the same neutral liquid glass as the
 * navigation capsule: a translucent frosted body, a milky film down the pane and a bevel rim.
 * No accent tint — the capsule has none, so the menu has none.
 *
 * Behaviour matches the pre-1.6.10-dev.4 flyout: a plain Material-style pop (0.8 → 1 over 140 ms)
 * anchored to the pressed element, sized to its content instead of stretching across the screen.
 * The only change is the side: [LocalMenuHandedness] decides whether the pane aligns its right
 * edge (right-handed, the default) or its left edge to the anchor, so a left-handed thumb gets a
 * menu that opens toward the side it can reach.
 *
 * A [Popup] is used instead of Material3's DropdownMenu because the glass body is painted edge to
 * edge by this composable; DropdownMenu would put an 8 dp content-padding seam inside the pane.
 */
@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val handedness = LocalMenuHandedness.current
    val alignEnd = handedness == MenuHandedness.RIGHT

    // Keep the popup composed through its exit animation instead of vanishing on expand = false.
    var visible by remember { mutableStateOf(expanded) }
    val progress = remember { Animatable(if (expanded) 0f else 1f) }
    LaunchedEffect(expanded) {
        if (expanded) {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 140, easing = FastOutSlowInEasing))
        } else if (visible) {
            progress.animateTo(0f, tween(durationMillis = 90, easing = FastOutLinearInEasing))
            visible = false
        }
    }
    if (!visible) return

    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val configuration = LocalConfiguration.current
    val maxPanelHeight = (configuration.screenHeightDp.dp - 96.dp).coerceAtLeast(180.dp)
    val maxPanelWidth = (configuration.screenWidthDp.dp - 32.dp)
        .coerceAtMost(MenuMaxWidth)
        .coerceAtLeast(140.dp)

    val bodyTop = if (onLight) Color.White.copy(alpha = 0.95f) else Color(0xFF141821).copy(alpha = 0.88f)
    val bodyBottom = if (onLight) Color.White.copy(alpha = 0.90f) else Color(0xFF0A0D14).copy(alpha = 0.92f)
    val filmPeak = if (onLight) 0.32f else 0.10f
    val rimAlpha = if (onLight) 0.55f else 0.26f
    val rimInk = if (onLight) Color(0xFF0B0F14) else Color.White

    Popup(
        popupPositionProvider = remember(offset, alignEnd, layoutDirection) {
            GlassMenuPositionProvider(
                offset = offset,
                alignEnd = alignEnd,
                density = density,
                layoutDirection = layoutDirection
            )
        },
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        Box(
            modifier = modifier
                .widthIn(max = maxPanelWidth)
                .width(IntrinsicSize.Max)
                .graphicsLayer {
                    val p = progress.value
                    val scale = 0.80f + 0.20f * p
                    scaleX = scale
                    scaleY = scale
                    alpha = p
                    transformOrigin = TransformOrigin(if (alignEnd) 1f else 0f, 0f)
                }
                .clip(MenuShape)
                .drawBehind {
                    val corner = CornerRadius(MenuCornerRadius.toPx())

                    // 1. Frosted body.
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(bodyTop, bodyBottom),
                            startY = 0f,
                            endY = size.height
                        ),
                        size = size,
                        cornerRadius = corner
                    )
                    // 2. Milky film fading down the pane (the capsule's `uFrost` wash).
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            0f to Color.White.copy(alpha = filmPeak),
                            0.42f to Color.White.copy(alpha = filmPeak * 0.24f),
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        ),
                        size = size,
                        cornerRadius = corner
                    )
                    // 3. Double-band bevel rim: hairline on top, reflection underneath.
                    val inset = 0.5.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                rimInk.copy(alpha = rimAlpha),
                                rimInk.copy(alpha = rimAlpha * 0.14f),
                                rimInk.copy(alpha = rimAlpha * 0.58f)
                            ),
                            startY = 0f,
                            endY = size.height
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2f, size.height - inset * 2f),
                        cornerRadius = corner,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
        ) {
            CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
                Column(
                    modifier = Modifier
                        .heightIn(max = maxPanelHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 6.dp)
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * Places the pane under the pressed element, aligned to the handedness edge, flipping above the
 * anchor when there is no room below and clamping to an 8 dp window inset. The popup is content
 * sized, so no overshoot margin is needed: the entry scale only ever grows toward its final size.
 */
private class GlassMenuPositionProvider(
    private val offset: DpOffset,
    private val alignEnd: Boolean,
    private val density: Density,
    private val layoutDirection: LayoutDirection
) : PopupPositionProvider {

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val gap = with(density) { 4.dp.roundToPx() }
        val edgeInset = with(density) { 8.dp.roundToPx() }
        val offsetX = with(density) {
            (if (layoutDirection == LayoutDirection.Ltr) offset.x else -offset.x).roundToPx()
        }
        val offsetY = with(density) { offset.y.roundToPx() }

        val panelWidth = popupContentSize.width
        val panelHeight = popupContentSize.height

        // Horizontal: right-handed pins the pane's right edge to the anchor's right edge,
        // left-handed pins its left edge to the anchor's left edge.
        val anchorEdgeX = if (alignEnd) anchorBounds.right else anchorBounds.left
        val preferredLeft = if (alignEnd) anchorEdgeX - panelWidth else anchorEdgeX
        val minLeft = edgeInset
        val maxLeft = (windowSize.width - panelWidth - edgeInset).coerceAtLeast(minLeft)
        val panelLeft = (preferredLeft + offsetX).coerceIn(minLeft, maxLeft)

        // Vertical: under the anchor when it fits, above it otherwise.
        val below = anchorBounds.bottom + gap
        val above = anchorBounds.top - gap - panelHeight
        val fitsBelow = below + panelHeight <= windowSize.height - edgeInset
        val preferredTop = if (fitsBelow || above < edgeInset) below else above
        val maxTop = (windowSize.height - panelHeight - edgeInset).coerceAtLeast(edgeInset)
        val panelTop = (preferredTop + offsetY).coerceIn(edgeInset, maxTop)

        return IntOffset(panelLeft, panelTop)
    }
}
