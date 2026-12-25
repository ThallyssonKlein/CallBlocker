package com.tk.callblocker.ui.main

import androidx.annotation.StringRes
import com.tk.callblocker.R

enum class BlockingStatus(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @StringRes val buttonRes: Int,
) {
    ENABLED(R.string.status_enabled, R.string.status_description_enabled, R.string.button_disable),
    DISABLED(R.string.status_disabled, R.string.status_description_disabled, R.string.button_enable),
    ROLE_MISSING(R.string.status_disabled, R.string.status_description_role_missing, R.string.button_enable),
    CONTACTS_PERMISSION_MISSING(
        R.string.status_contacts_missing,
        R.string.status_description_contacts_missing,
        R.string.button_allow_contacts,
    ),
}
