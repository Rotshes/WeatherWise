package com.weatherwise.ui.today

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.weatherwise.data.local.entity.toFavoriteEntity
import com.weatherwise.data.repository.FavoriteRepository
import com.weatherwise.data.repository.WeatherRepository
import com.weatherwise.domain.model.Forecast
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.AddFavoriteResult
import com.weatherwise.util.FavoriteSaveEvent
import com.weatherwise.util.Resource
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel for the Today screen.
// It is fed the user's GPS location, then derives the current weather and the hourly forecast
// from it using switchMap (the result LiveData "switches" whenever the location changes).
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val location = MutableLiveData<Triple<Double, Double, String>>()

    private val _favoriteSaveEvent = MutableLiveData<FavoriteSaveEvent?>()
    val favoriteSaveEvent: LiveData<FavoriteSaveEvent?> = _favoriteSaveEvent

    val weather: LiveData<Resource<Weather>> = location.switchMap { (lat, lon, _) ->
        weatherRepository.getCurrentWeather(lat, lon)
    }

    val forecast: LiveData<Resource<Forecast>> = location.switchMap { (lat, lon, _) ->
        weatherRepository.getForecastByCoords(lat, lon)
    }

    fun loadWeather(lat: Double, lon: Double) {
        location.value = Triple(lat, lon, SettingsManager.apiLanguageCode())
    }

    fun saveToFavorites(weather: Weather) {
        viewModelScope.launch {
            _favoriteSaveEvent.value = when (
                favoriteRepository.addFavorite(weather.toFavoriteEntity())
            ) {
                AddFavoriteResult.ADDED -> FavoriteSaveEvent.Added(weather.cityName)
                AddFavoriteResult.ALREADY_EXISTS -> FavoriteSaveEvent.AlreadyExists(weather.cityName)
            }
        }
    }

    fun clearFavoriteSaveEvent() {
        _favoriteSaveEvent.value = null
    }
}
