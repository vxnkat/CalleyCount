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
}
