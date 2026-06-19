package com.weatherwise.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.weatherwise.R
import com.weatherwise.databinding.FragmentSearchBinding
import com.weatherwise.domain.model.Weather
import com.weatherwise.util.Status
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.util.WeatherIconAnimator
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Search screen: the user types a city and sees its current weather.
@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by viewModels()
    private var currentWeather: Weather? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSearch.setOnClickListener { performSearch() }
        binding.etCitySearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }

        binding.btnSave.setOnClickListener {
            currentWeather?.let {
                viewModel.saveToFavorites(it)
                Toast.makeText(
                    requireContext(),
                    getString(R.string.added_to_favorites, it.cityName),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        observeWeather()
        resetToEmptyState()
    }

    override fun onResume() {
        super.onResume()
        resetToEmptyState()
    }

    private fun resetToEmptyState() {
        viewModel.clear()
        currentWeather = null
        binding.etCitySearch.text?.clear()
        binding.progressBar.visibility = View.GONE
        binding.weatherContent.visibility = View.GONE
        binding.tvEmptyState.visibility = View.VISIBLE
    }

    private fun performSearch() {
        val city = binding.etCitySearch.text.toString().trim()
        if (city.isBlank()) {
            Toast.makeText(requireContext(), getString(R.string.enter_city_hint), Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.search(city)
    }

    private fun observeWeather() {
        viewModel.weather.observe(viewLifecycleOwner) { resource ->
            when (val status = resource.status) {
                is Status.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.weatherContent.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.GONE
                }
                is Status.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.weatherContent.visibility = View.VISIBLE
                    binding.tvEmptyState.visibility = View.GONE
                    bindWeather(status.data)
                }
                is Status.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.weatherContent.visibility = View.GONE
                    binding.tvEmptyState.visibility = View.VISIBLE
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
        binding.tvFeelsLike.text = getString(
            R.string.feels_like_format,
            TemperatureFormatter.format(weather.feelsLikeCelsius)
        )
        binding.tvHumidity.text = getString(R.string.humidity_format, weather.humidity)
        binding.tvWind.text = getString(R.string.wind_format, weather.windSpeedMs)
        binding.tvPressure.text = getString(R.string.pressure_format, weather.pressureHpa)
        Glide.with(this).load(weather.iconUrl).into(binding.ivWeatherIcon)
        WeatherIconAnimator.animate(binding.ivWeatherIcon, weather.iconCode)
    }

    // The searched city's local time, derived from its UTC offset.
    private fun localTimeFor(weather: Weather): String {
        val localMillis = System.currentTimeMillis() + weather.timezoneSeconds * 1000L
        val formatter = SimpleDateFormat("EEE, d MMM • HH:mm", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return formatter.format(Date(localMillis))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
