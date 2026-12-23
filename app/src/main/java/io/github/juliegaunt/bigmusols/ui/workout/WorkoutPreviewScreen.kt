package io.github.juliegaunt.bigmusols.ui.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.juliegaunt.bigmusols.R
import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.workout.Slot
import io.github.juliegaunt.bigmusols.data.workout.TimedMove
import io.github.juliegaunt.bigmusols.data.workout.Workout
import io.github.juliegaunt.bigmusols.data.workout.WorkoutBlock
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutTiming
import io.github.juliegaunt.bigmusols.ui.exercises.equipmentSummary
import io.github.juliegaunt.bigmusols.ui.exercises.muscleList
import kotlin.math.roundToInt

/** The workout that was built: warm-up, the main part, cool-down. Any exercise can be swapped. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPreviewScreen(
    onBack: () -> Unit,
    onOpenExercise: (String) -> Unit,
    viewModel: WorkoutPreviewViewModel = viewModel(factory = WorkoutPreviewViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val workout = state.workout
    val snackbar = remember { SnackbarHostState() }
    val nothingToSwap = stringResource(R.string.preview_nothing_to_swap)
    LaunchedEffect(state.nothingToSwap) {
        if (state.nothingToSwap) {
            snackbar.showSnackbar(nothingToSwap)
            viewModel.swapMessageShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            R.string.preview_title,
                            stringResource(state.request.focus.label),
                            stringResource(state.request.format.label),
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::regenerate, enabled = workout != null) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.action_regenerate))
                    }
                },
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    // Logging sets arrives in milestone 4; until then the button only shows where it will be.
                    Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.action_start_workout))
                    }
                    Text(
                        stringResource(R.string.preview_start_soon),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            workout == null -> Centered(stringResource(R.string.preview_building), Modifier.padding(padding))
            workout.blocks.isEmpty() -> Centered(stringResource(R.string.preview_empty), Modifier.padding(padding))
            else -> WorkoutList(
                workout = workout,
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding() + 16.dp,
                ),
                onSwap = viewModel::swap,
                onOpenExercise = onOpenExercise,
            )
        }
    }
}

@Composable
private fun WorkoutList(
    workout: Workout,
    contentPadding: PaddingValues,
    onSwap: (Slot) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    val warmupTitle = stringResource(R.string.preview_warmup)
    val cooldownTitle = stringResource(R.string.preview_cooldown)
    LazyColumn(contentPadding = contentPadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text(
                stringResource(
                    R.string.preview_summary,
                    minutes(WorkoutTiming.mainSeconds(workout)),
                    minutes(WorkoutTiming.movesSeconds(workout.warmup)),
                    minutes(WorkoutTiming.movesSeconds(workout.cooldown)),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        movesCard("warmup", warmupTitle, workout.warmup, onOpenExercise) { onSwap(Slot.Warmup(it)) }
        workout.blocks.forEachIndexed { b, block ->
            item(key = "block-$b") {
                BlockCard(
                    title = blockTitle(workout.request.format, b),
                    block = block,
                    format = workout.request.format,
                    onSwap = { i -> onSwap(Slot.Main(b, i)) },
                    onOpenExercise = onOpenExercise,
                )
            }
        }
        movesCard("cooldown", cooldownTitle, workout.cooldown, onOpenExercise) { onSwap(Slot.Cooldown(it)) }
    }
}

private fun LazyListScope.movesCard(
    key: String,
    title: String,
    moves: List<TimedMove>,
    onOpenExercise: (String) -> Unit,
    onSwap: (Int) -> Unit,
) {
    if (moves.isEmpty()) return
    item(key = key) {
        OutlinedCard {
            CardHeader(title, subtitle = null)
            moves.forEachIndexed { i, move ->
                ExerciseRow(move.exercise, detail = timedMoveText(move), onOpen = onOpenExercise, onSwap = { onSwap(i) })
            }
        }
    }
}

@Composable
private fun BlockCard(
    title: String?,
    block: WorkoutBlock,
    format: WorkoutFormat,
    onSwap: (Int) -> Unit,
    onOpenExercise: (String) -> Unit,
) {
    OutlinedCard {
        val subtitle = if (format == WorkoutFormat.STRAIGHT_SETS) {
            stringResource(R.string.preview_rest_between_sets, block.restSeconds)
        } else {
            pluralStringResource(R.plurals.preview_rounds, block.rounds, block.rounds, block.restSeconds)
        }
        CardHeader(title, subtitle)
        block.exercises.forEachIndexed { i, planned ->
            if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            ExerciseRow(
                planned.exercise,
                detail = prescriptionText(planned.prescription, planned.exercise.perSide),
                onOpen = onOpenExercise,
                onSwap = { onSwap(i) },
            )
        }
    }
}

@Composable
private fun CardHeader(title: String?, subtitle: String?) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) {
        if (title != null) Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ExerciseRow(exercise: Exercise, detail: String, onOpen: (String) -> Unit, onSwap: () -> Unit) {
    ListItem(
        headlineContent = { Text(exercise.name) },
        supportingContent = {
            Column {
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Text("${muscleList(exercise.primary)} · ${equipmentSummary(exercise.equipment)}")
            }
        },
        trailingContent = {
            IconButton(onClick = onSwap) {
                Icon(painterResource(R.drawable.ic_swap), contentDescription = stringResource(R.string.action_swap))
            }
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable { onOpen(exercise.id) },
    )
}

@Composable
private fun blockTitle(format: WorkoutFormat, index: Int): String? = when (format) {
    WorkoutFormat.SUPERSETS -> stringResource(R.string.preview_superset, ('A' + index).toString())
    WorkoutFormat.CIRCUIT -> stringResource(R.string.preview_circuit, index + 1)
    WorkoutFormat.STRAIGHT_SETS -> null
}

@Composable
private fun Centered(text: String, modifier: Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun minutes(seconds: Int) = (seconds / 60.0).roundToInt()
