package com.notecalculator.app.ui.history

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.engine.TargetVarianceCalculator
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.format.SummaryFormattingSupport
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.ui.calculator.VarianceBadge
import com.notecalculator.app.ui.components.HairlineCard
import com.notecalculator.app.ui.theme.NoteTheme
import java.time.ZoneId

@Composable
fun HistorySessionItem(
    session: CashSession,
    language: Language,
    useBengaliNumerals: Boolean,
    zoneId: ZoneId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NoteTheme.colors
    val typography = NoteTheme.typography
    val strings = NoteTheme.strings
    val title = session.title?.takeIf(String::isNotBlank) ?: strings.untitledSession
    val dateText = SummaryFormattingSupport.formatTimestamp(session.createdAt, zoneId, language, useBengaliNumerals)
    val totalText = NumeralFormatter.formatTaka(session.grandTotal, useBengaliNumerals)
    val notesText = strings.formatNotesCount(
        NumeralFormatter.formatCount(session.totalNotes, useBengaliNumerals),
        isSingular = session.totalNotes == 1L
    )
    val variance = TargetVarianceCalculator.calculate(session.grandTotal, session.targetAmount)

    HairlineCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                BasicText(
                    text = title,
                    style = typography.sectionLabel.copy(color = colors.textPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                BasicText(
                    text = "$dateText · $notesText",
                    style = typography.bodySmall.copy(color = colors.textMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (variance !is TargetVariance.None) {
                    VarianceBadge(variance = variance, useBengaliNumerals = useBengaliNumerals)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(text = totalText, style = typography.monoDenomination.copy(color = colors.primary))
                Image(
                    painter = painterResource(R.drawable.ic_phosphor_caret_right),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.textMuted),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
