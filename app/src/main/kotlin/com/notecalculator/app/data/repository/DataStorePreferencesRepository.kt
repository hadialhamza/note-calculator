package com.notecalculator.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.notecalculator.app.data.local.preferences.SettingsKeys
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.domain.validation.InputLimits
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Jetpack DataStore-backed implementation of [PreferencesRepository].
 */
class DataStorePreferencesRepository(private val dataStore: DataStore<Preferences>) : PreferencesRepository {
    override val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map(::mapToSettings)

    override suspend fun updateLanguage(language: Language) {
        dataStore.edit { prefs -> prefs[SettingsKeys.LANGUAGE] = language.name }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        dataStore.edit { prefs -> prefs[SettingsKeys.THEME_MODE] = themeMode.name }
    }

    override suspend fun updateDefaultBundleSize(bundleSize: Int) {
        require(bundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE) {
            "bundleSize must be in ${InputLimits.MIN_BUNDLE_SIZE}..${InputLimits.MAX_BUNDLE_SIZE}, got $bundleSize"
        }
        dataStore.edit { prefs -> prefs[SettingsKeys.DEFAULT_BUNDLE_SIZE] = bundleSize }
    }

    override suspend fun updateUseBengaliNumerals(useBengaliNumerals: Boolean) {
        dataStore.edit { prefs -> prefs[SettingsKeys.USE_BENGALI_NUMERALS] = useBengaliNumerals }
    }

    private fun mapToSettings(prefs: Preferences): AppSettings {
        val defaults = AppSettings()
        val language = prefs[SettingsKeys.LANGUAGE]
            ?.let { raw -> Language.entries.firstOrNull { it.name == raw } }
            ?: defaults.language
        val themeMode = prefs[SettingsKeys.THEME_MODE]
            ?.let { raw -> ThemeMode.entries.firstOrNull { it.name == raw } }
            ?: defaults.themeMode
        val bundleSize = prefs[SettingsKeys.DEFAULT_BUNDLE_SIZE]
            ?.takeIf { it in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE }
            ?: defaults.defaultBundleSize
        val useBengaliNumerals = prefs[SettingsKeys.USE_BENGALI_NUMERALS] ?: defaults.useBengaliNumerals
        return AppSettings(
            language = language,
            themeMode = themeMode,
            defaultBundleSize = bundleSize,
            useBengaliNumerals = useBengaliNumerals
        )
    }
}
