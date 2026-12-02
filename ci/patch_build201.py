from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
main_src = root / "app/src/main/java/com/aetherai/app/agent/GuestSessionManager.kt"
test_src = root / "app/src/test/java/com/aetherai/app/agent/GuestSessionManagerTest.kt"
main_src.parent.mkdir(parents=True, exist_ok=True)
test_src.parent.mkdir(parents=True, exist_ok=True)

main = r'''package com.aetherai.app.agent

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
            active = null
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
            active = null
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
'''

test = r'''package com.aetherai.app.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuestSessionManagerTest {
    private class FakeClock(var now: Long = 1_000_000L) {
        fun read(): Long = now
    }

    @Test
    fun ownerApprovalIsRequiredAndSessionIsTimeLimited() {
        val clock = FakeClock()
        val manager = GuestSessionManager(clock::read)
        try {
            manager.startSession(ownerApproved = false, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)
            throw AssertionError("A guest session must not start without owner approval.")
        } catch (_: IllegalArgumentException) {
            // Expected: no owner authorization.
        }

        val session = manager.startSession(
            ownerApproved = true,
            durationMillis = GuestSessionManager.MIN_DURATION_MILLIS
        )
        assertNotNull(manager.currentSession())
        clock.now = session.expiresAtMillis
        assertNull(manager.currentSession())
        assertEquals(GuestDecision.NO_ACTIVE_SESSION, manager.authorize(GuestOperation.CHAT).decision)
    }

    @Test
    fun guestCanUseOnlyExplicitLowRiskCapabilities() {
        val manager = GuestSessionManager { 10_000L }
        manager.startSession(ownerApproved = true, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)

        assertTrue(manager.authorize(GuestOperation.CHAT).allowed)
        assertTrue(manager.authorize(GuestOperation.PUBLIC_WEB_RESEARCH).allowed)
        assertTrue(manager.authorize(GuestOperation.CREATE_EPHEMERAL_DRAFT).allowed)

        val blocked = listOf(
            GuestOperation.READ_OWNER_HISTORY,
            GuestOperation.READ_PROVIDER_SETTINGS,
            GuestOperation.READ_PROVIDER_CREDENTIALS,
            GuestOperation.READ_LINKED_ACCOUNTS,
            GuestOperation.READ_OWNER_MEMORY,
            GuestOperation.MODIFY_OWNER_SETTINGS,
            GuestOperation.EXECUTE_AGENT_TOOL,
            GuestOperation.ANDROID_DEVICE_ACTION,
            GuestOperation.PERSIST_CONVERSATION,
            GuestOperation.SEND_EXTERNAL_MESSAGE,
            GuestOperation.SHARE_FILE,
            GuestOperation.PURCHASE,
            GuestOperation.DELETE_DATA
        )
        blocked.forEach { operation ->
            assertEquals(operation.name, GuestDecision.OWNER_ONLY, manager.authorize(operation).decision)
        }
    }

    @Test
    fun ownerCanRevokeAndGuestConversationsAreNeverPersisted() {
        val manager = GuestSessionManager { 20_000L }
        manager.startSession(ownerApproved = true, durationMillis = GuestSessionManager.MIN_DURATION_MILLIS)
        assertFalse(manager.shouldPersistGuestConversation())
        manager.revokeSession()
        assertNull(manager.currentSession())
        assertEquals(GuestDecision.NO_ACTIVE_SESSION, manager.authorize(GuestOperation.CHAT).decision)
    }

    @Test
    fun invalidSessionDurationsAreRejected() {
        val manager = GuestSessionManager { 30_000L }
        listOf(0L, GuestSessionManager.MIN_DURATION_MILLIS - 1, GuestSessionManager.MAX_DURATION_MILLIS + 1)
            .forEach { duration ->
                try {
                    manager.startSession(ownerApproved = true, durationMillis = duration)
                    throw AssertionError("Invalid duration was accepted: $duration")
                } catch (_: IllegalArgumentException) {
                    // Expected.
                }
            }
    }
}
'''

for path, content in ((main_src, main), (test_src, test)):
    if path.exists() and path.read_text() != content:
        raise SystemExit(f"Refusing to overwrite unexpected existing file: {path}")
    path.write_text(content)
    print(f"Created/verified {path.relative_to(root)}")

gradle = root / "app/build.gradle.kts"
g = gradle.read_text()
code = list(re.finditer(r'(?m)^\s*versionCode\s*=\s*(\d+)\s*$', g))
name = list(re.finditer(r'(?m)^\s*versionName\s*=\s*"([^"]+)"\s*$', g))
if len(code) != 1 or len(name) != 1:
    raise SystemExit("Could not uniquely locate app versionCode/versionName.")
current_code = int(code[0].group(1))
current_name = name[0].group(1)
if current_code > 201:
    raise SystemExit(f"Refusing to downgrade versionCode {current_code}.")
if current_code < 201:
    g = g[:code[0].start(1)] + "201" + g[code[0].end(1):]
    name = list(re.finditer(r'(?m)^\s*versionName\s*=\s*"([^"]+)"\s*$', g))
    if len(name) != 1:
        raise SystemExit("Could not re-locate versionName.")
    g = g[:name[0].start(1)] + '"1.10.155"' + g[name[0].end(1):]
elif current_name != "1.10.155":
    raise SystemExit(f"Build201 versionCode exists with unexpected versionName {current_name!r}.")
gradle.write_text(g)
verified = gradle.read_text()
if not re.search(r'(?m)^\s*versionCode\s*=\s*201\s*$', verified):
    raise SystemExit("Build201 versionCode verification failed.")
if not re.search(r'(?m)^\s*versionName\s*=\s*"1\.10\.155"\s*$', verified):
    raise SystemExit("Build201 versionName verification failed.")
print(f"Build201 version metadata verified (1.10.155 / 201; previous {current_name} / {current_code}).")
