package com.notecalculator.app.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.format.NumberToWordsConverter
import com.notecalculator.app.domain.format.SummaryCardData
import com.notecalculator.app.domain.format.SummaryCardDataBuilder
import com.notecalculator.app.domain.format.SummaryFormatter
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.model.NoteDenomination
import com.notecalculator.app.domain.model.NoteEntry
import com.notecalculator.app.domain.repository.HistoryRepository
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.domain.validation.InputLimits
import com.notecalculator.app.domain.validation.InputSanitizer
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State holder managing live note calculation, bundle mode, target matching, save/load, and share payloads.
 */
class CalculatorViewModel(
    private val calculationEngine: CashCalculationEngine,
    private val historyRepository: HistoryRepository,
    private val preferencesRepository: PreferencesRepository,
    private val clockMillis: () -> Long = System::currentTimeMillis,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {
    private var sessionGeneration = 0L

    private val _uiState = MutableStateFlow(
        buildCalculatorState(
            calculationEngine = calculationEngine,
            entries = calculationEngine.defaultEntries(),
            bundleModeEnabled = false,
            targetAmount = null,
            activeTitle = null,
            settings = AppSettings()
        )
    )
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.settings.collect { newSettings ->
                _uiState.update { current ->
                    val updatedEntries = current.entries.map { entry ->
                        if (entry.bundleCount == 0 && entry.bundleSize != newSettings.defaultBundleSize) {
                            entry.copy(bundleSize = newSettings.defaultBundleSize)
                        } else {
                            entry
                        }
                    }
                    if (newSettings == current.settings && updatedEntries == current.entries) {
                        current
                    } else {
                        buildCalculatorState(
                            calculationEngine = calculationEngine,
                            entries = updatedEntries,
                            bundleModeEnabled = current.bundleModeEnabled,
                            targetAmount = current.targetAmount,
                            activeTitle = current.activeTitle,
                            settings = newSettings,
                            feedback = current.feedback
                        )
                    }
                }
            }
        }
    }

    fun updateCount(denomination: NoteDenomination, isBundle: Boolean, raw: String) {
        val sanitized = InputSanitizer.sanitizeNoteCount(raw)
        _uiState.update { current ->
            val updated = current.entries.map { entry ->
                updateEntryCount(entry, denomination, isBundle, sanitized, current.settings.defaultBundleSize)
            }
            buildCalculatorState(
                calculationEngine = calculationEngine,
                entries = updated,
                bundleModeEnabled = current.bundleModeEnabled,
                targetAmount = current.targetAmount,
                activeTitle = current.activeTitle,
                settings = current.settings,
                feedback = current.feedback
            )
        }
    }

    fun stepCount(denomination: NoteDenomination, isBundle: Boolean, delta: Int) {
        _uiState.update { current ->
            val updated = current.entries.map { entry ->
                if (entry.denomination != denomination) {
                    entry
                } else {
                    val base = if (isBundle) entry.bundleCount else entry.looseCount
                    val next = (base.toLong() + delta.toLong())
                        .coerceIn(0L, InputLimits.MAX_NOTE_COUNT.toLong())
                        .toInt()
                    updateEntryCount(entry, denomination, isBundle, next, current.settings.defaultBundleSize)
                }
            }
            buildCalculatorState(
                calculationEngine = calculationEngine,
                entries = updated,
                bundleModeEnabled = current.bundleModeEnabled,
                targetAmount = current.targetAmount,
                activeTitle = current.activeTitle,
                settings = current.settings,
                feedback = current.feedback
            )
        }
    }

    fun toggleBundleMode() {
        _uiState.update { it.copy(bundleModeEnabled = !it.bundleModeEnabled) }
    }

    fun setTargetAmount(raw: String?) {
        val parsed = raw?.let(InputSanitizer::sanitizeTargetAmount)
        _uiState.update { current ->
            buildCalculatorState(
                calculationEngine = calculationEngine,
                entries = current.entries,
                bundleModeEnabled = current.bundleModeEnabled,
                targetAmount = parsed,
                activeTitle = current.activeTitle,
                settings = current.settings,
                feedback = current.feedback
            )
        }
    }

    fun saveSession(title: String?) {
        val snapshot = _uiState.value
        val cleanedTitle = title?.trim()?.takeIf(String::isNotEmpty)
        val generation = ++sessionGeneration
        val session = CashSession(
            title = cleanedTitle,
            createdAt = clockMillis(),
            entries = snapshot.entries,
            totalNotes = snapshot.totalNotes,
            grandTotal = snapshot.grandTotal,
            targetAmount = snapshot.targetAmount
        )
        viewModelScope.launch {
            val outcome = try {
                historyRepository.saveSession(session)
                CalculatorFeedback.SAVED
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                CalculatorFeedback.SAVE_FAILED
            }
            _uiState.update { current ->
                if (generation != sessionGeneration) {
                    current
                } else {
                    current.copy(
                        activeTitle = if (outcome == CalculatorFeedback.SAVED) cleanedTitle else current.activeTitle,
                        feedback = outcome
                    )
                }
            }
        }
    }

    fun loadSession(session: CashSession) {
        sessionGeneration++
        val byDenomination = session.entries.associateBy(NoteEntry::denomination)
        _uiState.update { current ->
            val defaultSize = current.settings.defaultBundleSize
            val merged = NoteDenomination.entries.map { denomination ->
                byDenomination[denomination] ?: NoteEntry(denomination = denomination, bundleSize = defaultSize)
            }
            val hasBundles = merged.any { it.bundleCount > 0 }
            buildCalculatorState(
                calculationEngine = calculationEngine,
                entries = merged,
                bundleModeEnabled = current.bundleModeEnabled || hasBundles,
                targetAmount = session.targetAmount,
                activeTitle = session.title,
                settings = current.settings,
                feedback = null
            )
        }
    }

    fun resetAll() {
        sessionGeneration++
        _uiState.update { current ->
            buildCalculatorState(
                calculationEngine = calculationEngine,
                entries = calculationEngine.defaultEntries(current.settings.defaultBundleSize),
                bundleModeEnabled = current.bundleModeEnabled,
                targetAmount = null,
                activeTitle = null,
                settings = current.settings,
                feedback = null
            )
        }
    }

    fun buildCopyText(): String {
        val state = _uiState.value
        return SummaryFormatter.formatPlainText(
            summary = state.summary,
            title = state.activeTitle,
            createdAtEpochMillis = clockMillis(),
            language = state.settings.language,
            useBengaliNumerals = state.settings.useBengaliNumerals,
            zoneId = zoneId
        )
    }

    fun buildShareCardData(): SummaryCardData {
        val state = _uiState.value
        return SummaryCardDataBuilder.build(
            summary = state.summary,
            title = state.activeTitle,
            createdAtEpochMillis = clockMillis(),
            language = state.settings.language,
            useBengaliNumerals = state.settings.useBengaliNumerals,
            zoneId = zoneId
        )
    }

    fun reportFeedback(feedback: CalculatorFeedback?) {
        _uiState.update { it.copy(feedback = feedback) }
    }
}

internal fun updateEntryCount(
    entry: NoteEntry,
    denomination: NoteDenomination,
    isBundle: Boolean,
    count: Int,
    defaultBundleSize: Int
): NoteEntry {
    if (entry.denomination != denomination) return entry
    return if (isBundle) {
        val nextBundleSize = if (count == 0) defaultBundleSize else entry.bundleSize
        entry.copy(bundleCount = count, bundleSize = nextBundleSize)
    } else {
        entry.copy(looseCount = count)
    }
}

internal fun buildCalculatorState(
    calculationEngine: CashCalculationEngine,
    entries: List<NoteEntry>,
    bundleModeEnabled: Boolean,
    targetAmount: Long?,
    activeTitle: String?,
    settings: AppSettings,
    feedback: CalculatorFeedback? = null
): CalculatorUiState {
    val summary = calculationEngine.calculate(entries, targetAmount)
    return CalculatorUiState(
        entries = entries,
        bundleModeEnabled = bundleModeEnabled,
        targetAmount = targetAmount,
        activeTitle = activeTitle,
        settings = settings,
        totalNotes = summary.totalNotes,
        grandTotal = summary.grandTotal,
        targetVariance = summary.targetVariance,
        amountInWords = NumberToWordsConverter.convert(summary.grandTotal, settings.language),
        feedback = feedback
    )
}
