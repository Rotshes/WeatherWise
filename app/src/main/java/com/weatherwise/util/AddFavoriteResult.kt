package com.weatherwise.util

enum class AddFavoriteResult {
    ADDED,
    ALREADY_EXISTS
}

sealed class FavoriteSaveEvent {
    data class Added(val cityName: String) : FavoriteSaveEvent()
    data class AlreadyExists(val cityName: String) : FavoriteSaveEvent()
}

sealed class AddCityResult {
    data object Added : AddCityResult()
    data object NotFound : AddCityResult()
    data class AlreadyExists(val cityName: String) : AddCityResult()
}
