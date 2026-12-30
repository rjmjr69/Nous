package com.aetherai.app.agent

/** Pure UI gate for remote task status/cancellation requests. */
object A2aAgentWorkspacePolicy {
    const val MAX_TASK_TEXT_CHARS = 12_000

    fun initialTaskText(chatDraft: String): String = chatDraft.take(MAX_TASK_TEXT_CHARS)

    fun canPerformRemoteTaskAction(
        ownerUnlocked: Boolean,
        guestMode: Boolean,
        paired: Boolean,
        consentChecked: Boolean,
        busy: Boolean
    ): Boolean = ownerUnlocked && !guestMode && paired && consentChecked && !busy
}
