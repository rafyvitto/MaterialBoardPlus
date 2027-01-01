package com.rafyvitto.materialboardplus.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rafyvitto.materialboardplus.ui.theme.AccentColorOption
import com.rafyvitto.materialboardplus.ui.theme.ColorStyleOption
import com.rafyvitto.materialboardplus.ui.theme.DarkThemeOption
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonAccent
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonMath
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.materialboardplus.ui.theme.ThemeOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private val Context.settingsStore by preferencesDataStore(name = "materialboard_settings")

/** One-handed keyboard placement. */
enum class OneHandedMode(val key: String) {
    OFF("off"), LEFT("left"), RIGHT("right");

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: OFF
    }
}

/** Split keyboard behavior for book-style foldables and wide screens. */
enum class SplitKeyboardMode(val key: String, val label: String) {
    AUTO("auto", "Auto"),
    ALWAYS("always", "Always"),
    OFF("off", "Off"),
    ;

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: AUTO
    }
}

/** Every user-adjustable keyboard option. Defaults mirror Gboard / FUTO defaults. */
data class KeyboardSettings(
    val theme: ThemeOptions = ThemeOptions(),
    // ---- Languages -----------------------------------------------------------------------------
    /** Active language codes, in priority order. Both are corrected and predicted at once. */
    val languages: List<String> = listOf("en", "es"),
    /** Correct and predict in every active language at the same time (no manual switching). */
    val multilingual: Boolean = true,
    /** Layout used by the letter keys (e.g. "qwerty", "qwerty_es" with Ñ). */
    val layout: String = "qwerty_es",
    // ---- Text correction -----------------------------------------------------------------------
    val autoCorrect: Boolean = true,
    val showSuggestions: Boolean = true,
    val nextWordPrediction: Boolean = true,
    val autoCapitalize: Boolean = true,
    val doubleSpacePeriod: Boolean = true,
    val learnNewWords: Boolean = true,
    val emojiSuggestions: Boolean = true,
    /** Undo an autocorrection by pressing backspace right after it. */
    val backspaceRevertsCorrection: Boolean = true,
    // ---- Keys & layout -------------------------------------------------------------------------
    val numberRow: Boolean = false,
    val showKeyHints: Boolean = true,
    val keyPopup: Boolean = true,
    /** Multiplier applied to the default key height (0.8x - 1.4x). */
    val keyHeightScale: Float = 1f,
    val longPressDelayMs: Int = 300,
    val oneHanded: OneHandedMode = OneHandedMode.OFF,
    /** Split keyboard across the hinge on unfolded book-style foldables. */
    val splitKeyboard: SplitKeyboardMode = SplitKeyboardMode.AUTO,
    // ---- Gestures ------------------------------------------------------------------------------
    /** Slide on the space bar to move the cursor. */
    val spaceCursor: Boolean = true,
    /** Slide left from backspace to select and delete whole words. */
    val backspaceSwipe: Boolean = true,
    // ---- Feedback ------------------------------------------------------------------------------
    val haptics: Boolean = true,
    val sound: Boolean = false,
    // ---- Clipboard & privacy -------------------------------------------------------------------
    val clipboardHistory: Boolean = true,
    /** Show the most recent copied text as a suggestion chip. */
    val clipboardSuggestion: Boolean = true,
    /** Never learn words or store clipboard items. Also forced on in incognito fields. */
    val incognito: Boolean = false,
    // ---- Onboarding ----------------------------------------------------------------------------
    /** Whether the user has completed or skipped the welcome setup tour. */
    val hasCompletedOnboarding: Boolean = false,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val darkTheme = stringPreferencesKey("dark_theme")
        val accent = stringPreferencesKey("accent")
        val colorStyle = stringPreferencesKey("color_style")
        val keyStyle = stringPreferencesKey("key_style")
        val designSystem = stringPreferencesKey("design_system")
        val hueBackdrop = booleanPreferencesKey("hue_backdrop")
        val auroraRimGlow = floatPreferencesKey("aurora_rim_glow")
        val scallopedBadges = booleanPreferencesKey("scalloped_badges")
        val crimsonAccent = stringPreferencesKey("crimson_accent")
        val crimsonSurface = stringPreferencesKey("crimson_surface")
        val crimsonRimGlow = floatPreferencesKey("crimson_rim_glow")
        val keyboardTheme = stringPreferencesKey("keyboard_theme")
        val languages = stringPreferencesKey("languages")
        val multilingual = booleanPreferencesKey("multilingual")
        val layout = stringPreferencesKey("layout")
        val autoCorrect = booleanPreferencesKey("auto_correct")
        val showSuggestions = booleanPreferencesKey("show_suggestions")
        val nextWord = booleanPreferencesKey("next_word")
        val autoCap = booleanPreferencesKey("auto_cap")
        val doubleSpace = booleanPreferencesKey("double_space_period")
        val learn = booleanPreferencesKey("learn_words")
        val emojiSuggestions = booleanPreferencesKey("emoji_suggestions")
        val revert = booleanPreferencesKey("backspace_revert")
        val numberRow = booleanPreferencesKey("number_row")
        val hints = booleanPreferencesKey("key_hints")
        val popup = booleanPreferencesKey("key_popup")
        val keyHeight = floatPreferencesKey("key_height")
        val longPress = intPreferencesKey("long_press_ms")
        val oneHanded = stringPreferencesKey("one_handed")
        val splitKeyboard = stringPreferencesKey("split_keyboard")
        val spaceCursor = booleanPreferencesKey("space_cursor")
        val backspaceSwipe = booleanPreferencesKey("backspace_swipe")
        val haptics = booleanPreferencesKey("haptics")
        val sound = booleanPreferencesKey("sound")
        val clipboard = booleanPreferencesKey("clipboard_history")
        val clipboardSuggestion = booleanPreferencesKey("clipboard_suggestion")
        val incognito = booleanPreferencesKey("incognito")
        val hasCompletedOnboarding = booleanPreferencesKey("has_completed_onboarding")
    }

    val settings: Flow<KeyboardSettings> = context.settingsStore.data.map { it.toSettings() }

    /** Process-wide cache of [settings]: `null` until the first read from disk finishes. */
    val current: StateFlow<KeyboardSettings?> =
        settings.stateIn(CoroutineScope(SupervisorJob() + Dispatchers.IO), SharingStarted.Eagerly, null)

    private fun Preferences.toSettings(): KeyboardSettings {
        val d = KeyboardSettings()
        return KeyboardSettings(
            theme = ThemeOptions(
                darkTheme = DarkThemeOption.fromKey(this[Keys.darkTheme]),
                accent = AccentColorOption.fromKey(this[Keys.accent]),
                colorStyle = ColorStyleOption.fromKey(this[Keys.colorStyle]),
                keyStyle = KeyStyleOption.fromKey(this[Keys.keyStyle]),
                designSystem = DesignSystem.fromKey(this[Keys.designSystem]),
                hueBackdrop = this[Keys.hueBackdrop] ?: d.theme.hueBackdrop,
                auroraRimGlow = this[Keys.auroraRimGlow] ?: d.theme.auroraRimGlow,
                scallopedBadges = this[Keys.scallopedBadges] ?: d.theme.scallopedBadges,
                crimsonAccent = RedCrimsonAccent.fromKey(this[Keys.crimsonAccent]),
                crimsonSurface = RedCrimsonSurfaceMode.fromKey(this[Keys.crimsonSurface]),
                crimsonRimGlow = RedCrimsonMath.clampRimGlow(this[Keys.crimsonRimGlow] ?: d.theme.crimsonRimGlow),
                keyboardTheme = KeyboardThemePreset.fromKey(this[Keys.keyboardTheme]),
            ),
            languages = this[Keys.languages]?.split(',')?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() } ?: d.languages,
            multilingual = this[Keys.multilingual] ?: d.multilingual,
            layout = this[Keys.layout] ?: d.layout,
            autoCorrect = this[Keys.autoCorrect] ?: d.autoCorrect,
            showSuggestions = this[Keys.showSuggestions] ?: d.showSuggestions,
            nextWordPrediction = this[Keys.nextWord] ?: d.nextWordPrediction,
            autoCapitalize = this[Keys.autoCap] ?: d.autoCapitalize,
            doubleSpacePeriod = this[Keys.doubleSpace] ?: d.doubleSpacePeriod,
            learnNewWords = this[Keys.learn] ?: d.learnNewWords,
            emojiSuggestions = this[Keys.emojiSuggestions] ?: d.emojiSuggestions,
            backspaceRevertsCorrection = this[Keys.revert] ?: d.backspaceRevertsCorrection,
            numberRow = this[Keys.numberRow] ?: d.numberRow,
            showKeyHints = this[Keys.hints] ?: d.showKeyHints,
            keyPopup = this[Keys.popup] ?: d.keyPopup,
            keyHeightScale = this[Keys.keyHeight] ?: d.keyHeightScale,
            longPressDelayMs = this[Keys.longPress] ?: d.longPressDelayMs,
            oneHanded = OneHandedMode.fromKey(this[Keys.oneHanded]),
            splitKeyboard = SplitKeyboardMode.fromKey(this[Keys.splitKeyboard]),
            spaceCursor = this[Keys.spaceCursor] ?: d.spaceCursor,
            backspaceSwipe = this[Keys.backspaceSwipe] ?: d.backspaceSwipe,
            haptics = this[Keys.haptics] ?: d.haptics,
            sound = this[Keys.sound] ?: d.sound,
            clipboardHistory = this[Keys.clipboard] ?: d.clipboardHistory,
            clipboardSuggestion = this[Keys.clipboardSuggestion] ?: d.clipboardSuggestion,
            incognito = this[Keys.incognito] ?: d.incognito,
            hasCompletedOnboarding = this[Keys.hasCompletedOnboarding] ?: d.hasCompletedOnboarding,
        )
    }

    private suspend fun set(block: (MutablePreferences) -> Unit) {
        context.settingsStore.edit { block(it) }
    }

    suspend fun setDarkTheme(v: DarkThemeOption) = set { it[Keys.darkTheme] = v.key }
    suspend fun setAccent(v: AccentColorOption) = set { it[Keys.accent] = v.key }
    suspend fun setColorStyle(v: ColorStyleOption) = set { it[Keys.colorStyle] = v.key }
    suspend fun setKeyStyle(v: KeyStyleOption) = set { it[Keys.keyStyle] = v.key }
    suspend fun setDesignSystem(v: DesignSystem) = set { it[Keys.designSystem] = v.key }
    suspend fun setHueBackdrop(v: Boolean) = set { it[Keys.hueBackdrop] = v }
    suspend fun setAuroraRimGlow(v: Float) = set { it[Keys.auroraRimGlow] = v.coerceIn(0f, 1f) }
    suspend fun setScallopedBadges(v: Boolean) = set { it[Keys.scallopedBadges] = v }
    suspend fun setCrimsonAccent(v: RedCrimsonAccent) = set { it[Keys.crimsonAccent] = v.key }
    suspend fun setCrimsonSurface(v: RedCrimsonSurfaceMode) = set { it[Keys.crimsonSurface] = v.key }
    suspend fun setCrimsonRimGlow(v: Float) = set { it[Keys.crimsonRimGlow] = RedCrimsonMath.clampRimGlow(v) }
    suspend fun setKeyboardTheme(v: KeyboardThemePreset) = set { it[Keys.keyboardTheme] = v.key }
    suspend fun setLanguages(v: List<String>) = set { it[Keys.languages] = v.distinct().joinToString(",") }
    suspend fun setMultilingual(v: Boolean) = set { it[Keys.multilingual] = v }
    suspend fun setLayout(v: String) = set { it[Keys.layout] = v }
    suspend fun setAutoCorrect(v: Boolean) = set { it[Keys.autoCorrect] = v }
    suspend fun setShowSuggestions(v: Boolean) = set { it[Keys.showSuggestions] = v }
    suspend fun setNextWordPrediction(v: Boolean) = set { it[Keys.nextWord] = v }
    suspend fun setAutoCapitalize(v: Boolean) = set { it[Keys.autoCap] = v }
    suspend fun setDoubleSpacePeriod(v: Boolean) = set { it[Keys.doubleSpace] = v }
    suspend fun setLearnNewWords(v: Boolean) = set { it[Keys.learn] = v }
    suspend fun setEmojiSuggestions(v: Boolean) = set { it[Keys.emojiSuggestions] = v }
    suspend fun setBackspaceRevertsCorrection(v: Boolean) = set { it[Keys.revert] = v }
    suspend fun setNumberRow(v: Boolean) = set { it[Keys.numberRow] = v }
    suspend fun setShowKeyHints(v: Boolean) = set { it[Keys.hints] = v }
    suspend fun setKeyPopup(v: Boolean) = set { it[Keys.popup] = v }
    suspend fun setKeyHeightScale(v: Float) = set { it[Keys.keyHeight] = v.coerceIn(0.8f, 1.4f) }
    suspend fun setLongPressDelay(v: Int) = set { it[Keys.longPress] = v.coerceIn(150, 700) }
    suspend fun setOneHanded(v: OneHandedMode) = set { it[Keys.oneHanded] = v.key }
    suspend fun setSplitKeyboard(v: SplitKeyboardMode) = set { it[Keys.splitKeyboard] = v.key }
    suspend fun setSpaceCursor(v: Boolean) = set { it[Keys.spaceCursor] = v }
    suspend fun setBackspaceSwipe(v: Boolean) = set { it[Keys.backspaceSwipe] = v }
    suspend fun setHaptics(v: Boolean) = set { it[Keys.haptics] = v }
    suspend fun setSound(v: Boolean) = set { it[Keys.sound] = v }
    suspend fun setClipboardHistory(v: Boolean) = set { it[Keys.clipboard] = v }
    suspend fun setClipboardSuggestion(v: Boolean) = set { it[Keys.clipboardSuggestion] = v }
    suspend fun setIncognito(v: Boolean) = set { it[Keys.incognito] = v }
    suspend fun setOnboardingCompleted(v: Boolean) = set { it[Keys.hasCompletedOnboarding] = v }
}
