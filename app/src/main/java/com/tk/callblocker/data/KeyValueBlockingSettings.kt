package com.tk.callblocker.data

import com.tk.callblocker.common.DispatcherProvider
import com.tk.callblocker.domain.BlockingSettings
import kotlinx.coroutines.withContext
import timber.log.Timber

class KeyValueBlockingSettings(
    private val store: KeyValueStore,
    private val dispatchers: DispatcherProvider,
) : BlockingSettings {
    override suspend fun isBlockingEnabled(): Boolean = withContext(dispatchers.io) { store.getBoolean(KEY_ENABLED) ?: false }

    override suspend fun enableBlocking() {
        withContext(dispatchers.io) { store.putBoolean(KEY_ENABLED, true) }
        Timber.i("[KeyValueBlockingSettings] blocking enabled")
    }

    override suspend fun disableBlocking() {
        withContext(dispatchers.io) { store.putBoolean(KEY_ENABLED, false) }
        Timber.i("[KeyValueBlockingSettings] blocking disabled")
    }

    private companion object {
        const val KEY_ENABLED = "blocking_enabled"
    }
}
