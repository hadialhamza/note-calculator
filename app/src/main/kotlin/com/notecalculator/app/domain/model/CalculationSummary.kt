package com.notecalculator.app.domain.model

/**
 * Aggregated result of evaluating all note entries against an optional target amount.
 * Aggregate consistency between [entries], [totalNotes], and [grandTotal] is guaranteed
 * by `CashCalculationEngine`.
 */
data class CalculationSummary(
    val entries: List<NoteEntry>,
    val totalNotes: Long,
    val grandTotal: Long,
    val targetVariance: TargetVariance
) {
    init {
        require(totalNotes >= 0L) { "totalNotes cannot be negative, got $totalNotes" }
        require(grandTotal >= 0L) { "grandTotal cannot be negative, got $grandTotal" }
    }
}
