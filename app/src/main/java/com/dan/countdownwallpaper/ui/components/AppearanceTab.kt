package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.BackgroundType
import com.dan.countdownwallpaper.model.CenterTextMode
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.WallpaperConfig
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceTab(
    config: WallpaperConfig,
    onUpdateConfig: ((WallpaperConfig) -> WallpaperConfig) -> Unit,
    onPickImageClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Kiểu nền màn hình", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BackgroundType.entries.forEach { type ->
                FilterChip(
                    selected = config.backgroundType == type,
                    onClick = { onUpdateConfig { it.copy(backgroundType = type) } },
                    label = { Text(type.labelVi) }
                )
            }
        }

        when (config.backgroundType) {
            BackgroundType.SOLID -> {
                Text("Màu nền", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BackgroundColorRow(
                    selectedArgb = config.backgroundColorArgb,
                    onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } }
                )
            }
            BackgroundType.GRADIENT -> {
                Text("Màu nền trên", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BackgroundColorRow(
                    selectedArgb = config.backgroundColorArgb,
                    onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } }
                )
                Text("Màu nền dưới", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                BackgroundColorRow(
                    selectedArgb = config.gradientEndColorArgb,
                    onSelect = { argb -> onUpdateConfig { it.copy(gradientEndColorArgb = argb) } }
                )
            }
            BackgroundType.IMAGE -> {
                Button(
                    onClick = onPickImageClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (config.backgroundImagePath == null) "Chọn ảnh từ thư viện"
                        else "Đổi ảnh nền khác"
                    )
                }
                SliderSettingRow(
                    title = "Lớp phủ tối ảnh nền",
                    valueLabel = "${(config.backgroundDimAlpha * 100).roundToInt()}%",
                    value = config.backgroundDimAlpha,
                    range = 0f..0.85f,
                    onValueChange = { v -> onUpdateConfig { it.copy(backgroundDimAlpha = v) } }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text("Hiển thị thông tin ở giữa màn hình", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CenterTextMode.entries.forEach { mode ->
                FilterChip(
                    selected = config.centerTextMode == mode,
                    onClick = { onUpdateConfig { it.copy(centerTextMode = mode) } },
                    label = { Text(mode.labelVi) }
                )
            }
        }

        if (config.centerTextMode != CenterTextMode.HIDDEN) {
            SliderSettingRow(
                title = "Vị trí cụm chữ (Cao ↔ Thấp)",
                valueLabel = "${(config.centerVerticalBias * 100).roundToInt()}%",
                value = config.centerVerticalBias,
                range = 0.25f..0.75f,
                onValueChange = { v -> onUpdateConfig { it.copy(centerVerticalBias = v) } }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundColorRow(
    selectedArgb: Long,
    onSelect: (Long) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CountdownPresets.backgroundPalette.forEach { argb ->
            val isSelected = selectedArgb == argb
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    val isLightColor = argb == 0xFFFFFFFFL || argb == 0xFFF1F5F9L || argb == 0xFFFFF8E1L
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = if (isLightColor) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
