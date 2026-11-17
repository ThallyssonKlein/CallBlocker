package com.tk.callblocker.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tk.callblocker.R
import com.tk.callblocker.domain.BlockedCallLog
import com.tk.callblocker.domain.BlockedCallLogCorruptedException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class LogsViewModel(
    private val blockedCallLog: BlockedCallLog,
    private val timestampFormatter: TimestampFormatter,
) : ViewModel() {
    private val _state = MutableStateFlow<LogsUiState>(LogsUiState.Loading)
    val state: StateFlow<LogsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { loadLogs() }
    }

    fun onClearConfirmed() {
        viewModelScope.launch {
            blockedCallLog.clear()
            loadLogs()
        }
    }

    private suspend fun loadLogs() {
        _state.value =
            try {
                val items = blockedCallLog.findAll().map { entry -> entry.toItem(timestampFormatter) }
                if (items.isEmpty()) LogsUiState.Empty else LogsUiState.Content(items)
            } catch (e: BlockedCallLogCorruptedException) {
                Timber.e(e, "[LogsViewModel] blocked call log could not be loaded")
                LogsUiState.Error(R.string.logs_error)
            }
    }
}
