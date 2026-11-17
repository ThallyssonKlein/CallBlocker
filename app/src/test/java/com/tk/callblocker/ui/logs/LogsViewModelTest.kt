package com.tk.callblocker.ui.logs

import com.tk.callblocker.R
import com.tk.callblocker.domain.BlockedCallEntry
import com.tk.callblocker.domain.BlockedCallLog
import com.tk.callblocker.domain.BlockedCallLogCorruptedException
import com.tk.callblocker.testing.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

private fun makeMockFormatter(): TimestampFormatter = mockk { every { format(any()) } answers { "formatted-${firstArg<Long>()}" } }

@ExtendWith(MainDispatcherExtension::class)
class LogsViewModelTest {
    @Test
    fun `should expose the formatted items when the log has entries`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>()
            coEvery { blockedCallLog.findAll() } returns listOf(BlockedCallEntry("111", 1L), BlockedCallEntry("222", 2L))

            val viewModel = LogsViewModel(blockedCallLog, makeMockFormatter())

            val expectedItems = listOf(BlockedCallItem("111", "formatted-1"), BlockedCallItem("222", "formatted-2"))
            assertEquals(LogsUiState.Content(expectedItems), viewModel.state.value)
        }

    @Test
    fun `should expose the empty state when the log has no entries`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>()
            coEvery { blockedCallLog.findAll() } returns emptyList()

            val viewModel = LogsViewModel(blockedCallLog, makeMockFormatter())

            assertEquals(LogsUiState.Empty, viewModel.state.value)
        }

    @Test
    fun `should expose the error state when the stored log is corrupted`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>()
            coEvery { blockedCallLog.findAll() } throws BlockedCallLogCorruptedException(IllegalStateException("bad json"))

            val viewModel = LogsViewModel(blockedCallLog, makeMockFormatter())

            assertEquals(LogsUiState.Error(R.string.logs_error), viewModel.state.value)
        }

    @Test
    fun `should clear the log and expose the empty state when clearing is confirmed`() =
        runTest {
            val blockedCallLog = mockk<BlockedCallLog>()
            coEvery { blockedCallLog.findAll() } returns listOf(BlockedCallEntry("111", 1L)) andThen emptyList()
            coEvery { blockedCallLog.clear() } returns Unit
            val viewModel = LogsViewModel(blockedCallLog, makeMockFormatter())

            viewModel.onClearConfirmed()

            coVerify { blockedCallLog.clear() }
            assertEquals(LogsUiState.Empty, viewModel.state.value)
        }
}
