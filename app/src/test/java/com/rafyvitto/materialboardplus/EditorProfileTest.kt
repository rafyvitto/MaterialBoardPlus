package com.rafyvitto.materialboardplus

import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.rafyvitto.materialboardplus.ime.EditorProfile
import com.rafyvitto.materialboardplus.keyboard.FieldKind
import org.junit.Assert.assertEquals
import org.junit.Test

class EditorProfileTest {

    @Test
    fun addressBarShowsSearchAction() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        }
        val profile = EditorProfile.from(info)
        assertEquals(FieldKind.URL, profile.kind)
        assertEquals(EditorInfo.IME_ACTION_SEARCH, profile.enterAction)
    }

    @Test
    fun searchFilterPillShowsSearchAction() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_FILTER
        }
        val profile = EditorProfile.from(info)
        assertEquals(EditorInfo.IME_ACTION_SEARCH, profile.enterAction)
    }

    @Test
    fun explicitSearchActionPreserved() {
        val info = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
            imeOptions = EditorInfo.IME_ACTION_SEARCH
        }
        val profile = EditorProfile.from(info)
        assertEquals(EditorInfo.IME_ACTION_SEARCH, profile.enterAction)
    }
}
