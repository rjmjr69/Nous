package com.aetherai.app

/**
 * App-owned boundary for owner-only local data. Startup may read data before Compose draws the
 * owner gate; after enforcement is enabled, only an authenticated owner session may access it.
 * Guest mode always denies owner data, even after its timer expires, until the owner unlocks again.
 */
class OwnerDataAccessGate {
    @Volatile var enforcementEnabled: Boolean = true
    @Volatile var ownerUnlocked: Boolean = false
    @Volatile var guestMode: Boolean = false

    fun canAccessOwnerData(): Boolean {
        if (!enforcementEnabled) return true
        return ownerUnlocked && !guestMode
    }
}
