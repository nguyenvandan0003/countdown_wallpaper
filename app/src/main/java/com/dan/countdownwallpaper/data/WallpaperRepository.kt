package com.dan.countdownwallpaper.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.CountdownPresets
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.model.WallpaperState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.wallpaperDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "countdown_wallpaper_prefs"
)

class WallpaperRepository(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("wallpaper_state_json")

    private fun initialDefaultState(): WallpaperState {
        return WallpaperState(
            events = CountdownPresets.defaultEvents(),
            config = WallpaperConfig(configVersion = 2)
        )
    }

    val stateFlow: StateFlow<WallpaperState> = context.wallpaperDataStore.data
        .map { prefs ->
            val raw = prefs[stateKey]
            if (raw.isNullOrBlank()) {
                initialDefaultState()
            } else {
                val decoded = runCatching { json.decodeFromString<WallpaperState>(raw) }
                    .getOrElse { initialDefaultState() }
                if (decoded.config.configVersion < 2) {
                    decoded.copy(
                        config = decoded.config.copy(
                            configVersion = 2,
                            borderGapDp = 0f,
                            borderWidthDp = 3.5f
                        )
                    )
                } else {
                    decoded
                }
            }
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = initialDefaultState()
        )

    private suspend fun updateState(transform: (WallpaperState) -> WallpaperState) {
        context.wallpaperDataStore.edit { prefs ->
            val decoded = prefs[stateKey]?.let {
                runCatching { json.decodeFromString<WallpaperState>(it) }.getOrNull()
            } ?: initialDefaultState()
            val current = if (decoded.config.configVersion < 2) {
                decoded.copy(
                    config = decoded.config.copy(
                        configVersion = 2,
                        borderGapDp = 0f,
                        borderWidthDp = 3.5f
                    )
                )
            } else {
                decoded
            }
            val updated = transform(current)
            prefs[stateKey] = json.encodeToString(updated)
        }
    }

    suspend fun upsertEvent(event: CountdownEvent) {
        updateState { state ->
            val exists = state.events.any { it.id == event.id }
            val updatedList = if (exists) {
                state.events.map { if (it.id == event.id) event else it }
            } else {
                val nextOrder = (state.events.maxOfOrNull { it.sortOrder } ?: -1) + 1
                state.events + event.copy(sortOrder = nextOrder)
            }
            state.copy(events = updatedList.sortedBy { it.sortOrder })
        }
    }

    suspend fun deleteEvent(eventId: String) {
        updateState { state ->
            val remaining = state.events
                .filterNot { it.id == eventId }
                .mapIndexed { idx, ev -> ev.copy(sortOrder = idx) }
            state.copy(events = remaining)
        }
    }

    suspend fun toggleEventEnabled(eventId: String, enabled: Boolean) {
        updateState { state ->
            state.copy(
                events = state.events.map {
                    if (it.id == eventId) it.copy(isEnabled = enabled) else it
                }
            )
        }
    }

    suspend fun moveEvent(eventId: String, direction: Int) {
        updateState { state ->
            val sorted = state.events.sortedBy { it.sortOrder }.toMutableList()
            val idx = sorted.indexOfFirst { it.id == eventId }
            val targetIdx = idx + direction
            if (idx == -1 || targetIdx !in sorted.indices) return@updateState state
            val item = sorted.removeAt(idx)
            sorted.add(targetIdx, item)
            val reindexed = sorted.mapIndexed { i, ev -> ev.copy(sortOrder = i) }
            state.copy(events = reindexed)
        }
    }

    suspend fun updateConfig(transform: (WallpaperConfig) -> WallpaperConfig) {
        updateState { state ->
            state.copy(config = transform(state.config))
        }
    }
}
