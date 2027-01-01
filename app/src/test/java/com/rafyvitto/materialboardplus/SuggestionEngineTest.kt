package com.rafyvitto.materialboardplus

import com.rafyvitto.materialboardplus.engine.CandidateKind
import com.rafyvitto.materialboardplus.engine.EditDistance
import com.rafyvitto.materialboardplus.engine.KeyProximity
import com.rafyvitto.materialboardplus.engine.NgramModel
import com.rafyvitto.materialboardplus.engine.SuggestionEngine
import com.rafyvitto.materialboardplus.engine.TextFolding
import com.rafyvitto.materialboardplus.engine.UserHistory
import com.rafyvitto.materialboardplus.engine.WordList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File
import java.io.StringReader
import java.io.StringWriter

/** Runs the real bundled English + Spanish dictionaries through the multilingual engine. */
class SuggestionEngineTest {

    companion object {
        private lateinit var en: WordList
        private lateinit var es: WordList
        private lateinit var enNgrams: NgramModel
        private lateinit var esNgrams: NgramModel

        private fun dict(code: String): File =
            listOf(File("src/main/assets/dict/$code.txt"), File("app/src/main/assets/dict/$code.txt")).first { it.exists() }

        private fun ngrams(code: String): File =
            listOf(File("src/main/assets/dict/${code}_ngrams.txt"), File("app/src/main/assets/dict/${code}_ngrams.txt")).first { it.exists() }

        @BeforeClass
        @JvmStatic
        fun load() {
            en = dict("en").inputStream().use { WordList.parse("en", it) }
            es = dict("es").inputStream().use { WordList.parse("es", it) }
            enNgrams = ngrams("en").inputStream().use { NgramModel.parse("en", it) }
            esNgrams = ngrams("es").inputStream().use { NgramModel.parse("es", it) }
        }
    }

    private fun engine(history: UserHistory = UserHistory()) =
        SuggestionEngine(listOf(en, es), history, KeyProximity.QWERTY, listOf(enNgrams, esNgrams))

    private fun autocorrect(e: SuggestionEngine, typed: String, prev: String? = null): String? =
        e.suggest(typed, prev, autoCorrectEnabled = true).autoCorrect?.text

    @Test
    fun englishTyposAreCorrected() {
        val e = engine()
        assertEquals("the", autocorrect(e, "teh"))
        assertEquals("hello", autocorrect(e, "helo"))
        assertEquals("because", autocorrect(e, "becuase"))
        assertEquals("yesterday", autocorrect(e, "yesterdy"))
    }

    @Test
    fun spanishTyposAndMissingAccentsAreCorrected() {
        val e = engine()
        assertEquals("mañana", autocorrect(e, "manana"))
        assertEquals("corazón", autocorrect(e, "corazon"))
        assertEquals("también", autocorrect(e, "tambien"))
        assertEquals("gracias", autocorrect(e, "grcias"))
    }

    @Test
    fun validWordsInEitherLanguageAreNeverCorrected() {
        val e = engine()
        for (w in listOf("hola", "que", "esta", "house", "casa", "tengo", "where", "porque")) {
            assertNull("$w must not be autocorrected", autocorrect(e, w))
        }
    }

    @Test
    fun capitalizationIsPreserved() {
        val e = engine()
        assertEquals("The", autocorrect(e, "Teh"))
        assertEquals("THE", autocorrect(e, "TEH"))
        assertEquals("Mañana", autocorrect(e, "Manana"))
    }

    @Test
    fun englishContractionsAndI() {
        val e = engine()
        assertEquals("don't", autocorrect(e, "dont"))
        assertEquals("I'm", autocorrect(e, "im"))
        assertEquals("can't", autocorrect(e, "cant"))
        assertEquals("I", autocorrect(e, "i"))
        // Real words that look like contractions stay.
        assertNull(autocorrect(e, "its"))
        assertNull(autocorrect(e, "well"))
    }

    @Test
    fun completionsAreOffered() {
        val r = engine().suggest("tomorr", null, autoCorrectEnabled = true)
        assertTrue(r.candidates.any { it.text == "tomorrow" })
        val es = engine().suggest("graci", null, autoCorrectEnabled = true)
        assertTrue(es.candidates.any { it.text == "gracias" })
    }

    @Test
    fun learnedWordsAreKeptAndBlockedWordsHidden() {
        val h = UserHistory()
        val e = engine(h)
        assertTrue(autocorrect(e, "rafy") != null)
        h.record(null, "rafy", h.learnThreshold)
        assertNull(autocorrect(e, "rafy"))

        h.block("hello")
        val r = e.suggest("helo", null, autoCorrectEnabled = true)
        assertFalse(r.candidates.any { it.text.equals("hello", true) })
    }

    @Test
    fun predictionsUseLearnedWordPairs() {
        val h = UserHistory()
        val e = engine(h)
        repeat(3) { h.record("buenos", "días") }
        val p = e.predict("buenos")
        assertEquals("días", p.first().text)
        assertTrue(p.all { it.kind == CandidateKind.PREDICTION })
    }

    @Test
    fun predictionsUseNgramLanguageModels() {
        val e = engine()
        val triPredict = e.predict("how", "are")
        assertEquals("you", triPredict.first().text)

        val biPredict = e.predict(null, "buenos")
        assertEquals("días", biPredict.first().text)

        val sentenceStarters = e.predict(null, null)
        assertTrue(sentenceStarters.isNotEmpty())
    }

    @Test
    fun languageContextFollowsTheSentence() {
        val e = engine()
        listOf("yo", "quiero", "ir", "a", "la", "playa", "con", "mis", "amigos").forEach { e.onCommitted(it) }
        assertEquals("es", e.languageContext.dominant)
        listOf("I", "want", "to", "go", "to", "the", "beach", "with", "my", "friends", "today").forEach { e.onCommitted(it) }
        assertEquals("en", e.languageContext.dominant)
    }

    @Test
    fun historyRoundTrips() {
        val h = UserHistory()
        h.record("hola", "amigo", 3)
        h.addPersonal("MaterialBoard")
        h.block("badword")
        val out = StringWriter().also { h.writeTo(it) }.toString()
        val copy = UserHistory().apply { readFrom(StringReader(out)) }
        assertTrue(copy.isLearned("amigo"))
        assertTrue(copy.isLearned("materialboard"))
        assertTrue(copy.isBlocked("badword"))
        assertEquals(1, copy.bigramCount("hola", "amigo"))
    }

    @Test
    fun editDistanceFavoursNeighbourKeysAndSwaps() {
        val d = EditDistance(KeyProximity.QWERTY)
        val near = d.distance("tesr", "test", 5f) // r is next to t
        val far = d.distance("tesp", "test", 5f)
        assertTrue(near < far)
        assertEquals(EditDistance.TRANSPOSE, d.distance("teh", "the", 5f), 0.001f)
        assertTrue(d.distance("leter", "letter", 5f) < 0.5f)
    }

    @Test
    fun foldingAndWordDeletion() {
        assertEquals("manana", TextFolding.fold("Mañana"))
        assertEquals("dont", TextFolding.fold("don't"))
        assertEquals("world  ".length, TextFolding.lengthOfLastWords("hello world  ", 1))
        assertEquals("hello world  ".length, TextFolding.lengthOfLastWords("hello world  ", 2))
        assertEquals("!!".length, TextFolding.lengthOfLastWords("hi!!", 1))
    }

    @Test
    fun suggestionsAreFastEnoughForEveryKeystroke() {
        val e = engine()
        val words = listOf("teh", "helo", "manana", "corazon", "yesterdy", "becuase", "graci", "tomorr", "qe", "porqe")
        e.suggest("warmup", null, true)
        val start = System.nanoTime()
        repeat(5) { words.forEach { w -> e.suggest(w, null, true) } }
        val avgMs = (System.nanoTime() - start) / 1e6 / (words.size * 5)
        println("Average suggest(): %.2f ms".format(avgMs))
        assertTrue("suggest() too slow: $avgMs ms", avgMs < 60)
    }
}
