package io.github.juliegaunt.bigmusols.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.juliegaunt.bigmusols.ui.equipment.EquipmentScreen
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseDetailScreen
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseLibraryScreen

/** The app's screens, and how to build the route to each. */
object Routes {
    /** The equipment screen as it opens on first launch. */
    const val SETUP = "setup"
    const val EQUIPMENT = "equipment"
    const val LIBRARY = "exercises"
    const val EXERCISE = "exercise/{$ARG_EXERCISE_ID}"

    fun exercise(id: String) = "exercise/${Uri.encode(id)}"
}

const val ARG_EXERCISE_ID = "exerciseId"

/** @param firstLaunch opens the equipment setup first, until the person has finished it once */
@Composable
fun BigMusolsNavHost(firstLaunch: Boolean) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = if (firstLaunch) Routes.SETUP else Routes.LIBRARY) {
        composable(Routes.SETUP) {
            EquipmentScreen(
                firstRun = true,
                onDone = {
                    navController.navigate(Routes.LIBRARY) { popUpTo(Routes.SETUP) { inclusive = true } }
                },
            )
        }
        composable(Routes.EQUIPMENT) {
            EquipmentScreen(firstRun = false, onDone = { navController.popBackStack() })
        }
        composable(Routes.LIBRARY) {
            ExerciseLibraryScreen(
                onOpenExercise = { navController.navigate(Routes.exercise(it)) },
                onOpenEquipment = { navController.navigate(Routes.EQUIPMENT) },
            )
        }
        composable(
            Routes.EXERCISE,
            arguments = listOf(navArgument(ARG_EXERCISE_ID) { type = NavType.StringType }),
        ) {
            ExerciseDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
