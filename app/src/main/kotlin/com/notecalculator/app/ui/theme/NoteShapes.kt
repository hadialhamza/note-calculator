package com.notecalculator.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Shape tokens shared across hairline cards, note pills, inputs, and dialogs.
 */
data class NoteShapes(
    val pill: RoundedCornerShape = RoundedCornerShape(8.dp),
    val input: RoundedCornerShape = RoundedCornerShape(10.dp),
    val card: RoundedCornerShape = RoundedCornerShape(14.dp),
    val heroCard: RoundedCornerShape = RoundedCornerShape(18.dp),
    val dialog: RoundedCornerShape = RoundedCornerShape(20.dp)
) {
    companion object {
        val Default = NoteShapes()
    }
}
