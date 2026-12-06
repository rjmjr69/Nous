package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NotificationReplyHandleRegistryTest {
    @Test fun expiredHandlesAreNeverReturned() {
        var now = 100L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 4, ttlMillis = 50L) { now }
        registry.put("alert", "reply-action")
        now = 150L
        assertNull(registry.get("alert"))
        assertEquals(0, registry.size())
    }

    @Test fun capacityEvictsOldestHandle() {
        var now = 0L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { now++ }
        registry.put("first", "1")
        registry.put("second", "2")
        registry.put("third", "3")
        assertNull(registry.get("first"))
        assertEquals("2", registry.get("second"))
        assertEquals("3", registry.get("third"))
        assertEquals(2, registry.size())
    }

    @Test fun takeConsumesApprovalExactlyOnce() {
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { 10L }
        registry.put("alert", "reply-action")
        assertEquals("reply-action", registry.take("alert"))
        assertNull(registry.take("alert"))
        assertNull(registry.get("alert"))
    }

    @Test fun removedNotificationCannotRetainReplyHandle() {
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 1_000L) { 10L }
        registry.put("alert", "reply-action")
        registry.remove("alert")
        assertNull(registry.get("alert"))
    }

    @Test fun clockRollbackExpiresHandleImmediately() {
        var now = 2_000L
        val registry = NotificationReplyHandleRegistry<String>(maxEntries = 2, ttlMillis = 900_000L) { now }
        registry.put("alert", "reply-action")
        now = 1_999L
        assertNull(registry.get("alert"))
    }

}
