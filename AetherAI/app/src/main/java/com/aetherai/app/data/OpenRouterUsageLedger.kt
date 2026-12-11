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
        return !monthSpendCredits.isFinite() || monthSpendCredits < 0.0 || monthSpendCredits >= budgetCredits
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
        const val MONTHLY_TOTALS_KEY = "openrouter_monthly_totals_v1"
        const val MONTHLY_REQUEST_IDS_KEY = "openrouter_monthly_request_ids_v1"
        private const val MAX_ENTRIES = 1000
        private const val MAX_MONTHS = 24
        private const val MAX_DEDUPLICATED_IDS_PER_MONTH = 5000
    }

    private fun monthKey(timestamp: Long): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(timestamp))

    private fun parseMonthlyObject(key: String): JSONObject =
        runCatching { JSONObject(prefs.getString(key, "{}") ?: "{}") }.getOrDefault(JSONObject())

    private fun seedMonthlyTotals(entries: List<OpenRouterUsageEntry>): JSONObject {
        val totals = JSONObject()
        entries.forEach { entry ->
            val month = monthKey(entry.timestamp)
            val current = totals.optJSONObject(month) ?: JSONObject()
                .put("spend", 0.0).put("requests", 0)
            val cost = entry.reportedCostCredits.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
            current.put("spend", current.optDouble("spend", 0.0) + cost)
            current.put("requests", current.optInt("requests", 0) + 1)
            totals.put(month, current)
        }
        return totals
    }

    @Synchronized fun record(entry: OpenRouterUsageEntry) {
        val current = readEntries().toMutableList()
        if (entry.requestId.isNotBlank() && current.any { it.requestId == entry.requestId }) return

        val month = monthKey(entry.timestamp)
        val storedTotals = prefs.getString(MONTHLY_TOTALS_KEY, null)
        val totals = if (storedTotals.isNullOrBlank()) seedMonthlyTotals(current) else parseMonthlyObject(MONTHLY_TOTALS_KEY)
        val requestIds = parseMonthlyObject(MONTHLY_REQUEST_IDS_KEY)
        val ids = requestIds.optJSONArray(month) ?: JSONArray().also { array ->
            current.filter { monthKey(it.timestamp) == month && it.requestId.isNotBlank() }
                .forEach { array.put(it.requestId) }
        }
        if (entry.requestId.isNotBlank() && (0 until ids.length()).any { ids.optString(it) == entry.requestId }) return

        val monthTotal = totals.optJSONObject(month) ?: JSONObject().put("spend", 0.0).put("requests", 0)
        val cost = entry.reportedCostCredits.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        monthTotal.put("spend", monthTotal.optDouble("spend", 0.0) + cost)
        monthTotal.put("requests", monthTotal.optInt("requests", 0) + 1)
        totals.put(month, monthTotal)

        var retainedIds = ids
        if (entry.requestId.isNotBlank()) {
            retainedIds.put(entry.requestId)
            if (retainedIds.length() > MAX_DEDUPLICATED_IDS_PER_MONTH) {
                val compact = JSONArray()
                for (index in retainedIds.length() - MAX_DEDUPLICATED_IDS_PER_MONTH until retainedIds.length()) {
                    compact.put(retainedIds.optString(index))
                }
                retainedIds = compact
            }
        }
        requestIds.put(month, retainedIds)

        val monthKeys = (0 until totals.length()).map { totals.names()?.optString(it).orEmpty() }
            .filter { it.matches(Regex("\\d{4}-\\d{2}")) }.sorted()
        if (monthKeys.size > MAX_MONTHS) {
            monthKeys.take(monthKeys.size - MAX_MONTHS).forEach { oldMonth ->
                totals.remove(oldMonth)
                requestIds.remove(oldMonth)
            }
        }

        current.add(entry)
        val json = JSONArray()
        current.takeLast(MAX_ENTRIES).forEach { e ->
            json.put(JSONObject().put("timestamp", e.timestamp).put("model", e.model)
                .put("requestId", e.requestId).put("promptTokens", e.promptTokens ?: JSONObject.NULL)
                .put("completionTokens", e.completionTokens ?: JSONObject.NULL)
                .put("totalTokens", e.totalTokens ?: JSONObject.NULL)
                .put("reportedCostCredits", e.reportedCostCredits))
        }
        prefs.edit()
            .putString(ENTRIES_KEY, json.toString())
            .putString(MONTHLY_TOTALS_KEY, totals.toString())
            .putString(MONTHLY_REQUEST_IDS_KEY, requestIds.toString())
            .apply()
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
        val month = monthKey(now)
        val stored = prefs.getString(MONTHLY_TOTALS_KEY, null)
        if (!stored.isNullOrBlank()) {
            val totals = parseMonthlyObject(MONTHLY_TOTALS_KEY)
            if (totals.has(month)) return totals.optJSONObject(month)?.optDouble("spend", 0.0)
                ?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
        }
        return readEntries().filter { monthKey(it.timestamp) == month }
            .mapNotNull { it.reportedCostCredits.toDoubleOrNull()?.takeIf { n -> n.isFinite() && n >= 0.0 } }
            .sum()
    }

    fun monthToDateRequestCount(now: Long = System.currentTimeMillis()): Int {
        val month = monthKey(now)
        val stored = prefs.getString(MONTHLY_TOTALS_KEY, null)
        if (!stored.isNullOrBlank()) {
            val totals = parseMonthlyObject(MONTHLY_TOTALS_KEY)
            if (totals.has(month)) return totals.optJSONObject(month)?.optInt("requests", 0) ?: 0
        }
        return readEntries().count { monthKey(it.timestamp) == month }
    }
}
