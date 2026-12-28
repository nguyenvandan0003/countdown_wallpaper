package com.dan.countdownwallpaper.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.ui.components.AppearanceTab
import com.dan.countdownwallpaper.ui.components.BordersTab
import com.dan.countdownwallpaper.ui.components.EventDetailScreen
import com.dan.countdownwallpaper.ui.components.EventEditorScreen
import com.dan.countdownwallpaper.ui.components.EventsTab
import com.dan.countdownwallpaper.ui.components.MinimalDivider
import com.dan.countdownwallpaper.ui.components.MinimalPillButton
import com.dan.countdownwallpaper.ui.components.WallpaperPreviewCard
import com.dan.countdownwallpaper.ui.theme.AppColors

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
    var showEditorScreen by remember { mutableStateOf(false) }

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

    val sortedEvents = remember(state.events) { state.events.sortedBy { it.sortOrder } }
    val viewingEvent = remember(viewingEventId, sortedEvents) {
        sortedEvents.firstOrNull { it.id == viewingEventId }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.pickBackgroundImage(uri)
        }
    }

    if (showEditorScreen) {
        EventEditorScreen(
            initialEvent = editingEvent,
            onBack = { showEditorScreen = false },
            onSave = { event ->
                viewModel.upsertEvent(event)
                showEditorScreen = false
            }
        )
        return
    }

    if (viewingEvent != null) {
        val currentIdx = sortedEvents.indexOfFirst { it.id == viewingEvent.id }
        EventDetailScreen(
            event = viewingEvent,
            canMoveUp = currentIdx > 0,
            canMoveDown = currentIdx in 0 until sortedEvents.lastIndex,
            onBack = { viewingEventId = null },
            onEditClick = {
                editingEvent = viewingEvent
                showEditorScreen = true
            },
            onMoveUp = { viewModel.moveEvent(viewingEvent.id, -1) },
            onMoveDown = { viewModel.moveEvent(viewingEvent.id, 1) },
            onDelete = {
                viewModel.deleteEvent(viewingEvent.id)
                viewingEventId = null
            }
        )
        return
    }

    val tabTitles = listOf("Sự kiện", "Viền cạnh", "Giao diện")

    Scaffold(
        containerColor = AppColors.GroupedBackground,
        bottomBar = {
            MinimalBottomBar(
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Apple iOS Large Title Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = tabTitles[selectedTab],
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp,
                        fontSize = 30.sp
                    ),
                    color = AppColors.InkPrimary
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (selectedTab == 0) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AppColors.SystemBlue)
                                .clickable {
                                    editingEvent = null
                                    showEditorScreen = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Thêm sự kiện",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    MinimalPillButton(
                        text = "Áp dụng",
                        icon = Icons.Rounded.Wallpaper,
                        containerColor = AppColors.InkPrimary,
                        contentColor = Color.White,
                        onClick = onApplyLiveWallpaper
                    )
                }
            }

            // Live Preview Strip on Borders & Appearance tabs so tweaks are visible immediately
            if (selectedTab != 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    WallpaperPreviewCard(
                        state = state,
                        modifier = Modifier.height(176.dp)
                    )
                }
            }

            // Main Content
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> EventsTab(
                        state = state,
                        onApplyLiveWallpaper = onApplyLiveWallpaper,
                        onAddClick = {
                            editingEvent = null
                            showEditorScreen = true
                        },
                        onViewEvent = { ev -> viewingEventId = ev.id },
                        onToggleEvent = { id, enabled -> viewModel.toggleEvent(id, enabled) }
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

@Composable
private fun MinimalBottomBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    val items = listOf(
        Triple(0, "Sự kiện", Icons.Rounded.CalendarMonth),
        Triple(1, "Viền cạnh", Icons.Rounded.AutoAwesome),
        Triple(2, "Giao diện", Icons.Rounded.Palette)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.96f))
            .navigationBarsPadding()
    ) {
        MinimalDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (index, label, icon) ->
                val selected = selectedIndex == index
                BottomNavItem(
                    label = label,
                    icon = icon,
                    selected = selected,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) AppColors.SystemBlue else AppColors.InkTertiary,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) AppColors.SystemBlue else AppColors.InkTertiary
        )
    }
}
