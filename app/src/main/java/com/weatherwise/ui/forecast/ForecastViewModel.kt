package com.weatherwise.ui.forecast

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.weatherwise.data.repository.WeatherRepository
import com.weatherwise.domain.model.Forecast
import com.weatherwise.util.Resource
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

// ViewModel for the Forecast screen: the user types a city, we load its 5-day / hourly forecast.
@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val city = MutableLiveData<Pair<String, String>?>(null)

    val forecast: LiveData<Resource<Forecast>> = city.switchMap { request ->
        if (request == null) {
            MutableLiveData()
        } else {
            weatherRepository.getForecast(request.first)
        }
    }

    fun search(cityName: String) {
        if (cityName.isNotBlank()) {
            city.value = cityName.trim() to SettingsManager.apiLanguageCode()
        }
    }

    fun lastSearchedCity(): String? = city.value?.first
}
