package com.ahmed.tasbih.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Tasbih sunset theme — dusk / sunset palette.
 * Deep dusky indigo base, warm orange-to-rose gradient accents,
 * gold numbers that glow like the last light of the day.
 */
val GoldAccent = Color(0xFFFBBF24)
val GoldLight = Color(0xFFFCD34D)
val GoldDeep = Color(0xFFD97706)
val SunsetOrange = Color(0xFFF97316)
val SunsetRose = Color(0xFFEC4899)
val DustyRose = Color(0xFFF472B6)
val SoftViolet = Color(0xFFA78BFA)
val DeepViolet = Color(0xFF8B5CF6)
val CardSurface = Color(0xFF2B2350)
val CardSurfaceAlt = Color(0xFF3A2E63)
val ButtonBorder = Color(0xFF4C3F78)
val MutedText = Color(0xFFC9BFD9)
val WarmWhite = Color(0xFFF5EFE6)

/** Sunset gradient stops for backgrounds and glows. */
val SunsetGradient = listOf(
    Color(0xFF1E1836), // deep dusky indigo
    Color(0xFF33224F), // soft violet dusk
    Color(0xFF57284A), // dusty rose dusk
)

private val DarkColors = darkColorScheme(
    primary = GoldAccent,
    onPrimary = Color(0xFF3A2503),
    primaryContainer = Color(0xFF92400E),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = DustyRose,
    onSecondary = Color(0xFF3B0A24),
    tertiary = SoftViolet,
    onTertiary = Color(0xFF1E1033),
    background = Color(0xFF1E1836),
    onBackground = WarmWhite,
    surface = CardSurface,
    onSurface = WarmWhite,
    surfaceVariant = CardSurfaceAlt,
    onSurfaceVariant = MutedText,
    outline = ButtonBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

@Composable
fun TasbihTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
