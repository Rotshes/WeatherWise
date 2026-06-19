package com.weatherwise.util

import android.content.Context

// Formats stored Celsius values for display using the user's °C / °F preference.
object TemperatureFormatter {

    fun format(celsius: Double): String = "${toDisplayValue(celsius)}°${unitSymbol()}"

    fun toDisplayValue(celsius: Double): Int =
        if (SettingsManager.useFahrenheit()) {
            ((celsius * 9.0 / 5.0) + 32.0).toInt()
        } else {
            celsius.toInt()
        }

    fun unitSymbol(): String = if (SettingsManager.useFahrenheit()) "F" else "C"

    fun isFahrenheit(context: Context): Boolean = SettingsManager.isFahrenheit(context)
}
