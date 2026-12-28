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
import androidx.compose.ui.draw.shadow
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

    val previewCorner = (state.config.cornerRadiusDp * 0.45f).coerceIn(10f, 22f).dp
    val shape = RoundedCornerShape(previewCorner)

    Box(
        modifier = modifier
            .aspectRatio(9f / 19.5f)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x1F000000),
                spotColor = Color(0x22000000)
            )
            .clip(shape)
            .border(1.5.dp, Color(0xFF1F2937), shape)
            .background(Color(0xFF05070D)),
        contentAlignment = Alignment.TopCenter
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleFactor = (size.width / deviceWidthPx).coerceIn(0.18f, 1f)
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

        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .width(20.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.Black.copy(alpha = 0.72f))
        )
    }
}
