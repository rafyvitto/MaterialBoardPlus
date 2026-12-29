package com.rafyvitto.materialboardplus.ui.keyboard

import android.view.KeyEvent
import com.rafyvitto.materialboardplus.ui.theme.glassKeySurface
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.EmojiFlags
import androidx.compose.material.icons.outlined.EmojiFoodBeverage
import androidx.compose.material.icons.outlined.EmojiNature
import androidx.compose.material.icons.outlined.EmojiObjects
import androidx.compose.material.icons.outlined.EmojiPeople
import androidx.compose.material.icons.outlined.EmojiSymbols
import androidx.compose.material.icons.outlined.EmojiTransportation
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.TextRotationNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rafyvitto.materialboardplus.data.ClipItem
import com.rafyvitto.materialboardplus.engine.EmojiData
import com.rafyvitto.materialboardplus.ime.EmojiRecents
import com.rafyvitto.materialboardplus.ime.KeyboardController
import com.rafyvitto.materialboardplus.ui.theme.ExpressiveSwitch

// ================================================================================== Emoji panel

private val categoryIcons: Map<String, ImageVector> = mapOf(
    "smileys" to Icons.Outlined.EmojiEmotions,
    "people" to Icons.Outlined.EmojiPeople,
    "nature" to Icons.Outlined.EmojiNature,
    "food" to Icons.Outlined.EmojiFoodBeverage,
    "activities" to Icons.Outlined.EmojiEvents,
    "travel" to Icons.Outlined.EmojiTransportation,
    "objects" to Icons.Outlined.EmojiObjects,
    "symbols" to Icons.Outlined.EmojiSymbols,
    "flags" to Icons.Outlined.EmojiFlags,
)

@Composable
fun EmojiPanel(controller: KeyboardController, height: Dp) {
    // -1 = recents
    var category by rememberSaveable { mutableIntStateOf(if (EmojiRecents.items.isEmpty()) 0 else -1) }
    val emojis = if (category < 0) EmojiRecents.items.toList() else EmojiData.categories[category].emojis
    val gridState = rememberLazyGridState()
    Column(Modifier.fillMaxWidth().height(height)) {
        Text(
            if (category < 0) "Recently used" else EmojiData.categories[category].label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 2.dp),
        )
        if (emojis.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Emojis you use will show up here", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(44.dp),
                state = gridState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 6.dp),
            ) {
                items(emojis) { emoji ->
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .clickable { controller.commitEmoji(emoji) },
                        contentAlignment = Alignment.Center,
                    ) { Text(emoji, fontSize = 26.sp) }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = { controller.closePanel() }) { Text("ABC", fontWeight = FontWeight.Bold) }
            Row(
                Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PanelIcon(Icons.Outlined.History, "Recent", category == -1) { category = -1 }
                EmojiData.categories.forEachIndexed { i, cat ->
                    PanelIcon(categoryIcons[cat.key] ?: Icons.Outlined.EmojiEmotions, cat.label, category == i) { category = i }
                }
            }
            PanelIcon(Icons.AutoMirrored.Outlined.Backspace, "Delete", false) { controller.backspace() }
        }
    }
}

@Composable
private fun PanelIcon(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .padding(horizontal = 2.dp)
            .size(width = 42.dp, height = 36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) cs.secondaryContainer else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, label, tint = if (selected) cs.onSecondaryContainer else cs.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

// ============================================================================== Clipboard panel

@Composable
fun ClipboardPanel(controller: KeyboardController, height: Dp) {
    val items by controller.clipboard.items.collectAsStateWithLifecycle()
    val enabled = controller.settings.clipboardHistory
    var expandedId by remember { mutableLongStateOf(-1L) }
    Column(Modifier.fillMaxWidth().height(height)) {
        Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Clipboard", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (items.any { !it.pinned }) TextButton(onClick = { controller.clipboard.clearUnpinned() }) { Text("Clear") }
            ExpressiveSwitch(checked = enabled, onCheckedChange = { on -> controller.updateSettings { setClipboardHistory(on) } })
        }
        when {
            !enabled -> PanelMessage("Turn on clipboard history to keep the text you copy (unpinned items are deleted after 1 hour).")
            controller.incognito -> PanelMessage("Incognito: copied text isn't saved.")
            items.isEmpty() -> PanelMessage("Copy text to see it here. Long-press an item to pin or delete it.")
            else -> LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalItemSpacing = 6.dp,
            ) {
                items(items, key = { it.id }) { item ->
                    ClipCard(
                        item,
                        expanded = expandedId == item.id,
                        onClick = { controller.pickClipboard(item) },
                        onLongClick = { expandedId = if (expandedId == item.id) -1L else item.id },
                        onPin = { controller.clipboard.togglePin(item.id); expandedId = -1L },
                        onDelete = { controller.clipboard.remove(item.id); expandedId = -1L },
                    )
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.PanelMessage(text: String) {
    Box(Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClipCard(
    item: ClipItem,
    expanded: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onPin: () -> Unit,
    onDelete: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (item.pinned) cs.secondaryContainer else cs.surfaceContainerHighest,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(item.text, style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (item.pinned) Icon(Icons.Filled.PushPin, "Pinned", Modifier.size(14.dp), tint = cs.onSecondaryContainer)
            }
            if (expanded) {
                Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PanelIcon(if (item.pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin, if (item.pinned) "Unpin" else "Pin", false, onPin)
                    PanelIcon(Icons.Outlined.Delete, "Delete", false, onDelete)
                }
            }
        }
    }
}

// ============================================================================== Text edit panel

@Composable
fun TextEditPanel(controller: KeyboardController, height: Dp) {
    val select = controller.selectMode
    Column(
        Modifier.fillMaxWidth().height(height).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            EditKey("Home", null) { controller.editKey(KeyEvent.KEYCODE_MOVE_HOME) }
            EditKey(null, Icons.Filled.KeyboardArrowUp) { controller.editKey(KeyEvent.KEYCODE_DPAD_UP) }
            EditKey("End", null) { controller.editKey(KeyEvent.KEYCODE_MOVE_END) }
            EditKey("Select all", Icons.Outlined.SelectAll) { controller.contextAction(android.R.id.selectAll) }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            EditKey(null, Icons.AutoMirrored.Filled.KeyboardArrowLeft) { controller.editKey(KeyEvent.KEYCODE_DPAD_LEFT) }
            EditKey("Select", Icons.Outlined.TextRotationNone, highlighted = select) { controller.selectMode = !select }
            EditKey(null, Icons.AutoMirrored.Filled.KeyboardArrowRight) { controller.editKey(KeyEvent.KEYCODE_DPAD_RIGHT) }
            EditKey("Copy", Icons.Outlined.ContentCopy) { controller.contextAction(android.R.id.copy) }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            EditKey("Undo", Icons.AutoMirrored.Outlined.Undo) { controller.undo() }
            EditKey(null, Icons.Filled.KeyboardArrowDown) { controller.editKey(KeyEvent.KEYCODE_DPAD_DOWN) }
            EditKey("Redo", Icons.AutoMirrored.Outlined.Redo) { controller.redo() }
            EditKey("Cut", Icons.Outlined.ContentCut) { controller.contextAction(android.R.id.cut) }
        }
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            EditKey("Delete", Icons.AutoMirrored.Outlined.Backspace) { controller.backspace() }
            EditKey("Paste", Icons.Outlined.ContentPaste) { controller.contextAction(android.R.id.paste) }
            EditKey("ABC", null, accent = true) { controller.closePanel() }
        }
    }
}

@Composable
private fun RowScope.EditKey(
    label: String?,
    icon: ImageVector?,
    highlighted: Boolean = false,
    accent: Boolean = false,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val glass = com.rafyvitto.materialboardplus.ui.theme.LocalGlass.current
    val colors = rememberKeyColors(com.rafyvitto.materialboardplus.ui.theme.KeyStyleOption.TONAL)
    val bg = when {
        accent -> glass.tint(cs.primary, strong = true)
        highlighted -> glass.tint(cs.primaryContainer)
        icon != null && label == null -> colors.key
        else -> glass.tint(cs.secondaryContainer)
    }
    val shape = RoundedCornerShape(14.dp)
    val fg = when {
        accent -> cs.onPrimary
        highlighted -> cs.onPrimaryContainer
        icon != null && label == null -> colors.onKey
        else -> cs.onSecondaryContainer
    }
    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.matchParentSize().glassKeySurface(shape, bg, glass))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) Icon(icon, label, tint = fg, modifier = Modifier.size(22.dp))
            if (icon != null && label != null) Spacer(Modifier.width(6.dp))
            if (label != null) Text(label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}
