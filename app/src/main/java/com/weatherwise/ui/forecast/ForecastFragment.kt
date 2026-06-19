package com.weatherwise.ui.forecast

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.weatherwise.R
import com.weatherwise.databinding.FragmentForecastBinding
import com.weatherwise.domain.model.Forecast
import com.weatherwise.ui.adapter.DailyForecastAdapter
import com.weatherwise.ui.adapter.ForecastAdapter
import com.weatherwise.util.Resource
import com.weatherwise.util.Status
import dagger.hilt.android.AndroidEntryPoint

// Forecast screen: the user types a city and sees an hourly strip and a 5-day list.
@AndroidEntryPoint
class ForecastFragment : Fragment() {

    private var _binding: FragmentForecastBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ForecastViewModel by viewModels()
    private val hourlyAdapter = ForecastAdapter()
    private val dailyAdapter = DailyForecastAdapter()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForecastBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvHourly.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvHourly.adapter = hourlyAdapter

        binding.rvDaily.layoutManager = LinearLayoutManager(requireContext())
        binding.rvDaily.adapter = dailyAdapter

        binding.btnSearch.setOnClickListener { performSearch() }
        binding.etCitySearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }

        observeForecast()
        syncUiToViewModel()
    }

    override fun onResume() {
        super.onResume()
        syncUiToViewModel()
    }

    private fun performSearch() {
        val city = binding.etCitySearch.text.toString().trim()
        if (city.isBlank()) {
            Toast.makeText(requireContext(), getString(R.string.enter_city_hint), Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.search(city)
    }

    private fun observeForecast() {
        viewModel.forecast.observe(viewLifecycleOwner) { resource ->
            applyForecastResource(resource, showErrorToast = true)
        }
    }

    // Restores the search field and forecast UI from the ViewModel (survives tab switches
    // and language changes). Empty hint is shown only before the first successful search.
    private fun syncUiToViewModel() {
        viewModel.lastSearchedCity()?.let { name ->
            binding.etCitySearch.setText(name)
            binding.etCitySearch.setSelection(name.length)
        }
        applyForecastResource(viewModel.forecast.value, showErrorToast = false)
    }

    private fun applyForecastResource(resource: Resource<Forecast>?, showErrorToast: Boolean) {
        if (resource == null) {
            showEmptyState()
            return
        }
        when (val status = resource.status) {
            is Status.Loading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.forecastContent.visibility = View.GONE
                binding.tvEmptyState.visibility = View.GONE
            }
            is Status.Success -> {
                binding.progressBar.visibility = View.GONE
                binding.tvEmptyState.visibility = View.GONE
                binding.forecastContent.visibility = View.VISIBLE
                bindForecast(status.data)
            }
            is Status.Error -> {
                binding.progressBar.visibility = View.GONE
                showEmptyState()
                if (showErrorToast) {
                    Toast.makeText(requireContext(), status.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showEmptyState() {
        binding.progressBar.visibility = View.GONE
        binding.forecastContent.visibility = View.GONE
        binding.tvEmptyState.visibility = View.VISIBLE
        hourlyAdapter.setItems(emptyList())
        dailyAdapter.setItems(emptyList())
    }

    private fun bindForecast(forecast: Forecast) {
        binding.tvForecastCity.text =
            getString(R.string.city_country_format, forecast.cityName, forecast.country)
        hourlyAdapter.setItems(forecast.slots.take(8))
        dailyAdapter.setItems(forecast.dailySlots)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvHourly.adapter = null
        binding.rvDaily.adapter = null
        _binding = null
    }
}
