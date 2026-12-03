package com.nextext.sms.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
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
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import kotlin.math.roundToInt

/** Matches the navigation capsule's corner language (30 dp capsule, 28 dp droplet). */
private val MenuCornerRadius = 22.dp
private val MenuShape = RoundedCornerShape(MenuCornerRadius)

/** Room around the pane so the bubble's overshoot never hits the popup window edge. */
private val MenuOvershoot = 18.dp

/** Which edge of the pane the bubble grows out of — the side the press landed on. */
enum class MenuOrigin { Start, End }

val LocalMenuHandedness = compositionLocalOf {
    com.nextext.sms.data.preferences.MenuHandedness.RIGHT
}

/**
 * Shared live backdrop references recorded in MainActivity so flyout menus render
 * the exact same real AGSL refraction + frosted liquid glass as the lower capsule.
 */
@Stable
class GlassBackdropInfo(
    val hazeState: HazeState,
    val backdropLayer: GraphicsLayer?,
    val backdropOriginInRoot: () -> Offset,
    val frostPercent: Int = 50,
    val rimBrightnessPercent: Int = 0
)

val LocalGlassBackdrop = compositionLocalOf<GlassBackdropInfo?> { null }

internal class GlassMenuEntry(
    val key: Any
) {
    var anchorBoundsInRoot by mutableStateOf(IntRect.Zero)
    var modifier by mutableStateOf<Modifier>(Modifier)
    var offset by mutableStateOf(DpOffset.Zero)
    var origin by mutableStateOf(MenuOrigin.End)
    var accentColor by mutableStateOf(Color.Unspecified)
    var onDismissRequest by mutableStateOf({})
    var content by mutableStateOf<@Composable ColumnScope.() -> Unit>({})
}

internal class GlassDialogEntry(
    val key: Any
) {
    var onDismissRequest by mutableStateOf({})
    var content by mutableStateOf<@Composable () -> Unit>({})
}

@Stable
class GlassDialogHostState {
    internal val entries = mutableStateListOf<GlassDialogEntry>()

    internal fun showOrUpdate(
        key: Any,
        onDismissRequest: () -> Unit,
        content: @Composable () -> Unit
    ) {
        val existing = entries.firstOrNull { it.key === key }
        val entry = existing ?: GlassDialogEntry(key).also { entries.add(it) }
        entry.onDismissRequest = onDismissRequest
        entry.content = content
    }

    internal fun dismiss(key: Any) {
        entries.removeAll { it.key === key }
    }
}

val LocalGlassDialogHost = compositionLocalOf<GlassDialogHostState?> { null }

@Stable
class GlassMenuHostState {
    internal val entries = mutableStateListOf<GlassMenuEntry>()

    internal fun showOrUpdate(
        key: Any,
        anchorBoundsInRoot: IntRect,
        modifier: Modifier,
        offset: DpOffset,
        origin: MenuOrigin,
        accentColor: Color,
        onDismissRequest: () -> Unit,
        content: @Composable ColumnScope.() -> Unit
    ) {
        val existing = entries.firstOrNull { it.key === key }
        val entry = existing ?: GlassMenuEntry(key).also { entries.add(it) }
        entry.anchorBoundsInRoot = anchorBoundsInRoot
        entry.modifier = modifier
        entry.offset = offset
        entry.origin = origin
        entry.accentColor = accentColor
        entry.onDismissRequest = onDismissRequest
        entry.content = content
    }

    internal fun dismiss(key: Any) {
        entries.removeAll { it.key === key }
    }
}

val LocalGlassMenuHost = compositionLocalOf<GlassMenuHostState?> { null }

/**
 * The flyout every press-and-hold or overflow gesture opens, rendered with the exact same
 * liquid glass shader and backdrop refraction as the lower navigation capsule.
 *
 * The pop is a stretchy bubble: the pane's growing edge races out along the axis of the pop,
 * squashes a hair across it, and the spring settles both with a little overshoot.
 */
@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    origin: MenuOrigin = if (LocalMenuHandedness.current == com.nextext.sms.data.preferences.MenuHandedness.RIGHT) MenuOrigin.End else MenuOrigin.Start,
    content: @Composable ColumnScope.() -> Unit
) {
    if (LocalUseMaterial3Design.current) {
        androidx.compose.material3.DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            offset = offset,
            content = content
        )
        return
    }
    val host = LocalGlassMenuHost.current
    if (host != null) {
        val menuKey = remember { Any() }
        var anchorBoundsInRoot by remember { mutableStateOf(IntRect.Zero) }
        val latestDismiss by rememberUpdatedState(onDismissRequest)
        val latestContent by rememberUpdatedState(content)

        // Track parent anchor bounds in root window coordinates before expanded flips true.
        Box(
            modifier = Modifier.onGloballyPositioned { coords ->
                val bounds = coords.parentLayoutCoordinates?.boundsInRoot()
                if (bounds != null) {
                    anchorBoundsInRoot = IntRect(
                        left = bounds.left.roundToInt(),
                        top = bounds.top.roundToInt(),
                        right = bounds.right.roundToInt(),
                        bottom = bounds.bottom.roundToInt()
                    )
                }
            }
        )

        if (expanded && anchorBoundsInRoot != IntRect.Zero) {
            SideEffect {
                host.showOrUpdate(
                    key = menuKey,
                    anchorBoundsInRoot = anchorBoundsInRoot,
                    modifier = modifier,
                    offset = offset,
                    origin = origin,
                    accentColor = accentColor,
                    onDismissRequest = { latestDismiss() },
                    content = { latestContent() }
                )
            }
        } else {
            SideEffect {
                host.dismiss(menuKey)
            }
        }

        DisposableEffect(host, menuKey) {
            onDispose {
                host.dismiss(menuKey)
            }
        }
        return
    }

    if (!expanded) return

    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current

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
            LiquidGlassMenuPanel(
                modifier = modifier,
                origin = origin,
                accentColor = accentColor,
                backdrop = LocalGlassBackdrop.current,
                content = content
            )
        }
    }
}

/**
 * Renders active flyout menus in the same Activity window as the backdrop GraphicsLayer
 * and HazeState so real-time refraction & frost match the lower capsule pixel-for-pixel.
 */
@Composable
fun GlassMenuHostOverlay(
    state: GlassMenuHostState,
    modifier: Modifier = Modifier
) {
    val activeEntry = state.entries.lastOrNull() ?: return
    val backdrop = LocalGlassBackdrop.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    var overlayOriginInRoot by remember { mutableStateOf(Offset.Zero) }

    BackHandler(enabled = true) {
        activeEntry.onDismissRequest()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .onGloballyPositioned { coords ->
                overlayOriginInRoot = coords.positionInRoot()
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(activeEntry.key) {
                    detectTapGestures {
                        activeEntry.onDismissRequest()
                    }
                }
        )

        val originX = overlayOriginInRoot.x.roundToInt()
        val originY = overlayOriginInRoot.y.roundToInt()
        val localAnchor = IntRect(
            left = activeEntry.anchorBoundsInRoot.left - originX,
            top = activeEntry.anchorBoundsInRoot.top - originY,
            right = activeEntry.anchorBoundsInRoot.right - originX,
            bottom = activeEntry.anchorBoundsInRoot.bottom - originY
        )

        Layout(
            content = {
                androidx.compose.runtime.key(activeEntry.key) {
                    LiquidGlassMenuPanel(
                        modifier = activeEntry.modifier,
                        origin = activeEntry.origin,
                        accentColor = activeEntry.accentColor,
                        backdrop = backdrop,
                        content = activeEntry.content
                    )
                }
            }
        ) { measurables, constraints ->
            val panelPlaceable = measurables.first().measure(
                constraints.copy(minWidth = 0, minHeight = 0)
            )
            val pos = calculateMenuPosition(
                anchorBounds = localAnchor,
                windowSize = IntSize(constraints.maxWidth, constraints.maxHeight),
                panelWidth = panelPlaceable.width,
                panelHeight = panelPlaceable.height,
                offset = activeEntry.offset,
                origin = activeEntry.origin,
                density = density,
                layoutDirection = layoutDirection
            )
            layout(constraints.maxWidth, constraints.maxHeight) {
                panelPlaceable.placeRelative(pos.x, pos.y)
            }
        }
    }
}

@Composable
internal fun LowerCapsuleGlassSurface(
    cornerRadius: androidx.compose.ui.unit.Dp,
    accentColor: Color,
    backdrop: GlassBackdropInfo?,
    modifier: Modifier = Modifier,
    darkVeilAlpha: Float = 0.56f,
    lightVeilAlpha: Float = 0.58f,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f
    val shape = RoundedCornerShape(cornerRadius)

    // Fly-out menus and glass boxes stay at 85% frost (lower capsule remains user-configured)
    val frost = 0.85f
    val rimBrightness = ((backdrop?.rimBrightnessPercent ?: 0).coerceIn(0, 100) / 100f)

    val highContrastInk = if (onLight) Color(0xFF06080C) else Color.White
    val highContrastSubInk = if (onLight) Color(0xFF1E293B) else Color(0xFFE5EAF2)

    val legibilityVeil = if (onLight) {
        Color.White.copy(alpha = lightVeilAlpha)
    } else {
        Color(0xFF0A0D14).copy(alpha = darkVeilAlpha)
    }
    val rimBrush = if (onLight) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.90f),
                Color(0xFF0F172A).copy(alpha = 0.16f),
                Color(0xFF0F172A).copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (0.28f + rimBrightness * 0.40f).coerceAtMost(0.80f)),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.16f)
            )
        )
    }

    Box(modifier = modifier.clip(shape)) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && backdrop?.backdropLayer != null) {
            RealRefractionGlassLayer(
                backdropLayer = backdrop.backdropLayer,
                backdropOriginInRoot = backdrop.backdropOriginInRoot(),
                shape = shape,
                cornerRadiusDp = cornerRadius.value,
                accentColor = accentColor,
                expandProgress = 0f,
                frost = frost,
                rimBrightness = rimBrightness,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(legibilityVeil)
                    .border(width = 0.9.dp, brush = rimBrush, shape = shape)
            )
        } else if (backdrop != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .hazeChild(
                        state = backdrop.hazeState,
                        style = HazeDefaults.style(
                            backgroundColor = if (onLight) {
                                Color.White.copy(alpha = (lightVeilAlpha + 0.06f).coerceAtMost(0.82f))
                            } else {
                                Color(0xFF0A0D14).copy(alpha = (darkVeilAlpha + 0.06f).coerceAtMost(0.82f))
                            },
                            blurRadius = (8f + 16f * frost).dp,
                            tint = HazeTint(
                                if (onLight) Color.White.copy(alpha = 0.36f)
                                else Color(0xFF0E131E).copy(alpha = 0.38f)
                            )
                        )
                    )
                    .border(width = 0.9.dp, brush = rimBrush, shape = shape)
            )
        } else {
            val fallbackBody = if (onLight) Color.White.copy(alpha = 0.92f) else Color(0xFF0F131C).copy(alpha = 0.90f)
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .drawBehind {
                        val corner = CornerRadius(cornerRadius.toPx())
                        drawRoundRect(color = fallbackBody, size = size, cornerRadius = corner)
                    }
                    .border(width = 0.9.dp, brush = rimBrush, shape = shape)
            )
        }

        MaterialTheme(
            colorScheme = scheme.copy(
                onSurface = highContrastInk,
                onSurfaceVariant = highContrastSubInk
            ),
            typography = MaterialTheme.typography,
            shapes = MaterialTheme.shapes
        ) {
            CompositionLocalProvider(LocalContentColor provides highContrastInk) {
                content()
            }
        }
    }
}

@Composable
private fun LiquidGlassMenuPanel(
    modifier: Modifier,
    origin: MenuOrigin,
    accentColor: Color,
    backdrop: GlassBackdropInfo?,
    content: @Composable ColumnScope.() -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxPanelHeight = (screenHeight - 96.dp).coerceAtLeast(180.dp)

    // One clock drives the whole pop so the axes can never desynchronise.
    val stretch = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        stretch.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.48f,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    LowerCapsuleGlassSurface(
        cornerRadius = MenuCornerRadius,
        accentColor = accentColor,
        backdrop = backdrop,
        modifier = modifier
            .widthIn(min = 196.dp, max = 280.dp)
            .width(IntrinsicSize.Max)
            .graphicsLayer {
                val p = stretch.value
                transformOrigin = TransformOrigin(
                    if (origin == MenuOrigin.End) 1f else 0f,
                    0.5f
                )
                scaleX = 0.68f + 0.32f * p
                scaleY = 0.92f + 0.08f * p
                alpha = (p * 2.4f).coerceIn(0f, 1f)
            }
    ) {
        Column(
            modifier = Modifier
                .heightIn(max = maxPanelHeight)
                .verticalScroll(rememberScrollState())
        ) {
            content()
        }
    }
}

private fun calculateMenuPosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    panelWidth: Int,
    panelHeight: Int,
    offset: DpOffset,
    origin: MenuOrigin,
    density: Density,
    layoutDirection: LayoutDirection
): IntOffset {
    val gap = with(density) { 6.dp.roundToPx() }
    val edgeInset = with(density) { 8.dp.roundToPx() }
    val offsetY = with(density) { offset.y.roundToPx() }
    val offsetX = with(density) {
        (if (layoutDirection == LayoutDirection.Ltr) offset.x else -offset.x).roundToPx()
    }

    val anchorEdgeX = if (origin == MenuOrigin.End) anchorBounds.right else anchorBounds.left
    val preferredLeft = if (origin == MenuOrigin.End) anchorEdgeX - panelWidth else anchorEdgeX

    val minLeft = edgeInset
    val maxLeft = (windowSize.width - panelWidth - edgeInset).coerceAtLeast(minLeft)
    val panelLeft = (preferredLeft + offsetX).coerceIn(minLeft, maxLeft)

    val below = anchorBounds.bottom + gap
    val above = anchorBounds.top - gap - panelHeight
    val fitsBelow = below + panelHeight <= windowSize.height - edgeInset
    val preferredTop = if (fitsBelow || above < edgeInset) below else above
    val maxTop = (windowSize.height - panelHeight - edgeInset).coerceAtLeast(edgeInset)
    val panelTop = (preferredTop + offsetY).coerceIn(edgeInset, maxTop)

    return IntOffset(panelLeft, panelTop)
}

/**
 * Places the pane under the pressed element, aligned to the same edge it grew from, flipping
 * above the anchor when there is no room below.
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
        val pos = calculateMenuPosition(
            anchorBounds = anchorBounds,
            windowSize = windowSize,
            panelWidth = panelWidth,
            panelHeight = panelHeight,
            offset = offset,
            origin = origin,
            density = density,
            layoutDirection = this.layoutDirection
        )
        return IntOffset(pos.x - overshootPx, pos.y - overshootPx)
    }
}

@Composable
fun GlassDialogHostOverlay(
    state: GlassDialogHostState,
    modifier: Modifier = Modifier
) {
    val activeEntry = state.entries.lastOrNull() ?: return
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    BackHandler(enabled = true) {
        activeEntry.onDismissRequest()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (onLight) 0.22f else 0.44f))
                .pointerInput(activeEntry.key) {
                    detectTapGestures { activeEntry.onDismissRequest() }
                }
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .pointerInput(activeEntry.key) {
                    detectTapGestures { /* consume taps inside dialog area */ }
                }
        ) {
            androidx.compose.runtime.key(activeEntry.key) {
                activeEntry.content()
            }
        }
    }
}

@Composable
fun LiquidGlassCustomDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 28.dp,
    content: @Composable () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxDialogHeight = (screenHeight - 96.dp).coerceAtLeast(240.dp)

    if (LocalUseMaterial3Design.current) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismissRequest,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 6.dp,
                modifier = modifier
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .widthIn(min = 280.dp, max = 420.dp)
                    .heightIn(max = maxDialogHeight)
            ) {
                content()
            }
        }
        return
    }

    val host = LocalGlassDialogHost.current
    val backdrop = LocalGlassBackdrop.current
    val accent = MaterialTheme.colorScheme.primary

    val dialogPanel: @Composable () -> Unit = {
        val pop = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            pop.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.72f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        LowerCapsuleGlassSurface(
            cornerRadius = cornerRadius,
            accentColor = accent,
            backdrop = backdrop,
            darkVeilAlpha = 0.62f,
            lightVeilAlpha = 0.64f,
            modifier = modifier
                .widthIn(min = 280.dp, max = 420.dp)
                .heightIn(max = maxDialogHeight)
                .graphicsLayer {
                    val p = pop.value
                    val s = 0.90f + 0.10f * p
                    scaleX = s
                    scaleY = s
                    alpha = (p * 1.8f).coerceIn(0f, 1f)
                }
        ) {
            content()
        }
    }

    if (host != null) {
        val dialogKey = remember { Any() }
        val latestDismiss by rememberUpdatedState(onDismissRequest)
        val latestPanel by rememberUpdatedState(dialogPanel)

        SideEffect {
            host.showOrUpdate(
                key = dialogKey,
                onDismissRequest = { latestDismiss() },
                content = { latestPanel() }
            )
        }
        DisposableEffect(host, dialogKey) {
            onDispose { host.dismiss(dialogKey) }
        }
    } else {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismissRequest,
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)) {
                dialogPanel()
            }
        }
    }
}

@Composable
fun LiquidGlassDialog(
    onDismissRequest: () -> Unit,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    confirmButton: @Composable () -> Unit,
    dismissButton: @Composable (() -> Unit)? = null
) {
    if (LocalUseMaterial3Design.current) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismissRequest,
            title = title,
            text = text,
            confirmButton = confirmButton,
            dismissButton = dismissButton
        )
        return
    }
    LiquidGlassCustomDialog(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.padding(24.dp)) {
            if (title != null) {
                androidx.compose.material3.ProvideTextStyle(
                    value = MaterialTheme.typography.headlineSmall
                ) {
                    title()
                }
            }
            if (text != null) {
                Box(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(top = if (title != null) 16.dp else 0.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    androidx.compose.material3.ProvideTextStyle(
                        value = MaterialTheme.typography.bodyMedium
                    ) {
                        text()
                    }
                }
            }
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .align(androidx.compose.ui.Alignment.End),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
            ) {
                if (dismissButton != null) dismissButton()
                confirmButton()
            }
        }
    }
}
