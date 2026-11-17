package com.tk.callblocker.ui.logs

import androidx.annotation.StringRes

sealed interface LogsUiState {
    data object Loading : LogsUiState

    data object Empty : LogsUiState

    data class Content(
        val items: List<BlockedCallItem>,
    ) : LogsUiState

    data class Error(
        @StringRes val messageRes: Int,
    ) : LogsUiState
}
