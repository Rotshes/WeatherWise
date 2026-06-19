package com.weatherwise.util

object Constants {
    const val WEATHER_BASE_URL = "https://api.openweathermap.org/"
    const val WEATHER_ICON_URL = "https://openweathermap.org/img/wn/"
    const val DATABASE_NAME = "weatherwise_db"

    // Default map zoom used on the Map screen.
    const val MAP_ZOOM = 10f

    // Fallback location (Tel Aviv) used when the device/emulator can't return a GPS fix,
    // so the location-based screens always show something instead of staying blank.
    const val DEFAULT_LAT = 32.0853
    const val DEFAULT_LON = 34.7818
}
