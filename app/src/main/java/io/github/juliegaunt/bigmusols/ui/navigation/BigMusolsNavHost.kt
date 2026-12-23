package io.github.juliegaunt.bigmusols.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import io.github.juliegaunt.bigmusols.ui.equipment.EquipmentScreen
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseDetailScreen
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseLibraryScreen
import io.github.juliegaunt.bigmusols.ui.home.HomeScreen
import io.github.juliegaunt.bigmusols.ui.settings.SettingsScreen
import io.github.juliegaunt.bigmusols.ui.workout.WorkoutPreviewScreen

/** The app's screens, and how to build the route to each. */
object Routes {
    /** The equipment screen as it opens on first launch. */
    const val SETUP = "setup"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val EQUIPMENT = "equipment"
    const val LIBRARY = "exercises"
    const val EXERCISE = "exercise/{$ARG_EXERCISE_ID}"
    const val WORKOUT = "workout/{$ARG_FOCUS}/{$ARG_MINUTES}/{$ARG_FORMAT}"

    fun exercise(id: String) = "exercise/${Uri.encode(id)}"
    fun workout(request: WorkoutRequest) = "workout/${request.focus.name}/${request.minutes}/${request.format.name}"
}

const val ARG_EXERCISE_ID = "exerciseId"
const val ARG_FOCUS = "focus"
const val ARG_MINUTES = "minutes"
const val ARG_FORMAT = "format"

/** @param firstLaunch opens the equipment setup first, until the person has finished it once */
@Composable
fun BigMusolsNavHost(firstLaunch: Boolean) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = if (firstLaunch) Routes.SETUP else Routes.HOME) {
        composable(Routes.SETUP) {
            EquipmentScreen(
                firstRun = true,
                onDone = {
                    navController.navigate(Routes.HOME) { popUpTo(Routes.SETUP) { inclusive = true } }
                },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onBuild = { navController.navigate(Routes.workout(it)) },
                onOpenLibrary = { navController.navigate(Routes.LIBRARY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenEquipment = { navController.navigate(Routes.EQUIPMENT) },
            )
        }
        composable(Routes.EQUIPMENT) {
            EquipmentScreen(firstRun = false, onDone = { navController.popBackStack() })
        }
        composable(Routes.LIBRARY) {
            ExerciseLibraryScreen(
                onOpenExercise = { navController.navigate(Routes.exercise(it)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            Routes.EXERCISE,
            arguments = listOf(navArgument(ARG_EXERCISE_ID) { type = NavType.StringType }),
        ) {
            ExerciseDetailScreen(onBack = { navController.popBackStack() })
        }
        composable(
            Routes.WORKOUT,
            arguments = listOf(
                navArgument(ARG_FOCUS) { type = NavType.StringType },
                navArgument(ARG_MINUTES) { type = NavType.IntType },
                navArgument(ARG_FORMAT) { type = NavType.StringType },
            ),
        ) {
            WorkoutPreviewScreen(
                onBack = { navController.popBackStack() },
                onOpenExercise = { navController.navigate(Routes.exercise(it)) },
            )
        }
    }
}
