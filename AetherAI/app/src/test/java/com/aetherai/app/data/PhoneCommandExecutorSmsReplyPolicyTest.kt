package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneCommandExecutorSmsReplyPolicyTest {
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
