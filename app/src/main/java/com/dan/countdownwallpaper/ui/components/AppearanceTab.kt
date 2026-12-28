package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Background Style
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            GlassSectionTitle(title = "Nền màn hình", icon = Icons.Rounded.Palette)
            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BackgroundType.entries.forEach { type ->
                    GlassChip(
                        label = type.labelVi,
                        selected = config.backgroundType == type,
                        onClick = { onUpdateConfig { it.copy(backgroundType = type) } }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (config.backgroundType) {
                BackgroundType.SOLID -> {
                    Text("Màu nền", style = MaterialTheme.typography.labelMedium, color = Color(0xFF475569))
                    Spacer(modifier = Modifier.height(8.dp))
                    BackgroundColorRow(
                        selectedArgb = config.backgroundColorArgb,
                        onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } }
                    )
                }
                BackgroundType.GRADIENT -> {
                    Text("Màu nền trên", style = MaterialTheme.typography.labelMedium, color = Color(0xFF475569))
                    Spacer(modifier = Modifier.height(8.dp))
                    BackgroundColorRow(
                        selectedArgb = config.backgroundColorArgb,
                        onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Màu nền dưới", style = MaterialTheme.typography.labelMedium, color = Color(0xFF475569))
                    Spacer(modifier = Modifier.height(8.dp))
                    BackgroundColorRow(
                        selectedArgb = config.gradientEndColorArgb,
                        onSelect = { argb -> onUpdateConfig { it.copy(gradientEndColorArgb = argb) } }
                    )
                }
                BackgroundType.IMAGE -> {
                    GlassPrimaryButton(
                        text = if (config.backgroundImagePath == null) "Chọn ảnh từ thư viện" else "Đổi ảnh nền khác",
                        icon = Icons.Rounded.Image,
                        onClick = onPickImageClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SliderSettingRow(
                        title = "Lớp phủ tối ảnh nền",
                        valueLabel = "${(config.backgroundDimAlpha * 100).roundToInt()}%",
                        value = config.backgroundDimAlpha,
                        range = 0f..0.85f,
                        onValueChange = { v -> onUpdateConfig { it.copy(backgroundDimAlpha = v) } }
                    )
                }
            }
        }

        // Card 2: Center Typography
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            GlassSectionTitle(title = "Chữ đếm ngược giữa màn hình", icon = Icons.Rounded.TextFields)
            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CenterTextMode.entries.forEach { mode ->
                    GlassChip(
                        label = mode.labelVi,
                        selected = config.centerTextMode == mode,
                        onClick = { onUpdateConfig { it.copy(centerTextMode = mode) } }
                    )
                }
            }

            if (config.centerTextMode != CenterTextMode.HIDDEN) {
                Spacer(modifier = Modifier.height(14.dp))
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
            val isLightColor = argb == 0xFFFFFFFFL || argb == 0xFFF3F6FAL || argb == 0xFFFAF6EEL
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 2.5.dp else 1.2.dp,
                        color = if (isSelected) Color(0xFF4F46E5) else Color.White.copy(alpha = 0.85f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isLightColor) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
