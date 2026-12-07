package com.nextext.sms.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalRippleConfiguration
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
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
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.math.min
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
    /** Set when the menu is asked to close; the panel plays its exit, then the host removes it. */
    var exitRequested by mutableStateOf(false)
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
        entry.exitRequested = false
    }

    /** Ask the panel to play its close; it calls [remove] when the motion has landed. */
    internal fun dismiss(key: Any) {
        entries.firstOrNull { it.key === key }?.exitRequested = true
    }

    /** Take the panel out of the overlay once it has finished closing. */
    internal fun remove(key: Any) {
        entries.removeAll { it.key === key }
    }

    /** Immediately clear all overlays (e.g., on navigation route change). */
    internal fun clearAll() {
        entries.clear()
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
                host.remove(menuKey)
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
 * Liquid Glass 3-dot / overflow icon trigger modeled after `bilalgursen/liquid-glass` `GLOW` &
 * `LIGHT`: tactile spring micro-swell plus a luminous multi-ring glass ripple radiating from the
 * touch point. Falls back to standard Material `IconButton` in strict Material 3 mode.
 */
@Composable
fun LiquidGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    if (LocalUseMaterial3Design.current) {
        IconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            content = content
        )
        return
    }

    val view = LocalView.current
    val viewConfig = LocalViewConfiguration.current
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val latestOnClick by rememberUpdatedState(onClick)
    var pressed by remember { mutableStateOf(false) }
    var pressOrigin by remember { mutableStateOf(Offset.Unspecified) }
    var rippleTrigger by remember { mutableStateOf(0) }
    val pressScale = remember { Animatable(1f) }
    val rippleProgress = remember { Animatable(1f) }
    val pressGlow = remember { Animatable(0f) }

    LaunchedEffect(pressed) {
        if (pressed) {
            coroutineScope {
                launch {
                    pressScale.animateTo(
                        targetValue = 0.90f,
                        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f)
                    )
                }
                launch {
                    pressGlow.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing)
                    )
                }
            }
        } else {
            coroutineScope {
                launch {
                    pressScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.42f, stiffness = 380f)
                    )
                }
                launch {
                    pressGlow.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    LaunchedEffect(rippleTrigger) {
        if (rippleTrigger > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .graphicsLayer {
                val s = pressScale.value
                scaleX = s
                scaleY = s
                alpha = if (enabled) 1f else 0.38f
            }
            .semantics {
                role = Role.Button
                if (!enabled) {
                    disabled()
                } else {
                    onClick {
                        com.nextext.sms.ui.util.Haptics.tap(view)
                        latestOnClick()
                        true
                    }
                }
            }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                val slop = viewConfig.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressOrigin = down.position
                    pressed = true
                    rippleTrigger++
                    var cancelled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            val inside = !cancelled &&
                                change.position.x in -12f..(size.width + 12f) &&
                                change.position.y in -12f..(size.height + 12f)
                            pressed = false
                            if (inside) {
                                change.consume()
                                com.nextext.sms.ui.util.Haptics.tap(view)
                                latestOnClick()
                            }
                            break
                        }
                        if (change.isConsumed || (change.position - down.position).getDistance() > slop * 1.6f) {
                            cancelled = true
                            pressed = false
                        }
                    }
                }
            },
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = if (pressOrigin != Offset.Unspecified) pressOrigin else center
            val maxR = size.minDimension * 0.44f
            val g = pressGlow.value
            val p = rippleProgress.value

            // Held press LIGHT wash strictly inside the 44dp circular glass cap
            if (g > 0.01f) {
                val glowColor = if (onLight) Color(0xFF0F172A) else Color.White
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f * g),
                            accentColor.copy(alpha = 0.18f * g),
                            glowColor.copy(alpha = 0.06f * g),
                            Color.Transparent
                        ),
                        center = c,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = c
                )
                drawCircle(
                    color = Color.White.copy(alpha = (if (onLight) 0.55f else 0.36f) * g),
                    radius = maxR * 0.94f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Contained liquid-glass GLOW wave fading cleanly inside the cap perimeter
            if (p < 0.995f) {
                val fade = (1f - p) * (1f - p)
                val ringRadius = (maxR * (0.28f + 0.68f * p)).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.36f * fade),
                            accentColor.copy(alpha = 0.28f * fade),
                            Color.Transparent
                        ),
                        center = c,
                        radius = ringRadius
                    ),
                    radius = ringRadius,
                    center = c
                )
                val strokeColor = if (onLight) accentColor else Color.White
                drawCircle(
                    color = strokeColor.copy(alpha = 0.72f * fade),
                    radius = (ringRadius * 0.90f).coerceAtLeast(1f),
                    center = c,
                    style = Stroke(width = (2.0f * (1f - 0.45f * p)).dp.toPx())
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f * fade),
                    radius = (ringRadius * 0.62f).coerceAtLeast(1f),
                    center = c,
                    style = Stroke(width = 1.1.dp.toPx())
                )
            }
        }
        content()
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

        var computedPanelPosInRoot by remember(activeEntry.key) { mutableStateOf(IntOffset.Zero) }

        Layout(
            content = {
                androidx.compose.runtime.key(activeEntry.key) {
                    LiquidGlassMenuPanel(
                        modifier = activeEntry.modifier,
                        origin = activeEntry.origin,
                        accentColor = activeEntry.accentColor,
                        backdrop = backdrop,
                        anchorBoundsInRoot = activeEntry.anchorBoundsInRoot,
                        panelPosInRootHint = computedPanelPosInRoot,
                        exitRequested = activeEntry.exitRequested,
                        onExited = { state.remove(activeEntry.key) },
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
            computedPanelPosInRoot = IntOffset(originX + pos.x, originY + pos.y)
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
    darkVeilAlpha: Float = 0.20f,
    lightVeilAlpha: Float = 0.18f,
    overlayContent: (@Composable androidx.compose.foundation.layout.BoxScope.() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f
    val shape = RoundedCornerShape(cornerRadius)

    // Match the bottom capsule's crisp optical frost & guaranteed 3D bevel instead of opaque heavy paint
    val userFrost = ((backdrop?.frostPercent ?: 50).coerceIn(0, 100) / 100f)
    val frost = (0.34f + 0.22f * userFrost).coerceIn(0.32f, 0.56f)
    val rimBrightness = maxOf(((backdrop?.rimBrightnessPercent ?: 0).coerceIn(0, 100) / 100f), 0.30f)

    val highContrastInk = if (onLight) Color(0xFF06080C) else Color.White
    val highContrastSubInk = if (onLight) Color(0xFF1E293B) else Color(0xFFE5EAF2)

    val legibilityBrush = if (onLight) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (lightVeilAlpha + 0.08f).coerceAtMost(0.42f)),
                Color(0xFFF1F5F9).copy(alpha = lightVeilAlpha),
                Color.White.copy(alpha = (lightVeilAlpha + 0.04f).coerceAtMost(0.38f))
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.06f),
                Color(0xFF0B0E16).copy(alpha = darkVeilAlpha),
                Color(0xFF080A10).copy(alpha = (darkVeilAlpha + 0.06f).coerceAtMost(0.38f))
            )
        )
    }
    val rimBrush = if (onLight) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFF0F172A).copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = (0.34f + rimBrightness * 0.36f).coerceAtMost(0.84f)),
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.22f)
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
                flat = 0.20f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(legibilityBrush)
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
                                Color.White.copy(alpha = (lightVeilAlpha + 0.10f).coerceAtMost(0.45f))
                            } else {
                                Color(0xFF0A0D14).copy(alpha = (darkVeilAlpha + 0.10f).coerceAtMost(0.45f))
                            },
                            blurRadius = (10f + 16f * frost).dp,
                            tint = HazeTint(
                                if (onLight) Color.White.copy(alpha = 0.18f)
                                else Color(0xFF0E131E).copy(alpha = 0.22f)
                            )
                        )
                    )
                    .border(width = 0.9.dp, brush = rimBrush, shape = shape)
            )
        } else {
            val fallbackBody = if (onLight) Color(0xFFF8FAFC).copy(alpha = 0.86f) else Color(0xFF101520).copy(alpha = 0.82f)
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

        if (overlayContent != null) {
            overlayContent()
        }
    }
}

/**
 * The repo's `opening: 'grow'` morph (MORPH in engine.ts): the panel's own outline pours out of
 * the control it was opened from. The edge nearest the anchor leads on a fast spring; the far edge
 * follows on a slower, bouncier one, so the glass spreads instead of scaling. The material itself
 * is never scaled or distorted — the full-size glass is simply revealed through the growing
 * outline — and closing runs the same path back on `closeSpeed` before the host drops the entry.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiquidGlassMenuPanel(
    modifier: Modifier,
    origin: MenuOrigin,
    accentColor: Color,
    backdrop: GlassBackdropInfo?,
    anchorBoundsInRoot: IntRect = IntRect.Zero,
    panelPosInRootHint: IntOffset = IntOffset.Zero,
    exitRequested: Boolean = false,
    onExited: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxPanelHeight = (screenHeight - 96.dp).coerceAtLeast(180.dp)
    val density = LocalDensity.current
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val seedFallbackPx = with(density) { 44.dp.toPx() }
    val pourTravelPx = with(density) { 10.dp.toPx() }

    val panelScale = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val openRipple = remember { Animatable(0f) }
    val itemRipple = remember { Animatable(1f) }
    val itemHoldGlow = remember { Animatable(0f) }
    var itemTapPoint by remember { mutableStateOf(Offset.Unspecified) }
    var itemPressed by remember { mutableStateOf(false) }
    var itemRippleTrigger by remember { mutableStateOf(0) }
    var panelPosInRoot by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(Unit) {
        openRipple.snapTo(0f)
        openRipple.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
        )
    }

    LaunchedEffect(itemPressed) {
        if (itemPressed) {
            itemHoldGlow.animateTo(1f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
        } else {
            itemHoldGlow.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(itemRippleTrigger) {
        if (itemRippleTrigger > 0) {
            itemRipple.snapTo(0f)
            itemRipple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    LaunchedEffect(exitRequested) {
        if (exitRequested) {
            // Content fades out ahead of the glass shell (MENU.closeFade) so items are never clipped mid-row.
            coroutineScope {
                launch {
                    contentAlpha.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    panelScale.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 175, easing = FastOutSlowInEasing)
                    )
                }
            }
            onExited()
        } else {
            coroutineScope {
                launch {
                    panelScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f)
                    )
                }
                launch {
                    contentAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 170, delayMillis = 30, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    val effectivePosX = if (panelPosInRootHint != IntOffset.Zero) panelPosInRootHint.x.toFloat() else panelPosInRoot.x
    val effectivePosY = if (panelPosInRootHint != IntOffset.Zero) panelPosInRootHint.y.toFloat() else panelPosInRoot.y

    LowerCapsuleGlassSurface(
        cornerRadius = MenuCornerRadius,
        accentColor = accentColor,
        backdrop = backdrop,
        modifier = modifier
            .widthIn(min = 196.dp, max = 280.dp)
            .width(IntrinsicSize.Max)
            .onGloballyPositioned { panelPosInRoot = it.positionInRoot() }
            .graphicsLayer {
                val p = panelScale.value.coerceIn(0f, 1.06f)
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)
                val hasAnchor = anchorBoundsInRoot != IntRect.Zero && (effectivePosX != 0f || effectivePosY != 0f)
                val ax = if (hasAnchor) (anchorBoundsInRoot.center.x - effectivePosX).coerceIn(0f, w) else if (origin == MenuOrigin.End) w else 0f
                val ay = if (hasAnchor) anchorBoundsInRoot.center.y - effectivePosY else -20f
                val above = ay < h * 0.5f
                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(
                    pivotFractionX = (ax / w).coerceIn(0.08f, 0.92f),
                    pivotFractionY = if (above) 0f else 1f
                )
                scaleX = 0.74f + 0.26f * p
                scaleY = 0.58f + 0.42f * p
                translationY = (if (above) -1f else 1f) * pourTravelPx * (1f - p.coerceIn(0f, 1f))
                alpha = (p * 3.2f).coerceIn(0f, 1f)
            },
        overlayContent = {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val hasAnchor = anchorBoundsInRoot != IntRect.Zero && (effectivePosX != 0f || effectivePosY != 0f)
                val ax = if (hasAnchor) anchorBoundsInRoot.center.x - effectivePosX else if (origin == MenuOrigin.End) w * 0.9f else w * 0.1f
                val ay = if (hasAnchor) anchorBoundsInRoot.center.y - effectivePosY else 0f
                val seedW = (if (hasAnchor) anchorBoundsInRoot.width.toFloat() else seedFallbackPx).coerceIn(min(seedFallbackPx, w), w)
                val seedH = (if (hasAnchor) anchorBoundsInRoot.height.toFloat() else seedFallbackPx).coerceIn(min(seedFallbackPx, h), h)
                val sx = (ax - seedW * 0.5f).coerceIn(0f, w - seedW)
                val sy = (ay - seedH * 0.5f).coerceIn(0f, h - seedH)

                drawMenuRipples(
                    cornerRadiusPx = MenuCornerRadius.toPx(),
                    anchorCenter = Offset(sx + seedW * 0.5f, sy + seedH * 0.5f),
                    openRipple = openRipple.value,
                    itemTap = itemTapPoint,
                    itemRipple = itemRipple.value,
                    itemHold = itemHoldGlow.value,
                    accentColor = accentColor,
                    onLight = onLight
                )
            }
        }
    ) {
        CompositionLocalProvider(LocalRippleConfiguration provides null) {
            Column(
                modifier = Modifier
                    .heightIn(max = maxPanelHeight)
                    .verticalScroll(rememberScrollState())
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(
                                requireUnconsumed = false,
                                pass = PointerEventPass.Initial
                            )
                            itemTapPoint = down.position
                            itemPressed = true
                            itemRippleTrigger++
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    itemPressed = false
                                    break
                                }
                            }
                        }
                    }
                    .graphicsLayer {
                        alpha = contentAlpha.value.coerceIn(0f, 1f)
                    }
            ) {
                content()
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMenuRipples(
    cornerRadiusPx: Float,
    anchorCenter: Offset,
    openRipple: Float,
    itemTap: Offset,
    itemRipple: Float,
    itemHold: Float,
    accentColor: Color,
    onLight: Boolean
) {
    val slabPath = Path().apply {
        addRoundRect(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
            )
        )
    }
    clipPath(slabPath) {
        val diag = kotlin.math.hypot(size.width.toDouble(), size.height.toDouble()).toFloat().coerceAtLeast(1f)
        // 1. Opening ripple strictly inside the glass menu slab
        if (openRipple < 0.995f) {
            val fade = (1f - openRipple) * (1f - openRipple)
            val radius = (28.dp.toPx() + diag * 0.85f * openRipple).coerceAtLeast(1f)
            val core = if (onLight) accentColor else Color.White
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        core.copy(alpha = (if (onLight) 0.24f else 0.26f) * fade),
                        accentColor.copy(alpha = 0.24f * fade),
                        Color.Transparent
                    ),
                    center = anchorCenter,
                    radius = radius
                ),
                radius = radius,
                center = anchorCenter
            )
            drawCircle(
                color = (if (onLight) accentColor else Color.White).copy(alpha = 0.42f * fade),
                radius = radius * 0.86f,
                center = anchorCenter,
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        // 2. Choice light / item ripple at the exact touched item position inside the slab
        if (itemTap != Offset.Unspecified && (itemHold > 0.01f || itemRipple < 0.995f)) {
            val holdR = 96.dp.toPx()
            if (itemHold > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (if (onLight) 0.22f else 0.18f) * itemHold),
                            accentColor.copy(alpha = 0.16f * itemHold),
                            Color.Transparent
                        ),
                        center = itemTap,
                        radius = holdR
                    ),
                    radius = holdR,
                    center = itemTap
                )
            }
            if (itemRipple < 0.995f) {
                val fade = (1f - itemRipple) * (1f - itemRipple)
                val waveR = (18.dp.toPx() + 140.dp.toPx() * itemRipple).coerceAtLeast(1f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = (if (onLight) 0.30f else 0.24f) * fade),
                            accentColor.copy(alpha = 0.26f * fade),
                            Color.Transparent
                        ),
                        center = itemTap,
                        radius = waveR
                    ),
                    radius = waveR,
                    center = itemTap
                )
                drawCircle(
                    color = (if (onLight) accentColor else Color.White).copy(alpha = 0.36f * fade),
                    radius = waveR * 0.88f,
                    center = itemTap,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
        }
    }
}

private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

private fun smoothstepF(a: Float, b: Float, x: Float): Float {
    val t = ((x - a) / (b - a)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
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
            darkVeilAlpha = 0.28f,
            lightVeilAlpha = 0.26f,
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
