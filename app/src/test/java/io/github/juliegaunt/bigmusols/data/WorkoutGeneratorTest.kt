package io.github.juliegaunt.bigmusols.data

import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Mechanic
import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.Prescription
import io.github.juliegaunt.bigmusols.data.workout.RecentHistory
import io.github.juliegaunt.bigmusols.data.workout.Slot
import io.github.juliegaunt.bigmusols.data.workout.Workout
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutGenerator
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import io.github.juliegaunt.bigmusols.data.workout.WorkoutTiming
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.abs

/** Runs the generator against the real exercise library. */
class WorkoutGeneratorTest {
    private val library = ExerciseCatalog.parse(File("src/main/assets/${ExerciseCatalog.ASSET}").readText()).exercises
    private val everything = Equipment.entries.toSet()
    private val generator = WorkoutGenerator(library, everything)
    private val seeds = 1L..25L

    /** Every focus, format and a range of lengths, over many seeds. */
    private fun allWorkouts(gen: WorkoutGenerator = generator): Sequence<Workout> = sequence {
        for (focus in Focus.entries) for (format in WorkoutFormat.entries) for (minutes in listOf(15, 30, 45, 60, 90)) {
            for (seed in seeds.take(6)) yield(gen.generate(WorkoutRequest(focus, minutes, format), seed))
        }
    }

    @Test
    fun `the same seed gives the same workout`() {
        val request = WorkoutRequest(Focus.CHEST)
        assertEquals(generator.generate(request, 7), generator.generate(request, 7))
        assertNotEquals(generator.generate(request, 7), generator.generate(request, 8))
    }

    @Test
    fun `main part lands near the length asked for`() {
        allWorkouts().forEach { w ->
            val minutes = WorkoutTiming.mainSeconds(w) / 60.0
            val allowed = maxOf(5.0, w.request.minutes * 0.2)
            assertTrue("${w.request}: $minutes min", abs(minutes - w.request.minutes) <= allowed)
        }
    }

    @Test
    fun `sets shown match the rounds of each block`() {
        allWorkouts().forEach { w -> w.blocks.forEach { b -> b.exercises.forEach { assertEquals(b.rounds, it.prescription.sets) } } }
    }

    @Test
    fun `a 30 minute superset workout is about four pairs`() {
        seeds.forEach { seed ->
            val w = generator.generate(WorkoutRequest(Focus.CHEST), seed)
            assertTrue("${w.blocks.size} pairs", w.blocks.size in 3..4)
            assertTrue(w.blocks.all { it.exercises.size == 2 && it.rounds in 2..3 && it.restSeconds == 30 })
        }
    }

    @Test
    fun `no exercise appears twice`() {
        allWorkouts().forEach { w ->
            val all = w.warmup.map { it.exercise } + w.mainExercises.map { it.exercise } + w.cooldown.map { it.exercise }
            assertEquals(w.request.toString(), all.size, all.toSet().size)
        }
    }

    @Test
    fun `main exercises are strength exercises for the focus`() {
        allWorkouts().forEach { w ->
            val focusMuscles = w.request.focus.muscles
            w.mainExercises.forEach { p ->
                assertEquals(ExerciseKind.STRENGTH, p.exercise.kind)
                assertTrue("${p.exercise.name} in ${w.request.focus}", p.exercise.primary.any { it in focusMuscles })
                assertTrue(p.exercise.primary.any { it in p.target.muscles })
            }
        }
    }

    @Test
    fun `follows the focus mix`() {
        // 30 min of chest supersets = 8 exercises: 55% chest, 25% upper back, 20% core -> 4, 2, 2.
        seeds.forEach { seed ->
            val w = generator.generate(WorkoutRequest(Focus.CHEST), seed)
            val byTarget = w.mainExercises.groupingBy { it.target.muscles }.eachCount()
            if (w.mainExercises.size == 8) {
                assertEquals(4, byTarget[setOf(Muscle.CHEST)])
                assertEquals(2, byTarget[setOf(Muscle.UPPER_BACK)])
                assertEquals(2, byTarget[setOf(Muscle.CORE)])
            }
        }
    }

    @Test
    fun `allocate splits by percentages and always adds up`() {
        assertEquals(listOf(3, 2, 1), WorkoutGenerator.allocate(6, listOf(55, 25, 20)))
        assertEquals(listOf(4, 2, 2), WorkoutGenerator.allocate(8, listOf(55, 25, 20)))
        assertEquals(listOf(1, 0, 0), WorkoutGenerator.allocate(1, listOf(55, 25, 20)))
        for (n in 0..20) Focus.entries.forEach { f -> assertEquals(n, WorkoutGenerator.allocate(n, f.mix.map { it.percent }).sum()) }
    }

    @Test
    fun `never two barbell exercises in one superset or circuit`() {
        allWorkouts().filter { it.request.format != WorkoutFormat.STRAIGHT_SETS }.forEach { w ->
            w.blocks.forEach { b -> assertTrue(w.request.toString(), b.exercises.count { it.exercise.needsBarbell } <= 1) }
        }
    }

    @Test
    fun `circuits have up to six exercises, and four or more unless the workout is short`() {
        allWorkouts().filter { it.request.format == WorkoutFormat.CIRCUIT }.forEach { w ->
            w.blocks.forEach { assertTrue("${w.request}: ${it.exercises.size}", it.exercises.size in 2..6) }
            assertTrue(w.mainExercises.size >= if (w.request.minutes >= 30) 4 else 3)
        }
    }

    @Test
    fun `straight sets rest longer after compound lifts`() {
        val w = generator.generate(WorkoutRequest(Focus.UPPER, format = WorkoutFormat.STRAIGHT_SETS), 3)
        w.blocks.forEach { b ->
            assertEquals(1, b.exercises.size)
            val expected = if (b.exercises[0].exercise.mechanic == Mechanic.COMPOUND) 90 else 60
            assertEquals(expected, b.restSeconds)
        }
    }

    @Test
    fun `starts with a compound lift and ends with core`() {
        seeds.forEach { seed ->
            val w = generator.generate(WorkoutRequest(Focus.LEGS, format = WorkoutFormat.STRAIGHT_SETS), seed)
            assertEquals(Mechanic.COMPOUND, w.mainExercises.first().exercise.mechanic)
            assertTrue(w.mainExercises.last().exercise.primary.contains(Muscle.CORE))
        }
    }

    @Test
    fun `superset pairs are mostly opposite movements`() {
        var pushPull = 0
        var pairs = 0
        seeds.forEach { seed ->
            generator.generate(WorkoutRequest(Focus.UPPER), seed).blocks.forEach { b ->
                pairs++
                val regions = b.exercises.map { it.exercise.pattern?.region }.toSet()
                if (regions.size == 2) pushPull++
            }
        }
        assertTrue("$pushPull of $pairs pairs mix movements", pushPull >= pairs * 0.8)
    }

    @Test
    fun `uses only owned equipment`() {
        val noBarbell = everything - Equipment.BARBELL - Equipment.SUSPENSION_TRAINER
        allWorkouts(WorkoutGenerator(library, noBarbell)).forEach { w ->
            w.allExercises.forEach { assertTrue(it.name, it.canDoWith(noBarbell)) }
        }
    }

    @Test
    fun `still builds a workout with bodyweight only`() {
        val gen = WorkoutGenerator(library, emptySet())
        Focus.entries.forEach { focus ->
            val w = gen.generate(WorkoutRequest(focus), 1)
            assertTrue(focus.name, w.mainExercises.isNotEmpty())
            w.allExercises.forEach { assertTrue(it.isBodyweight) }
        }
    }

    @Test
    fun `warm-up is a cardio move then four moves, about five minutes`() {
        seeds.forEach { seed ->
            val w = generator.generate(WorkoutRequest(Focus.SHOULDERS), seed)
            assertEquals(5, w.warmup.size)
            assertEquals(ExerciseKind.CARDIO, w.warmup.first().exercise.kind)
            assertTrue(w.warmup.all { it.exercise.warmup || it.exercise.kind == ExerciseKind.MOBILITY })
            val minutes = WorkoutTiming.movesSeconds(w.warmup) / 60.0
            assertTrue("$minutes", minutes in 3.5..6.5)
        }
    }

    @Test
    fun `cool-down is three stretches with yoga and plain stretches`() {
        seeds.forEach { seed ->
            val cooldown = generator.generate(WorkoutRequest(Focus.ARMS), seed).cooldown
            assertEquals(3, cooldown.size)
            val kinds = cooldown.map { it.exercise.kind }.toSet()
            assertTrue(kinds.containsAll(setOf(ExerciseKind.YOGA, ExerciseKind.STRETCH)))
            assertTrue(cooldown.all { it.seconds == 45 })
        }
    }

    @Test
    fun `recently done exercises come up less`() {
        val request = WorkoutRequest(Focus.CHEST)
        val usual = seeds.flatMap { s -> generator.generate(request, s).mainExercises.map { it.exercise.id } }
        val favourite = usual.groupingBy { it }.eachCount().maxBy { it.value }.key
        val recent = WorkoutGenerator(library, everything, RecentHistory(exercises = mapOf(favourite to 1)))
        val after = seeds.flatMap { s -> recent.generate(request, s).mainExercises.map { it.exercise.id } }
        assertTrue(after.count { it == favourite } < usual.count { it == favourite })
    }

    @Test
    fun `swapping a main exercise keeps the slot's muscles and the barbell rule`() {
        seeds.forEach { seed ->
            val w = generator.generate(WorkoutRequest(Focus.FULL_BODY), seed)
            w.blocks.forEachIndexed { b, block ->
                block.exercises.indices.forEach { i ->
                    val swapped = checkNotNull(generator.swap(w, Slot.Main(b, i), seed)) { "nothing to swap in" }
                    val before = block.exercises[i]
                    val after = swapped.blocks[b].exercises[i]
                    assertNotEquals(before.exercise, after.exercise)
                    assertTrue(
                        "${after.exercise.name} is mainly for ${before.target.muscles}",
                        after.exercise.primary.first() in before.target.muscles,
                    )
                    assertTrue(swapped.blocks[b].exercises.count { it.exercise.needsBarbell } <= 1)
                    assertEquals(Prescription.forExercise(after.exercise).copy(sets = block.rounds), after.prescription)
                    assertEquals("nothing else changes", w.mainExercises.size, swapped.mainExercises.size)
                    assertEquals(swapped.allExercises.size, swapped.warmup.size + swapped.mainExercises.size + swapped.cooldown.size)
                }
            }
        }
    }

    @Test
    fun `swapping warm-up and cool-down moves`() {
        val w = generator.generate(WorkoutRequest(Focus.CORE), 5)
        val warm = generator.swap(w, Slot.Warmup(0), 1)!!
        assertNotEquals(w.warmup[0].exercise, warm.warmup[0].exercise)
        assertEquals(ExerciseKind.CARDIO, warm.warmup[0].exercise.kind)
        val cool = generator.swap(w, Slot.Cooldown(2), 1)!!
        assertNotEquals(w.cooldown[2].exercise, cool.cooldown[2].exercise)
        assertTrue(cool.cooldown[2].exercise.kind in setOf(ExerciseKind.STRETCH, ExerciseKind.YOGA))
    }

    @Test
    fun `prescriptions follow the agreed defaults`() {
        fun of(id: String) = Prescription.forExercise(library.first { it.id == id })
        assertEquals(8..10, of("barbell-bench-press").reps)
        assertEquals(10..12, of("dumbbell-lateral-raise").reps)
        assertEquals(12..15, of("push-up").reps)
        assertEquals(6..10, of("pull-up").reps)
        assertEquals(30..45, of("plank").seconds)
        library.filter { it.kind == ExerciseKind.STRENGTH }.forEach { assertEquals(3, Prescription.forExercise(it).sets) }
    }
}
