package io.github.juliegaunt.bigmusols.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import io.github.juliegaunt.bigmusols.data.settings.ThemeChoice

// Every theme is true black with neutral greys; only the highlight colour changes.
// For each highlight: primary (headers, main buttons), a dark container of the same hue for
// selected chips and tonal buttons, and the light text that sits on it.
private class Highlight(
    val primary: Long,
    val onPrimary: Long,
    val primaryContainer: Long,
    val onPrimaryContainer: Long,
    val secondary: Long,
    val onSecondary: Long,
    val secondaryContainer: Long,
    val onSecondaryContainer: Long,
    val inversePrimary: Long,
)

private val ThemeChoice.highlight: Highlight
    get() = when (this) {
        ThemeChoice.ORANGE -> Highlight(
            0xFFFF7A1A, 0xFF1F0D00, 0xFF6B2E00, 0xFFFFDBC7,
            0xFFFFB68A, 0xFF3A1A05, 0xFF45210C, 0xFFFFD2B3, 0xFFC2410C,
        )
        ThemeChoice.PURPLE -> Highlight(
            0xFFB794FF, 0xFF1E0B45, 0xFF4A2F8A, 0xFFE9DDFF,
            0xFFCDBDFF, 0xFF2A1C55, 0xFF2E2150, 0xFFE6DBFF, 0xFF6B46C1,
        )
        ThemeChoice.GREEN -> Highlight(
            0xFF34D399, 0xFF00291A, 0xFF005236, 0xFFB9F6DC,
            0xFF8EE7C1, 0xFF003826, 0xFF0E3A2B, 0xFFB9F6DC, 0xFF047857,
        )
        ThemeChoice.LIME -> Highlight(
            0xFFC3F53C, 0xFF1A2200, 0xFF3D5000, 0xFFEDFFB8,
            0xFFD9F58A, 0xFF283300, 0xFF2C370A, 0xFFEDFFB8, 0xFF4D7C0F,
        )
    }

/** The theme's highlight colour, for showing it as a swatch. */
val ThemeChoice.accent: Color get() = Color(highlight.primary)

private fun blackScheme(h: Highlight): ColorScheme = darkColorScheme(
    primary = Color(h.primary),
    onPrimary = Color(h.onPrimary),
    primaryContainer = Color(h.primaryContainer),
    onPrimaryContainer = Color(h.onPrimaryContainer),
    secondary = Color(h.secondary),
    onSecondary = Color(h.onSecondary),
    secondaryContainer = Color(h.secondaryContainer),
    onSecondaryContainer = Color(h.onSecondaryContainer),
    tertiary = Color(h.secondary),
    onTertiary = Color(h.onSecondary),
    tertiaryContainer = Color(h.secondaryContainer),
    onTertiaryContainer = Color(h.onSecondaryContainer),
    inversePrimary = Color(h.inversePrimary),
    surfaceTint = Color(h.primary),
    background = Color.Black,
    onBackground = Color(0xFFF2F2F2),
    surface = Color.Black,
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFC7C7C7),
    outline = Color(0xFF7A7A7A),
    outlineVariant = Color(0xFF333333),
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF2C2C2C),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0E0E0E),
    surfaceContainer = Color(0xFF141414),
    surfaceContainerHigh = Color(0xFF1C1C1C),
    surfaceContainerHighest = Color(0xFF262626),
    inverseSurface = Color(0xFFE6E6E6),
    inverseOnSurface = Color(0xFF1C1C1C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun BigMusolsTheme(
    choice: ThemeChoice = ThemeChoice.DEFAULT,
    content: @Composable () -> Unit,
) {
    MaterialTheme(colorScheme = blackScheme(choice.highlight), content = content)
}
