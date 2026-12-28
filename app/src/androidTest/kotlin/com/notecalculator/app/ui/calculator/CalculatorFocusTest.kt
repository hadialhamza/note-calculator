package com.notecalculator.app.ui.calculator

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.ui.theme.NoteTheme
import org.junit.Rule
import org.junit.Test

class CalculatorFocusTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun imeNextMovesFocusFrom1000To500Field() {
        val engine = CashCalculationEngine()
        val state = CalculatorUiState(
            entries = engine.defaultEntries(),
            settings = AppSettings(language = Language.EN, useBengaliNumerals = false),
            amountInWords = "Zero Taka only"
        )

        composeTestRule.setContent {
            NoteTheme(language = Language.EN) {
                CalculatorScreen(
                    state = state,
                    onUpdateCount = { _, _, _ -> },
                    onStepCount = { _, _, _ -> },
                    onToggleBundleMode = {},
                    onSetTarget = {},
                    onSaveSession = {},
                    onCopyClick = {},
                    onShareClick = {},
                    onResetAll = {},
                    onClearFeedback = {},
                    onOpenHistory = {},
                    onOpenSettings = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("note_input_1000").performTextInput("2")
        composeTestRule.onNodeWithTag("note_input_1000").performImeAction()
        composeTestRule.onNodeWithTag("note_input_500").assertIsFocused()
    }
}
