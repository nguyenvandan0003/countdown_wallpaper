package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.BorderLayoutMode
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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Kiểu bố cục nhiều viền", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BorderLayoutMode.entries.forEach { mode ->
                FilterChip(
                    selected = config.layoutMode == mode,
                    onClick = { onUpdateConfig { it.copy(layoutMode = mode) } },
                    label = { Text(mode.labelVi) }
                )
            }
        }

        Text("Cách viền thu ngắn", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DrainMode.entries.forEach { mode ->
                FilterChip(
                    selected = config.drainMode == mode,
                    onClick = { onUpdateConfig { it.copy(drainMode = mode) } },
                    label = { Text(mode.labelVi) }
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        SliderSettingRow(
            title = "Độ dày viền",
            valueLabel = "${config.borderWidthDp.roundToInt()} dp",
            value = config.borderWidthDp,
            range = 2f..16f,
            onValueChange = { v -> onUpdateConfig { it.copy(borderWidthDp = v) } }
        )

        SliderSettingRow(
            title = "Khoảng cách giữa các viền",
            valueLabel = "${config.borderGapDp.roundToInt()} dp",
            value = config.borderGapDp,
            range = 0f..14f,
            onValueChange = { v -> onUpdateConfig { it.copy(borderGapDp = v) } }
        )

        SliderSettingRow(
            title = "Độ bo góc màn hình",
            valueLabel = "${config.cornerRadiusDp.roundToInt()} dp",
            value = config.cornerRadiusDp,
            range = 0f..64f,
            onValueChange = { v -> onUpdateConfig { it.copy(cornerRadiusDp = v) } }
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        SwitchSettingRow(
            title = "Hiện rãnh mờ phần ngày đã qua",
            subtitle = "Giúp nhìn rõ tỷ lệ ngày còn lại so với tổng chu kỳ",
            checked = config.showUnfilledTrack,
            onCheckedChange = { v -> onUpdateConfig { it.copy(showUnfilledTrack = v) } }
        )

        SwitchSettingRow(
            title = "Hiệu ứng phát sáng viền (Neon Glow)",
            subtitle = "Làm nổi bật các lớp viền trên nền tối",
            checked = config.glowEnabled,
            onCheckedChange = { v -> onUpdateConfig { it.copy(glowEnabled = v) } }
        )

        SwitchSettingRow(
            title = "Hiện nhãn nhỏ ở đầu viền",
            subtitle = "Hiển thị tên rút gọn + số ngày còn lại ngay tại viền",
            checked = config.showEdgeLabels,
            onCheckedChange = { v -> onUpdateConfig { it.copy(showEdgeLabels = v) } }
        )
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range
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
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
