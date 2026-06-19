package com.weatherwise.ui.favorites

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.weatherwise.data.local.entity.FavoriteEntity
import com.weatherwise.data.local.entity.toFavoriteEntity
import com.weatherwise.data.repository.FavoriteRepository
import com.weatherwise.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

// ViewModel for the Favorites screen.
// The list comes from the Room database as LiveData, so the screen refreshes by itself
// whenever the user adds, edits or deletes a saved city.
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: FavoriteRepository,
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    val favorites: LiveData<List<FavoriteEntity>> = repository.getFavorites()

    // null = nothing to report, true = city added, false = city not found.
    private val _addStatus = MutableLiveData<Boolean?>()
    val addStatus: LiveData<Boolean?> = _addStatus

    // Looks up a city's weather and, if found, saves it as a favorite with an optional label.
    fun addCityByName(name: String, label: String) {
        viewModelScope.launch {
            val weather = weatherRepository.fetchWeatherByCity(name)
            when {
                weather == null -> _addStatus.value = false
                repository.addFavorite(weather.toFavoriteEntity(label)) -> _addStatus.value = true
                else -> Unit // already saved — no feedback
            }
        }
    }

    fun clearAddStatus() {
        _addStatus.value = null
    }

    fun addFavorite(favorite: FavoriteEntity) {
        viewModelScope.launch { repository.addFavorite(favorite) }
    }

    fun updateFavorite(favorite: FavoriteEntity) {
        viewModelScope.launch { repository.updateFavorite(favorite) }
    }

    fun deleteFavorite(favorite: FavoriteEntity) {
        viewModelScope.launch { repository.deleteFavorite(favorite) }
    }

    // Re-fetches each saved city so descriptions match the current app language.
    fun refreshWeatherSnapshots(favorites: List<FavoriteEntity>) {
        if (favorites.isEmpty()) return
        viewModelScope.launch {
            favorites.forEach { favorite ->
                val query = if (favorite.country.isNotBlank()) {
                    "${favorite.cityName},${favorite.country}"
                } else {
                    favorite.cityName
                }
                val weather = weatherRepository.fetchWeatherByCity(query) ?: return@forEach
                repository.updateFavorite(
                    favorite.copy(
                        temperatureCelsius = weather.temperatureCelsius,
                        conditionDescription = weather.conditionDescription,
                        iconCode = weather.iconCode
                    )
                )
            }
        }
    }
}
