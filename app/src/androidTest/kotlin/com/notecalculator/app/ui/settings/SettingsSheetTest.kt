package com.notecalculator.app.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.ui.theme.NoteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsSheetTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emitsThemeAndLanguageSelectionsAndShowsValidationError() {
        var selectedTheme: ThemeMode? = null
        var selectedLanguage: Language? = null

        composeTestRule.setContent {
            NoteTheme(language = Language.EN) {
                SettingsSheet(
                    state = SettingsUiState(
                        settings = AppSettings(language = Language.EN, themeMode = ThemeMode.SYSTEM),
                        bundleSizeInput = "0",
                        bundleSizeError = true
                    ),
                    savedSessionsCount = 2,
                    appVersion = "1.0.0",
                    onDismiss = {},
                    onSelectLanguage = { selectedLanguage = it },
                    onSelectThemeMode = { selectedTheme = it },
                    onToggleBengaliNumerals = {},
                    onBundleSizeInputChange = {},
                    onSaveBundleSize = {},
                    onClearAllHistory = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Enter a number between 1 and 1000").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dark").performClick()
        composeTestRule.onNodeWithText("বাংলা").performClick()

        assertEquals(ThemeMode.DARK, selectedTheme)
        assertEquals(Language.BN, selectedLanguage)
    }
}
