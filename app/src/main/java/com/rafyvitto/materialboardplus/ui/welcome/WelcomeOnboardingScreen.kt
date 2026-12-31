package com.rafyvitto.materialboardplus.ui.welcome

import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.materialboardplus.data.DictionaryRepository
import com.rafyvitto.materialboardplus.data.KeyboardSettings
import com.rafyvitto.materialboardplus.keyboard.LetterLayout
import com.rafyvitto.materialboardplus.ui.settings.SettingsChoicePills
import com.rafyvitto.materialboardplus.ui.settings.SettingsHeroBanner
import com.rafyvitto.materialboardplus.ui.settings.SettingsMenuRow
import com.rafyvitto.materialboardplus.ui.settings.SettingsRowDivider
import com.rafyvitto.materialboardplus.ui.settings.SettingsSearchCatalog
import com.rafyvitto.materialboardplus.ui.settings.SettingsSectionGroup
import com.rafyvitto.materialboardplus.ui.settings.SettingsSegmentedTrack
import com.rafyvitto.materialboardplus.ui.settings.SettingsSelectRow
import com.rafyvitto.materialboardplus.ui.settings.SettingsToggleRow
import com.rafyvitto.materialboardplus.ui.settings.SettingsViewModel
import com.rafyvitto.materialboardplus.ui.theme.DarkThemeOption
import com.rafyvitto.materialboardplus.ui.theme.DesignSystem
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveButton
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonAccent
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonSurfaceMode

enum class WelcomeStep(
    val eyebrow: String,
    val title: String,
    val subtitle: String,
) {
    FEATURE_TOUR(
        eyebrow = "FEATURE TOUR",
        title = "Welcome to MaterialBoard+",
        subtitle = "A private Material 3 Expressive keyboard crafted for fast bilingual typing.",
    ),
    VISUAL_STYLE(
        eyebrow = "APPEARANCE",
        title = "Choose your visual style",
        subtitle = "Pick a design system, theme mode, and keyboard preset. You can change these anytime.",
    ),
    LANGUAGES_LAYOUT(
        eyebrow = "LANGUAGES",
        title = "Languages & layout",
        subtitle = "Type in English and Español together with zero manual switching.",
    ),
    ENABLE_KEYBOARD(
        eyebrow = "GET STARTED",
        title = "Enable & start typing",
        subtitle = "Turn on MaterialBoard+ in Android settings and select it as your keyboard.",
    ),
}

/**
 * Modernized Foldate-inspired Welcome Onboarding flow (ported from LauncherMaterialPlus commit
 * 7b34516b and tailored for MaterialBoard+).
 */
@Composable
fun WelcomeOnboardingScreen(
    vm: SettingsViewModel,
    onComplete: () -> Unit,
) {
    val s by vm.settings.collectAsStateWithLifecycle()
    val cs = MaterialTheme.colorScheme
    val steps = WelcomeStep.entries
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentStep = steps[stepIndex.coerceIn(0, steps.lastIndex)]

    LifecycleResumeEffect(Unit) {
        vm.refreshSetup()
        onPauseOrDispose { }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val isLargeScreen = maxWidth >= 600.dp
        Column(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            // Top bar: monospace step eyebrow + Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(cs.primary),
                    )
                    Text(
                        text = "STEP ${stepIndex + 1} OF ${steps.size} · ${currentStep.eyebrow}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = cs.primary,
                    )
                }

                TextButton(onClick = onComplete) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // 4-Segment Pill Step Progress Track
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                steps.forEachIndexed { idx, _ ->
                    val reached = idx <= stepIndex
                    val pillColor by animateColorAsState(
                        targetValue = if (reached) cs.primary else cs.surfaceContainerHighest,
                        animationSpec = tween(220),
                        label = "WelcomeStepPill_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(pillColor),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = currentStep.title,
                style = MaterialTheme.typography.headlineMedium,
                fontSize = 28.sp,
                lineHeight = 33.sp,
                letterSpacing = (-0.5).sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = currentStep.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant,
            )
            Spacer(Modifier.height(18.dp))

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val slideIn = slideInHorizontally(
                        animationSpec = M3ExpressiveMotion.defaultSpatial(),
                    ) { fullWidth -> if (forward) fullWidth / 4 else -fullWidth / 4 }
                    val slideOut = slideOutHorizontally(
                        animationSpec = M3ExpressiveMotion.fastSpatial(),
                    ) { fullWidth -> if (forward) -fullWidth / 4 else fullWidth / 4 }
                    (slideIn + fadeIn(animationSpec = M3ExpressiveMotion.defaultEffects()))
                        .togetherWith(slideOut + fadeOut(animationSpec = M3ExpressiveMotion.fastEffects()))
                },
                label = "WelcomeStepContent",
                modifier = Modifier.weight(1f),
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    when (step) {
                        WelcomeStep.FEATURE_TOUR -> {
                            WelcomeFeatureShowcaseCard(isLargeScreen = isLargeScreen)
                        }
                        WelcomeStep.VISUAL_STYLE -> {
                            WelcomeVisualStyleStep(vm = vm, s = s)
                        }
                        WelcomeStep.LANGUAGES_LAYOUT -> {
                            WelcomeLanguagesStep(vm = vm, s = s)
                        }
                        WelcomeStep.ENABLE_KEYBOARD -> {
                            WelcomeEnableKeyboardStep(vm = vm)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = cs.outlineVariant.copy(alpha = 0.36f),
                modifier = Modifier.padding(vertical = 12.dp),
            )

            // Bottom navigation bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (stepIndex > 0) {
                    OutlinedButton(
                        onClick = { stepIndex = (stepIndex - 1).coerceAtLeast(0) },
                        shape = CircleShape,
                        modifier = Modifier.height(50.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Back", fontWeight = FontWeight.SemiBold)
                    }
                }

                val isLast = stepIndex == steps.lastIndex
                ExpressiveButton(
                    onClick = {
                        if (isLast) onComplete()
                        else stepIndex = (stepIndex + 1).coerceAtMost(steps.lastIndex)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(
                        text = if (isLast) "Start typing" else "Next",
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = if (isLast) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeVisualStyleStep(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    val heroIcon = when (s.theme.designSystem) {
        DesignSystem.RED_CRIMSON -> Icons.Filled.Whatshot
        DesignSystem.AURORA -> Icons.Filled.AutoAwesome
        DesignSystem.EXPRESSIVE -> Icons.Filled.Palette
        DesignSystem.FROSTED -> Icons.Filled.AcUnit
        DesignSystem.LIQUID -> Icons.Filled.WaterDrop
    }
    val heroBrush = when (s.theme.designSystem) {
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
        DesignSystem.AURORA -> Brush.linearGradient(listOf(Color(0xFF4B287C), Color(0xFF2F3AC0), Color(0xFF106F84)))
        DesignSystem.LIQUID -> Brush.linearGradient(listOf(Color(0xFF1F3878), Color(0xFF17607E), Color(0xFF2A4A8C)))
        DesignSystem.FROSTED -> Brush.linearGradient(listOf(Color(0xFF333952), Color(0xFF243B55), Color(0xFF3D3456)))
        DesignSystem.EXPRESSIVE -> Brush.linearGradient(listOf(cs.primary.copy(alpha = 0.90f), cs.tertiary.copy(alpha = 0.90f)))
    }

    SettingsHeroBanner(
        title = s.theme.designSystem.label,
        subtitle = s.theme.designSystem.description,
        icon = heroIcon,
        brush = heroBrush,
        badgeText = "Preview live",
        iconShape = if (s.theme.designSystem == DesignSystem.AURORA) {
            M3ExpressivePolygons.Cookie12Sided
        } else {
            RoundedCornerShape(15.dp)
        },
    )

    SettingsSectionGroup(title = "Design system") {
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
            Box(modifier = Modifier.padding(16.dp)) {
                SettingsChoicePills(
                    options = RedCrimsonAccent.entries,
                    selected = s.theme.crimsonAccent,
                    label = { it.label },
                    onPick = { accent -> vm.update { setCrimsonAccent(accent) } },
                )
            }
        }
    }

    if (s.theme.designSystem.isRedCrimson) {
        SettingsSectionGroup(title = "Surface mode") {
            Box(modifier = Modifier.padding(16.dp)) {
                SettingsSegmentedTrack(
                    options = RedCrimsonSurfaceMode.entries,
                    selected = s.theme.crimsonSurface,
                    label = { it.label },
                    onPick = { mode -> vm.update { setCrimsonSurface(mode) } },
                )
            }
        }
    } else {
        SettingsSectionGroup(title = "Theme mode") {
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
                    onPick = { mode -> vm.update { setDarkTheme(mode) } },
                )
            }
        }
    }

    SettingsSectionGroup(
        title = "Keyboard preset",
        footer = "Pick \"Material You\" to follow your Design System, or choose a curated theme.",
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            SettingsChoicePills(
                options = KeyboardThemePreset.entries,
                selected = s.theme.keyboardTheme,
                label = { it.label },
                onPick = { preset -> vm.update { setKeyboardTheme(preset) } },
            )
        }
    }
}

@Composable
private fun WelcomeLanguagesStep(vm: SettingsViewModel, s: KeyboardSettings) {
    val cs = MaterialTheme.colorScheme
    SettingsSectionGroup(title = "Active languages") {
        DictionaryRepository.AVAILABLE.forEachIndexed { idx, lang ->
            if (idx > 0) SettingsRowDivider()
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
            subtitle = "Correct and predict in every active language simultaneously",
            icon = Icons.Filled.Translate,
            iconTint = cs.tertiary,
            checked = s.multilingual,
            onCheckedChange = { v -> vm.update { setMultilingual(v) } },
        )
    }

    SettingsSectionGroup(title = "Keyboard layout") {
        LetterLayout.entries.forEachIndexed { idx, layout ->
            if (idx > 0) SettingsRowDivider()
            SettingsSelectRow(
                title = layout.label,
                subtitle = layout.rows.joinToString("  ") { it.take(6) },
                selected = s.layout == layout.key,
                icon = Icons.Filled.Keyboard,
                iconTint = cs.secondary,
                onClick = { vm.update { setLayout(layout.key) } },
            )
        }
    }
}

@Composable
private fun WelcomeEnableKeyboardStep(vm: SettingsViewModel) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val ready = vm.imeEnabled && vm.imeSelected
    var sampleText by rememberSaveable { mutableStateOf("") }

    SettingsHeroBanner(
        title = if (ready) "MaterialBoard+ is ready!" else "Two quick steps",
        subtitle = if (ready) {
            "Your expressive bilingual keyboard is enabled and selected."
        } else {
            "Enable MaterialBoard+ in Android's input settings, then pick it as your keyboard."
        },
        icon = if (ready) Icons.Filled.CheckCircle else Icons.Filled.Keyboard,
        brush = if (ready) {
            Brush.linearGradient(listOf(Color(0xFF156D59), Color(0xFF106F84)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF4B287C), Color(0xFF2F3AC0)))
        },
        badgeText = if (ready) "Active" else "Setup",
    )

    SettingsSectionGroup(title = "Keyboard activation") {
        SettingsMenuRow(
            title = "1. Enable MaterialBoard+",
            subtitle = if (vm.imeEnabled) "Enabled in system keyboard list" else "Tap to open Android keyboard settings",
            icon = if (vm.imeEnabled) Icons.Filled.Check else Icons.Filled.Keyboard,
            iconTint = if (vm.imeEnabled) cs.primary else cs.tertiary,
            value = if (vm.imeEnabled) "Done" else "Open",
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
            subtitle = if (vm.imeSelected) "Selected as your active keyboard" else "Pick MaterialBoard+ from the input switcher",
            icon = if (vm.imeSelected) Icons.Filled.Check else Icons.Filled.TouchApp,
            iconTint = if (vm.imeSelected) cs.primary else cs.secondary,
            value = if (vm.imeSelected) "Active" else if (vm.imeEnabled) "Switch" else null,
            enabled = vm.imeEnabled,
            onClick = {
                context.getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
            },
        )
    }

    SettingsSectionGroup(
        title = "Try it right here",
        footer = "You can replay this guide anytime from About MaterialBoard+.",
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = sampleText,
                onValueChange = { sampleText = it },
                label = { Text("Type a quick message (EN / ES)") },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
