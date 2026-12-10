package com.aetherai.app.agent

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-local bridge between AgentTaskExecutor and the owner's Compose approval inbox.
 *
 * Pending requests are intentionally not persisted. A process restart, owner logout, guest
 * activation, denial, timeout or task cancellation returns no grant and performs no action.
 */
class AgentApprovalInboxController(
    private val grantManager: AgentApprovalGrantManager,
    private val isOwnerSessionActive: (String) -> Boolean,
    private val isGuestSessionActive: () -> Boolean,
    private val clock: () -> Long = { System.nanoTime() / 1_000_000L },
    private val maxPendingRequests: Int = DEFAULT_MAX_PENDING,
    private val approvalTimeoutMillis: Long = DEFAULT_APPROVAL_TIMEOUT_MILLIS,
    private val isPaidBudgetVerified: () -> Boolean = { false }
) {
    companion object {
        const val DEFAULT_MAX_PENDING = 8
        const val DEFAULT_APPROVAL_TIMEOUT_MILLIS = 120_000L
        const val MAX_APPROVAL_TIMEOUT_MILLIS = 120_000L
    }

    private data class Pending(
        val request: AgentApprovalRequest,
        val ownerSessionId: String,
        val completion: CompletableDeferred<AgentApprovalGrant?>
    )

    private val lock = Any()
    private val pending = mutableListOf<Pending>()
    private val mutablePendingRequests = MutableStateFlow<List<AgentApprovalRequest>>(emptyList())
    val pendingRequests: StateFlow<List<AgentApprovalRequest>> = mutablePendingRequests.asStateFlow()

    private fun ownerIsActive(ownerSessionId: String): Boolean =
        runCatching { isOwnerSessionActive(ownerSessionId) }.getOrDefault(false)

    private fun guestIsActive(): Boolean =
        runCatching { isGuestSessionActive() }.getOrDefault(true)

    init {
        require(maxPendingRequests in 1..DEFAULT_MAX_PENDING) { "Pending approval queue must be between 1 and 8." }
        require(approvalTimeoutMillis in 1L..MAX_APPROVAL_TIMEOUT_MILLIS) { "Approval wait must be at most 2 minutes." }
    }

    /**
     * Suspends the calling task until the owner approves/denies, the request expires, the
     * task is cancelled, or the bounded approval timeout elapses.
     */
    suspend fun requestApproval(
        request: AgentApprovalRequest,
        ownerSessionId: String
    ): AgentApprovalGrant? {
        val now = clock()
        if (ownerSessionId.isBlank() || !ownerIsActive(ownerSessionId) || guestIsActive()) return null
        if (request.createdAtMillis > now || request.expiresAtMillis <= now) return null

        val entry = Pending(request, ownerSessionId, CompletableDeferred())
        synchronized(lock) {
            pruneExpiredLocked(now)
            if (pending.size >= maxPendingRequests) return null
            if (pending.any { it.ownerSessionId == ownerSessionId && it.request.sameAction(request) }) return null
            pending += entry
            publishLocked()
        }

        val waitMillis = minOf(approvalTimeoutMillis, request.expiresAtMillis - now).coerceAtLeast(1L)
        return try {
            withTimeoutOrNull(waitMillis) { entry.completion.await() }
        } finally {
            synchronized(lock) {
                pending.removeAll { it === entry }
                publishLocked()
            }
            if (!entry.completion.isCompleted) entry.completion.complete(null)
        }
    }

    /** Called only by the authenticated owner's explicit Approve control. */
    fun approve(request: AgentApprovalRequest, ownerSessionId: String, acknowledgedEnvelopeSha256: String? = null): Boolean {
        val entry = takePending(request, ownerSessionId) ?: return false
        val ownerActive = ownerIsActive(ownerSessionId)
        val guestActive = guestIsActive()
        val budgetVerified = runCatching { isPaidBudgetVerified() }.getOrDefault(false)
        val review = AgentApprovalReviewPolicy.evaluate(
            entry.request,
            nowElapsedMillis = clock(),
            ownerSessionActive = ownerActive && !guestActive,
            paidBudgetVerified = budgetVerified,
            acknowledgedEnvelopeSha256 = acknowledgedEnvelopeSha256
        )
        val grant = if (review.canApprove) {
            runCatching { grantManager.issueAfterOwnerConfirmation(entry.request, ownerSessionId) }.getOrNull()
        } else null
        if (grant == null) {
            entry.completion.complete(null)
            return false
        }
        if (!entry.completion.complete(grant)) {
            grantManager.revokeGrant(grant)
            return false
        }
        return true
    }

    /** Denial is terminal for this request and never produces an authorization grant. */
    fun deny(request: AgentApprovalRequest, ownerSessionId: String): Boolean {
        val entry = takePending(request, ownerSessionId) ?: return false
        entry.completion.complete(null)
        return true
    }

    fun cancelOwnerSession(ownerSessionId: String) {
        val removed = synchronized(lock) {
            val matches = pending.filter { it.ownerSessionId == ownerSessionId }
            pending.removeAll { it.ownerSessionId == ownerSessionId }
            publishLocked()
            matches
        }
        removed.forEach { it.completion.complete(null) }
        grantManager.revokeForOwnerSession(ownerSessionId)
    }

    fun onGuestSessionActivated() = cancelAll()

    fun cancelAll() {
        val removed = synchronized(lock) {
            val copy = pending.toList()
            pending.clear()
            publishLocked()
            copy
        }
        removed.forEach { it.completion.complete(null) }
        grantManager.revokeAll()
    }

    fun pendingCount(): Int = synchronized(lock) {
        pruneExpiredLocked(clock())
        pending.size
    }

    private fun takePending(request: AgentApprovalRequest, ownerSessionId: String): Pending? {
        if (ownerSessionId.isBlank()) return null
        if (guestIsActive()) {
            cancelAll()
            return null
        }
        if (!ownerIsActive(ownerSessionId)) {
            cancelOwnerSession(ownerSessionId)
            return null
        }
        return synchronized(lock) {
            pruneExpiredLocked(clock())
            val index = pending.indexOfFirst {
                it.ownerSessionId == ownerSessionId && it.request == request
            }
            if (index < 0) {
                publishLocked()
                null
            } else {
                val entry = pending.removeAt(index)
                publishLocked()
                entry
            }
        }
    }

    private fun pruneExpiredLocked(now: Long) {
        val expired = pending.filter {
            now >= it.request.expiresAtMillis ||
                !ownerIsActive(it.ownerSessionId) ||
                guestIsActive()
        }
        pending.removeAll(expired.toSet())
        expired.forEach { it.completion.complete(null) }
        publishLocked()
    }

    private fun publishLocked() {
        mutablePendingRequests.value = pending
            .sortedBy { it.request.expiresAtMillis }
            .map { it.request }
    }
}
