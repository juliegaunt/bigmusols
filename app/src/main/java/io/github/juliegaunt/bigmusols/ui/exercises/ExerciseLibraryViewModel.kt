package io.github.juliegaunt.bigmusols.ui.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.catalog.Exercise
import io.github.juliegaunt.bigmusols.data.catalog.ExerciseCatalog
import io.github.juliegaunt.bigmusols.data.catalog.Muscle
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryUiState(
    val filter: ExerciseFilter = ExerciseFilter(),
    /** The exercises to show, or null while the library is still loading. */
    val exercises: List<Exercise>? = null,
)

class ExerciseLibraryViewModel(catalog: Deferred<ExerciseCatalog>) : ViewModel() {
    private val all = MutableStateFlow<List<Exercise>?>(null)
    private val filter = MutableStateFlow(ExerciseFilter())

    init {
        viewModelScope.launch { all.value = catalog.await().exercises }
    }

    val uiState: StateFlow<LibraryUiState> = combine(all, filter) { exercises, filter ->
        LibraryUiState(filter, exercises?.let(filter::apply))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun setQuery(query: String) = filter.update { it.copy(query = query) }

    /** Selecting the group that is already selected clears it. */
    fun toggleGroup(group: LibraryGroup) = filter.update { it.copy(group = if (it.group == group) null else group) }

    fun setMuscle(muscle: Muscle?) = filter.update { it.copy(muscle = muscle) }

    companion object {
        val Factory = viewModelFactory {
            initializer { ExerciseLibraryViewModel(appContainer.catalog) }
        }
    }
}
