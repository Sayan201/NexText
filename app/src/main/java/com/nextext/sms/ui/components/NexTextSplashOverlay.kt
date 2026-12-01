package com.nextext.sms.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Icon-only app opening animation presets for NexText.
 */
enum class SplashAnimationStyle {
    /** Tile spring + sweeping neon ribbons + bouncy frosted bubble + lively 3-dot wave (~1050ms). */
    TYPING_PULSE,

    /** Snappy spring assembly with quick 3-dot pop and crisp reveal (~700ms). */
    QUICK_POP,

    /** Expanding dual-tone cyan & violet concentric ripples behind the animated icon (~1150ms). */
    RIPPLE_BLOOM
}

/**
 * Lively, multi-layered icon-based opening animation overlay for NexText (zero text).
 *
 * Recreates the obsidian squircle + sweeping cyan/violet neon corner waves +
 * frosted 3D glass speech bubble + three independently bouncing white dots
 * using pure Jetpack Compose Canvas & Animatable (no extra Gradle dependencies).
 *
 * Replace the text-based `if (showSplash)` block in `MainActivity.kt` with:
 * ```kotlin
 * Box(modifier = Modifier.fillMaxSize()) {
 *     NexTextApp(/* existing parameters */)
 *     NexTextSplashOverlay(
 *         visible = showSplash,
 *         onFinished = { showSplash = false }
 *     )
 * }
 * ```
 */
@Composable
fun NexTextSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    style: SplashAnimationStyle = SplashAnimationStyle.TYPING_PULSE,
    iconSize: Dp = 120.dp,
    accentPrimary: Color = Color(0xFFA855F7),   // Neon violet-magenta (bottom-right)
    accentSecondary: Color = Color(0xFF00B4FF)  // Electric cyan-blue (top-left)
) {
    if (!visible) return

    val backgroundColor = MaterialTheme.colorScheme.background

    // Layered choreography animatables
    val tileScale = remember { Animatable(0.62f) }
    val tileAlpha = remember { Animatable(0f) }
    val waveSweep = remember { Animatable(0f) }
    val bubbleScale = remember { Animatable(0.45f) }
    val bubbleAlpha = remember { Animatable(0f) }
    val sheenProgress = remember { Animatable(-0.6f) }

    // Independent pop-in & bounce wave for each of the 3 dots
    val dot1Scale = remember { Animatable(0f) }
    val dot2Scale = remember { Animatable(0f) }
    val dot3Scale = remember { Animatable(0f) }
    val dot1Bounce = remember { Animatable(0f) }
    val dot2Bounce = remember { Animatable(0f) }
    val dot3Bounce = remember { Animatable(0f) }

    val ripple1 = remember { Animatable(0f) }
    val ripple2 = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(style) {
        // Phase 1: Obsidian squircle tile springs in & neon corner waves sweep open
        launch { tileAlpha.animateTo(1f, tween(150, easing = LinearOutSlowInEasing)) }
        launch {
            tileScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            waveSweep.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }

        // Phase 2: Frosted 3D speech bubble pops in with its own playful spring
        launch {
            delay(75)
            launch { bubbleAlpha.animateTo(1f, tween(140, easing = LinearOutSlowInEasing)) }
            bubbleScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }

        // Diagonal specular sheen gliding across the frosted glass
        launch {
            delay(200)
            sheenProgress.animateTo(1.6f, tween(480, easing = FastOutSlowInEasing))
        }

        // Phase 3: Three white dots pop in sequentially, then do a lively typing bounce wave
        val dotScales = listOf(dot1Scale, dot2Scale, dot3Scale)
        val dotBounces = listOf(dot1Bounce, dot2Bounce, dot3Bounce)

        when (style) {
            SplashAnimationStyle.TYPING_PULSE -> {
                delay(150)
                dotScales.forEachIndexed { idx, sAnim ->
                    launch {
                        delay(idx * 65L)
                        sAnim.animateTo(
                            1f,
                            spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium)
                        )
                    }
                }
                delay(170)
                dotBounces.forEachIndexed { idx, bAnim ->
                    launch {
                        delay(idx * 85L)
                        bAnim.animateTo(1f, tween(135, easing = FastOutSlowInEasing))
                        bAnim.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                    }
                }
                delay(410)
            }

            SplashAnimationStyle.QUICK_POP -> {
                delay(110)
                dotScales.forEachIndexed { idx, sAnim ->
                    launch {
                        delay(idx * 45L)
                        sAnim.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                    }
                }
                delay(110)
                dotBounces.forEachIndexed { idx, bAnim ->
                    launch {
                        delay(idx * 45L)
                        bAnim.animateTo(0.85f, tween(100, easing = FastOutSlowInEasing))
                        bAnim.animateTo(0f, tween(110, easing = FastOutSlowInEasing))
                    }
                }
                delay(210)
            }

            SplashAnimationStyle.RIPPLE_BLOOM -> {
                delay(130)
                launch { ripple1.animateTo(1f, tween(640, easing = FastOutSlowInEasing)) }
                launch {
                    delay(150)
                    ripple2.animateTo(1f, tween(640, easing = FastOutSlowInEasing))
                }
                dotScales.forEachIndexed { idx, sAnim ->
                    launch {
                        delay(idx * 60L)
                        sAnim.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMedium))
                    }
                }
                delay(180)
                dotBounces.forEachIndexed { idx, bAnim ->
                    launch {
                        delay(idx * 85L)
                        bAnim.animateTo(1f, tween(135, easing = FastOutSlowInEasing))
                        bAnim.animateTo(0f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium))
                    }
                }
                delay(510)
            }
        }

        // Phase 4: Zoom-through & dissolve into NexTextApp
        exitProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    val exit = exitProgress.value
    val overlayAlpha = (1f - exit).coerceIn(0f, 1f)
    val combinedScale = tileScale.value * (1f + 1.48f * exit)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor.copy(alpha = overlayAlpha)),
        contentAlignment = Alignment.Center
    ) {
        // Optional dual-tone ripple rings
        if (style == SplashAnimationStyle.RIPPLE_BLOOM) {
            Canvas(
                modifier = Modifier
                    .size(iconSize * 3f)
                    .graphicsLayer { alpha = overlayAlpha }
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseR = iconSize.toPx() * 0.46f
                val maxR = size.minDimension * 0.48f
                listOf(ripple1.value to accentSecondary, ripple2.value to accentPrimary).forEach { (p, col) ->
                    if (p > 0f && p < 1f) {
                        drawCircle(
                            color = col.copy(alpha = (1f - p) * 0.52f),
                            radius = baseR + (maxR - baseR) * p,
                            center = center,
                            style = Stroke(width = (3.5f * (1f - p * 0.6f)).dp.toPx())
                        )
                    }
                }
            }
        }

        // Dual-tone ambient neon halo (top-left cyan + bottom-right violet)
        Canvas(
            modifier = Modifier
                .size(iconSize * 2.5f)
                .graphicsLayer {
                    val s = 0.82f + 0.25f * waveSweep.value + 0.6f * exit
                    scaleX = s
                    scaleY = s
                    alpha = waveSweep.value * overlayAlpha * 0.60f
                }
        ) {
            val r = size.minDimension * 0.44f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentSecondary.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(size.width * 0.36f, size.height * 0.36f),
                    radius = r
                ),
                radius = r,
                center = Offset(size.width * 0.36f, size.height * 0.36f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentPrimary.copy(alpha = 0.58f), Color.Transparent),
                    center = Offset(size.width * 0.64f, size.height * 0.64f),
                    radius = r
                ),
                radius = r,
                center = Offset(size.width * 0.64f, size.height * 0.64f)
            )
        }

        // Lively Multi-Layered Vector Icon in NexText's Exact Neon-Glass Style
        Canvas(
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    scaleX = combinedScale
                    scaleY = combinedScale
                    alpha = tileAlpha.value * overlayAlpha
                }
        ) {
            val w = size.width
            val h = size.height
            val corner = w * 0.245f

            val tileClip = Path().apply {
                addRoundRect(RoundRect(Rect(0f, 0f, w, h), CornerRadius(corner, corner)))
            }

            clipPath(tileClip) {
                // 1. Deep obsidian base
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF070A14), Color(0xFF040409), Color(0xFF0B0616)),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    )
                )

                // 2. Top-left sweeping electric cyan-to-cobalt curved wave
                val ws = waveSweep.value
                val tlShift = (1f - ws) * -w * 0.28f
                val topLeftWave = Path().apply {
                    moveTo(tlShift, tlShift)
                    lineTo(w * 0.56f + tlShift, tlShift)
                    cubicTo(
                        w * 0.40f + tlShift, h * 0.16f + tlShift,
                        w * 0.12f + tlShift, h * 0.18f + tlShift,
                        tlShift, h * 0.62f + tlShift
                    )
                    close()
                }
                drawPath(
                    path = topLeftWave,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00E5FF),
                            accentSecondary,
                            Color(0xFF1D4ED8).copy(alpha = 0.85f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w * 0.45f, h * 0.52f)
                    )
                )

                // Soft cyan atmospheric bleed behind the bubble
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentSecondary.copy(alpha = 0.36f * ws), Color.Transparent),
                        center = Offset(w * 0.16f, h * 0.22f),
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.16f, h * 0.22f)
                )

                // 3. Bottom-right sweeping neon violet-to-magenta curved wave
                val brShift = (1f - ws) * w * 0.28f
                val bottomRightWave = Path().apply {
                    moveTo(w + brShift, h + brShift)
                    lineTo(w * 0.46f + brShift, h + brShift)
                    cubicTo(
                        w * 0.62f + brShift, h * 0.80f + brShift,
                        w * 0.88f + brShift, h * 0.78f + brShift,
                        w + brShift, h * 0.42f + brShift
                    )
                    close()
                }
                drawPath(
                    path = bottomRightWave,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFE879F9),
                            accentPrimary,
                            Color(0xFF4C1D95).copy(alpha = 0.90f)
                        ),
                        start = Offset(w, h),
                        end = Offset(w * 0.50f, h * 0.48f)
                    )
                )

                // Soft violet atmospheric bleed behind bottom-right of bubble
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentPrimary.copy(alpha = 0.42f * ws), Color.Transparent),
                        center = Offset(w * 0.84f, h * 0.78f),
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.84f, h * 0.78f)
                )

                // 4. Animated 3D Frosted Glass Speech Bubble
                val bScale = bubbleScale.value
                val bAlpha = bubbleAlpha.value
                if (bAlpha > 0.01f) {
                    scale(scale = bScale, pivot = Offset(w * 0.5f, h * 0.48f)) {
                        val bLeft = w * 0.135f
                        val bTop = h * 0.225f
                        val bW = w * 0.73f
                        val bH = h * 0.47f
                        val bR = h * 0.215f

                        val bubblePath = Path().apply {
                            // Top-left to top-right
                            moveTo(bLeft + bR, bTop)
                            lineTo(bLeft + bW - bR, bTop)
                            // Right pill arc
                            cubicTo(
                                bLeft + bW, bTop,
                                bLeft + bW, bTop + bH * 0.12f,
                                bLeft + bW, bTop + bH * 0.50f
                            )
                            cubicTo(
                                bLeft + bW, bTop + bH * 0.88f,
                                bLeft + bW - bR * 0.35f, bTop + bH,
                                bLeft + bW - bR, bTop + bH
                            )
                            // Bottom edge into smooth curved tail
                            lineTo(bLeft + bW * 0.40f, bTop + bH)
                            cubicTo(
                                bLeft + bW * 0.32f, bTop + bH + h * 0.03f,
                                bLeft + bW * 0.21f, bTop + bH + h * 0.095f,
                                bLeft + bW * 0.155f, bTop + bH + h * 0.115f
                            )
                            // Tail tip rounded turn back up to left side
                            cubicTo(
                                bLeft + bW * 0.12f, bTop + bH + h * 0.125f,
                                bLeft + bW * 0.11f, bTop + bH + h * 0.095f,
                                bLeft + bW * 0.125f, bTop + bH + h * 0.055f
                            )
                            lineTo(bLeft + bW * 0.155f, bTop + bH - h * 0.025f)
                            // Left pill arc
                            cubicTo(
                                bLeft + bW * 0.02f, bTop + bH * 0.86f,
                                bLeft, bTop + bH * 0.70f,
                                bLeft, bTop + bH * 0.50f
                            )
                            cubicTo(
                                bLeft, bTop + bH * 0.12f,
                                bLeft + bR * 0.35f, bTop,
                                bLeft + bR, bTop
                            )
                            close()
                        }

                        // Soft drop shadow behind bubble
                        drawPath(
                            path = bubblePath,
                            color = Color.Black.copy(alpha = 0.45f * bAlpha),
                            style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
                        )

                        // Smoked frosted glass body fill
                        drawPath(
                            path = bubblePath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF284878).copy(alpha = 0.72f * bAlpha),
                                    Color(0xFF141724).copy(alpha = 0.84f * bAlpha),
                                    Color(0xFF2C184A).copy(alpha = 0.78f * bAlpha)
                                ),
                                start = Offset(bLeft, bTop),
                                end = Offset(bLeft + bW, bTop + bH)
                            )
                        )

                        // Inner glossy top dome reflection + cyan/violet edge blooms clipped to bubble
                        clipPath(bubblePath) {
                            drawOval(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.34f * bAlpha),
                                        Color.White.copy(alpha = 0.06f * bAlpha),
                                        Color.Transparent
                                    ),
                                    startY = bTop,
                                    endY = bTop + bH * 0.56f
                                ),
                                topLeft = Offset(bLeft + bW * 0.04f, bTop - bH * 0.06f),
                                size = Size(bW * 0.92f, bH * 0.54f)
                            )

                            // Left cyan inner glow
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(accentSecondary.copy(alpha = 0.55f * bAlpha), Color.Transparent),
                                    center = Offset(bLeft, bTop + bH * 0.45f),
                                    radius = bW * 0.42f
                                ),
                                radius = bW * 0.42f,
                                center = Offset(bLeft, bTop + bH * 0.45f),
                                blendMode = BlendMode.Screen
                            )

                            // Bottom-right neon violet inner glow
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(accentPrimary.copy(alpha = 0.65f * bAlpha), Color.Transparent),
                                    center = Offset(bLeft + bW * 0.88f, bTop + bH * 0.85f),
                                    radius = bW * 0.45f
                                ),
                                radius = bW * 0.45f,
                                center = Offset(bLeft + bW * 0.88f, bTop + bH * 0.85f),
                                blendMode = BlendMode.Screen
                            )

                            // Diagonal specular glass sheen pass
                            val sp = sheenProgress.value
                            if (sp > -0.55f && sp < 1.55f) {
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.26f * bAlpha),
                                            Color.Transparent
                                        ),
                                        start = Offset(w * (sp - 0.30f), 0f),
                                        end = Offset(w * (sp + 0.30f), h)
                                    ),
                                    blendMode = BlendMode.Screen
                                )
                            }
                        }

                        // Crisp glowing frosted rim stroke (cyan-white top-left -> violet bottom-right)
                        drawPath(
                            path = bubblePath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFE0F7FF).copy(alpha = 0.92f * bAlpha),
                                    Color(0xFF93C5FD).copy(alpha = 0.58f * bAlpha),
                                    Color(0xFFD8B4FE).copy(alpha = 0.90f * bAlpha)
                                ),
                                start = Offset(bLeft, bTop),
                                end = Offset(bLeft + bW, bTop + bH)
                            ),
                            style = Stroke(width = w * 0.017f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )

                        // 5. Three lively, independently popping & bouncing white dots
                        val dotCenterY = bTop + bH * 0.48f
                        val dotSpacing = bW * 0.215f
                        val centerX = bLeft + bW * 0.50f
                        val baseDotR = w * 0.048f
                        val maxLift = h * 0.062f

                        val dots = listOf(
                            Triple(centerX - dotSpacing, dot1Scale.value, dot1Bounce.value),
                            Triple(centerX, dot2Scale.value, dot2Bounce.value),
                            Triple(centerX + dotSpacing, dot3Scale.value, dot3Bounce.value)
                        )

                        dots.forEach { (dx, dScale, dBounce) ->
                            if (dScale > 0.01f) {
                                val cy = dotCenterY - dBounce * maxLift
                                val r = baseDotR * dScale * (1f + 0.16f * dBounce)

                                // Soft luminous halo around each dot
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = (0.35f + 0.35f * dBounce) * bAlpha),
                                            Color.Transparent
                                        ),
                                        center = Offset(dx, cy),
                                        radius = r * 2.1f
                                    ),
                                    radius = r * 2.1f,
                                    center = Offset(dx, cy),
                                    blendMode = BlendMode.Screen
                                )

                                // Crisp luminous white dot
                                drawCircle(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = bAlpha),
                                            Color(0xFFE2EEFF).copy(alpha = bAlpha)
                                        ),
                                        startY = cy - r,
                                        endY = cy + r
                                    ),
                                    radius = r,
                                    center = Offset(dx, cy)
                                )
                            }
                        }
                    }
                }
            }

            // Subtle outer glass rim around the obsidian squircle
            drawPath(
                path = tileClip,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.26f),
                        Color.White.copy(alpha = 0.06f),
                        accentPrimary.copy(alpha = 0.32f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                style = Stroke(width = w * 0.014f)
            )
        }
    }
}