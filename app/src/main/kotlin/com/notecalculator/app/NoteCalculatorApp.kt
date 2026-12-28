package com.notecalculator.app

import android.app.Application
import com.notecalculator.app.di.AppContainer
import kotlinx.coroutines.Dispatchers

/**
 * Application entry point initializing the manual [AppContainer].
 */
class NoteCalculatorApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(
            context = this,
            ioDispatcher = Dispatchers.IO
        )
    }
}
