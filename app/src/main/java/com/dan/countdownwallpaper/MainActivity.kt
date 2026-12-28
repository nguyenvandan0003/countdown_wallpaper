package com.dan.countdownwallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dan.countdownwallpaper.ui.MainScreen
import com.dan.countdownwallpaper.ui.MainViewModel
import com.dan.countdownwallpaper.ui.theme.CountdownWallpaperTheme
import com.dan.countdownwallpaper.wallpaper.CountdownWallpaperService

class MainActivity : ComponentActivity() {

    private val pendingEventIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingEventIdState.value = intent?.getStringExtra(EXTRA_EVENT_ID)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            CountdownWallpaperTheme {
                val vm: MainViewModel = viewModel()
                MainScreen(
                    viewModel = vm,
                    pendingEditEventId = pendingEventIdState.value,
                    onConsumePendingEditEvent = { pendingEventIdState.value = null },
                    onApplyLiveWallpaper = ::launchLiveWallpaperPicker
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(EXTRA_EVENT_ID)?.let { eventId ->
            pendingEventIdState.value = eventId
        }
    }

    private fun launchLiveWallpaperPicker() {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, CountdownWallpaperService::class.java)
            )
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            try {
                startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
            } catch (_: Exception) {
                Toast.makeText(
                    this,
                    "Thiết bị không hỗ trợ trình chọn Live Wallpaper",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    companion object {
        const val EXTRA_EVENT_ID = "extra_edit_event_id"
    }
}
