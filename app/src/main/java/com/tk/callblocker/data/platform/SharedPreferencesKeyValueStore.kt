package com.tk.callblocker.data.platform

import android.content.SharedPreferences
import androidx.core.content.edit
import com.tk.callblocker.data.KeyValueStore

class SharedPreferencesKeyValueStore(
    private val preferences: SharedPreferences,
) : KeyValueStore {
    override fun getBoolean(key: String): Boolean? = if (preferences.contains(key)) preferences.getBoolean(key, false) else null

    override fun putBoolean(
        key: String,
        value: Boolean,
    ) {
        preferences.edit().putBoolean(key, value).apply()
    }

    override fun getString(key: String): String? = preferences.getString(key, null)

    override fun putString(
        key: String,
        value: String,
    ) {
        // Written synchronously: the system may kill the process right after a call is answered.
        preferences.edit(commit = true) { putString(key, value) }
    }

    override fun remove(key: String) {
        preferences.edit().remove(key).apply()
    }
}
