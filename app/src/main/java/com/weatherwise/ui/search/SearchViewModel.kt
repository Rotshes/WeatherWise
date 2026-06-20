package com.weatherwise.ui.search

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.weatherwise.data.local.entity.toFavoriteEntity
import com.weatherwise.data.repository.FavoriteRepository
import com.weatherwise.data.repository.WeatherRepository
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.AddFavoriteResult
import com.weatherwise.util.FavoriteSaveEvent
import com.weatherwise.util.Resource
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel for the Search screen: the user types a city, we load its current weather.
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val city = MutableLiveData<Pair<String, String>?>(null)

    private val _favoriteSaveEvent = MutableLiveData<FavoriteSaveEvent?>()
    val favoriteSaveEvent: LiveData<FavoriteSaveEvent?> = _favoriteSaveEvent

    val weather: LiveData<Resource<Weather>> = city.switchMap { request ->
        if (request == null) {
            MutableLiveData()
        } else {
            weatherRepository.getWeatherByCity(request.first)
        }
    }

    fun search(cityName: String) {
        if (cityName.isNotBlank()) {
            city.value = cityName.trim() to SettingsManager.apiLanguageCode()
        }
    }

    fun lastSearchedCity(): String? = city.value?.first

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
