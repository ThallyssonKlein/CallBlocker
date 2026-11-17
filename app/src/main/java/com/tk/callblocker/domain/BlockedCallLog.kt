package com.tk.callblocker.domain

interface BlockedCallLog {
    suspend fun record(number: String)

    suspend fun findAll(): List<BlockedCallEntry>

    suspend fun clear()
}
