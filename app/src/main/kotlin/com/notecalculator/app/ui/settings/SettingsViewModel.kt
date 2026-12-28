package com.notecalculator.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.domain.validation.InputSanitizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State holder managing language, theme mode, numeral style, and default bundle size preferences.
 */
class SettingsViewModel(private val preferencesRepository: PreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.settings.collect { newSettings ->
                _uiState.update { current ->
                    val shouldSyncInput = !current.bundleSizeError && !current.isBundleSizeDirty
                    current.copy(
                        settings = newSettings,
                        bundleSizeInput = if (shouldSyncInput) {
                            newSettings.defaultBundleSize.toString()
                        } else {
                            current.bundleSizeInput
                        }
                    )
                }
            }
        }
    }

    fun selectLanguage(language: Language) = persist {
        preferencesRepository.updateLanguage(language)
    }

    fun selectThemeMode(themeMode: ThemeMode) = persist {
        preferencesRepository.updateThemeMode(themeMode)
    }

    fun setBengaliNumerals(enabled: Boolean) = persist {
        preferencesRepository.updateUseBengaliNumerals(enabled)
    }

    fun updateBundleSizeInput(raw: String) {
        _uiState.update { current ->
            current.copy(bundleSizeInput = raw, bundleSizeError = false, isBundleSizeDirty = true)
        }
    }

    fun saveBundleSize(): Boolean {
        val raw = _uiState.value.bundleSizeInput
        val validSize = InputSanitizer.sanitizeBundleSize(raw)
        if (validSize == null) {
            _uiState.update { it.copy(bundleSizeError = true) }
            return false
        }
        _uiState.update {
            it.copy(
                bundleSizeInput = validSize.toString(),
                bundleSizeError = false,
                isBundleSizeDirty = false
            )
        }
        persist { preferencesRepository.updateDefaultBundleSize(validSize) }
        return true
    }

    fun clearError() {
        _uiState.update { it.copy(saveFailed = false) }
    }

    /**
     * Discards unsaved bundle-size drafts and transient error flags when closing the sheet.
     */
    fun resetTransientState() {
        _uiState.update { current ->
            current.copy(
                bundleSizeInput = current.settings.defaultBundleSize.toString(),
                bundleSizeError = false,
                isBundleSizeDirty = false,
                saveFailed = false
            )
        }
    }

    private fun persist(action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                _uiState.update { it.copy(saveFailed = false) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(saveFailed = true) }
            }
        }
    }
}
