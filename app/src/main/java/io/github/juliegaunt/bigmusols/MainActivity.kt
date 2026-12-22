package io.github.juliegaunt.bigmusols

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.juliegaunt.bigmusols.ui.navigation.BigMusolsNavHost
import io.github.juliegaunt.bigmusols.ui.theme.BigMusolsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val firstLaunch = !(application as BigMusolsApp).container.settings.setupDone
        setContent {
            BigMusolsTheme {
                BigMusolsNavHost(firstLaunch = firstLaunch)
            }
        }
    }
}
