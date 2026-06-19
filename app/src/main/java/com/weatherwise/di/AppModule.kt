package com.weatherwise.di

import android.content.Context
import com.weatherwise.data.local.AppDatabase
import com.weatherwise.data.local.dao.FavoriteDao
import com.weatherwise.data.remote.api.WeatherApiService
import com.weatherwise.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

// One Hilt module that provides everything the app needs to inject:
// the Retrofit weather service, the Room database, and its DAO.
// Repositories don't need to be listed here - Hilt creates them automatically
// because they have an @Inject constructor.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideWeatherApi(): WeatherApiService =
        Retrofit.Builder()
            .baseUrl(Constants.WEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        AppDatabase.getDatabase(context)

    @Provides
    @Singleton
    fun provideFavoriteDao(database: AppDatabase): FavoriteDao =
        database.favoriteDao()
}
