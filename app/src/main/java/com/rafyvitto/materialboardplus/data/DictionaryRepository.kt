package com.rafyvitto.materialboardplus.data

import android.content.Context
import android.util.Log
import com.rafyvitto.materialboardplus.engine.NgramModel
import com.rafyvitto.materialboardplus.engine.UserHistory
import com.rafyvitto.materialboardplus.engine.WordList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

/** A language the keyboard ships a dictionary for. */
data class LanguageInfo(val code: String, val name: String, val nativeName: String)

/** Loads bundled dictionaries once per process and keeps them in memory. */
class DictionaryRepository(private val context: Context) {
    private val cache = HashMap<String, WordList>()
    private val ngramCache = HashMap<String, NgramModel>()
    private val mutex = Mutex()

    suspend fun load(code: String): WordList? = mutex.withLock {
        cache[code]?.let { return it }
        withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("dict/$code.txt").use { WordList.parse(code, it) }
            }.onFailure { Log.w(TAG, "No dictionary for $code", it) }.getOrNull()
        }?.also { cache[code] = it }
    }

    suspend fun loadNgram(code: String): NgramModel? = mutex.withLock {
        ngramCache[code]?.let { return it }
        withContext(Dispatchers.IO) {
            runCatching {
                context.assets.open("dict/${code}_ngrams.txt").use { NgramModel.parse(code, it) }
            }.onFailure { Log.w(TAG, "No ngrams for $code", it) }.getOrNull()
        }?.also { ngramCache[code] = it }
    }

    suspend fun loadAll(codes: List<String>): List<WordList> = codes.mapNotNull { load(it) }

    suspend fun loadAllNgrams(codes: List<String>): List<NgramModel> = codes.mapNotNull { loadNgram(it) }

    companion object {
        private const val TAG = "DictionaryRepository"

        val AVAILABLE = listOf(
            LanguageInfo("en", "English", "English"),
            LanguageInfo("es", "Spanish", "Español"),
        )

        fun info(code: String) = AVAILABLE.find { it.code == code }
    }
}

/** Persists [UserHistory] (learned words, word pairs, blocked words) to app-private storage. */
class HistoryStore(context: Context) {
    val history = UserHistory()
    private val file = File(context.filesDir, "user_history.tsv")
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    init {
        scope.launch {
            mutex.withLock {
                if (file.exists()) runCatching { file.reader().use { history.readFrom(it) } }
            }
        }
    }

    /** Writes to disk in the background if anything changed. */
    fun saveAsync() {
        if (!history.dirty) return
        scope.launch {
            mutex.withLock {
                runCatching {
                    val tmp = File(file.parentFile, file.name + ".tmp")
                    tmp.writer().use { history.writeTo(it) }
                    tmp.renameTo(file)
                }
            }
        }
    }
}
