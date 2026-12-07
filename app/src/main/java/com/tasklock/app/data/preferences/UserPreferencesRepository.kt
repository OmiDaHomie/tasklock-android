package com.tasklock.app.data.preferences

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists lightweight user settings such as Strict Mode state.
 */
class UserPreferencesRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _strictModeEnabled = MutableStateFlow(
        prefs.getBoolean(KEY_STRICT_MODE, false)
    )
    val strictModeEnabled: StateFlow<Boolean> = _strictModeEnabled.asStateFlow()

    fun setStrictModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_STRICT_MODE, enabled).apply()
        _strictModeEnabled.value = enabled
    }

    companion object {
        private const val PREFS_NAME = "tasklock_prefs"
        private const val KEY_STRICT_MODE = "strict_mode_enabled"
    }
}
