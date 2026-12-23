package io.github.juliegaunt.bigmusols.data.workout

import io.github.juliegaunt.bigmusols.data.catalog.Equipment
import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseKind
import io.github.juliegaunt.bigmusols.data.catalog.Measure
import io.github.juliegaunt.bigmusols.data.catalog.Mechanic
import io.github.juliegaunt.bigmusols.data.catalog.MovementPattern
import io.github.juliegaunt.bigmusols.data.catalog.MovementPattern.Region
import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random

/**
 * What was done recently, so workouts can lean away from it. Keys map to how many workouts ago
 * (1 = the last one). Empty until workouts are recorded.
 */
data class RecentHistory(
    val exercises: Map<String, Int> = emptyMap(),
    val stretchedMuscles: Map<Muscle, Int> = emptyMap(),
) {
    companion object {
        val NONE = RecentHistory()
    }
}

/** Where an exercise sits in a [Workout], for swapping it. */
sealed interface Slot {
    data class Warmup(val index: Int) : Slot
    data class Main(val block: Int, val index: Int) : Slot
    data class Cooldown(val index: Int) : Slot
}

/**
 * Builds workouts from the exercise library, using only exercises the [owned] equipment allows.
 * Plain Kotlin, so it can be tested without a phone. The same seed always gives the same workout.
 */
class WorkoutGenerator(
    exercises: List<Exercise>,
    owned: Set<Equipment>,
    private val history: RecentHistory = RecentHistory.NONE,
) {
    private val doable = exercises.filter { it.canDoWith(owned) }
    private val strength = doable.filter { it.kind == ExerciseKind.STRENGTH && it.pattern != null }
    private val warmupMoves = doable.filter { it.warmup || it.kind == ExerciseKind.MOBILITY }
    private val stretches = doable.filter { it.kind == ExerciseKind.STRETCH || it.kind == ExerciseKind.YOGA }

    fun generate(request: WorkoutRequest, seed: Long): Workout {
        val target = request.minutes * 60
        var best: List<WorkoutBlock> = emptyList()
        var bestGap = Int.MAX_VALUE
        var lastCount = -1
        for (count in counts(request.format)) {
            val picked = pickMain(request, count, Random(seed))
            if (picked.size == lastCount) break // the library has run out of exercises for this focus
            lastCount = picked.size
            val full = arrange(picked, request.format)
            val fullSeconds = full.sumOf(WorkoutTiming::blockSeconds)
            val blocks = if (fullSeconds > target * OVER_TIME_ALLOWED) trimRounds(full, target) else full
            val gap = abs(blocks.sumOf(WorkoutTiming::blockSeconds) - target)
            if (gap < bestGap) {
                best = blocks
                bestGap = gap
            }
            if (fullSeconds >= target) break
        }
        val random = Random(seed + 1)
        // Some exercises count as both strength and warm-up (a band pull-apart): the main part has them.
        val main = best.flatMap { b -> b.exercises.map { it.exercise } }.toSet()
        return Workout(
            request = request,
            warmup = pickWarmup(request.focus, random, exclude = main),
            blocks = best,
            cooldown = pickCooldown(random),
        )
    }

    /** The workout with the exercise at [slot] replaced, or null if there is nothing else that fits. */
    fun swap(workout: Workout, slot: Slot, seed: Long): Workout? {
        val random = Random(seed)
        val used = workout.allExercises
        return when (slot) {
            is Slot.Main -> {
                val block = workout.blocks[slot.block]
                val current = block.exercises[slot.index]
                val othersUseBarbell = block.exercises.filterIndexed { i, _ -> i != slot.index }.any { it.exercise.needsBarbell }
                val otherPatterns = workout.mainExercises.filter { it !== current }.map { it.exercise.pattern }.toSet()
                val available = strength.filter { it !in used && !(othersUseBarbell && it.needsBarbell) }
                // As when building: exercises mainly for this share, others only if there are none.
                val candidates = available.filter { it.primary.first() in current.target.muscles }
                    .ifEmpty { available.filter { it.primary.any { m -> m in current.target.muscles } } }
                val replacement = pickWeighted(candidates, random) {
                    (if (it.mechanic == current.exercise.mechanic) 3.0 else 1.0) *
                        (if (it.pattern in otherPatterns) 0.15 else 1.0) *
                        recentFactor(it)
                } ?: return null
                val exercises = block.exercises.toMutableList()
                val prescription = Prescription.forExercise(replacement).copy(sets = block.rounds)
                exercises[slot.index] = PlannedExercise(replacement, prescription, current.target)
                val blocks = workout.blocks.toMutableList()
                blocks[slot.block] = block.copy(exercises = exercises)
                workout.copy(blocks = blocks)
            }
            is Slot.Warmup -> {
                val current = workout.warmup[slot.index]
                val cardio = current.exercise.kind == ExerciseKind.CARDIO
                val candidates = warmupMoves.filter { it !in used && (it.kind == ExerciseKind.CARDIO) == cardio }
                val replacement = pickWeighted(candidates, random) { warmupWeight(it, workout.request.focus) } ?: return null
                workout.copy(warmup = workout.warmup.replaced(slot.index, warmupMove(replacement)))
            }
            is Slot.Cooldown -> {
                val current = workout.cooldown[slot.index]
                val candidates = stretches.filter { it !in used }
                val replacement = pickWeighted(candidates, random) {
                    (if (it.kind == current.exercise.kind) 2.0 else 1.0) * stretchFactor(it)
                } ?: return null
                workout.copy(cooldown = workout.cooldown.replaced(slot.index, TimedMove(replacement, WorkoutTiming.STRETCH_HOLD_SECONDS)))
            }
        }
    }

    /**
     * How many exercises to try, from fewest to most. Supersets need pairs. Circuits are usually
     * four to six exercises, but a short workout may only have room for three.
     */
    private fun counts(format: WorkoutFormat): IntProgression = when (format) {
        WorkoutFormat.SUPERSETS -> 2..MAX_EXERCISES step 2
        WorkoutFormat.CIRCUIT -> 3..MAX_EXERCISES
        WorkoutFormat.STRAIGHT_SETS -> 1..MAX_EXERCISES
    }

    /**
     * Picks [count] strength exercises in the focus's muscle mix, ordered the way they should be
     * done: Olympic lifts, then other compound lifts (barbell first), isolation moves, core last.
     */
    private fun pickMain(request: WorkoutRequest, count: Int, random: Random): List<PlannedExercise> {
        val mix = request.focus.mix
        val shares = allocate(count, mix.map { it.percent })
        val barbellLimit = when (request.format) {
            WorkoutFormat.SUPERSETS -> count / 2
            WorkoutFormat.CIRCUIT -> circuitCount(count)
            WorkoutFormat.STRAIGHT_SETS -> count
        }
        val chosen = mutableListOf<PlannedExercise>()

        fun pickFor(target: MuscleTarget, first: Boolean): Boolean {
            val usedPatterns = chosen.map { it.exercise.pattern }.toSet()
            val barbellFull = chosen.count { it.exercise.needsBarbell } >= barbellLimit
            val available = strength.filter { e -> chosen.none { it.exercise == e } && !(barbellFull && e.needsBarbell) }
            // Exercises mainly for this share; ones that only partly work it if there are none left.
            val candidates = available.filter { it.primary.first() in target.muscles }
                .ifEmpty { available.filter { e -> e.primary.any { it in target.muscles } } }
            val exercise = pickWeighted(candidates, random) { e ->
                (if (first && e.mechanic == Mechanic.COMPOUND) 4.0 else 1.0) *
                    (if (e.pattern in usedPatterns) 0.15 else 1.0) *
                    (if (e.measure == Measure.WEIGHT_REPS) 1.5 else 1.0) *
                    recentFactor(e)
            } ?: return false
            chosen += PlannedExercise(exercise, Prescription.forExercise(exercise), target)
            return true
        }

        mix.forEachIndexed { i, target -> repeat(shares[i]) { n -> pickFor(target, first = n == 0) } }
        // If a share had too few exercises (say, no calf raises without the right equipment), fill
        // the gap from the biggest shares that still have some.
        val bySize = mix.sortedByDescending { it.percent }
        while (chosen.size < count) {
            if (bySize.none { pickFor(it, first = false) }) break
        }

        return chosen.sortedBy { order(it.exercise) }
    }

    private fun order(exercise: Exercise): Int = when {
        exercise.pattern == MovementPattern.OLYMPIC -> 0
        exercise.pattern?.region == Region.CORE -> 4
        exercise.mechanic == Mechanic.COMPOUND && exercise.needsBarbell -> 1
        exercise.mechanic == Mechanic.COMPOUND -> 2
        else -> 3
    }

    private fun arrange(exercises: List<PlannedExercise>, format: WorkoutFormat): List<WorkoutBlock> = when (format) {
        WorkoutFormat.STRAIGHT_SETS -> exercises.map {
            val rest = if (it.exercise.mechanic == Mechanic.COMPOUND) {
                WorkoutTiming.COMPOUND_REST_SECONDS
            } else {
                WorkoutTiming.ISOLATION_REST_SECONDS
            }
            WorkoutBlock(listOf(it), rounds = it.prescription.sets, restSeconds = rest)
        }
        WorkoutFormat.SUPERSETS -> pairUp(exercises).map {
            WorkoutBlock(it, rounds = Prescription.SETS, restSeconds = WorkoutTiming.SUPERSET_REST_SECONDS)
        }
        WorkoutFormat.CIRCUIT -> splitCircuits(exercises).map {
            WorkoutBlock(it, rounds = Prescription.SETS, restSeconds = WorkoutTiming.CIRCUIT_REST_SECONDS)
        }
    }

    /**
     * When the workout runs well over (a short workout with a heavy block), drops blocks from three rounds to two (last blocks first) while
     * that brings it closer to [targetSeconds]. The sets shown for each exercise follow.
     */
    private fun trimRounds(blocks: List<WorkoutBlock>, targetSeconds: Int): List<WorkoutBlock> {
        val result = blocks.toMutableList()
        for (i in result.indices.reversed()) {
            val total = result.sumOf(WorkoutTiming::blockSeconds)
            if (total <= targetSeconds * OVER_TIME_ALLOWED) break
            val block = result[i]
            if (block.rounds <= MIN_ROUNDS) continue
            val shorter = block.copy(
                rounds = block.rounds - 1,
                exercises = block.exercises.map { it.copy(prescription = it.prescription.copy(sets = block.rounds - 1)) },
            )
            val shorterTotal = total - WorkoutTiming.blockSeconds(block) + WorkoutTiming.blockSeconds(shorter)
            if (abs(shorterTotal - targetSeconds) < abs(total - targetSeconds)) result[i] = shorter
        }
        return result
    }

    /**
     * Pairs opposite movements (a press with a row, legs with core). Never two barbell exercises in
     * one pair: there's one bar, and reloading it every set would be miserable. Barbell exercises
     * are paired first so each gets a partner without one.
     */
    private fun pairUp(exercises: List<PlannedExercise>): List<List<PlannedExercise>> {
        val remaining = exercises.toMutableList()
        val pairs = mutableListOf<List<PlannedExercise>>()
        while (remaining.isNotEmpty()) {
            val first = remaining.firstOrNull { it.exercise.needsBarbell } ?: remaining.first()
            remaining.remove(first)
            val partner = remaining
                .filter { !(first.exercise.needsBarbell && it.exercise.needsBarbell) }
                .maxByOrNull { pairScore(first.exercise, it.exercise) } // first of equals wins
            if (partner == null) {
                pairs += listOf(first)
            } else {
                remaining.remove(partner)
                pairs += listOf(first, partner).sortedBy { exercises.indexOf(it) }
            }
        }
        return pairs.sortedBy { pair -> pair.minOf { exercises.indexOf(it) } }
    }

    private fun pairScore(a: Exercise, b: Exercise): Int {
        val regions = setOf(a.pattern?.region, b.pattern?.region)
        return when {
            regions == setOf(Region.PUSH, Region.PULL) -> 3
            Region.LOWER in regions && regions.size == 2 -> 2
            Region.CORE in regions && regions.size == 2 -> 1
            else -> 0
        }
    }

    /** Up to six exercises a circuit, at most one barbell exercise in each. */
    private fun splitCircuits(exercises: List<PlannedExercise>): List<List<PlannedExercise>> {
        val circuits = List(circuitCount(exercises.size)) { mutableListOf<PlannedExercise>() }
        val (barbell, other) = exercises.partition { it.exercise.needsBarbell }
        barbell.forEachIndexed { i, e -> circuits[i % circuits.size] += e }
        other.forEach { e -> circuits.minBy { it.size } += e }
        return circuits.filter { it.isNotEmpty() }
            .map { c -> c.sortedBy { exercises.indexOf(it) } }
            .sortedBy { c -> c.minOf { exercises.indexOf(it) } }
    }

    private fun circuitCount(exercises: Int) = ceil(exercises / 6.0).toInt().coerceAtLeast(1)

    /** One cardio move to get warm, then moves for the day's muscles. */
    private fun pickWarmup(focus: Focus, random: Random, exclude: Set<Exercise>): List<TimedMove> {
        val moves = mutableListOf<Exercise>()
        val pool = warmupMoves.filter { it !in exclude }
        pickWeighted(pool.filter { it.kind == ExerciseKind.CARDIO }, random) { 1.0 }?.let { moves += it }
        repeat(WARMUP_MOVES) {
            val covered = moves.map { it.primary.first() }.toSet()
            val candidates = pool.filter { it.kind != ExerciseKind.CARDIO && it !in moves }
            pickWeighted(candidates, random) {
                warmupWeight(it, focus) * (if (it.primary.first() in covered) 0.3 else 1.0)
            }?.let { moves += it }
        }
        return moves.map(::warmupMove)
    }

    private fun warmupWeight(exercise: Exercise, focus: Focus): Double =
        if ((exercise.primary + exercise.secondary).any { it in focus.muscles }) 4.0 else 1.0

    private fun warmupMove(exercise: Exercise) = TimedMove(
        exercise,
        when {
            exercise.kind == ExerciseKind.CARDIO -> WorkoutTiming.WARMUP_CARDIO_SECONDS
            exercise.perSide -> WorkoutTiming.WARMUP_ONE_SIDE_SECONDS
            else -> WorkoutTiming.WARMUP_MOVE_SECONDS
        },
    )

    /**
     * Stretches and yoga, at least one of each when possible, for different parts of the body,
     * favouring parts that haven't been stretched lately. Not tied to the focus.
     */
    private fun pickCooldown(random: Random): List<TimedMove> {
        val picked = mutableListOf<Exercise>()
        val kinds = listOf(ExerciseKind.YOGA, ExerciseKind.STRETCH, null)
        for (i in 0 until COOLDOWN_STRETCHES) {
            val kind = kinds.getOrNull(i)
            val covered = picked.flatMap { it.primary }.toSet()
            val candidates = stretches.filter { it !in picked && (kind == null || it.kind == kind) }
                .ifEmpty { stretches.filter { it !in picked } }
            pickWeighted(candidates, random) {
                stretchFactor(it) * (if (it.primary.any { m -> m in covered }) 0.2 else 1.0)
            }?.let { picked += it }
        }
        return picked.map { TimedMove(it, WorkoutTiming.STRETCH_HOLD_SECONDS) }
    }

    private fun recentFactor(exercise: Exercise): Double = when (history.exercises[exercise.id]) {
        1 -> 0.2
        2 -> 0.5
        else -> 1.0
    }

    private fun stretchFactor(exercise: Exercise): Double {
        val lastStretched = exercise.primary.mapNotNull { history.stretchedMuscles[it] }.minOrNull()
        return when (lastStretched) {
            1 -> 0.3
            2 -> 0.6
            else -> 1.0
        }
    }

    private fun <T> pickWeighted(items: List<T>, random: Random, weight: (T) -> Double): T? {
        if (items.isEmpty()) return null
        val weights = items.map(weight)
        var roll = random.nextDouble() * weights.sum()
        items.forEachIndexed { i, item ->
            roll -= weights[i]
            if (roll < 0) return item
        }
        return items.last()
    }

    private fun <T> List<T>.replaced(index: Int, item: T): List<T> = toMutableList().also { it[index] = item }

    companion object {
        const val MAX_EXERCISES = 20
        const val MIN_ROUNDS = 2

        /** How far over the length asked for a workout may run before blocks lose a round. */
        const val OVER_TIME_ALLOWED = 1.1
        const val WARMUP_MOVES = 4
        const val COOLDOWN_STRETCHES = 3

        /**
         * Splits [count] exercises between shares by their percentages, rounding so the total is
         * exact (largest remainder first; ties go to the bigger share, then the earlier one).
         */
        fun allocate(count: Int, percents: List<Int>): List<Int> {
            val total = percents.sum().toDouble()
            val exact = percents.map { count * it / total }
            val result = exact.map { floor(it).toInt() }.toMutableList()
            val order = percents.indices.sortedWith(
                compareByDescending<Int> { exact[it] - result[it] }.thenByDescending { percents[it] }.thenBy { it },
            )
            order.take(count - result.sum()).forEach { result[it]++ }
            return result
        }
    }
}
