package com.notecalculator.app.ui.calculator

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.components.NoteTextField
import com.notecalculator.app.ui.theme.NoteTheme

@Composable
fun ResetConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val strings = NoteTheme.strings
    NoteDialog(title = strings.resetTitle, onDismiss = onDismiss) {
        BasicText(
            text = strings.resetMessage,
            style = NoteTheme.typography.body.copy(color = NoteTheme.colors.textSecondary)
        )
        DialogActionRow(
            secondaryLabel = strings.cancel,
            onSecondaryClick = onDismiss,
            primaryLabel = strings.reset,
            onPrimaryClick = onConfirm,
            destructive = true
        )
    }
}

@Composable
fun TargetAmountDialog(initialTarget: Long?, onDismiss: () -> Unit, onSave: (String?) -> Unit) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    var raw by remember(initialTarget) { mutableStateOf(initialTarget?.toString().orEmpty()) }
    NoteDialog(title = strings.setTarget, onDismiss = onDismiss) {
        NoteTextField(
            value = raw,
            onValueChange = { raw = it },
            placeholder = strings.targetHint,
            keyboardType = KeyboardType.Number,
            useMono = true,
            maxDigits = InputLimits.MAX_TARGET_DIGITS,
            onImeAction = { onSave(raw.ifBlank { null }) }
        )
        if (initialTarget != null) {
            NoteTextButton(
                label = strings.clearTarget,
                onClick = { onSave(null) },
                background = colors.surfaceSubtle,
                contentColor = colors.danger,
                borderColor = colors.border
            )
        }
        DialogActionRow(
            secondaryLabel = strings.cancel,
            onSecondaryClick = onDismiss,
            primaryLabel = strings.confirm,
            onPrimaryClick = { onSave(raw.ifBlank { null }) }
        )
    }
}

@Composable
fun SaveSessionDialog(initialTitle: String?, onDismiss: () -> Unit, onSave: (String?) -> Unit) {
    val strings = NoteTheme.strings
    var title by remember(initialTitle) { mutableStateOf(initialTitle.orEmpty()) }
    NoteDialog(title = strings.saveSessionTitle, onDismiss = onDismiss) {
        NoteTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = strings.sessionLabelHint,
            onImeAction = { onSave(title) }
        )
        DialogActionRow(
            secondaryLabel = strings.cancel,
            onSecondaryClick = onDismiss,
            primaryLabel = strings.save,
            onPrimaryClick = { onSave(title) }
        )
    }
}
