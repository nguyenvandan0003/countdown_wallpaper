package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.BorderLayoutMode
import com.dan.countdownwallpaper.model.BorderSortOrder
import com.dan.countdownwallpaper.model.DrainMode
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.ui.theme.AppColors
import kotlin.math.roundToInt

@Composable
fun BordersTab(
    config: WallpaperConfig,
    onUpdateConfig: ((WallpaperConfig) -> WallpaperConfig) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section 1: Layout & Sort
        Column {
            SectionHeader(title = "Bố cục & Sắp xếp")
            MinimalCard(contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "Kiểu hiển thị viền",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.InkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                MinimalSegmentedControl(
                    items = BorderLayoutMode.entries,
                    selectedItem = config.layoutMode,
                    labelOf = {
                        when (it) {
                            BorderLayoutMode.CONCENTRIC -> "Lồng nhau"
                            BorderLayoutMode.PER_EDGE -> "Từng cạnh"
                        }
                    },
                    onSelect = { mode -> onUpdateConfig { it.copy(layoutMode = mode) } }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Thứ tự lớp viền",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.InkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                MinimalSegmentedControl(
                    items = BorderSortOrder.entries,
                    selectedItem = config.borderSortOrder,
                    labelOf = { it.labelVi },
                    onSelect = { order -> onUpdateConfig { it.copy(borderSortOrder = order) } }
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Nhịp thu ngắn",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.InkSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                MinimalSegmentedControl(
                    items = DrainMode.entries,
                    selectedItem = config.drainMode,
                    labelOf = {
                        when (it) {
                            DrainMode.DAILY_STEP -> "Theo ngày"
                            DrainMode.CONTINUOUS -> "Liên tục"
                        }
                    },
                    onSelect = { mode -> onUpdateConfig { it.copy(drainMode = mode) } }
                )
            }
        }

        // Section 2: Dimensions
        Column {
            SectionHeader(title = "Kích thước & Bo góc")
            MinimalCard(contentPadding = PaddingValues(16.dp)) {
                MinimalSliderRow(
                    title = "Độ dày viền",
                    valueLabel = String.format("%.1f dp", config.borderWidthDp),
                    value = config.borderWidthDp.coerceIn(1.0f, 8.0f),
                    range = 1.0f..8.0f,
                    onValueChange = { v -> onUpdateConfig { it.copy(borderWidthDp = (v * 2f).roundToInt() / 2f) } }
                )
                MinimalDivider(modifier = Modifier.padding(vertical = 8.dp))
                MinimalSliderRow(
                    title = "Khoảng cách giữa các viền",
                    valueLabel = String.format("%.1f dp", config.borderGapDp),
                    value = config.borderGapDp.coerceIn(0f, 8f),
                    range = 0f..8f,
                    onValueChange = { v -> onUpdateConfig { it.copy(borderGapDp = (v * 2f).roundToInt() / 2f) } }
                )
                MinimalDivider(modifier = Modifier.padding(vertical = 8.dp))
                MinimalSliderRow(
                    title = "Độ bo góc màn hình",
                    valueLabel = "${config.cornerRadiusDp.roundToInt()} dp",
                    value = config.cornerRadiusDp,
                    range = 0f..64f,
                    onValueChange = { v -> onUpdateConfig { it.copy(cornerRadiusDp = v) } }
                )
            }
        }

        // Section 3: Visual Effects
        Column {
            SectionHeader(title = "Hiệu ứng")
            MinimalCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                MinimalSwitchRow(
                    title = "Rãnh mờ phần đã qua",
                    subtitle = "Hiển thị đường ray mảnh phần ngày đã trôi qua",
                    checked = config.showUnfilledTrack,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(showUnfilledTrack = v) } }
                )
                MinimalDivider(modifier = Modifier.padding(vertical = 6.dp))
                MinimalSwitchRow(
                    title = "Phát sáng & đầu sao chổi",
                    subtitle = "Quầng sáng nhẹ dọc viền và điểm sáng đầu viền",
                    checked = config.glowEnabled,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(glowEnabled = v) } }
                )
                MinimalDivider(modifier = Modifier.padding(vertical = 6.dp))
                MinimalSwitchRow(
                    title = "Nhãn tên ở đầu viền",
                    subtitle = "Hiện tên rút gọn và số ngày ngay tại viền",
                    checked = config.showEdgeLabels,
                    onCheckedChange = { v -> onUpdateConfig { it.copy(showEdgeLabels = v) } }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
