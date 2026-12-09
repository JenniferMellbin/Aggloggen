package com.example.aggloggen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Appens färger
private val Cream = Color(0xFFFFF3D9)
private val DarkGreen = Color(0xFF202E1D)
private val OliveGreen = Color(0xFF788B36)
private val BorderColor = Color(0xFF9BA585)

@Composable
fun EggEntryScreen(viewModel: EggEntryViewModel = viewModel()) {

    val eggEntries by viewModel.eggEntries.collectAsStateWithLifecycle()

    var date by remember { mutableStateOf("") }
    var eggCount by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {

        // Bakgrundsbild
        Image(
            painter = painterResource(R.drawable.egg_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Gör bakgrunden något mörkare
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {

            // Appens rubrik och logotyp
            item {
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
                            text = "Din dagliga äggskörd",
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
            }

            // Summering av registrerade ägg
            item {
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
                        containerColor = OliveGreen.copy(alpha = 0.9f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.weekly_eggs),
                            contentDescription = null,
                            modifier = Modifier.size(90.dp)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Totalt registrerade",
                                color = Cream,
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif
                            )

                            Text(
                                text = "${eggEntries.sumOf { it.eggCount }} ägg",
                                color = Cream,
                                fontSize = 36.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Kort för ny registrering
            item {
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
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Ny registrering",
                            color = Cream,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )

                        // Datumfält
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            label = { Text("Datum") },
                            placeholder = { Text("ÅÅÅÅ-MM-DD") },
                            singleLine = true,
                            leadingIcon = {
                                Image(
                                    painter = painterResource(R.drawable.calendar_icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Cream,
                                unfocusedTextColor = Cream,
                                focusedBorderColor = Cream,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = Cream,
                                unfocusedLabelColor = Cream,
                                cursorColor = Cream,
                                focusedPlaceholderColor = Cream,
                                unfocusedPlaceholderColor = Cream
                            )
                        )

                        // Antal ägg
                        OutlinedTextField(
                            value = eggCount,
                            onValueChange = { eggCount = it },
                            label = { Text("Antal ägg") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            leadingIcon = {
                                Image(
                                    painter = painterResource(R.drawable.egg_icon),
                                    contentDescription = null,
                                    modifier = Modifier.size(30.dp)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Cream,
                                unfocusedTextColor = Cream,
                                focusedBorderColor = Cream,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = Cream,
                                unfocusedLabelColor = Cream,
                                cursorColor = Cream
                            )
                        )

                        // Sparaknapp
                        Button(
                            onClick = {
                                val eggEntry = EggEntry(
                                    date = date,
                                    eggCount = eggCount.toIntOrNull() ?: 0
                                )

                                viewModel.addEggEntry(eggEntry)

                                date = ""
                                eggCount = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(30.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OliveGreen,
                                contentColor = Cream
                            )
                        ) {
                            Image(
                                painter = painterResource(R.drawable.save_icon),
                                contentDescription = null,
                                modifier = Modifier.size(25.dp)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "Spara ägg",
                                fontSize = 22.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Rubrik för listan
            item {
                Text(
                    text = "Tidigare registreringar",
                    color = Cream,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            }

            // Visar varje äggregistrering
            items(eggEntries, key = { it.id }) { eggEntry ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            BorderColor,
                            RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkGreen.copy(alpha = 0.92f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Image(
                            painter = painterResource(R.drawable.egg_icon),
                            contentDescription = null,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "${eggEntry.eggCount} ägg",
                                color = Cream,
                                fontSize = 23.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = eggEntry.date,
                                color = Cream,
                                fontSize = 14.sp
                            )
                        }

                        // Ökar antalet ägg
                        Button(
                            onClick = {
                                viewModel.incrementEggCount(eggEntry.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OliveGreen,
                                contentColor = Cream
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(10.dp)
                        ) {
                            Text(
                                text = "+1",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Tar bort registreringen
                        IconButton(
                            onClick = {
                                viewModel.deleteEggEntry(eggEntry)
                            }
                        ) {
                            Image(
                                painter = painterResource(R.drawable.trash_icon),
                                contentDescription = "Ta bort",
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}