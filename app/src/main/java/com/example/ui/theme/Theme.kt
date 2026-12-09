package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MicescapePrimary,
    onPrimary = MicescapeOnPrimary,
    primaryContainer = MicescapePrimaryContainer,
    onPrimaryContainer = MicescapeOnPrimaryContainer,
    secondary = MicescapeSecondary,
    onSecondary = MicescapeOnSecondary,
    secondaryContainer = MicescapeSecondaryContainer,
    onSecondaryContainer = MicescapeOnSecondaryContainer,
    tertiary = MicescapeTertiary,
    tertiaryContainer = MicescapeTertiaryContainer,
    background = MicescapeBackground,
    onBackground = MicescapeOnBackground,
    surface = MicescapeSurface,
    onSurface = MicescapeOnSurface,
    onSurfaceVariant = MicescapeOnSurfaceVariant,
    surfaceContainerLow = MicescapeSurfaceContainerLow,
    surfaceContainer = MicescapeSurfaceContainer,
    surfaceContainerHigh = MicescapeSurfaceContainerHigh,
    surfaceContainerHighest = MicescapeSurfaceContainerHighest,
    surfaceContainerLowest = MicescapeSurfaceContainerLowest,
    outline = MicescapeOutline,
    outlineVariant = MicescapeOutlineVariant,
    error = MicescapeError,
    errorContainer = MicescapeErrorContainer,
    onErrorContainer = MicescapeOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFADC8F5),
    onPrimary = Color(0xFF001C3B),
    primaryContainer = MicescapePrimaryContainer,
    onPrimaryContainer = MicescapeOnPrimaryContainer,
    secondary = Color(0xFF80D5CB),
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF00504A),
    onSecondaryContainer = Color(0xFF9CF2E8),
    background = Color(0xFF121C2A),
    onBackground = Color(0xFFEAF1FF),
    surface = Color(0xFF121C2A),
    onSurface = Color(0xFFEAF1FF),
    onSurfaceVariant = Color(0xFFC4C6CF),
    outline = Color(0xFF8E9099)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep Micescape signature brand colors
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
