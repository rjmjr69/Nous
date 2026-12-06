package com.aetherai.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RestorePromptPolicyTest {
    @Test fun firstInstallWithLockedBackupShowsPrompt() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, -1L))
    }

    @Test fun firstLaunchAfterUpgradeShowsPromptOnce() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, 219L))
    }

    @Test fun sameVersionDoesNotRepeatPrompt() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 220L, 220L))
    }

    @Test fun nextUpgradeCanPromptAgain() {
        assertTrue(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 221L, 220L))
    }

    @Test fun missingBackupNeverOpensRestorePrompt() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(false, 220L, -1L))
    }

    @Test fun invalidVersionFailsClosed() {
        assertFalse(RestorePromptPolicy.shouldShowLockedBackupPrompt(true, 0L, -1L))
    }
}
