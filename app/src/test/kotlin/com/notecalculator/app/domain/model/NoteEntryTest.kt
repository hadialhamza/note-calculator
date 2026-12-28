package com.notecalculator.app.domain.model

import com.notecalculator.app.domain.validation.InputLimits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteEntryTest {
    @Test
    fun defaultsProduceZeroTotals() {
        val entry = NoteEntry(denomination = NoteDenomination.BDT_500)
        assertEquals(0, entry.looseCount)
        assertEquals(0, entry.bundleCount)
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, entry.bundleSize)
        assertEquals(0L, entry.totalNotes)
        assertEquals(0L, entry.subtotal)
    }

    @Test
    fun calculatesCombinedBundleAndLooseTotals() {
        val entry = NoteEntry(
            denomination = NoteDenomination.BDT_500,
            looseCount = 7,
            bundleCount = 3,
            bundleSize = 50
        )
        assertEquals(157L, entry.totalNotes)
        assertEquals(78_500L, entry.subtotal)
    }

    @Test
    fun acceptsValidBundleSizeBoundaries() {
        val minEntry = NoteEntry(denomination = NoteDenomination.BDT_10, bundleCount = 5, bundleSize = 1)
        val maxEntry = NoteEntry(denomination = NoteDenomination.BDT_10, bundleCount = 2, bundleSize = 1000)
        assertEquals(5L, minEntry.totalNotes)
        assertEquals(2000L, maxEntry.totalNotes)
    }

    @Test
    fun preventsIntOverflowOnMaximumBounds() {
        val entry = NoteEntry(
            denomination = NoteDenomination.BDT_1000,
            looseCount = InputLimits.MAX_NOTE_COUNT,
            bundleCount = InputLimits.MAX_NOTE_COUNT,
            bundleSize = InputLimits.MAX_BUNDLE_SIZE
        )
        assertEquals(1_000_998_999L, entry.totalNotes)
        assertEquals(1_000_998_999_000L, entry.subtotal)
        assertTrue(entry.subtotal <= InputLimits.MAX_TARGET_AMOUNT)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeLooseCount() {
        NoteEntry(denomination = NoteDenomination.BDT_100, looseCount = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsLooseCountAboveMax() {
        NoteEntry(denomination = NoteDenomination.BDT_100, looseCount = InputLimits.MAX_NOTE_COUNT + 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeBundleCount() {
        NoteEntry(denomination = NoteDenomination.BDT_100, bundleCount = -1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBundleCountAboveMax() {
        NoteEntry(denomination = NoteDenomination.BDT_100, bundleCount = InputLimits.MAX_NOTE_COUNT + 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBundleSizeBelowMin() {
        NoteEntry(denomination = NoteDenomination.BDT_100, bundleSize = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsBundleSizeAboveMax() {
        NoteEntry(denomination = NoteDenomination.BDT_100, bundleSize = InputLimits.MAX_BUNDLE_SIZE + 1)
    }

    @Test
    fun denominationListContainsOnlyNineBdtNotesWithValidUniqueColors() {
        val expectedValues = listOf(1000, 500, 200, 100, 50, 20, 10, 5, 2)
        assertEquals(expectedValues, NoteDenomination.entries.map { it.value })
        val hexRegex = Regex("^#[0-9A-Fa-f]{6}$")
        assertTrue(NoteDenomination.entries.all { hexRegex.matches(it.colorHex) })
        assertEquals(NoteDenomination.entries.size, NoteDenomination.entries.map { it.colorHex }.toSet().size)
    }

    @Test
    fun fromValueMatchesAllNineNotesAndRejectsInvalidValues() {
        for (denom in NoteDenomination.entries) {
            assertEquals(denom, NoteDenomination.fromValue(denom.value))
        }
        assertNull(NoteDenomination.fromValue(1))
        assertNull(NoteDenomination.fromValue(0))
        assertNull(NoteDenomination.fromValue(25))
        assertNull(NoteDenomination.fromValue(-100))
    }

    @Test
    fun appSettingsDefaultsAreExpected() {
        val settings = AppSettings()
        assertEquals(Language.BN, settings.language)
        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
        assertEquals(InputLimits.DEFAULT_BUNDLE_SIZE, settings.defaultBundleSize)
        assertTrue(settings.useBengaliNumerals)
    }

    @Test(expected = IllegalArgumentException::class)
    fun appSettingsRejectsBundleSizeZero() {
        AppSettings(defaultBundleSize = 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun appSettingsRejectsBundleSizeAboveMax() {
        AppSettings(defaultBundleSize = InputLimits.MAX_BUNDLE_SIZE + 1)
    }

    @Test
    fun targetVarianceAcceptsPositiveAmounts() {
        assertEquals(500L, TargetVariance.Surplus(500L).amount)
        assertEquals(250L, TargetVariance.Shortage(250L).amount)
    }

    @Test(expected = IllegalArgumentException::class)
    fun surplusRejectsZeroAmount() {
        TargetVariance.Surplus(0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun surplusRejectsNegativeAmount() {
        TargetVariance.Surplus(-1L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun shortageRejectsZeroAmount() {
        TargetVariance.Shortage(0L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun shortageRejectsNegativeAmount() {
        TargetVariance.Shortage(-10L)
    }

    @Test
    fun cashSessionAllowsNullAndZeroTarget() {
        val nullTarget = CashSession(
            title = null,
            createdAt = 100L,
            entries = emptyList(),
            totalNotes = 0L,
            grandTotal = 0L,
            targetAmount = null
        )
        val zeroTarget = nullTarget.copy(targetAmount = 0L)
        assertNull(nullTarget.targetAmount)
        assertEquals(0L, zeroTarget.targetAmount)
    }

    @Test(expected = IllegalArgumentException::class)
    fun cashSessionRejectsNegativeTarget() {
        CashSession(
            title = "Night",
            createdAt = 100L,
            entries = emptyList(),
            totalNotes = 0L,
            grandTotal = 0L,
            targetAmount = -1L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun cashSessionRejectsNegativeTotalNotes() {
        CashSession(
            title = "Night",
            createdAt = 100L,
            entries = emptyList(),
            totalNotes = -1L,
            grandTotal = 0L,
            targetAmount = null
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun cashSessionRejectsNegativeGrandTotal() {
        CashSession(
            title = "Night",
            createdAt = 100L,
            entries = emptyList(),
            totalNotes = 0L,
            grandTotal = -1L,
            targetAmount = null
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculationSummaryRejectsNegativeTotalNotes() {
        CalculationSummary(
            entries = emptyList(),
            totalNotes = -1L,
            grandTotal = 0L,
            targetVariance = TargetVariance.None
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculationSummaryRejectsNegativeGrandTotal() {
        CalculationSummary(
            entries = emptyList(),
            totalNotes = 0L,
            grandTotal = -5L,
            targetVariance = TargetVariance.None
        )
    }
}
