package com.weatherwise.domain.model

// Air quality for a location.
// aqi is 1 (Good) to 5 (Very Poor), exactly as OpenWeatherMap defines it.
data class AirQuality(
    val aqi: Int,
    val co: Double,
    val no2: Double,
    val o3: Double,
    val pm25: Double,
    val pm10: Double
) {
    val levelText: String
        get() = when (aqi) {
            1 -> "Good"
            2 -> "Fair"
            3 -> "Moderate"
            4 -> "Poor"
            5 -> "Very Poor"
            else -> "Unknown"
        }
}
