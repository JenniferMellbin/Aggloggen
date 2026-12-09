import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aggloggen.EggEntry
import com.example.aggloggen.EggEntryViewModel


// Skärmen med fält, knapp och lista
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

        Button(onClick = {

            // Skapar en ny äggregistrering
            val eggEntry = EggEntry(
                date = date,
                eggCount = eggCount.toIntOrNull() ?: 0
            )

            // Skickar registreringen till ViewModel
            viewModel.addEggEntry(eggEntry)

            // Tömmer textfälten
            date = ""
            eggCount = ""

        }) {
            Text("Spara")
        }

        // Visar alla äggregistreringar
        LazyColumn {
            items(eggEntries) { eggEntry ->
                Text("${eggEntry.date}: ${eggEntry.eggCount} ägg")
            }
        }
    }
}