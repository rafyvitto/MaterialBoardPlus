package com.rafyvitto.materialboardplus.ui.settings

import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.ShortText
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.materialboardplus.data.DictionaryRepository
import com.rafyvitto.materialboardplus.keyboard.LetterLayout
import com.rafyvitto.materialboardplus.ui.components.NavRow
import com.rafyvitto.materialboardplus.ui.components.PageScaffold
import com.rafyvitto.materialboardplus.ui.components.SectionHeader
import com.rafyvitto.materialboardplus.ui.components.SettingIcon
import com.rafyvitto.materialboardplus.ui.components.SettingText
import com.rafyvitto.materialboardplus.ui.components.ToggleRow
import com.rafyvitto.materialboardplus.ui.theme.AccentColorOption
import com.rafyvitto.materialboardplus.ui.theme.ColorStyleOption
import com.rafyvitto.materialboardplus.ui.theme.DarkThemeOption
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButtonGroupItem
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveConnectedButtonGroup
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveSegmentedColumn
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveSegmentedRow
import com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.materialboardplus.ui.theme.auroraAccentBrush
import com.rafyvitto.materialboardplus.ui.theme.generateStyledColorScheme
import com.rafyvitto.materialboardplus.ui.theme.previewColors
import kotlin.math.roundToInt

/** Clean top-level Settings hub linking into focused submenu screens. */
@Composable
fun SettingsScreen(vm: SettingsViewModel) {
    val context = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        vm.refreshSetup()
        onPauseOrDispose { }
    }

    val activeLanguages = remember(s.languages) {
        s.languages.mapNotNull { DictionaryRepository.info(it)?.nativeName }.joinToString(", ")
    }
    val layoutLabel = remember(s.layout) { LetterLayout.fromKey(s.layout).label }
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }

    SettingsPage(title = "MaterialBoard+", subtitle = "Keyboard settings", onBack = null) {
        // ---- Setup ----------------------------------------------------------------------------
        if (!vm.imeEnabled || !vm.imeSelected) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ExpressiveSegmentedRow(
                    index = 0,
                    count = 2,
                    containerColor = if (vm.imeEnabled) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.errorContainer,
                    onClick = {
                        context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    },
                ) {
                    SettingIcon(if (vm.imeEnabled) Icons.Filled.Check else Icons.Filled.Keyboard, highlighted = !vm.imeEnabled)
                    SettingText("1. Enable MaterialBoard+", if (vm.imeEnabled) "Enabled" else "Turn it on in your keyboard list", Modifier.weight(1f))
                }
                ExpressiveSegmentedRow(
                    index = 1,
                    count = 2,
                    containerColor = if (vm.imeEnabled && !vm.imeSelected) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    onClick = if (vm.imeEnabled) ({ context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker() }) else null,
                ) {
                    SettingIcon(if (vm.imeSelected) Icons.Filled.Check else Icons.Filled.TouchApp, highlighted = vm.imeEnabled && !vm.imeSelected)
                    SettingText("2. Switch to MaterialBoard+", if (vm.imeSelected) "It's your current keyboard" else "Pick it as the keyboard you type with", Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        // ---- Try it ---------------------------------------------------------------------------
        var tryText by rememberSaveable { mutableStateOf("") }
        OutlinedTextField(
            value = tryText,
            onValueChange = { tryText = it },
            label = { Text("Try it out (English and Spanish together)") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
        )

        // ---- Keyboard submenus ----------------------------------------------------------------
        SectionHeader("Keyboard")
        ExpressiveSegmentedColumn {
            NavRow(
                0, 6, Icons.Filled.Language,
                "Languages & layout",
                "$activeLanguages · $layoutLabel",
            ) { vm.navigate(Route.LANGUAGES) }
            NavRow(
                1, 6, Icons.Filled.Palette,
                "Appearance",
                "${s.theme.designSystem.label} · ${s.theme.darkTheme.label} · ${s.theme.keyStyle.label}",
            ) { vm.navigate(Route.APPEARANCE) }
            NavRow(
                2, 6, Icons.Filled.Spellcheck,
                "Text correction",
                buildList {
                    if (s.autoCorrect) add("Auto-correct")
                    if (s.showSuggestions) add("Suggestions")
                    if (s.emojiSuggestions) add("Emoji")
                }.ifEmpty { listOf("Off") }.joinToString(" · "),
            ) { vm.navigate(Route.CORRECTION) }
            NavRow(
                3, 6, Icons.Filled.Keyboard,
                "Keys & gestures",
                buildList {
                    if (s.numberRow) add("Number row")
                    if (s.showKeyHints) add("Hints")
                    if (s.spaceCursor) add("Space cursor")
                    if (s.backspaceSwipe) add("Swipe delete")
                }.ifEmpty { listOf("Defaults") }.joinToString(" · "),
            ) { vm.navigate(Route.KEYS) }
            NavRow(
                4, 6, Icons.Filled.Vibration,
                "Sound & vibration",
                when {
                    s.haptics && s.sound -> "Vibration & sound on"
                    s.haptics -> "Vibration on"
                    s.sound -> "Sound on"
                    else -> "Off"
                },
            ) { vm.navigate(Route.FEEDBACK) }
            NavRow(
                5, 6, Icons.Filled.PrivacyTip,
                "Clipboard & privacy",
                when {
                    s.incognito -> "Incognito mode on"
                    s.clipboardHistory -> "Clipboard history on · Offline"
                    else -> "Offline only"
                },
            ) { vm.navigate(Route.PRIVACY) }
        }

        // ---- More -----------------------------------------------------------------------------
        SectionHeader("More")
        ExpressiveSegmentedColumn {
            NavRow(
                0, 2, Icons.AutoMirrored.Filled.MenuBook,
                "Personal dictionary",
                "Learned words and blocked suggestions",
            ) { vm.navigate(Route.DICTIONARY) }
            NavRow(
                1, 2, Icons.Filled.Info,
                "About MaterialBoard+",
                "Version $version · GitHub, support & credits",
            ) { vm.navigate(Route.ABOUT) }
        }
    }
}

// ---- Submenus ---------------------------------------------------------------------------------

@Composable
fun LanguagesSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Languages & layout", onBack = { vm.back() }) {
        SectionHeader("Languages")
        ExpressiveSegmentedColumn {
            val langs = DictionaryRepository.AVAILABLE
            langs.forEachIndexed { i, lang ->
                val on = lang.code in s.languages
                ToggleRow(
                    index = i,
                    count = langs.size + 1,
                    icon = Icons.Filled.Language,
                    title = lang.nativeName,
                    summary = if (s.languages.firstOrNull() == lang.code) "Primary language" else lang.name,
                    checked = on,
                    // At least one language must stay on.
                    enabled = !on || s.languages.size > 1,
                ) { checked ->
                    val next = if (checked) s.languages + lang.code else s.languages - lang.code
                    vm.update { setLanguages(next) }
                }
            }
            ToggleRow(
                langs.size, langs.size + 1, Icons.Filled.Translate,
                "Multilingual typing",
                "Correct and predict in all active languages at once, no switching",
                s.multilingual,
            ) { v -> vm.update { setMultilingual(v) } }
        }
        SectionHeader("Keyboard layout")
        ExpressiveSegmentedColumn {
            LetterLayout.entries.forEachIndexed { i, l ->
                val selected = s.layout == l.key
                ExpressiveSegmentedRow(index = i, count = LetterLayout.entries.size, selected = selected, onClick = { vm.update { setLayout(l.key) } }) {
                    SettingIcon(Icons.Filled.Keyboard, highlighted = selected)
                    SettingText(l.label, l.rows.joinToString("  ") { it.take(6) }, Modifier.weight(1f))
                    if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                }
            }
        }
    }
}

@Composable
fun AppearanceSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Appearance", onBack = { vm.back() }) {
        SectionHeader("Themes")
        NavRow(
            0, 1, Icons.Filled.Palette,
            "Themes",
            "${s.theme.keyboardTheme.label} · Expressive-Keyboard presets",
        ) { vm.navigate(Route.THEMES) }
        SectionHeader("Theme")
        ExpressiveConnectedButtonGroup(
            items = listOf(
                ExpressiveButtonGroupItem(DarkThemeOption.SYSTEM, "System", Icons.Filled.BrightnessAuto),
                ExpressiveButtonGroupItem(DarkThemeOption.LIGHT, "Light", Icons.Filled.LightMode),
                ExpressiveButtonGroupItem(DarkThemeOption.DARK, "Dark", Icons.Filled.DarkMode),
            ),
            selectedValue = s.theme.darkTheme,
            onSelect = { v -> vm.update { setDarkTheme(v) } },
            height = 48.dp,
        )
        Spacer(Modifier.height(16.dp))
        Label("Design system")
        ExpressiveSegmentedColumn {
            DesignSystem.entries.forEachIndexed { i, system ->
                val selected = s.theme.designSystem == system
                val icon = when (system) {
                    DesignSystem.AURORA -> Icons.Filled.AutoAwesome
                    DesignSystem.EXPRESSIVE -> Icons.Filled.Palette
                    DesignSystem.FROSTED -> Icons.Filled.AcUnit
                    DesignSystem.LIQUID -> Icons.Filled.WaterDrop
                }
                ExpressiveSegmentedRow(index = i, count = DesignSystem.entries.size, selected = selected, onClick = { vm.update { setDesignSystem(system) } }) {
                    SettingIcon(icon, highlighted = selected)
                    SettingText(system.label, system.description, Modifier.weight(1f))
                    if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                }
            }
        }
        if (s.theme.designSystem.isAurora) {
            Spacer(Modifier.height(12.dp))
            ExpressiveSegmentedColumn {
                AuroraRimGlowRow(
                    index = 0,
                    count = 3,
                    value = s.theme.auroraRimGlow,
                    onValueChange = { v -> vm.update { setAuroraRimGlow(v) } },
                )
                ToggleRow(
                    1, 3, Icons.Filled.AutoAwesome,
                    "Scalloped M3E badges",
                    "Use scalloped Cookie medallions in Settings & About",
                    s.theme.scallopedBadges,
                ) { v -> vm.update { setScallopedBadges(v) } }
                ToggleRow(
                    2, 3, Icons.Filled.Gradient,
                    "Aurora backdrop glow",
                    "Subtle orchid-cyan ambient glow over the velvet plum canvas",
                    s.theme.hueBackdrop,
                ) { v -> vm.update { setHueBackdrop(v) } }
            }
        }
        if (s.theme.designSystem.isGlass) {
            Spacer(Modifier.height(12.dp))
            ExpressiveSegmentedColumn {
                ToggleRow(
                    0, 1, Icons.Filled.Gradient,
                    "Colour hue background",
                    "Soft accent-colour glow behind the glass surfaces and keys. Off: a plain background",
                    s.theme.hueBackdrop,
                ) { v -> vm.update { setHueBackdrop(v) } }
            }
        }
        if (!s.theme.designSystem.isAurora) {
            SectionHeader("Colors")
            Label("Accent color")
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                AccentColorOption.entries.forEach { option ->
                    AccentSwatch(option, selected = s.theme.accent == option) { vm.update { setAccent(option) } }
                }
            }
            Text(
                s.theme.accent.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp),
            )
            Spacer(Modifier.height(12.dp))
            ExpressiveSegmentedColumn {
                ColorStyleOption.entries.forEachIndexed { i, style ->
                    val selected = s.theme.colorStyle == style
                    ExpressiveSegmentedRow(index = i, count = ColorStyleOption.entries.size, selected = selected, onClick = { vm.update { setColorStyle(style) } }) {
                        StylePreview(style)
                        SettingText(style.label, style.description, Modifier.weight(1f))
                        if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                    }
                }
            }
        }
        SectionHeader("Keys")
        ExpressiveSegmentedColumn {
            KeyStyleOption.entries.forEachIndexed { i, style ->
                val selected = s.theme.keyStyle == style
                ExpressiveSegmentedRow(index = i, count = KeyStyleOption.entries.size, selected = selected, onClick = { vm.update { setKeyStyle(style) } }) {
                    SettingIcon(Icons.Filled.Keyboard, highlighted = selected)
                    SettingText(style.label, style.description, Modifier.weight(1f))
                    if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SliderRow(
            icon = Icons.Filled.FormatSize,
            title = "Key height",
            valueLabel = "${(s.keyHeightScale * 100).roundToInt()}%",
            value = s.keyHeightScale,
            range = 0.8f..1.4f,
            steps = 11,
        ) { v -> vm.update { setKeyHeightScale(v) } }
    }
}

@Composable
fun ThemesSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminance() < 0.5f
    SettingsPage(title = "Themes", onBack = { vm.back() }) {
        SectionHeader("Keyboard presets")
        ExpressiveSegmentedColumn {
            KeyboardThemePreset.entries.forEachIndexed { i, preset ->
                val selected = s.theme.keyboardTheme == preset
                val preview = preset.previewColors(
                    dark = dark,
                    fallbackBg = cs.surfaceContainer,
                    fallbackKey = if (dark) cs.surfaceContainerHighest else cs.surfaceContainerLowest,
                    fallbackFunc = cs.secondaryContainer,
                    fallbackAction = cs.primary,
                )
                ExpressiveSegmentedRow(
                    index = i,
                    count = KeyboardThemePreset.entries.size,
                    selected = selected,
                    onClick = { vm.update { setKeyboardTheme(preset) } },
                ) {
                    ThemePreviewSwatch(preview)
                    SettingText(preset.label, preset.description, Modifier.weight(1f))
                    if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected")
                }
            }
        }
        Text(
            "Presets apply directly to the keyboard. Pick \"Material You\" to follow your active Design System & accent color. Liquid Glass is available under Design system.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp),
        )
    }
}

@Composable
private fun ThemePreviewSwatch(preview: com.rafyvitto.materialboardplus.ui.theme.ThemePreviewColors) {
    val shape = RoundedCornerShape(10.dp)
    val keyShape = RoundedCornerShape(preview.cornerDp.coerceAtMost(4f).dp)
    Column(
        modifier = Modifier
            .size(width = 58.dp, height = 40.dp)
            .clip(shape)
            .background(preview.background)
            .border(BorderStroke(1.dp, preview.border ?: Color.Black.copy(alpha = 0.14f)), shape)
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(5) {
                Box(Modifier.weight(1f).fillMaxWidth().height(12.dp).clip(keyShape).background(preview.key))
            }
        }
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(Modifier.weight(1.2f).height(12.dp).clip(keyShape).background(preview.function))
            Box(Modifier.weight(2.6f).height(12.dp).clip(keyShape).background(preview.key))
            Box(Modifier.weight(1.2f).height(12.dp).clip(keyShape).background(preview.action))
        }
    }
}

@Composable
fun CorrectionSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Text correction", onBack = { vm.back() }) {
        SectionHeader("Typing & suggestions")
        ExpressiveSegmentedColumn {
            val n = 8
            ToggleRow(0, n, Icons.Filled.Spellcheck, "Auto-correction", "Fix typos when you press space or punctuation", s.autoCorrect) { v -> vm.update { setAutoCorrect(v) } }
            ToggleRow(1, n, Icons.Filled.Lightbulb, "Show suggestions", "Word suggestions above the keys", s.showSuggestions) { v -> vm.update { setShowSuggestions(v) } }
            ToggleRow(2, n, Icons.AutoMirrored.Filled.ShortText, "Next-word suggestions", "Predict the next word from what you usually type", s.nextWordPrediction) { v -> vm.update { setNextWordPrediction(v) } }
            ToggleRow(3, n, Icons.Filled.KeyboardCapslock, "Auto-capitalization", "Capitalize the first word of each sentence", s.autoCapitalize) { v -> vm.update { setAutoCapitalize(v) } }
            ToggleRow(4, n, Icons.Filled.SpaceBar, "Double-space period", "Tap space twice to insert a period and a space", s.doubleSpacePeriod) { v -> vm.update { setDoubleSpacePeriod(v) } }
            ToggleRow(5, n, Icons.AutoMirrored.Filled.Undo, "Undo auto-correction with backspace", "Backspace right after a correction restores what you typed", s.backspaceRevertsCorrection) { v -> vm.update { setBackspaceRevertsCorrection(v) } }
            ToggleRow(6, n, Icons.Filled.Psychology, "Learn new words", "Remember words you type, on this device only", s.learnNewWords) { v -> vm.update { setLearnNewWords(v) } }
            ToggleRow(7, n, Icons.Filled.EmojiEmotions, "Emoji suggestions", "Suggest emojis for words like \"love\" or \"fiesta\"", s.emojiSuggestions) { v -> vm.update { setEmojiSuggestions(v) } }
        }
        SectionHeader("Dictionary")
        NavRow(0, 1, Icons.AutoMirrored.Filled.MenuBook, "Personal dictionary", "Learned words and words you removed from suggestions") { vm.navigate(Route.DICTIONARY) }
    }
}

@Composable
fun KeysSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Keys & gestures", onBack = { vm.back() }) {
        SectionHeader("Keys")
        ExpressiveSegmentedColumn {
            ToggleRow(0, 3, Icons.Filled.Pin, "Number row", "Always show a row of numbers", s.numberRow) { v -> vm.update { setNumberRow(v) } }
            ToggleRow(1, 3, Icons.Filled.AutoFixHigh, "Long-press hints", "Show numbers on the top row keys", s.showKeyHints) { v -> vm.update { setShowKeyHints(v) } }
            ToggleRow(2, 3, Icons.Filled.Visibility, "Popup on key press", "Show an enlarged key while pressing", s.keyPopup) { v -> vm.update { setKeyPopup(v) } }
        }
        Spacer(Modifier.height(12.dp))
        SliderRow(
            icon = Icons.Filled.TouchApp,
            title = "Long-press delay",
            valueLabel = "${s.longPressDelayMs} ms",
            value = s.longPressDelayMs.toFloat(),
            range = 150f..700f,
            steps = 10,
        ) { v -> vm.update { setLongPressDelay(v.roundToInt()) } }

        SectionHeader("Gestures")
        ExpressiveSegmentedColumn {
            ToggleRow(0, 2, Icons.Filled.SpaceBar, "Space bar cursor control", "Slide on the space bar to move the cursor", s.spaceCursor) { v -> vm.update { setSpaceCursor(v) } }
            ToggleRow(1, 2, Icons.AutoMirrored.Filled.Backspace, "Swipe to delete words", "Slide left from backspace to select and delete words", s.backspaceSwipe) { v -> vm.update { setBackspaceSwipe(v) } }
        }
    }
}

@Composable
fun FeedbackSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Sound & vibration", onBack = { vm.back() }) {
        SectionHeader("Key feedback")
        ExpressiveSegmentedColumn {
            ToggleRow(0, 2, Icons.Filled.Vibration, "Haptic feedback", "Vibrate on key press", s.haptics) { v -> vm.update { setHaptics(v) } }
            ToggleRow(1, 2, Icons.AutoMirrored.Filled.VolumeUp, "Sound on key press", "Uses the system keyboard click sounds", s.sound) { v -> vm.update { setSound(v) } }
        }
    }
}

@Composable
fun PrivacySettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Clipboard & privacy", onBack = { vm.back() }) {
        SectionHeader("Clipboard & privacy")
        ExpressiveSegmentedColumn {
            ToggleRow(0, 3, Icons.Filled.ContentPaste, "Clipboard history", "Keep copied text for an hour (pinned items stay). Sensitive text is never saved", s.clipboardHistory) { v -> vm.update { setClipboardHistory(v) } }
            ToggleRow(1, 3, Icons.Filled.ContentPaste, "Suggest recently copied text", "Show what you just copied above the keys", s.clipboardSuggestion) { v -> vm.update { setClipboardSuggestion(v) } }
            ToggleRow(2, 3, Icons.Filled.VisibilityOff, "Incognito mode", "Don't learn words or save clipboard items. Always on in private fields", s.incognito) { v -> vm.update { setIncognito(v) } }
        }
        Text(
            "Everything you type, learn, and copy stays on this device. Internet access is used only to check GitHub for app updates and download new releases when you choose.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 12.dp),
        )
    }
}

// ---- Shared settings helpers ------------------------------------------------------------------

@Composable
private fun SettingsPage(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    PageScaffold(title = title, subtitle = subtitle, onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            content = content,
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
    )
}

@Composable
private fun SliderRow(
    icon: ImageVector,
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onChange: (Float) -> Unit,
) {
    // Local state while dragging; persisted when the finger lifts.
    var local by remember(value) { mutableFloatStateOf(value) }
    ExpressiveSegmentedRow(index = 0, count = 1) {
        SettingIcon(icon)
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(valueLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Slider(
                value = local,
                onValueChange = { local = it },
                onValueChangeFinished = { onChange(local) },
                valueRange = range,
                steps = steps,
            )
        }
    }
}

/** Accent swatch: circle at rest, morphs into a 9-sided cookie when selected (from PhoneMaterialPlus). */
@Composable
private fun AccentSwatch(option: AccentColorOption, selected: Boolean, onClick: () -> Unit) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, M3ExpressiveMotion.fastSpatial(), label = "ring")
    val shape = if (selected) M3ExpressivePolygons.Cookie9Sided else CircleShape
    Box(
        modifier = Modifier
            .size(52.dp)
            .border(BorderStroke(ring, MaterialTheme.colorScheme.primary), CircleShape)
            .padding(5.dp)
            .clip(shape)
            .background(if (option == AccentColorOption.WALLPAPER) MaterialTheme.colorScheme.primary else Color(option.seedColorArgb))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = option.label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        when {
            selected -> Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            option == AccentColorOption.WALLPAPER -> Icon(
                Icons.Filled.Wallpaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Three-dot primary / secondary / tertiary preview of a palette style. */
@Composable
private fun StylePreview(style: ColorStyleOption) {
    val seed = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val scheme = remember(seed, style, dark) { generateStyledColorScheme(seed, style, dark) }
    Row(
        horizontalArrangement = Arrangement.spacedBy((-6).dp),
        modifier = Modifier
            .clip(CircleShape)
            .background(scheme.surfaceContainerHighest)
            .padding(6.dp),
    ) {
        listOf(scheme.primary, scheme.secondary, scheme.tertiary).forEach {
            Box(
                Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(it),
            )
        }
    }
}

@Composable
private fun AuroraRimGlowRow(
    index: Int,
    count: Int,
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    val glass = LocalGlass.current
    val clamped = value.coerceIn(0f, 1f)
    val pct = (clamped * 100f).roundToInt()
    ExpressiveSegmentedRow(index = index, count = count) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Aurora rim glow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "$pct%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .semantics { contentDescription = "Aurora rim glow $pct percent" }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            if (size.width > 0) onValueChange((offset.x / size.width).coerceIn(0f, 1f))
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            if (size.width > 0) onValueChange((change.position.x / size.width).coerceIn(0f, 1f))
                        }
                    },
                contentAlignment = Alignment.CenterStart,
            ) {
                val trackHeight = 10.dp
                val thumbWidth = 4.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    if (clamped > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(clamped)
                                .height(trackHeight)
                                .clip(CircleShape)
                                .background(auroraAccentBrush(dark = glass.dark)),
                        )
                    }
                }
                val usableWidth = (maxWidth - thumbWidth).coerceAtLeast(0.dp)
                Box(
                    modifier = Modifier
                        .offset { IntOffset((usableWidth * clamped).roundToPx(), 0) }
                        .size(width = thumbWidth, height = 26.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface),
                )
            }
        }
    }
}
