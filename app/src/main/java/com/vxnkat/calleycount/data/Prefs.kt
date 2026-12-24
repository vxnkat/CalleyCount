package com.vxnkat.calleycount.data

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("calleycount", Context.MODE_PRIVATE)

    /** 0 = system, 1 = light, 2 = dark */
    var theme: Int
        get() = sp.getInt("theme", 0).coerceIn(0, 2)
        set(v) = sp.edit().putInt("theme", v).apply()

    var tourSeen: Boolean
        get() = sp.getBoolean("tourSeen", false)
        set(v) = sp.edit().putBoolean("tourSeen", v).apply()

    /** Master switch for every reminder. */
    var remindersOn: Boolean
        get() = sp.getBoolean("remindersOn", true)
        set(v) = sp.edit().putBoolean("remindersOn", v).apply()

    /** Minutes after midnight when reminders for all-day items fire. */
    var allDayMinutes: Int
        get() = sp.getInt("allDayMinutes", 9 * 60).coerceIn(0, 1439)
        set(v) = sp.edit().putInt("allDayMinutes", v).apply()

    /** "builtin:chime", "builtin:bell", "builtin:pulse", "builtin:soft", "sys", "silent" or "custom:<id>". */
    var defaultSound: String
        get() = sp.getString("defaultSound", "builtin:chime") ?: "builtin:chime"
        set(v) = sp.edit().putString("defaultSound", v).apply()
}
