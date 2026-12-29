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
}
