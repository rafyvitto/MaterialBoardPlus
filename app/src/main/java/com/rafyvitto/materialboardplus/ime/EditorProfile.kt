package com.rafyvitto.materialboardplus.ime

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.rafyvitto.materialboardplus.keyboard.FieldKind
import com.rafyvitto.materialboardplus.keyboard.KeyboardMode

/** What the focused text field allows, derived from its [EditorInfo]. */
data class EditorProfile(
    val kind: FieldKind = FieldKind.TEXT,
    val suggestions: Boolean = true,
    val autoCorrect: Boolean = true,
    val autoCap: Boolean = true,
    /** False in password fields and when the app asks for no personalised learning. */
    val learning: Boolean = true,
    /** IME action for the enter key, or [EditorInfo.IME_ACTION_NONE] for a newline. */
    val enterAction: Int = EditorInfo.IME_ACTION_NONE,
    val inputType: Int = InputType.TYPE_CLASS_TEXT,
    val packageName: String? = null,
) {
    val initialMode: KeyboardMode
        get() = when (kind) {
            FieldKind.NUMBER, FieldKind.DATETIME -> KeyboardMode.NUMPAD
            FieldKind.PHONE -> KeyboardMode.PHONE
            else -> KeyboardMode.LETTERS
        }

    companion object {
        fun from(info: EditorInfo?): EditorProfile {
            if (info == null) return EditorProfile()
            val type = info.inputType
            val cls = type and InputType.TYPE_MASK_CLASS
            val variation = type and InputType.TYPE_MASK_VARIATION
            val flags = type and InputType.TYPE_MASK_FLAGS
            val noLearning = (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0

            val field = when (cls) {
                InputType.TYPE_CLASS_NUMBER -> FieldKind.NUMBER
                InputType.TYPE_CLASS_PHONE -> FieldKind.PHONE
                InputType.TYPE_CLASS_DATETIME -> FieldKind.DATETIME
                InputType.TYPE_CLASS_TEXT -> when (variation) {
                    InputType.TYPE_TEXT_VARIATION_PASSWORD,
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
                    InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> FieldKind.PASSWORD
                    InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
                    InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> FieldKind.EMAIL
                    InputType.TYPE_TEXT_VARIATION_URI -> FieldKind.URL
                    else -> FieldKind.TEXT
                }
                else -> FieldKind.TEXT
            }
            val isText = cls == InputType.TYPE_CLASS_TEXT || cls == 0
            val isPassword = field == FieldKind.PASSWORD ||
                (cls == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
            val noSuggestions = (flags and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
            val machineText = variation == InputType.TYPE_TEXT_VARIATION_FILTER ||
                field == FieldKind.EMAIL || field == FieldKind.URL
            val multiLine = (flags and InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0 ||
                (flags and InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) != 0

            val action = info.imeOptions and EditorInfo.IME_MASK_ACTION
            val noEnterAction = (info.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
            val isSearchOrAddressBar = field == FieldKind.URL ||
                variation == InputType.TYPE_TEXT_VARIATION_FILTER ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT ||
                action == EditorInfo.IME_ACTION_SEARCH

            val enterAction = when {
                noEnterAction || multiLine -> EditorInfo.IME_ACTION_NONE
                isSearchOrAddressBar -> EditorInfo.IME_ACTION_SEARCH
                action == EditorInfo.IME_ACTION_UNSPECIFIED -> EditorInfo.IME_ACTION_NONE
                else -> action
            }
            return EditorProfile(
                kind = field,
                suggestions = isText && !isPassword && !noSuggestions,
                autoCorrect = isText && !isPassword && !machineText && !noSuggestions,
                autoCap = isText && !isPassword && !machineText,
                learning = !isPassword && !noLearning,
                enterAction = enterAction,
                inputType = type,
                packageName = info.packageName,
            )
        }
    }
}
