package com.aetherai.app.data

import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.SecureKeyVault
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

internal enum class DeepControlUiAction {
    CLICK,
    TYPE,
    SCROLL,
    SEQUENCE,
    GLOBAL_NAV
}

/** Shared confirmation policy for every accessibility action that can change device UI state. */
internal object DeepControlActionConfirmationPolicy {
    fun requiresOwnerConfirmation(policy: DeepControlPolicy, action: DeepControlUiAction): Boolean =
        when (action) {
            DeepControlUiAction.CLICK,
            DeepControlUiAction.TYPE,
            DeepControlUiAction.SCROLL,
            DeepControlUiAction.SEQUENCE,
            DeepControlUiAction.GLOBAL_NAV -> policy.requirePerActionConfirm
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
    private const val KEY_RECONCILIATION_PENDING = "scheduler_reconciliation_pending"
    private const val KEY_RECONCILIATION_GENERATION = "scheduler_reconciliation_generation"
    // SharedPreferences has no compare-and-set; serialize generation checks and commits.
    private val reconciliationLock = Any()
    @Volatile private var confirmedPolicySnapshot: DeepControlPolicy? = null
    @Volatile internal var policyCommitForTests: ((SharedPreferences.Editor) -> Boolean)? = null
    @Volatile internal var auditCommitForTests: ((SharedPreferences.Editor) -> Boolean)? = null

    private fun commitPolicy(editor: SharedPreferences.Editor): Boolean =
        policyCommitForTests?.invoke(editor) ?: editor.commit()

    private fun restorePreferenceValue(
        editor: SharedPreferences.Editor,
        key: String,
        value: Any?
    ) {
        when (value) {
            null -> editor.remove(key)
            is String -> editor.putString(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Int -> editor.putInt(key, value)
            is Long -> editor.putLong(key, value)
            is Float -> editor.putFloat(key, value)
            is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            else -> editor.remove(key)
        }
    }

    private fun restorePolicyPreferenceCache(
        prefs: SharedPreferences,
        policyPresent: Boolean,
        policyJson: Any?,
        generationPresent: Boolean,
        generation: Long,
        pendingPresent: Boolean,
        pending: Boolean
    ) {
        val rollback = prefs.edit()
        if (policyPresent) restorePreferenceValue(rollback, KEY_POLICY_JSON, policyJson) else rollback.remove(KEY_POLICY_JSON)
        if (generationPresent) rollback.putLong(KEY_RECONCILIATION_GENERATION, generation) else rollback.remove(KEY_RECONCILIATION_GENERATION)
        if (pendingPresent) rollback.putBoolean(KEY_RECONCILIATION_PENDING, pending) else rollback.remove(KEY_RECONCILIATION_PENDING)
        // SharedPreferences updates its memory map before disk I/O; the cache rollback
        // is required even if the device is still unable to commit the corrective write.
        runCatching { rollback.commit() }
    }

    internal fun resetPolicySnapshotForTests() {
        synchronized(reconciliationLock) {
            confirmedPolicySnapshot = null
            policyCommitForTests = null
            auditCommitForTests = null
        }
    }

    /** Refresh the confirmed snapshot after a successful backup/restore transaction. */
    fun reloadConfirmedPolicyFromStorage(context: Context): DeepControlPolicy =
        SecureKeyVault.withSystemRestoreLock {
            synchronized(reconciliationLock) {
                confirmedPolicySnapshot = null
                loadPolicy(context)
            }
        }

    val defaultBlockedKeywords = listOf(
        "bank", "wallet", "paypal", "venmo", "cashapp", "zelle",
        "coinbase", "robinhood", "authenticator", "1password", "bitwarden",
        "lastpass", "keepass", "keychain", "chase", "wellsfargo", "bankofamerica",
        "capitalone", "citibank", "usaa", "fidelity", "schwab"
    )

    fun loadPolicy(context: Context): DeepControlPolicy = SecureKeyVault.withSystemRestoreLock {
        synchronized(reconciliationLock) {
        // A partially imported policy is not authoritative until the restore journal is
        // committed or rolled back. Fail closed without caching that temporary state.
        if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) {
            return@synchronized DeepControlPolicy()
        }
        confirmedPolicySnapshot?.let { return@synchronized it }
        val policyPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Restored/legacy preferences can contain a primitive of the wrong type. Never let
        // SharedPreferences.getString throw out of a policy read; wrong types fail closed.
        val raw = (policyPrefs.all[KEY_POLICY_JSON] as? String).orEmpty()
        val parsed = if (raw.isBlank()) {
            DeepControlPolicy()
        } else {
            runCatching {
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
        confirmedPolicySnapshot = parsed
        parsed
        }
    }

    private fun serializePolicy(policy: DeepControlPolicy): String = JSONObject().apply {
        put("accessibilityUiEnabled", policy.accessibilityUiEnabled)
        put("requirePerActionConfirm", policy.requirePerActionConfirm)
        put("allowedPackages", JSONArray(policy.allowedPackages))
        put("blockedPackages", JSONArray(policy.blockedPackages))
        put("scheduledHeartbeatEnabled", policy.scheduledHeartbeatEnabled)
        put("heartbeatIntervalMinutes", policy.heartbeatIntervalMinutes.coerceIn(15, 720))
        put("assistantLockScreenAllowed", policy.assistantLockScreenAllowed)
        put("mediaControlEnabled", policy.mediaControlEnabled)
        put("armedUntilMillis", policy.armedUntilMillis)
    }.toString()

    /** Persist policy and a crash-recoverable scheduler handoff in one preferences commit. */
    internal fun persistPolicyForReconciliation(context: Context, policy: DeepControlPolicy): Long? =
        SecureKeyVault.withSystemRestoreLock {
        NousBackgroundLifecycleCoordinator.withPolicySyncLock {
            synchronized(reconciliationLock) {
            if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) return@synchronized null
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!repairReconciliationMarkerTypesLocked(prefs)) return@synchronized null
            // Seed the last confirmed snapshot before a failed editor can expose rejected values.
            loadPolicy(context)
            val previousPolicyPresent = prefs.contains(KEY_POLICY_JSON)
            val previousPolicyJson = prefs.all[KEY_POLICY_JSON]
            val previousGenerationPresent = prefs.contains(KEY_RECONCILIATION_GENERATION)
            val previousGeneration = prefs.getLong(KEY_RECONCILIATION_GENERATION, 0L)
            val previousPendingPresent = prefs.contains(KEY_RECONCILIATION_PENDING)
            val previousPending = prefs.all[KEY_RECONCILIATION_PENDING] as? Boolean ?: true
            val generation = if (previousGeneration == Long.MAX_VALUE) 1L else previousGeneration + 1L
            val committed = commitPolicy(
                prefs.edit()
                    .putString(KEY_POLICY_JSON, serializePolicy(policy))
                    .putLong(KEY_RECONCILIATION_GENERATION, generation)
                    .putBoolean(KEY_RECONCILIATION_PENDING, true)
            )
            if (committed) {
                confirmedPolicySnapshot = policy
                generation
            } else {
                // A failed SharedPreferences commit still changes its in-memory map. Restore
                // every policy/handoff key before any audit or unrelated preference write can
                // accidentally flush the rejected policy to disk.
                restorePolicyPreferenceCache(
                    prefs,
                    previousPolicyPresent, previousPolicyJson,
                    previousGenerationPresent, previousGeneration,
                    previousPendingPresent, previousPending
                )
                null
            }
        }
        }
    }

    /**
     * Repair malformed device-local scheduler markers written by older restore builds.
     * These keys are not portable backup state; a malformed pending flag is treated as
     * pending so startup will reconcile the currently confirmed policy instead of silently
     * assuming the scheduler is already synchronized.
     */
    private fun repairReconciliationMarkerTypesLocked(prefs: SharedPreferences): Boolean {
        val values = prefs.all
        val generationValue = values[KEY_RECONCILIATION_GENERATION]
        val pendingValue = values[KEY_RECONCILIATION_PENDING]
        val needsGenerationRepair = generationValue != null && generationValue !is Long
        val needsPendingRepair = pendingValue != null && pendingValue !is Boolean
        if (!needsGenerationRepair && !needsPendingRepair) return true

        val editor = prefs.edit()
        if (needsGenerationRepair) editor.putLong(KEY_RECONCILIATION_GENERATION, 0L)
        if (needsPendingRepair) editor.putBoolean(KEY_RECONCILIATION_PENDING, true)
        // Do not let a failed commit leave repaired types in the in-memory map: a later
        // fast-path call must not mistake an unpersisted repair for a durable one.
        if (commitPolicy(editor)) return true
        val rollback = prefs.edit()
        if (needsGenerationRepair) restorePreferenceValue(rollback, KEY_RECONCILIATION_GENERATION, generationValue)
        if (needsPendingRepair) restorePreferenceValue(rollback, KEY_RECONCILIATION_PENDING, pendingValue)
        runCatching { rollback.commit() }
        return false
    }

    internal fun ensureReconciliationMarkerTypes(context: Context): Boolean =
        SecureKeyVault.withSystemRestoreLock {
            if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) return@withSystemRestoreLock false
            NousBackgroundLifecycleCoordinator.withPolicySyncLock {
                synchronized(reconciliationLock) {
                    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    repairReconciliationMarkerTypesLocked(prefs)
                }
            }
        }

    internal fun reconciliationGeneration(context: Context): Long = synchronized(reconciliationLock) {
        (context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).all[KEY_RECONCILIATION_GENERATION] as? Long)
            ?: 0L
    }

    fun isReconciliationPending(context: Context): Boolean = synchronized(reconciliationLock) {
        (context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).all[KEY_RECONCILIATION_PENDING] as? Boolean)
            ?: true
    }

    /** A stale reconciliation may never clear a newer policy's pending marker. */
    internal fun markReconciliationComplete(context: Context, generation: Long): Boolean {
        synchronized(reconciliationLock) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if ((prefs.all[KEY_RECONCILIATION_GENERATION] as? Long ?: 0L) != generation) return false
            val previousPendingPresent = prefs.contains(KEY_RECONCILIATION_PENDING)
            val previousPending = prefs.all[KEY_RECONCILIATION_PENDING] as? Boolean ?: return false
            val committed = commitPolicy(prefs.edit().putBoolean(KEY_RECONCILIATION_PENDING, false))
            if (!committed) {
                restorePolicyPreferenceCache(
                    prefs,
                    prefs.contains(KEY_POLICY_JSON), prefs.all[KEY_POLICY_JSON],
                    prefs.contains(KEY_RECONCILIATION_GENERATION), prefs.all[KEY_RECONCILIATION_GENERATION] as? Long ?: 0L,
                    previousPendingPresent, previousPending
                )
            }
            return committed
        }
    }

    fun savePolicy(
        context: Context,
        policy: DeepControlPolicy,
        onReconciled: ((Boolean) -> Unit)? = null
    ): Boolean = SecureKeyVault.withSystemRestoreLock {
        val generation = persistPolicyForReconciliation(context, policy) ?: return@withSystemRestoreLock false
        // The marker survives process death between the preferences commit and WorkManager enqueue.
        // Keep the restore lock through the enqueue so a concurrent restore cannot replace policy
        // between its durable commit and the scheduler handoff.
        NousBackgroundLifecycleCoordinator.reconcileAsync(context, policy, generation, onReconciled)
        true
    }

    fun armUiAutomationSession(
        context: Context,
        durationMinutes: Int = 15,
        onReconciled: ((Boolean) -> Unit)? = null
    ): DeepControlPolicy? {
        val current = loadPolicy(context)
        val armed = current.copy(
            accessibilityUiEnabled = true,
            armedUntilMillis = System.currentTimeMillis() + durationMinutes.coerceIn(5, 120) * 60_000L
        )
        if (!savePolicy(context, armed, onReconciled)) return null
        recordAudit(context, "UI_AUTOMATION", "Session armed for ${durationMinutes.coerceIn(5, 120)}m", "ARMED_POLICY_SAVED")
        return armed
    }

    fun emergencyDisarmAll(
        context: Context,
        onReconciled: ((Boolean) -> Unit)? = null
    ): DeepControlPolicy? {
        val current = loadPolicy(context)
        val disarmed = current.copy(
            accessibilityUiEnabled = false,
            armedUntilMillis = 0L,
            scheduledHeartbeatEnabled = false,
            requirePerActionConfirm = true
        )
        if (!savePolicy(context, disarmed, onReconciled)) return null
        recordAudit(context, "KILL_SWITCH", "All deep automation & background heartbeats halted", "DISARM_POLICY_SAVED")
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

    /**
     * Append an audit event with a checked disk commit. Authorization-sensitive callers must
     * not treat an in-memory SharedPreferences update as a durable security record.
     */
    fun recordAudit(context: Context, capability: String, target: String, status: String): Boolean =
        synchronized(reconciliationLock) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = runCatching {
                JSONArray(prefs.getString(KEY_AUDIT_JSON, "[]").orEmpty())
            }.getOrElse {
                // Preserve unreadable audit history; never replace it with an empty log.
                return@synchronized false
            }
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
                // A syntactically valid array may still contain nulls or primitive entries.
                // Preserve that unreadable history and fail closed rather than throwing or
                // silently discarding evidence during an authorization write.
                val entry = existing.optJSONObject(i) ?: return@synchronized false
                updated.put(entry)
            }
            val previousAuditPresent = prefs.contains(KEY_AUDIT_JSON)
            val previousAuditValue = prefs.all[KEY_AUDIT_JSON]
            val editor = prefs.edit().putString(KEY_AUDIT_JSON, updated.toString())
            val committed = runCatching { auditCommitForTests?.invoke(editor) ?: editor.commit() }.getOrDefault(false)
            if (!committed) {
                // Authorization is denied on a failed commit. Restore the exact prior cached
                // value too, or the visible ALLOWED candidate could be flushed by a later write.
                val rollback = prefs.edit()
                if (previousAuditPresent) restorePreferenceValue(rollback, KEY_AUDIT_JSON, previousAuditValue)
                else rollback.remove(KEY_AUDIT_JSON)
                runCatching { rollback.commit() }
            }
            committed
        }

    fun authorizeAndRecord(
        context: Context,
        capability: String,
        target: String,
        requiresArmedSession: Boolean = false,
        targetPackage: String? = null
    ): Pair<Boolean, String> = SecureKeyVault.withSystemRestoreLock {
        if (SecureKeyVault.hasUnresolvedSystemRestoreRollback(context)) {
            return@withSystemRestoreLock false to "An interrupted system restore is unresolved; the action was blocked."
        }
        val policy = loadPolicy(context)
        if (requiresArmedSession && !policy.isArmedNow()) {
            val reason = "UI automation session is not currently armed."
            recordAudit(context, capability, target, "DENIED")
            return@withSystemRestoreLock false to reason
        }
        if (targetPackage != null) {
            val (pkgAllowed, pkgReason) = isPackagePermitted(policy, targetPackage)
            if (!pkgAllowed) {
                recordAudit(context, capability, "$targetPackage ($target)", "BLOCKED")
                return@withSystemRestoreLock false to pkgReason
            }
        }
        if (!recordAudit(context, capability, target, "ALLOWED")) {
            return@withSystemRestoreLock false to "The security audit could not be durably persisted; the action was blocked."
        }
        true to "Allowed"
    }

    fun loadAuditLog(context: Context): List<DeepControlAuditEntry> =
        synchronized(reconciliationLock) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_AUDIT_JSON, "[]").orEmpty()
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
            // Serialize the legacy redaction migration with recordAudit. Otherwise an ALLOWED
            // event committed after this read could be overwritten by this older sanitized copy.
            if (changed) {
                val committed = runCatching {
                    prefs.edit().putString(KEY_AUDIT_JSON, sanitized.toString()).commit()
                }.getOrDefault(false)
                if (!committed) {
                    // SharedPreferences can retain a failed candidate in its process cache.
                    // Restore the prior confirmed JSON so a later unrelated write cannot publish it.
                    runCatching { prefs.edit().putString(KEY_AUDIT_JSON, raw).commit() }
                }
            }
            out
        }
}
