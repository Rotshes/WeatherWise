package com.weatherwise.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.weatherwise.databinding.ItemForecastBinding
import com.weatherwise.domain.model.ForecastSlot
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherIconAnimator
import java.text.SimpleDateFormat
import java.util.Locale

// Adapter for the 5-day weather forecast list.
class ForecastAdapter : RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    private var items: List<ForecastSlot> = emptyList()

    fun setItems(list: List<ForecastSlot>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val binding = ItemForecastBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ForecastViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun onViewRecycled(holder: ForecastViewHolder) {
        WeatherIconAnimator.cancel(holder.binding.ivForecastIcon)
    }

    override fun getItemCount() = items.size

    inner class ForecastViewHolder(
        val binding: ItemForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(slot: ForecastSlot) = with(binding) {
            tvForecastTime.text = formatTime(slot.dateText)
            tvForecastTemp.text = TemperatureFormatter.format(slot.temperatureCelsius)
            tvForecastDescription.text = WeatherConditionLocalizer.description(
                root.context, "", slot.iconCode
            )

            Glide.with(root.context)
                .load(slot.iconUrl)
                .into(ivForecastIcon)
            WeatherIconAnimator.animate(ivForecastIcon, slot.iconCode)
        }
    }
}

// Turns "2025-06-17 12:00:00" into something friendly like "Tue, 12:00".
private fun formatTime(dateText: String): String {
    val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val output = SimpleDateFormat("EEE, HH:mm", Locale.getDefault())
    return try {
        input.parse(dateText)?.let { output.format(it) } ?: dateText
    } catch (e: Exception) {
        dateText
    }
}
