package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.BorderLayoutMode
import com.dan.countdownwallpaper.model.BorderSortOrder
import com.dan.countdownwallpaper.model.DrainMode
import com.dan.countdownwallpaper.model.WallpaperConfig
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BordersTab(
    config: WallpaperConfig,
    onUpdateConfig: ((WallpaperConfig) -> WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Layout & Drain Mode
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            GlassSectionTitle(title = "Bố cục & Nhịp thu ngắn", icon = Icons.Rounded.DashboardCustomize)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Kiểu hiển thị nhiều viền",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF475569)
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BorderLayoutMode.entries.forEach { mode ->
                    GlassChip(
                        label = mode.labelVi,
                        selected = config.layoutMode == mode,
                        onClick = { onUpdateConfig { it.copy(layoutMode = mode) } }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Sắp xếp thứ tự viền (Cao ↔ Thấp)",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF475569)
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BorderSortOrder.entries.forEach { order ->
                    GlassChip(
                        label = order.labelVi,
                        selected = config.borderSortOrder == order,
                        onClick = { onUpdateConfig { it.copy(borderSortOrder = order) } }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Cách viền thu ngắn",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF475569)
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrainMode.entries.forEach { mode ->
                    GlassChip(
                        label = mode.labelVi,
                        selected = config.drainMode == mode,
                        onClick = { onUpdateConfig { it.copy(drainMode = mode) } }
                    )
                }
            }
        }

        // Card 2: Geometry Sliders
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            GlassSectionTitle(title = "Kích thước & Bo góc", icon = Icons.Rounded.Tune)
            Spacer(modifier = Modifier.height(12.dp))

            SliderSettingRow(
                title = "Độ dày viền",
                valueLabel = String.format("%.1f dp", config.borderWidthDp),
                value = config.borderWidthDp.coerceIn(1.5f, 12f),
                range = 1.5f..12f,
                onValueChange = { v -> onUpdateConfig { it.copy(borderWidthDp = (v * 2f).roundToInt() / 2f) } }
            )

            Spacer(modifier = Modifier.height(6.dp))
            SliderSettingRow(
                title = "Khoảng cách giữa các viền",
                valueLabel = String.format("%.1f dp", config.borderGapDp),
                value = config.borderGapDp.coerceIn(0f, 8f),
                range = 0f..8f,
                onValueChange = { v -> onUpdateConfig { it.copy(borderGapDp = (v * 2f).roundToInt() / 2f) } }
            )

            Spacer(modifier = Modifier.height(6.dp))
            SliderSettingRow(
                title = "Độ bo góc màn hình",
                valueLabel = "${config.cornerRadiusDp.roundToInt()} dp",
                value = config.cornerRadiusDp,
                range = 0f..64f,
                onValueChange = { v -> onUpdateConfig { it.copy(cornerRadiusDp = v) } }
            )
        }

        // Card 3: Visual Effects
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            GlassSectionTitle(title = "Hiệu ứng viền", icon = Icons.Rounded.AutoAwesome)
            Spacer(modifier = Modifier.height(12.dp))

            SwitchSettingRow(
                title = "Hiện rãnh mờ phần ngày đã qua",
                subtitle = "Đường ray mảnh giúp nhìn rõ tỷ lệ ngày còn lại",
                checked = config.showUnfilledTrack,
                onCheckedChange = { v -> onUpdateConfig { it.copy(showUnfilledTrack = v) } }
            )

            Spacer(modifier = Modifier.height(10.dp))
            SwitchSettingRow(
                title = "Hiệu ứng phát sáng & đầu sao chổi",
                subtitle = "Quầng sáng halo tinh tế dọc viền và điểm sáng đầu viền",
                checked = config.glowEnabled,
                onCheckedChange = { v -> onUpdateConfig { it.copy(glowEnabled = v) } }
            )

            Spacer(modifier = Modifier.height(10.dp))
            SwitchSettingRow(
                title = "Hiện nhãn nhỏ ở đầu viền",
                subtitle = "Hiển thị tên rút gọn + số ngày ngay tại đầu viền",
                checked = config.showEdgeLabels,
                onCheckedChange = { v -> onUpdateConfig { it.copy(showEdgeLabels = v) } }
            )
        }
    }
}

@Composable
internal fun SliderSettingRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF0F172A)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.62f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    valueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF0284C7),
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF0284C7),
                activeTrackColor = Color(0xFF0284C7),
                inactiveTrackColor = Color.White.copy(alpha = 0.55f)
            )
        )
    }
}

@Composable
internal fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0F172A)
            )
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF334155)
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF0284C7),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.55f),
                uncheckedBorderColor = Color.White.copy(alpha = 0.85f)
            )
        )
    }
}
