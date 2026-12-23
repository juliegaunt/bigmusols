package io.github.juliegaunt.bigmusols.ui.workout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.data.repository.EquipmentRepository
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.Slot
import io.github.juliegaunt.bigmusols.data.workout.Workout
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutGenerator
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import io.github.juliegaunt.bigmusols.ui.navigation.ARG_FOCUS
import io.github.juliegaunt.bigmusols.ui.navigation.ARG_FORMAT
import io.github.juliegaunt.bigmusols.ui.navigation.ARG_MINUTES
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class PreviewUiState(
    val request: WorkoutRequest,
    /** Null while the workout is being built. */
    val workout: Workout? = null,
    /** Set when a swap found nothing else that fits; cleared once shown. */
    val nothingToSwap: Boolean = false,
)

/**
 * Builds a workout for the request in the route and lets the person swap exercises or start
 * over. The seed is kept in the saved state, so the same workout comes back after a rotation.
 */
class WorkoutPreviewViewModel(
    private val savedState: SavedStateHandle,
    private val catalog: Deferred<ExerciseCatalog>,
    private val equipment: EquipmentRepository,
) : ViewModel() {
    private val request = WorkoutRequest(
        focus = Focus.valueOf(checkNotNull(savedState[ARG_FOCUS])),
        minutes = checkNotNull(savedState[ARG_MINUTES]),
        format = WorkoutFormat.valueOf(checkNotNull(savedState[ARG_FORMAT])),
    )
    private val state = MutableStateFlow(PreviewUiState(request))
    val uiState: StateFlow<PreviewUiState> = state.asStateFlow()

    private var generator: WorkoutGenerator? = null

    init {
        viewModelScope.launch {
            val owned = equipment.setup.first().owned
            generator = WorkoutGenerator(catalog.await().exercises, owned)
            build(savedState[KEY_SEED] ?: Random.nextLong())
        }
    }

    /** Throws the workout away and builds a new one. */
    fun regenerate() = build(Random.nextLong())

    fun swap(slot: Slot) {
        val gen = generator ?: return
        val workout = state.value.workout ?: return
        val swapped = gen.swap(workout, slot, Random.nextLong())
        state.update { if (swapped == null) it.copy(nothingToSwap = true) else it.copy(workout = swapped) }
    }

    fun swapMessageShown() = state.update { it.copy(nothingToSwap = false) }

    private fun build(seed: Long) {
        val gen = generator ?: return
        savedState[KEY_SEED] = seed
        state.update { it.copy(workout = gen.generate(request, seed)) }
    }

    companion object {
        private const val KEY_SEED = "seed"

        val Factory = viewModelFactory {
            initializer {
                WorkoutPreviewViewModel(createSavedStateHandle(), appContainer.catalog, appContainer.equipmentRepository)
            }
        }
    }
}
