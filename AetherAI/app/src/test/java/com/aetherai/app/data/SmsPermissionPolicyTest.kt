package com.aetherai.app.data

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SmsPermissionPolicyTest {
    @Test
    fun readingSmsRequestsOnlyReadSmsPermission() {
        assertEquals(Manifest.permission.READ_SMS, DeviceCapabilities.smsReadPermission)
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name == "sendDirectSms" })
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name == "hasSendSmsPermission" })
    }
}
