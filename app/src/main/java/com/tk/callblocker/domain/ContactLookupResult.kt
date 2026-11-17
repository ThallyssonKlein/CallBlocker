package com.tk.callblocker.domain

sealed interface ContactLookupResult {
    data object InContacts : ContactLookupResult

    data object NotInContacts : ContactLookupResult

    data object PermissionMissing : ContactLookupResult
}
