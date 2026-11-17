package com.tk.callblocker.domain

sealed interface ScreeningDecision {
    data object Allow : ScreeningDecision

    data class Block(
        val number: String,
    ) : ScreeningDecision
}
