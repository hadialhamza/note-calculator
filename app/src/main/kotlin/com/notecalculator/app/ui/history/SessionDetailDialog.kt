package com.notecalculator.app.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.format.SummaryFormattingSupport
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NotePillBadge
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.theme.NoteTheme

@Composable
fun SessionDetailDialog(
    session: CashSession,
    language: Language,
    useBengaliNumerals: Boolean,
    onDismiss: () -> Unit,
    onLoad: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    val title = session.title?.takeIf(String::isNotBlank) ?: strings.untitledSession

    NoteDialog(title = title, onDismiss = onDismiss, modifier = modifier) {
        BasicText(
            text = "${strings.grandTotal}: ${NumeralFormatter.formatTaka(session.grandTotal, useBengaliNumerals)}",
            style = NoteTheme.typography.monoDenomination.copy(color = colors.primary)
        )
        EntryBreakdownList(
            entries = session.entries.filter { it.totalNotes > 0L },
            language = language,
            useBengaliNumerals = useBengaliNumerals
        )
        NoteTextButton(
            label = strings.loadIntoCalculator,
            onClick = onLoad,
            background = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.fillMaxWidth()
        )
        DialogActionRow(
            secondaryLabel = strings.share,
            onSecondaryClick = onShare,
            primaryLabel = strings.delete,
            onPrimaryClick = onDelete,
            destructive = true
        )
        NoteTextButton(
            label = strings.close,
            onClick = onDismiss,
            background = colors.surfaceSubtle,
            contentColor = colors.textPrimary,
            borderColor = colors.border,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Strong Skipping Mode compares bounded List<NoteEntry> by instance equality without extra collection deps.
@Suppress("ComposeUnstableCollections")
@Composable
private fun EntryBreakdownList(entries: List<NoteEntry>, language: Language, useBengaliNumerals: Boolean) {
    val colors = NoteTheme.colors
    val typography = NoteTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (entries.isEmpty()) {
            BasicText(
                text = SummaryFormattingSupport.emptyMessage(language),
                style = typography.body.copy(color = colors.textMuted)
            )
        } else {
            entries.forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NotePillBadge(entry.denomination, useBengaliNumerals)
                    BasicText(
                        text = SummaryFormattingSupport.formatCountExpression(entry, useBengaliNumerals),
                        style = typography.monoSmall.copy(color = colors.textSecondary)
                    )
                    BasicText(
                        text = NumeralFormatter.formatTaka(entry.subtotal, useBengaliNumerals),
                        style = typography.monoSubtotal.copy(color = colors.textPrimary)
                    )
                }
            }
        }
    }
}
