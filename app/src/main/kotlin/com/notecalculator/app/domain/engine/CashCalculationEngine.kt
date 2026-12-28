package com.notecalculator.app.domain.engine

import com.notecalculator.app.domain.model.CalculationSummary
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.validation.InputLimits

/**
 * Pure Kotlin calculation engine aggregating per-denomination totals using exact [Long] arithmetic.
 */
class CashCalculationEngine {
    fun defaultEntries(bundleSize: Int = InputLimits.DEFAULT_BUNDLE_SIZE): List<NoteEntry> {
        require(bundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE) {
            "bundleSize must be in ${InputLimits.MIN_BUNDLE_SIZE}..${InputLimits.MAX_BUNDLE_SIZE}, got $bundleSize"
        }
        return NoteDenomination.entries.map { denomination ->
            NoteEntry(denomination = denomination, bundleSize = bundleSize)
        }
    }

    fun calculate(entries: List<NoteEntry>, targetAmount: Long? = null): CalculationSummary {
        require(entries.distinctBy(NoteEntry::denomination).size == entries.size) {
            "entries must not contain duplicate denominations"
        }
        var totalNotes = 0L
        var grandTotal = 0L
        for (entry in entries) {
            totalNotes = Math.addExact(totalNotes, entry.totalNotes)
            grandTotal = Math.addExact(grandTotal, entry.subtotal)
        }
        val variance = TargetVarianceCalculator.calculate(grandTotal, targetAmount)
        return CalculationSummary(
            entries = entries,
            totalNotes = totalNotes,
            grandTotal = grandTotal,
            targetVariance = variance
        )
    }
}
