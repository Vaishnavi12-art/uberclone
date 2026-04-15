package com.example.uber.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = UberWhite,
    onPrimary = UberBlack,
    primaryContainer = UberGray900,
    onPrimaryContainer = UberWhite,
    secondary = UberBlue,
    onSecondary = UberWhite,
    background = UberBlack,
    onBackground = UberWhite,
    surface = UberGray900,
    onSurface = UberWhite,
    error = UberError,
    onError = UberWhite,
    outline = UberGray700
)

private val LightColorScheme = lightColorScheme(
    primary = UberBlack,
    onPrimary = UberWhite,
    primaryContainer = UberGray100,
    onPrimaryContainer = UberBlack,
    secondary = UberBlue,
    onSecondary = UberWhite,
    background = UberWhite,
    onBackground = UberBlack,
    surface = UberWhite,
    onSurface = UberBlack,
    error = UberError,
    onError = UberWhite,
    outline = UberGray300
)

@Composable
fun UberTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
