package com.rafyvitto.materialboardplus

import com.rafyvitto.materialboardplus.engine.NgramModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

class NgramModelTest {

    companion object {
        private lateinit var enNgrams: NgramModel
        private lateinit var esNgrams: NgramModel

        private fun ngramFile(code: String): File =
            listOf(
                File("src/main/assets/dict/${code}_ngrams.txt"),
                File("app/src/main/assets/dict/${code}_ngrams.txt"),
            ).first { it.exists() }

        @BeforeClass
        @JvmStatic
        fun load() {
            enNgrams = ngramFile("en").inputStream().use { NgramModel.parse("en", it) }
            esNgrams = ngramFile("es").inputStream().use { NgramModel.parse("es", it) }
        }
    }

    @Test
    fun parseLoadsBigramsAndTrigrams() {
        assertTrue("English bigrams present", enNgrams.bigramCount > 0)
        assertTrue("English trigrams present", enNgrams.trigramCount > 0)
        assertTrue("Spanish bigrams present", esNgrams.bigramCount > 0)
        assertTrue("Spanish trigrams present", esNgrams.trigramCount > 0)
    }

    @Test
    fun sentenceStartPriors() {
        val enStarts = enNgrams.predict(null, null, limit = 5)
        assertTrue(enStarts.any { it.word == "I" })
        assertTrue(enStarts.any { it.word == "The" })

        val esStarts = esNgrams.predict(null, null, limit = 5)
        assertTrue(esStarts.any { it.word == "Hola" || it.word == "Qué" || it.word == "Buenos" })
    }

    @Test
    fun bigramPredictions() {
        val esPredictions = esNgrams.predict(null, "buenos", limit = 5)
        assertTrue(esPredictions.any { it.word.lowercase() == "días" })

        val enPredict = enNgrams.predict(null, "how", limit = 5)
        assertTrue(enPredict.any { it.word.lowercase() == "are" })
    }

    @Test
    fun trigramPredictions() {
        val triPredict = enNgrams.predict("how", "are", limit = 5)
        assertTrue(triPredict.any { it.word.lowercase() == "you" })
        assertEquals("you", triPredict.first().word.lowercase())

        val triEs = esNgrams.predict("hola", "cómo", limit = 5)
        assertTrue(triEs.any { it.word.lowercase() == "estás" })
    }

    @Test
    fun accentFoldedContextLookup() {
        // Typing "como" without accent matches "cómo" trigram key "hola cómo" -> "estás"
        val foldPredict = esNgrams.predict("hola", "como", limit = 5)
        assertTrue(foldPredict.any { it.word.lowercase() == "estás" })
    }

    @Test
    fun contextScoreCalculation() {
        val triScore = enNgrams.contextScore("how", "are", "you")
        assertTrue("Trigram score > 0", triScore > 0f)

        val biScore = esNgrams.contextScore(null, "buenos", "días")
        assertTrue("Bigram score > 0", biScore > 0f)
    }
}
