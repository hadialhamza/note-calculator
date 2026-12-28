package com.notecalculator.app.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.notecalculator.app.R
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.ui.components.BottomSheetContainer
import com.notecalculator.app.ui.components.DialogActionRow
import com.notecalculator.app.ui.components.HairlineDivider
import com.notecalculator.app.ui.components.NoteDialog
import com.notecalculator.app.ui.components.NoteSwitch
import com.notecalculator.app.ui.components.NoteTextButton
import com.notecalculator.app.ui.components.NoteTextField
import com.notecalculator.app.ui.theme.NoteTheme

private val BUNDLE_PRESETS = listOf(50, 100, 200, 500)
private const val PREVIEW_SAMPLE_AMOUNT = 1_250L

/**
 * Rich grouped Neo-Bank bottom sheet for language, theme, numeral preview, bundle presets, data, and app info.
 */
@Composable
fun SettingsSheet(
    state: SettingsUiState,
    savedSessionsCount: Int,
    appVersion: String,
    onDismiss: () -> Unit,
    onSelectLanguage: (Language) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleBengaliNumerals: (Boolean) -> Unit,
    onBundleSizeInputChange: (String) -> Unit,
    onSaveBundleSize: () -> Unit,
    onClearAllHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    var showClearConfirm by rememberSaveable { mutableStateOf(false) }

    BottomSheetContainer(title = strings.settings, onDismiss = onDismiss, modifier = modifier) {
        SettingsGroupCard(title = strings.sectionAppearance) {
            LanguageSelectorRow(state.settings.language, onSelectLanguage)
            HairlineDivider()
            ThemeSelectorRow(state.settings.themeMode, onSelectThemeMode)
            HairlineDivider()
            NumeralsToggleRow(checked = state.settings.useBengaliNumerals, onCheckedChange = onToggleBengaliNumerals)
        }
        SettingsGroupCard(title = strings.sectionCalculation) {
            BundleSizeSection(state, onBundleSizeInputChange, onSaveBundleSize)
        }
        SettingsGroupCard(title = strings.sectionData) {
            DataSection(
                savedSessionsCount = savedSessionsCount,
                useBengaliNumerals = state.settings.useBengaliNumerals,
                onRequestClear = { showClearConfirm = true }
            )
        }
        SettingsGroupCard(title = strings.sectionAbout) {
            AboutSection(appVersion = appVersion)
        }
        if (state.saveFailed) {
            BasicText(
                text = strings.saveFailedFeedback,
                style = NoteTheme.typography.bodySmall.copy(color = NoteTheme.colors.danger)
            )
        }
    }

    if (showClearConfirm) {
        NoteDialog(title = strings.clearHistoryTitle, onDismiss = { showClearConfirm = false }) {
            BasicText(
                text = strings.clearHistoryMessage,
                style = NoteTheme.typography.body.copy(color = NoteTheme.colors.textSecondary)
            )
            DialogActionRow(
                secondaryLabel = strings.cancel,
                onSecondaryClick = { showClearConfirm = false },
                primaryLabel = strings.delete,
                onPrimaryClick = {
                    showClearConfirm = false
                    onClearAllHistory()
                },
                destructive = true,
                primaryIconRes = R.drawable.ic_phosphor_trash
            )
        }
    }
}

@Composable
private fun LanguageSelectorRow(current: Language, onSelect: (Language) -> Unit) {
    val strings = NoteTheme.strings
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingRowHeader(R.drawable.ic_phosphor_globe, strings.languageTitle)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingSegmentButton(
                label = strings.languageBangla,
                selected = current == Language.BN,
                onClick = { onSelect(Language.BN) },
                iconRes = if (current == Language.BN) R.drawable.ic_phosphor_check else null,
                modifier = Modifier.weight(1f)
            )
            SettingSegmentButton(
                label = strings.languageEnglish,
                selected = current == Language.EN,
                onClick = { onSelect(Language.EN) },
                iconRes = if (current == Language.EN) R.drawable.ic_phosphor_check else null,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ThemeSelectorRow(current: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    val strings = NoteTheme.strings
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingRowHeader(R.drawable.ic_phosphor_sun, strings.themeTitle)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SettingSegmentButton(
                label = strings.themeSystem,
                selected = current == ThemeMode.SYSTEM,
                onClick = { onSelect(ThemeMode.SYSTEM) },
                iconRes = R.drawable.ic_phosphor_device_mobile,
                modifier = Modifier.weight(1f)
            )
            SettingSegmentButton(
                label = strings.themeLight,
                selected = current == ThemeMode.LIGHT,
                onClick = { onSelect(ThemeMode.LIGHT) },
                iconRes = R.drawable.ic_phosphor_sun,
                modifier = Modifier.weight(1f)
            )
            SettingSegmentButton(
                label = strings.themeDark,
                selected = current == ThemeMode.DARK,
                onClick = { onSelect(ThemeMode.DARK) },
                iconRes = R.drawable.ic_phosphor_moon,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NumeralsToggleRow(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = NoteTheme.colors
    val strings = NoteTheme.strings
    val preview = NumeralFormatter.formatTaka(PREVIEW_SAMPLE_AMOUNT, checked)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingIconBadge(R.drawable.ic_phosphor_hash)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(
                    text = strings.bengaliNumeralsTitle,
                    style = NoteTheme.typography.sectionLabel.copy(color = colors.textPrimary)
                )
                BasicText(
                    text = "${strings.numeralPreviewLabel}: $preview",
                    style = NoteTheme.typography.monoSmall.copy(color = colors.textMuted)
                )
            }
        }
        NoteSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun BundleSizeSection(state: SettingsUiState, onChange: (String) -> Unit, onSave: () -> Unit) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingRowHeader(R.drawable.ic_phosphor_stack, strings.defaultBundleSizeTitle)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BUNDLE_PRESETS.forEach { preset ->
                val isSelected = state.settings.defaultBundleSize == preset && !state.isBundleSizeDirty
                val presetText = NumeralFormatter.formatCount(preset.toLong(), state.settings.useBengaliNumerals)
                SettingPresetChip(
                    label = presetText,
                    selected = isSelected,
                    onClick = {
                        onChange(preset.toString())
                        onSave()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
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
                contentColor = colors.onPrimary,
                iconRes = R.drawable.ic_phosphor_check
            )
        }
        BasicText(
            text = if (state.bundleSizeError) strings.invalidBundleSizeError else strings.bundleSizeRangeHint,
            style = NoteTheme.typography.bodySmall.copy(
                color = if (state.bundleSizeError) colors.danger else colors.textMuted
            )
        )
    }
}

@Composable
private fun DataSection(savedSessionsCount: Int, useBengaliNumerals: Boolean, onRequestClear: () -> Unit) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    val countLabel = strings.formatSavedSessionsCount(
        NumeralFormatter.formatCount(savedSessionsCount.toLong(), useBengaliNumerals),
        isSingular = savedSessionsCount == 1
    )
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingIconBadge(R.drawable.ic_phosphor_clock_counter_clockwise)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(
                    text = strings.history,
                    style = NoteTheme.typography.sectionLabel.copy(color = colors.textPrimary)
                )
                BasicText(
                    text = countLabel,
                    style = NoteTheme.typography.bodySmall.copy(color = colors.textMuted)
                )
            }
        }
        NoteTextButton(
            label = strings.delete,
            onClick = onRequestClear,
            background = colors.surfaceSubtle,
            contentColor = colors.danger,
            borderColor = colors.border,
            iconRes = R.drawable.ic_phosphor_trash,
            enabled = savedSessionsCount > 0
        )
    }
}

@Composable
private fun AboutSection(appVersion: String) {
    val strings = NoteTheme.strings
    val colors = NoteTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_brand_logo),
                contentDescription = null,
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp))
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                BasicText(
                    text = strings.appTitle,
                    style = NoteTheme.typography.sectionLabel.copy(color = colors.textPrimary)
                )
                BasicText(
                    text = strings.offlineTagline,
                    style = NoteTheme.typography.bodySmall.copy(color = colors.textMuted)
                )
            }
        }
        BasicText(
            text = "v$appVersion",
            style = NoteTheme.typography.monoSmall.copy(color = colors.primary)
        )
    }
}
