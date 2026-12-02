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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nextext.sms.ui.util.Haptics
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Crystal Liquid Glass Drop Toggle Shader (API 33+).
 * Mirrors PitchBlackChrome's lower capsule droplet physics: Snell's Law curved edge bending,
 * subtle optical groove & directional Fresnel bevel, clear lens window during travel, and
 * soft translucent glass sheen at rest.
 */
private const val SWITCH_DROP_GLASS_AGSL = """
uniform shader contents;
uniform float2 uSize;
uniform float uProgress;
uniform float uPop;
uniform float uLight;
uniform float4 uAccent;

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
    float thickness = r * (0.68 + 0.14 * uPop);
    float edgeRatio = clamp(distIn / max(thickness, 1.0), 0.0, 1.0);

    // Snell's Law curved edge refraction wrapping the track seam & backdrop around the drop rim
    float bend = pow(1.0 - edgeRatio, 2.2) * (r * (0.48 + 0.42 * uPop));
    float2 lo = float2(1.0);
    float2 hi = uSize - float2(1.0);
    float2 refractCoord = clamp(fragCoord - n * bend, lo, hi);

    // 4-tap sub-pixel AA + subtle rim softness
    half4 c0 = contents.eval(refractCoord);
    half4 c1 = contents.eval(clamp(refractCoord + float2(0.9, 0.9), lo, hi));
    half4 c2 = contents.eval(clamp(refractCoord + float2(-0.9, 0.9), lo, hi));
    half4 c3 = contents.eval(clamp(refractCoord + float2(0.0, -1.0), lo, hi));
    float3 rgb = ((c0 + c1 + c2 + c3) * 0.25).rgb;

    // Gentle saturation boost for refracted theme accent & track highlights
    float luma = dot(rgb, float3(0.299, 0.587, 0.114));
    rgb = mix(float3(luma), rgb, 1.18);

    // Subtle frosted pearl bead lift at rest (clears smoothly into crystal lens when switching)
    float restFrost = mix(0.62, 0.22, uProgress) * (1.0 - 0.72 * uPop);
    rgb = mix(rgb, float3(0.97, 0.98, 1.0), clamp(restFrost, 0.0, 0.75));

    // Subtle surface light lift + bottom 3D bead shading
    rgb = mix(rgb, mix(float3(1.0), uAccent.rgb, 0.12 * uProgress), 0.08 * (1.0 - 0.4 * uPop));
    float bodyShade = smoothstep(-0.15, 1.0, p.y / max(r, 1.0)) * 0.12;
    rgb *= (1.0 - bodyShade);

    // Double-band crystal glass bevel (replaces opaque rubber ring)
    float ratio = clamp(distIn / max(r, 1.0), 0.0, 1.0);
    float outerHairline = smoothstep(0.11, 0.0, ratio);
    float groove = smoothstep(0.05, 0.14, ratio) * (1.0 - smoothstep(0.14, 0.26, ratio));
    rgb *= (1.0 - groove * (0.28 + 0.18 * uPop));
    float innerBevelBand = smoothstep(0.12, 0.24, ratio) * (1.0 - smoothstep(0.24, 0.50, ratio));

    // Directional top-left key specular + secondary bottom rim bounce + dome highlight
    float topLeftLight = clamp(dot(-n, normalize(float2(0.32, 0.95))), 0.0, 1.0);
    float bottomLight = clamp(n.y, 0.0, 1.0);
    float dirLight = pow(topLeftLight, 1.35) * 0.95 + pow(bottomLight, 1.7) * 0.52;

    float fresnelGlow = pow(1.0 - edgeRatio, 2.6) * (0.24 + 0.26 * uPop);
    float spec = (outerHairline * (0.38 + 0.30 * uPop + 0.22 * dirLight) +
                  innerBevelBand * dirLight * (0.24 + 0.34 * uPop) +
                  fresnelGlow * 0.20) * mix(0.85, 0.65, uLight * 0.3);

    // Curved specular dome reflection near top of drop
    float domeGloss = smoothstep(0.20, 0.55, ratio) * smoothstep(0.10, -0.88, p.y / max(r, 1.0)) * 0.24;

    rgb += float3(1.0) * (spec + domeGloss);

    return half4(clamp(rgb, 0.0, 1.0), 1.0);
}
"""

/**
 * Theme-following Crystal Liquid Glass Drop toggle switch with the lower capsule's
 * jelly-velocity + outward droplet pop switching physics.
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
    val accentColor = MaterialTheme.colorScheme.primary
    val backdrop = LocalGlassBackdrop.current

    val trackWidth = 60.dp
    val trackHeight = 30.dp
    val baseThumbWidth = 34.dp
    val baseThumbHeight = 24.dp
    val thumbInset = 3.dp
    val maxTravelDp = trackWidth - baseThumbWidth - thumbInset * 2
    val maxTravelPx = with(density) { maxTravelDp.toPx() }
    val thumbInsetPx = with(density) { thumbInset.toPx() }
    val baseThumbWidthPx = with(density) { baseThumbWidth.toPx() }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }

    // Latch press state briefly so there is zero dip between finger-up and target glide
    var recentPressLatch by remember { mutableStateOf(false) }
    LaunchedEffect(isPressed) {
        if (isPressed) {
            recentPressLatch = true
        } else if (recentPressLatch) {
            delay(120)
            recentPressLatch = false
        }
    }

    val latestChecked by rememberUpdatedState(checked)
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val targetFraction = if (checked) 1f else 0f

    val animatedFraction by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else targetFraction,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassSwitchSlide"
    )

    // Frame-accurate velocity tracker matching PitchBlackChrome's lower capsule jelly physics
    val currentFraction by rememberUpdatedState(animatedFraction)
    val dropVelocity = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var prev = currentFraction
        var prevNanos = withFrameNanos { it }
        while (true) {
            val nanos = withFrameNanos { it }
            val dt = (nanos - prevNanos) / 1_000_000_000f
            if (dt > 0.0001f) {
                val instantaneous = (currentFraction - prev) / dt
                val next = dropVelocity.floatValue * 0.55f + instantaneous * 0.45f
                dropVelocity.floatValue = if (abs(next) < 0.06f) 0f else next
            }
            prev = currentFraction
            prevNanos = nanos
        }
    }

    val slideVelocity = dropVelocity.floatValue
    val slidingSpeed = abs(slideVelocity)
    val approaching = (targetFraction - animatedFraction) * slideVelocity > 0f
    val jelly = (slidingSpeed / 6.5f).coerceIn(0f, 1f)
    val lensWidthDelta = if (approaching) jelly * 0.22f else -jelly * 0.14f
    val lensHeightDelta = if (approaching) -jelly * 0.10f else jelly * 0.11f

    val isSwitching = enabled && (isDragging || isPressed || recentPressLatch || abs(animatedFraction - targetFraction) > 0.02f)

    val popProgress by animateFloatAsState(
        targetValue = if (isSwitching) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glassSwitchPop"
    )

    val offTrackColor = if (isLight) Color(0xFFD6D8DF) else Color(0xFF34353B)
    val onTrackColor = accentColor
    val currentTrackColor = lerp(offTrackColor, onTrackColor, animatedFraction)

    val trackShape = RoundedCornerShape(50)
    val trackLayer = rememberGraphicsLayer()
    var trackOriginInRoot by remember { mutableStateOf(Offset.Zero) }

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

    val pop = popProgress.coerceIn(0f, 1.3f)
    val thumbWidth = baseThumbWidth * (1f + 0.08f * pop + lensWidthDelta).coerceIn(0.84f, 1.28f)
    val thumbHeight = baseThumbHeight * (1f + 0.28f * pop + lensHeightDelta).coerceIn(0.86f, 1.36f)

    Box(
        modifier = modifier
            .size(trackWidth, trackHeight)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .then(toggleModifier),
        contentAlignment = Alignment.CenterStart
    ) {
        // Track recorded into trackLayer; accent fill tracks right behind the gliding drop
        // so the color seam bends & refracts inside the glass bead just like the lower capsule.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { trackOriginInRoot = it.positionInRoot() }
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
                    color = offTrackColor,
                    cornerRadius = CornerRadius(r, r)
                )

                val thumbCenterX = thumbInsetPx + maxTravelPx * animatedFraction + baseThumbWidthPx * 0.5f
                if (animatedFraction > 0.005f) {
                    if (animatedFraction >= 0.96f) {
                        drawRoundRect(
                            color = onTrackColor,
                            cornerRadius = CornerRadius(r, r)
                        )
                    } else {
                        val feather = 8.dp.toPx()
                        val stop1 = ((thumbCenterX - feather) / size.width).coerceIn(0f, 1f)
                        val stop2 = ((thumbCenterX + feather) / size.width).coerceIn(stop1 + 0.001f, 1f)
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                0f to onTrackColor,
                                stop1 to onTrackColor,
                                stop2 to Color.Transparent,
                                1f to Color.Transparent
                            ),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                }

                // Trough depth shadow + crisp outer rim so curved lens refraction stays vivid
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = if (isLight) 0.12f else 0.24f),
                        0.45f to Color.Transparent,
                        1f to Color.White.copy(alpha = if (isLight) 0.16f else 0.06f)
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
        }

        val thumbOffsetX = with(density) {
            val baseX = thumbInsetPx + maxTravelPx * animatedFraction
            val extraWidthPx = (thumbWidth - baseThumbWidth).toPx()
            (baseX - extraWidthPx * 0.5f).roundToInt()
        }

        // Subtle perimeter drop shadow beneath the crystal droplet
        Canvas(
            modifier = Modifier
                .offset { IntOffset(x = thumbOffsetX, y = with(density) { 1.2.dp.roundToPx() }) }
                .requiredSize(thumbWidth, thumbHeight)
        ) {
            val r = size.height * 0.5f
            drawRoundRect(
                color = Color.Black.copy(alpha = if (isLight) 0.12f else 0.26f),
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Crystal Liquid Glass Droplet Thumb
        Box(
            modifier = Modifier
                .offset { IntOffset(x = thumbOffsetX, y = 0) }
                .requiredSize(thumbWidth, thumbHeight)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                RealSwitchDropGlassLayer(
                    trackLayer = trackLayer,
                    trackOriginInRoot = trackOriginInRoot,
                    backdropLayer = backdrop?.backdropLayer,
                    backdropOriginInRoot = backdrop?.backdropOriginInRoot?.invoke() ?: Offset.Zero,
                    accentColor = onTrackColor,
                    progress = animatedFraction,
                    popProgress = pop,
                    isLight = isLight,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                FallbackSwitchDropGlassThumb(
                    trackColor = currentTrackColor,
                    accentColor = onTrackColor,
                    progress = animatedFraction,
                    popProgress = pop,
                    isLight = isLight,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun RealSwitchDropGlassLayer(
    trackLayer: GraphicsLayer,
    trackOriginInRoot: Offset,
    backdropLayer: GraphicsLayer?,
    backdropOriginInRoot: Offset,
    accentColor: Color,
    progress: Float,
    popProgress: Float,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {

    val shader = remember {
        runCatching { RuntimeShader(SWITCH_DROP_GLASS_AGSL) }.getOrNull()
    }
    var thumbOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var thumbSize by remember { mutableStateOf(Size.Zero) }

    Canvas(
        modifier = modifier
            .onGloballyPositioned { coords ->
                thumbOriginInRoot = coords.positionInRoot()
                thumbSize = Size(coords.size.width.toFloat(), coords.size.height.toFloat())
            }
            .clip(RoundedCornerShape(50))
            .graphicsLayer {
                val sh = shader
                if (sh != null && thumbSize.width > 1f && thumbSize.height > 1f) {
                    sh.setFloatUniform("uSize", thumbSize.width, thumbSize.height)
                    sh.setFloatUniform("uProgress", progress.coerceIn(0f, 1f))
                    sh.setFloatUniform("uPop", popProgress.coerceIn(0f, 1f))
                    sh.setFloatUniform("uLight", if (isLight) 1f else 0f)
                    sh.setFloatUniform(
                        "uAccent",
                        accentColor.red,
                        accentColor.green,
                        accentColor.blue,
                        accentColor.alpha
                    )
                    renderEffect = RenderEffect
                        .createRuntimeShaderEffect(sh, "contents")
                        .asComposeRenderEffect()
                }
            }
    ) {
        if (backdropLayer != null) {
            val bx = thumbOriginInRoot.x - backdropOriginInRoot.x
            val by = thumbOriginInRoot.y - backdropOriginInRoot.y
            translate(left = -bx, top = -by) {
                drawLayer(backdropLayer)
            }
        }

        // Composite trackLayer with optical demagnification when the drop swells on switch
        val left = trackOriginInRoot.x - thumbOriginInRoot.x
        val top = trackOriginInRoot.y - thumbOriginInRoot.y
        val pivotY = size.height * 0.5f - top
        val underlayScaleY = 1f - 0.16f * popProgress.coerceIn(0f, 1f)
        translate(left = left, top = top) {
            scale(
                scaleX = 1f,
                scaleY = underlayScaleY,
                pivot = Offset(size.width * 0.5f - left, pivotY)
            ) {
                drawLayer(trackLayer)
            }
        }
    }
}

@Composable
private fun FallbackSwitchDropGlassThumb(
    trackColor: Color,
    accentColor: Color,
    progress: Float,
    popProgress: Float,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val r = size.height * 0.5f
        val corner = CornerRadius(r, r)

        val pearlAlpha = (0.76f + (0.24f - 0.76f) * progress) * (1f - 0.65f * popProgress)
        val coreFill = lerp(trackColor, Color(0xFFF8FAFC), pearlAlpha.coerceIn(0.08f, 0.85f))
        drawRoundRect(
            color = coreFill,
            cornerRadius = corner
        )

        // Subtle curved top gloss & bottom 3D bead shade
        drawRoundRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.50f),
                0.42f to Color.White.copy(alpha = 0.08f),
                0.78f to Color.Transparent,
                1f to Color.Black.copy(alpha = if (isLight) 0.10f else 0.18f)
            ),
            cornerRadius = corner
        )

        // Thin optical refraction bevel hairline
        val inset = 0.75.dp.toPx()
        drawRoundRect(
            brush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.85f),
                0.5f to accentColor.copy(alpha = 0.20f * progress),
                1f to Color.White.copy(alpha = 0.45f)
            ),
            topLeft = Offset(inset, inset),
            size = Size(size.width - inset * 2f, size.height - inset * 2f),
            cornerRadius = CornerRadius(r - inset, r - inset),
            style = Stroke(width = 1.25.dp.toPx())
        )
    }
}
