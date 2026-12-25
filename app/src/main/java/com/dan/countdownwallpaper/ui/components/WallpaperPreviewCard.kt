package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.WallpaperState
import com.dan.countdownwallpaper.renderer.CountdownCanvasRenderer
import java.time.ZonedDateTime

@Composable
fun WallpaperPreviewCard(
    state: WallpaperState,
    modifier: Modifier = Modifier
) {
    val renderer = remember { CountdownCanvasRenderer() }
    val density = LocalDensity.current.density
    val configuration = LocalConfiguration.current
    val deviceWidthPx = (configuration.screenWidthDp * density).coerceAtLeast(1f)

    DisposableEffect(Unit) {
        onDispose {
            renderer.releaseBitmap()
        }
    }

    val previewCorner = (state.config.cornerRadiusDp * 0.45f).coerceIn(8f, 28f).dp

    Box(
        modifier = modifier
            .aspectRatio(9f / 19.5f)
            .clip(RoundedCornerShape(previewCorner))
            .border(
                width = 2.dp,
                color = Color(0xFF334155),
                shape = RoundedCornerShape(previewCorner)
            )
            .background(Color.Black),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleFactor = (size.width / deviceWidthPx).coerceIn(0.2f, 1f)
            drawIntoCanvas { canvas ->
                renderer.render(
                    canvas = canvas.nativeCanvas,
                    width = size.width,
                    height = size.height,
                    density = density,
                    state = state,
                    now = ZonedDateTime.now(),
                    scaleFactor = scaleFactor
                )
            }
        }

        // Subtle top camera pill indicator
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .width(26.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.Black.copy(alpha = 0.65f))
        )
    }
}
