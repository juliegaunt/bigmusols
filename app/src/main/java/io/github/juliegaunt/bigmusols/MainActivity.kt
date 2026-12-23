package io.github.juliegaunt.bigmusols

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.juliegaunt.bigmusols.ui.navigation.BigMusolsNavHost
import io.github.juliegaunt.bigmusols.ui.theme.BigMusolsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Every theme is black, so the status and navigation bars always use light icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val settings = (application as BigMusolsApp).container.settings
        val firstLaunch = !settings.setupDone
        setContent {
            val theme by settings.theme.collectAsStateWithLifecycle()
            BigMusolsTheme(theme) {
                BigMusolsNavHost(firstLaunch = firstLaunch)
            }
        }
    }
}
