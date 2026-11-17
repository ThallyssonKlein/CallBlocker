package com.tk.callblocker.data

import com.tk.callblocker.common.DispatcherProvider
import com.tk.callblocker.domain.BlockedCallEntry
import com.tk.callblocker.domain.BlockedCallLog
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.time.Clock

class KeyValueBlockedCallLog(
    private val store: KeyValueStore,
    private val codec: BlockedCallJsonCodec,
    private val clock: Clock,
    private val dispatchers: DispatcherProvider,
) : BlockedCallLog {
    private val writeLock = Mutex()

    override suspend fun record(number: String) {
        writeLock.withLock {
            withContext(dispatchers.io) {
                val newEntry = BlockedCallEntry(number = number, timestamp = clock.millis())
                val updatedEntries = (listOf(newEntry) + readEntries()).take(MAX_ENTRIES)
                store.putString(KEY_BLOCKED_LOGS, codec.encode(updatedEntries))
                Timber.i("[KeyValueBlockedCallLog] blocked call recorded, entries kept: %d", updatedEntries.size)
            }
        }
    }

    override suspend fun findAll(): List<BlockedCallEntry> = withContext(dispatchers.io) { readEntries() }

    override suspend fun clear() {
        writeLock.withLock {
            withContext(dispatchers.io) { store.remove(KEY_BLOCKED_LOGS) }
        }
        Timber.i("[KeyValueBlockedCallLog] blocked call log cleared")
    }

    private fun readEntries(): List<BlockedCallEntry> {
        val rawJson = store.getString(KEY_BLOCKED_LOGS) ?: return emptyList()
        return codec.decode(rawJson)
    }

    private companion object {
        const val KEY_BLOCKED_LOGS = "blocked_logs"
        const val MAX_ENTRIES = 200
    }
}
