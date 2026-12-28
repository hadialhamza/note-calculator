package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SummaryCardDataTest {
    private val engine = CashCalculationEngine()
    private val fixedEpoch = Instant.parse("2026-12-29T10:30:00Z").toEpochMilli()
    private val dhakaZone = ZoneId.of("Asia/Dhaka")

    @Test
    fun buildsEnglishCardDataWithAllFieldsPopulated() {
        val entries = listOf(
            NoteEntry(NoteDenomination.BDT_1000, looseCount = 2, bundleCount = 1, bundleSize = 25),
            NoteEntry(NoteDenomination.BDT_500, looseCount = 0),
            NoteEntry(NoteDenomination.BDT_200, looseCount = 2),
            NoteEntry(NoteDenomination.BDT_100, bundleCount = 1, bundleSize = 50)
        )
        val card = SummaryCardDataBuilder.build(
            summary = engine.calculate(entries, targetAmount = 32_400L),
            title = "  Night Closing  ",
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        assertEquals("Note Calculator", card.appTitle)
        assertEquals("Night Closing", card.sessionTitle)
        assertEquals("29 Dec 2026, 10:30 AM", card.timestampLabel)
        assertEquals("Grand Total", card.totalLabel)
        assertEquals("৳32,400", card.grandTotalLabel)
        assertEquals("Thirty-two thousand four hundred Taka only", card.amountInWords)
        assertEquals("Total Notes: 79", card.totalNotesLabel)
        assertEquals(3, card.rows.size)
        assertEquals("৳1,000", card.rows[0].denominationLabel)
        assertEquals(NoteDenomination.BDT_1000.colorHex, card.rows[0].colorHex)
        assertEquals("1×25+2 (27)", card.rows[0].countExpression)
        assertEquals("৳27,000", card.rows[0].subtotalLabel)
        assertEquals("2", card.rows[1].countExpression)
        assertEquals("1×50 (50)", card.rows[2].countExpression)
        assertNull(card.emptyMessage)
        assertEquals(SummaryVarianceKind.MATCH, card.varianceKind)
        assertEquals("Target: Exact match", card.varianceLabel)
        assertEquals("Note Calculator • Offline Cash Counter", card.footerLabel)
    }

    @Test
    fun buildsBanglaAndEnglishEmptyCardStates() {
        val bnCard = SummaryCardDataBuilder.build(
            summary = engine.calculate(engine.defaultEntries(), targetAmount = null),
            title = "   ",
            createdAtEpochMillis = fixedEpoch,
            language = Language.BN,
            useBengaliNumerals = true,
            zoneId = dhakaZone
        )
        val enCard = SummaryCardDataBuilder.build(
            summary = engine.calculate(engine.defaultEntries(), targetAmount = null),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        assertEquals("নোট ক্যালকুলেটর", bnCard.appTitle)
        assertNull(bnCard.sessionTitle)
        assertEquals("২৯ ডিসেম্বর ২০২৬, বিকাল ০৪:৩০", bnCard.timestampLabel)
        assertEquals("৳০", bnCard.grandTotalLabel)
        assertEquals("কোনো নোট যোগ করা হয়নি", bnCard.emptyMessage)
        assertEquals("নোট ক্যালকুলেটর • অফলাইন ক্যাশ কাউন্টার", bnCard.footerLabel)
        assertNull(bnCard.varianceKind)
        assertNull(bnCard.varianceLabel)
        assertEquals("No notes entered", enCard.emptyMessage)
    }

    @Test
    fun mapsSurplusAndShortageVarianceKinds() {
        val base = listOf(NoteEntry(NoteDenomination.BDT_100, looseCount = 5))
        val surplus = SummaryCardDataBuilder.build(
            summary = engine.calculate(base, targetAmount = 400L),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.EN,
            useBengaliNumerals = false,
            zoneId = ZoneOffset.UTC
        )
        val shortage = SummaryCardDataBuilder.build(
            summary = engine.calculate(base, targetAmount = 600L),
            title = null,
            createdAtEpochMillis = fixedEpoch,
            language = Language.BN,
            useBengaliNumerals = true,
            zoneId = ZoneOffset.UTC
        )
        assertEquals(SummaryVarianceKind.SURPLUS, surplus.varianceKind)
        assertEquals("Surplus: +৳100", surplus.varianceLabel)
        assertEquals(SummaryVarianceKind.SHORTAGE, shortage.varianceKind)
        assertEquals("কম: -৳১০০", shortage.varianceLabel)
    }
}
