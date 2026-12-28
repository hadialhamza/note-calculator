package com.notecalculator.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.notecalculator.app.ui.theme.NoteTheme
import kotlinx.coroutines.flow.distinctUntilChanged

private const val BENGALI_ZERO = '\u09E6'
private const val BENGALI_NINE = '\u09EF'

/**
 * Synchronously rejects non-digit characters and enforces an optional maximum digit count.
 * Supports both ASCII (`0–9`) and Bengali (`০–৯`) numerals.
 */
internal class DigitsOnlyInputTransformation(private val maxDigits: Int?) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val raw = asCharSequence()
        val cleaned = buildString(raw.length) {
            for (ch in raw) {
                val isDigit = ch in '0'..'9' || ch in BENGALI_ZERO..BENGALI_NINE
                if (isDigit && (maxDigits == null || length < maxDigits)) {
                    append(ch)
                }
            }
        }
        if (cleaned != raw.toString()) {
            replace(0, length, cleaned)
        }
    }
}

/**
 * Synchronizes a state-based [TextFieldState] with an external unidirectional string value.
 */
@Composable
internal fun rememberSyncedTextFieldState(value: String, onValueChange: (String) -> Unit): TextFieldState {
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val textState = rememberTextFieldState(initialText = value)

    LaunchedEffect(value) {
        if (textState.text.toString() != value) {
            textState.setTextAndPlaceCursorAtEnd(value)
        }
    }
    LaunchedEffect(textState) {
        snapshotFlow { textState.text.toString() }
            .distinctUntilChanged()
            .collect { text ->
                if (text != currentValue) currentOnValueChange(text)
            }
    }
    return textState
}

/**
 * Compact hairline text input field built on modern state-based [BasicTextField] with optional icons.
 */
@Composable
fun NoteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
    isError: Boolean = false,
    useMono: Boolean = false,
    maxDigits: Int? = null,
    @DrawableRes leadingIconRes: Int? = null,
    @DrawableRes trailingIconRes: Int? = null,
    trailingIconDesc: String? = null,
    onTrailingIconClick: (() -> Unit)? = null
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val baseStyle = if (useMono) NoteTheme.typography.monoInput else NoteTheme.typography.body
    val borderColor = if (isError) colors.danger else colors.border
    val textState = rememberSyncedTextFieldState(value = value, onValueChange = onValueChange)
    val transformation = if (keyboardType == KeyboardType.Number) DigitsOnlyInputTransformation(maxDigits) else null

    BasicTextField(
        state = textState,
        lineLimits = TextFieldLineLimits.SingleLine,
        inputTransformation = transformation,
        textStyle = baseStyle.copy(color = colors.textPrimary),
        cursorBrush = SolidColor(colors.primary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        onKeyboardAction = { onImeAction() },
        modifier = modifier
            .fillMaxWidth()
            .height(spacing.inputHeight)
            .clip(shapes.input)
            .background(colors.surfaceSubtle)
            .border(spacing.hairline, borderColor, shapes.input)
            .padding(horizontal = 10.dp),
        decorator = { innerTextField ->
            NoteTextFieldDecorator(
                isEmpty = textState.text.isEmpty(),
                placeholder = placeholder,
                baseStyle = baseStyle,
                leadingIconRes = leadingIconRes,
                trailingIconRes = trailingIconRes,
                trailingIconDesc = trailingIconDesc,
                onTrailingIconClick = onTrailingIconClick,
                content = innerTextField
            )
        }
    )
}

@Composable
private fun NoteTextFieldDecorator(
    isEmpty: Boolean,
    placeholder: String,
    baseStyle: androidx.compose.ui.text.TextStyle,
    @DrawableRes leadingIconRes: Int?,
    @DrawableRes trailingIconRes: Int?,
    trailingIconDesc: String?,
    onTrailingIconClick: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    val colors = NoteTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIconRes != null) {
            Image(
                painter = painterResource(leadingIconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.textMuted),
                modifier = Modifier.size(16.dp)
            )
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (isEmpty) {
                BasicText(text = placeholder, style = baseStyle.copy(color = colors.textMuted), maxLines = 1)
            }
            content()
        }
        if (trailingIconRes != null && onTrailingIconClick != null) {
            TrailingIconButton(
                iconRes = trailingIconRes,
                description = trailingIconDesc,
                onClick = onTrailingIconClick
            )
        }
    }
}

@Composable
private fun TrailingIconButton(@DrawableRes iconRes: Int, description: String?, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(NoteTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { description?.let { contentDescription = it } },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textMuted),
            modifier = Modifier.size(14.dp)
        )
    }
}
