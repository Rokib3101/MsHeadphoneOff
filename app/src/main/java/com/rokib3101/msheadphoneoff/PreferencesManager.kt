package com.rokib3101.msheadphoneoff

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var isEnforceEnabled: Boolean
        get() = prefs.getBoolean(KEY_ENFORCE_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_ENFORCE_ENABLED, value).apply()

    var lastKnownState: AudioState
        get() {
            val name = prefs.getString(KEY_LAST_STATE, AudioState.STOPPED.name) ?: AudioState.STOPPED.name
            return try {
                AudioState.valueOf(name)
            } catch (e: Exception) {
                AudioState.STOPPED
            }
        }
        set(value) = prefs.edit().putString(KEY_LAST_STATE, value.name).apply()

    companion object {
        private const val PREF_NAME = "ms_headphone_off_prefs"
        private const val KEY_ENFORCE_ENABLED = "enforce_enabled"
        private const val KEY_LAST_STATE = "last_state"
    }
}
