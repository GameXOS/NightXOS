package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NightXOSGlassColors(
    val isDark: Boolean,
    val amoled: Boolean,
    val accent: Color,
    val surfaceGlass: Color,
    val surfaceGlassStrong: Color,
    val surfaceDock: Color,
    val surfaceWidget: Color,
    val borderGlass: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnWallpaper: Color,
    val scrim: Color,
)

val LocalNightXOSGlass = staticCompositionLocalOf {
    NightXOSGlassColors(
        isDark = true,
        amoled = false,
        accent = NightCyan,
        surfaceGlass = Color(0xCC111728),
        surfaceGlassStrong = Color(0xE60D1220),
        surfaceDock = Color(0x8C182035),
        surfaceWidget = Color(0xB3121829),
        borderGlass = Color(0x28FFFFFF),
        textPrimary = TextDarkPrimary,
        textSecondary = TextDarkSecondary,
        textOnWallpaper = Color.White,
        scrim = Color(0x99000000),
    )
}

private val NightXOSShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun NightXOSTheme(
    darkTheme: Boolean,
    amoledBlack: Boolean = false,
    accentColor: Color = NightCyan,
    content: @Composable () -> Unit,
) {
    val bg = when {
        darkTheme && amoledBlack -> NightTrueBlack
        darkTheme -> NightObsidian
        else -> NightSurfaceLight
    }
    val surface = when {
        darkTheme && amoledBlack -> Color(0xFF0A0A0D)
        darkTheme -> NightSurfaceDark
        else -> NightSurfaceElevatedLight
    }
    val surfaceVariant = when {
        darkTheme && amoledBlack -> Color(0xFF14141A)
        darkTheme -> NightSurfaceElevatedDark
        else -> Color(0xFFE7EDF6)
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF030712),
            secondary = NightIndigo,
            onSecondary = Color.White,
            tertiary = NightEmerald,
            background = bg,
            onBackground = TextDarkPrimary,
            surface = surface,
            onSurface = TextDarkPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = TextDarkSecondary,
            outline = Color(0x33FFFFFF),
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = NightIndigo,
            onSecondary = Color.White,
            tertiary = NightEmerald,
            background = bg,
            onBackground = TextLightPrimary,
            surface = surface,
            onSurface = TextLightPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = TextLightSecondary,
            outline = Color(0x1F0F172A),
        )
    }

    val glassColors = if (darkTheme) {
        NightXOSGlassColors(
            isDark = true,
            amoled = amoledBlack,
            accent = accentColor,
            surfaceGlass = if (amoledBlack) Color(0xD90A0B0F) else Color(0xBF121829),
            surfaceGlassStrong = if (amoledBlack) Color(0xF0050608) else Color(0xE80C1120),
            surfaceDock = if (amoledBlack) Color(0x9912141A) else Color(0x881A233A),
            surfaceWidget = if (amoledBlack) Color(0xCC0D0E13) else Color(0xAD111829),
            borderGlass = Color(0x2BFFFFFF),
            textPrimary = TextDarkPrimary,
            textSecondary = TextDarkSecondary,
            textOnWallpaper = Color.White,
            scrim = Color(0xA602040A),
        )
    } else {
        NightXOSGlassColors(
            isDark = false,
            amoled = false,
            accent = accentColor,
            surfaceGlass = Color(0xCCF4F7FC),
            surfaceGlassStrong = Color(0xEBFFFFFF),
            surfaceDock = Color(0x99FFFFFF),
            surfaceWidget = Color(0xC2FFFFFF),
            borderGlass = Color(0x260F172A),
            textPrimary = TextLightPrimary,
            textSecondary = TextLightSecondary,
            textOnWallpaper = Color(0xFF0F172A),
            scrim = Color(0x660F172A),
        )
    }

    CompositionLocalProvider(LocalNightXOSGlass provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NightXOSTypography,
            shapes = NightXOSShapes,
            content = content,
        )
    }
}
