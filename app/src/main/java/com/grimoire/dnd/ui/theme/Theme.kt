package com.grimoire.dnd.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.grimoire.dnd.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = InkPrimary,
    secondary = EmberSecondary,
    tertiary = GoldAccent,
    background = ParchmentBackground,
    surface = ParchmentSurface,
    error = DangerColor
)

private val DarkColors = darkColorScheme(
    primary = ParchmentOnDark,
    secondary = EmberSecondaryDark,
    tertiary = GoldAccentDark,
    background = NightBackground,
    surface = NightSurface,
    error = DangerColor
)

@Composable
fun GrimoireTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (useDarkTheme) DarkColors else LightColors,
        typography = GrimoireTypography,
        content = content
    )
}
