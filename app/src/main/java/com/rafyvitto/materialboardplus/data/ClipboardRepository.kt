package com.rafyvitto.materialboardplus.data

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class ClipItem(
    val id: Long,
    val text: String,
    val timestamp: Long,
    val pinned: Boolean = false,
)

/**
 * On-device clipboard history. Only the default keyboard may read the clipboard in the background,
 * so the keyboard service calls [startListening] while it runs. Unpinned items expire after an
 * hour (like Gboard); pinned items stay until removed. Text marked sensitive by the source app
 * (passwords, OTPs) is never stored.
 */
class ClipboardRepository(private val context: Context) {
    private val file = File(context.filesDir, "clipboard.json")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _items = MutableStateFlow<List<ClipItem>>(emptyList())
    val items: StateFlow<List<ClipItem>> = _items.asStateFlow()

    /** Set by the keyboard: false disables recording (setting off or incognito). */
    @Volatile
    var recordingEnabled = true

    private var manager: ClipboardManager? = null
    private val listener = ClipboardManager.OnPrimaryClipChangedListener { onClipChanged() }

    init {
        scope.launch { load() }
    }

    fun startListening() {
        if (manager != null) return
        manager = context.getSystemService(ClipboardManager::class.java)?.also { it.addPrimaryClipChangedListener(listener) }
    }

    fun stopListening() {
        manager?.removePrimaryClipChangedListener(listener)
        manager = null
    }

    private fun onClipChanged() {
        if (!recordingEnabled) return
        val clip = runCatching { manager?.primaryClip }.getOrNull() ?: return
        if (clip.itemCount == 0) return
        if (isSensitive(clip.description)) return
        val text = clip.getItemAt(0).coerceToText(context)?.toString()?.takeIf { it.isNotBlank() } ?: return
        add(text)
    }

    private fun isSensitive(description: ClipDescription?): Boolean {
        val extras = description?.extras ?: return false
        val key = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ClipDescription.EXTRA_IS_SENSITIVE
        } else {
            "android.content.extra.IS_SENSITIVE"
        }
        return extras.getBoolean(key, false)
    }

    fun add(text: String) {
        val now = System.currentTimeMillis()
        _items.update { list ->
            val existing = list.find { it.text == text }
            val rest = list.filter { it.text != text }
            listOf(ClipItem(now, text, now, existing?.pinned ?: false)) + rest
        }
        prune()
        persist()
    }

    fun togglePin(id: Long) {
        _items.update { list -> list.map { if (it.id == id) it.copy(pinned = !it.pinned) else it } }
        persist()
    }

    fun remove(id: Long) {
        _items.update { list -> list.filter { it.id != id } }
        persist()
    }

    fun clearUnpinned() {
        _items.update { list -> list.filter { it.pinned } }
        persist()
    }

    /** The newest item if it was copied in the last [withinMs] milliseconds. */
    fun recent(withinMs: Long = 60_000L): ClipItem? =
        _items.value.firstOrNull()?.takeIf { System.currentTimeMillis() - it.timestamp <= withinMs }

    fun prune() {
        val cutoff = System.currentTimeMillis() - UNPINNED_TTL_MS
        _items.update { list ->
            val pinned = list.filter { it.pinned }
            val recent = list.filter { !it.pinned && it.timestamp >= cutoff }.take(MAX_UNPINNED)
            list.filter { it in pinned || it in recent }
        }
    }

    private fun persist() {
        val snapshot = _items.value
        scope.launch {
            runCatching {
                val arr = JSONArray()
                snapshot.forEach {
                    arr.put(JSONObject().put("id", it.id).put("text", it.text).put("ts", it.timestamp).put("pinned", it.pinned))
                }
                file.writeText(arr.toString())
            }
        }
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val arr = JSONArray(file.readText())
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                ClipItem(o.getLong("id"), o.getString("text"), o.getLong("ts"), o.optBoolean("pinned"))
            }
            _items.value = list
            prune()
        }
    }

    companion object {
        const val UNPINNED_TTL_MS = 60 * 60 * 1000L
        const val MAX_UNPINNED = 40
    }
}
