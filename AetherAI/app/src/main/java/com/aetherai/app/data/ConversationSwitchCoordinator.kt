package com.aetherai.app.data

import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.withContext

/**
 * Guarantees that a reply's cancellation/finally work has completed before the caller
 * snapshots and persists the conversation being left.
 */
internal object ConversationSwitchCoordinator {
    suspend fun cancelReplyAndSave(
        activeReplyJob: Job?,
        saveCurrentConversation: suspend () -> Result<Unit>
    ): Result<Unit> = withContext(NonCancellable) {
        activeReplyJob?.cancelAndJoin()
        saveCurrentConversation()
    }
}
