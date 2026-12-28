package com.notecalculator.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact color-coded BDT bank note pill for instant visual recognition.
 */
@Composable
fun NotePillBadge(denomination: NoteDenomination, useBengaliNumerals: Boolean, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val typography = NoteTheme.typography
    val label = NumeralFormatter.formatTaka(denomination.value.toLong(), useBengaliNumerals)
    Box(
        modifier = modifier
            .widthIn(min = 60.dp)
            .clip(shapes.pill)
            .background(colors.notePillColor(denomination))
            .padding(horizontal = 7.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = label,
            style = typography.monoDenomination.copy(color = Color.White),
            maxLines = 1
        )
    }
}
