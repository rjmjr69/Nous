package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidPermissionUsagePolicyTest {
    @Test
    fun smsInboxRequiresBothAssistantRoleAndReadPermission() {
        assertTrue(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = true, readSmsPermissionGranted = true))
        assertFalse(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = false, readSmsPermissionGranted = true))
        assertFalse(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = true, readSmsPermissionGranted = false))
    }

    @Test
    fun smsPermissionIsNeverRequestedBeforeAssistantRoleIsSelected() {
        assertFalse(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = false, readSmsPermissionGranted = false))
        assertTrue(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = true, readSmsPermissionGranted = false))
        assertFalse(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = true, readSmsPermissionGranted = true))
    }

    @Test
    fun bluetoothAdapterStateRequiresConnectPermissionOnAndroid12AndLater() {
        assertTrue(BluetoothStatusAccessPolicy.canReadAdapterState(apiLevel = 30, hasConnectPermission = false))
        assertFalse(BluetoothStatusAccessPolicy.canReadAdapterState(apiLevel = 31, hasConnectPermission = false))
        assertTrue(BluetoothStatusAccessPolicy.canReadAdapterState(apiLevel = 31, hasConnectPermission = true))
        assertFalse(BluetoothStatusAccessPolicy.canReadAdapterState(apiLevel = 35, hasConnectPermission = false))
        assertTrue(BluetoothStatusAccessPolicy.canReadAdapterState(apiLevel = 35, hasConnectPermission = true))
    }
}
