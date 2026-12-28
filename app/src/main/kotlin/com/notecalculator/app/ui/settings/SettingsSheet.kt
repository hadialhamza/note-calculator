package com.notecalculator.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.ui.components.IconActionButton
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.components.NoteTextField
import com.notecalculator.app.ui.theme.NoteTheme

/**
 * Settings modal allowing instant language, theme, numeral style, and default bundle size updates.
 */
@Composable
fun SettingsSheet(
    state: SettingsUiState,
    onDismiss: () -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleBengaliNumerals: (Boolean) -> Unit,
    onBundleSizeInputChange: (String) -> Unit,
    onSaveBundleSize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors

    NoteDialog(title = strings.settings, onDismiss = onDismiss, modifier = modifier) {
        LanguageSelectorRow(state.settings.language, onSelectLanguage)
        ThemeSelectorRow(state.settings.themeMode, onSelectThemeMode)
        NumeralsToggleRow(
            checked = state.settings.useBengaliNumerals,
            label = strings.bengaliNumeralsTitle,
            onCheckedChange = onToggleBengaliNumerals
        )
        BundleSizeSection(state, onBundleSizeInputChange, onSaveBundleSize)
        if (state.saveFailed) {
            BasicText(
                text = strings.saveFailedFeedback,
                style = NoteTheme.typography.bodySmall.copy(color = colors.danger)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconActionButton(
                iconRes = R.drawable.ic_phosphor_x,
                contentDescription = strings.close,
                label = strings.close,
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun LanguageSelectorRow(current: Language, onSelect: (Language) -> Unit) {
    val strings = NoteTheme.strings
    SectionLabel(strings.languageTitle)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SegmentButton(strings.languageBangla, current == Language.BN, { onSelect(Language.BN) }, Modifier.weight(1f))
        SegmentButton(strings.languageEnglish, current == Language.EN, { onSelect(Language.EN) }, Modifier.weight(1f))
    }
}

@Composable
private fun ThemeSelectorRow(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val strings = NoteTheme.strings
    SectionLabel(strings.themeTitle)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SegmentButton(strings.themeSystem, current == ThemeMode.SYSTEM, {
            onSelect(ThemeMode.SYSTEM)
        }, Modifier.weight(1f))
        SegmentButton(strings.themeLight, current == ThemeMode.LIGHT, {
            onSelect(ThemeMode.LIGHT)
        }, Modifier.weight(1f))
        SegmentButton(strings.themeDark, current == ThemeMode.DARK, { onSelect(ThemeMode.DARK) }, Modifier.weight(1f))
    }
}

@Composable
private fun BundleSizeSection(state: SettingsUiState, onChange: (String) -> Unit, onSave: () -> Unit) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    SectionLabel(strings.defaultBundleSizeTitle)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NoteTextField(
            value = state.bundleSizeInput,
            onValueChange = onChange,
            placeholder = InputLimits.DEFAULT_BUNDLE_SIZE.toString(),
            keyboardType = KeyboardType.Number,
            useMono = true,
            maxDigits = 4,
            isError = state.bundleSizeError,
            onImeAction = onSave,
            modifier = Modifier.weight(1f)
        )
        NoteTextButton(
            label = strings.save,
            onClick = onSave,
            background = colors.primary,
            contentColor = colors.onPrimary
        )
    }
    if (state.bundleSizeError) {
        BasicText(
            text = strings.invalidBundleSizeError,
            style = NoteTheme.typography.bodySmall.copy(color = colors.danger)
        )
    }
}

@Composable
private fun NumeralsToggleRow(checked: Boolean, label: String, onCheckedChange: (Boolean) -> Unit) {
    val colors = NoteTheme.colors
    val shapes = NoteTheme.shapes
    val bg = if (checked) colors.primaryMuted else colors.surfaceSubtle
    val border = if (checked) colors.primary else colors.border
    val fg = if (checked) colors.primary else colors.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NoteTheme.spacing.minTouchTarget)
            .clip(shapes.input)
            .background(bg)
            .border(NoteTheme.spacing.hairline, border, shapes.input)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicText(text = label, style = NoteTheme.typography.label.copy(color = fg))
        BasicText(
            text = if (checked) "ON" else "OFF",
            style = NoteTheme.typography.monoSmall.copy(color = fg)
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    BasicText(
        text = text,
        style = NoteTheme.typography.sectionLabel.copy(color = NoteTheme.colors.textSecondary)
    )
}

@Composable
private fun SegmentButton(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = NoteTheme.colors
    NoteTextButton(
        label = label,
        onClick = onClick,
        background = if (selected) colors.primaryMuted else colors.surfaceSubtle,
        contentColor = if (selected) colors.primary else colors.textPrimary,
        borderColor = if (selected) colors.primary else colors.border,
        modifier = modifier
    )
}
