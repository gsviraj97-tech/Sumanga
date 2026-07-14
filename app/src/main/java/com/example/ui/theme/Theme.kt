package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RadarColorScheme = lightColorScheme(
    primary = RadarGlowGreen,          // Professional Steel Blue
    secondary = RadarElectricBlue,      // Deep Navy
    tertiary = RadarAccentOrange,       // Neutral Medium-Dark Grey
    background = RadarDarkBackground,   // Light off-white / warm grey background
    surface = RadarDarkSurface,         // White surface
    onPrimary = Color.White,            // Text on primary button is white
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimaryGlow,     // Deep Slate Black
    onSurface = TextPrimaryGlow,        // Deep Slate Black
    surfaceVariant = RadarDarkCard,     // Soft grey-beige
    onSurfaceVariant = TextSecondaryMuted, // Medium grey secondary text
    outline = BorderMuted               // Elegant grey borders
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RadarColorScheme,
        typography = Typography,
        content = content
    )
}
