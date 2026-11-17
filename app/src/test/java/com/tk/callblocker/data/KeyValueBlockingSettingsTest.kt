package com.tk.callblocker.data

import com.tk.callblocker.testing.TestDispatcherProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private const val KEY_ENABLED = "blocking_enabled"

class KeyValueBlockingSettingsTest {
    @Test
    fun `should report blocking as disabled when nothing was stored`() =
        runTest {
            val store = mockk<KeyValueStore>()
            every { store.getBoolean(KEY_ENABLED) } returns null
            val settings = KeyValueBlockingSettings(store, TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

            assertEquals(false, settings.isBlockingEnabled())
        }

    @Test
    fun `should report the stored value when blocking was enabled`() =
        runTest {
            val store = mockk<KeyValueStore>()
            every { store.getBoolean(KEY_ENABLED) } returns true
            val settings = KeyValueBlockingSettings(store, TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

            assertEquals(true, settings.isBlockingEnabled())
        }

    @Test
    fun `should store true when blocking is enabled`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val settings = KeyValueBlockingSettings(store, TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

            settings.enableBlocking()

            verify { store.putBoolean(KEY_ENABLED, true) }
        }

    @Test
    fun `should store false when blocking is disabled`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val settings = KeyValueBlockingSettings(store, TestDispatcherProvider(StandardTestDispatcher(testScheduler)))

            settings.disableBlocking()

            verify { store.putBoolean(KEY_ENABLED, false) }
        }
}
