package com.notecalculator.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing and hairline stroke tokens for consistent neo-bank minimal rhythm.
 */
data class NoteSpacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val hairline: Dp = 1.dp,
    val minTouchTarget: Dp = 48.dp
) {
    companion object {
        val Default = NoteSpacing()
    }
}
