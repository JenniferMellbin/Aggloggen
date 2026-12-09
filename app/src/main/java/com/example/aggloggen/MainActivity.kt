package com.example.aggloggen

import EggEntryScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Appens startpunkt
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Visar Äggloggens skärm
        setContent {
            EggEntryScreen()
        }
    }
}