package com.weatherwise.data.remote.model.weather

import com.google.gson.annotations.SerializedName

// JSON returned by the OpenWeatherMap air_pollution endpoint.
data class AirPollutionResponse(
    val list: List<AirData>
)

data class AirData(
    val main: AirMain,
    val components: AirComponents
)

data class AirMain(
    // Air Quality Index: 1 = Good, 2 = Fair, 3 = Moderate, 4 = Poor, 5 = Very Poor.
    val aqi: Int
)

data class AirComponents(
    val co: Double,
    val no2: Double,
    val o3: Double,
    @SerializedName("pm2_5") val pm25: Double,
    val pm10: Double
)
