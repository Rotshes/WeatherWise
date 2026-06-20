package com.weatherwise.ui.map

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.weatherwise.R
import com.weatherwise.databinding.FragmentMapBinding
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.Constants
import com.weatherwise.util.FavoriteSaveEvent
import com.weatherwise.util.Status
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.util.WeatherIconAnimator
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Map screen: the user taps anywhere on the map to see the weather at that point,
// shown in a bottom sheet with a button to save the city to favorites.
@AndroidEntryPoint
class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MapViewModel by viewModels()

    private var googleMap: GoogleMap? = null
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Recreated per request: a shared token would stay cancelled after the first
    // onDestroyView and the next centerOnUser() call would never deliver a location.
    private var locationCts: CancellationTokenSource? = null

    private var currentWeather: Weather? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) centerOnUser() else showPermissionDenied()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        binding.btnGrant.setOnClickListener { checkLocationPermission() }
        binding.btnSave.setOnClickListener {
            currentWeather?.let { viewModel.saveToFavorites(it) }
        }

        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        observeWeather()
        observeFavoriteSaveEvent()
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

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.setOnMapClickListener { latLng -> loadWeatherAt(latLng) }
        checkLocationPermission()
    }

    private fun loadWeatherAt(latLng: LatLng) {
        googleMap?.apply {
            clear()
            addMarker(MarkerOptions().position(latLng))
        }
        viewModel.loadWeatherAt(latLng.latitude, latLng.longitude)
    }

    private fun observeWeather() {
        viewModel.weather.observe(viewLifecycleOwner) { resource ->
            when (val status = resource.status) {
                is Status.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Status.Success -> {
                    binding.progressBar.visibility = View.GONE
                    bindWeather(status.data)
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                }
                is Status.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun bindWeather(weather: Weather) {
        currentWeather = weather
        binding.tvCity.text =
            getString(R.string.city_country_format, weather.cityName, weather.country)
        binding.tvTime.text = localTimeFor(weather)
        binding.tvTemp.text = TemperatureFormatter.format(weather.temperatureCelsius)
        binding.tvCondition.text = WeatherConditionLocalizer.description(
            requireContext(), weather.conditionMain, weather.iconCode
        )
        Glide.with(this).load(weather.iconUrl).into(binding.ivWeatherIcon)
        WeatherIconAnimator.animate(binding.ivWeatherIcon, weather.iconCode)
    }

    private fun localTimeFor(weather: Weather): String {
        val localMillis = System.currentTimeMillis() + weather.timezoneSeconds * 1000L
        val formatter = SimpleDateFormat("EEE, d MMM • HH:mm", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(localMillis))
    }

    // ---- Location ----

    private fun checkLocationPermission() {
        if (hasLocationPermission()) {
            binding.layoutPermissionDenied.visibility = View.GONE
            centerOnUser()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun centerOnUser() {
        if (!hasLocationPermission()) {
            showPermissionDenied()
            return
        }
        val cts = CancellationTokenSource()
        locationCts = cts
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { location ->
                if (location != null && googleMap != null) {
                    val here = LatLng(location.latitude, location.longitude)
                    googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(here, Constants.MAP_ZOOM))
                }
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
        binding.layoutPermissionDenied.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        currentWeather?.let { bindWeather(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationCts?.cancel()
        locationCts = null
        googleMap = null
        _binding = null
    }
}
