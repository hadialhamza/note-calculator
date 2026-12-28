package com.notecalculator.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.ui.theme.NoteTheme

enum class NoteToastKind {
    SUCCESS,
    INFO,
    ERROR
}

data class NoteToastMessage(val text: String, val kind: NoteToastKind, val token: Long = System.nanoTime())

/**
 * Floating high-contrast pill toast overlay that never shifts screen layout.
 */
@Composable
fun NoteToastHost(toast: NoteToastMessage, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    val shape = RoundedCornerShape(999.dp)
    val (iconRes, iconTint) = when (toast.kind) {
        NoteToastKind.SUCCESS -> R.drawable.ic_phosphor_check_circle to Color(0xFF34D399)
        NoteToastKind.INFO -> R.drawable.ic_phosphor_copy to Color(0xFF6EE7B7)
        NoteToastKind.ERROR -> R.drawable.ic_phosphor_warning_circle to Color(0xFFF87171)
    }
    Row(
        modifier = modifier
            .clip(shape)
            .background(colors.toastBackground)
            .border(NoteTheme.spacing.hairline, Color.White.copy(alpha = BORDER_ALPHA), shape)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(iconTint),
            modifier = Modifier.size(16.dp)
        )
        BasicText(
            text = toast.text,
            style = NoteTheme.typography.label.copy(color = colors.toastContent),
            maxLines = 1
        )
    }
}

private const val BORDER_ALPHA = 0.12f
