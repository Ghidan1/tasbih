package com.ahmed.tasbih.ui

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Tasbih themes — three sunset moods, all offline and persisted on-device.
 * The palette drives the background gradient, accents, and the sky scene
 * (sun / moon / stars) on the counter screen.
 */
enum class SunsetTheme { ORANGE, VIOLET, NIGHT }

data class ThemePalette(
    val gradient: List<Color>,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val border: Color,
    val muted: Color,
    val gold: Color,
    val goldLight: Color,
    val accent: Color,
    val accent2: Color,
    val orb: Color,      // sun disc (or moon in the night theme)
    val orbGlow: Color,
    val isNight: Boolean,
)

/** غروب برتقالي — the original v1.0.0 look (default). */
val OrangePalette = ThemePalette(
    gradient = listOf(
        Color(0xFF1E1836), // deep dusky indigo
        Color(0xFF33224F), // soft violet dusk
        Color(0xFF57284A), // dusty rose dusk
    ),
    background = Color(0xFF1E1836),
    surface = Color(0xFF2B2350),
    surfaceAlt = Color(0xFF3A2E63),
    border = Color(0xFF4C3F78),
    muted = Color(0xFFC9BFD9),
    gold = Color(0xFFFBBF24),
    goldLight = Color(0xFFFCD34D),
    accent = Color(0xFFF97316),
    accent2 = Color(0xFFEC4899),
    orb = Color(0xFFFDBA45),
    orbGlow = Color(0xFFF97316),
    isNight = false,
)

/** شفق بنفسجي — deep purple / pink dusk. */
val VioletPalette = ThemePalette(
    gradient = listOf(
        Color(0xFF160F2B),
        Color(0xFF2B1847),
        Color(0xFF4A2158),
    ),
    background = Color(0xFF160F2B),
    surface = Color(0xFF2A1E4E),
    surfaceAlt = Color(0xFF3B2A66),
    border = Color(0xFF4E3D80),
    muted = Color(0xFFC9B8E0),
    gold = Color(0xFFFFC94D),
    goldLight = Color(0xFFFFE08A),
    accent = Color(0xFFC084FC),
    accent2 = Color(0xFFF472B6),
    orb = Color(0xFFF472B6),
    orbGlow = Color(0xFFEC4899),
    isNight = false,
)

/** ليل بنجوم — deep indigo starry night, moon instead of sun. */
val NightPalette = ThemePalette(
    gradient = listOf(
        Color(0xFF0A0F24),
        Color(0xFF101736),
        Color(0xFF1A2547),
    ),
    background = Color(0xFF0A0F24),
    surface = Color(0xFF1B2342),
    surfaceAlt = Color(0xFF26305A),
    border = Color(0xFF36457A),
    muted = Color(0xFFAAB4D6),
    gold = Color(0xFFFBBF24),
    goldLight = Color(0xFFFDE68A),
    accent = Color(0xFF818CF8),
    accent2 = Color(0xFFA78BFA),
    orb = Color(0xFFEDE9FE),
    orbGlow = Color(0xFFA5B4FC),
    isNight = true,
)

val Palettes: Map<SunsetTheme, ThemePalette> = mapOf(
    SunsetTheme.ORANGE to OrangePalette,
    SunsetTheme.VIOLET to VioletPalette,
    SunsetTheme.NIGHT to NightPalette,
)

/** Current palette, provided by [TasbihTheme] — read anywhere below it. */
val LocalPalette = staticCompositionLocalOf { OrangePalette }

// Shared neutrals (same across themes).
val WarmWhite = Color(0xFFF5EFE6)

// Legacy aliases kept for the v1.0.0 look (orange theme).
val GoldAccent get() = OrangePalette.gold
val GoldLight get() = OrangePalette.goldLight
val GoldDeep = Color(0xFFD97706)
val SunsetOrange get() = OrangePalette.accent
val SunsetRose get() = OrangePalette.accent2
val DustyRose = Color(0xFFF472B6)
val SoftViolet = Color(0xFFA78BFA)
val DeepViolet = Color(0xFF8B5CF6)
val CardSurface get() = OrangePalette.surface
val CardSurfaceAlt get() = OrangePalette.surfaceAlt
val ButtonBorder get() = OrangePalette.border
val MutedText get() = OrangePalette.muted
val SunsetGradient get() = OrangePalette.gradient

private fun colorSchemeFor(p: ThemePalette) = darkColorScheme(
    primary = p.gold,
    onPrimary = Color(0xFF3A2503),
    primaryContainer = p.accent,
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = p.accent2,
    onSecondary = Color(0xFF3B0A24),
    tertiary = p.accent2,
    onTertiary = Color(0xFF1E1033),
    background = p.background,
    onBackground = WarmWhite,
    surface = p.surface,
    onSurface = WarmWhite,
    surfaceVariant = p.surfaceAlt,
    onSurfaceVariant = p.muted,
    outline = p.border,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

@Composable
fun TasbihTheme(theme: SunsetTheme = SunsetTheme.ORANGE, content: @Composable () -> Unit) {
    val palette = Palettes[theme] ?: OrangePalette
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = colorSchemeFor(palette), content = content)
    }
}
