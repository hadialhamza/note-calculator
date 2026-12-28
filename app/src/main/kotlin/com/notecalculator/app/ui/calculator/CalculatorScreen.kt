package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.theme.NoteTheme
import kotlinx.coroutines.delay

/**
 * Primary home screen with a sticky SummaryCard, action bar, and bounded 9-row scrollable note list.
 */
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onUpdateCount: (NoteDenomination, Boolean, String) -> Unit,
    onStepCount: (NoteDenomination, Boolean, Int) -> Unit,
    onToggleBundleMode: () -> Unit,
    onSetTarget: (String?) -> Unit,
    onSaveSession: (String?) -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onResetAll: () -> Unit,
    onClearFeedback: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeDialog by rememberSaveable { mutableStateOf<CalculatorDialogType?>(null) }

    LaunchedEffect(state.feedback) {
        if (state.feedback != null) {
            delay(FEEDBACK_DURATION_MS)
            onClearFeedback()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NoteTheme.colors.background)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CalculatorTopBar(onOpenHistory = onOpenHistory, onOpenSettings = onOpenSettings)
        SummaryCard(
            grandTotal = state.grandTotal,
            totalNotes = state.totalNotes,
            amountInWords = state.amountInWords,
            targetVariance = state.targetVariance,
            useBengaliNumerals = state.settings.useBengaliNumerals
        )
        CalculatorActionBar(
            bundleModeEnabled = state.bundleModeEnabled,
            hasTarget = state.targetAmount != null,
            onToggleBundle = onToggleBundleMode,
            onTargetClick = { activeDialog = CalculatorDialogType.TARGET },
            onSaveClick = { activeDialog = CalculatorDialogType.SAVE },
            onCopyClick = onCopyClick,
            onShareClick = onShareClick,
            onResetClick = { activeDialog = CalculatorDialogType.RESET }
        )
        state.feedback?.let { feedback -> FeedbackBanner(feedback) }
        NoteRowsList(
            entries = state.entries,
            bundleModeEnabled = state.bundleModeEnabled,
            useBengaliNumerals = state.settings.useBengaliNumerals,
            onUpdateCount = onUpdateCount,
            onStepCount = onStepCount,
            modifier = Modifier.weight(1f)
        )
    }

    CalculatorDialogHost(
        dialogType = activeDialog,
        targetAmount = state.targetAmount,
        activeTitle = state.activeTitle,
        onDismiss = { activeDialog = null },
        onConfirmReset = onResetAll,
        onSaveTarget = onSetTarget,
        onSaveSession = onSaveSession
    )
}

private enum class CalculatorDialogType {
    RESET,
    TARGET,
    SAVE
}

// Strong Skipping Mode compares the fixed 9-item List<NoteEntry> by instance equality.
@Suppress("ComposeUnstableCollections")
@Composable
private fun NoteRowsList(
    entries: List<NoteEntry>,
    bundleModeEnabled: Boolean,
    useBengaliNumerals: Boolean,
    onUpdateCount: (NoteDenomination, Boolean, String) -> Unit,
    onStepCount: (NoteDenomination, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val requesters = remember { List(NoteDenomination.entries.size) { FocusRequester() } }
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEachIndexed { index, entry ->
            NoteInputRow(
                entry = entry,
                bundleModeEnabled = bundleModeEnabled,
                useBengaliNumerals = useBengaliNumerals,
                isLastRow = index == entries.lastIndex,
                looseFocusRequester = requesters[index],
                onNextFocus = {
                    if (index < requesters.lastIndex) {
                        requesters[index + 1].requestFocus()
                    } else {
                        focusManager.clearFocus()
                    }
                },
                onLooseChange = { raw -> onUpdateCount(entry.denomination, false, raw) },
                onBundleChange = { raw -> onUpdateCount(entry.denomination, true, raw) },
                onStepLoose = { delta -> onStepCount(entry.denomination, false, delta) },
                onStepBundle = { delta -> onStepCount(entry.denomination, true, delta) }
            )
        }
    }
}

@Composable
private fun CalculatorDialogHost(
    dialogType: CalculatorDialogType?,
    targetAmount: Long?,
    activeTitle: String?,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit,
    onSaveTarget: (String?) -> Unit,
    onSaveSession: (String?) -> Unit
) {
    when (dialogType) {
        CalculatorDialogType.RESET -> ResetConfirmDialog(
            onDismiss = onDismiss,
            onConfirm = {
                onDismiss()
                onConfirmReset()
            }
        )
        CalculatorDialogType.TARGET -> TargetAmountDialog(
            initialTarget = targetAmount,
            onDismiss = onDismiss,
            onSave = { raw ->
                onDismiss()
                onSaveTarget(raw)
            }
        )
        CalculatorDialogType.SAVE -> SaveSessionDialog(
            initialTitle = activeTitle,
            onDismiss = onDismiss,
            onSave = { title ->
                onDismiss()
                onSaveSession(title)
            }
        )
        null -> Unit
    }
}

@Composable
private fun CalculatorTopBar(onOpenHistory: () -> Unit, onOpenSettings: () -> Unit) {
    val strings = NoteTheme.strings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(
            text = strings.appTitle,
            style = NoteTheme.typography.title.copy(color = NoteTheme.colors.textPrimary)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_clock_counter_clockwise,
                contentDescription = strings.history,
                onClick = onOpenHistory
            )
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_gear,
                contentDescription = strings.settings,
                onClick = onOpenSettings
            )
        }
    }
}

@Composable
private fun FeedbackBanner(feedback: CalculatorFeedback) {
    val colors = NoteTheme.colors
    val strings = NoteTheme.strings
    val (bg, fg, text) = when (feedback) {
        CalculatorFeedback.SAVED -> Triple(colors.primaryMuted, colors.primary, strings.savedFeedback)
        CalculatorFeedback.COPIED -> Triple(colors.primaryMuted, colors.primary, strings.copiedFeedback)
        CalculatorFeedback.SAVE_FAILED -> Triple(colors.shortageContainer, colors.shortage, strings.saveFailedFeedback)
        CalculatorFeedback.SHARE_FAILED -> Triple(
            colors.shortageContainer,
            colors.shortage,
            strings.shareFailedFeedback
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(NoteTheme.shapes.input)
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        BasicText(text = text, style = NoteTheme.typography.bodySmall.copy(color = fg))
    }
}

private const val FEEDBACK_DURATION_MS = 2_400L
