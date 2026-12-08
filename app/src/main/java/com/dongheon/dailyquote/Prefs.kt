package com.dongheon.dailyquote

import android.content.Context

/** 즐겨찾기와 알림 설정을 기기에 저장합니다. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("daily_quote", Context.MODE_PRIVATE)

    var favoriteIds: Set<Int>
        get() = sp.getStringSet(KEY_FAVS, emptySet())!!.mapNotNull { it.toIntOrNull() }.toSet()
        set(value) = sp.edit().putStringSet(KEY_FAVS, value.map { it.toString() }.toSet()).apply()

    var reminderEnabled: Boolean
        get() = sp.getBoolean(KEY_ENABLED, true)
        set(value) = sp.edit().putBoolean(KEY_ENABLED, value).apply()

    var reminderHour: Int
        get() = sp.getInt(KEY_HOUR, 8)
        set(value) = sp.edit().putInt(KEY_HOUR, value).apply()

    var reminderMinute: Int
        get() = sp.getInt(KEY_MINUTE, 0)
        set(value) = sp.edit().putInt(KEY_MINUTE, value).apply()

    companion object {
        private const val KEY_FAVS = "favorites"
        private const val KEY_ENABLED = "reminder_enabled"
        private const val KEY_HOUR = "reminder_hour"
        private const val KEY_MINUTE = "reminder_minute"
    }
}
