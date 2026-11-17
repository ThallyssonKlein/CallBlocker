package com.tk.callblocker.data.platform

import android.content.ContentResolver
import android.provider.ContactsContract
import com.tk.callblocker.common.DispatcherProvider
import com.tk.callblocker.domain.ContactLookupResult
import com.tk.callblocker.domain.ContactsChecker
import com.tk.callblocker.domain.ContactsLookupException
import com.tk.callblocker.domain.ContactsPermission
import kotlinx.coroutines.withContext
import timber.log.Timber

class ContentResolverContactsChecker(
    private val contentResolver: ContentResolver,
    private val contactsPermission: ContactsPermission,
    private val dispatchers: DispatcherProvider,
) : ContactsChecker {
    override suspend fun lookup(number: String): ContactLookupResult {
        if (!contactsPermission.isGranted()) return ContactLookupResult.PermissionMissing

        return try {
            withContext(dispatchers.io) { queryContacts(number) }
        } catch (e: SecurityException) {
            Timber.w(e, "[ContentResolverContactsChecker] contacts permission was revoked during the lookup")
            ContactLookupResult.PermissionMissing
        }
    }

    private fun queryContacts(number: String): ContactLookupResult {
        val lookupUri =
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI
                .buildUpon()
                .appendPath(number)
                .build()

        val cursor =
            contentResolver.query(
                lookupUri,
                arrayOf(ContactsContract.PhoneLookup._ID),
                null,
                null,
                null,
            ) ?: throw ContactsLookupException("the contacts provider returned no cursor")

        return cursor.use {
            if (it.count > 0) ContactLookupResult.InContacts else ContactLookupResult.NotInContacts
        }
    }
}
