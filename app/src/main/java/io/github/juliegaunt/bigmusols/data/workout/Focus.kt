package io.github.juliegaunt.bigmusols.data.workout

import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.BICEPS
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.CALVES
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.GLUTES
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.HAMSTRINGS
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.LATS
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.LOWER_BACK
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.QUADS
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.TRICEPS
import io.github.juliegaunt.bigmusols.data.catalog.Muscle.UPPER_BACK

/**
 * One share of a workout: exercises mainly working any of [muscles] make up [percent] of it.
 */
data class MuscleTarget(val muscles: Set<Muscle>, val percent: Int)

private fun target(percent: Int, vararg muscles: Muscle) = MuscleTarget(muscles.toSet(), percent)

/** What a strength workout concentrates on, and the mix of muscles that means (the owner's choice). */
enum class Focus(val mix: List<MuscleTarget>) {
    CHEST(listOf(target(55, Muscle.CHEST), target(25, UPPER_BACK), target(20, Muscle.CORE))),
    BACK(listOf(target(60, LATS, UPPER_BACK), target(20, BICEPS), target(20, Muscle.CORE))),
    SHOULDERS(listOf(target(60, Muscle.SHOULDERS), target(20, UPPER_BACK), target(20, TRICEPS))),
    ARMS(listOf(target(40, BICEPS), target(40, TRICEPS), target(20, Muscle.CORE))),
    LEGS(listOf(target(35, QUADS), target(40, HAMSTRINGS, GLUTES), target(10, CALVES), target(15, Muscle.CORE))),
    CORE(listOf(target(70, Muscle.CORE), target(30, GLUTES, LOWER_BACK))),
    UPPER(
        listOf(
            target(25, Muscle.CHEST), target(25, LATS, UPPER_BACK), target(20, Muscle.SHOULDERS),
            target(15, BICEPS), target(15, TRICEPS),
        ),
    ),
    LOWER(listOf(target(30, QUADS), target(40, HAMSTRINGS, GLUTES), target(10, CALVES), target(20, Muscle.CORE))),
    FULL_BODY(
        listOf(
            target(30, QUADS, HAMSTRINGS, GLUTES), target(20, LATS, UPPER_BACK), target(20, Muscle.CHEST),
            target(10, Muscle.SHOULDERS), target(10, BICEPS, TRICEPS), target(10, Muscle.CORE),
        ),
    ),
    ;

    /** Every muscle this focus works, for choosing warm-up moves. */
    val muscles: Set<Muscle> get() = mix.flatMapTo(mutableSetOf()) { it.muscles }
}

enum class WorkoutFormat {
    /** Pairs of exercises done back to back (the owner's favourite). */
    SUPERSETS,

    /** Four to six exercises done back to back, then repeated. */
    CIRCUIT,

    /** All sets of one exercise, then the next. */
    STRAIGHT_SETS,
}

data class WorkoutRequest(
    val focus: Focus,
    val minutes: Int = DEFAULT_MINUTES,
    val format: WorkoutFormat = WorkoutFormat.SUPERSETS,
) {
    companion object {
        const val DEFAULT_MINUTES = 30
        const val MIN_MINUTES = 15
        const val MAX_MINUTES = 90
        const val MINUTES_STEP = 5
    }
}
