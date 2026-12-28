package com.notecalculator.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Neo-bank minimal surface container with a `1.dp` hairline border and zero drop shadow.
 */
@Composable
fun HairlineCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    Column(
        modifier = modifier
            .clip(shapes.card)
            .background(colors.surface)
            .border(spacing.hairline, colors.border, shapes.card)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(contentPadding),
        content = content
    )
}
