package com.aetherai.app.data

import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PhoneCommandExecutorSmsReplyPolicyTest {
    @Test
    fun confirmedSmsDraftIsPinnedToTrustedDefaultMessagingPackage() {
        val intent = SmsComposerGateway.createComposerIntent(
            recipient = "+1 (555) 010-1234",
            messageBody = "Owner-confirmed private draft",
            trustedPackage = "com.google.android.apps.messaging"
        )

        assertEquals("com.google.android.apps.messaging", intent?.`package`)
        assertEquals(Intent.ACTION_SENDTO, intent?.action)
        assertEquals("smsto", intent?.data?.scheme)
        assertEquals("+15550101234", intent?.data?.schemeSpecificPart)
        assertEquals("Owner-confirmed private draft", intent?.getStringExtra("sms_body"))
    }

    @Test
    fun smsDraftIsNotCreatedWhenNoTrustedDefaultPackageExists() {
        assertNull(
            SmsComposerGateway.createComposerIntent(
                recipient = "+1 555 010 1234",
                messageBody = "Private draft",
                trustedPackage = null
            )
        )
    }

    @Test
    fun notificationFallbackSelectsOnlyTheSameCanonicalNumericSender() {
        val inbox = listOf(
            SmsInboxMessage(1L, "+1 (555) 010-1234", "Matching sender", 10L, false),
            SmsInboxMessage(2L, "+1 555 010 9876", "Different sender", 9L, false)
        )

        val match = matchingInboxMessageForNumericNotificationSender("+1 555 010 1234", inbox)

        assertEquals(1L, match?.id)
        assertEquals("+1 (555) 010-1234", match?.address)
    }

    @Test
    fun notificationFallbackRejectsDifferentInboxSender() {
        val inbox = listOf(
            SmsInboxMessage(2L, "+1 555 010 9876", "Unrelated sender", 9L, false)
        )

        assertNull(matchingInboxMessageForNumericNotificationSender("+1 555 010 1234", inbox))
    }

    @Test
    fun namedNotificationSenderCannotBorrowAnUnrelatedInboxNumber() {
        val inbox = listOf(
            SmsInboxMessage(3L, "+1 555 010 9876", "Latest inbox message", 9L, false)
        )

        assertNull(matchingInboxMessageForNumericNotificationSender("Alice", inbox))
    }
}
