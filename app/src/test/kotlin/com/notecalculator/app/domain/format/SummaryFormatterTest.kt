package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SummaryFormatterTest {
    private val engine = CashCalculationEngine()
    private val fixedEpoch = Instant.parse("2026-12-29T10:30:00Z").toEpochMilli()
    private val dhakaZone = ZoneId.of("Asia/Dhaka")

    @Test
    fun formatsEnglishSummaryWithTrimmedTitleAndSurplus() {
        val entries = listOf(
            NoteEntry(NoteDenomination.BDT_1000, looseCount = 2, bundleCount = 1, bundleSize = 25),
            NoteEntry(NoteDenomination.BDT_500, looseCount = 0),
            NoteEntry(NoteDenomination.BDT_200, looseCount = 2)
        )
        val summary = engine.calculate(entries, targetAmount = 27_000L)
        val text = SummaryFormatter.formatPlainText(
            summary = summary,
            title = "  Shop Cash - Night  ",
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        assertTrue(text.contains("Note Calculator"))
        assertTrue(text.contains("\nShop Cash - Night\n"))
        assertTrue(text.contains("29 Dec 2026, 10:30 AM"))
        assertTrue(text.contains("৳1,000 × 1×25+2 (27) = ৳27,000"))
        assertFalse(text.contains("৳500"))
        assertTrue(text.contains("৳200 × 2 = ৳400"))
        assertTrue(text.contains("Grand Total: ৳27,400"))
        assertTrue(text.contains("Total Notes: 29"))
        assertTrue(text.contains("Twenty-seven thousand four hundred Taka only"))
        assertTrue(text.contains("Surplus: +৳400"))
    }

    @Test
    fun formatsBanglaSummaryWithLocalizedTimestampAndShortage() {
        val entries = listOf(NoteEntry(NoteDenomination.BDT_500, bundleCount = 1, bundleSize = 100))
        val summary = engine.calculate(entries, targetAmount = 50_500L)
        val text = SummaryFormatter.formatPlainText(
            summary = summary,
            title = "   ",
            createdAtEpochMillis = fixedEpoch,
            language = Language.BN,
            useBengaliNumerals = true,
            zoneId = dhakaZone
        )
        assertTrue(text.contains("নোট ক্যালকুলেটর"))
        assertTrue(text.contains("২৯ ডিসেম্বর ২০২৬, বিকাল ০৪:৩০"))
        assertFalse(text.contains("Dec"))
        assertFalse(text.contains("PM"))
        assertTrue(text.contains("৳৫০০ × ১×১০০ (১০০) = ৳৫০,০০০"))
        assertTrue(text.contains("সর্বমোট: ৳৫০,০০০"))
        assertTrue(text.contains("মোট নোট: ১০০"))
        assertTrue(text.contains("পঞ্চাশ হাজার টাকা মাত্র"))
        assertTrue(text.contains("কম: -৳৫০০"))
    }

    @Test
    fun formatsBanglaExactMatchSurplusAndEnglishShortageAndNone() {
        val entries = listOf(NoteEntry(NoteDenomination.BDT_100, looseCount = 5))
        val bnMatch = SummaryFormatter.formatPlainText(
            summary = engine.calculate(entries, 500L),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.BN,
            useBengaliNumerals = true,
            zoneId = ZoneOffset.UTC
        )
        val bnSurplus = SummaryFormatter.formatPlainText(
            summary = engine.calculate(entries, 400L),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.BN,
            useBengaliNumerals = true,
            zoneId = ZoneOffset.UTC
        )
        val enShortage = SummaryFormatter.formatPlainText(
            summary = engine.calculate(entries, 600L),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        val enNone = SummaryFormatter.formatPlainText(
            summary = engine.calculate(entries, null),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        assertTrue(bnMatch.contains("টার্গেট: মিলেছে"))
        assertTrue(bnSurplus.contains("অতিরিক্ত: +৳১০০"))
        assertTrue(enShortage.contains("Shortage: -৳100"))
        assertFalse(enNone.contains("Target:"))
        assertFalse(enNone.contains("Surplus:"))
        assertFalse(enNone.contains("Shortage:"))
    }

    @Test
    fun formatsEmptySummaryGracefully() {
        val summary = engine.calculate(engine.defaultEntries(), targetAmount = 0L)
        val text = SummaryFormatter.formatPlainText(
            summary = summary,
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        assertTrue(text.contains("No notes entered"))
        assertTrue(text.contains("Target: Exact match"))
    }
}
