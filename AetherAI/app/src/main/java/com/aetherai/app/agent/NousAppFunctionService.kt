package com.aetherai.app.agent

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionManager
import androidx.appfunctions.AppFunctionSerializable
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.ProviderToolCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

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
    /** SHA-256 digest of the retrieved content. */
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

    @Volatile private var runtime: NousAgentToolRuntime? = null
    @Volatile private var guestSessions: GuestSessionManager? = null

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

    fun isEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(PREF_ENABLED, false)

    suspend fun applyFunctionAvailability(context: Context, enabled: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < 36) return false
        val manager = AppFunctionManager.getInstance(context.applicationContext) ?: return false
        val state = if (enabled) AppFunctionManager.APP_FUNCTION_STATE_ENABLED
            else AppFunctionManager.APP_FUNCTION_STATE_DISABLED
        return runCatching {
            manager.setAppFunctionEnabled(
                NousAppFunctionServiceIds.SEARCH_PUBLIC_WEB_ID,
                state
            )
            manager.setAppFunctionEnabled(
                NousAppFunctionServiceIds.PREVIEW_PUBLIC_SOURCE_ID,
                state
            )
        }.isSuccess
    }

    fun authorizedRuntime(context: Context): Pair<NousAgentToolRuntime, String>? {
        if (Build.VERSION.SDK_INT < 36 || !isEnabled(context)) return null
        val activeRuntime = getOrCreate(context.applicationContext)
        val owner = OwnerAccessController.currentOwnerSessionId(context.applicationContext)
        if (owner.isBlank() || activeRuntime.currentOwnerSessionId() != owner) return null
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

@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "NousAppFunctionService",
    appFunctionXmlFileName = "nous_app_functions"
)
abstract class NousAppFunctionService : AppFunctionService() {

    /**
     * Search public web sources for a question and return bounded excerpts and citations.
     *
     * This function uses NOUS's existing free public web-search tool. Retrieval is not independent
     * fact verification. Private chat, notes, credentials and account data are never included.
     *
     * @param query The public research question, between 3 and 500 characters.
     * @return Bounded public search context and source citations.
     */
    @AppFunctionDeclaration(isEnabled = false, isDescribedByKDoc = true)
    suspend fun searchPublicWeb(query: String): NousPublicSearchResult = withContext(Dispatchers.IO) {
        val normalized = NousAppFunctionInputPolicy.normalizeQuery(query)
        if (normalized == null) {
            return@withContext NousPublicSearchResult(
                query.trim().take(500), "", "", "", "[]", false,
                "Query must contain between 3 and 500 characters and no control characters."
            )
        }
        val (runtime, owner) = NousAppFunctionRuntimeBridge.authorizedRuntime(this@NousAppFunctionService.applicationContext)
            ?: return@withContext NousPublicSearchResult(
                normalized, "", "", "", "[]", false,
                "NOUS external assistant access is disabled or an unlocked owner session is unavailable."
            )
        val call = ProviderToolCall(
            id = "appfn-search",
            name = "nous.web_search",
            argumentsJson = JSONObject().put("query", normalized).toString()
        )
        val result = runtime.executeReadOnlyCall(
            call, owner, "Owner-authorized external assistant request: search public web for: $normalized"
        )
        val citations = runCatching { JSONObject.wrap(result.output["citations"] ?: emptyList<Any>()).toString() }
            .getOrDefault("[]").take(8_000)
        NousPublicSearchResult(
            query = normalized,
            title = (result.output["title"] as? String).orEmpty().take(300),
            sourceUrl = (result.output["sourceUrl"] as? String).orEmpty().take(2_000),
            summary = (result.output["summary"] as? String).orEmpty().take(6_000),
            citationsJson = citations,
            succeeded = result.status == AgentToolResultStatus.SUCCEEDED,
            status = result.message.take(500)
        )
    }

    /**
     * Retrieve a bounded text-only preview from a public HTTPS URL.
     *
     * NOUS applies its existing private-network, redirect and response-size protections. This
     * function does not retrieve local files or private account content.
     *
     * @param url A public HTTPS URL, no more than 2048 characters.
     * @return A bounded page preview and content digest.
     */
    @AppFunctionDeclaration(isEnabled = false, isDescribedByKDoc = true)
    suspend fun previewPublicSource(url: String): NousPublicSourcePreview = withContext(Dispatchers.IO) {
        val normalized = NousAppFunctionInputPolicy.normalizePublicHttpsUrl(url)
        if (normalized == null) {
            return@withContext NousPublicSourcePreview("", "", "", "", false, "A valid public HTTPS URL without embedded credentials is required.")
        }
        val (runtime, owner) = NousAppFunctionRuntimeBridge.authorizedRuntime(this@NousAppFunctionService.applicationContext)
            ?: return@withContext NousPublicSourcePreview(
                "", "", "", "", false,
                "NOUS external assistant access is disabled or an unlocked owner session is unavailable."
            )
        val call = ProviderToolCall(
            id = "appfn-preview",
            name = "nous.fetch_source_preview",
            argumentsJson = JSONObject().put("url", normalized).toString()
        )
        val result = runtime.executeReadOnlyCall(
            call, owner, "Owner-authorized external assistant request: preview public source $normalized"
        )
        NousPublicSourcePreview(
            finalUrl = (result.output["finalUrl"] as? String).orEmpty().take(2_048),
            title = (result.output["title"] as? String).orEmpty().take(300),
            excerpt = (result.output["excerpt"] as? String).orEmpty().take(6_000),
            contentSha256 = (result.output["contentSha256"] as? String).orEmpty().take(64),
            succeeded = result.status == AgentToolResultStatus.SUCCEEDED,
            status = result.message.take(500)
        )
    }
}
