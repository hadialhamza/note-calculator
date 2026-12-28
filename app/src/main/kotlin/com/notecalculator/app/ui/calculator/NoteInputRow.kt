package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.notecalculator.app.ui.components.HairlineCard
import com.notecalculator.app.ui.components.NotePillBadge
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Single denomination row displaying its BDT color pill, loose/bundle steppers, and live subtotal.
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

    HairlineCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                    modifier = Modifier.weight(0.55f)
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = "${strings.bundles} (×$sizeText)",
            style = NoteTheme.typography.bodySmall.copy(color = NoteTheme.colors.textSecondary),
            modifier = Modifier.weight(0.75f)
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
            modifier = Modifier.weight(1f)
        )
    }
}
