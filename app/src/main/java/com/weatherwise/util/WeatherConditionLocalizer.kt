package com.weatherwise.util

import android.content.Context
import androidx.annotation.StringRes
import com.weatherwise.R

// Maps OpenWeatherMap condition codes to localized strings so weather descriptions
// always follow the app language, even when cached API text is still in English.
object WeatherConditionLocalizer {

    fun description(context: Context, conditionMain: String, iconCode: String = ""): String {
        val main = conditionMain.ifBlank { mainFromIcon(iconCode) }
        return context.getString(descriptionRes(main))
    }

    @StringRes
    fun descriptionRes(conditionMain: String): Int = when (conditionMain.lowercase()) {
        "clear" -> R.string.condition_clear
        "clouds" -> R.string.condition_clouds
        "rain" -> R.string.condition_rain
        "drizzle" -> R.string.condition_drizzle
        "thunderstorm" -> R.string.condition_thunderstorm
        "snow" -> R.string.condition_snow
        "mist", "smoke", "haze", "dust", "fog", "sand", "ash" -> R.string.condition_mist
        "squall", "tornado" -> R.string.condition_thunderstorm
        else -> R.string.condition_clouds
    }

    // Used for favorites/forecast rows that only store the icon code, not conditionMain.
    private fun mainFromIcon(iconCode: String): String = when (iconCode.take(2)) {
        "01" -> "Clear"
        "02", "03", "04" -> "Clouds"
        "09", "10" -> "Rain"
        "11" -> "Thunderstorm"
        "13" -> "Snow"
        "50" -> "Mist"
        else -> "Clouds"
    }
}
