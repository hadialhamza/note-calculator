package com.notecalculator.app.domain.model

/**
 * Supported Bangladeshi Taka (BDT) bank notes ordered from highest to lowest value.
 * Coins and 1 Taka notes are intentionally excluded.
 */
enum class NoteDenomination(val value: Int, val colorHex: String) {
    BDT_1000(value = 1000, colorHex = "#6D28D9"),
    BDT_500(value = 500, colorHex = "#0F766E"),
    BDT_200(value = 200, colorHex = "#CA8A04"),
    BDT_100(value = 100, colorHex = "#1D4ED8"),
    BDT_50(value = 50, colorHex = "#C2410C"),
    BDT_20(value = 20, colorHex = "#15803D"),
    BDT_10(value = 10, colorHex = "#BE185D"),
    BDT_5(value = 5, colorHex = "#4D7C5F"),
    BDT_2(value = 2, colorHex = "#9A3412");

    companion object {
        private val byValue: Map<Int, NoteDenomination> = entries.associateBy(NoteDenomination::value)

        fun fromValue(value: Int): NoteDenomination? = byValue[value]
    }
}
