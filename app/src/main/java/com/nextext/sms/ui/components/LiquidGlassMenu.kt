package com.nextext.sms.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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

/** Matches the navigation capsule's corner language (30 dp capsule, 28 dp droplet). */
private val MenuCornerRadius = 22.dp
private val MenuShape = RoundedCornerShape(MenuCornerRadius)

/** Room around the pane so the bubble's overshoot never hits the popup window edge. */
private val MenuOvershoot = 18.dp

/** Which edge of the pane the bubble grows out of — the side the press landed on. */
enum class MenuOrigin { Start, End }

/**
 * The flyout every press-and-hold gesture opens, wearing the bottom capsule's glass: a
 * translucent frosted body, a milky white film, an accent bloom at the top edge and a bevel rim.
 *
 * The pop is a stretchy bubble: the pane's growing edge races out along the axis of the pop,
 * squashes a hair across it, and the spring settles both with a little overshoot. The transform
 * origin sits on the pressed edge (left for a received/left-aligned anchor, right for a sent one),
 * so the menu visibly grows *out of* the side that was held rather than out of its centre.
 *
 * A plain [Popup] is used instead of Material3's DropdownMenu because that one clips its content
 * to the surface and runs a fixed 0.8→1 scale, which would eat the overshoot. Owning the popup
 * also means the pane is painted edge to edge with no 8 dp content-padding seam.
 */
@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    origin: MenuOrigin = MenuOrigin.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!expanded) return

    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxPanelHeight = (screenHeight - 96.dp).coerceAtLeast(180.dp)

    val bodyTop = if (onLight) Color.White.copy(alpha = 0.95f) else Color(0xFF141821).copy(alpha = 0.90f)
    val bodyBottom = if (onLight) Color.White.copy(alpha = 0.90f) else Color(0xFF0A0D14).copy(alpha = 0.94f)
    val filmPeak = if (onLight) 0.32f else 0.10f
    val rimAlpha = if (onLight) 0.55f else 0.26f
    val rimInk = if (onLight) Color(0xFF0B0F14) else Color.White
    val glowAlpha = if (onLight) 0.16f else 0.22f

    // One clock drives the whole pop so the axes can never desynchronise.
    val stretch = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        stretch.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.42f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    Popup(
        popupPositionProvider = remember(offset, origin, layoutDirection) {
            GlassMenuPositionProvider(
                offset = offset,
                origin = origin,
                overshootPx = with(density) { MenuOvershoot.roundToPx() },
                density = density,
                layoutDirection = layoutDirection
            )
        },
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        Box(modifier = Modifier.padding(MenuOvershoot)) {
            Box(
                modifier = modifier
                    .graphicsLayer {
                        val p = stretch.value
                        transformOrigin = TransformOrigin(
                            if (origin == MenuOrigin.End) 1f else 0f,
                            0.5f
                        )
                        // Stretchy bubble: the leading edge races out along the pop axis while
                        // the pane thins across it, then the spring overshoots and settles.
                        scaleX = 0.58f + 0.42f * p
                        scaleY = 0.90f + 0.10f * p
                        alpha = (p * 2.4f).coerceIn(0f, 1f)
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
                        // 2. Accent light pooling at the top edge, like the capsule's droplet.
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = glowAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, 0f),
                                radius = maxOf(size.width, size.height) * 0.9f
                            ),
                            size = size,
                            cornerRadius = corner
                        )
                        // 3. Milky film fading down the pane (the capsule's `uFrost` wash).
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
                        // 4. Double-band bevel rim: hairline on top, reflection underneath.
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
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

/**
 * Places the pane under the pressed element, aligned to the same edge it grew from, flipping
 * above the anchor when there is no room below. The returned offset is in window coordinates for
 * the whole popup, so the trailing overshoot margin is subtracted back out.
 */
private class GlassMenuPositionProvider(
    private val offset: DpOffset,
    private val origin: MenuOrigin,
    private val overshootPx: Int,
    private val density: Density,
    private val layoutDirection: LayoutDirection
) : PopupPositionProvider {

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset {
        val panelWidth = (popupContentSize.width - overshootPx * 2).coerceAtLeast(0)
        val panelHeight = (popupContentSize.height - overshootPx * 2).coerceAtLeast(0)
        val gap = with(density) { 6.dp.roundToPx() }
        val edgeInset = with(density) { 8.dp.roundToPx() }
        val offsetY = with(density) { offset.y.roundToPx() }
        val offsetX = with(density) {
            (if (layoutDirection == LayoutDirection.Ltr) offset.x else -offset.x).roundToPx()
        }

        // Horizontal: the pane's pressed-side edge sits on the anchor's same edge.
        val anchorEdgeX = if (origin == MenuOrigin.End) anchorBounds.right else anchorBounds.left
        val preferredLeft = if (origin == MenuOrigin.End) anchorEdgeX - panelWidth else anchorEdgeX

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

        return IntOffset(panelLeft - overshootPx, panelTop - overshootPx)
    }
}
