package com.weatherwise.ui.today

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.weatherwise.R
import com.weatherwise.databinding.FragmentTodayBinding
import com.weatherwise.domain.model.Weather
import com.weatherwise.ui.adapter.ForecastAdapter
import com.weatherwise.ui.view.WeatherAnimationView
import com.weatherwise.util.FavoriteSaveEvent
import com.weatherwise.util.Status
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.util.WeatherIconAnimator
import com.weatherwise.util.WeatherStyle
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Today screen: shows the current weather at the user's GPS location, an hourly strip,
// a clothing tip and a background that changes with the weather.
@AndroidEntryPoint
class TodayFragment : Fragment() {

    private var _binding: FragmentTodayBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TodayViewModel by viewModels()
    private val hourlyAdapter = ForecastAdapter()

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Recreated for every location request. A single shared token would stay cancelled
    // after the first onDestroyView, so the next request (e.g. coming back to this tab)
    // would never deliver a location.
    private var locationCts: CancellationTokenSource? = null

    // The last weather we loaded, kept so the "save" button can store it as a favorite.
    private var currentWeather: Weather? = null

    // Ticks the on-screen clock once a minute while the screen is visible.
    private val timeHandler = Handler(Looper.getMainLooper())
    private val timeTicker = object : Runnable {
        override fun run() {
            updateLocalTime()
            timeHandler.postDelayed(this, 60_000)
        }
    }

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchLocation() else showPermissionDenied()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTodayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        binding.rvHourly.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvHourly.adapter = hourlyAdapter

        binding.btnGrant.setOnClickListener { requestLocationPermission() }
        binding.btnRetryLocation.setOnClickListener { fetchLocation() }
        binding.btnOpenAirQuality.setOnClickListener {
            findNavController().navigate(R.id.action_todayFragment_to_airQualityFragment)
        }
        binding.btnSave.setOnClickListener {
            currentWeather?.let { viewModel.saveToFavorites(it) }
        }

        binding.swipeRefresh.setColorSchemeResources(R.color.primary)
        binding.swipeRefresh.setOnRefreshListener { refreshWeather() }

        observeWeather()
        observeForecast()
        observeFavoriteSaveEvent()
        checkLocationPermission()
    }

    private fun observeWeather() {
        viewModel.weather.observe(viewLifecycleOwner) { resource ->
            when (val status = resource.status) {
                is Status.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                }
                is Status.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    binding.layoutPermissionDenied.visibility = View.GONE
                    binding.swipeRefresh.isEnabled = true
                    bindWeather(status.data)
                }
                is Status.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun observeForecast() {
        viewModel.forecast.observe(viewLifecycleOwner) { resource ->
            val status = resource.status
            if (status is Status.Success) {
                // The next 8 slots (3 hours each) make a ~24 hour strip.
                hourlyAdapter.setItems(status.data.slots.take(8))
            }
        }
    }

    private fun observeFavoriteSaveEvent() {
        viewModel.favoriteSaveEvent.observe(viewLifecycleOwner) { event ->
            if (event == null) return@observe
            val message = when (event) {
                is FavoriteSaveEvent.Added ->
                    getString(R.string.added_to_favorites, event.cityName)
                is FavoriteSaveEvent.AlreadyExists ->
                    getString(R.string.favorite_already_exists, event.cityName)
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            viewModel.clearFavoriteSaveEvent()
        }
    }

    private fun bindWeather(weather: Weather) {
        currentWeather = weather
        binding.tvCity.text =
            getString(R.string.city_country_format, weather.cityName, weather.country)
        binding.tvTemp.text = TemperatureFormatter.format(weather.temperatureCelsius)
        binding.tvCondition.text = WeatherConditionLocalizer.description(
            requireContext(), weather.conditionMain, weather.iconCode
        )
        binding.tvFeelsLike.text = getString(
            R.string.feels_like_format,
            TemperatureFormatter.format(weather.feelsLikeCelsius)
        )
        binding.tvHumidity.text = getString(R.string.humidity_format, weather.humidity)
        binding.tvWind.text = getString(R.string.wind_format, weather.windSpeedMs)
        binding.tvPressure.text = getString(R.string.pressure_format, weather.pressureHpa)
        binding.tvSunrise.text = getString(R.string.sunrise_format, formatTime(weather.sunrise))
        binding.tvSunset.text = getString(R.string.sunset_format, formatTime(weather.sunset))
        binding.tvTip.text = getString(WeatherStyle.clothingTip(weather.temperatureCelsius, weather.conditionMain))

        // Show a red warning banner only when the weather is actually dangerous.
        val alertRes = WeatherStyle.weatherAlert(
            weather.temperatureCelsius, weather.windSpeedMs, weather.conditionMain
        )
        if (alertRes != null) {
            binding.tvAlert.text = getString(R.string.alert_prefix, getString(alertRes))
            binding.tvAlert.visibility = View.VISIBLE
        } else {
            binding.tvAlert.visibility = View.GONE
        }

        binding.todayRoot.setBackgroundResource(
            WeatherStyle.background(
                weather.conditionMain,
                System.currentTimeMillis() / 1000,
                weather.sunrise,
                weather.sunset
            )
        )
        binding.weatherAnimation.setMode(animationFor(weather.conditionMain))
        Glide.with(this).load(weather.iconUrl).into(binding.ivWeatherIcon)
        WeatherIconAnimator.animate(binding.ivWeatherIcon, weather.iconCode)

        updateLocalTime()
    }

    // Shows the current local time at the weather location (device clock shifted by the
    // location's UTC offset), and keeps it ticking every minute while the screen is visible.
    private fun updateLocalTime() {
        val weather = currentWeather ?: return
        val binding = _binding ?: return
        val locationMillis = System.currentTimeMillis() + weather.timezoneSeconds * 1000L
        val formatter = SimpleDateFormat("EEE, d MMM • HH:mm", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        binding.tvTime.text = formatter.format(Date(locationMillis))
    }

    // Picks the falling animation that matches the current condition.
    private fun animationFor(conditionMain: String): WeatherAnimationView.Mode =
        when (conditionMain.lowercase()) {
            "snow" -> WeatherAnimationView.Mode.SNOW
            "rain", "drizzle", "thunderstorm" -> WeatherAnimationView.Mode.RAIN
            else -> WeatherAnimationView.Mode.NONE
        }

    // ---- Location ----

    private fun checkLocationPermission() {
        if (hasLocationPermission()) {
            binding.layoutPermissionDenied.visibility = View.GONE
            binding.swipeRefresh.isEnabled = true
            fetchLocation()
        } else {
            showPermissionDenied()
        }
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    private fun refreshWeather() {
        if (hasLocationPermission()) {
            fetchLocation(fromSwipe = true)
        } else {
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun fetchLocation(fromSwipe: Boolean = false) {
        if (!hasLocationPermission()) {
            showPermissionDenied()
            binding.swipeRefresh.isRefreshing = false
            return
        }
        if (!fromSwipe) binding.progressBar.visibility = View.VISIBLE
        val cts = CancellationTokenSource()
        locationCts = cts
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { location ->
                if (_binding == null) return@addOnSuccessListener
                if (location != null) {
                    viewModel.loadWeather(location.latitude, location.longitude)
                } else {
                    useLastKnownLocationOrShowUnavailable()
                }
            }
            .addOnFailureListener {
                if (_binding == null) return@addOnFailureListener
                useLastKnownLocationOrShowUnavailable()
            }
    }

    private fun useLastKnownLocationOrShowUnavailable() {
        if (!hasLocationPermission()) {
            showLocationUnavailable()
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { last ->
                if (_binding == null) return@addOnSuccessListener
                if (last != null) {
                    viewModel.loadWeather(last.latitude, last.longitude)
                } else {
                    showLocationUnavailable()
                }
            }
            .addOnFailureListener {
                if (_binding == null) return@addOnFailureListener
                showLocationUnavailable()
            }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun showPermissionDenied() {
        currentWeather = null
        hourlyAdapter.setItems(emptyList())
        binding.progressBar.visibility = View.GONE
        binding.swipeRefresh.isRefreshing = false
        binding.swipeRefresh.isEnabled = false
        binding.tvNoLocationMessage.text = getString(R.string.no_location_data)
        binding.btnGrant.visibility = View.VISIBLE
        binding.btnRetryLocation.visibility = View.GONE
        binding.layoutPermissionDenied.visibility = View.VISIBLE
    }

    private fun showLocationUnavailable() {
        currentWeather = null
        hourlyAdapter.setItems(emptyList())
        binding.progressBar.visibility = View.GONE
        binding.swipeRefresh.isRefreshing = false
        binding.swipeRefresh.isEnabled = true
        binding.tvNoLocationMessage.text = getString(R.string.location_unavailable)
        binding.btnGrant.visibility = View.GONE
        binding.btnRetryLocation.visibility = View.VISIBLE
        binding.layoutPermissionDenied.visibility = View.VISIBLE
    }

    private fun formatTime(epochSeconds: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochSeconds * 1000))

    override fun onResume() {
        super.onResume()
        timeHandler.post(timeTicker)
        if (hasLocationPermission()) {
            if (currentWeather == null && binding.layoutPermissionDenied.visibility == View.VISIBLE) {
                binding.layoutPermissionDenied.visibility = View.GONE
                binding.swipeRefresh.isEnabled = true
                fetchLocation()
            } else {
                refreshLocalizedDisplay()
            }
        } else {
            showPermissionDenied()
        }
    }

    // Re-applies strings after a locale or °C/°F change when LiveData does not re-emit.
    private fun refreshLocalizedDisplay() {
        currentWeather?.let { bindWeather(it) }
        when (val status = viewModel.forecast.value?.status) {
            is Status.Success -> hourlyAdapter.setItems(status.data.slots.take(8))
            else -> Unit
        }
    }

    override fun onPause() {
        super.onPause()
        timeHandler.removeCallbacks(timeTicker)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timeHandler.removeCallbacks(timeTicker)
        locationCts?.cancel()
        locationCts = null
        binding.rvHourly.adapter = null
        _binding = null
    }
}
