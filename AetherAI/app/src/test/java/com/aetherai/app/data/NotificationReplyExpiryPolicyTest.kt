package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationReplyExpiryPolicyTest {
    @Test fun replyHandlesExpireAfterFifteenMinutes() {
        assertEquals(15L * 60L * 1000L, NotificationReplyExpiryPolicy.REPLY_HANDLE_TTL_MILLIS)
    }
    @Test fun pendingApprovalsExpireAfterFifteenMinutes() {
        assertEquals(15L * 60L * 1000L, NotificationReplyExpiryPolicy.PENDING_REPLY_APPROVAL_TTL_MILLIS)
    }
    @Test fun approvalRemainsValidBeforeExactExpiryBoundary() {
        assertFalse(NotificationReplyExpiryPolicy.isExpired(1_000L, 1_000L + 899_999L, 900_000L))
    }
    @Test fun approvalExpiresAtExactBoundary() {
        assertTrue(NotificationReplyExpiryPolicy.isExpired(1_000L, 1_000L + 900_000L, 900_000L))
    }
    @Test fun clockRollbackFailsClosed() {
        assertTrue(NotificationReplyExpiryPolicy.isExpired(2_000L, 1_999L, 900_000L))
    }
}
