package com.ruby.callblocker02

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("cb02", Context.MODE_PRIVATE)

    var enabled: Boolean
        get() = sp.getBoolean("enabled", true)
        set(v) = sp.edit().putBoolean("enabled", v).apply()

    var allowContacts: Boolean
        get() = sp.getBoolean("allowContacts", true)
        set(v) = sp.edit().putBoolean("allowContacts", v).apply()

    /** Mỗi dòng một số hoặc tiền tố được phép. */
    var allowListText: String
        get() = sp.getString("allowList", "") ?: ""
        set(v) = sp.edit().putString("allowList", v).apply()

    val allowList: List<String>
        get() = allowListText.lines().map { it.trim() }.filter { it.isNotEmpty() }

    fun addLog(number: String) {
        synchronized(LOCK) {
            val line = "${System.currentTimeMillis()}|$number"
            val all = (listOf(line) + logLines()).take(MAX_LOG)
            sp.edit().putString("log", all.joinToString("\n")).apply()
        }
    }

    fun logLines(): List<String> =
        (sp.getString("log", "") ?: "").lines().filter { it.isNotBlank() }

    fun clearLog() = synchronized(LOCK) { sp.edit().remove("log").apply() }

    private companion object {
        val LOCK = Any()
        const val MAX_LOG = 50
    }
}
