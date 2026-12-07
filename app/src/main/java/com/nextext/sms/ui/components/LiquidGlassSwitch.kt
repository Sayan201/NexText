package com.nextext.sms.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.nextext.sms.ui.util.Haptics
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Toggle switch combining `bilalgursen/liquid-glass` spring & flick physics with NexText's
 * bottom-capsule 3D Liquid Glass double-bevel optics (`LIQUID_GLASS_REFRACTION_AGSL`).
 *
 * Uses an explicit Compose `Layout` placing the expanded shader node at exact `(leftPx, topPx)`
 * while reporting the track's own `62 × 28 dp` bounds to parent rows so alignment never drifts.
 */

private const val REPO_TRACK_W = 133f
private const val REPO_TRACK_H = 60f
private const val REPO_KNOB_W = 78f
private const val REPO_KNOB_H = 48f
private const val LENS_SCALE = 1.42f
private const val KNOB_BOUNCE = 0.28f
private const val FLICK_SPEED = 0.11f
private const val FLICK_WINDOW_MS = 80L

// Crisp tap-pulse matching the lower capsule's 120ms latch so toggles feel immediate, never sluggish
private const val TAP_LENS_HOLD_MS = 125L

// LIGHT pointer wash dynamics
private const val LIGHT_RISE_OMEGA = 32f
private const val LIGHT_RISE_ZETA = 0.82f
private const val LIGHT_FADE_OMEGA = 22f
private const val LIGHT_STRENGTH_LIGHT = 0.26f
private const val LIGHT_STRENGTH_DARK = 0.22f

private const val OPTIC_K = (REPO_KNOB_H * LENS_SCALE) / 120f

private const val SWITCH_LENS_AGSL = """
uniform shader contents;
uniform float2 uSize;
uniform float uUnit;
uniform float2 uCenter;
uniform float2 uHalf;
uniform float uRadius;
uniform float uBevel;
uniform float uRefract;
uniform float uMag;
uniform float uDisp;
uniform float uFrost;
uniform float uClear;
uniform float uRim;
uniform float uCaustic;
uniform float uDevicePx;
uniform float3 uSurface;
uniform float3 uAccent;
uniform float3 uFrostCenter;
uniform float3 uFrostEdge;
uniform float uShadow;
uniform float uShSoft;
uniform float uShOff;
uniform float4 uLight;

float ss(float a, float b, float x) {
    float t = clamp((x - a) / (b - a), 0.0, 1.0);
    return t * t * (3.0 - 2.0 * t);
}

float sdRB(float2 local, float2 half, float r) {
    float2 q = abs(local) - half + float2(r);
    return length(max(q, float2(0.0))) + min(max(q.x, q.y), 0.0) - r;
}

float heightAt(float2 local, float2 half, float r, float bevel) {
    float d = sdRB(local, half, r);
    float t = pow(clamp(-d / max(bevel, 0.001), 0.0, 1.0), 0.7142857142857143);
    return sqrt(max(0.0, 1.0 - (1.0 - t) * (1.0 - t)));
}

float3 backAt(float2 px) {
    float2 c = clamp(px, float2(0.0), uSize - float2(1.0));
    half4 t = contents.eval(c);
    float3 rgb = float3(float(t.r), float(t.g), float(t.b));
    float a = float(t.a);
    return rgb + (1.0 - a) * uSurface;
}

half4 main(float2 fragCoord) {
    float2 local = fragCoord / uUnit - uCenter;
    float d = sdRB(local, uHalf, uRadius);

    // Anti-aliased capsule lens mask (allowed to swell freely outside the track).
    float aa = max(uDevicePx, 0.0001);
    float mask = ss(aa, -aa, d);

    // Soft glass drop shadow fading cleanly before node boundaries.
    float shadow = 0.0;
    if (uShadow > 0.001) {
        float2 qN = abs(local - float2(0.0, uShOff)) - uHalf + float2(uRadius);
        float2 qF = abs(local - float2(0.0, uShOff * 1.6)) - uHalf + float2(uRadius);
        float dN = length(max(qN, float2(0.0))) + min(max(qN.x, qN.y), 0.0) - uRadius;
        float dF = length(max(qF, float2(0.0))) + min(max(qF.x, qF.y), 0.0) - uRadius;
        float rawShadow = clamp(
            (1.0 - ss(-6.0, uShSoft, dN)) * uShadow +
            (1.0 - ss(-10.0, uShSoft * 1.5, dF)) * uShadow,
            0.0, 0.85);
        rawShadow *= ss(-0.1, 0.9, local.y / max(uHalf.y, 1.0)) * 0.92 + 0.08;
        rawShadow *= ss(-4.0, 14.0, d);
        float edgeDist = min(min(fragCoord.x, fragCoord.y), min(uSize.x - fragCoord.x, uSize.y - fragCoord.y));
        float borderFade = ss(0.0, 14.0, edgeDist);
        float keepLinear = clamp(1.0 - rawShadow * borderFade, 0.0, 1.0);
        shadow = clamp(1.0 - pow(keepLinear, 0.4545454545), 0.0, 0.85);
    }

    float3 glass = float3(0.0);
    if (mask > 0.001) {
        float distIn = max(-d * uUnit, 0.0);
        float thickness = mix(20.0, 30.0, uClear);
        float edgeRatio = clamp(distIn / thickness, 0.0, 1.0);

        float h = heightAt(local, uHalf, uRadius, uBevel);
        float depth = clamp(1.0 - h, 0.0, 1.0);
        float edge = 1.0 - edgeRatio;

        float dX = sdRB(local + float2(1.25, 0.0), uHalf, uRadius);
        float dY = sdRB(local + float2(0.0, 1.25), uHalf, uRadius);
        float2 sdfDir = normalize(float2(dX - d, dY - d) + float2(0.000001));
        float2 n = -sdfDir;

        // Bottom-capsule style vertical demagnification pinch + curved Snell wall bending + chromatic dispersion.
        float2 pinched = float2(
            local.x / (1.0 + uMag * h * 0.55),
            local.y * (1.0 + 0.20 * uClear * h)
        );
        float2 refr = n * uRefract * pow(edge, 1.85);
        float disp = uDisp * 0.35;
        float2 atG = (uCenter + pinched + refr) * uUnit;
        float2 atR = (uCenter + pinched + refr * (1.0 + disp)) * uUnit;
        float2 atB = (uCenter + pinched + refr * (1.0 - disp)) * uUnit;
        glass = float3(backAt(atR).r, backAt(atG).g, backAt(atB).b);

        // Optical rim softness in the curved bevel wall (matches LIQUID_GLASS_REFRACTION_AGSL).
        float rimBlur = 1.8 * edge * (0.4 + 0.6 * uClear);
        if (rimBlur > 0.25) {
            float bStep = rimBlur * uUnit;
            float3 s1 = backAt(atG + float2(bStep, 0.0));
            float3 s2 = backAt(atG - float2(bStep, 0.0));
            float3 s3 = backAt(atG + float2(0.0, bStep));
            float3 s4 = backAt(atG - float2(0.0, bStep));
            glass = mix(glass, (glass + s1 + s2 + s3 + s4) * 0.2, 0.55);
        }

        // Gentle saturation lift + curved milky mist so the droplet has real optical density (never a flat clear film).
        float luma = dot(glass, float3(0.299, 0.587, 0.114));
        glass = mix(float3(luma), glass, 1.14);

        float3 frostTone = mix(uFrostCenter, uFrostEdge, pow(depth, 1.35));
        glass = mix(glass, frostTone, uFrost);

        // Convex 3D dome highlight across top + subtle lower curvature depth shading.
        float ny = clamp(local.y / max(uHalf.y, 1.0), -1.0, 1.0);
        float nx = clamp(local.x / max(uHalf.x, 1.0), -1.0, 1.0);
        float topDome = ss(0.15, -0.92, ny) * (1.0 - abs(nx) * 0.22);
        glass = mix(glass, float3(1.0), topDome * (0.12 + 0.14 * uClear));
        float bodyShade = ss(-0.1, 1.0, ny) * (0.08 + 0.06 * uClear);
        glass *= (1.0 - bodyShade);

        // Signature Bottom-Capsule 3D Double-Band Bevel: outer hairline -> dark TIR groove -> bright directional inner bevel.
        float outerHairline = ss(2.6, 0.0, distIn);
        float groove = ss(1.3, 3.8, distIn) * (1.0 - ss(3.8, 8.2, distIn));
        glass *= (1.0 - (0.34 + 0.24 * uClear) * groove * clamp(uRim, 0.0, 1.2));
        float innerBevelBand = ss(3.4, 8.4, distIn) * (1.0 - ss(8.4, 21.0, distIn));

        float topLeftLight = clamp(dot(-n, normalize(float2(0.35, 0.94))), 0.0, 1.0);
        float bottomLight = clamp(n.y, 0.0, 1.0);
        float dirLight = pow(topLeftLight, 1.3) * 0.95 + pow(bottomLight, 1.6) * 0.55;

        float fresnelGlow = pow(edge, 2.8) * (0.28 + 0.34 * uClear);
        float hairline = outerHairline * (0.48 + 0.32 * uClear + 0.25 * dirLight);
        float bead = innerBevelBand * dirLight * (0.26 + 0.58 * uClear) + fresnelGlow * 0.28;
        float spec = (hairline + bead) * uRim;

        float3 rimColor = mix(float3(0.95, 0.97, 1.0), mix(uAccent, float3(1.0), 0.55), 0.22 * uClear);
        glass += rimColor * spec;

        // Soft caustic glow along bottom bevel.
        glass += float3(1.0, 0.95, 0.90) * (ss(0.58, 0.95, depth) * (bottomLight * 0.85 + 0.15) * uCaustic);

        // Internal LIGHT pointer glow under the touch point.
        if (uLight.w > 0.001) {
            float lightFalloff = max(1.0 - length(local - uLight.xy) / max(uLight.z, 0.001), 0.0);
            glass = mix(glass, float3(1.0), clamp(uLight.w, 0.0, 1.0) * lightFalloff);
        }

        glass = clamp(glass, 0.0, 1.0);
    }

    half4 base = contents.eval(clamp(fragCoord, float2(0.0), uSize - float2(1.0)));
    float3 brgb = float3(float(base.r), float(base.g), float(base.b));
    float ba = float(base.a);
    float keep = 1.0 - shadow;
    float3 srgb = brgb * keep;
    float sa = ba + (1.0 - ba) * shadow;
    float3 outRgb = srgb * (1.0 - mask) + glass * mask;
    float outA = sa * (1.0 - mask) + mask;
    return half4(outRgb, outA);
}
"""

private class SpringState(var x: Float = 0f, var v: Float = 0f)

private fun mix(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/** Damped spring integrator from physics.ts `stepSpring`. */
private fun stepSpring(s: SpringState, target: Float, omega: Float, zeta: Float, dt: Float): Boolean {
    val d = s.x - target
    if (zeta > 0.9995f) {
        val b = s.v + omega * d
        val e = exp((-omega * dt).toDouble()).toFloat()
        s.x = target + (d + b * dt) * e
        s.v = (s.v - omega * b * dt) * e
    } else {
        val wd = omega * sqrt(1f - zeta * zeta)
        val b = (s.v + zeta * omega * d) / wd
        val e = exp((-zeta * omega * dt).toDouble()).toFloat()
        val cos = kotlin.math.cos(wd * dt)
        val sin = kotlin.math.sin(wd * dt)
        val x = (d * cos + b * sin) * e
        s.x = target + x
        s.v = e * wd * (b * cos - d * sin) - zeta * omega * x
    }
    val settled = abs(s.x - target) < 5e-4f * max(1f, abs(target)) && abs(s.v) < 0.005f
    if (settled) {
        s.x = target
        s.v = 0f
    }
    return !settled
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    surfaceColor: Color = Color.Unspecified
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val viewConfig = LocalViewConfiguration.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val accent = MaterialTheme.colorScheme.primary
    val resolvedSurface = if (surfaceColor != Color.Unspecified) surfaceColor else MaterialTheme.colorScheme.background

    val trackW = 62.dp
    val trackH = 28.dp
    val knobW = 36.dp
    val knobH = 22.dp
    val inset = (trackH - knobH) / 2
    val travel = trackW - knobW - inset * 2
    val travelPx = with(density) { travel.toPx() }
    val unitDp = trackH.value / REPO_TRACK_H
    val unitPx = with(density) { trackH.toPx() } / REPO_TRACK_H

    val pos = remember { SpringState(if (checked) 1f else 0f) }
    val press = remember { SpringState() }
    val lightGlow = remember { SpringState() }
    var posValue by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    var posVelocity by remember { mutableFloatStateOf(0f) }
    var pressValue by remember { mutableFloatStateOf(0f) }
    var lightGlowValue by remember { mutableFloatStateOf(0f) }

    var dragging by remember { mutableStateOf(false) }
    var dragPos by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    var pressed by remember { mutableStateOf(false) }
    var pulseTrigger by remember { mutableIntStateOf(0) }
    var pulseActive by remember { mutableStateOf(false) }
    var mounted by remember { mutableStateOf(false) }
    var lightOffsetDesign by remember { mutableStateOf(Offset.Zero) }

    val latestChecked by rememberUpdatedState(checked)
    val latestOnCheckedChange by rememberUpdatedState(onCheckedChange)

    LaunchedEffect(checked) {
        if (!mounted) {
            mounted = true
        } else {
            pulseTrigger++
        }
    }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            pulseActive = true
            delay(TAP_LENS_HOLD_MS)
            pulseActive = false
        }
    }

    // Geometry in dp relative to the track's top-left (0, 0), giving headroom for jelly stretch
    val maxHalfW = mix(REPO_KNOB_W / 2f, REPO_KNOB_W * LENS_SCALE / 2f, 1.18f) * unitDp * 1.14f
    val maxHalfH = mix(REPO_KNOB_H / 2f, REPO_KNOB_H * LENS_SCALE / 2f, 1.18f) * unitDp * 1.10f
    val minCenterX = inset.value + knobW.value / 2f
    val maxCenterX = minCenterX + travel.value * 1.1f
    val padX = 16f
    val padTop = 14f
    val padBottom = 18f
    val nodeLeftDp = minCenterX - maxHalfW - padX
    val nodeTopDp = trackH.value / 2f - maxHalfH - padTop
    val nodeWDp = (maxCenterX + maxHalfW + padX) - nodeLeftDp
    val nodeHDp = (trackH.value / 2f + maxHalfH + padBottom) - nodeTopDp

    LaunchedEffect(checked, dragging, pressed, pulseActive) {
        var last = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            var dt = (now - last) / 1_000_000_000f
            last = now
            if (dt > 0.05f) dt = 0.05f
            if (dt <= 0f) continue

            val target = if (dragging) dragPos else if (checked) 1f else 0f
            val travelling = !dragging && abs(pos.x - target) > 0.06f
            val a = if (dragging) {
                stepSpring(pos, target, 48f, 0.999f, dt)
            } else {
                stepSpring(pos, target, 26f, 1f - KNOB_BOUNCE, dt)
            }
            val lensOpen = pressed || dragging || travelling || pulseActive
            val b = stepSpring(press, if (lensOpen) 1f else 0f, 28f, 0.70f, dt)
            val c = if (pressed) {
                stepSpring(lightGlow, 1f, LIGHT_RISE_OMEGA, LIGHT_RISE_ZETA, dt)
            } else {
                stepSpring(lightGlow, 0f, LIGHT_FADE_OMEGA, 1f, dt)
            }
            posValue = pos.x
            posVelocity = pos.v
            pressValue = press.x
            lightGlowValue = lightGlow.x
            if (!a && !b && !c && !dragging && !pulseActive) break
        }
    }

    val gestureModifier = if (onCheckedChange != null) {
        val touchSlop = viewConfig.touchSlop
        Modifier
            .semantics(mergeDescendants = false) {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                if (!enabled) {
                    disabled()
                } else {
                    onClick {
                        Haptics.tick(view)
                        latestOnCheckedChange?.invoke(!latestChecked)
                        true
                    }
                }
            }
            .pointerInput(enabled, travelPx, unitPx) {
                if (!enabled) return@pointerInput
                val trail = ArrayDeque<Pair<Float, Long>>()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startX = down.position.x
                    val startY = down.position.y
                    val startPos = posValue
                    var moved = false
                    var isDragging = false

                    val knobCxPx = with(density) { (minCenterX + travel.value * startPos).dp.toPx() }
                    val knobCyPx = with(density) { (trackH.value * 0.5f).dp.toPx() }
                    val safeUnit = unitPx.coerceAtLeast(0.1f)
                    lightOffsetDesign = Offset(
                        ((startX - knobCxPx) / safeUnit).coerceIn(-REPO_KNOB_W * 0.45f, REPO_KNOB_W * 0.45f),
                        ((startY - knobCyPx) / safeUnit).coerceIn(-REPO_KNOB_H * 0.45f, REPO_KNOB_H * 0.45f)
                    )

                    pressed = true
                    trail.clear()
                    trail.addLast(startX to SystemClock.uptimeMillis())

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            pressed = false
                            if (isDragging) {
                                change.consume()
                                val first = trail.firstOrNull()
                                val last = trail.lastOrNull()
                                val span = if (first != null && last != null) last.second - first.second else 0L
                                val speed = if (first != null && last != null && span in 1..(FLICK_WINDOW_MS * 2)) {
                                    (last.first - first.first) / span
                                } else 0f
                                val next = when {
                                    !moved -> !latestChecked
                                    abs(speed) >= FLICK_SPEED -> speed > 0f
                                    else -> dragPos > 0.5f
                                }
                                dragging = false
                                dragPos = if (next) 1f else 0f
                                if (next != latestChecked) {
                                    Haptics.tick(view)
                                    latestOnCheckedChange?.invoke(next)
                                }
                            } else {
                                dragging = false
                                val inside = change.position.x in -16f..(size.width + 16f) &&
                                    change.position.y in -16f..(size.height + 16f)
                                if (inside) {
                                    change.consume()
                                    val next = !latestChecked
                                    Haptics.tick(view)
                                    latestOnCheckedChange?.invoke(next)
                                }
                            }
                            break
                        }

                        if (change.isConsumed) {
                            pressed = false
                            dragging = false
                            dragPos = if (latestChecked) 1f else 0f
                            break
                        }

                        val dx = change.position.x - startX
                        val dy = change.position.y - startY

                        if (!isDragging) {
                            if (abs(dy) > touchSlop && abs(dy) > abs(dx) * 1.1f) {
                                pressed = false
                                dragging = false
                                break
                            }
                            if (abs(dx) > touchSlop || (abs(dx) > 4f && abs(dx) > abs(dy) * 1.5f)) {
                                isDragging = true
                                dragging = true
                                moved = true
                                dragPos = posValue
                                change.consume()
                            }
                        }

                        if (isDragging) {
                            change.consume()
                            val now = change.uptimeMillis
                            trail.addLast(change.position.x to now)
                            while (trail.size > 2 && now - trail.first().second > FLICK_WINDOW_MS) {
                                trail.removeFirst()
                            }
                            if (!moved && abs(dx) >= 3f) moved = true
                            val next = if (travelPx > 0f) startPos + dx / travelPx else startPos
                            dragPos = next.coerceIn(0f, 1f)
                        }
                    }
                }
            }
    } else {
        Modifier
    }

    // Bottom-capsule double-bevel optics + IndicatorJellyPhysics velocity stretch
    val p = pressValue.coerceIn(-0.08f, 1.10f)
    val pc = pressValue.coerceIn(0f, 1f)
    val clear = pc

    val slideTarget = if (dragging) dragPos else if (checked) 1f else 0f
    val speedNorm = (abs(posVelocity) / 9.5f).coerceIn(0f, 1f)
    val approaching = (slideTarget - posValue) * posVelocity > 0f
    val jellyX = if (approaching) speedNorm * 0.14f else -speedNorm * 0.08f
    val jellyY = if (approaching) -speedNorm * 0.07f else speedNorm * 0.08f

    // Retain subtle frosted glass body even at full pop (0.54f -> 0.16f) so it never looks like an empty sheet
    val frost = mix(0.54f, 0.16f, clear)
    val hx = mix(REPO_KNOB_W / 2f, REPO_KNOB_W * LENS_SCALE / 2f, p) * (1f + jellyX)
    val hy = mix(REPO_KNOB_H / 2f, REPO_KNOB_H * LENS_SCALE / 2f, p) * (1f + jellyY)
    val radius = min(mix(REPO_KNOB_H / 2f, 999f, pc), min(hx, hy) - 1f)
    val bevel = max(mix(REPO_KNOB_H * 0.42f, 54f * OPTIC_K, pc), 2f)
    val refract = mix(8f * OPTIC_K, 24f, pc) * mix(0.22f, 1f, clear)
    val mag = 0.14f * mix(0.20f, 1f, clear)
    val disp = 0.16f * clear
    val rim = mix(0.52f, 0.96f, clear)
    val caustic = 0.14f * clear
    val shadowOp = mix(0.10f, 0.18f, pc)
    val shSoft = 34f * OPTIC_K
    val shOff = mix(7f, 18f, pc) * OPTIC_K
    val lightStrength = (if (isLight) LIGHT_STRENGTH_LIGHT else LIGHT_STRENGTH_DARK) * lightGlowValue.coerceIn(0f, 1f)
    val lightRadiusDesign = max(hx, hy) * 1.8f

    val knobCenterXDp = minCenterX + travel.value * posValue
    val centerDesign = Offset(
        (knobCenterXDp - nodeLeftDp) / unitDp,
        (trackH.value / 2f - nodeTopDp) / unitDp
    )
    val trackInNode = Offset(-nodeLeftDp, -nodeTopDp)

    Box(
        modifier = modifier
            .size(trackW, trackH)
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .then(gestureModifier),
        contentAlignment = Alignment.TopStart
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LensNode(
                trackW = trackW.value,
                trackH = trackH.value,
                nodeLeftDp = nodeLeftDp,
                nodeTopDp = nodeTopDp,
                nodeWDp = nodeWDp,
                nodeHDp = nodeHDp,
                trackInNode = trackInNode,
                isLight = isLight,
                accent = accent,
                fill = posValue.coerceIn(0f, 1f),
                center = centerDesign,
                halfW = hx,
                halfH = hy,
                radius = radius,
                bevel = bevel,
                refract = refract,
                mag = mag,
                disp = disp,
                frost = frost,
                clear = clear,
                rim = rim,
                caustic = caustic,
                shadowOp = shadowOp,
                shSoft = shSoft,
                shOff = shOff,
                surface = resolvedSurface,
                lightOffset = lightOffsetDesign,
                lightRadius = lightRadiusDesign,
                lightStrength = lightStrength,
                unitPx = unitPx
            )
        } else {
            FallbackSwitch(
                trackW = trackW.value,
                trackH = trackH.value,
                knobW = knobW.value,
                knobH = knobH.value,
                inset = inset.value,
                travel = travel.value,
                pos = posValue.coerceIn(0f, 1f),
                lensScale = mix(1f, 1.38f, pc),
                accent = accent,
                isLight = isLight
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun LensNode(
    trackW: Float,
    trackH: Float,
    nodeLeftDp: Float,
    nodeTopDp: Float,
    nodeWDp: Float,
    nodeHDp: Float,
    trackInNode: Offset,
    isLight: Boolean,
    accent: Color,
    fill: Float,
    center: Offset,
    halfW: Float,
    halfH: Float,
    radius: Float,
    bevel: Float,
    refract: Float,
    mag: Float,
    disp: Float,
    frost: Float,
    clear: Float,
    rim: Float,
    caustic: Float,
    shadowOp: Float,
    shSoft: Float,
    shOff: Float,
    surface: Color,
    lightOffset: Offset,
    lightRadius: Float,
    lightStrength: Float,
    unitPx: Float
) {
    val density = LocalDensity.current
    val shader = remember { runCatching { RuntimeShader(SWITCH_LENS_AGSL) }.getOrNull() }
    val trackWpx = with(density) { trackW.dp.roundToPx() }
    val trackHpx = with(density) { trackH.dp.roundToPx() }
    val nodeWpx = with(density) { nodeWDp.dp.roundToPx() }.coerceAtLeast(1)
    val nodeHpx = with(density) { nodeHDp.dp.roundToPx() }.coerceAtLeast(1)
    val leftPx = with(density) { nodeLeftDp.dp.roundToPx() }
    val topPx = with(density) { nodeTopDp.dp.roundToPx() }

    Layout(
        content = {
            Canvas(
                modifier = Modifier
                    .graphicsLayer {
                        val sh = shader
                        if (sh != null && nodeWpx > 1 && nodeHpx > 1) {
                            val safeUnit = unitPx.coerceAtLeast(0.1f)
                            sh.setFloatUniform("uSize", nodeWpx.toFloat(), nodeHpx.toFloat())
                            sh.setFloatUniform("uUnit", safeUnit)
                            sh.setFloatUniform("uCenter", center.x, center.y)
                            sh.setFloatUniform("uHalf", max(halfW, 0.5f), max(halfH, 0.5f))
                            sh.setFloatUniform("uRadius", max(radius, 0f))
                            sh.setFloatUniform("uBevel", max(bevel, 1f))
                            sh.setFloatUniform("uRefract", refract.coerceAtLeast(0f))
                            sh.setFloatUniform("uMag", mag.coerceIn(0f, 0.5f))
                            sh.setFloatUniform("uDisp", disp.coerceIn(0f, 0.4f))
                            sh.setFloatUniform("uFrost", frost.coerceIn(0f, 1f))
                            sh.setFloatUniform("uClear", clear.coerceIn(0f, 1f))
                            sh.setFloatUniform("uRim", rim.coerceIn(0f, 1.2f))
                            sh.setFloatUniform("uCaustic", caustic.coerceIn(0f, 1f))
                            sh.setFloatUniform("uDevicePx", 1f / safeUnit)
                            sh.setFloatUniform("uSurface", surface.red, surface.green, surface.blue)
                            sh.setFloatUniform("uAccent", accent.red, accent.green, accent.blue)
                            sh.setFloatUniform("uFrostCenter", 0.98f, 0.99f, 1.0f)
                            sh.setFloatUniform("uFrostEdge", 0.84f, 0.87f, 0.92f)
                            sh.setFloatUniform("uShadow", shadowOp.coerceIn(0f, 1f))
                            sh.setFloatUniform("uShSoft", max(shSoft, 1f))
                            sh.setFloatUniform("uShOff", shOff)
                            sh.setFloatUniform(
                                "uLight",
                                lightOffset.x,
                                lightOffset.y,
                                max(lightRadius, 1f),
                                lightStrength.coerceIn(0f, 1f)
                            )
                            renderEffect = RenderEffect
                                .createRuntimeShaderEffect(sh, "contents")
                                .asComposeRenderEffect()
                        }
                    }
            ) {
                translate(left = trackInNode.x.dp.toPx(), top = trackInNode.y.dp.toPx()) {
                    drawTrack(trackW, trackH, isLight, accent, fill)
                }
                if (shader == null) {
                    val cx = center.x * unitPx
                    val cy = center.y * unitPx
                    val hw = halfW * unitPx
                    val hh = halfH * unitPx
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.25f + 0.55f * frost),
                        topLeft = Offset(cx - hw, cy - hh),
                        size = Size(hw * 2f, hh * 2f),
                        cornerRadius = CornerRadius(hh, hh)
                    )
                }
            }
        }
    ) { measurables, _ ->
        val placeable = measurables.first().measure(Constraints.fixed(nodeWpx, nodeHpx))
        layout(trackWpx, trackHpx) {
            placeable.place(leftPx, topPx)
        }
    }
}

private fun DrawScope.drawTrack(
    trackWDp: Float,
    trackHDp: Float,
    isLight: Boolean,
    accent: Color,
    fill: Float
) {
    val w = trackWDp.dp.toPx()
    val h = trackHDp.dp.toPx()
    val r = h * 0.5f

    // Bottom-capsule style glass track: layered vertical body gradient + crisp specular hairline rim
    val offBrush = if (isLight) {
        Brush.verticalGradient(
            listOf(
                Color(0xFFD5DCE6),
                Color(0xFFC2CBD8),
                Color(0xFFDDE3EC)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFF232734),
                Color(0xFF171A24),
                Color(0xFF1F2330)
            )
        )
    }
    drawRoundRect(brush = offBrush, topLeft = Offset.Zero, size = Size(w, h), cornerRadius = CornerRadius(r, r))

    if (fill > 0.001f) {
        val accentTop = Color(
            red = (accent.red * 1.12f).coerceAtMost(1f),
            green = (accent.green * 1.12f).coerceAtMost(1f),
            blue = (accent.blue * 1.12f).coerceAtMost(1f),
            alpha = fill
        )
        val accentMid = accent.copy(alpha = fill)
        val accentBot = Color(
            red = accent.red * 0.78f,
            green = accent.green * 0.78f,
            blue = accent.blue * 0.78f,
            alpha = fill
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(accentTop, accentMid, accentBot)),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(r, r)
        )
    }

    // Subtle glass top inner sheen ribbon
    drawRoundRect(
        brush = Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (isLight) 0.36f else 0.18f),
            0.45f to Color.Transparent,
            1f to Color.Transparent
        ),
        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
        size = Size(w - 2.dp.toPx(), h - 2.dp.toPx()),
        cornerRadius = CornerRadius(r, r)
    )

    // Capsule perimeter hairline rim matching LiquidGlassNavBottomBar
    val rimBrush = if (isLight) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.85f),
                Color(0xFF0F172A).copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.55f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.38f + 0.16f * fill),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.22f)
            )
        )
    }
    drawRoundRect(
        brush = rimBrush,
        topLeft = Offset(0.5.dp.toPx(), 0.5.dp.toPx()),
        size = Size(w - 1.dp.toPx(), h - 1.dp.toPx()),
        cornerRadius = CornerRadius(r, r),
        style = Stroke(width = 1.dp.toPx())
    )
}

@Composable
private fun FallbackSwitch(
    trackW: Float,
    trackH: Float,
    knobW: Float,
    knobH: Float,
    inset: Float,
    travel: Float,
    pos: Float,
    lensScale: Float,
    accent: Color,
    isLight: Boolean
) {
    Canvas(Modifier.fillMaxSize()) {
        drawTrack(trackW, trackH, isLight, accent, pos)
        val h = trackH.dp.toPx()
        val kw = knobW.dp.toPx() * lensScale
        val kh = knobH.dp.toPx() * lensScale
        val cx = inset.dp.toPx() + knobW.dp.toPx() * 0.5f + travel.dp.toPx() * pos
        val left = cx - kw * 0.5f
        val top = (h - kh) * 0.5f
        val clearFrac = ((lensScale - 1f) / 0.38f).coerceIn(0f, 1f)
        drawRoundRect(
            color = Color.Black.copy(alpha = if (isLight) 0.14f else 0.30f),
            topLeft = Offset(left, top + 2.dp.toPx()),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(kh * 0.5f, kh * 0.5f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = mix(0.84f, 0.24f, clearFrac)),
            topLeft = Offset(left, top),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(kh * 0.5f, kh * 0.5f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = mix(0.50f, 0.90f, clearFrac)),
            topLeft = Offset(left, top),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(kh * 0.5f, kh * 0.5f),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }
}
