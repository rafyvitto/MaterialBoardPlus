package com.rafyvitto.materialboardplus.keyboard

import com.rafyvitto.materialboardplus.data.OneHandedMode
import com.rafyvitto.materialboardplus.data.SplitKeyboardMode
import kotlin.math.max

/** One keyboard row divided into left and right thumb halves for book-style foldables. */
data class SplitRow(
    val left: List<KeyDef>,
    val right: List<KeyDef>,
) {
    val leftUnits: Float get() = left.sumOf { it.width.toDouble() }.toFloat()
    val rightUnits: Float get() = right.sumOf { it.width.toDouble() }.toFloat()
}

/**
 * Pure-Kotlin ergonomic split-keyboard math for book-style foldables (Z Fold, Pixel Fold, etc.).
 * Divides letter and symbol rows cleanly across the vertical hinge crease into two balanced 5-unit
 * halves, with a dedicated thumb Spacebar on both halves.
 */
object SplitKeyboardMath {
    /** Minimum available keyboard width (dp) treated as an unfolded book-style foldable / wide display. */
    const val UNFOLDED_MIN_WIDTH_DP = 580f

    /** Whether split layout should be active for the current keyboard mode, settings, and screen width. */
    fun shouldSplit(
        mode: SplitKeyboardMode,
        keyboardMode: KeyboardMode,
        oneHanded: OneHandedMode,
        availableWidthDp: Float,
    ): Boolean {
        if (oneHanded != OneHandedMode.OFF) return false
        if (keyboardMode == KeyboardMode.NUMPAD || keyboardMode == KeyboardMode.PHONE) return false
        return when (mode) {
            SplitKeyboardMode.OFF -> false
            SplitKeyboardMode.ALWAYS -> true
            SplitKeyboardMode.AUTO -> availableWidthDp >= UNFOLDED_MIN_WIDTH_DP
        }
    }

    /** Fraction of total width reserved for the central hinge gap. */
    fun gapFraction(availableWidthDp: Float): Float = when {
        availableWidthDp >= 720f -> 0.24f
        availableWidthDp >= UNFOLDED_MIN_WIDTH_DP -> 0.20f
        else -> 0.14f
    }

    /** Splits every row of [layout] into balanced left and right thumb halves. */
    fun splitLayout(layout: KeyboardLayout): List<SplitRow> = layout.rows.map { splitRow(it) }

    /** Splits a single keyboard row into ergonomic left and right halves. */
    fun splitRow(row: List<KeyDef>): SplitRow {
        if (row.isEmpty()) return SplitRow(emptyList(), emptyList())

        // 1. Bottom row containing Spacebar -> duplicate Spacebar onto both thumb halves.
        val spaceIndex = row.indexOfFirst { it.action == KeyAction.SPACE }
        if (spaceIndex >= 0) {
            val spaceKey = row[spaceIndex]
            val beforeSpace = row.subList(0, spaceIndex)
            val afterSpace = row.subList(spaceIndex + 1, row.size)

            val leftPrefix = beforeSpace.mapIndexed { idx, key ->
                when {
                    idx == 0 && (key.action == KeyAction.TO_SYMBOLS || key.action == KeyAction.TO_LETTERS) ->
                        key.copy(width = 1.3f)
                    else -> key.copy(width = 0.9f)
                }
            }
            val leftPrefixUnits = leftPrefix.sumOf { it.width.toDouble() }.toFloat()
            val leftSpaceWidth = (5f - leftPrefixUnits).coerceAtLeast(1.4f)
            val leftHalf = leftPrefix + spaceKey.copy(width = leftSpaceWidth)

            val rightSuffix = afterSpace.map { key ->
                when (key.action) {
                    KeyAction.ENTER -> key.copy(width = 1.8f)
                    else -> key.copy(width = 1.0f)
                }
            }
            val rightSuffixUnits = rightSuffix.sumOf { it.width.toDouble() }.toFloat()
            val rightSpaceWidth = (5f - rightSuffixUnits).coerceAtLeast(1.4f)
            val rightHalf = listOf(spaceKey.copy(width = rightSpaceWidth)) + rightSuffix

            return SplitRow(left = leftHalf, right = rightHalf)
        }

        // 2. Bottom letter / symbol row flanked by a leading modifier (Shift / =\< / ?123) and trailing Backspace.
        val hasLeadingModifier = row.size >= 4 && row.first().type == KeyType.FUNCTION
        val hasTrailingBackspace = row.size >= 4 && row.last().action == KeyAction.BACKSPACE
        if (hasLeadingModifier && hasTrailingBackspace) {
            val leading = row.first().copy(width = 1f)
            val trailing = row.last()
            val inner = row.subList(1, row.lastIndex)
            val leftInnerCount = ((inner.size + 1) / 2).coerceAtMost(4)
            val leftInner = inner.subList(0, leftInnerCount).map { it.copy(width = 1f) }
            val rightInner = inner.subList(leftInnerCount, inner.size).map { it.copy(width = 1f) }
            val backspaceWidth = (5f - rightInner.size).coerceAtLeast(1.25f)
            return SplitRow(
                left = listOf(leading) + leftInner,
                right = rightInner + trailing.copy(width = backspaceWidth),
            )
        }

        // 3. Standard letter, number, or symbol row (e.g. 10 keys -> 5 + 5, 9 keys -> 5 + 4).
        val splitIndex = (row.size + 1) / 2
        return SplitRow(
            left = row.subList(0, splitIndex),
            right = row.subList(splitIndex, row.size),
        )
    }

    /** Computes the maximum single-half unit count across all split rows (5.0 for standard layouts). */
    fun maxHalfUnits(rows: List<SplitRow>): Float =
        rows.fold(0f) { acc, row -> max(acc, max(row.leftUnits, row.rightUnits)) }.coerceAtLeast(1f)
}
