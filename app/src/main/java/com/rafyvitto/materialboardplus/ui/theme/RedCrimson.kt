package com.rafyvitto.materialboardplus.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Curated electric accent presets for the **Red Crimson** design system. */
enum class RedCrimsonAccent(
    val key: String,
    val label: String,
    val primaryArgb: Long,
    val highlightArgb: Long,
) {
    CRIMSON("crimson", "Crimson", 0xFFFF003FL, 0xFFFF3B6BL),
    VIOLET("violet", "Electric Violet", 0xFF8B5CF6L, 0xFFA78BFAL),
    COBALT("cobalt", "Cobalt Neon", 0xFF3B82F6L, 0xFF60A5FAL),
    EMERALD("emerald", "Emerald", 0xFF22C55EL, 0xFF4ADE80L),
    AMBER("amber", "Amber", 0xFFF59E0BL, 0xFFFBBF24L),
    ;

    val primaryColor: Color get() = Color(primaryArgb)
    val highlightColor: Color get() = Color(highlightArgb)

    companion object {
        fun fromKey(key: String?): RedCrimsonAccent = entries.find { it.key == key } ?: CRIMSON
    }
}

/** Surface contrast mode for the **Red Crimson** design system. */
enum class RedCrimsonSurfaceMode(
    val key: String,
    val label: String,
) {
    OLED_BLACK("oled_black", "OLED Black"),
    OBSIDIAN("obsidian", "Obsidian"),
    SYSTEM("system", "System"),
    ;

    companion object {
        fun fromKey(key: String?): RedCrimsonSurfaceMode = entries.find { it.key == key } ?: OBSIDIAN
    }
}

/**
 * Signature palette tokens for the **Red Crimson** design system: pitch Obsidian OLED (`#0C0809`)
 * surfaces, elevated dark cards (`#140F12` / `#161114`), crisp 1dp translucent white/crimson rims,
 * `#FFFFFF` primary text, `#9E969B` muted slate, and electric crimson (`#FF003F`) accents.
 */
object RedCrimsonColors {
    val ObsidianBg = Color(0xFF0C0809)
    val CardDark = Color(0xFF140F12)
    val CardElevated = Color(0xFF161114)
    val CardHigh = Color(0xFF1F181C)
    val CardHighest = Color(0xFF282024)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextMuted = Color(0xFF9E969B)
    val Crimson = Color(0xFFFF003F)
    val HotRose = Color(0xFFFF3B6B)
    val LightSurface = Color(0xFFF7F4F6)
}

/** Pure math helpers for Red Crimson, JVM unit-testable. */
object RedCrimsonMath {
    const val DEFAULT_RIM_GLOW = 0.85f

    fun clampRimGlow(value: Float): Float = value.coerceIn(0f, 1.2f)

    /** Resolves dark mode from [surfaceMode] and [darkTheme] / [systemDark]. */
    fun resolveDark(
        surfaceMode: RedCrimsonSurfaceMode,
        darkTheme: DarkThemeOption,
        systemDark: Boolean,
    ): Boolean = when (surfaceMode) {
        RedCrimsonSurfaceMode.OLED_BLACK, RedCrimsonSurfaceMode.OBSIDIAN -> true
        RedCrimsonSurfaceMode.SYSTEM -> when (darkTheme) {
            DarkThemeOption.SYSTEM -> systemDark
            DarkThemeOption.DARK -> true
            DarkThemeOption.LIGHT -> false
        }
    }

    /** Peak alpha of the crimson accent segment in a white-crimson rim border. */
    fun accentRimAlpha(glow: Float, emphasized: Boolean = false): Float {
        val g = clampRimGlow(glow)
        if (g <= 0.005f) return 0f
        val mult = if (emphasized) 0.56f else 0.36f
        return (mult * g).coerceIn(0.08f, if (emphasized) 0.90f else 0.72f)
    }

    /** Ambient crimson glow intensity over the Obsidian canvas (0 on pitch OLED Black). */
    fun backdropGlowAlpha(glow: Float, dark: Boolean, oledBlack: Boolean): Float {
        if (oledBlack) return 0f
        val g = clampRimGlow(glow)
        val base = if (dark) 0.20f else 0.12f
        return base * (0.40f + 0.60f * (g / 1.2f))
    }
}

/** Material 3 [ColorScheme] for **Red Crimson** in Obsidian, OLED Black, or Light mode. */
fun buildRedCrimsonColorScheme(
    accent: RedCrimsonAccent = RedCrimsonAccent.CRIMSON,
    surfaceMode: RedCrimsonSurfaceMode = RedCrimsonSurfaceMode.OBSIDIAN,
    useDark: Boolean = true,
): ColorScheme {
    val primary = accent.primaryColor
    val highlight = accent.highlightColor
    val oledBlack = surfaceMode == RedCrimsonSurfaceMode.OLED_BLACK

    return if (useDark) {
        val bg = if (oledBlack) Color.Black else RedCrimsonColors.ObsidianBg
        val lowest = if (oledBlack) Color.Black else Color(0xFF0A0607)
        val low = if (oledBlack) Color(0xFF0A0809) else RedCrimsonColors.CardDark
        val container = if (oledBlack) Color(0xFF100C0E) else RedCrimsonColors.CardElevated
        val high = if (oledBlack) Color(0xFF171215) else RedCrimsonColors.CardHigh
        val highest = if (oledBlack) Color(0xFF211A1E) else RedCrimsonColors.CardHighest
        val onAccent = if (primary.luminance() > 0.55f) Color(0xFF140C0E) else Color.White

        darkColorScheme(
            primary = primary,
            onPrimary = onAccent,
            primaryContainer = lerp(container, primary, 0.28f),
            onPrimaryContainer = RedCrimsonColors.TextPrimary,
            secondary = highlight,
            onSecondary = onAccent,
            secondaryContainer = lerp(container, highlight, 0.22f),
            onSecondaryContainer = RedCrimsonColors.TextPrimary,
            tertiary = highlight,
            onTertiary = onAccent,
            tertiaryContainer = lerp(high, primary, 0.18f),
            onTertiaryContainer = RedCrimsonColors.TextPrimary,
            background = bg,
            onBackground = RedCrimsonColors.TextPrimary,
            surface = bg,
            onSurface = RedCrimsonColors.TextPrimary,
            surfaceVariant = high,
            onSurfaceVariant = RedCrimsonColors.TextMuted,
            surfaceContainerLowest = lowest,
            surfaceContainerLow = low,
            surfaceContainer = container,
            surfaceContainerHigh = high,
            surfaceContainerHighest = highest,
            outline = Color(0xFF3E353A),
            outlineVariant = Color(0xFF292125),
            error = Color(0xFFFF4D6D),
            onError = Color.White,
            errorContainer = Color(0xFF4A101E),
            onErrorContainer = Color(0xFFFFD9E0),
        )
    } else {
        val onAccent = if (primary.luminance() > 0.55f) Color(0xFF1A0F12) else Color.White
        lightColorScheme(
            primary = primary,
            onPrimary = onAccent,
            primaryContainer = lerp(Color.White, primary, 0.16f),
            onPrimaryContainer = Color(0xFF210710),
            secondary = highlight,
            onSecondary = onAccent,
            secondaryContainer = lerp(Color.White, highlight, 0.14f),
            onSecondaryContainer = Color(0xFF240914),
            tertiary = primary,
            onTertiary = onAccent,
            tertiaryContainer = lerp(Color(0xFFF6F2F4), primary, 0.12f),
            onTertiaryContainer = Color(0xFF1A1014),
            background = RedCrimsonColors.LightSurface,
            onBackground = Color(0xFF151013),
            surface = RedCrimsonColors.LightSurface,
            onSurface = Color(0xFF151013),
            surfaceVariant = Color(0xFFEDE6EA),
            onSurfaceVariant = Color(0xFF5C5258),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF3EEF1),
            surfaceContainer = Color(0xFFEDE6EA),
            surfaceContainerHigh = Color(0xFFE6DDE2),
            surfaceContainerHighest = Color(0xFFDDD2D8),
            outline = Color(0xFF8A7F85),
            outlineVariant = Color(0xFFD5CBD1),
        )
    }
}

/** Electric Crimson → Hot Rose gradient brush for active switches, sliders, and accents. */
fun redCrimsonAccentBrush(
    accent: RedCrimsonAccent = RedCrimsonAccent.CRIMSON,
    alpha: Float = 1f,
): Brush = Brush.linearGradient(
    colors = listOf(
        accent.primaryColor.copy(alpha = alpha),
        accent.highlightColor.copy(alpha = alpha),
    ),
)

/** Crisp 1dp translucent white/crimson rim brush for Red Crimson cards and keys. */
fun redCrimsonRimBrush(
    accent: RedCrimsonAccent = RedCrimsonAccent.CRIMSON,
    glow: Float = RedCrimsonMath.DEFAULT_RIM_GLOW,
    dark: Boolean = true,
    emphasized: Boolean = false,
): Brush {
    val g = RedCrimsonMath.clampRimGlow(glow)
    val whiteRim = if (dark) {
        Color.White.copy(alpha = (0.14f + 0.08f * g).coerceAtMost(0.30f))
    } else {
        Color.Black.copy(alpha = 0.12f)
    }
    val accentRim = accent.primaryColor.copy(alpha = RedCrimsonMath.accentRimAlpha(g, emphasized))
    return Brush.linearGradient(colors = listOf(whiteRim, accentRim, whiteRim))
}

/** Crisp white-crimson gradient [BorderStroke] scaled by [glow]. Returns null when glow is 0. */
fun redCrimsonRimBorder(
    accent: RedCrimsonAccent = RedCrimsonAccent.CRIMSON,
    glow: Float = RedCrimsonMath.DEFAULT_RIM_GLOW,
    dark: Boolean = true,
    emphasized: Boolean = false,
    width: Dp = if (emphasized) 1.4.dp else 1.dp,
): BorderStroke? {
    if (RedCrimsonMath.clampRimGlow(glow) <= 0.005f) return null
    return BorderStroke(
        width = width,
        brush = redCrimsonRimBrush(accent = accent, glow = glow, dark = dark, emphasized = emphasized),
    )
}
