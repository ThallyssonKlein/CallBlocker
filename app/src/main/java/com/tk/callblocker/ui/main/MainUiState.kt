package com.tk.callblocker.ui.main

data class MainUiState(
    val status: BlockingStatus,
    val isRestrictedInBackground: Boolean = false,
)
