package com.rafyvitto.materialboardplus.engine

import java.io.BufferedReader
import java.io.InputStream
import kotlin.math.ln
import kotlin.math.max

/**
 * An in-memory word-frequency dictionary for one language, indexed for fast fuzzy lookup:
 * buckets by first folded letter and length for corrections, and a folded-sorted index for
 * prefix completions.
 *
 * File format: one `word<TAB>count` per line, `#` comments, most frequent first (not required).
 */
class WordList(val language: String, entries: List<Pair<String, Long>>) {

    val size: Int
    private val words: Array<String>
    private val folded: Array<String>
    /** ln(count) / ln(maxCount): 0..1, so common words score close to 1. */
    private val freq: FloatArray
    private val exact = HashMap<String, Int>()
    private val byFolded = HashMap<String, IntArray>()
    /** first folded char -> words of that length (index = length, capped). */
    private val buckets = HashMap<Char, Array<IntArray>>()
    /** Indices sorted by folded form for prefix search. */
    private val sorted: IntArray

    init {
        // Merge duplicates, keep the highest count.
        val merged = LinkedHashMap<String, Long>()
        for ((w, c) in entries) {
            val key = w.lowercase()
            if (key.isEmpty()) continue
            merged[key] = max(merged[key] ?: 0L, c)
        }
        size = merged.size
        words = Array(size) { "" }
        folded = Array(size) { "" }
        freq = FloatArray(size)
        val maxCount = max(2L, merged.values.maxOrNull() ?: 2L)
        val lnMax = ln(maxCount.toDouble())
        var i = 0
        val foldedLists = HashMap<String, MutableList<Int>>()
        val bucketLists = HashMap<Char, Array<MutableList<Int>>>()
        for ((w, c) in merged) {
            words[i] = w
            val f = TextFolding.fold(w)
            folded[i] = f
            freq[i] = (ln(max(1L, c).toDouble()) / lnMax).toFloat().coerceIn(0f, 1f)
            exact[w] = i
            foldedLists.getOrPut(f) { mutableListOf() }.add(i)
            if (f.isNotEmpty()) {
                val arr = bucketLists.getOrPut(f[0]) { Array(MAX_LEN + 1) { mutableListOf() } }
                arr[f.length.coerceAtMost(MAX_LEN)].add(i)
            }
            i++
        }
        foldedLists.forEach { (k, v) -> byFolded[k] = v.toIntArray() }
        bucketLists.forEach { (k, v) -> buckets[k] = Array(v.size) { v[it].toIntArray() } }
        sorted = (0 until size).sortedWith(compareBy { folded[it] }).toIntArray()
    }

    fun word(index: Int) = words[index]
    fun folded(index: Int) = folded[index]
    fun frequency(index: Int) = freq[index]

    fun indexOf(word: String): Int = exact[word.lowercase()] ?: -1
    fun contains(word: String) = indexOf(word) >= 0

    /** All words whose folded form equals [foldedKey] (e.g. "esta" -> esta, está). */
    fun withFolded(foldedKey: String): IntArray = byFolded[foldedKey] ?: EMPTY

    /** Words starting with [first] whose length is within [minLen]..[maxLen]. */
    inline fun forEachInBucket(first: Char, minLen: Int, maxLen: Int, action: (Int) -> Unit) {
        val arr = bucket(first) ?: return
        for (len in minLen.coerceAtLeast(1)..maxLen.coerceAtMost(MAX_LEN)) {
            for (idx in arr[len]) action(idx)
        }
    }

    fun bucket(first: Char): Array<IntArray>? = buckets[first]

    /** Calls [action] for every word whose folded form starts with [foldedPrefix]. */
    inline fun forEachWithPrefix(foldedPrefix: String, action: (Int) -> Unit) {
        var pos = lowerBound(foldedPrefix)
        while (pos < size) {
            val idx = sortedAt(pos)
            if (!folded(idx).startsWith(foldedPrefix)) break
            action(idx)
            pos++
        }
    }

    fun sortedAt(pos: Int) = sorted[pos]

    fun lowerBound(key: String): Int {
        var lo = 0
        var hi = size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (folded[sorted[mid]] < key) lo = mid + 1 else hi = mid
        }
        return lo
    }

    /** Most frequent words, used as fallback predictions. */
    fun topWords(count: Int): List<String> =
        (0 until size).sortedByDescending { freq[it] }.take(count).map { words[it] }

    /** Display form: English "i" and "i'm" are always capitalised. */
    fun display(word: String): String =
        if (language == "en" && (word == "i" || word.startsWith("i'"))) word.replaceFirstChar { it.uppercaseChar() } else word

    companion object {
        const val MAX_LEN = 32
        private val EMPTY = IntArray(0)

        fun parse(language: String, input: InputStream): WordList =
            input.bufferedReader(Charsets.UTF_8).use { parse(language, it) }

        fun parse(language: String, reader: BufferedReader): WordList {
            val entries = ArrayList<Pair<String, Long>>(60_000)
            reader.forEachLine { line ->
                if (line.isBlank() || line.startsWith("#")) return@forEachLine
                val tab = line.indexOf('\t')
                if (tab <= 0) {
                    entries += line.trim() to 1L
                } else {
                    entries += line.substring(0, tab) to (line.substring(tab + 1).trim().toLongOrNull() ?: 1L)
                }
            }
            return WordList(language, entries)
        }
    }
}
