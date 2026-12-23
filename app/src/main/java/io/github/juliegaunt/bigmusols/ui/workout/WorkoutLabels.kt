package io.github.juliegaunt.bigmusols.ui.workout

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.Prescription
import io.github.juliegaunt.bigmusols.data.workout.TimedMove
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat

@get:StringRes
val Focus.label: Int
    get() = when (this) {
        Focus.CHEST -> R.string.focus_chest
        Focus.BACK -> R.string.focus_back
        Focus.SHOULDERS -> R.string.focus_shoulders
        Focus.ARMS -> R.string.focus_arms
        Focus.LEGS -> R.string.focus_legs
        Focus.CORE -> R.string.focus_core
        Focus.UPPER -> R.string.focus_upper
        Focus.LOWER -> R.string.focus_lower
        Focus.FULL_BODY -> R.string.focus_full_body
    }

@get:StringRes
val WorkoutFormat.label: Int
    get() = when (this) {
        WorkoutFormat.SUPERSETS -> R.string.format_supersets
        WorkoutFormat.CIRCUIT -> R.string.format_circuit
        WorkoutFormat.STRAIGHT_SETS -> R.string.format_straight_sets
    }

/** "3 × 8–10", "3 × 30–45 s", with "each side" for one-sided exercises. */
@Composable
fun prescriptionText(prescription: Prescription, perSide: Boolean): String {
    val reps = prescription.reps
    val seconds = prescription.seconds
    val text = when {
        reps != null -> stringResource(R.string.prescription_reps, prescription.sets, reps.first, reps.last)
        seconds != null -> stringResource(R.string.prescription_seconds, prescription.sets, seconds.first, seconds.last)
        else -> prescription.sets.toString()
    }
    return if (perSide) stringResource(R.string.each_side, text) else text
}

/** "45 s", or "30 s each side". */
@Composable
fun timedMoveText(move: TimedMove): String {
    val text = stringResource(R.string.seconds, move.seconds)
    return if (move.exercise.perSide) stringResource(R.string.each_side, text) else text
}
