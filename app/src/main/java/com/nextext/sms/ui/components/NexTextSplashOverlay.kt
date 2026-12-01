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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SplashAnimationStyle { TYPING_PULSE, QUICK_POP, RIPPLE_BLOOM }

@Composable
fun NexTextSplashOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    style: SplashAnimationStyle = SplashAnimationStyle.TYPING_PULSE,
    iconSize: Dp = 112.dp,
    accentPrimary: Color = Color(0xFF9D4EDD),
    accentSecondary: Color = Color(0xFF00A8FF)
) {
    if (!visible) return
    val backgroundColor = MaterialTheme.colorScheme.background
    val iconScale = remember { Animatable(0.72f) }
    val iconAlpha = remember { Animatable(0f) }
    val glowAlpha = remember { Animatable(0f) }
    val dot1 = remember { Animatable(0f) }
    val dot2 = remember { Animatable(0f) }
    val dot3 = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    LaunchedEffect(style) {
        launch { iconAlpha.animateTo(1f, tween(180, easing = LinearOutSlowInEasing)) }
        launch {
            iconScale.animateTo(
                1f,
                spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
            )
        }
        launch { glowAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) }
        delay(160)
        listOf(dot1, dot2, dot3).forEachIndexed { idx, anim ->
            launch {
                delay(idx * 90L)
                anim.animateTo(1f, tween(150, easing = FastOutSlowInEasing))
                anim.animateTo(0f, tween(170, easing = FastOutSlowInEasing))
            }
        }
        delay(460)
        exitProgress.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    val exit = exitProgress.value
    val overlayAlpha = 1f - exit
    val exitScale = 1f + 1.6f * exit

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor.copy(alpha = overlayAlpha)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(iconSize)
                .graphicsLayer {
                    val s = iconScale.value * exitScale
                    scaleX = s
                    scaleY = s
                    alpha = iconAlpha.value * overlayAlpha
                }
        ) {
            val w = size.width
            val h = size.height

            // Ambient radial glow behind the bubble.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentPrimary.copy(alpha = 0.35f * glowAlpha.value),
                        accentSecondary.copy(alpha = 0.14f * glowAlpha.value),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.5f, h * 0.5f)
            )

            // Rounded chat bubble body.
            val bubbleW = w * 0.74f
            val bubbleH = h * 0.58f
            val left = (w - bubbleW) / 2f
            val top = (h - bubbleH) / 2f - h * 0.04f
            val corner = CornerRadius(w * 0.18f, w * 0.18f)

            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(accentPrimary, accentSecondary),
                    start = Offset(left, top),
                    end = Offset(left + bubbleW, top + bubbleH)
                ),
                topLeft = Offset(left, top),
                size = Size(bubbleW, bubbleH),
                cornerRadius = corner
            )

            // Bubble tail.
            val tailPath = Path().apply {
                moveTo(left + bubbleW * 0.18f, top + bubbleH - 1f)
                lineTo(left + bubbleW * 0.08f, top + bubbleH + h * 0.12f)
                lineTo(left + bubbleW * 0.36f, top + bubbleH - 1f)
                close()
            }
            drawPath(
                path = tailPath,
                brush = Brush.linearGradient(
                    colors = listOf(accentPrimary, accentSecondary),
                    start = Offset(left, top),
                    end = Offset(left + bubbleW, top + bubbleH)
                )
            )

            // Subtle rim highlight.
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(left, top),
                size = Size(bubbleW, bubbleH),
                cornerRadius = corner,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Typing pulse dots.
            val dotRadius = w * 0.052f
            val dotY = top + bubbleH * 0.5f
            val dots = listOf(
                Offset(left + bubbleW * 0.30f, dotY - dot1.value * h * 0.06f),
                Offset(left + bubbleW * 0.50f, dotY - dot2.value * h * 0.06f),
                Offset(left + bubbleW * 0.70f, dotY - dot3.value * h * 0.06f)
            )
            val dotAlphas = listOf(
                0.70f + 0.30f * dot1.value,
                0.70f + 0.30f * dot2.value,
                0.70f + 0.30f * dot3.value
            )
            dots.forEachIndexed { i, center ->
                drawCircle(
                    color = Color.White.copy(alpha = dotAlphas[i]),
                    radius = dotRadius,
                    center = center
                )
            }
        }
    }
}
