package io.github.juliegaunt.bigmusols.ui

import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Level
import io.github.juliegaunt.bigmusols.data.catalog.Measure
import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import io.github.juliegaunt.bigmusols.ui.exercises.ExerciseFilter
import io.github.juliegaunt.bigmusols.ui.exercises.LibraryGroup
import org.junit.Assert.assertEquals
import org.junit.Test

class ExerciseFilterTest {
    private val benchPress = exercise("Barbell Bench Press", ExerciseKind.STRENGTH, Muscle.CHEST, secondary = Muscle.TRICEPS)
    private val burpee = exercise("Burpee", ExerciseKind.CARDIO, Muscle.QUADS, hiit = true)
    private val armCircles = exercise("Arm Circles", ExerciseKind.MOBILITY, Muscle.SHOULDERS)
    private val gluteBridge = exercise("Glute Bridge", ExerciseKind.STRENGTH, Muscle.GLUTES, hiit = true, warmup = true)
    private val pigeon = exercise("Pigeon Pose", ExerciseKind.YOGA, Muscle.GLUTES)
    private val all = listOf(benchPress, burpee, armCircles, gluteBridge, pigeon)

    @Test
    fun `no filter shows everything`() {
        assertEquals(all, ExerciseFilter().apply(all))
    }

    @Test
    fun `search matches every word, in any order and case`() {
        assertEquals(listOf(benchPress), ExerciseFilter(query = "  press BENCH ").apply(all))
        assertEquals(emptyList<Exercise>(), ExerciseFilter(query = "bench squat").apply(all))
    }

    @Test
    fun `groups`() {
        assertEquals(listOf(burpee, gluteBridge), ExerciseFilter(group = LibraryGroup.HIIT).apply(all))
        assertEquals(listOf(armCircles, gluteBridge), ExerciseFilter(group = LibraryGroup.WARMUP).apply(all))
        assertEquals(listOf(pigeon), ExerciseFilter(group = LibraryGroup.YOGA).apply(all))
    }

    @Test
    fun `muscle filter uses main muscles only`() {
        assertEquals(listOf(gluteBridge, pigeon), ExerciseFilter(muscle = Muscle.GLUTES).apply(all))
        assertEquals(emptyList<Exercise>(), ExerciseFilter(muscle = Muscle.TRICEPS).apply(all))
    }

    @Test
    fun `filters combine`() {
        assertEquals(listOf(pigeon), ExerciseFilter(query = "pose", muscle = Muscle.GLUTES).apply(all))
        assertEquals(listOf(gluteBridge), ExerciseFilter(group = LibraryGroup.STRENGTH, muscle = Muscle.GLUTES).apply(all))
    }

    private fun exercise(
        name: String,
        kind: ExerciseKind,
        primary: Muscle,
        secondary: Muscle? = null,
        hiit: Boolean = false,
        warmup: Boolean = false,
    ) = Exercise(
        id = name.lowercase().replace(' ', '-'), name = name, kind = kind, primary = listOf(primary),
        secondary = listOfNotNull(secondary), measure = Measure.REPS, level = Level.BEGINNER,
        instructions = listOf("Go."), hiit = hiit, warmup = warmup,
    )
}
