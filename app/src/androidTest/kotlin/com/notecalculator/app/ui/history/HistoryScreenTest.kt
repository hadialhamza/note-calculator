package com.notecalculator.app.ui.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.theme.NoteTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun rendersEmptyStateWhenNoSessionsExist() {
        composeTestRule.setContent {
            NoteTheme(language = Language.EN) {
                HistoryScreen(
                    state = HistoryUiState(settings = AppSettings(language = Language.EN, useBengaliNumerals = false)),
                    isSharing = false,
                    onBack = {},
                    onSearchQueryChange = {},
                    onSelectSession = {},
                    onLoadSession = {},
                    onShareSession = {},
                    onDeleteSession = {}
                )
            }
        }

        composeTestRule.onNodeWithText("No saved sessions").assertIsDisplayed()
    }

    @Test
    fun displaysSessionsAndTriggersSelectCallback() {
        var selectedId: Long? = null
        val session = CashSession(
            id = 42L,
            title = "Shop Night",
            createdAt = 1_700_000_000_000L,
            entries = listOf(NoteEntry(NoteDenomination.BDT_1000, looseCount = 3)),
            totalNotes = 3L,
            grandTotal = 3_000L,
            targetAmount = null
        )

        composeTestRule.setContent {
            NoteTheme(language = Language.EN) {
                HistoryScreen(
                    state = HistoryUiState(
                        sessions = listOf(session),
                        filteredSessions = listOf(session),
                        settings = AppSettings(language = Language.EN, useBengaliNumerals = false)
                    ),
                    isSharing = false,
                    onBack = {},
                    onSearchQueryChange = {},
                    onSelectSession = { selectedId = it?.id },
                    onLoadSession = {},
                    onShareSession = {},
                    onDeleteSession = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Shop Night").performClick()
        assertEquals(42L, selectedId)
    }
}
