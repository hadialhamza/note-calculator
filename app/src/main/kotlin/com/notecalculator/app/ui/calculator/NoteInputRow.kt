package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.components.CountStepper
import com.notecalculator.app.ui.components.NotePillBadge
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact denomination row inside a grouped ledger card displaying its BDT pill, stepper, and subtotal.
 */
@Composable
fun NoteInputRow(
    entry: NoteEntry,
    bundleModeEnabled: Boolean,
    useBengaliNumerals: Boolean,
    isLastRow: Boolean,
    looseFocusRequester: FocusRequester,
    onNextFocus: () -> Unit,
    onLooseChange: (String) -> Unit,
    onBundleChange: (String) -> Unit,
    onStepLoose: (Int) -> Unit,
    onStepBundle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    val typography = NoteTheme.typography
    val subtotalText = NumeralFormatter.formatTaka(entry.subtotal, useBengaliNumerals)
    val looseText = if (entry.looseCount == 0) "" else entry.looseCount.toString()
    val bundleText = if (entry.bundleCount == 0) "" else entry.bundleCount.toString()

    val denomLabel = NumeralFormatter.formatTaka(entry.denomination.value.toLong(), useBengaliNumerals)
    val looseIncDesc = "$denomLabel ${strings.looseNotes} ${strings.incrementDesc}"
    val looseDecDesc = "$denomLabel ${strings.looseNotes} ${strings.decrementDesc}"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NotePillBadge(entry.denomination, useBengaliNumerals)
            CountStepper(
                valueText = looseText,
                onValueChange = onLooseChange,
                onIncrement = { onStepLoose(1) },
                onDecrement = { onStepLoose(-1) },
                incrementDesc = looseIncDesc,
                decrementDesc = looseDecDesc,
                imeAction = if (isLastRow) ImeAction.Done else ImeAction.Next,
                onImeAction = onNextFocus,
                focusRequester = looseFocusRequester,
                inputTestTag = "note_input_${entry.denomination.value}",
                modifier = Modifier.weight(1f)
            )
            BasicText(
                text = subtotalText,
                style = typography.monoSubtotal.copy(
                    color = if (entry.subtotal > 0L) colors.textPrimary else colors.textMuted,
                    textAlign = TextAlign.End
                ),
                maxLines = 1,
                modifier = Modifier.weight(0.56f)
            )
        }
        if (bundleModeEnabled) {
            BundleInputStrip(
                denomLabel = denomLabel,
                bundleSize = entry.bundleSize,
                bundleText = bundleText,
                useBengaliNumerals = useBengaliNumerals,
                onBundleChange = onBundleChange,
                onStepBundle = onStepBundle
            )
        }
    }
}

@Composable
private fun BundleInputStrip(
    denomLabel: String,
    bundleSize: Int,
    bundleText: String,
    useBengaliNumerals: Boolean,
    onBundleChange: (String) -> Unit,
    onStepBundle: (Int) -> Unit
) {
    val strings = NoteTheme.strings
    val focusManager = LocalFocusManager.current
    val sizeText = NumeralFormatter.formatCount(bundleSize.toLong(), useBengaliNumerals)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = "${strings.bundles} (×$sizeText)",
            style = NoteTheme.typography.bodySmall.copy(color = NoteTheme.colors.textSecondary),
            maxLines = 1,
            modifier = Modifier.weight(0.7f)
        )
        CountStepper(
            valueText = bundleText,
            onValueChange = onBundleChange,
            onIncrement = { onStepBundle(1) },
            onDecrement = { onStepBundle(-1) },
            incrementDesc = "$denomLabel ${strings.bundles} ${strings.incrementDesc}",
            decrementDesc = "$denomLabel ${strings.bundles} ${strings.decrementDesc}",
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus() },
            compact = true,
            modifier = Modifier.weight(1f)
        )
    }
}
