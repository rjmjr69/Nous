package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NousCapabilityAuthorizationPolicyTest {
    private val now = 10_000L

    private fun input(
        osGranted: Boolean = true,
        grant: OwnerCapabilityGrant? = OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_PERSISTENT),
        taskId: String = "task-a",
        capability: NousCapabilityId = NousCapabilityId.LOCATION_COARSE
    ) = CapabilityAuthorizationInput(capability, osGranted, grant, taskId, now)

    @Test fun registryHasUniqueTypedEntriesAndRationales() {
        assertEquals(NousCapabilityRegistry.all.size, NousCapabilityRegistry.all.map { it.id }.distinct().size)
        assertTrue(NousCapabilityRegistry.all.all { it.title.isNotBlank() && it.rationale.isNotBlank() })
        assertNotNull(NousCapabilityRegistry.find(NousCapabilityId.ACCESSIBILITY_AUTOMATION))
    }

    @Test fun androidGrantAndOwnerGrantAreIndependentRequirements() {
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(osGranted = false))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.ANDROID_ACCESS_NOT_GRANTED, decision.denialReason)
    }

    @Test fun ownerPolicyDefaultsToDenyEvenWhenAndroidPermissionIsGranted() {
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(grant = null))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_POLICY_DEFAULT_DENY, decision.denialReason)
    }

    @Test fun persistentOwnerGrantAllowsOnlyWhenAndroidAccessExists() {
        assertTrue(NousCapabilityAuthorizationPolicy.evaluate(input()).allowed)
        assertFalse(NousCapabilityAuthorizationPolicy.evaluate(input(osGranted = false)).allowed)
    }

    @Test fun temporaryAllowExpiresClosed() {
        val grant = OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_UNTIL, expiresAtMillis = now)
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_GRANT_EXPIRED, decision.denialReason)
    }

    @Test fun temporaryDenyRemainsDeniedAfterExpiryUntilOwnerChangesPolicy() {
        val grant = OwnerCapabilityGrant(OwnerCapabilityGrantMode.DENY_UNTIL, expiresAtMillis = now - 1)
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_TEMPORARY_DENIAL_EXPIRED_DEFAULT_DENY, decision.denialReason)
    }

    @Test fun activeTemporaryDenialBlocksAccess() {
        val grant = OwnerCapabilityGrant(OwnerCapabilityGrantMode.DENY_UNTIL, expiresAtMillis = now + 1)
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_TEMPORARY_DENIAL_ACTIVE, decision.denialReason)
    }

    @Test fun oneTimeGrantIsBoundToOneTaskAndRequiresAtomicConsumption() {
        val grant = OwnerCapabilityGrant(
            OwnerCapabilityGrantMode.ALLOW_ONCE,
            boundTaskId = "task-a"
        )
        val allowed = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant))
        assertTrue(allowed.allowed)
        assertTrue(allowed.requiresAtomicOneTimeConsumption)

        val wrongTask = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant, taskId = "task-b"))
        assertFalse(wrongTask.allowed)
        assertEquals(CapabilityDenialReason.OWNER_GRANT_BOUND_TO_DIFFERENT_TASK, wrongTask.denialReason)

        val consumed = NousCapabilityAuthorizationPolicy.evaluate(
            input(grant = grant.copy(oneTimeConsumed = true))
        )
        assertFalse(consumed.allowed)
        assertEquals(CapabilityDenialReason.OWNER_ONE_TIME_GRANT_ALREADY_CONSUMED, consumed.denialReason)
    }

    @Test fun sensitivePersistentGrantStillRequiresPerActionOwnerApproval() {
        val grant = OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_PERSISTENT)
        val blocked = NousCapabilityAuthorizationPolicy.evaluate(
            input(grant = grant, capability = NousCapabilityId.CAMERA_CAPTURE)
        )
        assertFalse(blocked.allowed)
        assertEquals(CapabilityDenialReason.OWNER_ACTION_APPROVAL_REQUIRED, blocked.denialReason)

        val approved = NousCapabilityAuthorizationPolicy.evaluate(
            input(
                grant = grant,
                capability = NousCapabilityId.CAMERA_CAPTURE
            ).copy(ownerApprovedForAction = true)
        )
        assertTrue(approved.allowed)
    }

    @Test fun taskBoundOneTimeGrantIsItsOwnSingleActionApproval() {
        val grant = OwnerCapabilityGrant(
            OwnerCapabilityGrantMode.ALLOW_ONCE,
            boundTaskId = "task-a"
        )
        val decision = NousCapabilityAuthorizationPolicy.evaluate(
            input(grant = grant, capability = NousCapabilityId.CAMERA_CAPTURE)
        )
        assertTrue(decision.allowed)
        assertTrue(decision.requiresAtomicOneTimeConsumption)
    }

    @Test fun normalPermissionDoesNotPretendToBeRuntimePrompt() {
        val decision = NousCapabilityAuthorizationPolicy.evaluate(
            input(
                capability = NousCapabilityId.NETWORK_ACCESS,
                osGranted = false
            )
        )
        assertTrue(decision.allowed)
    }

    @Test fun missingTaskBindingRejectsOneTimeGrant() {
        val grant = OwnerCapabilityGrant(OwnerCapabilityGrantMode.ALLOW_ONCE)
        val decision = NousCapabilityAuthorizationPolicy.evaluate(input(grant = grant))
        assertFalse(decision.allowed)
        assertEquals(CapabilityDenialReason.OWNER_ONE_TIME_GRANT_NOT_BOUND_TO_TASK, decision.denialReason)
    }
}
