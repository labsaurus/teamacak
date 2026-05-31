package com.zawasport.teamshuffle.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SportGreen,
    onPrimary = DarkBackground,
    primaryContainer = SportGreenDeep,
    onPrimaryContainer = SportGreen,
    secondary = SportOrange,
    onSecondary = DarkBackground,
    secondaryContainer = SportOrangeDeep,
    tertiary = SportBlueLight,
    background = DarkBackground,
    onBackground = LightSurface,
    surface = DarkSurface,
    onSurface = LightSurface,
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFB0BEC5),
    error = SportRed,
)

private val LightColorScheme = lightColorScheme(
    primary = SportGreenDark,
    onPrimary = LightSurface,
    primaryContainer = Color(0xFFE8F5E9),
    onPrimaryContainer = SportGreenDeep,
    secondary = SportOrange,
    onSecondary = LightSurface,
    secondaryContainer = Color(0xFFFFF3E0),
    onSecondaryContainer = SportOrangeDeep,
    tertiary = SportBlue,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = SportRed,
)

@Composable
fun TeamShuffleTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
