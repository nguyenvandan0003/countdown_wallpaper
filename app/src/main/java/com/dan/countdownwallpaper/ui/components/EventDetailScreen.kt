package com.dan.countdownwallpaper.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.domain.CountdownCalculator
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import kotlinx.coroutines.delay
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun EventDetailScreen(
    event: CountdownEvent,
    onBack: () -> Unit,
    onEditClick: () -> Unit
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

    GlassMeshBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Glass Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.62f))
                            .border(1.2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color(0xFF0F172A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Chi tiết sự kiện",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                GlassPrimaryButton(
                    text = "Chỉnh sửa",
                    icon = Icons.Rounded.Edit,
                    onClick = onEditClick
                )
            }

            // Scrollable Full-Screen Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Glass Card: Title + Large Progress Ring + Live 4-Unit Clock
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 28.dp,
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Event Title & Target Date Pill
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(accentColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                if (event.repeatYearly) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = "Lặp hàng năm",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.62f))
                                    .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "Ngày đích: ${detail.status.effectiveTargetDate.format(dateFormatter)} · 00:00",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155)
                                )
                            }
                        }

                        // Large Circular Progress Ring
                        Box(
                            modifier = Modifier.size(172.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(172.dp)) {
                                val stroke = 13.dp.toPx()
                                drawArc(
                                    color = Color.White.copy(alpha = 0.55f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        listOf(companionColor, accentColor, companionColor)
                                    ),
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
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = if (detail.status.isCompleted) "đã đến ngày!" else "viền còn lại",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF475569)
                                )
                            }
                        }

                        // Live 4-Unit Countdown: Days : Hours : Minutes : Seconds
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimeUnitGlassTile(
                                value = detail.days.toString(),
                                label = "Ngày",
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            )
                            TimeUnitGlassTile(
                                value = String.format("%02d", detail.hours),
                                label = "Giờ",
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            )
                            TimeUnitGlassTile(
                                value = String.format("%02d", detail.minutes),
                                label = "Phút",
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            )
                            TimeUnitGlassTile(
                                value = String.format("%02d", detail.seconds),
                                label = "Giây",
                                accentColor = accentColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Detailed Breakdown Glass Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    GlassSectionTitle(title = "Thống kê thời gian", icon = Icons.Rounded.Schedule)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Full-width gradient progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.55f))
                            .border(0.6.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(detail.exactFraction.coerceIn(0f, 1f))
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.horizontalGradient(listOf(companionColor, accentColor)))
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        DetailStatRow(
                            label = "Ngày bắt đầu",
                            value = "${detail.status.effectiveStartDate.format(dateFormatter)} · 00:00"
                        )
                        DetailStatRow(
                            label = "Ngày đích",
                            value = "${detail.status.effectiveTargetDate.format(dateFormatter)} · 00:00"
                        )
                        DetailStatRow(
                            label = "Tổng chu kỳ",
                            value = "${detail.status.totalDays} ngày"
                        )
                        DetailStatRow(
                            label = "Đã trôi qua",
                            value = "${detail.elapsedDays} ngày ${detail.elapsedHours} giờ"
                        )
                        DetailStatRow(
                            label = "Tổng giờ còn lại",
                            value = "$totalRemainingHours giờ"
                        )
                        DetailStatRow(
                            label = "Tổng phút còn lại",
                            value = "$totalRemainingMinutes phút"
                        )
                        DetailStatRow(
                            label = "Lặp lại hàng năm",
                            value = if (event.repeatYearly) "Có" else "Không"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun TimeUnitGlassTile(
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.68f))
            .border(1.1.dp, Color.White, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF475569)
        )
    }
}

@Composable
private fun DetailStatRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.45f))
            .border(0.8.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF475569)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}
