package com.aetherai.app.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.concurrent.TimeUnit

enum class IdentityBadge(val id: String, val label: String) {
    GOOGLE("google", "Google / Gmail"),
    GITHUB("github", "GitHub"),
    DISCORD("discord", "Discord"),
    X_TWITTER("x", "X / Twitter"),
    APPLE("apple", "Apple ID"),
    MICROSOFT("microsoft", "Microsoft"),
    EMAIL("email", "Email Account");

    companion object {
        fun fromId(id: String): IdentityBadge =
            entries.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: EMAIL
    }
}

enum class ProviderAuthSupportMode(val label: String) {
    KEYLESS_FREE("No Key Required (Free)"),
    DIRECT_OAUTH_PKCE("Direct OAuth PKCE"),
    WEB_SSO_CONSOLE("Google / Social SSO Console"),
    DEVICE_CODE("Device Code Sign-In"),
    API_KEY_ONLY("API Key Only")
}

data class ProviderAuthMetadata(
    val providerId: String,
    val supportMode: ProviderAuthSupportMode,
    val consoleLoginUrl: String,
    val apiKeysPortalUrl: String,
    val ssoSummary: String,
    val keySetupSteps: List<String> = emptyList(),
    val oauthAuthorizeUrl: String = "",
    val oauthTokenUrl: String = "",
    val oauthScope: String = ""
)

data class LinkedProviderAccount(
    val providerId: String,
    val accountLabel: String,
    val identityBadge: IdentityBadge,
    val authMethod: String,
    val linkedAtMillis: Long,
    val accessToken: String = "",
    val refreshToken: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("providerId", providerId)
        put("accountLabel", accountLabel)
        put("identityBadge", identityBadge.id)
        put("authMethod", authMethod)
        put("linkedAtMillis", linkedAtMillis)
        if (accessToken.isNotBlank()) put("accessToken", accessToken)
        if (refreshToken.isNotBlank()) put("refreshToken", refreshToken)
    }

    companion object {
        fun fromJson(obj: JSONObject): LinkedProviderAccount? {
            val pid = obj.optString("providerId", "").trim()
            if (pid.isBlank()) return null
            return LinkedProviderAccount(
                providerId = pid,
                accountLabel = obj.optString("accountLabel", "").ifBlank { "Linked Account" },
                identityBadge = IdentityBadge.fromId(obj.optString("identityBadge", "email")),
                authMethod = obj.optString("authMethod", "Linked"),
                linkedAtMillis = obj.optLong("linkedAtMillis", 0L),
                accessToken = obj.optString("accessToken", ""),
                refreshToken = obj.optString("refreshToken", "")
            )
        }
    }
}

data class PendingOAuthSession(
    val providerId: String,
    val codeVerifier: String,
    val state: String,
    val redirectUri: String,
    val clientId: String
)

object ProviderAccountLinker {
    const val REDIRECT_URI = "aetherai://oauth/callback"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build()

    val catalog: Map<String, ProviderAuthMetadata> = mapOf(
        "pollinations" to ProviderAuthMetadata(
            providerId = "pollinations",
            supportMode = ProviderAuthSupportMode.DEVICE_CODE,
            consoleLoginUrl = "https://enter.pollinations.ai/device",
            apiKeysPortalUrl = "https://enter.pollinations.ai/keys",
            ssoSummary = "Pollinations device sign-in returns a user-authorized secret key. NOUS verifies the key is Quest-only and will never use paid balance for image generation.",
            keySetupSteps = listOf(
                "1. Tap Connect Pollinations (Quest-only), approve NOUS in the browser, and return to the app.",
                "2. On the Pollinations approval page, enable Quest-only balance and keep paid balance disabled. Do not approve paid-balance access for the NOUS Free Only route.",
                "3. Restrict model permissions to the image category or the approved image models when the consent page offers that option. NOUS verifies the key before every image request.",
                "4. NOUS selects only healthy image models whose live catalog marks paid_only=false. If Quest balance is exhausted, generation stops; it does not fall back to paid balance.",
                "5. Secret keys expire. Reconnect when NOUS reports that the key is invalid or expired.",
                "Manual: create a user-authorized secret key beginning with sk_, ensure Quest-only is enabled, and paste it into the Pollinations key field. Publishable App Keys beginning with pk_ are not valid request credentials."
            )
        ),
        "openrouter" to ProviderAuthMetadata(
            providerId = "openrouter",
            supportMode = ProviderAuthSupportMode.DIRECT_OAUTH_PKCE,
            consoleLoginUrl = "https://openrouter.ai/auth",
            apiKeysPortalUrl = "https://openrouter.ai/settings/keys",
            ssoSummary = "Sign in with Google/Gmail, GitHub, or Discord via OpenRouter OAuth PKCE to mint a free API key automatically, or copy one manually.",
            keySetupSteps = listOf(
                "1. Tap 'Sign in with OAuth' above (or open openrouter.ai/settings/keys) and sign in with Google, GitHub, or email.",
                "2. If creating manually, click 'Create Key', name it 'NOUS', and set a strict hard spending limit (prefer a zero-dollar limit if supported); never leave the key unlimited.",
                "3. Copy the key starting with 'sk-or-v1-' and paste it below. Refresh the live catalog and choose a model marked 'Free · price verified'."
            ),
            oauthAuthorizeUrl = "https://openrouter.ai/auth",
            oauthTokenUrl = "https://openrouter.ai/api/v1/auth/keys"
        ),

        "kilo" to ProviderAuthMetadata(
            providerId = "kilo",
            supportMode = ProviderAuthSupportMode.KEYLESS_FREE,
            consoleLoginUrl = "",
            apiKeysPortalUrl = "",
            ssoSummary = "Uses anonymous Kilo AI Gateway access for explicitly catalogued free model variants. No API key or account is required. Free upstream providers may log prompts or use them to improve their services.",
            keySetupSteps = listOf(
                "1. Enable Kilo Free Online Models in NOUS Settings after reading the external-data warning.",
                "2. Refresh the live Kilo catalog and select a model explicitly marked free with all reported prices verified as zero.",
                "3. NOUS sends only the latest text message. It does not send previous chat history, private memory, attachments, or tool definitions.",
                "4. Some upstream providers may log prompts or use them for service improvement. Do not send personal, confidential, financial, health, or security-sensitive information.",
                "5. Anonymous free access is rate-limited and availability can change. NOUS does not add a key, paid fallback, or billing route."
            )
        ),
        "gemini_nano" to ProviderAuthMetadata(
            providerId = "gemini_nano",
            supportMode = ProviderAuthSupportMode.KEYLESS_FREE,
            consoleLoginUrl = "",
            apiKeysPortalUrl = "",
            ssoSummary = "Uses Android-managed Gemini Nano through AICore when this device supports it. No API key or external account is required.",
            keySetupSteps = listOf(
                "No API key is required. Check Android system updates and AICore availability; support depends on device, OS version and rollout."
            )
        ),
        "local_device" to ProviderAuthMetadata(
            providerId = "local_device",
            supportMode = ProviderAuthSupportMode.KEYLESS_FREE,
            consoleLoginUrl = "",
            apiKeysPortalUrl = "",
            ssoSummary = "Runs supported local models directly on this device. No API key or external provider account is required.",
            keySetupSteps = listOf(
                "No API key is required. Import a supported LiteRT-LM model in NOUS Local AI settings."
            )
        ),
        "gemini" to ProviderAuthMetadata(
            providerId = "gemini",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://aistudio.google.com/api-keys",
            apiKeysPortalUrl = "https://aistudio.google.com/api-keys",
            ssoSummary = "Sign in with your Google / Gmail account in Google AI Studio to create a free-tier Gemini API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open Google AI Studio API Keys' below and sign in with your Google / Gmail account.",
                "2. Click 'Create API key' (select or create a free project — no billing card required for the free tier).",
                "3. Copy the key starting with 'AIza...' and paste it into the Gemini API key field below."
            )
        ),
        "anthropic" to ProviderAuthMetadata(
            providerId = "anthropic",
            supportMode = ProviderAuthSupportMode.API_KEY_ONLY,
            consoleLoginUrl = "https://console.anthropic.com/settings/keys",
            apiKeysPortalUrl = "https://console.anthropic.com/settings/keys",
            ssoSummary = "Claude API access is billed separately from a Claude chat subscription. Create a key in the Anthropic Console.",
            keySetupSteps = listOf(
                "1. Open the Anthropic Console and sign in or create an account.",
                "2. Add a payment method and a small amount of credit under Billing.",
                "3. Open API Keys, create a key, copy it right away, and paste it into the Claude API key field below."
            )
        ),
        "groq" to ProviderAuthMetadata(
            providerId = "groq",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://console.groq.com/keys",
            apiKeysPortalUrl = "https://console.groq.com/keys",
            ssoSummary = "Sign in with Google/Gmail or GitHub in GroqCloud Console to generate a free high-speed API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open Groq API Keys Page' below and sign in with Google, GitHub, or email.",
                "2. Click 'Create API Key', enter a name like 'NOUS', and submit.",
                "3. Copy the key starting with 'gsk_...' immediately and paste it below."
            )
        ),
        "cerebras" to ProviderAuthMetadata(
            providerId = "cerebras",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://cloud.cerebras.ai/",
            apiKeysPortalUrl = "https://cloud.cerebras.ai/",
            ssoSummary = "Sign in with Google/Gmail or GitHub in Cerebras Inference Cloud to generate a free API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open Cerebras Cloud Portal' below and sign in with Google, GitHub, or email.",
                "2. Open 'API Keys' in the left sidebar and click 'Generate API Key'.",
                "3. Copy the generated key and paste it into the Cerebras API key box below."
            )
        ),
        "mistral" to ProviderAuthMetadata(
            providerId = "mistral",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://console.mistral.ai/api-keys",
            apiKeysPortalUrl = "https://console.mistral.ai/api-keys",
            ssoSummary = "Sign in with Google/Gmail, GitHub, or Microsoft in Mistral La Plateforme to issue a free-tier Experiment API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open Mistral API Keys Page' below and sign in to La Plateforme.",
                "2. Select the free 'Experiment' tier if prompted, then click 'Create new key'.",
                "3. Copy the API key and paste it into the Mistral AI key field below."
            )
        ),
        "deepseek" to ProviderAuthMetadata(
            providerId = "deepseek",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://platform.deepseek.com/api_keys",
            apiKeysPortalUrl = "https://platform.deepseek.com/api_keys",
            ssoSummary = "Sign in with Google/Gmail or email in DeepSeek Open Platform to create an API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open DeepSeek API Keys Page' below and sign in with Google or email.",
                "2. Click 'Create new API key', enter a label, and confirm.",
                "3. Copy the key starting with 'sk-...' and paste it below."
            )
        ),
        "openai" to ProviderAuthMetadata(
            providerId = "openai",
            supportMode = ProviderAuthSupportMode.WEB_SSO_CONSOLE,
            consoleLoginUrl = "https://platform.openai.com/api-keys",
            apiKeysPortalUrl = "https://platform.openai.com/api-keys",
            ssoSummary = "Sign in with Google/Gmail, Microsoft, or Apple ID in OpenAI Platform to create a secret API key.",
            keySetupSteps = listOf(
                "1. Tap 'Open OpenAI API Keys Page' below and sign in to your OpenAI Platform account.",
                "2. Click '+ Create new secret key', name it 'NOUS', and click 'Create secret key'.",
                "3. Copy the key starting with 'sk-...' and paste it below."
            )
        ),
        "custom" to ProviderAuthMetadata(
            providerId = "custom",
            supportMode = ProviderAuthSupportMode.API_KEY_ONLY,
            consoleLoginUrl = "",
            apiKeysPortalUrl = "",
            ssoSummary = "Connect any local server (like Ollama or LM Studio) or custom OpenAI-compatible URL.",
            keySetupSteps = listOf(
                "1. Enter your endpoint's full '/v1/chat/completions' URL in the box above.",
                "2. Leave the API key blank for local servers (such as Ollama), or paste your service's bearer token."
            )
        )
    )

    fun metadataFor(providerId: String): ProviderAuthMetadata =
        catalog[providerId] ?: catalog.getValue("custom")

    fun generateCodeVerifier(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    fun computeS256CodeChallenge(codeVerifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(codeVerifier.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }

    fun buildOpenRouterAuthUri(
        codeChallenge: String,
        state: String = "",
        callbackUrl: String = REDIRECT_URI
    ): Uri {
        val builder = Uri.parse("https://openrouter.ai/auth").buildUpon()
            .appendQueryParameter("callback_url", callbackUrl)
            .appendQueryParameter("code_challenge", codeChallenge)
            .appendQueryParameter("code_challenge_method", "S256")
        if (state.isNotBlank()) {
            builder.appendQueryParameter("state", state)
        }
        return builder.build()
    }

    fun validateOAuthState(returnedState: String?, expectedSession: PendingOAuthSession?): Boolean {
        val session = expectedSession ?: return false
        if (session.state.isBlank() || returnedState.isNullOrBlank()) return false
        return returnedState.trim() == session.state.trim()
    }

    fun launchCustomTab(context: Context, uri: Uri) {
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
        customTabsIntent.launchUrl(context, uri)
    }

    fun startOpenRouterPkceSignIn(context: Context): PendingOAuthSession {
        val verifier = generateCodeVerifier()
        val challenge = computeS256CodeChallenge(verifier)
        val state = generateCodeVerifier().take(24)
        val authUri = buildOpenRouterAuthUri(challenge, state, REDIRECT_URI)
        launchCustomTab(context, authUri)
        return PendingOAuthSession(
            providerId = "openrouter",
            codeVerifier = verifier,
            state = state,
            redirectUri = REDIRECT_URI,
            clientId = "nous-ai-android"
        )
    }

    fun openProviderConsoleSso(context: Context, providerId: String): Boolean {
        val meta = metadataFor(providerId)
        val target = meta.consoleLoginUrl.ifBlank { meta.apiKeysPortalUrl }
        if (target.isBlank()) return false
        return openPortalUrl(context, target)
    }

    fun openApiKeysPortal(context: Context, providerId: String): Boolean {
        val meta = metadataFor(providerId)
        val target = meta.apiKeysPortalUrl.ifBlank { meta.consoleLoginUrl }
        if (target.isBlank()) return false
        return openPortalUrl(context, target)
    }

    fun openPortalUrl(context: Context, url: String): Boolean {
        if (url.isBlank()) return false
        return runCatching {
            launchCustomTab(context, Uri.parse(url))
            true
        }.getOrDefault(false)
    }

    suspend fun exchangeOpenRouterPkceCode(
        code: String,
        codeVerifier: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                put("code", code.trim())
                put("code_verifier", codeVerifier.trim())
                put("code_challenge_method", "S256")
            }.toString()
            val body = payload.toRequestBody("application/json; charset=utf-8".toMediaTypeOrNull())
            val request = Request.Builder()
                .url("https://openrouter.ai/api/v1/auth/keys")
                .post(body)
                .build()
            httpClient.newCall(request).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("OpenRouter OAuth key exchange failed (HTTP ${resp.code}): $raw")
                }
                val json = JSONObject(raw)
                val key = json.optString("key", "").trim()
                require(key.isNotBlank()) { "OpenRouter returned an empty API key." }
                key
            }
        }
    }

    fun parseLinkedAccountsJson(raw: String): Map<String, LinkedProviderAccount> = runCatching {
        val obj = JSONObject(raw)
        buildMap {
            obj.keys().forEach { key ->
                val itemObj = obj.optJSONObject(key)
                if (itemObj != null) {
                    LinkedProviderAccount.fromJson(itemObj)?.let { put(key, it) }
                }
            }
        }
    }.getOrDefault(emptyMap())

    fun serializeLinkedAccountsJson(accounts: Map<String, LinkedProviderAccount>): String {
        val root = JSONObject()
        accounts.forEach { (providerId, acct) ->
            root.put(providerId, acct.toJson())
        }
        return root.toString()
    }
}
