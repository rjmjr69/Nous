package com.aetherai.app.data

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
