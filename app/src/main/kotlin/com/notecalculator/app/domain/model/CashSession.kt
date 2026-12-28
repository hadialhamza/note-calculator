package com.notecalculator.app.domain.model

/**
 * Saved cash calculation history record.
 * Aggregate consistency between [entries], [totalNotes], and [grandTotal] is guaranteed
 * by `CashCalculationEngine` and persistence mappers.
 */
data class CashSession(
    val id: Long = 0L,
    val title: String?,
    val createdAt: Long,
    val entries: List<NoteEntry>,
    val totalNotes: Long,
    val grandTotal: Long,
    val targetAmount: Long?
) {
    init {
        require(totalNotes >= 0L) { "totalNotes cannot be negative, got $totalNotes" }
        require(grandTotal >= 0L) { "grandTotal cannot be negative, got $grandTotal" }
        require(targetAmount == null || targetAmount >= 0L) {
            "targetAmount cannot be negative, got $targetAmount"
        }
    }
}
