package io.github.juliegaunt.bigmusols.data.settings

import android.content.Context
import androidx.core.content.edit
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Small settings that don't belong in the database. */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    /** Whether the person has been through the equipment setup that opens on first launch. */
    var setupDone: Boolean
        get() = prefs.getBoolean(KEY_SETUP_DONE, false)
        set(value) = prefs.edit { putBoolean(KEY_SETUP_DONE, value) }

    /** The choices on the home screen, remembered for next time. */
    var lastRequest: WorkoutRequest
        get() = WorkoutRequest(
            focus = enumOrNull<Focus>(prefs.getString(KEY_FOCUS, null)) ?: Focus.FULL_BODY,
            minutes = prefs.getInt(KEY_MINUTES, WorkoutRequest.DEFAULT_MINUTES)
                .coerceIn(WorkoutRequest.MIN_MINUTES, WorkoutRequest.MAX_MINUTES),
            format = enumOrNull<WorkoutFormat>(prefs.getString(KEY_FORMAT, null)) ?: WorkoutFormat.SUPERSETS,
        )
        set(value) = prefs.edit {
            putString(KEY_FOCUS, value.focus.name)
            putInt(KEY_MINUTES, value.minutes)
            putString(KEY_FORMAT, value.format.name)
        }

    private val themeState = MutableStateFlow(
        enumOrNull<ThemeChoice>(prefs.getString(KEY_THEME, null)) ?: ThemeChoice.DEFAULT,
    )

    /** The colour theme; the whole app follows it as soon as it changes. */
    val theme: StateFlow<ThemeChoice> = themeState.asStateFlow()

    fun setTheme(choice: ThemeChoice) {
        prefs.edit { putString(KEY_THEME, choice.name) }
        themeState.value = choice
    }

    private inline fun <reified T : Enum<T>> enumOrNull(name: String?): T? = enumValues<T>().firstOrNull { it.name == name }

    companion object {
        private const val FILE_NAME = "settings"
        private const val KEY_SETUP_DONE = "setupDone"
        private const val KEY_FOCUS = "lastFocus"
        private const val KEY_MINUTES = "lastMinutes"
        private const val KEY_FORMAT = "lastFormat"
        private const val KEY_THEME = "theme"
    }
}
