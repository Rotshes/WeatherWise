package com.weatherwise.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.weatherwise.databinding.ItemDailyForecastBinding
import com.weatherwise.domain.model.ForecastSlot
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherIconAnimator
import java.text.SimpleDateFormat
import java.util.Locale

// Adapter for the 5-day forecast list (one row per day).
class DailyForecastAdapter : RecyclerView.Adapter<DailyForecastAdapter.DailyViewHolder>() {

    private var items: List<ForecastSlot> = emptyList()

    fun setItems(list: List<ForecastSlot>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailyViewHolder {
        val binding = ItemDailyForecastBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DailyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DailyViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun onViewRecycled(holder: DailyViewHolder) {
        WeatherIconAnimator.cancel(holder.binding.ivIcon)
    }

    override fun getItemCount() = items.size

    inner class DailyViewHolder(
        val binding: ItemDailyForecastBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(slot: ForecastSlot) = with(binding) {
            tvDay.text = formatDay(slot.dateText)
            tvCondition.text = WeatherConditionLocalizer.description(
                root.context, "", slot.iconCode
            )
            tvTemp.text = TemperatureFormatter.format(slot.temperatureCelsius)
            Glide.with(root.context).load(slot.iconUrl).into(ivIcon)
            WeatherIconAnimator.animate(ivIcon, slot.iconCode)
        }
    }
}

// Turns "2025-06-17 12:00:00" into "Tue, Jun 17".
private fun formatDay(dateText: String): String {
    val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val output = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    return try {
        input.parse(dateText)?.let { output.format(it) } ?: dateText
    } catch (e: Exception) {
        dateText
    }
}
