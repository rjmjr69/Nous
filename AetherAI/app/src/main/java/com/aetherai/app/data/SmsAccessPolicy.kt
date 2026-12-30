package com.aetherai.app.data

/** Policy for SMS inbox access: Android role selection is a prerequisite, not owner consent. */
object SmsAccessPolicy {
    fun canReadInbox(
        defaultAssistantRoleHeld: Boolean,
        readSmsPermissionGranted: Boolean
    ): Boolean = defaultAssistantRoleHeld && readSmsPermissionGranted

    fun shouldRequestReadPermission(
        defaultAssistantRoleHeld: Boolean,
        readSmsPermissionGranted: Boolean
    ): Boolean = defaultAssistantRoleHeld && !readSmsPermissionGranted
}


/** Bluetooth adapter state/name access requires BLUETOOTH_CONNECT on Android 12+. */
object BluetoothStatusAccessPolicy {
    fun canReadAdapterState(apiLevel: Int, hasConnectPermission: Boolean): Boolean =
        apiLevel < 31 || hasConnectPermission
}
