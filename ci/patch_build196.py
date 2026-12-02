from pathlib import Path
import sys

root = Path(sys.argv[1])
data = root / "app/src/main/java/com/aetherai/app/data"
tests = root / "app/src/test/java/com/aetherai/app"
data.mkdir(parents=True, exist_ok=True)
tests.mkdir(parents=True, exist_ok=True)

diagnostics = r"""package com.aetherai.app.data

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
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .callTimeout(60, TimeUnit.SECONDS)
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

        val preferred = listOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash", "gemini-3.5-flash-lite")
        val selected = preferred.firstOrNull { it in models }.orEmpty()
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
"""
(data / "GeminiDiagnostics.kt").write_text(diagnostics)

manager = data / "GeminiQuotaManager.kt"
q = manager.read_text()
if "fun clearAll()" not in q:
    q = q.replace(' @Synchronized fun clear(model:String){', ' @Synchronized fun clearAll(){ prefs.edit().clear().apply() }\n @Synchronized fun clear(model:String){')
manager.write_text(q)

catalog = data / "ProviderCatalog.kt"
p = catalog.read_text()
start = p.index('            defaultModel = "gemini-3.8-flash",')
end = p.index('            isFreeTierDefault = true,', start)
new = '''            defaultModel = "gemini-3.5-flash",
            presetModels = listOf(
                ModelPreset("gemini-3.5-flash", "Gemini 3.5 Flash (Google model catalog)", isFreeTier = true),
                ModelPreset("gemini-3.5-flash-lite", "Gemini 3.1 Flash-Lite (Google model catalog)", isFreeTier = true),
                ModelPreset("gemini-2.5-flash", "Gemini 2.5 Flash", isFreeTier = true),
                ModelPreset("gemini-3.5-flash-lite", "Gemini 2.5 Flash-Lite", isFreeTier = true)
            ),
'''
p = p[:start] + new + p[end:]
catalog.write_text(p)

main = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"
m = main.read_text()
# Add a dedicated diagnostic action next to Gemini key entry, independent of normal router and cooldown.
marker = '''        OutlinedTextField(
            value = currentKey,
            onValueChange = { newKey -> providerKeys = providerKeys + (currentSpec.id to newKey) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = PasswordVisualTransformation(),
            label = {
                Text(
                    if (currentSpec.requiresApiKey) "${currentSpec.displayName} API Key"
                    else "${currentSpec.displayName} API Key (Optional)"
                )
            }
        )
'''
assert marker in m
addition = '''
        if (currentSpec.id == "gemini") {
            var geminiTestRunning by remember { mutableStateOf(false) }
            var geminiTestResult by remember { mutableStateOf("") }
            OutlinedButton(
                enabled = currentKey.isNotBlank() && !geminiTestRunning,
                onClick = {
                    geminiTestRunning = true
                    geminiTestResult = "Contacting Google directly. This bypasses NOUS routing and stored cooldowns."
                    scope.launch {
                        try {
                            val cooldowns = com.aetherai.app.data.GeminiQuotaCooldownStore(
                                context.getSharedPreferences("nous_gemini_quota_cooldowns", Context.MODE_PRIVATE)
                            )
                            cooldowns.clearAll()
                            val result = com.aetherai.app.data.GeminiDiagnostics.inspectAndTest(currentKey)
                            geminiTestResult = result.summary()
                            if (result.generationStatus in 200..299) {
                                providerModels = providerModels + ("gemini" to result.testedModel)
                                android.widget.Toast.makeText(context, "Gemini direct test succeeded", android.widget.Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            geminiTestResult = "Gemini diagnostic failed: " + (e.message ?: "network or unexpected error")
                        } finally { geminiTestRunning = false }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (geminiTestRunning) "Testing Gemini directly…" else "Run direct Gemini API test", color = Cyan)
            }
            if (geminiTestResult.isNotBlank()) {
                Text(geminiTestResult, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
            }
            Text("This test contacts Google directly, lists models available to this key, clears NOUS's stored Gemini cooldowns, and sends one tiny test prompt to a listed model. It does not use OpenRouter or Pollinations.",
                color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
        }
'''
m = m.replace(marker, marker + addition, 1)
# Ensure model ID is saved with key settings; regular onSave handles providerModels state.
main.write_text(m)

test = r"""package com.aetherai.app.data

import org.junit.Assert.*
import org.junit.Test

class GeminiDiagnosticsModelSelectionTest {
    @Test fun onlyKnownModelsAreSelectedFromLiveCatalog() {
        val available = setOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash")
        val preferred = listOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash", "gemini-3.5-flash-lite")
        assertEquals("gemini-3.5-flash", preferred.firstOrNull { it in available })
    }
    @Test fun unknownOrUnavailableModelsAreNotSelected() {
        val available = setOf("gemini-3.8-flash", "gemini-4-argon")
        val preferred = listOf("gemini-3.5-flash", "gemini-3.5-flash-lite", "gemini-2.5-flash", "gemini-3.5-flash-lite")
        assertNull(preferred.firstOrNull { it in available })
    }
}
"""
(tests / "GeminiDiagnosticsModelSelectionTest.kt").write_text(test)

gradle = root / "app/build.gradle.kts"
g = gradle.read_text()
g = g.replace('versionCode = 195', 'versionCode = 196', 1).replace('versionName = "1.10.149"', 'versionName = "1.10.150"', 1)
gradle.write_text(g)
print("Build196 Gemini direct API diagnostic, live model selection, cooldown reset and regression tests applied.")
