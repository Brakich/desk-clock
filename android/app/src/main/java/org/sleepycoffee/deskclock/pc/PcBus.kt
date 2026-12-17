package org.sleepycoffee.deskclock.pc

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

/**
 * Приём кадра {"t":"settings", ...} от Windows-компаньона.
 * LinkClient отдаёт текст сюда до разбора протокола, поэтому Messages.kt
 * и исчерпывающий when по MacMessage менять не нужно.
 */
object PcBus {

    private val _settingsJson = MutableStateFlow("{}")
    val settingsJson: StateFlow<String> = _settingsJson.asStateFlow()

    /** true — кадр наш, дальше по протоколу его пускать не надо. */
    fun take(text: String): Boolean {
        if (!text.contains("settings")) return false
        val root = runCatching { JSONObject(text) }.getOrNull() ?: return false
        if (root.optString("t") != "settings") return false
        _settingsJson.value = text
        return true
    }

    fun reset() {
        _settingsJson.value = "{}"
    }
}