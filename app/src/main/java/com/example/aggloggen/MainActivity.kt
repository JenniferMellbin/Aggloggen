package com.example.aggloggen


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

// Appens startpunkt
class MainActivity : ComponentActivity() {

    // Körs automatiskt när aktiviteten skapas
    override fun onCreate(savedInstanceState: Bundle?) {

        // Anropar föräldraklassens onCreate för att
        // Android ska göra sina nödvändiga förberedelser
        super.onCreate(savedInstanceState)

        // Visar Äggloggens skärm
        setContent {
            AppNav()
        }
    }
}