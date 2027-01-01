package com.rafyvitto.materialboardplus.ui.keyboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.outlined.BackHand
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafyvitto.materialboardplus.data.OneHandedMode
import com.rafyvitto.materialboardplus.data.SplitKeyboardMode
import com.rafyvitto.materialboardplus.engine.Candidate
import com.rafyvitto.materialboardplus.engine.CandidateKind
import com.rafyvitto.materialboardplus.ime.KeyboardController
import com.rafyvitto.materialboardplus.ime.Panel
import com.rafyvitto.materialboardplus.keyboard.SplitKeyboardMath

private enum class StripContent { BLOCK, STATUS, ACTIONS, SUGGESTIONS }

/**
 * The bar above the keys: suggestions while typing (centre = best / autocorrect, Gboard-style),
 * or the action bar (clipboard, text editing, emoji, one-handed, undo/redo, incognito, settings).
 */
@Composable
fun SuggestionStrip(controller: KeyboardController, height: Dp, modifier: Modifier = Modifier) {
    val panelOpen = controller.panel != Panel.KEYBOARD
    val hasSuggestions = controller.suggestions.isNotEmpty() || controller.emojiSuggestions.isNotEmpty() || controller.clipSuggestion != null
    var statusText by remember { mutableStateOf<String?>(null) }
    var statusIcon by remember { mutableStateOf<ImageVector?>(null) }
    var statusKey by remember { mutableStateOf(0) }
    LaunchedEffect(statusKey) {
        if (statusText != null) {
            delay(1800)
            statusText = null
        }
    }
    val density = LocalDensity.current
    val screenWidthDp = with(density) { LocalWindowInfo.current.containerSize.width.toDp().value }
    val isWideScreen = screenWidthDp >= SplitKeyboardMath.UNFOLDED_MIN_WIDTH_DP
    val splitActive = SplitKeyboardMath.shouldSplit(
        mode = controller.settings.splitKeyboard,
        keyboardMode = controller.mode,
        oneHanded = controller.settings.oneHanded,
        availableWidthDp = screenWidthDp,
    )
    val onToggleSplit: () -> Unit = {
        if (splitActive) {
            controller.updateSettings { setSplitKeyboard(SplitKeyboardMode.OFF) }
            statusIcon = KeyboardIcons.SplitKeyboard
            statusText = "Standard keyboard"
        } else {
            val nextMode = if (isWideScreen) SplitKeyboardMode.AUTO else SplitKeyboardMode.ALWAYS
            controller.updateSettings {
                setOneHanded(OneHandedMode.OFF)
                setSplitKeyboard(nextMode)
            }
            statusIcon = KeyboardIcons.SplitKeyboard
            statusText = "Split keyboard on"
        }
        statusKey++
    }
    val onToggleIncognito: () -> Unit = {
        val fieldEnforced = !controller.editor.learning
        if (fieldEnforced) {
            statusIcon = Icons.Outlined.VisibilityOff
            statusText = "Incognito enforced by this app"
        } else {
            val next = !controller.settings.incognito
            controller.updateSettings { setIncognito(next) }
            statusIcon = if (next) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
            statusText = if (next) "Incognito on · won't save history" else "Incognito off"
        }
        statusKey++
    }
    val content = when {
        controller.blockCandidate != null -> StripContent.BLOCK
        statusText != null -> StripContent.STATUS
        controller.showActions || panelOpen || !hasSuggestions -> StripContent.ACTIONS
        else -> StripContent.SUGGESTIONS
    }
    Row(
        modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StripIcon(
            Icons.Rounded.GridView,
            "Actions",
            selected = controller.showActions || panelOpen,
        ) {
            if (panelOpen) controller.closePanel() else controller.showActions = !controller.showActions
        }
        AnimatedContent(
            targetState = content,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f).fillMaxHeight(),
            label = "strip",
        ) { target ->
            when (target) {
                StripContent.BLOCK -> BlockPrompt(controller)
                StripContent.STATUS -> StatusPill(statusIcon, statusText.orEmpty())
                StripContent.ACTIONS -> if (controller.showActions) {
                    ExpandedActionRow(controller, splitActive, onToggleSplit, onToggleIncognito)
                } else {
                    CompactActionRow(controller, isWideScreen, splitActive, onToggleSplit, onToggleIncognito)
                }
                StripContent.SUGGESTIONS -> SuggestionRow(controller)
            }
        }
    }
}

@Composable
private fun StatusPill(icon: ImageVector?, text: String) {
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxSize().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Row(
            Modifier
                .clip(CircleShape)
                .background(cs.primaryContainer)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (icon != null) Icon(icon, null, tint = cs.onPrimaryContainer, modifier = Modifier.size(16.dp))
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = cs.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BlockPrompt(controller: KeyboardController) {
    Row(Modifier.fillMaxSize().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Stop suggesting “${controller.blockCandidate}”?",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        TextButton(onClick = { controller.confirmBlock(false) }) { Text("Cancel") }
        TextButton(onClick = { controller.confirmBlock(true) }) { Text("Remove", fontWeight = FontWeight.Bold) }
    }
}

/** Default evenly-spaced toolbar matching the clean Material keyboard layout. */
@Composable
private fun CompactActionRow(
    controller: KeyboardController,
    isWideScreen: Boolean,
    splitActive: Boolean,
    onToggleSplit: () -> Unit,
    onToggleIncognito: () -> Unit,
) {
    val panel = controller.panel
    val incognito = controller.incognito
    Row(
        Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        StripIcon(Icons.Outlined.SentimentSatisfied, "Emoji", panel == Panel.EMOJI) { controller.openPanel(Panel.EMOJI) }
        StripIcon(Icons.Outlined.ContentPaste, "Clipboard", panel == Panel.CLIPBOARD) { controller.openPanel(Panel.CLIPBOARD) }
        StripIcon(Icons.Outlined.TextFields, "Text editing", panel == Panel.TEXT_EDIT) { controller.openPanel(Panel.TEXT_EDIT) }
        if (isWideScreen || splitActive) {
            StripIcon(KeyboardIcons.SplitKeyboard, "Split keyboard", selected = splitActive, onClick = onToggleSplit)
        }
        StripIcon(
            if (incognito) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            "Incognito",
            selected = incognito,
            emphasized = incognito,
            onClick = onToggleIncognito,
        )
        StripIcon(Icons.Outlined.Settings, "Settings", false) { controller.openSettings() }
    }
}

/** Expanded scrollable action row shown after tapping the grid icon. */
@Composable
private fun ExpandedActionRow(
    controller: KeyboardController,
    splitActive: Boolean,
    onToggleSplit: () -> Unit,
    onToggleIncognito: () -> Unit,
) {
    val panel = controller.panel
    val s = controller.settings
    val incognito = controller.incognito
    Row(
        Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        StripIcon(Icons.Outlined.ContentPaste, "Clipboard", panel == Panel.CLIPBOARD) { controller.openPanel(Panel.CLIPBOARD) }
        StripIcon(Icons.Outlined.TextFields, "Text editing", panel == Panel.TEXT_EDIT) { controller.openPanel(Panel.TEXT_EDIT) }
        StripIcon(Icons.Outlined.SentimentSatisfied, "Emoji", panel == Panel.EMOJI) { controller.openPanel(Panel.EMOJI) }
        StripIcon(KeyboardIcons.SplitKeyboard, "Split keyboard", selected = splitActive, onClick = onToggleSplit)
        StripIcon(Icons.Outlined.BackHand, "One-handed mode", s.oneHanded != OneHandedMode.OFF) {
            val next = if (s.oneHanded == OneHandedMode.OFF) OneHandedMode.RIGHT else OneHandedMode.OFF
            controller.updateSettings { setOneHanded(next) }
        }
        StripIcon(Icons.AutoMirrored.Outlined.Undo, "Undo", false) { controller.undo() }
        StripIcon(Icons.AutoMirrored.Outlined.Redo, "Redo", false) { controller.redo() }
        StripIcon(
            if (incognito) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            "Incognito",
            selected = incognito,
            emphasized = incognito,
            onClick = onToggleIncognito,
        )
        StripIcon(Icons.Outlined.Settings, "Settings", false) { controller.openSettings() }
    }
}

@Composable
private fun StripIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    emphasized: Boolean = false,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val bg = when {
        selected && emphasized -> cs.primary
        selected -> cs.secondaryContainer
        else -> Color.Transparent
    }
    val fg = when {
        selected && emphasized -> cs.onPrimary
        selected -> cs.onSecondaryContainer
        else -> cs.onSurfaceVariant
    }
    Box(
        Modifier
            .padding(horizontal = 2.dp)
            .size(width = 40.dp, height = 38.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun SuggestionRow(controller: KeyboardController) {
    val list = controller.suggestions
    val clip = controller.clipSuggestion
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
        if (clip != null && controller.composingText.isEmpty()) {
            val clipCandidate = Candidate(clip.text, CandidateKind.CLIPBOARD)
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .widthIn(max = 160.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiaryContainer)
                    .clickable { controller.pickSuggestion(clipCandidate) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ContentPaste, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        clip.text.replace('\n', ' '),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        // Gboard order: second-best on the left, best in the centre, third on the right.
        val left = list.getOrNull(1)
        val center = list.getOrNull(0)
        val right = list.getOrNull(2)
        SuggestionSlot(controller, left, primary = false)
        Divider()
        SuggestionSlot(controller, center, primary = true)
        Divider()
        SuggestionSlot(controller, right, primary = false)
        controller.emojiSuggestions.forEach { emoji ->
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { controller.pickSuggestion(Candidate(emoji, CandidateKind.EMOJI)) },
                contentAlignment = Alignment.Center,
            ) { Text(emoji, fontSize = 20.sp) }
        }
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .width(1.dp)
            .height(20.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowScope.SuggestionSlot(controller: KeyboardController, candidate: Candidate?, primary: Boolean) {
    val cs = MaterialTheme.colorScheme
    val autocorrect = primary && controller.willAutoCorrect
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(horizontal = 2.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (autocorrect) cs.primaryContainer else Color.Transparent)
            .then(
                if (candidate != null) {
                    Modifier.combinedClickable(
                        onClick = { controller.pickSuggestion(candidate) },
                        onLongClick = {
                            if (candidate.kind != CandidateKind.TYPED) controller.requestBlock(candidate.text)
                        },
                    )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (candidate != null) {
            // The literal typed word is shown in quotes when it would be replaced.
            val quoted = candidate.kind == CandidateKind.TYPED && !primary && controller.willAutoCorrect
            Text(
                if (quoted) "“${candidate.text}”" else candidate.text,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (primary) FontWeight.Bold else FontWeight.Normal,
                color = if (autocorrect) cs.onPrimaryContainer else cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}
