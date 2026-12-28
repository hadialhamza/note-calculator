package com.notecalculator.app.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.engine.TargetVarianceCalculator
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.format.SummaryFormattingSupport
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.model.TargetVariance
import com.notecalculator.app.ui.calculator.VarianceBadge
import com.notecalculator.app.ui.components.BottomSheetContainer
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.HairlineDivider
import com.notecalculator.app.ui.components.NotePillBadge
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.theme.NoteTheme
import java.time.ZoneId

/**
 * Bottom sheet displaying a saved session breakdown with icon-backed Load, Share, and Delete actions.
 */
@Composable
fun SessionDetailDialog(
    session: CashSession,
    language: Language,
    useBengaliNumerals: Boolean,
    zoneId: ZoneId,
    isSharing: Boolean,
    onDismiss: () -> Unit,
    onLoad: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    val title = session.title?.takeIf(String::isNotBlank) ?: strings.untitledSession
    val dateText = SummaryFormattingSupport.formatTimestamp(session.createdAt, zoneId, language, useBengaliNumerals)
    val notesText = strings.formatNotesCount(
        NumeralFormatter.formatCount(session.totalNotes, useBengaliNumerals),
        isSingular = session.totalNotes == 1L
    )
    val variance = TargetVarianceCalculator.calculate(session.grandTotal, session.targetAmount)

    BottomSheetContainer(
        title = title,
        subtitle = "$dateText · $notesText",
        onDismiss = onDismiss,
        modifier = modifier
    ) {
        SessionSummaryStrip(
            grandTotal = session.grandTotal,
            variance = variance,
            useBengaliNumerals = useBengaliNumerals
        )
        EntryBreakdownCard(
            entries = session.entries.filter { it.totalNotes > 0L },
            language = language,
            useBengaliNumerals = useBengaliNumerals
        )
        NoteTextButton(
            label = strings.loadIntoCalculator,
            onClick = onLoad,
            background = colors.primary,
            contentColor = colors.onPrimary,
            iconRes = R.drawable.ic_phosphor_arrow_counter_clockwise,
            modifier = Modifier.fillMaxWidth()
        )
        DialogActionRow(
            secondaryLabel = if (isSharing) strings.creatingCard else strings.share,
            onSecondaryClick = onShare,
            primaryLabel = strings.delete,
            onPrimaryClick = onDelete,
            destructive = true,
            secondaryIconRes = R.drawable.ic_phosphor_share_network,
            primaryIconRes = R.drawable.ic_phosphor_trash,
            secondaryLoading = isSharing
        )
    }
}

@Composable
private fun SessionSummaryStrip(grandTotal: Long, variance: TargetVariance, useBengaliNumerals: Boolean) {
    val colors = NoteTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NoteTheme.shapes.input)
            .background(colors.surface)
            .border(NoteTheme.spacing.hairline, colors.border, NoteTheme.shapes.input)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(
                text = NoteTheme.strings.grandTotal,
                style = NoteTheme.typography.bodySmall.copy(color = colors.textMuted)
            )
            BasicText(
                text = NumeralFormatter.formatTaka(grandTotal, useBengaliNumerals),
                style = NoteTheme.typography.title.copy(color = colors.primary)
            )
        }
        if (variance !is TargetVariance.None) {
            VarianceBadge(variance = variance, useBengaliNumerals = useBengaliNumerals)
        }
    }
}

// Strong Skipping Mode compares bounded List<NoteEntry> by instance equality without extra collection deps.
@Suppress("ComposeUnstableCollections")
@Composable
private fun EntryBreakdownCard(entries: List<NoteEntry>, language: Language, useBengaliNumerals: Boolean) {
    val colors = NoteTheme.colors
    val typography = NoteTheme.typography
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NoteTheme.shapes.card)
            .background(colors.surface)
            .border(NoteTheme.spacing.hairline, colors.border, NoteTheme.shapes.card)
    ) {
        if (entries.isEmpty()) {
            BasicText(
                text = SummaryFormattingSupport.emptyMessage(language),
                style = typography.body.copy(color = colors.textMuted),
                modifier = Modifier.padding(14.dp)
            )
        } else {
            entries.forEachIndexed { index, entry ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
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
                if (index < entries.lastIndex) {
                    HairlineDivider()
                }
            }
        }
    }
}
