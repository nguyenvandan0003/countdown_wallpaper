package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.BackgroundType
import com.dan.countdownwallpaper.model.CenterTextMode
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.ui.theme.AppColors
import kotlin.math.roundToInt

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
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Background
        Column {
            SectionHeader(title = "Nền màn hình")
            MinimalCard(contentPadding = PaddingValues(16.dp)) {
                MinimalSegmentedControl(
                    items = BackgroundType.entries,
                    selectedItem = config.backgroundType,
                    labelOf = {
                        when (it) {
                            BackgroundType.SOLID -> "Đơn sắc"
                            BackgroundType.GRADIENT -> "Gradient"
                            BackgroundType.IMAGE -> "Ảnh máy"
                        }
                    },
                    onSelect = { type -> onUpdateConfig { it.copy(backgroundType = type) } }
                )

                Spacer(modifier = Modifier.height(14.dp))

                when (config.backgroundType) {
                    BackgroundType.SOLID -> {
                        Text(
                            "Chọn màu nền",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.InkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        BackgroundColorRow(
                            selectedArgb = config.backgroundColorArgb,
                            onSelect = { argb -> onUpdateConfig { it.copy(backgroundColorArgb = argb) } }
                        )
                    }
                    BackgroundType.GRADIENT -> {
                        Text(
                            "Bộ màu thiết kế sẵn",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.InkSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CountdownPresets.gradientPresets.forEach { preset ->
                                val isSelected = config.backgroundColorArgb == preset.startArgb &&
                                    config.gradientMidColorArgb == preset.midArgb &&
                                    config.gradientEndColorArgb == preset.endArgb
                                val isLightPreset = preset.startArgb == 0xFFD4ECFFL ||
                                    preset.startArgb == 0xFFD9F7F5L ||
                                    preset.startArgb == 0xFFBAE6FDL
                                val cardShape = RoundedCornerShape(14.dp)

                                Box(
                                    modifier = Modifier
                                        .width(92.dp)
                                        .height(60.dp)
                                        .clip(cardShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(preset.startArgb),
                                                    Color(preset.midArgb),
                                                    Color(preset.endArgb)
                                                )
                                            )
                                        )
                                        .border(
                                            width = if (isSelected) 2.2.dp else 0.8.dp,
                                            color = if (isSelected) AppColors.SystemBlue else AppColors.Hairline,
                                            shape = cardShape
                                        )
                                        .clickable {
                                            onUpdateConfig {
                                                it.copy(
                                                    backgroundColorArgb = preset.startArgb,
                                                    gradientMidColorArgb = preset.midArgb,
                                                    gradientEndColorArgb = preset.endArgb
                                                )
                                            }
                                        }
                                        .padding(8.dp),
                                    contentAlignment = Alignment.BottomStart
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (isLightPreset) AppColors.InkPrimary else Color.White,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .align(Alignment.TopEnd)
                                        )
                                    }
                                    Text(
                                        text = preset.nameVi,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isLightPreset) AppColors.InkPrimary else Color.White
                                    )
                                }
                            }
                        }

                        MinimalDivider(modifier = Modifier.padding(vertical = 14.dp))

                        Text(
                            "Tùy chỉnh màu trên",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.InkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BackgroundColorRow(
                            selectedArgb = config.backgroundColorArgb,
                            onSelect = { argb ->
                                onUpdateConfig { it.copy(backgroundColorArgb = argb, gradientMidColorArgb = null) }
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Tùy chỉnh màu dưới",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = AppColors.InkSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        BackgroundColorRow(
                            selectedArgb = config.gradientEndColorArgb,
                            onSelect = { argb ->
                                onUpdateConfig { it.copy(gradientEndColorArgb = argb, gradientMidColorArgb = null) }
                            }
                        )
                    }
                    BackgroundType.IMAGE -> {
                        MinimalPillButton(
                            text = if (config.backgroundImagePath == null) "Chọn ảnh từ thư viện" else "Đổi ảnh nền",
                            icon = Icons.Rounded.Image,
                            containerColor = AppColors.SystemBlue,
                            onClick = onPickImageClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MinimalSliderRow(
                            title = "Lớp phủ tối ảnh nền",
                            valueLabel = "${(config.backgroundDimAlpha * 100).roundToInt()}%",
                            value = config.backgroundDimAlpha,
                            range = 0f..0.85f,
                            onValueChange = { v -> onUpdateConfig { it.copy(backgroundDimAlpha = v) } }
                        )
                    }
                }
            }
        }

        // Section 2: Center Overlay
        Column {
            SectionHeader(title = "Chữ giữa màn hình")
            MinimalCard(contentPadding = PaddingValues(16.dp)) {
                MinimalSegmentedControl(
                    items = CenterTextMode.entries,
                    selectedItem = config.centerTextMode,
                    labelOf = {
                        when (it) {
                            CenterTextMode.HIDDEN -> "Ẩn"
                            CenterTextMode.PRIMARY_ONLY -> "Chính"
                            CenterTextMode.ACTIVE_LIST -> "Bento"
                        }
                    },
                    onSelect = { mode -> onUpdateConfig { it.copy(centerTextMode = mode) } }
                )

                if (config.centerTextMode != CenterTextMode.HIDDEN) {
                    Spacer(modifier = Modifier.height(14.dp))
                    MinimalSliderRow(
                        title = "Vị trí theo chiều dọc",
                        valueLabel = "${(config.centerVerticalBias * 100).roundToInt()}%",
                        value = config.centerVerticalBias,
                        range = 0.25f..0.75f,
                        onValueChange = { v -> onUpdateConfig { it.copy(centerVerticalBias = v) } }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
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
            val isLightColor = argb == 0xFFFFFFFFL ||
                argb == 0xFFBAE6FDL ||
                argb == 0xFFFFCFA8L ||
                argb == 0xFFD9F7F5L
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (isSelected) 2.2.dp else 0.8.dp,
                        color = if (isSelected) AppColors.SystemBlue else AppColors.Hairline,
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = if (isLightColor) AppColors.InkPrimary else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
