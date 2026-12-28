package com.notecalculator.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * `-` / numeric input / `+` stepper control with synchronous digit/length filtering,
 * zero haptics, and sequential IME focus support.
 */
@Composable
fun CountStepper(
    valueText: String,
    onValueChange: (String) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    incrementDesc: String,
    decrementDesc: String,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    inputTestTag: String? = null
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val textState = rememberSyncedTextFieldState(value = valueText, onValueChange = onValueChange)
    val digitsFilter = remember { DigitsOnlyInputTransformation(InputLimits.MAX_COUNT_DIGITS) }

    Row(
        modifier = modifier
            .heightIn(min = spacing.minTouchTarget)
            .clip(shapes.input)
            .background(colors.surfaceSubtle)
            .border(spacing.hairline, colors.border, shapes.input),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val inputModifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(if (inputTestTag != null) Modifier.testTag(inputTestTag) else Modifier)
        StepIconButton(R.drawable.ic_phosphor_minus, decrementDesc, onDecrement)
        BasicTextField(
            state = textState,
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = digitsFilter,
            textStyle = NoteTheme.typography.monoInput.copy(
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(colors.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
            onKeyboardAction = { onImeAction() },
            modifier = inputModifier,
            decorator = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (textState.text.isEmpty()) {
                        BasicText(
                            text = "0",
                            style = NoteTheme.typography.monoInput.copy(color = colors.textMuted)
                        )
                    }
                    innerTextField()
                }
            }
        )
        StepIconButton(R.drawable.ic_phosphor_plus, incrementDesc, onIncrement)
    }
}

@Composable
private fun StepIconButton(iconRes: Int, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .widthIn(min = 40.dp)
            .heightIn(min = NoteTheme.spacing.minTouchTarget)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textPrimary),
            modifier = Modifier.size(16.dp)
        )
    }
}
