package com.tk.callblocker.domain

import timber.log.Timber

class RecordBlockedCallUseCase(
    private val blockedCallLog: BlockedCallLog,
) {
    suspend operator fun invoke(number: String) {
        try {
            blockedCallLog.record(number)
        } catch (e: BlockedCallLogCorruptedException) {
            Timber.e(e, "[RecordBlockedCallUseCase] blocked call could not be added to the log")
        }
    }
}
