package com.nextext.sms.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.nextext.sms.data.preferences.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

fun WallpaperPreset.gradientColors(): List<Color> = when (this) {
    WallpaperPreset.LOW_ORBIT -> listOf(
        Color(0xFF1C458E),
        Color(0xFF11387D),
        Color(0xFF102C6A),
        Color(0xFF0E235E)
    )
    WallpaperPreset.PLEIADES -> listOf(
        Color(0xFF443784),
        Color(0xFF322B71),
        Color(0xFF252266),
        Color(0xFF1C1B5A)
    )
    WallpaperPreset.ORION_NEBULA -> listOf(
        Color(0xFF5C3976),
        Color(0xFF4E2F6A),
        Color(0xFF2A1E56),
        Color(0xFF1D164D)
    )
    WallpaperPreset.ANDROMEDA -> listOf(
        Color(0xFF283167),
        Color(0xFF19234F),
        Color(0xFF0A1845),
        Color(0xFF061242)
    )
    WallpaperPreset.EDGE_OF_LIGHT -> listOf(
        Color(0xFF0D1D46),
        Color(0xFF051333),
        Color(0xFF02102F),
        Color(0xFF000B29)
    )
    else -> listOf(Color.Black, Color.Black)
}

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    customUri: String?,
    dimPercent: Int,
    modifier: Modifier = Modifier
) {
    if (preset == WallpaperPreset.NONE) return

    val context = LocalContext.current
    var customBitmap by remember(preset, customUri) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(preset, customUri) {
        if (preset == WallpaperPreset.CUSTOM && !customUri.isNullOrBlank()) {
            customBitmap = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(customUri))?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                }.getOrNull()
            }
        } else {
            customBitmap = null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (preset == WallpaperPreset.CUSTOM && customBitmap != null) {
            Image(
                bitmap = customBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (preset != WallpaperPreset.CUSTOM) {
            val colors = remember(preset) { preset.gradientColors() }
            val stars = remember(preset) {
                val rng = Random(preset.ordinal * 997 + 42)
                List(90) {
                    Triple(
                        rng.nextFloat(),
                        rng.nextFloat(),
                        rng.nextFloat() * 1.6f + 0.5f
                    )
                }
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = Brush.verticalGradient(colors = colors))

                // Subtle cosmic nebula glow
                val glowColor = colors.first().copy(alpha = 0.28f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                        center = Offset(size.width * 0.55f, size.height * 0.42f),
                        radius = size.minDimension * 0.65f
                    ),
                    center = Offset(size.width * 0.55f, size.height * 0.42f),
                    radius = size.minDimension * 0.65f
                )

                // Procedural starfield
                stars.forEachIndexed { idx, (nx, ny, radius) ->
                    val alpha = if (idx % 5 == 0) 0.75f else 0.35f
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = radius,
                        center = Offset(nx * size.width, ny * size.height)
                    )
                }
            }
        }

        if (dimPercent > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (dimPercent.coerceIn(0, 85) / 100f)))
            )
        }
    }
}

@Composable
fun WallpaperPreviewCard(
    preset: WallpaperPreset,
    customUri: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.White.copy(alpha = 0.14f)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 68.dp, height = 96.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            WallpaperBackground(
                preset = preset,
                customUri = customUri,
                dimPercent = 0
            )
            if (preset == WallpaperPreset.CUSTOM && customUri.isNullOrBlank()) {
                Text(
                    text = "+",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 22.sp
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = preset.label,
            fontSize = 11.sp,
            maxLines = 1,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}
