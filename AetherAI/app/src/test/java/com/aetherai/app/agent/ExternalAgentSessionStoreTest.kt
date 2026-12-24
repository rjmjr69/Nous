package com.aetherai.app.agent

import android.content.SharedPreferences
import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class ExternalAgentSessionStoreTest {
    private var now = 2_000_000L
    private var ownerId: String? = "11111111-1111-4111-8111-111111111111"
    private val prefs = SessionTestPreferences()
    private val cipher = object : AgentTaskCheckpointCipher {
        override fun encrypt(plaintext: String) =
            java.util.Base64.getEncoder().encodeToString(plaintext.toByteArray(Charsets.UTF_8))
        override fun decrypt(ciphertext: String) =
            String(java.util.Base64.getDecoder().decode(ciphertext), Charsets.UTF_8)
    }

    private fun store() = ExternalAgentSessionStore(prefs, cipher, { ownerId }) { now }
    private fun identity(subject: String = "provider-subject-123") = VerifiedExternalAgentIdentity(
        providerId = "github-copilot-agent",
        issuer = "https://identity.example.test",
        subject = subject,
        displayLabel = "My coding agent",
        authMethod = AgentIdentityAuthMethod.OIDC,
        verifiedAtMillis = now - 1_000L
    )

    @Test
    fun ownerCanSaveAndRestoreSessionAcrossUnlocksWithoutPersistingRawSubject() {
        val record = store().save(
            identity = identity(),
            origin = "https://agent.example.test/",
            remoteSessionRef = "conversation_123",
            linkedTaskId = "nous-task-9",
            expiresAtMillis = now + 24L * 60L * 60L * 1000L
        )
        val encrypted = prefs.getString("encrypted_external_agent_sessions_v1", "")!!
        assertFalse(encrypted.contains("provider-subject-123"))
        assertEquals(record.localSessionId, store().list().single().localSessionId)

        ownerId = null
        assertThrows(SecurityException::class.java) { store().list() }
        ownerId = "11111111-1111-4111-8111-111111111111"
        assertEquals(record.localSessionId, store().get(record.localSessionId)?.localSessionId)
    }

    @Test
    fun sessionsAreIsolatedByStableLocalOwnerProfile() {
        val record = store().save(identity(), "https://agent.example.test", "conversation_123",
            expiresAtMillis = now + 60_000L)
        ownerId = "22222222-2222-4222-8222-222222222222"
        assertTrue(store().list().isEmpty())
        assertNull(store().get(record.localSessionId))
    }

    @Test
    fun corruptCiphertextFailsClosedAndIsPreserved() {
        val original = "opaque-corrupt-session-ciphertext"
        prefs.edit().putString("encrypted_external_agent_sessions_v1", original).commit()
        val brokenCipher = object : AgentTaskCheckpointCipher {
            override fun encrypt(plaintext: String) = plaintext
            override fun decrypt(ciphertext: String): String = throw SecurityException("authentication failed")
        }
        val failure = assertThrows(ExternalAgentSessionStoreReadException::class.java) {
            ExternalAgentSessionStore(prefs, brokenCipher, { ownerId }) { now }.list()
        }
        assertTrue(failure.message!!.contains("Existing data was preserved"))
        assertEquals(original, prefs.getString("encrypted_external_agent_sessions_v1", null))
    }

    @Test
    fun invalidHttpOriginAndStaleIdentityAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            store().save(identity(), "http://agent.example.test", "conversation_1", expiresAtMillis = now + 60_000L)
        }
        val stale = identity().copy(verifiedAtMillis = now - 20L * 60L * 1000L)
        assertThrows(IllegalArgumentException::class.java) {
            store().save(stale, "https://agent.example.test", "conversation_1", expiresAtMillis = now + 60_000L)
        }
    }

    @Test
    fun revokeAndExpiryPreventListingOrResuming() {
        val record = store().save(identity(), "https://agent.example.test", "conversation_1",
            expiresAtMillis = now + 60_000L)
        assertTrue(store().revoke(record.localSessionId))
        assertEquals(ExternalAgentSessionState.REVOKED, store().get(record.localSessionId)?.state)
        now += 61_000L
        assertTrue(store().list().isEmpty())
    }

    @Test
    fun revokedSessionsAreTerminalAndExpiredRevocationsArePurged() {
        val revoked = store().save(identity("subject-revoked"), "https://agent.example.test", "conversation_revoked",
            expiresAtMillis = now + 60_000L)
        assertTrue(store().revoke(revoked.localSessionId))
        assertFalse(store().markInterrupted(revoked.localSessionId))
        assertFalse(store().markNeedsReauthentication(revoked.localSessionId))
        assertEquals(ExternalAgentSessionState.REVOKED, store().get(revoked.localSessionId)?.state)

        // Fill the bounded registry with revoked sessions, then prove expiry frees capacity.
        repeat(31) { index ->
            val item = store().save(identity("subject-$index"), "https://agent.example.test", "conversation_$index",
                expiresAtMillis = now + 60_000L)
            assertTrue(store().revoke(item.localSessionId))
        }
        now += 61_000L
        assertTrue(store().clearExpired())
        assertTrue(store().list().isEmpty())
        val replacement = store().save(identity("subject-replacement"), "https://agent.example.test", "conversation_new",
            expiresAtMillis = now + 60_000L)
        assertEquals(ExternalAgentSessionState.ACTIVE, replacement.state)
    }

    @Test
    fun concurrentStoreInstancesDoNotLoseSessionWrites() {
        val count = 12
        val ready = CountDownLatch(count)
        val start = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(count)
        try {
            val futures = (0 until count).map { index ->
                executor.submit {
                    ready.countDown()
                    check(start.await(5, TimeUnit.SECONDS))
                    store().save(
                        identity("parallel-subject-$index"),
                        "https://agent.example.test",
                        "parallel_conversation_$index",
                        expiresAtMillis = now + 60_000L
                    )
                }
            }
            assertTrue(ready.await(5, TimeUnit.SECONDS))
            start.countDown()
            futures.forEach { it.get(10, TimeUnit.SECONDS) }
            assertEquals(count, store().list().size)
        } finally {
            executor.shutdownNow()
        }
    }

    @Test
    fun resumeRequiresOwnerFreshMatchingIdentityAndRemoteValidation() {
        val record = store().save(identity(), "https://agent.example.test", "conversation_1",
            expiresAtMillis = now + 60_000L)
        assertEquals(
            ExternalAgentResumeDecision.OWNER_UNLOCK_REQUIRED,
            ExternalAgentResumePolicy.evaluate(false, record, identity(), true, now)
        )
        assertEquals(
            ExternalAgentResumeDecision.ACCOUNT_REAUTHENTICATION_REQUIRED,
            ExternalAgentResumePolicy.evaluate(true, record, identity("different-subject"), true, now)
        )
        assertEquals(
            ExternalAgentResumeDecision.REMOTE_SESSION_REVALIDATION_REQUIRED,
            ExternalAgentResumePolicy.evaluate(true, record, identity(), false, now)
        )
        assertEquals(
            ExternalAgentResumeDecision.RESUME_EXISTING_SESSION,
            ExternalAgentResumePolicy.evaluate(true, record, identity(), true, now)
        )
    }

    @Test
    fun interruptedSessionCanRestoreConversationOnlyAfterOwnerReview() {
        val record = store().save(identity(), "https://agent.example.test", "conversation_1",
            expiresAtMillis = now + 60_000L)
        assertTrue(store().markInterrupted(record.localSessionId))
        val interrupted = store().get(record.localSessionId)!!
        assertEquals(
            ExternalAgentResumeDecision.OWNER_REVIEW_REQUIRED,
            ExternalAgentResumePolicy.evaluate(true, interrupted, identity(), true, now)
        )
    }

    @Test
    fun providerSessionReferenceCannotBeAnUrlOrCredentialBearingUrl() {
        assertThrows(IllegalArgumentException::class.java) {
            store().save(identity(), "https://agent.example.test", "https://agent.example.test/resume?token=secret",
                expiresAtMillis = now + 60_000L)
        }
    }
    @Test
    fun webViewCookiePresenceOnlyOffersPromptForUnlockedOwner() {
        assertTrue(AgentBrowserSessionPolicy.shouldOfferReturnPrompt(true, true))
        assertFalse(AgentBrowserSessionPolicy.shouldOfferReturnPrompt(false, true))
        assertFalse(AgentBrowserSessionPolicy.shouldOfferReturnPrompt(true, false))
    }

    @Test
    fun browserSessionHintsAcceptOnlyCleanHttpsOrigins() {
        assertEquals("https://agent.example.test", AgentBrowserSessionPolicy.canonicalHttpsOrigin("https://agent.example.test/"))
        assertEquals("https://agent.example.test:8443", AgentBrowserSessionPolicy.canonicalHttpsOrigin("https://agent.example.test:8443"))
        assertNull(AgentBrowserSessionPolicy.canonicalHttpsOrigin("http://agent.example.test"))
        assertNull(AgentBrowserSessionPolicy.canonicalHttpsOrigin("https://user:pass@agent.example.test"))
        assertNull(AgentBrowserSessionPolicy.canonicalHttpsOrigin("https://agent.example.test/path"))
        assertNull(AgentBrowserSessionPolicy.canonicalHttpsOrigin("https://agent.example.test/?token=secret"))
    }

}

private class SessionTestPreferences : SharedPreferences {
    private val values = ConcurrentHashMap<String, Any>()
    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue
    override fun getStringSet(key: String, defValues: MutableSet<String>?): MutableSet<String>? =
        (values[key] as? Set<String>)?.toMutableSet() ?: defValues?.toMutableSet()
    override fun getInt(key: String, defValue: Int) = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long) = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float) = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean) = values[key] as? Boolean ?: defValue
    override fun contains(key: String) = values.containsKey(key)
    override fun edit(): SharedPreferences.Editor = Editor()
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    private inner class Editor : SharedPreferences.Editor {
        private val updates = mutableMapOf<String, Any?>()
        override fun putString(key: String, value: String?): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putStringSet(key: String, values: MutableSet<String>?): SharedPreferences.Editor = apply { updates[key] = values }
        override fun putInt(key: String, value: Int): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putLong(key: String, value: Long): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor = apply { updates[key] = value }
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor = apply { updates[key] = value }
        override fun remove(key: String): SharedPreferences.Editor = apply { updates[key] = null }
        override fun clear(): SharedPreferences.Editor = apply { values.clear() }
        override fun commit(): Boolean { apply(); return true }
        override fun apply() {
            updates.forEach { (key, value) ->
                if (value == null) values.remove(key) else values[key] = value!!
            }
        }
    }
}
