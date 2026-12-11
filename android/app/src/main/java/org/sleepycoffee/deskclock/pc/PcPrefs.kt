package org.sleepycoffee.deskclock.pc

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class PcNotification(
    val key: String,
    val app: String,
    val title: String,
    val text: String,
    val at: Long
)

object PcPrefs {
    private const val FILE = "deskclock_pc"
    private const val KEY_PASSWORD = "pc_password"
    private const val KEY_QUEUE = "notifications"
    private const val MAX = 24

    private fun sp(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun password(c: Context): String = sp(c).getString(KEY_PASSWORD, "") ?: ""

    fun setPassword(c: Context, value: String) {
        sp(c).edit().putString(KEY_PASSWORD, value).apply()
    }

    fun queue(c: Context): List<PcNotification> {
        val raw = sp(c).getString(KEY_QUEUE, "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val out = ArrayList<PcNotification>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            out.add(
                PcNotification(
                    key = o.optString("key"),
                    app = o.optString("app"),
                    title = o.optString("title"),
                    text = o.optString("text"),
                    at = o.optLong("at")
                )
            )
        }
        return out
    }

    fun put(c: Context, n: PcNotification) {
        val next = ArrayList<PcNotification>()
        next.add(n)
        queue(c).filterTo(next) { it.key != n.key }
        save(c, next.take(MAX))
    }

    fun remove(c: Context, key: String) {
        save(c, queue(c).filterNot { it.key == key })
    }

    fun clear(c: Context) = save(c, emptyList())

    private fun save(c: Context, items: List<PcNotification>) {
        val arr = JSONArray()
        items.forEach { n ->
            arr.put(
                JSONObject()
                    .put("key", n.key)
                    .put("app", n.app)
                    .put("title", n.title)
                    .put("text", n.text)
                    .put("at", n.at)
            )
        }
        sp(c).edit().putString(KEY_QUEUE, arr.toString()).apply()
    }
}