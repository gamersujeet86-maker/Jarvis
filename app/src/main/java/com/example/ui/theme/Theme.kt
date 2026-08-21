package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JarvisColorScheme = darkColorScheme(
    primary = CyanNeon,
    onPrimary = JarvisBackground,
    primaryContainer = JarvisSurfaceVariant,
    onPrimaryContainer = CyanNeon,
    secondary = BlueElectric,
    onSecondary = Color.Black,
    secondaryContainer = JarvisCardBg,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldStark,
    onTertiary = Color.Black,
    tertiaryContainer = JarvisSurfaceVariant,
    onTertiaryContainer = GoldStark,
    background = JarvisBackground,
    onBackground = TextPrimary,
    surface = JarvisSurface,
    onSurface = TextPrimary,
    surfaceVariant = JarvisSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyanBorder,
    outlineVariant = Color(0x2200E5FF),
    error = AlertRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Jarvis is designed with a sleek dark sci-fi HUD
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisColorScheme,
        typography = Typography,
        content = content
    )
}
