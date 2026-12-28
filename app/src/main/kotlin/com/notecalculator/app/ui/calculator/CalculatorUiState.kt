package com.notecalculator.app.ui.calculator

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CalculationSummary
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.model.TargetVariance

enum class CalculatorFeedback {
    SAVED,
    SAVE_FAILED,
    COPIED,
    SHARE_FAILED
}

data class CalculatorUiState(
    val entries: List<NoteEntry> = emptyList(),
    val bundleModeEnabled: Boolean = false,
    val targetAmount: Long? = null,
    val activeTitle: String? = null,
    val settings: AppSettings = AppSettings(),
    val totalNotes: Long = 0L,
    val grandTotal: Long = 0L,
    val targetVariance: TargetVariance = TargetVariance.None,
    val amountInWords: String = "",
    val feedback: CalculatorFeedback? = null
) {
    val summary: CalculationSummary
        get() = CalculationSummary(
            entries = entries,
            totalNotes = totalNotes,
            grandTotal = grandTotal,
            targetVariance = targetVariance
        )

    val hasAnyNotes: Boolean
        get() = totalNotes > 0L
}
