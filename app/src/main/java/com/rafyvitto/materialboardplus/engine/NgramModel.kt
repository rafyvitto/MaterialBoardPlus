package com.rafyvitto.materialboardplus.engine

import java.io.InputStream
import java.io.Reader

/** A single next-word prediction with normalized probability weight in (0..1]. */
data class NgramEntry(
    val word: String,
    val score: Float,
)

/**
 * Compact, immutable, O(1)-lookup bundled N-gram language model for one language.
 *
 * Supports:
 * - Sentence-start priors (`1\tword:score,...`) when there is no previous word
 * - Bigrams (`2\tprev1\tnext:score,...`)
 * - Trigrams (`3\tprev2 prev1\tnext:score,...`)
 *
 * Lookups also match accent-folded context keys so typing e.g. "como" still matches "cómo" bigrams.
 */
class NgramModel(
    val language: String,
    private val starts: List<NgramEntry>,
    private val bigrams: Map<String, List<NgramEntry>>,
    private val trigrams: Map<String, List<NgramEntry>>,
) {
    private val bigramLookup: Map<String, Map<String, Float>> =
        bigrams.mapValues { (_, entries) -> entries.associate { it.word.lowercase() to it.score } }

    private val trigramLookup: Map<String, Map<String, Float>> =
        trigrams.mapValues { (_, entries) -> entries.associate { it.word.lowercase() to it.score } }

    val bigramCount: Int get() = bigrams.size
    val trigramCount: Int get() = trigrams.size

    /**
     * Normalized contextual score in [0, 1] for [word] given up to two preceding words.
     * Trigram evidence carries higher weight than bigram evidence.
     */
    fun contextScore(prev2: String?, prev1: String?, word: String): Float {
        if (prev1.isNullOrBlank()) return 0f
        val target = word.lowercase()
        val p1 = normalizeContext(prev1)
        val bi = bigramLookup[p1]?.get(target) ?: 0f
        val tri = if (!prev2.isNullOrBlank()) {
            val key = "${normalizeContext(prev2)} $p1"
            trigramLookup[key]?.get(target) ?: 0f
        } else {
            0f
        }
        return when {
            tri > 0f && bi > 0f -> (tri * 0.72f + bi * 0.28f).coerceAtMost(1f)
            tri > 0f -> tri
            else -> bi * 0.78f
        }
    }

    /**
     * Ranked next-word candidates given optional [prev2] and [prev1].
     * When [prev1] is null/blank, returns sentence-start priors.
     */
    fun predict(prev2: String?, prev1: String?, limit: Int = 6): List<NgramEntry> {
        if (prev1.isNullOrBlank()) return starts.take(limit)
        val p1 = normalizeContext(prev1)
        val merged = LinkedHashMap<String, NgramEntry>()

        if (!prev2.isNullOrBlank()) {
            val triKey = "${normalizeContext(prev2)} $p1"
            trigrams[triKey]?.forEach { entry ->
                val k = entry.word.lowercase()
                merged[k] = NgramEntry(entry.word, entry.score * TRIGRAM_WEIGHT)
            }
        }
        bigrams[p1]?.forEach { entry ->
            val k = entry.word.lowercase()
            val existing = merged[k]
            if (existing == null) {
                merged[k] = NgramEntry(entry.word, entry.score * BIGRAM_WEIGHT)
            } else {
                // Blend reinforcing bigram signal into an existing trigram hit.
                merged[k] = existing.copy(score = existing.score + entry.score * 0.25f)
            }
        }

        return merged.values
            .sortedByDescending { it.score }
            .take(limit)
    }

    companion object {
        private const val TRIGRAM_WEIGHT = 1.45f
        private const val BIGRAM_WEIGHT = 1.0f

        private fun normalizeContext(word: String): String = TextFolding.fold(word.trim())

        fun parse(language: String, stream: InputStream): NgramModel =
            stream.bufferedReader().use { parse(language, it) }

        fun parse(language: String, reader: Reader): NgramModel {
            val starts = ArrayList<NgramEntry>()
            val bigrams = HashMap<String, List<NgramEntry>>()
            val trigrams = HashMap<String, List<NgramEntry>>()

            reader.buffered().forEachLine { raw ->
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) return@forEachLine
                val parts = line.split('\t')
                when (parts[0]) {
                    "1" -> if (parts.size >= 2) {
                        starts.addAll(parseEntries(parts[1]))
                    }
                    "2" -> if (parts.size >= 3) {
                        val key = normalizeContext(parts[1])
                        if (key.isNotEmpty()) {
                            val entries = parseEntries(parts[2])
                            if (entries.isNotEmpty()) bigrams[key] = mergeEntries(bigrams[key], entries)
                        }
                    }
                    "3" -> if (parts.size >= 3) {
                        val words = parts[1].trim().split(' ').filter { it.isNotBlank() }
                        if (words.size == 2) {
                            val key = "${normalizeContext(words[0])} ${normalizeContext(words[1])}"
                            val entries = parseEntries(parts[2])
                            if (entries.isNotEmpty()) trigrams[key] = mergeEntries(trigrams[key], entries)
                        }
                    }
                }
            }

            return NgramModel(
                language = language,
                starts = starts.sortedByDescending { it.score },
                bigrams = bigrams,
                trigrams = trigrams,
            )
        }

        private fun parseEntries(spec: String): List<NgramEntry> {
            val out = ArrayList<NgramEntry>()
            for (token in spec.split(',')) {
                val trimmed = token.trim()
                if (trimmed.isEmpty()) continue
                val sep = trimmed.lastIndexOf(':')
                val word = if (sep > 0) trimmed.substring(0, sep).trim() else trimmed
                val weight = if (sep > 0) {
                    (trimmed.substring(sep + 1).trim().toFloatOrNull() ?: 50f).coerceIn(1f, 100f) / 100f
                } else {
                    0.5f
                }
                if (word.isNotEmpty()) out += NgramEntry(word, weight)
            }
            return out
        }

        private fun mergeEntries(existing: List<NgramEntry>?, incoming: List<NgramEntry>): List<NgramEntry> {
            if (existing == null) return incoming
            val map = LinkedHashMap<String, NgramEntry>()
            for (e in existing) map[e.word.lowercase()] = e
            for (e in incoming) {
                val k = e.word.lowercase()
                val prev = map[k]
                if (prev == null || e.score > prev.score) map[k] = e
            }
            return map.values.sortedByDescending { it.score }
        }
    }
}
