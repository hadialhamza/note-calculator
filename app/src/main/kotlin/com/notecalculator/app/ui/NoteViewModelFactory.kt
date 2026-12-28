package com.notecalculator.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.notecalculator.app.di.AppContainer
import com.notecalculator.app.ui.calculator.CalculatorViewModel
import com.notecalculator.app.ui.history.HistoryViewModel
import com.notecalculator.app.ui.settings.SettingsViewModel

/**
 * Manual [ViewModelProvider.Factory] wired directly to [AppContainer].
 */
class NoteViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        CalculatorViewModel::class.java -> CalculatorViewModel(
            calculationEngine = container.calculationEngine,
            historyRepository = container.historyRepository,
            preferencesRepository = container.preferencesRepository
        ) as T

        HistoryViewModel::class.java -> HistoryViewModel(
            historyRepository = container.historyRepository,
            preferencesRepository = container.preferencesRepository,
            calculationEngine = container.calculationEngine
        ) as T

        SettingsViewModel::class.java -> SettingsViewModel(
            preferencesRepository = container.preferencesRepository
        ) as T

        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
