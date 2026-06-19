package com.weatherwise.ui.map

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.weatherwise.data.local.entity.toFavoriteEntity
import com.weatherwise.data.repository.FavoriteRepository
import com.weatherwise.data.repository.WeatherRepository
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel for the Map screen: the user taps a point on the map, we load the weather there.
@HiltViewModel
class MapViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val point = MutableLiveData<Pair<Double, Double>>()

    private val _favoriteAdded = MutableLiveData<String?>()
    val favoriteAdded: LiveData<String?> = _favoriteAdded

    val weather: LiveData<Resource<Weather>> = point.switchMap { (lat, lon) ->
        weatherRepository.getCurrentWeather(lat, lon)
    }

    fun loadWeatherAt(lat: Double, lon: Double) {
        point.value = lat to lon
    }

    fun saveToFavorites(weather: Weather) {
        viewModelScope.launch {
            _favoriteAdded.value = if (favoriteRepository.addFavorite(weather.toFavoriteEntity())) {
                weather.cityName
            } else {
                null
            }
        }
    }

    fun clearFavoriteAdded() {
        _favoriteAdded.value = null
    }
}
