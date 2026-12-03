package com.nextext.sms.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nextext.sms.R
import com.nextext.sms.data.preferences.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalGlassWallpaperActive = compositionLocalOf { false }
val LocalUseMaterial3Design = compositionLocalOf { false }

/**
 * Renders a see-through frosted glass slab when a dark-theme wallpaper is active OR
 * in Light theme (frosted light slab), falling back to a standard Material 3 Card in
 * Material 3 mode or plain dark mode.
 */
@Composable
fun GlassSlabCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    tintColor: Color? = null,
    defaultContainerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glassActive = LocalGlassWallpaperActive.current
    val useMaterial3 = LocalUseMaterial3Design.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val clickableModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    if (useMaterial3 || (!glassActive && !isLight)) {
        val colors = if (defaultContainerColor != null) {
            CardDefaults.cardColors(containerColor = defaultContainerColor)
        } else {
            CardDefaults.cardColors()
        }
        Card(
            modifier = modifier.then(clickableModifier),
            shape = shape,
            colors = colors,
            content = content
        )
        return
    }

    val gradientStops = when {
        isLight && glassActive -> {
            // Light theme with active wallpaper: slightly clearer frost so wallpaper tones glow through
            val topStop = Color.White.copy(alpha = 0.80f)
            val midStop = tintColor?.copy(alpha = 0.14f) ?: Color(0xFFF1F5F9).copy(alpha = 0.58f)
            val bottomStop = Color.White.copy(alpha = 0.68f)
            listOf(topStop, midStop, bottomStop)
        }
        isLight -> {
            // Light theme frosted glass slab
            val topStop = Color.White.copy(alpha = 0.88f)
            val midStop = tintColor?.copy(alpha = 0.12f) ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.60f)
            val bottomStop = Color.White.copy(alpha = 0.74f)
            listOf(topStop, midStop, bottomStop)
        }
        else -> {
            // Dark theme smoked glass slab over wallpaper
            val topStop = tintColor?.copy(alpha = 0.24f) ?: Color.White.copy(alpha = 0.12f)
            val midStop = tintColor?.copy(alpha = 0.12f) ?: Color(0xFF141824).copy(alpha = 0.34f)
            val bottomStop = Color(0xFF07090F).copy(alpha = 0.44f)
            listOf(topStop, midStop, bottomStop)
        }
    }

    val borderBrush = if (!isLight) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.11f),
                Color.White.copy(alpha = 0.04f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFF0F172A).copy(alpha = 0.10f),
                Color(0xFF0F172A).copy(alpha = 0.06f)
            )
        )
    }

    val highContrastInk = if (isLight) Color(0xFF06080C) else Color.White
    val highContrastSubInk = if (isLight) Color(0xFF1E293B) else Color(0xFFE5EAF2)
    val baseScheme = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .clip(shape)
            .then(clickableModifier),
        shape = shape,
        color = Color.Transparent,
        contentColor = highContrastInk,
        border = BorderStroke(width = 1.dp, brush = borderBrush)
    ) {
        MaterialTheme(
            colorScheme = baseScheme.copy(
                onSurface = highContrastInk,
                onSurfaceVariant = highContrastSubInk
            ),
            typography = MaterialTheme.typography,
            shapes = MaterialTheme.shapes
        ) {
            CompositionLocalProvider(LocalContentColor provides highContrastInk) {
                Column(
                    modifier = Modifier.background(Brush.verticalGradient(gradientStops)),
                    content = content
                )
            }
        }
    }
}

@DrawableRes
fun WallpaperPreset.drawableRes(): Int? = when (this) {
    WallpaperPreset.COSMIC_NEBULA -> R.drawable.wallpaper_cosmic_nebula
    WallpaperPreset.NIGHT_HORIZON -> R.drawable.wallpaper_night_horizon
    WallpaperPreset.METEOR_SHOWER -> R.drawable.wallpaper_meteor_shower
    WallpaperPreset.MILKY_WAY -> R.drawable.wallpaper_milky_way
    WallpaperPreset.MIDNIGHT_STARS -> R.drawable.wallpaper_midnight_stars
    WallpaperPreset.STARLIT_VALLEY -> R.drawable.wallpaper_starlit_valley
    WallpaperPreset.LIGHT_WAVES -> R.drawable.wallpaper_light_waves
    WallpaperPreset.LIGHT_ORIGAMI -> R.drawable.wallpaper_light_origami
    WallpaperPreset.LIGHT_PEARL -> R.drawable.wallpaper_light_pearl
    WallpaperPreset.LIGHT_OCEAN -> R.drawable.wallpaper_light_ocean
    WallpaperPreset.NONE, WallpaperPreset.CUSTOM -> null
}

private object WallpaperBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(8)

    fun key(preset: WallpaperPreset, customUri: String?, sampleSize: Int): String =
        "${preset.name}|${customUri.orEmpty()}|$sampleSize"

    fun get(key: String): ImageBitmap? = synchronized(cache) { cache.get(key) }

    fun put(key: String, bitmap: ImageBitmap) {
        synchronized(cache) { cache.put(key, bitmap) }
    }
}

private fun calculateAdaptiveSampleSize(
    outWidth: Int,
    outHeight: Int,
    minSampleSize: Int,
    maxDimensionPx: Int = 1600
): Int {
    var inSample = minSampleSize.coerceAtLeast(1)
    if (outWidth <= 0 || outHeight <= 0) return inSample
    while ((outWidth / inSample) > maxDimensionPx || (outHeight / inSample) > maxDimensionPx) {
        inSample *= 2
    }
    return inSample
}

private fun decodeSampledPresetBitmap(
    context: Context,
    preset: WallpaperPreset,
    customUri: String?,
    sampleSize: Int
): ImageBitmap? = runCatching {
    val maxDim = if (sampleSize >= 4) 360 else 1600
    if (preset == WallpaperPreset.CUSTOM) {
        if (customUri.isNullOrBlank()) return null
        val uri = Uri.parse(customUri)
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val effectiveSample = calculateAdaptiveSampleSize(
            boundsOpts.outWidth,
            boundsOpts.outHeight,
            sampleSize,
            maxDim
        )
        val opts = BitmapFactory.Options().apply { inSampleSize = effectiveSample }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
        }
    } else {
        val resId = preset.drawableRes() ?: return null
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, boundsOpts)
        val effectiveSample = calculateAdaptiveSampleSize(
            boundsOpts.outWidth,
            boundsOpts.outHeight,
            sampleSize,
            maxDim
        )
        val opts = BitmapFactory.Options().apply { inSampleSize = effectiveSample }
        BitmapFactory.decodeResource(context.resources, resId, opts)?.asImageBitmap()
    }
}.getOrNull()

@Composable
fun WallpaperBackground(
    preset: WallpaperPreset,
    customUri: String?,
    dimPercent: Int,
    modifier: Modifier = Modifier,
    sampleSize: Int = 1,
    lightScrim: Boolean = false
) {
    if (preset == WallpaperPreset.NONE) return

    val context = LocalContext.current
    val cacheKey = remember(preset, customUri, sampleSize) {
        WallpaperBitmapCache.key(preset, customUri, sampleSize)
    }
    var bitmap by remember(cacheKey) {
        mutableStateOf(WallpaperBitmapCache.get(cacheKey))
    }

    LaunchedEffect(cacheKey) {
        if (bitmap == null) {
            val decoded = withContext(Dispatchers.IO) {
                decodeSampledPresetBitmap(context, preset, customUri, sampleSize)
            }
            if (decoded != null) {
                WallpaperBitmapCache.put(cacheKey, decoded)
                bitmap = decoded
            }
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
            val scrimColor = if (lightScrim) Color.White else Color.Black
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = (dimPercent.coerceIn(0, 85) / 100f)))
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
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val borderColor = when {
        selected -> MaterialTheme.colorScheme.primary
        isLight -> Color(0xFF0F172A).copy(alpha = 0.16f)
        else -> Color.White.copy(alpha = 0.14f)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 68.dp, height = 96.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isLight) Color(0xFFE9EEF5) else Color.Black)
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
                    color = if (isLight) Color(0xFF0F172A).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.85f),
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
