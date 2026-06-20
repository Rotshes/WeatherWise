package com.weatherwise.data.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import com.weatherwise.R
import com.weatherwise.data.remote.api.WeatherApiService
import com.weatherwise.data.remote.model.weather.AirPollutionResponse
import com.weatherwise.data.remote.model.weather.ForecastResponse
import com.weatherwise.data.remote.model.weather.WeatherResponse
import com.weatherwise.domain.model.AirQuality
import com.weatherwise.domain.model.Forecast
import com.weatherwise.domain.model.ForecastSlot
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.Resource
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton

// Loads weather data from the network and turns each API response into our simple models.
// Every function returns LiveData<Resource<...>>: it emits Loading first, then Success or Error.
@Singleton
class WeatherRepository @Inject constructor(
    private val api: WeatherApiService,
    @ApplicationContext private val context: Context
) {

    fun getCurrentWeather(lat: Double, lon: Double): LiveData<Resource<Weather>> =
        liveData(Dispatchers.IO) {
            emit(Resource.loading())
            try {
                emit(Resource.success(
                    api.getCurrentWeatherByCoords(lat, lon, lang = SettingsManager.apiLanguageCode()).toWeather()
                ))
            } catch (e: Exception) {
                emit(Resource.error(e.localizedMessage ?: context.getString(R.string.error_load_weather)))
            }
        }

    fun getWeatherByCity(city: String): LiveData<Resource<Weather>> =
        liveData(Dispatchers.IO) {
            emit(Resource.loading())
            try {
                emit(Resource.success(
                    api.getCurrentWeatherByCity(city, lang = SettingsManager.apiLanguageCode()).toWeather()
                ))
            } catch (e: Exception) {
                emit(Resource.error(e.localizedMessage ?: context.getString(R.string.city_not_found)))
            }
        }

    fun getForecast(city: String): LiveData<Resource<Forecast>> =
        liveData(Dispatchers.IO) {
            emit(Resource.loading())
            try {
                emit(Resource.success(
                    api.getForecastByCity(city, lang = SettingsManager.apiLanguageCode()).toForecast()
                ))
            } catch (e: Exception) {
                emit(Resource.error(e.localizedMessage ?: context.getString(R.string.error_load_forecast)))
            }
        }

    fun getForecastByCoords(lat: Double, lon: Double): LiveData<Resource<Forecast>> =
        liveData(Dispatchers.IO) {
            emit(Resource.loading())
            try {
                emit(Resource.success(
                    api.getForecastByCoords(lat, lon, lang = SettingsManager.apiLanguageCode()).toForecast()
                ))
            } catch (e: Exception) {
                emit(Resource.error(e.localizedMessage ?: context.getString(R.string.error_load_forecast)))
            }
        }

    fun getAirQuality(lat: Double, lon: Double): LiveData<Resource<AirQuality>> =
        liveData(Dispatchers.IO) {
            emit(Resource.loading())
            try {
                emit(Resource.success(api.getAirPollution(lat, lon).toAirQuality()))
            } catch (e: Exception) {
                emit(Resource.error(e.localizedMessage ?: context.getString(R.string.error_load_air_quality)))
            }
        }

    // One-shot fetch (no LiveData) used when adding a city straight from the Favorites screen.
    suspend fun fetchWeatherByCity(city: String): Weather? =
        try {
            api.getCurrentWeatherByCity(city, lang = SettingsManager.apiLanguageCode()).toWeather()
        } catch (e: Exception) {
            null
        }
}

// ---- mapping from the API responses to our models ----

private fun WeatherResponse.toWeather() = Weather(
    cityName = name,
    country = sys.country,
    temperatureCelsius = main.temp,
    feelsLikeCelsius = main.feelsLike,
    tempMinCelsius = main.tempMin,
    tempMaxCelsius = main.tempMax,
    humidity = main.humidity,
    pressureHpa = main.pressure,
    windSpeedMs = wind.speed,
    conditionMain = weather.firstOrNull()?.main.orEmpty(),
    conditionDescription = weather.firstOrNull()?.description.orEmpty(),
    iconCode = weather.firstOrNull()?.icon.orEmpty(),
    sunrise = sys.sunrise,
    sunset = sys.sunset,
    latitude = coord.lat,
    longitude = coord.lon,
    timezoneSeconds = timezone
)

private fun ForecastResponse.toForecast() = Forecast(
    cityName = city.name,
    country = city.country,
    slots = list.map { item ->
        ForecastSlot(
            timestamp = item.dt,
            dateText = item.dtTxt,
            temperatureCelsius = item.main.temp,
            tempMinCelsius = item.main.tempMin,
            tempMaxCelsius = item.main.tempMax,
            conditionDescription = item.weather.firstOrNull()?.description.orEmpty(),
            iconCode = item.weather.firstOrNull()?.icon.orEmpty(),
            windSpeedMs = item.wind.speed,
            humidity = item.main.humidity
        )
    }
)

private fun AirPollutionResponse.toAirQuality(): AirQuality {
    val data = list.first()
    return AirQuality(
        aqi = data.main.aqi,
        co = data.components.co,
        no2 = data.components.no2,
        o3 = data.components.o3,
        pm25 = data.components.pm25,
        pm10 = data.components.pm10
    )
}
