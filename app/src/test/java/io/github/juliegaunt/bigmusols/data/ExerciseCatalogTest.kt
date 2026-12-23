package io.github.juliegaunt.bigmusols.data

import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Level
import io.github.juliegaunt.bigmusols.data.catalog.Measure
import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Checks the real library file the app ships, so a hand edit can't quietly break it. */
class ExerciseCatalogTest {
    private val catalog = ExerciseCatalog.parse(File("src/main/assets/${ExerciseCatalog.ASSET}").readText())
    private val exercises = catalog.exercises
    private val loads = setOf(Equipment.BARBELL, Equipment.DUMBBELLS, Equipment.KETTLEBELLS)

    @Test
    fun `ids are unique and url-safe`() {
        val ids = exercises.map { it.id }
        assertEquals("duplicate ids", ids.size, ids.toSet().size)
        ids.forEach { assertTrue("bad id: $it", it.matches(Regex("[a-z0-9]+(-[a-z0-9]+)*"))) }
    }

    @Test
    fun `names are unique`() {
        val names = exercises.map { it.name.lowercase() }
        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun `every exercise is complete`() {
        exercises.forEach { e ->
            assertTrue("${e.id} has no main muscle", e.primary.isNotEmpty())
            assertTrue("${e.id} has no instructions", e.instructions.isNotEmpty() && e.instructions.none { it.isBlank() })
            assertTrue("${e.id} lists a muscle as main and secondary", e.primary.intersect(e.secondary.toSet()).isEmpty())
            assertTrue("${e.id} has an empty equipment option", e.equipment.none { it.isEmpty() })
        }
    }

    @Test
    fun `warm-up moves, stretches and yoga are timed`() {
        exercises.filter { it.kind in setOf(ExerciseKind.MOBILITY, ExerciseKind.STRETCH, ExerciseKind.YOGA) }
            .forEach { assertEquals(it.id, Measure.TIME, it.measure) }
    }

    @Test
    fun `weight is logged only for loaded exercises`() {
        exercises.filter { it.measure == Measure.WEIGHT_REPS }.forEach { e ->
            assertTrue("${e.id} logs weight but needs no weights", e.equipment.any { option -> option.any { it in loads } })
        }
    }

    @Test
    fun `strength and cardio exercises have a movement type, the rest don't`() {
        exercises.forEach { e ->
            val needsPattern = e.kind == ExerciseKind.STRENGTH || e.kind == ExerciseKind.CARDIO
            assertEquals(e.id, needsPattern, e.pattern != null)
        }
    }

    @Test
    fun `rep overrides are a sensible range`() {
        exercises.mapNotNull { e -> e.reps?.let { e to it } }.forEach { (e, reps) ->
            assertEquals(e.id, 2, reps.size)
            assertTrue(e.id, reps[0] in 1..reps[1])
            assertTrue("${e.id} is timed, so reps don't apply", e.measure != Measure.TIME)
        }
    }

    @Test
    fun `every muscle the workouts focus on has plenty of exercises`() {
        val strength = exercises.filter { it.kind == ExerciseKind.STRENGTH }
        val focusMuscles = Muscle.entries - setOf(Muscle.ADDUCTORS, Muscle.FOREARMS, Muscle.LOWER_BACK)
        focusMuscles.forEach { muscle ->
            val count = strength.count { muscle in it.primary }
            assertTrue("only $count strength exercises for $muscle", count >= 3)
        }
    }

    @Test
    fun `there are enough exercises for HIIT, warm-ups and cool-downs`() {
        assertTrue(exercises.count { it.hiit } >= 30)
        assertTrue(exercises.count { it.warmup } >= 15)
        assertTrue(exercises.count { it.kind == ExerciseKind.YOGA } >= 10)
        assertTrue(exercises.count { it.kind == ExerciseKind.STRETCH || it.kind == ExerciseKind.YOGA } >= 25)
    }

    @Test
    fun `looks up exercises by id`() {
        val bench = checkNotNull(catalog["barbell-bench-press"])
        assertEquals("Barbell Bench Press", bench.name)
        assertEquals(listOf(listOf(Equipment.BARBELL, Equipment.BENCH)), bench.equipment)
        assertEquals(null, catalog["no-such-exercise"])
    }

    @Test
    fun `canDoWith needs every item of at least one option`() {
        val gobletSquat = exercise(listOf(listOf(Equipment.DUMBBELLS), listOf(Equipment.KETTLEBELLS)))
        assertTrue(gobletSquat.canDoWith(setOf(Equipment.KETTLEBELLS)))
        assertFalse(gobletSquat.canDoWith(setOf(Equipment.BARBELL)))

        val benchPress = exercise(listOf(listOf(Equipment.BARBELL, Equipment.BENCH)))
        assertFalse(benchPress.canDoWith(setOf(Equipment.BARBELL)))
        assertTrue(benchPress.canDoWith(setOf(Equipment.BARBELL, Equipment.BENCH, Equipment.DUMBBELLS)))

        assertTrue("bodyweight needs nothing", exercise(emptyList()).canDoWith(emptySet()))
    }

    @Test
    fun `ignores fields it doesn't know`() {
        val parsed = ExerciseCatalog.parse(
            """{"exercises":[{"id":"x","name":"X","kind":"strength","primary":["chest"],"measure":"reps",
               "level":"beginner","instructions":["Do it."],"futureField":42}]}""",
        )
        assertEquals("x", parsed.exercises.single().id)
    }

    private fun exercise(equipment: List<List<Equipment>>) = Exercise(
        id = "test", name = "Test", kind = ExerciseKind.STRENGTH, primary = listOf(Muscle.QUADS),
        equipment = equipment, measure = Measure.REPS, level = Level.BEGINNER, instructions = listOf("Go."),
    )
}
