package io.github.juliegaunt.bigmusols.ui.exercises

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Level
import io.github.juliegaunt.bigmusols.data.catalog.Mechanic
import io.github.juliegaunt.bigmusols.data.catalog.Muscle

// The words shown for the library's values. They live here, not in the data classes, so that the
// data layer doesn't depend on Android resources.

@get:StringRes
val Muscle.label: Int
    get() = when (this) {
        Muscle.CHEST -> R.string.muscle_chest
        Muscle.UPPER_BACK -> R.string.muscle_upper_back
        Muscle.LATS -> R.string.muscle_lats
        Muscle.LOWER_BACK -> R.string.muscle_lower_back
        Muscle.SHOULDERS -> R.string.muscle_shoulders
        Muscle.BICEPS -> R.string.muscle_biceps
        Muscle.TRICEPS -> R.string.muscle_triceps
        Muscle.FOREARMS -> R.string.muscle_forearms
        Muscle.CORE -> R.string.muscle_core
        Muscle.QUADS -> R.string.muscle_quads
        Muscle.HAMSTRINGS -> R.string.muscle_hamstrings
        Muscle.GLUTES -> R.string.muscle_glutes
        Muscle.ADDUCTORS -> R.string.muscle_adductors
        Muscle.CALVES -> R.string.muscle_calves
    }

@get:StringRes
val Equipment.label: Int
    get() = when (this) {
        Equipment.BARBELL -> R.string.equipment_barbell
        Equipment.BENCH -> R.string.equipment_bench
        Equipment.INCLINE_BENCH -> R.string.equipment_incline_bench
        Equipment.SQUAT_STANDS -> R.string.equipment_squat_stands
        Equipment.DUMBBELLS -> R.string.equipment_dumbbells
        Equipment.KETTLEBELLS -> R.string.equipment_kettlebells
        Equipment.MINI_BANDS -> R.string.equipment_mini_bands
        Equipment.LOOP_BANDS -> R.string.equipment_loop_bands
        Equipment.PULL_UP_BAR -> R.string.equipment_pull_up_bar
        Equipment.SUSPENSION_TRAINER -> R.string.equipment_suspension_trainer
    }

@get:StringRes
val ExerciseKind.label: Int
    get() = when (this) {
        ExerciseKind.STRENGTH -> R.string.kind_strength
        ExerciseKind.CARDIO -> R.string.kind_cardio
        ExerciseKind.MOBILITY -> R.string.kind_mobility
        ExerciseKind.STRETCH -> R.string.kind_stretch
        ExerciseKind.YOGA -> R.string.kind_yoga
    }

@get:StringRes
val Level.label: Int
    get() = when (this) {
        Level.BEGINNER -> R.string.level_beginner
        Level.INTERMEDIATE -> R.string.level_intermediate
        Level.EXPERT -> R.string.level_expert
    }

@get:StringRes
val Mechanic.label: Int
    get() = when (this) {
        Mechanic.COMPOUND -> R.string.mechanic_compound
        Mechanic.ISOLATION -> R.string.mechanic_isolation
    }

@get:StringRes
val LibraryGroup.label: Int
    get() = when (this) {
        LibraryGroup.STRENGTH -> R.string.group_strength
        LibraryGroup.CARDIO -> R.string.group_cardio
        LibraryGroup.HIIT -> R.string.group_hiit
        LibraryGroup.WARMUP -> R.string.group_warmup
        LibraryGroup.STRETCH -> R.string.group_stretch
        LibraryGroup.YOGA -> R.string.group_yoga
    }

/** "Chest, Triceps". */
@Composable
fun muscleList(muscles: List<Muscle>): String = muscles.map { stringResource(it.label) }.joinToString(", ")

/** One way to do an exercise, e.g. "Barbell + Bench". */
@Composable
fun equipmentOption(option: List<Equipment>): String =
    option.map { stringResource(it.label) }.reduce { a, b -> stringResource(R.string.equipment_join, a, b) }

/** Everything an exercise can be done with, e.g. "Dumbbells or Kettlebell", or "Bodyweight". */
@Composable
fun equipmentSummary(options: List<List<Equipment>>): String =
    if (options.isEmpty()) {
        stringResource(R.string.equipment_bodyweight)
    } else {
        options.map { equipmentOption(it) }.reduce { a, b -> stringResource(R.string.equipment_or, a, b) }
    }
