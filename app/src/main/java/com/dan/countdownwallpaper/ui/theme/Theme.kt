package com.dan.countdownwallpaper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightGlassColorScheme = lightColorScheme(
    primary = Color(0xFF0082A3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6F5FF),
    onPrimaryContainer = Color(0xFF003544),
    secondary = Color(0xFFE53935),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF3F7FD),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xCCFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0x99EBF2FA),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0x6694A3B8)
)

@Composable
fun CountdownWallpaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightGlassColorScheme,
        content = content
    )
}
