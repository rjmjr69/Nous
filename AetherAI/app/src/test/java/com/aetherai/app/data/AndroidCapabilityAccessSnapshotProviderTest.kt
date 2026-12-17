package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidCapabilityAccessSnapshotProviderTest {
    private val packageName = "com.aetherai.app"
    private val service = "com.aetherai.app.data.TextNotificationListenerService"

    @Test
    fun usesAndroidNotificationListenerSettingsKey() {
        assertEquals("enabled_notification_listeners", AndroidCapabilityAccessSnapshotProvider.ENABLED_NOTIFICATION_LISTENERS_SETTING)
    }

    @Test
    fun matchesFullyQualifiedEnabledServiceComponent() {
        assertTrue(
            AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(
                "$packageName/$service",
                packageName,
                service
            )
        )
    }

    @Test
    fun matchesRelativeEnabledServiceComponent() {
        assertTrue(
            AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(
                "$packageName/.data.TextNotificationListenerService",
                packageName,
                service
            )
        )
    }

    @Test
    fun parsesMultipleServicesAndRequiresExactOwningPackage() {
        val value = "other.app/other.app.Service:$packageName/.data.TextNotificationListenerService"
        assertTrue(AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(value, packageName, service))
        assertFalse(AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(value, "other.app", service))
    }

    @Test
    fun rejectsBlankMalformedAndWrongServiceEntries() {
        assertFalse(AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(null, packageName, service))
        assertFalse(AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent("", packageName, service))
        assertFalse(AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent("not-a-component", packageName, service))
        assertFalse(
            AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(
                "$packageName/.data.OtherService",
                packageName,
                service
            )
        )
    }

    @Test
    fun rejectsComponentWithMissingClassName() {
        assertFalse(
            AndroidCapabilityAccessSnapshotProvider.containsEnabledComponent(
                "$packageName/",
                packageName,
                service
            )
        )
    }
}
