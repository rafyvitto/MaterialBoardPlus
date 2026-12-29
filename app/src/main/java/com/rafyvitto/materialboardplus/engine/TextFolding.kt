package com.rafyvitto.materialboardplus.engine

import java.text.Normalizer

/**
 * Accent / case / apostrophe folding used for fuzzy matching, so that "manana" finds "mañana",
 * "esta" finds "está" and "dont" finds "don't".
 */
object TextFolding {
    private val combiningMarks = Regex("\\p{Mn}+")

    fun isApostrophe(c: Char) = c == '\'' || c == '’'

    /** Lower-cases, strips diacritics and removes apostrophes. */
    fun fold(s: String): String {
        var ascii = true
        for (c in s) if (c.code > 0x7F || isApostrophe(c)) { ascii = false; break }
        if (ascii) return s.lowercase()
        val sb = StringBuilder(s.length)
        for (c in s) {
            if (isApostrophe(c)) continue
            sb.append(foldChar(c))
        }
        return sb.toString()
    }

    fun foldChar(c: Char): Char {
        val lower = c.lowercaseChar()
        if (lower.code <= 0x7F) return lower
        val stripped = combiningMarks.replace(Normalizer.normalize(lower.toString(), Normalizer.Form.NFD), "")
        return if (stripped.length == 1) stripped[0] else lower
    }

    /** True if [c] can be part of a word (letters, combining marks and inner apostrophes). */
    fun isWordChar(c: Char) = c.isLetter() || isApostrophe(c) || Character.getType(c) == Character.NON_SPACING_MARK.toInt()

    /** Length (in chars) of the last [count] words of [text], including their trailing spaces. */
    fun lengthOfLastWords(text: String, count: Int): Int {
        if (count <= 0) return 0
        fun word(c: Char) = isWordChar(c) || c.isDigit()
        var i = text.length
        repeat(count) {
            while (i > 0 && text[i - 1].isWhitespace()) i--
            if (i == 0) return text.length
            if (word(text[i - 1])) {
                while (i > 0 && word(text[i - 1])) i--
            } else {
                while (i > 0 && !text[i - 1].isWhitespace() && !word(text[i - 1])) i--
            }
        }
        return text.length - i
    }

    /** Re-applies the capitalisation the user typed ("Teh" -> "The", "TEH" -> "THE"). */
    fun applyCase(typed: String, word: String): String {
        if (typed.isEmpty() || word.isEmpty()) return word
        val letters = typed.filter { it.isLetter() }
        return when {
            letters.length >= 2 && letters.all { it.isUpperCase() } -> word.uppercase()
            typed[0].isUpperCase() -> word.replaceFirstChar { it.titlecase() }
            else -> word
        }
    }
}
