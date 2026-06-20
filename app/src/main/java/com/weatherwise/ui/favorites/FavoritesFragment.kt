package com.weatherwise.ui.favorites

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.weatherwise.R
import com.weatherwise.data.local.entity.FavoriteEntity
import com.weatherwise.databinding.FragmentFavoritesBinding
import com.weatherwise.ui.adapter.FavoriteAdapter
import com.weatherwise.util.AddCityResult
import dagger.hilt.android.AndroidEntryPoint

// Favorites screen: shows the cities saved in the local Room database and lets the user
// add, edit and delete them. The list updates by itself because it comes from Room as LiveData.
@AndroidEntryPoint
class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoritesViewModel by viewModels()

    // Keep the latest list so swipe-to-delete can find the item at a given position.
    private var currentFavorites: List<FavoriteEntity> = emptyList()

    private val favoriteAdapter = FavoriteAdapter(
        onEditClick = { showEditDialog(it) },
        onDeleteClick = { showDeleteConfirmation(it) }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFavorites.adapter = favoriteAdapter

        setupSwipeToDelete()

        binding.fabAddFavorite.setOnClickListener { showAddDialog() }

        observeFavorites()
        observeAddCityResult()
    }

    override fun onResume() {
        super.onResume()
        if (currentFavorites.isNotEmpty()) {
            favoriteAdapter.setItems(currentFavorites)
        }
        viewModel.refreshWeatherSnapshots(currentFavorites)
    }

    private fun observeFavorites() {
        viewModel.favorites.observe(viewLifecycleOwner) { favorites ->
            currentFavorites = favorites
            if (favorites.isEmpty()) {
                binding.rvFavorites.visibility = View.GONE
                binding.layoutEmptyState.visibility = View.VISIBLE
            } else {
                binding.rvFavorites.visibility = View.VISIBLE
                binding.layoutEmptyState.visibility = View.GONE
                favoriteAdapter.setItems(favorites)
            }
        }
    }

    private fun observeAddCityResult() {
        viewModel.addCityResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe
            val message = when (result) {
                AddCityResult.Added -> getString(R.string.city_added)
                AddCityResult.NotFound -> getString(R.string.city_not_found)
                is AddCityResult.AlreadyExists ->
                    getString(R.string.favorite_already_exists, result.cityName)
            }
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            viewModel.clearAddCityResult()
        }
    }

    private fun setupSwipeToDelete() {
        val swipeCallback = object : SwipeToDeleteCallback(requireContext()) {
            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                if (position !in currentFavorites.indices) return
                val favorite = currentFavorites[position]
                viewModel.deleteFavorite(favorite)
                Snackbar.make(binding.root, getString(R.string.favorite_deleted), Snackbar.LENGTH_LONG)
                    .setAction(getString(R.string.undo)) { viewModel.addFavorite(favorite) }
                    .show()
            }
        }
        ItemTouchHelper(swipeCallback).attachToRecyclerView(binding.rvFavorites)
    }

    // ---- Add / Edit / Delete dialogs ----

    private fun showAddDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_favorite, null)
        val etCity = dialogView.findViewById<TextInputEditText>(R.id.etCityName)
        val etLabel = dialogView.findViewById<TextInputEditText>(R.id.etLabel)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.add_favorite))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                val city = etCity.text.toString().trim()
                if (city.isBlank()) {
                    Toast.makeText(requireContext(), getString(R.string.name_required), Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.addCityByName(city, etLabel.text.toString().trim())
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showEditDialog(favorite: FavoriteEntity) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_add_favorite, null)
        val etCity = dialogView.findViewById<TextInputEditText>(R.id.etCityName)
        val etLabel = dialogView.findViewById<TextInputEditText>(R.id.etLabel)

        // The city is fixed when editing - only the personal label can change.
        etCity.setText(favorite.cityName)
        etCity.isEnabled = false
        etLabel.setText(favorite.label)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.edit_favorite))
            .setView(dialogView)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                viewModel.updateFavorite(favorite.copy(label = etLabel.text.toString().trim()))
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun showDeleteConfirmation(favorite: FavoriteEntity) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_favorite))
            .setMessage(getString(R.string.delete_confirmation, favorite.cityName))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                viewModel.deleteFavorite(favorite)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvFavorites.adapter = null
        _binding = null
    }
}

// Draws a red background and a trash icon behind a card while it is being swiped away.
abstract class SwipeToDeleteCallback(
    context: android.content.Context
) : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

    private val background = ColorDrawable(Color.parseColor("#D32F2F"))
    private val deleteIcon = ContextCompat.getDrawable(context, R.drawable.ic_delete)

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean = false

    override fun onChildDraw(
        c: Canvas,
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        dX: Float,
        dY: Float,
        actionState: Int,
        isCurrentlyActive: Boolean
    ) {
        val itemView = viewHolder.itemView
        val icon = deleteIcon
        if (icon != null) {
            val iconSize = icon.intrinsicHeight.coerceAtLeast(48)
            val iconMargin = (itemView.height - iconSize) / 2
            val iconTop = itemView.top + iconMargin
            val iconBottom = iconTop + iconSize
            if (dX > 0) {
                background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                icon.setBounds(itemView.left + iconMargin, iconTop, itemView.left + iconMargin + iconSize, iconBottom)
            } else if (dX < 0) {
                background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                icon.setBounds(itemView.right - iconMargin - iconSize, iconTop, itemView.right - iconMargin, iconBottom)
            } else {
                background.setBounds(0, 0, 0, 0)
            }
            background.draw(c)
            if (dX != 0f) icon.draw(c)
        }
        super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
    }
}
