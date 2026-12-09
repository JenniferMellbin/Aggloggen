package com.example.aggloggen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EggEntryScreen(viewModel: EggEntryViewModel = viewModel()) {

    // Hämtar listan från ViewModel
    val eggEntries by viewModel.eggEntries.collectAsStateWithLifecycle()

    // Håller reda på vad användaren skriver
    var date by remember { mutableStateOf("") }
    var eggCount by remember { mutableStateOf("") }

    Column(
        Modifier
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Text(
            "Äggloggen",
            style = MaterialTheme.typography.headlineMedium
        )

        TextField(
            value = date,
            onValueChange = { date = it },
            label = { Text("Datum") }
        )

        TextField(
            value = eggCount,
            onValueChange = { eggCount = it },
            label = { Text("Antal ägg") }
        )

        // Sparar en ny äggregistrering
        Button(onClick = {
            val eggEntry = EggEntry(
                date = date,
                eggCount = eggCount.toIntOrNull() ?: 0
            )

            viewModel.addEggEntry(eggEntry)

            date = ""
            eggCount = ""
        }) {
            Text("Spara")
        }

        // Visar alla äggregistreringar
        LazyColumn {
            items(eggEntries) { eggEntry ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${eggEntry.date}: ${eggEntry.eggCount} ägg",
                        modifier = Modifier.weight(1f)
                    )

                    // Tar bort den valda registreringen
                    TextButton(
                        onClick = {
                            viewModel.deleteEggEntry(eggEntry)
                        }
                    ) {
                        Text("Ta bort")
                    }
                }
            }
        }
    }
}