# BigMUSOLS

Offline Android app that builds one-off strength workouts from an exercise library organised by muscle, using only the equipment the owner has, and remembers what was lifted for each exercise. Personal use, to be published open source on GitHub (GPL-3.0-or-later). Push to GitHub only when the owner asks.

## Tech stack
- Kotlin, Jetpack Compose (Material 3), single-activity architecture
- Room for local storage; MVVM with ViewModels and Kotlin Flow; Robolectric for database tests
- kotlinx.serialization for the exercise library JSON and backups
- Min SDK 26, target latest stable SDK. This is a standalone project: its versions in `gradle/libs.versions.toml` are chosen and updated on their own merits, never tied to any other project
- Ask before adding any dependency not listed here

## Core rules
- Fully offline: the manifest has NO permissions (no INTERNET). Never add one without asking
- No analytics, ads, accounts, or cloud services; Android cloud backup is off (`data_extraction_rules.xml`)
- Pounds only. Weight + reps per set is all that is logged (time for timed holds)
- No progression suggestions yet (owner wants to see how the app performs first); just show and prefill what was done last time

## Owner's decisions (from planning, 2026-12-22)
- Focuses: Chest, Back, Shoulders, Arms, Legs, Core, Upper, Lower, Full Body. Muscle mixes:
  Chest = chest 55 / upper back 25 / core 20; Back = lats+upper back 60 / biceps 20 / core 20;
  Shoulders = shoulders 60 / upper back 20 / triceps 20; Arms = biceps 40 / triceps 40 / core 20;
  Legs = quads 35 / hamstrings+glutes 40 / calves 10 / core 15; Core = core 70 / glutes+lower back 30;
  Upper = chest, back, shoulders, arms evenly; Lower = quads, hamstrings, glutes, calves, core; Full Body = everything, compound lifts first
- Formats: supersets (default; antagonist pairs, 3 rounds, 30 s rest after each pair, about 3-4 pairs in 30 min), circuits, straight sets. Rest times adjustable in settings
- Workout length default 30 min; warm-up and cool-down are NOT counted in it
- Warm-up: about 5 min of dynamic moves related to the focus. Cool-down: 1-3 stretches or yoga poses with hold timers, not tied to the focus, favouring areas not stretched recently (owner wants to improve flexibility). Stretches are just checked off, not logged
- HIIT is its own mode (no focus), default 40 s on / 20 s off, can use equipment and bodyweight. Log weight for equipment moves, no reps
- Expert lifts (Olympic lifts etc.) are included; the owner swaps out anything they don't want
- Before starting, any exercise can be swapped or the whole workout regenerated
- Plate helper (milestone 4): tells which plates to load for a barbell or dumbbell weight, from the owner's inventory
- Owner's equipment: 45 lb barbell with bench (bar rests over the bench for presses or at squat height); barbell plates 2×2.5, 4×5, 2×10, 2×25, 2×35, 4×45 lb; 4 dumbbell handles (count as 0 lb) with plates 8×3, 7×5, 8×10 lb; kettlebells 15, 25, 35, 55 lb (one of each, so no two-kettlebell exercises); glute bands; pull-up bar with assistance bands; RX suspension straps. The bench inclines (`incline_bench` owned)
- Sets and reps (agreed 2026-12-23, `Prescription.forExercise`): 3 sets; compound loaded lifts 8-10, isolation 10-12, bodyweight/band and all core moves 12-15, timed holds 30-45 s; pull-ups 6-10; barbell Olympic lifts 3-5, dumbbell/kettlebell ones 5-8; a few skill moves set their own range in the library (`reps`). Straight sets rest 90 s after compound lifts, 60 s after isolation
- Cool-down is always 3 stretches/yoga poses, 45 s holds (owner chose the defaults 2026-12-23)
- Dumbbell weight is logged as the weight of ONE dumbbell ("25 lb" = 25 in each hand) (default chosen 2026-12-23)
- Starting mixes for the other focuses: Full Body = legs 30 / back 20 / chest 20 / shoulders 10 / arms 10 / core 10; Upper = chest 25 / back 25 / shoulders 20 / biceps 15 / triceps 15; Lower = quads 30 / hamstrings+glutes 40 / calves 10 / core 20

## Milestones (build in order; app must compile and run after each)
1. Project setup, exercise library, browse screen
2. Equipment setup on first launch, editable in settings (Room starts here)
3. Workout generator (with tests) + warm-up and cool-down picks; preview / swap / regenerate
4. Active workout: log sets, last-time prefill, rest timer, plate helper
5. History: past sessions, per-exercise history
6. HIIT mode: interval timer, sound and vibration cues, screen kept on
7. Backup export/import to a file (Storage Access Framework)
8. Signed release build

## Working style
- Explain any steps the owner needs to do in Android Studio or on the phone
- Propose a plan before large changes and wait for approval
- Write unit tests for the generator, the database layer and the library file
- Run a build after changes and fix errors before saying a step is done
- Keep README.md up to date

## Conventions
- Package / applicationId: `io.github.juliegaunt.bigmusols`; debug builds use suffix `.debug` and are named "BigMUSOLS (debug)"
- Versions live in `gradle/libs.versions.toml`; AGP 9 uses built-in Kotlin (no `kotlin-android` plugin)
- Manual DI via `AppContainer`; ViewModels use `viewModelFactory { initializer { appContainer ... } }`
- Navigation Compose with string routes (`ui/navigation/BigMusolsNavHost.kt`)
- UI strings go in `res/values/strings.xml`; enum → label mappings live in `ui/exercises/Labels.kt` (the data layer stays free of Android resources)
- Theme (owner's choice 2026-12-23): always black, no light mode. The person picks the highlight in Settings: `ThemeChoice` ORANGE, PURPLE (default), GREEN, LIME, saved by name in `AppSettings.theme` (a StateFlow that `MainActivity` follows, so a change shows at once). `ui/theme/Theme.kt` builds each scheme from neutral greys on #000 plus the highlight's tones; system bars always use light icons. No hard-coded colours in screens: use `MaterialTheme.colorScheme`. Icon: white dumbbell on orange #C2410C (`ic_launcher_foreground.xml`), the same for every theme
- The exercise library is `app/src/main/assets/exercises.json`, edited by hand; `ExerciseCatalog` loads it once in the background (`AppContainer.catalog`). It is NOT stored in Room: user data (history etc.) refers to exercises by `id`
- Exercise `id`s are permanent: never rename or reuse one, even when the name changes. History should also store the exercise name, so removed exercises still show
- Library fields: `kind` (strength, cardio, mobility = warm-up move, stretch, yoga), `primary`/`secondary` muscles, `equipment` (list of options, each a list needed together; empty = bodyweight), `measure` (weight_reps only when loaded with barbell, dumbbells or kettlebell; time for mobility, stretch and yoga), `perSide`, `hiit`, `warmup`, `level`, `mechanic`, `instructions`, `source`
- Most exercises come from free-exercise-db (Unlicense, commit a304abf2, `source` = `free-exercise-db/<id>`), with names cleaned up and equipment tags corrected by hand; suspension, glute-band, yoga and a few other exercises were written for this app (`source` = null). That dataset also has images, for if the owner wants pictures later
- Database (`data/db/BigMusolsDatabase`, schema v1 in `app/schemas/`): `equipment` (one row per `Equipment`: owned, `baseWeightLb` = empty bar or one dumbbell handle, `handles`) and `weights` (plates for barbell and dumbbells, bells for kettlebells; `count` is the total, not pairs). Room stores enums by Kotlin name, so `Equipment` constant names must never change
- Schema changes: bump the version, add an `AutoMigration` (or a manual one), commit the new `app/schemas/*.json`, and add a migration test
- One DAO and one repository per area: equipment (`EquipmentDao`/`EquipmentRepository`). Repositories save every change straight away
- `EquipmentRepository.setup` seeds `EquipmentSetup.DEFAULT` (the owner's gear) on first read, and adds a not-owned row for any `Equipment` added to the app later
- First launch: `AppSettings.setupDone` (SharedPreferences) is false, so the nav host starts on the equipment screen (`Routes.SETUP`) with a Done button; afterwards it opens from Settings (`Routes.EQUIPMENT`)
- Weights are pounds as `Double`; show them with `formatLb` ("45", "2.5") and the `weight_lb` string; typed weights go through `parseWeight` (`WeightDialog`)
- Library fields added in milestone 3: `pattern` (movement type, required on strength and cardio exercises; its `region` PUSH/PULL/LOWER/CORE pairs supersets) and optional `reps` [min, max] overrides
- Workout builder (`data/workout/`, plain Kotlin, `WorkoutGenerator`): filters to owned equipment; splits the exercise count between the focus's `MuscleTarget`s by percentage (`allocate`, largest remainder); prefers exercises whose FIRST primary muscle is in the target; first pick per target favours compound lifts; repeated movement types are down-weighted; order is Olympic → barbell compound → compound → isolation → core. Supersets pair push↔pull, lower↔other; never two barbell-only exercises in one superset or circuit (one bar), and the number of barbell exercises is capped so that always works. Circuits up to 6 (3 allowed in short workouts). It tries more exercises until the estimate (`WorkoutTiming`) reaches the length, keeping the closest; if over by more than 10% it drops blocks to 2 rounds (sets shown follow `block.rounds`). Warm-up: 1 cardio move (60 s) + 4 moves for the focus muscles (45 s, 30 s per side), never repeating a main exercise. Cool-down: yoga, stretch, then either. `RecentHistory` (exercises/stretched muscles by workouts ago) lowers repeats; empty until milestone 4 records workouts. The same seed always gives the same workout; `swap(workout, Slot, seed)` replaces one exercise within the same rules: same share of the focus (first primary muscle, like building), owned equipment, one-barbell rule, leaning to the same mechanic. The owner chose (2026-12-23) that swaps may change the movement type within those muscles ("mix it up"), rather than keeping to the same movement
- Screens: Home (start screen after setup: focus chips, length −/+ 15-90 in 5s, format segmented buttons; choices remembered in `AppSettings.lastRequest`; top-bar icons to the exercise list and Settings; section headers are questions in titleLarge, 40 dp apart) → Settings (gear icon, `Routes.SETTINGS`: Equipment row, Theme radio list; rest times and backup go here later) → Workout preview (`Routes.workout(request)`, seed kept in saved state; swap icon on every row, refresh icon top right builds another; the bottom Start workout button is disabled until milestone 4). The exercise list now has a back arrow
- `ExerciseCatalogTest` checks the shipped JSON (unique ids, complete entries, enough exercises per muscle and for HIIT/warm-up/cool-down); run it after every edit to the library

## Progress
- Milestone 1 done (2026-12-22, commit d3e4215): project, library (246 exercises), browse and detail screens. The owner tried it in the emulator from Android Studio (the emulator crashes when Claude starts it windowless) and asked to drop "Logged as" from the exercise page
- Milestone 2 done (2026-12-22): Room (schema v1), equipment screen (opens on first launch with a Done button; later from the gear icon on the exercise list), weights for barbell plates, dumbbell handles and plates, and kettlebells. The owner tried it in the emulator and is happy with it. They asked to drop the "My equipment" library filter (everything in the app suits their gear); workouts still use only owned equipment. 27 unit tests
- If Android Studio says "Configuration is still incorrect" after build files change, it needs a Gradle sync (File → Sync Project with Gradle Files) before Run works

## Next
- Milestone 3 built (2026-12-23), not yet committed: waiting for the owner to try it in the emulator. 52 unit tests (`WorkoutGeneratorTest` runs every focus × format × length over many seeds against the real library)
- Then milestone 4 (active workout): a Start button on the preview, log weight (one dumbbell's weight) and reps per set, prefill from last time, rest timer, plate helper, save sessions in Room, and feed `RecentHistory` from them
