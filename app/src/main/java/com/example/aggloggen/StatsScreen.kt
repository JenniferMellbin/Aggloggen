package com.example.aggloggen

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Locale

@Composable
fun EggEntryStatsScreen(
    viewModel: EggEntryViewModel,
    onBack: () -> Unit
) {

    // Hämtar samma lista som startsidan använder
    val eggEntries by viewModel.eggEntries.collectAsStateWithLifecycle()

    // Räknar antal registreringar
    val totalEntries = eggEntries.size

    // Räknar totalt antal ägg
    val totalEggs = eggEntries.sumOf { it.eggCount }

    // Räknar registreringar med anteckningar
    val entriesWithNotes = eggEntries.count {
        it.notes.isNotBlank()
    }

    // Räknar genomsnittligt antal ägg per registrering
    val averageEggs = if (eggEntries.isNotEmpty()) {
        eggEntries.map { it.eggCount }.average()
    } else {
        0.0
    }

    // Grupperar registreringarna efter datum
    val eggsPerDay = eggEntries
        .groupBy { it.date }
        .mapValues { (_, entries) ->
            entries.sumOf { it.eggCount }
        }

    // Hittar dagen med flest ägg
    val bestDay = eggsPerDay.maxByOrNull { it.value }

    // Räknar antal unika registrerade dagar
    val registeredDays = eggsPerDay.size

    Box(modifier = Modifier.fillMaxSize()) {

        // Bakgrundsbild
        Image(
            painter = painterResource(R.drawable.egg_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Gör bakgrunden mörkare
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Appens rubrik och logotyp
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Image(
                    painter = painterResource(R.drawable.hen_logo),
                    contentDescription = null,
                    modifier = Modifier.size(65.dp)
                )

                Text(
                    text = "Äggloggen",
                    color = Cream,
                    fontSize = 42.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Image(
                        painter = painterResource(R.drawable.leaf_left),
                        contentDescription = null,
                        modifier = Modifier.size(35.dp)
                    )

                    Text(
                        text = "Din översikt",
                        color = Cream,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic
                    )

                    Image(
                        painter = painterResource(R.drawable.leaf_right),
                        contentDescription = null,
                        modifier = Modifier.size(35.dp)
                    )
                }
            }

            // Visar statistik
            StatsCard(
                title = "Totalt antal ägg",
                value = "$totalEggs ägg"
            )

            StatsCard(
                title = "Antal registreringar",
                value = "$totalEntries st"
            )

            StatsCard(
                title = "Registreringar med anteckningar",
                value = "$entriesWithNotes st"
            )

            StatsCard(
                title = "Genomsnitt per registrering",
                value = String.format(
                    Locale.forLanguageTag("sv-SE"),
                    "%.1f ägg",
                    averageEggs
                )
            )

            StatsCard(
                title = "Bästa värpdagen",
                value = if (bestDay != null) {
                    "${bestDay.value} ägg"
                } else {
                    "Inga registreringar"
                },
                subtitle = bestDay?.key ?: ""
            )

            StatsCard(
                title = "Antal registrerade dagar",
                value = "$registeredDays dagar"
            )

            // Knapp för att gå tillbaka
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = DarkGreen.copy(alpha = 0.93f),
                    contentColor = Cream
                ),
                border = BorderStroke(
                    1.dp,
                    BorderColor
                )
            ) {
                Text(
                    text = "Tillbaka",
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

// Återanvändbart kort för statistik
@Composable
private fun StatsCard(
    title: String,
    value: String,
    subtitle: String = ""
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                BorderColor,
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = DarkGreen.copy(alpha = 0.93f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(R.drawable.egg_icon),
                contentDescription = null,
                modifier = Modifier.size(45.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {

                Text(
                    text = title,
                    color = Cream,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Serif
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = value,
                    color = Cream,
                    fontSize = 26.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = Cream.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
    }
}