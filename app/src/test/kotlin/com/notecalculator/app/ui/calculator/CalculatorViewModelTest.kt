package com.notecalculator.app.ui.calculator

import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.domain.repository.HistoryRepository
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.fakes.FakeHistoryRepository
import com.notecalculator.app.fakes.FakePreferencesRepository
import com.notecalculator.app.ui.MainDispatcherRule
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class CalculatorViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val fixedTime = Instant.parse("2026-12-29T10:30:00Z").toEpochMilli()

    @Test
    fun updatesCountsStepsEnforcesLimitsAndCalculatesTotals() = runTest {
        val viewModel = createViewModel()
        viewModel.updateCount(NoteDenomination.BDT_1000, isBundle = false, raw = "২")
        viewModel.toggleBundleMode()
        assertTrue(viewModel.uiState.value.bundleModeEnabled)
        viewModel.updateCount(NoteDenomination.BDT_500, isBundle = true, raw = "1")
        viewModel.stepCount(NoteDenomination.BDT_500, isBundle = false, delta = 3)
        viewModel.stepCount(NoteDenomination.BDT_2, isBundle = false, delta = -5)
        viewModel.stepCount(NoteDenomination.BDT_5, isBundle = false, delta = Int.MAX_VALUE)

        val state = viewModel.uiState.value
        assertEquals(999_999, state.entries.first { it.denomination == NoteDenomination.BDT_5 }.looseCount)

        viewModel.updateCount(NoteDenomination.BDT_1000, isBundle = true, raw = "9999999")
        val maxRow = viewModel.uiState.value.entries.first { it.denomination == NoteDenomination.BDT_1000 }
        assertEquals(InputLimits.MAX_NOTE_COUNT, maxRow.bundleCount)
        assertTrue(viewModel.uiState.value.grandTotal > Int.MAX_VALUE.toLong())
    }

    @Test
    fun tracksTargetVarianceAndBuildsEnglishAndBanglaPayloads() = runTest {
        val prefs = FakePreferencesRepository(AppSettings(language = Language.EN, useBengaliNumerals = false))
        val viewModel = createViewModel(preferencesRepo = prefs)
        viewModel.updateCount(NoteDenomination.BDT_1000, isBundle = false, raw = "27")
        viewModel.updateCount(NoteDenomination.BDT_200, isBundle = false, raw = "2")
        viewModel.setTargetAmount("27,000")

        assertEquals(TargetVariance.Surplus(400L), viewModel.uiState.value.targetVariance)
        assertEquals("Twenty-seven thousand four hundred Taka only", viewModel.uiState.value.amountInWords)
        assertTrue(viewModel.buildCopyText().contains("Grand Total: ৳27,400"))
        assertEquals("৳27,400", viewModel.buildShareCardData().grandTotalLabel)

        prefs.updateLanguage(Language.BN)
        prefs.updateUseBengaliNumerals(true)
        assertEquals("সাতাশ হাজার চারশত টাকা মাত্র", viewModel.uiState.value.amountInWords)
        assertTrue(viewModel.buildCopyText().contains("সর্বমোট: ৳২৭,৪০০"))
        assertEquals("৳২৭,৪০০", viewModel.buildShareCardData().grandTotalLabel)

        viewModel.setTargetAmount(null)
        assertEquals(TargetVariance.None, viewModel.uiState.value.targetVariance)
    }

    @Test
    fun clearingBundleCountAdoptsUpdatedDefaultBundleSize() = runTest {
        val prefs = FakePreferencesRepository(AppSettings(defaultBundleSize = 100))
        val viewModel = createViewModel(preferencesRepo = prefs)

        viewModel.updateCount(NoteDenomination.BDT_100, isBundle = true, raw = "1")
        prefs.updateDefaultBundleSize(50)
        assertEquals(
            100,
            viewModel.uiState.value.entries.first {
                it.denomination == NoteDenomination.BDT_100
            }.bundleSize
        )
        assertEquals(
            50,
            viewModel.uiState.value.entries.first {
                it.denomination == NoteDenomination.BDT_50
            }.bundleSize
        )

        viewModel.updateCount(NoteDenomination.BDT_100, isBundle = true, raw = "0")
        assertEquals(
            50,
            viewModel.uiState.value.entries.first {
                it.denomination == NoteDenomination.BDT_100
            }.bundleSize
        )
    }

    @Test
    fun savesLoadsResetsAndPreservesBundleMode() = runTest {
        val history = FakeHistoryRepository()
        val viewModel = createViewModel(historyRepo = history)
        viewModel.updateCount(NoteDenomination.BDT_100, isBundle = true, raw = "1")
        viewModel.saveSession("  Closing  ")

        val saved = history.observeSessions().first().single()
        assertEquals("Closing", saved.title)
        assertEquals(CalculatorFeedback.SAVED, viewModel.uiState.value.feedback)

        viewModel.resetAll()
        assertEquals(0L, viewModel.uiState.value.grandTotal)
        assertFalse(viewModel.uiState.value.hasAnyNotes)
        assertNull(viewModel.uiState.value.activeTitle)

        val partialSession = CashSession(
            id = 5L,
            title = "Partial",
            createdAt = fixedTime,
            entries = listOf(NoteEntry(NoteDenomination.BDT_500, looseCount = 2)),
            totalNotes = 2L,
            grandTotal = 1_000L,
            targetAmount = 1_000L
        )
        viewModel.toggleBundleMode()
        viewModel.loadSession(partialSession)
        assertEquals(9, viewModel.uiState.value.entries.size)
        assertTrue(viewModel.uiState.value.bundleModeEnabled)
        assertEquals("Partial", viewModel.uiState.value.activeTitle)
    }

    @Test
    fun ignoresStaleSaveCompletionAfterResetOrLoad() = runTest {
        val saveGate = CompletableDeferred<Long>()
        val gatedHistory = object : HistoryRepository {
            override fun observeSessions(): Flow<List<CashSession>> = emptyFlow()
            override suspend fun getSessionById(id: Long): CashSession? = null
            override suspend fun saveSession(session: CashSession): Long = saveGate.await()
            override suspend fun deleteSession(id: Long) = Unit
            override suspend fun deleteAllSessions() = Unit
        }
        val viewModel = createViewModel(historyRepo = gatedHistory)
        viewModel.updateCount(NoteDenomination.BDT_500, isBundle = false, raw = "1")
        viewModel.saveSession("Stale Title")

        viewModel.resetAll()
        saveGate.complete(1L)

        assertNull(viewModel.uiState.value.activeTitle)
        assertNull(viewModel.uiState.value.feedback)
    }

    @Test
    fun reportsSaveFailedWhenRepositoryThrows() = runTest {
        val failingHistory = object : HistoryRepository {
            override fun observeSessions(): Flow<List<CashSession>> = emptyFlow()
            override suspend fun getSessionById(id: Long): CashSession? = null
            override suspend fun saveSession(session: CashSession): Long = error("disk full")
            override suspend fun deleteSession(id: Long) = Unit
            override suspend fun deleteAllSessions() = Unit
        }
        val viewModel = createViewModel(historyRepo = failingHistory)
        viewModel.saveSession("   ")
        assertEquals(CalculatorFeedback.SAVE_FAILED, viewModel.uiState.value.feedback)
        viewModel.reportFeedback(null)
        assertNull(viewModel.uiState.value.feedback)
    }

    private fun createViewModel(
        historyRepo: HistoryRepository = FakeHistoryRepository(),
        preferencesRepo: FakePreferencesRepository = FakePreferencesRepository()
    ) = CalculatorViewModel(
        calculationEngine = CashCalculationEngine(),
        historyRepository = historyRepo,
        preferencesRepository = preferencesRepo,
        clockMillis = { fixedTime },
        zoneId = ZoneOffset.UTC
    )
}
