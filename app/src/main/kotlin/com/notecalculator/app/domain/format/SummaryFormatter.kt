package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.model.CalculationSummary
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteEntry
import java.time.ZoneId

/**
 * Formats a [CalculationSummary] as clean plain text for clipboard copy actions.
 */
object SummaryFormatter {
    private const val DIVIDER = "────────────────────────"

    fun formatPlainText(
        summary: CalculationSummary,
        title: String?,
        createdAtEpochMillis: Long,
        language: Language,
        useBengaliNumerals: Boolean,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String = buildString {
        appendLine(SummaryFormattingSupport.appTitle(language))
        SummaryFormattingSupport.normalizeTitle(title)?.let(::appendLine)
        appendLine(SummaryFormattingSupport.formatTimestamp(createdAtEpochMillis, zoneId, language, useBengaliNumerals))
        appendLine(DIVIDER)

        val activeEntries = SummaryFormattingSupport.activeEntries(summary)
        if (activeEntries.isEmpty()) {
            appendLine(SummaryFormattingSupport.emptyMessage(language))
        } else {
            activeEntries.forEach { entry -> appendLine(formatEntryLine(entry, useBengaliNumerals)) }
        }

        appendLine(DIVIDER)
        val total = NumeralFormatter.formatTaka(summary.grandTotal, useBengaliNumerals)
        appendLine("${SummaryFormattingSupport.totalLabel(language)}: $total")
        appendLine(SummaryFormattingSupport.totalNotesLabel(summary.totalNotes, language, useBengaliNumerals))
        appendLine(NumberToWordsConverter.convert(summary.grandTotal, language))
        SummaryFormattingSupport.formatVarianceLabel(summary.targetVariance, language, useBengaliNumerals)
            ?.let(::appendLine)
    }.trimEnd()

    private fun formatEntryLine(entry: NoteEntry, useBengaliNumerals: Boolean): String {
        val denom = NumeralFormatter.formatTaka(entry.denomination.value.toLong(), useBengaliNumerals)
        val expr = SummaryFormattingSupport.formatCountExpression(entry, useBengaliNumerals)
        val subtotal = NumeralFormatter.formatTaka(entry.subtotal, useBengaliNumerals)
        return "$denom × $expr = $subtotal"
    }
}
