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

@Composable
fun EggEntryDetailScreen(
    viewModel: EggEntryViewModel,
    eggEntry: EggEntry?,
    onBack: () -> Unit,
    onDelete: (EggEntry) -> Unit
) {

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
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
                        text = "Din äggregistrering",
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

            // Kontrollerar om registreringen finns
            if (eggEntry == null) {

                Text(
                    text = "Registreringen finns inte",
                    color = Cream
                )

            } else {

                // Håller reda på anteckningen
                var notes by remember(eggEntry.id) {
                    mutableStateOf(eggEntry.notes)
                }

                // Kort med registreringens information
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text(
                            text = "Registrering",
                            color = Cream,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )

                        // Visar datum
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(R.drawable.calendar_icon),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = eggEntry.date,
                                color = Cream,
                                fontSize = 18.sp
                            )
                        }

                        HorizontalDivider(color = BorderColor)

                        // Visar antal ägg
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(R.drawable.egg_icon),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "${eggEntry.eggCount} ägg",
                                color = Cream,
                                fontSize = 30.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        HorizontalDivider(color = BorderColor)

                        Text(
                            text = "Anteckning",
                            color = Cream,
                            fontSize = 24.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )

                        // Textfält för anteckningen
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = {
                                Text("Skriv en anteckning...")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Cream,
                                unfocusedTextColor = Cream,
                                focusedBorderColor = Cream,
                                unfocusedBorderColor = BorderColor,
                                focusedPlaceholderColor = Cream.copy(alpha = 0.6f),
                                unfocusedPlaceholderColor = Cream.copy(alpha = 0.6f),
                                cursorColor = Cream
                            )
                        )

                        // Sparar anteckningen i databasen
                        Button(
                            onClick = {
                                viewModel.updateEggEntry(
                                    eggEntry.copy(notes = notes)
                                )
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
                                text = "Spara anteckning",
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Visar om anteckningen är sparad
                        if (notes == eggEntry.notes && notes.isNotBlank()) {
                            Text(
                                text = "Anteckningen är sparad",
                                color = Cream,
                                fontSize = 13.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }

                        // Tar bort registreringen och går tillbaka
                        OutlinedButton(
                            onClick = { onDelete(eggEntry) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(30.dp),
                            border = BorderStroke(
                                1.dp,
                                Color(0xFFB76E6E)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = DarkGreen,
                                contentColor = Color(0xFFE8A0A0)
                            )
                        ) {

                            Image(
                                painter = painterResource(R.drawable.trash_icon),
                                contentDescription = "Ta bort",
                                modifier = Modifier.size(25.dp)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "Ta bort registrering",
                                fontSize = 18.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }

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