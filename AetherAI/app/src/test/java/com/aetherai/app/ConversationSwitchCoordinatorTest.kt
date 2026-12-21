package com.aetherai.app

import com.aetherai.app.data.ConversationSwitchCoordinator
import kotlinx.coroutines.CoroutineStart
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
        val replyJob = launch(start = CoroutineStart.UNDISPATCHED) {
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
    fun saveFinishesEvenIfCallerIsCancelledAfterPersistenceStarts() = runBlocking {
        val saveStarted = kotlinx.coroutines.CompletableDeferred<Unit>()
        val finishSave = kotlinx.coroutines.CompletableDeferred<Unit>()
        var persistenceCompleted = false
        val replyJob = launch { awaitCancellation() }
        val switchJob = launch {
            ConversationSwitchCoordinator.cancelReplyAndSave(replyJob) {
                saveStarted.complete(Unit)
                finishSave.await()
                persistenceCompleted = true
                Result.success(Unit)
            }
        }

        saveStarted.await()
        switchJob.cancel()
        finishSave.complete(Unit)
        switchJob.join()
        assertTrue(replyJob.isCompleted)
        assertTrue(saveStarted.isCompleted)
        assertTrue("Persistence must complete despite caller cancellation.", persistenceCompleted)
    }

    @Test
    fun failedSaveIsReturnedAfterReplyHasBeenJoined() = runBlocking {
        val events = mutableListOf<String>()
        val replyJob = launch(start = CoroutineStart.UNDISPATCHED) {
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
