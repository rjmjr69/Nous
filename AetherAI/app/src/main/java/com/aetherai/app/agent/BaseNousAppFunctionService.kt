package com.aetherai.app.agent

import android.content.Context
import android.os.Build
import android.os.SystemClock
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.ProviderToolCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Android MCP surface for NOUS. Every method rechecks the owner session and the
 * app's default-off integration switch immediately before dispatch.
 *
 * Only public, free, read-only research tools are exposed. This service never
 * exposes credentials, private notes, conversations, contacts, or write actions.
 */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "NousAppFunctionService",
    appFunctionXmlFileName = "nous_app_functions"
)
abstract class BaseNousAppFunctionService : AppFunctionService() {
    private val guestSessionManager by lazy {
        GuestSessionManager { SystemClock.elapsedRealtime() }
    }

    private val runtime by lazy {
        NousAgentToolRuntime.create(applicationContext, guestSessionManager)
    }

    /**
     * Returns the public, read-only NOUS capabilities currently available to an
     * authorized connected assistant. This reveals no owner data or account state.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun listAvailableResearchFunctions(): String = withContext(Dispatchers.IO) {
        val ownerSessionId = authorizedOwnerSession() ?: return@withContext disabledResponse()
        val eligible = eligibleTools(ownerSessionId)
        JSONArray().apply {
            eligible.forEach { tool ->
                put(JSONObject().apply {
                    put("name", tool.name)
                    put("description", tool.description)
                    put("risk", "READ_ONLY")
                    put("cost", "FREE")
                })
            }
        }.toString()
    }

    /**
     * Searches public web sources for the supplied question or topic. The result
     * includes bounded excerpts and citations; retrieval is not fact verification.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun searchPublicWeb(query: String): String = withContext(Dispatchers.IO) {
        val normalized = query.trim()
        if (normalized.isBlank() || normalized.length > MAX_QUERY_CHARS) {
            return@withContext errorResponse("Query must contain 1 to $MAX_QUERY_CHARS characters.")
        }
        val ownerSessionId = authorizedOwnerSession() ?: return@withContext disabledResponse()
        if (!isAuthorizedForTool(ownerSessionId, WEB_SEARCH_TOOL)) {
            return@withContext disabledResponse()
        }
        val result = runtime.executeReadOnlyCall(
            call = ProviderToolCall(
                id = UUID.randomUUID().toString(),
                name = WEB_SEARCH_TOOL,
                argumentsJson = JSONObject().put("query", normalized).toString()
            ),
            expectedOwnerSessionId = ownerSessionId,
            trustedUserIntent = "The owner requested public web research through an enabled Android connected assistant: ${normalized.take(400)}"
        )
        if (authorizedOwnerSession() != ownerSessionId) return@withContext disabledResponse()
        if (result.status != AgentToolResultStatus.SUCCEEDED) {
            return@withContext errorResponse(result.message)
        }
        boundedJson(result.output, "Public search completed. Retrieval is not independent fact verification.")
    }

    /**
     * Retrieves a bounded text-only preview of a public HTTPS source URL.
     * Private-network destinations and unsafe redirects are rejected by NOUS.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun previewPublicSource(url: String): String = withContext(Dispatchers.IO) {
        val normalized = url.trim()
        if (normalized.isBlank() || normalized.length > MAX_URL_CHARS ||
            !normalized.startsWith("https://", ignoreCase = true)) {
            return@withContext errorResponse("Only a valid HTTPS public source URL is accepted.")
        }
        val ownerSessionId = authorizedOwnerSession() ?: return@withContext disabledResponse()
        if (!isAuthorizedForTool(ownerSessionId, SOURCE_PREVIEW_TOOL)) {
            return@withContext disabledResponse()
        }
        val result = runtime.executeReadOnlyCall(
            call = ProviderToolCall(
                id = UUID.randomUUID().toString(),
                name = SOURCE_PREVIEW_TOOL,
                argumentsJson = JSONObject().put("url", normalized).toString()
            ),
            expectedOwnerSessionId = ownerSessionId,
            trustedUserIntent = "The owner requested a bounded public HTTPS source preview through an enabled Android connected assistant."
        )
        if (authorizedOwnerSession() != ownerSessionId) return@withContext disabledResponse()
        if (result.status != AgentToolResultStatus.SUCCEEDED) {
            return@withContext errorResponse(result.message)
        }
        boundedJson(result.output, "Public source preview retrieved; factual accuracy is not independently verified.")
    }

    private fun authorizedOwnerSession(): String? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.BAKLAVA) return null
        val prefs = getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(ENABLED_PREF_KEY, false)) return null
        if (!OwnerAccessController.isOwnerSessionActive(applicationContext)) return null
        return OwnerAccessController.currentOwnerSessionId(applicationContext).takeIf { it.isNotBlank() }
    }

    private fun isAuthorizedForTool(ownerSessionId: String, toolName: String): Boolean =
        authorizedOwnerSession() == ownerSessionId &&
            eligibleTools(ownerSessionId).any { it.name == toolName }

    private fun eligibleTools(ownerSessionId: String): List<AgentToolSpec> {
        // Re-read the toggle and owner session each time; do not cache authorization.
        val prefs = getSharedPreferences(SETTINGS_PREFS, Context.MODE_PRIVATE)
        val ownerActive = OwnerAccessController.isOwnerSessionActive(applicationContext) &&
            OwnerAccessController.currentOwnerSessionId(applicationContext) == ownerSessionId
        val guestMode = !ownerActive
        val tools = runtime.registry.listTools()
        val executable = tools.asSequence()
            .filter { runtime.registry.isExecutableForOwner(it.name, ownerSessionId) }
            .map { it.name }
            .toSet()
        return NousAppFunctionExposurePolicy.eligibleTools(
            tools = tools,
            explicitlyAllowlistedNames = ALLOWLIST,
            executableToolNames = executable,
            sdkInt = Build.VERSION.SDK_INT,
            ownerUnlocked = ownerActive,
            guestMode = guestMode,
            featureEnabled = prefs.getBoolean(ENABLED_PREF_KEY, false)
        )
    }

    private fun boundedJson(output: Map<String, Any?>, status: String): String {
        val payload = JSONObject().apply {
            put("status", "success")
            put("message", status)
            put("result", JSONObject(output))
        }.toString()
        return if (payload.length <= MAX_RESULT_CHARS) payload
        else errorResponse("The research result exceeded the safe response size.")
    }

    private fun disabledResponse(): String =
        errorResponse("NOUS connected-assistant access is disabled or requires an active owner session.")

    private fun errorResponse(message: String): String =
        JSONObject().put("status", "unavailable")
            .put("message", message.take(300))
            .toString()

    private companion object {
        const val SETTINGS_PREFS = "aether_settings"
        const val ENABLED_PREF_KEY = "android_assistant_bridge_enabled"
        const val WEB_SEARCH_TOOL = "nous.web_search"
        const val SOURCE_PREVIEW_TOOL = "nous.fetch_source_preview"
        const val MAX_QUERY_CHARS = 500
        const val MAX_URL_CHARS = 2_000
        const val MAX_RESULT_CHARS = 12_000
        val ALLOWLIST = setOf(WEB_SEARCH_TOOL, SOURCE_PREVIEW_TOOL)
    }
}
