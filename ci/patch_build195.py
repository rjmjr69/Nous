from pathlib import Path
import sys

root = Path(sys.argv[1])
data = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app"
data.mkdir(parents=True, exist_ok=True)
tests.mkdir(parents=True, exist_ok=True)

ledger = r"""package com.aetherai.app.data

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OpenRouterUsageEntry(
    val timestamp: Long,
    val model: String,
    val requestId: String,
    val promptTokens: Long?,
    val completionTokens: Long?,
    val totalTokens: Long?,
    val reportedCostCredits: String
)

object OpenRouterBudgetPolicy {
    fun shouldBlockPaid(monthSpendCredits: Double, budgetCredits: Double, freeOnly: Boolean, paidAuthorized: Boolean): Boolean {
        if (freeOnly || !paidAuthorized) return true
        if (!budgetCredits.isFinite() || budgetCredits <= 0.0) return true
        return !monthSpendCredits.isFinite() || monthSpendCredits >= budgetCredits
    }
    fun warningPercent(monthSpendCredits: Double, budgetCredits: Double): Int {
        if (!monthSpendCredits.isFinite() || !budgetCredits.isFinite() || budgetCredits <= 0.0) return 0
        return ((monthSpendCredits / budgetCredits) * 100.0).toInt().coerceAtLeast(0)
    }
}

class OpenRouterUsageLedger(private val prefs: SharedPreferences) {
    companion object {
        const val ENTRIES_KEY = "openrouter_usage_entries_v1"
        const val BUDGET_KEY = "openrouter_monthly_budget_credits"
        private const val MAX_ENTRIES = 1000
    }

    @Synchronized fun record(entry: OpenRouterUsageEntry) {
        val current = readEntries().toMutableList()
        if (entry.requestId.isNotBlank() && current.any { it.requestId == entry.requestId }) return
        current.add(entry)
        val trimmed = current.takeLast(MAX_ENTRIES)
        val json = JSONArray()
        trimmed.forEach { e ->
            json.put(JSONObject().put("timestamp", e.timestamp).put("model", e.model)
                .put("requestId", e.requestId).put("promptTokens", e.promptTokens ?: JSONObject.NULL)
                .put("completionTokens", e.completionTokens ?: JSONObject.NULL)
                .put("totalTokens", e.totalTokens ?: JSONObject.NULL)
                .put("reportedCostCredits", e.reportedCostCredits))
        }
        prefs.edit().putString(ENTRIES_KEY, json.toString()).apply()
    }

    fun readEntries(): List<OpenRouterUsageEntry> {
        val raw = prefs.getString(ENTRIES_KEY, "[]") ?: "[]"
        val array = runCatching { JSONArray(raw) }.getOrDefault(JSONArray())
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            fun nullableLong(key: String): Long? = if (o.isNull(key)) null else o.optLong(key)
            OpenRouterUsageEntry(o.optLong("timestamp"), o.optString("model"), o.optString("requestId"),
                nullableLong("promptTokens"), nullableLong("completionTokens"), nullableLong("totalTokens"),
                o.optString("reportedCostCredits"))
        }
    }

    fun budgetCredits(): Double = prefs.getFloat(BUDGET_KEY, 0f).toDouble().coerceAtLeast(0.0)
    fun setBudgetCredits(value: Double) {
        prefs.edit().putFloat(BUDGET_KEY, value.coerceAtLeast(0.0).toFloat()).apply()
    }

    fun monthToDateSpendCredits(now: Long = System.currentTimeMillis()): Double {
        val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(now))
        return readEntries().filter { SimpleDateFormat("yyyy-MM", Locale.US).format(Date(it.timestamp)) == month }
            .mapNotNull { it.reportedCostCredits.toDoubleOrNull()?.takeIf { n -> n.isFinite() && n >= 0.0 } }
            .sum()
    }

    fun monthToDateRequestCount(now: Long = System.currentTimeMillis()): Int {
        val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(now))
        return readEntries().count { SimpleDateFormat("yyyy-MM", Locale.US).format(Date(it.timestamp)) == month }
    }
}
"""
(data / "OpenRouterUsageLedger.kt").write_text(ledger)

test = r"""package com.aetherai.app

import com.aetherai.app.data.OpenRouterBudgetPolicy
import org.junit.Assert.*
import org.junit.Test

class OpenRouterBudgetPolicyTest {
    @Test fun zeroBudgetBlocksPaidEvenWithAuthorization() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 0.0, false, true))
    }
    @Test fun freeOnlyAlwaysBlocksPaid() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 10.0, true, true))
    }
    @Test fun missingAuthorizationBlocksPaid() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(0.0, 10.0, false, false))
    }
    @Test fun paidIsBlockedAtOrAboveBudget() {
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(10.0, 10.0, false, true))
        assertTrue(OpenRouterBudgetPolicy.shouldBlockPaid(12.0, 10.0, false, true))
    }
    @Test fun paidCanProceedBelowConfiguredBudget() {
        assertFalse(OpenRouterBudgetPolicy.shouldBlockPaid(4.5, 10.0, false, true))
    }
    @Test fun warningPercentUsesActualSpend() {
        assertEquals(75, OpenRouterBudgetPolicy.warningPercent(7.5, 10.0))
        assertEquals(0, OpenRouterBudgetPolicy.warningPercent(1.0, 0.0))
    }
}
"""
(tests / "OpenRouterBudgetPolicyTest.kt").write_text(test)

ai = data / "AiProvider.kt"
s = ai.read_text()
needle = '    val eligibleRouteCount: Int = 0\n)'
assert needle in s
s = s.replace(needle, '    val eligibleRouteCount: Int = 0,\n    val openRouterBudgetCredits: Double = 0.0,\n    val openRouterMonthSpendCredits: Double = 0.0\n)', 1)
ai.write_text(s)

provider = data / "OpenAiCompatibleProvider.kt"
s = provider.read_text()
old = 'ModelBillingTier.PAID -> !options.freeOnlyMode && options.allowPaidApi'
new = 'ModelBillingTier.PAID -> !OpenRouterBudgetPolicy.shouldBlockPaid(options.openRouterMonthSpendCredits, options.openRouterBudgetCredits, options.freeOnlyMode, options.allowPaidApi)'
assert old in s
s = s.replace(old, new, 1)
provider.write_text(s)

gradle = root / "app/build.gradle.kts"
s = gradle.read_text()
s = s.replace('versionCode = 193', 'versionCode = 195', 1).replace('versionName = "1.10.147"', 'versionName = "1.10.149"', 1)
gradle.write_text(s)


main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
m = main.read_text()
prefs_line = '    val prefs = remember { context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE) }'
if 'val openRouterUsageLedger = remember(prefs)' not in m:
    assert prefs_line in m
    m = m.replace(prefs_line, prefs_line + '\\n    val openRouterUsageLedger = remember(prefs) { com.aetherai.app.data.OpenRouterUsageLedger(prefs) }', 1)
options_anchor = '                    allowPaidApi = allowPaidApi\\n                )'
if 'openRouterBudgetCredits = openRouterUsageLedger.budgetCredits()' not in m:
    assert options_anchor in m
    m = m.replace(options_anchor, '                    allowPaidApi = allowPaidApi,\\n                    openRouterBudgetCredits = openRouterUsageLedger.budgetCredits(),\\n                    openRouterMonthSpendCredits = openRouterUsageLedger.monthToDateSpendCredits()\\n                )', 1)
event_anchor = '                    val combinedText = if (!resumePartialThought.isNullOrBlank()) {'
if 'openRouterUsageLedger.record(' not in m:
    assert event_anchor in m
    record = '''                    if (event.isDone && event.providerId == "openrouter") {
                        openRouterUsageLedger.record(com.aetherai.app.data.OpenRouterUsageEntry(
                            timestamp = System.currentTimeMillis(),
                            model = event.actualModelId.ifBlank { event.modelId },
                            requestId = event.requestId,
                            promptTokens = event.promptTokens,
                            completionTokens = event.completionTokens,
                            totalTokens = event.totalTokens,
                            reportedCostCredits = event.costCredits
                        ))
                    }
'''
    m = m.replace(event_anchor, record + event_anchor, 1)
settings_anchor = '            Text(catalog.size.toString() + " catalog entries · " + free + " verified free · " + paid + " paid. " + status,'
if 'Monthly OpenRouter credit budget' not in m:
    # Insert dashboard after the catalog status Text block, using the following known close.
    end_anchor = '                color = if (OpenRouterModelCatalog.isFresh()) Muted else Color(0xFFFFC66D), fontSize = 11.sp, lineHeight = 15.sp)\\n'
    assert end_anchor in m
    dashboard = '''
            val ledger = remember(prefs) { com.aetherai.app.data.OpenRouterUsageLedger(prefs) }
            var budgetText by remember { mutableStateOf(ledger.budgetCredits().toString()) }
            val spent = ledger.monthToDateSpendCredits()
            val budget = ledger.budgetCredits()
            val percent = com.aetherai.app.data.OpenRouterBudgetPolicy.warningPercent(spent, budget)
            Text("Monthly OpenRouter credit budget", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = budgetText,
                onValueChange = { value ->
                    budgetText = value.filter { it.isDigit() || it == '.' }.take(12)
                    budgetText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.let { ledger.setBudgetCredits(it) }
                },
                label = { Text("Maximum credits per month (0 blocks paid models)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("This month: %.4f credits · %d requests · Budget: %.4f credits".format(java.util.Locale.US, spent, ledger.monthToDateRequestCount(), budget),
                color = Muted, fontSize = 11.sp)
            if (budget > 0.0 && percent >= 50) {
                val threshold = listOf(100, 90, 75, 50).firstOrNull { percent >= it } ?: 50
                Text("Budget warning: $threshold% used. Paid OpenRouter routes are blocked at 100%.",
                    color = if (threshold >= 90) Color(0xFFFBBF24) else Muted, fontSize = 11.sp)
            } else if (budget <= 0.0) {
                Text("Paid OpenRouter models are blocked until a monthly credit budget is configured and paid use is explicitly authorized.",
                    color = Muted, fontSize = 11.sp)
            }
'''
    m = m.replace(end_anchor, end_anchor + dashboard, 1)
main.write_text(m)

print("Build195 usage ledger, monthly credit budget gate, tests and version metadata applied.")
