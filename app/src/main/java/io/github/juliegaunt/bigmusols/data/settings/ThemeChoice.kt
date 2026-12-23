package io.github.juliegaunt.bigmusols.data.settings

/**
 * The app's colour themes: all black, each with a different highlight colour.
 * Saved by name, so these constant names must never change.
 */
enum class ThemeChoice {
    ORANGE,
    PURPLE,
    GREEN,
    LIME,
    ;

    companion object {
        val DEFAULT = PURPLE
    }
}
