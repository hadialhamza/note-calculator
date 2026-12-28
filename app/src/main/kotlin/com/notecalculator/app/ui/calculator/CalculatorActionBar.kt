package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact scrollable action bar exposing Bundle Mode, Target, Save, Copy, Share, and Reset.
 */
@Composable
fun CalculatorActionBar(
    bundleModeEnabled: Boolean,
    hasTarget: Boolean,
    onToggleBundle: () -> Unit,
    onTargetClick: () -> Unit,
    onSaveClick: () -> Unit,
    onCopyClick: () -> Unit,
    onShareClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_floppy_disk,
            contentDescription = strings.save,
            label = strings.save,
            onClick = onSaveClick
        )
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_copy,
            contentDescription = strings.copy,
            label = strings.copy,
            onClick = onCopyClick
        )
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_share_network,
            contentDescription = strings.share,
            label = strings.share,
            onClick = onShareClick
        )
        IconActionButton(
            iconRes = R.drawable.ic_phosphor_trash,
            contentDescription = strings.reset,
            label = strings.reset,
            tint = colors.danger,
            onClick = onResetClick
        )
    }
}
