package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.ui.components.HairlineDivider
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact zero-scroll tools row grouping Mode toggles (Bundle, Target) on the left and Reset on the right.
 */
@Composable
fun CalculatorToolsRow(
    bundleModeEnabled: Boolean,
    hasTarget: Boolean,
    onToggleBundle: () -> Unit,
    onTargetClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_stack,
                contentDescription = strings.bundleMode,
                label = strings.bundleMode,
                selected = bundleModeEnabled,
                onClick = onToggleBundle
            )
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_target,
                contentDescription = strings.target,
                label = strings.target,
                selected = hasTarget,
                onClick = onTargetClick
            )
        }
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_trash,
            contentDescription = strings.reset,
            tint = colors.danger,
            onClick = onResetClick
        )
    }
}

/**
 * Fixed bottom action dock ensuring Save, Copy, and Share are always visible with live loading state.
 */
@Composable
fun CalculatorBottomDock(
    isSharing: Boolean,
    onSaveClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = NoteTheme.colors
    val strings = NoteTheme.strings
    Column(modifier = modifier.fillMaxWidth().background(colors.surface)) {
        HairlineDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(NoteTheme.spacing.dockHeight)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NoteTextButton(
                label = strings.save,
                onClick = onSaveClick,
                background = colors.surfaceSubtle,
                contentColor = colors.textPrimary,
                borderColor = colors.border,
                iconRes = R.drawable.ic_phosphor_floppy_disk,
                modifier = Modifier.weight(1f)
            )
            NoteTextButton(
                label = strings.copy,
                onClick = onCopyClick,
                background = colors.surfaceSubtle,
                contentColor = colors.textPrimary,
                borderColor = colors.border,
                iconRes = R.drawable.ic_phosphor_copy,
                modifier = Modifier.weight(1f)
            )
            NoteTextButton(
                label = if (isSharing) strings.creatingCard else strings.share,
                onClick = onShareClick,
                background = colors.primary,
                contentColor = colors.onPrimary,
                iconRes = R.drawable.ic_phosphor_share_network,
                isLoading = isSharing,
                modifier = Modifier.weight(1.15f)
            )
        }
    }
}
