package com.example.launcher.ui.components

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.WallpaperPreset
import com.example.ui.theme.LocalNightXOSGlass

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    alphaOverride: Float? = null,
    borderWidth: Dp = 0.75.dp,
    strong: Boolean = false,
    tintColor: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    val baseFill = tintColor ?: if (strong) glass.surfaceGlassStrong else glass.surfaceGlass
    val fill = if (alphaOverride != null) baseFill.copy(alpha = alphaOverride.coerceIn(0.15f, 0.96f)) else baseFill

    Box(
        modifier = modifier
            .clip(shape)
            .background(fill)
            .border(
                width = borderWidth,
                brush = Brush.verticalGradient(
                    listOf(
                        if (glass.isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.8f),
                        glass.borderGlass,
                    )
                ),
                shape = shape,
            ),
        content = content,
    )
}

fun wallpaperResFor(presetId: String): Int = when (presetId) {
    WallpaperPreset.AURORA.id -> R.drawable.img_wallpaper_aurora
    WallpaperPreset.SOLAR_DUSK.id -> R.drawable.img_wallpaper_solar_dusk
    WallpaperPreset.PRISM_LIGHT.id -> R.drawable.img_wallpaper_prism_light
    else -> R.drawable.img_wallpaper_midnight
}

@Composable
fun NightXOSWallpaperBackground(
    settings: LauncherSettings,
    parallaxOffsetFraction: Float,
    brightnessPreview: Float,
    modifier: Modifier = Modifier,
) {
    val isPreview = LocalInspectionMode.current
    val fallbackRes = wallpaperResFor(settings.wallpaperId)
    val model: Any = if (settings.wallpaperId == WallpaperPreset.CUSTOM.id && !settings.customWallpaperUri.isNullOrBlank()) {
        Uri.parse(settings.customWallpaperUri)
    } else {
        fallbackRes
    }
    val previewPainter = if (isPreview) painterResource(fallbackRes) else null
    val shiftX = if (settings.wallpaperParallax && !settings.reduceMotion) {
        parallaxOffsetFraction * -42f
    } else 0f

    Box(modifier = modifier.fillMaxSize()) {
        AsyncImage(
            model = model,
            contentDescription = "NightXOS Wallpaper",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = if (settings.wallpaperParallax) 1.09f else 1.0f
                    scaleY = if (settings.wallpaperParallax) 1.09f else 1.0f
                    translationX = shiftX
                },
        )
        // Adaptive vignette & wallpaper dim for guaranteed legibility
        val dimAlpha = (settings.wallpaperDim + (1f - brightnessPreview) * 0.45f).coerceIn(0f, 0.72f)
        if (dimAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }
        // Subtle top/bottom gradient scrim so status clock & dock always stay crisp
        val isDark = settings.wallpaperId != WallpaperPreset.PRISM_LIGHT.id
        if (isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.25f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.35f),
                        )
                    )
            )
        }
    }
}
