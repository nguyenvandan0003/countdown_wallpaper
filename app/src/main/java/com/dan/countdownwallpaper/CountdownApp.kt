package com.dan.countdownwallpaper

import android.app.Application
import com.dan.countdownwallpaper.data.WallpaperRepository

class CountdownApp : Application() {
    lateinit var repository: WallpaperRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = WallpaperRepository(this)
    }
}
