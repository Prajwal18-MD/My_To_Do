package com.todo.personal.data

import android.content.Context
import android.content.SharedPreferences

/**
 * SharedPreferences wrapper for app-level settings.
 * Stores first-launch flag and daily reminder time.
 */
class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("todo_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_FIRST_LAUNCH = "is_first_launch"
        private const val KEY_REMINDER_HOUR = "daily_reminder_hour"
        private const val KEY_REMINDER_MINUTE = "daily_reminder_minute"
    }

    /** Whether the app is being launched for the first time. */
    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    /** Hour of the daily reminder (0-23). Default: 8 AM. */
    var reminderHour: Int
        get() = prefs.getInt(KEY_REMINDER_HOUR, 8)
        set(value) = prefs.edit().putInt(KEY_REMINDER_HOUR, value).apply()

    /** Minute of the daily reminder (0-59). Default: 0. */
    var reminderMinute: Int
        get() = prefs.getInt(KEY_REMINDER_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_REMINDER_MINUTE, value).apply()
}
