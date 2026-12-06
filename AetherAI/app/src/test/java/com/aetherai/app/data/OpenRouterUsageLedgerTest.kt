package com.aetherai.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], manifest = Config.NONE)
class OpenRouterUsageLedgerTest {
    private fun ledger(): OpenRouterUsageLedger {
        val name = "openrouter-ledger-test-${UUID.randomUUID()}"
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences(name, Context.MODE_PRIVATE)
        return OpenRouterUsageLedger(prefs)
    }

    @Test fun monthlySpendAndRequestCountSurviveRecentHistoryTrim() {
        val ledger = ledger()
        val now = System.currentTimeMillis()
        val legacyHistory = JSONArray()
        repeat(1_000) { index ->
            legacyHistory.put(
                JSONObject().put("timestamp", now)
                    .put("model", "provider/model")
                    .put("requestId", "request-$index")
                    .put("promptTokens", 1)
                    .put("completionTokens", 1)
                    .put("totalTokens", 2)
                    .put("reportedCostCredits", "0.01")
            )
        }
        val prefs = RuntimeEnvironment.getApplication()
            .getSharedPreferences("openrouter-ledger-test-history", Context.MODE_PRIVATE)
        prefs.edit().putString(OpenRouterUsageLedger.ENTRIES_KEY, legacyHistory.toString()).commit()
        val seededLedger = OpenRouterUsageLedger(prefs)
        seededLedger.record(
            OpenRouterUsageEntry(
                timestamp = now,
                model = "provider/model",
                requestId = "request-1000",
                promptTokens = 1,
                completionTokens = 1,
                totalTokens = 2,
                reportedCostCredits = "0.01"
            )
        )
        assertEquals(1_000, seededLedger.readEntries().size)
        assertEquals(10.01, seededLedger.monthToDateSpendCredits(now), 0.0001)
        assertEquals(1_001, seededLedger.monthToDateRequestCount(now))
    }

    @Test fun duplicateRequestIdDoesNotIncreaseMonthlyTotals() {
        val ledger = ledger()
        val now = System.currentTimeMillis()
        val entry = OpenRouterUsageEntry(
            timestamp = now,
            model = "provider/model",
            requestId = "same-request",
            promptTokens = 1,
            completionTokens = 1,
            totalTokens = 2,
            reportedCostCredits = "0.25"
        )
        ledger.record(entry)
        ledger.record(entry)
        assertEquals(0.25, ledger.monthToDateSpendCredits(now), 0.0001)
        assertEquals(1, ledger.monthToDateRequestCount(now))
    }
}
