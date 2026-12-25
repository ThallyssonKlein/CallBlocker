package com.tk.callblocker.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tk.callblocker.R
import com.tk.callblocker.domain.BackgroundRestriction
import com.tk.callblocker.domain.BlockingSettings
import com.tk.callblocker.domain.CallScreeningRole
import com.tk.callblocker.domain.ContactsPermission
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class MainViewModel(
    private val blockingSettings: BlockingSettings,
    private val callScreeningRole: CallScreeningRole,
    private val contactsPermission: ContactsPermission,
    private val backgroundRestriction: BackgroundRestriction,
) : ViewModel() {
    private val _state = MutableStateFlow(MainUiState(BlockingStatus.DISABLED))
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private val _events = Channel<MainEvent>(Channel.BUFFERED)
    val events: Flow<MainEvent> = _events.receiveAsFlow()

    fun onScreenResumed() {
        viewModelScope.launch { refreshStatus() }
    }

    fun onToggleClicked() {
        viewModelScope.launch {
            if (blockingSettings.isBlockingEnabled() && contactsPermission.isGranted()) {
                blockingSettings.disableBlocking()
                refreshStatus()
                return@launch
            }

            if (!callScreeningRole.isHeld()) {
                Timber.i("[MainViewModel] call screening role is missing, requesting it")
                _events.send(MainEvent.RequestCallScreeningRole)
                return@launch
            }

            enableBlockingAndAskForContacts()
        }
    }

    fun onRoleRequestGranted() {
        viewModelScope.launch {
            blockingSettings.enableBlocking()
            refreshStatus()
        }
    }

    fun onRoleRequestFailed() {
        viewModelScope.launch {
            Timber.w("[MainViewModel] call screening role request was not granted")
            _events.send(MainEvent.ShowMessage(R.string.role_request_failed))
            refreshStatus()
        }
    }

    fun onContactsPermissionDenied() {
        viewModelScope.launch {
            Timber.w("[MainViewModel] contacts permission was denied by the user")
            _events.send(MainEvent.ShowMessage(R.string.permission_contacts_denied))
        }
    }

    private suspend fun enableBlockingAndAskForContacts() {
        blockingSettings.enableBlocking()
        refreshStatus()
        if (contactsPermission.isGranted()) return

        _events.send(MainEvent.RequestContactsPermission)
    }

    private suspend fun refreshStatus() {
        val isRoleHeld = callScreeningRole.isHeld()
        val isEnabled = blockingSettings.isBlockingEnabled()
        if (isEnabled && !isRoleHeld) {
            Timber.w("[MainViewModel] role was revoked outside the app, disabling blocking")
            blockingSettings.disableBlocking()
        }

        val status = statusOf(isEnabled = isEnabled, isRoleHeld = isRoleHeld)
        _state.value =
            MainUiState(
                status = status,
                isRestrictedInBackground = status == BlockingStatus.ENABLED && backgroundRestriction.isRestricted(),
            )
    }

    private fun statusOf(
        isEnabled: Boolean,
        isRoleHeld: Boolean,
    ): BlockingStatus =
        when {
            !isRoleHeld -> BlockingStatus.ROLE_MISSING
            !isEnabled -> BlockingStatus.DISABLED
            !contactsPermission.isGranted() -> BlockingStatus.CONTACTS_PERMISSION_MISSING
            else -> BlockingStatus.ENABLED
        }
}
