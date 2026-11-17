package com.tk.callblocker

import android.telecom.Call
import android.telecom.CallScreeningService
import com.tk.callblocker.domain.ScreeningDecision
import kotlinx.coroutines.launch

// Registered as the system call-screening service (requires ROLE_CALL_SCREENING).
// The OS invokes it before every incoming call rings.
class CallBlockerService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val container = appContainer()
        val number = callDetails.handle?.schemeSpecificPart

        container.applicationScope.launch {
            val decision = container.callScreener.decide(number)
            if (decision is ScreeningDecision.Block) container.recordBlockedCall(decision.number)

            respondToCall(callDetails, responseFor(decision))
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
