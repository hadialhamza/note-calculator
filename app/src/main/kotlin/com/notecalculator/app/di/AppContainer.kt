package com.notecalculator.app.di

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.notecalculator.app.data.local.NoteCalculatorDatabase
import com.notecalculator.app.data.repository.DataStorePreferencesRepository
import com.notecalculator.app.data.repository.RoomHistoryRepository
import com.notecalculator.app.domain.engine.CashCalculationEngine
import com.notecalculator.app.domain.repository.HistoryRepository
import com.notecalculator.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/**
 * Manual dependency container scoped to the application lifecycle.
 */
class AppContainer(context: Context, val ioDispatcher: CoroutineDispatcher) {
    private val appContext: Context = context.applicationContext
    private val appScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    val calculationEngine: CashCalculationEngine by lazy { CashCalculationEngine() }

    val database: NoteCalculatorDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            NoteCalculatorDatabase::class.java,
            NoteCalculatorDatabase.DATABASE_NAME
        ).build()
    }

    val historyRepository: HistoryRepository by lazy {
        RoomHistoryRepository(
            dao = database.cashSessionDao(),
            ioDispatcher = ioDispatcher
        )
    }

    val preferencesRepository: PreferencesRepository by lazy {
        val dataStore = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            scope = appScope,
            produceFile = { appContext.preferencesDataStoreFile(PREFERENCES_FILE_NAME) }
        )
        DataStorePreferencesRepository(dataStore)
    }

    companion object {
        private const val PREFERENCES_FILE_NAME = "note_calculator_settings"
    }
}
