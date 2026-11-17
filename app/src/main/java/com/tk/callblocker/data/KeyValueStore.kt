package com.tk.callblocker.data

interface KeyValueStore {
    fun getBoolean(key: String): Boolean?

    fun putBoolean(
        key: String,
        value: Boolean,
    )

    fun getString(key: String): String?

    fun putString(
        key: String,
        value: String,
    )

    fun remove(key: String)
}
