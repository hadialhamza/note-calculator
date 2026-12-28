package com.notecalculator.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Minimal hairline modal dialog container with no Material dependencies.
 */
@Composable
fun NoteDialog(
    title: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(shapes.dialog)
                .background(colors.surface)
                .border(spacing.hairline, colors.border, shapes.dialog)
                .padding(spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.md)
        ) {
            BasicText(
                text = title,
                style = NoteTheme.typography.title.copy(color = colors.textPrimary)
            )
            content()
        }
    }
}

@Composable
fun DialogActionRow(
    secondaryLabel: String,
    onSecondaryClick: () -> Unit,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false
) {
    val colors = NoteTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NoteTextButton(
            label = secondaryLabel,
            onClick = onSecondaryClick,
            background = colors.surfaceSubtle,
            contentColor = colors.textPrimary,
            borderColor = colors.border,
            modifier = Modifier.weight(1f)
        )
        NoteTextButton(
            label = primaryLabel,
            onClick = onPrimaryClick,
            background = if (destructive) colors.danger else colors.primary,
            contentColor = if (destructive) Color.White else colors.onPrimary,
            borderColor = Color.Transparent,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun NoteTextButton(
    label: String,
    onClick: () -> Unit,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    borderColor: Color = Color.Transparent
) {
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    Box(
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .clip(shapes.input)
            .background(background)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(spacing.hairline, borderColor, shapes.input)
                } else {
                    Modifier
                }
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = label,
            style = NoteTheme.typography.label.copy(color = contentColor),
            maxLines = 1
        )
    }
}
