package com.rafyvitto.materialboardplus.ui.keyboard

import android.view.inputmethod.EditorInfo
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.materialboardplus.ime.KeyboardController
import com.rafyvitto.materialboardplus.ime.ShiftState
import com.rafyvitto.materialboardplus.keyboard.KeyAction
import com.rafyvitto.materialboardplus.keyboard.KeyType
import com.rafyvitto.materialboardplus.keyboard.SplitKeyboardMath
import com.rafyvitto.materialboardplus.ui.theme.GlassMath
import com.rafyvitto.materialboardplus.ui.theme.GlassSpec
import com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemePreset
import com.rafyvitto.materialboardplus.ui.theme.KeyboardThemeSpec
import com.rafyvitto.materialboardplus.ui.theme.LocalGlass
import com.rafyvitto.materialboardplus.ui.theme.glassBase
import com.rafyvitto.materialboardplus.ui.theme.glassKeySurface
import com.rafyvitto.materialboardplus.ui.theme.M3ExpressiveMotion
import com.rafyvitto.materialboardplus.ui.theme.resolveSpec
import kotlin.math.roundToInt

/** Colors for every key role, derived from the Material You scheme. */
data class KeyColors(
    val background: Color,
    val key: Color,
    val onKey: Color,
    val function: Color,
    val onFunction: Color,
    val action: Color,
    val onAction: Color,
    val hint: Color,
)

@Composable
fun rememberKeyColors(style: KeyStyleOption, preset: KeyboardThemePreset = KeyboardThemePreset.DEFAULT): KeyColors {
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    return remember(cs, style, glass, preset) { keyColors(cs, style, glass, preset) }
}

/**
 * On the Frosted / Liquid Glass design systems the keys turn translucent and the keyboard background
 * becomes transparent, so the hue backdrop drawn by [KeyboardRoot] shows through. When a
 * non-default [KeyboardThemePreset] is chosen, its curated colors take priority.
 */
fun keyColors(
    cs: ColorScheme,
    style: KeyStyleOption,
    glass: GlassSpec = GlassSpec(),
    preset: KeyboardThemePreset = KeyboardThemePreset.DEFAULT,
): KeyColors {
    val dark = cs.surface.luminance() < 0.5f
    val borderless = style == KeyStyleOption.BORDERLESS
    preset.resolveSpec(dark)?.let { spec ->
        return KeyColors(
            background = spec.background,
            key = if (borderless) Color.Transparent else spec.key,
            onKey = spec.onKey,
            function = if (borderless) Color.Transparent else spec.function,
            onFunction = spec.onFunction,
            action = spec.action,
            onAction = spec.onAction,
            hint = spec.hint,
        )
    }
    val letter = when {
        borderless -> Color.Transparent
        glass.active -> cs.glassBase(dark).copy(alpha = GlassMath.keyAlpha(glass.mode, dark))
        dark -> cs.surfaceContainerHighest
        else -> cs.surfaceContainerLowest
    }
    val function = when {
        borderless -> Color.Transparent
        glass.active -> glass.tint(cs.secondaryContainer)
        glass.isAurora -> cs.secondaryContainer
        glass.isRedCrimson -> cs.surfaceContainer
        dark -> lerp(cs.surfaceContainerHigh, cs.secondaryContainer, 0.35f)
        else -> lerp(cs.surfaceContainerHighest, cs.secondaryContainer, 0.25f)
    }
    val onFunction = when {
        glass.active || glass.isAurora -> cs.onSecondaryContainer
        else -> cs.onSurface
    }
    return KeyColors(
        background = when {
            glass.active -> Color.Transparent
            glass.isRedCrimson -> cs.surface
            else -> cs.surfaceContainer
        },
        key = letter,
        onKey = cs.onSurface,
        function = function,
        onFunction = onFunction,
        action = glass.tint(cs.primary, strong = true),
        onAction = cs.onPrimary,
        hint = cs.onSurfaceVariant,
    )
}

/** The letter / symbol / number keys, with key previews and the long-press popup on top. */
@Composable
fun KeyGrid(controller: KeyboardController, keyHeight: Dp, modifier: Modifier = Modifier) {
    val layout = controller.layout
    val settings = controller.settings
    val density = LocalDensity.current
    val preset = settings.theme.keyboardTheme
    val colors = rememberKeyColors(settings.theme.keyStyle, preset)
    val cs = MaterialTheme.colorScheme
    val presetSpec = remember(preset, cs) { preset.resolveSpec(cs.surface.luminance() < 0.5f) }
    val state = remember { GridTouchState() }
    val handler = remember(controller) { KeyTouchHandler(controller, state) }

    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(keyHeight * layout.rows.size + 8.dp)
            .padding(vertical = 4.dp, horizontal = 2.dp),
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val widthDp = maxWidth.value
        val rowPx = with(density) { keyHeight.toPx() }
        val splitActive = SplitKeyboardMath.shouldSplit(
            mode = settings.splitKeyboard,
            keyboardMode = controller.mode,
            oneHanded = settings.oneHanded,
            availableWidthDp = widthDp,
        )
        val rects = remember(layout, widthPx, widthDp, rowPx, splitActive) {
            if (splitActive) {
                computeSplitKeyRects(
                    layout = layout,
                    width = widthPx,
                    rowHeight = rowPx,
                    gapFraction = SplitKeyboardMath.gapFraction(widthDp),
                )
            } else {
                computeKeyRects(layout, widthPx, rowPx)
            }
        }
        handler.rows = rects
        handler.gridWidth = widthPx
        handler.longPressMs = settings.longPressDelayMs.toLong()
        handler.spaceCursor = settings.spaceCursor
        handler.backspaceSwipe = settings.backspaceSwipe
        handler.splitActive = splitActive
        with(density) {
            handler.slopPx = 14.dp.toPx()
            handler.cursorStepPx = 11.dp.toPx()
            handler.wordStepPx = 36.dp.toPx()
            handler.minCellPx = 34.dp.toPx()
            handler.maxSnapDistancePx = 18.dp.toPx()
        }

        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(handler) { handler.run(this) },
        ) {
            val pressedRects = state.pressed.values.toSet()
            for (row in rects) {
                for (rect in row) {
                    KeyView(controller, rect, pressed = rect in pressedRects, colors = colors, style = settings.theme.keyStyle, presetSpec = presetSpec)
                }
            }
            // Key previews above the pressed letter / symbol keys.
            val popup = state.popup
            if (settings.keyPopup) {
                for (rect in pressedRects) {
                    if ((rect.key.type == KeyType.LETTER || rect.key.type == KeyType.SYMBOL) && rect.key.action == KeyAction.TEXT && popup?.anchor != rect) {
                        KeyPreview(controller, rect, colors)
                    }
                }
            }
            popup?.let { AlternativesPopup(it, colors) }
        }
    }
}

private fun Float.toDp(density: androidx.compose.ui.unit.Density): Dp = with(density) { this@toDp.toDp() }

@Composable
private fun KeyView(
    controller: KeyboardController,
    rect: KeyRect,
    pressed: Boolean,
    colors: KeyColors,
    style: KeyStyleOption,
    presetSpec: KeyboardThemeSpec?,
) {
    val density = LocalDensity.current
    val key = rect.key
    val shift = controller.shift
    val isFunction = key.type == KeyType.FUNCTION
    val isAction = key.type == KeyType.ACTION
    val isPillKey = if (presetSpec != null) {
        (isAction && presetSpec.pillEnter) ||
            ((key.action == KeyAction.TO_SYMBOLS || key.action == KeyAction.TO_LETTERS) && presetSpec.pillModeKey)
    } else {
        isAction || key.action == KeyAction.TO_SYMBOLS || key.action == KeyAction.TO_LETTERS
    }
    val isEmojiKey = key.action == KeyAction.EMOJI
    val isBottomPunct = key.action == KeyAction.TEXT &&
        rect.row == controller.layout.rows.lastIndex &&
        (key.text == "," || key.text == "." || key.text == "@" || key.text == "/")
    val useFunctionColor = (isFunction && !isEmojiKey) || isBottomPunct
    val shiftActive = key.action == KeyAction.SHIFT && shift != ShiftState.OFF
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val useGlass = presetSpec == null && glass.active
    val base = when {
        isAction -> colors.action
        shiftActive && presetSpec?.shiftActiveTint != null -> colors.function
        shiftActive -> glass.tint(cs.primaryContainer)
        useFunctionColor -> colors.function
        else -> colors.key
    }
    val content = when {
        isAction -> colors.onAction
        shiftActive && presetSpec?.shiftActiveTint != null -> presetSpec.shiftActiveTint
        shiftActive -> cs.onPrimaryContainer
        useFunctionColor -> colors.onFunction
        else -> colors.onKey
    }
    val pressedBase = when {
        presetSpec != null && isAction -> presetSpec.pressedAction
        presetSpec != null -> if (base.alpha < 0.01f) presetSpec.pressedKey.copy(alpha = 0.6f) else presetSpec.pressedKey
        base.alpha < 0.01f -> if (useGlass) cs.surfaceContainerHighest.copy(alpha = 0.6f) else cs.surfaceContainerHighest
        // Glass keys light up (become more opaque and brighter) when pressed.
        useGlass -> lerp(base, content, 0.14f).copy(alpha = (base.alpha + 0.22f).coerceAtMost(1f))
        else -> lerp(base, content, 0.14f)
    }
    val bg by animateColorAsState(if (pressed) pressedBase else base, M3ExpressiveMotion.fastEffects(), label = "keyBg")
    val restCorner = when {
        style == KeyStyleOption.PILL || isPillKey -> rect.height
        presetSpec != null -> with(density) { presetSpec.cornerDp.dp.toPx() }
        else -> with(density) { 8.dp.toPx() }
    }
    val cornerPx by androidx.compose.animation.core.animateFloatAsState(
        if (pressed && style == KeyStyleOption.PILL) with(density) { 8.dp.toPx() } else restCorner,
        M3ExpressiveMotion.fastSpatial(),
        label = "keyCorner",
    )
    val shadowDp = when {
        pressed || style == KeyStyleOption.BORDERLESS || base.alpha < 0.99f -> 0f
        presetSpec != null -> presetSpec.shadowDp
        !glass.active && !glass.isAurora && !glass.isRedCrimson -> 1f
        else -> 0f
    }
    val presetBorder = if (presetSpec?.borderColor != null && presetSpec.borderWidthDp > 0f && style != KeyStyleOption.BORDERLESS) {
        BorderStroke(presetSpec.borderWidthDp.dp, presetSpec.borderColor)
    } else {
        null
    }
    val keyGradient = when {
        pressed || style == KeyStyleOption.BORDERLESS || presetSpec == null -> null
        isAction -> presetSpec.actionGradient
        !useFunctionColor -> presetSpec.keyGradient
        else -> null
    }
    Box(
        Modifier
            .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
            .size(rect.width.toDp(density), rect.height.toDp(density))
            .padding(horizontal = 2.75.dp, vertical = 4.25.dp),
    ) {
        val shape = RoundedCornerShape(cornerPx.toDp(density))
        Box(
            Modifier
                .fillMaxSize()
                .then(
                    if (shadowDp > 0f) {
                        Modifier.shadow(
                            elevation = shadowDp.dp,
                            shape = shape,
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.25f),
                            spotColor = Color.Black.copy(alpha = 0.25f),
                        )
                    } else {
                        Modifier
                    },
                )
                .clip(shape),
            contentAlignment = Alignment.Center,
        ) {
            // Fill + glass/preset rim on their own layer, under the label, so sheen never covers text.
            val bgModifier = when {
                presetSpec != null && keyGradient != null -> Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(keyGradient), shape)
                    .then(if (presetBorder != null) Modifier.border(presetBorder, shape) else Modifier)
                presetSpec != null -> Modifier
                    .matchParentSize()
                    .background(bg, shape)
                    .then(if (presetBorder != null) Modifier.border(presetBorder, shape) else Modifier)
                else -> Modifier.matchParentSize().glassKeySurface(shape, bg, glass, emphasized = isAction || shiftActive)
            }
            Box(bgModifier)
            KeyLabel(controller, rect, content, presetSpec)
            val hideHints = presetSpec?.hideHints == true
            if (key.hint != null && controller.settings.showKeyHints && !hideHints) {
                Text(
                    key.hint,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.hint,
                    fontFamily = presetSpec?.fontFamily,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 3.dp, end = 4.5.dp),
                )
            }
        }
    }
}

@Composable
private fun KeyLabel(controller: KeyboardController, rect: KeyRect, tint: Color, presetSpec: KeyboardThemeSpec? = null) {
    val key = rect.key
    val icon: ImageVector? = when (key.action) {
        KeyAction.SHIFT -> when (controller.shift) {
            ShiftState.OFF -> KeyboardIcons.ShiftOff
            ShiftState.ON -> KeyboardIcons.ShiftOn
            ShiftState.LOCKED -> KeyboardIcons.CapsLock
        }
        KeyAction.BACKSPACE -> Icons.AutoMirrored.Outlined.Backspace
        KeyAction.EMOJI -> Icons.Outlined.SentimentSatisfied
        KeyAction.ENTER -> enterIcon(controller.editor.enterAction)
        else -> null
    }
    when {
        icon != null -> Icon(icon, contentDescription = key.label, tint = tint, modifier = Modifier.size(22.dp))
        key.action == KeyAction.SPACE -> {
            val incognito = controller.incognito
            val showLang = controller.settings.languages.size > 1
            if (incognito || showLang) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    if (incognito) {
                        Icon(
                            Icons.Outlined.VisibilityOff,
                            contentDescription = "Incognito active",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        if (showLang) controller.languageLabel else "Incognito",
                        fontSize = 11.sp,
                        color = if (incognito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        else -> {
            val label = if (key.type == KeyType.LETTER && controller.shift != ShiftState.OFF) key.label.uppercase() else key.label
            Text(
                label,
                fontSize = if (label.length > 2) 14.sp else if (key.type == KeyType.LETTER) 23.sp else 20.sp,
                fontWeight = if (key.type == KeyType.FUNCTION) FontWeight.Medium else FontWeight.Normal,
                fontFamily = presetSpec?.fontFamily,
                color = tint,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

fun enterIcon(action: Int): ImageVector = when (action) {
    EditorInfo.IME_ACTION_GO, EditorInfo.IME_ACTION_NEXT -> Icons.AutoMirrored.Filled.ArrowForward
    EditorInfo.IME_ACTION_SEARCH -> Icons.Filled.Search
    EditorInfo.IME_ACTION_SEND -> Icons.AutoMirrored.Filled.Send
    EditorInfo.IME_ACTION_DONE -> Icons.Filled.Check
    EditorInfo.IME_ACTION_PREVIOUS -> Icons.AutoMirrored.Filled.ArrowBack
    else -> Icons.AutoMirrored.Filled.KeyboardReturn
}

@Composable
private fun KeyPreview(controller: KeyboardController, rect: KeyRect, colors: KeyColors) {
    val density = LocalDensity.current
    val w = rect.width
    val h = rect.height * 1.15f
    val label = if (rect.key.type == KeyType.LETTER && controller.shift != ShiftState.OFF) rect.key.label.uppercase() else rect.key.label
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = colors.onKey,
        shadowElevation = 6.dp,
        modifier = Modifier
            .offset { IntOffset(rect.left.roundToInt(), (rect.top - h + with(density) { 2.dp.toPx() }).roundToInt()) }
            .size(w.toDp(density), h.toDp(density))
            .padding(horizontal = 1.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 28.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun AlternativesPopup(p: PopupState, colors: KeyColors) {
    val density = LocalDensity.current
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerHighest,
        contentColor = colors.onKey,
        shadowElevation = 8.dp,
        modifier = Modifier
            .offset { IntOffset(p.left.roundToInt(), p.top.roundToInt()) }
            .size((p.cols * p.cellW).toDp(density), (p.rows * p.cellH).toDp(density)),
    ) {
        Box {
            p.options.forEachIndexed { i, option ->
                val col = i % p.cols
                val row = p.rows - 1 - i / p.cols
                val selected = i == p.selected
                val corner by animateDpAsState(if (selected) 12.dp else 20.dp, M3ExpressiveMotion.fastSpatial(), label = "popupCorner")
                Box(
                    Modifier
                        .offset { IntOffset((col * p.cellW).roundToInt(), (row * p.cellH).roundToInt()) }
                        .size(p.cellW.toDp(density), p.cellH.toDp(density))
                        .padding(3.dp)
                        .clip(RoundedCornerShape(corner))
                        .background(if (selected) cs.primary else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        option,
                        fontSize = if (option.length > 2) 15.sp else 22.sp,
                        color = if (selected) cs.onPrimary else colors.onKey,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
