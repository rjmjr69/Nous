package com.aetherai.app.data

/** Bluetooth adapter state/name access requires BLUETOOTH_CONNECT on Android 12+. */
object BluetoothStatusAccessPolicy {
    fun canReadAdapterState(apiLevel: Int, hasConnectPermission: Boolean): Boolean =
        apiLevel < 31 || hasConnectPermission
}
