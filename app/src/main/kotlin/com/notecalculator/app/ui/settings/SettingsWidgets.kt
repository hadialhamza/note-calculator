package com.notecalculator.app.ui.settings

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.theme.NoteTheme

@Composable
internal fun SettingsGroupCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    val colors = NoteTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(
            text = title.uppercase(),
            style = NoteTheme.typography.bodySmall.copy(color = colors.textMuted),
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(NoteTheme.shapes.card)
                .background(colors.surface)
                .border(NoteTheme.spacing.hairline, colors.border, NoteTheme.shapes.card),
            content = content
        )
    }
}

@Composable
internal fun SettingRowHeader(@DrawableRes iconRes: Int, title: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textSecondary),
            modifier = Modifier.size(16.dp)
        )
        BasicText(
            text = title,
            style = NoteTheme.typography.sectionLabel.copy(color = NoteTheme.colors.textPrimary)
        )
    }
}

@Composable
internal fun SettingIconBadge(@DrawableRes iconRes: Int) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(NoteTheme.colors.surfaceSubtle),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textSecondary),
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
internal fun SettingPresetChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(NoteTheme.shapes.pill)
            .background(if (selected) colors.primaryMuted else colors.surfaceSubtle)
            .border(
                NoteTheme.spacing.hairline,
                if (selected) colors.primary else colors.border,
                NoteTheme.shapes.pill
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        BasicText(
            text = label,
            style = NoteTheme.typography.monoSmall.copy(color = if (selected) colors.primary else colors.textPrimary),
            maxLines = 1
        )
    }
}

@Composable
internal fun SettingSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null
) {
    val colors = NoteTheme.colors
    NoteTextButton(
        label = label,
        onClick = onClick,
        background = if (selected) colors.primaryMuted else colors.surfaceSubtle,
        contentColor = if (selected) colors.primary else colors.textPrimary,
        borderColor = if (selected) colors.primary else colors.border,
        iconRes = iconRes,
        modifier = modifier
    )
}
