package io.github.juliegaunt.bigmusols.data

import androidx.test.core.app.ApplicationProvider
import io.github.juliegaunt.bigmusols.data.settings.AppSettings
import io.github.juliegaunt.bigmusols.data.settings.ThemeChoice
import io.github.juliegaunt.bigmusols.data.workout.Focus
import io.github.juliegaunt.bigmusols.data.workout.WorkoutFormat
import io.github.juliegaunt.bigmusols.data.workout.WorkoutRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AppSettingsTest {
    private val settings = AppSettings(ApplicationProvider.getApplicationContext())

    @Test
    fun `starts with setup not done and the default workout`() {
        assertFalse(settings.setupDone)
        assertEquals(WorkoutRequest(Focus.FULL_BODY, 30, WorkoutFormat.SUPERSETS), settings.lastRequest)
    }

    @Test
    fun `remembers setup and the last workout choices`() {
        settings.setupDone = true
        settings.lastRequest = WorkoutRequest(Focus.LEGS, 45, WorkoutFormat.CIRCUIT)
        val again = AppSettings(ApplicationProvider.getApplicationContext())
        assertTrue(again.setupDone)
        assertEquals(WorkoutRequest(Focus.LEGS, 45, WorkoutFormat.CIRCUIT), again.lastRequest)
    }

    @Test
    fun `starts purple and remembers the chosen theme`() {
        assertEquals(ThemeChoice.PURPLE, settings.theme.value)
        settings.setTheme(ThemeChoice.LIME)
        assertEquals(ThemeChoice.LIME, settings.theme.value)
        assertEquals(ThemeChoice.LIME, AppSettings(ApplicationProvider.getApplicationContext()).theme.value)
    }
}
