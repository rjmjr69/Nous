package com.aetherai.app

import com.aetherai.app.data.ConversationSwitchCoordinator
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConversationSwitchCoordinatorTest {
    @Test
    fun replyFinallyCompletesBeforeConversationSaveStarts() = runBlocking {
        val events = mutableListOf<String>()
        val replyJob = launch {
            try {
                awaitCancellation()
            } finally {
                events += "reply-finally"
            }
        }

        val result = ConversationSwitchCoordinator.cancelReplyAndSave(replyJob) {
            events += "save"
            Result.success(Unit)
        }

        assertTrue(result.isSuccess)
        assertEquals(listOf("reply-finally", "save"), events)
    }

    @Test
    fun failedSaveIsReturnedAfterReplyHasBeenJoined() = runBlocking {
        val events = mutableListOf<String>()
        val replyJob = launch {
            try {
                awaitCancellation()
            } finally {
                events += "reply-finally"
            }
        }

        val result = ConversationSwitchCoordinator.cancelReplyAndSave(replyJob) {
            events += "save"
            Result.failure(IllegalStateException("save failed"))
        }

        assertTrue(result.isFailure)
        assertEquals(listOf("reply-finally", "save"), events)
    }
}
