package com.rafyvitto.materialboardplus.engine

/**
 * Tracks which of the active languages the user is currently writing in, from the words they
 * commit. Corrections and predictions in that language get a small boost, so "que" isn't touched
 * in a Spanish sentence and English typos are fixed towards English, without any manual switching.
 */
class LanguageContext(languages: List<String>) {
    private val probs = LinkedHashMap<String, Float>()

    init {
        reset(languages)
    }

    fun reset(languages: List<String>) {
        probs.clear()
        if (languages.isEmpty()) return
        // The first language starts slightly ahead.
        languages.forEachIndexed { i, l -> probs[l] = if (i == 0) 0.6f else 0.4f / (languages.size - 1).coerceAtLeast(1) }
        normalize()
    }

    fun probability(language: String): Float = probs[language] ?: 0f

    val dominant: String? get() = probs.maxByOrNull { it.value }?.key

    /** Updates the estimate with a committed word, given each dictionary's frequency for it. */
    fun observe(frequencies: Map<String, Float>) {
        if (probs.isEmpty()) return
        val known = frequencies.filterValues { it > 0f }
        if (known.isEmpty()) return
        // Words in every language (e.g. "no", "a") tell us little; weight by relative frequency.
        val total = known.values.sum()
        for (lang in probs.keys.toList()) {
            val evidence = (frequencies[lang] ?: 0f) / total
            probs[lang] = probs.getValue(lang) * (1f - RATE) + evidence * RATE
        }
        normalize()
    }

    /** Score bonus (or penalty) for a candidate that belongs to [language]. */
    fun boost(language: String): Float {
        val n = probs.size.coerceAtLeast(1)
        return BOOST * (probability(language) - 1f / n)
    }

    private fun normalize() {
        val sum = probs.values.sum()
        if (sum <= 0f) return
        for (k in probs.keys.toList()) probs[k] = (probs.getValue(k) / sum).coerceIn(0.05f, 0.95f)
    }

    companion object {
        private const val RATE = 0.35f
        private const val BOOST = 0.5f
    }
}
