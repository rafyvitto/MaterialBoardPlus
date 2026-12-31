package com.rafyvitto.materialboardplus.ui.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.rafyvitto.materialboardplus.ui.theme.AuroraColors
import com.rafyvitto.materialboardplus.ui.theme.AuroraMath
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.GlassMath
import com.rafyvitto.materialboardplus.ui.theme.GlassSpec
import com.rafyvitto.materialboardplus.ui.theme.HueBlurBackground
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.LocalLiquidLightState
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonColors
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonMath
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.materialboardplus.ui.theme.rememberLiquidLightDirection
import com.rafyvitto.materialboardplus.ui.theme.resolveSpec
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rafyvitto.materialboardplus.data.OneHandedMode
import com.rafyvitto.materialboardplus.ime.KeyboardController
import com.rafyvitto.materialboardplus.ime.Panel

/**
 * Root of the keyboard window: suggestion / action strip on top, keys or a panel below.
 * [systemPadding] keeps the keys clear of the navigation bar (and the system's hide / switch
 * keyboard buttons drawn in it); the keyboard background still extends underneath.
 */
@Composable
fun KeyboardRoot(controller: KeyboardController, systemPadding: PaddingValues = PaddingValues()) {
    val theme = controller.settings.theme
    val mode = theme.designSystem
    val cs = MaterialTheme.colorScheme
    val isDark = cs.surface.luminance() < 0.5f
    val presetSpec = theme.keyboardTheme.resolveSpec(isDark)
    val glass = GlassSpec(
        mode = mode,
        dark = isDark,
        auroraRimGlow = theme.auroraRimGlow,
        scallopedBadges = theme.scallopedBadges,
        crimsonAccent = theme.crimsonAccent,
        crimsonRimGlow = theme.crimsonRimGlow,
        crimsonOledBlack = theme.crimsonSurface == RedCrimsonSurfaceMode.OLED_BLACK,
    )
    // Tilt-driven light for the Liquid Glass rims. The sensor only runs while the keyboard is shown
    // (the IME lifecycle is RESUMED) and drops to a low-power rate once the phone is still.
    val light = rememberLiquidLightDirection(enabled = presetSpec == null && mode == DesignSystem.LIQUID)
    val presetOrbs = presetSpec?.backdropOrbs
    val auroraBackdrop = presetSpec == null && glass.isAurora && theme.hueBackdrop
    val crimsonBackdrop = presetSpec == null && glass.isRedCrimson && !glass.crimsonOledBlack && theme.hueBackdrop
    CompositionLocalProvider(LocalGlass provides glass, LocalLiquidLightState provides light) {
        Box(Modifier.fillMaxWidth()) {
            if (presetOrbs != null) {
                HueBlurBackground(
                    base = presetSpec.background,
                    colors = presetOrbs,
                    intensity = 0.24f,
                    animated = false,
                    modifier = Modifier.matchParentSize(),
                )
            } else if (presetSpec == null && glass.active && !theme.hueBackdrop) {
                // Hue turned off: the glass keys sit on the plain keyboard surface colour.
                Box(Modifier.matchParentSize().background(cs.surfaceContainer))
            } else if (presetSpec == null && glass.active) {
                // Static soft hue field the see-through keys sit on (an IME can't blur the app
                // behind it). Static so it never forces the keys to redraw every frame.
                HueBlurBackground(
                    base = cs.surface,
                    colors = listOf(cs.primary, cs.tertiary, cs.secondary),
                    intensity = GlassMath.backdropIntensity(mode, glass.dark),
                    animated = false,
                    modifier = Modifier.matchParentSize(),
                )
            } else if (auroraBackdrop) {
                // Aurora Expressive: deep velvet aubergine canvas with soft orchid & cyan glow.
                HueBlurBackground(
                    base = if (glass.dark) AuroraColors.Surface else AuroraColors.LightSurface,
                    colors = if (glass.dark) {
                        listOf(AuroraColors.Orchid, AuroraColors.Cyan, AuroraColors.Iris)
                    } else {
                        listOf(AuroraColors.LightOrchid, AuroraColors.LightCyan, AuroraColors.LightIris)
                    },
                    intensity = AuroraMath.backdropGlowAlpha(glass.auroraRimGlow, glass.dark),
                    animated = false,
                    modifier = Modifier.matchParentSize(),
                )
            } else if (crimsonBackdrop) {
                // Red Crimson: deep obsidian canvas with subtle electric crimson glow.
                HueBlurBackground(
                    base = if (glass.dark) RedCrimsonColors.ObsidianBg else RedCrimsonColors.LightSurface,
                    colors = listOf(
                        glass.crimsonAccent.primaryColor,
                        glass.crimsonAccent.highlightColor,
                        glass.crimsonAccent.primaryColor.copy(alpha = 0.6f),
                    ),
                    intensity = RedCrimsonMath.backdropGlowAlpha(
                        glow = glass.crimsonRimGlow,
                        dark = glass.dark,
                        oledBlack = glass.crimsonOledBlack,
                    ),
                    animated = false,
                    modifier = Modifier.matchParentSize(),
                )
            }
            val transparentBg = presetOrbs != null || (presetSpec == null && (glass.active || auroraBackdrop || crimsonBackdrop))
            KeyboardContent(controller, systemPadding, transparentBackground = transparentBg)
        }
    }
}

@Composable
private fun KeyboardContent(controller: KeyboardController, systemPadding: PaddingValues, transparentBackground: Boolean) {
    val settings = controller.settings
    val colors = rememberKeyColors(settings.theme.keyStyle, settings.theme.keyboardTheme)
    val keyHeight = 54.dp * settings.keyHeightScale
    val letterRows = if (settings.numberRow) 5 else 4
    // Panels use the letters keyboard's height so the window doesn't jump when switching.
    val panelHeight = keyHeight * letterRows + 8.dp

    Column(
        Modifier
            .fillMaxWidth()
            .background(if (transparentBackground) Color.Transparent else colors.background)
            .padding(systemPadding),
    ) {
        SuggestionStrip(controller, height = 50.dp)
        when (controller.panel) {
            Panel.KEYBOARD -> OneHanded(controller, height = keyHeight * controller.layout.rows.size + 8.dp) { KeyGrid(controller, keyHeight) }
            Panel.EMOJI -> EmojiPanel(controller, panelHeight)
            Panel.CLIPBOARD -> ClipboardPanel(controller, panelHeight)
            Panel.TEXT_EDIT -> TextEditPanel(controller, panelHeight)
        }
    }
}

@Composable
private fun OneHanded(controller: KeyboardController, height: Dp, content: @Composable () -> Unit) {
    val mode = controller.settings.oneHanded
    if (mode == OneHandedMode.OFF) {
        content()
        return
    }
    Row(Modifier.fillMaxWidth().height(height), verticalAlignment = Alignment.CenterVertically) {
        if (mode == OneHandedMode.RIGHT) SideControls(controller, mode, height)
        Box(Modifier.weight(1f)) { content() }
        if (mode == OneHandedMode.LEFT) SideControls(controller, mode, height)
    }
}

@Composable
private fun SideControls(controller: KeyboardController, mode: OneHandedMode, height: Dp) {
    Column(
        Modifier.width(52.dp).height(height),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        SideButton(Icons.Outlined.OpenInFull, "Full width") { controller.updateSettings { setOneHanded(OneHandedMode.OFF) } }
        SideButton(
            if (mode == OneHandedMode.RIGHT) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            "Move keyboard",
        ) {
            val next = if (mode == OneHandedMode.RIGHT) OneHandedMode.LEFT else OneHandedMode.RIGHT
            controller.updateSettings { setOneHanded(next) }
        }
    }
}

@Composable
private fun SideButton(icon: ImageVector, label: String, size: Dp = 44.dp, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(cs.secondaryContainer)
            .clickable(onClick = onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = cs.onSecondaryContainer)
    }
}
