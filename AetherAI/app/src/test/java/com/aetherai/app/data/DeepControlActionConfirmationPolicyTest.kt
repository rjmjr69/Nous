package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepControlActionConfirmationPolicyTest {
    @Test
    fun everyUiMutationRequiresApprovalWhenConfirmationLockIsEnabled() {
        val policy = DeepControlPolicy(requirePerActionConfirm = true)
        DeepControlUiAction.values().forEach { action ->
            assertTrue("$action must require owner confirmation", DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, action))
        }
    }

    @Test
    fun everyUiMutationCanRunWithoutApprovalOnlyWhenOwnerDisablesConfirmationLock() {
        val policy = DeepControlPolicy(requirePerActionConfirm = false)
        DeepControlUiAction.values().forEach { action ->
            assertFalse("$action must respect the disabled confirmation setting", DeepControlActionConfirmationPolicy.requiresOwnerConfirmation(policy, action))
        }
    }
}
