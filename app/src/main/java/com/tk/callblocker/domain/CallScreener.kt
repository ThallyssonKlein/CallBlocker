package com.tk.callblocker.domain

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import timber.log.Timber
import kotlin.time.Duration.Companion.seconds

class CallScreener(
    private val blockingSettings: BlockingSettings,
    private val contactsChecker: ContactsChecker,
) {
    suspend fun decide(number: String?): ScreeningDecision {
        if (number.isNullOrBlank() || !blockingSettings.isBlockingEnabled()) return ScreeningDecision.Allow

        return when (lookupOrNull(number)) {
            ContactLookupResult.NotInContacts -> blockCall(number)
            ContactLookupResult.InContacts -> ScreeningDecision.Allow
            ContactLookupResult.PermissionMissing -> allowWithoutContactsPermission()
            null -> ScreeningDecision.Allow
        }
    }

    private suspend fun lookupOrNull(number: String): ContactLookupResult? =
        try {
            withTimeout(LOOKUP_TIMEOUT) { contactsChecker.lookup(number) }
        } catch (e: TimeoutCancellationException) {
            Timber.w(e, "[CallScreener] contacts lookup timed out, allowing the call")
            null
        } catch (e: ContactsLookupException) {
            Timber.w(e, "[CallScreener] contacts lookup failed, allowing the call")
            null
        }

    private fun blockCall(number: String): ScreeningDecision {
        Timber.i("[CallScreener] call from a number outside the contacts will be blocked")
        return ScreeningDecision.Block(number)
    }

    private fun allowWithoutContactsPermission(): ScreeningDecision {
        Timber.w("[CallScreener] contacts permission is missing, allowing the call")
        return ScreeningDecision.Allow
    }

    private companion object {
        val LOOKUP_TIMEOUT = 3.seconds
    }
}
