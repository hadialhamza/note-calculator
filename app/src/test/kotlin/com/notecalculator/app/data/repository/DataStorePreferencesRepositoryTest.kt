package com.notecalculator.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.notecalculator.app.data.local.preferences.SettingsKeys
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.validation.InputLimits
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStorePreferencesRepositoryTest {
    @Test
    fun emitsDefaultsAndPersistsValidUpdates() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        val repository = DataStorePreferencesRepository(dataStore)
        assertEquals(AppSettings(), repository.settings.first())

        repository.updateLanguage(Language.EN)
        repository.updateThemeMode(ThemeMode.DARK)
        repository.updateDefaultBundleSize(InputLimits.MIN_BUNDLE_SIZE)
        assertEquals(InputLimits.MIN_BUNDLE_SIZE, repository.settings.first().defaultBundleSize)
        repository.updateDefaultBundleSize(InputLimits.MAX_BUNDLE_SIZE)
        assertEquals(InputLimits.MAX_BUNDLE_SIZE, repository.settings.first().defaultBundleSize)
        repository.updateUseBengaliNumerals(false)

        val updated = repository.settings.first()
        assertEquals(Language.EN, updated.language)
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertFalse(updated.useBengaliNumerals)
    }

    @Test
    fun fallsBackToDefaultsWhenStoredValuesAreCorrupted() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        dataStore.edit { prefs ->
            prefs[SettingsKeys.LANGUAGE] = "INVALID_LANG"
            prefs[SettingsKeys.THEME_MODE] = "NEON"
            prefs[SettingsKeys.DEFAULT_BUNDLE_SIZE] = 0
        }
        val repository = DataStorePreferencesRepository(dataStore)
        val loaded = repository.settings.first()
        assertEquals(Language.BN, loaded.language)
        assertEquals(ThemeMode.SYSTEM, loaded.themeMode)
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, loaded.defaultBundleSize)

        dataStore.edit { prefs -> prefs[SettingsKeys.DEFAULT_BUNDLE_SIZE] = 9999 }
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, repository.settings.first().defaultBundleSize)
    }

    @Test
    fun recoversFromIoExceptionWithDefaultSettings() = runTest {
        val dataStore = InMemoryPreferencesDataStore(failReadWith = IOException("disk read error"))
        val repository = DataStorePreferencesRepository(dataStore)
        assertEquals(AppSettings(), repository.settings.first())
    }

    @Test(expected = IllegalStateException::class)
    fun rethrowsNonIoExceptionsDuringRead() = runTest {
        val dataStore = InMemoryPreferencesDataStore(failReadWith = IllegalStateException("unexpected"))
        DataStorePreferencesRepository(dataStore).settings.first()
    }

    @Test
    fun rejectsOutOfBoundsBundleSizes() = runTest {
        val repository = DataStorePreferencesRepository(InMemoryPreferencesDataStore())
        for (invalid in listOf(-1, 0, InputLimits.MAX_BUNDLE_SIZE + 1)) {
            val failed = runCatching { repository.updateDefaultBundleSize(invalid) }.isFailure
            assertTrue("Expected failure for bundleSize=$invalid", failed)
        }
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, repository.settings.first().defaultBundleSize)
    }

    private class InMemoryPreferencesDataStore(private val failReadWith: Throwable? = null) :
        DataStore<Preferences> {
        private val state = MutableStateFlow(emptyPreferences())

        override val data: Flow<Preferences> = state.map { prefs ->
            failReadWith?.let { throw it }
            prefs
        }

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
            state.updateAndGet { current -> transform(current) }
    }
}
