package com.tk.callblocker.data.platform

import android.app.role.RoleManager
import com.tk.callblocker.domain.CallScreeningRole

class RoleManagerCallScreeningRole(
    private val roleManager: RoleManager,
) : CallScreeningRole {
    override fun isHeld(): Boolean = roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
}
