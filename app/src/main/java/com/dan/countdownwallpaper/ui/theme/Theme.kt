package com.dan.countdownwallpaper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LiquidGlassColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFFF43F5E),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFDFF1FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0x80FFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0x66FFFFFF),
    onSurfaceVariant = Color(0xFF334155),
    outline = Color(0x80FFFFFF)
)

@Composable
fun CountdownWallpaperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        content = content
    )
}
