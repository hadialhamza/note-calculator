package com.notecalculator.app.domain.model

import com.notecalculator.app.domain.validation.InputLimits

data class AppSettings(
    val language: Language = Language.BN,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultBundleSize: Int = InputLimits.DEFAULT_BUNDLE_SIZE,
    val useBengaliNumerals: Boolean = true
) {
    init {
        require(defaultBundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE) {
            "defaultBundleSize must be in " +
                "${InputLimits.MIN_BUNDLE_SIZE}..${InputLimits.MAX_BUNDLE_SIZE}, got $defaultBundleSize"
        }
    }
}

enum class Language {
    BN,
    EN
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}
