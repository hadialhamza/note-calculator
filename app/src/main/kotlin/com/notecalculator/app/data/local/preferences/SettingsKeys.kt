package com.notecalculator.app.data.local.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/**
 * Keys for user preferences persisted in Jetpack DataStore.
 */
object SettingsKeys {
    val LANGUAGE = stringPreferencesKey("language")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DEFAULT_BUNDLE_SIZE = intPreferencesKey("default_bundle_size")
    val USE_BENGALI_NUMERALS = booleanPreferencesKey("use_bengali_numerals")
}
