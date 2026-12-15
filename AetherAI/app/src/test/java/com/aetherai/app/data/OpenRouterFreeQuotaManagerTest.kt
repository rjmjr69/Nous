package com.aetherai.app.data

import android.content.Context
import com.aetherai.app.AetherSettingsPreferenceWriteLock
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OpenRouterFreeQuotaManagerTest {
    private val prefs by lazy {
        RuntimeEnvironment.getApplication().getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
    }

    @After fun cleanup() {
        AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = null
        OpenRouterFreeQuotaManager.clearForTest(prefs)
    }

    private fun json(used: Int = 1, limit: Int = 50, remaining: Int = limit - used) =
        """{"data":{"is_free_tier":false,"free_model_daily_requests":{"used":$used,"limit":$limit,"remaining":$remaining}}}"""

    @Test fun parsesDocumentedDailyQuotaWithoutInferringFromIsFreeTier() {
        val parsed = OpenRouterFreeQuotaManager.parseSnapshot(json(used = 10, limit = 50, remaining = 40), 1_000L)
        assertNotNull(parsed)
        assertEquals(40, parsed!!.remaining)
        assertEquals(50, parsed.limit)
    }

    @Test fun malformedOrMissingQuotaFailsClosed() {
        assertNull(OpenRouterFreeQuotaManager.parseSnapshot("""{"data":{"is_free_tier":false}}""", 1_000L))
        assertNull(OpenRouterFreeQuotaManager.parseSnapshot("""{"data":{"free_model_daily_requests":{"used":2,"limit":50,"remaining":80}}}""", 1_000L))
    }

    @Test fun quotaWritesWaitForCredentialRollbackCoordinator() {
        OpenRouterFreeQuotaManager.clearForTest(prefs)
        val lockAttempted = CountDownLatch(1)
        val finished = CountDownLatch(1)
        val thread = Thread {
            OpenRouterFreeQuotaManager.storeSnapshotForTest(
                prefs,
                OpenRouterFreeQuotaSnapshot(1, 50, 49, 1_000L, "1970-01-01")
            )
            finished.countDown()
        }

        try {
            synchronized(AetherSettingsPreferenceWriteLock.monitor) {
                AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = { candidate ->
                    if (candidate === thread) lockAttempted.countDown()
                }
                thread.start()
                assertTrue("Quota writer never reached the shared lock acquisition.", lockAttempted.await(2, TimeUnit.SECONDS))
                val blockedDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5)
                while (thread.state != Thread.State.BLOCKED && thread.isAlive && System.nanoTime() < blockedDeadline) {
                    Thread.yield()
                }
                assertEquals("Quota persistence must block on the credential rollback monitor.", Thread.State.BLOCKED, thread.state)
                assertFalse(finished.count == 0L && prefs.getString(OpenRouterFreeQuotaManager.PREF_SNAPSHOT, null) != null)
                assertNull(prefs.getString(OpenRouterFreeQuotaManager.PREF_SNAPSHOT, null))
            }
            assertTrue("Quota persistence did not resume after the shared lock was released.", finished.await(3, TimeUnit.SECONDS))
            assertNotNull(prefs.getString(OpenRouterFreeQuotaManager.PREF_SNAPSHOT, null))
        } finally {
            AetherSettingsPreferenceWriteLock.beforeLockAttemptForTests = null
            if (thread.isAlive) thread.join(3_000L)
        }
    }

    @Test fun dailyExhaustionBlocksEveryFreeVariant() {
        OpenRouterFreeQuotaManager.storeSnapshotForTest(prefs, OpenRouterFreeQuotaSnapshot(50, 50, 0, 1_000L, "1970-01-01"))
        val decision = OpenRouterFreeQuotaManager.acquire("nous/model:free", "test-key", 1_001L)
        assertFalse(decision.allowed)
        assertTrue(decision.reason.contains("daily request allowance"))
        assertTrue(OpenRouterFreeQuotaManager.acquire("nous/model:paid", "test-key", 1_001L).allowed)
    }

    @Test fun staleQuotaSnapshotFailsClosed() {
        OpenRouterFreeQuotaManager.storeSnapshotForTest(prefs, OpenRouterFreeQuotaSnapshot(1, 50, 49, 1_000L, "1970-01-01"))
        val decision = OpenRouterFreeQuotaManager.acquire(
            "nous/model:free", "test-key", 1_000L + OpenRouterFreeQuotaManager.MAX_AGE_MILLIS + 1L
        )
        assertFalse(decision.allowed)
        assertTrue(decision.reason.contains("stale"))
    }

    @Test fun freeModelRequestsShareOnePersistedTwentyPerMinuteWindowAcrossModels() {
        OpenRouterFreeQuotaManager.storeSnapshotForTest(prefs, OpenRouterFreeQuotaSnapshot(0, 50, 50, 1_000L, "1970-01-01"))
        repeat(20) { index ->
            assertTrue(OpenRouterFreeQuotaManager.acquire("nous/model-${index}:free", "test-key", 1_001L + index).allowed)
        }
        val blocked = OpenRouterFreeQuotaManager.acquire("other/model:free", "test-key", 1_030L)
        assertFalse(blocked.allowed)
        assertTrue(blocked.reason.contains("20-per-minute"))
    }

    @Test fun platform429IsAccountScopedAndBlocksAllOpenRouterFreeModelsUntilReset() {
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"error_type":"rate_limit_exceeded"}""")))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"provider_code":429}""")))
        OpenRouterFreeQuotaManager.storeSnapshotForTest(prefs, OpenRouterFreeQuotaSnapshot(1, 50, 49, 1_000L, "1970-01-01"))
        OpenRouterFreeQuotaManager.recordPlatformRateLimit(90_000L, 2_000L)
        val blocked = OpenRouterFreeQuotaManager.acquire("nous/other:free", "test-key", 3_000L)
        assertFalse(blocked.allowed)
        assertTrue(blocked.reason.contains("account rate limit"))
    }

    @Test fun resetHeaderAcceptsMillisecondsAndSecondsEpochs() {
        val now = 1_700_000_000_000L
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            (now + 60_000L).toString(), null, now
        ))
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            ((now + 60_000L) / 1000L).toString(), null, now
        ))
    }

    @Test fun retryAfterSecondsAndHttpDateAreFallbacks() {
        val now = 1_700_000_000_000L
        assertEquals(now + 30_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            null, "30", now
        ))
        assertEquals(now + 60_000L, OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            "invalid", "Tue, 14 Nov 2023 22:14:20 GMT", now
        ))
    }

    @Test fun invalidOrPastResetHeadersDoNotCreateFutureBlock() {
        val now = 1_700_000_000_000L
        assertNull(OpenRouterFreeQuotaManager.parsePlatformResetAtMillis("invalid", "invalid", now))
        assertNull(OpenRouterFreeQuotaManager.parsePlatformResetAtMillis(
            (now - 1_000L).toString(), null, now
        ))
    }


    @Test fun httpErrorBodyLimitSourceIsExtractedBeforeClassification() {
        val accountBody = """{"error":{"message":"free tier exhausted","metadata":{"limit_source":"openrouter_free_tier_daily","provider_code":429}}}"""
        val upstreamBody = """{"error":{"message":"shared pool full","metadata":{"limit_source":"upstream_provider_shared_pool"}}}"""
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, accountBody))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, upstreamBody))
    }

    @Test fun malformedOrMissingHttpErrorMetadataUsesConservativeFallback() {
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(429, "not-json"))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(
            429, """{"error":{"message":"rate limit"}}"""
        ))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScopeFromErrorBody(
            429, """{"error":{"metadata":{"provider_code":429}}}"""
        ))
    }

    @Test fun explicitLimitSourceOverridesLegacyProviderCode() {
        fun meta(source: String, code: Int? = null): JSONObject {
            val value = JSONObject().put("limit_source", source)
            if (code != null) value.put("provider_code", code)
            return value
        }
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("openrouter_free_tier_per_minute", 429)))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("openrouter_free_tier_daily", 429)))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(429, meta("upstream_provider_shared_pool")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_in_flight_budget")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_key_limit")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, meta("openrouter_credits")))
    }

    @Test fun unknownLimitSourceUsesLegacyProviderCodeFallback() {
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"limit_source":"future_unknown","provider_code":429}""")))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(429, JSONObject("""{"limit_source":"future_unknown"}""")))
    }

    @Test fun differentApiKeyInvalidatesCachedQuotaBeforeRequest() {
        OpenRouterFreeQuotaManager.storeSnapshotForTest(prefs, OpenRouterFreeQuotaSnapshot(1, 50, 49, 1_000L, "1970-01-01"))
        val decision = OpenRouterFreeQuotaManager.acquire("nous/model:free", "different-key", 1_001L)
        assertFalse(decision.allowed)
        assertTrue(decision.reason.contains("API key changed"))
        assertNull(OpenRouterFreeQuotaManager.currentSnapshot())
    }

    @Test fun accountCreditAndBudgetErrorsAreNeverTreatedAsModelOnly() {
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(402, null))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(403, null))
        assertEquals("account", OpenRouterFreeQuotaManager.accountQuotaScope(0, JSONObject("""{"error_type":"rate_limit_exceeded"}""")))
        assertEquals("model", OpenRouterFreeQuotaManager.accountQuotaScope(503, null))
    }    @Test fun paidSpendParserRequiresAuthoritativeSpendAndBudgetFields() {
        val parsed = OpenRouterFreeQuotaManager.parsePaidSpendStatus(
            """{"data":{"usage_monthly":12.5,"limit_remaining":7.5,"effective_budget":{"remaining_usd":3.0}}}""",
            1234L
        )!!
        assertEquals(12.5, parsed.usageMonthlyCredits, 0.0001)
        assertEquals(7.5, parsed.limitRemainingCredits!!, 0.0001)
        assertEquals(3.0, parsed.effectiveBudgetRemainingCredits!!, 0.0001)
        assertTrue(parsed.hasEffectiveBudget)
        assertEquals(1234L, parsed.updatedAtMillis)
    }

    @Test fun paidSpendParserAllowsExplicitUnlimitedLimitsAndNoBudget() {
        val parsed = OpenRouterFreeQuotaManager.parsePaidSpendStatus(
            """{"data":{"usage_monthly":0.0,"limit_remaining":null,"effective_budget":null}}"""
        )!!
        assertNull(parsed.limitRemainingCredits)
        assertNull(parsed.effectiveBudgetRemainingCredits)
        assertFalse(parsed.hasEffectiveBudget)
    }

    @Test fun paidSpendParserFailsClosedOnMissingOrInvalidFields() {
        assertNull(OpenRouterFreeQuotaManager.parsePaidSpendStatus("""{"data":{"usage_monthly":1}}"""))
        assertNull(OpenRouterFreeQuotaManager.parsePaidSpendStatus("""{"data":{"usage_monthly":-1,"limit_remaining":2,"effective_budget":null}}"""))
        assertNull(OpenRouterFreeQuotaManager.parsePaidSpendStatus("""{"data":{"usage_monthly":1,"limit_remaining":-2,"effective_budget":null}}"""))
        assertNull(OpenRouterFreeQuotaManager.parsePaidSpendStatus("""{"data":{"usage_monthly":1,"limit_remaining":2,"effective_budget":{"remaining_usd":-1}}}"""))
    }


}
