package com.tk.callblocker.ui.main

import androidx.annotation.StringRes

sealed interface MainEvent {
    data object RequestCallScreeningRole : MainEvent

    data object RequestContactsPermission : MainEvent

    data class ShowMessage(
        @StringRes val messageRes: Int,
    ) : MainEvent
}
