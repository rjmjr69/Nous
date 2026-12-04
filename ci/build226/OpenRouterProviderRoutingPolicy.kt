package com.aetherai.app.data

import org.json.JSONArray
import org.json.JSONObject

data class OpenRouterProviderEndpoint(
    val tag: String,
    val providerName: String,
    val pricing: Map<String, String>,
    val supportedParameters: Set<String> = emptySet()
)

/** Host-side policy for constraining OpenRouter to verified free provider endpoints. */
object OpenRouterProviderRoutingPolicy {
    fun verifiedFreeProviderTags(
        endpoints: List<OpenRouterProviderEndpoint>,
        requiredParameters: Set<String> = emptySet()
    ): List<String> = emptyList()

    fun freeOnlyProviderConfig(allowedTags: List<String>): JSONObject? = null
}
