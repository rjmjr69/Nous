package com.aetherai.app.data

/**
 * Build260/263 in-memory Penpot tab inventory and explicit owner-selection policy.
 * Session IDs are routing identifiers, not credentials; they are never persisted or logged.
 */
object PenpotSessionRegistry {
    const val MAX_SESSIONS = 8
    const val MAX_SESSION_ID_LENGTH = 10
    const val MAX_LABEL_LENGTH = 120
    const val MAX_FILE_ID_LENGTH = 128
    const val MAX_FILE_NAME_LENGTH = 256

    enum class WorkspaceState { NONE, LOADING, READY }
    enum class Status { ACTIVE, LOADING, NO_WORKSPACE, DEGRADED, RECONNECT_REQUIRED, AUTH_REQUIRED }
    enum class FailureKind { SESSION_MISSING, TAB_SUSPENDED, AUTHENTICATION, TRANSIENT, UNKNOWN }

    data class Session(
        val sessionId: String,
        val label: String,
        val fileId: String?,
        val fileName: String?,
        val workspaceState: WorkspaceState,
        val connectedAtEpochMs: Long,
        val lastSeenAtEpochMs: Long,
        val status: Status
    )

    sealed class Selection {
        data object NoSessions : Selection()
        data class NoReadySessions(val availableCount: Int) : Selection()
        data class OwnerSelectionRequired(val availableCount: Int) : Selection()
        data class Selected(val sessionId: String) : Selection()
        data object SelectedSessionUnavailable : Selection()
    }

    private val sessions = linkedMapOf<String, Session>()
    private var selectedId: String? = null

    @Synchronized
    fun observeConnectedSession(sessionId: String, label: String, nowEpochMs: Long): Boolean {
        val safeLabel = label.trim().take(MAX_LABEL_LENGTH).ifBlank { "Penpot tab" }
        return observeVerifiedSession(
            PenpotWorkspaceMetadata(
                sessionId = sessionId,
                fileId = null,
                fileName = safeLabel,
                workspaceState = "ready"
            ),
            nowEpochMs
        )
    }

    @Synchronized
    fun observeVerifiedSession(metadata: PenpotWorkspaceMetadata, nowEpochMs: Long): Boolean {
        require(isValidSessionId(metadata.sessionId)) { "Invalid Penpot session identifier." }
        require(nowEpochMs >= 0L) { "Invalid observation timestamp." }
        require(metadata.fileId == null || metadata.fileId.length in 1..MAX_FILE_ID_LENGTH) {
            "Invalid Penpot file identifier."
        }
        require(metadata.fileName == null || metadata.fileName.length <= MAX_FILE_NAME_LENGTH) {
            "Penpot file name exceeds the supported size."
        }
        val workspace = when (metadata.workspaceState) {
            "ready" -> WorkspaceState.READY
            "loading" -> WorkspaceState.LOADING
            "none" -> WorkspaceState.NONE
            else -> throw IllegalArgumentException("Unknown Penpot workspace state.")
        }
        val safeFileName = metadata.fileName?.trim()?.take(MAX_FILE_NAME_LENGTH)?.ifBlank { null }
        val label = (safeFileName ?: if (workspace == WorkspaceState.NONE) "No active workspace" else "Penpot tab")
            .take(MAX_LABEL_LENGTH)
        val status = when (workspace) {
            WorkspaceState.READY -> Status.ACTIVE
            WorkspaceState.LOADING -> Status.LOADING
            WorkspaceState.NONE -> Status.NO_WORKSPACE
        }
        val previous = sessions[metadata.sessionId]
        if (previous == null && sessions.size >= MAX_SESSIONS) return false
        val fileChanged = previous != null && previous.fileId != metadata.fileId
        sessions[metadata.sessionId] = Session(
            sessionId = metadata.sessionId,
            label = label,
            fileId = metadata.fileId,
            fileName = safeFileName,
            workspaceState = workspace,
            connectedAtEpochMs = previous?.connectedAtEpochMs ?: nowEpochMs,
            lastSeenAtEpochMs = nowEpochMs,
            status = status
        )
        if ((status != Status.ACTIVE || fileChanged) && selectedId == metadata.sessionId) selectedId = null
        return true
    }

    @Synchronized
    fun selectSession(sessionId: String): Boolean {
        val session = sessions[sessionId] ?: return false
        if (session.status != Status.ACTIVE || session.workspaceState != WorkspaceState.READY) return false
        selectedId = sessionId
        return true
    }

    /** Never silently chooses a tab, even when only one ready session exists. */
    @Synchronized
    fun selection(): Selection {
        val id = selectedId
        if (id != null) {
            val session = sessions[id]
            return if (session != null && session.status == Status.ACTIVE &&
                session.workspaceState == WorkspaceState.READY) {
                Selection.Selected(id)
            } else {
                Selection.SelectedSessionUnavailable
            }
        }
        if (sessions.isEmpty()) return Selection.NoSessions
        val readyCount = sessions.values.count {
            it.status == Status.ACTIVE && it.workspaceState == WorkspaceState.READY
        }
        return if (readyCount > 0) Selection.OwnerSelectionRequired(readyCount)
        else Selection.NoReadySessions(sessions.size)
    }

    @Synchronized
    fun selectedSessionId(): String? = selectedId

    @Synchronized
    fun markRequestSucceeded(sessionId: String, nowEpochMs: Long): Boolean {
        require(nowEpochMs >= 0L) { "Invalid observation timestamp." }
        val previous = sessions[sessionId] ?: return false
        if (previous.workspaceState != WorkspaceState.READY) return false
        sessions[sessionId] = previous.copy(lastSeenAtEpochMs = nowEpochMs, status = Status.ACTIVE)
        return true
    }

    /** Store only a bounded failure category, never raw server text or credentials. */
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
        value.length == MAX_SESSION_ID_LENGTH && value.all { it in 'a'..'z' || it in '2'..'7' }
}
