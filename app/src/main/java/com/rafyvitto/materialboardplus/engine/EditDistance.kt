package com.rafyvitto.materialboardplus.engine

import kotlin.math.min

/**
 * Typing-aware weighted Damerau-Levenshtein distance between what was typed and a dictionary word
 * (both already [TextFolding.fold]ed). Costs model real touch-typing mistakes:
 *  - hitting a neighbouring key is cheap, a far-away key is expensive
 *  - doubled / missing double letters are cheap ("leter" -> "letter")
 *  - swapped letters are cheap ("teh" -> "the")
 *  - an extra letter next to its neighbour (hit two keys at once) is cheaper than a random one
 */
class EditDistance(private val proximity: KeyProximity) {

    /** Precomputed substitution costs for ASCII pairs (the hot path of every lookup). */
    private val asciiSub = FloatArray(ASCII * ASCII) { i -> slowSubstitution((i / ASCII).toChar(), (i % ASCII).toChar()) }

    private fun slowSubstitution(t: Char, w: Char): Float {
        if (t == w) return 0f
        val d = proximity.distance(t, w)
        return when {
            d <= 1.2f -> SUB_ADJACENT
            d <= 2.1f -> SUB_NEAR
            else -> SUB_FAR
        }
    }

    fun substitution(t: Char, w: Char): Float =
        if (t.code < ASCII && w.code < ASCII) asciiSub[t.code * ASCII + w.code] else slowSubstitution(t, w)

    private fun adjacent(a: Char, b: Char): Boolean = a != b && substitution(a, b) == SUB_ADJACENT

    private fun deletion(typed: String, i: Int): Float {
        val c = typed[i]
        if (i > 0 && typed[i - 1] == c) return DOUBLE
        val prevNear = i > 0 && adjacent(c, typed[i - 1])
        val nextNear = i + 1 < typed.length && adjacent(c, typed[i + 1])
        return if (prevNear || nextNear) EXTRA_NEIGHBOR else INSERT_DELETE
    }

    private fun insertion(word: String, j: Int): Float =
        if (j > 0 && word[j - 1] == word[j]) DOUBLE else INSERT_DELETE

    /**
     * Returns the weighted distance, or [Float.POSITIVE_INFINITY] as soon as it is certain to
     * exceed [maxCost] (keeps scanning tens of thousands of words per keystroke cheap).
     */
    fun distance(typed: String, word: String, maxCost: Float): Float {
        val n = typed.length
        val m = word.length
        if (n == 0) return m * INSERT_DELETE
        if (m == 0) return n * INSERT_DELETE
        // Length difference alone costs at least this much.
        if (kotlin.math.abs(n - m) * DOUBLE > maxCost) return Float.POSITIVE_INFINITY
        var prev2 = FloatArray(m + 1)
        var prev = FloatArray(m + 1)
        var cur = FloatArray(m + 1)
        prev[0] = 0f
        for (j in 1..m) prev[j] = prev[j - 1] + insertion(word, j - 1)
        for (i in 1..n) {
            val delCost = deletion(typed, i - 1)
            cur[0] = prev[0] + delCost
            var rowMin = cur[0]
            val tc = typed[i - 1]
            for (j in 1..m) {
                val wc = word[j - 1]
                var best = prev[j - 1] + substitution(tc, wc)
                val del = prev[j] + delCost
                if (del < best) best = del
                val ins = cur[j - 1] + insertion(word, j - 1)
                if (ins < best) best = ins
                if (i > 1 && j > 1 && tc == word[j - 2] && typed[i - 2] == wc && tc != wc) {
                    val tr = prev2[j - 2] + TRANSPOSE
                    if (tr < best) best = tr
                }
                cur[j] = best
                rowMin = min(rowMin, best)
            }
            if (rowMin > maxCost) return Float.POSITIVE_INFINITY
            val tmp = prev2
            prev2 = prev
            prev = cur
            cur = tmp
        }
        val result = prev[m]
        return if (result > maxCost) Float.POSITIVE_INFINITY else result
    }

    companion object {
        private const val ASCII = 128
        const val SUB_ADJACENT = 0.55f
        const val SUB_NEAR = 0.85f
        const val SUB_FAR = 1.0f
        const val INSERT_DELETE = 0.9f
        const val EXTRA_NEIGHBOR = 0.6f
        const val DOUBLE = 0.35f
        const val TRANSPOSE = 0.6f
    }
}
