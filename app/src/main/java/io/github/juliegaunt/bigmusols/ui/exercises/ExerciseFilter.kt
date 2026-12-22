package io.github.juliegaunt.bigmusols.ui.exercises

import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Muscle

/** The chips across the top of the library. An exercise can be in more than one group. */
enum class LibraryGroup(val matches: (Exercise) -> Boolean) {
    STRENGTH({ it.kind == ExerciseKind.STRENGTH }),
    CARDIO({ it.kind == ExerciseKind.CARDIO }),
    HIIT({ it.hiit }),
    WARMUP({ it.warmup || it.kind == ExerciseKind.MOBILITY }),
    STRETCH({ it.kind == ExerciseKind.STRETCH }),
    YOGA({ it.kind == ExerciseKind.YOGA }),
}

/**
 * What the library is showing: exercises whose name contains every word of [query], in
 * [group] (if set), mainly working [muscle] (if set).
 */
data class ExerciseFilter(
    val query: String = "",
    val group: LibraryGroup? = null,
    val muscle: Muscle? = null,
) {
    fun apply(exercises: List<Exercise>): List<Exercise> {
        val words = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return exercises.filter { exercise ->
            (group == null || group.matches(exercise)) &&
                (muscle == null || muscle in exercise.primary) &&
                words.all { exercise.name.lowercase().contains(it) }
        }
    }
}
