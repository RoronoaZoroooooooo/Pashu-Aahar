package com.pashuaahar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF0F6B3A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7F2D0),
    onPrimaryContainer = Color(0xFF042111),
    secondary = Color(0xFF6A5F00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE36E),
    tertiary = Color(0xFF38656A),
    background = Color(0xFFFAFCF6),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE0E7D8)
)

private val DarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFF8DD99E),
    onPrimary = Color(0xFF00391A),
    primaryContainer = Color(0xFF09522C),
    onPrimaryContainer = Color(0xFFC7F0CC),
    secondary = Color(0xFFE7CF53),
    onSecondary = Color(0xFF373100),
    tertiary = Color(0xFF9ECFD4),
    background = Color(0xFF101510),
    surface = Color(0xFF171D16),
    surfaceVariant = Color(0xFF3F473D)
)

@Composable
fun PashuAaharTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
