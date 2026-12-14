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
    fun contactsAndSmsReadPermissionCallbacksAreDispatchedIndependently() {
        val calls = mutableListOf<String>()
        val outcome = PhoneCommandOutcome(
            handled = true,
            requestContactsPermission = true,
            requestSmsReadPermission = true
        )

        dispatchPhonePermissionRequests(
            outcome,
            requestContacts = { calls += "contacts" },
            requestSmsRead = { calls += "sms-read" }
        )

        assertEquals(listOf("contacts", "sms-read"), calls)
    }

    @Test
    fun smsReadPermissionCanBeRequestedWithoutContactsPermission() {
        val calls = mutableListOf<String>()

        dispatchPhonePermissionRequests(
            PhoneCommandOutcome(handled = true, requestSmsReadPermission = true),
            requestContacts = { calls += "contacts" },
            requestSmsRead = { calls += "sms-read" }
        )

        assertEquals(listOf("sms-read"), calls)
    }

    @Test
    fun readingSmsRequestsOnlyReadSmsPermission() {
        assertEquals(Manifest.permission.READ_SMS, DeviceCapabilities.smsReadPermission)
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name.startsWith("sendDirectSms") })
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name == "hasSendSmsPermission" })
        assertTrue(SmsSendGateway::class.java.declaredMethods.any { it.name == "sendDirectSms" })
        assertTrue(SmsSendGateway::class.java.declaredMethods.any { it.name.startsWith("hasSendPermission") })
    }
}

@RunWith(RobolectricTestRunner::class)
class SmsSendGatewayPermissionTest {
    @Test
    fun recipientValidationRejectsAlphanumericInboxAddressesBeforeNormalization() {
        assertEquals("+15551234567", SmsSendGateway.normalizedRecipient(" +1 (555) 123-4567 "))
        assertEquals("+15551234567", SmsSendGateway.normalizedRecipient("+١٥٥٥١٢٣٤٥٦٧"))
        assertEquals(null, SmsSendGateway.normalizedRecipient("Customer 555 1234"))
        assertEquals(null, SmsSendGateway.normalizedRecipient("++15551234567"))
    }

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
