package com.aetherai.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class GeminiDiagnosticResult(
    val httpStatus: Int,
    val modelsEndpointStatus: Int,
    val availableModels: List<String>,
    val testedModel: String,
    val generationStatus: Int,
    val responseText: String,
    val googleError: String,
    val quotaDetails: String
) {
    fun summary(): String = buildString {
        append("Gemini API diagnostic\n")
        append("Models endpoint: HTTP ").append(modelsEndpointStatus).append("\n")
        append("GenerateContent: HTTP ").append(generationStatus).append("\n")
        append("Tested model: ").append(testedModel.ifBlank { "none" }).append("\n")
        append("Models returned: ").append(availableModels.size).append("\n")
        if (googleError.isNotBlank()) append("Google error: ").append(googleError).append("\n")
        if (quotaDetails.isNotBlank()) append(quotaDetails).append("\n")
        if (responseText.isNotBlank()) append("Test response: ").append(responseText.take(300))
        if (generationStatus in 200..299) append("Gemini generated a real response.")
    }
}

object GeminiDiagnostics {
    private val preferredFreeTierTestModels = listOf(
        "gemini-3.8-flash",
        "gemini-3.5-flash-lite",
        "gemini-3.6-flash"
    )

    internal fun selectPreferredTestModel(availableModels: List<String>): String {
        val available = availableModels.map { it.removePrefix("models/").trim() }.toSet()
        return preferredFreeTierTestModels.firstOrNull { it in available }.orEmpty()
    }
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    suspend fun inspectAndTest(apiKey: String): GeminiDiagnosticResult = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Enter and save a Gemini API key first." }
        val listRequest = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
            .header("x-goog-api-key", apiKey.trim())
            .get().build()
        var modelsStatus = 0
        var models = emptyList<String>()
        var listError = ""
        client.newCall(listRequest).execute().use { response ->
            modelsStatus = response.code
            val body = response.body?.string().orEmpty()
            if (response.isSuccessful) {
                val arr = JSONObject(body).optJSONArray("models") ?: JSONArray()
                models = (0 until arr.length()).mapNotNull { i ->
                    val o = arr.optJSONObject(i) ?: return@mapNotNull null
                    val methods = o.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                    val supports = (0 until methods.length()).any { methods.optString(it) == "generateContent" }
                    val name = o.optString("name").removePrefix("models/")
                    if (supports && name.isNotBlank()) name else null
                }.distinct()
            } else {
                val parsed = runCatching { JSONObject(body).optJSONObject("error") }.getOrNull()
                listError = parsed?.optString("message").orEmpty().ifBlank { body.take(900) }
            }
        }

        val selected = selectPreferredTestModel(models)
        if (selected.isBlank()) {
            return@withContext GeminiDiagnosticResult(modelsStatus, modelsStatus, models, "", 0, "", listError.ifBlank { "No supported known free-tier test model was found in the model list." }, "")
        }

        val payload = JSONObject().put("contents", JSONArray().put(
            JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", "Reply with exactly: NOUS Gemini connection test passed.")))
        )).put("generationConfig", JSONObject().put("temperature", 0).put("maxOutputTokens", 64))
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$selected:generateContent")
            .header("x-goog-api-key", apiKey.trim())
            .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        var status = 0
        var text = ""
        var error = ""
        var quota = ""
        client.newCall(request).execute().use { response ->
            status = response.code
            val body = response.body?.string().orEmpty()
            val json = runCatching { JSONObject(body) }.getOrNull()
            if (response.isSuccessful) {
                val parts = json?.optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                text = (0 until (parts?.length() ?: 0)).joinToString("") { parts?.optJSONObject(it)?.optString("text").orEmpty() }
            } else {
                val e = json?.optJSONObject("error")
                error = e?.optString("message").orEmpty().ifBlank { body.take(900) }
                val parsed = GeminiQuotaErrorParser.parse(body)
                quota = parsed.diagnosticDetails
            }
        }
        GeminiDiagnosticResult(status, modelsStatus, models, selected, status, text, error, quota)
    }
}
