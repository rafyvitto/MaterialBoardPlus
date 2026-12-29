package com.rafyvitto.materialboardplus.engine

import kotlin.math.min

enum class CandidateKind {
    /** Exactly what the user typed. */
    TYPED,
    /** A fix for a typo (same length give or take a couple of letters). */
    CORRECTION,
    /** A longer word starting with what was typed. */
    COMPLETION,
    /** Next-word prediction (nothing typed yet). */
    PREDICTION,
    EMOJI,
    /** Most recent clipboard item. */
    CLIPBOARD,
}

data class Candidate(
    val text: String,
    val kind: CandidateKind,
    val score: Float = 0f,
    val language: String? = null,
    /** Edit cost from the typed word (corrections only). */
    val cost: Float = 0f,
    /** Normalised dictionary frequency (0..1). */
    val frequency: Float = 0f,
)

data class SuggestionResult(
    val typed: String,
    /** Ranked candidates; index 0 is the primary (centre) suggestion. */
    val candidates: List<Candidate>,
    /** Candidate that will replace the typed word on space/punctuation, if any. */
    val autoCorrect: Candidate?,
    val typedIsValid: Boolean,
) {
    companion object {
        val EMPTY = SuggestionResult("", emptyList(), null, false)
    }
}

/**
 * Multilingual correction and prediction engine. Every active dictionary is searched at once and
 * results are merged, so a sentence can switch between English and Spanish freely: a word that is
 * valid in any active language is never "corrected", and typos are fixed towards the language
 * the user is currently writing in (see [LanguageContext]).
 */
class SuggestionEngine(
    dictionaries: List<WordList>,
    val history: UserHistory,
    proximity: KeyProximity = KeyProximity.QWERTY,
) {
    @Volatile
    var dictionaries: List<WordList> = dictionaries
        private set

    @Volatile
    private var proximity: KeyProximity = proximity

    @Volatile
    private var distance = EditDistance(this.proximity)

    val languageContext = LanguageContext(dictionaries.map { it.language })

    @Volatile
    private var fallbackCache: Map<String, List<String>> = emptyMap()

    fun setDictionaries(list: List<WordList>) {
        dictionaries = list
        synchronized(languageContext) { languageContext.reset(list.map { it.language }) }
        fallbackCache = list.associate { it.language to it.topWords(FALLBACK_PREDICTIONS) }
    }

    fun setProximity(p: KeyProximity) {
        proximity = p
        distance = EditDistance(p)
    }

    init {
        setDictionaries(dictionaries)
    }

    /** True if [word] is in any active dictionary or was learned, and not blocked. */
    fun isValid(word: String): Boolean {
        val lower = word.lowercase()
        if (history.isBlocked(lower)) return false
        return history.isLearned(lower) || dictionaries.any { it.contains(lower) }
    }

    /** Feeds a committed word to the language detector. */
    fun onCommitted(word: String) {
        val freqs = dictionaries.associate { d ->
            val idx = d.indexOf(word)
            d.language to (if (idx >= 0) d.frequency(idx) else 0f)
        }
        synchronized(languageContext) { languageContext.observe(freqs) }
    }

    private fun langBoost(language: String): Float = synchronized(languageContext) { languageContext.boost(language) }

    private fun contextBoost(previous: String?, word: String): Float {
        if (previous.isNullOrEmpty()) return 0f
        val c = history.bigramCount(previous, word)
        return min(MAX_CONTEXT_BOOST, c * 0.12f)
    }

    fun suggest(typed: String, previousWord: String?, autoCorrectEnabled: Boolean, limit: Int = 3): SuggestionResult {
        if (typed.isBlank()) return SuggestionResult.EMPTY
        val lower = typed.lowercase()
        val key = TextFolding.fold(typed)
        val typedCandidate = Candidate(typed, CandidateKind.TYPED)
        if (key.isEmpty() || key.any { !it.isLetter() }) {
            return SuggestionResult(typed, listOf(typedCandidate), null, false)
        }
        val typedValid = isValid(lower)
        val best = HashMap<String, Candidate>()

        fun offer(word: String, kind: CandidateKind, score: Float, language: String?, cost: Float, freq: Float) {
            if (history.isBlocked(word)) return
            val existing = best[word]
            if (existing == null || existing.score < score) best[word] = Candidate(word, kind, score, language, cost, freq)
        }

        val n = key.length
        val maxCost = when {
            n <= 2 -> 1.0f
            n <= 4 -> 1.4f
            n <= 7 -> 2.0f
            else -> 2.6f
        }
        val lenSlack = if (n <= 3) 1 else 2
        val dist = distance
        val firstChars = buildSet {
            addAll(proximity.neighbors(key[0]))
            if (n > 1) add(key[1]) // swapped first two letters
        }

        for (dict in dictionaries) {
            val lb = langBoost(dict.language)
            for (c in firstChars) {
                dict.forEachInBucket(c, n - lenSlack, n + lenSlack) { idx ->
                    val d = dist.distance(key, dict.folded(idx), maxCost)
                    if (d.isFinite()) {
                        val w = dict.word(idx)
                        val cost = if (w == lower) 0f else if (d == 0f) ACCENT_COST else d + MISMATCH_COST
                        val exactBonus = if (w == lower) EXACT_BONUS else 0f
                        val score = dict.frequency(idx) * FREQ_WEIGHT - cost * COST_WEIGHT + lb + exactBonus + contextBoost(previousWord, w)
                        offer(w, if (w == lower) CandidateKind.TYPED else CandidateKind.CORRECTION, score, dict.language, cost, dict.frequency(idx))
                    }
                }
            }
            // Completions: longer words that start with what was typed.
            var scanned = 0
            dict.forEachWithPrefix(key) { idx ->
                scanned++
                val f = dict.folded(idx)
                if (f.length > n && scanned < MAX_PREFIX_SCAN) {
                    val w = dict.word(idx)
                    val score = dict.frequency(idx) * FREQ_WEIGHT - COMPLETION_COST - (f.length - n) * 0.02f + lb + contextBoost(previousWord, w)
                    offer(w, CandidateKind.COMPLETION, score, dict.language, 0f, dict.frequency(idx))
                }
            }
        }

        // Personal / learned words.
        for ((w, count) in history.validWords()) {
            val f = TextFolding.fold(w)
            val freq = min(0.95f, 0.55f + 0.05f * count)
            if (f.length > n && f.startsWith(key)) {
                offer(w, CandidateKind.COMPLETION, freq - COMPLETION_COST - (f.length - n) * 0.02f + contextBoost(previousWord, w), null, 0f, freq)
            } else if (kotlin.math.abs(f.length - n) <= lenSlack) {
                val d = dist.distance(key, f, maxCost)
                if (d.isFinite()) {
                    val cost = if (w == lower) 0f else if (d == 0f) ACCENT_COST else d + MISMATCH_COST
                    val exactBonus = if (w == lower) EXACT_BONUS else 0f
                    offer(w, if (w == lower) CandidateKind.TYPED else CandidateKind.CORRECTION, freq - cost * COST_WEIGHT + exactBonus + contextBoost(previousWord, w), null, cost, freq)
                }
            }
        }

        val ranked = best.values.sortedByDescending { it.score }

        // ---- Autocorrect decision ----------------------------------------------------------
        var auto: Candidate? = null
        if (autoCorrectEnabled) {
            val topFix = ranked.firstOrNull { it.kind == CandidateKind.CORRECTION }
            if (!typedValid && topFix != null && n >= 2 && topFix.cost <= maxAutoCost(n) && topFix.score >= MIN_AUTOCORRECT_SCORE) {
                auto = topFix
            }
            if (typedValid) auto = contractionFix(lower) ?: rareVariantFix(lower, ranked) ?: auto
        }

        // ---- Display order: primary first --------------------------------------------------
        val out = ArrayList<Candidate>(limit + 1)
        fun display(c: Candidate): Candidate {
            val dict = dictionaries.firstOrNull { it.language == c.language }
            val shown = dict?.display(c.text) ?: c.text
            return c.copy(text = TextFolding.applyCase(typed, shown))
        }
        val typedShown = if (typedValid) {
            val dict = dictionaries.firstOrNull { it.contains(lower) }
            typedCandidate.copy(text = TextFolding.applyCase(typed, dict?.display(lower) ?: typed))
        } else {
            typedCandidate
        }
        // English "i" -> "I" style fixes of an otherwise valid word.
        if (auto == null && typedValid && autoCorrectEnabled && typedShown.text != typed && typedShown.text.equals(typed, ignoreCase = true)) {
            auto = Candidate(typedShown.text, CandidateKind.CORRECTION, 1f, null, 0f)
        }
        when {
            auto != null -> {
                out += display(auto)
                out += typedCandidate
            }
            typedValid -> out += typedShown
            else -> {
                // Not a word and not confident enough to autocorrect: best guess in the centre,
                // the literal text right next to it.
                ranked.firstOrNull { it.kind != CandidateKind.TYPED }?.let { out += display(it) }
                out += typedCandidate
            }
        }
        for (c in ranked) {
            if (out.size >= limit) break
            val shown = display(c)
            if (out.none { it.text.equals(shown.text, ignoreCase = true) }) out += shown
        }
        return SuggestionResult(
            typed = typed,
            candidates = out,
            autoCorrect = auto?.let { out.first() },
            typedIsValid = typedValid,
        )
    }

    /**
     * Word lists built from real-world text contain common misspellings ("manana", "corazon",
     * "helo"). A rare typed word is still corrected when an almost identical word is far more
     * common: accent-only variants need ~20x the frequency, other small edits ~200x. Words the
     * user learned are never touched, and frequent pairs like "esta" / "está" are left alone.
     */
    private fun rareVariantFix(lower: String, ranked: List<Candidate>): Candidate? {
        if (history.isLearned(lower)) return null
        val typedFreq = dictionaries.maxOfOrNull { d -> d.indexOf(lower).let { if (it >= 0) d.frequency(it) else 0f } } ?: return null
        return ranked.firstOrNull { c ->
            c.kind == CandidateKind.CORRECTION && (
                (c.cost <= ACCENT_COST + 0.01f && typedFreq < 0.65f && c.frequency - typedFreq >= 0.18f) ||
                    (c.cost <= 0.6f && typedFreq < 0.5f && c.frequency - typedFreq >= 0.3f)
                )
        }
    }

    /** "dont" -> "don't", "im" -> "I'm", even where the apostrophe-less form is a (rare) word. */
    private fun contractionFix(lower: String): Candidate? {
        if (lower in CONTRACTION_EXCEPTIONS || lower.any { TextFolding.isApostrophe(it) }) return null
        for (dict in dictionaries) {
            val typedIdx = dict.indexOf(lower)
            val typedFreq = if (typedIdx >= 0) dict.frequency(typedIdx) else 0f
            for (idx in dict.withFolded(lower)) {
                val w = dict.word(idx)
                if (w.any { TextFolding.isApostrophe(it) } && dict.frequency(idx) - typedFreq > 0.2f) {
                    return Candidate(w, CandidateKind.CORRECTION, 1f, dict.language, ACCENT_COST)
                }
            }
        }
        return null
    }

    /** Next-word predictions after [previousWord] (null at the start of the text). */
    fun predict(previousWord: String?, limit: Int = 3): List<Candidate> {
        val out = LinkedHashMap<String, Candidate>()
        if (!previousWord.isNullOrBlank()) {
            for ((w, c) in history.nextWords(previousWord, limit * 2)) {
                val shown = dictionaries.firstOrNull { it.contains(w) }?.display(w) ?: w
                out.putIfAbsent(shown.lowercase(), Candidate(shown, CandidateKind.PREDICTION, c.toFloat()))
                if (out.size >= limit) break
            }
        }
        if (out.size < limit) {
            val lang = synchronized(languageContext) { languageContext.dominant }
            val dict = dictionaries.firstOrNull { it.language == lang } ?: dictionaries.firstOrNull()
            val fallback = fallbackCache[dict?.language].orEmpty()
            for (w in fallback) {
                if (out.size >= limit) break
                if (history.isBlocked(w) || w.equals(previousWord, ignoreCase = true)) continue
                val shown = dict?.display(w) ?: w
                out.putIfAbsent(shown.lowercase(), Candidate(shown, CandidateKind.PREDICTION))
            }
        }
        return out.values.take(limit)
    }

    companion object {
        const val FREQ_WEIGHT = 1.0f
        const val COST_WEIGHT = 1.0f
        const val EXACT_BONUS = 0.35f
        const val ACCENT_COST = 0.1f
        /** Any non-accent edit costs a little extra on top of its edit weight. */
        const val MISMATCH_COST = 0.05f
        const val COMPLETION_COST = 0.3f
        const val MAX_CONTEXT_BOOST = 0.35f
        const val MIN_AUTOCORRECT_SCORE = -0.35f
        const val MAX_PREFIX_SCAN = 4000
        const val FALLBACK_PREDICTIONS = 12

        fun maxAutoCost(n: Int): Float = when {
            n <= 3 -> 0.9f
            n <= 5 -> 1.25f
            n <= 8 -> 1.8f
            else -> 2.4f
        }

        /** Real words that must not be "fixed" into a contraction. */
        val CONTRACTION_EXCEPTIONS = setOf(
            "its", "ill", "well", "were", "shell", "hell", "wed", "id", "lets", "hed", "shed", "wont", "hes", "shes",
        )
    }
}
