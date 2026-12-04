package com.aetherai.app.data

import android.content.Context
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.json.JSONObject

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OpenRouterFreeQuotaManagerTest {
    private val prefs by lazy {
        RuntimeEnvironment.getApplication().getSharedPreferences("aether_settings", Context.MODE_PRIVATE)
    }

    @After fun cleanup() = OpenRouterFreeQuotaManager.clearForTest(prefs)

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
    }
}
