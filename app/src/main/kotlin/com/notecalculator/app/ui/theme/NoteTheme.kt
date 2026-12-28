package com.notecalculator.app.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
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
 * Keeps system status and navigation bar icon contrast synchronized with the active theme.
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
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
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
