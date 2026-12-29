package com.rafyvitto.materialboardplus

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.rafyvitto.materialboardplus.ui.keyboard.keyColors
import com.rafyvitto.materialboardplus.ui.theme.AuroraColors
import com.rafyvitto.materialboardplus.ui.theme.AuroraMath
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.FrostedGlassMath
import com.rafyvitto.materialboardplus.ui.theme.GlassMath
import com.rafyvitto.materialboardplus.ui.theme.GlassSpec
import com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.buildAuroraColorScheme
import com.rafyvitto.materialboardplus.ui.theme.resolveSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassKeyColorsTest {

    private val light = lightColorScheme()
    private val dark = darkColorScheme()

    @Test
    fun designSystemKeysRoundTripAndDefaultToExpressive() {
        DesignSystem.entries.forEach { assertEquals(it, DesignSystem.fromKey(it.key)) }
        assertEquals(DesignSystem.EXPRESSIVE, DesignSystem.fromKey(null))
        assertEquals(DesignSystem.EXPRESSIVE, DesignSystem.fromKey("bogus"))
    }

    @Test
    fun expressiveKeysAreSolid() {
        val c = keyColors(light, KeyStyleOption.TONAL, GlassSpec(DesignSystem.EXPRESSIVE, dark = false))
        assertEquals(1f, c.key.alpha)
        assertEquals(1f, c.function.alpha)
        assertEquals(1f, c.action.alpha)
        assertEquals(1f, c.background.alpha)
    }

    @Test
    fun auroraExpressiveHasSignaturePaletteAndSolidVelvetKeys() {
        assertTrue(DesignSystem.AURORA.isAurora)
        assertFalse(DesignSystem.AURORA.isGlass)
        assertTrue(DesignSystem.AURORA.usesFloatingChrome)
        for (isDark in listOf(true, false)) {
            GlassMath.surfaceAlphas(DesignSystem.AURORA, isDark).forEach { assertEquals(1f, it, 0f) }
        }
        val darkScheme = buildAuroraColorScheme(useDark = true)
        assertEquals(AuroraColors.Surface, darkScheme.surface)
        assertEquals(AuroraColors.Card, darkScheme.surfaceContainerLow)
        assertEquals(AuroraColors.Cookie, darkScheme.primaryContainer)
        assertEquals(AuroraColors.Orchid, darkScheme.primary)
        assertEquals(AuroraColors.Iris, darkScheme.secondary)
        assertEquals(AuroraColors.Cyan, darkScheme.tertiary)
        assertEquals(0f, AuroraMath.rimAlpha(0f, dark = true), 0f)
        assertTrue(
            AuroraMath.rimAlpha(AuroraMath.DEFAULT_RIM_GLOW, dark = true, emphasized = true) >
                AuroraMath.rimAlpha(AuroraMath.DEFAULT_RIM_GLOW, dark = true, emphasized = false),
        )
        val c = keyColors(darkScheme, KeyStyleOption.TONAL, GlassSpec(DesignSystem.AURORA, dark = true))
        assertEquals(1f, c.key.alpha)
        assertEquals(1f, c.function.alpha)
        assertEquals(1f, c.action.alpha)
        assertEquals(1f, c.background.alpha)
    }

    @Test
    fun glassKeysAreTranslucentOverTransparentBackground() {
        for (mode in listOf(DesignSystem.FROSTED, DesignSystem.LIQUID)) {
            for ((scheme, isDark) in listOf(light to false, dark to true)) {
                val c = keyColors(scheme, KeyStyleOption.TONAL, GlassSpec(mode, isDark))
                assertEquals("$mode background", 0f, c.background.alpha)
                assertTrue("$mode letter keys see-through", c.key.alpha in 0.1f..0.7f)
                assertTrue("$mode function keys tinted glass", c.function.alpha in 0.4f..0.7f)
                // Filled action key keeps enough opacity for its label.
                assertTrue("$mode action key readable", c.action.alpha >= 0.8f)
            }
        }
    }

    @Test
    fun liquidGlassIsClearerThanFrosted() {
        val frosted = keyColors(light, KeyStyleOption.TONAL, GlassSpec(DesignSystem.FROSTED, false))
        val liquid = keyColors(light, KeyStyleOption.TONAL, GlassSpec(DesignSystem.LIQUID, false))
        assertTrue(liquid.key.alpha < frosted.key.alpha)
        assertTrue(liquid.function.alpha < frosted.function.alpha)
    }

    @Test
    fun borderlessStaysBorderlessOnGlass() {
        val c = keyColors(dark, KeyStyleOption.BORDERLESS, GlassSpec(DesignSystem.LIQUID, true))
        assertEquals(Color.Transparent, c.key)
        assertEquals(Color.Transparent, c.function)
    }

    @Test
    fun blurRadiiStayInRange() {
        assertEquals(FrostedGlassMath.MIN_HAZE_BLUR_DP, FrostedGlassMath.computeBlurRadiusDp(-1f), 0.001f)
        assertEquals(FrostedGlassMath.MAX_HAZE_BLUR_DP, FrostedGlassMath.computeBlurRadiusDp(2f), 0.001f)
        assertTrue(FrostedGlassMath.computeChromaticAberration(1f) <= 0.22f)
    }

    @Test
    fun keyboardThemePresetsRoundTripAndResolveColors() {
        KeyboardThemePreset.entries.forEach { assertEquals(it, KeyboardThemePreset.fromKey(it.key)) }
        assertEquals(KeyboardThemePreset.DEFAULT, KeyboardThemePreset.fromKey(null))
        assertEquals(KeyboardThemePreset.DEFAULT, KeyboardThemePreset.fromKey("unknown"))
        for (preset in KeyboardThemePreset.entries) {
            if (preset.overridesColors) {
                val darkSpec = preset.resolveSpec(dark = true)!!
                val lightSpec = preset.resolveSpec(dark = false)!!
                assertEquals(1f, darkSpec.action.alpha, 0f)
                assertEquals(1f, lightSpec.action.alpha, 0f)
                val colors = keyColors(dark, KeyStyleOption.TONAL, GlassSpec(DesignSystem.LIQUID, true), preset)
                assertEquals(darkSpec.background, colors.background)
            }
        }
    }
}
