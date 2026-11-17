package com.tk.callblocker

import android.app.Application
import com.tk.callblocker.di.AppContainer
import timber.log.Timber

class CallBlockerApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }
}
