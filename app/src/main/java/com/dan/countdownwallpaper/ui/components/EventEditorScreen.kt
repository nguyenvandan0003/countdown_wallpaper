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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
                        text = if (initialEvent == null) "Thêm sự kiện" else "Chỉnh sửa sự kiện",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                GlassPrimaryButton(
                    text = "Lưu",
                    icon = Icons.Rounded.Check,
                    onClick = ::submitSave
                )
            }

            // Full-Screen Scrollable Form
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Card 1: Name & Quick Presets
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    GlassSectionTitle(title = "Thông tin sự kiện", icon = Icons.Rounded.EditNote)
                    Spacer(modifier = Modifier.height(14.dp))

                    if (initialEvent == null) {
                        Text(
                            text = "Gợi ý nhanh",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF475569)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Tên sự kiện") },
                        placeholder = { Text("VD: Tết, Sinh nhật, Kỳ thi...") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.65f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.45f),
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.85f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Card 2: Dates & Recurrence
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    GlassSectionTitle(title = "Thời gian & Chu kỳ", icon = Icons.Rounded.CalendarMonth)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DatePickerGlassTile(
                            label = "Ngày bắt đầu",
                            dateText = startDate.format(dateFormatter),
                            onClick = { pickingStartDate = true },
                            modifier = Modifier.weight(1f)
                        )
                        DatePickerGlassTile(
                            label = "Ngày đích",
                            dateText = targetDate.format(dateFormatter),
                            onClick = { pickingTargetDate = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.55f))
                            .border(1.dp, Color.White.copy(alpha = 0.88f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "Chu kỳ viền: $totalDays ngày (mỗi ngày bớt 1/$totalDays chiều dài viền)",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0284C7),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                "Lặp lại hàng năm",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                "Tự chuyển sang năm sau khi qua ngày đích",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF475569)
                            )
                        }
                        Switch(
                            checked = repeatYearly,
                            onCheckedChange = { repeatYearly = it },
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

                // Card 3: Border Color & Edge Position
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    GlassSectionTitle(title = "Màu sắc & Vị trí viền", icon = Icons.Rounded.Palette)
                    Spacer(modifier = Modifier.height(14.dp))

                    // Live ribbon preview strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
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
                                    .size(38.dp)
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

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Cạnh hiển thị (chế độ Gán từng cạnh)",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF475569)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EdgePosition.entries.forEach { pos ->
                            GlassChip(
                                label = pos.labelVi,
                                selected = edgePosition == pos,
                                onClick = { edgePosition = pos }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DatePickerGlassTile(
    label: String,
    dateText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.60f))
            .border(1.1.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF475569)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dateText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
        )
    }
}
