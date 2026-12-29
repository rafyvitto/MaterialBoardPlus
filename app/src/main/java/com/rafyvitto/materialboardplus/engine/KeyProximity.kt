package com.rafyvitto.materialboardplus.engine

import kotlin.math.sqrt

/**
 * Physical key positions (in key-width units) of the active letter layout. Substituting a letter
 * with one of its neighbours ("fat finger") is much cheaper than with a far-away letter.
 */
class KeyProximity(rows: List<String>, rowOffsets: List<Float>) {
    private val xs = HashMap<Char, Float>()
    private val ys = HashMap<Char, Float>()

    init {
        rows.forEachIndexed { r, row ->
            row.forEachIndexed { c, ch ->
                val key = TextFolding.foldChar(ch)
                // First occurrence wins (ñ folds to n, keep n's own position).
                if (key !in xs) {
                    xs[key] = c + rowOffsets.getOrElse(r) { 0f }
                    ys[key] = r.toFloat()
                }
            }
        }
    }

    /** Euclidean distance between two (folded) keys, or [Float.MAX_VALUE] when unknown. */
    fun distance(a: Char, b: Char): Float {
        if (a == b) return 0f
        val ax = xs[a] ?: return Float.MAX_VALUE
        val bx = xs[b] ?: return Float.MAX_VALUE
        val dx = ax - bx
        val dy = ys.getValue(a) - ys.getValue(b)
        return sqrt(dx * dx + dy * dy)
    }

    /** Keys within [radius] of [c], including [c] itself. */
    fun neighbors(c: Char, radius: Float = 1.2f): List<Char> {
        val key = TextFolding.foldChar(c)
        if (key !in xs) return listOf(key)
        return xs.keys.filter { distance(key, it) <= radius }
    }

    companion object {
        val QWERTY = KeyProximity(listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm"), listOf(0f, 0.5f, 1.5f))

        fun forRows(rows: List<String>): KeyProximity {
            if (rows.size < 3) return QWERTY
            // Standard row stagger of a phone keyboard.
            return KeyProximity(rows, listOf(0f, 0.5f, 1.5f))
        }
    }
}
