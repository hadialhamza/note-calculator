package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact high-contrast Emerald & Charcoal summary card prioritizing Grand Total and Amount in Words.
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
    val gradient = Brush.linearGradient(listOf(colors.totalCardStart, colors.totalCardEnd))
    val totalText = NumeralFormatter.formatTaka(grandTotal, useBengaliNumerals)
    val notesText = strings.formatNotesCount(
        countText = NumeralFormatter.formatCount(totalNotes, useBengaliNumerals),
        isSingular = totalNotes == 1L
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(NoteTheme.shapes.heroCard)
            .background(gradient)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        BasicText(
            text = amountInWords,
            style = typography.bodySmall.copy(color = colors.totalCardWords),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (targetVariance !is TargetVariance.None) {
            VarianceBadge(
                variance = targetVariance,
                useBengaliNumerals = useBengaliNumerals,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
internal fun VarianceBadge(variance: TargetVariance, useBengaliNumerals: Boolean, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    val strings = NoteTheme.strings
    val (bg, fg, iconRes, label) = when (variance) {
        TargetVariance.ExactMatch -> VarianceVisual(
            colors.matchContainer,
            colors.match,
            R.drawable.ic_phosphor_check_circle,
            strings.targetMatch
        )
        is TargetVariance.Surplus -> {
            val amt = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
            VarianceVisual(
                colors.surplusContainer,
                colors.surplus,
                R.drawable.ic_phosphor_check_circle,
                "${strings.targetSurplusPrefix}$amt"
            )
        }
        is TargetVariance.Shortage -> {
            val amt = NumeralFormatter.formatTaka(variance.amount, useBengaliNumerals)
            VarianceVisual(
                colors.shortageContainer,
                colors.shortage,
                R.drawable.ic_phosphor_warning_circle,
                "${strings.targetShortagePrefix}$amt"
            )
        }
        TargetVariance.None -> return
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(fg),
            modifier = Modifier.size(12.dp)
        )
        BasicText(
            text = label,
            style = NoteTheme.typography.bodySmall.copy(color = fg),
            maxLines = 1
        )
    }
}

private data class VarianceVisual(
    val background: androidx.compose.ui.graphics.Color,
    val foreground: androidx.compose.ui.graphics.Color,
    val iconRes: Int,
    val label: String
)
