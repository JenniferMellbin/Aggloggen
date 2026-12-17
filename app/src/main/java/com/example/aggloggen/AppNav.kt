package com.example.aggloggen

import kotlinx.serialization.Serializable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Rutt till startsidan
@Serializable
object ListRoute

// Rutt till detaljskärmen
@Serializable
data class DetailRoute(val eggEntryId: Int)

// Rutt till översiktsskärmen
@Serializable
object StatsRoute

@Composable
fun AppNav() {

    val navController = rememberNavController()

    // Gemensam ViewModel för alla tre skärmar
    val viewModel: EggEntryViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = ListRoute
    ) {

        // Startsidan
        composable<ListRoute> {
            EggEntryScreen(
                viewModel = viewModel,
                onItemClick = { id ->
                    navController.navigate(DetailRoute(id))
                },
                onStatsClick = {
                    navController.navigate(StatsRoute)
                }
            )
        }

        // Detaljskärmen
        composable<DetailRoute> { backStackEntry ->

            val route = backStackEntry.toRoute<DetailRoute>()

            // Hämtar den valda registreringen
            val eggEntryFlow = remember(route.eggEntryId) {
                viewModel.getEggEntry(route.eggEntryId)
            }

            // Följer förändringar i databasen
            val eggEntry by eggEntryFlow.collectAsStateWithLifecycle(
                initialValue = null
            )

            EggEntryDetailScreen(
                viewModel = viewModel,
                eggEntry = eggEntry,
                onBack = {
                    navController.popBackStack()
                },
                onDelete = {
                    viewModel.deleteEggEntry(it)
                    navController.popBackStack()
                }
            )
        }

        // Översiktsskärmen
        composable<StatsRoute> {
            EggEntryStatsScreen(
                viewModel = viewModel,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}