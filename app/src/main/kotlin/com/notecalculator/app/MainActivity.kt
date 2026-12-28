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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.notecalculator.app.ui.components.NoteToastHost
import com.notecalculator.app.ui.components.NoteToastKind
import com.notecalculator.app.ui.components.NoteToastMessage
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
    val onDeleteSession: (Long, (Boolean) -> Unit) -> Unit,
    val onDeleteAllSessions: ((Boolean) -> Unit) -> Unit,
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
        onDeleteAllSessions = historyVm::deleteAllSessions,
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
    var activeToast by remember { mutableStateOf<NoteToastMessage?>(null) }

    LaunchedEffect(activeToast?.token) {
        if (activeToast != null) {
            delay(TOAST_DURATION_MS)
            activeToast = null
        }
    }

    val shareCard: (SummaryCardData, Language, String, String) -> Unit = { cardData, language, chooserTitle, errText ->
        if (!isSharing) {
            isSharing = true
            scope.launch {
                try {
                    val ok = renderAndShare(context, renderer, cardData, language, chooserTitle)
                    if (ok) {
                        delay(SHARE_COOLDOWN_MS)
                    } else {
                        activeToast = NoteToastMessage(errText, NoteToastKind.ERROR)
                    }
                } finally {
                    isSharing = false
                }
            }
        }
    }

    NoteTheme(language = settingsState.settings.language, themeMode = settingsState.settings.themeMode) {
        FeedbackToastEffects(
            calcFeedback = calcState.feedback,
            historyDeleteFailed = historyState.deleteFailed,
            onClearCalcFeedback = { currentCallbacks.onReportFeedback(null) },
            onClearHistoryError = currentCallbacks.onClearHistoryError,
            onShowToast = { text, kind -> activeToast = NoteToastMessage(text, kind) }
        )
        MainScreenHost(
            destination = destination,
            showSettings = showSettings,
            isSharing = isSharing,
            activeToast = activeToast,
            calcState = calcState,
            historyState = historyState,
            settingsState = settingsState,
            callbacks = currentCallbacks,
            onDestinationChange = { next -> destination = next },
            onToggleSettings = { open ->
                if (!open) currentCallbacks.onResetSettingsDraft()
                showSettings = open
            },
            onShowToast = { text, kind -> activeToast = NoteToastMessage(text, kind) },
            onShareCard = shareCard
        )
    }
}

@Composable
private fun FeedbackToastEffects(
    calcFeedback: CalculatorFeedback?,
    historyDeleteFailed: Boolean,
    onClearCalcFeedback: () -> Unit,
    onClearHistoryError: () -> Unit,
    onShowToast: (String, NoteToastKind) -> Unit
) {
    val strings = NoteTheme.strings
    LaunchedEffect(calcFeedback) {
        val feedback = calcFeedback ?: return@LaunchedEffect
        val (text, kind) = when (feedback) {
            CalculatorFeedback.SAVED -> strings.savedFeedback to NoteToastKind.SUCCESS
            CalculatorFeedback.COPIED -> strings.copiedFeedback to NoteToastKind.INFO
            CalculatorFeedback.SAVE_FAILED -> strings.saveFailedFeedback to NoteToastKind.ERROR
            CalculatorFeedback.SHARE_FAILED -> strings.shareFailedFeedback to NoteToastKind.ERROR
        }
        onShowToast(text, kind)
        onClearCalcFeedback()
    }
    LaunchedEffect(historyDeleteFailed) {
        if (historyDeleteFailed) {
            onShowToast(strings.deleteFailedFeedback, NoteToastKind.ERROR)
            onClearHistoryError()
        }
    }
}

@Composable
private fun MainScreenHost(
    destination: AppDestination,
    showSettings: Boolean,
    isSharing: Boolean,
    activeToast: NoteToastMessage?,
    calcState: CalculatorUiState,
    historyState: HistoryUiState,
    settingsState: SettingsUiState,
    callbacks: NoteCalculatorCallbacks,
    onDestinationChange: (AppDestination) -> Unit,
    onToggleSettings: (Boolean) -> Unit,
    onShowToast: (String, NoteToastKind) -> Unit,
    onShareCard: (SummaryCardData, Language, String, String) -> Unit
) {
    val context = LocalContext.current
    val appVersion = remember(context) { readAppVersion(context) }
    BackHandler(enabled = destination == AppDestination.HISTORY) {
        onDestinationChange(AppDestination.CALCULATOR)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoteTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        DestinationContent(
            destination = destination,
            isSharing = isSharing,
            calcState = calcState,
            historyState = historyState,
            callbacks = callbacks,
            onDestinationChange = onDestinationChange,
            onOpenSettings = { onToggleSettings(true) },
            onShowToast = onShowToast,
            onShareCard = onShareCard
        )
        MainOverlays(
            destination = destination,
            showSettings = showSettings,
            activeToast = activeToast,
            settingsState = settingsState,
            savedSessionsCount = historyState.sessions.size,
            appVersion = appVersion,
            callbacks = callbacks,
            onDismissSettings = { onToggleSettings(false) },
            onShowToast = onShowToast,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun DestinationContent(
    destination: AppDestination,
    isSharing: Boolean,
    calcState: CalculatorUiState,
    historyState: HistoryUiState,
    callbacks: NoteCalculatorCallbacks,
    onDestinationChange: (AppDestination) -> Unit,
    onOpenSettings: () -> Unit,
    onShowToast: (String, NoteToastKind) -> Unit,
    onShareCard: (SummaryCardData, Language, String, String) -> Unit
) {
    val context = LocalContext.current
    val strings = NoteTheme.strings
    when (destination) {
        AppDestination.CALCULATOR -> CalculatorScreen(
            state = calcState,
            isSharing = isSharing,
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
                onShareCard(
                    callbacks.onBuildCalcCard(),
                    calcState.settings.language,
                    strings.shareChooserTitle,
                    strings.shareFailedFeedback
                )
            },
            onResetAll = {
                callbacks.onResetAll()
                onShowToast(strings.resetDoneFeedback, NoteToastKind.SUCCESS)
            },
            onOpenHistory = { onDestinationChange(AppDestination.HISTORY) },
            onOpenSettings = onOpenSettings
        )
        AppDestination.HISTORY -> HistoryScreen(
            state = historyState,
            isSharing = isSharing,
            onBack = { onDestinationChange(AppDestination.CALCULATOR) },
            onSearchQueryChange = callbacks.onSearchQueryChange,
            onSelectSession = callbacks.onSelectSession,
            onLoadSession = { session ->
                callbacks.onLoadSession(session)
                onDestinationChange(AppDestination.CALCULATOR)
            },
            onShareSession = { session ->
                onShareCard(
                    callbacks.onBuildSessionCard(session),
                    historyState.settings.language,
                    strings.shareChooserTitle,
                    strings.shareFailedFeedback
                )
            },
            onDeleteSession = { id ->
                callbacks.onDeleteSession(id) { ok ->
                    if (ok) onShowToast(strings.sessionDeletedFeedback, NoteToastKind.SUCCESS)
                }
            }
        )
    }
}

@Composable
private fun MainOverlays(
    destination: AppDestination,
    showSettings: Boolean,
    activeToast: NoteToastMessage?,
    settingsState: SettingsUiState,
    savedSessionsCount: Int,
    appVersion: String,
    callbacks: NoteCalculatorCallbacks,
    onDismissSettings: () -> Unit,
    onShowToast: (String, NoteToastKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = NoteTheme.strings
    activeToast?.let { toast ->
        val bottomOffset = if (destination == AppDestination.CALCULATOR) 72.dp else 16.dp
        NoteToastHost(
            toast = toast,
            modifier = modifier.padding(horizontal = 16.dp, vertical = bottomOffset)
        )
    }
    if (showSettings) {
        SettingsSheet(
            state = settingsState,
            savedSessionsCount = savedSessionsCount,
            appVersion = appVersion,
            onDismiss = onDismissSettings,
            onSelectLanguage = callbacks.onSelectLanguage,
            onSelectThemeMode = callbacks.onSelectThemeMode,
            onToggleBengaliNumerals = callbacks.onToggleBengaliNumerals,
            onBundleSizeInputChange = callbacks.onBundleSizeInputChange,
            onSaveBundleSize = callbacks.onSaveBundleSize,
            onClearAllHistory = {
                callbacks.onDeleteAllSessions { ok ->
                    if (ok) onShowToast(strings.historyClearedFeedback, NoteToastKind.SUCCESS)
                }
            }
        )
    }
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

private fun readAppVersion(context: Context): String = try {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: FALLBACK_VERSION
} catch (_: Exception) {
    FALLBACK_VERSION
}

private const val FALLBACK_VERSION = "1.0.0"
private const val TOAST_DURATION_MS = 2_400L
private const val SHARE_COOLDOWN_MS = 900L
