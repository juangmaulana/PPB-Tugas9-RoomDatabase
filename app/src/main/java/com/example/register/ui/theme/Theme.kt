package com.example.register.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = Color.White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueDark,
    secondary = BlueSecondary40,
    onSecondary = Color.White,
    secondaryContainer = BlueSecondaryContainer,
    onSecondaryContainer = BlueDark,
    tertiary = BlueTertiary40,
    onTertiary = Color.White,
    tertiaryContainer = BlueTertiaryContainer,
    onTertiaryContainer = BlueTertiaryDark,
    inversePrimary = Blue80,
    background = Color.White,
    onBackground = Color(0xFF1A1C1E),
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFE3F2FD),
    onSurfaceVariant = Color(0xFF44474F),
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = BlueDark,
    primaryContainer = BlueDarkContainer,
    onPrimaryContainer = BlueContainer,
    secondary = BlueSecondary80,
    onSecondary = Color(0xFF003060),
    secondaryContainer = BlueSecondaryDarkContainer,
    onSecondaryContainer = Color(0xFFD5E3FF),
    tertiary = BlueTertiary80,
    onTertiary = Color(0xFF003548),
    tertiaryContainer = BlueTertiaryDarkContainer,
    onTertiaryContainer = Color(0xFFB3E5FC),
    inversePrimary = Blue40,
)

@Composable
fun RegisterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
