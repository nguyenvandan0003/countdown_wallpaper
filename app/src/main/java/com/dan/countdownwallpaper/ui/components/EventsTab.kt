package com.dan.countdownwallpaper.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dan.countdownwallpaper.domain.CountdownCalculator
import com.dan.countdownwallpaper.model.BorderLayoutMode
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.WallpaperState
import com.dan.countdownwallpaper.ui.theme.AppColors
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EventsTab(
    state: WallpaperState,
    onApplyLiveWallpaper: () -> Unit,
    onAddClick: () -> Unit,
    onViewEvent: (CountdownEvent) -> Unit,
    onToggleEvent: (String, Boolean) -> Unit
) {
    val now = remember(state.events, state.config.drainMode) { ZonedDateTime.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val sortedEvents = remember(state.events) { state.events.sortedBy { it.sortOrder } }
    val activeCount = remember(sortedEvents) { sortedEvents.count { it.isEnabled } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Compact Apple-style Live Wallpaper Preview Card
        item {
            MinimalCard(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                onClick = onApplyLiveWallpaper
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WallpaperPreviewCard(
                        state = state,
                        modifier = Modifier.height(64.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hình nền động",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$activeCount viền đang bật · ${state.config.borderSortOrder.labelVi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.InkSecondary
                        )
                    }
                    Text(
                        text = "Xem thử",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.SystemBlue
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = AppColors.InkTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(title = "Danh sách đếm ngược (${sortedEvents.size})")
        }

        if (sortedEvents.isEmpty()) {
            item {
                MinimalCard(contentPadding = PaddingValues(28.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Chưa có sự kiện nào",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Thêm ngày quan trọng để hiện viền đếm ngược trên màn hình.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.InkSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        MinimalPillButton(
                            text = "Thêm sự kiện",
                            icon = Icons.Rounded.Add,
                            containerColor = AppColors.SystemBlue,
                            onClick = onAddClick
                        )
                    }
                }
            }
        } else {
            itemsIndexed(sortedEvents, key = { _, e -> e.id }) { _, event ->
                val status = CountdownCalculator.compute(event, now, state.config.drainMode)
                val accentColor = Color(event.colorArgb)
                val pct = (status.remainingFraction * 100).toInt()

                MinimalCard(
                    cornerRadius = 16.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    onClick = { onViewEvent(event) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Crisp Apple-Watch-style mini progress ring
                        Box(
                            modifier = Modifier.size(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(38.dp)) {
                                val stroke = 3.5.dp.toPx()
                                drawArc(
                                    color = accentColor.copy(alpha = 0.16f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = accentColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * status.remainingFraction,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = AppColors.InkSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Title & Date
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppColors.InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (event.repeatYearly) {
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = "Lặp hàng năm",
                                        tint = AppColors.SystemBlue,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            val edgeInfo = if (state.config.layoutMode == BorderLayoutMode.PER_EDGE) {
                                " · ${event.edgePosition.labelVi}"
                            } else {
                                ""
                            }
                            Text(
                                text = "${status.effectiveTargetDate.format(dateFormatter)}$edgeInfo",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppColors.InkSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Sculpted Day Count
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (status.isCompleted) "0" else status.remainingDays.toString(),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp
                                ),
                                color = AppColors.InkPrimary
                            )
                            Text(
                                text = if (status.isCompleted) "hôm nay" else "ngày",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = AppColors.InkSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        MinimalSwitch(
                            checked = event.isEnabled,
                            onCheckedChange = { onToggleEvent(event.id, it) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
