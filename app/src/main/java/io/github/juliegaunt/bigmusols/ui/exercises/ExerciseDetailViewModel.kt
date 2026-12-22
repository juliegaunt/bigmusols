package io.github.juliegaunt.bigmusols.ui.exercises

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.ui.navigation.ARG_EXERCISE_ID
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data object NotFound : DetailUiState
    data class Loaded(val exercise: Exercise) : DetailUiState
}

class ExerciseDetailViewModel(savedStateHandle: SavedStateHandle, catalog: Deferred<ExerciseCatalog>) : ViewModel() {
    private val id: String = checkNotNull(savedStateHandle[ARG_EXERCISE_ID])
    private val state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            state.value = catalog.await()[id]?.let { DetailUiState.Loaded(it) } ?: DetailUiState.NotFound
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ExerciseDetailViewModel(createSavedStateHandle(), appContainer.catalog) }
        }
    }
}
