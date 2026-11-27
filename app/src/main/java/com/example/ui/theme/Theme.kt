package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4CD687),
    onPrimary = Color(0xFF003919),
    primaryContainer = Color(0xFF005227),
    onPrimaryContainer = Color(0xFFE6F4EC),
    secondary = GgpYellowAccent,
    onSecondary = Color(0xFF3A3000),
    secondaryContainer = Color(0xFF534600),
    onSecondaryContainer = GgpYellowContainer,
    background = Color(0xFF0E1511),
    onBackground = Color(0xFFE2ECE6),
    surface = Color(0xFF151E19),
    onSurface = Color(0xFFE2ECE6),
    surfaceVariant = Color(0xFF212E27),
    onSurfaceVariant = Color(0xFFB7C7BE),
    outline = Color(0xFF3F5047),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = GgpGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = GgpGreenContainer,
    onPrimaryContainer = GgpGreenDark,
    secondary = GgpYellowAccent,
    onSecondary = Color(0xFF2B2300),
    secondaryContainer = GgpYellowContainer,
    onSecondaryContainer = Color(0xFF5C4B00),
    background = GgpBackground,
    onBackground = GgpOnSurface,
    surface = GgpSurface,
    onSurface = GgpOnSurface,
    surfaceVariant = GgpSurfaceVariant,
    onSurfaceVariant = GgpOnSurfaceVariant,
    outline = GgpOutline,
    error = FailRed,
    onError = Color.White,
    errorContainer = FailRedBg,
    onErrorContainer = FailRed
)

@Composable
fun GgpTimbanganTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
