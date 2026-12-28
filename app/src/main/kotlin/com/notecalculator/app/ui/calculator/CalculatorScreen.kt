package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.ui.components.HairlineDivider
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.components.ScreenTopBar
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Primary home screen with unified top bar, compact SummaryCard, tools row,
 * grouped 9-row ledger card, and fixed bottom action dock.
 */
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    isSharing: Boolean,
    onUpdateCount: (NoteDenomination, Boolean, String) -> Unit,
    onStepCount: (NoteDenomination, Boolean, Int) -> Unit,
    onToggleBundleMode: () -> Unit,
    onSetTarget: (String?) -> Unit,
    onSaveSession: (String?) -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onResetAll: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeDialog by rememberSaveable { mutableStateOf<CalculatorDialogType?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NoteTheme.colors.background)
    ) {
        CalculatorTopBar(onOpenHistory = onOpenHistory, onOpenSettings = onOpenSettings)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryCard(
                grandTotal = state.grandTotal,
                totalNotes = state.totalNotes,
                amountInWords = state.amountInWords,
                targetVariance = state.targetVariance,
                useBengaliNumerals = state.settings.useBengaliNumerals
            )
            CalculatorToolsRow(
                bundleModeEnabled = state.bundleModeEnabled,
                hasTarget = state.targetAmount != null,
                onToggleBundle = onToggleBundleMode,
                onTargetClick = { activeDialog = CalculatorDialogType.TARGET },
                onResetClick = { activeDialog = CalculatorDialogType.RESET }
            )
            NoteRowsCard(
                entries = state.entries,
                bundleModeEnabled = state.bundleModeEnabled,
                useBengaliNumerals = state.settings.useBengaliNumerals,
                onUpdateCount = onUpdateCount,
                onStepCount = onStepCount,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
            )
        }
        CalculatorBottomDock(
            isSharing = isSharing,
            onSaveClick = { activeDialog = CalculatorDialogType.SAVE },
            onCopyClick = onCopyClick,
            onShareClick = onShareClick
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
private fun NoteRowsCard(
    entries: List<NoteEntry>,
    bundleModeEnabled: Boolean,
    useBengaliNumerals: Boolean,
    onUpdateCount: (NoteDenomination, Boolean, String) -> Unit,
    onStepCount: (NoteDenomination, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val focusManager = LocalFocusManager.current
    val requesters = remember { List(NoteDenomination.entries.size) { FocusRequester() } }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.card)
            .background(colors.surface)
            .border(NoteTheme.spacing.hairline, colors.border, shapes.card)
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
            if (index < entries.lastIndex) {
                HairlineDivider()
            }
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
    ScreenTopBar(
        title = strings.appTitle,
        leading = {
            Image(
                painter = painterResource(R.drawable.ic_brand_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        },
        trailing = {
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_clock_counter_clockwise,
                contentDescription = strings.history,
                onClick = onOpenHistory,
                ghost = true
            )
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_gear,
                contentDescription = strings.settings,
                onClick = onOpenSettings,
                ghost = true
            )
        }
    )
}
