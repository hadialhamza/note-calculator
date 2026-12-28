package com.notecalculator.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.ui.strings.AppStrings

private data class NoteThemeTokens(
    val colors: NoteColors,
    val typography: NoteTypography,
    val spacing: NoteSpacing,
    val shapes: NoteShapes,
    val strings: AppStrings
)

// Single design-system CompositionLocal replacing MaterialTheme (forbidden by project architecture).
@Suppress("ComposeCompositionLocalUsage")
private val LocalNoteThemeTokens = staticCompositionLocalOf<NoteThemeTokens> {
    error("NoteThemeTokens not provided; wrap root UI in NoteTheme {}")
}

/**
 * Custom design-system provider built without Material Theme.
 */
@Composable
fun NoteTheme(
    language: Language = Language.BN,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val tokens = remember(useDark, language) {
        NoteThemeTokens(
            colors = if (useDark) NoteColors.Dark else NoteColors.Light,
            typography = NoteTypography.forLanguage(language),
            spacing = NoteSpacing.Default,
            shapes = NoteShapes.Default,
            strings = AppStrings.forLanguage(language)
        )
    }

    CompositionLocalProvider(
        LocalNoteThemeTokens provides tokens,
        content = content
    )
}

object NoteTheme {
    val colors: NoteColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNoteThemeTokens.current.colors

    val typography: NoteTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalNoteThemeTokens.current.typography

    val spacing: NoteSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalNoteThemeTokens.current.spacing

    val shapes: NoteShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalNoteThemeTokens.current.shapes

    val strings: AppStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalNoteThemeTokens.current.strings
}
