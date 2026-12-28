package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.model.Language
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberToWordsConverterTest {
    @Test
    fun convertsZeroAndTrickyBanglaSpellings() {
        assertEquals("শূন্য টাকা মাত্র", NumberToWordsConverter.convert(0L, Language.BN))
        assertEquals("পাঁচ টাকা মাত্র", NumberToWordsConverter.convert(5L, Language.BN))
        assertEquals("উনিশ টাকা মাত্র", NumberToWordsConverter.convert(19L, Language.BN))
        assertEquals("পঁয়ত্রিশ টাকা মাত্র", NumberToWordsConverter.convert(35L, Language.BN))
        assertEquals("সাঁইত্রিশ টাকা মাত্র", NumberToWordsConverter.convert(37L, Language.BN))
        assertEquals("ঊনচল্লিশ টাকা মাত্র", NumberToWordsConverter.convert(39L, Language.BN))
        assertEquals("ছেচল্লিশ টাকা মাত্র", NumberToWordsConverter.convert(46L, Language.BN))
        assertEquals("চৌষট্টি টাকা মাত্র", NumberToWordsConverter.convert(64L, Language.BN))
        assertEquals("ছেষট্টি টাকা মাত্র", NumberToWordsConverter.convert(66L, Language.BN))
        assertEquals("সত্তর টাকা মাত্র", NumberToWordsConverter.convert(70L, Language.BN))
        assertEquals("ঊনআশি টাকা মাত্র", NumberToWordsConverter.convert(79L, Language.BN))
        assertEquals("ঊননব্বই টাকা মাত্র", NumberToWordsConverter.convert(89L, Language.BN))
        assertEquals("নিরানব্বই টাকা মাত্র", NumberToWordsConverter.convert(99L, Language.BN))
        assertEquals("একশত টাকা মাত্র", NumberToWordsConverter.convert(100L, Language.BN))
    }

    @Test
    fun convertsSouthAsianScalesAndLargeValuesInBangla() {
        assertEquals("সাতাশ হাজার চারশত টাকা মাত্র", NumberToWordsConverter.convert(27_400L, Language.BN))
        assertEquals(
            "নিরানব্বই হাজার নয়শত নিরানব্বই টাকা মাত্র",
            NumberToWordsConverter.convert(99_999L, Language.BN)
        )
        assertEquals("এক লাখ টাকা মাত্র", NumberToWordsConverter.convert(100_000L, Language.BN))
        assertEquals("এক কোটি টাকা মাত্র", NumberToWordsConverter.convert(10_000_000L, Language.BN))
        assertEquals("দশ কোটি টাকা মাত্র", NumberToWordsConverter.convert(100_000_000L, Language.BN))
        assertEquals("পাঁচ কোটি পঞ্চাশ লাখ টাকা মাত্র", NumberToWordsConverter.convert(55_000_000L, Language.BN))
        assertEquals("এক লাখ কোটি টাকা মাত্র", NumberToWordsConverter.convert(1_000_000_000_000L, Language.BN))
        assertEquals(
            "একশত তেইশ কোটি পঁয়তাল্লিশ লাখ সাতষট্টি হাজার আটশত নব্বই টাকা মাত্র",
            NumberToWordsConverter.convert(1_234_567_890L, Language.BN)
        )
        assertEquals(
            "এক লাখ আটাশি হাজার আটশত আটাশি কোটি একান্ন লাখ এগারো হাজার একশত তেরো টাকা মাত্র",
            NumberToWordsConverter.convert(1_888_885_111_113L, Language.BN)
        )
        assertTrue(NumberToWordsConverter.convert(Long.MAX_VALUE, Language.BN).endsWith("টাকা মাত্র"))
    }

    @Test
    fun convertsZeroAndExactTensInEnglish() {
        assertEquals("Zero Taka only", NumberToWordsConverter.convert(0L, Language.EN))
        assertEquals("Five Taka only", NumberToWordsConverter.convert(5L, Language.EN))
        assertEquals("Nineteen Taka only", NumberToWordsConverter.convert(19L, Language.EN))
        assertEquals("Twenty Taka only", NumberToWordsConverter.convert(20L, Language.EN))
        assertEquals("Thirty Taka only", NumberToWordsConverter.convert(30L, Language.EN))
        assertEquals("Forty Taka only", NumberToWordsConverter.convert(40L, Language.EN))
        assertEquals("Fifty Taka only", NumberToWordsConverter.convert(50L, Language.EN))
        assertEquals("Sixty Taka only", NumberToWordsConverter.convert(60L, Language.EN))
        assertEquals("Seventy Taka only", NumberToWordsConverter.convert(70L, Language.EN))
        assertEquals("Eighty Taka only", NumberToWordsConverter.convert(80L, Language.EN))
        assertEquals("Ninety Taka only", NumberToWordsConverter.convert(90L, Language.EN))
        assertEquals("Ninety-nine Taka only", NumberToWordsConverter.convert(99L, Language.EN))
    }

    @Test
    fun convertsSouthAsianScalesAndLargeValuesInEnglish() {
        assertEquals(
            "Twenty-seven thousand four hundred Taka only",
            NumberToWordsConverter.convert(27_400L, Language.EN)
        )
        assertEquals("One lakh Taka only", NumberToWordsConverter.convert(100_000L, Language.EN))
        assertEquals("One crore Taka only", NumberToWordsConverter.convert(10_000_000L, Language.EN))
        assertEquals("Ten crore Taka only", NumberToWordsConverter.convert(100_000_000L, Language.EN))
        assertEquals("Five crore fifty lakh Taka only", NumberToWordsConverter.convert(55_000_000L, Language.EN))
        assertEquals("One lakh crore Taka only", NumberToWordsConverter.convert(1_000_000_000_000L, Language.EN))
        assertEquals(
            "One hundred twenty-three crore forty-five lakh sixty-seven thousand eight hundred ninety Taka only",
            NumberToWordsConverter.convert(1_234_567_890L, Language.EN)
        )
        assertEquals(
            "One lakh eighty-eight thousand eight hundred eighty-eight crore " +
                "fifty-one lakh eleven thousand one hundred thirteen Taka only",
            NumberToWordsConverter.convert(1_888_885_111_113L, Language.EN)
        )
        assertTrue(NumberToWordsConverter.convert(Long.MAX_VALUE, Language.EN).endsWith("Taka only"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeAmount() {
        NumberToWordsConverter.convert(-1L, Language.EN)
    }
}
