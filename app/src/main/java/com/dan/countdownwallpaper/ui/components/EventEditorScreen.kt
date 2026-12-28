package com.dan.countdownwallpaper.ui.components

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.EdgePosition
import com.dan.countdownwallpaper.ui.theme.AppColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EventEditorScreen(
    initialEvent: CountdownEvent?,
    onBack: () -> Unit,
    onSave: (CountdownEvent) -> Unit
) {
    BackHandler(onBack = onBack)

    val today = remember { LocalDate.now() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }

    var title by remember(initialEvent?.id) { mutableStateOf(initialEvent?.title ?: "") }
    var startEpochDay by remember(initialEvent?.id) {
        mutableLongStateOf(initialEvent?.startDateEpochDay ?: today.toEpochDay())
    }
    var targetEpochDay by remember(initialEvent?.id) {
        mutableLongStateOf(initialEvent?.targetDateEpochDay ?: today.plusDays(50).toEpochDay())
    }
    var selectedColor by remember(initialEvent?.id) {
        mutableLongStateOf(initialEvent?.colorArgb ?: CountdownPresets.colorPalette.first())
    }
    var repeatYearly by remember(initialEvent?.id) { mutableStateOf(initialEvent?.repeatYearly ?: false) }
    var edgePosition by remember(initialEvent?.id) {
        mutableStateOf(initialEvent?.edgePosition ?: EdgePosition.TOP)
    }

    var pickingTargetDate by remember { mutableStateOf(false) }
    var pickingStartDate by remember { mutableStateOf(false) }

    val startDate = LocalDate.ofEpochDay(startEpochDay)
    val targetDate = LocalDate.ofEpochDay(targetEpochDay)
    val totalDays = ChronoUnit.DAYS.between(startDate, targetDate).coerceAtLeast(1L)
    val accentColor = Color(selectedColor)
    val companionColor = Color(CountdownPresets.companionGradientColor(selectedColor))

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

    fun submitSave() {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.GroupedBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Apple iOS Modal Header: Hủy | Title | Lưu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Hủy",
                style = MaterialTheme.typography.bodyLarge,
                color = AppColors.SystemBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )

            Text(
                text = if (initialEvent == null) "Sự kiện mới" else "Chỉnh sửa",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = AppColors.InkPrimary
            )

            Text(
                text = "Lưu",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = AppColors.SystemBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = ::submitSave)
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
            // Section 1: Name & Quick Presets
            Column {
                SectionHeader(title = "Thông tin")
                MinimalCard(contentPadding = PaddingValues(16.dp)) {
                    if (initialEvent == null) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PresetPill("Tết Nguyên Đán") {
                                val tet = CountdownPresets.nextLunarNewYear(today)
                                title = "Tết Nguyên Đán"
                                targetEpochDay = tet.toEpochDay()
                                startEpochDay = tet.minusDays(50).let { if (it.isAfter(today)) today else it }.toEpochDay()
                                selectedColor = 0xFFFF5252
                                repeatYearly = false
                            }
                            PresetPill("Năm mới") {
                                val ny = CountdownPresets.nextSolarNewYear(today)
                                title = "Năm mới ${ny.year}"
                                targetEpochDay = ny.toEpochDay()
                                startEpochDay = ny.minusDays(30).let { if (it.isAfter(today)) today else it }.toEpochDay()
                                selectedColor = 0xFF00E5FF
                                repeatYearly = true
                            }
                            PresetPill("50 ngày") {
                                title = "Mục tiêu 50 ngày"
                                startEpochDay = today.toEpochDay()
                                targetEpochDay = today.plusDays(50).toEpochDay()
                                selectedColor = 0xFF69F0AE
                                repeatYearly = false
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tên sự kiện") },
                        placeholder = { Text("VD: Tết, Sinh nhật, Kỳ thi...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = AppColors.GroupedBackground,
                            unfocusedContainerColor = AppColors.GroupedBackground,
                            focusedBorderColor = AppColors.SystemBlue,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Section 2: Dates & Recurrence
            Column {
                SectionHeader(title = "Thời gian")
                MinimalCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    DateRow("Ngày bắt đầu", startDate.format(dateFormatter)) {
                        pickingStartDate = true
                    }
                    MinimalDivider()
                    DateRow("Ngày đích", targetDate.format(dateFormatter)) {
                        pickingTargetDate = true
                    }
                    MinimalDivider()
                    MinimalSwitchRow(
                        title = "Lặp lại hàng năm",
                        subtitle = "Chu kỳ $totalDays ngày · mỗi ngày bớt 1/$totalDays viền",
                        checked = repeatYearly,
                        onCheckedChange = { repeatYearly = it }
                    )
                }
            }

            // Section 3: Color & Edge
            Column {
                SectionHeader(title = "Màu sắc & Cạnh hiển thị")
                MinimalCard(contentPadding = PaddingValues(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(companionColor, accentColor)))
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CountdownPresets.colorPalette.forEach { argb ->
                            val isSelected = selectedColor == argb
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 0.8.dp,
                                        color = if (isSelected) AppColors.InkPrimary else AppColors.Hairline,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = argb },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = AppColors.InkPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    MinimalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    Text(
                        text = "Cạnh hiển thị (khi chọn chế độ Từng cạnh)",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = AppColors.InkSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MinimalSegmentedControl(
                        items = EdgePosition.entries,
                        selectedItem = edgePosition,
                        labelOf = {
                            when (it) {
                                EdgePosition.TOP -> "Trên"
                                EdgePosition.RIGHT -> "Phải"
                                EdgePosition.BOTTOM -> "Dưới"
                                EdgePosition.LEFT -> "Trái"
                            }
                        },
                        onSelect = { edgePosition = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PresetPill(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(AppColors.GroupedBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = AppColors.InkPrimary
        )
    }
}

@Composable
private fun DateRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = AppColors.InkPrimary)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(AppColors.GroupedBackground)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.SystemBlue
            )
        }
    }
}
