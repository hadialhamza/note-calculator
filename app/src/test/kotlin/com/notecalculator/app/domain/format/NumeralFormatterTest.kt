package com.notecalculator.app.domain.format

import org.junit.Assert.assertEquals
import org.junit.Test

class NumeralFormatterTest {
    @Test
    fun formatsSouthAsianGroupingInEnglishAndBengali() {
        assertEquals("0", NumeralFormatter.formatAmount(0L, useBengaliNumerals = false))
        assertEquals("০", NumeralFormatter.formatAmount(0L, useBengaliNumerals = true))
        assertEquals("999", NumeralFormatter.formatAmount(999L, useBengaliNumerals = false))
        assertEquals("1,000", NumeralFormatter.formatAmount(1_000L, useBengaliNumerals = false))
        assertEquals("99,999", NumeralFormatter.formatAmount(99_999L, useBengaliNumerals = false))
        assertEquals("1,00,000", NumeralFormatter.formatAmount(100_000L, useBengaliNumerals = false))
        assertEquals("১,০০,০০০", NumeralFormatter.formatAmount(100_000L, useBengaliNumerals = true))
        assertEquals("1,23,45,67,890", NumeralFormatter.formatAmount(1_234_567_890L, useBengaliNumerals = false))
        assertEquals("১,২৩,৪৫,৬৭,৮৯০", NumeralFormatter.formatAmount(1_234_567_890L, useBengaliNumerals = true))
    }

    @Test
    fun formatsNegativeZeroCountAndTakaValues() {
        assertEquals("-1,00,000", NumeralFormatter.formatAmount(-100_000L, useBengaliNumerals = false))
        assertEquals("৳0", NumeralFormatter.formatTaka(0L, useBengaliNumerals = false))
        assertEquals("৳০", NumeralFormatter.formatTaka(-0L, useBengaliNumerals = true))
        assertEquals("৳27,400", NumeralFormatter.formatTaka(27_400L, useBengaliNumerals = false))
        assertEquals("৳২৭,৪০০", NumeralFormatter.formatTaka(27_400L, useBengaliNumerals = true))
        assertEquals("-৳৫০০", NumeralFormatter.formatTaka(-500L, useBengaliNumerals = true))
        assertEquals("১,২৫০", NumeralFormatter.formatCount(1_250L, useBengaliNumerals = true))
    }

    @Test
    fun handlesLongMinAndMaxValuesInBothScripts() {
        assertEquals(
            "-92,23,37,20,36,85,47,75,808",
            NumeralFormatter.formatAmount(Long.MIN_VALUE, useBengaliNumerals = false)
        )
        assertEquals(
            "-৯২,২৩,৩৭,২০,৩৬,৮৫,৪৭,৭৫,৮০৮",
            NumeralFormatter.formatAmount(Long.MIN_VALUE, useBengaliNumerals = true)
        )
        assertEquals(
            "-৳92,23,37,20,36,85,47,75,808",
            NumeralFormatter.formatTaka(Long.MIN_VALUE, useBengaliNumerals = false)
        )
        assertEquals(
            "-৳৯২,২৩,৩৭,২০,৩৬,৮৫,৪৭,৭৫,৮০৮",
            NumeralFormatter.formatTaka(Long.MIN_VALUE, useBengaliNumerals = true)
        )
        assertEquals(
            "92,23,37,20,36,85,47,75,807",
            NumeralFormatter.formatAmount(Long.MAX_VALUE, useBengaliNumerals = false)
        )
        assertEquals(
            "৯২,২৩,৩৭,২০,৩৬,৮৫,৪৭,৭৫,৮০৭",
            NumeralFormatter.formatAmount(Long.MAX_VALUE, useBengaliNumerals = true)
        )
    }

    @Test
    fun toLocalizedDigitsPreservesNonDigitCharacters() {
        assertEquals("১২×১০০+৫ (১২০৫)", NumeralFormatter.toLocalizedDigits("12×100+5 (1205)", true))
        assertEquals("12×100+5 (1205)", NumeralFormatter.toLocalizedDigits("12×100+5 (1205)", false))
    }
}
