package com.notecalculator.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Centered minimal empty-state prompt.
 */
@Composable
fun EmptyStateView(title: String, modifier: Modifier = Modifier, message: String? = null) {
    val colors = NoteTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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
