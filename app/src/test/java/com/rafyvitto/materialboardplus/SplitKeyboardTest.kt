package com.rafyvitto.materialboardplus

import com.rafyvitto.materialboardplus.data.OneHandedMode
import com.rafyvitto.materialboardplus.data.SplitKeyboardMode
import com.rafyvitto.materialboardplus.keyboard.FieldKind
import com.rafyvitto.materialboardplus.keyboard.KeyAction
import com.rafyvitto.materialboardplus.keyboard.KeyboardLayouts
import com.rafyvitto.materialboardplus.keyboard.KeyboardMode
import com.rafyvitto.materialboardplus.keyboard.LetterLayout
import com.rafyvitto.materialboardplus.keyboard.SplitKeyboardMath
import com.rafyvitto.materialboardplus.ui.keyboard.computeSplitKeyRects
import com.rafyvitto.materialboardplus.ui.settings.SettingsDestination
import com.rafyvitto.materialboardplus.ui.settings.SettingsSearchCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitKeyboardTest {

    @Test
    fun `split keyboard mode round trips and defaults to auto`() {
        SplitKeyboardMode.entries.forEach { mode ->
            assertEquals(mode, SplitKeyboardMode.fromKey(mode.key))
        }
        assertEquals(SplitKeyboardMode.AUTO, SplitKeyboardMode.fromKey(null))
        assertEquals(SplitKeyboardMode.AUTO, SplitKeyboardMode.fromKey("unknown"))
        assertTrue(SettingsDestination.KEYS in SettingsSearchCatalog.filter("split"))
        assertTrue(SettingsDestination.KEYS in SettingsSearchCatalog.filter("foldable"))
    }

    @Test
    fun `auto split activates on unfolded book foldables and disables on cover screens or one-handed`() {
        // Cover / standard phone screen -> no split in AUTO
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.AUTO, KeyboardMode.LETTERS, OneHandedMode.OFF, 412f))
        // Unfolded book-style foldable (e.g. Z Fold / Pixel Fold) -> split in AUTO
        assertTrue(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.AUTO, KeyboardMode.LETTERS, OneHandedMode.OFF, 680f))
        assertTrue(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.AUTO, KeyboardMode.SYMBOLS, OneHandedMode.OFF, 760f))
        assertTrue(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.AUTO, KeyboardMode.SYMBOLS2, OneHandedMode.OFF, 580f))
        // Numpad & phone pads never split
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.ALWAYS, KeyboardMode.NUMPAD, OneHandedMode.OFF, 760f))
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.ALWAYS, KeyboardMode.PHONE, OneHandedMode.OFF, 760f))
        // One-handed mode overrides split
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.ALWAYS, KeyboardMode.LETTERS, OneHandedMode.RIGHT, 760f))
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.AUTO, KeyboardMode.LETTERS, OneHandedMode.LEFT, 760f))
        // Explicit ALWAYS / OFF overrides
        assertTrue(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.ALWAYS, KeyboardMode.LETTERS, OneHandedMode.OFF, 412f))
        assertFalse(SplitKeyboardMath.shouldSplit(SplitKeyboardMode.OFF, KeyboardMode.LETTERS, OneHandedMode.OFF, 820f))
    }

    @Test
    fun `all letter and symbol layouts split into balanced halves with dual thumb spacebars`() {
        for (letterLayout in LetterLayout.entries) {
            for (numberRow in listOf(false, true)) {
                val layout = KeyboardLayouts.build(KeyboardMode.LETTERS, letterLayout, FieldKind.TEXT, numberRow, showHints = true)
                val splitRows = SplitKeyboardMath.splitLayout(layout)
                assertEquals(layout.rows.size, splitRows.size)
                assertEquals(5f, SplitKeyboardMath.maxHalfUnits(splitRows), 0.001f)

                // Every row has keys on both sides and <= 5 units per half
                splitRows.forEach { row ->
                    assertTrue(row.left.isNotEmpty())
                    assertTrue(row.right.isNotEmpty())
                    assertTrue(row.leftUnits <= 5.01f)
                    assertTrue(row.rightUnits <= 5.01f)
                }

                // Bottom row has a thumb spacebar on the inner edge of BOTH halves
                val bottom = splitRows.last()
                assertEquals(KeyAction.SPACE, bottom.left.last().action)
                assertEquals(KeyAction.SPACE, bottom.right.first().action)
                assertEquals(5f, bottom.leftUnits, 0.001f)
                assertEquals(5f, bottom.rightUnits, 0.001f)
            }
        }

        // Symbols pages also split cleanly with dual spacebars
        for (mode in listOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS2)) {
            val layout = KeyboardLayouts.build(mode, LetterLayout.QWERTY_ES, FieldKind.TEXT, numberRow = false, showHints = true)
            val splitRows = SplitKeyboardMath.splitLayout(layout)
            assertEquals(5f, SplitKeyboardMath.maxHalfUnits(splitRows), 0.001f)
            assertEquals(KeyAction.SPACE, splitRows.last().left.last().action)
            assertEquals(KeyAction.SPACE, splitRows.last().right.first().action)
        }
    }

    @Test
    fun `computeSplitKeyRects keeps a clean centered hinge gap with no overlapping keys`() {
        val layout = KeyboardLayouts.build(KeyboardMode.LETTERS, LetterLayout.QWERTY_ES, FieldKind.TEXT, numberRow = true, showHints = false)
        val widthPx = 1800f
        val rowHeightPx = 150f
        val gapFraction = SplitKeyboardMath.gapFraction(720f)
        val gapPx = widthPx * gapFraction
        val halfWidth = (widthPx - gapPx) / 2f

        val rectRows = computeSplitKeyRects(layout, widthPx, rowHeightPx, gapFraction)
        assertEquals(layout.rows.size, rectRows.size)

        rectRows.forEach { row ->
            // Keys must be ordered left-to-right with zero overlap
            for (i in 1 until row.size) {
                assertTrue(
                    "Overlapping keys at index $i",
                    row[i].left >= row[i - 1].left + row[i - 1].width - 0.01f,
                )
            }
            // No key may intrude into the central hinge gap (halfWidth .. halfWidth + gapPx)
            row.forEach { rect ->
                val right = rect.left + rect.width
                val strictlyLeft = right <= halfWidth + 0.05f
                val strictlyRight = rect.left >= halfWidth + gapPx - 0.05f
                assertTrue("Key ${rect.key.label} intruded into hinge gap", strictlyLeft || strictlyRight)
            }
        }
    }
}
