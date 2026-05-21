package com.snapwork.weatherapp.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Premium HSL-aligned color palette for Weather
val DeepNavy = Color(0xFF0A0F1D)
val SpaceIndigo = Color(0xFF1A1F38)
val ElectricCyan = Color(0xFF00E5FF)
val GlowingBlue = Color(0xFF2979FF)
val CardGlassDark = Color(0x221E294B)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val SunAmber = Color(0xFFFFB300)
val RainBlue = Color(0xFF38BDF8)
val SnowWhite = Color(0xFFE2E8F0)

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    secondary = GlowingBlue,
    tertiary = SunAmber,
    background = DeepNavy,
    surface = CardGlassDark,
    onPrimary = Color(0xFF020617),
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = GlowingBlue,
    secondary = ElectricCyan,
    tertiary = SunAmber,
    background = Color(0xFFF8FAFC),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color(0xFF0F172A),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A)
)

/**
 * Custom Material Theme for Weather, offering a stunning dark mode environment by default.
 */
@Composable
fun SkyCastTheme(
    darkTheme: Boolean = true, // Beautiful dark gradient mode is standard
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
