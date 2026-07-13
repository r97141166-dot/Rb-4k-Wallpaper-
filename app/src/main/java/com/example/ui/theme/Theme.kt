package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = RichBlack,
    secondary = GoldAccent,
    onSecondary = RichBlack,
    tertiary = GoldDark,
    background = RichBlack,
    onBackground = WhitePrimary,
    surface = CardBackground,
    onSurface = WhitePrimary,
    surfaceVariant = SoftGrey,
    onSurfaceVariant = WhiteSecondary,
    outline = BorderGrey
)

// Fallback light theme with warm golden sands and charcoal tones
private val LightColorScheme = lightColorScheme(
    primary = GoldDark,
    onPrimary = WhitePrimary,
    secondary = GoldPrimary,
    onSecondary = RichBlack,
    tertiary = GoldAccent,
    background = WhitePrimary,
    onBackground = RichBlack,
    surface = WhitePrimary,
    onSurface = RichBlack,
    surfaceVariant = Color(0xFFEFEFEF),
    onSurfaceVariant = Color(0xFF666666),
    outline = Color(0xFFCCCCCC)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme() || true, // Defaulting to true for premium dark experience
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
