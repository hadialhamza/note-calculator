package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.model.CalculationSummary
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.TargetVariance
import java.time.ZoneId

/**
 * Pure Kotlin presentation payload consumed by the Android Canvas image-card renderer.
 */
data class SummaryCardData(
    val appTitle: String,
    val sessionTitle: String?,
    val timestampLabel: String,
    val totalLabel: String,
    val grandTotalLabel: String,
    val amountInWords: String,
    val totalNotesLabel: String,
    val rows: List<SummaryCardRow>,
    val emptyMessage: String?,
    val varianceLabel: String?,
    val varianceKind: SummaryVarianceKind?,
    val footerLabel: String
)

enum class SummaryVarianceKind {
    MATCH,
    SURPLUS,
    SHORTAGE
}

data class SummaryCardRow(
    val denominationLabel: String,
    val colorHex: String,
    val countExpression: String,
    val subtotalLabel: String
)

object SummaryCardDataBuilder {
    fun build(
        summary: CalculationSummary,
        title: String?,
        createdAtEpochMillis: Long,
        language: Language,
        useBengaliNumerals: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): SummaryCardData {
        val activeRows = SummaryFormattingSupport.activeEntries(summary).map { entry ->
            SummaryCardRow(
                denominationLabel = NumeralFormatter.formatTaka(entry.denomination.value.toLong(), useBengaliNumerals),
                colorHex = entry.denomination.colorHex,
                countExpression = SummaryFormattingSupport.formatCountExpression(entry, useBengaliNumerals),
                subtotalLabel = NumeralFormatter.formatTaka(entry.subtotal, useBengaliNumerals)
            )
        }
        val footer = if (language == Language.BN) {
            "নোট ক্যালকুলেটর • অফলাইন ক্যাশ কাউন্টার"
        } else {
            "Note Calculator • Offline Cash Counter"
        }
        return SummaryCardData(
            appTitle = SummaryFormattingSupport.appTitle(language),
            sessionTitle = SummaryFormattingSupport.normalizeTitle(title),
            timestampLabel = SummaryFormattingSupport.formatTimestamp(
                createdAtEpochMillis,
                zoneId,
                language,
                useBengaliNumerals
            ),
            totalLabel = SummaryFormattingSupport.totalLabel(language),
            grandTotalLabel = NumeralFormatter.formatTaka(summary.grandTotal, useBengaliNumerals),
            amountInWords = NumberToWordsConverter.convert(summary.grandTotal, language),
            totalNotesLabel = SummaryFormattingSupport.totalNotesLabel(
                summary.totalNotes,
                language,
                useBengaliNumerals
            ),
            rows = activeRows,
            emptyMessage = if (activeRows.isEmpty()) SummaryFormattingSupport.emptyMessage(language) else null,
            varianceLabel = SummaryFormattingSupport.formatVarianceLabel(
                summary.targetVariance,
                language,
                useBengaliNumerals
            ),
            varianceKind = summary.targetVariance.toKind(),
            footerLabel = footer
        )
    }

    private fun TargetVariance.toKind(): SummaryVarianceKind? = when (this) {
        TargetVariance.None -> null
        TargetVariance.ExactMatch -> SummaryVarianceKind.MATCH
        is TargetVariance.Surplus -> SummaryVarianceKind.SURPLUS
        is TargetVariance.Shortage -> SummaryVarianceKind.SHORTAGE
    }
}
