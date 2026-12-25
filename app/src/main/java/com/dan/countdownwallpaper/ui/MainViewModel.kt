package com.dan.countdownwallpaper.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dan.countdownwallpaper.CountdownApp
import com.dan.countdownwallpaper.data.ImageStorageHelper
import com.dan.countdownwallpaper.model.BackgroundType
import com.dan.countdownwallpaper.model.CountdownEvent
import com.dan.countdownwallpaper.model.WallpaperConfig
import com.dan.countdownwallpaper.model.WallpaperState
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as CountdownApp).repository

    val state: StateFlow<WallpaperState> = repository.stateFlow

    fun upsertEvent(event: CountdownEvent) {
        viewModelScope.launch {
            repository.upsertEvent(event)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            repository.deleteEvent(eventId)
        }
    }

    fun toggleEvent(eventId: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleEventEnabled(eventId, enabled)
        }
    }

    fun moveEvent(eventId: String, direction: Int) {
        viewModelScope.launch {
            repository.moveEvent(eventId, direction)
        }
    }

    fun updateConfig(transform: (WallpaperConfig) -> WallpaperConfig) {
        viewModelScope.launch {
            repository.updateConfig(transform)
        }
    }

    fun pickBackgroundImage(uri: Uri) {
        viewModelScope.launch {
            val savedPath = ImageStorageHelper.copyBackgroundImage(getApplication(), uri)
            if (savedPath != null) {
                repository.updateConfig {
                    it.copy(
                        backgroundType = BackgroundType.IMAGE,
                        backgroundImagePath = savedPath
                    )
                }
            }
        }
    }
}
