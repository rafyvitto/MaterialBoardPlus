package com.rafyvitto.materialboardplus.engine

import java.io.Reader
import java.io.Writer
import java.util.concurrent.ConcurrentHashMap

/**
 * Everything the keyboard learns on-device: personal words, word pairs (for next-word prediction
 * and in-context ranking) and words the user asked never to be suggested. Nothing leaves the phone.
 */
class UserHistory {
    /** word (as typed, lower-case unless it was capitalised mid-sentence) -> times used. */
    private val words = ConcurrentHashMap<String, Int>()
    /** Words explicitly added to the personal dictionary (always valid). */
    private val personal = ConcurrentHashMap.newKeySet<String>()
    /** "previous\u0001next" -> times seen. */
    private val bigrams = ConcurrentHashMap<String, Int>()
    private val blocked = ConcurrentHashMap.newKeySet<String>()

    @Volatile
    var dirty = false
        private set

    /** Words typed at least this many times count as valid (are no longer autocorrected). */
    val learnThreshold = 2

    fun wordCount(word: String): Int = words[word.lowercase()] ?: 0

    fun isLearned(word: String): Boolean {
        val k = word.lowercase()
        return k in personal || (words[k] ?: 0) >= learnThreshold
    }

    fun isBlocked(word: String) = word.lowercase() in blocked

    fun learnedWords(): List<Pair<String, Int>> =
        words.entries.filter { it.value >= learnThreshold || it.key in personal }
            .map { it.key to it.value }
            .plus(personal.filter { !words.containsKey(it) }.map { it to learnThreshold })
            .sortedBy { it.first }

    fun blockedWords(): List<String> = blocked.sorted()

    /** Records a committed word and the word before it. */
    fun record(previous: String?, word: String, weight: Int = 1) {
        val w = word.lowercase()
        if (w.isBlank() || w.length > 32) return
        words.merge(w, weight, Int::plus)
        if (!previous.isNullOrBlank()) bigrams.merge(key(previous, w), 1, Int::plus)
        dirty = true
    }

    fun addPersonal(word: String) {
        val w = word.trim().lowercase()
        if (w.isEmpty()) return
        personal += w
        blocked -= w
        dirty = true
    }

    fun remove(word: String) {
        val w = word.lowercase()
        words.remove(w)
        personal.remove(w)
        bigrams.keys.removeIf { it.startsWith("$w\u0001") || it.endsWith("\u0001$w") }
        dirty = true
    }

    fun block(word: String) {
        val w = word.lowercase()
        remove(w)
        blocked += w
        dirty = true
    }

    fun unblock(word: String) {
        blocked -= word.lowercase()
        dirty = true
    }

    fun bigramCount(previous: String, word: String): Int = bigrams[key(previous, word.lowercase())] ?: 0

    /** Words that most often followed [previous]. */
    fun nextWords(previous: String, limit: Int): List<Pair<String, Int>> {
        val prefix = previous.lowercase() + "\u0001"
        return bigrams.entries.asSequence()
            .filter { it.key.startsWith(prefix) }
            .map { it.key.substring(prefix.length) to it.value }
            .filter { !isBlocked(it.first) }
            .sortedByDescending { it.second }
            .take(limit)
            .toList()
    }

    /** Valid learned / personal words with their use counts (for fuzzy matching and completion). */
    fun validWords(): List<Pair<String, Int>> {
        val out = HashMap<String, Int>()
        words.forEach { (k, v) -> if (v >= learnThreshold) out[k] = v }
        personal.forEach { out.merge(it, learnThreshold, ::maxOf) }
        return out.entries.filter { !isBlocked(it.key) }.map { it.key to it.value }
    }

    fun clear() {
        words.clear(); personal.clear(); bigrams.clear(); blocked.clear()
        dirty = true
    }

    private fun key(previous: String, word: String) = previous.lowercase() + "\u0001" + word

    // ---- Persistence: simple line format, one record per line ----------------------------------

    fun writeTo(writer: Writer) {
        writer.write("v1\n")
        words.forEach { (k, v) -> writer.write("w\t$k\t$v\n") }
        personal.forEach { writer.write("p\t$it\n") }
        bigrams.forEach { (k, v) ->
            val (a, b) = k.split('\u0001', limit = 2).let { it[0] to it.getOrElse(1) { "" } }
            writer.write("b\t$a\t$b\t$v\n")
        }
        blocked.forEach { writer.write("x\t$it\n") }
        writer.flush()
        dirty = false
    }

    fun readFrom(reader: Reader) {
        reader.buffered().forEachLine { line ->
            val p = line.split('\t')
            when (p[0]) {
                "w" -> if (p.size >= 3) words[p[1]] = p[2].toIntOrNull() ?: 1
                "p" -> if (p.size >= 2) personal += p[1]
                "b" -> if (p.size >= 4) bigrams[key(p[1], p[2])] = p[3].toIntOrNull() ?: 1
                "x" -> if (p.size >= 2) blocked += p[1]
            }
        }
        dirty = false
    }
}
