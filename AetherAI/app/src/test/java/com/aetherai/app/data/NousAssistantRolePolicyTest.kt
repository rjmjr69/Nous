package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class NousAssistantRolePolicyTest {
    @Test fun olderAndroidIsUnsupported() {
        assertEquals(
            NousAssistantRoleStatus.UNSUPPORTED_ANDROID_VERSION,
            NousAssistantRolePolicy.resolve(28, roleAvailable = true, roleHeld = true)
        )
    }

    @Test fun unavailableRoleDoesNotPretendToBeRequestable() {
        assertEquals(
            NousAssistantRoleStatus.ROLE_UNAVAILABLE,
            NousAssistantRolePolicy.resolve(37, roleAvailable = false, roleHeld = false)
        )
    }

    @Test fun availableRoleIsNotSelectedUntilAndroidConfirmsIt() {
        assertEquals(
            NousAssistantRoleStatus.AVAILABLE_NOT_SELECTED,
            NousAssistantRolePolicy.resolve(37, roleAvailable = true, roleHeld = false)
        )
    }

    @Test fun selectedRoleIsReportedOnlyWhenSystemSaysHeld() {
        assertEquals(
            NousAssistantRoleStatus.SELECTED,
            NousAssistantRolePolicy.resolve(37, roleAvailable = true, roleHeld = true)
        )
    }
}
