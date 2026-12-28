package com.notecalculator.app.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.notecalculator.app.domain.model.Language

private const val TABULAR_NUMS = "tnum"

/**
 * Typography scale pairing Plus Jakarta Sans (EN) / Hind Siliguri (BN) with tabular JetBrains Mono numbers.
 */
data class NoteTypography(
    val displayTotal: TextStyle,
    val title: TextStyle,
    val sectionLabel: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val monoDenomination: TextStyle,
    val monoInput: TextStyle,
    val monoSubtotal: TextStyle,
    val monoSmall: TextStyle
) {
    companion object {
        fun forLanguage(language: Language): NoteTypography = when (language) {
            Language.BN -> BanglaTypography
            Language.EN -> EnglishTypography
        }
    }
}

private val BanglaTypography: NoteTypography = buildTypographyFor(NoteFonts.HindSiliguri)
private val EnglishTypography: NoteTypography = buildTypographyFor(NoteFonts.PlusJakartaSans)

private fun buildTypographyFor(uiFont: FontFamily) = NoteTypography(
    displayTotal = monoStyle(FontWeight.Bold, sizeSp = 28, lineHeightSp = 32),
    title = uiStyle(uiFont, FontWeight.Bold, sizeSp = 17, lineHeightSp = 22),
    sectionLabel = uiStyle(uiFont, FontWeight.SemiBold, sizeSp = 12, lineHeightSp = 16),
    body = uiStyle(uiFont, FontWeight.Normal, sizeSp = 13, lineHeightSp = 18),
    bodySmall = uiStyle(uiFont, FontWeight.Medium, sizeSp = 11, lineHeightSp = 15),
    label = uiStyle(uiFont, FontWeight.SemiBold, sizeSp = 12, lineHeightSp = 16),
    monoDenomination = monoStyle(FontWeight.Bold, sizeSp = 13, lineHeightSp = 16),
    monoInput = monoStyle(FontWeight.SemiBold, sizeSp = 14, lineHeightSp = 18),
    monoSubtotal = monoStyle(FontWeight.SemiBold, sizeSp = 12, lineHeightSp = 16),
    monoSmall = monoStyle(FontWeight.Medium, sizeSp = 11, lineHeightSp = 14)
)

private fun uiStyle(font: FontFamily, weight: FontWeight, sizeSp: Int, lineHeightSp: Int) = TextStyle(
    fontFamily = font,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = lineHeightSp.sp
)

private fun monoStyle(weight: FontWeight, sizeSp: Int, lineHeightSp: Int) = TextStyle(
    fontFamily = NoteFonts.JetBrainsMono,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = lineHeightSp.sp,
    fontFeatureSettings = TABULAR_NUMS
)
