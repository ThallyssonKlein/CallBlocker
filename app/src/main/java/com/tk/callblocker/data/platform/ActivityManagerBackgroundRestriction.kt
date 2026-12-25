package com.tk.callblocker.data.platform

import android.app.ActivityManager
import com.tk.callblocker.domain.BackgroundRestriction

class ActivityManagerBackgroundRestriction(
    private val activityManager: ActivityManager,
) : BackgroundRestriction {
    override fun isRestricted(): Boolean = activityManager.isBackgroundRestricted
}
