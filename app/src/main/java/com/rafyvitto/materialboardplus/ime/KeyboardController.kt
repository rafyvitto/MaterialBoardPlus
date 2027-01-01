package com.rafyvitto.materialboardplus.ime

import android.os.SystemClock
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.rafyvitto.materialboardplus.data.ClipItem
import com.rafyvitto.materialboardplus.data.ClipboardRepository
import com.rafyvitto.materialboardplus.data.DictionaryRepository
import com.rafyvitto.materialboardplus.data.HistoryStore
import com.rafyvitto.materialboardplus.data.KeyboardSettings
import com.rafyvitto.materialboardplus.data.SettingsRepository
import com.rafyvitto.materialboardplus.engine.Candidate
import com.rafyvitto.materialboardplus.engine.CandidateKind
import com.rafyvitto.materialboardplus.engine.EmojiData
import com.rafyvitto.materialboardplus.engine.KeyProximity
import com.rafyvitto.materialboardplus.engine.SuggestionEngine
import com.rafyvitto.materialboardplus.engine.SuggestionResult
import com.rafyvitto.materialboardplus.engine.TextFolding
import com.rafyvitto.materialboardplus.keyboard.FieldKind
import com.rafyvitto.materialboardplus.keyboard.KeyAction
import com.rafyvitto.materialboardplus.keyboard.KeyDef
import com.rafyvitto.materialboardplus.keyboard.KeyboardLayout
import com.rafyvitto.materialboardplus.keyboard.KeyboardLayouts
import com.rafyvitto.materialboardplus.keyboard.KeyboardMode
import com.rafyvitto.materialboardplus.keyboard.LetterLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ShiftState { OFF, ON, LOCKED }
enum class Panel { KEYBOARD, EMOJI, CLIPBOARD, TEXT_EDIT }
enum class FeedbackKind { KEY, DELETE, SPACE, RETURN, LONG_PRESS, TICK }

/** What the controller needs from the [android.inputmethodservice.InputMethodService]. */
interface KeyboardHost {
    fun inputConnection(): InputConnection?
    fun sendKey(keyCode: Int, meta: Int = 0)
    fun openSettings()
    fun showImePicker()
    fun hideKeyboard()
    fun feedback(kind: FeedbackKind)
}

/**
 * Input logic and observable keyboard state. Owns the word being composed, autocorrect,
 * auto-capitalisation, punctuation spacing and every editing gesture. All methods run on the
 * main thread; suggestion lookups run on [Dispatchers.Default].
 */
class KeyboardController(
    private val host: KeyboardHost,
    private val dictionaryRepo: DictionaryRepository,
    private val historyStore: HistoryStore,
    val clipboard: ClipboardRepository,
    private val settingsRepo: SettingsRepository,
) {
    private val scope = MainScope()
    private val history get() = historyStore.history
    val engine = SuggestionEngine(emptyList(), historyStore.history)

    // ---- Observable state ---------------------------------------------------------------------
    var settings by mutableStateOf(KeyboardSettings())
        private set
    var mode by mutableStateOf(KeyboardMode.LETTERS)
        private set
    var panel by mutableStateOf(Panel.KEYBOARD)
        private set
    var shift by mutableStateOf(ShiftState.OFF)
        private set
    var editor by mutableStateOf(EditorProfile())
        private set
    var suggestions by mutableStateOf<List<Candidate>>(emptyList())
        private set
    var emojiSuggestions by mutableStateOf<List<String>>(emptyList())
        private set
    /** True when the primary suggestion will replace the typed word on space. */
    var willAutoCorrect by mutableStateOf(false)
        private set
    var clipSuggestion by mutableStateOf<ClipItem?>(null)
        private set
    /** Suggestion the user long-pressed, awaiting "don't suggest" confirmation. */
    var blockCandidate by mutableStateOf<String?>(null)
        private set
    var showActions by mutableStateOf(false)
    var selectMode by mutableStateOf(false)
    var composingText by mutableStateOf("")
        private set
    var dictionariesReady by mutableStateOf(false)
        private set

    val layout: KeyboardLayout by derivedStateOf {
        KeyboardLayouts.build(mode, LetterLayout.fromKey(settings.layout), editor.kind, settings.numberRow, settings.showKeyHints)
    }

    /** Space bar caption, e.g. "English · Español". */
    val languageLabel: String by derivedStateOf {
        val langs = if (settings.multilingual) settings.languages else settings.languages.take(1)
        langs.mapNotNull { DictionaryRepository.info(it)?.nativeName }.joinToString(" · ")
    }

    val incognito: Boolean get() = settings.incognito || !editor.learning

    // ---- Internal input state -----------------------------------------------------------------
    private val composing = StringBuilder()
    private var composingStart = -1
    private var lastResult: SuggestionResult = SuggestionResult.EMPTY
    private var suggestJob: Job? = null
    private var loadedLanguages: List<String> = emptyList()
    private var loadedLayout: String? = null

    /** Last known cursor (selection) from the editor; -1 when unknown. */
    private var selStart = -1
    private var selEnd = -1
    /** Cursor positions our own edits will produce; updates matching these are not "user moved the cursor". */
    private val expectedPositions = ArrayDeque<Int>()
    private var trustPositions = true

    private var shiftIsAuto = false
    private var lastShiftTapAt = 0L

    private data class Correction(val original: String, val corrected: String, val separator: String)
    private var lastCorrection: Correction? = null
    /** A space we added after a picked suggestion; punctuation swaps with it ("word ," -> "word, "). */
    private var lastSpaceAuto = false
    private var lastSpaceAt = 0L
    private var ignoreAutocorrectFor: String? = null

    private var swipeBase = -1
    private var swipeBefore = ""
    private var swipeLen = 0

    private val ic: InputConnection? get() = host.inputConnection()

    // ================================================================================== Lifecycle

    fun applySettings(new: KeyboardSettings) {
        val old = settings
        settings = new
        clipboard.recordingEnabled = new.clipboardHistory && !new.incognito
        val langs = if (new.multilingual) new.languages else new.languages.take(1)
        if (langs != loadedLanguages) {
            loadedLanguages = langs
            scope.launch {
                val lists = dictionaryRepo.loadAll(langs)
                val ngrams = dictionaryRepo.loadAllNgrams(langs)
                engine.setDictionaries(lists, ngrams)
                dictionariesReady = lists.isNotEmpty()
                updateSuggestions()
            }
        }
        if (new.layout != loadedLayout) {
            loadedLayout = new.layout
            engine.setProximity(KeyProximity.forRows(LetterLayout.fromKey(new.layout).rows))
        }
        if (old.showSuggestions != new.showSuggestions || old.nextWordPrediction != new.nextWordPrediction) updateSuggestions()
    }

    fun onStartInput(info: EditorInfo?) {
        editor = EditorProfile.from(info)
        mode = editor.initialMode
        panel = Panel.KEYBOARD
        selectMode = false
        showActions = false
        blockCandidate = null
        composing.clear()
        composingText = ""
        composingStart = -1
        lastCorrection = null
        lastSpaceAuto = false
        ignoreAutocorrectFor = null
        selStart = info?.initialSelStart ?: -1
        selEnd = info?.initialSelEnd ?: -1
        expectedPositions.clear()
        trustPositions = selStart >= 0
        if (shift != ShiftState.LOCKED || mode != KeyboardMode.LETTERS) shift = ShiftState.OFF
        shiftIsAuto = false
        clipSuggestion = if (settings.clipboardSuggestion && editor.kind != FieldKind.PASSWORD) clipboard.recent() else null
        updateShiftState()
        updateSuggestions()
    }

    fun onFinishInput() {
        finishComposing()
        historyStore.saveAsync()
    }

    fun destroy() {
        historyStore.saveAsync()
        scope.cancel()
    }

    fun onUpdateSelection(newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        val ours = trustPositions && newSelStart == newSelEnd && expectedPositions.contains(newSelStart)
        if (ours) {
            while (expectedPositions.isNotEmpty()) {
                if (expectedPositions.removeFirst() == newSelStart) break
            }
        } else {
            expectedPositions.clear()
            trustPositions = true
            if (composing.isNotEmpty() && (candidatesStart < 0 || newSelStart != newSelEnd || newSelStart != candidatesEnd)) {
                // The user moved the cursor away from the word being typed.
                composing.clear()
                composingText = ""
                ic?.finishComposingText()
                updateSuggestions()
            }
            lastCorrection = null
            lastSpaceAuto = false
        }
        selStart = newSelStart
        selEnd = newSelEnd
        if (swipeBase < 0) updateShiftState()
    }

    private fun expect(position: Int) {
        if (position < 0) return
        expectedPositions.addLast(position)
        while (expectedPositions.size > 32) expectedPositions.removeFirst()
        selStart = position
        selEnd = position
    }

    private fun cursor(): Int = if (selStart >= 0 && selStart == selEnd) selStart else -1

    // ================================================================================ Key routing

    fun onKeyDown(key: KeyDef) {
        host.feedback(
            when (key.action) {
                KeyAction.BACKSPACE -> FeedbackKind.DELETE
                KeyAction.SPACE -> FeedbackKind.SPACE
                KeyAction.ENTER -> FeedbackKind.RETURN
                else -> FeedbackKind.KEY
            },
        )
    }

    /** A key was released (tap). */
    fun onKey(key: KeyDef) {
        when (key.action) {
            KeyAction.TEXT -> onText(key.text)
            KeyAction.SHIFT -> onShiftTap()
            KeyAction.BACKSPACE -> backspace()
            KeyAction.SPACE -> space()
            KeyAction.ENTER -> enter()
            KeyAction.TO_SYMBOLS -> setKeyboardMode(KeyboardMode.SYMBOLS)
            KeyAction.TO_SYMBOLS2 -> setKeyboardMode(KeyboardMode.SYMBOLS2)
            KeyAction.TO_LETTERS -> setKeyboardMode(KeyboardMode.LETTERS)
            KeyAction.EMOJI -> openPanel(Panel.EMOJI)
            KeyAction.SETTINGS -> host.openSettings()
            KeyAction.IME_PICKER -> host.showImePicker()
        }
    }

    fun onLongPressAction(action: KeyAction) {
        host.feedback(FeedbackKind.LONG_PRESS)
        when (action) {
            KeyAction.SETTINGS -> host.openSettings()
            KeyAction.IME_PICKER -> host.showImePicker()
            KeyAction.SHIFT -> {
                shift = ShiftState.LOCKED
                shiftIsAuto = false
            }
            else -> Unit
        }
    }

    fun setKeyboardMode(new: KeyboardMode) {
        mode = new
        if (new == KeyboardMode.LETTERS) updateShiftState()
    }

    fun openPanel(p: Panel) {
        if (p != Panel.KEYBOARD) finishComposing()
        panel = if (panel == p) Panel.KEYBOARD else p
        selectMode = false
        if (panel == Panel.KEYBOARD) {
            updateShiftState()
            updateSuggestions()
        }
    }

    fun closePanel() {
        if (panel != Panel.KEYBOARD) openPanel(panel)
    }

    /** Text from a key, a long-press popup, the emoji panel, etc. */
    fun onText(text: String) {
        if (text.isEmpty()) return
        clipSuggestion = null
        blockCandidate = null
        val single = text.length == 1 || (text.length == 2 && Character.isSurrogatePair(text[0], text[1]))
        when {
            single && (text[0].isLetter() || (TextFolding.isApostrophe(text[0]) && composing.isNotEmpty())) -> typeLetter(text)
            text.length == 1 && text[0] in SEPARATOR_PUNCTUATION -> punctuation(text)
            else -> commitOther(text)
        }
    }

    // ============================================================================== Typing logic

    private fun shifted(text: String): String = if (shift != ShiftState.OFF) text.uppercase() else text

    private fun typeLetter(raw: String) {
        val text = shifted(raw)
        val conn = ic ?: return
        lastCorrection = null
        lastSpaceAuto = false
        if (!editor.suggestions || (!settings.showSuggestions && !settings.autoCorrect)) {
            conn.commitText(text, 1)
            cursor().takeIf { it >= 0 }?.let { expect(it + text.length) }
        } else {
            if (composing.isEmpty()) composingStart = cursor()
            composing.append(text)
            composingText = composing.toString()
            conn.setComposingText(composing, 1)
            if (composingStart >= 0) expect(composingStart + composing.length)
        }
        if (shift == ShiftState.ON) {
            shift = ShiftState.OFF
            shiftIsAuto = false
        }
        updateSuggestions()
    }

    private fun commit(text: String) {
        val conn = ic ?: return
        val c = cursor()
        conn.commitText(text, 1)
        if (c >= 0) expect(c + text.length)
    }

    /** Commits the composing word, optionally autocorrected, followed by [separator]. */
    private fun commitComposing(autoCorrect: Boolean, separator: String) {
        if (composing.isEmpty()) {
            if (separator.isNotEmpty()) commit(separator)
            return
        }
        val conn = ic ?: return
        val typed = composing.toString()
        val (prev2, prev1) = previousWords()
        var finalWord = typed
        if (autoCorrect && settings.autoCorrect && editor.autoCorrect && dictionariesReady && typed != ignoreAutocorrectFor) {
            resultFor(typed, prev2, prev1).autoCorrect?.let { finalWord = it.text }
        }
        conn.commitText(finalWord + separator, 1)
        if (composingStart >= 0) expect(composingStart + finalWord.length + separator.length)
        composing.clear()
        composingText = ""
        composingStart = -1
        lastCorrection = if (finalWord != typed && separator == " ") Correction(typed, finalWord, separator) else null
        learn(prev1, finalWord)
        engine.onCommitted(finalWord)
        ignoreAutocorrectFor = null
    }

    private fun finishComposing() {
        if (composing.isEmpty()) return
        val word = composing.toString()
        val prev = previousWord()
        ic?.finishComposingText()
        composing.clear()
        composingText = ""
        composingStart = -1
        learn(prev, word)
    }

    private fun learn(previous: String?, word: String, weight: Int = 1) {
        if (incognito || !settings.learnNewWords) return
        if (word.isBlank() || word.any { !TextFolding.isWordChar(it) }) return
        history.record(previous, word, weight)
    }

    private fun resultFor(typed: String, prev2: String?, prev1: String?): SuggestionResult =
        if (lastResult.typed == typed) lastResult else engine.suggest(typed, prev2, prev1, autoCorrectEnabled = true).also { lastResult = it }

    fun space() {
        val now = SystemClock.uptimeMillis()
        if (composing.isNotEmpty()) {
            commitComposing(autoCorrect = true, separator = " ")
        } else if (settings.doubleSpacePeriod && editor.kind == FieldKind.TEXT && now - lastSpaceAt < DOUBLE_SPACE_MS && !lastSpaceAuto) {
            val before = textBefore(3)
            if (before.length >= 2 && before.last() == ' ' && before[before.length - 2].isLetterOrDigit()) {
                val c = cursor()
                ic?.deleteSurroundingText(1, 0)
                if (c >= 0) expect(c - 1)
                commit(". ")
                lastSpaceAt = 0L
                lastCorrection = null
                updateShiftState()
                updateSuggestions()
                return
            }
            commit(" ")
        } else {
            lastCorrection = null
            commit(" ")
        }
        lastSpaceAuto = false
        lastSpaceAt = now
        if (mode == KeyboardMode.SYMBOLS || mode == KeyboardMode.SYMBOLS2) mode = KeyboardMode.LETTERS
        updateShiftState()
        updateSuggestions()
    }

    private fun punctuation(p: String) {
        val swapSpace = composing.isEmpty() && lastSpaceAuto && p[0] in SPACE_SWAP_PUNCTUATION && textBefore(1) == " "
        if (composing.isNotEmpty()) {
            commitComposing(autoCorrect = true, separator = "")
            lastCorrection = null
        } else if (swapSpace) {
            val c = cursor()
            ic?.deleteSurroundingText(1, 0)
            if (c >= 0) expect(c - 1)
        }
        commit(if (swapSpace) "$p " else p)
        lastSpaceAuto = swapSpace
        lastCorrection = null
        updateShiftState()
        updateSuggestions()
    }

    private fun commitOther(text: String) {
        if (composing.isNotEmpty()) commitComposing(autoCorrect = false, separator = "")
        commit(text)
        lastSpaceAuto = false
        lastCorrection = null
        updateShiftState()
        updateSuggestions()
    }

    fun enter() {
        if (composing.isNotEmpty()) commitComposing(autoCorrect = true, separator = "")
        lastCorrection = null
        lastSpaceAuto = false
        val conn = ic ?: return
        val action = editor.enterAction
        when {
            action != EditorInfo.IME_ACTION_NONE -> {
                val handled = conn.performEditorAction(action)
                if (!handled && action == EditorInfo.IME_ACTION_SEARCH) {
                    host.sendKey(KeyEvent.KEYCODE_ENTER)
                }
            }
            editor.inputType == 0 -> host.sendKey(KeyEvent.KEYCODE_ENTER)
            else -> commit("\n")
        }
        updateShiftState()
        updateSuggestions()
    }

    fun backspace() {
        blockCandidate = null
        clipSuggestion = null
        val conn = ic ?: return
        if (composing.isNotEmpty()) {
            val len = composing.length
            val cut = if (len >= 2 && Character.isSurrogatePair(composing[len - 2], composing[len - 1])) 2 else 1
            composing.setLength(len - cut)
            composingText = composing.toString()
            if (composing.isEmpty()) {
                conn.commitText("", 1)
                if (composingStart >= 0) expect(composingStart)
                composingStart = -1
            } else {
                conn.setComposingText(composing, 1)
                if (composingStart >= 0) expect(composingStart + composing.length)
            }
            updateShiftState()
            updateSuggestions()
            return
        }
        val corr = lastCorrection
        if (corr != null && settings.backspaceRevertsCorrection) {
            val tail = corr.corrected + corr.separator
            if (textBefore(tail.length) == tail) {
                val c = cursor()
                conn.deleteSurroundingText(tail.length, 0)
                composingStart = if (c >= 0) c - tail.length else -1
                composing.append(corr.original)
                composingText = composing.toString()
                conn.setComposingText(composing, 1)
                if (composingStart >= 0) expect(composingStart + composing.length)
                // The user rejected the correction: keep their word and learn it right away.
                ignoreAutocorrectFor = corr.original
                learn(previousWord(), corr.original, history.learnThreshold)
                lastCorrection = null
                updateSuggestions()
                return
            }
        }
        lastCorrection = null
        lastSpaceAuto = false
        if (selStart >= 0 && selEnd > selStart) {
            conn.commitText("", 1)
            expect(selStart)
        } else {
            val before = textBefore(24)
            if (before.isEmpty()) {
                host.sendKey(KeyEvent.KEYCODE_DEL)
                trustPositions = false
            } else {
                val n = lastGraphemeLength(before)
                val c = cursor()
                conn.deleteSurroundingText(n, 0)
                if (c >= 0) expect(c - n)
                restartComposingAtCursor()
            }
        }
        updateShiftState()
        updateSuggestions()
    }

    /** After deleting back into a word, make it the composing word again so suggestions return. */
    private fun restartComposingAtCursor() {
        if (!editor.suggestions || !settings.showSuggestions || mode != KeyboardMode.LETTERS) return
        val c = cursor()
        if (c < 0) return
        val conn = ic ?: return
        val after = conn.getTextAfterCursor(1, 0)?.toString().orEmpty()
        if (after.isNotEmpty() && TextFolding.isWordChar(after[0])) return
        val before = textBefore(MAX_WORD)
        var start = before.length
        while (start > 0 && TextFolding.isWordChar(before[start - 1])) start--
        val word = before.substring(start)
        if (word.isEmpty() || word.length >= MAX_WORD || TextFolding.isApostrophe(word[0])) return
        if (conn.setComposingRegion(c - word.length, c)) {
            composing.append(word)
            composingText = word
            composingStart = c - word.length
        }
    }

    // ============================================================================ Shift handling

    fun onShiftTap() {
        val now = SystemClock.uptimeMillis()
        shift = when {
            shift == ShiftState.LOCKED -> ShiftState.OFF
            shift == ShiftState.ON && now - lastShiftTapAt < DOUBLE_TAP_MS -> ShiftState.LOCKED
            shift == ShiftState.ON -> ShiftState.OFF
            else -> ShiftState.ON
        }
        shiftIsAuto = false
        lastShiftTapAt = now
        if (composing.isEmpty()) updateSuggestions()
    }

    private fun updateShiftState() {
        if (mode != KeyboardMode.LETTERS || shift == ShiftState.LOCKED || composing.isNotEmpty()) return
        if (!settings.autoCapitalize || !editor.autoCap) {
            if (shiftIsAuto) {
                shift = ShiftState.OFF
                shiftIsAuto = false
            }
            return
        }
        val caps = (ic?.getCursorCapsMode(editor.inputType) ?: 0) != 0
        if (caps && shift == ShiftState.OFF) {
            shift = ShiftState.ON
            shiftIsAuto = true
        } else if (!caps && shiftIsAuto) {
            shift = ShiftState.OFF
            shiftIsAuto = false
        }
    }

    // ============================================================================== Suggestions

    fun updateSuggestions() {
        suggestJob?.cancel()
        val typed = composing.toString()
        val enabled = settings.showSuggestions && editor.suggestions && dictionariesReady && mode == KeyboardMode.LETTERS
        if (!enabled) {
            suggestions = emptyList()
            emojiSuggestions = emptyList()
            willAutoCorrect = false
            return
        }
        val (prev2, prev1) = previousWords()
        if (typed.isEmpty()) {
            willAutoCorrect = false
            emojiSuggestions = if (settings.emojiSuggestions && prev1 != null) EmojiData.suggestionsFor(prev1) else emptyList()
            if (!settings.nextWordPrediction) {
                suggestions = emptyList()
                return
            }
            val capitalize = shift != ShiftState.OFF
            suggestJob = scope.launch {
                val p = withContext(Dispatchers.Default) { engine.predict(prev2, prev1, 3) }
                suggestions = if (capitalize) p.map { it.copy(text = it.text.replaceFirstChar { c -> c.titlecase() }) } else p
            }
            return
        }
        emojiSuggestions = if (settings.emojiSuggestions) EmojiData.suggestionsFor(typed) else emptyList()
        val allowAuto = settings.autoCorrect && editor.autoCorrect
        suggestJob = scope.launch {
            val r = withContext(Dispatchers.Default) { engine.suggest(typed, prev2, prev1, allowAuto) }
            if (composing.toString() == typed) {
                lastResult = r
                suggestions = r.candidates
                willAutoCorrect = r.autoCorrect != null && typed != ignoreAutocorrectFor
            }
        }
    }

    fun pickSuggestion(c: Candidate) {
        blockCandidate = null
        when (c.kind) {
            CandidateKind.CLIPBOARD -> {
                clipSuggestion = null
                commitOther(c.text)
                return
            }
            CandidateKind.EMOJI -> {
                if (composing.isNotEmpty()) commitComposing(autoCorrect = false, separator = " ")
                commit(c.text)
                EmojiRecents.add(c.text)
                updateSuggestions()
                return
            }
            else -> Unit
        }
        val conn = ic ?: return
        val prev = previousWord()
        val start = if (composing.isNotEmpty()) composingStart else cursor()
        conn.commitText(c.text + " ", 1)
        if (start >= 0) expect(start + c.text.length + 1)
        composing.clear()
        composingText = ""
        composingStart = -1
        // Choosing the literal typed word means "this is a real word": learn it immediately.
        learn(prev, c.text, if (c.kind == CandidateKind.TYPED) history.learnThreshold else 1)
        engine.onCommitted(c.text)
        lastCorrection = null
        lastSpaceAuto = true
        lastSpaceAt = 0L
        ignoreAutocorrectFor = null
        updateShiftState()
        updateSuggestions()
    }

    fun pickClipboard(item: ClipItem) {
        clipSuggestion = null
        commitOther(item.text)
    }

    fun requestBlock(word: String) {
        blockCandidate = word
    }

    fun confirmBlock(block: Boolean) {
        val w = blockCandidate
        blockCandidate = null
        if (block && w != null) {
            history.block(w)
            historyStore.saveAsync()
            updateSuggestions()
        }
    }

    // ================================================================================== Gestures

    /** Space-bar slide: move the cursor by [steps] characters. */
    fun moveCursor(steps: Int) {
        if (steps == 0) return
        finishComposing()
        val c = cursor()
        val conn = ic ?: return
        if (c >= 0) {
            if (steps > 0 && conn.getTextAfterCursor(steps, 0).isNullOrEmpty()) return
            val target = (c + steps).coerceAtLeast(0)
            conn.setSelection(target, target)
            expect(target)
        } else {
            repeat(kotlin.math.abs(steps)) { host.sendKey(if (steps > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT) }
        }
        host.feedback(FeedbackKind.TICK)
        lastCorrection = null
    }

    fun beginSwipeDelete() {
        finishComposing()
        swipeBase = cursor()
        swipeBefore = if (swipeBase >= 0) textBefore(SWIPE_LOOKBACK) else ""
        swipeLen = 0
    }

    /** Selects the last [words] words while sliding left from backspace. */
    fun updateSwipeDelete(words: Int) {
        if (swipeBase < 0) return
        val len = TextFolding.lengthOfLastWords(swipeBefore, words)
        if (len == swipeLen) return
        swipeLen = len
        ic?.setSelection(swipeBase - len, swipeBase)
        host.feedback(FeedbackKind.TICK)
    }

    fun endSwipeDelete() {
        if (swipeBase >= 0 && swipeLen > 0) {
            ic?.commitText("", 1)
            expect(swipeBase - swipeLen)
        }
        swipeBase = -1
        swipeLen = 0
        swipeBefore = ""
        lastCorrection = null
        updateShiftState()
        updateSuggestions()
    }

    // ============================================================================ Panels / edit

    fun commitEmoji(emoji: String) {
        finishComposing()
        commit(emoji)
        EmojiRecents.add(emoji)
        lastSpaceAuto = false
    }

    fun editKey(keyCode: Int) {
        finishComposing()
        host.sendKey(keyCode, if (selectMode) KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON else 0)
        trustPositions = false
    }

    fun contextAction(id: Int) {
        finishComposing()
        ic?.performContextMenuAction(id)
        trustPositions = false
        if (id != android.R.id.selectAll) selectMode = false
    }

    fun undo() {
        finishComposing()
        host.sendKey(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON)
        trustPositions = false
    }

    fun redo() {
        finishComposing()
        host.sendKey(KeyEvent.KEYCODE_Z, KeyEvent.META_CTRL_ON or KeyEvent.META_CTRL_LEFT_ON or KeyEvent.META_SHIFT_ON or KeyEvent.META_SHIFT_LEFT_ON)
        trustPositions = false
    }

    fun hideKeyboard() = host.hideKeyboard()
    fun openSettings() = host.openSettings()
    fun feedback(kind: FeedbackKind) = host.feedback(kind)

    /** Changes a persisted setting from the keyboard UI (one-handed mode, incognito, ...). */
    fun updateSettings(block: suspend SettingsRepository.() -> Unit) {
        scope.launch { settingsRepo.block() }
    }

    // ================================================================================== Helpers

    private fun textBefore(n: Int): String = ic?.getTextBeforeCursor(n, 0)?.toString().orEmpty()

    /** Up to two words right before the composing word / cursor, separated only by spaces. */
    private fun previousWords(): Pair<String?, String?> {
        var before = textBefore(96)
        if (composing.isNotEmpty() && before.endsWith(composing)) before = before.dropLast(composing.length)
        val trimmed = before.trimEnd { it == ' ' || it == '\t' }
        if (trimmed.isEmpty() || TRAILING_PUNCTUATION.containsMatchIn(trimmed)) {
            return Pair(null, null)
        }
        val matches = PREVIOUS_WORDS.findAll(trimmed).map { it.value.lowercase() }.toList()
        if (matches.isEmpty()) return Pair(null, null)
        val prev1 = matches.last()
        val prev2 = if (matches.size >= 2) matches[matches.size - 2] else null
        return Pair(prev2, prev1)
    }

    /** The word right before the composing word / cursor, separated only by spaces. */
    private fun previousWord(): String? = previousWords().second

    companion object {
        private const val DOUBLE_SPACE_MS = 600L
        private const val DOUBLE_TAP_MS = 350L
        private const val MAX_WORD = 48
        private const val SWIPE_LOOKBACK = 600
        private val TRAILING_PUNCTUATION = Regex("[.!?;\n]\\s*$")
        private val PREVIOUS_WORDS = Regex("[\\p{L}'’]+")
        const val SEPARATOR_PUNCTUATION = ".,!?;:)]}\"¿¡(…"
        const val SPACE_SWAP_PUNCTUATION = ".,!?;:)…"

        /** Number of chars making up the last user-perceived character (emoji sequences, accents). */
        fun lastGraphemeLength(text: String): Int {
            if (text.isEmpty()) return 0
            val it = android.icu.text.BreakIterator.getCharacterInstance()
            it.setText(text)
            val end = text.length
            val start = it.preceding(end)
            return if (start == android.icu.text.BreakIterator.DONE) 1 else (end - start).coerceAtLeast(1)
        }
    }
}
