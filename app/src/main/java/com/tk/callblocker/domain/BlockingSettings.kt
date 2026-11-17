package com.tk.callblocker.domain

interface BlockingSettings {
    suspend fun isBlockingEnabled(): Boolean

    suspend fun enableBlocking()

    suspend fun disableBlocking()
}
