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
 * 1:1 port of bilalgursen/liquid-glass Switch (`controls/Switch.tsx`, `controls/glass/physics.ts`,
 * `controls/glass/draw.ts`, and `controls/glass/runtime.ts`) tuned with clear-lens optical
 * meniscus magnification matching iOS 26 / Liquid Glass visual reference.
 *
 * Geometry fix: uses an explicit Compose `Layout` placing the oversized shader node at exact
 * `(leftPx, topPx)` while reporting the track's own `62 × 28 dp` bounds to parent rows, eliminating
 * `requiredSize` auto-centering drift that shifted switches above their row.
 */

private const val REPO_TRACK_W = 133f
private const val REPO_TRACK_H = 60f
private const val REPO_KNOB_W = 81f
private const val REPO_KNOB_H = 51f
private const val LENS_SCALE = 1.48f
private const val KNOB_BOUNCE = 0.30f
private const val FLICK_SPEED = 0.11f
private const val FLICK_WINDOW_MS = 80L

// Sustained clear-lens pulse so quick taps visibly swell into the crystal droplet while crossing
private const val TAP_LENS_HOLD_MS = 380L

// LIGHT in engine.ts: 2*pi/0.24 rise (zeta 0.8), 2*pi/0.42 fade
private const val LIGHT_RISE_OMEGA = 26f
private const val LIGHT_RISE_ZETA = 0.8f
private const val LIGHT_FADE_OMEGA = 15f
private const val LIGHT_STRENGTH_LIGHT = 0.28f
private const val LIGHT_STRENGTH_DARK = 0.20f

/** `k = (KNOB.h * lensScale) / 120` from Switch.tsx. */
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
uniform float uInner;
uniform float uTopRefl;
uniform float uRim;
uniform float uCaustic;
uniform float uDevicePx;
uniform float3 uSurface;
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

    // Soft glass drop shadow (tight lobe + ambient lobe), fading before RenderNode edges.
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
        float h = heightAt(local, uHalf, uRadius, uBevel);
        float depth = clamp(1.0 - h, 0.0, 1.0);
        float edge = ss(uBevel * 0.45, 0.0, -d);

        float hx = heightAt(local + float2(1.25, 0.0), uHalf, uRadius, uBevel);
        float hy = heightAt(local + float2(0.0, 1.25), uHalf, uRadius, uBevel);
        float3 normal = normalize(float3(-(float2(hx - h, hy - h) / 1.25) * 42.0, 1.0));

        float dX = sdRB(local + float2(1.25, 0.0), uHalf, uRadius);
        float dY = sdRB(local + float2(0.0, 1.25), uHalf, uRadius);
        float2 sdfDir = normalize(float2(dX - d, dY - d) + float2(0.000001));

        // Convex center magnification + curved bevel Snell refraction + chromatic dispersion.
        // At the thick meniscus rim, edge refraction pulls the track color into the curved wall.
        float2 magnified = local * (1.0 / (1.0 + uMag * h));
        float2 refr = -sdfDir * uRefract * pow(edge, 1.35);
        float disp = uDisp * 0.40;
        float2 atG = (uCenter + magnified + refr) * uUnit;
        float2 atR = (uCenter + magnified + refr * (1.0 + disp)) * uUnit;
        float2 atB = (uCenter + magnified + refr * (1.0 - disp)) * uUnit;
        glass = float3(backAt(atR).r, backAt(atG).g, backAt(atB).b);

        // Gentle glass body reflection (bright clear dome sheen across top half).
        float nx = local.x / max(uHalf.x, 1.0);
        float clearAmt = 1.0 - uFrost;
        float topSheen = ss(0.25, -0.95, local.y / max(uHalf.y, 1.0)) * (1.0 - abs(nx) * 0.25) * 0.14 * clearAmt;
        glass = mix(glass, float3(1.0), topSheen);

        // Resting frosted pearl pill -> transparent clear glass droplet when active.
        glass = mix(glass, mix(uFrostCenter, uFrostEdge, pow(depth, 1.5)), uFrost);

        // Meniscus groove & inner depth bands along the curved rim.
        float up = clamp(-sdfDir.y, 0.0, 1.0);
        float left = clamp(-sdfDir.x, 0.0, 1.0);
        float right = clamp(sdfDir.x, 0.0, 1.0);
        float down = clamp(sdfDir.y, 0.0, 1.0);

        float groove = ss(uBevel * -0.22, uBevel * -0.02, d) * (up + left * 0.65 + right * 0.35 + down * 0.25) * uInner;
        glass *= pow(clamp(float3(1.0) - groove * 1.85, 0.0, 1.0), float3(0.4545454545));
        float band3 = exp(-pow((d + uBevel * 0.36) / max(uBevel * 0.22, 0.5), 2.0)) * uInner;
        glass *= pow(clamp(float3(1.0) - band3 * 1.15, 0.0, 1.0), float3(0.4545454545));

        // Full-perimeter crisp crystal rim + directional key & bounce arcs (popping on dark & light).
        float rimW = max(uDevicePx * 1.25, 1.1);
        float edgeRing = ss(rimW * 2.1, 0.0, abs(d + rimW * 1.3));
        float fullLoop = edgeRing * (0.34 + 0.32 * (up * 0.8 + down * 0.7 + right * 0.65 + left * 0.65));
        float fresnel = pow(clamp(1.0 - normal.z, 0.0, 1.0), 3.6) * 0.28;
        float3 rimCol = mix(float3(0.95, 0.97, 1.0), float3(0.84, 0.93, 1.0), left * 0.4);
        glass += rimCol * (fullLoop + fresnel) * uRim;

        // Soft caustic glow along bottom bevel.
        glass += float3(1.0, 0.95, 0.90) * (ss(0.60, 0.96, depth) * (down * 0.85 + 0.15) * uCaustic);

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
    val knobW = 38.dp
    val knobH = 24.dp
    val inset = (trackH - knobH) / 2
    val travel = trackW - knobW - inset * 2
    val travelPx = with(density) { travel.toPx() }
    val unitDp = trackH.value / REPO_TRACK_H
    val unitPx = with(density) { trackH.toPx() } / REPO_TRACK_H

    val pos = remember { SpringState(if (checked) 1f else 0f) }
    val press = remember { SpringState() }
    val lightGlow = remember { SpringState() }
    var posValue by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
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

    // Hold the swelled clear glass droplet briefly whenever checked toggles (including row clicks).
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

    // Geometry in dp relative to the track's top-left (0, 0)
    val maxHalfW = mix(REPO_KNOB_W / 2f, REPO_KNOB_W * LENS_SCALE / 2f, 1.15f) * unitDp
    val maxHalfH = mix(REPO_KNOB_H / 2f, REPO_KNOB_H * LENS_SCALE / 2f, 1.15f) * unitDp
    val minCenterX = inset.value + knobW.value / 2f
    val maxCenterX = minCenterX + travel.value * 1.1f
    val padX = 16f
    val padTop = 14f
    val padBottom = 20f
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
                stepSpring(pos, target, 40f, 0.999f, dt)
            } else {
                stepSpring(pos, target, 14.5f, 1f - KNOB_BOUNCE, dt)
            }
            val lensOpen = pressed || dragging || travelling || pulseActive
            val b = stepSpring(press, if (lensOpen) 1f else 0f, 19f, 0.62f, dt)
            val c = if (pressed) {
                stepSpring(lightGlow, 1f, LIGHT_RISE_OMEGA, LIGHT_RISE_ZETA, dt)
            } else {
                stepSpring(lightGlow, 0f, LIGHT_FADE_OMEGA, 1f, dt)
            }
            posValue = pos.x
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

    // Optics tuned to show clear water-drop lens + colored meniscus rim matching reference photos.
    val p = pressValue.coerceIn(-0.10f, 1.12f)
    val pc = pressValue.coerceIn(0f, 1f)
    val clear = pc
    val frost = (1f - clear)
    val hx = mix(REPO_KNOB_W / 2f, REPO_KNOB_W * LENS_SCALE / 2f, p)
    val hy = mix(REPO_KNOB_H / 2f, REPO_KNOB_H * LENS_SCALE / 2f, p)
    val radius = min(mix(REPO_KNOB_H / 2f, 999f, pc), min(hx, hy) - 1f)
    val bevel = max(mix(REPO_KNOB_H * 0.40f, 56f * OPTIC_K, pc), 2f)
    val refract = mix(6f * OPTIC_K, 28f, pc) * mix(0.08f, 1f, clear)
    val mag = 0.16f * clear
    val disp = 0.16f * clear
    val rim = mix(0.18f, 0.92f, clear)
    val caustic = 0.14f * clear
    val inner = 0.18f * clear
    val topRefl = 0.30f * clear
    val shadowOp = mix(0.08f, 0.18f, pc)
    val shSoft = 34f * OPTIC_K
    val shOff = mix(8f, 20f, pc) * OPTIC_K
    val lightStrength = (if (isLight) LIGHT_STRENGTH_LIGHT else LIGHT_STRENGTH_DARK) * lightGlowValue.coerceIn(0f, 1f)
    val lightRadiusDesign = max(hx, hy) * 1.8f

    val knobCenterXDp = minCenterX + travel.value * posValue
    val centerDesign = Offset(
        (knobCenterXDp - nodeLeftDp) / unitDp,
        (trackH.value / 2f - nodeTopDp) / unitDp
    )
    val trackInNode = Offset(-nodeLeftDp, -nodeTopDp)
    val offTrack = if (isLight) Color(0xFFC6C5C9) else Color(0xFF34353B)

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
                offTrack = offTrack,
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
                inner = inner,
                topRefl = topRefl,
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
                offTrack = offTrack,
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
    offTrack: Color,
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
    inner: Float,
    topRefl: Float,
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

    // Measure & place at exact pixel offsets so Compose never auto-centers the oversized node.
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
                            sh.setFloatUniform("uInner", inner.coerceIn(0f, 1f))
                            sh.setFloatUniform("uTopRefl", topRefl.coerceIn(0f, 1f))
                            sh.setFloatUniform("uRim", rim.coerceIn(0f, 1f))
                            sh.setFloatUniform("uCaustic", caustic.coerceIn(0f, 1f))
                            sh.setFloatUniform("uDevicePx", 1f / safeUnit)
                            sh.setFloatUniform("uSurface", surface.red, surface.green, surface.blue)
                            sh.setFloatUniform("uFrostCenter", 1f, 1f, 1f)
                            sh.setFloatUniform("uFrostEdge", 0.9137f, 0.9216f, 0.9373f)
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
                    drawTrack(trackW, trackH, offTrack, accent, fill)
                }
                if (shader == null) {
                    val cx = center.x * unitPx
                    val cy = center.y * unitPx
                    val hw = halfW * unitPx
                    val hh = halfH * unitPx
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.25f + 0.72f * frost),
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
    offTrack: Color,
    accent: Color,
    fill: Float
) {
    val w = trackWDp.dp.toPx()
    val h = trackHDp.dp.toPx()
    val r = h * 0.5f
    drawRoundRect(color = offTrack, topLeft = Offset.Zero, size = Size(w, h), cornerRadius = CornerRadius(r, r))
    if (fill > 0.001f) {
        drawRoundRect(
            color = accent.copy(alpha = fill),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(r, r)
        )
    }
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
    offTrack: Color,
    accent: Color,
    isLight: Boolean
) {
    Canvas(Modifier.fillMaxSize()) {
        val w = trackW.dp.toPx()
        val h = trackH.dp.toPx()
        val r = h * 0.5f
        drawRoundRect(color = offTrack, size = Size(w, h), cornerRadius = CornerRadius(r, r))
        if (pos > 0.001f) {
            drawRoundRect(
                color = accent.copy(alpha = pos),
                size = Size(w, h),
                cornerRadius = CornerRadius(r, r)
            )
        }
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
            color = Color.White.copy(alpha = mix(0.97f, 0.22f, clearFrac)),
            topLeft = Offset(left, top),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(kh * 0.5f, kh * 0.5f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = mix(0.35f, 0.85f, clearFrac)),
            topLeft = Offset(left, top),
            size = Size(kw, kh),
            cornerRadius = CornerRadius(kh * 0.5f, kh * 0.5f),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }
}
