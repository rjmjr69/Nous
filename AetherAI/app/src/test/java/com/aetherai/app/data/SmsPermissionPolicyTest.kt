package com.aetherai.app.data

import android.Manifest
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RuntimeEnvironment
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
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
    fun readingSmsUsesReadPermissionAndSendingDoesNotExposeDirectSendCapability() {
        assertEquals(Manifest.permission.READ_SMS, DeviceCapabilities.smsReadPermission)
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name.startsWith("sendDirectSms") })
        assertFalse(DeviceCapabilities::class.java.methods.any { it.name == "hasSendSmsPermission" })
        assertFalse(SmsComposerGateway::class.java.declaredMethods.any { it.name == "sendDirectSms" })
        assertNotNull(SmsComposerGateway.createComposerIntent("+15551234567", "confirmed draft", "com.google.android.apps.messaging"))
    }
}

@RunWith(RobolectricTestRunner::class)
class SmsComposerGatewayTest {
    @Test
    fun genericComposerFallbackRejectsAlphanumericRecipientWithoutLaunching() {
        val context = RuntimeEnvironment.getApplication()
        assertFalse(DeviceCapabilities.openSmsComposer(context, "Customer 555 1234", "Hello"))
    }

    @Test
    fun recipientValidationRejectsAlphanumericInboxAddressesAndCanonicalizesUnicodeDigits() {
        assertEquals("+15551234567", SmsComposerGateway.normalizedRecipient(" +1 (555) 123-4567 "))
        assertEquals("+15551234567", SmsComposerGateway.normalizedRecipient("+١٥٥٥١٢٣٤٥٦٧"))
        assertEquals("+15551234567", SmsComposerGateway.normalizedRecipient("+１ (５５５) １２３-４５６７"))
        assertNull(SmsComposerGateway.normalizedRecipient("Customer 555 1234"))
        assertNull(SmsComposerGateway.normalizedRecipient("++15551234567"))
    }

    @Test
    fun sendConfirmationRejectsAlphanumericTextBeforeAnyRecipientNormalization() {
        assertNull(normalizedSmsConfirmationRecipient("Customer 555 1234", "Hello"))
        assertNull(normalizedSmsConfirmationRecipient("++15551234567", "Hello"))
        assertNull(normalizedSmsConfirmationRecipient("+15551234567", "   "))
        assertEquals(
            "+15551234567",
            normalizedSmsConfirmationRecipient("+١٥٥٥١٢٣٤٥٦٧", "Hello")
        )
    }

    @Test
    fun composerIntentTargetsSmsAppAndPrefillsTheConfirmedDraft() {
        val intent = SmsComposerGateway.createComposerIntent("+1 (555) 123-4567", "Owner-confirmed message", "com.google.android.apps.messaging")

        assertNotNull(intent)
        assertEquals(Intent.ACTION_SENDTO, intent?.action)
        assertEquals("smsto", intent?.data?.scheme)
        assertEquals("+15551234567", intent?.data?.schemeSpecificPart)
        assertEquals("Owner-confirmed message", intent?.getStringExtra("sms_body"))
    }

    @Test
    fun composerIntentRejectsInvalidRecipientOrBlankBody() {
        assertNull(SmsComposerGateway.createComposerIntent("not a number", "message", "com.google.android.apps.messaging"))
        assertNull(SmsComposerGateway.createComposerIntent("+15551234567", "   ", "com.google.android.apps.messaging"))
        assertNull(SmsComposerGateway.createComposerIntent("+15551234567", "x".repeat(10_001), "com.google.android.apps.messaging"))
    }
}
