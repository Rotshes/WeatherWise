package com.weatherwise.data.remote.model.weather

import com.google.gson.annotations.SerializedName

data class ForecastResponse(
    val city: ForecastCity,
    val list: List<ForecastItem>
)

data class ForecastCity(
    val name: String,
    val country: String
)

data class ForecastItem(
    val dt: Long,
    val main: Main,
    val weather: List<WeatherCondition>,
    val wind: Wind,
    @SerializedName("dt_txt") val dtTxt: String
)
