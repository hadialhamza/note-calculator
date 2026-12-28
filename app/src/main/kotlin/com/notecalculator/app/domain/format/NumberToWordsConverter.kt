package com.notecalculator.app.domain.format

import com.notecalculator.app.domain.model.Language

/**
 * Converts non-negative BDT amounts into Bangla or English words using the South Asian
 * scale (Thousand / Lakh / Crore and হাজার / লাখ / কোটি).
 */
object NumberToWordsConverter {
    private const val CRORE = 10_000_000L
    private const val LAKH = 100_000L
    private const val THOUSAND = 1_000L
    private const val HUNDRED = 100L
    private const val TEN = 10

    private const val BN_ZERO = "শূন্য টাকা মাত্র"
    private const val EN_ZERO = "Zero Taka only"
    private const val BN_SUFFIX = " টাকা মাত্র"
    private const val EN_SUFFIX = " Taka only"

    private val bnZeroTo99 = arrayOf(
        "শূন্য", "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়",
        "দশ", "এগারো", "বারো", "তেরো", "চৌদ্দ", "পনেরো", "ষোলো", "সতেরো", "আঠারো", "উনিশ",
        "বিশ", "একুশ", "বাইশ", "তেইশ", "চব্বিশ", "পঁচিশ", "ছাব্বিশ", "সাতাশ", "আঠাশ", "ঊনত্রিশ",
        "ত্রিশ", "একত্রিশ", "বত্রিশ", "তেত্রিশ", "চৌত্রিশ",
        "পঁয়ত্রিশ", "ছত্রিশ", "সাঁইত্রিশ", "আটত্রিশ", "ঊনচল্লিশ",
        "চল্লিশ", "একচল্লিশ", "বিয়াল্লিশ", "তেতাল্লিশ", "চুয়াল্লিশ",
        "পঁয়তাল্লিশ", "ছেচল্লিশ", "সাতচল্লিশ", "আটচল্লিশ", "ঊনপঞ্চাশ",
        "পঞ্চাশ", "একান্ন", "বায়ান্ন", "তিপ্পান্ন", "চুয়ান্ন",
        "পঞ্চান্ন", "ছাপ্পান্ন", "সাতান্ন", "আটান্ন", "ঊনষাট",
        "ষাট", "একষট্টি", "বাষট্টি", "তেষট্টি", "চৌষট্টি",
        "পঁয়ষট্টি", "ছেষট্টি", "সাতষট্টি", "আটষট্টি", "ঊনসত্তর",
        "সত্তর", "একাত্তর", "বাহাত্তর", "তিয়াত্তর", "চুয়াত্তর",
        "পঁচাত্তর", "ছিয়াত্তর", "সাতাত্তর", "আটাত্তর", "ঊনআশি",
        "আশি", "একাশি", "বিরাশি", "তিরাশি", "চুরাশি",
        "পঁচাশি", "ছিয়াশি", "সাতাশি", "আটাশি", "ঊননব্বই",
        "নব্বই", "একানব্বই", "বিরানব্বই", "তিরানব্বই", "চুরানব্বই",
        "পঁচানব্বই", "ছিয়ানব্বই", "সাতানব্বই", "আটানব্বই", "নিরানব্বই"
    )

    private val enZeroTo19 = arrayOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen",
        "sixteen", "seventeen", "eighteen", "nineteen"
    )

    private val enTens = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
    )

    private data class ScaleLabels(
        val crore: String,
        val lakh: String,
        val thousand: String,
        val hundredSeparator: String,
        val hundred: String,
        val underHundred: (Int) -> String
    )

    private val bnLabels = ScaleLabels(
        crore = " কোটি",
        lakh = " লাখ",
        thousand = " হাজার",
        hundredSeparator = "",
        hundred = "শত",
        underHundred = { bnZeroTo99[it] }
    )

    private val enLabels = ScaleLabels(
        crore = " crore",
        lakh = " lakh",
        thousand = " thousand",
        hundredSeparator = " ",
        hundred = "hundred",
        underHundred = ::englishUnderHundred
    )

    fun convert(amount: Long, language: Language): String {
        require(amount >= 0L) { "amount cannot be negative, got $amount" }
        return when (language) {
            Language.BN -> if (amount == 0L) BN_ZERO else convertScale(amount, bnLabels) + BN_SUFFIX
            Language.EN -> if (amount == 0L) {
                EN_ZERO
            } else {
                convertScale(amount, enLabels).replaceFirstChar(Char::uppercaseChar) + EN_SUFFIX
            }
        }
    }

    private fun convertScale(value: Long, labels: ScaleLabels): String {
        val parts = mutableListOf<String>()
        var remaining = value
        if (remaining >= CRORE) {
            parts += convertScale(remaining / CRORE, labels) + labels.crore
            remaining %= CRORE
        }
        if (remaining >= LAKH) {
            parts += labels.underHundred((remaining / LAKH).toInt()) + labels.lakh
            remaining %= LAKH
        }
        if (remaining >= THOUSAND) {
            parts += labels.underHundred((remaining / THOUSAND).toInt()) + labels.thousand
            remaining %= THOUSAND
        }
        if (remaining >= HUNDRED) {
            val hundredWord = labels.underHundred((remaining / HUNDRED).toInt())
            parts += hundredWord + labels.hundredSeparator + labels.hundred
            remaining %= HUNDRED
        }
        if (remaining > 0L) {
            parts += labels.underHundred(remaining.toInt())
        }
        return parts.joinToString(" ")
    }

    private fun englishUnderHundred(number: Int): String {
        if (number < enZeroTo19.size) return enZeroTo19[number]
        val tensWord = enTens[number / TEN]
        val unit = number % TEN
        return if (unit == 0) tensWord else "$tensWord-${enZeroTo19[unit]}"
    }
}
