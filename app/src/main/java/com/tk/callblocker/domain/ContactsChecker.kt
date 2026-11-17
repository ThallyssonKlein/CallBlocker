package com.tk.callblocker.domain

interface ContactsChecker {
    suspend fun lookup(number: String): ContactLookupResult
}
