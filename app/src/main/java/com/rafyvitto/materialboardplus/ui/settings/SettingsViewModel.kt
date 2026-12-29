package com.rafyvitto.materialboardplus.ui.settings

import android.app.Application
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rafyvitto.materialboardplus.appContainer
import com.rafyvitto.materialboardplus.data.KeyboardSettings
import com.rafyvitto.materialboardplus.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Route {
    HOME,
    LANGUAGES,
    APPEARANCE,
    THEMES,
    CORRECTION,
    KEYS,
    FEEDBACK,
    PRIVACY,
    DICTIONARY,
    ABOUT,
    CREDITS,
}

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val container = app.appContainer
    val repo: SettingsRepository = container.settings
    private val history get() = container.historyStore.history

    val settings: StateFlow<KeyboardSettings> =
        repo.settings.stateIn(viewModelScope, SharingStarted.Eagerly, repo.current.value ?: KeyboardSettings())

    val backStack = mutableStateListOf(Route.HOME)
    val route: Route get() = backStack.last()

    fun navigate(r: Route) {
        backStack += r
        if (r == Route.DICTIONARY) refreshDictionary()
    }

    fun back(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    // ---- Setup state ---------------------------------------------------------------------------
    var imeEnabled by mutableStateOf(false)
        private set
    var imeSelected by mutableStateOf(false)
        private set

    fun refreshSetup() {
        val ctx = getApplication<Application>()
        val imm = ctx.getSystemService(InputMethodManager::class.java)
        imeEnabled = imm?.enabledInputMethodList?.any { it.packageName == ctx.packageName } == true
        val current = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty()
        imeSelected = current.startsWith(ctx.packageName + "/")
    }

    // ---- Personal dictionary -------------------------------------------------------------------
    var learnedWords by mutableStateOf<List<Pair<String, Int>>>(emptyList())
        private set
    var blockedWords by mutableStateOf<List<String>>(emptyList())
        private set

    fun refreshDictionary() {
        learnedWords = history.learnedWords()
        blockedWords = history.blockedWords()
    }

    fun addWord(word: String) = editHistory { history.addPersonal(word) }
    fun removeWord(word: String) = editHistory { history.remove(word) }
    fun unblock(word: String) = editHistory { history.unblock(word) }
    fun clearLearned() = editHistory { history.clear() }

    private fun editHistory(block: () -> Unit) {
        block()
        container.historyStore.saveAsync()
        refreshDictionary()
    }

    /** Runs a settings write in the view model scope. */
    fun update(block: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { repo.block() }
    }
}
