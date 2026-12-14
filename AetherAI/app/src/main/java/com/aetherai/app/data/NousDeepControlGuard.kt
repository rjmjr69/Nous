package com.aetherai.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class DeepControlPolicy(
    val accessibilityUiEnabled: Boolean = false,
    val requirePerActionConfirm: Boolean = true,
    val allowedPackages: List<String> = emptyList(),
    val blockedPackages: List<String> = listOf(
        "com.android.settings",
        "com.google.android.gms",
        "com.android.vending"
    ),
    val scheduledHeartbeatEnabled: Boolean = false,
    val heartbeatIntervalMinutes: Int = 60,
    val assistantLockScreenAllowed: Boolean = false,
    val mediaControlEnabled: Boolean = false,
    val armedUntilMillis: Long = 0L
) {
    fun isArmedNow(nowMillis: Long = System.currentTimeMillis()): Boolean {
        return accessibilityUiEnabled && armedUntilMillis > nowMillis
    }

    fun remainingArmMinutes(nowMillis: Long = System.currentTimeMillis()): Int {
        if (!isArmedNow(nowMillis)) return 0
        return (((armedUntilMillis - nowMillis) + 59_999L) / 60_000L).toInt()
    }
}

data class DeepControlAuditEntry(
    val timestampMillis: Long,
    val capability: String,
    val target: String,
    val status: String
)

object NousDeepControlGuard {
    private const val PREFS_NAME = "nous_deep_control_guard_v1"
    private const val KEY_POLICY_JSON = "policy_json"
    private const val KEY_AUDIT_JSON = "audit_json"

    val defaultBlockedKeywords = listOf(
        "bank", "wallet", "paypal", "venmo", "cashapp", "zelle",
        "coinbase", "robinhood", "authenticator", "1password", "bitwarden",
        "lastpass", "keepass", "keychain", "chase", "wellsfargo", "bankofamerica",
        "capitalone", "citibank", "usaa", "fidelity", "schwab"
    )

    fun loadPolicy(context: Context): DeepControlPolicy {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_POLICY_JSON, "").orEmpty()
        if (raw.isBlank()) return DeepControlPolicy()
        return runCatching {
            val obj = JSONObject(raw)
            val allowed = mutableListOf<String>()
            val aArr = obj.optJSONArray("allowedPackages") ?: JSONArray()
            for (i in 0 until aArr.length()) {
                val p = aArr.optString(i).trim()
                if (p.isNotEmpty()) allowed.add(p)
            }
            val blocked = mutableListOf<String>()
            val bArr = obj.optJSONArray("blockedPackages") ?: JSONArray()
            for (i in 0 until bArr.length()) {
                val p = bArr.optString(i).trim()
                if (p.isNotEmpty()) blocked.add(p)
            }
            DeepControlPolicy(
                accessibilityUiEnabled = obj.optBoolean("accessibilityUiEnabled", false),
                requirePerActionConfirm = obj.optBoolean("requirePerActionConfirm", true),
                allowedPackages = allowed,
                blockedPackages = if (blocked.isEmpty()) DeepControlPolicy().blockedPackages else blocked,
                scheduledHeartbeatEnabled = obj.optBoolean("scheduledHeartbeatEnabled", false),
                heartbeatIntervalMinutes = obj.optInt("heartbeatIntervalMinutes", 60).coerceIn(15, 720),
                assistantLockScreenAllowed = obj.optBoolean("assistantLockScreenAllowed", false),
                mediaControlEnabled = obj.optBoolean("mediaControlEnabled", false),
                armedUntilMillis = obj.optLong("armedUntilMillis", 0L)
            )
        }.getOrElse { DeepControlPolicy() }
    }

    fun savePolicy(context: Context, policy: DeepControlPolicy) {
        val obj = JSONObject().apply {
            put("accessibilityUiEnabled", policy.accessibilityUiEnabled)
            put("requirePerActionConfirm", policy.requirePerActionConfirm)
            put("allowedPackages", JSONArray(policy.allowedPackages))
            put("blockedPackages", JSONArray(policy.blockedPackages))
            put("scheduledHeartbeatEnabled", policy.scheduledHeartbeatEnabled)
            put("heartbeatIntervalMinutes", policy.heartbeatIntervalMinutes.coerceIn(15, 720))
            put("assistantLockScreenAllowed", policy.assistantLockScreenAllowed)
            put("mediaControlEnabled", policy.mediaControlEnabled)
            put("armedUntilMillis", policy.armedUntilMillis)
        }
        // Persist and reconcile under the coordinator's shared lock. Startup cannot
        // apply an older snapshot after this owner policy has scheduled its work.
        NousBackgroundLifecycleCoordinator.persistPolicyAndReconcile(context, policy) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_POLICY_JSON, obj.toString())
                .commit()
        }
    }

    fun armUiAutomationSession(context: Context, durationMinutes: Int = 15): DeepControlPolicy {
        val current = loadPolicy(context)
        val armed = current.copy(
            accessibilityUiEnabled = true,
            armedUntilMillis = System.currentTimeMillis() + durationMinutes.coerceIn(5, 120) * 60_000L
        )
        savePolicy(context, armed)
        recordAudit(context, "UI_AUTOMATION", "Session armed for ${durationMinutes.coerceIn(5, 120)}m", "ARMED")
        return armed
    }

    fun emergencyDisarmAll(context: Context): DeepControlPolicy {
        val current = loadPolicy(context)
        val disarmed = current.copy(
            accessibilityUiEnabled = false,
            armedUntilMillis = 0L,
            scheduledHeartbeatEnabled = false,
            requirePerActionConfirm = true
        )
        savePolicy(context, disarmed)
        recordAudit(context, "KILL_SWITCH", "All deep automation & background heartbeats halted", "DISARMED")
        return disarmed
    }

    fun isPackagePermitted(policy: DeepControlPolicy, packageName: String): Pair<Boolean, String> {
        val pkg = packageName.trim().lowercase()
        if (pkg.isBlank()) return false to "Unknown foreground package."
        if (pkg == "com.aetherai.app") return true to "NOUS self-package."
        if (policy.blockedPackages.any { it.equals(pkg, ignoreCase = true) }) {
            return false to "Blocked by user safety policy ($packageName)."
        }
        if (defaultBlockedKeywords.any { kw -> pkg.contains(kw) }) {
            return false to "Blocked sensitive financial/credential app ($packageName)."
        }
        if (policy.allowedPackages.isEmpty()) {
            return false to "No external apps are allowlisted for UI automation yet. Add $packageName in Deep Control settings."
        }
        if (policy.allowedPackages.none { it.equals(pkg, ignoreCase = true) }) {
            return false to "Package $packageName is not in your explicit allowlist."
        }
        return true to "Allowed"
    }

    fun sanitizeAuditTarget(raw: String): String {
        return NousSecurityHardening.redactPersonalData(raw)
    }

    fun recordAudit(context: Context, capability: String, target: String, status: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = runCatching { JSONArray(prefs.getString(KEY_AUDIT_JSON, "[]").orEmpty()) }.getOrElse { JSONArray() }
        val updated = JSONArray()
        updated.put(
            JSONObject().apply {
                put("ts", System.currentTimeMillis())
                put("cap", capability.trim().take(48))
                put("target", sanitizeAuditTarget(target))
                put("status", status.trim().take(32))
            }
        )
        for (i in 0 until minOf(existing.length(), 49)) {
            updated.put(existing.getJSONObject(i))
        }
        prefs.edit().putString(KEY_AUDIT_JSON, updated.toString()).apply()
    }

    fun authorizeAndRecord(
        context: Context,
        capability: String,
        target: String,
        requiresArmedSession: Boolean = false,
        targetPackage: String? = null
    ): Pair<Boolean, String> {
        val policy = loadPolicy(context)
        if (requiresArmedSession && !policy.isArmedNow()) {
            val reason = "UI automation session is not currently armed."
            recordAudit(context, capability, target, "DENIED")
            return false to reason
        }
        if (targetPackage != null) {
            val (pkgAllowed, pkgReason) = isPackagePermitted(policy, targetPackage)
            if (!pkgAllowed) {
                recordAudit(context, capability, "$targetPackage ($target)", "BLOCKED")
                return false to pkgReason
            }
        }
        recordAudit(context, capability, target, "ALLOWED")
        return true to "Allowed"
    }

    fun loadAuditLog(context: Context): List<DeepControlAuditEntry> {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_AUDIT_JSON, "[]").orEmpty()
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val out = mutableListOf<DeepControlAuditEntry>()
        val sanitized = JSONArray()
        var changed = false
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val originalTarget = o.optString("target", "")
            val safeTarget = sanitizeAuditTarget(originalTarget)
            if (safeTarget != originalTarget) changed = true
            out.add(
                DeepControlAuditEntry(
                    timestampMillis = o.optLong("ts", 0L),
                    capability = o.optString("cap", ""),
                    target = safeTarget,
                    status = o.optString("status", "")
                )
            )
            sanitized.put(JSONObject(o.toString()).put("target", safeTarget))
        }
        // One-time migration: redact personal data already present in older audit entries.
        if (changed) context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_AUDIT_JSON, sanitized.toString()).apply()
        return out
    }
}
