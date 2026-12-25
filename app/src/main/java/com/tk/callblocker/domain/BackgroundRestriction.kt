package com.tk.callblocker.domain

interface BackgroundRestriction {
    fun isRestricted(): Boolean
}
