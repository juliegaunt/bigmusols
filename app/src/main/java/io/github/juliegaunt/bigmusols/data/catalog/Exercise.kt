package io.github.juliegaunt.bigmusols.data.catalog

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One exercise from the built-in library (`assets/exercises.json`).
 *
 * [id] is permanent: workout history refers to exercises by it, so an id is never changed or
 * reused, even if the exercise is renamed.
 */
@Serializable
data class Exercise(
    val id: String,
    val name: String,
    val kind: ExerciseKind,
    /** The kind of movement, for strength and cardio exercises; null for warm-up moves, stretches and yoga. */
    val pattern: MovementPattern? = null,
    /** The muscles the exercise is mainly for. Never empty. */
    val primary: List<Muscle>,
    /** Muscles that also work, but less. Never repeats one from [primary]. */
    val secondary: List<Muscle> = emptyList(),
    /**
     * What it takes to do the exercise: any one of these options, each a set of equipment needed
     * together (e.g. barbell + bench, or dumbbells). Empty means bodyweight only.
     */
    val equipment: List<List<Equipment>> = emptyList(),
    val measure: Measure,
    /** Reps per set, as [min, max], where the usual ranges don't suit (a Turkish get-up, a pistol squat). */
    val reps: List<Int>? = null,
    val mechanic: Mechanic? = null,
    val level: Level,
    /** Done one side at a time (one arm or one leg), so each set is done twice. */
    val perSide: Boolean = false,
    /** Suits a HIIT interval: quick to set up and safe to do fast. */
    val hiit: Boolean = false,
    /** Can be part of a warm-up. */
    val warmup: Boolean = false,
    val instructions: List<String>,
    /** Where the exercise came from, e.g. `free-exercise-db/Plank`; null for ones written for this app. */
    val source: String? = null,
) {
    val isBodyweight: Boolean get() = equipment.isEmpty()

    /** Can only be done with the barbell (every option needs it). There is one bar to share. */
    val needsBarbell: Boolean get() = equipment.isNotEmpty() && equipment.all { Equipment.BARBELL in it }

    /** Whether someone who owns [owned] can do this exercise. */
    fun canDoWith(owned: Set<Equipment>): Boolean = equipment.isEmpty() || equipment.any { owned.containsAll(it) }
}

@Serializable
enum class ExerciseKind {
    @SerialName("strength") STRENGTH,
    @SerialName("cardio") CARDIO,

    /** Dynamic warm-up moves. */
    @SerialName("mobility") MOBILITY,

    /** Static stretches, for the cool-down. */
    @SerialName("stretch") STRETCH,

    /** Yoga poses, for the cool-down. */
    @SerialName("yoga") YOGA,
}

/**
 * The kind of movement. Workouts use it for variety (not two near-identical exercises) and to
 * pair exercises in supersets (a press with a row, legs with core).
 */
@Serializable
enum class MovementPattern(val region: Region) {
    @SerialName("horizontal_press") HORIZONTAL_PRESS(Region.PUSH),
    @SerialName("vertical_press") VERTICAL_PRESS(Region.PUSH),
    @SerialName("chest_fly") CHEST_FLY(Region.PUSH),
    @SerialName("shoulder_raise") SHOULDER_RAISE(Region.PUSH),
    @SerialName("triceps_press") TRICEPS_PRESS(Region.PUSH),
    @SerialName("triceps_extension") TRICEPS_EXTENSION(Region.PUSH),
    @SerialName("row") ROW(Region.PULL),
    @SerialName("vertical_pull") VERTICAL_PULL(Region.PULL),
    @SerialName("upper_back_isolation") UPPER_BACK_ISOLATION(Region.PULL),
    @SerialName("shrug") SHRUG(Region.PULL),
    @SerialName("pullover") PULLOVER(Region.PULL),
    @SerialName("curl") CURL(Region.PULL),
    @SerialName("wrist") WRIST(Region.PULL),
    @SerialName("squat") SQUAT(Region.LOWER),
    @SerialName("lunge") LUNGE(Region.LOWER),
    @SerialName("hinge") HINGE(Region.LOWER),
    @SerialName("bridge") BRIDGE(Region.LOWER),
    @SerialName("calf_raise") CALF_RAISE(Region.LOWER),
    @SerialName("glute_isolation") GLUTE_ISOLATION(Region.LOWER),
    @SerialName("hamstring_curl") HAMSTRING_CURL(Region.LOWER),
    @SerialName("olympic") OLYMPIC(Region.LOWER),
    @SerialName("core_flexion") CORE_FLEXION(Region.CORE),
    @SerialName("core_rotation") CORE_ROTATION(Region.CORE),
    @SerialName("core_stability") CORE_STABILITY(Region.CORE),
    @SerialName("back_extension") BACK_EXTENSION(Region.CORE),
    @SerialName("cardio") CARDIO(Region.CARDIO),
    ;

    enum class Region { PUSH, PULL, LOWER, CORE, CARDIO }
}

/** What gets logged for each set. */
@Serializable
enum class Measure {
    @SerialName("weight_reps") WEIGHT_REPS,
    @SerialName("reps") REPS,
    @SerialName("time") TIME,
}

@Serializable
enum class Mechanic {
    @SerialName("compound") COMPOUND,
    @SerialName("isolation") ISOLATION,
}

@Serializable
enum class Level {
    @SerialName("beginner") BEGINNER,
    @SerialName("intermediate") INTERMEDIATE,
    @SerialName("expert") EXPERT,
}

@Serializable
enum class Muscle {
    @SerialName("chest") CHEST,
    @SerialName("upper_back") UPPER_BACK,
    @SerialName("lats") LATS,
    @SerialName("lower_back") LOWER_BACK,
    @SerialName("shoulders") SHOULDERS,
    @SerialName("biceps") BICEPS,
    @SerialName("triceps") TRICEPS,
    @SerialName("forearms") FOREARMS,
    @SerialName("core") CORE,
    @SerialName("quads") QUADS,
    @SerialName("hamstrings") HAMSTRINGS,
    @SerialName("glutes") GLUTES,
    @SerialName("adductors") ADDUCTORS,
    @SerialName("calves") CALVES,
}

@Serializable
enum class Equipment {
    /** The barbell and its weight plates. */
    @SerialName("barbell") BARBELL,
    @SerialName("bench") BENCH,

    /** The bench's back rest raises to an incline. */
    @SerialName("incline_bench") INCLINE_BENCH,

    /** Uprights that hold the bar at shoulder height, for squats. */
    @SerialName("squat_stands") SQUAT_STANDS,
    @SerialName("dumbbells") DUMBBELLS,
    @SerialName("kettlebells") KETTLEBELLS,

    /** Short loop bands worn around the legs ("glute bands"). */
    @SerialName("mini_bands") MINI_BANDS,

    /** Long loop bands, like pull-up assistance bands. */
    @SerialName("loop_bands") LOOP_BANDS,
    @SerialName("pull_up_bar") PULL_UP_BAR,

    /** Suspension straps such as RX or TRX straps. */
    @SerialName("suspension_trainer") SUSPENSION_TRAINER,
}
