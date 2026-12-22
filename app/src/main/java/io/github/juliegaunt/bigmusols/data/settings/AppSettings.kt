package io.github.juliegaunt.bigmusols.data.settings

import android.content.Context
import androidx.core.content.edit

/** Small settings that don't belong in the database. */
class AppSettings(context: Context) {
    private val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    /** Whether the person has been through the equipment setup that opens on first launch. */
    var setupDone: Boolean
        get() = prefs.getBoolean(KEY_SETUP_DONE, false)
        set(value) = prefs.edit { putBoolean(KEY_SETUP_DONE, value) }

    companion object {
        private const val FILE_NAME = "settings"
        private const val KEY_SETUP_DONE = "setupDone"
    }
}
