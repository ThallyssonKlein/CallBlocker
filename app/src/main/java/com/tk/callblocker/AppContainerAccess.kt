package com.tk.callblocker

import android.content.Context
import com.tk.callblocker.di.AppContainer

fun Context.appContainer(): AppContainer = (applicationContext as CallBlockerApplication).container
