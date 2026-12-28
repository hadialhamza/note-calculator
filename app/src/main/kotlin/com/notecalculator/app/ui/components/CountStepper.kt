package com.notecalculator.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Compact `-` / numeric input / `+` stepper with subtle hairline dividers,
 * synchronous digit/length filtering, zero haptics, and sequential IME focus support.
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
    compact: Boolean = false,
    focusRequester: FocusRequester? = null,
    inputTestTag: String? = null
) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val spacing = NoteTheme.spacing
    val stepperHeight = if (compact) COMPACT_STEPPER_HEIGHT else spacing.controlHeight
    val textState = rememberSyncedTextFieldState(value = valueText, onValueChange = onValueChange)
    val digitsFilter = remember { DigitsOnlyInputTransformation(InputLimits.MAX_COUNT_DIGITS) }

    Row(
        modifier = modifier
            .height(stepperHeight)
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
        StepIconButton(R.drawable.ic_phosphor_minus, decrementDesc, STEP_BTN_WIDTH, onDecrement)
        StepperVerticalDivider()
        BasicTextField(
            state = textState,
            lineLimits = TextFieldLineLimits.SingleLine,
            inputTransformation = digitsFilter,
            textStyle = (if (compact) NoteTheme.typography.monoSubtotal else NoteTheme.typography.monoInput).copy(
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
                            style = (
                                if (compact) NoteTheme.typography.monoSubtotal else NoteTheme.typography.monoInput
                                ).copy(color = colors.textMuted)
                        )
                    }
                    innerTextField()
                }
            }
        )
        StepperVerticalDivider()
        StepIconButton(R.drawable.ic_phosphor_plus, incrementDesc, STEP_BTN_WIDTH, onIncrement)
    }
}

@Composable
private fun StepperVerticalDivider() {
    Box(
        modifier = Modifier
            .width(NoteTheme.spacing.hairline)
            .fillMaxHeight(fraction = 0.55f)
            .background(NoteTheme.colors.border)
    )
}

@Composable
private fun StepIconButton(iconRes: Int, description: String, width: Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NoteTheme.colors.textPrimary),
            modifier = Modifier.size(14.dp)
        )
    }
}

private val COMPACT_STEPPER_HEIGHT = 32.dp
private val STEP_BTN_WIDTH = 34.dp
