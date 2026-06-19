package com.weatherwise.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

// Persists and applies the user's manual preferences (dark/light theme, app language).
object SettingsManager {

    private const val PREFS = "weatherwise_settings"
    private const val KEY_NIGHT_MODE = "night_mode"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_FAHRENHEIT = "use_fahrenheit"

    const val LANG_ENGLISH = "en"
    const val LANG_HEBREW = "he"

    // Kept in sync whenever settings are saved/applied so background API calls use the right lang.
    private var activeLanguage: String = LANG_ENGLISH
    private var useFahrenheitUnit: Boolean = false

    fun savedNightMode(context: Context): Int =
        prefs(context).getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_NO)

    fun isDarkMode(context: Context): Boolean =
        savedNightMode(context) == AppCompatDelegate.MODE_NIGHT_YES

    fun savedLanguage(context: Context): String =
        prefs(context).getString(KEY_LANGUAGE, LANG_ENGLISH) ?: LANG_ENGLISH

    fun isFahrenheit(context: Context): Boolean =
        prefs(context).getBoolean(KEY_FAHRENHEIT, false)

    fun useFahrenheit(): Boolean = useFahrenheitUnit

    // Called on app startup so saved theme and language apply before the first Activity opens.
    fun applySavedSettings(context: Context) {
        activeLanguage = savedLanguage(context)
        useFahrenheitUnit = isFahrenheit(context)
        setLanguage(activeLanguage)
        AppCompatDelegate.setDefaultNightMode(savedNightMode(context))
    }

    // Persists the choice and applies it immediately (triggers an activity recreation).
    fun setDarkMode(context: Context, dark: Boolean) {
        val mode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        prefs(context).edit().putInt(KEY_NIGHT_MODE, mode).apply()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun currentLanguage(): String =
        normalizedLanguage(AppCompatDelegate.getApplicationLocales().toLanguageTags())

    // Always English so city/country names stay in Latin script; UI text is localized separately.
    fun apiLanguageCode(): String = LANG_ENGLISH

    fun setLanguage(language: String) {
        if (normalizedLanguage(AppCompatDelegate.getApplicationLocales().toLanguageTags()) == language) {
            return
        }
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(language)
        )
    }

    // Saves theme, language, and temperature unit. Locale and night mode trigger an automatic
    // activity recreation via AppCompat — do not call Activity.recreate() on top of that.
    fun applySettings(context: Context, dark: Boolean, language: String, fahrenheit: Boolean) {
        val nightMode =
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        val languageChanged = savedLanguage(context) != language
        val themeChanged = savedNightMode(context) != nightMode

        activeLanguage = language
        useFahrenheitUnit = fahrenheit
        prefs(context).edit()
            .putInt(KEY_NIGHT_MODE, nightMode)
            .putString(KEY_LANGUAGE, language)
            .putBoolean(KEY_FAHRENHEIT, fahrenheit)
            .commit()

        if (languageChanged) setLanguage(language)
        if (themeChanged) AppCompatDelegate.setDefaultNightMode(nightMode)
    }

    private fun normalizedLanguage(tag: String): String = when {
        tag.startsWith(LANG_HEBREW) || tag.startsWith("iw") -> LANG_HEBREW
        tag.startsWith(LANG_ENGLISH) -> LANG_ENGLISH
        else -> LANG_ENGLISH
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
