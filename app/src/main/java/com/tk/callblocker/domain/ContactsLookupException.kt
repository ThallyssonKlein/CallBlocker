package com.tk.callblocker.domain

class ContactsLookupException(
    reason: String,
) : RuntimeException("[ContentResolverContactsChecker] contacts lookup failed: $reason")
