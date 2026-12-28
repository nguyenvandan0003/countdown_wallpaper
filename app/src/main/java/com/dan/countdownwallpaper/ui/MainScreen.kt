package com.dan.countdownwallpaper.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.ui.components.AppearanceTab
import com.dan.countdownwallpaper.ui.components.BordersTab
import com.dan.countdownwallpaper.ui.components.EventDetailDialog
import com.dan.countdownwallpaper.ui.components.EventEditorDialog
import com.dan.countdownwallpaper.ui.components.EventsTab
import com.dan.countdownwallpaper.ui.components.GlassCard
import com.dan.countdownwallpaper.ui.components.GlassMeshBackground
import com.dan.countdownwallpaper.ui.components.GlassPillTabs
import com.dan.countdownwallpaper.ui.components.GlassPrimaryButton
import com.dan.countdownwallpaper.ui.components.WallpaperPreviewCard

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    pendingEditEventId: String? = null,
    onConsumePendingEditEvent: () -> Unit = {},
    onApplyLiveWallpaper: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var viewingEventId by remember { mutableStateOf<String?>(null) }
    var editingEvent by remember { mutableStateOf<CountdownEvent?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    LaunchedEffect(pendingEditEventId, state.events) {
        if (!pendingEditEventId.isNullOrBlank()) {
            val matched = state.events.firstOrNull { it.id == pendingEditEventId }
            if (matched != null) {
                selectedTab = 0
                viewingEventId = matched.id
            }
            onConsumePendingEditEvent()
        }
    }

    val viewingEvent = remember(viewingEventId, state.events) {
        state.events.firstOrNull { it.id == viewingEventId }
    }

    if (viewingEvent != null) {
        EventDetailDialog(
            event = viewingEvent,
            onDismiss = { viewingEventId = null },
            onEditClick = {
                editingEvent = viewingEvent
                viewingEventId = null
                showEditorDialog = true
            }
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pickBackgroundImage(uri)
        }
    }

    if (showEditorDialog) {
        EventEditorDialog(
            initialEvent = editingEvent,
            onDismiss = { showEditorDialog = false },
            onSave = { event ->
                viewModel.upsertEvent(event)
                showEditorDialog = false
            }
        )
    }

    GlassMeshBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Frosted Glass Hero Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                cornerRadius = 26.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WallpaperPreviewCard(
                        state = state,
                        modifier = Modifier.height(190.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeCount = state.events.count { it.isEnabled }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.62f))
                                .border(1.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$activeCount viền đang bật",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0284C7)
                            )
                        }

                        Text(
                            text = "Countdown Edge",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )

                        Text(
                            text = "Hình nền động đếm ngược với nhiều lớp viền cạnh thu ngắn theo từng ngày.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF475569)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        GlassPrimaryButton(
                            text = "Đặt hình nền động",
                            icon = Icons.Rounded.Wallpaper,
                            onClick = onApplyLiveWallpaper,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Floating Frosted Pill Tabs
            val tabs = listOf(
                "Sự kiện" to Icons.Rounded.CalendarMonth,
                "Viền cạnh" to Icons.Rounded.AutoAwesome,
                "Nền & Chữ" to Icons.Rounded.Palette
            )
            GlassPillTabs(
                tabs = tabs,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Tab content
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> EventsTab(
                        state = state,
                        onAddClick = {
                            editingEvent = null
                            showEditorDialog = true
                        },
                        onViewEvent = { ev ->
                            viewingEventId = ev.id
                        },
                        onEditEvent = { ev ->
                            editingEvent = ev
                            showEditorDialog = true
                        },
                        onDeleteEvent = { id -> viewModel.deleteEvent(id) },
                        onToggleEvent = { id, enabled -> viewModel.toggleEvent(id, enabled) },
                        onMoveEvent = { id, dir -> viewModel.moveEvent(id, dir) }
                    )
                    1 -> BordersTab(
                        config = state.config,
                        onUpdateConfig = { transform -> viewModel.updateConfig(transform) }
                    )
                    2 -> AppearanceTab(
                        config = state.config,
                        onUpdateConfig = { transform -> viewModel.updateConfig(transform) },
                        onPickImageClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }
    }
}
