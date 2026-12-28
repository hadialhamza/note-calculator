package com.notecalculator.app.fakes

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.domain.validation.InputLimits
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [PreferencesRepository] fake for pure JVM unit tests.
 */
class FakePreferencesRepository(initialSettings: AppSettings = AppSettings()) : PreferencesRepository {
    private val settingsFlow = MutableStateFlow(initialSettings)

    override val settings: Flow<AppSettings> = settingsFlow.asStateFlow()

    override suspend fun updateLanguage(language: Language) {
        settingsFlow.update { it.copy(language = language) }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        settingsFlow.update { it.copy(themeMode = themeMode) }
    }

    override suspend fun updateDefaultBundleSize(bundleSize: Int) {
        require(bundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE) {
            "bundleSize must be in ${InputLimits.MIN_BUNDLE_SIZE}..${InputLimits.MAX_BUNDLE_SIZE}, got $bundleSize"
        }
        settingsFlow.update { it.copy(defaultBundleSize = bundleSize) }
    }

    override suspend fun updateUseBengaliNumerals(useBengaliNumerals: Boolean) {
        settingsFlow.update { it.copy(useBengaliNumerals = useBengaliNumerals) }
    }
}
