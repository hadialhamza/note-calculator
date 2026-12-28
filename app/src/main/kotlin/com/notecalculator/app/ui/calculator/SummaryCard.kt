package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Sticky high-contrast Emerald & Charcoal summary card prioritizing Grand Total and Amount in Words.
 */
@Composable
fun SummaryCard(
    grandTotal: Long,
    totalNotes: Long,
    amountInWords: String,
    targetVariance: TargetVariance,
    useBengaliNumerals: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = NoteTheme.colors
    val typography = NoteTheme.typography
    val strings = NoteTheme.strings
    val shapes = NoteTheme.shapes
    val gradient = Brush.linearGradient(listOf(colors.totalCardStart, colors.totalCardEnd))
    val totalText = NumeralFormatter.formatTaka(grandTotal, useBengaliNumerals)
    val notesText = strings.formatNotesCount(
        countText = NumeralFormatter.formatCount(totalNotes, useBengaliNumerals),
        isSingular = totalNotes == 1L
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.heroCard)
            .background(gradient)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(
                text = strings.grandTotal,
                style = typography.sectionLabel.copy(color = colors.totalCardMuted)
            )
            BasicText(
                text = notesText,
                style = typography.monoSmall.copy(color = colors.totalCardMuted)
            )
        }
        BasicText(
            text = totalText,
            style = typography.displayTotal.copy(color = colors.totalCardText),
            maxLines = 1
        )
        BasicText(
            text = amountInWords,
            style = typography.bodySmall.copy(color = colors.totalCardWords)
        )
        if (targetVariance !is TargetVariance.None) {
            VarianceBadge(variance = targetVariance, useBengaliNumerals = useBengaliNumerals)
        }
    }
}

@Composable
private fun VarianceBadge(variance: TargetVariance, useBengaliNumerals: Boolean) {
    val colors = NoteTheme.colors
    val strings = NoteTheme.strings
    val (bg, fg, label) = when (variance) {
        TargetVariance.ExactMatch -> Triple(colors.matchContainer, colors.match, strings.targetMatch)
        is TargetVariance.Surplus -> {
            val amt = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
            Triple(colors.surplusContainer, colors.surplus, "${strings.targetSurplusPrefix}$amt")
        }
        is TargetVariance.Shortage -> {
            val amt = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
            Triple(colors.shortageContainer, colors.shortage, "${strings.targetShortagePrefix}$amt")
        }
        TargetVariance.None -> return
    }
    Box(
        modifier = Modifier
            .padding(top = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        BasicText(
            text = label,
            style = NoteTheme.typography.label.copy(color = fg),
            maxLines = 1
        )
    }
}
