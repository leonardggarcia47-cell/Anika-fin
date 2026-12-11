package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FinOsDarkColorScheme = darkColorScheme(
    primary = FinOsGold,
    onPrimary = Color(0xFF1E1700),
    primaryContainer = FinOsGoldDark,
    onPrimaryContainer = FinOsGoldLight,
    secondary = BaseBlueLight,
    onSecondary = Color.White,
    secondaryContainer = BaseBlue,
    onSecondaryContainer = Color.White,
    tertiary = EmeraldSuccess,
    onTertiary = Color.White,
    background = FinOsBackground,
    onBackground = TextPrimary,
    surface = FinOsSurface,
    onSurface = TextPrimary,
    surfaceVariant = FinOsSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FinOsDarkColorScheme,
        typography = Typography,
        content = content
    )
}
