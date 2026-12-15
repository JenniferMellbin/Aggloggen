package com.example.aggloggen

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.OutlinedTextField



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
        }  else {

        // Håller reda på anteckningen som användaren skriver
        var notes by remember(eggEntry.id) {
            mutableStateOf(eggEntry.notes)
        }

        // Visar informationen från databasen
        Text("Datum: ${eggEntry.date}")
        Text("Antal ägg: ${eggEntry.eggCount}")

            // Textfält där användaren kan skriva en anteckning
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Anteckning") },
                minLines = 3
            )
            // Sparar den ändrade anteckningen i databasen
            Button(onClick = {
                viewModel.updateEggEntry(
                    eggEntry.copy(notes = notes)
                )
            }
            ) {
                Text("Spara anteckning")
            }
    }

        // Knapp för att gå tillbaka
        Button(onClick = onBack) {
            Text("Tillbaka")
        }
    }
}