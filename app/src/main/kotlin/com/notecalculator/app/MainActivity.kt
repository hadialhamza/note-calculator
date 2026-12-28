package com.notecalculator.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.notecalculator.app.domain.format.SummaryCardData
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.Language
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.ThemeMode
import com.notecalculator.app.ui.NoteViewModelFactory
import com.notecalculator.app.ui.calculator.CalculatorFeedback
import com.notecalculator.app.ui.calculator.CalculatorScreen
import com.notecalculator.app.ui.calculator.CalculatorUiState
import com.notecalculator.app.ui.calculator.CalculatorViewModel
import com.notecalculator.app.ui.history.HistoryScreen
import com.notecalculator.app.ui.history.HistoryUiState
import com.notecalculator.app.ui.history.HistoryViewModel
import com.notecalculator.app.ui.platform.PlatformActions
import com.notecalculator.app.ui.platform.SummaryCardRenderer
import com.notecalculator.app.ui.settings.SettingsSheet
import com.notecalculator.app.ui.settings.SettingsUiState
import com.notecalculator.app.ui.settings.SettingsViewModel
import com.notecalculator.app.ui.theme.NoteTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppDestination {
    CALCULATOR,
    HISTORY
}

internal data class NoteCalculatorCallbacks(
    val onUpdateCount: (NoteDenomination, Boolean, String) -> Unit,
    val onStepCount: (NoteDenomination, Boolean, Int) -> Unit,
    val onToggleBundleMode: () -> Unit,
    val onSetTarget: (String?) -> Unit,
    val onSaveSession: (String?) -> Unit,
    val onLoadSession: (CashSession) -> Unit,
    val onResetAll: () -> Unit,
    val onBuildCopyText: () -> String,
    val onBuildCalcCard: () -> SummaryCardData,
    val onReportFeedback: (CalculatorFeedback?) -> Unit,
    val onSearchQueryChange: (String) -> Unit,
    val onSelectSession: (CashSession?) -> Unit,
    val onBuildSessionCard: (CashSession) -> SummaryCardData,
    val onDeleteSession: (Long) -> Unit,
    val onClearHistoryError: () -> Unit,
    val onSelectLanguage: (Language) -> Unit,
    val onSelectThemeMode: (ThemeMode) -> Unit,
    val onToggleBengaliNumerals: (Boolean) -> Unit,
    val onBundleSizeInputChange: (String) -> Unit,
    val onSaveBundleSize: () -> Unit,
    val onResetSettingsDraft: () -> Unit
)

/**
 * Entry point activity hosting the single-module Compose UI with hoisted ViewModel states.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as NoteCalculatorApp).container
        val provider = ViewModelProvider(this, NoteViewModelFactory(container))
        val calcVm = provider[CalculatorViewModel::class.java]
        val historyVm = provider[HistoryViewModel::class.java]
        val settingsVm = provider[SettingsViewModel::class.java]
        val renderer = SummaryCardRenderer(this, container.ioDispatcher)
        val callbacks = buildCallbacks(calcVm, historyVm, settingsVm)
        setContent {
            val calcState by calcVm.uiState.collectAsStateWithLifecycle()
            val historyState by historyVm.uiState.collectAsStateWithLifecycle()
            val settingsState by settingsVm.uiState.collectAsStateWithLifecycle()
            NoteCalculatorRoot(calcState, historyState, settingsState, callbacks, renderer)
        }
    }

    private fun buildCallbacks(
        calcVm: CalculatorViewModel,
        historyVm: HistoryViewModel,
        settingsVm: SettingsViewModel
    ) = NoteCalculatorCallbacks(
        onUpdateCount = calcVm::updateCount,
        onStepCount = calcVm::stepCount,
        onToggleBundleMode = calcVm::toggleBundleMode,
        onSetTarget = calcVm::setTargetAmount,
        onSaveSession = calcVm::saveSession,
        onLoadSession = calcVm::loadSession,
        onResetAll = calcVm::resetAll,
        onBuildCopyText = calcVm::buildCopyText,
        onBuildCalcCard = calcVm::buildShareCardData,
        onReportFeedback = calcVm::reportFeedback,
        onSearchQueryChange = historyVm::updateSearchQuery,
        onSelectSession = historyVm::selectSession,
        onBuildSessionCard = historyVm::buildShareCardData,
        onDeleteSession = historyVm::deleteSession,
        onClearHistoryError = historyVm::clearError,
        onSelectLanguage = settingsVm::selectLanguage,
        onSelectThemeMode = settingsVm::selectThemeMode,
        onToggleBengaliNumerals = settingsVm::setBengaliNumerals,
        onBundleSizeInputChange = settingsVm::updateBundleSizeInput,
        onSaveBundleSize = { settingsVm.saveBundleSize() },
        onResetSettingsDraft = settingsVm::resetTransientState
    )
}

@Composable
internal fun NoteCalculatorRoot(
    calcState: CalculatorUiState,
    historyState: HistoryUiState,
    settingsState: SettingsUiState,
    callbacks: NoteCalculatorCallbacks,
    renderer: SummaryCardRenderer
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentCallbacks by rememberUpdatedState(callbacks)
    var destination by rememberSaveable { mutableStateOf(AppDestination.CALCULATOR) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var isSharing by remember { mutableStateOf(false) }
    var shareFailedVisible by remember { mutableStateOf(false) }

    LaunchedEffect(shareFailedVisible) {
        if (shareFailedVisible) {
            delay(SHARE_ERROR_DURATION_MS)
            shareFailedVisible = false
        }
    }

    val shareCard: (SummaryCardData, Language, String) -> Unit = { cardData, language, chooserTitle ->
        if (!isSharing) {
            isSharing = true
            scope.launch {
                try {
                    val ok = renderAndShare(context, renderer, cardData, language, chooserTitle)
                    if (!ok) shareFailedVisible = true
                } finally {
                    isSharing = false
                }
            }
        }
    }

    NoteTheme(language = settingsState.settings.language, themeMode = settingsState.settings.themeMode) {
        MainScreenHost(
            destination = destination,
            showSettings = showSettings,
            shareFailedVisible = shareFailedVisible,
            calcState = calcState,
            historyState = historyState,
            settingsState = settingsState,
            callbacks = currentCallbacks,
            onDestinationChange = { next ->
                if (destination == AppDestination.HISTORY && next == AppDestination.CALCULATOR) {
                    currentCallbacks.onClearHistoryError()
                }
                if (next == AppDestination.HISTORY) currentCallbacks.onReportFeedback(null)
                destination = next
            },
            onToggleSettings = { open ->
                if (!open) currentCallbacks.onResetSettingsDraft()
                showSettings = open
            },
            onShareCard = shareCard
        )
    }
}

@Composable
private fun MainScreenHost(
    destination: AppDestination,
    showSettings: Boolean,
    shareFailedVisible: Boolean,
    calcState: CalculatorUiState,
    historyState: HistoryUiState,
    settingsState: SettingsUiState,
    callbacks: NoteCalculatorCallbacks,
    onDestinationChange: (AppDestination) -> Unit,
    onToggleSettings: (Boolean) -> Unit,
    onShareCard: (SummaryCardData, Language, String) -> Unit
) {
    val context = LocalContext.current
    val strings = NoteTheme.strings
    BackHandler(enabled = destination == AppDestination.HISTORY) {
        onDestinationChange(AppDestination.CALCULATOR)
    }
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
        when (destination) {
            AppDestination.CALCULATOR -> CalculatorScreen(
                state = calcState,
                onUpdateCount = callbacks.onUpdateCount,
                onStepCount = callbacks.onStepCount,
                onToggleBundleMode = callbacks.onToggleBundleMode,
                onSetTarget = callbacks.onSetTarget,
                onSaveSession = callbacks.onSaveSession,
                onCopyClick = {
                    PlatformActions.copyToClipboard(context, strings.appTitle, callbacks.onBuildCopyText())
                    callbacks.onReportFeedback(CalculatorFeedback.COPIED)
                },
                onShareClick = {
                    onShareCard(callbacks.onBuildCalcCard(), calcState.settings.language, strings.shareChooserTitle)
                },
                onResetAll = callbacks.onResetAll,
                onClearFeedback = { callbacks.onReportFeedback(null) },
                onOpenHistory = { onDestinationChange(AppDestination.HISTORY) },
                onOpenSettings = { onToggleSettings(true) }
            )
            AppDestination.HISTORY -> HistoryScreen(
                state = historyState,
                onBack = { onDestinationChange(AppDestination.CALCULATOR) },
                onSearchQueryChange = callbacks.onSearchQueryChange,
                onSelectSession = callbacks.onSelectSession,
                onLoadSession = { session ->
                    callbacks.onLoadSession(session)
                    onDestinationChange(AppDestination.CALCULATOR)
                },
                onShareSession = { session ->
                    val card = callbacks.onBuildSessionCard(session)
                    onShareCard(card, historyState.settings.language, strings.shareChooserTitle)
                },
                onDeleteSession = callbacks.onDeleteSession
            )
        }
        if (shareFailedVisible) {
            ShareErrorBanner(modifier = Modifier.align(Alignment.BottomCenter))
        }
        if (showSettings) {
            SettingsSheet(
                state = settingsState,
                onDismiss = { onToggleSettings(false) },
                onSelectLanguage = callbacks.onSelectLanguage,
                onSelectThemeMode = callbacks.onSelectThemeMode,
                onToggleBengaliNumerals = callbacks.onToggleBengaliNumerals,
                onBundleSizeInputChange = callbacks.onBundleSizeInputChange,
                onSaveBundleSize = callbacks.onSaveBundleSize
            )
        }
    }
}

@Composable
private fun ShareErrorBanner(modifier: Modifier = Modifier) {
    BasicText(
        text = NoteTheme.strings.shareFailedFeedback,
        style = NoteTheme.typography.bodySmall.copy(color = NoteTheme.colors.shortage),
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp)
            .clip(NoteTheme.shapes.input)
            .background(NoteTheme.colors.shortageContainer)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

private suspend fun renderAndShare(
    context: Context,
    renderer: SummaryCardRenderer,
    cardData: SummaryCardData,
    language: Language,
    chooserTitle: String
): Boolean = try {
    val uri = renderer.renderToUri(cardData, language)
    PlatformActions.shareImageCard(context, uri, chooserTitle)
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (_: Exception) {
    false
}

private const val SHARE_ERROR_DURATION_MS = 2_400L
