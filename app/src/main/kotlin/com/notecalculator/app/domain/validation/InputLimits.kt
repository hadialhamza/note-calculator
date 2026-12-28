package com.notecalculator.app.domain.validation

/**
 * Domain-level input and arithmetic bounds shared across validation, UI, and persistence.
 */
object InputLimits {
    const val MAX_COUNT_DIGITS = 6
    const val MAX_NOTE_COUNT = 999_999
    const val MIN_BUNDLE_SIZE = 1
    const val MAX_BUNDLE_SIZE = 1_000
    const val DEFAULT_BUNDLE_SIZE = 100
    const val MAX_TARGET_DIGITS = 13
    const val MAX_TARGET_AMOUNT = 9_999_999_999_999L
}
