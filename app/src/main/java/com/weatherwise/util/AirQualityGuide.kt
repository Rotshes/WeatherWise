package com.weatherwise.util

import com.weatherwise.R

// Turns raw pollutant concentrations into something the UI can show: a 1-5 severity band
// (matching the AQI colors), a 0-1 bar fill, and a health-advice string. The breakpoints are
// the ones OpenWeatherMap uses to compute the air quality index (µg/m³).
object AirQualityGuide {

    // A value below bounds[i] falls in band (i + 1); above every bound it is band 5 (Very Poor).
    val PM25 = listOf(10.0, 25.0, 50.0, 75.0)
    val PM10 = listOf(20.0, 50.0, 100.0, 200.0)
    val O3 = listOf(60.0, 100.0, 140.0, 180.0)
    val NO2 = listOf(40.0, 70.0, 150.0, 200.0)
    val CO = listOf(4400.0, 9400.0, 12400.0, 15400.0)

    fun band(bounds: List<Double>, value: Double): Int {
        bounds.forEachIndexed { i, bound -> if (value < bound) return i + 1 }
        return 5
    }

    // How full the bar should be (0-1), relative to the start of the "Very Poor" band.
    fun fraction(bounds: List<Double>, value: Double): Float =
        (value / bounds.last()).coerceIn(0.0, 1.0).toFloat()

    fun colorRes(band: Int): Int = when (band) {
        1 -> R.color.aqi_1
        2 -> R.color.aqi_2
        3 -> R.color.aqi_3
        4 -> R.color.aqi_4
        else -> R.color.aqi_5
    }

    fun adviceRes(aqi: Int): Int = when (aqi) {
        1 -> R.string.aqi_advice_1
        2 -> R.string.aqi_advice_2
        3 -> R.string.aqi_advice_3
        4 -> R.string.aqi_advice_4
        else -> R.string.aqi_advice_5
    }

    fun levelRes(aqi: Int): Int = when (aqi) {
        1 -> R.string.aqi_level_1
        2 -> R.string.aqi_level_2
        3 -> R.string.aqi_level_3
        4 -> R.string.aqi_level_4
        5 -> R.string.aqi_level_5
        else -> R.string.aqi_level_3
    }
}
