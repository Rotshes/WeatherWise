package com.weatherwise.data.repository

import androidx.lifecycle.LiveData
import com.weatherwise.data.local.dao.FavoriteDao
import com.weatherwise.data.local.entity.FavoriteEntity
import javax.inject.Inject
import javax.inject.Singleton

// Manages the saved-cities list in the local Room database.
// Reads come straight from the DAO as LiveData; writes are suspend functions.
@Singleton
class FavoriteRepository @Inject constructor(
    private val dao: FavoriteDao
) {

    fun getFavorites(): LiveData<List<FavoriteEntity>> = dao.getAll()

    /** Returns true if the city was added, false if it is already saved. */
    suspend fun addFavorite(favorite: FavoriteEntity): Boolean {
        if (dao.getByCityAndCountry(favorite.cityName, favorite.country) != null) {
            return false
        }
        dao.insert(favorite)
        return true
    }

    suspend fun updateFavorite(favorite: FavoriteEntity) = dao.update(favorite)

    suspend fun deleteFavorite(favorite: FavoriteEntity) = dao.delete(favorite)

    suspend fun isSaved(cityName: String, country: String): Boolean =
        dao.getByCityAndCountry(cityName, country) != null
}
