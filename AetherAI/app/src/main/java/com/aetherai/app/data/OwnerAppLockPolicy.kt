package com.aetherai.app.data

/** Policy for the optional owner PIN gate. Activity transitions are not security events. */
object OwnerAppLockPolicy {
    /** Existing PIN-protected installs retain protection; new installs may opt in. */
    fun defaultEnabled(ownerPinConfigured: Boolean): Boolean = ownerPinConfigured

    /** Only the device screen-off/lock signal may trigger the automatic app lock. */
    fun shouldLockOnScreenOff(enabled: Boolean, phoneIsLocked: Boolean = true): Boolean = enabled && phoneIsLocked

    /** File pickers, permission dialogs, app switching and activity stop never lock NOUS. */
    fun shouldLockOnActivityStop(enabled: Boolean): Boolean = false
}
