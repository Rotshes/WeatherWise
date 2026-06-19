package com.weatherwise.util

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.weatherwise.R

// Small helper that turns a weather condition into a matching background and clothing tip.
// Keeping this logic in one place makes the screens shorter and easier to read.
object WeatherStyle {

    // Picks a gradient background that matches the weather and the time of day.
    // For a clear sky the time of day is derived from the location's own sunrise/sunset
    // (all epoch seconds in UTC), so we can show a golden gradient around dawn and dusk,
    // a blue sky during the day, and a dark sky at night.
    @DrawableRes
    fun background(
        conditionMain: String,
        nowSeconds: Long,
        sunriseSeconds: Long,
        sunsetSeconds: Long
    ): Int = when (conditionMain.lowercase()) {
        "clear" -> clearSkyBackground(nowSeconds, sunriseSeconds, sunsetSeconds)
        "clouds" -> R.drawable.bg_clouds
        "rain", "drizzle", "thunderstorm" -> R.drawable.bg_rain
        "snow" -> R.drawable.bg_snow
        else -> R.drawable.bg_clouds
    }

    @DrawableRes
    private fun clearSkyBackground(now: Long, sunrise: Long, sunset: Long): Int {
        // A 45-minute window on either side of sunrise/sunset counts as "golden hour".
        val window = 45 * 60
        return when {
            now < sunrise - window || now > sunset + window -> R.drawable.bg_clear_night
            now <= sunrise + window -> R.drawable.bg_clear_sunset
            now >= sunset - window -> R.drawable.bg_clear_sunset
            else -> R.drawable.bg_clear_day
        }
    }

    // Suggests what to wear based on temperature and condition. Returns a string resource id
    // so the text stays in strings.xml (full localization).
    @StringRes
    fun clothingTip(temperatureCelsius: Double, conditionMain: String): Int {
        val rainy = conditionMain.lowercase() in listOf("rain", "drizzle", "thunderstorm")
        return when {
            rainy -> R.string.tip_umbrella
            temperatureCelsius <= 8 -> R.string.tip_coat
            temperatureCelsius <= 16 -> R.string.tip_jacket
            temperatureCelsius <= 26 -> R.string.tip_normal
            else -> R.string.tip_hot
        }
    }

    // Returns a warning for dangerous weather, or null when the weather is safe.
    // We derive it from data we already have, so no extra API call is needed.
    // The most serious condition is checked first. The Today screen shows this as a
    // red banner so the user notices a real risk right away.
    @StringRes
    fun weatherAlert(temperatureCelsius: Double, windSpeedMs: Double, conditionMain: String): Int? {
        return when {
            conditionMain.equals("thunderstorm", ignoreCase = true) -> R.string.alert_thunderstorm
            temperatureCelsius >= 38.0 -> R.string.alert_heat
            temperatureCelsius <= 0.0 -> R.string.alert_freeze
            windSpeedMs >= 14.0 -> R.string.alert_wind
            else -> null
        }
    }
}
