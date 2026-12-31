package com.rafyvitto.materialboardplus.ui.welcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.materialboardplus.ui.settings.rememberReducedMotion
import com.rafyvitto.materialboardplus.ui.theme.AuroraColors
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveHeroBadge
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressivePolygons
import com.rafyvitto.materialboardplus.ui.theme.RedCrimsonColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Studio-grade interactive feature showcase for MaterialBoard+ (ported from LauncherMaterialPlus
 * commit 7b34516b and tailored to keyboard features).
 */
enum class WelcomeShowcaseFeatureId {
    DESIGN_SYSTEMS,
    THEME_PRESETS,
    BILINGUAL_TYPING,
    GESTURES_ONE_HANDED,
    INCOGNITO_PRIVACY,
    M3_EXPRESSIVE,
}

@Immutable
data class WelcomeShowcaseFeature(
    val id: WelcomeShowcaseFeatureId,
    val chipLabel: String,
    val eyebrow: String,
    val title: String,
    val description: String,
    val badgeIcon: ImageVector,
    val badgeShape: Shape,
    val highlights: List<String>,
)

/** Pure-Kotlin feature catalog (JVM unit-testable). */
object WelcomeFeatureShowcaseCatalog {
    fun buildFeatures(): List<WelcomeShowcaseFeature> = listOf(
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.DESIGN_SYSTEMS,
            chipLabel = "Design Systems",
            eyebrow = "LIVE STYLE ENGINE",
            title = "Red Crimson, Aurora & Glass",
            description = "Switch instantly between Obsidian Red Crimson rims, Aurora Expressive orchid-cyan, milky M3 Frosted acrylic, and refractive Liquid Glass.",
            badgeIcon = Icons.Filled.BlurOn,
            badgeShape = M3ExpressivePolygons.Cookie12Sided,
            highlights = listOf("Red Crimson OLED", "Aurora Rims", "Frosted & Liquid Glass"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.THEME_PRESETS,
            chipLabel = "Themes",
            eyebrow = "KEYBOARD PRESETS",
            title = "8 Expressive Keyboard Themes",
            description = "Pair Material You with curated presets—Neon glow, Nothing monochrome, One UI, Classic, Neumorphism, and blocky Minecraft.",
            badgeIcon = Icons.Filled.Style,
            badgeShape = M3ExpressivePolygons.Sunny,
            highlights = listOf("Material You", "Neon & Nothing", "Minecraft & One UI"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.BILINGUAL_TYPING,
            chipLabel = "EN + ES",
            eyebrow = "SEAMLESS MULTILINGUAL",
            title = "English & Español Together",
            description = "Type freely in both languages with zero manual switching, on-device typo correction, next-word predictions, and emoji chips.",
            badgeIcon = Icons.Filled.Translate,
            badgeShape = M3ExpressivePolygons.Clover4Leaf,
            highlights = listOf("Simultaneous EN+ES", "Emoji Chips", "Backspace Undo"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.GESTURES_ONE_HANDED,
            chipLabel = "Gestures",
            eyebrow = "ERGONOMIC CONTROL",
            title = "Space Cursor & One-Handed",
            description = "Glide across the space bar to place the cursor, swipe left from backspace to delete words, and dock left or right for one-handed reach.",
            badgeIcon = Icons.Filled.SpaceBar,
            badgeShape = M3ExpressivePolygons.Cookie9Sided,
            highlights = listOf("Space Bar Cursor", "Swipe Delete", "Left/Right Dock"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.INCOGNITO_PRIVACY,
            chipLabel = "Privacy",
            eyebrow = "ON-DEVICE BY DESIGN",
            title = "Incognito & Local Clipboard",
            description = "All typing, learned words, and clipboard history stay on your device. Tap the Incognito eye anytime to pause learning immediately.",
            badgeIcon = Icons.Filled.PrivacyTip,
            badgeShape = M3ExpressivePolygons.Cookie7Sided,
            highlights = listOf("100% Local Typing", "One-Tap Incognito", "Pinned Clips"),
        ),
        WelcomeShowcaseFeature(
            id = WelcomeShowcaseFeatureId.M3_EXPRESSIVE,
            chipLabel = "M3 Expressive",
            eyebrow = "MATERIAL 3 1.5.0",
            title = "Expressive Motion & Controls",
            description = "Canonical 6-spring physics, scalloped RoundedPolygon badges, raised segmented tracks, and tactile pill keys.",
            badgeIcon = Icons.Filled.AutoAwesome,
            badgeShape = M3ExpressivePolygons.SoftBurst,
            highlights = listOf("6-Spring Physics", "Scalloped Badges", "Pill Keys"),
        ),
    )
}

/**
 * Interactive Foldate-inspired studio showcase card embedded in [WelcomeOnboardingScreen].
 * Renders realistic mini-keyboard animations on a quiet obsidian stage, supports swipe & pill
 * jumps, and respects reduced-motion preferences.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WelcomeFeatureShowcaseCard(
    modifier: Modifier = Modifier,
    isLargeScreen: Boolean = false,
) {
    val features = remember { WelcomeFeatureShowcaseCatalog.buildFeatures() }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { features.size })
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    var autoPlay by remember(reducedMotion) { mutableStateOf(!reducedMotion) }

    val masterPhase = if (reducedMotion) {
        0.32f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "WelcomeStudioClock")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "WelcomeStudioPhase",
        ).value
    }

    val spatialSlowSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.slowSpatialSpec()
    val spatialDefaultSpec = if (reducedMotion) snap<Float>() else MaterialTheme.motionScheme.defaultSpatialSpec()
    val effectsSpec = MaterialTheme.motionScheme.fastEffectsSpec<Color>()
    val contentFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    LaunchedEffect(reducedMotion, autoPlay, pagerState.currentPage, pagerState.isScrollInProgress, features.size) {
        if (reducedMotion || !autoPlay || pagerState.isScrollInProgress) return@LaunchedEffect
        delay(5600L)
        if (!pagerState.isScrollInProgress && autoPlay) {
            val next = (pagerState.currentPage + 1) % features.size
            pagerState.animateScrollToPage(next, animationSpec = spatialSlowSpec)
        }
    }

    val cs = MaterialTheme.colorScheme
    val activeFeature = features[pagerState.currentPage]

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.42f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar: Foldate crisp pill tabs + pause/play toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    features.forEachIndexed { idx, feature ->
                        val isSelected = pagerState.currentPage == idx
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) cs.primary else cs.surfaceContainerHigh,
                            animationSpec = effectsSpec,
                            label = "StudioPillBg_$idx",
                        )
                        val pillFg by animateColorAsState(
                            targetValue = if (isSelected) cs.onPrimary else cs.onSurfaceVariant,
                            animationSpec = effectsSpec,
                            label = "StudioPillFg_$idx",
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .semantics { selected = isSelected }
                                .clickable(
                                    role = Role.Tab,
                                    onClick = {
                                        autoPlay = false
                                        scope.launch {
                                            pagerState.animateScrollToPage(idx, animationSpec = spatialDefaultSpec)
                                        }
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = pillBg,
                                contentColor = pillFg,
                            ) {
                                Text(
                                    text = feature.chipLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = { if (!reducedMotion) autoPlay = !autoPlay },
                    enabled = !reducedMotion,
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(cs.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (autoPlay && !reducedMotion) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (autoPlay && !reducedMotion) "Pause showcase" else "Play showcase",
                            tint = if (!reducedMotion) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Quiet Obsidian Studio Stage
            val stageHeight = if (isLargeScreen) 232.dp else 208.dp
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeight)
                    .semantics {
                        customActions = listOf(
                            CustomAccessibilityAction("Next feature") {
                                autoPlay = false
                                val next = (pagerState.currentPage + 1) % features.size
                                scope.launch { pagerState.animateScrollToPage(next) }
                                true
                            },
                            CustomAccessibilityAction("Previous feature") {
                                autoPlay = false
                                val prev = (pagerState.currentPage - 1 + features.size) % features.size
                                scope.launch { pagerState.animateScrollToPage(prev) }
                                true
                            },
                        )
                    },
            ) { page ->
                val feature = features[page]
                StudioStageFrame(accentPrimary = cs.primary, accentTertiary = cs.tertiary) {
                    ShowcaseVisualStage(
                        featureId = feature.id,
                        masterPhase = masterPhase,
                    )
                }
            }

            // Clean Feature Caption + Highlight Pills
            AnimatedContent(
                targetState = activeFeature,
                transitionSpec = { fadeIn(contentFadeSpec) togetherWith fadeOut(contentFadeSpec) },
                label = "WelcomeStudioCaption",
            ) { feature ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ExpressiveHeroBadge(
                            icon = feature.badgeIcon,
                            size = 44.dp,
                            iconSize = 21.dp,
                            shape = feature.badgeShape,
                            containerColor = cs.primary.copy(alpha = 0.16f),
                            contentColor = cs.primary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = feature.eyebrow,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = cs.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                            )
                            Text(
                                text = feature.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Text(
                        text = feature.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        lineHeight = 19.sp,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        feature.highlights.forEach { tag ->
                            Surface(
                                shape = CircleShape,
                                color = cs.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom animated pill pager indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                features.forEachIndexed { idx, _ ->
                    val selected = pagerState.currentPage == idx
                    val dotWidth by animateDpAsState(
                        targetValue = if (selected) 24.dp else 7.dp,
                        animationSpec = if (reducedMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "StudioDot_$idx",
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) cs.primary else cs.outlineVariant,
                        animationSpec = effectsSpec,
                        label = "StudioDotColor_$idx",
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(7.dp)
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(dotColor)
                            .clickable {
                                autoPlay = false
                                scope.launch {
                                    pagerState.animateScrollToPage(idx, animationSpec = spatialDefaultSpec)
                                }
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioStageFrame(
    accentPrimary: Color,
    accentTertiary: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0E1019), Color(0xFF131626), Color(0xFF0B0E18)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentPrimary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.20f, size.height * 0.22f),
                    radius = size.minDimension * 0.85f,
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentTertiary.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.84f, size.height * 0.82f),
                    radius = size.minDimension * 0.80f,
                ),
            )
        }
        content()
    }
}

@Composable
private fun ShowcaseVisualStage(
    featureId: WelcomeShowcaseFeatureId,
    masterPhase: Float,
) {
    when (featureId) {
        WelcomeShowcaseFeatureId.DESIGN_SYSTEMS -> DesignSystemsStage(masterPhase)
        WelcomeShowcaseFeatureId.THEME_PRESETS -> ThemePresetsStage(masterPhase)
        WelcomeShowcaseFeatureId.BILINGUAL_TYPING -> BilingualTypingStage(masterPhase)
        WelcomeShowcaseFeatureId.GESTURES_ONE_HANDED -> GesturesOneHandedStage(masterPhase)
        WelcomeShowcaseFeatureId.INCOGNITO_PRIVACY -> IncognitoPrivacyStage(masterPhase)
        WelcomeShowcaseFeatureId.M3_EXPRESSIVE -> M3ExpressiveStage(masterPhase)
    }
}

@Composable
private fun StageBadgePill(
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.52f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.94f),
            )
        }
    }
}

private fun smoothStep(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

/** Shared vector mini-keyboard drawer for studio stages. */
private fun DrawScope.drawMiniKeyboard(
    origin: Offset,
    width: Float,
    height: Float,
    boardBg: Color,
    keyBg: Color,
    fnBg: Color,
    actionBg: Color,
    rimBrush: Brush? = null,
    keyBorder: Color? = null,
    cornerRadius: Float = 7f,
    highlightKeyIndex: Int = -1,
    spaceThumbFraction: Float? = null,
    pillKeys: Boolean = false,
) {
    val boardCorner = 18f
    drawRoundRect(
        color = boardBg,
        topLeft = origin,
        size = Size(width, height),
        cornerRadius = CornerRadius(boardCorner, boardCorner),
    )
    if (rimBrush != null) {
        drawRoundRect(
            brush = rimBrush,
            topLeft = origin,
            size = Size(width, height),
            cornerRadius = CornerRadius(boardCorner, boardCorner),
            style = Stroke(width = 2.2f),
        )
    }

    val padX = width * 0.045f
    val padY = height * 0.10f
    val innerW = width - padX * 2f
    val innerH = height - padY * 2f
    val rowGap = height * 0.06f
    val rowH = (innerH - rowGap * 3f) / 4f
    val keyGap = width * 0.016f
    val r = if (pillKeys) rowH * 0.5f else cornerRadius

    // Row 0 (10 keys) & Row 1 (9 keys) & Row 2 (Shift + 7 + Backspace)
    val rowCounts = listOf(10, 9, 9)
    var flatIdx = 0
    rowCounts.forEachIndexed { rowIdx, count ->
        val y = origin.y + padY + rowIdx * (rowH + rowGap)
        val inset = if (rowIdx == 1) innerW * 0.045f else 0f
        val rowW = innerW - inset * 2f
        val keyW = (rowW - keyGap * (count - 1)) / count
        repeat(count) { col ->
            val x = origin.x + padX + inset + col * (keyW + keyGap)
            val isEdgeFn = rowIdx == 2 && (col == 0 || col == count - 1)
            val isHit = flatIdx == highlightKeyIndex
            val fill = when {
                isHit -> actionBg
                isEdgeFn -> fnBg
                else -> keyBg
            }
            drawRoundRect(
                color = fill,
                topLeft = Offset(x, y),
                size = Size(keyW, rowH),
                cornerRadius = CornerRadius(r, r),
            )
            if (keyBorder != null) {
                drawRoundRect(
                    color = keyBorder,
                    topLeft = Offset(x, y),
                    size = Size(keyW, rowH),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.2f),
                )
            }
            flatIdx++
        }
    }

    // Bottom row: ?123 | comma | Spacebar | period | Enter
    val bottomY = origin.y + padY + 3 * (rowH + rowGap)
    val segments = listOf(0.16f to fnBg, 0.10f to fnBg, 0.44f to keyBg, 0.10f to fnBg, 0.20f to actionBg)
    val totalGap = keyGap * (segments.size - 1)
    val usableW = innerW - totalGap
    var curX = origin.x + padX
    segments.forEachIndexed { idx, (weight, color) ->
        val segW = usableW * weight
        val segR = if (idx == 4 || pillKeys) rowH * 0.5f else r
        drawRoundRect(
            color = color,
            topLeft = Offset(curX, bottomY),
            size = Size(segW, rowH),
            cornerRadius = CornerRadius(segR, segR),
        )
        if (keyBorder != null) {
            drawRoundRect(
                color = keyBorder,
                topLeft = Offset(curX, bottomY),
                size = Size(segW, rowH),
                cornerRadius = CornerRadius(segR, segR),
                style = Stroke(width = 1.2f),
            )
        }
        if (idx == 2 && spaceThumbFraction != null) {
            val thumbX = curX + segW * (0.18f + 0.64f * spaceThumbFraction)
            val thumbY = bottomY + rowH * 0.5f
            drawCircle(
                color = actionBg.copy(alpha = 0.35f),
                radius = rowH * 0.85f,
                center = Offset(thumbX, thumbY),
            )
            drawCircle(
                color = Color.White,
                radius = rowH * 0.34f,
                center = Offset(thumbX, thumbY),
            )
        }
        curX += segW + keyGap
    }
}

/** Scene 1: Smooth cross-morph between Red Crimson, Aurora Expressive, M3 Frosted, and Liquid Glass. */
@Composable
private fun DesignSystemsStage(masterPhase: Float) {
    val seg = (masterPhase * 4f).toInt().coerceIn(0, 3)
    val local = smoothStep((masterPhase * 4f) - seg)
    val label = when (seg) {
        0 -> "RED CRIMSON OLED"
        1 -> "AURORA EXPRESSIVE"
        2 -> "M3 FROSTED ACRYLIC"
        else -> "LIQUID GLASS"
    }
    val badgeAccent = when (seg) {
        0 -> RedCrimsonColors.Crimson
        1 -> AuroraColors.Cyan
        2 -> Color(0xFFB8C7FF)
        else -> Color(0xFF6DD5FA)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Ambient backdrop orbs shifting with active design system
            val orb1 = when (seg) {
                0 -> lerp(RedCrimsonColors.Crimson, AuroraColors.Orchid, local * 0.3f)
                1 -> lerp(AuroraColors.Orchid, Color(0xFF6478B8), local * 0.4f)
                2 -> lerp(Color(0xFF6478B8), Color(0xFF2FA4FF), local * 0.4f)
                else -> lerp(Color(0xFF2FA4FF), RedCrimsonColors.Crimson, local * 0.4f)
            }
            val orb2 = when (seg) {
                0 -> RedCrimsonColors.HotRose
                1 -> AuroraColors.Cyan
                2 -> Color(0xFFA5B4FC)
                else -> Color(0xFF38BDF8)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(orb1.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * (0.28f + 0.14f * sin(masterPhase * 2f * PI.toFloat())), h * 0.44f),
                    radius = h * 0.72f,
                ),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(orb2.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * (0.74f - 0.10f * sin(masterPhase * 2f * PI.toFloat())), h * 0.68f),
                    radius = h * 0.68f,
                ),
            )

            val kbW = w * 0.80f
            val kbH = h * 0.60f
            val origin = Offset((w - kbW) / 2f, h * 0.28f)

            val (bg, key, fn, act, rim, keyBorder) = when (seg) {
                0 -> Tuple6(
                    RedCrimsonColors.ObsidianBg,
                    RedCrimsonColors.CardHigh,
                    RedCrimsonColors.CardElevated,
                    RedCrimsonColors.Crimson,
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.24f), RedCrimsonColors.Crimson, Color.White.copy(alpha = 0.24f)),
                    ),
                    RedCrimsonColors.Crimson.copy(alpha = 0.34f),
                )
                1 -> Tuple6(
                    Color(0xFF1A1128),
                    Color(0xFF2C1D42),
                    Color(0xFF241738),
                    AuroraColors.Cyan,
                    Brush.linearGradient(listOf(AuroraColors.Orchid, AuroraColors.Cyan)),
                    AuroraColors.Orchid.copy(alpha = 0.25f),
                )
                2 -> Tuple6(
                    Color.White.copy(alpha = 0.18f),
                    Color.White.copy(alpha = 0.22f),
                    Color.White.copy(alpha = 0.14f),
                    Color(0xFF818CF8),
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.12f))),
                    Color.White.copy(alpha = 0.22f),
                )
                else -> Tuple6(
                    Color.White.copy(alpha = 0.10f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.08f),
                    Color(0xFF38BDF8),
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), Color(0xFF38BDF8).copy(alpha = 0.50f), Color.White.copy(alpha = 0.30f))),
                    Color.White.copy(alpha = 0.32f),
                )
            }

            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = bg,
                keyBg = key,
                fnBg = fn,
                actionBg = act,
                rimBrush = rim,
                keyBorder = keyBorder,
                highlightKeyIndex = ((masterPhase * 24f).toInt()) % 22,
            )
        }
        StageBadgePill(
            text = label,
            accent = badgeAccent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}

private data class Tuple6<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)

/** Scene 2: Cycling through Expressive-Keyboard theme presets (Neon, Nothing, Minecraft, Material You). */
@Composable
private fun ThemePresetsStage(masterPhase: Float) {
    val seg = (masterPhase * 4f).toInt().coerceIn(0, 3)
    val (name, bg, key, fn, act, border, corner) = when (seg) {
        0 -> Tuple7("NEON GLOW", Color(0xFF0A0614), Color(0xFF220E3B), Color(0xFF170B2A), Color(0xFFFF2EE6), Color(0xFFDF4DFF), 8f)
        1 -> Tuple7("NOTHING MONO", Color(0xFF0D0D0F), Color(0xFF1E1E22), Color(0xFF161619), Color(0xFFD71921), Color(0xFF34343A), 12f)
        2 -> Tuple7("MINECRAFT", Color(0xFF4B3621), Color(0xFF7D7D7D), Color(0xFF5A5A5A), Color(0xFF52A535), Color(0xFF2E2E2E), 2f)
        else -> Tuple7("MATERIAL YOU", Color(0xFF1B1F2E), Color(0xFF2D334A), Color(0xFF252B40), Color(0xFF93B4FF), null, 10f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val kbW = size.width * 0.80f
            val kbH = size.height * 0.60f
            val origin = Offset((size.width - kbW) / 2f, size.height * 0.28f)
            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = bg,
                keyBg = key,
                fnBg = fn,
                actionBg = act,
                rimBrush = border?.let { Brush.linearGradient(listOf(it, act)) },
                keyBorder = border?.copy(alpha = 0.6f),
                cornerRadius = corner,
                highlightKeyIndex = ((masterPhase * 18f).toInt()) % 20,
            )
        }
        StageBadgePill(
            text = name,
            accent = act,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}

private data class Tuple7<A, B, C, D, E, F, G>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F, val g: G)

/** Scene 3: Bilingual EN + ES typing with live suggestion chips & emoji suggestions. */
@Composable
private fun BilingualTypingStage(masterPhase: Float) {
    val spanish = ((masterPhase * 2f).toInt() % 2) == 1
    val chips = if (spanish) listOf("fiesta 🎉", "mañana", "gracias") else listOf("hello 👋", "awesome", "tonight")

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val kbW = size.width * 0.80f
            val kbH = size.height * 0.50f
            val origin = Offset((size.width - kbW) / 2f, size.height * 0.42f)
            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = Color(0xFF191D2C),
                keyBg = Color(0xFF2B3148),
                fnBg = Color(0xFF22273B),
                actionBg = if (spanish) AuroraColors.Cyan else AuroraColors.Orchid,
                highlightKeyIndex = ((masterPhase * 32f).toInt()) % 24,
            )
        }

        // Animated suggestion strip floating above mini-keyboard
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            chips.forEachIndexed { idx, chip ->
                val isPrimary = idx == 0
                Surface(
                    shape = CircleShape,
                    color = if (isPrimary) Color(0xFF3A2D5C) else Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(
                        1.dp,
                        if (isPrimary) AuroraColors.Cyan.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                    ),
                ) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isPrimary) FontWeight.Bold else FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }

        StageBadgePill(
            text = if (spanish) "ESPAÑOL · AUTO" else "ENGLISH · AUTO",
            accent = if (spanish) AuroraColors.Cyan else AuroraColors.Orchid,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}

/** Scene 4: Space bar cursor glide + smooth One-Handed left/right docking. */
@Composable
private fun GesturesOneHandedStage(masterPhase: Float) {
    val seg = (masterPhase * 2f).toInt() % 2
    val local = (masterPhase * 2f) - seg
    val thumbFrac = 0.5f + 0.45f * sin(local * 2f * PI.toFloat())
    val dockShift = if (seg == 1) smoothStep(if (local < 0.5f) local * 2f else (1f - local) * 2f) else 0f

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val fullW = size.width * 0.80f
            val kbW = fullW * (1f - 0.18f * dockShift)
            val kbH = size.height * 0.54f
            val centeredX = (size.width - kbW) / 2f
            val rightX = size.width - kbW - size.width * 0.08f
            val originX = centeredX + (rightX - centeredX) * dockShift
            val origin = Offset(originX, size.height * 0.36f)

            // Mini text cursor line above keyboard
            val lineStart = size.width * 0.22f
            val lineEnd = size.width * 0.78f
            val lineY = size.height * 0.24f
            drawLine(
                color = Color.White.copy(alpha = 0.20f),
                start = Offset(lineStart, lineY),
                end = Offset(lineEnd, lineY),
                strokeWidth = 6f,
                cap = StrokeCap.Round,
            )
            val cursorX = lineStart + (lineEnd - lineStart) * thumbFrac
            drawLine(
                color = AuroraColors.Cyan,
                start = Offset(cursorX, lineY - 11f),
                end = Offset(cursorX, lineY + 11f),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round,
            )

            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = Color(0xFF181C2A),
                keyBg = Color(0xFF2B3249),
                fnBg = Color(0xFF22283A),
                actionBg = AuroraColors.Cyan,
                rimBrush = Brush.linearGradient(listOf(AuroraColors.Cyan.copy(alpha = 0.5f), Color.Transparent)),
                spaceThumbFraction = if (seg == 0) thumbFrac else null,
            )
        }
        StageBadgePill(
            text = if (seg == 0) "SPACE BAR CURSOR" else "ONE-HANDED DOCK",
            accent = AuroraColors.Cyan,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}

/** Scene 5: Incognito shield & 100% local privacy badge over keyboard strip. */
@Composable
private fun IncognitoPrivacyStage(masterPhase: Float) {
    val pulse = 0.5f + 0.5f * sin(masterPhase * 4f * PI.toFloat())
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val kbW = size.width * 0.78f
            val kbH = size.height * 0.52f
            val origin = Offset((size.width - kbW) / 2f, size.height * 0.38f)
            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = Color(0xFF14151D),
                keyBg = Color(0xFF232533),
                fnBg = Color(0xFF1B1D29),
                actionBg = Color(0xFF8B5CF6),
                rimBrush = Brush.linearGradient(
                    listOf(
                        Color(0xFF8B5CF6).copy(alpha = 0.35f + 0.45f * pulse),
                        Color(0xFF38BDF8).copy(alpha = 0.35f),
                    ),
                ),
            )
        }

        Surface(
            shape = CircleShape,
            color = Color(0xFF2B1F4A).copy(alpha = 0.92f),
            border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.65f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 42.dp),
        ) {
            Text(
                text = "Incognito active · Learning & clipboard paused",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }

        StageBadgePill(
            text = "LOCAL PRIVACY",
            accent = Color(0xFFA78BFA),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}

/** Scene 6: M3 Expressive 1.5.0 scalloped badges & pill keys. */
@Composable
private fun M3ExpressiveStage(masterPhase: Float) {
    val activeIdx = ((masterPhase * 12f).toInt()) % 3
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val kbW = size.width * 0.78f
            val kbH = size.height * 0.50f
            val origin = Offset((size.width - kbW) / 2f, size.height * 0.42f)
            drawMiniKeyboard(
                origin = origin,
                width = kbW,
                height = kbH,
                boardBg = Color(0xFF1E182B),
                keyBg = Color(0xFF332949),
                fnBg = Color(0xFF29213C),
                actionBg = AuroraColors.Orchid,
                pillKeys = true,
                highlightKeyIndex = ((masterPhase * 28f).toInt()) % 22,
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val shapes = listOf(M3ExpressivePolygons.Cookie12Sided, M3ExpressivePolygons.Sunny, M3ExpressivePolygons.SoftBurst)
            val tints = listOf(AuroraColors.Orchid, AuroraColors.Cyan, Color(0xFFA5B4FC))
            shapes.forEachIndexed { idx, shape ->
                val active = idx == activeIdx
                Box(
                    modifier = Modifier
                        .size(if (active) 36.dp else 30.dp)
                        .clip(shape)
                        .background(tints[idx].copy(alpha = if (active) 0.92f else 0.36f)),
                )
            }
        }

        StageBadgePill(
            text = "M3 EXPRESSIVE 1.5.0",
            accent = AuroraColors.Orchid,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
        )
    }
}
