package com.aetherai.app.data

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
        repeat(1_005) { index ->
            ledger.record(
                OpenRouterUsageEntry(
                    timestamp = now,
                    model = "provider/model",
                    requestId = "request-$index",
                    promptTokens = 1,
                    completionTokens = 1,
                    totalTokens = 2,
                    reportedCostCredits = "0.01"
                )
            )
        }
        assertEquals(1_000, ledger.readEntries().size)
        assertEquals(10.05, ledger.monthToDateSpendCredits(now), 0.0001)
        assertEquals(1_005, ledger.monthToDateRequestCount(now))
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
