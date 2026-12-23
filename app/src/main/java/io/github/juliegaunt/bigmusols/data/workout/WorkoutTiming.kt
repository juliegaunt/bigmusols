package io.github.juliegaunt.bigmusols.data.workout

/**
 * Rough timings, in seconds, used to fit a workout to the length asked for. They only need to be
 * close: the workout is built to the nearest whole block.
 */
object WorkoutTiming {
    /** One set of 8-15 reps. */
    const val SET_SECONDS = 40

    /** Changing sides on a one-sided exercise. */
    const val SWITCH_SIDES_SECONDS = 10

    /** Moving from one exercise to the next inside a superset or circuit. */
    const val CHANGEOVER_SECONDS = 15

    /** Getting an exercise ready (picking up dumbbells, moving to the bench…). */
    const val SETUP_SECONDS = 45

    /** Loading the bar and getting under it. */
    const val BARBELL_SETUP_SECONDS = 120

    /** Moving on to the next block. */
    const val NEXT_BLOCK_SECONDS = 30

    // Rest after each round (agreed with the owner).
    const val SUPERSET_REST_SECONDS = 30
    const val CIRCUIT_REST_SECONDS = 90
    const val COMPOUND_REST_SECONDS = 90
    const val ISOLATION_REST_SECONDS = 60

    // Warm-up and cool-down.
    const val WARMUP_CARDIO_SECONDS = 60
    const val WARMUP_MOVE_SECONDS = 45
    const val WARMUP_ONE_SIDE_SECONDS = 30
    const val STRETCH_HOLD_SECONDS = 45
    const val MOVE_CHANGEOVER_SECONDS = 10

    /** One set of [exercise], both sides included. */
    fun setSeconds(exercise: PlannedExercise): Int {
        val one = exercise.prescription.seconds?.last ?: SET_SECONDS
        return if (exercise.exercise.perSide) one * 2 + SWITCH_SIDES_SECONDS else one
    }

    fun blockSeconds(block: WorkoutBlock): Int {
        val setup = block.exercises.sumOf { if (it.exercise.needsBarbell) BARBELL_SETUP_SECONDS else SETUP_SECONDS }
        val round = block.exercises.sumOf(::setSeconds) + CHANGEOVER_SECONDS * (block.exercises.size - 1)
        return setup + block.rounds * round + (block.rounds - 1) * block.restSeconds + NEXT_BLOCK_SECONDS
    }

    /** The main part only: warm-up and cool-down are extra (the owner's choice). */
    fun mainSeconds(workout: Workout): Int = workout.blocks.sumOf(::blockSeconds)

    fun movesSeconds(moves: List<TimedMove>): Int {
        if (moves.isEmpty()) return 0
        val holds = moves.sumOf { if (it.exercise.perSide) it.seconds * 2 + SWITCH_SIDES_SECONDS else it.seconds }
        return holds + MOVE_CHANGEOVER_SECONDS * (moves.size - 1)
    }
}
