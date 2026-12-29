package com.rafyvitto.materialboardplus

import android.app.Application
import android.content.Context
import com.rafyvitto.materialboardplus.data.ClipboardRepository
import com.rafyvitto.materialboardplus.data.DictionaryRepository
import com.rafyvitto.materialboardplus.data.HistoryStore
import com.rafyvitto.materialboardplus.data.SettingsRepository

/** Manual dependency container shared by the keyboard service and the settings app. */
class AppContainer(context: Context) {
    val settings = SettingsRepository(context)
    val dictionaries = DictionaryRepository(context)
    val historyStore = HistoryStore(context)
    val clipboard = ClipboardRepository(context)
}

class MaterialBoardApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

val Context.appContainer: AppContainer
    get() = (applicationContext as MaterialBoardApplication).container
