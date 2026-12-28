package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.model.CalculationSummary
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.model.TargetVariance
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Shared localized labels and formatting helpers for both plain-text summaries
 * and shareable image-card payloads.
 */
internal object SummaryFormattingSupport {
    private const val NOON_HOUR = 12
    private const val MORNING_START = 5
    private const val AFTERNOON_START = 15
    private const val EVENING_START = 18
    private const val NIGHT_START = 20

    private val englishTimestampFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.US)

    private val banglaMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun appTitle(language: Language): String = if (language == Language.BN) "নোট ক্যালকুলেটর" else "Note Calculator"

    fun totalLabel(language: Language): String = if (language == Language.BN) "সর্বমোট" else "Grand Total"

    fun totalNotesLabel(totalNotes: Long, language: Language, useBengaliNumerals: Boolean): String {
        val count = NumeralFormatter.formatCount(totalNotes, useBengaliNumerals)
        return if (language == Language.BN) "মোট নোট: $count" else "Total Notes: $count"
    }

    fun emptyMessage(language: Language): String =
        if (language == Language.BN) "কোনো নোট যোগ করা হয়নি" else "No notes entered"

    fun normalizeTitle(title: String?): String? = title?.trim()?.takeIf(String::isNotEmpty)

    fun activeEntries(summary: CalculationSummary): List<NoteEntry> = summary.entries.filter { it.totalNotes > 0L }

    fun formatTimestamp(epochMillis: Long, zoneId: ZoneId, language: Language, useBengaliNumerals: Boolean): String {
        val zoned = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        val raw = when (language) {
            Language.EN -> zoned.format(englishTimestampFormatter)
            Language.BN -> {
                val day = zoned.dayOfMonth.toString().padStart(2, '0')
                val month = banglaMonths[zoned.monthValue - 1]
                val hour12 = when (val h = zoned.hour % NOON_HOUR) {
                    0 -> NOON_HOUR
                    else -> h
                }.toString().padStart(2, '0')
                val minute = zoned.minute.toString().padStart(2, '0')
                val period = banglaDayPeriod(zoned.hour)
                "$day $month ${zoned.year}, $period $hour12:$minute"
            }
        }
        return NumeralFormatter.toLocalizedDigits(raw, useBengaliNumerals)
    }

    fun formatCountExpression(entry: NoteEntry, useBengaliNumerals: Boolean): String {
        val loose = NumeralFormatter.formatCount(entry.looseCount.toLong(), useBengaliNumerals)
        if (entry.bundleCount == 0) return loose
        val bundles = NumeralFormatter.formatCount(entry.bundleCount.toLong(), useBengaliNumerals)
        val size = NumeralFormatter.formatCount(entry.bundleSize.toLong(), useBengaliNumerals)
        val total = NumeralFormatter.formatCount(entry.totalNotes, useBengaliNumerals)
        return if (entry.looseCount == 0) {
            "$bundles×$size ($total)"
        } else {
            "$bundles×$size+$loose ($total)"
        }
    }

    fun formatVarianceLabel(variance: TargetVariance, language: Language, useBengaliNumerals: Boolean): String? =
        when (variance) {
            TargetVariance.None -> null
            TargetVariance.ExactMatch -> {
                if (language == Language.BN) "টার্গেট: মিলেছে" else "Target: Exact match"
            }
            is TargetVariance.Surplus -> {
                val amount = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
                if (language == Language.BN) "অতিরিক্ত: +$amount" else "Surplus: +$amount"
            }
            is TargetVariance.Shortage -> {
                val amount = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
                if (language == Language.BN) "কম: -$amount" else "Shortage: -$amount"
            }
        }

    private fun banglaDayPeriod(hour24: Int): String = when (hour24) {
        in MORNING_START until NOON_HOUR -> "সকাল"
        in NOON_HOUR until AFTERNOON_START -> "দুপুর"
        in AFTERNOON_START until EVENING_START -> "বিকাল"
        in EVENING_START until NIGHT_START -> "সন্ধ্যা"
        else -> "রাত"
    }
}
