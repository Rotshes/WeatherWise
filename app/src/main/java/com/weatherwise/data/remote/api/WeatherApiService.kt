package com.weatherwise.data.remote.api

import com.weatherwise.BuildConfig
import com.weatherwise.data.remote.model.weather.AirPollutionResponse
import com.weatherwise.data.remote.model.weather.ForecastResponse
import com.weatherwise.data.remote.model.weather.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

// Retrofit service for the OpenWeatherMap API (https://api.openweathermap.org/).
// The API key is sent as the "appid" query parameter on every request.
// There are three different endpoints here: /weather, /forecast and /air_pollution.
interface WeatherApiService {

    // Endpoint 1: current weather by GPS coordinates (used on the Today screen).
    @GET("data/2.5/weather")
    suspend fun getCurrentWeatherByCoords(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): WeatherResponse

    // Same endpoint, by city name (used on the Search screen).
    @GET("data/2.5/weather")
    suspend fun getCurrentWeatherByCity(
        @Query("q") cityName: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): WeatherResponse

    // Endpoint 2: 5-day / 3-hour forecast by city name (used on the Forecast screen).
    @GET("data/2.5/forecast")
    suspend fun getForecastByCity(
        @Query("q") cityName: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): ForecastResponse

    // Same forecast endpoint, by coordinates (used for the hourly strip on the Today screen).
    @GET("data/2.5/forecast")
    suspend fun getForecastByCoords(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): ForecastResponse

    // Endpoint 3: air quality (AQI + pollutant amounts) by coordinates (used on the Air Quality screen).
    @GET("data/2.5/air_pollution")
    suspend fun getAirPollution(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String = BuildConfig.WEATHER_API_KEY
    ): AirPollutionResponse
}
