package io.github.juliegaunt.bigmusols.data.workout

import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.Measure
import io.github.juliegaunt.bigmusols.data.catalog.Mechanic
import io.github.juliegaunt.bigmusols.data.catalog.MovementPattern

/** A built workout: warm-up, the main part in blocks, and cool-down. */
data class Workout(
    val request: WorkoutRequest,
    val warmup: List<TimedMove>,
    val blocks: List<WorkoutBlock>,
    val cooldown: List<TimedMove>,
) {
    val mainExercises: List<PlannedExercise> get() = blocks.flatMap { it.exercises }

    /** Every exercise in the workout, to avoid picking one twice. */
    val allExercises: Set<Exercise>
        get() = (warmup.map { it.exercise } + mainExercises.map { it.exercise } + cooldown.map { it.exercise }).toSet()
}

/**
 * Exercises done together: a superset pair, a circuit, or one exercise on its own (straight
 * sets). Every exercise is done once per round, with [restSeconds] rest after each round.
 */
data class WorkoutBlock(
    val exercises: List<PlannedExercise>,
    val rounds: Int,
    val restSeconds: Int,
)

/** A main-part exercise, what to do, and which share of the focus it fills. */
data class PlannedExercise(
    val exercise: Exercise,
    val prescription: Prescription,
    val target: MuscleTarget,
)

/** A warm-up move or cool-down stretch, done for [seconds] (on each side, if the exercise is one-sided). */
data class TimedMove(val exercise: Exercise, val seconds: Int)

/** How much to do of one exercise: [sets] of [reps] reps, or of [seconds] for timed holds. */
data class Prescription(
    val sets: Int,
    val reps: IntRange? = null,
    val seconds: IntRange? = null,
) {
    companion object {
        const val SETS = 3

        /** The owner's defaults (agreed 2026-12-23). */
        fun forExercise(exercise: Exercise): Prescription = when {
            exercise.measure == Measure.TIME -> Prescription(SETS, seconds = 30..45)
            exercise.reps != null -> Prescription(SETS, reps = exercise.reps[0]..exercise.reps[1])
            exercise.pattern == MovementPattern.OLYMPIC && exercise.needsBarbell -> Prescription(SETS, reps = 3..5)
            exercise.pattern == MovementPattern.OLYMPIC -> Prescription(SETS, reps = 5..8)
            exercise.pattern == MovementPattern.VERTICAL_PULL -> Prescription(SETS, reps = 6..10)
            exercise.pattern?.region == MovementPattern.Region.CORE -> Prescription(SETS, reps = 12..15)
            exercise.measure == Measure.WEIGHT_REPS && exercise.mechanic == Mechanic.COMPOUND -> Prescription(SETS, reps = 8..10)
            exercise.measure == Measure.WEIGHT_REPS -> Prescription(SETS, reps = 10..12)
            else -> Prescription(SETS, reps = 12..15)
        }
    }
}
