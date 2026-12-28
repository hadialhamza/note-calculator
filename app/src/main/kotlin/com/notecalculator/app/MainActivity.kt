package com.notecalculator.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.TextStyle
import com.notecalculator.app.ui.theme.NoteFonts

/**
 * Entry point activity for Note Calculator.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BasicText(
                text = "Note Calculator",
                style = TextStyle(fontFamily = NoteFonts.PlusJakartaSans)
            )
        }
    }
}
