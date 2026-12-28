package com.notecalculator.app.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.format.SummaryFormattingSupport
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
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

    HairlineCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(text = title, style = typography.sectionLabel.copy(color = colors.textPrimary), maxLines = 1)
                BasicText(text = dateText, style = typography.bodySmall.copy(color = colors.textMuted), maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(text = totalText, style = typography.monoDenomination.copy(color = colors.primary))
                BasicText(text = notesText, style = typography.monoSmall.copy(color = colors.textSecondary))
            }
        }
    }
}
