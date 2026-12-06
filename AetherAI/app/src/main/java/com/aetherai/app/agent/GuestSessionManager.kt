package com.aetherai.app.agent

import java.util.UUID

/**
 * Process-local guest session gate.
 *
 * This class deliberately does not persist sessions or guest conversations. The owner-authenticated
 * UI must call startSession only after a real owner approval flow. Model output cannot start or extend
 * a guest session. All data/tool access must pass through authorize before reaching a handler.
 */
enum class GuestOperation {
    CHAT,
    PUBLIC_WEB_RESEARCH,
    CREATE_EPHEMERAL_DRAFT,
    READ_OWNER_HISTORY,
    READ_PROVIDER_SETTINGS,
    READ_PROVIDER_CREDENTIALS,
    READ_LINKED_ACCOUNTS,
    READ_OWNER_MEMORY,
    MODIFY_OWNER_SETTINGS,
    EXECUTE_AGENT_TOOL,
    ANDROID_DEVICE_ACTION,
    PERSIST_CONVERSATION,
    SEND_EXTERNAL_MESSAGE,
    SHARE_FILE,
    PURCHASE,
    DELETE_DATA
}

enum class GuestDecision { ALLOWED, NO_ACTIVE_SESSION, EXPIRED, OWNER_ONLY }

data class GuestSession internal constructor(
    val sessionId: String,
    val createdAtMillis: Long,
    val expiresAtMillis: Long
)

data class GuestAuthorization(
    val decision: GuestDecision,
    val reason: String
) {
    val allowed: Boolean get() = decision == GuestDecision.ALLOWED
}

/**
 * In-memory session manager. It stores no owner data, credentials, messages, or preferences.
 * Default guest permissions are intentionally narrow and cannot be expanded by a model request.
 */
class GuestSessionManager(
    private val clock: () -> Long = System::currentTimeMillis
) {
    companion object {
        const val MIN_DURATION_MILLIS: Long = 5 * 60 * 1000L
        const val MAX_DURATION_MILLIS: Long = 8 * 60 * 60 * 1000L
    }

    private var active: GuestSession? = null

    @Synchronized
    fun startSession(ownerApproved: Boolean, durationMillis: Long): GuestSession {
        require(ownerApproved) { "Only the authenticated owner can authorize a guest session." }
        require(durationMillis in MIN_DURATION_MILLIS..MAX_DURATION_MILLIS) {
            "Guest session duration must be between 5 minutes and 8 hours."
        }
        val now = clock()
        return GuestSession(
            sessionId = UUID.randomUUID().toString(),
            createdAtMillis = now,
            expiresAtMillis = now + durationMillis
        ).also { active = it }
    }

    @Synchronized
    fun currentSession(): GuestSession? {
        val session = active ?: return null
        if (clock() >= session.expiresAtMillis) {
            return null
        }
        return session
    }

    @Synchronized
    fun revokeSession() {
        active = null
    }

    @Synchronized
    fun authorize(operation: GuestOperation): GuestAuthorization {
        val session = active
            ?: return GuestAuthorization(GuestDecision.NO_ACTIVE_SESSION, "No guest session is active.")
        if (clock() >= session.expiresAtMillis) {
            return GuestAuthorization(GuestDecision.EXPIRED, "The guest session has expired.")
        }
        return when (operation) {
            GuestOperation.CHAT,
            GuestOperation.PUBLIC_WEB_RESEARCH,
            GuestOperation.CREATE_EPHEMERAL_DRAFT ->
                GuestAuthorization(GuestDecision.ALLOWED, "Allowed within the temporary guest session.")

            else -> GuestAuthorization(
                GuestDecision.OWNER_ONLY,
                "This operation is restricted to the authenticated owner."
            )
        }
    }

    /** Guest conversation content is always transient and must never enter the owner conversation store. */
    fun shouldPersistGuestConversation(): Boolean = false
}
