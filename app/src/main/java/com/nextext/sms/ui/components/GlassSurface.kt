package com.nextext.sms.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Bitmap
import android.view.PixelCopy
import android.os.Handler
import android.os.Looper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.math.max

/**
 * The shared glass optics behind every floating surface in NexText — the press-and-hold flyout and
 * the settings dialogs. The navigation capsule refracts a live `GraphicsLayer` through an AGSL
 * shader, which only works inside the window that recorded that layer. A popup or dialog is a
 * separate window, so it cannot sample the capsule's layer at all.
 *
 * What it can do is the next best thing, and visually the same under a small panel: freeze the
 * window behind the surface with `PixelCopy`, downscale it hard, and draw that blurred capture as
 * the surface's body. The blur removes the crispness that made the old flat gradient read as
 * plastic; the film and bevel rim are the capsule's own constants. The capture happens once per
 * opening, on the main thread, and any failure degrades to the plain translucent body.
 */
internal object GlassOptics {

    /** Corner language shared with the capsule (30 dp capsule, 28 dp droplet). */
    val PanelCornerRadius: Dp = 22.dp

    /** Blur strength: the window is reduced by this factor, then stretched back on draw. */
    private const val DOWNSCALE = 7

    suspend fun captureWindow(activity: Activity): ImageBitmap? =
        withContext(Dispatchers.Main.immediate) {
            val decor = activity.window?.decorView ?: return@withContext null
            val width = decor.width
            val height = decor.height
            if (width <= 0 || height <= 0) return@withContext null

            val full = runCatching {
                Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            }.getOrNull() ?: return@withContext null

            val result = runCatching {
                suspendCancellableCoroutine { cont ->
                    PixelCopy.request(
                        activity.window,
                        full,
                        { code -> cont.resume(code) },
                        Handler(Looper.getMainLooper())
                    )
                }
            }.getOrNull()

            if (result != PixelCopy.SUCCESS) {
                full.recycle()
                return@withContext null
            }

            val small = runCatching {
                Bitmap.createScaledBitmap(
                    full,
                    max(1, width / DOWNSCALE),
                    max(1, height / DOWNSCALE),
                    true
                )
            }.getOrNull()
            full.recycle()
            small?.asImageBitmap()
        }

}

/** Walks the context wrappers to the hosting Activity; popups need its window to freeze. */
internal fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Captures the activity window behind a floating surface while it is open. The capture is taken
 * once per opening: the surface is modal, so a frozen backdrop is what a context menu looks like
 * on platforms that blur behind one.
 */
@Composable
internal fun rememberGlassBackdrop(visible: Boolean): ImageBitmap? {
    val context = LocalContext.current
    var image by remember { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(visible) {
        if (!visible) {
            image = null
            return@LaunchedEffect
        }
        val activity = context.findActivity() ?: return@LaunchedEffect
        image = GlassOptics.captureWindow(activity)
    }
    return image
}

/**
 * Paints the frozen window behind a surface: the blurred capture at full size, then a scrim so the
 * glass panel sitting in front of it reads as a brighter sheet of the same material rather than a
 * hole cut in the screen.
 */
@Composable
internal fun BoxScope.GlassBackdrop(
    backdrop: ImageBitmap?,
    scrim: Float,
    modifier: Modifier = Modifier
) {
    val onLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val scrimColor = if (onLight) Color(0xFFF6F7FB) else Color.Black
    Canvas(modifier = modifier.fillMaxSize()) {
        if (backdrop != null) {
            drawImage(
                image = backdrop,
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(size.width.toInt(), size.height.toInt())
            )
        }
        drawRect(color = scrimColor.copy(alpha = scrim))
    }
}

/**
 * The glass sheet itself: the same capture the backdrop uses, clipped to [shape] and drawn at full
 * strength, then the capsule's milky film and double-band bevel rim on top.
 *
 * [panelOrigin] is where this panel sits in window pixels; it is needed so the blurred capture
 * lands on the same pixels it was taken from. Without it the body would show the wrong part of the
 * screen sliding under the panel.
 */
@Composable
internal fun GlassPanel(
    backdrop: ImageBitmap?,
    panelOrigin: Offset,
    shape: Shape,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = GlassOptics.PanelCornerRadius,
    frost: Float = 0.5f,
    rimBrightness: Float = 0.03f,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f
    val bodyTop = if (onLight) Color.White.copy(alpha = 0.90f) else Color(0xFF141821).copy(alpha = 0.86f)
    val bodyBottom = if (onLight) Color.White.copy(alpha = 0.84f) else Color(0xFF090C12).copy(alpha = 0.92f)
    val filmPeak = if (onLight) 0.35f else 0.14f
    val rimAlpha = if (onLight) 0.55f else 0.36f
    val rimInk = if (onLight) Color(0xFF0B0F14) else Color.White
    val cornerPx = with(LocalDensity.current) { cornerRadius.toPx() }

    Box(
        modifier = modifier
            .clip(shape)
            .drawBehind {
                val corner = CornerRadius(cornerPx)

                // 1. The frozen window, un-dimmed where the panel sits.
                if (backdrop != null) {
                    drawImage(
                        image = backdrop,
                        dstOffset = IntOffset(
                            -panelOrigin.x.toInt(),
                            -panelOrigin.y.toInt()
                        ),
                        dstSize = IntSize(backdrop.width, backdrop.height)
                    )
                }

                // 2. Frosted body tint so menu/dialog text stays crisp and legible.
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(bodyTop, bodyBottom),
                        startY = 0f,
                        endY = size.height
                    ),
                    size = size,
                    cornerRadius = corner
                )

                // 3. Milky film down the pane — the capsule's own frost wash.
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.White.copy(alpha = filmPeak * (0.6f + 0.8f * frost)),
                        0.45f to Color.White.copy(alpha = filmPeak * 0.30f),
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
                            rimInk.copy(alpha = rimAlpha * 0.12f + rimBrightness * 0.4f),
                            rimInk.copy(alpha = rimAlpha * 0.62f)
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
        Column(content = content)
    }
}

/** Shared pop motion for any glass surface: grow out of one edge with a subtle bounce. */
@Composable
internal fun rememberGlassPop(visible: Boolean): Animatable<Float, *> {
    val progress = remember { Animatable(if (visible) 0f else 1f) }
    LaunchedEffect(visible) {
        if (visible) {
            progress.snapTo(0f)
            progress.animateTo(
                1f,
                spring(dampingRatio = 0.68f, stiffness = 480f)
            )
        } else {
            progress.animateTo(0f, tween(durationMillis = 90, easing = FastOutLinearInEasing))
        }
    }
    return progress
}

/** Applies the pop: scale from [from] to 1 (with spring overshoot), fade 0 → 1, anchored at [origin]. */
internal fun Modifier.glassPop(
    progress: Float,
    origin: TransformOrigin,
    from: Float = 0.86f
): Modifier = graphicsLayer {
    val scale = from + (1f - from) * progress
    scaleX = scale
    scaleY = scale
    alpha = progress.coerceIn(0f, 1f)
    transformOrigin = origin
}

/** Corner radius used by the dialogs; a touch tighter than the flyout. */
internal val DialogCornerRadius: Dp = 26.dp

@Composable
internal fun GlassPanelPadding(): Modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)

@Suppress("unused")
private fun DrawScope.debugNoop() = Unit

internal val GlassShape = RoundedCornerShape(GlassOptics.PanelCornerRadius)
