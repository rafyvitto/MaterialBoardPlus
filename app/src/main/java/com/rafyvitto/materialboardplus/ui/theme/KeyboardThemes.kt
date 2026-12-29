package com.rafyvitto.materialboardplus.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

/**
 * Keyboard theme presets ported from kotlalipopus/Expressive-Keyboard.
 *
 * Liquid Glass is already provided by [DesignSystem.LIQUID], so only the distinct visual presets
 * are included here with zero extra plugin/runtime overhead.
 */
enum class KeyboardThemePreset(
    val key: String,
    val label: String,
    val description: String,
) {
    DEFAULT("default", "Material You", "Follows your design system, wallpaper & accent color"),
    MATERIAL("material", "Material 3", "Google-style rounded tonal keys with pill Enter"),
    CLASSIC("classic", "Classic", "Neutral white or slate keys, blue Enter & crisp shadow"),
    SAMSUNG("samsung", "One UI", "Clean Samsung-inspired keys, soft shadow & blue Enter"),
    NOTHING("nothing", "Nothing", "Minimal monochrome keys with iconic red accents"),
    NEUMORPH("neumorph", "Neumorphism", "Soft sculpted surface keys with indigo Enter"),
    NEON("neon", "Neon", "Glowing magenta-purple keys with neon outlines"),
    MINECRAFT("minecraft", "Minecraft", "Blocky stone keys, wood backdrop & grass-green Enter"),
    ;

    val overridesColors: Boolean get() = this != DEFAULT && this != MATERIAL

    companion object {
        fun fromKey(key: String?): KeyboardThemePreset = entries.firstOrNull { it.key == key } ?: DEFAULT
    }
}

/** Concrete colors & geometry applied to the keyboard when a non-default preset is active. */
data class KeyboardThemeSpec(
    val background: Color,
    val key: Color,
    val onKey: Color,
    val pressedKey: Color,
    val function: Color,
    val onFunction: Color,
    val action: Color,
    val onAction: Color,
    val pressedAction: Color,
    val hint: Color,
    val cornerDp: Float,
    val pillEnter: Boolean = false,
    val pillModeKey: Boolean = false,
    val borderColor: Color? = null,
    val borderWidthDp: Float = 0f,
    val shadowDp: Float = 0f,
    val shiftActiveTint: Color? = null,
    val keyGradient: List<Color>? = null,
    val actionGradient: List<Color>? = null,
    val backdropOrbs: List<Color>? = null,
    val fontFamily: FontFamily? = null,
    val hideHints: Boolean = false,
)

/** Preview swatch colors shown in Settings -> Appearance -> Themes. */
data class ThemePreviewColors(
    val background: Color,
    val key: Color,
    val function: Color,
    val action: Color,
    val border: Color? = null,
    val cornerDp: Float = 6f,
)

/** Resolves the visual spec for this preset, or `null` for [KeyboardThemePreset.DEFAULT]. */
fun KeyboardThemePreset.resolveSpec(dark: Boolean): KeyboardThemeSpec? = when (this) {
    KeyboardThemePreset.DEFAULT -> null
    KeyboardThemePreset.MATERIAL -> null
    KeyboardThemePreset.CLASSIC -> if (dark) {
        KeyboardThemeSpec(
            background = Color(0xFF1C1C1E),
            key = Color(0xFF4A4A4E),
            onKey = Color(0xFFF2F2F7),
            pressedKey = Color(0xFF636366),
            function = Color(0xFF3A3A3D),
            onFunction = Color(0xFFF2F2F7),
            action = Color(0xFF0A84FF),
            onAction = Color.White,
            pressedAction = Color(0xFF3B95FF),
            hint = Color(0xFFAEAEB2),
            cornerDp = 6f,
            shadowDp = 0.6f,
            hideHints = true,
        )
    } else {
        KeyboardThemeSpec(
            background = Color(0xFFD1D4DA),
            key = Color.White,
            onKey = Color(0xFF1C1C1E),
            pressedKey = Color(0xFFE6E8EC),
            function = Color(0xFFBDC1C9),
            onFunction = Color(0xFF1C1C1E),
            action = Color(0xFF0A7AFF),
            onAction = Color.White,
            pressedAction = Color(0xFF3B95FF),
            hint = Color(0xFF4A4C52),
            cornerDp = 6f,
            shadowDp = 0.6f,
            hideHints = true,
        )
    }
    KeyboardThemePreset.SAMSUNG -> if (dark) {
        KeyboardThemeSpec(
            background = Color(0xFF101012),
            key = Color(0xFF2B2B2E),
            onKey = Color(0xFFF2F2F2),
            pressedKey = Color(0xFF46464B),
            function = Color(0xFF222225),
            onFunction = Color(0xFFF2F2F2),
            action = Color(0xFF3E91FF),
            onAction = Color.White,
            pressedAction = Color(0xFF2F7BE6),
            hint = Color(0xFFC2C3C8),
            cornerDp = 9f,
            shadowDp = 1.5f,
        )
    } else {
        KeyboardThemeSpec(
            background = Color(0xFFECECEF),
            key = Color.White,
            onKey = Color(0xFF111111),
            pressedKey = Color(0xFFD5D6DB),
            function = Color(0xFFDDE0E5),
            onFunction = Color(0xFF111111),
            action = Color(0xFF3E91FF),
            onAction = Color.White,
            pressedAction = Color(0xFF2F7BE6),
            hint = Color(0xFF55565C),
            cornerDp = 9f,
            shadowDp = 1.5f,
        )
    }
    KeyboardThemePreset.NOTHING -> if (dark) {
        KeyboardThemeSpec(
            background = Color(0xFF000000),
            key = Color(0xFF1B1B1D),
            onKey = Color.White,
            pressedKey = Color(0xFFD71921),
            function = Color(0xFF1B1B1D),
            onFunction = Color.White,
            action = Color(0xFFD71921),
            onAction = Color.White,
            pressedAction = Color(0xFFB8141B),
            hint = Color(0xFFA0A0A5),
            cornerDp = 10f,
            borderColor = Color(0xFF2F2F33),
            borderWidthDp = 0.75f,
            fontFamily = FontFamily.Monospace,
        )
    } else {
        KeyboardThemeSpec(
            background = Color(0xFFC9C9C9),
            key = Color(0xFFF2F2F2),
            onKey = Color(0xFF111111),
            pressedKey = Color(0xFFD71921),
            function = Color(0xFFE4E4E4),
            onFunction = Color(0xFF111111),
            action = Color(0xFFD71921),
            onAction = Color.White,
            pressedAction = Color(0xFFB8141B),
            hint = Color(0xFF555555),
            cornerDp = 10f,
            fontFamily = FontFamily.Monospace,
        )
    }
    KeyboardThemePreset.NEUMORPH -> if (dark) {
        KeyboardThemeSpec(
            background = Color(0xFF2B303A),
            key = Color(0xFF2B303A),
            onKey = Color(0xFFEEF2F8),
            pressedKey = Color(0xFF242932),
            function = Color(0xFF252A33),
            onFunction = Color(0xFFB8C2D4),
            action = Color(0xFF5264E4),
            onAction = Color.White,
            pressedAction = Color(0xFF3F50C8),
            hint = Color(0xFF98A3B8),
            cornerDp = 13f,
            borderColor = Color.White.copy(alpha = 0.08f),
            borderWidthDp = 1f,
            shadowDp = 4f,
            keyGradient = listOf(Color(0xFF2E333E), Color(0xFF282D37)),
            actionGradient = listOf(Color(0xFF5E71EF), Color(0xFF495BD6)),
        )
    } else {
        KeyboardThemeSpec(
            background = Color(0xFFE4E7EC),
            key = Color(0xFFE4E7EC),
            onKey = Color(0xFF1F2636),
            pressedKey = Color(0xFFDCE0E6),
            function = Color(0xFFDCE0E6),
            onFunction = Color(0xFF3A4458),
            action = Color(0xFF4A5CE0),
            onAction = Color.White,
            pressedAction = Color(0xFF3B4DC8),
            hint = Color(0xFF5C667A),
            cornerDp = 13f,
            borderColor = Color.White.copy(alpha = 0.65f),
            borderWidthDp = 1f,
            shadowDp = 4f,
            keyGradient = listOf(Color(0xFFE7E9EE), Color(0xFFE0E3E9)),
            actionGradient = listOf(Color(0xFF5668EC), Color(0xFF4456D8)),
        )
    }
    KeyboardThemePreset.NEON -> KeyboardThemeSpec(
        background = Color(0xFF231D27),
        key = Color(0xFF8F5A90),
        onKey = Color(0xFFFFCCFB),
        pressedKey = Color(0xFF9B5CB4),
        function = Color(0xFF8B588D),
        onFunction = Color(0xFFFFCCFB),
        action = Color(0xFF8D52A8),
        onAction = Color(0xFF2E0D54),
        pressedAction = Color(0xFFB06ED4),
        hint = Color(0xFFF0B4EB),
        cornerDp = 7f,
        borderColor = Color(0xFFD6A0DA),
        borderWidthDp = 1.15f,
        keyGradient = listOf(Color(0xFF845484), Color(0xFF9A639D)),
        actionGradient = listOf(Color(0xFF834BA0), Color(0xFF9859B0)),
        backdropOrbs = listOf(Color(0xFFA654B8), Color(0xFFC86ED8), Color(0xFFE08CF5)),
    )
    KeyboardThemePreset.MINECRAFT -> KeyboardThemeSpec(
        background = Color(0xFF3B2819),
        key = Color(0xFF6F6F6F),
        onKey = Color.White,
        pressedKey = Color(0xFF7C86C2),
        function = Color(0xFF555555),
        onFunction = Color.White,
        action = Color(0xFF5B8C32),
        onAction = Color.White,
        pressedAction = Color(0xFF7DBA44),
        hint = Color(0xFFD6D6D6),
        cornerDp = 0f,
        borderColor = Color(0xFF2B2B2B),
        borderWidthDp = 1.5f,
        shiftActiveTint = Color(0xFFFFFF55),
        fontFamily = FontFamily.Monospace,
    )
}

/** Colors for the mini keyboard swatch in Settings -> Appearance -> Themes. */
fun KeyboardThemePreset.previewColors(
    dark: Boolean,
    fallbackBg: Color,
    fallbackKey: Color,
    fallbackFunc: Color,
    fallbackAction: Color,
): ThemePreviewColors {
    val spec = resolveSpec(dark) ?: return ThemePreviewColors(
        background = fallbackBg,
        key = fallbackKey,
        function = fallbackFunc,
        action = fallbackAction,
        cornerDp = if (this == KeyboardThemePreset.MATERIAL) 6f else 8f,
    )
    return ThemePreviewColors(
        background = spec.background,
        key = spec.key,
        function = spec.function,
        action = spec.action,
        border = spec.borderColor,
        cornerDp = spec.cornerDp.coerceAtMost(8f),
    )
}
