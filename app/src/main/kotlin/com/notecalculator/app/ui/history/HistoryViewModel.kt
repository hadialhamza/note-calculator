package com.notecalculator.app.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.format.NumeralFormatter
import com.notecalculator.app.domain.format.SummaryCardData
import com.notecalculator.app.domain.format.SummaryCardDataBuilder
import com.notecalculator.app.domain.format.SummaryFormattingSupport
import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession
import com.notecalculator.app.domain.repository.HistoryRepository
import com.notecalculator.app.domain.repository.PreferencesRepository
import com.notecalculator.app.domain.validation.InputSanitizer
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State holder for saved cash calculation history, search filtering, detail modal, and sharing.
 */
class HistoryViewModel(
    private val historyRepository: HistoryRepository,
    private val preferencesRepository: PreferencesRepository,
    private val calculationEngine: CashCalculationEngine,
    private val zoneId: ZoneId = ZoneId.systemDefault()
) : ViewModel() {
    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(historyRepository.observeSessions(), preferencesRepository.settings) { sessions, settings ->
                sessions to settings
            }
                .catch { error ->
                    if (error is CancellationException) throw error
                    _uiState.update { it.copy(deleteFailed = true) }
                }
                .collect { (sessions, settings) ->
                    _uiState.update { current ->
                        val refreshedSelection = current.selectedSession?.let { sel ->
                            sessions.firstOrNull { it.id == sel.id }
                        }
                        current.copy(
                            sessions = sessions,
                            filteredSessions = filterSessions(sessions, current.searchQuery, settings),
                            selectedSession = refreshedSelection,
                            settings = settings
                        )
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredSessions = filterSessions(current.sessions, query, current.settings)
            )
        }
    }

    fun selectSession(session: CashSession?) {
        _uiState.update { it.copy(selectedSession = session) }
    }

    fun deleteSession(id: Long, onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                historyRepository.deleteSession(id)
                _uiState.update { current ->
                    current.copy(
                        selectedSession = current.selectedSession?.takeUnless { it.id == id },
                        deleteFailed = false
                    )
                }
                onResult(true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(deleteFailed = true) }
                onResult(false)
            }
        }
    }

    fun deleteAllSessions(onResult: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                historyRepository.deleteAllSessions()
                _uiState.update { it.copy(selectedSession = null, deleteFailed = false) }
                onResult(true)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                _uiState.update { it.copy(deleteFailed = true) }
                onResult(false)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(deleteFailed = false) }
    }

    fun buildShareCardData(session: CashSession): SummaryCardData {
        val settings = _uiState.value.settings
        val summary = calculationEngine.calculate(session.entries, session.targetAmount)
        return SummaryCardDataBuilder.build(
            summary = summary,
            title = session.title,
            createdAtEpochMillis = session.createdAt,
            language = settings.language,
            useBengaliNumerals = settings.useBengaliNumerals,
            zoneId = zoneId
        )
    }

    private fun filterSessions(
        sessions: List<CashSession>,
        rawQuery: String,
        settings: AppSettings
    ): List<CashSession> {
        val needle = rawQuery.trim()
        if (needle.isEmpty()) return sessions
        val normalizedDigits = InputSanitizer.normalizeDigits(needle)
        return sessions.filter { session ->
            val matchesTitle = session.title?.contains(needle, ignoreCase = true) == true
            val localizedDate = SummaryFormattingSupport.formatTimestamp(
                epochMillis = session.createdAt,
                zoneId = zoneId,
                language = settings.language,
                useBengaliNumerals = settings.useBengaliNumerals
            )
            val asciiDate = SummaryFormattingSupport.formatTimestamp(
                epochMillis = session.createdAt,
                zoneId = zoneId,
                language = settings.language,
                useBengaliNumerals = false
            )
            val localizedTotal = NumeralFormatter.formatAmount(session.grandTotal, settings.useBengaliNumerals)
            val matchesDigits = normalizedDigits.isNotEmpty() &&
                (
                    session.grandTotal.toString().contains(normalizedDigits) ||
                        InputSanitizer.normalizeDigits(asciiDate).contains(normalizedDigits)
                    )
            matchesTitle ||
                localizedDate.contains(needle, ignoreCase = true) ||
                localizedTotal.contains(needle, ignoreCase = true) ||
                matchesDigits
        }
    }
}
