package com.notecalculator.app.ui.settings

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.fakes.FakePreferencesRepository
import com.notecalculator.app.ui.MainDispatcherRule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun updatesLanguageThemeAndBengaliNumerals() = runTest {
        val prefs = FakePreferencesRepository()
        val viewModel = SettingsViewModel(prefs)

        viewModel.selectLanguage(Language.EN)
        viewModel.selectThemeMode(ThemeMode.DARK)
        viewModel.setBengaliNumerals(false)

        val saved = prefs.settings.first()
        assertEquals(Language.EN, saved.language)
        assertEquals(ThemeMode.DARK, saved.themeMode)
        assertFalse(saved.useBengaliNumerals)
    }

    @Test
    fun preservesInProgressBundleInputAcrossConcurrentSettingsUpdates() = runTest {
        val prefs = FakePreferencesRepository()
        val viewModel = SettingsViewModel(prefs)

        viewModel.updateBundleSizeInput("7")
        viewModel.selectThemeMode(ThemeMode.DARK)
        assertEquals("7", viewModel.uiState.value.bundleSizeInput)

        viewModel.updateBundleSizeInput("75")
        assertTrue(viewModel.saveBundleSize())
        assertEquals("75", viewModel.uiState.value.bundleSizeInput)
        assertFalse(viewModel.uiState.value.isBundleSizeDirty)
        assertEquals(75, prefs.settings.first().defaultBundleSize)
    }

    @Test
    fun validatesBundleSizeBoundsAndAcceptsBengaliDigits() = runTest {
        val prefs = FakePreferencesRepository()
        val viewModel = SettingsViewModel(prefs)

        for (invalid in listOf("", "0", "1001", "abc", "-10")) {
            viewModel.updateBundleSizeInput(invalid)
            assertFalse("Expected rejection for '$invalid'", viewModel.saveBundleSize())
            assertTrue(viewModel.uiState.value.bundleSizeError)
            assertEquals(100, prefs.settings.first().defaultBundleSize)
        }

        viewModel.updateBundleSizeInput("৫০")
        assertTrue(viewModel.saveBundleSize())
        assertEquals("50", viewModel.uiState.value.bundleSizeInput)
        assertEquals(50, prefs.settings.first().defaultBundleSize)

        viewModel.updateBundleSizeInput("1")
        assertTrue(viewModel.saveBundleSize())
        viewModel.updateBundleSizeInput("1000")
        assertTrue(viewModel.saveBundleSize())
        assertEquals(1000, prefs.settings.first().defaultBundleSize)
    }

    @Test
    fun setsSaveFailedFlagWhenPreferenceWritesThrow() = runTest {
        val failingPrefs = object : PreferencesRepository {
            override val settings: Flow<AppSettings> = flowOf(AppSettings())
            override suspend fun updateLanguage(language: Language) = error("write error")
            override suspend fun updateThemeMode(themeMode: ThemeMode) = error("write error")
            override suspend fun updateDefaultBundleSize(bundleSize: Int) = error("write error")
            override suspend fun updateUseBengaliNumerals(useBengaliNumerals: Boolean) = error("write error")
        }
        val viewModel = SettingsViewModel(failingPrefs)

        viewModel.selectLanguage(Language.EN)
        assertTrue(viewModel.uiState.value.saveFailed)
        viewModel.clearError()
        assertFalse(viewModel.uiState.value.saveFailed)

        viewModel.selectThemeMode(ThemeMode.DARK)
        assertTrue(viewModel.uiState.value.saveFailed)
        viewModel.clearError()

        viewModel.setBengaliNumerals(false)
        assertTrue(viewModel.uiState.value.saveFailed)
        viewModel.clearError()

        viewModel.updateBundleSizeInput("50")
        viewModel.saveBundleSize()
        assertTrue(viewModel.uiState.value.saveFailed)
    }
}
