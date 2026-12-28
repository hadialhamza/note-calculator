package com.notecalculator.app.domain.engine

import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.domain.validation.InputLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CashCalculationEngineTest {
    private val engine = CashCalculationEngine()

    @Test
    fun defaultEntriesContainAllNineDenominationsWithValidBounds() {
        val entries = engine.defaultEntries(bundleSize = 50)
        assertEquals(NoteDenomination.entries, entries.map(NoteEntry::denomination))
        assertTrue(entries.all { it.bundleSize == 50 && it.totalNotes == 0L })
        assertTrue(engine.defaultEntries(bundleSize = 1).all { it.bundleSize == 1 })
        assertTrue(engine.defaultEntries(bundleSize = 1000).all { it.bundleSize == 1000 })
    }

    @Test(expected = IllegalArgumentException::class)
    fun defaultEntriesRejectsZeroBundleSize() {
        engine.defaultEntries(bundleSize = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun defaultEntriesRejectsNegativeBundleSize() {
        engine.defaultEntries(bundleSize = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun defaultEntriesRejectsBundleSizeAboveMax() {
        engine.defaultEntries(bundleSize = 1001)
    }

    @Test
    fun emptyListProducesZeroSummary() {
        val summary = engine.calculate(emptyList(), targetAmount = null)
        assertEquals(0L, summary.totalNotes)
        assertEquals(0L, summary.grandTotal)
        assertEquals(TargetVariance.None, summary.targetVariance)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateDenominations() {
        engine.calculate(
            listOf(
                NoteEntry(NoteDenomination.BDT_500, looseCount = 1),
                NoteEntry(NoteDenomination.BDT_500, looseCount = 2)
            )
        )
    }

    @Test
    fun calculatesMixedLooseAndBundleTotalsWithTargetStates() {
        val entries = listOf(
            NoteEntry(NoteDenomination.BDT_1000, looseCount = 2, bundleCount = 1, bundleSize = 25),
            NoteEntry(NoteDenomination.BDT_200, looseCount = 2)
        )
        val surplus = engine.calculate(entries, targetAmount = 27_000L)
        assertEquals(29L, surplus.totalNotes)
        assertEquals(27_400L, surplus.grandTotal)
        assertEquals(TargetVariance.Surplus(400L), surplus.targetVariance)
        assertEquals(TargetVariance.ExactMatch, engine.calculate(entries, 27_400L).targetVariance)
        assertEquals(TargetVariance.Shortage(600L), engine.calculate(entries, 28_000L).targetVariance)
        assertEquals(TargetVariance.None, engine.calculate(entries, null).targetVariance)
    }

    @Test
    fun aggregatesMaximumPossibleEntriesWithoutIntOverflow() {
        val maxEntries = NoteDenomination.entries.map { denom ->
            NoteEntry(
                denomination = denom,
                looseCount = InputLimits.MAX_NOTE_COUNT,
                bundleCount = InputLimits.MAX_NOTE_COUNT,
                bundleSize = InputLimits.MAX_BUNDLE_SIZE
            )
        }
        val summary = engine.calculate(maxEntries)
        assertEquals(9L * 1_000_998_999L, summary.totalNotes)
        assertEquals(1_888_885_111_113L, summary.grandTotal)
        assertTrue(summary.grandTotal <= InputLimits.MAX_TARGET_AMOUNT)
    }
}
