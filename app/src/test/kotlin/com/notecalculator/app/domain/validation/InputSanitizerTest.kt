package com.notecalculator.app.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InputSanitizerTest {
    @Test
    fun normalizeDigitsConvertsBengaliAndStripsSymbols() {
        assertEquals("1234567890", InputSanitizer.normalizeDigits("১২৩-৪৫৬,৭৮৯০৳ abc"))
        assertEquals("502", InputSanitizer.normalizeDigits("৫0২"))
        assertEquals("", InputSanitizer.normalizeDigits("abc৳- "))
    }

    @Test
    fun sanitizeNoteCountTextHandlesEmptyZerosNegativeAndMaxDigits() {
        assertEquals("", InputSanitizer.sanitizeNoteCountText(""))
        assertEquals("", InputSanitizer.sanitizeNoteCountText("abc"))
        assertEquals("", InputSanitizer.sanitizeNoteCountText("-50"))
        assertEquals("", InputSanitizer.sanitizeNoteCountText(" -5"))
        assertEquals("0", InputSanitizer.sanitizeNoteCountText("0000"))
        assertEquals("0", InputSanitizer.sanitizeNoteCountText("০০০"))
        assertEquals("42", InputSanitizer.sanitizeNoteCountText("0042"))
        assertEquals("123456", InputSanitizer.sanitizeNoteCountText("00001234567"))
        assertEquals("123456", InputSanitizer.sanitizeNoteCountText("123456789"))
        assertEquals("123456", InputSanitizer.sanitizeNoteCountText("০১২৩৪৫৬৭"))
    }

    @Test
    fun sanitizeNoteCountParsesOrDefaultsToZero() {
        assertEquals(0, InputSanitizer.sanitizeNoteCount(""))
        assertEquals(0, InputSanitizer.sanitizeNoteCount("xyz"))
        assertEquals(0, InputSanitizer.sanitizeNoteCount("-25"))
        assertEquals(25, InputSanitizer.sanitizeNoteCount("২৫"))
        assertEquals(999_999, InputSanitizer.sanitizeNoteCount("9999999"))
    }

    @Test
    fun sanitizeBundleSizeEnforcesBoundsAndHandlesLeadingZeros() {
        assertNull(InputSanitizer.sanitizeBundleSize(""))
        assertNull(InputSanitizer.sanitizeBundleSize("-100"))
        assertNull(InputSanitizer.sanitizeBundleSize("0"))
        assertNull(InputSanitizer.sanitizeBundleSize("০০"))
        assertEquals(1, InputSanitizer.sanitizeBundleSize("1"))
        assertEquals(1, InputSanitizer.sanitizeBundleSize("00001"))
        assertEquals(100, InputSanitizer.sanitizeBundleSize("১০০"))
        assertEquals(100, InputSanitizer.sanitizeBundleSize("00100"))
        assertEquals(100, InputSanitizer.sanitizeBundleSize("১0০"))
        assertEquals(1000, InputSanitizer.sanitizeBundleSize("001000"))
        assertNull(InputSanitizer.sanitizeBundleSize("1001"))
        assertNull(InputSanitizer.sanitizeBundleSize("999999999999"))
    }

    @Test
    fun sanitizeTargetAmountHandlesNullZeroDecimalsNegativeAndLargeValues() {
        assertNull(InputSanitizer.sanitizeTargetAmount(""))
        assertNull(InputSanitizer.sanitizeTargetAmount("৳ ,"))
        assertNull(InputSanitizer.sanitizeTargetAmount("-500"))
        assertNull(InputSanitizer.sanitizeTargetAmount(" -27,400"))
        assertEquals(0L, InputSanitizer.sanitizeTargetAmount("000"))
        assertEquals(27_400L, InputSanitizer.sanitizeTargetAmount("২৭,৪০০"))
        assertEquals(27_400L, InputSanitizer.sanitizeTargetAmount("27,400.00"))
        assertEquals(1_500L, InputSanitizer.sanitizeTargetAmount("1,500.50"))
        assertEquals(1_234_567_890_123L, InputSanitizer.sanitizeTargetAmount("000012345678901234"))
        assertEquals(InputLimits.MAX_TARGET_AMOUNT, InputSanitizer.sanitizeTargetAmount("9999999999999"))
        assertEquals(InputLimits.MAX_TARGET_AMOUNT, InputSanitizer.sanitizeTargetAmount("999999999999999"))
    }

    @Test
    fun clampNoteCountRestrictsToValidRange() {
        assertEquals(0, InputSanitizer.clampNoteCount(-10))
        assertEquals(0, InputSanitizer.clampNoteCount(0))
        assertEquals(50, InputSanitizer.clampNoteCount(50))
        assertEquals(InputLimits.MAX_NOTE_COUNT, InputSanitizer.clampNoteCount(1_500_000))
    }
}
