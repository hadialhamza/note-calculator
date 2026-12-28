package com.notecalculator.app.ui.calculator

import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.strings.AppStrings
import com.notecalculator.app.ui.theme.NoteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class NoteInputRowTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emitsLooseAndStepCallbacksAndRendersSubtotal() {
        var looseInput = ""
        var stepDelta = 0
        val strings = AppStrings.forLanguage(Language.EN)

        composeTestRule.setContent {
            NoteTheme(language = Language.EN) {
                NoteInputRow(
                    entry = NoteEntry(NoteDenomination.BDT_500, looseCount = 3, bundleCount = 1, bundleSize = 100),
                    bundleModeEnabled = true,
                    useBengaliNumerals = false,
                    isLastRow = false,
                    looseFocusRequester = remember { FocusRequester() },
                    onNextFocus = {},
                    onLooseChange = { looseInput = it },
                    onBundleChange = {},
                    onStepLoose = { stepDelta = it },
                    onStepBundle = {}
                )
            }
        }

        composeTestRule.onNodeWithText("৳500").assertIsDisplayed()
        composeTestRule.onNodeWithText("৳51,500").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bundles (×100)").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("৳500 ${strings.looseNotes} ${strings.incrementDesc}")
            .performClick()
        assertEquals(1, stepDelta)

        composeTestRule.onNodeWithContentDescription("৳500 ${strings.looseNotes} ${strings.decrementDesc}")
            .performClick()
        assertEquals(-1, stepDelta)

        composeTestRule.onNodeWithTag("note_input_500").performTextInput("7")
        composeTestRule.runOnIdle {
            assertEquals("37", looseInput)
        }
    }
}
