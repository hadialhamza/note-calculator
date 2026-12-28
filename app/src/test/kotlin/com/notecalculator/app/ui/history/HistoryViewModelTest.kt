package com.notecalculator.app.ui.history

import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.repository.HistoryRepository
import com.notecalculator.app.fakes.FakeHistoryRepository
import com.notecalculator.app.fakes.FakePreferencesRepository
import com.notecalculator.app.ui.MainDispatcherRule
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val epochOne = Instant.parse("2026-12-28T09:00:00Z").toEpochMilli()
    private val epochTwo = Instant.parse("2026-12-29T10:30:00Z").toEpochMilli()

    private val seedSessions = listOf(
        CashSession(
            id = 1L,
            title = "Morning Shop",
            createdAt = epochOne,
            entries = listOf(NoteEntry(NoteDenomination.BDT_500, looseCount = 4)),
            totalNotes = 4L,
            grandTotal = 2_000L,
            targetAmount = 2_000L
        ),
        CashSession(
            id = 2L,
            title = "Night Closing",
            createdAt = epochTwo,
            entries = listOf(NoteEntry(NoteDenomination.BDT_1000, looseCount = 5)),
            totalNotes = 5L,
            grandTotal = 5_000L,
            targetAmount = null
        )
    )

    @Test
    fun filtersByTitleDateUnformattedAndCrossNumeralQueries() = runTest {
        val history = FakeHistoryRepository(seedSessions)
        val viewModel = HistoryViewModel(
            historyRepository = history,
            preferencesRepository = FakePreferencesRepository(
                AppSettings(language = Language.BN, useBengaliNumerals = true)
            ),
            calculationEngine = CashCalculationEngine(),
            zoneId = ZoneOffset.UTC
        )
        assertEquals(2, viewModel.uiState.value.filteredSessions.size)

        viewModel.updateSearchQuery("morning")
        assertEquals(listOf(1L), viewModel.uiState.value.filteredSessions.map(CashSession::id))

        viewModel.updateSearchQuery("2000")
        assertEquals(listOf(1L), viewModel.uiState.value.filteredSessions.map(CashSession::id))

        viewModel.updateSearchQuery("৫০০০")
        assertEquals(listOf(2L), viewModel.uiState.value.filteredSessions.map(CashSession::id))

        viewModel.updateSearchQuery("29")
        assertEquals(listOf(2L), viewModel.uiState.value.filteredSessions.map(CashSession::id))

        viewModel.updateSearchQuery("   ")
        assertEquals(2, viewModel.uiState.value.filteredSessions.size)

        val selected = viewModel.uiState.value.sessions.first { it.id == 1L }
        viewModel.selectSession(selected)
        assertEquals(1L, viewModel.uiState.value.selectedSession?.id)
        assertEquals("৳২,০০০", viewModel.buildShareCardData(selected).grandTotalLabel)

        history.deleteSession(1L)
        assertNull(viewModel.uiState.value.selectedSession)
        assertEquals(1, viewModel.uiState.value.sessions.size)

        var cleared = false
        viewModel.deleteAllSessions { cleared = it }
        assertTrue(cleared)
        assertEquals(0, viewModel.uiState.value.sessions.size)
    }

    @Test
    fun setsDeleteFailedOnDeleteAndUpstreamFlowErrors() = runTest {
        val failingDeleteRepo = object : HistoryRepository {
            override fun observeSessions(): Flow<List<CashSession>> = flowOf(seedSessions)
            override suspend fun getSessionById(id: Long): CashSession? = null
            override suspend fun saveSession(session: CashSession): Long = 1L
            override suspend fun deleteSession(id: Long) = error("delete failed")
            override suspend fun deleteAllSessions() = error("clear failed")
        }
        val deleteVm = HistoryViewModel(
            historyRepository = failingDeleteRepo,
            preferencesRepository = FakePreferencesRepository(),
            calculationEngine = CashCalculationEngine(),
            zoneId = ZoneOffset.UTC
        )
        var deleteOk = true
        deleteVm.deleteSession(1L) { deleteOk = it }
        assertFalse(deleteOk)
        assertTrue(deleteVm.uiState.value.deleteFailed)
        deleteVm.clearError()
        assertFalse(deleteVm.uiState.value.deleteFailed)

        var clearOk = true
        deleteVm.deleteAllSessions { clearOk = it }
        assertFalse(clearOk)
        assertTrue(deleteVm.uiState.value.deleteFailed)
        deleteVm.clearError()
        assertFalse(deleteVm.uiState.value.deleteFailed)

        val failingReadRepo = object : HistoryRepository {
            override fun observeSessions(): Flow<List<CashSession>> = flow { error("read failed") }
            override suspend fun getSessionById(id: Long): CashSession? = null
            override suspend fun saveSession(session: CashSession): Long = 1L
            override suspend fun deleteSession(id: Long) = Unit
            override suspend fun deleteAllSessions() = Unit
        }
        val readVm = HistoryViewModel(
            historyRepository = failingReadRepo,
            preferencesRepository = FakePreferencesRepository(),
            calculationEngine = CashCalculationEngine(),
            zoneId = ZoneOffset.UTC
        )
        assertTrue(readVm.uiState.value.deleteFailed)
    }
}
