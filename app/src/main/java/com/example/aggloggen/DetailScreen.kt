package com.example.aggloggen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp



// Tar emot den gemensamma ViewModeln, registreringens id
// och funktionen för att gå tillbaka
@Composable
fun EggEntryDetailScreen(
    viewModel: EggEntryViewModel,
    eggEntry: EggEntry?,
    onBack: () -> Unit
) {

    Column(
        modifier = Modifier
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        // Kontrollerar om registreringen finns
        if (eggEntry == null) {
            Text("Registreringen finns inte")
        } else {
            // Visar informationen från databasen
            Text("Datum: ${eggEntry.date}")
            Text("Antal ägg: ${eggEntry.eggCount}")
        }

        // Knapp för att gå tillbaka
        Button(onClick = onBack) {
            Text("Tillbaka")
        }
    }
}