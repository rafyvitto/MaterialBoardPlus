package com.rafyvitto.materialboardplus.ime

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.edit

/** Recently used emojis, most recent first (shown as the first tab of the emoji panel). */
object EmojiRecents {
    private const val MAX = 32
    private const val KEY = "recent_emojis"
    private var prefs: SharedPreferences? = null
    val items = mutableStateListOf<String>()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.getSharedPreferences("emoji", Context.MODE_PRIVATE).also { p ->
            items.clear()
            items.addAll(p.getString(KEY, "").orEmpty().split('\u001F').filter { it.isNotEmpty() })
        }
    }

    fun add(emoji: String) {
        items.remove(emoji)
        items.add(0, emoji)
        while (items.size > MAX) items.removeAt(items.lastIndex)
        prefs?.edit { putString(KEY, items.joinToString("\u001F")) }
    }
}
