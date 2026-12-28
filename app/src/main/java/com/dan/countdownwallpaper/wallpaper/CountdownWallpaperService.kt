package com.dan.countdownwallpaper.wallpaper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.dan.countdownwallpaper.CountdownApp
import com.dan.countdownwallpaper.MainActivity
import com.dan.countdownwallpaper.model.DrainMode
import com.dan.countdownwallpaper.model.WallpaperState
import com.dan.countdownwallpaper.renderer.CountdownCanvasRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CountdownWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = CountdownEngine()

    inner class CountdownEngine : Engine() {

        private val renderer = CountdownCanvasRenderer()
        private val mainHandler = Handler(Looper.getMainLooper())
        private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        private var stateJob: Job? = null
        private var currentState: WallpaperState = WallpaperState()
        private var isSurfaceVisible = false
        private var surfaceWidth = 0
        private var surfaceHeight = 0
        private var receiverRegistered = false

        private val gestureDetector = GestureDetector(
            this@CountdownWallpaperService,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    val eventId = renderer.findEventAt(e.x, e.y) ?: return false
                    openAppForEvent(eventId)
                    return true
                }
            }
        )

        private fun openAppForEvent(eventId: String) {
            val launchIntent = Intent(this@CountdownWallpaperService, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                putExtra(MainActivity.EXTRA_EVENT_ID, eventId)
            }
            runCatching { startActivity(launchIntent) }
        }

        private val continuousTickRunnable = object : Runnable {
            override fun run() {
                if (isSurfaceVisible && currentState.config.drainMode == DrainMode.CONTINUOUS) {
                    drawFrame()
                    mainHandler.postDelayed(this, CONTINUOUS_REFRESH_INTERVAL_MS)
                }
            }
        }

        private val dateChangeReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                drawFrame()
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            val app = applicationContext as CountdownApp
            currentState = app.repository.stateFlow.value

            stateJob = engineScope.launch {
                app.repository.stateFlow.collectLatest { state ->
                    currentState = state
                    drawFrame()
                    rescheduleContinuousTick()
                }
            }

            registerDateReceiver()
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder?,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceWidth = width
            surfaceHeight = height
            drawFrame()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            isSurfaceVisible = visible
            if (visible) {
                drawFrame()
            }
            rescheduleContinuousTick()
        }

        override fun onTouchEvent(event: MotionEvent?) {
            if (event != null) {
                gestureDetector.onTouchEvent(event)
            }
            super.onTouchEvent(event)
        }

        override fun onDestroy() {
            super.onDestroy()
            mainHandler.removeCallbacks(continuousTickRunnable)
            unregisterDateReceiver()
            stateJob?.cancel()
            engineScope.cancel()
            renderer.releaseBitmap()
        }

        private fun rescheduleContinuousTick() {
            mainHandler.removeCallbacks(continuousTickRunnable)
            if (isSurfaceVisible && currentState.config.drainMode == DrainMode.CONTINUOUS) {
                mainHandler.postDelayed(continuousTickRunnable, CONTINUOUS_REFRESH_INTERVAL_MS)
            }
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            if (surfaceWidth <= 0 || surfaceHeight <= 0) return

            var canvas: android.graphics.Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val density = resources.displayMetrics.density
                    renderer.render(
                        canvas = canvas,
                        width = surfaceWidth.toFloat(),
                        height = surfaceHeight.toFloat(),
                        density = density,
                        state = currentState
                    )
                }
            } catch (_: IllegalArgumentException) {
                // Surface might have been destroyed mid-draw
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: IllegalArgumentException) {
                        // Ignore if surface is no longer valid
                    }
                }
            }
        }

        private fun registerDateReceiver() {
            if (receiverRegistered) return
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_DATE_CHANGED)
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(dateChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                registerReceiver(dateChangeReceiver, filter)
            }
            receiverRegistered = true
        }

        private fun unregisterDateReceiver() {
            if (!receiverRegistered) return
            runCatching { unregisterReceiver(dateChangeReceiver) }
            receiverRegistered = false
        }
    }

    companion object {
        private const val CONTINUOUS_REFRESH_INTERVAL_MS = 5 * 60 * 1000L // 5 minutes
    }
}
