package com.tk.callblocker

import android.telecom.Call
import android.telecom.CallScreeningService
import com.tk.callblocker.domain.ScreeningDecision
import kotlinx.coroutines.launch

// Registered as the system call-screening service (requires ROLE_CALL_SCREENING).
// The OS invokes it before an incoming call rings and also when an outgoing call is placed.
class CallBlockerService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection == Call.Details.DIRECTION_OUTGOING) {
            respondToCall(callDetails, responseFor(ScreeningDecision.Allow))
            return
        }

        val container = appContainer()
        val number = callDetails.handle?.schemeSpecificPart

        container.applicationScope.launch {
            val decision = container.callScreener.decide(number)
            // Answered before recording: the system may kill the app at any moment, and the call comes first.
            respondToCall(callDetails, responseFor(decision))
            if (decision is ScreeningDecision.Block) container.recordBlockedCall(decision.number)
        }
    }

    private fun responseFor(decision: ScreeningDecision): CallResponse =
        when (decision) {
            ScreeningDecision.Allow -> CallResponse.Builder().build()
            is ScreeningDecision.Block ->
                CallResponse
                    .Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipNotification(true)
                    .build()
        }
}
