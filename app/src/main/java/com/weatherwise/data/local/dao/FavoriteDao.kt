package com.weatherwise.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.weatherwise.data.local.entity.FavoriteEntity

// Data Access Object - the functions used to read and change the saved-cities table.
// Reads return LiveData so the UI updates automatically when the data changes.
// Writes are suspend functions so they run off the main thread inside a coroutine.
@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getAll(): LiveData<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE cityName = :cityName AND country = :country LIMIT 1")
    suspend fun getByCityAndCountry(cityName: String, country: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(favorite: FavoriteEntity)

    @Update
    suspend fun update(favorite: FavoriteEntity)

    @Delete
    suspend fun delete(favorite: FavoriteEntity)
}
