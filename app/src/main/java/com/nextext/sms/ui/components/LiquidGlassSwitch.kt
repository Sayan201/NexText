package com.nextext.sms.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nextext.sms.ui.util.Haptics
import kotlin.math.roundToInt

/**
 * Apple iOS 26 Liquid Glass capsule toggle shader (API 33+).
 * Renders an elongated frosted-silver bevel ring surrounding a clear refracting glass lens
 * over the switch track, swelling gently on press/drag.
 */
private const val IOS_SWITCH_GLASS_AGSL = """
uniform shader contents;
uniform float2 uSize;
uniform float uProgress;
uniform float uPress;
uniform float uLight;

float sdCapsule(float2 p, float2 halfSize, float r) {
    float2 q = abs(p) - halfSize + float2(r);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0))) - r;
}

half4 main(float2 fragCoord) {
    float2 halfSize = uSize * 0.5;
    float2 p = fragCoord - halfSize;
    float r = halfSize.y;
    float d = sdCapsule(p, halfSize, r);

    if (d > 0.0) {
        return half4(0.0);
    }

    float2 eps = float2(1.2, 0.0);
    float2 grad = float2(
        sdCapsule(p + eps.xy, halfSize, r) - sdCapsule(p - eps.xy, halfSize, r),
        sdCapsule(p + eps.yx, halfSize, r) - sdCapsule(p - eps.yx, halfSize, r)
    );
    float gLen = length(grad);
    float2 n = gLen > 1e-4 ? (grad / gLen) : float2(0.0, -1.0);

    float distIn = -d;
    float ratio = clamp(distIn / max(r, 1.0), 0.0, 1.0);

    // Snell's Law curved edge refraction pulling the track colors around the rim
    float bend = pow(1.0 - ratio, 2.0) * (r * (0.42 + 0.34 * uPress));
    float2 lo = float2(1.0);
    float2 hi = uSize - float2(1.0);
    float2 refractCoord = clamp(fragCoord - n * bend, lo, hi);

    // Soft 4-tap anti-aliased track sample
    half4 s0 = contents.eval(refractCoord);
    half4 s1 = contents.eval(clamp(refractCoord + float2(1.0, 1.0), lo, hi));
    half4 s2 = contents.eval(clamp(refractCoord + float2(-1.0, 1.0), lo, hi));
    half4 s3 = contents.eval(clamp(refractCoord + float2(0.0, -1.2), lo, hi));
    float3 trackRgb = ((s0 + s1 + s2 + s3) * 0.25).rgb;

    // Gentle vividness boost on refracted track color
    float luma = dot(trackRgb, float3(0.299, 0.587, 0.114));
    trackRgb = mix(float3(luma), trackRgb, 1.18);

    // OFF state keeps a luminous pearl-ceramic inner fill so OFF vs ON is unmistakably clear;
    // ON state opens into a clear glossy glass window revealing the rich green track underneath.
    float pearlMix = mix(0.84, 0.14, uProgress) * (1.0 - 0.38 * uPress);
    float3 coreRgb = mix(trackRgb, float3(0.97, 0.98, 1.0), clamp(pearlMix, 0.0, 0.92));

    // Signature iOS 26 outer frosted silver-white bevel ring framing the clear center window
    float ringBand = smoothstep(0.06, 0.17, ratio) * (1.0 - smoothstep(0.28, 0.44, ratio));
    float3 ringBase = mix(float3(0.86, 0.89, 0.91), float3(0.96, 0.97, 0.98), uLight);
    float ringShade = smoothstep(-0.3, 1.0, p.y / max(r, 1.0)) * 0.10;
    float3 ringColor = ringBase * (1.0 - ringShade);
    float ringOpacity = ringBand * mix(0.88, 0.78, uPress);

    float3 rgb = mix(coreRgb, ringColor, ringOpacity);

    // Outer dark/tinted refraction groove right along the capsule silhouette
    float outerLip = 1.0 - smoothstep(0.02, 0.11, ratio);
    rgb *= (1.0 - outerLip * mix(0.18, 0.12, uLight));

    // Crisp inner shadow crease where the frosted bevel meets the clear green/glass window
    float innerCrease = smoothstep(0.26, 0.33, ratio) * (1.0 - smoothstep(0.33, 0.43, ratio));
    rgb *= (1.0 - innerCrease * mix(0.10, 0.14, uProgress));

    // Curved specular gloss along the top inner dome & outer rim
    float topDir = clamp(dot(-n, normalize(float2(0.25, 0.97))), 0.0, 1.0);
    float topArc = smoothstep(0.28, 0.0, ratio) * pow(topDir, 1.6) * 0.32;
    float innerGloss = smoothstep(0.40, 0.65, ratio) * smoothstep(0.15, -0.85, p.y / max(r, 1.0)) * 0.24;
    rgb += float3(1.0) * (topArc + innerGloss);

    return half4(clamp(rgb, 0.0, 1.0), 1.0);
}
"""

/**
 * Apple iOS 26 style Liquid Glass capsule toggle switch.
 */
@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    val trackWidth = 60.dp
    val trackHeight = 30.dp
    val baseThumbWidth = 36.dp
    val baseThumbHeight = 24.dp
    val thumbInset = 3.dp
    val maxTravelDp = trackWidth - baseThumbWidth - thumbInset * 2
    val maxTravelPx = with(density) { maxTravelDp.toPx() }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }

    val latestChecked by rememberUpdatedState(checked)
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)

    val fraction by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else if (checked) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iosSwitchFraction"
    )

    val pressProgress by animateFloatAsState(
        targetValue = if (enabled && (isPressed || isDragging)) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.62f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "iosSwitchPress"
    )

    val offTrackColor = if (isLight) Color(0xFFDCDCE2) else Color(0xFF39393D)
    val onTrackColor = if (isLight) Color(0xFF34C759) else Color(0xFF30D158)
    val currentTrackColor = lerp(offTrackColor, onTrackColor, fraction)

    val trackShape = RoundedCornerShape(50)
    val trackLayer = rememberGraphicsLayer()

    val toggleModifier = if (onCheckedChange != null) {
        Modifier
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null
            ) { next ->
                Haptics.tick(view)
                onCheckedChange(next)
            }
            .pointerInput(enabled, maxTravelPx) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = {
                        isDragging = true
                        dragFraction = if (latestChecked) 1f else 0f
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val delta = if (maxTravelPx > 0f) dragAmount / maxTravelPx else 0f
                        dragFraction = (dragFraction + delta).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        val next = dragFraction >= 0.5f
                        isDragging = false
                        if (next != latestChecked) {
                            Haptics.tick(view)
                            latestOnCheckedChange?.invoke(next)
                        }
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            }
    } else {
        Modifier
    }

    val thumbScale = 1f + 0.14f * pressProgress
    val thumbWidth = baseThumbWidth * thumbScale
    val thumbHeight = baseThumbHeight * thumbScale

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .then(toggleModifier),
        contentAlignment = Alignment.CenterStart
    ) {
        // Track recorded into a layer so the AGSL thumb lens refracts live track colors
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(trackShape)
                .drawWithContent {
                    trackLayer.record {
                        this@drawWithContent.drawContent()
                    }
                    drawLayer(trackLayer)
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.height * 0.5f
                drawRoundRect(
                    color = currentTrackColor,
                    cornerRadius = CornerRadius(r, r)
                )
                // Subtle top inner trough shadow for 3D depth
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = if (isLight) 0.10f else 0.22f),
                        0.45f to Color.Transparent,
                        1f to Color.White.copy(alpha = if (isLight) 0.16f else 0.05f)
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
        }

        // Thumb drop shadow ring (soft outer halo that keeps the center glass lens clear)
        val thumbCenterXFraction = fraction
        val thumbOffsetX = with(density) {
            val baseX = thumbInset.toPx() + maxTravelPx * thumbCenterXFraction
            val extraWidthPx = (thumbWidth - baseThumbWidth).toPx()
            (baseX - extraWidthPx * 0.5f).roundToInt()
        }

        Canvas(
            modifier = Modifier
                .offset { IntOffset(x = thumbOffsetX, y = with(density) { 1.2.dp.roundToPx() }) }
                .requiredSize(thumbWidth, thumbHeight)
        ) {
            val r = size.height * 0.5f
            drawRoundRect(
                color = Color.Black.copy(alpha = if (isLight) 0.14f else 0.30f),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 2.5.dp.toPx())
            )
        }

        // Liquid Glass Capsule Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(x = thumbOffsetX, y = 0) }
                .requiredSize(thumbWidth, thumbHeight)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                RealSwitchGlassThumb(
                    trackLayer = trackLayer,
                    thumbOffsetX = thumbOffsetX.toFloat(),
                    trackHeightPx = with(density) { trackHeight.toPx() },
                    progress = fraction,
                    pressProgress = pressProgress,
                    isLight = isLight,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                FallbackSwitchGlassThumb(
                    trackColor = currentTrackColor,
                    progress = fraction,
                    pressProgress = pressProgress,
                    isLight = isLight,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun RealSwitchGlassThumb(
    trackLayer: androidx.compose.ui.graphics.layer.GraphicsLayer,
    thumbOffsetX: Float,
    trackHeightPx: Float,
    progress: Float,
    pressProgress: Float,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    val shader = remember {
        runCatching { RuntimeShader(IOS_SWITCH_GLASS_AGSL) }.getOrNull()
    }
    val shape = RoundedCornerShape(50)

    Canvas(
        modifier = modifier
            .clip(shape)
            .graphicsLayer {
                val sh = shader
                if (sh != null && size.width > 1f && size.height > 1f) {
                    sh.setFloatUniform("uSize", size.width, size.height)
                    sh.setFloatUniform("uProgress", progress.coerceIn(0f, 1f))
                    sh.setFloatUniform("uPress", pressProgress.coerceIn(0f, 1f))
                    sh.setFloatUniform("uLight", if (isLight) 1f else 0f)
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(sh, "contents")
                        .asComposeRenderEffect()
                }
            }
    ) {
        val offsetY = (trackHeightPx - size.height) * 0.5f
        translate(left = -thumbOffsetX, top = -offsetY) {
            drawLayer(trackLayer)
        }
    }
}

@Composable
private fun FallbackSwitchGlassThumb(
    trackColor: Color,
    progress: Float,
    pressProgress: Float,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.height * 0.5f
        val corner = CornerRadius(r, r)

        // Core translucent lens over track
        val pearlAlpha = ((1f - progress) * 0.85f + 0.15f) * (1f - 0.3f * pressProgress)
        val coreFill = lerp(trackColor, Color(0xFFF7F9FC), pearlAlpha.coerceIn(0.12f, 0.90f))
        drawRoundRect(
            color = coreFill,
            cornerRadius = corner
        )

        // Outer frosted white-silver bezel ring
        val ringStroke = (size.height * 0.16f).coerceAtLeast(3.dp.toPx())
        drawRoundRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.92f),
                0.55f to Color(0xFFE4E7EC).copy(alpha = 0.88f),
                1f to Color(0xFFD1D6DD).copy(alpha = 0.90f)
            ),
            topLeft = Offset(ringStroke * 0.5f, ringStroke * 0.5f),
            size = Size(size.width - ringStroke, size.height - ringStroke),
            cornerRadius = CornerRadius(r - ringStroke * 0.5f, r - ringStroke * 0.5f),
            style = Stroke(width = ringStroke)
        )

        // Top gloss highlight
        drawRoundRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.42f),
                0.45f to Color.Transparent,
                1f to Color.Black.copy(alpha = if (isLight) 0.08f else 0.14f)
            ),
            cornerRadius = corner
        )

        // Crisp outer hairline
        drawRoundRect(
            color = if (progress > 0.5f) {
                Color(0xFF1F7A38).copy(alpha = 0.35f)
            } else {
                Color.Black.copy(alpha = 0.12f)
            },
            topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
            size = Size(size.width - 1.dp.toPx(), size.height - 1.dp.toPx()),
            cornerRadius = corner,
            style = Stroke(width = 0.9.dp.toPx())
        )
    }
}
