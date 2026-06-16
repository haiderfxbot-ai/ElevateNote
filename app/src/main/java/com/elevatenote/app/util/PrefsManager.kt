package com.elevatenote.app.util

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate

class PrefsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    var sortBy: Int
        get() = prefs.getInt(KEY_SORT_BY, SORT_BY_UPDATED)
        set(value) = prefs.edit().putInt(KEY_SORT_BY, value).apply()

    var appLockEnabled: Boolean
        get() = prefs.getBoolean(KEY_APP_LOCK, false)
        set(value) = prefs.edit().putBoolean(KEY_APP_LOCK, value).apply()

    var appLockPin: String
        get() = prefs.getString(KEY_APP_PIN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_APP_PIN, value).apply()

    var lastBackupPath: String
        get() = prefs.getString(KEY_LAST_BACKUP, "") ?: ""
        set(value) = prefs.edit().putString(KEY_LAST_BACKUP, value).apply()

    var gridSize: Int
        get() = prefs.getInt(KEY_GRID_SIZE, GRID_LIST)
        set(value) = prefs.edit().putInt(KEY_GRID_SIZE, value).apply()

    var showNoteCount: Boolean
        get() = prefs.getBoolean(KEY_SHOW_COUNT, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_COUNT, value).apply()

    fun applyTheme() {
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    companion object {
        private const val PREFS_NAME = "elevate_note_prefs"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_SORT_BY = "sort_by"
        private const val KEY_APP_LOCK = "app_lock"
        private const val KEY_APP_PIN = "app_pin"
        private const val KEY_LAST_BACKUP = "last_backup"
        private const val KEY_GRID_SIZE = "grid_size"
        private const val KEY_SHOW_COUNT = "show_count"

        const val SORT_BY_UPDATED = 0
        const val SORT_BY_CREATED = 1
        const val SORT_BY_TITLE = 2
        const val SORT_BY_COLOR = 3

        const val GRID_LIST = 0
        const val GRID_SMALL = 1
        const val GRID_LARGE = 2
    }
}
