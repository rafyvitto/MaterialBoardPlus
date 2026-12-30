package com.rafyvitto.materialboardplus

import com.rafyvitto.materialboardplus.data.KeyboardSettings
import com.rafyvitto.materialboardplus.ui.settings.SettingsDestination
import com.rafyvitto.materialboardplus.ui.settings.SettingsSearchCatalog
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.ThemeOptions
import com.rafyvitto.materialboardplus.ui.welcome.WelcomeFeatureShowcaseCatalog
import com.rafyvitto.materialboardplus.ui.welcome.WelcomeShowcaseFeatureId
import com.rafyvitto.materialboardplus.ui.welcome.WelcomeStep
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsAndWelcomeCatalogTest {

    @Test
    fun `empty search query returns all settings destinations`() {
        assertEquals(SettingsDestination.entries, SettingsSearchCatalog.filter(""))
        assertEquals(SettingsDestination.entries, SettingsSearchCatalog.filter("   "))
    }

    @Test
    fun `search matches keywords across design systems, themes, languages, and privacy`() {
        assertTrue(SettingsDestination.APPEARANCE in SettingsSearchCatalog.filter("aurora"))
        assertTrue(SettingsDestination.THEMES in SettingsSearchCatalog.filter("minecraft"))
        assertTrue(SettingsDestination.LANGUAGES in SettingsSearchCatalog.filter("español"))
        assertTrue(SettingsDestination.PRIVACY in SettingsSearchCatalog.filter("incognito"))
        assertTrue(SettingsDestination.ABOUT in SettingsSearchCatalog.filter("github"))
        assertTrue(SettingsSearchCatalog.filter("nonexistent_xyz_123").isEmpty())
    }

    @Test
    fun `compact dashboard values reflect live keyboard settings`() {
        val settings = KeyboardSettings(
            theme = ThemeOptions(
                designSystem = DesignSystem.AURORA,
                keyboardTheme = KeyboardThemePreset.NEON,
            ),
            languages = listOf("en", "es"),
            incognito = true,
            haptics = true,
            sound = true,
        )
        assertEquals("Aurora", SettingsSearchCatalog.compactValueFor(SettingsDestination.APPEARANCE, settings, "0.1.1"))
        assertEquals("Neon", SettingsSearchCatalog.compactValueFor(SettingsDestination.THEMES, settings, "0.1.1"))
        assertEquals("EN · ES", SettingsSearchCatalog.compactValueFor(SettingsDestination.LANGUAGES, settings, "0.1.1"))
        assertEquals("Both", SettingsSearchCatalog.compactValueFor(SettingsDestination.FEEDBACK, settings, "0.1.1"))
        assertEquals("Incognito", SettingsSearchCatalog.compactValueFor(SettingsDestination.PRIVACY, settings, "0.1.1"))
        assertEquals("v0.1.1", SettingsSearchCatalog.compactValueFor(SettingsDestination.ABOUT, settings, "0.1.1"))
    }

    @Test
    fun `welcome showcase catalog covers all six keyboard features`() {
        val features = WelcomeFeatureShowcaseCatalog.buildFeatures()
        assertEquals(WelcomeShowcaseFeatureId.entries.size, features.size)
        assertEquals(WelcomeShowcaseFeatureId.entries.toSet(), features.map { it.id }.toSet())
        features.forEach { feature ->
            assertTrue(feature.chipLabel.isNotBlank())
            assertTrue(feature.eyebrow.isNotBlank())
            assertTrue(feature.title.isNotBlank())
            assertTrue(feature.description.isNotBlank())
            assertTrue(feature.highlights.isNotEmpty())
        }
    }

    @Test
    fun `welcome onboarding steps are ordered from tour to enable keyboard`() {
        val steps = WelcomeStep.entries
        assertEquals(4, steps.size)
        assertEquals(WelcomeStep.FEATURE_TOUR, steps.first())
        assertEquals(WelcomeStep.ENABLE_KEYBOARD, steps.last())
    }
}
