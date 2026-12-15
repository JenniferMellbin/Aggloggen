package com.example.aggloggen

import kotlinx.serialization.Serializable
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.navigation.toRoute


// Rutt till listskärmen
@Serializable
object ListRoute

// Rutt till detaljskärmen
@Serializable
data class DetailRoute(val eggEntryId: Int)

@Composable
fun AppNav() {

    // Hanterar navigationen mellan skärmarna
    val navController = rememberNavController()

    // Gemensam ViewModel för båda skärmarna
    val viewModel: EggEntryViewModel = viewModel()

    // Bestämmer vilken skärm som ska visas
    NavHost(
        navController = navController,
        startDestination = ListRoute
    ) {

        // Listskärmen
        composable<ListRoute> {
            EggEntryScreen(
                viewModel = viewModel,
                onItemClick = { id ->
                    navController.navigate(DetailRoute(id))
                }
            )
        }

// Detaljskärmen
        composable<DetailRoute> { backStackEntry ->

            // Hämtar rutten med registreringens id
            val route = backStackEntry.toRoute<DetailRoute>()

            // Visar detaljskärmen med rätt id och vår gemensamma ViewModel
            EggEntryDetailScreen(
                viewModel = viewModel,
                eggEntryId = route.eggEntryId,
                onBack = { navController.popBackStack() }
            )
        }
    }

}