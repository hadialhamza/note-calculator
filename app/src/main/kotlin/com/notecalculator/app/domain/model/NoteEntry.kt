package com.notecalculator.app.domain.model

import com.notecalculator.app.domain.validation.InputLimits

/**
 * Single denomination entry holding loose notes, bundles, and bundle size.
 * All derived counts and monetary subtotals use overflow-safe [Long] arithmetic.
 */
data class NoteEntry(
    val denomination: NoteDenomination,
    val looseCount: Int = 0,
    val bundleCount: Int = 0,
    val bundleSize: Int = InputLimits.DEFAULT_BUNDLE_SIZE
) {
    init {
        require(looseCount in 0..InputLimits.MAX_NOTE_COUNT) {
            "looseCount must be in 0..${InputLimits.MAX_NOTE_COUNT}, got $looseCount"
        }
        require(bundleCount in 0..InputLimits.MAX_NOTE_COUNT) {
            "bundleCount must be in 0..${InputLimits.MAX_NOTE_COUNT}, got $bundleCount"
        }
        require(bundleSize in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE) {
            "bundleSize must be in ${InputLimits.MIN_BUNDLE_SIZE}..${InputLimits.MAX_BUNDLE_SIZE}, got $bundleSize"
        }
    }

    val totalNotes: Long
        get() = (bundleCount.toLong() * bundleSize.toLong()) + looseCount.toLong()

    val subtotal: Long
        get() = denomination.value.toLong() * totalNotes
}
