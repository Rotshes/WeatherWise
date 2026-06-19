package com.weatherwise.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.weatherwise.R
import com.weatherwise.util.TemperatureFormatter
import com.weatherwise.util.WeatherConditionLocalizer
import com.weatherwise.data.local.entity.FavoriteEntity
import com.weatherwise.databinding.ItemFavoriteBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Adapter for the saved-cities list. The items come from the local Room database.
class FavoriteAdapter(
    private val onEditClick: (FavoriteEntity) -> Unit,
    private val onDeleteClick: (FavoriteEntity) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    private var items: List<FavoriteEntity> = emptyList()

    fun setItems(list: List<FavoriteEntity>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return FavoriteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class FavoriteViewHolder(
        private val binding: ItemFavoriteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(favorite: FavoriteEntity) = with(binding) {
            tvCityName.text =
                root.context.getString(R.string.city_country_format, favorite.cityName, favorite.country)
            tvCondition.text = WeatherConditionLocalizer.description(
                root.context, "", favorite.iconCode
            )
            tvTemp.text = TemperatureFormatter.format(favorite.temperatureCelsius)
            tvAddedAt.text =
                root.context.getString(R.string.added_on_format, formatDate(favorite.addedAt))

            if (favorite.label.isBlank()) {
                tvLabel.visibility = View.GONE
            } else {
                tvLabel.visibility = View.VISIBLE
                tvLabel.text = favorite.label
            }

            Glide.with(root.context)
                .load(favorite.iconUrl)
                .into(ivWeatherIcon)

            btnEdit.setOnClickListener { onEditClick(favorite) }
            btnDelete.setOnClickListener { onDeleteClick(favorite) }
        }
    }
}

// Formats a saved-at timestamp like "Jun 17, 2025".
private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(timestamp))
