package io.github.juliegaunt.bigmusols.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.juliegaunt.bigmusols.appContainer
import io.github.juliegaunt.bigmusols.data.settings.AppSettings
import io.github.juliegaunt.bigmusols.data.settings.ThemeChoice
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(private val settings: AppSettings) : ViewModel() {
    val theme: StateFlow<ThemeChoice> = settings.theme

    fun setTheme(choice: ThemeChoice) = settings.setTheme(choice)

    companion object {
        val Factory = viewModelFactory {
            initializer { SettingsViewModel(appContainer.settings) }
        }
    }
}
