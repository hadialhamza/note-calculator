package com.notecalculator.app.domain.repository

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Persistence contract for user-configurable application preferences.
 */
interface PreferencesRepository {
    val settings: Flow<AppSettings>

    suspend fun updateLanguage(language: Language)

    suspend fun updateThemeMode(themeMode: ThemeMode)

    /**
     * Updates the default bundle size. Implementations must require
     * `bundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE` (`1..1000`)
     * and throw [IllegalArgumentException] otherwise.
     */
    suspend fun updateDefaultBundleSize(bundleSize: Int)

    suspend fun updateUseBengaliNumerals(useBengaliNumerals: Boolean)
}
