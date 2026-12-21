package com.aetherai.app.agent

/** Pure UI gate for remote task status/cancellation requests. */
object A2aAgentWorkspacePolicy {
    fun canPerformRemoteTaskAction(
        ownerUnlocked: Boolean,
        guestMode: Boolean,
        paired: Boolean,
        consentChecked: Boolean,
        busy: Boolean
    ): Boolean = ownerUnlocked && !guestMode && paired && consentChecked && !busy
}
