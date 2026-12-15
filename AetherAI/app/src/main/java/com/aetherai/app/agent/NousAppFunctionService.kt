package com.aetherai.app.agent

import com.aetherai.app.AetherSettingsPreferenceWriteLock

import android.content.Context
import android.os.Build
import androidx.appfunctions.AppFunctionManager
import androidx.appfunctions.AppFunctionSerializable
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.ProviderToolCall
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Invocation requires durable consent and no process- or disk-backed revocation barrier. */
internal fun appFunctionConsentAllowsInvocation(
    persistedConsent: Boolean,
    processDisabled: Boolean,
    durableDisableMarkerExists: Boolean
): Boolean = persistedConsent && !processDisabled && !durableDisableMarkerExists

/** Monotonic request gate: a newer owner choice invalidates every older async completion. */
internal class AppFunctionAvailabilityGeneration {
    private val writerLock = Any()
    private val current = java.util.concurrent.atomic.AtomicLong(0L)
    private val denied = java.util.concurrent.atomic.AtomicBoolean(true)

    fun begin(): Long = beginWithPersistence { }

    /**
     * Starts a new denied generation and performs its initial durable revocation writes
     * under the same writer lock as enable commits. A delayed older fallback can therefore
     * never write a disable marker or clear consent after a newer enable has committed.
     */
    fun beginWithPersistence(persist: () -> Unit): Long = synchronized(writerLock) {
        // Publish denial before the newer generation. Readers use atomics and never wait
        // behind durable writes; all writer-side state and persistence remain serialized.
        denied.set(true)
        val generation = current.incrementAndGet()
        persist()
        generation
    }

    fun isCurrent(generation: Long): Boolean = current.get() == generation

    fun snapshot(): Long = current.get()

    fun isDenied(): Boolean = denied.get()

    /** The durable enable operation and in-process gate transition are one serialized change. */
    fun enableIfCurrent(generation: Long, persist: () -> Boolean): Boolean = synchronized(writerLock) {
        if (current.get() != generation || !persist()) return@synchronized false
        denied.set(false)
        true
    }

    fun denyIfCurrent(generation: Long): Boolean = synchronized(writerLock) {
        if (current.get() != generation) return@synchronized false
        denied.set(true)
        true
    }
}

/** A cold AppFunctions process cannot inherit an Activity's persisted owner session. */
internal class AppFunctionOwnerUiSessionGate {
    @Volatile private var unlockedSessionId: String? = null

    @Synchronized
    fun markUnlocked(sessionId: String) {
        unlockedSessionId = sessionId.takeIf { it.matches(Regex("^[0-9a-fA-F-]{36}$")) }
    }

    @Synchronized
    fun clear() {
        unlockedSessionId = null
    }

    fun allows(sessionId: String): Boolean =
        sessionId.isNotBlank() && unlockedSessionId == sessionId
}

/** A deliberately small, public-only search result suitable for an external assistant. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class NousPublicSearchResult(
    /** The original public search query. */
    val query: String,
    /** The title of the primary public source. */
    val title: String,
    /** HTTPS URL of the primary public source. */
    val sourceUrl: String,
    /** Bounded summary of public source material. */
    val summary: String,
    /** Bounded JSON array of citation objects; not a claim of independent verification. */
    val citationsJson: String,
    /** Whether retrieval completed successfully. */
    val succeeded: Boolean,
    /** A safe, non-sensitive status message. */
    val status: String
)

/** A bounded preview of a public HTTPS page. */
@AppFunctionSerializable(isDescribedByKDoc = true)
data class NousPublicSourcePreview(
    /** The final HTTPS URL after safe retrieval. */
    val finalUrl: String,
    /** Public page title. */
    val title: String,
    /** Bounded text excerpt. */
    val excerpt: String,
    /** SHA-256 digest of the UTF-8 bytes of the returned excerpt, not the full HTTP response. */
    val contentSha256: String,
    /** Whether retrieval completed successfully. */
    val succeeded: Boolean,
    /** A safe, non-sensitive status message. */
    val status: String
)

/**
 * Process bridge to the app-owned tool runtime. The runtime is created lazily for a cold
 * AppFunctions process and is replaced with the Activity's shared guest-session instance when
 * the owner UI starts. Guest sessions are never persisted.
 */
internal object NousAppFunctionRuntimeBridge {
    private const val PREFS = "aether_settings"
    const val PREF_ENABLED = "android_assistant_bridge_enabled"
    private const val FUNCTION_LIST_ID = "com.aetherai.app.agent.BaseNousAppFunctionService#listAvailableResearchFunctions"
    private const val FUNCTION_SEARCH_ID = "com.aetherai.app.agent.BaseNousAppFunctionService#searchPublicWeb"
    private const val FUNCTION_PREVIEW_ID = "com.aetherai.app.agent.BaseNousAppFunctionService#previewPublicSource"

    @Volatile private var runtime: NousAgentToolRuntime? = null
    @Volatile private var guestSessions: GuestSessionManager? = null
    private val availabilityMutex = Mutex()
    private val availabilityRequests = AppFunctionAvailabilityGeneration()
    private val ownerUiSessionGate = AppFunctionOwnerUiSessionGate()

    fun markOwnerUiUnlocked(sessionId: String) = ownerUiSessionGate.markUnlocked(sessionId)

    fun clearOwnerUiAuthorization() = ownerUiSessionGate.clear()

    fun currentAvailabilityGeneration(): Long = availabilityRequests.snapshot()

    @Synchronized
    fun install(value: NousAgentToolRuntime, guestSessionManager: GuestSessionManager) {
        runtime = value
        guestSessions = guestSessionManager
    }

    @Synchronized
    fun getOrCreate(context: Context): NousAgentToolRuntime {
        runtime?.let { return it }
        val guest = guestSessions ?: GuestSessionManager { android.os.SystemClock.elapsedRealtime() }
            .also { guestSessions = it }
        return NousAgentToolRuntime.create(context.applicationContext, guest).also { runtime = it }
    }

    private fun disabledMarker(context: Context) =
        java.io.File(context.applicationContext.noBackupFilesDir, "nous_appfunctions_disabled_v1")

    private fun persistDisabledMarker(context: Context): Boolean = runCatching {
        val marker = disabledMarker(context)
        // Existence alone means disabled; a crash during the write cannot create an enabled state.
        java.io.FileOutputStream(marker).use { stream ->
            stream.write("DISABLED".toByteArray(Charsets.US_ASCII))
            stream.fd.sync()
        }
        marker.exists()
    }.getOrDefault(false)

    private fun clearDisabledMarker(context: Context): Boolean = runCatching {
        val marker = disabledMarker(context)
        !marker.exists() || marker.delete()
    }.getOrDefault(false)

    /** Saved owner intent for the Settings control; deliberately independent of process authorization. */
    fun isRequestedEnabled(context: Context): Boolean {
        val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return preferences.getBoolean(PREF_ENABLED, false) && !disabledMarker(context).exists()
    }

    /** Invocation remains denied until this process completes owner authorization and enablement. */
    fun isEnabled(context: Context): Boolean = appFunctionConsentAllowsInvocation(
        persistedConsent = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(PREF_ENABLED, false),
        processDisabled = availabilityRequests.isDenied(),
        durableDisableMarkerExists = disabledMarker(context).exists()
    )

    private fun commitAssistantConsent(
        preferences: android.content.SharedPreferences,
        enabled: Boolean
    ): Boolean = synchronized(AetherSettingsPreferenceWriteLock.monitor) {
        preferences.edit().putBoolean(PREF_ENABLED, enabled).commit()
    }

    suspend fun beginAvailabilityRequest(context: Context, enabled: Boolean): Long? {
        val preferences = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        // Serialize the generation transition, durable revocation marker, and consent clear
        // with enable commits. This prevents a delayed stale fallback from undoing a retry.
        // All disk work stays on IO and outside the UI thread.
        return withContext(Dispatchers.IO) {
            availabilityRequests.beginWithPersistence {
                persistDisabledMarker(context)
                if (!enabled) {
                    commitAssistantConsent(preferences, false)
                }
            }
        }
    }

    @Synchronized
    fun isCurrentAvailabilityRequest(generation: Long): Boolean =
        availabilityRequests.isCurrent(generation)

    /**
     * Serializes Android registration changes. A newer generation supersedes any older
     * completion; only the current successful enable may lift the in-process fail-closed guard.
     */
    suspend fun applyFunctionAvailability(
        context: Context,
        enabled: Boolean,
        generation: Long
    ): Boolean = availabilityMutex.withLock {
        if (!isCurrentAvailabilityRequest(generation)) return@withLock false
        if (Build.VERSION.SDK_INT < 36) return@withLock false
        val appContext = context.applicationContext
        val preferences = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val manager = try {
            AppFunctionManager.getInstance(appContext)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        if (manager == null) {
            if (isCurrentAvailabilityRequest(generation)) {
                withContext(Dispatchers.IO) {
                    persistDisabledMarker(appContext)
                    commitAssistantConsent(preferences, false)
                }
                availabilityRequests.denyIfCurrent(generation)
            }
            return@withLock false
        }
        val state = if (enabled) AppFunctionManager.APP_FUNCTION_STATE_ENABLED
            else AppFunctionManager.APP_FUNCTION_STATE_DISABLED
        try {
            val markerReady = withContext(Dispatchers.IO) {
                disabledMarker(appContext).exists() || persistDisabledMarker(appContext)
            }
            if (!markerReady) {
                withContext(Dispatchers.IO) { commitAssistantConsent(preferences, false) }
                availabilityRequests.denyIfCurrent(generation)
                disableAllFunctions(manager)
                return@withLock false
            }
            for (functionId in listOf(FUNCTION_LIST_ID, FUNCTION_SEARCH_ID, FUNCTION_PREVIEW_ID)) {
                if (!isCurrentAvailabilityRequest(generation)) return@withLock false
                manager.setAppFunctionEnabled(functionId, state)
            }
            if (!isCurrentAvailabilityRequest(generation)) return@withLock false
            if (enabled) {
                if (!persistEnableIfCurrent(appContext, preferences, generation)) {
                    if (isCurrentAvailabilityRequest(generation)) {
                        withContext(Dispatchers.IO) {
                            persistDisabledMarker(appContext)
                            commitAssistantConsent(preferences, false)
                        }
                        disableAllFunctions(manager)
                    }
                    return@withLock false
                }
                true
            } else {
                val (consentCleared, markerPresent) = withContext(Dispatchers.IO) {
                    val cleared = commitAssistantConsent(preferences, false)
                    val present = disabledMarker(appContext).exists() || persistDisabledMarker(appContext)
                    cleared to present
                }
                availabilityRequests.denyIfCurrent(generation)
                consentCleared && markerPresent
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            if (isCurrentAvailabilityRequest(generation)) {
                withContext(Dispatchers.IO) {
                    persistDisabledMarker(appContext)
                    commitAssistantConsent(preferences, false)
                }
                availabilityRequests.denyIfCurrent(generation)
                disableAllFunctions(manager)
            }
            false
        }
    }

    private suspend fun persistEnableIfCurrent(
        context: Context,
        preferences: android.content.SharedPreferences,
        generation: Long
    ): Boolean = withContext(Dispatchers.IO) {
        availabilityRequests.enableIfCurrent(generation) {
            val committed = commitAssistantConsent(preferences, true)
            if (!committed) {
                false
            } else if (!clearDisabledMarker(context)) {
                commitAssistantConsent(preferences, false)
                false
            } else {
                true
            }
        }
    }

    private suspend fun disableAllFunctions(manager: AppFunctionManager) {
        for (functionId in listOf(FUNCTION_LIST_ID, FUNCTION_SEARCH_ID, FUNCTION_PREVIEW_ID)) {
            try {
                manager.setAppFunctionEnabled(functionId, AppFunctionManager.APP_FUNCTION_STATE_DISABLED)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Consent is already false; continue best-effort metadata cleanup.
            }
        }
    }

    fun authorizedRuntime(
        context: Context,
        expectedAvailabilityGeneration: Long? = null
    ): Pair<NousAgentToolRuntime, String>? {
        if (Build.VERSION.SDK_INT < 36 || !isEnabled(context)) return null
        if (expectedAvailabilityGeneration != null &&
            !availabilityRequests.isCurrent(expectedAvailabilityGeneration)
        ) return null
        val activeRuntime = getOrCreate(context.applicationContext)
        val owner = OwnerAccessController.currentOwnerSessionId(context.applicationContext)
        if (owner.isBlank() ||
            !OwnerAccessController.isOwnerSessionActive(context.applicationContext) ||
            !ownerUiSessionGate.allows(owner) ||
            activeRuntime.currentOwnerSessionId() != owner
        ) return null
        val guestDecision = guestSessions?.authorize(GuestOperation.EXECUTE_AGENT_TOOL)?.decision
        if (guestDecision != null && guestDecision != GuestDecision.NO_ACTIVE_SESSION) return null
        val allowlist = setOf("nous.web_search", "nous.fetch_source_preview")
        val executable = allowlist.filterTo(mutableSetOf()) { activeRuntime.registry.isExecutableForOwner(it, owner) }
        val eligible = NousAppFunctionExposurePolicy.eligibleTools(
            tools = activeRuntime.registry.listTools(),
            explicitlyAllowlistedNames = allowlist,
            executableToolNames = executable,
            sdkInt = Build.VERSION.SDK_INT,
            ownerUnlocked = true,
            guestMode = false,
            featureEnabled = true
        ).map { it.name }.toSet()
        if (!eligible.containsAll(allowlist)) return null
        if (expectedAvailabilityGeneration != null &&
            !availabilityRequests.isCurrent(expectedAvailabilityGeneration)
        ) return null
        return activeRuntime to owner
    }
}

internal object NousAppFunctionInputPolicy {
    fun normalizeQuery(raw: String?): String? =
        raw?.trim()?.takeIf { it.length in 3..500 && it.none(Char::isISOControl) }

    fun normalizePublicHttpsUrl(raw: String?): String? {
        val value = raw?.trim()?.takeIf { it.length in 9..2_048 && it.none(Char::isWhitespace) } ?: return null
        val parsed = runCatching { java.net.URI(value) }.getOrNull() ?: return null
        if (!parsed.scheme.equals("https", ignoreCase = true) ||
            parsed.host.isNullOrBlank() ||
            parsed.rawUserInfo != null ||
            parsed.port !in setOf(-1, 443)
        ) return null
        return parsed.toASCIIString()
    }
}

