package com.nextext.sms.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

/** Matches the navigation capsule's corner language (30 dp capsule, 28 dp droplet). */
private val MenuCorner = RoundedCornerShape(22.dp)

/**
 * The popup every press-and-hold gesture opens, wearing the same glass as the bottom capsule:
 * a translucent frosted body, a milky white film, an accent glow pooling at the top edge, and a
 * bevel rim.
 *
 * No AGSL refraction pass here, on purpose. The capsule refracts a `GraphicsLayer` recorded from
 * the NavHost in the same window; a popup is its own window, so sampling that layer draws a blank
 * panel. What ships instead is the capsule's own fallback recipe (frost film + rim) over a body
 * shade dark enough to keep item text legible on any backdrop.
 *
 * The body and rim are painted by [DropdownMenu]'s own Surface so they span the full popup edge;
 * the film and glow are painted inside it, starting from zero alpha so there is no seam where the
 * menu's internal 8 dp content padding begins.
 */
@Composable
fun LiquidGlassMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val onLight = scheme.background.luminance() > 0.5f

    val body = if (onLight) Color.White.copy(alpha = 0.94f) else Color(0xFF10131A).copy(alpha = 0.86f)
    val filmPeak = if (onLight) 0.34f else 0.10f
    val rimAlpha = if (onLight) 0.55f else 0.26f
    val rimInk = if (onLight) Color(0xFF0B0F14) else Color.White
    val glowAlpha = if (onLight) 0.16f else 0.22f

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        offset = offset,
        properties = PopupProperties(focusable = true),
        shape = MenuCorner,
        containerColor = body,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, rimInk.copy(alpha = rimAlpha))
    ) {
        // A translucent container leaves LocalContentColor unresolved; keep item text on-theme.
        CompositionLocalProvider(LocalContentColor provides scheme.onSurface) {
            Box(
                modifier = Modifier.drawBehind {
                    // Accent bloom at the top edge, then the capsule's `uFrost` film. Both ramp
                    // from transparent so the seam where the menu's 8 dp content padding ends
                    // never shows as a band.
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.09f to accentColor.copy(alpha = glowAlpha),
                            0.26f to Color.White.copy(alpha = filmPeak * 0.85f),
                            0.58f to Color.White.copy(alpha = filmPeak * 0.20f),
                            1f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        )
                    )
                }
            ) {
                // Keeps item ripples inside the panel instead of the popup rectangle.
                Column(modifier = Modifier.clip(MenuCorner)) {
                    content()
                }
            }
        }
    }
}
