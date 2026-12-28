package com.notecalculator.app.ui.history

import com.notecalculator.app.domain.model.AppSettings
import com.notecalculator.app.domain.model.CashSession

data class HistoryUiState(
    val sessions: List<CashSession> = emptyList(),
    val filteredSessions: List<CashSession> = emptyList(),
    val searchQuery: String = "",
    val selectedSession: CashSession? = null,
    val settings: AppSettings = AppSettings(),
    val deleteFailed: Boolean = false
)
