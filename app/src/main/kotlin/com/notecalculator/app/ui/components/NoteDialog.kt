package com.notecalculator.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.notecalculator.app.R
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Minimal hairline modal dialog container with a unified header and icon-only top-right close action.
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
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicText(
                    text = title,
                    style = NoteTheme.typography.title.copy(color = colors.textPrimary),
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconActionButton(
                    iconRes = R.drawable.ic_phosphor_x,
                    contentDescription = NoteTheme.strings.close,
                    onClick = onDismiss,
                    ghost = true
                )
            }
            HairlineDivider()
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md),
                content = content
            )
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
    destructive: Boolean = false,
    @DrawableRes secondaryIconRes: Int? = null,
    @DrawableRes primaryIconRes: Int? = null,
    secondaryLoading: Boolean = false,
    secondaryEnabled: Boolean = true
) {
    val colors = NoteTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        NoteTextButton(
            label = secondaryLabel,
            onClick = onSecondaryClick,
            background = colors.surfaceSubtle,
            contentColor = colors.textPrimary,
            borderColor = colors.border,
            iconRes = secondaryIconRes,
            isLoading = secondaryLoading,
            enabled = secondaryEnabled,
            modifier = Modifier.weight(1f)
        )
        NoteTextButton(
            label = primaryLabel,
            onClick = onPrimaryClick,
            background = if (destructive) colors.danger else colors.primary,
            contentColor = if (destructive) Color.White else colors.onPrimary,
            iconRes = primaryIconRes,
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
    borderColor: Color = Color.Transparent,
    @DrawableRes iconRes: Int? = null,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val isInteractive = enabled && !isLoading
    Box(
        modifier = modifier
            .height(spacing.buttonHeight)
            .alpha(if (isInteractive) 1f else DISABLED_ALPHA)
            .clip(shapes.input)
            .background(background)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(spacing.hairline, borderColor, shapes.input)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = isInteractive, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                isLoading -> LoadingSpinner(color = contentColor, size = 15.dp)
                iconRes != null -> Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(contentColor),
                    modifier = Modifier.size(16.dp)
                )
            }
            BasicText(
                text = label,
                style = NoteTheme.typography.label.copy(color = contentColor),
                maxLines = 1
            )
        }
    }
}

private const val DISABLED_ALPHA = 0.6f
