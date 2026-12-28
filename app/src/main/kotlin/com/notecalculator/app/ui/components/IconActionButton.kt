package com.notecalculator.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
 * Compact hairline or ghost button using bundled Phosphor vector icons (zero Material Icon dependency).
 */
@Composable
fun IconActionButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    selected: Boolean = false,
    ghost: Boolean = false,
    tint: Color? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val isInteractive = enabled && !isLoading
    val palette = resolveIconButtonColors(selected = selected, ghost = ghost, tint = tint)
    val borderModifier = if (palette.border != Color.Transparent) {
        Modifier.border(spacing.hairline, palette.border, shapes.input)
    } else {
        Modifier
    }

    Row(
        modifier = modifier
            .height(spacing.controlHeight)
            .widthIn(min = if (label == null) spacing.controlHeight else 0.dp)
            .alpha(if (isInteractive) 1f else ICON_DISABLED_ALPHA)
            .clip(shapes.input)
            .background(palette.background)
            .then(borderModifier)
            .clickable(enabled = isInteractive, role = Role.Button, onClick = onClick)
            .semantics {
                if (label == null) this.contentDescription = contentDescription
                if (selected) semanticsSelected = true
            }
            .padding(horizontal = if (label == null) 9.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButtonGlyph(iconRes = iconRes, tint = palette.tint, isLoading = isLoading)
        if (label != null) {
            BasicText(
                text = label,
                style = NoteTheme.typography.label.copy(color = palette.tint),
                maxLines = 1
            )
        }
    }
}

private data class IconButtonPalette(val background: Color, val border: Color, val tint: Color)

@Composable
@ReadOnlyComposable
private fun resolveIconButtonColors(selected: Boolean, ghost: Boolean, tint: Color?): IconButtonPalette {
    val colors = NoteTheme.colors
    val background = if (selected) {
        colors.primaryMuted
    } else if (ghost) {
        Color.Transparent
    } else {
        colors.surface
    }
    val border = if (selected) {
        colors.primary
    } else if (ghost) {
        Color.Transparent
    } else {
        colors.border
    }
    val resolvedTint = tint ?: if (selected) colors.primary else colors.textPrimary
    return IconButtonPalette(background = background, border = border, tint = resolvedTint)
}

@Composable
private fun IconButtonGlyph(@DrawableRes iconRes: Int, tint: Color, isLoading: Boolean) {
    if (isLoading) {
        LoadingSpinner(color = tint, size = 15.dp)
    } else {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(tint),
            modifier = Modifier.size(17.dp)
        )
    }
}

private const val ICON_DISABLED_ALPHA = 0.55f
