package com.aetherai.app

import com.aetherai.app.data.LocalModelPathCoordinatorGate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalModelPathCoordinatorTest {
    @Test
    fun mutationWaitsUntilActiveInferenceReleasesItsLease() = runBlocking {
        val gate = LocalModelPathCoordinatorGate()
        val useStarted = CompletableDeferred<Unit>()
        val releaseUse = CompletableDeferred<Unit>()
        val mutationStarted = CompletableDeferred<Unit>()

        val useJob = launch {
            gate.withModelUse("/models/qwen.litertlm") {
                useStarted.complete(Unit)
                releaseUse.await()
            }
        }
        useStarted.await()

        val mutationJob = launch {
            gate.withModelMutation("/models/qwen.litertlm") {
                mutationStarted.complete(Unit)
            }
        }
        yield()
        assertFalse("mutation must wait while inference is using the model", mutationStarted.isCompleted)

        releaseUse.complete(Unit)
        useJob.join()
        mutationJob.join()
        assertTrue(mutationStarted.isCompleted)
    }

    @Test
    fun inferenceWaitsUntilModelMutationFinishes() = runBlocking {
        val gate = LocalModelPathCoordinatorGate()
        val mutationStarted = CompletableDeferred<Unit>()
        val releaseMutation = CompletableDeferred<Unit>()
        val useStarted = CompletableDeferred<Unit>()

        val mutationJob = launch {
            gate.withModelMutation("/models/qwen.litertlm") {
                mutationStarted.complete(Unit)
                releaseMutation.await()
            }
        }
        mutationStarted.await()

        val useJob = launch {
            gate.withModelUse("/models/qwen.litertlm") {
                useStarted.complete(Unit)
            }
        }
        yield()
        assertFalse("inference must not begin during model promotion/deletion", useStarted.isCompleted)

        releaseMutation.complete(Unit)
        mutationJob.join()
        useJob.join()
        assertTrue(useStarted.isCompleted)
    }

    @Test
    fun differentModelPathsStillSerializeBecauseFullOwnsOneNativeEngine() = runBlocking {
        val gate = LocalModelPathCoordinatorGate()
        val useStarted = CompletableDeferred<Unit>()
        val releaseUse = CompletableDeferred<Unit>()
        val mutationStarted = CompletableDeferred<Unit>()

        val useJob = launch {
            gate.withModelUse("/models/model-a.litertlm") {
                useStarted.complete(Unit)
                releaseUse.await()
            }
        }
        useStarted.await()

        val mutationJob = launch {
            gate.withModelMutation("/models/model-b.litertlm") {
                mutationStarted.complete(Unit)
            }
        }
        yield()
        assertFalse("single cached engine requires one process-wide lease even across paths", mutationStarted.isCompleted)

        releaseUse.complete(Unit)
        useJob.join()
        mutationJob.join()
        assertTrue(mutationStarted.isCompleted)
    }

    @Test
    fun cancellationReleasesModelAccessLease() = runBlocking {
        val gate = LocalModelPathCoordinatorGate()
        val useStarted = CompletableDeferred<Unit>()
        val useJob = launch {
            gate.withModelUse("/models/qwen.litertlm") {
                useStarted.complete(Unit)
                kotlinx.coroutines.awaitCancellation()
            }
        }
        useStarted.await()
        useJob.cancelAndJoin()

        val mutationCompleted = withTimeout(2_000) {
            gate.withModelMutation("/models/qwen.litertlm") { true }
        }
        assertTrue(mutationCompleted)
    }
}
