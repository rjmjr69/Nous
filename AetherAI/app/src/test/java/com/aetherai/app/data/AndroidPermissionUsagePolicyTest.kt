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

    @Test
    fun bluetoothAdapterReadIsSkippedWithoutAndroid12ConnectPermission() {
        var accessed = false

        val status = BluetoothStatusAccessPolicy.readAdapterStatus(
            apiLevel = 31,
            hasConnectPermission = false
        ) {
            accessed = true
            "Enabled (Device)"
        }

        assertFalse(accessed)
        org.junit.Assert.assertEquals("Permission not granted", status)
    }

    @Test
    fun bluetoothAdapterReadPreservesLegacyAccessAndContainsPermissionRaces() {
        var legacyRead = false
        val legacyStatus = BluetoothStatusAccessPolicy.readAdapterStatus(
            apiLevel = 30,
            hasConnectPermission = false
        ) {
            legacyRead = true
            "Disabled"
        }
        assertTrue(legacyRead)
        org.junit.Assert.assertEquals("Disabled", legacyStatus)

        val permittedStatus = BluetoothStatusAccessPolicy.readAdapterStatus(
            apiLevel = 35,
            hasConnectPermission = true
        ) {
            throw SecurityException("permission revoked during adapter access")
        }
        org.junit.Assert.assertEquals("Unavailable", permittedStatus)
    }
}
