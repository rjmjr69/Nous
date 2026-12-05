package com.aetherai.app.data

/**
 * Build260 in-memory Penpot session inventory and explicit selection policy.
 *
 * Session IDs identify a browser tab/file context. They are short-lived routing
 * identifiers, not credentials. This registry intentionally does not persist them,
 * log them, infer a file identity, or execute MCP tools.
 */
object PenpotSessionRegistry {
    const val MAX_SESSIONS = 8
    const val MAX_SESSION_ID_LENGTH = 64
    const val MAX_LABEL_LENGTH = 120

    enum class Status { ACTIVE, DEGRADED, RECONNECT_REQUIRED, AUTH_REQUIRED }

    enum class FailureKind { SESSION_MISSING, TAB_SUSPENDED, AUTHENTICATION, TRANSIENT, UNKNOWN }

    data class Session(
        val sessionId: String,
        val label: String,
        val connectedAtEpochMs: Long,
        val lastSeenAtEpochMs: Long,
        val status: Status
    )

    sealed class Selection {
        data object NoSessions : Selection()
        data class OwnerSelectionRequired(val availableCount: Int) : Selection()
        data class Selected(val sessionId: String) : Selection()
        data object SelectedSessionUnavailable : Selection()
    }

    private val sessions = linkedMapOf<String, Session>()
    private var selectedId: String? = null

    @Synchronized
    fun observeConnectedSession(sessionId: String, label: String, nowEpochMs: Long): Boolean {
        require(isValidSessionId(sessionId)) { "Invalid Penpot session identifier." }
        require(nowEpochMs >= 0L) { "Invalid observation timestamp." }
        val safeLabel = label.trim().take(MAX_LABEL_LENGTH).ifBlank { "Penpot tab" }
        val previous = sessions[sessionId]
        if (previous == null && sessions.size >= MAX_SESSIONS) return false
        sessions[sessionId] = Session(
            sessionId = sessionId,
            label = safeLabel,
            connectedAtEpochMs = previous?.connectedAtEpochMs ?: nowEpochMs,
            lastSeenAtEpochMs = nowEpochMs,
            status = Status.ACTIVE
        )
        return true
    }

    @Synchronized
    fun selectSession(sessionId: String): Boolean {
        val session = sessions[sessionId] ?: return false
        if (session.status != Status.ACTIVE) return false
        selectedId = sessionId
        return true
    }

    /** Never silently chooses a file when multiple sessions exist (or even one is unconfirmed). */
    @Synchronized
    fun selection(): Selection {
        val id = selectedId ?: return when {
            sessions.isEmpty() -> Selection.NoSessions
            else -> Selection.OwnerSelectionRequired(sessions.values.count { it.status == Status.ACTIVE })
        }
        val session = sessions[id]
        return if (session != null && session.status == Status.ACTIVE) {
            Selection.Selected(id)
        } else {
            Selection.SelectedSessionUnavailable
        }
    }

    @Synchronized
    fun markRequestSucceeded(sessionId: String, nowEpochMs: Long): Boolean {
        require(nowEpochMs >= 0L) { "Invalid observation timestamp." }
        val previous = sessions[sessionId] ?: return false
        sessions[sessionId] = previous.copy(lastSeenAtEpochMs = nowEpochMs, status = Status.ACTIVE)
        return true
    }

    /**
     * Store only a bounded failure category, never raw server text, headers, tokens,
     * design contents, or arbitrary diagnostics.
     */
    @Synchronized
    fun markRequestFailed(sessionId: String, kind: FailureKind): Boolean {
        val previous = sessions[sessionId] ?: return false
        val next = when (kind) {
            FailureKind.SESSION_MISSING, FailureKind.TAB_SUSPENDED -> Status.RECONNECT_REQUIRED
            FailureKind.AUTHENTICATION -> Status.AUTH_REQUIRED
            FailureKind.TRANSIENT, FailureKind.UNKNOWN -> Status.DEGRADED
        }
        sessions[sessionId] = previous.copy(status = next)
        if (selectedId == sessionId && next != Status.ACTIVE) selectedId = null
        return true
    }

    @Synchronized
    fun disconnectSession(sessionId: String): Boolean {
        val removed = sessions.remove(sessionId) != null
        if (selectedId == sessionId) selectedId = null
        return removed
    }

    @Synchronized
    fun snapshot(): List<Session> = sessions.values.toList()

    @Synchronized
    fun clear() {
        sessions.clear()
        selectedId = null
    }

    fun isValidSessionId(value: String): Boolean =
        value.length in 4..MAX_SESSION_ID_LENGTH &&
            value.all { it.isLetterOrDigit() || it == '_' || it == '-' }
}
