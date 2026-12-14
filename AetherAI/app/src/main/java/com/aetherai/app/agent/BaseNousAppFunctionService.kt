package com.aetherai.app.agent

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
import com.aetherai.app.data.ProviderToolCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Android MCP surface for NOUS. Functions are disabled by default and recheck the
 * owner's explicit setting, active owner session, guest state and live tool registry.
 * Every research call is routed through the existing app-owned task executor.
 */
@RequiresApi(Build.VERSION_CODES.BAKLAVA)
@AppFunctionServiceEntryPoint(
    serviceName = "NousAppFunctionService",
    appFunctionXmlFileName = "nous_app_functions"
)
abstract class BaseNousAppFunctionService : AppFunctionService() {

    /**
     * List the two public, free, read-only research capabilities currently available in NOUS.
     * No private owner data or account state is returned.
     *
     * @return A JSON array containing only currently eligible public research functions.
     */
    @AppFunctionDeclaration(isEnabled = false, isDescribedByKDoc = true)
    suspend fun listAvailableResearchFunctions(): String = withContext(Dispatchers.IO) {
        val availabilityGeneration = NousAppFunctionRuntimeBridge.currentAvailabilityGeneration()
        val (runtime, owner) = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        ) ?: return@withContext unavailableJson()
        val eligible = NousAppFunctionExposurePolicy.eligibleTools(
            tools = runtime.registry.listTools(),
            explicitlyAllowlistedNames = ALLOWLIST,
            executableToolNames = ALLOWLIST.filterTo(mutableSetOf()) {
                runtime.registry.isExecutableForOwner(it, owner)
            },
            sdkInt = Build.VERSION.SDK_INT,
            ownerUnlocked = true,
            guestMode = false,
            featureEnabled = true
        )
        val response = JSONArray().apply {
            eligible.forEach { tool ->
                put(JSONObject()
                    .put("name", tool.name)
                    .put("description", tool.description.take(500))
                    .put("risk", "READ_ONLY")
                    .put("cost", "FREE"))
            }
        }.toString().take(MAX_RESULT_CHARS)
        val stillAuthorized = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        )?.let { it.first === runtime && it.second == owner } == true
        if (stillAuthorized) response else unavailableJson()
    }

    /**
     * Search public web sources for a question and return bounded excerpts and citations.
     * Retrieval is not independent fact verification.
     *
     * @param query The public research question, between 3 and 500 characters.
     * @return Bounded public search context and source citations.
     */
    @AppFunctionDeclaration(isEnabled = false, isDescribedByKDoc = true)
    suspend fun searchPublicWeb(query: String): NousPublicSearchResult = withContext(Dispatchers.IO) {
        val normalized = NousAppFunctionInputPolicy.normalizeQuery(query)
            ?: return@withContext NousPublicSearchResult(
                query.trim().take(500), "", "", "", "[]", false,
                "Query must contain between 3 and 500 characters and no control characters."
            )
        val availabilityGeneration = NousAppFunctionRuntimeBridge.currentAvailabilityGeneration()
        val (runtime, owner) = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        ) ?: return@withContext unavailableSearch(normalized)
        val result = runtime.executeReadOnlyCall(
            call = ProviderToolCall(
                id = "appfn-search",
                name = WEB_SEARCH_TOOL,
                argumentsJson = JSONObject().put("query", normalized).toString()
            ),
            expectedOwnerSessionId = owner,
            trustedUserIntent = "Owner-authorized external assistant request: search public web for: " + normalized.take(400),
            dispatchAuthorization = {
                NousAppFunctionRuntimeBridge.authorizedRuntime(
                    applicationContext, availabilityGeneration
                )?.let { it.first === runtime && it.second == owner } == true
            },
            recordOwnerCheckpoint = false
        )
        val currentSearchAuthorization = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        )
        if (currentSearchAuthorization?.let { it.first === runtime && it.second == owner } != true) {
            return@withContext unavailableSearch(normalized)
        }
        val citations = runCatching {
            JSONObject.wrap(result.output["citations"] ?: emptyList<Any>())?.toString().orEmpty()
        }.getOrDefault("[]").take(8_000)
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
     * Retrieve a bounded text-only preview of a public HTTPS page.
     * Private-network destinations and unsafe redirects are rejected by NOUS.
     *
     * @param url A public HTTPS URL without embedded credentials, up to 2048 characters.
     * @return A bounded page preview and content digest.
     */
    @AppFunctionDeclaration(isEnabled = false, isDescribedByKDoc = true)
    suspend fun previewPublicSource(url: String): NousPublicSourcePreview = withContext(Dispatchers.IO) {
        val normalized = NousAppFunctionInputPolicy.normalizePublicHttpsUrl(url)
            ?: return@withContext NousPublicSourcePreview(
                "", "", "", "", false,
                "A valid public HTTPS URL without embedded credentials is required."
            )
        val availabilityGeneration = NousAppFunctionRuntimeBridge.currentAvailabilityGeneration()
        val (runtime, owner) = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        ) ?: return@withContext unavailablePreview()
        val result = runtime.executeReadOnlyCall(
            call = ProviderToolCall(
                id = "appfn-preview",
                name = SOURCE_PREVIEW_TOOL,
                argumentsJson = JSONObject().put("url", normalized).toString()
            ),
            expectedOwnerSessionId = owner,
            trustedUserIntent = "Owner-authorized external assistant request: preview public source " + normalized.take(400),
            dispatchAuthorization = {
                NousAppFunctionRuntimeBridge.authorizedRuntime(
                    applicationContext, availabilityGeneration
                )?.let { it.first === runtime && it.second == owner } == true
            },
            recordOwnerCheckpoint = false
        )
        val currentPreviewAuthorization = NousAppFunctionRuntimeBridge.authorizedRuntime(
            applicationContext, availabilityGeneration
        )
        if (currentPreviewAuthorization?.let { it.first === runtime && it.second == owner } != true) {
            return@withContext unavailablePreview()
        }
        val succeeded = result.status == AgentToolResultStatus.SUCCEEDED
        val finalUrl = (result.output["finalUrl"] as? String).orEmpty()
        if (succeeded && (
                finalUrl.isBlank() ||
                    finalUrl.length > MAX_PUBLIC_URL_CHARS ||
                    NousAppFunctionInputPolicy.normalizePublicHttpsUrl(finalUrl) == null
                )
        ) {
            return@withContext NousPublicSourcePreview(
                "", "", "", "", false,
                "The retrieved page returned an invalid or oversized final URL."
            )
        }
        NousPublicSourcePreview(
            finalUrl = finalUrl,
            title = (result.output["title"] as? String).orEmpty().take(300),
            excerpt = (result.output["excerpt"] as? String).orEmpty().take(6_000),
            contentSha256 = (result.output["contentSha256"] as? String).orEmpty().take(64),
            succeeded = succeeded,
            status = result.message.take(500)
        )
    }

    // AppFunction declaration is a JSON-array contract; denial must preserve its shape.
    private fun unavailableJson(): String = JSONArray().toString()

    private fun unavailableSearch(query: String) = NousPublicSearchResult(
        query, "", "", "", "[]", false,
        "NOUS connected-assistant access is disabled or requires an active owner session."
    )

    private fun unavailablePreview() = NousPublicSourcePreview(
        "", "", "", "", false,
        "NOUS connected-assistant access is disabled or requires an active owner session."
    )

    private companion object {
        const val WEB_SEARCH_TOOL = "nous.web_search"
        const val SOURCE_PREVIEW_TOOL = "nous.fetch_source_preview"
        const val MAX_RESULT_CHARS = 12_000
        const val MAX_PUBLIC_URL_CHARS = 2_048
        val ALLOWLIST = setOf(WEB_SEARCH_TOOL, SOURCE_PREVIEW_TOOL)
    }
}
