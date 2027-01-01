package com.aetherai.app.data

/** Bluetooth adapter state/name access requires BLUETOOTH_CONNECT on Android 12+. */
object BluetoothStatusAccessPolicy {
    fun canReadAdapterState(apiLevel: Int, hasConnectPermission: Boolean): Boolean =
        apiLevel < 31 || hasConnectPermission

    /**
     * Runs adapter access only after the platform-version permission gate.
     * A permission revocation race or platform failure is represented as unavailable.
     */
    fun readAdapterStatus(
        apiLevel: Int,
        hasConnectPermission: Boolean,
        readAdapterStatus: () -> String
    ): String {
        if (!canReadAdapterState(apiLevel, hasConnectPermission)) {
            return "Permission not granted"
        }
        return runCatching(readAdapterStatus).getOrDefault("Unavailable")
    }
}
