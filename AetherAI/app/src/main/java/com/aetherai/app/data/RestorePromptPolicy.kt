package com.aetherai.app.data

/**
 * Shows a discovered locked backup only once per installed app version.
 * A missing version marker covers both a fresh install and the first launch
 * after upgrading from a build that did not persist this marker.
 */
internal object RestorePromptPolicy {
    fun shouldShowLockedBackupPrompt(
        hasLockedBackup: Boolean,
        currentVersionCode: Long,
        lastPromptedVersionCode: Long
    ): Boolean {
        if (!hasLockedBackup || currentVersionCode <= 0L) return false
        return lastPromptedVersionCode != currentVersionCode
    }
}
