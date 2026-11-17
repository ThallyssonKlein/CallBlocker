package com.tk.callblocker.ui.main

import app.cash.turbine.test
import com.tk.callblocker.R
import com.tk.callblocker.domain.BlockingSettings
import com.tk.callblocker.domain.CallScreeningRole
import com.tk.callblocker.testing.MainDispatcherExtension
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith

private fun makeMockSettings(isEnabled: Boolean): BlockingSettings =
    mockk {
        coEvery { isBlockingEnabled() } returns isEnabled
        coEvery { enableBlocking() } returns Unit
        coEvery { disableBlocking() } returns Unit
    }

private fun makeMockRole(isHeld: Boolean): CallScreeningRole = mockk { coEvery { isHeld() } returns isHeld }

@ExtendWith(MainDispatcherExtension::class)
class MainViewModelTest {
    @Test
    fun `should show enabled when blocking is on and the role is held`() =
        runTest {
            val viewModel = MainViewModel(makeMockSettings(isEnabled = true), makeMockRole(isHeld = true))

            viewModel.onScreenResumed()

            assertEquals(MainUiState(BlockingStatus.ENABLED), viewModel.state.value)
        }

    @Test
    fun `should show disabled when blocking is off and the role is held`() =
        runTest {
            val viewModel = MainViewModel(makeMockSettings(isEnabled = false), makeMockRole(isHeld = true))

            viewModel.onScreenResumed()

            assertEquals(MainUiState(BlockingStatus.DISABLED), viewModel.state.value)
        }

    @Test
    fun `should disable blocking when the role was revoked outside the app`() =
        runTest {
            val settings = makeMockSettings(isEnabled = true)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = false))

            viewModel.onScreenResumed()

            coVerify { settings.disableBlocking() }
            assertEquals(MainUiState(BlockingStatus.ROLE_MISSING), viewModel.state.value)
        }

    @Test
    fun `should keep blocking untouched when the role is missing and blocking is off`() =
        runTest {
            val settings = makeMockSettings(isEnabled = false)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = false))

            viewModel.onScreenResumed()

            coVerify(exactly = 0) { settings.disableBlocking() }
            assertEquals(MainUiState(BlockingStatus.ROLE_MISSING), viewModel.state.value)
        }

    @Test
    fun `should disable blocking when the toggle is clicked while blocking is on`() =
        runTest {
            val settings = makeMockSettings(isEnabled = true)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = true))

            viewModel.onToggleClicked()

            coVerify { settings.disableBlocking() }
        }

    @Test
    fun `should enable blocking when the toggle is clicked and the role is held`() =
        runTest {
            val settings = makeMockSettings(isEnabled = false)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = true))

            viewModel.onToggleClicked()

            coVerify { settings.enableBlocking() }
        }

    @Test
    fun `should request the role when the toggle is clicked and the role is missing`() =
        runTest {
            val settings = makeMockSettings(isEnabled = false)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = false))

            viewModel.events.test {
                viewModel.onToggleClicked()

                assertEquals(MainEvent.RequestCallScreeningRole, awaitItem())
            }
            coVerify(exactly = 0) { settings.enableBlocking() }
        }

    @Test
    fun `should enable blocking when the role request is granted`() =
        runTest {
            val settings = makeMockSettings(isEnabled = false)
            val viewModel = MainViewModel(settings, makeMockRole(isHeld = true))

            viewModel.onRoleRequestGranted()

            coVerify { settings.enableBlocking() }
        }

    @Test
    fun `should show a message when the role request fails`() =
        runTest {
            val viewModel = MainViewModel(makeMockSettings(isEnabled = false), makeMockRole(isHeld = false))

            viewModel.events.test {
                viewModel.onRoleRequestFailed()

                assertEquals(MainEvent.ShowMessage(R.string.role_request_failed), awaitItem())
            }
        }

    @Test
    fun `should show a message when the contacts permission is denied`() =
        runTest {
            val viewModel = MainViewModel(makeMockSettings(isEnabled = false), makeMockRole(isHeld = false))

            viewModel.events.test {
                viewModel.onContactsPermissionDenied()

                assertEquals(MainEvent.ShowMessage(R.string.permission_contacts_denied), awaitItem())
            }
        }
}
