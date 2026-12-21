package com.cassettedeck.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Warm analog-inspired tonal palette for devices without Dynamic Color
val TerracottaPrimary = Color(0xFFA8421B)
val TerracottaOnPrimary = Color(0xFFFFFFFF)
val TerracottaPrimaryContainer = Color(0xFFFFDBD0)
val TerracottaOnPrimaryContainer = Color(0xFF390C00)

val BrassSecondary = Color(0xFF77574B)
val BrassOnSecondary = Color(0xFFFFFFFF)
val BrassSecondaryContainer = Color(0xFFFFDBD0)
val BrassOnSecondaryContainer = Color(0xFF2C150C)

val MossTertiary = Color(0xFF5D6234)
val MossOnTertiary = Color(0xFFFFFFFF)
val MossTertiaryContainer = Color(0xFFE2E7AD)
val MossOnTertiaryContainer = Color(0xFF1A1E00)

val WarmSurface = Color(0xFFFFF8F6)
val WarmSurfaceContainer = Color(0xFFFCEAE4)
val WarmSurfaceContainerHigh = Color(0xFFF6E4DE)
val WarmOnSurface = Color(0xFF231917)

val DarkPrimary = Color(0xFFFFB59D)
val DarkOnPrimary = Color(0xFF5C1900)
val DarkPrimaryContainer = Color(0xFF842D08)
val DarkOnPrimaryContainer = Color(0xFFFFDBD0)

val DarkSurface = Color(0xFF1A110F)
val DarkSurfaceContainer = Color(0xFF271D1B)
val DarkSurfaceContainerHigh = Color(0xFF322825)
val DarkOnSurface = Color(0xFFF1DFDA)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val CassetteLightColorScheme = expressiveLightColorScheme().copy(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaPrimaryContainer,
    onPrimaryContainer = TerracottaOnPrimaryContainer,
    secondary = BrassSecondary,
    onSecondary = BrassOnSecondary,
    secondaryContainer = BrassSecondaryContainer,
    onSecondaryContainer = BrassOnSecondaryContainer,
    tertiary = MossTertiary,
    onTertiary = MossOnTertiary,
    tertiaryContainer = MossTertiaryContainer,
    onTertiaryContainer = MossOnTertiaryContainer,
    background = WarmSurface,
    surface = WarmSurface,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceContainerHigh,
    onSurface = WarmOnSurface
)

val CassetteDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A21),
    secondaryContainer = Color(0xFF5D4036),
    onSecondaryContainer = Color(0xFFFFDBD0),
    tertiary = Color(0xFFC6CB93),
    onTertiary = Color(0xFF2F330A),
    tertiaryContainer = Color(0xFF454A1F),
    onTertiaryContainer = Color(0xFFE2E7AD),
    background = DarkSurface,
    surface = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    onSurface = DarkOnSurface
)

@Immutable
data class SpinePalette(
    val name: String,
    val shell: Color,
    val stripe: Color,
    val labelText: Color
)

/**
 * Curated retro-expressive cassette spine palettes so each tape pops on the shelf.
 */
val CassetteSpinePalettes: List<SpinePalette> = listOf(
    SpinePalette("Burnt Orange", Color(0xFFD95B26), Color(0xFFFFD6A5), Color(0xFFFFFBF7)),
    SpinePalette("Midnight Navy", Color(0xFF1F355E), Color(0xFF8AB4F8), Color(0xFFF4F7FF)),
    SpinePalette("Olive Tape", Color(0xFF4F5D2F), Color(0xFFDCE6A8), Color(0xFFFAFDF0)),
    SpinePalette("Crimson Vinyl", Color(0xFF9E2A3B), Color(0xFFFFB3C1), Color(0xFFFFF5F7)),
    SpinePalette("Mustard Gold", Color(0xFFD49A1A), Color(0xFF2B2118), Color(0xFF1F160E)),
    SpinePalette("Plum Chrome", Color(0xFF5E3A6B), Color(0xFFE6C6F5), Color(0xFFFCF6FF)),
    SpinePalette("Teal Studio", Color(0xFF1E6B6B), Color(0xFFA7ECEE), Color(0xFFF2FFFF)),
    SpinePalette("Cream Analog", Color(0xFFEAE0CE), Color(0xFFC85A32), Color(0xFF261D17)),
    SpinePalette("Charcoal Metal", Color(0xFF2C2C31), Color(0xFF1DB954), Color(0xFFF5F5F7))
)

val SpotifyGreen = Color(0xFF1DB954)
