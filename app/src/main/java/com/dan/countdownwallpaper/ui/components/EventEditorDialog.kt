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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.EdgePosition
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorDialog(
    initialEvent: CountdownEvent?,
    onDismiss: () -> Unit,
    onSave: (CountdownEvent) -> Unit
) {
    val today = remember { LocalDate.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var startEpochDay by remember {
        mutableLongStateOf(initialEvent?.startDateEpochDay ?: today.toEpochDay())
    }
    var targetEpochDay by remember {
        mutableLongStateOf(initialEvent?.targetDateEpochDay ?: today.plusDays(50).toEpochDay())
    }
    var selectedColor by remember {
        mutableLongStateOf(initialEvent?.colorArgb ?: CountdownPresets.colorPalette.first())
    }
    var repeatYearly by remember { mutableStateOf(initialEvent?.repeatYearly ?: false) }
    var edgePosition by remember { mutableStateOf(initialEvent?.edgePosition ?: EdgePosition.TOP) }

    var pickingTargetDate by remember { mutableStateOf(false) }
    var pickingStartDate by remember { mutableStateOf(false) }

    val startDate = LocalDate.ofEpochDay(startEpochDay)
    val targetDate = LocalDate.ofEpochDay(targetEpochDay)
    val totalDays = ChronoUnit.DAYS.between(startDate, targetDate).coerceAtLeast(1L)

    if (pickingTargetDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = targetDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingTargetDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        targetEpochDay = picked.toEpochDay()
                        if (startEpochDay > targetEpochDay) {
                            startEpochDay = picked.toEpochDay()
                        }
                    }
                    pickingTargetDate = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { pickingTargetDate = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (pickingStartDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = startDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        startEpochDay = picked.toEpochDay()
                    }
                    pickingStartDate = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { pickingStartDate = false }) { Text("Hủy") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp,
            contentPadding = PaddingValues(20.dp),
            translucentAlphaTop = 0.88f,
            translucentAlphaBottom = 0.78f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (initialEvent == null) "Thêm ngày đếm ngược" else "Chỉnh sửa sự kiện",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                if (initialEvent == null) {
                    Text(
                        text = "Gợi ý nhanh",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF475569)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassChip(
                            label = "Tết Nguyên Đán",
                            selected = false,
                            onClick = {
                                val tet = CountdownPresets.nextLunarNewYear(today)
                                title = "Tết Nguyên Đán"
                                targetEpochDay = tet.toEpochDay()
                                startEpochDay = tet.minusDays(50).let { if (it.isAfter(today)) today else it }.toEpochDay()
                                selectedColor = 0xFFFF5252
                                repeatYearly = false
                            }
                        )
                        GlassChip(
                            label = "Năm mới",
                            selected = false,
                            onClick = {
                                val ny = CountdownPresets.nextSolarNewYear(today)
                                title = "Năm mới ${ny.year}"
                                targetEpochDay = ny.toEpochDay()
                                startEpochDay = ny.minusDays(30).let { if (it.isAfter(today)) today else it }.toEpochDay()
                                selectedColor = 0xFF00E5FF
                                repeatYearly = true
                            }
                        )
                        GlassChip(
                            label = "50 ngày",
                            selected = false,
                            onClick = {
                                title = "Mục tiêu 50 ngày"
                                startEpochDay = today.toEpochDay()
                                targetEpochDay = today.plusDays(50).toEpochDay()
                                selectedColor = 0xFF69F0AE
                                repeatYearly = false
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sự kiện") },
                    placeholder = { Text("VD: Tết, Sinh nhật, Kỳ thi...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickingStartDate = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Bắt đầu", style = MaterialTheme.typography.labelSmall)
                            Text(startDate.format(dateFormatter), fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedButton(
                        onClick = { pickingTargetDate = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(" Ngày đích", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(targetDate.format(dateFormatter), fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Text(
                    text = "Chu kỳ viền: $totalDays ngày (mỗi ngày bớt 1/$totalDays chiều dài viền)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF0284C7),
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "Màu viền cạnh",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF475569)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CountdownPresets.colorPalette.forEach { argb ->
                        val isSelected = selectedColor == argb
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .shadow(if (isSelected) 6.dp else 2.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.2.dp,
                                    color = if (isSelected) Color(0xFF0284C7) else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = argb },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Cạnh hiển thị (chế độ Gán từng cạnh)",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF475569)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EdgePosition.entries.forEach { pos ->
                        GlassChip(
                            label = pos.labelVi,
                            selected = edgePosition == pos,
                            onClick = { edgePosition = pos }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Lặp lại hàng năm",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            "Tự chuyển sang năm sau khi qua ngày đích",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                    Switch(
                        checked = repeatYearly,
                        onCheckedChange = { repeatYearly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF0284C7)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Hủy", color = Color(0xFF475569))
                    }
                    GlassPrimaryButton(
                        text = "Lưu",
                        onClick = {
                            val safeTitle = title.trim().ifEmpty { "Sự kiện đếm ngược" }
                            val safeStart = minOf(startEpochDay, targetEpochDay)
                            val result = (initialEvent ?: CountdownEvent(
                                title = safeTitle,
                                startDateEpochDay = safeStart,
                                targetDateEpochDay = targetEpochDay
                            )).copy(
                                title = safeTitle,
                                startDateEpochDay = safeStart,
                                targetDateEpochDay = targetEpochDay,
                                colorArgb = selectedColor,
                                repeatYearly = repeatYearly,
                                edgePosition = edgePosition
                            )
                            onSave(result)
                        }
                    )
                }
            }
        }
    }
}
