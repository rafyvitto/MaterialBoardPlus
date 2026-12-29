package com.rafyvitto.materialboardplus.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.core.graphics.Insets as BarInsets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.rafyvitto.materialboardplus.MainActivity
import com.rafyvitto.materialboardplus.appContainer
import com.rafyvitto.materialboardplus.ui.keyboard.KeyboardRoot
import com.rafyvitto.materialboardplus.ui.theme.MaterialBoardTheme
import com.rafyvitto.materialboardplus.ui.theme.resolveSpec
import kotlinx.coroutines.launch

/**
 * The keyboard. Hosts the Compose UI in the IME window (which needs a lifecycle, saved-state and
 * view-model owner on its view tree) and forwards editor events to the [KeyboardController].
 */
class MaterialBoardService : InputMethodService(), LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner, KeyboardHost {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry
    override val viewModelStore: ViewModelStore get() = store

    private lateinit var controller: KeyboardController
    private var inputView: View? = null
    private var audio: AudioManager? = null

    /**
     * System bar insets of the IME window. On Android 15+ the keyboard window is edge-to-edge and the
     * system draws its "hide keyboard" / "switch keyboard" buttons over the bottom of it, so the keys
     * must sit above this area. Compose's `WindowInsets.navigationBars` reports 0 inside the IME's
     * input frame, so the raw insets are read from the window's decor view instead.
     */
    private var systemInsets by mutableStateOf(BarInsets.NONE)

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        val container = appContainer
        EmojiRecents.init(this)
        audio = getSystemService(AudioManager::class.java)
        controller = KeyboardController(this, container.dictionaries, container.historyStore, container.clipboard, container.settings)
        container.clipboard.startListening()
        lifecycleScope.launch {
            container.settings.settings.collect { controller.applySettings(it) }
        }
    }

    override fun onCreateInputView(): View {
        window.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            ViewCompat.setOnApplyWindowInsetsListener(decor) { view, insets ->
                systemInsets = BarInsets.max(
                    insets.getInsets(WindowInsetsCompat.Type.navigationBars()),
                    insets.getInsets(WindowInsetsCompat.Type.tappableElement()),
                ).let { BarInsets.of(it.left, 0, it.right, it.bottom) }
                ViewCompat.onApplyWindowInsets(view, insets)
            }
            decor.requestApplyInsets()
        }
        val settingsFlow = appContainer.settings.settings
        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@MaterialBoardService)
            setViewTreeSavedStateRegistryOwner(this@MaterialBoardService)
            setViewTreeViewModelStoreOwner(this@MaterialBoardService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindowOrReleasedFromPool)
            setContent {
                val settings by settingsFlow.collectAsStateWithLifecycle(controller.settings)
                MaterialBoardTheme(options = settings.theme, translucentSurfaces = false) {
                    val cs = MaterialTheme.colorScheme
                    val presetBg = settings.theme.keyboardTheme.resolveSpec(cs.surface.luminance() < 0.5f)?.background
                    val lightBackground = (presetBg ?: cs.surfaceContainer).luminance() > 0.5f
                    SideEffect {
                        // Dark nav-bar buttons on a light keyboard, light buttons on a dark one.
                        val w = window.window ?: return@SideEffect
                        WindowCompat.getInsetsController(w, w.decorView).isAppearanceLightNavigationBars = lightBackground
                    }
                    val padding = with(LocalDensity.current) {
                        PaddingValues(
                            start = systemInsets.left.toDp(),
                            end = systemInsets.right.toDp(),
                            bottom = systemInsets.bottom.toDp(),
                        )
                    }
                    KeyboardRoot(controller, padding)
                }
            }
        }.also { inputView = it }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        controller.onStartInput(info)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        controller.onFinishInput()
        super.onFinishInputView(finishingInput)
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        controller.onUpdateSelection(newSelStart, newSelEnd, candidatesStart, candidatesEnd)
    }

    /** Full-screen extract mode makes no sense for a phone keyboard with suggestions. */
    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onDestroy() {
        controller.destroy()
        appContainer.clipboard.stopListening()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    // ---- KeyboardHost --------------------------------------------------------------------------

    override fun inputConnection(): InputConnection? = currentInputConnection

    override fun sendKey(keyCode: Int, meta: Int) {
        val ic = currentInputConnection ?: return
        val now = SystemClock.uptimeMillis()
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta))
        ic.sendKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta))
    }

    override fun openSettings() {
        val intent = Intent(this, MainActivity::class.java).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED,
        )
        runCatching { startActivity(intent) }
        requestHideSelf(0)
    }

    override fun showImePicker() {
        getSystemService(InputMethodManager::class.java)?.showInputMethodPicker()
    }

    override fun hideKeyboard() {
        requestHideSelf(0)
    }

    override fun feedback(kind: FeedbackKind) {
        val s = controller.settings
        val view = inputView ?: return
        if (s.haptics) {
            val constant = when (kind) {
                FeedbackKind.LONG_PRESS -> HapticFeedbackConstants.LONG_PRESS
                FeedbackKind.TICK -> HapticFeedbackConstants.CLOCK_TICK
                else -> HapticFeedbackConstants.KEYBOARD_TAP
            }
            view.performHapticFeedback(constant)
        }
        if (s.sound && kind != FeedbackKind.TICK && kind != FeedbackKind.LONG_PRESS) {
            val effect = when (kind) {
                FeedbackKind.DELETE -> AudioManager.FX_KEYPRESS_DELETE
                FeedbackKind.SPACE -> AudioManager.FX_KEYPRESS_SPACEBAR
                FeedbackKind.RETURN -> AudioManager.FX_KEYPRESS_RETURN
                else -> AudioManager.FX_KEYPRESS_STANDARD
            }
            audio?.playSoundEffect(effect, -1f)
        }
    }
}
