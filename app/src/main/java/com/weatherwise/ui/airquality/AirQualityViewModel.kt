package com.weatherwise.ui.airquality

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.weatherwise.data.repository.WeatherRepository
import com.weatherwise.domain.model.AirQuality
import com.weatherwise.util.Resource
import com.weatherwise.util.SettingsManager
import com.weatherwise.util.Status
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// ViewModel for the Air Quality screen.
// The air_pollution endpoint works by coordinates, so we feed it the user's GPS location.
@HiltViewModel
class AirQualityViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val location = MutableLiveData<Triple<Double, Double, String>>()

    val airQuality: LiveData<Resource<AirQuality>> = location.switchMap { (lat, lon, _) ->
        weatherRepository.getAirQuality(lat, lon)
    }

    // Name of the place the AQI is being shown for (same coordinates), used in the header.
    val locationName: LiveData<String> = location.switchMap { (lat, lon, _) ->
        weatherRepository.getCurrentWeather(lat, lon).map { resource ->
            (resource.status as? Status.Success)?.data?.let { weather ->
                if (weather.country.isNotBlank()) "${weather.cityName}, ${weather.country}"
                else weather.cityName
            } ?: ""
        }
    }

    fun load(lat: Double, lon: Double) {
        location.value = Triple(lat, lon, SettingsManager.apiLanguageCode())
    }
}
