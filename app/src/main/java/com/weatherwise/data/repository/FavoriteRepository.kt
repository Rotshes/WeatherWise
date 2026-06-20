package com.weatherwise.data.repository

import androidx.lifecycle.LiveData
import com.weatherwise.data.local.dao.FavoriteDao
import com.weatherwise.data.local.entity.FavoriteEntity
import com.weatherwise.util.AddFavoriteResult
import javax.inject.Inject
import javax.inject.Singleton

// Manages the saved-cities list in the local Room database.
// Reads come straight from the DAO as LiveData; writes are suspend functions.
@Singleton
class FavoriteRepository @Inject constructor(
    private val dao: FavoriteDao
) {

    fun getFavorites(): LiveData<List<FavoriteEntity>> = dao.getAll()

    suspend fun addFavorite(favorite: FavoriteEntity): AddFavoriteResult {
        if (dao.getByCityAndCountry(favorite.cityName, favorite.country) != null) {
            return AddFavoriteResult.ALREADY_EXISTS
        }
        dao.insert(favorite)
        return AddFavoriteResult.ADDED
    }

    suspend fun updateFavorite(favorite: FavoriteEntity) = dao.update(favorite)

    suspend fun deleteFavorite(favorite: FavoriteEntity) = dao.delete(favorite)

    suspend fun isSaved(cityName: String, country: String): Boolean =
        dao.getByCityAndCountry(cityName, country) != null
}
