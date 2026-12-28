package com.notecalculator.app.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing, compact control heights, and hairline stroke tokens for Neo-Bank Fintech density.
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
    val topBarHeight: Dp = 52.dp,
    val controlHeight: Dp = 36.dp,
    val inputHeight: Dp = 40.dp,
    val buttonHeight: Dp = 40.dp,
    val dockHeight: Dp = 60.dp,
    val minTouchTarget: Dp = 44.dp
) {
    companion object {
        val Default = NoteSpacing()
    }
}
