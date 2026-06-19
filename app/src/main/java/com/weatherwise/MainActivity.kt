package com.weatherwise

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.switchmaterial.SwitchMaterial
import com.weatherwise.databinding.ActivityMainBinding
import com.weatherwise.util.SettingsManager
import dagger.hilt.android.AndroidEntryPoint

// The single Activity of the app. It hosts the navigation graph and the bottom navigation bar.
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // The five bottom-bar destinations are top level (no Up arrow). Map is reached from Today.
        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.todayFragment,
                R.id.searchFragment,
                R.id.forecastFragment,
                R.id.airQualityFragment,
                R.id.favoritesFragment
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        binding.bottomNavigationView.setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }

    // The three-dot overflow menu, shown on every destination since it lives on the host Activity.
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == R.id.action_settings) {
            showSettingsDialog()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }

    private fun showSettingsDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_settings, null)
        val switchDarkMode = view.findViewById<SwitchMaterial>(R.id.switchDarkMode)
        val languageGroup = view.findViewById<RadioGroup>(R.id.languageGroup)
        val temperatureGroup = view.findViewById<RadioGroup>(R.id.temperatureGroup)

        switchDarkMode.isChecked = SettingsManager.isDarkMode(this)
        val isHebrew = SettingsManager.savedLanguage(this) == SettingsManager.LANG_HEBREW
        languageGroup.check(if (isHebrew) R.id.rbHebrew else R.id.rbEnglish)
        temperatureGroup.check(
            if (SettingsManager.isFahrenheit(this)) R.id.rbFahrenheit else R.id.rbCelsius
        )

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.settings)
            .setView(view)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.settings_done) { _, _ ->
                val dark = switchDarkMode.isChecked
                val language = if (languageGroup.checkedRadioButtonId == R.id.rbHebrew) {
                    SettingsManager.LANG_HEBREW
                } else {
                    SettingsManager.LANG_ENGLISH
                }
                val fahrenheit = temperatureGroup.checkedRadioButtonId == R.id.rbFahrenheit
                val languageChanged = language != SettingsManager.savedLanguage(this)
                val themeChanged = dark != SettingsManager.isDarkMode(this)
                val tempChanged = fahrenheit != SettingsManager.isFahrenheit(this)

                SettingsManager.applySettings(this, dark, language, fahrenheit)

                // Language and theme are recreated by AppCompat. Only recreate manually when
                // only the temperature unit changed (avoids a double-recreate race on some phones).
                if (tempChanged && !languageChanged && !themeChanged) {
                    recreate()
                }
            }
            .show()
    }
}
