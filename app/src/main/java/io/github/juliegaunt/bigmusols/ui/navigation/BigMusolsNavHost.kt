package io.github.juliegaunt.bigmusols.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseDetailScreen
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseLibraryScreen

/** The app's screens, and how to build the route to each. */
object Routes {
    const val LIBRARY = "exercises"
    const val EXERCISE = "exercise/{$ARG_EXERCISE_ID}"

    fun exercise(id: String) = "exercise/${Uri.encode(id)}"
}

const val ARG_EXERCISE_ID = "exerciseId"

@Composable
fun BigMusolsNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LIBRARY) {
        composable(Routes.LIBRARY) {
            ExerciseLibraryScreen(onOpenExercise = { navController.navigate(Routes.exercise(it)) })
        }
        composable(
            Routes.EXERCISE,
            arguments = listOf(navArgument(ARG_EXERCISE_ID) { type = NavType.StringType }),
        ) {
            ExerciseDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
