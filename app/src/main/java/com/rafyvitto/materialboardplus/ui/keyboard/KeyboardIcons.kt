package com.rafyvitto.materialboardplus.ui.keyboard

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Shift glyphs: outlined arrow (off), filled arrow (one-shot), filled arrow with bar (caps lock). */
object KeyboardIcons {
    private fun shift(filled: Boolean, bar: Boolean): ImageVector =
        ImageVector.Builder("shift_${filled}_$bar", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = if (filled) SolidColor(androidx.compose.ui.graphics.Color.Black) else null,
                stroke = SolidColor(androidx.compose.ui.graphics.Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3.5f)
                lineTo(3.5f, 12.5f)
                horizontalLineTo(8f)
                verticalLineTo(if (bar) 16.5f else 19.5f)
                horizontalLineTo(16f)
                verticalLineTo(12.5f)
                horizontalLineTo(20.5f)
                close()
            }
            if (bar) {
                path(fill = SolidColor(androidx.compose.ui.graphics.Color.Black)) {
                    moveTo(8f, 18.5f)
                    horizontalLineTo(16f)
                    verticalLineTo(20.5f)
                    horizontalLineTo(8f)
                    close()
                }
            }
        }.build()

    val ShiftOff: ImageVector by lazy { shift(filled = false, bar = false) }
    val ShiftOn: ImageVector by lazy { shift(filled = true, bar = false) }
    val CapsLock: ImageVector by lazy { shift(filled = true, bar = true) }

    /** Split keyboard glyph: two compact key halves separated by a vertical crease gap. */
    val SplitKeyboard: ImageVector by lazy {
        ImageVector.Builder("split_keyboard", 24.dp, 24.dp, 24f, 24f).apply {
            val stroke = SolidColor(androidx.compose.ui.graphics.Color.Black)
            val fill = SolidColor(androidx.compose.ui.graphics.Color.Black)
            // Left half frame
            path(stroke = stroke, strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(2.5f, 7f)
                horizontalLineTo(9.8f)
                verticalLineTo(17f)
                horizontalLineTo(2.5f)
                close()
            }
            // Right half frame
            path(stroke = stroke, strokeLineWidth = 1.7f, strokeLineJoin = StrokeJoin.Round) {
                moveTo(14.2f, 7f)
                horizontalLineTo(21.5f)
                verticalLineTo(17f)
                horizontalLineTo(14.2f)
                close()
            }
            // Left mini keys + thumb bar
            path(fill = fill) {
                moveTo(4.2f, 9.2f); horizontalLineTo(5.8f); verticalLineTo(10.8f); horizontalLineTo(4.2f); close()
                moveTo(6.8f, 9.2f); horizontalLineTo(8.4f); verticalLineTo(10.8f); horizontalLineTo(6.8f); close()
                moveTo(4.2f, 13.4f); horizontalLineTo(8.4f); verticalLineTo(15.0f); horizontalLineTo(4.2f); close()
            }
            // Right mini keys + thumb bar
            path(fill = fill) {
                moveTo(15.6f, 9.2f); horizontalLineTo(17.2f); verticalLineTo(10.8f); horizontalLineTo(15.6f); close()
                moveTo(18.2f, 9.2f); horizontalLineTo(19.8f); verticalLineTo(10.8f); horizontalLineTo(18.2f); close()
                moveTo(15.6f, 13.4f); horizontalLineTo(19.8f); verticalLineTo(15.0f); horizontalLineTo(15.6f); close()
            }
        }.build()
    }
}
