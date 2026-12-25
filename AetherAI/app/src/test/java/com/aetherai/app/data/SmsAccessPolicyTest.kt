package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmsAccessPolicyTest {
    @Test
    fun inboxRequiresBothDefaultAssistantRoleAndReadPermission() {
        assertTrue(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = true, readSmsPermissionGranted = true))
        assertFalse(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = false, readSmsPermissionGranted = true))
        assertFalse(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = true, readSmsPermissionGranted = false))
        assertFalse(SmsAccessPolicy.canReadInbox(defaultAssistantRoleHeld = false, readSmsPermissionGranted = false))
    }

    @Test
    fun readPermissionIsRequestedOnlyAfterDefaultAssistantRoleIsSelected() {
        assertTrue(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = true, readSmsPermissionGranted = false))
        assertFalse(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = false, readSmsPermissionGranted = false))
        assertFalse(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = true, readSmsPermissionGranted = true))
        assertFalse(SmsAccessPolicy.shouldRequestReadPermission(defaultAssistantRoleHeld = false, readSmsPermissionGranted = true))
    }
}
