package com.notecalculator.app.domain.format

import kotlin.math.abs

/**
 * Locale-independent South Asian (`##,##,###`) number grouping and Bengali/ASCII digit formatter.
 */
object NumeralFormatter {
    private const val BENGALI_ZERO = '\u09E6'
    private const val ASCII_ZERO = '0'
    private const val ASCII_NINE = '9'
    private const val THOUSAND_GROUP = 3
    private const val PAIR_GROUP = 2
    private const val TAKA_SYMBOL = "৳"
    private const val LONG_MIN_ABS_DIGITS = "9223372036854775808"

    fun formatAmount(amount: Long, useBengaliNumerals: Boolean): String {
        val grouped = groupUnsignedSouthAsian(amount)
        val signed = if (amount < 0L) "-$grouped" else grouped
        return toLocalizedDigits(signed, useBengaliNumerals)
    }

    fun formatTaka(amount: Long, useBengaliNumerals: Boolean): String {
        val prefix = if (amount < 0L) "-$TAKA_SYMBOL" else TAKA_SYMBOL
        val grouped = groupUnsignedSouthAsian(amount)
        return prefix + toLocalizedDigits(grouped, useBengaliNumerals)
    }

    fun formatCount(count: Long, useBengaliNumerals: Boolean): String = formatAmount(count, useBengaliNumerals)

    fun toLocalizedDigits(raw: String, useBengaliNumerals: Boolean): String {
        if (!useBengaliNumerals) return raw
        return buildString(raw.length) {
            for (ch in raw) {
                if (ch in ASCII_ZERO..ASCII_NINE) {
                    append(BENGALI_ZERO + (ch - ASCII_ZERO))
                } else {
                    append(ch)
                }
            }
        }
    }

    private fun groupUnsignedSouthAsian(value: Long): String {
        val rawDigits = if (value == Long.MIN_VALUE) LONG_MIN_ABS_DIGITS else abs(value).toString()
        if (rawDigits.length <= THOUSAND_GROUP) return rawDigits
        val tail = rawDigits.takeLast(THOUSAND_GROUP)
        val remaining = rawDigits.dropLast(THOUSAND_GROUP)
        val headGroups = remaining.reversed().chunked(PAIR_GROUP).reversed().map(String::reversed)
        return headGroups.joinToString(",") + "," + tail
    }
}
