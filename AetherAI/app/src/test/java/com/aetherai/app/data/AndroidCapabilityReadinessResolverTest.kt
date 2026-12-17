package com.aetherai.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidCapabilityReadinessResolverTest {
    @Test
    fun runtimePermissionNotDeclaredIsAnAppBuildProblemNotAPermissionPrompt() {
        val result = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.LOCATION_FINE,
            AndroidCapabilityAccessSnapshot(apiLevel = 35)
        )
        assertEquals(AndroidCapabilityReadinessState.MISSING_MANIFEST_DECLARATION, result.state)
        assertEquals(listOf("android.permission.ACCESS_FINE_LOCATION"), result.missingManifestPermissions)
        assertTrue(result.missingRuntimePermissions.isEmpty())
    }

    @Test
    fun declaredButUnapprovedRuntimePermissionRequestsOnlyThatCapability() {
        val result = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.LOCATION_FINE,
            AndroidCapabilityAccessSnapshot(
                apiLevel = 35,
                manifestPermissions = setOf("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION")
            )
        )
        assertEquals(AndroidCapabilityReadinessState.NEEDS_RUNTIME_PERMISSION, result.state)
        assertEquals(listOf("android.permission.ACCESS_FINE_LOCATION"), result.missingRuntimePermissions)
        assertEquals("Use precise device location only when the requested task requires it.", result.rationale)
    }

    @Test
    fun grantedRuntimePermissionIsReadyButStillRequiresActionApprovalWhenDescriptorSaysSo() {
        val result = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.PHONE_CALL,
            AndroidCapabilityAccessSnapshot(
                apiLevel = 35,
                manifestPermissions = setOf("android.permission.CALL_PHONE"),
                grantedPermissions = setOf("android.permission.CALL_PHONE")
            )
        )
        assertEquals(AndroidCapabilityReadinessState.READY, result.state)
        assertTrue(result.requiresPerActionApproval)
    }

    @Test
    fun specialSettingsAccessDoesNotBecomeRuntimePermissionPrompt() {
        val blocked = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.NOTIFICATION_ACCESS,
            AndroidCapabilityAccessSnapshot(apiLevel = 35)
        )
        assertEquals(AndroidCapabilityReadinessState.NEEDS_SPECIAL_SETTINGS_ACCESS, blocked.state)
        assertEquals("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS", blocked.settingsAction)
        val enabled = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.NOTIFICATION_ACCESS,
            AndroidCapabilityAccessSnapshot(apiLevel = 35, enabledSpecialAccess = setOf(NousCapabilityId.NOTIFICATION_ACCESS))
        )
        assertEquals(AndroidCapabilityReadinessState.READY, enabled.state)
    }

    @Test
    fun userSelectedFilesRequirePickerGrantInsteadOfBroadStoragePermission() {
        val blocked = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.USER_SELECTED_FILES,
            AndroidCapabilityAccessSnapshot(apiLevel = 35)
        )
        assertEquals(AndroidCapabilityReadinessState.NEEDS_USER_SELECTION, blocked.state)
        val ready = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.USER_SELECTED_FILES,
            AndroidCapabilityAccessSnapshot(apiLevel = 35, selectedUriGrants = setOf(NousCapabilityId.USER_SELECTED_FILES))
        )
        assertEquals(AndroidCapabilityReadinessState.READY, ready.state)
    }

    @Test
    fun normalPermissionIsNotShownAsRuntimePrompt() {
        val result = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.NETWORK_ACCESS,
            AndroidCapabilityAccessSnapshot(
                apiLevel = 35,
                manifestPermissions = setOf("android.permission.INTERNET")
            )
        )
        assertEquals(AndroidCapabilityReadinessState.READY, result.state)
        assertTrue(result.missingRuntimePermissions.isEmpty())
    }

    @Test
    fun unsupportedPlatformIsReportedBeforeAnyPermissionRequest() {
        val result = AndroidCapabilityReadinessResolver.resolve(
            NousCapabilityId.LOCAL_NETWORK,
            AndroidCapabilityAccessSnapshot(apiLevel = 36)
        )
        assertEquals(AndroidCapabilityReadinessState.UNSUPPORTED_API, result.state)
    }
}
