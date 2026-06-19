package com.weatherwise.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.weatherwise.domain.model.Weather

// A city the user saved, stored in the Room database.
// We keep a small snapshot of its weather so the list shows something straight away.
// The same class is used directly in the UI - there is no separate "domain" copy.
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val cityName: String,
    val country: String,
    val label: String,              // optional personal note ("Home", "Grandma"...), editable
    val temperatureCelsius: Double,
    val conditionDescription: String,
    val iconCode: String,
    val latitude: Double,
    val longitude: Double,
    val addedAt: Long = System.currentTimeMillis()
) {
    val iconUrl: String
        get() = "https://openweathermap.org/img/wn/${iconCode}@2x.png"

    val formattedTemperature: String
        get() = "${temperatureCelsius.toInt()}°C"
}

// Builds a saved-city row from a Weather object (used when the user taps "save to favorites").
fun Weather.toFavoriteEntity(label: String = "") = FavoriteEntity(
    cityName = cityName,
    country = country,
    label = label,
    temperatureCelsius = temperatureCelsius,
    conditionDescription = conditionDescription,
    iconCode = iconCode,
    latitude = latitude,
    longitude = longitude
)
