# WeatherWise

WeatherWise is a weather app for Android. It shows the weather where you are right now,
lets you search any city, see a 5-day and hourly forecast, check the air quality, pick a
spot on a map to see its weather, and keep a list of your favorite cities.

We built it as the final project for the Android Native Development course.

## What you can do

- See the current weather at your location using the phone's GPS, with a background that
  changes with the weather and a small "what to wear" tip
- Search the weather for any city by name
- See an hourly strip and a 5-day forecast for a city
- Check the air quality (AQI) and the main pollutants around you
- Tap anywhere on a map to see the weather at that point
- Save cities to a favorites list and add, edit or delete them

## Screens

There are 6 fragments: Today, Search, Forecast, Air Quality, Favorites and Map. The first
five are reached from the bottom navigation bar; the Map opens from the Today screen.

## How it works

The app is built with the MVVM pattern. Each screen has a Fragment for the UI and a
ViewModel that holds the screen's data as LiveData. The ViewModel asks a Repository for the
data, and the repository gets it from the internet (Retrofit) or from the local database
(Room). The Fragment observes the LiveData, so the screen updates by itself whenever the
data changes (for example, the favorites list refreshes right after you add or delete a city).

Every request is wrapped in a small `Resource` object that is either Loading, Success or
Error, so the Fragment can show a spinner, the data, or an error message and never crash.

## The API

All the data comes from the free OpenWeatherMap API, using three different endpoints:

- `data/2.5/weather` - current weather
- `data/2.5/forecast` - 5-day / hourly forecast
- `data/2.5/air_pollution` - air quality

## Built with

Kotlin, MVVM, ViewBinding, Navigation Component, LiveData, ViewModel, Room,
Retrofit + Gson, Hilt, Glide, Coroutines and the Google Maps SDK.

## Running the project

1. Open the project folder in Android Studio.

2. Add your own API keys in `app/build.gradle.kts` (inside `defaultConfig`):

   ```kotlin
   buildConfigField("String", "WEATHER_API_KEY", "\"your_openweathermap_key\"")
   manifestPlaceholders["MAPS_API_KEY"] = "your_google_maps_key"
   ```

   You can get the keys for free here:
   - OpenWeatherMap: https://openweathermap.org/api
   - Google Maps: https://console.cloud.google.com (enable "Maps SDK for Android")

3. Android Studio creates `local.properties` with your SDK path automatically.

4. Run the app on an emulator or a connected phone.

Without the keys the favorites screen still works fully. The other screens will just show
an error message instead of crashing.

## Project structure

```
app/src/main/java/com/weatherwise
  data/local        Room database, DAO and the saved-city entity
  data/remote       the Retrofit weather service and the API response classes
  data/repository   WeatherRepository and FavoriteRepository
  di                AppModule - provides the API and the database with Hilt
  domain/model      the data classes the UI works with (Weather, Forecast, AirQuality)
  ui                one folder per screen (Fragment + ViewModel) and the adapters
  util              Resource, Constants and WeatherStyle
```

## Authors

Ori Geva, Sivan Adani and Roy Rotschas
