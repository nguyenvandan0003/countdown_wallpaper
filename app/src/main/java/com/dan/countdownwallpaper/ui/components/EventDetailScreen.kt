package com.dan.countdownwallpaper.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.domain.CountdownCalculator
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.ui.theme.AppColors
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EventDetailScreen(
    event: CountdownEvent,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit
) {
    BackHandler(onBack = onBack)

    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(event.id) {
        while (true) {
            now = ZonedDateTime.now()
            delay(1000L)
        }
    }

    val detail = remember(event, now) { CountdownCalculator.computeDetailed(event, now) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val accentColor = Color(event.colorArgb)
    val companionColor = Color(CountdownPresets.companionGradientColor(event.colorArgb))
    val totalRemainingHours = detail.totalRemainingSeconds / 3_600L
    val totalRemainingMinutes = detail.totalRemainingSeconds / 60L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.GroupedBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Apple iOS Clean Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = AppColors.SystemBlue,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sự kiện",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.SystemBlue
                )
            }

            Text(
                text = "Sửa",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.SystemBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onEditClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card
            MinimalCard(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.InkPrimary
                            )
                            if (event.repeatYearly) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = "Lặp hàng năm",
                                    tint = AppColors.SystemBlue,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Ngày đích ${detail.status.effectiveTargetDate.format(dateFormatter)} · 00:00",
                            style = MaterialTheme.typography.bodySmall,
                            color = AppColors.InkSecondary
                        )
                    }

                    // Large Circular Ring
                    Box(
                        modifier = Modifier.size(168.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(168.dp)) {
                            val stroke = 12.dp.toPx()
                            drawArc(
                                color = accentColor.copy(alpha = 0.14f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(companionColor, accentColor, companionColor)),
                                startAngle = -90f,
                                sweepAngle = 360f * detail.exactFraction,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%.2f%%", detail.exactFraction * 100f),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.InkPrimary
                            )
                            Text(
                                text = if (detail.status.isCompleted) "đã đến ngày!" else "còn lại",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppColors.InkSecondary
                            )
                        }
                    }

                    // 4 Live Time Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeUnitTile(
                            value = detail.days.toString(),
                            label = "Ngày",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        TimeUnitTile(
                            value = String.format("%02d", detail.hours),
                            label = "Giờ",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        TimeUnitTile(
                            value = String.format("%02d", detail.minutes),
                            label = "Phút",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                        TimeUnitTile(
                            value = String.format("%02d", detail.seconds),
                            label = "Giây",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Stats Group
            Column {
                SectionHeader(title = "Thống kê chi tiết")
                MinimalCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    DetailRow("Ngày bắt đầu", "${detail.status.effectiveStartDate.format(dateFormatter)} · 00:00")
                    MinimalDivider()
                    DetailRow("Tổng chu kỳ", "${detail.status.totalDays} ngày")
                    MinimalDivider()
                    DetailRow("Đã trôi qua", "${detail.elapsedDays} ngày ${detail.elapsedHours} giờ")
                    MinimalDivider()
                    DetailRow("Tổng giờ còn lại", "$totalRemainingHours giờ")
                    MinimalDivider()
                    DetailRow("Tổng phút còn lại", "$totalRemainingMinutes phút")
                    MinimalDivider()
                    DetailRow("Lặp lại hàng năm", if (event.repeatYearly) "Có" else "Không")
                }
            }

            // Actions Group (cleanly tucked here instead of cluttering the main list!)
            Column {
                SectionHeader(title = "Thao tác")
                MinimalCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                    if (canMoveUp) {
                        ActionRow(
                            icon = Icons.Rounded.ArrowUpward,
                            label = "Đưa lên trên danh sách",
                            tint = AppColors.InkPrimary,
                            onClick = onMoveUp
                        )
                        MinimalDivider()
                    }
                    if (canMoveDown) {
                        ActionRow(
                            icon = Icons.Rounded.ArrowDownward,
                            label = "Đưa xuống dưới danh sách",
                            tint = AppColors.InkPrimary,
                            onClick = onMoveDown
                        )
                        MinimalDivider()
                    }
                    ActionRow(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "Xóa sự kiện",
                        tint = AppColors.SystemRed,
                        onClick = onDelete
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TimeUnitTile(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.GroupedBackground)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AppColors.InkSecondary
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = AppColors.InkSecondary)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = AppColors.InkPrimary
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = tint
        )
    }
}
