package com.rafyvitto.materialboardplus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.materialboardplus.ui.components.GitHubUpdateDialogHost
import com.rafyvitto.materialboardplus.ui.settings.AboutScreen
import com.rafyvitto.materialboardplus.ui.settings.AppearanceSettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.CorrectionSettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.CreditsScreen
import com.rafyvitto.materialboardplus.ui.settings.FeedbackSettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.KeysSettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.LanguagesSettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.PersonalDictionaryScreen
import com.rafyvitto.materialboardplus.ui.settings.PrivacySettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.Route
import com.rafyvitto.materialboardplus.ui.settings.SettingsScreen
import com.rafyvitto.materialboardplus.ui.settings.SettingsViewModel
import com.rafyvitto.materialboardplus.ui.settings.ThemesSettingsScreen
import com.rafyvitto.materialboardplus.ui.theme.AuroraColors
import com.rafyvitto.materialboardplus.ui.theme.AuroraMath
import com.rafyvitto.materialboardplus.ui.theme.HueBlurBackground
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.LocalHueBackground
import com.rafyvitto.materialboardplus.ui.theme.MaterialBoardTheme
import com.rafyvitto.materialboardplus.ui.theme.PlainDarkBackground
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonColors
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonMath
import com.rafyvitto.materialboardplus.ui.welcome.WelcomeOnboardingScreen
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

/** Settings app: welcome onboarding, Foldate settings hierarchy, personal dictionary, and about screen. */
class MainActivity : ComponentActivity() {

    private val vm: SettingsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settings by vm.settings.collectAsStateWithLifecycle()
            val loadedSettings by vm.repo.current.collectAsStateWithLifecycle()
            var reopenWelcome by rememberSaveable { mutableStateOf(false) }
            val showWelcome = reopenWelcome || (loadedSettings != null && !loadedSettings!!.hasCompletedOnboarding)

            // The keyboard picker is a dialog: re-check the setup state when focus returns.
            val focused = LocalWindowInfo.current.isWindowFocused
            LaunchedEffect(focused) { if (focused) vm.refreshSetup() }

            MaterialBoardTheme(options = settings.theme) {
                val glass = LocalGlass.current
                val appHaze = rememberHazeState()
                val auroraBackdrop = glass.isAurora && LocalHueBackground.current
                val crimsonBackdrop = glass.isRedCrimson && !glass.crimsonOledBlack && LocalHueBackground.current
                val rootBase = when {
                    glass.isRedCrimson && glass.dark && glass.crimsonOledBlack -> androidx.compose.ui.graphics.Color.Black
                    glass.isRedCrimson && glass.dark -> RedCrimsonColors.ObsidianBg
                    glass.isRedCrimson -> RedCrimsonColors.LightSurface
                    glass.isAurora && glass.dark -> AuroraColors.Surface
                    glass.isAurora -> AuroraColors.LightSurface
                    glass.active -> (glass.opaqueScheme ?: MaterialTheme.colorScheme).surface
                    else -> MaterialTheme.colorScheme.surface
                }
                Box(Modifier.fillMaxSize().background(rootBase)) {
                    if (glass.active) {
                        val opaque = glass.opaqueScheme ?: MaterialTheme.colorScheme
                        if (LocalHueBackground.current) {
                            HueBlurBackground(
                                base = opaque.surface,
                                colors = listOf(opaque.primary, opaque.tertiary, opaque.secondary),
                                intensity = if (glass.dark) 0.34f else 0.30f,
                                animated = false,
                                modifier = Modifier.hazeSource(appHaze, zIndex = 0f),
                            )
                        } else {
                            val plain = if (glass.dark) PlainDarkBackground else opaque.surface
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .hazeSource(appHaze, zIndex = 0f)
                                    .background(plain),
                            )
                        }
                    } else if (auroraBackdrop) {
                        HueBlurBackground(
                            base = if (glass.dark) AuroraColors.Surface else AuroraColors.LightSurface,
                            colors = if (glass.dark) {
                                listOf(AuroraColors.Orchid, AuroraColors.Cyan, AuroraColors.Iris)
                            } else {
                                listOf(AuroraColors.LightOrchid, AuroraColors.LightCyan, AuroraColors.LightIris)
                            },
                            intensity = AuroraMath.backdropGlowAlpha(glass.auroraRimGlow, glass.dark),
                            animated = false,
                        )
                    } else if (crimsonBackdrop) {
                        HueBlurBackground(
                            base = if (glass.dark) RedCrimsonColors.ObsidianBg else RedCrimsonColors.LightSurface,
                            colors = listOf(
                                glass.crimsonAccent.primaryColor,
                                glass.crimsonAccent.highlightColor,
                                glass.crimsonAccent.primaryColor.copy(alpha = 0.65f),
                            ),
                            intensity = RedCrimsonMath.backdropGlowAlpha(
                                glow = glass.crimsonRimGlow,
                                dark = glass.dark,
                                oledBlack = glass.crimsonOledBlack,
                            ),
                            animated = false,
                        )
                    }
                    CompositionLocalProvider(LocalGlass provides glass.copy(hazeState = if (glass.active) appHaze else null)) {
                        val focusManager = LocalFocusManager.current
                        val keyboardController = LocalSoftwareKeyboardController.current
                        LaunchedEffect(vm.route, showWelcome) {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        }

                        if (showWelcome) {
                            BackHandler(enabled = reopenWelcome) { reopenWelcome = false }
                            WelcomeOnboardingScreen(
                                vm = vm,
                                onComplete = {
                                    reopenWelcome = false
                                    if (!settings.hasCompletedOnboarding) {
                                        vm.update { setOnboardingCompleted(true) }
                                    }
                                },
                            )
                        } else {
                            BackHandler(enabled = vm.backStack.size > 1) { vm.back() }
                            val depth = vm.backStack.size
                            var lastDepth by remember { mutableIntStateOf(depth) }
                            val forward = depth >= lastDepth
                            SideEffect { lastDepth = depth }
                            AnimatedContent(
                                targetState = vm.route,
                                transitionSpec = {
                                    val spec = tween<IntOffset>(durationMillis = 260, easing = FastOutSlowInEasing)
                                    if (forward) {
                                        slideInHorizontally(spec) { it } togetherWith slideOutHorizontally(spec) { -it }
                                    } else {
                                        slideInHorizontally(spec) { -it } togetherWith slideOutHorizontally(spec) { it }
                                    } using SizeTransform(clip = false)
                                },
                                contentKey = { it },
                                label = "route",
                            ) { route ->
                                when (route) {
                                    Route.HOME -> SettingsScreen(
                                        vm = vm,
                                        onOpenWelcome = { reopenWelcome = true },
                                    )
                                    Route.LANGUAGES -> LanguagesSettingsScreen(vm)
                                    Route.APPEARANCE -> AppearanceSettingsScreen(vm)
                                    Route.THEMES -> ThemesSettingsScreen(vm)
                                    Route.CORRECTION -> CorrectionSettingsScreen(vm)
                                    Route.KEYS -> KeysSettingsScreen(vm)
                                    Route.FEEDBACK -> FeedbackSettingsScreen(vm)
                                    Route.PRIVACY -> PrivacySettingsScreen(vm)
                                    Route.DICTIONARY -> PersonalDictionaryScreen(vm)
                                    Route.ABOUT -> AboutScreen(
                                        onBack = { vm.back() },
                                        onOpenCredits = { vm.navigate(Route.CREDITS) },
                                        onOpenWelcome = { reopenWelcome = true },
                                    )
                                    Route.CREDITS -> CreditsScreen(onBack = { vm.back() })
                                }
                            }
                        }
                        GitHubUpdateDialogHost(enabled = !showWelcome)
                    }
                }
            }
        }
    }
}
