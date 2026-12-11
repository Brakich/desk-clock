package org.sleepycoffee.deskclock.pc

import org.json.JSONObject

object PcMessages {
    fun lock(): String = JSONObject().put("t", "lock").toString()

    fun unlock(password: String): String =
        JSONObject().put("t", "unlock").put("password", password).toString()

    fun shutdown(): String = JSONObject().put("t", "shutdown").toString()

    fun cancelShutdown(): String = JSONObject().put("t", "shutdownCancel").toString()
}