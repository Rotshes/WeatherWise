# WeatherWise

WeatherWise is a weather app for Android. It shows the weather where you are right now,
lets you search any city, see a 5-day and hourly forecast, check the air quality, pick a
spot on a map to see its weather, and keep a list of your favorite cities.

We built it as the final project for the Android Native Development course.

## What you can do

- See the current weather at your location using GPS, with time-of-day backgrounds,
  animated weather icons, a local-time clock, clothing tips, and pull-to-refresh
- Search the weather for any city by name (resets clean each time you open the tab)
- See an hourly strip and a 5-day forecast for a city
- Check the air quality (AQI) for your current location, with a legend, health advice,
  and pollutant breakdown
- Tap anywhere on a map to see the weather at that point
- Save cities to a favorites list and add, edit, or delete them
- Switch between **English and Hebrew**, **dark and light mode**, and **°C / °F**
  from the settings menu (⋮ on every screen)

## Screens

There are 6 fragments: Today, Search, Forecast, Air Quality, Favorites, and Map. The first
five are reached from the bottom navigation bar; Map opens from the Today screen.

### Today

Current weather at your location, with hourly strip and clothing tips.

![Today screen](docs/screenshots/today.png)

### Search

Look up any city and save it to favorites.

![Search screen](docs/screenshots/search.png)

### Forecast

Hourly strip and next-days outlook for a searched city.

![Forecast screen](docs/screenshots/forecast.png)

### Air Quality

AQI level, health advice, and pollutant breakdown for your location.

![Air Quality screen](docs/screenshots/air-quality.png)

### Favorites

Saved cities with edit, delete, and quick weather summary.

![Favorites screen](docs/screenshots/favorites.png)

### Map

Tap anywhere on the map to see weather at that spot and save it to favorites. Opened from
the Today screen.

![Map screen](docs/screenshots/map.png)

## Settings

Tap the **⋮** menu (top-right) on any screen to open Settings:

| Option | Description |
|--------|-------------|
| Dark mode | Toggle light / dark theme |
| Language | English or Hebrew (full UI + RTL layout) |
| Temperature | Celsius (°C) or Fahrenheit (°F) |

City names from the API always stay in English. Weather descriptions are localized via
app string resources.

## How it works

The app is built with the MVVM pattern. Each screen has a Fragment for the UI and a
ViewModel that holds the screen's data as LiveData. The ViewModel asks a Repository for the
data, and the repository gets it from the internet (Retrofit) or from the local database
(Room). The Fragment observes the LiveData, so the screen updates by itself whenever the
data changes.

Every request is wrapped in a small `Resource` object that is either Loading, Success, or
Error, so the Fragment can show a spinner, the data, or an error message without crashing.

## The API

All weather data comes from the free OpenWeatherMap API:

- `data/2.5/weather` — current weather
- `data/2.5/forecast` — 5-day / hourly forecast
- `data/2.5/air_pollution` — air quality

Google Maps SDK is used for the Map screen.

## Built with

Kotlin, MVVM, ViewBinding, Navigation Component, LiveData, ViewModel, Room,
Retrofit + Gson, Hilt, Glide, Coroutines, SwipeRefreshLayout, and the Google Maps SDK.

## Running the project

1. Open the project folder in Android Studio.

2. Create or edit `local.properties` in the project root (this file is **not** committed):

   ```properties
   sdk.dir=C\:\\path\\to\\your\\Android\\sdk
   WEATHER_API_KEY=your_openweathermap_key
   MAPS_API_KEY=your_google_maps_key
   ```

   Get keys for free here:
   - OpenWeatherMap: https://openweathermap.org/api
   - Google Maps: https://console.cloud.google.com (enable "Maps SDK for Android")

3. Sync Gradle and run on an emulator or a connected phone.

Without the keys the favorites screen still works. Other screens show an error instead of
crashing. On emulators, location may fall back to Tel Aviv if GPS is unavailable.

## Project structure

```
app/src/main/java/com/weatherwise
  data/local        Room database, DAO, and the saved-city entity
  data/remote       Retrofit weather service and API response classes
  data/repository   WeatherRepository and FavoriteRepository
  di                AppModule — provides the API and database via Hilt
  domain/model      Data classes the UI works with (Weather, Forecast, AirQuality)
  ui                One folder per screen (Fragment + ViewModel) and adapters
  util              Resource, SettingsManager, TemperatureFormatter,
                    WeatherConditionLocalizer, WeatherIconAnimator, WeatherStyle, …
```

## Authors

Ori Geva, Sivan Adani, and Roy Rotshes
