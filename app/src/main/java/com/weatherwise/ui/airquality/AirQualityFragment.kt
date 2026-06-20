package com.weatherwise.ui.airquality

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.weatherwise.R
import com.weatherwise.databinding.FragmentAirQualityBinding
import com.weatherwise.domain.model.AirQuality
import com.weatherwise.util.AirQualityGuide
import com.weatherwise.util.Constants
import com.weatherwise.util.Status
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Air Quality screen: shows the AQI (1-5) for the user's location, colored by how clean the air is,
// plus the amount of the main pollutants. Uses the air_pollution endpoint, which works by coordinates.
@AndroidEntryPoint
class AirQualityFragment : Fragment() {

    private var _binding: FragmentAirQualityBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AirQualityViewModel by viewModels()

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    // Recreated per request: a shared token would stay cancelled after the first
    // onDestroyView, so the next request would never deliver a location.
    private var locationCts: CancellationTokenSource? = null

    private var currentAirQuality: AirQuality? = null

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
        _binding = FragmentAirQualityBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        binding.btnGrant.setOnClickListener { checkLocationPermission() }

        observeAirQuality()
        checkLocationPermission()
    }

    private fun observeAirQuality() {
        viewModel.locationName.observe(viewLifecycleOwner) { name ->
            binding.tvAqiLocation.text = if (name.isNotBlank()) {
                getString(R.string.aqi_location_format, name)
            } else {
                getString(R.string.aqi_location_loading)
            }
        }
        viewModel.airQuality.observe(viewLifecycleOwner) { resource ->
            when (val status = resource.status) {
                is Status.Loading -> binding.progressBar.visibility = View.VISIBLE
                is Status.Success -> {
                    binding.progressBar.visibility = View.GONE
                    bindAirQuality(status.data)
                }
                is Status.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun bindAirQuality(air: AirQuality) {
        currentAirQuality = air
        val ctx = requireContext()
        binding.tvAqiLevel.text = getString(AirQualityGuide.levelRes(air.aqi))
        binding.tvAqiIndex.text = getString(R.string.aqi_index_format, air.aqi)
        binding.cardAqi.setCardBackgroundColor(
            ContextCompat.getColor(ctx, AirQualityGuide.colorRes(air.aqi))
        )

        binding.tvUpdated.text = getString(
            R.string.aqi_updated_format,
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        )

        highlightLegend(air.aqi)
        binding.tvAdvice.text = getString(AirQualityGuide.adviceRes(air.aqi))

        bindPollutant(binding.tvPm25, binding.barPm25, AirQualityGuide.PM25, air.pm25)
        bindPollutant(binding.tvPm10, binding.barPm10, AirQualityGuide.PM10, air.pm10)
        bindPollutant(binding.tvO3, binding.barO3, AirQualityGuide.O3, air.o3)
        bindPollutant(binding.tvNo2, binding.barNo2, AirQualityGuide.NO2, air.no2)
        bindPollutant(binding.tvCo, binding.barCo, AirQualityGuide.CO, air.co)

        binding.tvDominant.text =
            getString(R.string.aqi_main_pollutant_format, dominantPollutant(air))
    }

    private fun bindPollutant(
        valueView: TextView,
        bar: LinearProgressIndicator,
        bounds: List<Double>,
        value: Double
    ) {
        valueView.text = getString(R.string.aqi_value_format, value)
        val color = ContextCompat.getColor(
            requireContext(), AirQualityGuide.colorRes(AirQualityGuide.band(bounds, value))
        )
        bar.setIndicatorColor(color)
        bar.setProgressCompat((AirQualityGuide.fraction(bounds, value) * 100).toInt(), true)
    }

    private fun highlightLegend(aqi: Int) {
        val dots = listOf(
            binding.legendDot1, binding.legendDot2, binding.legendDot3,
            binding.legendDot4, binding.legendDot5
        )
        dots.forEachIndexed { index, dot ->
            val active = index + 1 == aqi
            dot.scaleX = if (active) 1.6f else 1f
            dot.scaleY = if (active) 1.6f else 1f
            dot.alpha = if (active) 1f else 0.35f
        }
    }

    // The pollutant in the worst band (tie broken by how far into the band it is).
    private fun dominantPollutant(air: AirQuality): String {
        val candidates = listOf(
            Triple(R.string.pollutant_pm25, AirQualityGuide.PM25, air.pm25),
            Triple(R.string.pollutant_pm10, AirQualityGuide.PM10, air.pm10),
            Triple(R.string.pollutant_o3, AirQualityGuide.O3, air.o3),
            Triple(R.string.pollutant_no2, AirQualityGuide.NO2, air.no2),
            Triple(R.string.pollutant_co, AirQualityGuide.CO, air.co)
        )
        val worst = candidates.maxWith(
            compareBy(
                { AirQualityGuide.band(it.second, it.third) },
                { AirQualityGuide.fraction(it.second, it.third) }
            )
        )
        return getString(worst.first)
    }

    // ---- Location ----

    private fun checkLocationPermission() {
        if (hasLocationPermission()) {
            binding.layoutPermissionDenied.visibility = View.GONE
            fetchLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun fetchLocation() {
        if (!hasLocationPermission()) {
            showPermissionDenied()
            return
        }
        binding.progressBar.visibility = View.VISIBLE
        val cts = CancellationTokenSource()
        locationCts = cts
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
            .addOnSuccessListener { location ->
                if (_binding == null) return@addOnSuccessListener
                if (location != null) {
                    viewModel.load(location.latitude, location.longitude)
                } else {
                    useLastOrDefaultLocation()
                }
            }
            .addOnFailureListener {
                if (_binding == null) return@addOnFailureListener
                useLastOrDefaultLocation()
            }
    }

    // Emulators (and devices with GPS off) often return null from getCurrentLocation.
    // Fall back to the last known location, then to a default city, so the screen
    // always shows data instead of getting stuck.
    private fun useLastOrDefaultLocation() {
        if (!hasLocationPermission()) {
            showPermissionDenied()
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { last ->
                if (_binding == null) return@addOnSuccessListener
                if (last != null) {
                    viewModel.load(last.latitude, last.longitude)
                } else {
                    viewModel.load(Constants.DEFAULT_LAT, Constants.DEFAULT_LON)
                }
            }
            .addOnFailureListener {
                if (_binding == null) return@addOnFailureListener
                viewModel.load(Constants.DEFAULT_LAT, Constants.DEFAULT_LON)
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
        binding.progressBar.visibility = View.GONE
        binding.layoutPermissionDenied.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        val locationName = viewModel.locationName.value.orEmpty()
        binding.tvAqiLocation.text = if (locationName.isNotBlank()) {
            getString(R.string.aqi_location_format, locationName)
        } else {
            getString(R.string.aqi_location_loading)
        }
        currentAirQuality?.let { bindAirQuality(it) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationCts?.cancel()
        locationCts = null
        _binding = null
    }
}
