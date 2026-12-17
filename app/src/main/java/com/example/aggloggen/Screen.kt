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
import android.app.DatePickerDialog
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.foundation.clickable

// Appens gemensamma färger
val Cream = Color(0xFFFFF3D9)
val DarkGreen = Color(0xFF202E1D)
val OliveGreen = Color(0xFF788B36)
val BorderColor = Color(0xFF9BA585)

@Composable
fun EggEntryScreen(
    viewModel: EggEntryViewModel,

    // Öppnar detaljskärmen för vald registrering
    onItemClick: (Int) -> Unit,

    // Öppnar översiktsskärmen

    onStatsClick: () -> Unit
) {

    // Hämtar registreringarna från ViewModel
    val eggEntries by viewModel.eggEntries.collectAsStateWithLifecycle()

    // Hämtar information om appens miljö
    val context = LocalContext.current

    // Hämtar dagens datum
    val calendar = Calendar.getInstance()
    val today = Calendar.getInstance()

    // Datumformat för databasen
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    // Förväljer dagens datum
    var date by remember {
        mutableStateOf(dateFormat.format(calendar.time))
    }

    // Håller reda på antal ägg
    var eggCount by remember {
        mutableStateOf("")
    }

    // Håller reda på vald tidsperiod
    var selectedPeriod by remember {
        mutableStateOf("1 vecka")
    }

    // Hämtar måndagen i den aktuella veckan
    val weekStart = Calendar.getInstance().apply {
        val daysSinceMonday =
            (get(Calendar.DAY_OF_WEEK) + 5) % 7

        add(Calendar.DAY_OF_MONTH, -daysSinceMonday)
    }

    // Skapar en lista med veckans sju datum
    val weekDates = (0..6).map { day ->
        val dayCalendar = weekStart.clone() as Calendar
        dayCalendar.add(Calendar.DAY_OF_MONTH, day)
        dateFormat.format(dayCalendar.time)
    }

    // Räknar antalet ägg för varje veckodag
    val dailyEggCounts = weekDates.map { weekDate ->
        eggEntries
            .filter { it.date == weekDate }
            .sumOf { it.eggCount }
    }

    // Räknar veckans totala antal ägg
    val weeklyTotal = dailyEggCounts.sum()

    // Räknar alla registrerade ägg
    val totalEggs = eggEntries.sumOf { it.eggCount }

    // Hämtar första dagen i den aktuella månaden
    val monthStart = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }

    // Hämtar antal dagar i den aktuella månaden
    val daysInMonth =
        today.getActualMaximum(Calendar.DAY_OF_MONTH)

    // Bestämmer antal staplar i diagrammet
    val chartPeriods = when (selectedPeriod) {
        "1 vecka" -> 7
        "1 månad" -> (daysInMonth + 6) / 7
        "6 mån" -> 6
        "1 år" -> 12
        else -> 7
    }

    // Skapar datumintervall för diagrammets staplar
    val chartRanges = (0 until chartPeriods).map { index ->

        val start = today.clone() as Calendar
        val end = today.clone() as Calendar

        when (selectedPeriod) {

            // Visar måndag till söndag
            "1 vecka" -> {
                start.time = weekStart.time
                start.add(Calendar.DAY_OF_MONTH, index)

                end.time = start.time
            }

            // Visar hela den aktuella månaden
            "1 månad" -> {
                start.time = monthStart.time
                start.add(Calendar.DAY_OF_MONTH, index * 7)

                end.time = start.time
                end.add(Calendar.DAY_OF_MONTH, 6)

                // Stannar vid månadens sista dag
                if (
                    end.get(Calendar.MONTH) !=
                    start.get(Calendar.MONTH)
                ) {
                    end.time = start.time
                    end.set(Calendar.DAY_OF_MONTH, daysInMonth)
                }
            }

            // Visar hela kalendermånader bakåt
            "6 mån", "1 år" -> {
                start.time = monthStart.time

                start.add(
                    Calendar.MONTH,
                    -(chartPeriods - 1 - index)
                )

                end.time = start.time

                end.set(
                    Calendar.DAY_OF_MONTH,
                    end.getActualMaximum(Calendar.DAY_OF_MONTH)
                )
            }
        }

        dateFormat.format(start.time) to
                dateFormat.format(end.time)
    }

    // Räknar antalet ägg inom varje datumintervall
    val chartEggCounts = chartRanges.map { (start, end) ->
        eggEntries
            .filter { it.date in start..end }
            .sumOf { it.eggCount }
    }

    // Räknar totalt antal ägg under vald period
    val chartTotal = chartEggCounts.sum()

    // Skapar rubriker för diagrammets staplar
    val chartLabels = chartRanges.mapIndexed { index, (start, end) ->

        when (selectedPeriod) {

            "1 vecka" -> {
                listOf(
                    "Mån", "Tis", "Ons", "Tor",
                    "Fre", "Lör", "Sön"
                )[index]
            }

            "1 månad" -> {
                val startDay = start.takeLast(2).toInt()
                val endDay = end.takeLast(2).toInt()

                "$startDay-$endDay"
            }

            else -> {
                val formatter = SimpleDateFormat(
                    "MMM",
                    Locale("sv", "SE")
                )

                dateFormat.parse(start)?.let {
                    formatter.format(it).removeSuffix(".")
                } ?: start
            }
        }
    }

    // Skapar en rubrik för den valda tidsperioden
    val chartPeriodText = when (selectedPeriod) {

        "1 vecka" -> {
            val formatter = SimpleDateFormat(
                "d MMM",
                Locale("sv", "SE")
            )

            val startDate = dateFormat.parse(
                chartRanges.first().first
            )

            val endDate = dateFormat.parse(
                chartRanges.last().second
            )

            if (startDate != null && endDate != null) {
                "${formatter.format(startDate)} - ${formatter.format(endDate)}"
            } else {
                "Denna vecka"
            }
        }

        "1 månad" -> {
            SimpleDateFormat(
                "MMMM yyyy",
                Locale("sv", "SE")
            ).format(today.time)
        }

        else -> {
            val formatter = SimpleDateFormat(
                "MMM yyyy",
                Locale("sv", "SE")
            )

            val startDate = dateFormat.parse(
                chartRanges.first().first
            )

            val endDate = dateFormat.parse(
                chartRanges.last().second
            )

            if (startDate != null && endDate != null) {
                "${formatter.format(startDate)} - ${formatter.format(endDate)}"
            } else {
                selectedPeriod
            }
        }
    }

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

            // Summering av veckans ägg och totalt antal ägg
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // Veckans ägg
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = OliveGreen.copy(alpha = 0.9f)
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(R.drawable.weekly_eggs),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Column {

                                Text(
                                    text = "Denna vecka",
                                    color = Cream,
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = "$weeklyTotal ägg",
                                    color = Cream,
                                    fontSize = 22.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Totalt antal ägg
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = DarkGreen.copy(alpha = 0.93f)
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Image(
                                painter = painterResource(R.drawable.egg_icon),
                                contentDescription = null,
                                modifier = Modifier.size(40.dp)
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Column {

                                Text(
                                    text = "Totalt sedan start",
                                    color = Cream,
                                    fontSize = 12.sp
                                )

                                Text(
                                    text = "$totalEggs ägg",
                                    color = Cream,
                                    fontSize = 22.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Diagram över äggskörden
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkGreen.copy(alpha = 0.93f)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            text = "Din äggskörd",
                            color = Cream,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Knappar för att välja tidsperiod
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            listOf(
                                "1 vecka",
                                "1 månad",
                                "6 mån",
                                "1 år"
                            ).forEach { period ->

                                Button(
                                    onClick = {
                                        selectedPeriod = period
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(4.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor =
                                            if (selectedPeriod == period)
                                                OliveGreen
                                            else
                                                DarkGreen,
                                        contentColor = Cream
                                    )
                                ) {

                                    Text(
                                        text = period,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Visar datumintervallet
                        Text(
                            text = chartPeriodText,
                            color = Cream.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )

                        // Visar totalt antal ägg under perioden
                        Text(
                            text = "$chartTotal ägg",
                            color = Cream,
                            fontSize = 26.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Hämtar diagrammets högsta antal ägg
                        val maxEggs =
                            (chartEggCounts.maxOrNull() ?: 0)
                                .coerceAtLeast(1)

                        // Visar diagrammets staplar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.Bottom
                        ) {

                            chartEggCounts.forEachIndexed { index, count ->

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally
                                ) {

                                    // Antal ägg ovanför stapeln
                                    Text(
                                        text = count.toString(),
                                        color = Cream,
                                        fontSize =
                                            if (selectedPeriod == "1 år")
                                                9.sp
                                            else
                                                12.sp,
                                        maxLines = 1
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Diagrammets stapel
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.65f)
                                            .height(
                                                (
                                                        count.toFloat() /
                                                                maxEggs * 60
                                                        ).coerceAtLeast(3f).dp
                                            )
                                            .background(
                                                color = OliveGreen,
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // Datum, veckodag eller månad
                                    Text(
                                        text = chartLabels[index],
                                        color = Cream,
                                        fontSize =
                                            if (selectedPeriod == "1 år")
                                                9.sp
                                            else
                                                11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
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

                        // Datumväljare
                        OutlinedButton(
                            onClick = {

                                val selectedCalendar =
                                    Calendar.getInstance()

                                dateFormat.parse(date)?.let {
                                    selectedCalendar.time = it
                                }

                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->

                                        calendar.set(year, month, day)

                                        date = dateFormat.format(
                                            calendar.time
                                        )
                                    },
                                    selectedCalendar.get(Calendar.YEAR),
                                    selectedCalendar.get(Calendar.MONTH),
                                    selectedCalendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Cream
                            )
                        ) {

                            Image(
                                painter = painterResource(R.drawable.calendar_icon),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = dateFormat.parse(date)?.let {

                                    SimpleDateFormat(
                                        "d MMMM yyyy",
                                        Locale("sv", "SE")
                                    ).format(it)

                                } ?: date,
                                modifier = Modifier.weight(1f),
                                fontSize = 16.sp
                            )

                            Image(
                                painter = painterResource(R.drawable.chevron_icon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Textfält för antal ägg
                        OutlinedTextField(
                            value = eggCount,
                            onValueChange = {
                                eggCount = it
                            },
                            label = {
                                Text("Antal ägg")
                            },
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

                        // Sparar en ny äggregistrering
                        Button(
                            onClick = {

                                val eggEntry = EggEntry(
                                    date = date,
                                    eggCount = eggCount.toIntOrNull() ?: 0
                                )

                                viewModel.addEggEntry(eggEntry)

                                // Återställer formuläret
                                date = dateFormat.format(
                                    Calendar.getInstance().time
                                )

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

            // Rubrik för historiken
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
                        .clickable {
                            onItemClick(eggEntry.id)
                        }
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

                            // Visar antal ägg
                            Text(
                                text = "${eggEntry.eggCount} ägg",
                                color = Cream,
                                fontSize = 23.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )

                            // Visar registreringens datum
                            Text(
                                text = eggEntry.date,
                                color = Cream,
                                fontSize = 14.sp
                            )

                            // Visar anteckningen om det finns någon
                            if (eggEntry.notes.isNotBlank()) {

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )

                                Text(
                                    text = eggEntry.notes,
                                    color = Cream.copy(alpha = 0.8f),
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic
                                )
                            }
                        }

                        // Ökar antalet ägg med ett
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