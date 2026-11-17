package com.tk.callblocker.domain

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test

private const val NUMBER = "+5511999999999"

class RecordBlockedCallUseCaseTest {
    @Test
    fun `should record the number in the blocked call log`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>(relaxUnitFun = true)
            val useCase = RecordBlockedCallUseCase(blockedCallLog)

            useCase(NUMBER)

            coVerify { blockedCallLog.record(NUMBER) }
        }

    @Test
    fun `should not propagate the failure when the stored log is corrupted`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>()
            coEvery { blockedCallLog.record(NUMBER) } throws BlockedCallLogCorruptedException(IllegalStateException("bad json"))
            val useCase = RecordBlockedCallUseCase(blockedCallLog)

            useCase(NUMBER)

            coVerify { blockedCallLog.record(NUMBER) }
        }
}
