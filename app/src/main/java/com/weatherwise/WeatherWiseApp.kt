package com.weatherwise

import android.app.Application
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WeatherWiseApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // Re-apply the theme and language the user picked in Settings so they survive restarts.
        SettingsManager.applySavedSettings(this)
    }
}
