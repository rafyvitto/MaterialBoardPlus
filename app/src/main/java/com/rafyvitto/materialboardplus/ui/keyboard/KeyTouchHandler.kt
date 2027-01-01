package com.rafyvitto.materialboardplus.ui.keyboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import com.rafyvitto.materialboardplus.ime.FeedbackKind
import com.rafyvitto.materialboardplus.ime.KeyboardController
import com.rafyvitto.materialboardplus.ime.ShiftState
import com.rafyvitto.materialboardplus.keyboard.KeyAction
import com.rafyvitto.materialboardplus.keyboard.KeyDef
import com.rafyvitto.materialboardplus.keyboard.KeyType
import com.rafyvitto.materialboardplus.keyboard.KeyboardLayout
import com.rafyvitto.materialboardplus.keyboard.SplitKeyboardMath
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** A key and its bounds (px) inside the key grid. */
data class KeyRect(val key: KeyDef, val row: Int, val left: Float, val top: Float, val width: Float, val height: Float) {
    val centerX get() = left + width / 2f
}

/** Long-press alternatives popup; the first options sit in the bottom row, nearest the finger. */
data class PopupState(
    val anchor: KeyRect,
    val options: List<String>,
    val cols: Int,
    val rows: Int,
    val cellW: Float,
    val cellH: Float,
    val left: Float,
    val top: Float,
    val selected: Int = 0,
) {
    fun indexAt(p: Offset): Int {
        val col = floor((p.x - left) / cellW).toInt().coerceIn(0, cols - 1)
        val row = floor((p.y - top) / cellH).toInt().coerceIn(0, rows - 1)
        return ((rows - 1 - row) * cols + col).coerceIn(0, options.lastIndex)
    }
}

fun computeKeyRects(layout: KeyboardLayout, width: Float, rowHeight: Float): List<List<KeyRect>> {
    if (layout.rows.isEmpty() || width <= 0f) return emptyList()
    val units = layout.rows.maxOf { row -> row.sumOf { it.width.toDouble() } }.toFloat()
    val unit = width / units
    return layout.rows.mapIndexed { r, row ->
        val rowUnits = row.sumOf { it.width.toDouble() }.toFloat()
        var x = (units - rowUnits) / 2f * unit
        row.map { k ->
            KeyRect(k, r, x, r * rowHeight, k.width * unit, rowHeight).also { x += k.width * unit }
        }
    }
}

/**
 * Computes key bounds for split keyboard mode on book-style foldables: two symmetric halves
 * separated by a central hinge gap of [gapFraction] * [width].
 */
fun computeSplitKeyRects(
    layout: KeyboardLayout,
    width: Float,
    rowHeight: Float,
    gapFraction: Float,
): List<List<KeyRect>> {
    if (layout.rows.isEmpty() || width <= 0f) return emptyList()
    val splitRows = SplitKeyboardMath.splitLayout(layout)
    val clampedGap = gapFraction.coerceIn(0.08f, 0.34f)
    val gapPx = width * clampedGap
    val halfWidth = (width - gapPx) / 2f
    val maxHalfUnits = SplitKeyboardMath.maxHalfUnits(splitRows)
    val unit = halfWidth / maxHalfUnits
    val rightOrigin = halfWidth + gapPx

    return splitRows.mapIndexed { r, splitRow ->
        val top = r * rowHeight
        val rects = ArrayList<KeyRect>(splitRow.left.size + splitRow.right.size)
        var leftX = (maxHalfUnits - splitRow.leftUnits) / 2f * unit
        for (k in splitRow.left) {
            val w = k.width * unit
            rects += KeyRect(k, r, leftX, top, w, rowHeight)
            leftX += w
        }
        var rightX = rightOrigin + (maxHalfUnits - splitRow.rightUnits) / 2f * unit
        for (k in splitRow.right) {
            val w = k.width * unit
            rects += KeyRect(k, r, rightX, top, w, rowHeight)
            rightX += w
        }
        rects
    }
}

/** Observable touch state rendered by the key grid (pressed keys and the alternatives popup). */
class GridTouchState {
    val pressed = mutableStateMapOf<PointerId, KeyRect>()
    var popup by mutableStateOf<PopupState?>(null)
}

/**
 * Multi-touch key handling. Supports rolling (a second finger commits the first key), sliding
 * between keys, long-press alternatives, backspace repeat and swipe-to-delete-words, and moving
 * the cursor by sliding on the space bar.
 */
class KeyTouchHandler(private val controller: KeyboardController, private val state: GridTouchState) {
    var rows: List<List<KeyRect>> = emptyList()
    var gridWidth = 0f
    var longPressMs = 300L
    var spaceCursor = true
    var backspaceSwipe = true
    /** True while split keyboard mode is active so the center hinge gap stays dead to stray taps. */
    var splitActive = false
    /** Maximum horizontal distance (px) outside a key edge that still snaps in split mode. */
    var maxSnapDistancePx = 48f
    /** Touch slop and step sizes in px (set from density). */
    var slopPx = 24f
    var cursorStepPx = 28f
    var wordStepPx = 72f
    var minCellPx = 96f

    private enum class Mode { KEY, POPUP, SPACE_CURSOR, SWIPE_DELETE, REPEAT, DONE }

    private class Track(val id: PointerId, var rect: KeyRect, val down: Offset) {
        var mode = Mode.KEY
        var job: Job? = null
        var lastX = down.x
    }

    private val tracks = LinkedHashMap<PointerId, Track>()
    private var scope: CoroutineScope? = null

    suspend fun run(pointerScope: PointerInputScope) = coroutineScope {
        scope = this
        tracks.clear()
        state.pressed.clear()
        state.popup = null
        pointerScope.awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                for (change in event.changes) {
                    when {
                        change.changedToDownIgnoreConsumed() -> down(change)
                        change.changedToUpIgnoreConsumed() -> up(change)
                        change.pressed -> move(change)
                    }
                    change.consume()
                }
            }
        }
    }

    fun hitTest(p: Offset): KeyRect? {
        if (rows.isEmpty()) return null
        val rowH = rows[0].firstOrNull()?.height ?: return null
        val r = floor(p.y / rowH).toInt().coerceIn(0, rows.lastIndex)
        val row = rows[r]
        val direct = row.firstOrNull { p.x >= it.left && p.x < it.left + it.width }
        if (direct != null) return direct
        if (!splitActive) {
            return row.minByOrNull { abs(it.centerX - p.x) }
        }
        val nearest = row.minByOrNull { rect ->
            when {
                p.x < rect.left -> rect.left - p.x
                p.x > rect.left + rect.width -> p.x - (rect.left + rect.width)
                else -> 0f
            }
        } ?: return null
        val edgeDist = when {
            p.x < nearest.left -> nearest.left - p.x
            p.x > nearest.left + nearest.width -> p.x - (nearest.left + nearest.width)
            else -> 0f
        }
        return if (edgeDist <= maxSnapDistancePx) nearest else null
    }

    private fun down(change: PointerInputChange) {
        // Rolling input: a new finger finalises keys still held by other fingers.
        tracks.values.filter { it.mode == Mode.KEY }.forEach { t ->
            t.job?.cancel()
            commit(t)
            t.mode = Mode.DONE
            state.pressed.remove(t.id)
        }
        val rect = hitTest(change.position) ?: return
        val t = Track(change.id, rect, change.position)
        tracks[change.id] = t
        state.pressed[change.id] = rect
        controller.onKeyDown(rect.key)
        scheduleLongPress(t)
    }

    private fun scheduleLongPress(t: Track) {
        val key = t.rect.key
        val s = scope ?: return
        t.job?.cancel()
        t.job = when {
            key.action == KeyAction.BACKSPACE -> s.launch {
                delay(REPEAT_START_MS)
                t.mode = Mode.REPEAT
                var interval = 75L
                var count = 0
                while (isActive) {
                    controller.backspace()
                    controller.feedback(FeedbackKind.TICK)
                    delay(interval)
                    if (++count == 10) interval = 40L
                }
            }
            key.action == KeyAction.SHIFT -> s.launch {
                delay(longPressMs)
                if (t.mode == Mode.KEY) {
                    t.mode = Mode.DONE
                    controller.onLongPressAction(KeyAction.SHIFT)
                }
            }
            key.longPressAction != null -> s.launch {
                delay(longPressMs)
                if (t.mode == Mode.KEY) {
                    t.mode = Mode.DONE
                    state.pressed.remove(t.id)
                    controller.onLongPressAction(key.longPressAction)
                }
            }
            key.popup.isNotEmpty() -> s.launch {
                delay(longPressMs)
                if (t.mode == Mode.KEY) {
                    t.mode = Mode.POPUP
                    val upper = key.type == KeyType.LETTER && controller.shift != ShiftState.OFF
                    val options = if (upper) key.popup.map { it.uppercase() } else key.popup
                    state.popup = buildPopup(t.rect, options)
                    controller.feedback(FeedbackKind.LONG_PRESS)
                }
            }
            else -> null
        }
    }

    private fun buildPopup(anchor: KeyRect, options: List<String>): PopupState {
        val cellW = max(anchor.width, minCellPx)
        val maxCols = max(1, floor(gridWidth / cellW).toInt())
        val cols = min(options.size, min(maxCols, MAX_POPUP_COLS))
        val rowsCount = ceil(options.size / cols.toFloat()).toInt()
        val cellH = anchor.height * 0.95f
        val width = cols * cellW
        val left = (anchor.centerX - cellW / 2f).coerceIn(0f, max(0f, gridWidth - width))
        val top = anchor.top - rowsCount * cellH
        return PopupState(anchor, options, cols, rowsCount, cellW, cellH, left, top)
    }

    private fun move(change: PointerInputChange) {
        val t = tracks[change.id] ?: return
        val p = change.position
        val dx = p.x - t.down.x
        when (t.mode) {
            Mode.KEY -> {
                val key = t.rect.key
                when {
                    key.action == KeyAction.SPACE && spaceCursor && abs(dx) > slopPx -> {
                        t.job?.cancel()
                        t.mode = Mode.SPACE_CURSOR
                        t.lastX = p.x
                    }
                    key.action == KeyAction.BACKSPACE && backspaceSwipe && dx < -slopPx -> {
                        t.job?.cancel()
                        t.mode = Mode.SWIPE_DELETE
                        controller.beginSwipeDelete()
                        controller.updateSwipeDelete(1)
                    }
                    key.action == KeyAction.TEXT -> {
                        val r = hitTest(p)
                        if (r != null && r.key != key && r.key.action == KeyAction.TEXT) {
                            t.rect = r
                            state.pressed[t.id] = r
                            scheduleLongPress(t)
                        }
                    }
                }
            }
            Mode.SPACE_CURSOR -> {
                var steps = 0
                while (p.x - t.lastX >= cursorStepPx) { steps++; t.lastX += cursorStepPx }
                while (t.lastX - p.x >= cursorStepPx) { steps--; t.lastX -= cursorStepPx }
                if (steps != 0) controller.moveCursor(steps)
            }
            Mode.SWIPE_DELETE -> {
                val words = if (dx < -slopPx) 1 + ((-dx - slopPx) / wordStepPx).toInt() else 0
                controller.updateSwipeDelete(words)
            }
            Mode.POPUP -> state.popup = state.popup?.let { it.copy(selected = it.indexAt(p)) }
            else -> Unit
        }
    }

    private fun up(change: PointerInputChange) {
        val t = tracks.remove(change.id) ?: return
        t.job?.cancel()
        state.pressed.remove(change.id)
        when (t.mode) {
            Mode.KEY -> commit(t)
            Mode.POPUP -> {
                state.popup?.let { p -> p.options.getOrNull(p.selected)?.let { controller.onText(it) } }
                state.popup = null
            }
            Mode.SWIPE_DELETE -> controller.endSwipeDelete()
            else -> Unit
        }
    }

    private fun commit(t: Track) {
        controller.onKey(t.rect.key)
    }

    companion object {
        private const val REPEAT_START_MS = 400L
        private const val MAX_POPUP_COLS = 7
    }
}
