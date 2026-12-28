package com.dan.countdownwallpaper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val GroupedBackground = Color(0xFFF2F2F7)
    val CardSurface = Color(0xFFFFFFFF)
    val SecondarySurface = Color(0xFFE9E9EE)
    val Hairline = Color(0xFFE5E5EA)
    val InkPrimary = Color(0xFF111827)
    val InkSecondary = Color(0xFF6B7280)
    val InkTertiary = Color(0xFF8E8E93)
    val SystemBlue = Color(0xFF007AFF)
    val SystemGreen = Color(0xFF34C759)
    val SystemRed = Color(0xFFFF3B30)
}

private val MinimalLightColorScheme = lightColorScheme(
    primary = AppColors.SystemBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5F1FF),
    onPrimaryContainer = Color(0xFF004080),
    secondary = AppColors.SystemRed,
    onSecondary = Color.White,
    background = AppColors.GroupedBackground,
    onBackground = AppColors.InkPrimary,
    surface = AppColors.CardSurface,
    onSurface = AppColors.InkPrimary,
    surfaceVariant = AppColors.SecondarySurface,
    onSurfaceVariant = AppColors.InkSecondary,
    outline = AppColors.Hairline
)

@Composable
fun CountdownWallpaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinimalLightColorScheme,
        content = content
    )
}
