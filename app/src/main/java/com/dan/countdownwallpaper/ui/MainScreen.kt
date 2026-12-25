package com.dan.countdownwallpaper.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.ui.components.AppearanceTab
import com.dan.countdownwallpaper.ui.components.BordersTab
import com.dan.countdownwallpaper.ui.components.EventEditorDialog
import com.dan.countdownwallpaper.ui.components.EventsTab
import com.dan.countdownwallpaper.ui.components.WallpaperPreviewCard

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onApplyLiveWallpaper: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingEvent by remember { mutableStateOf<CountdownEvent?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Top Preview Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                WallpaperPreviewCard(
                    state = state,
                    modifier = Modifier.height(196.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Countdown Edge",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Hình nền động đếm ngược với nhiều lớp viền cạnh màn hình thu ngắn theo từng ngày.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onApplyLiveWallpaper,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Wallpaper,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Đặt hình nền động", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tabs
            val tabs = listOf("Sự kiện", "Viền cạnh", "Nền & Chữ")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            // Tab content
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> EventsTab(
                        state = state,
                        onAddClick = {
                            editingEvent = null
                            showEditorDialog = true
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
