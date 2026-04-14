package com.personal.textingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.personal.textingapp.ui.screens.MainScreen
import com.personal.textingapp.ui.theme.TextingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TextingAppTheme {
                MainScreen()
            }
        }
    }
}
