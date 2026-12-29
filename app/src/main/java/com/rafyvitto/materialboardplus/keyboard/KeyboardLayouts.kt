package com.rafyvitto.materialboardplus.keyboard

/** What a key does. Text keys commit [KeyDef.text]. */
enum class KeyAction {
    TEXT, SHIFT, BACKSPACE, SPACE, ENTER,
    TO_SYMBOLS, TO_SYMBOLS2, TO_LETTERS,
    EMOJI, SETTINGS, IME_PICKER,
}

/** Visual role of a key (drives its colors). */
enum class KeyType { LETTER, SYMBOL, FUNCTION, SPACE, ACTION }

data class KeyDef(
    val label: String,
    val action: KeyAction = KeyAction.TEXT,
    val text: String = label,
    /** Width in key units (a normal letter key is 1). */
    val width: Float = 1f,
    /** Small corner hint (e.g. the digit on the top row). */
    val hint: String? = null,
    /** Long-press alternatives; the first one is pre-selected. */
    val popup: List<String> = emptyList(),
    /** Action triggered by a long press instead of the [popup]. */
    val longPressAction: KeyAction? = null,
    val type: KeyType = if (action == KeyAction.TEXT) KeyType.LETTER else KeyType.FUNCTION,
)

data class KeyboardLayout(
    val rows: List<List<KeyDef>>,
    /** Letter rows used for typo proximity (empty for non-letter layouts). */
    val letterRows: List<String> = emptyList(),
)

enum class KeyboardMode { LETTERS, SYMBOLS, SYMBOLS2, NUMPAD, PHONE }

/** Kind of text field, derived from EditorInfo. */
enum class FieldKind { TEXT, EMAIL, URL, PASSWORD, NUMBER, PHONE, DATETIME }

/** Letter layouts the user can choose from. */
enum class LetterLayout(val key: String, val label: String, val rows: List<String>) {
    QWERTY("qwerty", "QWERTY", listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")),
    QWERTY_ES("qwerty_es", "QWERTY Español (Ñ)", listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm")),
    QWERTZ("qwertz", "QWERTZ", listOf("qwertzuiop", "asdfghjkl", "yxcvbnm")),
    AZERTY("azerty", "AZERTY", listOf("azertyuiop", "qsdfghjklm", "wxcvbn")),
    COLEMAK("colemak", "Colemak", listOf("qwfpgjluy", "arstdhneio", "zxcvbkm")),
    ;

    companion object {
        fun fromKey(key: String?) = entries.find { it.key == key } ?: QWERTY_ES
    }
}

object KeyboardLayouts {

    private val DIGITS = "1234567890"

    /** Long-press accents. Spanish letters come first, then other Latin languages. */
    private val ACCENTS: Map<Char, List<String>> = mapOf(
        'a' to listOf("á", "à", "â", "ä", "ã", "å", "æ", "ā", "ª"),
        'e' to listOf("é", "è", "ê", "ë", "ē", "ę", "€"),
        'i' to listOf("í", "ì", "î", "ï", "ī", "į"),
        'o' to listOf("ó", "ò", "ô", "ö", "õ", "ø", "œ", "ō", "º"),
        'u' to listOf("ú", "ü", "ù", "û", "ū"),
        'n' to listOf("ñ", "ń"),
        'c' to listOf("ç", "ć", "č"),
        's' to listOf("ß", "ś", "š", "$"),
        'y' to listOf("ý", "ÿ"),
        'z' to listOf("ž", "ź", "ż"),
        'l' to listOf("ł"),
        'g' to listOf("ğ"),
        'd' to listOf("ð"),
        't' to listOf("þ"),
        'ñ' to listOf("n"),
    )

    private val PERIOD_POPUP = listOf("?", "!", ",", "'", "\"", ":", ";", "-", "@", "#", "&", "(", ")", "/", "¿", "¡", "…")

    private val SYMBOL_POPUPS: Map<String, List<String>> = mapOf(
        "1" to listOf("¹", "½", "⅓", "¼", "⅛"), "2" to listOf("²", "⅔"), "3" to listOf("³", "¾", "⅜"),
        "4" to listOf("⁴"), "5" to listOf("⅝"), "7" to listOf("⅞"), "0" to listOf("ⁿ", "∅"),
        "$" to listOf("¢", "£", "€", "¥", "₱", "₩", "₹"), "-" to listOf("_", "–", "—", "·"),
        "+" to listOf("±"), "(" to listOf("<", "{", "["), ")" to listOf(">", "}", "]"),
        "\"" to listOf("“", "”", "„", "«", "»"), "'" to listOf("‘", "’", "‚", "‹", "›", "`"),
        "?" to listOf("¿"), "!" to listOf("¡"), "%" to listOf("‰"), "*" to listOf("†", "‡", "★"),
        "#" to listOf("№"), "&" to listOf("§"), "=" to listOf("≠", "≈", "∞"), "/" to listOf("\\"),
        "@" to listOf("©"), "_" to listOf("‾"),
    )

    fun build(
        mode: KeyboardMode,
        letters: LetterLayout,
        field: FieldKind,
        numberRow: Boolean,
        showHints: Boolean,
    ): KeyboardLayout = when (mode) {
        KeyboardMode.LETTERS -> letters(letters, field, numberRow, showHints)
        KeyboardMode.SYMBOLS -> symbols(field)
        KeyboardMode.SYMBOLS2 -> symbols2(field)
        KeyboardMode.NUMPAD -> numpad()
        KeyboardMode.PHONE -> phone()
    }

    private fun letterKey(c: Char, digit: String?): KeyDef {
        val accents = ACCENTS[c].orEmpty()
        val popup = if (digit != null) listOf(digit) + accents else accents
        return KeyDef(label = c.toString(), hint = digit, popup = popup)
    }

    private fun letters(layout: LetterLayout, field: FieldKind, numberRow: Boolean, showHints: Boolean): KeyboardLayout {
        val rows = mutableListOf<List<KeyDef>>()
        if (numberRow) rows += numberRowKeys()
        layout.rows.forEachIndexed { r, row ->
            val keys = row.mapIndexed { i, c ->
                val digit = if (r == 0 && !numberRow && showHints) DIGITS.getOrNull(i)?.toString() else null
                letterKey(c, digit)
            }.toMutableList()
            if (r == layout.rows.lastIndex) {
                // Shift and backspace take the remaining width of a 10-unit row.
                if (layout == LetterLayout.AZERTY) keys += KeyDef("'", popup = listOf("’", "\""), type = KeyType.SYMBOL)
                val sideWidth = ((10f - keys.size) / 2f).coerceAtLeast(1f)
                keys.add(0, KeyDef("shift", KeyAction.SHIFT, width = sideWidth))
                keys += KeyDef("backspace", KeyAction.BACKSPACE, width = sideWidth)
            }
            rows += keys
        }
        rows += bottomRow(field, KeyDef("?123", KeyAction.TO_SYMBOLS, width = 1.5f))
        return KeyboardLayout(rows, layout.rows)
    }

    private fun numberRowKeys(): List<KeyDef> = DIGITS.map { d ->
        KeyDef(d.toString(), popup = SYMBOL_POPUPS[d.toString()].orEmpty(), type = KeyType.SYMBOL)
    }

    private fun bottomRow(field: FieldKind, modeKey: KeyDef): List<KeyDef> {
        val comma = when (field) {
            FieldKind.EMAIL -> KeyDef("@", popup = listOf(","), type = KeyType.SYMBOL)
            FieldKind.URL -> KeyDef("/", popup = listOf(",", ":"), type = KeyType.SYMBOL)
            else -> KeyDef(",", popup = listOf(";", ":", "!", "?"), type = KeyType.SYMBOL)
        }
        val period = when (field) {
            FieldKind.EMAIL, FieldKind.URL -> KeyDef(".", popup = listOf(".com", ".net", ".org", ".es", ".mx", "-", "_"), type = KeyType.SYMBOL)
            else -> KeyDef(".", popup = PERIOD_POPUP, type = KeyType.SYMBOL)
        }
        return listOf(
            modeKey,
            comma,
            KeyDef("emoji", KeyAction.EMOJI, longPressAction = KeyAction.SETTINGS),
            KeyDef(" ", KeyAction.SPACE, width = 4f, longPressAction = KeyAction.IME_PICKER, type = KeyType.SPACE),
            period,
            KeyDef("enter", KeyAction.ENTER, width = 1.5f, type = KeyType.ACTION),
        )
    }

    private fun symbolRow(chars: String): List<KeyDef> =
        chars.split(' ').map { KeyDef(it, popup = SYMBOL_POPUPS[it].orEmpty(), type = KeyType.SYMBOL) }

    private fun symbols(field: FieldKind): KeyboardLayout = KeyboardLayout(
        listOf(
            symbolRow("1 2 3 4 5 6 7 8 9 0"),
            symbolRow("@ # $ _ & - + ( ) /"),
            listOf(KeyDef("=\\<", KeyAction.TO_SYMBOLS2, width = 1.5f)) + symbolRow("* \" ' : ; ! ?") +
                KeyDef("backspace", KeyAction.BACKSPACE, width = 1.5f),
            bottomRow(field, KeyDef("ABC", KeyAction.TO_LETTERS, width = 1.5f)),
        ),
    )

    private fun symbols2(field: FieldKind): KeyboardLayout = KeyboardLayout(
        listOf(
            symbolRow("~ ` | • √ π ÷ × ¶ ∆"),
            symbolRow("£ ¢ € ¥ ^ ° = { } \\"),
            listOf(KeyDef("?123", KeyAction.TO_SYMBOLS, width = 1.5f)) + symbolRow("% © ® ™ ✓ [ ]") +
                KeyDef("backspace", KeyAction.BACKSPACE, width = 1.5f),
            bottomRow(field, KeyDef("ABC", KeyAction.TO_LETTERS, width = 1.5f)),
        ),
    )

    private fun pad(label: String, popup: List<String> = emptyList()) =
        KeyDef(label, width = 2.5f, popup = popup, type = KeyType.SYMBOL)

    private fun numpad(): KeyboardLayout = KeyboardLayout(
        listOf(
            listOf(pad("1"), pad("2"), pad("3"), pad("-", listOf("+", "/", "*"))),
            listOf(pad("4"), pad("5"), pad("6"), KeyDef(" ", KeyAction.SPACE, width = 2.5f, type = KeyType.SPACE)),
            listOf(pad("7"), pad("8"), pad("9"), KeyDef("backspace", KeyAction.BACKSPACE, width = 2.5f)),
            listOf(pad(","), pad("0"), pad(".", listOf(":", "/")), KeyDef("enter", KeyAction.ENTER, width = 2.5f, type = KeyType.ACTION)),
        ),
    )

    private fun phone(): KeyboardLayout = KeyboardLayout(
        listOf(
            listOf(pad("1"), pad("2"), pad("3"), pad("-", listOf("(", ")", "/", "."))),
            listOf(pad("4"), pad("5"), pad("6"), pad("+")),
            listOf(pad("7"), pad("8"), pad("9"), KeyDef("backspace", KeyAction.BACKSPACE, width = 2.5f)),
            listOf(pad("*", listOf(",", ";")), pad("0", listOf("+")), pad("#"), KeyDef("enter", KeyAction.ENTER, width = 2.5f, type = KeyType.ACTION)),
        ),
    )
}
