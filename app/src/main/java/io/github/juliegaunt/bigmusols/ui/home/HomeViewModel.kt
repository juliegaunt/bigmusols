package io.github.juliegaunt.bigmusols.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.settings.AppSettings
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The choices for the next workout, remembered between visits. */
class HomeViewModel(private val settings: AppSettings) : ViewModel() {
    private val state = MutableStateFlow(settings.lastRequest)
    val request: StateFlow<WorkoutRequest> = state.asStateFlow()

    fun setFocus(focus: Focus) = change { it.copy(focus = focus) }

    fun setFormat(format: WorkoutFormat) = change { it.copy(format = format) }

    /** Changes the length by one 5-minute step, within 15 to 90 minutes. */
    fun changeMinutes(steps: Int) = change {
        val minutes = it.minutes + steps * WorkoutRequest.MINUTES_STEP
        it.copy(minutes = minutes.coerceIn(WorkoutRequest.MIN_MINUTES, WorkoutRequest.MAX_MINUTES))
    }

    private fun change(transform: (WorkoutRequest) -> WorkoutRequest) {
        state.update(transform)
        settings.lastRequest = state.value
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel(appContainer.settings) }
        }
    }
}
