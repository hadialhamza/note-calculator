package com.notecalculator.app.domain.validation

/**
 * Pure Kotlin input sanitizer supporting both ASCII and Bengali digits.
 */
object InputSanitizer {
    private const val BENGALI_ZERO = '\u09E6'
    private const val BENGALI_NINE = '\u09EF'
    private const val ASCII_ZERO = '0'
    private const val ASCII_NINE = '9'

    /**
     * Converts Bengali digits (`০`–`৯`) to ASCII (`0`–`9`) and strips all non-digit characters.
     */
    fun normalizeDigits(raw: String): String = buildString(raw.length) {
        for (ch in raw) {
            when {
                ch in ASCII_ZERO..ASCII_NINE -> append(ch)
                ch in BENGALI_ZERO..BENGALI_NINE -> append(ASCII_ZERO + (ch - BENGALI_ZERO))
            }
        }
    }

    /**
     * Returns a cleaned digit string capped at [InputLimits.MAX_COUNT_DIGITS] characters.
     * Preserves an empty string when no digits are present or input is explicitly negative;
     * collapses all-zero input to `"0"`.
     */
    fun sanitizeNoteCountText(raw: String): String {
        if (raw.trimStart().startsWith('-')) return ""
        return sanitizeDigits(raw, InputLimits.MAX_COUNT_DIGITS).orEmpty()
    }

    /**
     * Parses a sanitized note count (`0..999_999`), returning `0` when [raw] has no valid digits.
     */
    fun sanitizeNoteCount(raw: String): Int = sanitizeNoteCountText(raw).toIntOrNull() ?: 0

    /**
     * Parses a bundle size strictly within `1..1000`, returning `null` if blank, negative,
     * or out of range.
     */
    fun sanitizeBundleSize(raw: String): Int? {
        if (raw.trimStart().startsWith('-')) return null
        val digits = normalizeDigits(raw).trimStart(ASCII_ZERO)
        val parsed = digits.takeIf { it.isNotEmpty() }?.toIntOrNull()
        return parsed?.takeIf { it in InputLimits.MIN_BUNDLE_SIZE..InputLimits.MAX_BUNDLE_SIZE }
    }

    /**
     * Parses an optional target cash amount capped at [InputLimits.MAX_TARGET_AMOUNT].
     * Explicitly rejects negative prefixes (`null`) and truncates decimal fractions (e.g. `.50`).
     * Returns `null` when [raw] contains no digits.
     */
    fun sanitizeTargetAmount(raw: String): Long? {
        val trimmed = raw.trimStart()
        if (trimmed.startsWith('-')) return null
        val integerPart = trimmed.substringBefore('.')
        return sanitizeDigits(integerPart, InputLimits.MAX_TARGET_DIGITS)
            ?.toLongOrNull()
            ?.coerceAtMost(InputLimits.MAX_TARGET_AMOUNT)
    }

    /**
     * Clamps a note count (e.g. from stepper `+` / `-`) to `0..999_999`.
     */
    fun clampNoteCount(value: Int): Int = value.coerceIn(0, InputLimits.MAX_NOTE_COUNT)

    private fun sanitizeDigits(raw: String, maxDigits: Int): String? {
        val digits = normalizeDigits(raw)
        if (digits.isEmpty()) return null
        val trimmed = digits.trimStart(ASCII_ZERO)
        return if (trimmed.isEmpty()) "0" else trimmed.take(maxDigits)
    }
}
