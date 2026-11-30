package com.nextext.sms.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.nextext.sms.data.preferences.MenuHandedness
import kotlin.math.roundToInt

/** Menus stay narrow: they are a flyout, not a sheet. */
private val MenuMaxWidth = 300.dp

/** Window inset the panel never crosses. */
private val MenuEdgeInset = 10.dp

/** Set once at the app root from the saved preference; menus read it, callers never pass it. */
val LocalMenuHandedness = compositionLocalOf { MenuHandedness.RIGHT }

/** Pins the popup window to the window origin so its canvas matches window coordinates. */
private val FullWindowOrigin = object : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize
    ): IntOffset = IntOffset.Zero
}

/**
 * The flyout every press-and-hold gesture opens, wearing the same liquid glass as the navigation
 * capsule: a frozen, blurred capture of the window behind it, the capsule's milky film and the
 * double-band bevel rim. No accent tint — the capsule has none.
 *
 * The pane is content sized (300 dp cap, window inset), pops 0.88 → 1 from the handedness edge, and
 * aligns its right edge to [anchorBounds] for right-handed users and its left edge for left-handed
 * ones. Tapping anywhere outside dismisses it, which is why the surface is a full-screen popup: a
 * panel-sized popup window cannot blur what is behind it, and a separate window cannot sample the
 * capsule's recorded layer.
 */
@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchorBounds: Rect = Rect.Zero,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val handedness = LocalMenuHandedness.current
    val alignEnd = handedness == MenuHandedness.RIGHT

    // Keep the surface composed through its exit animation instead of vanishing on expand = false.
    var visible by remember { mutableStateOf(expanded) }
    val progress = remember { Animatable(if (expanded) 0f else 1f) }

    LaunchedEffect(expanded) {
        if (expanded) {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 150, easing = FastOutSlowInEasing))
        } else if (visible) {
            progress.animateTo(0f, tween(durationMillis = 90, easing = FastOutLinearInEasing))
            visible = false
        }
    }
    if (!visible) return

    val backdrop = rememberGlassBackdrop(visible)
    val density = LocalDensity.current

    Popup(
        popupPositionProvider = FullWindowOrigin,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        var panelSize by remember { mutableStateOf(IntSize.Zero) }
        var windowSize by remember { mutableStateOf(IntSize.Zero) }

        val inset = with(density) { MenuEdgeInset.roundToPx() }
        val gap = with(density) { 6.dp.roundToPx() }
        val maxWidthPx = with(density) { MenuMaxWidth.roundToPx() }

        // The anchor is captured in window coordinates at the call site. When a caller has not
        // measured its trigger yet, fall back to the top-right corner instead of the top-left one.
        val anchor = if (anchorBounds.width <= 0f || anchorBounds.height <= 0f) {
            val right = (windowSize.width - inset).toFloat()
            Rect(left = right, top = 64f, right = right, bottom = 64f)
        } else {
            anchorBounds
        }

        val panelLeft = if (panelSize.width > 0) {
            val preferred = if (alignEnd) anchor.right - panelSize.width else anchor.left
            preferred.roundToInt()
                .coerceIn(inset, (windowSize.width - panelSize.width - inset).coerceAtLeast(inset))
        } else {
            if (alignEnd) (windowSize.width - maxWidthPx - inset).coerceAtLeast(inset) else inset
        }

        val panelTop = if (panelSize.height > 0) {
            val below = anchor.bottom.roundToInt() + gap
            val above = anchor.top.roundToInt() - gap - panelSize.height
            val maxTop = (windowSize.height - panelSize.height - inset).coerceAtLeast(inset)
            if (below + panelSize.height <= windowSize.height - inset || above < inset) {
                below.coerceIn(inset, maxTop)
            } else {
                above.coerceIn(inset, maxTop)
            }
        } else {
            (anchor.bottom.roundToInt() + gap).coerceAtLeast(inset)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { windowSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { onDismissRequest() }
                }
        ) {
            GlassBackdrop(backdrop = backdrop, scrim = 0.30f)

            Box(
                modifier = modifier
                    .offset { IntOffset(panelLeft, panelTop) }
                    .onSizeChanged { panelSize = it }
                    .glassPop(
                        progress = progress.value,
                        origin = TransformOrigin(if (alignEnd) 1f else 0f, 0f)
                    )
            ) {
                GlassPanel(
                    backdrop = backdrop,
                    panelOrigin = Offset(panelLeft.toFloat(), panelTop.toFloat()),
                    shape = RoundedCornerShape(GlassOptics.PanelCornerRadius),
                    modifier = Modifier
                        .widthIn(max = MenuMaxWidth)
                        .width(IntrinsicSize.Max)
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurface
                    ) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            content()
                        }
                    }
                }
            }
        }
    }
}

/**
 * The same glass sheet for a modal settings surface. Centered, dismissable by tapping outside — the
 * platform `AlertDialog` cannot wear this material because it is a separate window with no access
 * to the frozen backdrop.
 */
@Composable
fun LiquidGlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 160, easing = FastOutSlowInEasing))
    }
    val backdrop = rememberGlassBackdrop(true)

    Popup(
        popupPositionProvider = FullWindowOrigin,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true)
    ) {
        var windowSize by remember { mutableStateOf(IntSize.Zero) }
        var panelSize by remember { mutableStateOf(IntSize.Zero) }

        // The panel is centred, so its window origin follows from both sizes once they are known.
        val panelOrigin = Offset(
            ((windowSize.width - panelSize.width) / 2f).coerceAtLeast(0f),
            ((windowSize.height - panelSize.height) / 2f).coerceAtLeast(0f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { windowSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { onDismissRequest() }
                }
        ) {
            GlassBackdrop(backdrop = backdrop, scrim = 0.38f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .onSizeChanged { panelSize = it }
                        .glassPop(progress = progress.value, origin = TransformOrigin(0.5f, 0.5f), from = 0.94f)
                ) {
                    GlassPanel(
                        backdrop = backdrop,
                        panelOrigin = panelOrigin,
                        shape = RoundedCornerShape(DialogCornerRadius)
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.onSurface
                        ) {
                            Column(
                                modifier = Modifier
                                    .heightIn(max = 560.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 4.dp)
                            ) {
                                content()
                            }
                        }
                    }
                }
            }
        }
    }
}
