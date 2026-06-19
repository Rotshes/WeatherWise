package com.weatherwise.domain.model

/**
 * Domain model for current weather conditions.
 * Returned by [WeatherRepository.getCurrentWeather].
 */
data class Weather(
    val cityName: String,
    val country: String,
    val temperatureCelsius: Double,
    val feelsLikeCelsius: Double,
    val tempMinCelsius: Double,
    val tempMaxCelsius: Double,
    val humidity: Int,
    val pressureHpa: Int,
    val windSpeedMs: Double,
    val conditionMain: String,
    val conditionDescription: String,
    val iconCode: String,
    val sunrise: Long,
    val sunset: Long,
    val latitude: Double,
    val longitude: Double,
    // Seconds offset from UTC for this location, so we can show its local time.
    val timezoneSeconds: Int = 0
) {
    val iconUrl: String
        get() = "https://openweathermap.org/img/wn/${iconCode}@2x.png"

    val formattedTemperature: String
        get() = "${temperatureCelsius.toInt()}°C"

    val formattedFeelsLike: String
        get() = "Feels like ${feelsLikeCelsius.toInt()}°C"
}

/**
 * Domain model for one 3-hour slot in a 5-day forecast.
 */
data class ForecastSlot(
    val timestamp: Long,
    val dateText: String,
    val temperatureCelsius: Double,
    val tempMinCelsius: Double,
    val tempMaxCelsius: Double,
    val conditionDescription: String,
    val iconCode: String,
    val windSpeedMs: Double,
    val humidity: Int
) {
    val iconUrl: String
        get() = "https://openweathermap.org/img/wn/${iconCode}@2x.png"

    val formattedTemperature: String
        get() = "${temperatureCelsius.toInt()}°C"
}

data class Forecast(
    val cityName: String,
    val country: String,
    val slots: List<ForecastSlot>
) {
    val dailySlots: List<ForecastSlot>
        get() = slots.distinctBy { it.dateText.take(10) }
}
