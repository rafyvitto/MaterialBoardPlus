package com.rafyvitto.materialboardplus.ui.settings

import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Gradient
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardCapslock
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.materialboardplus.data.DictionaryRepository
import com.rafyvitto.materialboardplus.data.KeyboardSettings
import com.rafyvitto.materialboardplus.data.SplitKeyboardMode
import com.rafyvitto.materialboardplus.keyboard.LetterLayout
import com.rafyvitto.materialboardplus.ui.components.PageScaffold
import com.rafyvitto.materialboardplus.ui.theme.AccentColorOption
import com.rafyvitto.materialboardplus.ui.theme.ColorStyleOption
import com.rafyvitto.materialboardplus.ui.theme.DarkThemeOption
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonAccent
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonMath
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonSurfaceMode
import com.rafyvitto.materialboardplus.ui.theme.auroraAccentBrush
import com.rafyvitto.materialboardplus.ui.theme.generateStyledColorScheme
import com.rafyvitto.materialboardplus.ui.theme.previewColors
import com.rafyvitto.materialboardplus.ui.theme.redCrimsonAccentBrush
import com.rafyvitto.materialboardplus.ui.theme.resolveBadgeShape
import kotlin.math.roundToInt

/** Searchable metadata for each top-level settings destination (JVM unit-testable). */
enum class SettingsDestination(
    val route: Route,
    val title: String,
    val group: SettingsGroup,
    val keywords: String,
) {
    APPEARANCE(
        route = Route.APPEARANCE,
        title = "Appearance",
        group = SettingsGroup.APPEARANCE,
        keywords = "appearance design system red crimson obsidian oled aurora expressive frosted liquid glass dark light theme accent color style key height scalloped rim glow",
    ),
    THEMES(
        route = Route.THEMES,
        title = "Keyboard themes",
        group = SettingsGroup.APPEARANCE,
        keywords = "themes presets material you classic one ui samsung nothing neumorphism neon minecraft expressive keyboard",
    ),
    LANGUAGES(
        route = Route.LANGUAGES,
        title = "Languages & layout",
        group = SettingsGroup.TYPING,
        keywords = "languages english spanish español multilingual bilingual qwerty layout ñ",
    ),
    CORRECTION(
        route = Route.CORRECTION,
        title = "Text correction",
        group = SettingsGroup.TYPING,
        keywords = "correction autocorrect suggestions next word prediction capitalization double space period backspace undo learn emoji",
    ),
    KEYS(
        route = Route.KEYS,
        title = "Keys & gestures",
        group = SettingsGroup.TYPING,
        keywords = "keys gestures number row hints popup long press delay space bar cursor swipe delete one handed split foldable book crease thumb",
    ),
    FEEDBACK(
        route = Route.FEEDBACK,
        title = "Sound & vibration",
        group = SettingsGroup.TYPING,
        keywords = "sound vibration haptic feedback click audio",
    ),
    PRIVACY(
        route = Route.PRIVACY,
        title = "Clipboard & privacy",
        group = SettingsGroup.SYSTEM,
        keywords = "clipboard history copied text suggestion incognito private offline privacy",
    ),
    DICTIONARY(
        route = Route.DICTIONARY,
        title = "Personal dictionary",
        group = SettingsGroup.SYSTEM,
        keywords = "personal dictionary learned words blocked removed blacklist add word",
    ),
    ABOUT(
        route = Route.ABOUT,
        title = "About MaterialBoard+",
        group = SettingsGroup.SYSTEM,
        keywords = "about version updates github release download welcome guide setup credits ko-fi support license",
    ),
}

enum class SettingsGroup(val title: String) {
    APPEARANCE("Appearance"),
    TYPING("Typing & Input"),
    SYSTEM("System"),
}

object SettingsSearchCatalog {
    fun filter(query: String): List<SettingsDestination> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return SettingsDestination.entries
        return SettingsDestination.entries.filter { dest ->
            dest.title.lowercase().contains(q) || dest.keywords.contains(q)
        }
    }

    fun compactDesignLabel(system: DesignSystem): String = when (system) {
        DesignSystem.RED_CRIMSON -> "Red Crimson"
        DesignSystem.AURORA -> "Aurora"
        DesignSystem.EXPRESSIVE -> "Expressive"
        DesignSystem.FROSTED -> "Frosted"
        DesignSystem.LIQUID -> "Glass"
    }

    fun compactValueFor(dest: SettingsDestination, s: KeyboardSettings, version: String): String = when (dest) {
        SettingsDestination.APPEARANCE -> compactDesignLabel(s.theme.designSystem)
        SettingsDestination.THEMES -> s.theme.keyboardTheme.label
        SettingsDestination.LANGUAGES -> s.languages.joinToString(" · ") { it.uppercase() }
        SettingsDestination.CORRECTION -> when {
            s.autoCorrect -> "Auto-correct"
            s.showSuggestions -> "Suggestions"
            else -> "Off"
        }
        SettingsDestination.KEYS -> when {
            s.numberRow && s.spaceCursor -> "Num + Cursor"
            s.numberRow -> "Number row"
            s.spaceCursor || s.backspaceSwipe -> "Gestures"
            else -> "Defaults"
        }
        SettingsDestination.FEEDBACK -> when {
            s.haptics && s.sound -> "Both"
            s.haptics -> "Haptic"
            s.sound -> "Sound"
            else -> "Off"
        }
        SettingsDestination.PRIVACY -> when {
            s.incognito -> "Incognito"
            s.clipboardHistory -> "History on"
            else -> "Offline"
        }
        SettingsDestination.DICTIONARY -> "Manage"
        SettingsDestination.ABOUT -> "v$version"
    }
}

private fun SettingsDestination.icon(): ImageVector = when (this) {
    SettingsDestination.APPEARANCE -> Icons.Filled.Palette
    SettingsDestination.THEMES -> Icons.Filled.Style
    SettingsDestination.LANGUAGES -> Icons.Filled.Language
    SettingsDestination.CORRECTION -> Icons.Filled.Spellcheck
    SettingsDestination.KEYS -> Icons.Filled.Keyboard
    SettingsDestination.FEEDBACK -> Icons.Filled.Vibration
    SettingsDestination.PRIVACY -> Icons.Filled.PrivacyTip
    SettingsDestination.DICTIONARY -> Icons.AutoMirrored.Filled.MenuBook
    SettingsDestination.ABOUT -> Icons.Filled.Info
}

@Composable
private fun SettingsDestination.iconTint(): Color {
    val cs = MaterialTheme.colorScheme
    return when (this) {
        SettingsDestination.APPEARANCE -> cs.primary
        SettingsDestination.THEMES -> cs.tertiary
        SettingsDestination.LANGUAGES -> cs.primary
        SettingsDestination.CORRECTION -> cs.secondary
        SettingsDestination.KEYS -> cs.tertiary
        SettingsDestination.FEEDBACK -> cs.secondary
        SettingsDestination.PRIVACY -> cs.primary
        SettingsDestination.DICTIONARY -> cs.onSurfaceVariant
        SettingsDestination.ABOUT -> cs.primary
    }
}

@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    onOpenWelcome: () -> Unit = {},
) {
    val context = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        vm.refreshSetup()
        onPauseOrDispose { }
    }

    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "0.1"
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var twoPaneDest by rememberSaveable { mutableStateOf(SettingsDestination.APPEARANCE) }

    PageScaffold(
        title = "MaterialBoard+",
        subtitle = s.theme.designSystem.label,
        onBack = null,
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val isTwoPane = maxWidth >= 680.dp
            if (isTwoPane) {
                Row(modifier = Modifier.fillMaxSize()) {
                    SettingsDashboardColumn(
                        vm = vm,
                        s = s,
                        version = version,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedDestination = twoPaneDest,
                        onSelectDestination = { dest ->
                            twoPaneDest = dest
                            if (dest == SettingsDestination.DICTIONARY) vm.refreshDictionary()
                        },
                        modifier = Modifier
                            .weight(0.40f)
                            .fillMaxHeight()
                            .padding(horizontal = 16.dp),
                    )
                    VerticalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    )
                    Box(
                        modifier = Modifier
                            .weight(0.60f)
                            .fillMaxHeight(),
                    ) {
                        AnimatedContent(
                            targetState = twoPaneDest,
                            transitionSpec = {
                                fadeIn(M3ExpressiveMotion.fastEffects()) togetherWith
                                    fadeOut(M3ExpressiveMotion.fastEffects())
                            },
                            label = "TwoPaneDetail",
                        ) { dest ->
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                when (dest) {
                                    SettingsDestination.APPEARANCE -> AppearanceSettingsContent(
                                        vm = vm,
                                        s = s,
                                        onOpenThemes = { twoPaneDest = SettingsDestination.THEMES },
                                    )
                                    SettingsDestination.THEMES -> ThemesSettingsContent(vm = vm, s = s)
                                    SettingsDestination.LANGUAGES -> LanguagesSettingsContent(vm = vm, s = s)
                                    SettingsDestination.CORRECTION -> CorrectionSettingsContent(
                                        vm = vm,
                                        s = s,
                                        onOpenDictionary = {
                                            vm.refreshDictionary()
                                            twoPaneDest = SettingsDestination.DICTIONARY
                                        },
                                    )
                                    SettingsDestination.KEYS -> KeysSettingsContent(vm = vm, s = s)
                                    SettingsDestination.FEEDBACK -> FeedbackSettingsContent(vm = vm, s = s)
                                    SettingsDestination.PRIVACY -> PrivacySettingsContent(vm = vm, s = s)
                                    SettingsDestination.DICTIONARY -> PersonalDictionaryContent(vm = vm)
                                    SettingsDestination.ABOUT -> AboutContent(
                                        onOpenCredits = { vm.navigate(Route.CREDITS) },
                                        onOpenWelcome = onOpenWelcome,
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }
            } else {
                SettingsDashboardColumn(
                    vm = vm,
                    s = s,
                    version = version,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedDestination = null,
                    onSelectDestination = { dest -> vm.navigate(dest.route) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun SettingsDashboardColumn(
    vm: SettingsViewModel,
    s: KeyboardSettings,
    version: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedDestination: SettingsDestination?,
    onSelectDestination: (SettingsDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val filtered = remember(searchQuery) { SettingsSearchCatalog.filter(searchQuery) }
    var tryText by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(2.dp))

        // Sleek 46dp Foldate pill search bar
        SettingsPillSearchBar(
            query = searchQuery,
            onQueryChange = onSearchQueryChange,
            placeholder = "Search keyboard settings",
        )

        // Setup prompt when keyboard isn't enabled or active yet
        if ((!vm.imeEnabled || !vm.imeSelected) && searchQuery.isBlank()) {
            SettingsSectionGroup(title = "Setup required") {
                SettingsMenuRow(
                    title = "1. Enable MaterialBoard+",
                    subtitle = if (vm.imeEnabled) "Enabled in system settings" else "Turn it on in your keyboard list",
                    icon = if (vm.imeEnabled) Icons.Filled.Check else Icons.Filled.Keyboard,
                    iconTint = if (vm.imeEnabled) cs.primary else cs.error,
                    value = if (vm.imeEnabled) "Done" else "Enable",
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                        )
                    },
                )
                SettingsRowDivider()
                SettingsMenuRow(
                    title = "2. Switch to MaterialBoard+",
                    subtitle = if (vm.imeSelected) "Current active keyboard" else "Pick it as the keyboard you type with",
                    icon = if (vm.imeSelected) Icons.Filled.Check else Icons.Filled.TouchApp,
                    iconTint = if (vm.imeSelected) cs.primary else if (vm.imeEnabled) cs.error else cs.onSurfaceVariant,
                    value = if (vm.imeSelected) "Active" else if (vm.imeEnabled) "Switch" else null,
                    enabled = vm.imeEnabled,
                    onClick = {
                        context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
                    },
                )
            }
        }

        if (searchQuery.isNotBlank()) {
            if (filtered.isEmpty()) {
                SettingsSectionGroup(title = "Results") {
                    Text(
                        text = "No settings match \"$searchQuery\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    )
                }
            } else {
                RenderDestinationGroup(
                    title = "Results",
                    entries = filtered,
                    selected = selectedDestination,
                    s = s,
                    version = version,
                    onSelect = onSelectDestination,
                )
            }
        } else {
            // Try-it-out interactive typing field
            OutlinedTextField(
                value = tryText,
                onValueChange = { tryText = it },
                label = { Text("Try it out (English & Español)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
            )

            SettingsGroup.entries.forEach { group ->
                val entries = remember(group) {
                    SettingsDestination.entries.filter { it.group == group }
                }
                RenderDestinationGroup(
                    title = group.title,
                    entries = entries,
                    selected = selectedDestination,
                    s = s,
                    version = version,
                    onSelect = onSelectDestination,
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun RenderDestinationGroup(
    title: String,
    entries: List<SettingsDestination>,
    selected: SettingsDestination?,
    s: KeyboardSettings,
    version: String,
    onSelect: (SettingsDestination) -> Unit,
) {
    SettingsSectionGroup(title = title) {
        entries.forEachIndexed { idx, dest ->
            val isSelected = dest == selected
            val prevSelected = idx > 0 && entries[idx - 1] == selected
            if (idx > 0 && !isSelected && !prevSelected) {
                SettingsRowDivider(inset = 60.dp)
            }
            SettingsMenuRow(
                title = dest.title,
                icon = dest.icon(),
                value = SettingsSearchCatalog.compactValueFor(dest, s, version),
                iconTint = dest.iconTint(),
                selected = isSelected,
                onClick = { onSelect(dest) },
            )
        }
    }
}

// ---- Submenus ---------------------------------------------------------------------------------

@Composable
fun LanguagesSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Languages & layout", onBack = { vm.back() }) {
        LanguagesSettingsContent(vm = vm, s = s)
    }
}

@Composable
internal fun LanguagesSettingsContent(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(
        title = "Languages",
        footer = "At least one active language must stay enabled.",
    ) {
        val langs = DictionaryRepository.AVAILABLE
        langs.forEachIndexed { i, lang ->
            if (i > 0) SettingsRowDivider()
            val on = lang.code in s.languages
            SettingsToggleRow(
                title = lang.nativeName,
                subtitle = if (s.languages.firstOrNull() == lang.code) "Primary language" else lang.name,
                icon = Icons.Filled.Language,
                iconTint = cs.primary,
                checked = on,
                enabled = !on || s.languages.size > 1,
                onCheckedChange = { checked ->
                    val next = if (checked) s.languages + lang.code else s.languages - lang.code
                    vm.update { setLanguages(next) }
                },
            )
        }
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Multilingual typing",
            subtitle = "Correct and predict in all active languages at once, no manual switching",
            icon = Icons.Filled.Translate,
            iconTint = cs.tertiary,
            checked = s.multilingual,
            onCheckedChange = { v -> vm.update { setMultilingual(v) } },
        )
    }

    SettingsSectionGroup(title = "Keyboard layout") {
        LetterLayout.entries.forEachIndexed { i, l ->
            if (i > 0) SettingsRowDivider()
            val selected = s.layout == l.key
            SettingsSelectRow(
                title = l.label,
                subtitle = l.rows.joinToString("  ") { it.take(6) },
                selected = selected,
                icon = Icons.Filled.Keyboard,
                iconTint = cs.secondary,
                onClick = { vm.update { setLayout(l.key) } },
            )
        }
    }
}

@Composable
fun AppearanceSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Appearance", onBack = { vm.back() }) {
        AppearanceSettingsContent(
            vm = vm,
            s = s,
            onOpenThemes = { vm.navigate(Route.THEMES) },
        )
    }
}

@Composable
internal fun AppearanceSettingsContent(
    vm: SettingsViewModel,
    s: KeyboardSettings,
    onOpenThemes: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val activeHeroIcon = when (s.theme.designSystem) {
        DesignSystem.RED_CRIMSON -> Icons.Filled.Whatshot
        DesignSystem.AURORA -> Icons.Filled.AutoAwesome
        DesignSystem.EXPRESSIVE -> Icons.Filled.Palette
        DesignSystem.FROSTED -> Icons.Filled.AcUnit
        DesignSystem.LIQUID -> Icons.Filled.WaterDrop
    }
    val activeHeroBrush = when (s.theme.designSystem) {
        DesignSystem.RED_CRIMSON -> {
            val accent = s.theme.crimsonAccent.primaryColor
            val highlight = s.theme.crimsonAccent.highlightColor
            Brush.linearGradient(
                listOf(
                    Color(0xFF14070B),
                    lerp(Color(0xFF280914), accent, 0.52f),
                    lerp(accent, highlight, 0.35f),
                ),
            )
        }
        DesignSystem.AURORA -> Brush.linearGradient(
            listOf(Color(0xFF4B287C), Color(0xFF2F3AC0), Color(0xFF106F84)),
        )
        DesignSystem.LIQUID -> Brush.linearGradient(
            listOf(Color(0xFF1F3878), Color(0xFF17607E), Color(0xFF2A4A8C)),
        )
        DesignSystem.FROSTED -> Brush.linearGradient(
            listOf(Color(0xFF333952), Color(0xFF243B55), Color(0xFF3D3456)),
        )
        DesignSystem.EXPRESSIVE -> Brush.linearGradient(
            listOf(cs.primary.copy(alpha = 0.90f), cs.tertiary.copy(alpha = 0.90f)),
        )
    }

    // Signature active-style Hero Banner (Foldate brandBrush pattern)
    SettingsHeroBanner(
        title = s.theme.designSystem.label,
        subtitle = s.theme.designSystem.description,
        icon = activeHeroIcon,
        brush = activeHeroBrush,
        badgeText = "Active style",
        iconShape = if (s.theme.designSystem == DesignSystem.AURORA) {
            M3ExpressivePolygons.Cookie12Sided
        } else {
            RoundedCornerShape(15.dp)
        },
    )

    // Design system grouped card with Foldate wrap pills + style-specific options
    SettingsSectionGroup(
        title = "Design system",
        footer = when (s.theme.designSystem) {
            DesignSystem.RED_CRIMSON ->
                "Red Crimson pairs Obsidian OLED surfaces, crisp 1dp white-crimson rims, and electric accents."
            DesignSystem.AURORA ->
                "Aurora Expressive uses the signature aubergine, orchid, and cyan palette in both dark and light modes."
            else ->
                "Applies to the keyboard canvas, key surfaces, suggestion strip, and settings chrome."
        },
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            SettingsChoicePills(
                options = DesignSystem.entries,
                selected = s.theme.designSystem,
                label = { SettingsSearchCatalog.compactDesignLabel(it) },
                onPick = { system -> vm.update { setDesignSystem(system) } },
            )
        }

        if (s.theme.designSystem.isRedCrimson) {
            SettingsRowDivider(inset = 16.dp)
            CrimsonRimGlowControl(
                value = s.theme.crimsonRimGlow,
                accent = s.theme.crimsonAccent,
                onValueChange = { v -> vm.update { setCrimsonRimGlow(v) } },
            )
            SettingsRowDivider(inset = 16.dp)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Accent preset",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurface,
                )
                SettingsChoicePills(
                    options = RedCrimsonAccent.entries,
                    selected = s.theme.crimsonAccent,
                    label = { it.label },
                    onPick = { preset -> vm.update { setCrimsonAccent(preset) } },
                )
            }
            SettingsRowDivider(inset = 16.dp)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Surface mode",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = cs.onSurface,
                )
                SettingsSegmentedTrack(
                    options = RedCrimsonSurfaceMode.entries,
                    selected = s.theme.crimsonSurface,
                    label = { it.label },
                    onPick = { mode -> vm.update { setCrimsonSurface(mode) } },
                )
            }
            if (s.theme.crimsonSurface != RedCrimsonSurfaceMode.OLED_BLACK) {
                SettingsRowDivider()
                SettingsToggleRow(
                    title = "Ambient crimson glow",
                    subtitle = "Subtle crimson ambient halo over the obsidian canvas",
                    icon = Icons.Filled.Gradient,
                    iconTint = cs.primary,
                    checked = s.theme.hueBackdrop,
                    onCheckedChange = { v -> vm.update { setHueBackdrop(v) } },
                )
            }
        } else if (s.theme.designSystem.isAurora) {
            SettingsRowDivider(inset = 16.dp)
            AuroraRimGlowControl(
                value = s.theme.auroraRimGlow,
                onValueChange = { v -> vm.update { setAuroraRimGlow(v) } },
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Scalloped M3E badges",
                subtitle = "Use scalloped Cookie medallions in Settings & About",
                icon = Icons.Filled.AutoAwesome,
                iconTint = cs.tertiary,
                checked = s.theme.scallopedBadges,
                onCheckedChange = { v -> vm.update { setScallopedBadges(v) } },
            )
            SettingsRowDivider()
            SettingsToggleRow(
                title = "Aurora backdrop glow",
                subtitle = "Subtle orchid-cyan ambient glow over the velvet plum canvas",
                icon = Icons.Filled.Gradient,
                iconTint = cs.primary,
                checked = s.theme.hueBackdrop,
                onCheckedChange = { v -> vm.update { setHueBackdrop(v) } },
            )
        } else if (s.theme.designSystem.isGlass) {
            SettingsRowDivider(inset = 16.dp)
            SettingsToggleRow(
                title = "Colour hue background",
                subtitle = "Soft accent-colour glow behind glass surfaces and keys",
                icon = Icons.Filled.Gradient,
                iconTint = cs.primary,
                checked = s.theme.hueBackdrop,
                onCheckedChange = { v -> vm.update { setHueBackdrop(v) } },
            )
        }
    }

    // Light / Dark / System raised segmented track + Keyboard theme presets shortcut
    val showDarkTrack = !s.theme.designSystem.isRedCrimson || s.theme.crimsonSurface == RedCrimsonSurfaceMode.SYSTEM
    SettingsSectionGroup(title = "Theme") {
        if (showDarkTrack) {
            Box(modifier = Modifier.padding(16.dp)) {
                SettingsSegmentedTrack(
                    options = DarkThemeOption.entries,
                    selected = s.theme.darkTheme,
                    label = {
                        when (it) {
                            DarkThemeOption.SYSTEM -> "System"
                            DarkThemeOption.DARK -> "Dark"
                            DarkThemeOption.LIGHT -> "Light"
                        }
                    },
                    onPick = { v -> vm.update { setDarkTheme(v) } },
                )
            }
            SettingsRowDivider(inset = 16.dp)
        }
        SettingsMenuRow(
            title = "Keyboard themes",
            subtitle = "Expressive-Keyboard visual presets",
            icon = Icons.Filled.Style,
            iconTint = cs.tertiary,
            value = s.theme.keyboardTheme.label,
            onClick = onOpenThemes,
        )
    }

    // Accent & Color style (for Expressive / Frosted / Liquid)
    if (!s.theme.designSystem.isAurora && !s.theme.designSystem.isRedCrimson) {
        SettingsSectionGroup(
            title = "Colors",
            footer = "Accent: ${s.theme.accent.label}",
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                AccentColorOption.entries.forEach { option ->
                    AccentSwatch(option, selected = s.theme.accent == option) {
                        vm.update { setAccent(option) }
                    }
                }
            }
            SettingsRowDivider(inset = 16.dp)
            ColorStyleOption.entries.forEachIndexed { i, style ->
                if (i > 0) SettingsRowDivider(inset = 64.dp)
                SettingsSelectRow(
                    title = style.label,
                    subtitle = style.description,
                    selected = s.theme.colorStyle == style,
                    leading = { StylePreview(style) },
                    onClick = { vm.update { setColorStyle(style) } },
                )
            }
        }
    }

    // Key style & Key height
    SettingsSectionGroup(title = "Keys") {
        KeyStyleOption.entries.forEachIndexed { i, style ->
            if (i > 0) SettingsRowDivider()
            SettingsSelectRow(
                title = style.label,
                subtitle = style.description,
                selected = s.theme.keyStyle == style,
                icon = Icons.Filled.Keyboard,
                iconTint = cs.primary,
                onClick = { vm.update { setKeyStyle(style) } },
            )
        }
        SettingsRowDivider(inset = 16.dp)
        var draftScale by remember(s.keyHeightScale) { mutableFloatStateOf(s.keyHeightScale) }
        SettingsSliderRow(
            title = "Key height",
            valueLabel = "${(draftScale * 100).roundToInt()}%",
            value = draftScale,
            range = 0.8f..1.4f,
            steps = 11,
            icon = Icons.Filled.FormatSize,
            iconTint = cs.secondary,
            onValueChange = { draftScale = it },
            onValueChangeFinished = { vm.update { setKeyHeightScale(draftScale) } },
        )
    }
}

@Composable
fun ThemesSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Keyboard themes", onBack = { vm.back() }) {
        ThemesSettingsContent(vm = vm, s = s)
    }
}

@Composable
internal fun ThemesSettingsContent(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    val dark = cs.surface.luminance() < 0.5f

    SettingsSectionGroup(
        title = "Keyboard presets",
        footer = "Presets apply directly to the keyboard. Pick \"Material You\" to follow your active Design System & accent color. Liquid Glass is available under Appearance.",
    ) {
        KeyboardThemePreset.entries.forEachIndexed { i, preset ->
            if (i > 0) SettingsRowDivider(inset = 86.dp)
            val selected = s.theme.keyboardTheme == preset
            val preview = preset.previewColors(
                dark = dark,
                fallbackBg = cs.surfaceContainer,
                fallbackKey = cs.surfaceContainerHighest,
                fallbackFunc = cs.secondaryContainer,
                fallbackAction = cs.primary,
            )
            SettingsSelectRow(
                title = preset.label,
                subtitle = preset.description,
                selected = selected,
                leading = { ThemePreviewSwatch(preview) },
                onClick = { vm.update { setKeyboardTheme(preset) } },
            )
        }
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
        CorrectionSettingsContent(
            vm = vm,
            s = s,
            onOpenDictionary = { vm.navigate(Route.DICTIONARY) },
        )
    }
}

@Composable
internal fun CorrectionSettingsContent(
    vm: SettingsViewModel,
    s: KeyboardSettings,
    onOpenDictionary: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(title = "Typing & suggestions") {
        SettingsToggleRow(
            title = "Auto-correction",
            subtitle = "Fix typos when you press space or punctuation",
            icon = Icons.Filled.Spellcheck,
            iconTint = cs.primary,
            checked = s.autoCorrect,
            onCheckedChange = { v -> vm.update { setAutoCorrect(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Show suggestions",
            subtitle = "Word suggestions above the keys",
            icon = Icons.Filled.Lightbulb,
            iconTint = cs.secondary,
            checked = s.showSuggestions,
            onCheckedChange = { v -> vm.update { setShowSuggestions(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Next-word suggestions",
            subtitle = "Predict the next word from what you usually type",
            icon = Icons.AutoMirrored.Filled.ShortText,
            iconTint = cs.tertiary,
            checked = s.nextWordPrediction,
            onCheckedChange = { v -> vm.update { setNextWordPrediction(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Auto-capitalization",
            subtitle = "Capitalize the first word of each sentence",
            icon = Icons.Filled.KeyboardCapslock,
            iconTint = cs.primary,
            checked = s.autoCapitalize,
            onCheckedChange = { v -> vm.update { setAutoCapitalize(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Double-space period",
            subtitle = "Tap space twice to insert a period and a space",
            icon = Icons.Filled.SpaceBar,
            iconTint = cs.secondary,
            checked = s.doubleSpacePeriod,
            onCheckedChange = { v -> vm.update { setDoubleSpacePeriod(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Undo auto-correction with backspace",
            subtitle = "Backspace right after a correction restores what you typed",
            icon = Icons.AutoMirrored.Filled.Undo,
            iconTint = cs.tertiary,
            checked = s.backspaceRevertsCorrection,
            onCheckedChange = { v -> vm.update { setBackspaceRevertsCorrection(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Learn new words",
            subtitle = "Remember words you type, on this device only",
            icon = Icons.Filled.Psychology,
            iconTint = cs.primary,
            checked = s.learnNewWords,
            onCheckedChange = { v -> vm.update { setLearnNewWords(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Emoji suggestions",
            subtitle = "Suggest emojis for words like \"love\" or \"fiesta\"",
            icon = Icons.Filled.EmojiEmotions,
            iconTint = cs.secondary,
            checked = s.emojiSuggestions,
            onCheckedChange = { v -> vm.update { setEmojiSuggestions(v) } },
        )
    }

    SettingsSectionGroup(title = "Dictionary") {
        SettingsMenuRow(
            title = "Personal dictionary",
            subtitle = "Learned words and words removed from suggestions",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            iconTint = cs.primary,
            onClick = onOpenDictionary,
        )
    }
}

@Composable
fun KeysSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Keys & gestures", onBack = { vm.back() }) {
        KeysSettingsContent(vm = vm, s = s)
    }
}

@Composable
internal fun KeysSettingsContent(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(title = "Keys") {
        SettingsToggleRow(
            title = "Number row",
            subtitle = "Always show a row of numbers",
            icon = Icons.Filled.Pin,
            iconTint = cs.primary,
            checked = s.numberRow,
            onCheckedChange = { v -> vm.update { setNumberRow(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Long-press hints",
            subtitle = "Show numbers on the top row keys",
            icon = Icons.Filled.AutoFixHigh,
            iconTint = cs.secondary,
            checked = s.showKeyHints,
            onCheckedChange = { v -> vm.update { setShowKeyHints(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Popup on key press",
            subtitle = "Show an enlarged key while pressing",
            icon = Icons.Filled.Visibility,
            iconTint = cs.tertiary,
            checked = s.keyPopup,
            onCheckedChange = { v -> vm.update { setKeyPopup(v) } },
        )
        SettingsRowDivider(inset = 16.dp)
        var draftDelay by remember(s.longPressDelayMs) { mutableFloatStateOf(s.longPressDelayMs.toFloat()) }
        SettingsSliderRow(
            title = "Long-press delay",
            valueLabel = "${draftDelay.roundToInt()} ms",
            value = draftDelay,
            range = 150f..700f,
            steps = 10,
            icon = Icons.Filled.TouchApp,
            iconTint = cs.primary,
            onValueChange = { draftDelay = it },
            onValueChangeFinished = { vm.update { setLongPressDelay(draftDelay.roundToInt()) } },
        )
    }

    SettingsSectionGroup(title = "Gestures") {
        SettingsToggleRow(
            title = "Space bar cursor control",
            subtitle = "Slide on the space bar to move the cursor",
            icon = Icons.Filled.SpaceBar,
            iconTint = cs.primary,
            checked = s.spaceCursor,
            onCheckedChange = { v -> vm.update { setSpaceCursor(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Swipe to delete words",
            subtitle = "Slide left from backspace to select and delete words",
            icon = Icons.AutoMirrored.Filled.Backspace,
            iconTint = cs.tertiary,
            checked = s.backspaceSwipe,
            onCheckedChange = { v -> vm.update { setBackspaceSwipe(v) } },
        )
    }

    SettingsSectionGroup(
        title = "Foldable & split keyboard",
        footer = "Automatically splits letter and symbol rows across the crease on unfolded book-style foldables, with a thumb spacebar on each half.",
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            SettingsSegmentedTrack(
                options = SplitKeyboardMode.entries,
                selected = s.splitKeyboard,
                label = { it.label },
                onPick = { mode -> vm.update { setSplitKeyboard(mode) } },
            )
        }
    }
}

@Composable
fun FeedbackSettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Sound & vibration", onBack = { vm.back() }) {
        FeedbackSettingsContent(vm = vm, s = s)
    }
}

@Composable
internal fun FeedbackSettingsContent(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(title = "Key feedback") {
        SettingsToggleRow(
            title = "Haptic feedback",
            subtitle = "Vibrate on key press",
            icon = Icons.Filled.Vibration,
            iconTint = cs.primary,
            checked = s.haptics,
            onCheckedChange = { v -> vm.update { setHaptics(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Sound on key press",
            subtitle = "Uses the system keyboard click sounds",
            icon = Icons.AutoMirrored.Filled.VolumeUp,
            iconTint = cs.secondary,
            checked = s.sound,
            onCheckedChange = { v -> vm.update { setSound(v) } },
        )
    }
}

@Composable
fun PrivacySettingsScreen(vm: SettingsViewModel) {
    val s by vm.settings.collectAsStateWithLifecycle()
    SettingsPage(title = "Clipboard & privacy", onBack = { vm.back() }) {
        PrivacySettingsContent(vm = vm, s = s)
    }
}

@Composable
internal fun PrivacySettingsContent(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(
        title = "Clipboard & privacy",
        footer = "Everything you type, learn, and copy stays on this device. Internet access is used only to check GitHub for app updates and download new releases when you choose.",
    ) {
        SettingsToggleRow(
            title = "Clipboard history",
            subtitle = "Keep copied text for an hour (pinned items stay). Sensitive text is never saved",
            icon = Icons.Filled.ContentPaste,
            iconTint = cs.primary,
            checked = s.clipboardHistory,
            onCheckedChange = { v -> vm.update { setClipboardHistory(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Suggest recently copied text",
            subtitle = "Show what you just copied above the keys",
            icon = Icons.Filled.ContentPaste,
            iconTint = cs.secondary,
            checked = s.clipboardSuggestion,
            onCheckedChange = { v -> vm.update { setClipboardSuggestion(v) } },
        )
        SettingsRowDivider()
        SettingsToggleRow(
            title = "Incognito mode",
            subtitle = "Don't learn words or save clipboard items. Always on in private fields",
            icon = Icons.Filled.VisibilityOff,
            iconTint = cs.tertiary,
            checked = s.incognito,
            onCheckedChange = { v -> vm.update { setIncognito(v) } },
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
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            content = content,
        )
    }
}

@Composable
private fun AccentSwatch(option: AccentColorOption, selected: Boolean, onClick: () -> Unit) {
    val ring by animateDpAsState(if (selected) 3.dp else 0.dp, label = "swatchRing")
    val glass = LocalGlass.current
    val shape = resolveBadgeShape(glass, M3ExpressivePolygons.Cookie9Sided)
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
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
private fun CrimsonRimGlowControl(
    value: Float,
    accent: RedCrimsonAccent,
    onValueChange: (Float) -> Unit,
) {
    val clamped = RedCrimsonMath.clampRimGlow(value)
    val fraction = (clamped / 1.2f).coerceIn(0f, 1f)
    val pct = (clamped * 100f).roundToInt()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Crimson rim glow",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                "$pct%",
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .semantics { contentDescription = "Crimson rim glow $pct percent" }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (size.width > 0) onValueChange(((offset.x / size.width) * 1.2f).coerceIn(0f, 1.2f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        if (size.width > 0) onValueChange(((change.position.x / size.width) * 1.2f).coerceIn(0f, 1.2f))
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
                if (fraction > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(trackHeight)
                            .clip(CircleShape)
                            .background(redCrimsonAccentBrush(accent = accent)),
                    )
                }
            }
            val usableWidth = (maxWidth - thumbWidth).coerceAtLeast(0.dp)
            Box(
                modifier = Modifier
                    .offset { IntOffset((usableWidth * fraction).roundToPx(), 0) }
                    .size(width = thumbWidth, height = 26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface),
            )
        }
    }
}

@Composable
private fun AuroraRimGlowControl(
    value: Float,
    onValueChange: (Float) -> Unit,
) {
    val glass = LocalGlass.current
    val clamped = value.coerceIn(0f, 1f)
    val pct = (clamped * 100f).roundToInt()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Aurora rim glow",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Text(
                "$pct%",
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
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
