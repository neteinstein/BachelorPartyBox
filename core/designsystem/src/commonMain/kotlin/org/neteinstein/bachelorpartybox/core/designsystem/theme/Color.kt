package org.neteinstein.bachelorpartybox.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** The two halves of the app, as in GameBox: the in-person games and the digital web helpers. Each has its own accent gradient on top of the shared scheme. */
enum class World { IN_PERSON, DIGITAL }

internal object Palette {
    val Coral = Color(0xFFFF6B5A)
    val Tangerine = Color(0xFFFFA43A)
    val Sunshine = Color(0xFFFFD166)
    val Indigo = Color(0xFF5B5BF7)
    val Violet = Color(0xFF8B5CF6)
    val Teal = Color(0xFF14C3B4)
    val Amber = Color(0xFFFFB36B)
    val Mint = Color(0xFF5EE3D4)

    val Ink = Color(0xFF1E1B2E)
    val InkSoft = Color(0xFF4A4560)
    val Paper = Color(0xFFFFF8F1)
    val PaperRaised = Color(0xFFFFFFFF)
    val PaperSunken = Color(0xFFF6ECE2)

    val Night = Color(0xFF14121C)
    val NightRaised = Color(0xFF1F1C2B)
    val NightSunken = Color(0xFF2A2639)
    val Moon = Color(0xFFF3EEFF)
    val MoonSoft = Color(0xFFC9C2DC)
}

internal val LightScheme: ColorScheme =
    lightColorScheme(
        primary = Color(0xFFD9432F),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFDAD3),
        onPrimaryContainer = Color(0xFF410001),
        secondary = Color(0xFF4F46E5),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE2DFFF),
        onSecondaryContainer = Color(0xFF14105C),
        tertiary = Color(0xFF0E8C82),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFB8F2EA),
        onTertiaryContainer = Color(0xFF00201D),
        background = Palette.Paper,
        onBackground = Palette.Ink,
        surface = Palette.Paper,
        onSurface = Palette.Ink,
        surfaceVariant = Palette.PaperSunken,
        onSurfaceVariant = Palette.InkSoft,
        surfaceContainerLowest = Palette.PaperRaised,
        surfaceContainerLow = Color(0xFFFFFBF7),
        surfaceContainer = Color(0xFFFBF1E8),
        surfaceContainerHigh = Palette.PaperSunken,
        surfaceContainerHighest = Color(0xFFEFE3D8),
        outline = Color(0xFF8C8398),
        outlineVariant = Color(0xFFE4D8CC),
    )

internal val DarkScheme: ColorScheme =
    darkColorScheme(
        primary = Color(0xFFFF8A78),
        onPrimary = Color(0xFF5F1409),
        primaryContainer = Color(0xFF7E2A1C),
        onPrimaryContainer = Color(0xFFFFDAD3),
        secondary = Color(0xFFA9A4FF),
        onSecondary = Color(0xFF221B8C),
        secondaryContainer = Color(0xFF3730A3),
        onSecondaryContainer = Color(0xFFE2DFFF),
        tertiary = Color(0xFF5EE3D4),
        onTertiary = Color(0xFF003732),
        tertiaryContainer = Color(0xFF005049),
        onTertiaryContainer = Color(0xFFB8F2EA),
        background = Palette.Night,
        onBackground = Palette.Moon,
        surface = Palette.Night,
        onSurface = Palette.Moon,
        surfaceVariant = Palette.NightSunken,
        onSurfaceVariant = Palette.MoonSoft,
        surfaceContainerLowest = Color(0xFF0F0D16),
        surfaceContainerLow = Color(0xFF1A1724),
        surfaceContainer = Palette.NightRaised,
        surfaceContainerHigh = Palette.NightSunken,
        surfaceContainerHighest = Color(0xFF353046),
        outline = Color(0xFF8F88A6),
        outlineVariant = Color(0xFF3C3750),
    )

/**
 * Colours of one [World], resolved for the current light/dark mode.
 *
 * [start]→[end] is the world's accent: buttons, step numbers and other small bright marks.
 * The big hero surfaces (the start screen's cards and the section headers they grow into) are
 * [night]: a dark backdrop in both themes, lit by the accent as a glow, with [highlight] for the
 * small text and line icons on it.
 */
data class WorldColors(
    val start: Color,
    val end: Color,
    val glow: Color,
    val onAccent: Color,
    val nightTop: Color,
    val nightBottom: Color,
    val highlight: Color,
) {
    val gradient: Brush get() = Brush.linearGradient(listOf(start, end))
    val night: Brush get() = Brush.linearGradient(listOf(nightTop, nightBottom))
}

// In dark mode the night surfaces sit a step above the background, so they still read as cards.
private val NightLight = Palette.NightSunken to Palette.Night
private val NightDark = Color(0xFF262236) to Color(0xFF17151F)

fun World.colors(dark: Boolean): WorldColors {
    val (top, bottom) = if (dark) NightDark else NightLight
    return when (this) {
        World.IN_PERSON -> {
            WorldColors(
                start = if (dark) Color(0xFFE8553F) else Palette.Coral,
                end = if (dark) Color(0xFFE8892A) else Palette.Tangerine,
                glow = Palette.Sunshine.copy(alpha = if (dark) 0.35f else 0.55f),
                onAccent = Color.White,
                nightTop = top,
                nightBottom = bottom,
                highlight = Palette.Amber,
            )
        }

        World.DIGITAL -> {
            WorldColors(
                start = if (dark) Color(0xFF4F46E5) else Palette.Indigo,
                end = if (dark) Color(0xFF0FA99C) else Palette.Teal,
                glow = Palette.Violet.copy(alpha = if (dark) 0.45f else 0.4f),
                onAccent = Color.White,
                nightTop = top,
                nightBottom = bottom,
                highlight = Palette.Mint,
            )
        }
    }
}
