package com.aetherai.app.data

import com.aetherai.app.OwnerDataAccessGate
import java.io.IOException
import java.net.URI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Host-authored A2A orchestration boundary. This is intentionally not a model-callable
 * tool: the host must provide an exact paired card and a fresh owner egress decision.
 */
class A2aDelegationCoordinator(
    private val ownerGate: OwnerDataAccessGate,
    private val pairingStore: A2aAgentPairingStore,
    private val journal: A2aRemoteTaskJournal,
    private val client: A2aTaskClient
) {
    suspend fun submit(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        explicitTaskText: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aDelegationReceipt {
        requireOwnerApproval(profile, dataEgressApproved)
        A2aTaskProtocolPolicy.validateMessage(explicitTaskText)
        // Fail closed before network egress if the encrypted identity denylist is unreadable.
        withContext(Dispatchers.IO) { journal.ensureQuarantineStoreReadable() }

        // Persist intent before the network call. The raw task text is deliberately omitted.
        // Capture the committed checkpoint inside NonCancellable so cancellation at the
        // withContext return boundary cannot orphan an untracked submission.
        var pending: A2aRemoteTaskJournalEntry? = null
        try {
            withContext(NonCancellable + Dispatchers.IO) {
                pending = journal.createSubmission(
                    cardFingerprint = profile.cardSha256,
                    endpointOrigin = endpointOrigin(profile.selectedInterface.url),
                    safeSummary = "Owner-approved task submission. Only the explicitly approved task text was sent."
                )
            }
            val checkpoint = pending
                ?: throw IllegalStateException("Remote task submission checkpoint was not created.")
            currentCoroutineContext().ensureActive()
            val remote = client.sendMessage(profile, explicitTaskText, dataEgressApproved, bearerToken)
            // Once a remote receipt exists, persist it even if navigation cancels the caller.
            val recorded = withContext(NonCancellable + Dispatchers.IO) {
                journal.recordRemoteTaskAfterAuthorizedOperation(
                    localId = checkpoint.localId,
                    remoteTaskId = remote.taskId,
                    contextId = remote.contextId,
                    state = remote.toJournalState(),
                    safeSummary = remote.safeSummary()
                )
            }
            return A2aDelegationReceipt(recorded, remote)
        } catch (failure: Exception) {
            // Once the request may have left the device, do not guess whether the agent accepted it.
            pending?.let { checkpoint ->
                withContext(NonCancellable + Dispatchers.IO) {
                    runCatching { journal.markUnknownOutcomeAfterAuthorizedOperation(checkpoint.localId) }
                }
            }
            if (failure is CancellationException) throw failure
            if (failure is IOException) throw failure
            throw IOException(
                "Remote task submission did not produce a verified task receipt. Check the agent before retrying.",
                failure
            )
        }
    }

    suspend fun refresh(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        remoteTaskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aDelegationReceipt {
        requireOwnerApproval(profile, dataEgressApproved)
        val existing = withContext(Dispatchers.IO) { findExisting(profile, remoteTaskId) }
        val remote = client.getTask(profile, remoteTaskId, dataEgressApproved, bearerToken)
        val recorded = withContext(NonCancellable + Dispatchers.IO) {
            journal.recordRemoteTaskAfterAuthorizedOperation(
                localId = existing.localId,
                remoteTaskId = remote.taskId,
                contextId = remote.contextId ?: existing.contextId,
                state = remote.toJournalState(),
                safeSummary = remote.safeSummary()
            )
        }
        return A2aDelegationReceipt(recorded, remote)
    }

    suspend fun cancel(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        remoteTaskId: String,
        dataEgressApproved: Boolean,
        bearerToken: String? = null
    ): A2aDelegationReceipt {
        requireOwnerApproval(profile, dataEgressApproved)
        val existing = withContext(Dispatchers.IO) { findExisting(profile, remoteTaskId) }
        val remote = client.cancelTask(profile, remoteTaskId, dataEgressApproved, bearerToken)
        val recorded = withContext(NonCancellable + Dispatchers.IO) {
            journal.recordRemoteTaskAfterAuthorizedOperation(
                localId = existing.localId,
                remoteTaskId = remote.taskId,
                contextId = remote.contextId ?: existing.contextId,
                state = remote.toJournalState(),
                safeSummary = remote.safeSummary()
            )
        }
        return A2aDelegationReceipt(recorded, remote)
    }

    private suspend fun requireOwnerApproval(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        dataEgressApproved: Boolean
    ) {
        check(ownerGate.canAccessOwnerData()) { "Unlock NOUS owner mode before using remote agents." }
        require(dataEgressApproved) { "Fresh owner approval is required for every remote-agent request." }
        val paired = withContext(Dispatchers.IO) { pairingStore.isApproved(profile) }
        require(paired) {
            "This agent is not paired to the current Agent Card fingerprint."
        }
        require(profile.selectedInterface.protocolBinding == "JSONRPC" &&
            profile.selectedInterface.protocolVersion == "1.0") {
            "Only the reviewed A2A 1.0 JSON-RPC interface is supported."
        }
        require(A2aAgentCardPolicy.validatePublicCardUrl(profile.selectedInterface.url) ==
            profile.selectedInterface.url) {
            "The approved agent endpoint is not in canonical HTTPS form."
        }
    }

    private fun findExisting(
        profile: A2aAgentCardPolicy.AgentCardProfile,
        remoteTaskId: String
    ): A2aRemoteTaskJournalEntry {
        A2aTaskProtocolPolicy.requireValidTaskId(remoteTaskId)
        val origin = endpointOrigin(profile.selectedInterface.url)
        // Check the persistent denylist before contacting the provider.
        journal.requireIdentityNotQuarantined(remoteTaskId, profile.cardSha256, origin)
        val matches = journal.list().filter {
            it.remoteTaskId == remoteTaskId &&
                it.cardFingerprint == profile.cardSha256 &&
                it.endpointOrigin == origin
        }
        val selected = matches.singleOrNull()
        require(selected != null && selected.state != A2aRemoteJournalState.IDENTITY_AMBIGUOUS) {
            if (matches.isEmpty()) {
                "This remote task is not present in the owner-approved journal for this paired agent."
            } else {
                "This agent reused a remote task ID. NOUS disabled remote controls; reconcile the task with the provider."
            }
        }
        return selected
    }

    private fun endpointOrigin(url: String): String {
        val uri = URI(url)
        require(uri.scheme == "https" && !uri.host.isNullOrBlank() && uri.userInfo == null)
        return "${uri.scheme}://${uri.host}${if (uri.port == -1) "" else ":${uri.port}"}"
    }
}

data class A2aDelegationReceipt(
    val journalEntry: A2aRemoteTaskJournalEntry,
    val remoteTask: A2aRemoteTaskSnapshot
)

private fun A2aRemoteTaskSnapshot.toJournalState(): A2aRemoteJournalState = when (state) {
    "TASK_STATE_SUBMITTED" -> A2aRemoteJournalState.SUBMITTED
    "TASK_STATE_WORKING" -> A2aRemoteJournalState.WORKING
    "TASK_STATE_INPUT_REQUIRED", "TASK_STATE_AUTH_REQUIRED" -> A2aRemoteJournalState.INPUT_REQUIRED
    "TASK_STATE_COMPLETED" -> A2aRemoteJournalState.COMPLETED
    "TASK_STATE_CANCELED" -> A2aRemoteJournalState.CANCELED
    else -> A2aRemoteJournalState.FAILED
}

private fun A2aRemoteTaskSnapshot.safeSummary(): String = when (state) {
    "TASK_STATE_SUBMITTED" -> "Remote agent accepted the task."
    "TASK_STATE_WORKING" -> "Remote agent is processing the task."
    "TASK_STATE_INPUT_REQUIRED", "TASK_STATE_AUTH_REQUIRED" -> "Remote agent requires additional owner input or authorization."
    "TASK_STATE_COMPLETED" -> "Remote agent reports completion. Independent result verification is still required."
    "TASK_STATE_CANCELED" -> "Remote agent reports that the task was canceled."
    else -> "Remote agent reports a terminal failure or rejection."
}
