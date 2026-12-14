package com.aetherai.app.data

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

class SmsPermissionPolicyTest {
    @Test
    fun readingSmsRequestsOnlyReadSmsPermission() {
        assertEquals(Manifest.permission.READ_SMS, DeviceCapabilities.smsReadPermission)
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name.startsWith("sendDirectSms") })
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name == "hasSendSmsPermission" })
        assertTrue(SmsSendGateway::class.java.methods.any { it.name == "sendDirectSms" })
        assertTrue(SmsSendGateway::class.java.methods.any { it.name.startsWith("hasSendPermission") })
    }
}

@RunWith(RobolectricTestRunner::class)
class SmsSendGatewayPermissionTest {
    @Test
    fun sendGatewayRejectsBeforeSmsManagerWhenSendPermissionIsMissing() {
        val application = RuntimeEnvironment.getApplication()
        shadowOf(application).denyPermissions(Manifest.permission.SEND_SMS)

        assertFalse(SmsSendGateway.hasSendPermission(application))
        val result = SmsSendGateway.sendDirectSms(application, "+15551234567", "Owner-approved test")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
    }

    @Test
    fun sendGatewayRejectsBlankRecipientOrBody() {
        val application = RuntimeEnvironment.getApplication()

        assertTrue(SmsSendGateway.sendDirectSms(application, "", "message").isFailure)
        assertTrue(SmsSendGateway.sendDirectSms(application, "abc123", "message").exceptionOrNull() is IllegalArgumentException)
        assertTrue(SmsSendGateway.sendDirectSms(application, "++15551234567", "message").exceptionOrNull() is IllegalArgumentException)
        assertTrue(SmsSendGateway.sendDirectSms(application, "+15551234567", "   ").isFailure)
    }
}
