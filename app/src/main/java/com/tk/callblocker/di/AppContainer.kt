package com.tk.callblocker.di

import android.app.ActivityManager
import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tk.callblocker.common.DispatcherProvider
import com.tk.callblocker.data.BlockedCallJsonCodec
import com.tk.callblocker.data.KeyValueBlockedCallLog
import com.tk.callblocker.data.KeyValueBlockingSettings
import com.tk.callblocker.data.platform.ActivityManagerBackgroundRestriction
import com.tk.callblocker.data.platform.AndroidContactsPermission
import com.tk.callblocker.data.platform.ContentResolverContactsChecker
import com.tk.callblocker.data.platform.RoleManagerCallScreeningRole
import com.tk.callblocker.data.platform.SharedPreferencesKeyValueStore
import com.tk.callblocker.domain.BackgroundRestriction
import com.tk.callblocker.domain.BlockedCallLog
import com.tk.callblocker.domain.BlockingSettings
import com.tk.callblocker.domain.CallScreener
import com.tk.callblocker.domain.CallScreeningRole
import com.tk.callblocker.domain.ContactsPermission
import com.tk.callblocker.domain.RecordBlockedCallUseCase
import com.tk.callblocker.ui.logs.LogsViewModel
import com.tk.callblocker.ui.logs.TimestampFormatter
import com.tk.callblocker.ui.main.MainViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import java.time.Clock
import java.time.ZoneId
import java.util.Locale

class AppContainer(
    application: Application,
) {
    private val dispatchers: DispatcherProvider = DefaultDispatcherProvider()
    private val keyValueStore =
        SharedPreferencesKeyValueStore(
            application.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE),
        )
    private val blockingSettings: BlockingSettings = KeyValueBlockingSettings(keyValueStore, dispatchers)
    private val blockedCallLog: BlockedCallLog =
        KeyValueBlockedCallLog(
            store = keyValueStore,
            codec = BlockedCallJsonCodec(),
            clock = Clock.systemUTC(),
            dispatchers = dispatchers,
        )
    private val callScreeningRole: CallScreeningRole =
        RoleManagerCallScreeningRole(
            requireNotNull(application.getSystemService(RoleManager::class.java)) {
                "[AppContainer] RoleManager is not available on this device"
            },
        )

    private val contactsPermission: ContactsPermission = AndroidContactsPermission(application)

    // Lazy: only the main screen needs it, and call screening should start with as little work as possible.
    private val backgroundRestriction: BackgroundRestriction by lazy {
        ActivityManagerBackgroundRestriction(
            requireNotNull(application.getSystemService(ActivityManager::class.java)) {
                "[AppContainer] ActivityManager is not available on this device"
            },
        )
    }

    val applicationScope = CoroutineScope(SupervisorJob() + dispatchers.default)

    val callScreener =
        CallScreener(
            blockingSettings = blockingSettings,
            contactsChecker =
                ContentResolverContactsChecker(
                    contentResolver = application.contentResolver,
                    contactsPermission = contactsPermission,
                    dispatchers = dispatchers,
                ),
        )

    val recordBlockedCall = RecordBlockedCallUseCase(blockedCallLog)

    fun mainViewModelFactory(): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                MainViewModel(blockingSettings, callScreeningRole, contactsPermission, backgroundRestriction)
            }
        }

    fun logsViewModelFactory(): ViewModelProvider.Factory =
        viewModelFactory {
            initializer {
                LogsViewModel(blockedCallLog, TimestampFormatter(Locale.getDefault(), ZoneId.systemDefault()))
            }
        }

    private companion object {
        const val PREFERENCES_FILE_NAME = "call_blocker_prefs"
    }
}
