package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.domain.CountdownCalculator
import com.dan.countdownwallpaper.model.BorderLayoutMode
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.WallpaperState
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EventsTab(
    state: WallpaperState,
    onAddClick: () -> Unit,
    onViewEvent: (CountdownEvent) -> Unit,
    onEditEvent: (CountdownEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onToggleEvent: (String, Boolean) -> Unit,
    onMoveEvent: (String, Int) -> Unit
) {
    val now = remember(state.events, state.config.drainMode) { ZonedDateTime.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val sortedEvents = remember(state.events) { state.events.sortedBy { it.sortOrder } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Các mốc đếm ngược",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = if (state.config.layoutMode == BorderLayoutMode.CONCENTRIC) {
                            "Thứ tự từ trên xuống = lớp viền từ ngoài vào trong"
                        } else {
                            "Chạm thẻ để sửa ngày, màu và cạnh hiển thị"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF475569)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                GlassPrimaryButton(
                    text = "Thêm",
                    icon = Icons.Rounded.Add,
                    onClick = onAddClick
                )
            }
        }

        if (sortedEvents.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Chưa có ngày đếm ngược nào",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nhấn \"Thêm\" để tạo mốc đếm ngược hiển thị viền cạnh màn hình.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedEvents, key = { _, e -> e.id }) { index, event ->
                val status = CountdownCalculator.compute(event, now, state.config.drainMode)
                val accentColor = Color(event.colorArgb)
                val companionColor = Color(CountdownPresets.companionGradientColor(event.colorArgb))

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(15.dp),
                    onClick = { onViewEvent(event) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Luminous vertical accent bar
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .height(40.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.verticalGradient(listOf(companionColor, accentColor))
                                )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                if (event.repeatYearly) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = "Lặp hàng năm",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            val edgeSuffix = if (state.config.layoutMode == BorderLayoutMode.PER_EDGE) {
                                event.edgePosition.labelVi
                            } else {
                                "Lớp #${index + 1}"
                            }
                            Text(
                                text = "${status.effectiveTargetDate.format(dateFormatter)} · $edgeSuffix",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (status.isCompleted) "Hôm nay" else "${status.remainingDays} ngày",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor
                            )
                            Text(
                                text = "${(status.remainingFraction * 100).toInt()}% viền",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Switch(
                            checked = event.isEnabled,
                            onCheckedChange = { onToggleEvent(event.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF0284C7),
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = Color.White.copy(alpha = 0.55f),
                                uncheckedBorderColor = Color.White.copy(alpha = 0.85f)
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Custom gradient glass progress track
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.45f))
                            .border(0.6.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(status.remainingFraction.coerceIn(0f, 1f))
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(companionColor, accentColor))
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Còn ${status.remainingDays}/${status.totalDays} ngày",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassMiniIconButton(
                                onClick = { onEditEvent(event) },
                                enabled = true
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "Chỉnh sửa",
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            GlassMiniIconButton(
                                onClick = { onMoveEvent(event.id, -1) },
                                enabled = index > 0
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowUpward,
                                    contentDescription = "Đẩy lên",
                                    tint = if (index > 0) Color(0xFF1E293B) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            GlassMiniIconButton(
                                onClick = { onMoveEvent(event.id, 1) },
                                enabled = index < sortedEvents.lastIndex
                            ) {
                                Icon(
                                    Icons.Rounded.ArrowDownward,
                                    contentDescription = "Đẩy xuống",
                                    tint = if (index < sortedEvents.lastIndex) Color(0xFF1E293B) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            GlassMiniIconButton(
                                onClick = { onDeleteEvent(event.id) },
                                enabled = true
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Xóa",
                                    tint = Color(0xFFF43F5E),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassMiniIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = if (enabled) 0.62f else 0.30f))
            .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape)
            .let { if (enabled) it.clickable(onClick = onClick) else it },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
