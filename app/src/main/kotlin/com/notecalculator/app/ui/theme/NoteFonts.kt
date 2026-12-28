package com.notecalculator.app.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.notecalculator.app.R

/**
 * Bundled offline font families for English UI, tabular numeric display, and Bangla UI.
 */
object NoteFonts {
    val PlusJakartaSans = FontFamily(
        Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
        Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
        Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
    )

    val JetBrainsMono = FontFamily(
        Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
        Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
        Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
        Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
    )

    val HindSiliguri = FontFamily(
        Font(R.font.hind_siliguri_regular, FontWeight.Normal),
        Font(R.font.hind_siliguri_medium, FontWeight.Medium),
        Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
        Font(R.font.hind_siliguri_bold, FontWeight.Bold)
    )
}
