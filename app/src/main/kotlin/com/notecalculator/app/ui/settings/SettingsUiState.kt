package com.notecalculator.app.ui.settings

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.validation.InputLimits

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val bundleSizeInput: String = InputLimits.DEFAULT_BUNDLE_SIZE.toString(),
    val bundleSizeError: Boolean = false,
    val isBundleSizeDirty: Boolean = false,
    val saveFailed: Boolean = false
)
