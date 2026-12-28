package com.notecalculator.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Centered minimal empty-state prompt with optional soft circular icon badge.
 */
@Composable
fun EmptyStateView(
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    @DrawableRes iconRes: Int? = null
) {
    val colors = NoteTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (iconRes != null) {
            Box(
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(NoteTheme.spacing.hairline, colors.border, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(colors.textMuted),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        BasicText(
            text = title,
            style = NoteTheme.typography.title.copy(color = colors.textPrimary, textAlign = TextAlign.Center)
        )
        if (!message.isNullOrBlank()) {
            BasicText(
                text = message,
                style = NoteTheme.typography.body.copy(color = colors.textMuted, textAlign = TextAlign.Center)
            )
        }
    }
}
