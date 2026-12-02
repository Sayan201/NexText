package com.nextext.sms.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextext.sms.R
import com.nextext.sms.data.preferences.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@DrawableRes
fun WallpaperPreset.drawableRes(): Int? = when (this) {
    WallpaperPreset.COSMIC_NEBULA -> R.drawable.wallpaper_cosmic_nebula
    WallpaperPreset.NIGHT_HORIZON -> R.drawable.wallpaper_night_horizon
    WallpaperPreset.METEOR_SHOWER -> R.drawable.wallpaper_meteor_shower
    WallpaperPreset.MILKY_WAY -> R.drawable.wallpaper_milky_way
    WallpaperPreset.MIDNIGHT_STARS -> R.drawable.wallpaper_midnight_stars
    WallpaperPreset.STARLIT_VALLEY -> R.drawable.wallpaper_starlit_valley
    WallpaperPreset.NONE, WallpaperPreset.CUSTOM -> null
}

private fun decodeSampledPresetBitmap(
    context: Context,
    preset: WallpaperPreset,
    customUri: String?,
    sampleSize: Int
): ImageBitmap? = runCatching {
    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize.coerceAtLeast(1) }
    if (preset == WallpaperPreset.CUSTOM) {
        if (customUri.isNullOrBlank()) return null
        context.contentResolver.openInputStream(Uri.parse(customUri))?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
        }
    } else {
        val resId = preset.drawableRes() ?: return null
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
    }
}.getOrNull()

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    customUri: String?,
    dimPercent: Int,
    modifier: Modifier = Modifier,
    sampleSize: Int = 1
) {
    if (preset == WallpaperPreset.NONE) return

    val context = LocalContext.current
    var bitmap by remember(preset, customUri, sampleSize) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(preset, customUri, sampleSize) {
        bitmap = withContext(Dispatchers.IO) {
            decodeSampledPresetBitmap(context, preset, customUri, sampleSize)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val loaded = bitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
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
                dimPercent = 0,
                sampleSize = 4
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
