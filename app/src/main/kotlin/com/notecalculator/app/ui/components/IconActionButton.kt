package com.notecalculator.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected as semanticsSelected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Minimal hairline button using bundled Phosphor vector icons (no Material Icon or ripple noise).
 */
@Composable
fun IconActionButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    selected: Boolean = false,
    tint: Color? = null
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val bgColor = if (selected) colors.primaryMuted else colors.surface
    val borderColor = if (selected) colors.primary else colors.border
    val resolvedTint = tint ?: if (selected) colors.primary else colors.textPrimary

    Row(
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .clip(shapes.input)
            .background(bgColor)
            .border(spacing.hairline, borderColor, shapes.input)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                if (label == null) this.contentDescription = contentDescription
                if (selected) semanticsSelected = true
            }
            .padding(horizontal = if (label == null) 12.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(resolvedTint),
            modifier = Modifier.size(18.dp)
        )
        if (label != null) {
            BasicText(
                text = label,
                style = NoteTheme.typography.label.copy(color = resolvedTint),
                maxLines = 1
            )
        }
    }
}
