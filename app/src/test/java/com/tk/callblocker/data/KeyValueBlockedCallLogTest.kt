package com.tk.callblocker.data

import com.tk.callblocker.domain.BlockedCallEntry
import com.tk.callblocker.domain.BlockedCallLogCorruptedException
import com.tk.callblocker.testing.TestDispatcherProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

private const val KEY_BLOCKED_LOGS = "blocked_logs"
private const val RAW_JSON = "stored-json"
private const val ENCODED_JSON = "encoded-json"
private const val NOW_MILLIS = 5_000L
private const val MAX_ENTRIES = 200

private fun makeFixedClock(): Clock = Clock.fixed(Instant.ofEpochMilli(NOW_MILLIS), ZoneOffset.UTC)

private fun TestScope.makeLog(
    store: KeyValueStore,
    codec: BlockedCallJsonCodec,
) = KeyValueBlockedCallLog(
    store = store,
    codec = codec,
    clock = makeFixedClock(),
    dispatchers = TestDispatcherProvider(StandardTestDispatcher(testScheduler)),
)

class KeyValueBlockedCallLogTest {
    @Test
    fun `should store the first blocked call when nothing was stored`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val codec = mockk<BlockedCallJsonCodec>()
            val encodedEntries = slot<List<BlockedCallEntry>>()
            every { store.getString(KEY_BLOCKED_LOGS) } returns null
            every { codec.encode(capture(encodedEntries)) } returns ENCODED_JSON

            makeLog(store, codec).record("111")

            assertEquals(listOf(BlockedCallEntry("111", NOW_MILLIS)), encodedEntries.captured)
            verify { store.putString(KEY_BLOCKED_LOGS, ENCODED_JSON) }
        }

    @Test
    fun `should put the newest blocked call first`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val codec = mockk<BlockedCallJsonCodec>()
            val encodedEntries = slot<List<BlockedCallEntry>>()
            val olderEntry = BlockedCallEntry("111", 1L)
            every { store.getString(KEY_BLOCKED_LOGS) } returns RAW_JSON
            every { codec.decode(RAW_JSON) } returns listOf(olderEntry)
            every { codec.encode(capture(encodedEntries)) } returns ENCODED_JSON

            makeLog(store, codec).record("222")

            assertEquals(listOf(BlockedCallEntry("222", NOW_MILLIS), olderEntry), encodedEntries.captured)
        }

    @Test
    fun `should keep only the newest entries when the log is full`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val codec = mockk<BlockedCallJsonCodec>()
            val encodedEntries = slot<List<BlockedCallEntry>>()
            val fullLog = List(MAX_ENTRIES) { index -> BlockedCallEntry("old-$index", index.toLong()) }
            every { store.getString(KEY_BLOCKED_LOGS) } returns RAW_JSON
            every { codec.decode(RAW_JSON) } returns fullLog
            every { codec.encode(capture(encodedEntries)) } returns ENCODED_JSON

            makeLog(store, codec).record("new")

            assertEquals(MAX_ENTRIES, encodedEntries.captured.size)
            assertEquals(BlockedCallEntry("new", NOW_MILLIS), encodedEntries.captured.first())
            assertEquals(fullLog[MAX_ENTRIES - 2], encodedEntries.captured.last())
        }

    @Test
    fun `should propagate the failure when the stored log is corrupted`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)
            val codec = mockk<BlockedCallJsonCodec>()
            every { store.getString(KEY_BLOCKED_LOGS) } returns RAW_JSON
            every { codec.decode(RAW_JSON) } throws BlockedCallLogCorruptedException(IllegalStateException("bad json"))
            val log = makeLog(store, codec)

            assertThrows<BlockedCallLogCorruptedException>("record should fail on a corrupted log") {
                log.record("111")
            }
        }

    @Test
    fun `should return an empty list when nothing was stored`() =
        runTest {
            val store = mockk<KeyValueStore>()
            every { store.getString(KEY_BLOCKED_LOGS) } returns null

            val entries = makeLog(store, mockk()).findAll()

            assertEquals(emptyList<BlockedCallEntry>(), entries)
        }

    @Test
    fun `should return the decoded entries when a log was stored`() =
        runTest {
            val store = mockk<KeyValueStore>()
            val codec = mockk<BlockedCallJsonCodec>()
            val storedEntries = listOf(BlockedCallEntry("111", 1L))
            every { store.getString(KEY_BLOCKED_LOGS) } returns RAW_JSON
            every { codec.decode(RAW_JSON) } returns storedEntries

            val entries = makeLog(store, codec).findAll()

            assertEquals(storedEntries, entries)
        }

    @Test
    fun `should remove the stored log when it is cleared`() =
        runTest {
            val store = mockk<KeyValueStore>(relaxUnitFun = true)

            makeLog(store, mockk()).clear()

            verify { store.remove(KEY_BLOCKED_LOGS) }
        }
}
