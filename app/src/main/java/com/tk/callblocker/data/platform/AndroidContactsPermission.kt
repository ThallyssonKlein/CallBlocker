package com.tk.callblocker.data.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.tk.callblocker.domain.ContactsPermission

class AndroidContactsPermission(
    private val applicationContext: Context,
) : ContactsPermission {
    override fun isGranted(): Boolean =
        ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.READ_CONTACTS) ==
            PackageManager.PERMISSION_GRANTED
}
