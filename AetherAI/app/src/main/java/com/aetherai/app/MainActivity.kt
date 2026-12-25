package com.aetherai.app

import com.aetherai.app.data.CredentialDraftMergePolicy
import com.aetherai.app.data.OpenRouterEndpointCatalog
import com.aetherai.app.data.OpenRouterByokConfirmation
import com.aetherai.app.data.OpenRouterPrivacyRoutingPolicy

import com.aetherai.app.data.NousSkillPackEngine
import com.aetherai.app.agent.ResearchWorkspaceStore
import com.aetherai.app.agent.ResearchWorkspaceScreen
import com.aetherai.app.agent.AgentTasksScreen
import com.aetherai.app.agent.AgentTaskCheckpoint
import android.os.Build
import android.animation.ValueAnimator
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import com.aetherai.app.data.ChatOptions
import android.content.Intent
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.viewinterop.AndroidView
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.text.DateFormat
import java.util.Date
import java.io.File
import androidx.core.content.FileProvider
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import android.speech.RecognizerIntent
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetherai.app.data.AiProvider
import com.aetherai.app.data.ChatMessage
import com.aetherai.app.data.OpenRouterToolTranscript
import com.aetherai.app.data.OpenRouterChatToolLoopCoordinator
import com.aetherai.app.data.ImageAttachment
import com.aetherai.app.data.ApiKeyClipboard
import com.aetherai.app.data.PollinationsDeviceAuth
import com.aetherai.app.data.GeminiProvider
import com.aetherai.app.data.GeminiNanoProvider
import com.aetherai.app.data.KeylessSetupPromptPolicy
import com.aetherai.app.data.OwnerFallbackPolicy
import com.aetherai.app.data.LocalAcceleratorMode
import com.aetherai.app.data.LocalDeviceProvider
import com.aetherai.app.data.LocalModelPreflightReport
import com.aetherai.app.data.LocalEngineHolder
import com.aetherai.app.data.ConversationSwitchCoordinator
import com.aetherai.app.data.AnthropicProvider
import com.aetherai.app.data.OpenAiCompatibleProvider
import com.aetherai.app.data.ModelPreset
import com.aetherai.app.data.ModelBillingTier
import com.aetherai.app.data.OpenRouterModelCatalog
import com.aetherai.app.data.NousSecurityHardening
import com.aetherai.app.data.IdentityBadge
import com.aetherai.app.data.LinkedProviderAccount
import com.aetherai.app.data.PendingOAuthSession
import com.aetherai.app.data.ProviderAccountLinker
import com.aetherai.app.data.PenpotOAuthCallbackResult
import com.aetherai.app.data.PenpotSessionRegistry
import com.aetherai.app.data.McpSdkConnectorClient
import com.aetherai.app.data.PenpotOAuthClientMetadata
import com.aetherai.app.data.McpOAuthMetadataDiscovery
import com.aetherai.app.data.PenpotOAuthFlowBuilder
import com.aetherai.app.data.PenpotOAuthTokenClient
import com.aetherai.app.data.PenpotOAuthEncryptedStore
import com.aetherai.app.data.PenpotMcpClipboard
import com.aetherai.app.data.PenpotBridgeManifestChecker
import com.aetherai.app.data.SocialHubHelper
import com.aetherai.app.data.ProviderAuthSupportMode
import com.aetherai.app.data.GitHubAppBuilder
import android.speech.tts.UtteranceProgressListener
import com.aetherai.app.data.ImageAspectPreset
import com.aetherai.app.data.ImageGeneratorService
import com.aetherai.app.data.LocalCodeSandbox
import com.aetherai.app.data.PromptTemplateLibrary
import com.aetherai.app.data.ImageStylePreset
import com.aetherai.app.data.ProviderCatalog
import com.aetherai.app.data.QuantumCircuitSimulator
import com.aetherai.app.data.ProviderRouteOptimizer
import com.aetherai.app.data.RouteTelemetry
import com.aetherai.app.data.RouteSelectionMode
import com.aetherai.app.data.ProviderRoute
import com.aetherai.app.data.QuotaAwareRouter
import com.aetherai.app.data.DocumentExtractor
import com.aetherai.app.data.WebSearchHelper
import com.aetherai.app.data.DeviceCapabilities
import com.aetherai.app.data.SmsActionDispatcher
import com.aetherai.app.data.SmsActionRequest
import com.aetherai.app.data.NousAdaptiveWindowLayoutPolicy
import android.content.Context
import android.content.SharedPreferences
import com.aetherai.app.data.PhoneCommandExecutor
import com.aetherai.app.data.PhoneCommandOutcome
import com.aetherai.app.data.NousTriggerEngine
import com.aetherai.app.data.PendingTriggerAction
import com.aetherai.app.data.TextNotificationListenerService
import com.aetherai.app.data.NousDeepControlGuard
import com.aetherai.app.data.NousAssistantRoleController
import com.aetherai.app.data.NousAssistantRoleStatus
import com.aetherai.app.data.OwnerAccessController
import com.aetherai.app.data.DeepControlPolicy
import com.aetherai.app.data.NousAccessibilityControlService
import com.aetherai.app.data.NousMediaControlHelper
import com.aetherai.app.data.MediaControlAction
import com.aetherai.app.data.NousHeartbeatWorker
import androidx.compose.foundation.lazy.rememberLazyListState
import android.provider.Settings
import android.media.AudioManager
import android.Manifest
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Ink: Color
    @Composable get() = LocalNousUi.current.bgColor
private val Panel: Color
    @Composable get() = LocalNousUi.current.panelColor
private val Muted: Color
    @Composable get() = LocalNousUi.current.textMuted
private val Cyan: Color
    @Composable get() = LocalNousUi.current.accentColor
private val Violet: Color
    @Composable get() = LocalNousUi.current.primaryColor
private val OnInk: Color
    @Composable get() = LocalNousUi.current.textPrimary

private fun parseStringMap(raw: String): Map<String, String> = runCatching {
    val obj = JSONObject(raw)
    buildMap {
        obj.keys().forEach { k -> put(k, obj.optString(k, "")) }
    }
}.getOrDefault(emptyMap())

private fun serializeStringMap(map: Map<String, String>): String =
    JSONObject().apply { map.forEach { (k, v) -> put(k, v) } }.toString()

private fun voicePitchForStyle(style: String): Float = when (style.lowercase()) {
    "deep" -> 0.80f
    "bright" -> 1.20f
    else -> 1.00f
}

private fun voiceRateForStyle(style: String): Float = when (style.lowercase()) {
    "deep" -> 0.90f
    "bright" -> 1.12f
    else -> 1.00f
}

private fun buildPersonalityPresetRule(preset: String): String = when (preset.lowercase()) {
    "coach" -> "Role/Preset: Act as a practical, encouraging coach who gives clear action steps and keeps momentum high."
    "analyst" -> "Role/Preset: Act as an analytical advisor who breaks down trade-offs, edge cases, and evidence clearly."
    "casual" -> "Role/Preset: Keep things relaxed, conversational, and easygoing like a sharp teammate."
    else -> "Role/Preset: Act as a dependable, clear personal assistant."
}

private fun buildResponseStyleRule(style: String, followUps: Boolean): String {
    val lengthRule = when (style.lowercase()) {
        "concise" -> "Response Length: Keep answers short, punchy, and to the point."
        "detailed" -> "Response Length: Provide thorough explanations, concrete examples, and clear structure."
        else -> "Response Length: Match depth naturally to the question without unnecessary padding."
    }
    val followUpRule = if (followUps) {
        "End with 1 brief, helpful next step or follow-up question when useful."
    } else {
        "Avoid tacking on extra follow-up questions unless needed."
    }
    return "$lengthRule $followUpRule"
}

private fun buildAttitudePromptRule(style: String): String = when (style.lowercase()) {
    "dry" -> "Tone/Attitude: Keep replies dry, direct, and matter-of-fact with zero fluff."
    "upbeat" -> "Tone/Attitude: Keep replies upbeat, sharp, and engaging while staying clear and accurate."
    else -> "Tone/Attitude: Keep replies clear, grounded, and balanced."
}

private fun buildAdultContentRule(allowAdult: Boolean): String = if (allowAdult) {
    "Content & Language: Adult themes and strong or unfiltered language are permitted when appropriate to the user's request."
} else {
    "Content & Language: Keep language clean (avoid profanity/strong language) and avoid sexually explicit or adult content."
}

private val chatEfficiencyTips = listOf(
    "Tip: Use 'Fastest' for quick lookups and 'Reasoning' for multi-step debugging or planning.",
    "Tip: Switch to 'Free Only' when you want zero-cost routing without paid API usage.",
    "Tip: Start a fresh chat when changing topics to keep context lean and responses faster.",
    "Tip: Tap '#' on any code block to toggle line numbers for easier inspection.",
    "Tip: Create a full encrypted NOUS System Backup in Settings so credentials, chats, settings and assistant configuration survive reinstalls.",
    "Tip: Use the '+' shortcut bar for quick phone tools, contacts, and device status context.",
    "Tip: Ask for concise bullets when you want faster replies on mobile.",
    "Tip: Tap Stop/Pause during a long stream to keep your chat history and resume later."
)

class MainActivity : ComponentActivity() {
    private var nousAgentToolRuntime: com.aetherai.app.agent.NousAgentToolRuntime? = null
    private var incomingOAuthUriState = mutableStateOf<Uri?>(null)
    private var incomingSharedTextState = mutableStateOf<String?>(null)
    private var incomingSharedUrisState = mutableStateOf<List<Uri>>(emptyList())

    private fun extractIncomingShare(intent: Intent?) {
        intent ?: return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val sharedTxt = listOfNotNull(
                    intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() },
                    intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() }
                ).joinToString("\n\n")
                if (sharedTxt.isNotBlank()) {
                    incomingSharedTextState.value = sharedTxt
                }
                val uri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (uri != null) {
                    incomingSharedUrisState.value = listOf(uri)
                }
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val uris = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }.orEmpty()
                if (uris.isNotEmpty()) {
                    incomingSharedUrisState.value = uris
                }
            }
            Intent.ACTION_ASSIST -> {
                // ACTION_ASSIST can be invoked by other apps too; treat it as a user entry
                // point, not as proof that any supplied screen/app context is trustworthy.
                incomingSharedTextState.value =
                    "I opened NOUS using Android's assistant shortcut. Help me with what I was doing. Ask before using additional app context or taking actions."
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.takeIf {
            (it.scheme == "aetherai" && it.host == "oauth" && it.path == "/callback") ||
                PenpotOAuthClientMetadata.isCallbackUri(it.scheme, it.host, it.path, BuildConfig.APPLICATION_ID)
        }?.let { uri ->
            incomingOAuthUriState.value = uri
        }
        extractIncomingShare(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        intent?.data?.takeIf {
            (it.scheme == "aetherai" && it.host == "oauth" && it.path == "/callback") ||
                PenpotOAuthClientMetadata.isCallbackUri(it.scheme, it.host, it.path, BuildConfig.APPLICATION_ID)
        }?.let { uri ->
            incomingOAuthUriState.value = uri
        }
        extractIncomingShare(intent)
        val prefs = getSharedPreferences("aether_settings", MODE_PRIVATE)
        OpenRouterModelCatalog.restore(prefs)
        OpenRouterEndpointCatalog.restore(prefs)
        com.aetherai.app.data.OpenRouterFreeQuotaManager.restore(prefs)
        val guestSessionManager = com.aetherai.app.agent.GuestSessionManager { android.os.SystemClock.elapsedRealtime() }
        nousAgentToolRuntime = com.aetherai.app.agent.NousAgentToolRuntime.create(applicationContext, guestSessionManager)
        com.aetherai.app.agent.NousAppFunctionRuntimeBridge.install(nousAgentToolRuntime!!, guestSessionManager)
        val ownerLockEnabledAtStartup = prefs.getBoolean(
            "owner_app_lock_enabled",
            com.aetherai.app.data.OwnerAppLockPolicy.defaultEnabled(com.aetherai.app.data.OwnerAccessController.isConfigured(this))
        )
        val ownerDataGate = OwnerDataAccessGate().apply {
            enforcementEnabled = true
            ownerUnlocked = !ownerLockEnabledAtStartup
            guestMode = false
        }
        nousAgentToolRuntime?.configureA2aDelegation(ownerDataGate)
        val store = ConversationStore(filesDir, { ownerDataGate.canAccessOwnerData() }, SecureConversationCipher(this))
        if (ownerDataGate.canAccessOwnerData()) {
            runCatching { SecureKeyVault.recoverPendingSystemRestore(this, store) }.getOrNull()?.let { notice ->
                android.widget.Toast.makeText(this, notice, android.widget.Toast.LENGTH_LONG).show()
            }
            if (!store.migrateLegacyData() && store.lastReadError != null) {
                android.widget.Toast.makeText(this, store.lastReadError, android.widget.Toast.LENGTH_LONG).show()
            }
            val legacy = loadMessages(prefs.getString("chat_history", "[]").orEmpty())
            if (store.lastReadError == null && store.list().isEmpty() && legacy.isNotEmpty()) {
                val legacyId = store.newId()
                runCatching { store.save(legacyId, legacy) }
                if (runCatching { store.load(legacyId) == legacy }.getOrDefault(false)) prefs.edit().remove("chat_history").commit()
            }
        }
        val startId = if (ownerDataGate.canAccessOwnerData()) store.list().firstOrNull()?.id ?: store.newId() else store.newId()
        var providerKeysReadFailure: String? = null
        var linkedAccountsReadFailure: String? = null
        var secureVaultReadFailure: String? = null
        val savedKeys = try {
            SecureKeyVault.loadProviderKeys(this, prefs)
        } catch (error: Exception) {
            providerKeysReadFailure = error.message ?: "Saved provider credentials could not be opened securely."
            mutableMapOf()
        }
        val savedLinkedAccounts = try {
            ProviderAccountLinker.parseLinkedAccountsJson(
                SecureKeyVault.loadLinkedAccountsJson(this, prefs)
            ).toMutableMap()
        } catch (error: Exception) {
            linkedAccountsReadFailure = error.message ?: "Saved linked provider accounts could not be opened securely."
            mutableMapOf()
        }
        secureVaultReadFailure = providerKeysReadFailure ?: linkedAccountsReadFailure
        if (secureVaultReadFailure != null) {
            android.widget.Toast.makeText(
                this,
                "Saved credentials could not be opened securely. Existing encrypted data was preserved; automatic restore was paused.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }

        val savedModels = parseStringMap(prefs.getString("provider_models_json", "{}").orEmpty()).toMutableMap()
        var autoRestoredCount = 0
        var autoRestoredSource = ""
        var launchLockedVaultJson: String? = null
        var launchLockedVaultSource = ""

        val isFreshInstall = !prefs.getBoolean("aether_initialized_v1", false)
        if (ownerDataGate.canAccessOwnerData() && secureVaultReadFailure == null && (savedKeys.isEmpty() || isFreshInstall)) {
            val autoOutcome = SecureKeyVault.tryAutoRestoreOnLaunch(this, prefs)
            val restored = autoOutcome.restored
            if (restored != null && (restored.keys.isNotEmpty() || restored.settings.isNotEmpty() || restored.conversationsJson.isNotBlank())) {
                if (restored.keys.isNotEmpty()) {
                    savedKeys.putAll(restored.keys)
                    SecureKeyVault.saveProviderKeys(this, prefs, savedKeys)
                }

                val restoredLinks = ProviderAccountLinker.parseLinkedAccountsJson(restored.linkedAccountsJson)
                if (restoredLinks.isNotEmpty()) {
                    savedLinkedAccounts.putAll(restoredLinks)
                    SecureKeyVault.saveLinkedAccountsJson(
                        this,
                        prefs,
                        ProviderAccountLinker.serializeLinkedAccountsJson(savedLinkedAccounts)
                    )
                }
                val editor = prefs.edit()
                restored.settings["provider"]?.toString()?.takeIf { it.isNotBlank() }?.let {
                    editor.putString("provider", it)
                }
                restored.settings["provider_models_json"]?.toString()?.takeIf { it.isNotBlank() }?.let {
                    savedModels.putAll(parseStringMap(it))
                    editor.putString("provider_models_json", serializeStringMap(savedModels))
                }
                restored.settings["custom_endpoint_url"]?.toString()?.let { editor.putString("custom_endpoint_url", it) }
                restored.settings["upgrade_service_url"]?.toString()?.let { editor.putString("upgrade_service_url", it) }
                restored.settings["system_prompt"]?.toString()?.let { editor.putString("system_prompt", it) }
                (restored.settings["web_search"] as? Boolean)?.let { editor.putBoolean("web_search", it) }
                (restored.settings["free_only_mode"] as? Boolean)?.let { editor.putBoolean("free_only_mode", it) }
                (restored.settings["automatic_fallback"] as? Boolean)?.let { editor.putBoolean("automatic_fallback", it) }
                (restored.settings["allow_paid_api"] as? Boolean)?.let { editor.putBoolean("allow_paid_api", it) }
                restored.settings["theme_mode"]?.toString()?.takeIf { it.isNotBlank() }?.let { editor.putString("theme_mode", it) }
                (restored.settings["text_scale"] as? Number)?.toFloat()?.let { editor.putFloat("text_scale", it) }
                restored.settings["accent_color"]?.toString()?.takeIf { it.isNotBlank() }?.let { editor.putString("accent_color", it) }
                restored.settings["fallback_priority_csv"]?.toString()?.let { editor.putString("fallback_priority_csv", it) }
                restored.settings["routing_mode"]?.toString()?.takeIf { it.isNotBlank() }?.let { editor.putString("routing_mode", it) }
                editor.putBoolean("aether_initialized_v1", true)
                editor.apply()
                if (restored.conversationsJson.isNotBlank()) {
                    SecureKeyVault.restoreAllConversations(store, restored.conversationsJson)
                }
                if (restored.workspaceDataJson.isNotBlank()) {
                    SecureKeyVault.restoreWorkspaceData(this, restored.workspaceDataJson)
                }
                SecureKeyVault.setFirstLaunchRestorePromptDismissed(prefs, true)
                autoRestoredCount = restored.keys.size
                autoRestoredSource = autoOutcome.sourceLabel
            } else if (!autoOutcome.lockedBackupRawJson.isNullOrBlank()) {
                launchLockedVaultJson = autoOutcome.lockedBackupRawJson
                launchLockedVaultSource = autoOutcome.sourceLabel
            }
        }
        if (isFreshInstall) {
            prefs.edit().putBoolean("aether_initialized_v1", true).apply()
        }
        prefs.getString("gemini_model", "").orEmpty().takeIf { it.isNotBlank() && savedModels["gemini"].isNullOrBlank() }?.let { savedModels["gemini"] = it }
        prefs.getString("openai_model", "").orEmpty().takeIf { it.isNotBlank() && savedModels["openai"].isNullOrBlank() }?.let {
            savedModels["openai"] = it
        }

        setContent {
            val callbackUri by incomingOAuthUriState
            val sharedTextPayload by incomingSharedTextState
            val sharedUrisPayload by incomingSharedUrisState
            var themeModeState by remember { mutableStateOf(prefs.getString("theme_mode", "system").orEmpty().ifBlank { "system" }) }
            var textScaleState by remember { mutableStateOf(prefs.getFloat("text_scale", 1.0f).coerceIn(0.85f, 1.45f)) }
            var accentColorState by remember { mutableStateOf(prefs.getString("accent_color", "violet").orEmpty().ifBlank { "violet" }) }
            var voiceStyle by remember { mutableStateOf(prefs.getString("voice_style", "natural").orEmpty().ifBlank { "natural" }) }
            var attitudeStyle by remember { mutableStateOf(prefs.getString("attitude_style", "balanced").orEmpty().ifBlank { "balanced" }) }
            var personalityPreset by remember { mutableStateOf(prefs.getString("personality_preset", "assistant").orEmpty().ifBlank { "assistant" }) }
            var responseStyle by remember { mutableStateOf(prefs.getString("response_style", "balanced").orEmpty().ifBlank { "balanced" }) }
            val proactiveFollowUpsState = remember { mutableStateOf(prefs.getBoolean("proactive_followups", false)) }
    var proactiveFollowUps by proactiveFollowUpsState
            val allowAdultContentState = remember { mutableStateOf(prefs.getBoolean("allow_adult_content", false)) }
    var allowAdultContent by allowAdultContentState
            var tipsEnabled by remember { mutableStateOf(prefs.getBoolean("show_chat_tips", false)) }
            var hoverTipVisible by remember { mutableStateOf(false) }
            NousTheme(
                themeMode = themeModeState,
                textScale = textScaleState,
                accentId = accentColorState
            ) {
                NousApp(
                    initialProvider = ProviderCatalog.resolveStartupProvider(
                        savedProviderId = prefs.getString("provider", ""),
                        configuredKeys = savedKeys,
                        localRuntimeAvailable = LocalEngineHolder.isAvailable
                    ),
                    initialProviderKeys = savedKeys,
                    initialLinkedAccounts = savedLinkedAccounts,
                    initialProviderModels = savedModels,
                    initialCustomEndpointUrl = prefs.getString("custom_endpoint_url", "").orEmpty().let { if (it.contains("api.example.com", ignoreCase = true)) "" else it },
                    initialUpdateServiceUrl = prefs.getString("upgrade_service_url", "").orEmpty(),
                    initialInstructions = prefs.getString("system_prompt", "").orEmpty(),
                    initialWebSearch = prefs.getBoolean("web_search", true),
                    initialFreeOnlyMode = prefs.getBoolean("free_only_mode", true),
                    initialAutomaticFallback = prefs.getBoolean("automatic_fallback", true),
                    initialAllowPaidApi = prefs.getBoolean("allow_paid_api", false),
                    initialFallbackOrder = prefs.getString("fallback_priority_csv", "")
                        .orEmpty()
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotBlank() },
                    initialThemeMode = themeModeState,
                    initialTextScale = textScaleState,
                    initialAccentColor = accentColorState,
                    onAppearanceChanged = { newTheme, newScale, newAccent ->
                        themeModeState = newTheme
                        textScaleState = newScale
                        accentColorState = newAccent
                        prefs.edit()
                            .putString("theme_mode", newTheme)
                            .putFloat("text_scale", newScale)
                            .putString("accent_color", newAccent)
                            .apply()
                    },
                    initialConversationId = startId,
                    initialMessages = if (ownerDataGate.canAccessOwnerData()) store.load(startId) else emptyList(),
                    oauthCallbackUri = callbackUri,
                    onConsumeOAuthCallback = { incomingOAuthUriState.value = null },
                    incomingSharedText = sharedTextPayload,
                    incomingSharedUris = sharedUrisPayload,
                    onConsumeIncomingShare = {
                        incomingSharedTextState.value = null
                        incomingSharedUrisState.value = emptyList()
                    },
                    initialAutoRestoredCount = autoRestoredCount,
                    initialAutoRestoredSource = autoRestoredSource,
                    initialLockedVaultJson = launchLockedVaultJson,
                    initialLockedVaultSource = launchLockedVaultSource,
                    voiceStyle = voiceStyle,
                    onVoiceStyleChanged = { v ->
                        voiceStyle = v
                        prefs.edit().putString("voice_style", v).apply()
                    },
                    attitudeStyle = attitudeStyle,
                    onAttitudeStyleChanged = { a ->
                        attitudeStyle = a
                        prefs.edit().putString("attitude_style", a).apply()
                    },
                    personalityPreset = personalityPreset,
                    onPersonalityPresetChanged = { p ->
                        personalityPreset = p
                        prefs.edit().putString("personality_preset", p).apply()
                    },
                    responseStyle = responseStyle,
                    onResponseStyleChanged = { r ->
                        responseStyle = r
                        prefs.edit().putString("response_style", r).apply()
                    },
                    proactiveFollowUps = proactiveFollowUps,
                    onToggleProactiveFollowUps = { f ->
                        proactiveFollowUps = f
                        prefs.edit().putBoolean("proactive_followups", f).apply()
                    },
                    allowAdultContent = allowAdultContent,
                    onToggleAdultContent = { allowed ->
                        allowAdultContent = allowed
                        prefs.edit().putBoolean("allow_adult_content", allowed).apply()
                    },
                    isProviderKeysVaultReadable = {
                        providerKeysReadFailure == null
                    },
                    isLinkedAccountsVaultReadable = {
                        linkedAccountsReadFailure == null
                    },
                    isCredentialVaultHealthy = {
                        secureVaultReadFailure == null && !SecureKeyVault.hasUnresolvedSystemRestoreRollback(this)
                    },
                    onReloadCredentialVault = {
                        // A readable ciphertext is not sufficient while a nonterminal restore
                        // journal can still replay the old preferences over a newly saved key.
                        SecureKeyVault.recoverPendingSystemRestore(this, store)
                        check(!SecureKeyVault.hasUnresolvedSystemRestoreRollback(this)) {
                            "A previous backup restore still has an unresolved rollback. Credential writes remain disabled until rollback is durably finalized."
                        }
                        val freshKeys = try {
                            SecureKeyVault.loadProviderKeys(this, prefs).toMap().also {
                                providerKeysReadFailure = null
                            }
                        } catch (error: Exception) {
                            providerKeysReadFailure = error.message ?: "Saved provider credentials could not be reloaded securely."
                            emptyMap()
                        }
                        val freshLinked = try {
                            ProviderAccountLinker.parseLinkedAccountsJson(
                                SecureKeyVault.loadLinkedAccountsJson(this, prefs)
                            ).also {
                                linkedAccountsReadFailure = null
                            }
                        } catch (error: Exception) {
                            linkedAccountsReadFailure = error.message ?: "Saved linked provider accounts could not be reloaded securely."
                            emptyMap()
                        }
                        secureVaultReadFailure = providerKeysReadFailure ?: linkedAccountsReadFailure
                        freshKeys to freshLinked
                    },
                    onRestoreRollbackReadState = { providerFailed, linkedFailed ->
                        providerKeysReadFailure = if (providerFailed) providerKeysReadFailure ?: "Provider credential state could not be verified after restore rollback." else null
                        linkedAccountsReadFailure = if (linkedFailed) linkedAccountsReadFailure ?: "Linked-account credential state could not be verified after restore rollback." else null
                        secureVaultReadFailure = providerKeysReadFailure ?: linkedAccountsReadFailure
                    },
                    showChatTips = tipsEnabled,
                    onToggleChatTips = { enabled ->
                        tipsEnabled = enabled
                        hoverTipVisible = false
                        prefs.edit().putBoolean("show_chat_tips", enabled).apply()
                    },
                    onChatTipsRestored = { committedValue ->
                        // Restore has already committed the authoritative preference; publish only.
                        tipsEnabled = committedValue
                        hoverTipVisible = false
                    },
                    onSaveSettings = { provider, keysMap, linkedMap, modelsMap, customUrl, updateUrl, instructions, webSearch, freeOnly, autoFallback, allowPaid, fallbackOrderList, allowVerifiedCredentialRecovery, saveCredentials, onProviderKeysCommitted, onLinkedAccountsCommitted ->
                        val credentialSaveErrors = mutableListOf<String>()
                        fun refreshCommittedProviderKeys() {
                            runCatching { SecureKeyVault.loadProviderKeys(this, prefs) }
                                .onSuccess { persisted ->
                                    providerKeysReadFailure = null
                                    secureVaultReadFailure = linkedAccountsReadFailure
                                    onProviderKeysCommitted(persisted)
                                }
                                .onFailure { readError ->
                                    providerKeysReadFailure = readError.message
                                        ?: "Provider credentials were written but could not be verified on read-back."
                                    secureVaultReadFailure = providerKeysReadFailure ?: linkedAccountsReadFailure
                                    credentialSaveErrors += "Provider credential read-back failed: " + (readError.message ?: "secure vault unavailable")
                                }
                        }
                        fun refreshCommittedLinkedAccounts() {
                            runCatching {
                                ProviderAccountLinker.parseLinkedAccountsJson(
                                    SecureKeyVault.loadLinkedAccountsJson(this, prefs)
                                )
                            }.onSuccess { persisted ->
                                linkedAccountsReadFailure = null
                                secureVaultReadFailure = providerKeysReadFailure
                                onLinkedAccountsCommitted(persisted)
                            }.onFailure { readError ->
                                linkedAccountsReadFailure = readError.message
                                    ?: "Linked provider accounts were written but could not be verified on read-back."
                                secureVaultReadFailure = providerKeysReadFailure ?: linkedAccountsReadFailure
                                credentialSaveErrors += "Linked-account read-back failed: " + (readError.message ?: "secure vault unavailable")
                            }
                        }
                        if (saveCredentials) runCatching {
                            if (allowVerifiedCredentialRecovery) {
                                SecureKeyVault.saveProviderKeysFromVerifiedRestore(
                                    this, prefs, keysMap,
                                    replaceUnreadableExisting = providerKeysReadFailure != null
                                )
                            } else {
                                SecureKeyVault.saveProviderKeys(
                                    this, prefs, keysMap,
                                    startupReadFailureActive = providerKeysReadFailure != null
                                )
                            }
                        }.onSuccess {
                            refreshCommittedProviderKeys()
                        }.onFailure { err ->
                            credentialSaveErrors += err.message ?: "Provider credentials could not be saved."
                            // The encrypted blob can commit before a later cleanup step fails.
                            // Re-read the authoritative domain before any later full-map writer.
                            refreshCommittedProviderKeys()
                        }
                        if (saveCredentials) runCatching {
                            val linkedJson = ProviderAccountLinker.serializeLinkedAccountsJson(linkedMap)
                            if (allowVerifiedCredentialRecovery) {
                                SecureKeyVault.saveLinkedAccountsJsonFromVerifiedRestore(
                                    this, prefs, linkedJson,
                                    replaceUnreadableExisting = linkedAccountsReadFailure != null
                                )
                            } else {
                                SecureKeyVault.saveLinkedAccountsJson(
                                    this, prefs, linkedJson,
                                    startupReadFailureActive = linkedAccountsReadFailure != null
                                )
                            }
                        }.onSuccess {
                            refreshCommittedLinkedAccounts()
                        }.onFailure { err ->
                            credentialSaveErrors += err.message ?: "Linked provider accounts could not be saved."
                            // Reconcile this domain independently if persistence committed before cleanup failed.
                            refreshCommittedLinkedAccounts()
                        }
                        if (credentialSaveErrors.isNotEmpty()) {
                            android.widget.Toast.makeText(
                                this,
                                credentialSaveErrors.joinToString("\n"),
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                        }
                        val nonCredentialSettingsSaved = prefs.edit()
                            .putString("provider", provider)
                            .putString("provider_models_json", serializeStringMap(modelsMap))
                            .putString("gemini_model", modelsMap["gemini"] ?: "gemini-3.5-flash")
                            .putString("openai_model", modelsMap["openai"] ?: "gpt-6-luna")
                            .putString("custom_endpoint_url", customUrl)
                            .putString("upgrade_service_url", updateUrl)
                            .putString("system_prompt", instructions)
                            .putBoolean("web_search", webSearch)
                            .putBoolean("free_only_mode", freeOnly)
                            .putBoolean("automatic_fallback", autoFallback)
                            .putBoolean("allow_paid_api", allowPaid)
                            .putString("fallback_priority_csv", fallbackOrderList.joinToString(","))
                            .putString("theme_mode", themeModeState)
                            .putFloat("text_scale", textScaleState)
                            .putString("accent_color", accentColorState)
                            .commit()
                        // Do not report a credential save as successful when either secure domain rejected it.
                        credentialSaveErrors.isEmpty() && nonCredentialSettingsSaved
                    },
                    store = store,
                    ownerDataGate = ownerDataGate,
                    guestSessionManager = guestSessionManager,
                    agentToolRuntime = nousAgentToolRuntime
                )
            }
        }
    }
}

internal fun serializeMessages(messages: List<ChatMessage>): String {
    val array = JSONArray()
    var previewBudget = 700 * 1024
    messages.takeLast(300).forEach { message ->
        val images = JSONArray()
        message.images.forEach { image ->
            val estimatedBytes = image.previewBase64.length * 3 / 4
            val keepPreview = image.previewBase64.isNotBlank() && estimatedBytes <= previewBudget
            if (keepPreview) previewBudget -= estimatedBytes
            images.put(JSONObject().put("mimeType", image.mimeType).put("label", image.label)
                .put("previewBase64", if (keepPreview) image.previewBase64 else ""))
        }
        array.put(
            JSONObject()
                .put("id", message.id)
                .put("text", message.text)
                .put("fromUser", message.fromUser)
                .put("timestamp", message.timestamp)
                .put("images", images)
                .put("providerName", message.providerName)
                .put("modelId", message.modelId)
                .put("didFailOver", message.didFailOver)
                .put("routingModeLabel", message.routingModeLabel)
                .put("plannedRouteOrder", message.plannedRouteOrder)
                .put("eligibleRouteCount", message.eligibleRouteCount)
                .put("routeExecutionTrace", message.routeExecutionTrace)
                .put("fallbackReason", message.fallbackReason)
                .put("actualModelId", message.actualModelId)
                .put("actualProviderName", message.actualProviderName)
                .put("requestId", message.requestId)
                .put("promptTokens", message.promptTokens)
                .put("completionTokens", message.completionTokens)
                .put("totalTokens", message.totalTokens)
                .put("costCredits", message.costCredits)
                .put("sourceContextSummary", message.sourceContextSummary)
                .put("toolExecutionTrace", message.toolExecutionTrace)
                .put("toolProposalTrace", message.toolProposalTrace)
        )
    }
    return array.toString()
}

internal fun loadMessages(raw: String): List<ChatMessage> = runCatching {
    val array = JSONArray(raw)
    (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        val imageArray = item.optJSONArray("images") ?: JSONArray()
        val images = (0 until imageArray.length()).mapNotNull { i ->
            val image = imageArray.optJSONObject(i) ?: return@mapNotNull null
            ImageAttachment("", image.optString("mimeType", "image/jpeg"), image.optString("previewBase64"), image.optString("label"))
        }
        ChatMessage(
            id = item.optLong("id", System.nanoTime() + index),
            text = item.optString("text"),
            fromUser = item.optBoolean("fromUser"),
            timestamp = item.optLong("timestamp", System.currentTimeMillis()),
            images = images,
            providerName = item.optString("providerName", ""),
            modelId = item.optString("modelId", ""),
            didFailOver = item.optBoolean("didFailOver", false),
            routingModeLabel = item.optString("routingModeLabel", ""),
            plannedRouteOrder = item.optString("plannedRouteOrder", ""),
            eligibleRouteCount = item.optInt("eligibleRouteCount", 0),
            routeExecutionTrace = item.optString("routeExecutionTrace", ""),
            fallbackReason = item.optString("fallbackReason", ""),
            actualModelId = item.optString("actualModelId", ""),
            actualProviderName = item.optString("actualProviderName", ""),
            requestId = item.optString("requestId", ""),
            promptTokens = if(item.has("promptTokens")&&!item.isNull("promptTokens")) item.optLong("promptTokens") else null,
            completionTokens = if(item.has("completionTokens")&&!item.isNull("completionTokens")) item.optLong("completionTokens") else null,
            totalTokens = if(item.has("totalTokens")&&!item.isNull("totalTokens")) item.optLong("totalTokens") else null,
            costCredits = item.optString("costCredits", ""),
            sourceContextSummary = com.aetherai.app.data.DiagnosticExportRedactor.redact(item.optString("sourceContextSummary", ""), maxChars = 12_000),
            toolExecutionTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(item.optString("toolExecutionTrace", ""), maxChars = 4_000),
            toolProposalTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(item.optString("toolProposalTrace", ""), maxChars = 2_000)
        ).takeIf { it.text.isNotBlank() || it.images.isNotEmpty() }
    }
}.getOrDefault(emptyList())

private const val MAX_SOURCE_IMAGE_BYTES = 50L * 1024L * 1024L
private const val MAX_COMPRESSED_IMAGE_BYTES = 5 * 1024 * 1024
private const val MAX_TOTAL_IMAGE_BYTES = 14 * 1024 * 1024
private const val MAX_IMAGES_PER_PROMPT = 5

private const val MAX_SOURCE_PIXELS = 150_000_000L

/** Reads a stream in chunks and stops as soon as the size limit is exceeded, so oversized files never fill memory. */
private fun readBounded(resolver: android.content.ContentResolver, uri: Uri, limit: Long, tooLarge: String = "That image is larger than 50 MB. Choose a smaller original."): ByteArray {
    val input = resolver.openInputStream(uri) ?: throw IllegalStateException("Unable to read selected image")
    input.use { stream ->
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            total += read
            require(total <= limit) { tooLarge }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }
}

private fun decodeSampled(bytes: ByteArray, maxDimension: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    require(bounds.outWidth.toLong() * bounds.outHeight <= MAX_SOURCE_PIXELS) { "That image has too many pixels to process safely. Choose a smaller original." }
    var sample = 1
    while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
}

/** Keeps original bytes when already reasonably sized; otherwise recompresses without resizing first. */
private fun prepareImage(context: android.content.Context, uri: Uri): ImageAttachment {
    val resolver = context.contentResolver
    val original = readBounded(resolver, uri, MAX_SOURCE_IMAGE_BYTES)
    val sourceMime = resolver.getType(uri) ?: "image/jpeg"
    val supported = sourceMime in listOf("image/jpeg", "image/png", "image/webp")
    val finalBytes: ByteArray
    val finalMime: String
    if (original.size <= MAX_COMPRESSED_IMAGE_BYTES && supported) {
        finalBytes = original
        finalMime = sourceMime
    } else {
        val bitmap = decodeSampled(original, 4096)
            ?: throw IllegalArgumentException("This image format could not be decoded on this device.")
        var working = bitmap
        var quality = 92
        var compressed: ByteArray
        while (true) {
            val out = ByteArrayOutputStream()
            working.compress(Bitmap.CompressFormat.JPEG, quality, out)
            compressed = out.toByteArray()
            if (compressed.size <= MAX_COMPRESSED_IMAGE_BYTES) break
            if (quality > 55) quality -= 8 else {
                val scaled = Bitmap.createScaledBitmap(working, (working.width * 0.82f).toInt().coerceAtLeast(1), (working.height * 0.82f).toInt().coerceAtLeast(1), true)
                if (working.width <= 256 || working.height <= 256) {
                    throw IllegalArgumentException("Image could not be compressed below 5 MB without excessive quality loss.")
                }
                if (working !== bitmap) working.recycle()
                working = scaled
                quality = 82
            }
        }
        if (working !== bitmap) working.recycle()
        bitmap.recycle()
        finalBytes = compressed
        finalMime = "image/jpeg"
    }
    val previewBitmap = decodeSampled(finalBytes, 1024)
        ?: throw IllegalArgumentException("Could not create an image preview.")
    val preview = Bitmap.createScaledBitmap(previewBitmap, 360.coerceAtMost(previewBitmap.width),
        (previewBitmap.height * (360f / previewBitmap.width)).toInt().coerceAtLeast(1), true)
    val previewOut = ByteArrayOutputStream()
    preview.compress(Bitmap.CompressFormat.JPEG, 72, previewOut)
    if (preview !== previewBitmap) preview.recycle()
    previewBitmap.recycle()
    return ImageAttachment(Base64.encodeToString(finalBytes, Base64.NO_WRAP), finalMime,
        Base64.encodeToString(previewOut.toByteArray(), Base64.NO_WRAP))
}

private val DOCUMENT_MIME_TYPES = DocumentExtractor.SUPPORTED_MIME_TYPES
private const val MAX_DOCUMENT_BYTES = 10L * 1024L * 1024L

/** Reads a PDF, DOCX, XLSX, or plain-text file. Extracts local text for all providers while preserving original bytes. */
private fun prepareDocument(context: android.content.Context, uri: Uri): ImageAttachment {
    val resolver = context.contentResolver
    val name = resolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    } ?: "Document"
    val reported = resolver.getType(uri).orEmpty()
    val mime = DocumentExtractor.resolveMimeType(name, reported)
    val bytes = readBounded(resolver, uri, MAX_DOCUMENT_BYTES, "$name is larger than 10 MB. Choose a smaller file.")
    require(bytes.isNotEmpty()) { "$name is empty." }
    return ImageAttachment(Base64.encodeToString(bytes, Base64.NO_WRAP), mime, "", name)
}

@Composable
private fun DocChip(label: String, mimeType: String = "") {
    val formatBadge = remember(label, mimeType) {
        DocumentExtractor.formatLabelFor(label.ifBlank { "Document" }, mimeType)
    }
    Surface(color = Color(0xFF243653), shape = RoundedCornerShape(10.dp)) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Description, null, tint = Cyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = formatBadge,
                color = Cyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(Cyan.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(label.ifBlank { "Document" }, color = OnInk, fontSize = 12.sp, maxLines = 1, modifier = Modifier.widthIn(max = 150.dp))
        }
    }
}

@Composable
private fun NousTheme(
    themeMode: String = "system",
    textScale: Float = 1.0f,
    accentId: String = "violet",
    content: @Composable () -> Unit
) {
    val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val accentPreset = NousAccentPreset.fromId(accentId)
    val customColor = NousAccentPreset.parseCustomColor(accentId)
    val uiConfig = NousUiConfig(
        isDark = isDark,
        fontScale = textScale.coerceIn(0.85f, 1.45f),
        accent = accentPreset,
        customAccentColor = customColor
    )
    val baseTypography = MaterialTheme.typography
    val s = uiConfig.fontScale
    val scaledTypography = baseTypography.copy(
        displayLarge = baseTypography.displayLarge.copy(fontSize = baseTypography.displayLarge.fontSize * s),
        headlineMedium = baseTypography.headlineMedium.copy(fontSize = baseTypography.headlineMedium.fontSize * s),
        titleLarge = baseTypography.titleLarge.copy(fontSize = baseTypography.titleLarge.fontSize * s),
        titleMedium = baseTypography.titleMedium.copy(fontSize = baseTypography.titleMedium.fontSize * s),
        titleSmall = baseTypography.titleSmall.copy(fontSize = baseTypography.titleSmall.fontSize * s),
        bodyLarge = baseTypography.bodyLarge.copy(fontSize = baseTypography.bodyLarge.fontSize * s),
        bodyMedium = baseTypography.bodyMedium.copy(fontSize = baseTypography.bodyMedium.fontSize * s),
        bodySmall = baseTypography.bodySmall.copy(fontSize = baseTypography.bodySmall.fontSize * s),
        labelLarge = baseTypography.labelLarge.copy(fontSize = baseTypography.labelLarge.fontSize * s),
        labelMedium = baseTypography.labelMedium.copy(fontSize = baseTypography.labelMedium.fontSize * s),
        labelSmall = baseTypography.labelSmall.copy(fontSize = baseTypography.labelSmall.fontSize * s)
    )
    val scheme = if (isDark) {
        darkColorScheme(
            primary = uiConfig.primaryColor,
            onPrimary = Color.White,
            secondary = uiConfig.accentColor,
            onSecondary = NousPalette.VoidBlack,
            background = uiConfig.bgColor,
            onBackground = uiConfig.textPrimary,
            surface = uiConfig.panelColor,
            onSurface = uiConfig.textPrimary,
            surfaceVariant = uiConfig.highlightColor,
            onSurfaceVariant = uiConfig.textMuted,
            outline = uiConfig.borderColor
        )
    } else {
        lightColorScheme(
            primary = uiConfig.primaryColor,
            onPrimary = Color.White,
            secondary = uiConfig.accentColor,
            onSecondary = Color.White,
            background = uiConfig.bgColor,
            onBackground = uiConfig.textPrimary,
            surface = uiConfig.panelColor,
            onSurface = uiConfig.textPrimary,
            surfaceVariant = uiConfig.highlightColor,
            onSurfaceVariant = uiConfig.textMuted,
            outline = uiConfig.borderColor
        )
    }
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? ComponentActivity ?: return@SideEffect
            val transparentArgb = android.graphics.Color.TRANSPARENT
            activity.enableEdgeToEdge(
                statusBarStyle = if (uiConfig.isDark) {
                    SystemBarStyle.dark(transparentArgb)
                } else {
                    SystemBarStyle.light(transparentArgb, transparentArgb)
                },
                navigationBarStyle = if (uiConfig.isDark) {
                    SystemBarStyle.dark(transparentArgb)
                } else {
                    SystemBarStyle.light(transparentArgb, transparentArgb)
                }
            )
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalNousUi provides uiConfig) {
        MaterialTheme(
            colorScheme = scheme,
            typography = scaledTypography,
            content = content
        )
    }
}

private data class ProviderSettingsBindings(
    val context: Context,
    val prefs: SharedPreferences,
    val scope: CoroutineScope,
    val providersMap: Map<String, AiProvider>,
    val selectedProvider: MutableState<String>,
    val providerKeys: MutableState<Map<String, String>>,
    val linkedAccounts: MutableState<Map<String, LinkedProviderAccount>>,
    val pendingOAuthSession: MutableState<PendingOAuthSession?>,
    val oauthStatusBanner: MutableState<String?>,
    val providerModels: MutableState<Map<String, String>>,
    val customEndpointUrl: MutableState<String>,
    val localModelPath: MutableState<String>,
    val localAcceleratorId: MutableState<String>,
    val importedLocalModels: MutableState<List<com.aetherai.app.data.LocalModelFileInfo>>,
    val localEngineStatus: MutableState<String>,
    val localFallbackEnabled: MutableState<Boolean>,
    val showLocalAiAdvantagesDialog: MutableState<Boolean>,
    val showLocalModelGuideDialog: MutableState<Boolean>,
    val showVaultBackupDialog: MutableState<Boolean>,
    val vaultPendingRestoreJson: MutableState<String?>,
    val vaultStatusMsg: MutableState<String?>,
    val showSetupGuide: MutableState<Boolean>,
    val ownerAppLockEnabled: MutableState<Boolean>,
    val appFunctionsEnabled: MutableState<Boolean>,
    val onOwnerAppLockChanged: (Boolean) -> Unit,
    val importLocalModel: () -> Unit,
    val importVault: () -> Unit
)

@Composable
private fun ProviderSettingsSection(bindings: ProviderSettingsBindings) {
    val context = bindings.context
    val prefs = bindings.prefs
    val scope = bindings.scope
    val providersMap = bindings.providersMap
    var selectedProvider by bindings.selectedProvider
    var providerKeys by bindings.providerKeys
    var linkedAccounts by bindings.linkedAccounts
    var pendingOAuthSession by bindings.pendingOAuthSession
    var oauthStatusBanner by bindings.oauthStatusBanner
    var providerModels by bindings.providerModels
    var customEndpointUrl by bindings.customEndpointUrl
    var localModelPath by bindings.localModelPath
    var localAcceleratorId by bindings.localAcceleratorId
    var importedLocalModels by bindings.importedLocalModels
    var localEngineStatus by bindings.localEngineStatus
    var localFallbackEnabled by bindings.localFallbackEnabled
    var showLocalAiAdvantagesDialog by bindings.showLocalAiAdvantagesDialog
    var showLocalModelGuideDialog by bindings.showLocalModelGuideDialog
    var showVaultBackupDialog by bindings.showVaultBackupDialog
    var vaultPendingRestoreJson by bindings.vaultPendingRestoreJson
    var vaultStatusMsg by bindings.vaultStatusMsg
    var showSetupGuide by bindings.showSetupGuide
    var ownerAppLockEnabled by bindings.ownerAppLockEnabled
    var appFunctionsEnabled by bindings.appFunctionsEnabled
    val currentSpec = ProviderCatalog.byId(selectedProvider)
    val currentModel = providerModels[currentSpec.id].orEmpty().ifBlank { currentSpec.defaultModel }
    val currentKey = providerKeys[currentSpec.id].orEmpty()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = Panel, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xFF26344D))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("App Lock", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Require your owner PIN only after the phone screen locks", color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                    Switch(checked = ownerAppLockEnabled, onCheckedChange = { bindings.onOwnerAppLockChanged(it) })
                }
                Text("When off, NOUS stays unlocked while you switch apps, open files, or use Android's document picker. Your phone's own screen lock is unchanged.", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }
        Surface(color = Panel, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xFF26344D))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text("Connected assistants", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Allow compatible Android assistants, including Gemini where supported by your device, to use NOUS public research tools while your owner session is unlocked.", color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                    Switch(
                        checked = appFunctionsEnabled,
                        enabled = android.os.Build.VERSION.SDK_INT >= 36 &&
                            com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context),
                        onCheckedChange = { enabled ->
                            if (com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context)) {
                                scope.launch {
                                    val bridge = com.aetherai.app.agent.NousAppFunctionRuntimeBridge
                                    val generation = bridge.beginAvailabilityRequest(context, enabled)
                                    if (generation == null) {
                                        appFunctionsEnabled = false
                                        android.widget.Toast.makeText(
                                            context,
                                            if (enabled) "NOUS could not safely save the Connected assistants setting. It remains off."
                                            else "NOUS blocked Connected assistants for this session, but could not persist the opt-out. Check device storage before restarting.",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                        return@launch
                                    }
                                    if (!enabled) appFunctionsEnabled = false
                                    val availabilityUpdated = bridge.applyFunctionAvailability(context, enabled, generation)
                                    if (!bridge.isCurrentAvailabilityRequest(generation)) return@launch
                                    if (enabled && availabilityUpdated) {
                                        appFunctionsEnabled = true
                                    } else if (enabled) {
                                        appFunctionsEnabled = false
                                        android.widget.Toast.makeText(
                                            context,
                                            "Android assistant integration could not be enabled on this device. NOUS kept it off.",
                                            android.widget.Toast.LENGTH_LONG
                                        ).show()
                                        val disableGeneration = bridge.beginAvailabilityRequest(context, false)
                                        if (disableGeneration != null) {
                                            bridge.applyFunctionAvailability(context, false, disableGeneration)
                                        }
                                    } else {
                                        appFunctionsEnabled = false
                                        if (!enabled && !availabilityUpdated) {
                                            android.widget.Toast.makeText(
                                                context,
                                                "NOUS blocked connected-assistant calls in this session and attempted to disable Android registrations, but could not verify durable opt-out. Keep the feature off and check device storage before restarting.",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }
                        }
                    )
                }
                Text("Default off. Exposes only free, read-only public web search and HTTPS source previews. No chats, credentials, private files, contacts or write actions.", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }
        Text("AI Provider", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ProviderCatalog.builtIn.forEach { spec ->
                val hasKey = !providerKeys[spec.id].isNullOrBlank()
                FilterChip(
                    selected = selectedProvider == spec.id,
                    onClick = { selectedProvider = spec.id },
                    label = {
                        Text(
                            if (hasKey) "${spec.displayName} ✓" else spec.displayName,
                            fontSize = 13.sp
                        )
                    }
                )
            }
        }
    }

    var modelDropdownExpanded by remember(currentSpec.id) { mutableStateOf(false) }
    var fetchedLiveModels by remember(currentSpec.id) { mutableStateOf(if (currentSpec.id == "openrouter") OpenRouterModelCatalog.allModels().map { it.id } else emptyList()) }
    var fetchingModels by remember(currentSpec.id) { mutableStateOf(false) }
    val mergedPresets = remember(currentSpec.id, fetchedLiveModels) {
        val existingIds = currentSpec.presetModels.map { it.id }.toSet()
        val extras = fetchedLiveModels.filterNot { it in existingIds }.map { id ->
            val live = if (currentSpec.id == "openrouter") OpenRouterModelCatalog.allModels().firstOrNull { it.id == id } else null
            val tier = if (currentSpec.id == "openrouter") live?.tier ?: ModelBillingTier.UNKNOWN else if (ProviderCatalog.isModelFreeTier(currentSpec.id, id)) ModelBillingTier.FREE else ModelBillingTier.UNKNOWN
            val label = when(tier) { ModelBillingTier.FREE -> "Free · price verified"; ModelBillingTier.PAID -> "Paid"; ModelBillingTier.UNKNOWN -> "Pricing unverified" }
            ModelPreset(id, (live?.name?.takeIf { it.isNotBlank() } ?: id) + " (" + label + ")", tier == ModelBillingTier.FREE)
        }
        currentSpec.presetModels + extras
    }
    var useCustomModelId by remember(currentSpec.id, currentModel, mergedPresets) {
        mutableStateOf(mergedPresets.none { it.id == currentModel })
    }
    val selectedPreset = mergedPresets.firstOrNull { it.id == currentModel }
    val currentModelTier = NousSecurityHardening.classifyModelBillingTier(currentSpec.id, currentModel)
    val currentModelTierLabel = when(currentModelTier) { ModelBillingTier.FREE -> "Free · price verified"; ModelBillingTier.PAID -> "Paid API"; ModelBillingTier.UNKNOWN -> "Pricing unverified" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Model", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(
                currentModelTierLabel,
                color = Cyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { modelDropdownExpanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (useCustomModelId) "Custom: $currentModel" else (selectedPreset?.label ?: currentModel),
                            color = OnInk,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = currentModel,
                            color = Muted,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                    NousCustomIcon(type = NousIconType.CHEVRON_DOWN, tint = Cyan, size = 22.dp)
                }
            }
            DropdownMenu(
                expanded = modelDropdownExpanded,
                onDismissRequest = { modelDropdownExpanded = false },
                modifier = Modifier.background(Color(0xFF1B253E)).heightIn(max = 340.dp)
            ) {
                mergedPresets.forEach { preset ->
                    val presetInput = if (currentSpec.id == "openrouter") OpenRouterModelCatalog.inputModalitiesFor(preset.id) else emptySet()
                    val presetOutput = if (currentSpec.id == "openrouter") OpenRouterModelCatalog.outputModalitiesFor(preset.id) else emptySet()
                    val presetCapabilities = if (currentSpec.id == "openrouter" && OpenRouterModelCatalog.isFresh()) {
                        com.aetherai.app.data.OpenRouterModelCapabilityFormatter.labels(
                            presetInput, presetOutput, OpenRouterModelCatalog.supportsTools(preset.id),
                            OpenRouterModelCatalog.contextLengthFor(preset.id),
                            OpenRouterModelCatalog.maxCompletionTokensFor(preset.id)
                        )
                    } else emptyList()
                    DropdownMenuItem(
                        text = {
                            Column(Modifier.padding(vertical = 2.dp)) {
                                Text(
                                    preset.label,
                                    color = if (preset.id == currentModel) Cyan else Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = if (preset.id == currentModel) FontWeight.SemiBold else FontWeight.Normal
                                )
                                Text(preset.id, color = Muted, fontSize = 12.sp)
                                if (presetCapabilities.isNotEmpty()) {
                                    Text(presetCapabilities.joinToString(" · "), color = Cyan, fontSize = 10.sp, maxLines = 1)
                                }
                            }
                        },
                        onClick = {
                            providerModels = providerModels + (currentSpec.id to preset.id)
                            useCustomModelId = false
                            modelDropdownExpanded = false
                        }
                    )
                }
                HorizontalDivider(color = Color(0xFF2B3858))
                DropdownMenuItem(
                    text = { Text("Enter custom model ID…", color = Cyan, fontSize = 14.sp) },
                    onClick = {
                        useCustomModelId = true
                        modelDropdownExpanded = false
                    }
                )
            }
        }

        if (useCustomModelId) {
            OutlinedTextField(
                value = currentModel,
                onValueChange = { newModel -> providerModels = providerModels + (currentSpec.id to newModel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Custom Model ID") }
            )
        }

        if (currentSpec.id == "openrouter") {
            val capabilityFresh = OpenRouterModelCatalog.isFresh()
            val inputModalities = OpenRouterModelCatalog.inputModalitiesFor(currentModel)
            val outputModalities = OpenRouterModelCatalog.outputModalitiesFor(currentModel)
            val contextLength = OpenRouterModelCatalog.contextLengthFor(currentModel)
            val maxCompletion = OpenRouterModelCatalog.maxCompletionTokensFor(currentModel)
            val capabilityLabels = com.aetherai.app.data.OpenRouterModelCapabilityFormatter.labels(
                inputModalities = inputModalities,
                outputModalities = outputModalities,
                supportsTools = OpenRouterModelCatalog.supportsTools(currentModel),
                contextLength = contextLength,
                maxCompletionTokens = maxCompletion
            )
            Column(
                Modifier.fillMaxWidth().background(Color(0xFF14243A), RoundedCornerShape(12.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Model capabilities", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (capabilityFresh) "Catalog verified" else "Refresh required",
                        color = if (capabilityFresh) Color(0xFF7DD3A7) else Color(0xFFFFC66D),
                        fontSize = 10.sp
                    )
                }
                if (!capabilityFresh || inputModalities.isEmpty()) {
                    Text(
                        "Capability metadata is unavailable or stale. Refresh the live catalog before relying on vision, audio, video, tool or context-limit claims.",
                        color = Muted, fontSize = 11.sp, lineHeight = 15.sp
                    )
                } else {
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        capabilityLabels.forEach { label ->
                            Text(
                                label,
                                modifier = Modifier.background(Color(0xFF203653), RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 5.dp),
                                color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Text("Input: " + inputModalities.sorted().joinToString(" · ") +
                        "    Output: " + outputModalities.sorted().joinToString(" · "),
                        color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                }
            }
        }

        if (currentSpec.isCustomEndpoint) {
            OutlinedTextField(
                value = customEndpointUrl,
                onValueChange = { customEndpointUrl = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Chat Completions URL") }
            )
        }

        if (currentSpec.id == "local_device") {
            val hwReport = remember { LocalDeviceProvider.inspectHardware(context) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalNousUi.current.highlightColor, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        "On-Device NPU / GPU Runtime (LiteRT-LM)",
                        color = Cyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showLocalModelGuideDialog = true },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f))
                        ) {
                            Text("Sizes & Guide", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        OutlinedButton(
                            onClick = { showLocalAiAdvantagesDialog = true },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, NousPalette.SoftLavender.copy(alpha = 0.45f))
                        ) {
                            Text("Why Use?", color = NousPalette.SoftLavender, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Text(
                    "Chipset: ${hwReport.socSummary} · RAM: ${hwReport.availableRamMb} MB free / ${hwReport.totalRamMb} MB total",
                    color = OnInk,
                    fontSize = 12.sp
                )
                Text(
                    "Engine Status: $localEngineStatus",
                    color = Muted,
                    fontSize = 11.sp
                )
                Text("Hardware Accelerator Priority", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LocalAcceleratorMode.entries.forEach { mode ->
                        FilterChip(
                            selected = localAcceleratorId == mode.id,
                            onClick = {
                                localAcceleratorId = mode.id
                                prefs.edit().putString("local_accelerator_mode", mode.id).apply()
                                LocalEngineHolder.unload()
                                localEngineStatus = LocalEngineHolder.currentStatusLabel()
                            },
                            label = { Text(mode.label, fontSize = 11.sp) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { bindings.importLocalModel() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Import .litertlm Model", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            LocalEngineHolder.unload()
                            localEngineStatus = LocalEngineHolder.currentStatusLabel()
                            android.widget.Toast.makeText(context, "Local model unloaded from RAM", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("Unload RAM", fontSize = 12.sp, color = Cyan)
                    }
                }
                if (importedLocalModels.isEmpty()) {
                    Text(
                        "0 MB installed (optional — not required to run your phone or NOUS). Your chipset (${hwReport.socSummary}) is already active for on-device compute; only import a .litertlm file if you want offline local LLM inference.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                val activeIntrospection = remember(localModelPath, importedLocalModels) {
                    LocalDeviceProvider.inspectLocalModelFile(context, localModelPath)
                        ?: importedLocalModels.firstOrNull()?.let {
                            LocalDeviceProvider.inspectLocalModelFile(context, it.absolutePath)
                        }
                }
                activeIntrospection?.let { info ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            "${info.formatLabel} · Est. RAM: ~${info.estimatedRamFootprintMb} MB",
                            color = Cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            info.recommendationNote,
                            color = if (info.fitsComfortablyInRam) Muted else Color(0xFFFBBF24),
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
                val resolvedActivePath = LocalDeviceProvider.resolveModelFilePath(
                    context,
                    localModelPath,
                    providerModels["local_device"].orEmpty()
                )
                TextButton(
                    onClick = {
                        val hwNow = LocalDeviceProvider.inspectHardware(context)
                        val msg = if (resolvedActivePath != null) {
                            val f = java.io.File(resolvedActivePath)
                            "Local ready: ${f.name} (${LocalDeviceProvider.formatByteSize(f.length())}) · Backend: ${hwNow.recommendedBackend.label} · Free RAM: ${hwNow.availableRamMb} MB"
                        } else {
                            "No local model installed (0 MB default). Chipset ${hwNow.socSummary} is ready for built-in tools; import a .litertlm file only if you want offline LLM inference."
                        }
                        localEngineStatus = msg
                        android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
                    },
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text("Verify Local Readiness", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                if (importedLocalModels.isNotEmpty()) {
                    importedLocalModels.forEach { fileInfo ->
                        val isActiveFile = localModelPath == fileInfo.absolutePath
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Panel, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    fileInfo.name,
                                    color = if (isActiveFile) Cyan else OnInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(fileInfo.sizeFormatted, color = Muted, fontSize = 10.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        localModelPath = fileInfo.absolutePath
                                        prefs.edit().putString("local_model_path", fileInfo.absolutePath).apply()
                                        localEngineStatus = "Selected: ${fileInfo.name}"
                                    }
                                ) {
                                    Text(if (isActiveFile) "Active" else "Use", color = Cyan, fontSize = 11.sp)
                                }
                                TextButton(
                                    onClick = {
                                        scope.launch {
                                            val deleted = LocalDeviceProvider.deleteImportedModel(context, fileInfo.absolutePath)
                                            if (deleted) {
                                                if (localModelPath == fileInfo.absolutePath) {
                                                    localModelPath = ""
                                                    localFallbackEnabled = false
                                                    prefs.edit()
                                                        .remove("local_model_path")
                                                        .putBoolean("local_ai_fallback_enabled", false)
                                                        .apply()
                                                }
                                                importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                                localEngineStatus = LocalEngineHolder.currentStatusLabel()
                                            } else {
                                                localEngineStatus = "Model could not be safely deleted; its files and current selection were preserved."
                                            }
                                        }
                                    }
                                ) {
                                    Text("Delete", color = Color(0xFFF87171), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (currentSpec.id != "gemini" && currentKey.isNotBlank()) {
            TextButton(
                enabled = !fetchingModels,
                onClick = {
                    val prov = providersMap[currentSpec.id] as? OpenAiCompatibleProvider ?: return@TextButton
                    fetchingModels = true
                    scope.launch {
                        try {
                            if (currentSpec.id == "openrouter") {
                                val catalog = OpenRouterModelCatalog.refresh(currentKey)
                                OpenRouterModelCatalog.persist(prefs, catalog)
                                fetchedLiveModels = catalog.map { it.id }
                                val free = catalog.count { it.tier == ModelBillingTier.FREE }
                                val paid = catalog.count { it.tier == ModelBillingTier.PAID }
                                val summary = "Verified " + free + " free · " + paid + " paid · " + (catalog.size-free-paid) + " unknown"
                                android.widget.Toast.makeText(context, summary, android.widget.Toast.LENGTH_LONG).show()
                            } else {
                                val ids = prov.fetchAvailableModelIds(currentKey)
                                if (ids.isNotEmpty()) { fetchedLiveModels = ids; android.widget.Toast.makeText(context, "Loaded " + ids.size + " models", android.widget.Toast.LENGTH_SHORT).show() }
                                else android.widget.Toast.makeText(context, "No additional models returned", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(context, "Model refresh failed: " + (e.message?.take(120) ?: "network error"), android.widget.Toast.LENGTH_LONG).show()
                        } finally { fetchingModels = false }
                    }
                }
            ) {
                Text(if (fetchingModels) "Loading models…" else if (currentSpec.id == "openrouter") "Refresh live catalog & verify pricing" else "Refresh model list", color = Cyan, fontSize = 13.sp)
            }
        }
        if (currentSpec.id == "openrouter") {
            val catalog = OpenRouterModelCatalog.allModels()
            val free = catalog.count { it.tier == ModelBillingTier.FREE }; val paid = catalog.count { it.tier == ModelBillingTier.PAID }
            val status = if (OpenRouterModelCatalog.isFresh()) "Verified pricing is current." else "Pricing stale or missing; Free Only blocks OpenRouter until refreshed."
            Text(catalog.size.toString() + " catalog entries · " + free + " verified free · " + paid + " paid. " + status,
                color = if (OpenRouterModelCatalog.isFresh()) Muted else Color(0xFFFFC66D), fontSize = 11.sp, lineHeight = 15.sp)

            val endpointSnapshot = OpenRouterEndpointCatalog.endpointsFor(currentModel)
            val healthRows = endpointSnapshot.filter { it.health.hasMetrics }.take(4)
            Text(
                when {
                    endpointSnapshot.isEmpty() -> "Provider health snapshot unavailable or stale; route eligibility is unchanged."
                    healthRows.isEmpty() -> "OpenRouter returned no health telemetry for this model's provider endpoints."
                    else -> "Provider health snapshot · ${healthRows.size} endpoints with telemetry"
                },
                color = Muted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
            healthRows.forEach { endpoint ->
                Text(
                    com.aetherai.app.ui.OpenRouterEndpointHealthPresentation.row(endpoint),
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }


            var byokConfirmed by remember(currentSpec.id, currentKey) {
                mutableStateOf(OpenRouterByokConfirmation.isConfirmed(prefs, currentKey))
            }
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF17243A), RoundedCornerShape(10.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Switch(
                    checked = byokConfirmed,
                    enabled = currentKey.isNotBlank(),
                    onCheckedChange = { checked ->
                        OpenRouterByokConfirmation.setConfirmed(prefs, currentKey, checked)
                        byokConfirmed = OpenRouterByokConfirmation.isConfirmed(prefs, currentKey)
                    }
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("BYOK safety confirmation", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "I verified no BYOK key can apply to this NOUS API key, or that BYOK keys are restricted to exclude it. BYOK can bill an upstream provider separately. This is an owner attestation, not a remote check; it expires after 15 minutes. Re-confirm after any workspace BYOK change.",
                        color = Muted, fontSize = 10.sp, lineHeight = 14.sp
                    )
                }
            }

            var strictPrivacy by remember(currentSpec.id) {
                mutableStateOf(OpenRouterPrivacyRoutingPolicy.isEnabled(prefs))
            }
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF17243A), RoundedCornerShape(10.dp)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Switch(
                    checked = strictPrivacy,
                    onCheckedChange = { enabled ->
                        OpenRouterPrivacyRoutingPolicy.setEnabled(prefs, enabled)
                        strictPrivacy = OpenRouterPrivacyRoutingPolicy.isEnabled(prefs)
                    }
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Strict provider privacy", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Ask OpenRouter to use only Zero Data Retention endpoints and providers that deny data collection. For stronger protection, set your OpenRouter account or workspace privacy setting to ZDR-only; request-level ZDR can still permit Safety Retention endpoints otherwise. NOUS cannot verify that account setting. Some models may become unavailable; requests fail rather than silently relaxing privacy.",
                        color = Muted, fontSize = 10.sp, lineHeight = 14.sp
                    )
                }
            }

            val ledger = remember(prefs) { com.aetherai.app.data.OpenRouterUsageLedger(prefs) }
            var budgetText by remember { mutableStateOf(ledger.budgetCredits().toString()) }
            val spent = ledger.monthToDateSpendCredits()
            val budget = ledger.budgetCredits()
            val percent = com.aetherai.app.data.OpenRouterBudgetPolicy.warningPercent(spent, budget)
            Text("Monthly OpenRouter credit budget", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = budgetText,
                onValueChange = { value ->
                    budgetText = value.filter { it.isDigit() || it == '.' }.take(12)
                    budgetText.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 }?.let { ledger.setBudgetCredits(it) }
                },
                label = { Text("Maximum credits per month (0 blocks paid models)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("This month: %.4f credits · %d requests · Budget: %.4f credits".format(java.util.Locale.US, spent, ledger.monthToDateRequestCount(), budget),
                color = Muted, fontSize = 11.sp)
            val freeQuota = com.aetherai.app.data.OpenRouterFreeQuotaManager.currentSnapshot()
                ?.takeIf { com.aetherai.app.data.OpenRouterFreeQuotaManager.isFresh() }
            Text(
                freeQuota?.let { "Free-model daily quota: ${it.remaining} of ${it.limit} requests remaining (UTC)." }
                    ?: "Free-model quota not verified. Free Only :free models remain blocked until a fresh key-status check succeeds.",
                color = Muted, fontSize = 11.sp
            )
            if (budget > 0.0 && percent >= 50) {
                val threshold = listOf(100, 90, 75, 50).firstOrNull { percent >= it } ?: 50
                Text("Budget warning: $threshold% used. Paid OpenRouter routes are blocked at 100%.",
                    color = if (threshold >= 90) Color(0xFFFBBF24) else Muted, fontSize = 11.sp)
            } else if (budget <= 0.0) {
                Text("Paid OpenRouter models are blocked until a monthly credit budget is configured and paid use is explicitly authorized.",
                    color = Muted, fontSize = 11.sp)
            }
        }
    }

    val authMeta = ProviderAccountLinker.metadataFor(currentSpec.id)
    val linkedAccount = linkedAccounts[currentSpec.id]
    var showLinkIdentityDialog by remember(currentSpec.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("API Key & Sign-In", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (authMeta.apiKeysPortalUrl.isNotBlank() || authMeta.keySetupSteps.isNotEmpty()) {
                TextButton(
                    onClick = { showSetupGuide = !showSetupGuide },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(if (showSetupGuide) "Hide Help" else "Setup Help", color = Cyan, fontSize = 13.sp)
                }
            }
        }

        if (currentSpec.id != "freeai") {
        OutlinedTextField(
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
        }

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

        if (currentSpec.id == "freeai") {
            var freeAiConnecting by remember(currentSpec.id) { mutableStateOf(false) }
            var freeAiJob by remember(currentSpec.id) { mutableStateOf<kotlinx.coroutines.Job?>(null) }
            var freeAiUserCode by remember(currentSpec.id) { mutableStateOf<String?>(null) }
            val freeAiAttemptGeneration = remember(currentSpec.id) {
                com.aetherai.app.data.AuthorizationAttemptGeneration()
            }
            // A cancelled/older coroutine must never mutate the state of a newer attempt.
            // Invalidate before cancellation and when this provider-settings surface is disposed.
            androidx.compose.runtime.DisposableEffect(currentSpec.id) {
                onDispose {
                    freeAiAttemptGeneration.invalidate()
                    freeAiJob?.cancel()
                    freeAiJob = null
                    freeAiConnecting = false
                    freeAiUserCode = null
                }
            }
            OutlinedButton(
                onClick = {
                    if (freeAiConnecting) {
                        freeAiAttemptGeneration.invalidate()
                        freeAiJob?.cancel()
                        freeAiJob = null
                        freeAiConnecting = false
                        freeAiUserCode = null
                        oauthStatusBanner = "FreeAI connection cancelled. No credential was saved."
                    } else {
                        val attemptId = freeAiAttemptGeneration.begin()
                        freeAiConnecting = true
                        oauthStatusBanner = "Starting FreeAI secure device authorization…"
                        freeAiJob = scope.launch {
                            try {
                                val deviceSession = com.aetherai.app.data.FreeAiDeviceAuthorization.begin()
                                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                if (!freeAiAttemptGeneration.isCurrent(attemptId)) {
                                    throw kotlinx.coroutines.CancellationException("FreeAI authorization attempt was superseded.")
                                }
                                freeAiUserCode = deviceSession.userCode
                                oauthStatusBanner = "Approve NOUS in the FreeAI browser page. Compare the code shown below before approving."
                                androidx.browser.customtabs.CustomTabsIntent.Builder().build()
                                    .launchUrl(context, android.net.Uri.parse(deviceSession.verificationUrl))
                                val issuedToken = com.aetherai.app.data.FreeAiDeviceAuthorization.awaitApproval(deviceSession)
                                kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                if (!freeAiAttemptGeneration.isCurrent(attemptId)) {
                                    throw kotlinx.coroutines.CancellationException("FreeAI authorization attempt was superseded.")
                                }
                                val existingVaultKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                val updatedKeys = existingVaultKeys + ("freeai" to issuedToken)
                                SecureKeyVault.saveProviderKeys(context, prefs, updatedKeys)
                                val persistedKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                if (!SecureKeyVault.providerKeyMapsMatch(updatedKeys, persistedKeys)) {
                                    throw IllegalStateException("FreeAI credential could not be verified in encrypted storage.")
                                }
                                if (!freeAiAttemptGeneration.isCurrent(attemptId)) {
                                    throw kotlinx.coroutines.CancellationException("FreeAI authorization attempt was superseded.")
                                }
                                providerKeys = persistedKeys

                                when (com.aetherai.app.data.FreeAiDeviceAuthorization.verifyToken(issuedToken)) {
                                    com.aetherai.app.data.FreeAiDeviceAuthorization.TokenVerificationDecision.VERIFIED -> {
                                        if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                            oauthStatusBanner = "FreeAI connected. Credential saved securely and test reply verified."
                                            android.widget.Toast.makeText(context, "FreeAI connected", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    com.aetherai.app.data.FreeAiDeviceAuthorization.TokenVerificationDecision.CREDENTIAL_REJECTED -> {
                                        val latestVaultKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                        if (latestVaultKeys["freeai"] == issuedToken) {
                                            val withoutRejectedCredential = latestVaultKeys - "freeai"
                                            SecureKeyVault.saveProviderKeys(context, prefs, withoutRejectedCredential)
                                            val restoredKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                            if (!SecureKeyVault.providerKeyMapsMatch(withoutRejectedCredential, restoredKeys)) {
                                                throw IllegalStateException("Rejected FreeAI credential cleanup could not be verified in encrypted storage.")
                                            }
                                            if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                                providerKeys = restoredKeys
                                            }
                                        }
                                        if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                            oauthStatusBanner = "FreeAI rejected the approved credential. Please reconnect; the rejected credential was not retained."
                                        }
                                    }
                                    com.aetherai.app.data.FreeAiDeviceAuthorization.TokenVerificationDecision.RETRYABLE -> {
                                        if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                            oauthStatusBanner = "FreeAI authorization was saved securely, but its connection test is temporarily unavailable. The credential is retained; retry verification later."
                                        }
                                    }
                                }
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                    oauthStatusBanner = "FreeAI connection failed: ${e.message}"
                                }
                            } finally {
                                if (freeAiAttemptGeneration.isCurrent(attemptId)) {
                                    freeAiConnecting = false
                                    freeAiUserCode = null
                                    freeAiJob = null
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(if (freeAiConnecting) "Waiting for FreeAI approval… (tap to cancel)" else if (currentKey.isNotBlank()) "Reconnect FreeAI" else "Connect FreeAI (Free Models)", color = Cyan, fontSize = 13.sp)
            }
            freeAiUserCode?.let { code ->
                Text("Approval code: $code. Approve only if the code on the FreeAI page matches exactly.", color = Muted, fontSize = 12.sp)
            }
            Text(
                "NOUS uses FreeAI's device authorization, tests the connection, and stores the credential in Android Keystore-backed encrypted storage. Only FreeAI's documented :free models are eligible; paid model IDs are rejected by Free Only routing.",
                color = Muted, fontSize = 11.sp, lineHeight = 15.sp
            )
            Text(
                "Privacy warning: FreeAI routes prompts to third-party model providers. Those providers may receive your prompts and outputs, and some may retain or use inputs for training. Do not send passwords, private keys, sensitive personal information, or confidential material unless you have verified the selected provider's data terms.",
                color = Color(0xFFFBBF24), fontSize = 11.sp, lineHeight = 15.sp
            )
        }

        if (currentSpec.id == "pollinations") {
            var pollConnecting by remember { mutableStateOf(false) }
            var pollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
            var pollUserCode by remember { mutableStateOf<String?>(null) }
            var pollPolicyChecking by remember { mutableStateOf(false) }
            OutlinedButton(
                onClick = {
                    if (pollConnecting) {
                        pollJob?.cancel()
                        pollConnecting = false
                        pollUserCode = null
                        oauthStatusBanner = "Pollinations sign-in cancelled."
                    } else {
                        pollConnecting = true
                        oauthStatusBanner = "Starting Pollinations sign-in…"
                        pollJob = scope.launch {
                            try {
                                val deviceCode = PollinationsDeviceAuth.requestCode()
                                pollUserCode = deviceCode.userCode
                                oauthStatusBanner = "Approve NOUS in the browser page that just opened (code ${deviceCode.userCode}), then come back here."
                                PollinationsDeviceAuth.openApprovalPage(
                                    context,
                                    deviceCode.verificationUriComplete.ifBlank { deviceCode.verificationUri }
                                )
                                val issuedKey = PollinationsDeviceAuth.pollForKey(deviceCode)
                                val policy = com.aetherai.app.data.PollinationsKeyPolicyClient.inspect(issuedKey)
                                policy.freeOnlyBlockReason(emptyList())?.let { throw IllegalStateException(it) }
                                val eligibleModels = com.aetherai.app.data.PollinationsImageModelCatalog.eligibleModelChain(policy)
                                if (eligibleModels.isEmpty()) {
                                    throw IllegalStateException("The key is Quest-only, but it does not allow a currently healthy free image model. No key was saved.")
                                }
                                policy.freeOnlyBlockReason(eligibleModels)?.let { throw IllegalStateException(it) }
                                val existingVaultKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                val updatedKeys = existingVaultKeys + ("pollinations" to issuedKey)
                                SecureKeyVault.saveProviderKeys(context, prefs, updatedKeys)
                                val persistedKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                if (!SecureKeyVault.providerKeyMapsMatch(updatedKeys, persistedKeys)) {
                                    throw IllegalStateException(
                                        "Pollinations credential could not be verified in encrypted storage. Sign-in was not confirmed."
                                    )
                                }
                                providerKeys = persistedKeys
                                val leastPrivilegeNote = policy.leastPrivilegeNotice()?.let { " $it" }.orEmpty()
                                oauthStatusBanner = "Pollinations connected. Quest-only verified; paid balance is disabled.$leastPrivilegeNote"
                                android.widget.Toast.makeText(context, "Pollinations Quest-only access verified", android.widget.Toast.LENGTH_SHORT).show()
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                oauthStatusBanner = "Pollinations sign-in failed: ${e.message}"
                            } finally {
                                pollConnecting = false
                                pollUserCode = null
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    if (pollConnecting) "Waiting for approval… (tap to cancel)" else "Connect Pollinations (Quest-only)",
                    color = Cyan,
                    fontSize = 13.sp
                )
            }
            pollUserCode?.let { code ->
                Text(
                    "Code: $code — if the page asks for it, enter it at enter.pollinations.ai/device",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
            Text(
                "On the approval page, choose Quest-only and keep paid balance disabled. NOUS verifies this before every image request. Keys expire; reconnect when prompted.",
                color = Muted,
                fontSize = 12.sp
            )
            OutlinedButton(
                enabled = currentKey.isNotBlank() && !pollPolicyChecking,
                onClick = {
                    pollPolicyChecking = true
                    scope.launch {
                        try {
                            val policy = com.aetherai.app.data.PollinationsKeyPolicyClient.inspect(currentKey)
                            policy.freeOnlyBlockReason(emptyList())?.let { throw IllegalStateException(it) }
                            val eligibleModels = com.aetherai.app.data.PollinationsImageModelCatalog.eligibleModelChain(policy)
                            if (eligibleModels.isEmpty()) throw IllegalStateException("No healthy Quest-eligible image model is allowed by this key.")
                            policy.freeOnlyBlockReason(eligibleModels)?.let { throw IllegalStateException(it) }
                            val note = policy.leastPrivilegeNotice()?.let { " $it" }.orEmpty()
                            oauthStatusBanner = "Pollinations Quest-only access verified. Paid balance is disabled.$note"
                        } catch (e: Exception) {
                            oauthStatusBanner = "Pollinations Free Only verification failed: ${e.message}"
                        } finally {
                            pollPolicyChecking = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    if (pollPolicyChecking) "Verifying Quest-only access…" else "Verify Free Only / Quest-only access",
                    color = Cyan,
                    fontSize = 12.sp
                )
            }
        }

        if (currentSpec.id == "gemini") {
            var geminiAwaitingKey by remember { mutableStateOf(false) }
            fun applyGeminiKeyFromClipboard(): Boolean {
                val found = ApiKeyClipboard.extractGeminiKey(ApiKeyClipboard.readClipboardText(context))
                return if (found != null) {
                    providerKeys = providerKeys + ("gemini" to found)
                    geminiAwaitingKey = false
                    oauthStatusBanner = "Gemini key pasted from your clipboard and saved."
                    true
                } else false
            }
            androidx.compose.runtime.DisposableEffect(geminiAwaitingKey) {
                val owner = context as? androidx.lifecycle.LifecycleOwner
                val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                    if (geminiAwaitingKey && event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                        // Android only allows clipboard reads once the app window has focus again.
                        scope.launch {
                            kotlinx.coroutines.delay(700)
                            if (geminiAwaitingKey) applyGeminiKeyFromClipboard()
                        }
                    }
                }
                owner?.lifecycle?.addObserver(observer)
                onDispose { owner?.lifecycle?.removeObserver(observer) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        geminiAwaitingKey = true
                        val launched = ProviderAccountLinker.openApiKeysPortal(context, "gemini")
                        oauthStatusBanner = if (launched) {
                            "Create a key on the Google page, tap Copy, then come back. NOUS will fill it in."
                        } else "Could not open the Google AI Studio key page."
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Get Gemini key", color = Cyan, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = {
                        if (!applyGeminiKeyFromClipboard()) {
                            oauthStatusBanner = "No Gemini key found on your clipboard. Copy the key (starts with AIza) and try again."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Paste key", color = Cyan, fontSize = 13.sp)
                }
            }
        }

        if (showSetupGuide) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NousPalette.VoidBlack, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                authMeta.keySetupSteps.forEach { step ->
                    Text(step, color = NousPalette.PearlSilver, fontSize = 13.sp, lineHeight = 18.sp)
                }
                if (authMeta.apiKeysPortalUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            val launched = ProviderAccountLinker.openApiKeysPortal(context, currentSpec.id)
                            if (!launched) oauthStatusBanner = "Could not open ${authMeta.apiKeysPortalUrl}"
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Open ${currentSpec.displayName} Keys Portal", color = Cyan, fontSize = 13.sp)
                    }
                }
            }
        }

        oauthStatusBanner?.let { banner ->
            Text(banner, color = Cyan, fontSize = 13.sp)
        }

        if (linkedAccount != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NousPalette.VoidBlack, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(linkedAccount.accountLabel, color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("${linkedAccount.identityBadge.label} · ${linkedAccount.authMethod}", color = Cyan, fontSize = 12.sp)
                }
                TextButton(onClick = { linkedAccounts = linkedAccounts - currentSpec.id }) {
                    Text("Unlink", color = Color(0xFFFF9B9B), fontSize = 13.sp)
                }
            }
        }

        if (authMeta.supportMode != ProviderAuthSupportMode.API_KEY_ONLY &&
            currentSpec.id != "freeai") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        if (authMeta.supportMode == ProviderAuthSupportMode.DIRECT_OAUTH_PKCE) {
                            runCatching {
                                pendingOAuthSession = ProviderAccountLinker.startOpenRouterPkceSignIn(context)
                                oauthStatusBanner = "Opened OpenRouter sign-in in browser…"
                            }.onFailure {
                                oauthStatusBanner = "Could not launch browser Custom Tab."
                            }
                        } else {
                            val opened = ProviderAccountLinker.openProviderConsoleSso(context, currentSpec.id)
                            if (opened) showLinkIdentityDialog = true
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Sign in via SSO", color = OnInk, fontSize = 13.sp)
                }
                OutlinedButton(
                    onClick = { showLinkIdentityDialog = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (linkedAccount == null) "Tag Account" else "Edit Tag", color = Cyan, fontSize = 13.sp)
                }
            }
        }
    }

    if (linkedAccounts.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Saved Accounts (${linkedAccounts.size})", color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            linkedAccounts.values.forEach { acct ->
                val spec = ProviderCatalog.byId(acct.providerId)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NousPalette.VoidBlack, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(spec.displayName, color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(acct.accountLabel, color = OnInk, fontSize = 14.sp)
                    }
                    if (selectedProvider != acct.providerId) {
                        TextButton(onClick = { selectedProvider = acct.providerId }) {
                            Text("Switch", color = Cyan, fontSize = 13.sp)
                        }
                    } else {
                        Text("Active", color = Muted, fontSize = 13.sp)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("System Backup & Restore (Survives Reinstalls)", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Android erases app storage when you uninstall an APK. Export an encrypted backup file once and restore all API keys in one tap after installing a new build.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    vaultPendingRestoreJson = null
                    vaultStatusMsg = null
                    showVaultBackupDialog = true
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Backup Keys", color = Cyan, fontSize = 13.sp)
            }
            OutlinedButton(
                onClick = {
                    vaultStatusMsg = null
                    showVaultBackupDialog = true
                    bindings.importVault()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Restore Keys", color = OnInk, fontSize = 13.sp)
            }
        }
    }

    if (showLinkIdentityDialog) {
        var identityHandle by remember(currentSpec.id, linkedAccount) {
            mutableStateOf(linkedAccount?.accountLabel.orEmpty())
        }
        var selectedBadge by remember(currentSpec.id, linkedAccount) {
            mutableStateOf(linkedAccount?.identityBadge ?: IdentityBadge.GOOGLE)
        }
        AlertDialog(
            onDismissRequest = { showLinkIdentityDialog = false },
            containerColor = Panel,
            title = { Text("Tag ${currentSpec.displayName} Account", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select login provider and email/handle:", color = Muted, fontSize = 14.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IdentityBadge.entries.forEach { badge ->
                            FilterChip(
                                selected = selectedBadge == badge,
                                onClick = { selectedBadge = badge },
                                label = { Text(badge.label, fontSize = 13.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = identityHandle,
                        onValueChange = { identityHandle = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Email or @handle") }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanLabel = identityHandle.trim().ifBlank { "${selectedBadge.label} Linked" }
                    val method = if (authMeta.supportMode == ProviderAuthSupportMode.DIRECT_OAUTH_PKCE) "OAuth PKCE" else "Console SSO"
                    linkedAccounts = linkedAccounts + (
                        currentSpec.id to LinkedProviderAccount(
                            providerId = currentSpec.id,
                            accountLabel = cleanLabel,
                            identityBadge = selectedBadge,
                            authMethod = method,
                            linkedAtMillis = System.currentTimeMillis()
                        )
                    )
                    showLinkIdentityDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showLinkIdentityDialog = false }) { Text("Cancel", color = Muted) }
            }
        )
    }
}

private data class BehaviorSettingsBindings(
    val context: Context,
    val prefs: SharedPreferences,
    val scope: CoroutineScope,
    val settingsSection: MutableState<Int>,
    val accentColor: MutableState<String>,
    val allowAdultContent: Boolean,
    val allowPaidApi: MutableState<Boolean>,
    val assistantName: MutableState<String>,
    val assistantNameDraft: MutableState<String>,
    val attitudeStyle: String,
    val automaticFallback: MutableState<Boolean>,
    val customBgHex: MutableState<String>,
    val customEndpointUrl: String,
    val customFontHex: MutableState<String>,
    val directCallNoConfirm: MutableState<Boolean>,
    val fallbackOrder: MutableState<List<String>>,
    val freeOnlyMode: MutableState<Boolean>,
    val instructions: MutableState<String>,
    val linkedAccounts: Map<String, LinkedProviderAccount>,
    val localAutoSetupEnabled: MutableState<Boolean>,
    val localEngineStatus: MutableState<String>,
    val localFallbackEnabled: MutableState<Boolean>,
    val localModelPath: MutableState<String>,
    val importedLocalModels: MutableState<List<com.aetherai.app.data.LocalModelFileInfo>>,
    val memoryEnabled: MutableState<Boolean>,
    val memoryFacts: MutableState<List<com.aetherai.app.data.MemoryFact>>,
    val memoryStorageNotice: MutableState<String?>,
    val newMemoryDraft: MutableState<String>,
    val onAppearanceChanged: (String, Float, String) -> Unit,
    val onAttitudeStyleChanged: (String) -> Unit,
    val onPersonalityPresetChanged: (String) -> Unit,
    val onResponseStyleChanged: (String) -> Unit,
    val onToggleAdultContent: (Boolean) -> Unit,
    val onToggleChatTips: (Boolean) -> Unit,
    val onToggleProactiveFollowUps: (Boolean) -> Unit,
    val onVoiceStyleChanged: (String) -> Unit,
    val panelTransparencyPct: MutableState<Int>,
    val pendingLocalImportUri: MutableState<Uri?>,
    val pendingLocalPreflight: MutableState<LocalModelPreflightReport?>,
    val personalityPreset: String,
    val proactiveFollowUps: Boolean,
    val providerKeys: Map<String, String>,
    val providerModels: Map<String, String>,
    val refreshIntervalMin: MutableState<Int>,
    val responseStyle: String,
    val selectedProvider: MutableState<String>,
    val showChatTips: Boolean,
    val showLocalAiAdvantagesDialog: MutableState<Boolean>,
    val showLocalAiSetupPromptDialog: MutableState<Boolean>,
    val showLocalModelGuideDialog: MutableState<Boolean>,
    val speak: (String) -> Unit,
    val textScale: MutableState<Float>,
    val themeMode: MutableState<String>,
    val tts: TextToSpeech,
    val ttsReady: Boolean,
    val voiceProfileId: MutableState<String>,
    val voiceStyle: String,
    val wakeWordEnabled: MutableState<Boolean>,
    val webSearch: MutableState<Boolean>,
    val widgetBgAlpha: MutableState<Int>,
    val widgetBgHex: MutableState<String>,
    val widgetFontHex: MutableState<String>,
    val widgetScalePct: MutableState<Int>,
    val widgetSizePreset: MutableState<String>,
    val importLocalModel: () -> Unit
)

@Composable
private fun BehaviorSettingsSection(bindings: BehaviorSettingsBindings) {
    val context = bindings.context
    val prefs = bindings.prefs
    val scope = bindings.scope
    var settingsSection by bindings.settingsSection
    var accentColor by bindings.accentColor
    val allowAdultContent = bindings.allowAdultContent
    var allowPaidApi by bindings.allowPaidApi
    var assistantName by bindings.assistantName
    var assistantNameDraft by bindings.assistantNameDraft
    val attitudeStyle = bindings.attitudeStyle
    var automaticFallback by bindings.automaticFallback
    var customBgHex by bindings.customBgHex
    val customEndpointUrl = bindings.customEndpointUrl
    var customFontHex by bindings.customFontHex
    var directCallNoConfirm by bindings.directCallNoConfirm
    var fallbackOrder by bindings.fallbackOrder
    var freeOnlyMode by bindings.freeOnlyMode
    var instructions by bindings.instructions
    val linkedAccounts = bindings.linkedAccounts
    var localAutoSetupEnabled by bindings.localAutoSetupEnabled
    var localEngineStatus by bindings.localEngineStatus
    var localFallbackEnabled by bindings.localFallbackEnabled
    var localModelPath by bindings.localModelPath
    var importedLocalModels by bindings.importedLocalModels
    var memoryEnabled by bindings.memoryEnabled
    var memoryFacts by bindings.memoryFacts
    var memoryStorageNotice by bindings.memoryStorageNotice
    var newMemoryDraft by bindings.newMemoryDraft
    val onAppearanceChanged = bindings.onAppearanceChanged
    val onAttitudeStyleChanged = bindings.onAttitudeStyleChanged
    val onPersonalityPresetChanged = bindings.onPersonalityPresetChanged
    val onResponseStyleChanged = bindings.onResponseStyleChanged
    val onToggleAdultContent = bindings.onToggleAdultContent
    val onToggleChatTips = bindings.onToggleChatTips
    val onToggleProactiveFollowUps = bindings.onToggleProactiveFollowUps
    val onVoiceStyleChanged = bindings.onVoiceStyleChanged
    var panelTransparencyPct by bindings.panelTransparencyPct
    var pendingLocalImportUri by bindings.pendingLocalImportUri
    var pendingLocalPreflight by bindings.pendingLocalPreflight
    val personalityPreset = bindings.personalityPreset
    val proactiveFollowUps = bindings.proactiveFollowUps
    val providerKeys = bindings.providerKeys
    val providerModels = bindings.providerModels
    var refreshIntervalMin by bindings.refreshIntervalMin
    val responseStyle = bindings.responseStyle
    var selectedProvider by bindings.selectedProvider
    val showChatTips = bindings.showChatTips
    var showLocalAiAdvantagesDialog by bindings.showLocalAiAdvantagesDialog
    var showLocalAiSetupPromptDialog by bindings.showLocalAiSetupPromptDialog
    var showLocalModelGuideDialog by bindings.showLocalModelGuideDialog
    val speak = bindings.speak
    var textScale by bindings.textScale
    var themeMode by bindings.themeMode
    val tts = bindings.tts
    val ttsReady = bindings.ttsReady
    var voiceProfileId by bindings.voiceProfileId
    val voiceStyle = bindings.voiceStyle
    var wakeWordEnabled by bindings.wakeWordEnabled
    var webSearch by bindings.webSearch
    var widgetBgAlpha by bindings.widgetBgAlpha
    var widgetBgHex by bindings.widgetBgHex
    var widgetFontHex by bindings.widgetFontHex
    var widgetScalePct by bindings.widgetScalePct
    var widgetSizePreset by bindings.widgetSizePreset

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text("Appearance & GUI", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            TextButton(
                onClick = {
                    themeMode = "system"
                    textScale = 1.0f
                    accentColor = "violet"
                    onAppearanceChanged("system", 1.0f, "violet")
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Reset", color = Cyan, fontSize = 12.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Theme Profile", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("system" to "Match System", "dark" to "Dark", "light" to "Light").forEach { (modeId, modeLabel) ->
                    FilterChip(
                        selected = themeMode == modeId,
                        onClick = {
                            themeMode = modeId
                            onAppearanceChanged(modeId, textScale, accentColor)
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(modeLabel, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = LocalNousUi.current.borderColor.copy(alpha = 0.5f))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Text Size", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("${(textScale * 100).toInt()}%", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Slider(
                value = textScale,
                onValueChange = { raw ->
                    val snapped = (kotlin.math.round(raw * 20f) / 20f).coerceIn(0.85f, 1.45f)
                    textScale = snapped
                    onAppearanceChanged(themeMode, snapped, accentColor)
                },
                valueRange = 0.85f..1.45f
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0.90f to "Small", 1.00f to "Default", 1.15f to "Large", 1.30f to "XL").forEach { (presetScale, presetLabel) ->
                    FilterChip(
                        selected = kotlin.math.abs(textScale - presetScale) < 0.03f,
                        onClick = {
                            textScale = presetScale
                            onAppearanceChanged(themeMode, presetScale, accentColor)
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(presetLabel, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    )
                }
            }
        }

        HorizontalDivider(color = LocalNousUi.current.borderColor.copy(alpha = 0.5f))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val activeCustomColor = NousAccentPreset.parseCustomColor(accentColor)
            val isDarkNow = LocalNousUi.current.isDark
            val initHsv = remember(accentColor, isDarkNow) {
                val hsv = FloatArray(3)
                val baseCol = activeCustomColor ?: run {
                    val pr = NousAccentPreset.fromId(accentColor)
                    if (isDarkNow) pr.accentDark else pr.accentLight
                }
                android.graphics.Color.RGBToHSV(
                    (baseCol.red * 255f).toInt().coerceIn(0, 255),
                    (baseCol.green * 255f).toInt().coerceIn(0, 255),
                    (baseCol.blue * 255f).toInt().coerceIn(0, 255),
                    hsv
                )
                hsv
            }
            var wheelHue by remember(accentColor) { mutableStateOf(initHsv[0]) }
            var wheelSat by remember(accentColor) { mutableStateOf(initHsv[1].coerceIn(0.15f, 1f)) }
            var wheelVal by remember(accentColor) { mutableStateOf(initHsv[2].coerceIn(0.25f, 1f)) }

            fun commitWheelColor(h: Float, s: Float, v: Float) {
                val argb = android.graphics.Color.HSVToColor(floatArrayOf(h.mod(360f), s.coerceIn(0f, 1f), v.coerceIn(0f, 1f)))
                val picked = Color(argb)
                val encoded = NousAccentPreset.formatCustomId(picked)
                accentColor = encoded
                onAppearanceChanged(themeMode, textScale, encoded)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Accent Color & Spectrum Wheel", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text(
                    if (activeCustomColor != null) accentColor.substringAfter("custom:").uppercase()
                    else NousAccentPreset.fromId(accentColor).label,
                    color = Cyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NousAccentPreset.entries.forEach { preset ->
                    val selected = activeCustomColor == null && accentColor == preset.id
                    val swatch = if (LocalNousUi.current.isDark) preset.accentDark else preset.accentLight
                    FilterChip(
                        selected = selected,
                        onClick = {
                            accentColor = preset.id
                            onAppearanceChanged(themeMode, textScale, preset.id)
                        },
                        leadingIcon = {
                            Box(
                                Modifier
                                    .size(12.dp)
                                    .background(swatch, CircleShape)
                            )
                        },
                        label = { Text(preset.label, fontSize = 12.sp, maxLines = 1) }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalNousUi.current.highlightColor, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val radius = minOf(cx, cy)
                                val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtMost(radius)
                                val angleDeg = ((Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                                wheelHue = angleDeg
                                wheelSat = (dist / radius).coerceIn(0.05f, 1f)
                                commitWheelColor(wheelHue, wheelSat, wheelVal)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val dx = change.position.x - cx
                                val dy = change.position.y - cy
                                val radius = minOf(cx, cy)
                                val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtMost(radius)
                                val angleDeg = ((Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                                wheelHue = angleDeg
                                wheelSat = (dist / radius).coerceIn(0.05f, 1f)
                                commitWheelColor(wheelHue, wheelSat, wheelVal)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                        val radius = minOf(size.width, size.height) / 2f
                        val steps = 72
                        for (i in 0 until steps) {
                            val startDeg = i * (360f / steps)
                            val sweepDeg = (360f / steps) + 0.6f
                            val hueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(startDeg, 1f, wheelVal)))
                            drawArc(
                                color = hueColor,
                                startAngle = startDeg,
                                sweepAngle = sweepDeg,
                                useCenter = true,
                                topLeft = androidx.compose.ui.geometry.Offset(center.x - radius, center.y - radius),
                                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f)
                            )
                        }
                        drawCircle(
                            color = Color.White.copy(alpha = 0.25f * wheelVal),
                            radius = radius * 0.25f,
                            center = center
                        )
                        val radAngle = Math.toRadians(wheelHue.toDouble())
                        val px = center.x + (kotlin.math.cos(radAngle).toFloat() * wheelSat * radius)
                        val py = center.y + (kotlin.math.sin(radAngle).toFloat() * wheelSat * radius)
                        drawCircle(
                            color = Color.White,
                            radius = 7.dp.toPx(),
                            center = androidx.compose.ui.geometry.Offset(px, py),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx())
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .background(Cyan, CircleShape)
                        )
                        Text(
                            "Tap or drag wheel",
                            color = OnInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        "Brightness: ${(wheelVal * 100).toInt()}%",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Slider(
                        value = wheelVal,
                        onValueChange = { newV ->
                            wheelVal = newV.coerceIn(0.2f, 1f)
                            commitWheelColor(wheelHue, wheelSat, wheelVal)
                        },
                        valueRange = 0.2f..1f
                    )
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Custom Instructions", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = instructions,
            onValueChange = { instructions = it },
            minLines = 3,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Add tone, style, or background preferences…") }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text("Persistent Cross-Chat Memory", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "Saved facts & preferences applied across all chats (${memoryFacts.size} stored)",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = memoryEnabled,
                onCheckedChange = { enabled ->
                    memoryEnabled = enabled
                    com.aetherai.app.data.NousMemoryStore.setMemoryEnabled(context, enabled)
                }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newMemoryDraft,
                onValueChange = { newMemoryDraft = it },
                singleLine = true,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Add a memory fact (or say 'Remember that…')") }
            )
            Button(
                onClick = {
                    val candidate = newMemoryDraft.trim()
                    if (candidate.isNotBlank()) {
                        val cat = com.aetherai.app.data.NousMemoryStore.classifyCategory(candidate)
                        val saved = runCatching { com.aetherai.app.data.NousMemoryStore.addFact(context, candidate, cat) }
                        if (saved.isSuccess) {
                            memoryFacts = saved.getOrDefault(emptyList())
                            memoryStorageNotice = null
                            newMemoryDraft = ""
                        } else {
                            memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                        }
                    }
                },
                enabled = newMemoryDraft.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color(0xFF060913))
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
        memoryStorageNotice?.let { notice ->
            Text(notice, color = Color(0xFFFFB4A9), fontSize = 11.sp)
        }
        if (memoryFacts.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                memoryFacts.asReversed().forEach { fact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0E1528), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "[${fact.category}] ${fact.content}",
                            color = OnInk,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val saved = runCatching { com.aetherai.app.data.NousMemoryStore.removeFact(context, fact.id) }
                                if (saved.isSuccess) {
                                    memoryFacts = saved.getOrDefault(emptyList())
                                    memoryStorageNotice = null
                                } else {
                                    memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Remove", color = Color(0xFFFF8A80), fontSize = 11.sp)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = {
                            val cleared = runCatching { com.aetherai.app.data.NousMemoryStore.clearFacts(context) }
                            if (cleared.isSuccess) {
                                memoryFacts = emptyList()
                                memoryStorageNotice = null
                            } else {
                                memoryStorageNotice = cleared.exceptionOrNull()?.message ?: "Saved memory could not be cleared; existing data was preserved."
                            }
                        }
                    ) {
                        Text("Clear All Memory", color = Color(0xFFFF8A80), fontSize = 12.sp)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Assistant Name, Voice & Wake Trigger", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "Current assistant name: $assistantName · Active voice: ${com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId).label}",
            color = Muted,
            fontSize = 12.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = assistantNameDraft,
                onValueChange = { assistantNameDraft = it },
                singleLine = true,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Assistant name (e.g., NOUS)") }
            )
            Button(
                onClick = {
                    val saved = com.aetherai.app.data.NousAssistantPersona.saveAssistantName(context, assistantNameDraft)
                    assistantName = saved
                    assistantNameDraft = saved
                },
                colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color(0xFF060913))
            ) {
                Text("Set Name", fontWeight = FontWeight.Bold)
            }
        }
        Text("Voice Profile", color = OnInk, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        com.aetherai.app.data.NousAssistantPersona.voiceProfiles.chunked(2).forEach { rowProfiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowProfiles.forEach { profile ->
                    FilterChip(
                        selected = voiceProfileId == profile.id,
                        onClick = {
                            voiceProfileId = profile.id
                            com.aetherai.app.data.NousAssistantPersona.saveVoiceProfileId(context, profile.id)
                            if (ttsReady) {
                                speak("Hi, I am $assistantName using the ${profile.label} voice.")
                            }
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Text(profile.label, fontSize = 12.sp, maxLines = 1, softWrap = false)
                        }
                    )
                }
            }
        }
        OutlinedButton(
            onClick = {
                val installIntent = Intent(android.speech.tts.TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val fallbackIntent = Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(installIntent) }.isFailure) {
                    runCatching { context.startActivity(fallbackIntent) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f))
        ) {
            Text("Install / Configure Australian TTS Voice (en-AU)", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text("Wake-Phrase Prefix Strip", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Strips '$assistantName,' before commands like '$assistantName, call my mom'", color = Muted, fontSize = 12.sp)
            }
            Switch(
                checked = wakeWordEnabled,
                onCheckedChange = { enabled ->
                    wakeWordEnabled = enabled
                    com.aetherai.app.data.NousAssistantPersona.setWakeWordEnabled(context, enabled)
                }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f)) {
                Text("Direct Call Without Prompt", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("Place matched contact calls immediately when Phone permission is granted", color = Muted, fontSize = 12.sp)
            }
            Switch(
                checked = directCallNoConfirm,
                onCheckedChange = { enabled ->
                    directCallNoConfirm = enabled
                    com.aetherai.app.data.NousAssistantPersona.setDirectCallWithoutConfirm(context, enabled)
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Panel, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Routing & Search", color = OnInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Live Web Search", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Search the web automatically for fresh answers", color = Muted, fontSize = 13.sp)
            }
            Switch(checked = webSearch, onCheckedChange = { webSearch = it })
        }

        HorizontalDivider(color = Color(0xFF202B43))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Free-Tier Only", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Avoid paid models unless enabled below", color = Muted, fontSize = 13.sp)
            }
            Switch(checked = freeOnlyMode, onCheckedChange = {
                freeOnlyMode = it
                prefs.edit().putBoolean("free_only_mode", it).apply()
            })
        }

        HorizontalDivider(color = Color(0xFF202B43))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Automatic Fallback", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("May send this conversation to backup providers after rate limits or provider errors.", color = Muted, fontSize = 13.sp)
            }
            Switch(checked = automaticFallback, onCheckedChange = { automaticFallback = it })
        }
        Text(
            "Backup providers receive the messages and context needed to answer. Unsupported on-device AI does not trigger cloud fallback automatically.",
            color = Muted, fontSize = 11.sp, lineHeight = 15.sp
        )

        if (automaticFallback) {
            val availableBackups = ProviderCatalog.builtIn.filter { spec ->
                spec.id != selectedProvider &&
                    (!spec.isCustomEndpoint || customEndpointUrl.isNotBlank()) &&
                    (!spec.requiresApiKey || !providerKeys[spec.id].isNullOrBlank() || linkedAccounts.containsKey(spec.id))
            }
            val activeChain = fallbackOrder.filter { id -> availableBackups.any { it.id == id } }
            val unpinnedBackups = availableBackups.filter { spec -> activeChain.none { it == spec.id } }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF10182B), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Ordered Fallback Chain (Up to 3)",
                            color = Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (activeChain.isEmpty()) "Smart auto-ranking active (tap providers below to pin order)"
                            else "Tried in exact order after ${ProviderCatalog.byId(selectedProvider).displayName}",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                    if (activeChain.isNotEmpty()) {
                        TextButton(
                            onClick = { fallbackOrder = emptyList() },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Reset", color = Muted, fontSize = 11.sp)
                        }
                    }
                }

                activeChain.forEachIndexed { idx, pid ->
                    val spec = ProviderCatalog.byId(pid)
                    val modelLabel = providerModels[pid].orEmpty().ifBlank { spec.defaultModel }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Panel, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "#${idx + 1}",
                            color = Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Column(Modifier.weight(1f)) {
                            Text(spec.displayName, color = OnInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(modelLabel, color = Muted, fontSize = 11.sp, maxLines = 1)
                        }
                        if (idx > 0) {
                            TextButton(
                                onClick = {
                                    val mutable = activeChain.toMutableList()
                                    val item = mutable.removeAt(idx)
                                    mutable.add(idx - 1, item)
                                    fallbackOrder = mutable
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text("↑", color = OnInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (idx < activeChain.lastIndex) {
                            TextButton(
                                onClick = {
                                    val mutable = activeChain.toMutableList()
                                    val item = mutable.removeAt(idx)
                                    mutable.add(idx + 1, item)
                                    fallbackOrder = mutable
                                },
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                            ) {
                                Text("↓", color = OnInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(
                            onClick = { fallbackOrder = activeChain.filterNot { it == pid } },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text("✕", color = Muted, fontSize = 12.sp)
                        }
                    }
                }

                if (activeChain.size < 3 && unpinnedBackups.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        unpinnedBackups.forEach { spec ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    if (activeChain.size < 3) {
                                        fallbackOrder = activeChain + spec.id
                                    }
                                },
                                label = { Text("+ ${spec.displayName}", fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = Color(0xFF202B43))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(14.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("On-Device Local AI (Optional · 0 MB Default)", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (importedLocalModels.isNotEmpty()) "Installed: ${importedLocalModels.first().name} (${importedLocalModels.first().sizeFormatted})"
                    else "Not required to run phone or app · Chipset hardware acceleration stays active for built-in tools",
                    color = Muted,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showLocalModelGuideDialog = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f))
                    ) {
                        Text("Sizes & Guide", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { showLocalAiAdvantagesDialog = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, NousPalette.SoftLavender.copy(alpha = 0.45f))
                    ) {
                        Text("Benefits", color = NousPalette.SoftLavender, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Enable Offline LLM Mode (Opt-In)", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Never installs models without double-permission", color = Muted, fontSize = 12.sp)
                }
                Switch(
                    checked = localFallbackEnabled && importedLocalModels.isNotEmpty(),
                    onCheckedChange = { wantEnable ->
                        if (wantEnable) {
                            if (importedLocalModels.isNotEmpty()) {
                                val already = importedLocalModels.first()
                                localModelPath = already.absolutePath
                                localFallbackEnabled = true
                                localEngineStatus = "Ready: ${already.name} (${already.sizeFormatted})"
                                prefs.edit()
                                    .putString("local_model_path", already.absolutePath)
                                    .putBoolean("local_ai_fallback_enabled", true)
                                    .apply()
                            } else {
                                // Permission Step 1: Ask user before opening picker or copying any model
                                showLocalAiSetupPromptDialog = true
                            }
                        } else {
                            localFallbackEnabled = false
                            prefs.edit().putBoolean("local_ai_fallback_enabled", false).apply()
                            LocalEngineHolder.unload()
                            localEngineStatus = LocalEngineHolder.currentStatusLabel()
                        }
                    }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Check Downloads for Model Suggestions", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text("Suggests existing .litertlm files without copying unless double-confirmed", color = Muted, fontSize = 12.sp)
                }
                Switch(
                    checked = localAutoSetupEnabled,
                    onCheckedChange = { enabled ->
                        localAutoSetupEnabled = enabled
                        prefs.edit().putBoolean("local_ai_auto_setup", enabled).apply()
                        if (enabled && importedLocalModels.isEmpty()) {
                            scope.launch {
                                val scan = LocalDeviceProvider.autoDetectAndConfigureLocalModel(
                                    context = context,
                                    existingConfiguredPath = localModelPath,
                                    allowExternalDiscoveryScan = true
                                )
                                val foundUri = scan.pendingExternalUri
                                if (foundUri != null) {
                                    pendingLocalImportUri = foundUri
                                    pendingLocalPreflight = LocalDeviceProvider.inspectUriBeforeImport(
                                        context,
                                        foundUri,
                                        scan.pendingExternalName
                                    )
                                } else {
                                    android.widget.Toast.makeText(
                                        context,
                                        "No external .litertlm file found in Downloads.",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { bindings.importLocalModel() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Choose Model File", color = Cyan, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        selectedProvider = "local_device"
                        settingsSection = 0
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Chipset & NPU / GPU", color = OnInk, fontSize = 12.sp)
                }
            }
        }

        HorizontalDivider(color = Color(0xFF202B43))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Allow Paid Fallback", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Use paid routes if free models are unavailable", color = Muted, fontSize = 13.sp)
            }
            Switch(checked = allowPaidApi, onCheckedChange = { allowPaidApi = it })
        }
    }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Voice & Attitude Settings", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Hover Efficiency Tips in Chat", color = OnInk, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Switch(checked = showChatTips, onCheckedChange = onToggleChatTips)
            }
            Text("Voice", color = OnInk, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("deep" to "Deep", "natural" to "Natural", "bright" to "Bright").forEach { (key, label) ->
                    FilterChip(
                        selected = voiceStyle.equals(key, ignoreCase = true),
                        onClick = { onVoiceStyleChanged(key) },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    )
                }
            }
            Text("Attitude", color = OnInk, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("dry" to "Dry", "balanced" to "Balanced", "upbeat" to "Upbeat").forEach { (key, label) ->
                    FilterChip(
                        selected = attitudeStyle.equals(key, ignoreCase = true),
                        onClick = { onAttitudeStyleChanged(key) },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    )
                }
            }
            Text("Personality Preset", color = OnInk, fontSize = 14.sp)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    listOf("assistant" to "Assistant", "coach" to "Coach"),
                    listOf("analyst" to "Analyst", "casual" to "Casual")
                ).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { (key, label) ->
                            FilterChip(
                                selected = personalityPreset.equals(key, ignoreCase = true),
                                onClick = { onPersonalityPresetChanged(key) },
                                modifier = Modifier.weight(1f),
                                label = {
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            )
                        }
                    }
                }
            }
            Text("Response Length", color = OnInk, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("concise" to "Concise", "balanced" to "Balanced", "detailed" to "Detailed").forEach { (key, label) ->
                    FilterChip(
                        selected = responseStyle.equals(key, ignoreCase = true),
                        onClick = { onResponseStyleChanged(key) },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(label, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Suggest Next Step at End", color = OnInk, fontSize = 14.sp, modifier = Modifier.weight(1f))
                Switch(checked = proactiveFollowUps, onCheckedChange = onToggleProactiveFollowUps)
            }
            OutlinedButton(
                onClick = {
                    onVoiceStyleChanged("natural")
                    onAttitudeStyleChanged("balanced")
                    onPersonalityPresetChanged("assistant")
                    onResponseStyleChanged("balanced")
                    onToggleProactiveFollowUps(false)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Personality Defaults", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Refresh Intervals & Visuals", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = refreshIntervalMin.toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null) {
                        val clamped = parsed.coerceIn(5, 1440)
                        refreshIntervalMin = clamped
                        prefs.edit().putInt("refresh_interval_minutes", clamped).apply()
                    }
                },
                label = { Text("Refresh Interval (minutes, 5–1440)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Surface Opacity", color = OnInk, fontSize = 14.sp)
                Text("$panelTransparencyPct%", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Slider(
                value = panelTransparencyPct.toFloat(),
                onValueChange = { v ->
                    val snapped = v.toInt().coerceIn(20, 100)
                    panelTransparencyPct = snapped
                    prefs.edit().putInt("panel_transparency_pct", snapped).apply()
                },
                valueRange = 20f..100f
            )
            OutlinedTextField(
                value = customFontHex,
                onValueChange = { hex ->
                    customFontHex = hex.trim()
                    prefs.edit().putString("custom_font_hex", customFontHex).apply()
                },
                label = { Text("Custom Font Color Hex (e.g. #F4F6FB)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customBgHex,
                onValueChange = { hex ->
                    customBgHex = hex.trim()
                    prefs.edit().putString("custom_bg_hex", customBgHex).apply()
                },
                label = { Text("Custom Background Color Hex (e.g. #0B0F19)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = widgetBgHex,
                onValueChange = { hex ->
                    widgetBgHex = hex.trim()
                    prefs.edit().putString("widget_bg_color", widgetBgHex).apply()
                    refreshAllNousWidgets(context)
                },
                label = { Text("Widget Background Hex (e.g. #121622)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = widgetBgAlpha.toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null) {
                        val clamped = parsed.coerceIn(15, 100)
                        widgetBgAlpha = clamped
                        prefs.edit().putInt("widget_bg_alpha", clamped).apply()
                        refreshAllNousWidgets(context)
                    }
                },
                label = { Text("Widget Opacity (15–100%)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = widgetFontHex,
                onValueChange = { hex ->
                    widgetFontHex = hex.trim()
                    prefs.edit().putString("widget_font_color", widgetFontHex).apply()
                    refreshAllNousWidgets(context)
                },
                label = { Text("Widget Font Color Hex (e.g. #5CE1E6)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Widget Size", color = OnInk, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("compact" to "Compact", "normal" to "Normal", "large" to "Large").forEach { (sKey, sLabel) ->
                    FilterChip(
                        selected = widgetSizePreset.equals(sKey, ignoreCase = true),
                        onClick = {
                            widgetSizePreset = sKey
                            prefs.edit().putString("widget_size_preset", sKey).apply()
                            refreshAllNousWidgets(context)
                        },
                        modifier = Modifier.weight(1f),
                        label = {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(sLabel, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    )
                }
            }
            OutlinedTextField(
                value = widgetScalePct.toString(),
                onValueChange = { raw ->
                    val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                    if (parsed != null) {
                        val clamped = parsed.coerceIn(75, 150)
                        widgetScalePct = clamped
                        prefs.edit().putString("widget_scale_pct", clamped.toString()).apply()
                        refreshAllNousWidgets(context)
                    }
                },
                label = { Text("Widget Size Scale % (75–150)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Adult Content & Language", color = Cyan, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (allowAdultContent) "Show Adult Content & Strong Language" else "Block Adult Content & Strong Language",
                    color = OnInk,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = allowAdultContent, onCheckedChange = onToggleAdultContent)
            }
        }
}

@Composable
private fun NousApp(
    initialProvider: String,
    initialProviderKeys: Map<String, String>,
    initialLinkedAccounts: Map<String, LinkedProviderAccount>,
    initialProviderModels: Map<String, String>,
    initialCustomEndpointUrl: String,
    initialUpdateServiceUrl: String,
    initialInstructions: String,
    initialWebSearch: Boolean,
    initialFreeOnlyMode: Boolean,
    initialAutomaticFallback: Boolean,
    initialAllowPaidApi: Boolean,
    initialFallbackOrder: List<String> = emptyList(),
    initialThemeMode: String = "system",
    initialTextScale: Float = 1.0f,
    initialAccentColor: String = "violet",
    onAppearanceChanged: (String, Float, String) -> Unit = { _, _, _ -> },
    initialConversationId: String,
    initialMessages: List<ChatMessage>,
    oauthCallbackUri: Uri?,
    onConsumeOAuthCallback: () -> Unit,
    incomingSharedText: String? = null,
    incomingSharedUris: List<Uri> = emptyList(),
    onConsumeIncomingShare: () -> Unit = {},
    initialAutoRestoredCount: Int = 0,
    initialAutoRestoredSource: String = "",
    initialLockedVaultJson: String? = null,
    initialLockedVaultSource: String = "",
    onSaveSettings: (String, Map<String, String>, Map<String, LinkedProviderAccount>, Map<String, String>, String, String, String, Boolean, Boolean, Boolean, Boolean, List<String>, Boolean, Boolean, (Map<String, String>) -> Unit, (Map<String, LinkedProviderAccount>) -> Unit) -> Boolean,
    isProviderKeysVaultReadable: () -> Boolean = { true },
    isLinkedAccountsVaultReadable: () -> Boolean = { true },
    isCredentialVaultHealthy: () -> Boolean = { true },
    onReloadCredentialVault: () -> Pair<Map<String, String>, Map<String, LinkedProviderAccount>> = {
        emptyMap<String, String>() to emptyMap()
    },
    onRestoreRollbackReadState: (Boolean, Boolean) -> Unit = { _, _ -> },
    showChatTips: Boolean = true,
    onToggleChatTips: (Boolean) -> Unit = {},
    onChatTipsRestored: (Boolean) -> Unit = {},
    voiceStyle: String = "natural",
    onVoiceStyleChanged: (String) -> Unit = {},
    attitudeStyle: String = "balanced",
    onAttitudeStyleChanged: (String) -> Unit = {},
    personalityPreset: String = "assistant",
    onPersonalityPresetChanged: (String) -> Unit = {},
    responseStyle: String = "balanced",
    onResponseStyleChanged: (String) -> Unit = {},
    proactiveFollowUps: Boolean = false,
    onToggleProactiveFollowUps: (Boolean) -> Unit = {},
    allowAdultContent: Boolean = false,
    onToggleAdultContent: (Boolean) -> Unit = {},
    store: ConversationStore,
    ownerDataGate: OwnerDataAccessGate,
    guestSessionManager: com.aetherai.app.agent.GuestSessionManager,
    agentToolRuntime: com.aetherai.app.agent.NousAgentToolRuntime?
) {
    val context = LocalContext.current
    val ownerPrefs = remember { context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE) }
    val ownerAppLockEnabledState = remember {
        mutableStateOf(ownerPrefs.getBoolean("owner_app_lock_enabled", com.aetherai.app.data.OwnerAppLockPolicy.defaultEnabled(com.aetherai.app.data.OwnerAccessController.isConfigured(context))))
    }
    val appFunctionsEnabledState = remember {
        mutableStateOf(com.aetherai.app.agent.NousAppFunctionRuntimeBridge.isRequestedEnabled(context))
    }
    var ownerAppLockEnabled by ownerAppLockEnabledState
    var ownerConfigured by remember { mutableStateOf(com.aetherai.app.data.OwnerAccessController.isConfigured(context)) }
    var ownerUnlocked by remember {
        mutableStateOf(!ownerPrefs.getBoolean("owner_app_lock_enabled", com.aetherai.app.data.OwnerAppLockPolicy.defaultEnabled(com.aetherai.app.data.OwnerAccessController.isConfigured(context))))
    }
    var ownerGateError by remember { mutableStateOf("") }
    var guestMode by remember { mutableStateOf(false) }
    var showGuestGrantDialog by remember { mutableStateOf(false) }
    var guestExpiresAtMillis by remember { mutableStateOf(0L) }
    var guestRemainingSeconds by remember { mutableStateOf(0L) }
    val memoryEnabledState = remember { mutableStateOf(com.aetherai.app.data.NousMemoryStore.isMemoryEnabled(context)) }
    var memoryEnabled by memoryEnabledState
    val memoryFactsState = remember { mutableStateOf(emptyList<com.aetherai.app.data.MemoryFact>()) }
    var memoryFacts by memoryFactsState
    val memoryStorageNoticeState = remember { mutableStateOf<String?>(null) }
    var memoryStorageNotice by memoryStorageNoticeState
    LaunchedEffect(ownerUnlocked, guestMode) {
        if (ownerUnlocked && !guestMode) {
            val loaded = runCatching { com.aetherai.app.data.NousMemoryStore.loadFacts(context) }
            if (loaded.isSuccess) {
                memoryFacts = loaded.getOrDefault(emptyList())
                memoryStorageNotice = null
            } else {
                memoryFacts = emptyList()
                memoryStorageNotice = loaded.exceptionOrNull()?.message ?: "Saved memory could not be unlocked; stored data was preserved."
            }
        } else {
            memoryFacts = emptyList()
            memoryStorageNotice = null
        }
    }
    val assistantNameState = remember { mutableStateOf(com.aetherai.app.data.NousAssistantPersona.loadAssistantName(context)) }
    var assistantName by assistantNameState
    val voiceProfileIdState = remember { mutableStateOf(com.aetherai.app.data.NousAssistantPersona.loadVoiceProfileId(context, voiceStyle)) }
    var voiceProfileId by voiceProfileIdState
    val wakeWordEnabledState = remember { mutableStateOf(com.aetherai.app.data.NousAssistantPersona.isWakeWordEnabled(context)) }
    var wakeWordEnabled by wakeWordEnabledState
    val directCallNoConfirmState = remember { mutableStateOf(com.aetherai.app.data.NousAssistantPersona.isDirectCallWithoutConfirm(context)) }
    var directCallNoConfirm by directCallNoConfirmState
    val selectedProviderState = remember { mutableStateOf(initialProvider) }
    var selectedProvider by selectedProviderState
    LaunchedEffect(initialProvider) {
        if (initialProvider.isNotBlank()) {
            selectedProvider = initialProvider
        }
    }
    val providerKeysState = remember { mutableStateOf(initialProviderKeys) }
    var providerKeys by providerKeysState
    val linkedAccountsState = remember { mutableStateOf(initialLinkedAccounts) }
    var linkedAccounts by linkedAccountsState
    // Last verified disk maps let Retry distinguish real owner edits from stale in-memory
    // values that must be replaced by a recovered rollback snapshot.
    val verifiedProviderKeysSnapshot = remember { mutableStateOf(initialProviderKeys.toMap()) }
    val verifiedLinkedAccountsSnapshot = remember { mutableStateOf(initialLinkedAccounts.toMap()) }
    val pendingOAuthSessionState = remember { mutableStateOf<PendingOAuthSession?>(null) }
    var pendingOAuthSession by pendingOAuthSessionState
    val oauthStatusBannerState = remember { mutableStateOf<String?>(null) }
    var oauthStatusBanner by oauthStatusBannerState
    val providerModelsState = remember { mutableStateOf(initialProviderModels) }
    var providerModels by providerModelsState
    val customEndpointUrlState = remember { mutableStateOf(initialCustomEndpointUrl) }
    var customEndpointUrl by customEndpointUrlState
    var upgradeServiceUrl by remember { mutableStateOf(initialUpdateServiceUrl) }
    var showUpdateChecker by remember { mutableStateOf(false) }
    val instructionsState = remember { mutableStateOf(initialInstructions) }
    var instructions by instructionsState
    val newMemoryDraftState = remember { mutableStateOf("") }
    var newMemoryDraft by newMemoryDraftState
    val assistantNameDraftState = remember { mutableStateOf(assistantName) }
    var assistantNameDraft by assistantNameDraftState
    val webSearchState = remember { mutableStateOf(initialWebSearch) }
    var webSearch by webSearchState
    val freeOnlyModeState = remember { mutableStateOf(initialFreeOnlyMode) }
    var freeOnlyMode by freeOnlyModeState
    val automaticFallbackState = remember { mutableStateOf(initialAutomaticFallback) }
    var automaticFallback by automaticFallbackState
    val allowPaidApiState = remember { mutableStateOf(initialAllowPaidApi) }
    var allowPaidApi by allowPaidApiState
    var routingMode by remember {
        mutableStateOf(
            com.aetherai.app.data.ChatScreenPolicy.initialRoutingMode(
                ownerPrefs.getString("routing_mode", null),
                initialFreeOnlyMode
            )
        )
    }
    val fallbackOrderState = remember { mutableStateOf(initialFallbackOrder) }
    var fallbackOrder by fallbackOrderState
    val themeModeState = remember { mutableStateOf(initialThemeMode) }
    var themeMode by themeModeState
    val textScaleState = remember { mutableStateOf(initialTextScale) }
    var textScale by textScaleState
    val accentColorState = remember { mutableStateOf(initialAccentColor) }
    var accentColor by accentColorState
    var appFactoryMode by remember { mutableStateOf(false) }
    var showAppFactoryDialog by remember { mutableStateOf(false) }
    var showSocialHubDialog by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val prefs = remember { context.getSharedPreferences("aether_settings", Context.MODE_PRIVATE) }
    var responseTextScale by rememberSaveable {
        mutableStateOf(
            prefs.getFloat("response_text_scale", 1f)
                .takeIf { it.isFinite() }
                ?.coerceIn(0.8f, 2.4f) ?: 1f
        )
    }
    fun updateResponseTextScale(nextScale: Float, persist: Boolean = true) {
        val normalized = if (nextScale.isFinite()) nextScale.coerceIn(0.8f, 2.4f) else 1f
        responseTextScale = normalized
        if (persist) prefs.edit().putFloat("response_text_scale", normalized).apply()
    }
    val ownerLifecycle = context as? androidx.lifecycle.LifecycleOwner
    // Activity ON_STOP also fires when Android opens the document picker, permission UI,
    // or another app. Those transitions must never be treated as a phone lock.
    DisposableEffect(ownerLifecycle, ownerAppLockEnabled, ownerUnlocked, guestMode) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: android.content.Intent?) {
                if (intent?.action != android.content.Intent.ACTION_SCREEN_OFF) return
                val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
                val phoneIsLocked = keyguard?.isKeyguardLocked == true
                if (guestMode) {
                    com.aetherai.app.data.OwnerAccessController.clearSession(context)
                    guestSessionManager.revokeSession()
                    ownerDataGate.ownerUnlocked = !ownerAppLockEnabled
                    ownerDataGate.guestMode = false
                    if (ownerAppLockEnabled) (context as? android.app.Activity)?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                    ownerUnlocked = !ownerAppLockEnabled
                    guestMode = false
                    if (!ownerAppLockEnabled) com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                } else if (ownerAppLockEnabled && com.aetherai.app.data.OwnerAppLockPolicy.shouldLockOnScreenOff(enabled = true, phoneIsLocked = phoneIsLocked) && ownerUnlocked) {
                    com.aetherai.app.data.OwnerAccessController.clearSession(context)
                    guestSessionManager.revokeSession()
                    ownerDataGate.ownerUnlocked = false
                    ownerDataGate.guestMode = false
                    (context as? android.app.Activity)?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                    ownerUnlocked = false
                    guestMode = false
                }
            }
        }
        androidx.core.content.ContextCompat.registerReceiver(
            context,
            receiver,
            android.content.IntentFilter(android.content.Intent.ACTION_SCREEN_OFF),
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP && guestMode) {
                // Guest access remains background-expiring even when the owner's optional lock is off.
                com.aetherai.app.data.OwnerAccessController.clearSession(context)
                guestSessionManager.revokeSession()
                ownerDataGate.guestMode = false
                ownerDataGate.ownerUnlocked = !ownerAppLockEnabled
                guestMode = false
                ownerUnlocked = !ownerAppLockEnabled
                if (!ownerAppLockEnabled) com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
            } else if (event == androidx.lifecycle.Lifecycle.Event.ON_START && !ownerAppLockEnabled && ownerUnlocked && !guestMode) {
                com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                val renewedOwnerSessionId = com.aetherai.app.data.OwnerAccessController.currentOwnerSessionId(context)
                if (renewedOwnerSessionId.isNotBlank()) {
                    // The lifecycle renewal changes the session ID without changing the
                    // LaunchedEffect keys; refresh the process-local AppFunctions proof here.
                    com.aetherai.app.agent.NousAppFunctionRuntimeBridge.markOwnerUiUnlocked(renewedOwnerSessionId)
                }
                ownerDataGate.ownerUnlocked = true
                ownerDataGate.guestMode = false
                ownerUnlocked = true
            }
        }
        ownerLifecycle?.lifecycle?.addObserver(observer)
        onDispose {
            ownerLifecycle?.lifecycle?.removeObserver(observer)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    LaunchedEffect(ownerAppLockEnabled) {
        if (ownerAppLockEnabled) {
            if (!ownerUnlocked) ownerDataGate.ownerUnlocked = false
        } else {
            com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
            ownerDataGate.ownerUnlocked = true
            ownerDataGate.guestMode = false
            ownerUnlocked = true
            guestMode = false
        }
    }
    // Keep AppFunctions discoverability aligned with the live owner/guest boundary.
    // A persisted opt-in never survives an owner lock or guest session as active exposure.
    val ownerSessionIdForAppFunctions = if (ownerUnlocked && !guestMode &&
        com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context)
    ) com.aetherai.app.data.OwnerAccessController.currentOwnerSessionId(context) else ""
    val ownerSessionExpiryForAppFunctions =
        com.aetherai.app.data.OwnerAccessController.ownerSessionExpiryMillis(context)
    LaunchedEffect(ownerUnlocked, guestMode, ownerSessionIdForAppFunctions, ownerSessionExpiryForAppFunctions) {
        val bridge = com.aetherai.app.agent.NousAppFunctionRuntimeBridge
        val ownerSessionId = ownerSessionIdForAppFunctions
        if (ownerSessionId.isNotBlank()) bridge.markOwnerUiUnlocked(ownerSessionId)
        else bridge.clearOwnerUiAuthorization()

        if (android.os.Build.VERSION.SDK_INT >= 36) {
            val shouldExpose = appFunctionsEnabledState.value && ownerUnlocked && !guestMode &&
                com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context)
            if (!shouldExpose && appFunctionsEnabledState.value) {
                // Lock/guest transitions revoke the opt-in; the owner must explicitly re-enable it.
                appFunctionsEnabledState.value = false
            }
            val generation = bridge.beginAvailabilityRequest(context, shouldExpose)
            if (generation == null) {
                appFunctionsEnabledState.value = false
                android.widget.Toast.makeText(
                    context,
                    "Connected assistants remain blocked because NOUS could not safely save the setting.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                return@LaunchedEffect
            }
            val applied = bridge.applyFunctionAvailability(context, shouldExpose, generation)
            if (!bridge.isCurrentAvailabilityRequest(generation)) return@LaunchedEffect
            if (shouldExpose && !applied) {
                appFunctionsEnabledState.value = false
                android.widget.Toast.makeText(
                    context,
                    "Connected assistants remain disabled because Android could not confirm function availability.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
                val disableGeneration = bridge.beginAvailabilityRequest(context, false)
                if (disableGeneration != null) {
                    bridge.applyFunctionAvailability(context, false, disableGeneration)
                }
            }
        }
        // Keep the owner-session expiry as a real revocation event even when the Activity
        // remains visible. If a session is renewed without a Compose state change, loop
        // against the new persisted expiry instead of abandoning the original timer.
        if (ownerSessionId.isNotBlank()) {
            while (true) {
                val expiresAt = com.aetherai.app.data.OwnerAccessController.ownerSessionExpiryMillis(context)
                val remaining = com.aetherai.app.data.OwnerAccessPolicy.remainingSessionMillis(
                    expiresAt, System.currentTimeMillis()
                )
                if (remaining > 0L) kotlinx.coroutines.delay(remaining)
                if (!com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context)) {
                    bridge.clearOwnerUiAuthorization()
                    appFunctionsEnabledState.value = false
                    val expiryGeneration = bridge.beginAvailabilityRequest(context, false)
                    if (expiryGeneration != null) {
                        bridge.applyFunctionAvailability(context, false, expiryGeneration)
                    }
                    break
                }
            }
        }
    }
    DisposableEffect(ownerUnlocked, ownerAppLockEnabled) {
        val window = (context as? android.app.Activity)?.window
        if (!ownerUnlocked) window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        else window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { }
    }
    val openRouterUsageLedger = remember(prefs) { com.aetherai.app.data.OpenRouterUsageLedger(prefs) }
    val localModelPathState = remember { mutableStateOf(prefs.getString("local_model_path", "").orEmpty()) }
    var localModelPath by localModelPathState
    val localAcceleratorIdState = remember { mutableStateOf(prefs.getString("local_accelerator_mode", "auto").orEmpty().ifBlank { "auto" }) }
    var localAcceleratorId by localAcceleratorIdState
    val providersMap: Map<String, AiProvider> = remember(customEndpointUrl, localModelPath, localAcceleratorId) {
        ProviderCatalog.builtIn.associate { spec ->
            spec.id to if (spec.id == "gemini_nano") {
                GeminiNanoProvider()
            } else if (spec.id == "gemini") {
                GeminiProvider()
            } else if (spec.id == "anthropic") {
                AnthropicProvider()
            } else if (spec.id == "local_device") {
                LocalDeviceProvider(
                    appContext = context.applicationContext,
                    modelPathProvider = { localModelPath },
                    acceleratorModeProvider = { LocalAcceleratorMode.fromId(localAcceleratorId) }
                )
            } else {
                val url = if (spec.isCustomEndpoint) {
                    customEndpointUrl.trim().ifBlank { spec.chatCompletionsUrl }
                } else {
                    spec.chatCompletionsUrl
                }
                OpenAiCompatibleProvider(
                    id = spec.id,
                    displayName = spec.displayName,
                    chatCompletionsUrl = url,
                    supportsImages = spec.supportsImages,
                    requiresApiKey = spec.requiresApiKey,
                    extraHeaders = spec.extraHeaders
                )
            }
        }
    }
    val activeSpec = ProviderCatalog.byId(selectedProvider)
    val activeProvider = providersMap[activeSpec.id] ?: providersMap.getValue("gemini")
    val localAutoSetupEnabledState = remember { mutableStateOf(prefs.getBoolean("local_ai_auto_setup", false)) }
    var localAutoSetupEnabled by localAutoSetupEnabledState
    val localFallbackEnabledState = remember { mutableStateOf(prefs.getBoolean("local_ai_fallback_enabled", false)) }
    var localFallbackEnabled by localFallbackEnabledState
    val importedLocalModelsState = remember { mutableStateOf(LocalDeviceProvider.listImportedModels(context)) }
    var importedLocalModels by importedLocalModelsState
    val localEngineStatusState = remember { mutableStateOf(LocalEngineHolder.currentStatusLabel()) }
    var localEngineStatus by localEngineStatusState

    LaunchedEffect(Unit) {
        val recovered = LocalDeviceProvider.recoverModelFiles(context)
        importedLocalModels = LocalDeviceProvider.listImportedModels(context)
        // Validate the selected path only after promotion-backup recovery has completed.
        // Otherwise this effect can erase a path while its previous accepted model is restorable.
        if (localModelPath.isNotBlank() && !java.io.File(localModelPath).exists()) {
            localModelPath = ""
            localFallbackEnabled = false
            prefs.edit()
                .remove("local_model_path")
                .putBoolean("local_ai_fallback_enabled", false)
                .apply()
        }
        if (!recovered) {
            localEngineStatus = "Model recovery needs attention; existing model files were preserved."
        }
    }
    val showLocalAiAdvantagesDialogState = remember { mutableStateOf(false) }
    var showLocalAiAdvantagesDialog by showLocalAiAdvantagesDialogState
    val showLocalAiSetupPromptDialogState = remember { mutableStateOf(false) }
    var showLocalAiSetupPromptDialog by showLocalAiSetupPromptDialogState
    val showLocalModelGuideDialogState = remember { mutableStateOf(false) }
    var showLocalModelGuideDialog by showLocalModelGuideDialogState
    // Keep starter-download ownership and progress at the screen scope so closing the guide
    // never loses the active Job reference or the ability to cancel/reopen progress.
    var starterDownloadBusy by remember { mutableStateOf(false) }
    var starterDownloadJob by remember { mutableStateOf<Job?>(null) }
    var starterDownloadStatus by remember { mutableStateOf<String?>(null) }
    var starterDownloadProgressBytes by remember { mutableLongStateOf(0L) }
    var showStarterDownloadConfirm by remember { mutableStateOf(false) }

    // Offer the local setup path on first Full launch, not only after a failed request.
    // The versioned seen flag is written only after the owner dismisses or chooses an action.
    LaunchedEffect(LocalEngineHolder.isAvailable, importedLocalModels.isEmpty(), ownerDataGate.canAccessOwnerData(), guestMode, starterDownloadBusy) {
        if (guestMode || starterDownloadBusy || !ownerDataGate.canAccessOwnerData()) return@LaunchedEffect
        val alreadyPrompted = prefs.getBoolean(KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY, false) ||
            prefs.getBoolean("keyless_local_setup_prompt_seen", false)
        if (!showLocalAiSetupPromptDialog && KeylessSetupPromptPolicy.shouldOfferFirstRunLocalModelSetup(
                localRuntimeAvailable = LocalEngineHolder.isAvailable,
                localModelAvailable = importedLocalModels.isNotEmpty(),
                alreadyPrompted = alreadyPrompted
            )
        ) {
            showLocalAiSetupPromptDialog = true
        }
    }
    val pendingLocalImportUriState = remember { mutableStateOf<Uri?>(null) }
    var pendingLocalImportUri by pendingLocalImportUriState
    val pendingLocalPreflightState = remember { mutableStateOf<LocalModelPreflightReport?>(null) }
    var pendingLocalPreflight by pendingLocalPreflightState
    var importingLocalModelBusy by remember { mutableStateOf(false) }
    var ghFactoryRepo by remember { mutableStateOf(prefs.getString("gh_factory_repo", "").orEmpty()) }
    var ghFactoryBranch by remember { mutableStateOf(prefs.getString("gh_factory_branch", "main").orEmpty().ifBlank { "main" }) }
    var ghFactoryWorkflow by remember { mutableStateOf(prefs.getString("gh_factory_workflow", "build-app.yml").orEmpty().ifBlank { "build-app.yml" }) }
    var ghFactoryToken by remember { mutableStateOf(providerKeys["github_factory"].orEmpty()) }
    val publishCommittedProviderKeys: (Map<String, String>) -> Unit = { committed ->
        val previousVerified = verifiedProviderKeysSnapshot.value
        val currentDrafts = providerKeys
        val mergedDrafts = committed.toMutableMap()
        (currentDrafts.keys + previousVerified.keys).forEach { key ->
            if (currentDrafts[key] != previousVerified[key]) {
                val draftValue = currentDrafts[key]
                if (draftValue == null) mergedDrafts.remove(key) else mergedDrafts[key] = draftValue
            }
        }
        val factoryDraft = ghFactoryToken
        val previousFactory = previousVerified["github_factory"].orEmpty()
        providerKeys = mergedDrafts
        if (factoryDraft == previousFactory) {
            ghFactoryToken = committed["github_factory"].orEmpty()
        }
        verifiedProviderKeysSnapshot.value = committed.toMap()
    }
    val publishCommittedLinkedAccounts: (Map<String, LinkedProviderAccount>) -> Unit = { committed ->
        val previousVerified = verifiedLinkedAccountsSnapshot.value
        val currentDrafts = linkedAccounts
        val mergedDrafts = committed.toMutableMap()
        (currentDrafts.keys + previousVerified.keys).forEach { key ->
            if (currentDrafts[key] != previousVerified[key]) {
                val draftValue = currentDrafts[key]
                if (draftValue == null) mergedDrafts.remove(key) else mergedDrafts[key] = draftValue
            }
        }
        linkedAccounts = mergedDrafts
        verifiedLinkedAccountsSnapshot.value = committed.toMap()
    }
    var appFactoryStatus by remember { mutableStateOf<String?>(null) }
    var appFactoryBusy by remember { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    val composerFocusRequester = remember { FocusRequester() }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingImages by remember { mutableStateOf(PendingAttachmentStore.load(context)) }
    var chatFocusMode by rememberSaveable { mutableStateOf(false) }
    var expandedImagePreview by remember { mutableStateOf<Pair<androidx.compose.ui.graphics.ImageBitmap, String>?>(null) }
    var canvasPreviewSnippet by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(pendingImages, guestMode) {
        if (guestMode) PendingAttachmentStore.clear(context) else PendingAttachmentStore.save(context, pendingImages)
    }
    val scope = rememberCoroutineScope()
    var showSettings by remember { mutableStateOf(false) }
    var showPenpotKeyCopyDialog by remember { mutableStateOf(false) }
    var penpotBridgeCheckLoading by remember { mutableStateOf(false) }
    var penpotBridgeCheckResult by remember { mutableStateOf<PenpotBridgeManifestChecker.CheckResult?>(null) }
    val providerLiveLatencyMs = remember { mutableStateMapOf<String, Long>() }
    val providerLiveErrors = remember { mutableStateMapOf<String, Int>() }
    val providerLiveSuccesses = remember { mutableStateMapOf<String, Int>() }
    var pendingTriggerActions by remember { mutableStateOf(NousTriggerEngine.loadPendingActions(context)) }
    var showTriggerManagerDialog by remember { mutableStateOf(false) }
    var showDeepControlDialog by remember { mutableStateOf(false) }
    var showSkillPackDialog by remember { mutableStateOf(false) }

    LaunchedEffect(oauthCallbackUri, ownerDataGate.canAccessOwnerData()) {
        val uri = oauthCallbackUri ?: return@LaunchedEffect
        val isPenpotCallback = PenpotOAuthClientMetadata.isCallbackUri(
            uri.scheme, uri.host, uri.path, BuildConfig.APPLICATION_ID
        )
        if (isPenpotCallback && !ownerDataGate.canAccessOwnerData()) {
            oauthStatusBanner = "Unlock NOUS owner mode to complete Penpot sign-in."
            return@LaunchedEffect
        }
        onConsumeOAuthCallback()
        if (isPenpotCallback) {
            oauthStatusBanner = "Validating Penpot OAuth callback and issuer…"
            val secureStore = PenpotOAuthEncryptedStore(context)
            when (val callback = secureStore.consumePending(uri.toString())) {
                is PenpotOAuthCallbackResult.Accepted -> {
                    oauthStatusBanner = "Exchanging Penpot authorization code securely…"
                    PenpotOAuthTokenClient().exchange(callback.authorization).onSuccess { token ->
                        runCatching {
                            secureStore.saveToken(
                                token,
                                callback.authorization.pending.issuer,
                                callback.authorization.pending.resource
                            )
                        }.onSuccess {
                            oauthStatusBanner = "Penpot account authorization saved securely. Open a Penpot design file and choose MCP → Connect; design-tab connection is a separate step."
                            showSettings = true
                        }.onFailure { err ->
                            oauthStatusBanner = err.message ?: "Penpot token could not be stored securely."
                            showSettings = true
                        }
                    }.onFailure { err ->
                        oauthStatusBanner = err.message ?: "Penpot token exchange failed."
                        showSettings = true
                    }
                }
                is PenpotOAuthCallbackResult.Rejected -> {
                    oauthStatusBanner = "Penpot sign-in rejected: " + callback.reason
                    showSettings = true
                }
            }
        } else {
            val code = uri.getQueryParameter("code").orEmpty()
            val returnedState = uri.getQueryParameter("state")
            val session = pendingOAuthSession
            if (session != null && !ProviderAccountLinker.validateOAuthState(returnedState, session)) {
                pendingOAuthSession = null
                oauthStatusBanner = "OAuth state mismatch rejected for security. Please start sign-in again."
                showSettings = true
            } else if (code.isNotBlank() && session != null && session.providerId == "openrouter") {
                oauthStatusBanner = "Completing OpenRouter OAuth PKCE sign-in…"
                val exchangeResult = ProviderAccountLinker.exchangeOpenRouterPkceCode(code, session.codeVerifier)
                exchangeResult.onSuccess { mintedKey ->
                    val updatedKeys = providerKeys + ("openrouter" to mintedKey)
                    val acct = LinkedProviderAccount(
                        providerId = "openrouter",
                        accountLabel = "OpenRouter OAuth Session",
                        identityBadge = IdentityBadge.GOOGLE,
                        authMethod = "OAuth PKCE",
                        linkedAtMillis = System.currentTimeMillis()
                    )
                    val updatedLinks = linkedAccounts + ("openrouter" to acct)
                    providerKeys = updatedKeys
                    linkedAccounts = updatedLinks
                    pendingOAuthSession = null
                    showSettings = true
                    val credentialsSaved = onSaveSettings(
                        selectedProvider,
                        updatedKeys,
                        updatedLinks,
                        providerModels,
                        customEndpointUrl,
                        upgradeServiceUrl,
                        instructions,
                        webSearch,
                        freeOnlyMode,
                        automaticFallback,
                        allowPaidApi,
                        fallbackOrder,
                        false,
                        true,
                        publishCommittedProviderKeys,
                        publishCommittedLinkedAccounts
                    )
                    if (credentialsSaved) {
                        verifiedProviderKeysSnapshot.value = updatedKeys.toMap()
                        verifiedLinkedAccountsSnapshot.value = updatedLinks.toMap()
                    }
                    oauthStatusBanner = if (credentialsSaved) {
                        "OpenRouter signed in via OAuth PKCE and key saved."
                    } else {
                        "OAuth completed, but NOUS could not securely save the credential. Keep this screen open and retry after resolving the vault warning."
                    }
                }.onFailure { err ->
                    pendingOAuthSession = null
                    oauthStatusBanner = err.message ?: "OAuth sign-in failed."
                    showSettings = true
                }
            } else if (code.isNotBlank()) {
                oauthStatusBanner = "Received OAuth authorization code, but no active PKCE session matched. Retry sign-in from Settings."
                showSettings = true
            }
        }
    }
    LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) {
            oauthStatusBanner = null
            PenpotMcpClipboard.clearIfOwned(context)
        }
    }

    LaunchedEffect(ownerDataGate.canAccessOwnerData()) {
        if (!ownerDataGate.canAccessOwnerData()) PenpotSessionRegistry.clear()
    }

    val cameraPrefs = remember { context.getSharedPreferences("nous_camera_state", android.content.Context.MODE_PRIVATE) }
    var cameraUri by rememberSaveable {
        mutableStateOf(cameraPrefs.getString("pending_camera_uri", null)?.let { runCatching { Uri.parse(it) }.getOrNull() })
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        scope.launch {
            runCatching {
                require(pendingImages.size + uris.size <= MAX_IMAGES_PER_PROMPT) { "You can attach up to 5 images to one prompt." }
                val added = uris.map { uri -> kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { prepareImage(context, uri) } }
                val total = (pendingImages + added).sumOf { it.dataBase64.length * 3L / 4L }
                require(total <= MAX_TOTAL_IMAGE_BYTES) { "Compressed images exceed the 14 MB combined upload limit. Remove an image and try again." }
                pendingImages = pendingImages + added
                if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load selected images." }
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = cameraUri ?: cameraPrefs.getString("pending_camera_uri", null)?.let { runCatching { Uri.parse(it) }.getOrNull() }
        cameraPrefs.edit().remove("pending_camera_uri").apply()
        cameraUri = null
        if (success && uri != null) scope.launch {
            runCatching {
                require(pendingImages.size < MAX_IMAGES_PER_PROMPT) { "You can attach up to 5 images to one prompt." }
                val image = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { prepareImage(context, uri) }
                val total = (pendingImages + image).sumOf { it.dataBase64.length * 3L / 4L }
                require(total <= MAX_TOTAL_IMAGE_BYTES) { "Compressed images exceed the 14 MB combined upload limit." }
                pendingImages = pendingImages + image
                if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not process camera image." }
        }
    }
    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        scope.launch {
            runCatching {
                require(pendingImages.size + uris.size <= MAX_IMAGES_PER_PROMPT) { "You can attach up to 5 files to one prompt." }
                val added = uris.map { uri -> kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { prepareDocument(context, uri) } }
                val total = (pendingImages + added).sumOf { it.dataBase64.length * 3L / 4L }
                require(total <= MAX_TOTAL_IMAGE_BYTES) { "Attachments exceed the 14 MB combined upload limit. Remove one and try again." }
                pendingImages = pendingImages + added
                if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.ATTACHMENT_ADDED)
            }.onFailure { error = it.message ?: "Could not load the selected files." }
        }
    }
    var voiceAutoExecute by remember { mutableStateOf(false) }
    var continuousVoiceMode by remember { mutableStateOf(prefs.getBoolean("continuous_voice_mode", false)) }
    var selectedImageAspect by remember { mutableStateOf(prefs.getString("image_aspect", ImageAspectPreset.SQUARE.id).orEmpty().ifBlank { ImageAspectPreset.SQUARE.id }) }
    var selectedImageStyle by remember { mutableStateOf(prefs.getString("image_style", ImageStylePreset.NATURAL.id).orEmpty().ifBlank { ImageStylePreset.NATURAL.id }) }
    var resumeHandsFreeAfterSpeech by remember { mutableStateOf(false) }
    var pendingAutoSpeakReply by remember { mutableStateOf<String?>(null) }
    var speakPhoneCommands by remember { mutableStateOf(false) }
    var pendingVoiceAutoSend by remember { mutableStateOf(false) }
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val rawSpoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim().orEmpty()
        val spoken = if (rawSpoken.isBlank()) {
            null
        } else if (wakeWordEnabled) {
            com.aetherai.app.data.NousAssistantPersona.normalizeWakePhrase(rawSpoken, assistantName).first
        } else {
            rawSpoken
        }
        if (!spoken.isNullOrBlank()) {
            if (voiceAutoExecute || continuousVoiceMode) {
                voiceAutoExecute = false
                draft = spoken
                pendingVoiceAutoSend = true
            } else {
                draft = listOf(draft, spoken).filter { it.isNotBlank() }.joinToString(" ")
                if (DeviceCapabilities.parseVoiceOrTextPhoneCommand(spoken) != null) {
                    pendingVoiceAutoSend = true
                }
            }
        } else {
            voiceAutoExecute = false
        }
    }
    var pendingLocationRetry by remember { mutableStateOf(false) }
    var flashlightEnabled by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<ChatMessage>().apply { addAll(initialMessages) } }
    var conversationId by remember { mutableStateOf(initialConversationId) }
    var pendingSmsConfirmation by remember { mutableStateOf<PhoneCommandOutcome?>(null) }
    var editableSmsBody by remember { mutableStateOf("") }
    var pendingSmsOwnerSessionId by remember { mutableStateOf("") }
    var pendingSmsReadFilter by remember { mutableStateOf("") }
    var pendingSmsReadOwnerSessionId by remember { mutableStateOf("") }
    val smsPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grantedMap ->
        val readGranted = grantedMap[Manifest.permission.READ_SMS] == true
        val assistantRoleHeld = NousAssistantRoleController.status(context) == NousAssistantRoleStatus.SELECTED
        val ownerReadSessionValid = pendingSmsReadOwnerSessionId.isNotBlank() &&
            OwnerAccessController.isOwnerSessionActive(context) &&
            OwnerAccessController.currentOwnerSessionId(context) == pendingSmsReadOwnerSessionId
        try {
            when {
                readGranted && assistantRoleHeld && ownerReadSessionValid -> {
                    val filter = pendingSmsReadFilter
                    val inboxMessages = DeviceCapabilities.readSmsInbox(context, limit = 6, filterQuery = filter)
                    val summary = if (inboxMessages.isNotEmpty()) {
                        "SMS inbox access granted. Recent matching messages:\n" +
                            inboxMessages.joinToString("\n") { "• ${it.address}: ${it.body}" }
                    } else {
                        "SMS inbox access granted. No matching inbox messages were found."
                    }
                    messages.add(ChatMessage(text = summary, fromUser = false, modelId = "sms"))
                }
                !ownerReadSessionValid -> {
                    messages.add(
                        ChatMessage(
                            text = "The owner session changed while SMS permission was open. No inbox messages were read; unlock NOUS and request access again.",
                            fromUser = false,
                            modelId = "sms"
                        )
                    )
                }
                !assistantRoleHeld -> {
                    messages.add(
                        ChatMessage(
                            text = "NOUS is no longer the default Android Assistant. No SMS inbox messages were read.",
                            fromUser = false,
                            modelId = "sms"
                        )
                    )
                }
                else -> {
                    error = "READ_SMS permission was not granted. No inbox messages were read."
                }
            }
        } finally {
            pendingSmsReadFilter = ""
            pendingSmsReadOwnerSessionId = ""
        }
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val matches = DeviceCapabilities.searchContacts(context, "")
            android.widget.Toast.makeText(context, "Contacts loaded: ${matches.size} entries", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            error = "Contacts permission denied. Enable Contacts permission in Android App Settings to search phone contacts."
        }
    }
    DisposableEffect(Unit) {
        val unregisterTorch = DeviceCapabilities.registerTorchStateListener(context) { isOn ->
            flashlightEnabled = isOn
        }
        onDispose {
            unregisterTorch?.invoke()
            if (flashlightEnabled) {
                runCatching { DeviceCapabilities.setFlashlight(context, false) }
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants.values.any { it }
        if (granted) {
            val loc = DeviceCapabilities.readCurrentLocation(context)
            if (loc != null) {
                android.widget.Toast.makeText(context, "GPS: ${loc.formattedLine()}", android.widget.Toast.LENGTH_SHORT).show()
            }
            if (pendingLocationRetry) {
                pendingLocationRetry = false
            }
        } else {
            pendingLocationRetry = false
            error = "Location permission denied. Enable GPS/Location in Android App Settings to share coordinates with NOUS."
        }
    }
    val chatListState = rememberLazyListState()
    var selectedTab by remember { mutableStateOf("Chat") }
    var showNavigationOverflow by remember { mutableStateOf(false) }
    var recoveredAgentTasks by remember { mutableStateOf<List<AgentTaskCheckpoint>>(emptyList()) }
    var recoveredAgentJobs by remember { mutableStateOf<List<com.aetherai.app.agent.AgentJobRecord>>(emptyList()) }
    var recoveredOwnerNotes by remember { mutableStateOf<List<com.aetherai.app.agent.OwnerLocalNote>>(emptyList()) }
    var recoveredActionOutcomeReviews by remember { mutableStateOf<List<com.aetherai.app.agent.AgentActionOutcomeReviewItem>>(emptyList()) }
    var recoveredAgentTasksLoading by remember { mutableStateOf(false) }
    var recoveredAgentTasksError by remember { mutableStateOf<String?>(null) }
    val approvalRequestFlow = remember(agentToolRuntime) {
        agentToolRuntime?.pendingApprovals ?: kotlinx.coroutines.flow.MutableStateFlow(emptyList<com.aetherai.app.agent.AgentApprovalRequest>())
    }
    val pendingApprovalRequests by approvalRequestFlow.collectAsState()
    LaunchedEffect(ownerUnlocked, guestMode, agentToolRuntime) {
        if (!ownerUnlocked || guestMode) agentToolRuntime?.cancelPendingApprovals()
    }
    LaunchedEffect(ownerUnlocked, guestMode, selectedTab, agentToolRuntime) {
        if (selectedTab in setOf("Tasks", "Work Center") && ownerUnlocked && !guestMode) {
            recoveredAgentTasksLoading = true
            recoveredAgentTasksError = null
            try {
                recoveredAgentTasks = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listTaskHistory().orEmpty()
                }
                recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listOwnerJobs().orEmpty()
                }
                recoveredOwnerNotes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listOwnerPrivateNotes().orEmpty()
                }
                recoveredActionOutcomeReviews = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    agentToolRuntime?.listOwnerActionOutcomesRequiringReview().orEmpty()
                }
            } catch (_: Exception) {
                recoveredAgentTasks = emptyList()
                recoveredAgentJobs = emptyList()
                recoveredOwnerNotes = emptyList()
                recoveredActionOutcomeReviews = emptyList()
                recoveredAgentTasksError = "Secure task recovery is unavailable. No task was resumed. Check device security storage and try again."
            } finally {
                recoveredAgentTasksLoading = false
            }
        } else if (guestMode || !ownerUnlocked) {
            recoveredAgentTasks = emptyList()
            recoveredAgentJobs = emptyList()
            recoveredOwnerNotes = emptyList()
            recoveredActionOutcomeReviews = emptyList()
            recoveredAgentTasksError = null
            recoveredAgentTasksLoading = false
        }
    }
    val tabHistory = remember { mutableStateListOf<String>() }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    fun navigateToTab(target: String) {
        if (!com.aetherai.app.data.NousNavigationPolicy.canNavigateTo(target, guestMode)) return
        if (target != selectedTab) {
            if (tabHistory.lastOrNull() != selectedTab) {
                tabHistory.add(selectedTab)
            }
            selectedTab = target
        }
        if (target == "Settings") showSettings = true
    }

    LaunchedEffect(incomingSharedText, incomingSharedUris) {
        if (!incomingSharedText.isNullOrBlank() || incomingSharedUris.isNotEmpty()) {
            if (!incomingSharedText.isNullOrBlank()) {
                draft = if (draft.isBlank()) incomingSharedText else "$draft\n\n$incomingSharedText"
            }
            if (incomingSharedUris.isNotEmpty()) {
                runCatching {
                    val loaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        incomingSharedUris.map { uri ->
                            val mime = context.contentResolver.getType(uri).orEmpty()
                            if (mime.startsWith("image/")) {
                                prepareImage(context, uri)
                            } else {
                                prepareDocument(context, uri)
                            }
                        }
                    }
                    if (loaded.isNotEmpty()) {
                        pendingImages = (pendingImages + loaded).take(MAX_IMAGES_PER_PROMPT)
                    }
                }.onFailure { err ->
                    error = err.message ?: "Could not load shared attachment."
                }
            }
            navigateToTab("Chat")
            onConsumeIncomingShare()
        }
    }
    val restorePromptVersionCode = remember(context) {
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toLong()
        }.getOrDefault(-1L)
    }
    val lastRestorePromptVersionCode = prefs.getLong("vault_restore_prompt_version_code", -1L)
    val showVaultBackupDialogState = remember(
        initialLockedVaultJson, restorePromptVersionCode, lastRestorePromptVersionCode
    ) {
        mutableStateOf(
            com.aetherai.app.data.RestorePromptPolicy.shouldShowLockedBackupPrompt(
                hasLockedBackup = !initialLockedVaultJson.isNullOrBlank(),
                currentVersionCode = restorePromptVersionCode,
                lastPromptedVersionCode = lastRestorePromptVersionCode
            )
        )
    }
    fun markRestorePromptHandled() {
        if (restorePromptVersionCode > 0L) {
            prefs.edit().putLong("vault_restore_prompt_version_code", restorePromptVersionCode).apply()
        }
    }
    var showVaultBackupDialog by showVaultBackupDialogState
    var firstLaunchRestoreRequested by remember { mutableStateOf(false) }
    var vaultPassphrase by remember { mutableStateOf("") }
    var restoreCredentialsSelected by remember { mutableStateOf(true) }
    var restoreSettingsSelected by remember { mutableStateOf(true) }
    var restoreConversationsSelected by remember { mutableStateOf(true) }
    var restoreAssistantDataSelected by remember { mutableStateOf(true) }
    var restoreTriggersSelected by remember { mutableStateOf(true) }
    var restoreResearchWorkspaceSelected by remember { mutableStateOf(true) }
    var restoreResearchWorkspaceReplaceConfirmed by remember { mutableStateOf(false) }
    val vaultPendingRestoreJsonState = remember { mutableStateOf<String?>(initialLockedVaultJson) }
    var vaultPendingRestoreJson by vaultPendingRestoreJsonState
    val vaultStatusMsgState = remember {
        mutableStateOf<String?>(
            if (!initialLockedVaultJson.isNullOrBlank()) {
                "Found encrypted key vault in ${initialLockedVaultSource.ifBlank { "storage" }}. Enter your passphrase to unlock and restore."
            } else null
        )
    }
    var vaultStatusMsg by vaultStatusMsgState
    var showFirstLaunchKeyPrompt by remember {
        mutableStateOf(
            initialProviderKeys.isEmpty() &&
                initialLockedVaultJson.isNullOrBlank() &&
                !SecureKeyVault.isFirstLaunchRestorePromptDismissed(prefs)
        )
    }

    LaunchedEffect(initialAutoRestoredCount) {
        if (initialAutoRestoredCount > 0) {
            val src = initialAutoRestoredSource.ifBlank { "System Backup" }
            android.widget.Toast.makeText(
                context,
                "Auto-restored $initialAutoRestoredCount API key(s) from $src",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        // Tune hardware accelerator preference to the phone's chipset without downloading or copying any model files.
        val hw = LocalDeviceProvider.inspectHardware(context)
        if (prefs.getString("local_accelerator_mode", "").isNullOrBlank()) {
            localAcceleratorId = hw.recommendedBackend.id
            prefs.edit().putString("local_accelerator_mode", hw.recommendedBackend.id).apply()
        }
        if (localModelPath.isBlank()) {
            localEngineStatus = "Chipset Ready (${hw.recommendedBackend.label}) · No local model installed (0 MB)"
        }

        // First-run fallback is proactive: do not wait for the owner to send a failed chat.
        // AICore's status is device-specific and can change after system updates.
        if (
            selectedProvider == "gemini_nano" &&
            localModelPath.isBlank() &&
            LocalDeviceProvider.listImportedModels(context).isEmpty() &&
            !(prefs.getBoolean(KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY, false) ||
                prefs.getBoolean("keyless_local_setup_prompt_seen", false))
        ) {
            val nanoStatus = runCatching { GeminiNanoProvider().checkAvailability() }.getOrNull()
            if (nanoStatus == com.google.mlkit.genai.common.FeatureStatus.UNAVAILABLE) {
                // Do not persist dismissal before the owner has handled the dialog.
                // The dialog's explicit dismiss/choice path writes the versioned seen flag.
                showLocalAiSetupPromptDialog = true
            }
        }
    }

    // Automatic vault mirroring is intentionally disabled. Explicit owner export remains available.


    val exportWorkspaceBundleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val convsArr = org.json.JSONArray()
                store.list().forEach { meta ->
                    val msgsArr = org.json.JSONArray()
                    store.load(meta.id).forEach { msg ->
                        msgsArr.put(
                            org.json.JSONObject()
                                .put("fromUser", msg.fromUser)
                                .put("text", msg.text)
                                .put("providerName", msg.providerName)
                                .put("modelId", msg.modelId)
                        )
                    }
                    convsArr.put(
                        org.json.JSONObject()
                            .put("id", meta.id)
                            .put("title", meta.title)
                            .put("messages", msgsArr)
                    )
                }
                val rulesArr = org.json.JSONArray()
                NousTriggerEngine.loadRules(context).forEach { rule ->
                    rulesArr.put(
                        org.json.JSONObject()
                            .put("id", rule.id)
                            .put("name", rule.name)
                            .put("triggerType", rule.triggerType)
                            .put("matchPattern", rule.matchPattern)
                            .put("promptOrReplyTemplate", rule.promptOrReplyTemplate)
                            .put("autoExecute", rule.autoExecute)
                    )
                }
                val settingsObj = org.json.JSONObject()
                    .put("selectedProvider", selectedProvider)
                    .put("linkedProviderIds", org.json.JSONArray(linkedAccounts.keys.toList()))
                val bundleJson = ConversationExporter.buildWorkspaceBundleJson(
                    conversationsJson = convsArr.toString(),
                    triggerRulesJson = rulesArr.toString(),
                    settingsJson = settingsObj.toString()
                )
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(bundleJson) }
                vaultStatusMsg = "Exported full NOUS workspace bundle (conversations, triggers & settings)."
            }.onFailure { err ->
                vaultStatusMsg = err.message ?: "Could not export workspace bundle."
            }
        }
    }
    val exportVaultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                SecureKeyVault.requireFullBackupCredentialState(
                    providerReadFailureActive = !isProviderKeysVaultReadable(),
                    linkedReadFailureActive = !isLinkedAccountsVaultReadable(),
                    restoreJournalUnresolved = !isCredentialVaultHealthy()
                )
                val settingsSnapshot = mapOf(
                    "provider" to selectedProvider,
                    "provider_models_json" to serializeStringMap(providerModels),
                    "custom_endpoint_url" to customEndpointUrl,
                    "upgrade_service_url" to upgradeServiceUrl,
                    "system_prompt" to instructions,
                    "web_search" to webSearch,
                    "free_only_mode" to freeOnlyMode,
                    "routing_mode" to routingMode,
                    "automatic_fallback" to automaticFallback,
                    "allow_paid_api" to allowPaidApi,
                    "theme_mode" to themeMode,
                    "text_scale" to textScale.toDouble(),
                    "accent_color" to accentColor,
                    "show_chat_tips" to com.aetherai.app.data.ChatTipsRestorePolicy.exportValue(prefs.all["show_chat_tips"]),
                    "voice_style" to (prefs.getString("voice_style", "natural") ?: "natural"),
                    "attitude_style" to (prefs.getString("attitude_style", "balanced") ?: "balanced"),
                    "personality_preset" to (prefs.getString("personality_preset", "assistant") ?: "assistant"),
                    "response_style" to (prefs.getString("response_style", "balanced") ?: "balanced"),
                    "proactive_followups" to prefs.getBoolean("proactive_followups", false),
                    "allow_adult_content" to prefs.getBoolean("allow_adult_content", false),
                    "refresh_interval_minutes" to prefs.getInt("refresh_interval_minutes", 60),
                    "panel_transparency_pct" to prefs.getInt("panel_transparency_pct", 92),
                    "custom_font_hex" to (prefs.getString("custom_font_hex", "") ?: ""),
                    "custom_bg_hex" to (prefs.getString("custom_bg_hex", "") ?: ""),
                    "widget_bg_color" to (prefs.getString("widget_bg_color", "#121622") ?: "#121622"),
                    "widget_bg_alpha" to prefs.getInt("widget_bg_alpha", 92),
                    "widget_font_color" to (prefs.getString("widget_font_color", "") ?: ""),
                    "widget_size_preset" to (prefs.getString("widget_size_preset", "normal") ?: "normal"),
                    "widget_scale_pct" to (prefs.getString("widget_scale_pct", "100") ?: "100")
                )
                val systemWorkspaceData = SecureKeyVault.serializeWorkspaceData(context)
                val encryptedJson = SecureKeyVault.exportEncryptedVaultBackup(
                    passphrase = vaultPassphrase,
                    keysMap = providerKeys,
                    linkedAccountsJson = ProviderAccountLinker.serializeLinkedAccountsJson(linkedAccounts),
                    settingsMap = settingsSnapshot,
                    conversationsJson = SecureKeyVault.serializeAllConversations(store),
                    workspaceDataJson = systemWorkspaceData
                )
                val verified = SecureKeyVault.importEncryptedVaultBackup(encryptedJson, vaultPassphrase)
                check(verified.keys.keys.containsAll(providerKeys.filterValues { it.isNotBlank() }.keys)) { "Backup verification failed: provider credentials are incomplete." }
                check(verified.conversationsJson.isNotBlank()) { "Backup verification failed: conversation history is missing." }
                check(verified.workspaceDataJson.isNotBlank()) { "Backup verification failed: workspace configuration is missing." }
                val workspaceCheck = JSONObject(verified.workspaceDataJson)
                check(workspaceCheck.has("triggerRules") && workspaceCheck.has("pendingTriggerActions") &&
                    workspaceCheck.has("preferenceFiles") && workspaceCheck.has("connectorTokens") &&
                    workspaceCheck.has("researchWorkspaceSnapshot")) {
                    "Backup verification failed: assistant or Research Workspace data is incomplete."
                }
                val researchCheck = JSONObject(workspaceCheck.getString("researchWorkspaceSnapshot"))
                check(researchCheck.has("projects") && researchCheck.has("tasks") && researchCheck.has("evidence")) {
                    "Backup verification failed: Research Workspace snapshot is incomplete."
                }
                check(verified.settings.keys.containsAll(settingsSnapshot.keys)) { "Backup verification failed: app settings are incomplete." }
                check(verified.linkedAccountsJson.isNotBlank()) { "Backup verification failed: linked-account section is missing." }
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(encryptedJson.toByteArray(Charsets.UTF_8))
                } ?: error("Could not write the backup file to the selected location.")
                SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                val backupBytes = encryptedJson.toByteArray(Charsets.UTF_8)
                val history = runCatching { JSONArray(prefs.getString("system_backup_history_json", "[]")) }.getOrElse { JSONArray() }
                history.put(JSONObject().put("createdAt", System.currentTimeMillis()).put("appVersion", "1.10.152")
                    .put("fileName", "NOUS-System-Backup.json").put("sizeBytes", backupBytes.size).put("verified", true).put("formatVersion", 3))
                while (history.length() > 10) history.remove(0)
                prefs.edit().putString("system_backup_history_json", history.toString()).apply()
                vaultStatusMsg = "System backup created and cryptographically verified. " + verified.keys.size + " provider key(s), " + store.list().size + " conversation(s), " + NousTriggerEngine.loadRules(context).size + " trigger rule(s), linked accounts, assistant data, and settings included."
                android.widget.Toast.makeText(context, "NOUS System Backup verified", android.widget.Toast.LENGTH_SHORT).show()
            }.onFailure {
                vaultStatusMsg = it.message ?: "Could not create system backup."
            }
        }
    }

    val importLocalModelLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null && !guestMode && ownerDataGate.canAccessOwnerData()) {
            val preflight = LocalDeviceProvider.inspectUriBeforeImport(context, uri, null)
            pendingLocalImportUri = uri
            pendingLocalPreflight = preflight
        } else if (uri != null) {
            error = "Unlock owner mode before importing a persistent local model."
        }
    }

    val importVaultLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                require(raw.isNotBlank()) { "Selected backup file is empty." }
                vaultPendingRestoreJson = raw
                if (firstLaunchRestoreRequested) {
                    showVaultBackupDialog = true
                    firstLaunchRestoreRequested = false
                }
                if (JSONObject(raw).optString("format") == "nous-workspace-bundle-v1") {
                    vaultStatusMsg = "Legacy workspace bundle loaded. It contains chats and trigger rules but is not encrypted. Tap Restore System Backup to import it."
                } else {
                    SecureKeyVault.saveVaultDocumentUri(context, prefs, uri)
                    vaultStatusMsg = "Backup file loaded. Enter your passphrase below and tap Decrypt & Restore."
                }
            }.onFailure {
                firstLaunchRestoreRequested = false
                vaultStatusMsg = it.message ?: "Could not read selected backup file."
            }
        } else {
            firstLaunchRestoreRequested = false
        }
    }

    var exportTarget by remember { mutableStateOf<Pair<String, List<ChatMessage>>?>(null) }
    var pendingExportContent by remember { mutableStateOf("") }
    var pendingExportMime by remember { mutableStateOf("text/markdown") }
    val exportFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri: Uri? ->
        if (uri != null && pendingExportContent.isNotEmpty()) {
            runCatching {
                val output = context.contentResolver.openOutputStream(uri)
                    ?: error("Android could not open the selected destination.")
                output.use { out -> out.write(pendingExportContent.toByteArray(Charsets.UTF_8)) }
                android.widget.Toast.makeText(context, "Conversation exported", android.widget.Toast.LENGTH_SHORT).show()
            }.onFailure {
                error = it.message ?: "Could not save exported conversation."
            }
        }
    }
    // Persist only a small cache-file path across Activity recreation; never put large code
    // payloads in rememberSaveable/Bundle state.
    var pendingCodeExportPath by rememberSaveable { mutableStateOf<String?>(null) }
    val codeExportFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri: Uri? ->
        val sourcePath = pendingCodeExportPath
        pendingCodeExportPath = null
        if (!sourcePath.isNullOrBlank()) {
            val sourceFile = java.io.File(sourcePath)
            if (uri != null) {
                scope.launch {
                    try {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            val cacheRoot = context.cacheDir.canonicalFile
                            require(sourceFile.canonicalFile.parentFile == cacheRoot && sourceFile.isFile) {
                                "The pending generated file is no longer available."
                            }
                            val output = context.contentResolver.openOutputStream(uri)
                                ?: error("Android could not open the selected destination.")
                            sourceFile.inputStream().use { input -> output.use { input.copyTo(it) } }
                        }
                        android.widget.Toast.makeText(context, "File saved successfully", android.widget.Toast.LENGTH_SHORT).show()
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        error = failure.message ?: "Could not save generated file."
                    } finally {
                        // Activity/scope cancellation must not strand the temporary export after
                        // pendingCodeExportPath has been cleared above.
                        kotlinx.coroutines.withContext(
                            kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO
                        ) {
                            sourceFile.delete()
                        }
                    }
                }
            } else {
                // A cancelled UI scope must not strand the cache file after the picker is dismissed.
                scope.launch(kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO) {
                    sourceFile.delete()
                }
            }
        }
    }
    val saveCodeFile: (String, String) -> Unit = { language, code ->
        val extension = com.aetherai.app.data.CodeCanvasExporter.fileExtensionForLanguage(language, code)
        scope.launch {
            val sourceFile = java.io.File(context.cacheDir, "nous-code-export-${java.util.UUID.randomUUID()}.$extension")
            try {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    sourceFile.writeText(code, Charsets.UTF_8)
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO) {
                    sourceFile.delete()
                }
                throw cancelled
            } catch (failure: Exception) {
                kotlinx.coroutines.withContext(
                    kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO
                ) {
                    sourceFile.delete()
                }
                error = failure.message ?: "Could not prepare the generated file for export."
                return@launch
            }
            pendingCodeExportPath = sourceFile.absolutePath
            runCatching {
                codeExportFileLauncher.launch("NOUS-${System.currentTimeMillis()}.$extension")
            }.onFailure { err ->
                pendingCodeExportPath = null
                kotlinx.coroutines.withContext(
                    kotlinx.coroutines.NonCancellable + kotlinx.coroutines.Dispatchers.IO
                ) {
                    sourceFile.delete()
                }
                error = err.message ?: "Could not open Android's file-save dialog."
            }
        }
    }
    var busy by remember { mutableStateOf(false) }
    var tipsEnabled by remember { mutableStateOf(prefs.getBoolean("show_chat_tips", false)) }
    val voiceStyleState = remember { mutableStateOf(prefs.getString("voice_style", "natural") ?: "natural") }
    var voiceStyle by voiceStyleState
    val attitudeStyleState = remember { mutableStateOf(prefs.getString("attitude_style", "balanced") ?: "balanced") }
    var attitudeStyle by attitudeStyleState
    val personalityPresetState = remember { mutableStateOf(prefs.getString("personality_preset", "assistant") ?: "assistant") }
    var personalityPreset by personalityPresetState
    val responseStyleState = remember { mutableStateOf(prefs.getString("response_style", "balanced") ?: "balanced") }
    var responseStyle by responseStyleState
    var proactiveFollowUps by remember { mutableStateOf(prefs.getBoolean("proactive_followups", false)) }
    var allowAdultContent by remember { mutableStateOf(prefs.getBoolean("allow_adult_content", false)) }
    val refreshIntervalMinState = remember { mutableStateOf(prefs.getInt("refresh_interval_minutes", 60).coerceIn(5, 1440)) }
    var refreshIntervalMin by refreshIntervalMinState
    val panelTransparencyPctState = remember { mutableStateOf(prefs.getInt("panel_transparency_pct", 92).coerceIn(20, 100)) }
    var panelTransparencyPct by panelTransparencyPctState
    val customFontHexState = remember { mutableStateOf(prefs.getString("custom_font_hex", "") ?: "") }
    var customFontHex by customFontHexState
    val customBgHexState = remember { mutableStateOf(prefs.getString("custom_bg_hex", "") ?: "") }
    var customBgHex by customBgHexState
    val widgetBgHexState = remember { mutableStateOf(prefs.getString("widget_bg_color", "#121622") ?: "#121622") }
    var widgetBgHex by widgetBgHexState
    val widgetBgAlphaState = remember { mutableStateOf(prefs.getInt("widget_bg_alpha", 92).coerceIn(15, 100)) }
    var widgetBgAlpha by widgetBgAlphaState
    val widgetFontHexState = remember { mutableStateOf(prefs.getString("widget_font_color", "") ?: "") }
    var widgetFontHex by widgetFontHexState
    val widgetSizePresetState = remember { mutableStateOf(prefs.getString("widget_size_preset", "normal") ?: "normal") }
    var widgetSizePreset by widgetSizePresetState
    val widgetScalePctState = remember { mutableStateOf((prefs.getString("widget_scale_pct", "100")?.toIntOrNull() ?: 100).coerceIn(75, 150)) }
    var widgetScalePct by widgetScalePctState
    var showLargeChatBubble by remember {
        mutableStateOf((context as? android.app.Activity)?.intent?.getBooleanExtra("open_chat_bubble", false) == true)
    }
    var bubbleReplyText by remember { mutableStateOf("") }
    var hoverTipVisible by remember { mutableStateOf(false) }
    var composerTipIdx by remember { mutableStateOf((0 until chatEfficiencyTips.size).random()) }

    var chats by remember { mutableStateOf(store.list()) }
    fun endGuestSession() {
        guestSessionManager.revokeSession()
        ownerDataGate.guestMode = false
        ownerDataGate.ownerUnlocked = false
        com.aetherai.app.data.OwnerAccessController.clearSession(context)
        guestMode = false
        guestExpiresAtMillis = 0L
        guestRemainingSeconds = 0L
        ownerUnlocked = false
        messages.clear()
        pendingImages = emptyList()
        draft = ""
        error = null
        chats = emptyList()
        selectedTab = "Chat"
        android.widget.Toast.makeText(context, "Guest session ended. Owner PIN required.", android.widget.Toast.LENGTH_LONG).show()
    }
    fun startGuestSession(durationMillis: Long) {
        if (!ownerUnlocked || !com.aetherai.app.data.OwnerAccessController.isOwnerSessionActive(context)) {
            error = "Unlock NOUS as the owner before granting guest access."
            return
        }
        val session = runCatching {
            guestSessionManager.startSession(ownerApproved = true, durationMillis = durationMillis)
        }.getOrElse { error = it.message ?: "Could not start guest session."; return }
        com.aetherai.app.data.OwnerAccessController.clearSession(context)
        ownerDataGate.ownerUnlocked = false
        ownerDataGate.guestMode = true
        ownerUnlocked = false
        guestExpiresAtMillis = session.expiresAtMillis
        guestRemainingSeconds = ((session.expiresAtMillis - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
        messages.clear()
        pendingImages = emptyList()
        draft = ""
        error = null
        chats = emptyList()
        conversationId = store.newId()
        selectedTab = "Chat"
        showGuestGrantDialog = false
        guestMode = true
        android.widget.Toast.makeText(context, "Temporary guest session started.", android.widget.Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(guestMode, guestExpiresAtMillis) {
        while (guestMode && guestExpiresAtMillis > 0L) {
            val remaining = guestExpiresAtMillis - android.os.SystemClock.elapsedRealtime()
            if (remaining <= 0L || guestSessionManager.currentSession() == null) break
            guestRemainingSeconds = (remaining + 999L) / 1000L
            kotlinx.coroutines.delay(1000L)
        }
        if (guestMode && guestExpiresAtMillis > 0L) endGuestSession()
    }
    var wasGuestMode by remember { mutableStateOf(false) }
    LaunchedEffect(guestMode) {
        if (wasGuestMode && !guestMode) {
            messages.clear()
            pendingImages = emptyList()
            draft = ""
        }
        wasGuestMode = guestMode
    }
    LaunchedEffect(messages.size, messages.lastOrNull()?.id, busy, guestMode) {
        if (!busy && !guestMode && ownerUnlocked) {
            val snapshot = messages.toList()
            val id = conversationId
            val saved = runCatching { kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { store.save(id, snapshot) } }
            chats = store.list()
            if (saved.isFailure || store.lastReadError != null) error = saved.exceptionOrNull()?.message ?: store.lastReadError
        }
    }
    var activeReplyJob by remember { mutableStateOf<Job?>(null) }
    var replyAttemptSequence by remember { mutableStateOf(0L) }
    var activeReplyAttemptId by remember { mutableStateOf<Long?>(null) }
    var pausedThoughtDraft by remember { mutableStateOf<String?>(null) }
    var pausedThoughtMsgId by remember { mutableStateOf<Long?>(null) }

    val conversationSwitchMutex = remember { Mutex() }
    var isSwitchingConversation by remember { mutableStateOf(false) }

    fun openChat(id: String?) {
        if (guestMode || isSwitchingConversation || (id != null && id == conversationId)) return
        isSwitchingConversation = true
        busy = true
        scope.launch {
            try {
                conversationSwitchMutex.withLock {
                    val replyToStop = activeReplyJob
                    val replyAttemptToStop = activeReplyAttemptId
                    val previousConversationId = conversationId
                    // cancelReplyAndSave joins the reply's finally block before taking the
                    // transcript snapshot; the save itself runs off the main thread.
                    val saved = ConversationSwitchCoordinator.cancelReplyAndSave(replyToStop) {
                        val snapshot = messages.toList()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            runCatching { store.save(previousConversationId, snapshot) }
                        }
                    }
                    if (activeReplyJob === replyToStop) activeReplyJob = null
                    if (activeReplyAttemptId == replyAttemptToStop) activeReplyAttemptId = null
                    val saveError = saved.exceptionOrNull()?.message ?: store.lastReadError
                    if (ConversationSwitchPolicy.shouldAbortAfterSave(saved.isSuccess, saveError)) {
                        error = saveError ?: "This conversation could not be saved. Your current chat remains open."
                        return@withLock
                    }

                    pausedThoughtDraft = null
                    pausedThoughtMsgId = null
                    val (loaded, loadError) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val nextMessages = if (id == null) emptyList() else store.load(id)
                        nextMessages to store.lastReadError
                    }
                    conversationId = id ?: store.newId()
                    messages.clear()
                    messages.addAll(loaded)
                    pendingImages = emptyList()
                    draft = ""
                    error = loadError ?: saveError
                    if (selectedTab != "Chat") {
                        if (tabHistory.lastOrNull() != selectedTab) tabHistory.add(selectedTab)
                        selectedTab = "Chat"
                    }
                    chats = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { store.list() }
                }
            } finally {
                isSwitchingConversation = false
                busy = false
            }
        }
    }

    fun interruptThinking() {
        if (isSwitchingConversation) return
        focusManager.clearFocus(force = true)
        hoverTipVisible = false
        if (tipsEnabled && chatEfficiencyTips.size > 1) { composerTipIdx = (composerTipIdx + (1 until chatEfficiencyTips.size).random()) % chatEfficiencyTips.size }
        keyboardController?.hide()
        error = null
        isSwitchingConversation = true
        busy = true
        scope.launch {
            try {
                conversationSwitchMutex.withLock {
                    val job = activeReplyJob
                    val replyAttemptToStop = activeReplyAttemptId
                    val id = conversationId
                    val saved = ConversationSwitchCoordinator.cancelReplyAndSave(job) {
                        if (activeReplyJob === job) activeReplyJob = null
                        if (activeReplyAttemptId == replyAttemptToStop) activeReplyAttemptId = null
                        val targetId = pausedThoughtMsgId
                        if (targetId != null) {
                            val idx = messages.indexOfLast { it.id == targetId }
                            if (idx >= 0) {
                                val existing = messages[idx]
                                val cleanDraft = existing.text
                                    .replace("\n\n— *[Thought paused — tap Continue Thought to finish]*", "")
                                    .replace("\n\n— *[Paused — tap Continue Thought to resume]*", "")
                                    .replace("[Thinking paused — tap Continue Thought when you want me to finish.]", "")
                                    .replace("Paused — tap Continue Thought to resume.", "")
                                    .trim()
                                pausedThoughtDraft = cleanDraft
                                val pausedNote = if (cleanDraft.isBlank()) {
                                    "Paused — tap Continue Thought to resume."
                                } else {
                                    "$cleanDraft\n\n— *[Paused — tap Continue Thought to resume]*"
                                }
                                messages[idx] = existing.copy(text = pausedNote)
                            }
                        } else {
                            pausedThoughtDraft = ""
                            messages.add(
                                ChatMessage(
                                    text = "Paused — tap Continue Thought to resume.",
                                    fromUser = false,
                                    providerName = ProviderCatalog.byId(selectedProvider).displayName,
                                    modelId = "paused"
                                )
                            )
                            pausedThoughtMsgId = messages.last().id
                        }
                        val snapshot = messages.toList()
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            runCatching { store.save(id, snapshot) }
                        }
                    }
                    val saveError = saved.exceptionOrNull()?.message ?: store.lastReadError
                    if (saveError != null) error = saveError
                }
            } finally {
                isSwitchingConversation = false
                busy = false
            }
        }
    }

    fun requestReply(resumePartialThought: String? = null) {
        if (isSwitchingConversation) return
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        busy = true
        error = null
        replyAttemptSequence += 1L
        val requestAttemptId = replyAttemptSequence
        activeReplyAttemptId = requestAttemptId
        // Supersede the previous attempt before cancellation callbacks can mutate this turn.
        activeReplyJob?.cancel()
        if (resumePartialThought == null) {
            pausedThoughtDraft = null
            pausedThoughtMsgId = null
        }
        val requestConversationId = conversationId
        activeReplyJob = scope.launch {
            val streamMsgId = if (resumePartialThought != null && pausedThoughtMsgId != null) {
                pausedThoughtMsgId ?: System.nanoTime()
            } else {
                System.nanoTime()
            }
            pausedThoughtMsgId = streamMsgId
            var insertedBubble = resumePartialThought != null && messages.any { it.id == streamMsgId }
            val previousAttemptMessage = if (resumePartialThought != null) messages.lastOrNull { it.id == streamMsgId } else null
            val previousAttemptSourceContext = previousAttemptMessage?.sourceContextSummary.orEmpty()
            val previousAttemptToolTrace = previousAttemptMessage?.toolExecutionTrace.orEmpty()
            val previousAttemptToolProposal = previousAttemptMessage?.toolProposalTrace.orEmpty()
            var latestAccumulated = resumePartialThought.orEmpty()
            // One recovery prompt maximum for this request, even if the provider retries internally.
            var keylessSetupPromptShownForRequest = false
            try {
                if (!OpenRouterModelCatalog.isFresh() && !providerKeys["openrouter"].isNullOrBlank()) {
                    try {
                        val liveCatalog = OpenRouterModelCatalog.refresh(providerKeys["openrouter"].orEmpty())
                        OpenRouterModelCatalog.persist(prefs, liveCatalog)
                    } catch (_: Exception) {
                        // Stale pricing remains ineligible; continue with other configured free providers.
                    }
                }
                val openRouterKey = providerKeys["openrouter"].orEmpty()
                if (openRouterKey.isNotBlank()) {
                    runCatching { com.aetherai.app.data.OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey) }
                }
                if (openRouterKey.isNotBlank()) {
                    val selectedOpenRouterModel = providerModels["openrouter"].orEmpty()
                        .ifBlank { ProviderCatalog.byId("openrouter").defaultModel }
                    val endpointCandidates = (listOf(selectedOpenRouterModel) +
                        OpenRouterModelCatalog.verifiedFreeModels().take(4).map { it.id }).distinct().take(5)
                    endpointCandidates.forEach { modelId ->
                        if (!OpenRouterEndpointCatalog.isFresh(modelId)) {
                            runCatching {
                                OpenRouterEndpointCatalog.refresh(modelId, openRouterKey)
                                OpenRouterEndpointCatalog.persist(prefs)
                            }
                        }
                    }
                }
                val routes = buildList {
                    val primarySpec = ProviderCatalog.byId(selectedProvider)
                    val primaryModel = providerModels[primarySpec.id].orEmpty().ifBlank { primarySpec.defaultModel }
                    add(
                        ProviderRoute(
                            providerId = primarySpec.id,
                            model = primaryModel,
                            isFreeTier = ProviderCatalog.isModelFreeTier(primarySpec.id, primaryModel),
                            supportsWebSearch = primarySpec.supportsWebSearch,
                            supportsTools = primarySpec.id == "openrouter" && OpenRouterModelCatalog.supportsTools(primaryModel),
                            supportsImages = if (primarySpec.id == "openrouter") OpenRouterModelCatalog.supportsImages(primaryModel) else primarySpec.supportsImages,
                            openRouterAllowedProviders = if (primarySpec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(primaryModel) else emptyList(),
                            openRouterToolProviders = if (primarySpec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(primaryModel, requireTools = true) else emptyList()
                        )
                    )
                    if (primarySpec.id == "gemini" && primaryModel != "gemini-3.5-flash-lite") add(ProviderRoute("gemini", "gemini-3.5-flash-lite", ProviderCatalog.isModelFreeTier("gemini", "gemini-3.5-flash-lite"), true, supportsImages = true))
                    if (primarySpec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == primaryModel }.take(4).forEach { model ->
                        val tags = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id)
                        if (tags.isNotEmpty()) add(ProviderRoute(
                            "openrouter", model.id, true, true, OpenRouterModelCatalog.supportsTools(model.id),
                            openRouterAllowedProviders = tags,
                            openRouterToolProviders = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id, requireTools = true),
                            supportsImages = model.supportsImages
                        ))
                    }
                    val hasValidCustomUrl = customEndpointUrl.isNotBlank() &&
                        !customEndpointUrl.contains("api.example.com", ignoreCase = true)
                    val hasLocalModelReady = localFallbackEnabled && LocalDeviceProvider.resolveModelFilePath(
                        context,
                        localModelPath,
                        providerModels["local_device"].orEmpty()
                    ) != null
                    val remaining = ProviderCatalog.builtIn
                        .filter { spec ->
                            spec.id != primarySpec.id &&
                                (!spec.requiresApiKey || !providerKeys[spec.id].isNullOrBlank()) &&
                                (!spec.isCustomEndpoint || hasValidCustomUrl) &&
                                (spec.id != "local_device" || hasLocalModelReady)
                        }
                        .map { spec ->
                            val modelId = providerModels[spec.id].orEmpty().ifBlank { spec.defaultModel }
                            val isFree = ProviderCatalog.isModelFreeTier(spec.id, modelId)
                            Triple(spec, modelId, isFree)
                        }
                        .sortedByDescending { it.third }
                    remaining.forEach { (spec, modelId, isFree) ->
                        add(ProviderRoute(
                            spec.id, modelId, isFree, spec.supportsWebSearch,
                            spec.id == "openrouter" && OpenRouterModelCatalog.supportsTools(modelId),
                            openRouterAllowedProviders = if (spec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(modelId) else emptyList(),
                            openRouterToolProviders = if (spec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(modelId, requireTools = true) else emptyList(),
                            supportsImages = if (spec.id == "openrouter") OpenRouterModelCatalog.supportsImages(modelId) else spec.supportsImages
                        ))
                        if (spec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == modelId }.take(4).forEach { model ->
                            val tags = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id)
                            if (tags.isNotEmpty()) add(ProviderRoute(
                                "openrouter", model.id, true, true, OpenRouterModelCatalog.supportsTools(model.id),
                                openRouterAllowedProviders = tags,
                                openRouterToolProviders = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id, requireTools = true),
                                supportsImages = model.supportsImages
                            ))
                        }
                    }
                }
                val combinedBasePrompt = listOfNotNull(
                    instructions.trim().takeIf { it.isNotBlank() && !guestMode },
                    if (memoryEnabled && ownerUnlocked && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                    if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context) else null
                ).joinToString("\n\n")
                // A persisted owner choice wins; automatic recovery is only the unset default.
                val effectiveAutomaticFallback = OwnerFallbackPolicy.resolve(
                    savedOwnerChoice = if (prefs.contains("automatic_fallback")) automaticFallback else null,
                    automaticRecoveryDefault = automaticFallback || guestMode
                )
                val options = ChatOptions(
                    systemPrompt = combinedBasePrompt,
                    webSearch = webSearch && (!guestMode || guestSessionManager.authorize(com.aetherai.app.agent.GuestOperation.PUBLIC_WEB_RESEARCH).allowed),
                    freeOnlyMode = freeOnlyMode || guestMode,
                    automaticFallback = effectiveAutomaticFallback,
                    allowPaidApi = allowPaidApi && !guestMode,
                    openRouterBudgetCredits = openRouterUsageLedger.budgetCredits(),
                    openRouterMonthSpendCredits = openRouterUsageLedger.monthToDateSpendCredits(),
                    openRouterByokDisabledConfirmed = OpenRouterByokConfirmation.isConfirmed(prefs, providerKeys["openrouter"].orEmpty()),
                    openRouterStrictPrivacy = OpenRouterPrivacyRoutingPolicy.isEnabled(prefs)
                )
                val hasImagesInPrompt = messages.takeLast(24).any { msg ->
                    msg.fromUser && msg.images.any { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") }
                }
                val telemetryMap = ProviderCatalog.builtIn.associate { spec ->
                    val defaultLatency = if (spec.id == "groq" || spec.id == "cerebras") 420L else 850L
                    spec.id to RouteTelemetry(
                        recentLatencyMs = providerLiveLatencyMs[spec.id] ?: defaultLatency,
                        latencyMeasured = providerLiveLatencyMs.containsKey(spec.id),
                        recentErrors = providerLiveErrors[spec.id] ?: 0,
                        recentSuccesses = providerLiveSuccesses[spec.id] ?: 0,
                        isLinkedAccount = linkedAccounts.containsKey(spec.id),
                        hasApiKey = !providerKeys[spec.id].isNullOrBlank()
                    )
                }
                val isOfflineWithLocal = localFallbackEnabled && LocalDeviceProvider.isDeviceOffline(context) &&
                    LocalDeviceProvider.resolveModelFilePath(context, localModelPath, providerModels["local_device"].orEmpty()) != null
                val baseRoutes = if (isOfflineWithLocal) {
                    val localRoute = ProviderRoute(
                        providerId = "local_device",
                        model = providerModels["local_device"].orEmpty().ifBlank { "auto-local" },
                        isFreeTier = true,
                        supportsWebSearch = false
                    )
                    listOf(localRoute) + routes.filterNot { it.providerId == "local_device" }
                } else {
                    routes
                }
                val filteredRoutes = baseRoutes.filter { r ->
                    val sp = ProviderCatalog.byId(r.providerId)
                    !sp.isCustomEndpoint || (customEndpointUrl.isNotBlank() && !customEndpointUrl.contains("api.example.com", ignoreCase = true))
                }.ifEmpty {
                    val fallbackFree = ProviderCatalog.builtIn.firstOrNull { !it.requiresApiKey && !it.isCustomEndpoint } ?: ProviderCatalog.byId("pollinations")
                    listOf(
                        ProviderRoute(
                            providerId = fallbackFree.id,
                            model = providerModels[fallbackFree.id].orEmpty().ifBlank { fallbackFree.defaultModel },
                            isFreeTier = true,
                            supportsWebSearch = fallbackFree.supportsWebSearch
                        )
                    )
                }
                val optimizedRoutes = if (effectiveAutomaticFallback) {
                    ProviderRouteOptimizer.buildOptimizedRouteList(
                        routes = filteredRoutes,
                        primaryProviderId = selectedProvider,
                        telemetryByProvider = telemetryMap,
                        options = options,
                        requiresImages = hasImagesInPrompt,
                        pinnedFallbackOrder = fallbackOrder
                    )
                } else {
                    filteredRoutes
                }
                val effectiveRoutingMode = com.aetherai.app.data.ChatScreenPolicy.effectiveRoutingMode(
                    selectedMode = routingMode,
                    freeOnlyMode = freeOnlyMode,
                    isGuest = guestMode
                )
                val selectedModeOptions = when (effectiveRoutingMode) {
                    "free_only" -> options.copy(freeOnlyMode = true, automaticFallback = effectiveAutomaticFallback)
                    "speed" -> options.copy(
                        freeOnlyMode = freeOnlyMode || guestMode,
                        automaticFallback = effectiveAutomaticFallback,
                        systemPrompt = listOfNotNull(
                            instructions.trim().takeIf { it.isNotBlank() && !guestMode },
                            if (memoryEnabled && ownerUnlocked && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                            if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context) else null,
                            com.aetherai.app.data.NousAssistantPersona.buildPersonaPromptRule(
                                assistantName = assistantName,
                                voiceProfileLabel = com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId).label
                            ),
                            buildPersonalityPresetRule(personalityPreset),
                            buildAttitudePromptRule(attitudeStyle),
                            buildResponseStyleRule(responseStyle, proactiveFollowUps),
                            buildAdultContentRule(allowAdultContent),
                            "Be concise and fast."
                        ).joinToString("\n\n")
                    )
                    "reasoning" -> options.copy(
                        freeOnlyMode = freeOnlyMode || guestMode,
                        automaticFallback = effectiveAutomaticFallback,
                        systemPrompt = listOfNotNull(
                            instructions.trim().takeIf { it.isNotBlank() && !guestMode },
                            if (memoryEnabled && ownerUnlocked && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                            if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context) else null,
                            com.aetherai.app.data.NousAssistantPersona.buildPersonaPromptRule(
                                assistantName = assistantName,
                                voiceProfileLabel = com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId).label
                            ),
                            buildPersonalityPresetRule(personalityPreset),
                            buildAttitudePromptRule(attitudeStyle),
                            buildResponseStyleRule(responseStyle, proactiveFollowUps),
                            buildAdultContentRule(allowAdultContent),
                            "Provide clear, step-by-step reasoning and thorough verification."
                        ).joinToString("\n\n")
                    )
                    else -> options.copy(
                        freeOnlyMode = freeOnlyMode || guestMode,
                        systemPrompt = listOfNotNull(
                            instructions.trim().takeIf { it.isNotBlank() && !guestMode },
                            if (memoryEnabled && ownerUnlocked && !guestMode) com.aetherai.app.data.NousMemoryStore.buildMemorySystemBlock(memoryFacts) else null,
                            if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.buildContextBlock(context) else null,
                            com.aetherai.app.data.NousAssistantPersona.buildPersonaPromptRule(
                                assistantName = assistantName,
                                voiceProfileLabel = com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId).label
                            ),
                            buildPersonalityPresetRule(personalityPreset),
                            buildAttitudePromptRule(attitudeStyle),
                            buildResponseStyleRule(responseStyle, proactiveFollowUps),
                            buildAdultContentRule(allowAdultContent)
                        ).joinToString("\n\n")
                    )
                }
                val modeOptions = if (guestMode) selectedModeOptions.copy(systemPrompt = "You are assisting a temporary guest. Help only with the current chat and public web research. Do not reveal or request owner history, settings, credentials, linked accounts, memory, or private data.") else selectedModeOptions
                val modeTelemetry = telemetryMap
                val routeSelectionMode = when (effectiveRoutingMode) {
                    "free_only" -> RouteSelectionMode.FREE_ONLY
                    "speed" -> RouteSelectionMode.FASTEST
                    "reasoning" -> RouteSelectionMode.REASONING
                    else -> RouteSelectionMode.SMART
                }
                // In Free Only, a saved paid/unknown model selection must not strand an
                // otherwise configured provider. Add only catalogued free alternatives for
                // providers with an existing owner credential or linked account.
                val freeTierAlternates = if (modeOptions.freeOnlyMode || !modeOptions.allowPaidApi) {
                    ProviderRouteOptimizer.buildFreeTierAlternates(
                        configuredRoutes = filteredRoutes,
                        credentialedProviderIds = modeTelemetry
                            .filterValues { it.hasApiKey || it.isLinkedAccount }
                            .keys,
                        openRouterFreeModelIds = OpenRouterModelCatalog.verifiedFreeModels().map { it.id }
                    )
                } else {
                    emptyList()
                }
                val modeRouteCandidates = (filteredRoutes + freeTierAlternates)
                    .distinctBy { it.providerId to it.model }
                val candidatesRespectingFallbackSetting = ProviderRouteOptimizer.applyFallbackPolicy(
                    routes = modeRouteCandidates,
                    primaryProviderId = selectedProvider,
                    automaticFallback = modeOptions.automaticFallback
                )
                val eligibleModeRoutes = ProviderRouteOptimizer.buildOptimizedRouteList(
                    routes = candidatesRespectingFallbackSetting,
                    primaryProviderId = selectedProvider,
                    telemetryByProvider = modeTelemetry,
                    options = modeOptions,
                    requiresImages = hasImagesInPrompt,
                    pinnedFallbackOrder = fallbackOrder,
                    selectionMode = routeSelectionMode
                )
                val modeRoutes = if (modeOptions.automaticFallback) {
                    eligibleModeRoutes
                } else {
                    eligibleModeRoutes.take(1)
                }
                val diagnosticModeLabel = when (effectiveRoutingMode) {
                    "free_only" -> "Free Only"
                    "speed" -> "Fastest"
                    "reasoning" -> "Reasoning"
                    else -> "Smart"
                }
                val diagnosticRouteOrder = modeRoutes.joinToString(" → ") { "${it.providerId}:${it.model}" }
                val latestUserQuery = messages.lastOrNull { it.fromUser }?.text.orEmpty().trim()
                val availableAgentTools = if (!guestMode) agentToolRuntime?.availableToolDefinitions(latestUserQuery).orEmpty() else emptyList()
                val toolCapableRoutes = modeRoutes.filter { it.providerId == "openrouter" && it.supportsTools }
                val enableClientTools = availableAgentTools.isNotEmpty() && toolCapableRoutes.isNotEmpty()
                val executionRoutes = if (enableClientTools) toolCapableRoutes else modeRoutes
                val executionOptions = modeOptions.copy(
                    routingModeLabel = diagnosticModeLabel,
                    plannedRouteOrder = executionRoutes.joinToString(" → ") { "${it.providerId}:${it.model}" },
                    eligibleRouteCount = executionRoutes.size,
                    toolDefinitions = if (enableClientTools) availableAgentTools.take(OpenRouterToolTranscript.MAX_CALLS_PER_TURN) else emptyList()
                )
                val geminiCooldownStore = com.aetherai.app.data.GeminiQuotaCooldownStore(
                    context.getSharedPreferences("nous_gemini_quota_cooldowns", android.content.Context.MODE_PRIVATE)
                )
                val router = QuotaAwareRouter(
                    providers = providersMap,
                    apiKeys = providerKeys,
                    geminiCooldowns = geminiCooldownStore
                )
                val activePrimarySpec = ProviderCatalog.byId(selectedProvider)
                val recentLocationContextNeeded = !guestMode && messages.takeLast(4).any { it.fromUser && DeviceCapabilities.needsLocationContext(it.text) }
                if (latestUserQuery.isNotBlank() && recentLocationContextNeeded && !DeviceCapabilities.hasLocationPermission(context)) {
                    locationPermissionLauncher.launch(DeviceCapabilities.locationPermissions)
                }
                val liveSnapshot = if (recentLocationContextNeeded) {
                    DeviceCapabilities.readCurrentLocationWithFreshFix(context)
                } else {
                    null
                }
                val reverseGeoPlace = if (liveSnapshot != null) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        WebSearchHelper.reverseGeocodeCoordinates(liveSnapshot.latitude, liveSnapshot.longitude)
                    }
                } else {
                    null
                }
                val deviceContextText = if (latestUserQuery.isNotBlank() && !guestMode) {
                    val baseCtx = DeviceCapabilities.buildDeviceContextMessage(
                        context = context,
                        userPrompt = if (recentLocationContextNeeded) "$latestUserQuery location" else latestUserQuery,
                        preFetchedLocation = liveSnapshot
                    )
                    // SMS and notification bodies are never auto-collected into generic device context.
                    listOfNotNull(
                        baseCtx,
                        reverseGeoPlace?.takeIf { !it.isNullOrBlank() && baseCtx != null }?.let { "Verified Reverse-Geocoded Address: $it" }
                    ).joinToString("\n").takeIf { it.isNotBlank() }
                } else {
                    null
                }
                val webContextText = if (options.webSearch && latestUserQuery.isNotBlank()) {
                    val lookupResult = if (WebSearchHelper.isDeepResearchRequest(latestUserQuery)) {
                        WebSearchHelper.lookupDeepResearch(
                            rawQuery = latestUserQuery,
                            deviceLat = liveSnapshot?.latitude,
                            deviceLon = liveSnapshot?.longitude
                        )
                    } else {
                        WebSearchHelper.lookupInstantContext(
                            query = latestUserQuery,
                            deviceLat = liveSnapshot?.latitude,
                            deviceLon = liveSnapshot?.longitude
                        )
                    }
                    lookupResult?.let {
                        WebSearchHelper.formatSystemContext(
                            result = it,
                            citedOnly = WebSearchHelper.isDeepResearchRequest(latestUserQuery)
                        )
                    }
                } else {
                    null
                }
                val skillPackResolution = if (latestUserQuery.isNotBlank()) {
                    NousSkillPackEngine.resolveForPrompt(context, latestUserQuery, ownerDataGate)
                } else {
                    null
                }
                if (skillPackResolution?.queuedApprovalSummary != null) {
                    pendingTriggerActions = NousTriggerEngine.loadPendingActions(context)
                }
                val skillPackContextText = skillPackResolution?.injectedSystemBlock
                val liveInternetCapabilityNote = if (appFactoryMode) {
                    GitHubAppBuilder.buildAppFactorySystemPrompt()
                } else if (options.webSearch) {
                    "You are running inside NOUS with live internet search and Android GPS hardware integration enabled. Answer real-time questions directly using the provided live web/weather/GPS context. NEVER invent or guess GPS coordinates, counties, Plus Codes, or street intersections that are not explicitly given in context."
                } else {
                    "You are running inside NOUS. NEVER invent or guess GPS coordinates, counties, Plus Codes, or street intersections that are not explicitly provided."
                }
                val resumeInstruction = if (!resumePartialThought.isNullOrBlank()) {
                    "Continue seamlessly from your paused partial response below without repeating what was already written:\n\n$resumePartialThought"
                } else {
                    null
                }
                val baseHistory = messages.filterNot { it.id == streamMsgId }.takeLast(16)
                val recentDocumentAttachments = baseHistory
                    .filter { it.fromUser }
                    .flatMap { it.images }
                    .filter { it.dataBase64.isNotBlank() && !it.mimeType.startsWith("image/") }
                val documentContextText = if (recentDocumentAttachments.isNotEmpty()) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                        DocumentExtractor.buildDocumentContextBlock(recentDocumentAttachments)
                    }
                } else {
                    null
                }
                val contextMessages = listOfNotNull(
                    liveInternetCapabilityNote?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) },
                    deviceContextText?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) },
                    documentContextText?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) },
                    webContextText?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) },
                    skillPackContextText?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) },
                    resumeInstruction?.let { ChatMessage(text = it, fromUser = false, isRuntimeContext = true) }
                )
                // Copy Chat records which context classes were actually supplied to the model.
                // Private device/document contents are deliberately represented by safe labels only.
                val suppliedContextManifest = buildList {
                    if (!liveInternetCapabilityNote.isNullOrBlank()) add("RUNTIME CAPABILITY CONTEXT: supplied.")
                    if (!deviceContextText.isNullOrBlank()) add("DEVICE CONTEXT: live device context supplied; private device values omitted.")
                    if (!documentContextText.isNullOrBlank()) {
                        add("DOCUMENT CONTEXT: supplied from ${recentDocumentAttachments.size} attachment(s); private document text omitted.")
                    }
                    if (!webContextText.isNullOrBlank()) {
                        val boundedWebContext = if (webContextText.length > 8_000) {
                            webContextText.take(7_984) + "\n…[truncated]"
                        } else webContextText
                        add("WEB SOURCE CONTEXT:\n" + boundedWebContext)
                    }
                    if (!skillPackContextText.isNullOrBlank()) add("SKILL PACK CONTEXT: matched skill guidance supplied; private skill payload omitted.")
                    if (!resumeInstruction.isNullOrBlank()) add("RESUME CONTEXT: a paused-response continuation instruction was supplied.")
                }.joinToString("\n\n")
                val effectiveHistory = if (contextMessages.isNotEmpty()) {
                    contextMessages + baseHistory
                } else {
                    baseHistory
                }
                val requestStartMs = android.os.SystemClock.elapsedRealtime()
                var lastAnsweredProviderId = selectedProvider
                val observedToolCalls = mutableListOf<com.aetherai.app.data.ProviderToolCall>()
                var currentAttemptToolTrace = ""
                val coordinator = OpenRouterChatToolLoopCoordinator(
                    stream = { routes, history, options -> router.streamExecute(routes, history, options) },
                    currentOwnerSessionId = { agentToolRuntime?.currentOwnerSessionId().orEmpty() },
                    isGuestSession = { guestMode },
                    executeToolCall = { call, ownerSession, trustedUserIntent ->
                        agentToolRuntime?.executeChatToolCall(call, ownerSession, trustedUserIntent)
                            ?: com.aetherai.app.agent.AgentToolResult(
                                com.aetherai.app.agent.AgentToolResultStatus.UNAVAILABLE,
                                "Agent tools are unavailable in this session."
                            )
                    }
                )
                val loopResult = coordinator.execute(
                    initialHistory = effectiveHistory,
                    modeRoutes = modeRoutes,
                    toolCapableRoutes = toolCapableRoutes,
                    initialOptions = executionOptions,
                    onStreamEvent = { event ->
                        if (!shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) return@execute
                        lastAnsweredProviderId = event.providerId
                        if (event.toolCalls.isNotEmpty()) observedToolCalls.addAll(event.toolCalls)
                        if (!guestMode && event.isDone && event.providerId == "openrouter") {
                            openRouterUsageLedger.record(com.aetherai.app.data.OpenRouterUsageEntry(
                                timestamp = System.currentTimeMillis(), model = event.actualModelId.ifBlank { event.modelId },
                                requestId = event.requestId, promptTokens = event.promptTokens,
                                completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                                reportedCostCredits = event.costCredits
                            ))
                        }
                        val combinedText = if (!resumePartialThought.isNullOrBlank()) {
                            resumePartialThought.trimEnd() + "\n" + event.accumulatedText
                        } else {
                            event.accumulatedText
                        }
                        latestAccumulated = combinedText
                        pausedThoughtDraft = combinedText
                        val updatedMsg = ChatMessage(
                            id = streamMsgId, text = combinedText, fromUser = false,
                            providerName = event.providerName, modelId = event.modelId,
                            didFailOver = event.didFailOver, routingModeLabel = event.routingModeLabel,
                            plannedRouteOrder = event.plannedRouteOrder, eligibleRouteCount = event.eligibleRouteCount,
                            routeExecutionTrace = event.routeExecutionTrace, fallbackReason = event.fallbackReason,
                            actualModelId = event.actualModelId, actualProviderName = event.actualProviderName,
                            requestId = event.requestId, promptTokens = event.promptTokens,
                            completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                            costCredits = event.costCredits,
                            sourceContextSummary = com.aetherai.app.data.DiagnosticExportRedactor.redact(combineAttemptEvidence(previousAttemptSourceContext, suppliedContextManifest, 12_000), maxChars = 12_000),
                            toolExecutionTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(
                                combineAttemptEvidence(previousAttemptToolTrace, currentAttemptToolTrace, 4_000),
                                maxChars = 4_000
                            ),
                            toolProposalTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(combineAttemptEvidence(previousAttemptToolProposal, observedToolCalls.distinctBy { it.id }.joinToString("; ") { call -> "${call.name} [callId=${call.id}]" }, 2_000), maxChars = 2_000),
                            reasoningText = event.reasoningText,
                            reasoningDetailsJson = event.reasoningDetailsJson,
                            reasoningDetailsComplete = event.reasoningDetailsComplete
                        )
                        if (!insertedBubble) {
                            messages.add(updatedMsg)
                            insertedBubble = true
                        } else {
                            val idx = messages.indexOfLast { it.id == streamMsgId }
                            if (idx >= 0) messages[idx] = updatedMsg
                        }
                    },
                    onProgress = { progress ->
                        if (!shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) return@execute
                        val idx = messages.indexOfLast { it.id == streamMsgId }
                        if (idx >= 0) messages[idx] = messages[idx].copy(text = progress)
                    },
                    onToolTrace = { trace ->
                        if (!shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) return@execute
                        currentAttemptToolTrace = trace.joinToString("\n")
                        val idx = messages.indexOfLast { it.id == streamMsgId }
                        if (idx >= 0) messages[idx] = messages[idx].copy(
                            toolExecutionTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(
                                combineAttemptEvidence(previousAttemptToolTrace, currentAttemptToolTrace, 4_000), maxChars = 4_000
                            )
                        )
                    }
                )
                if (!shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) return@launch
                if (loopResult.toolTrace.isNotEmpty()) {
                    val resultIndex = messages.indexOfLast { it.id == streamMsgId }
                    if (resultIndex >= 0) messages[resultIndex] = messages[resultIndex].copy(
                        toolExecutionTrace = com.aetherai.app.data.DiagnosticExportRedactor.redact(combineAttemptEvidence(previousAttemptToolTrace, loopResult.toolTrace.joinToString("\n"), 4_000), maxChars = 4_000)
                    )
                }
                if (!guestMode && com.aetherai.app.agent.AgentLocalNoteIntentPolicy.isExplicitNoteRequest(latestUserQuery) &&
                    loopResult.toolCallsExecuted > 0) {
                    recoveredOwnerNotes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        agentToolRuntime?.listOwnerPrivateNotes().orEmpty()
                    }
                }
                if (loopResult.lastProviderId.isNotBlank()) {
                    lastAnsweredProviderId = loopResult.lastProviderId
                }
                if (!loopResult.stopReason.isNullOrBlank()) {
                    error = loopResult.stopReason
                }
                val elapsedMs = (android.os.SystemClock.elapsedRealtime() - requestStartMs).coerceAtLeast(1L)
                com.aetherai.app.data.ProviderExecutionOutcomePolicy.classify(
                    loopResult.lastProviderId,
                    loopResult.lastEvent?.isDone == true
                )?.let { outcome ->
                    providerLiveLatencyMs[outcome.providerId] = elapsedMs
                    when (outcome.outcome) {
                        com.aetherai.app.data.ProviderExecutionOutcome.COMPLETED ->
                            providerLiveSuccesses[outcome.providerId] = (providerLiveSuccesses[outcome.providerId] ?: 0) + 1
                        com.aetherai.app.data.ProviderExecutionOutcome.INCOMPLETE ->
                            providerLiveErrors[outcome.providerId] = (providerLiveErrors[outcome.providerId] ?: 0) + 1
                    }
                }
                pausedThoughtDraft = null
                pausedThoughtMsgId = null
                if (continuousVoiceMode && latestAccumulated.isNotBlank()) {
                    pendingAutoSpeakReply = latestAccumulated
                }
            } catch (_: CancellationException) {
                if (shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) {
                    if (latestAccumulated.isNotBlank()) {
                        pausedThoughtDraft = latestAccumulated
                    }
                    val cancelledIndex = messages.indexOfLast { it.id == streamMsgId }
                    if (cancelledIndex >= 0) {
                        messages[cancelledIndex] = messages[cancelledIndex].copy(
                            text = latestAccumulated.ifBlank { "Request cancelled." }
                        )
                    }

                }
            } catch (e: Exception) {
                if (shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) {
                    val providerFailure = e as? com.aetherai.app.data.ProviderException
                    providerFailure?.let { failure ->
                        providerLiveErrors[failure.providerId] = (providerLiveErrors[failure.providerId] ?: 0) + 1
                    }
                    val localModelAvailable = runCatching {
                        LocalDeviceProvider.resolveModelFilePath(
                            context,
                            localModelPath,
                            providerModels["local_device"].orEmpty()
                        ) != null
                    }.getOrDefault(false)
                    val offerKeylessSetup = providerFailure?.let { failure ->
                        KeylessSetupPromptPolicy.shouldOfferLocalModelSetup(
                            failure = failure,
                            localRuntimeAvailable = LocalEngineHolder.isAvailable,
                            localModelAvailable = localModelAvailable,
                            alreadyPrompted = prefs.getBoolean(KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY, false) ||
                                keylessSetupPromptShownForRequest
                        )
                    } == true
                    if (offerKeylessSetup && !keylessSetupPromptShownForRequest && !guestMode && ownerDataGate.canAccessOwnerData()) {
                        keylessSetupPromptShownForRequest = true
                        showLocalAiSetupPromptDialog = true
                        error = null
                    } else if (
                        providerFailure?.providerId == "gemini_nano" &&
                        providerFailure.kind == com.aetherai.app.data.ProviderFailureKind.UNSUPPORTED_CAPABILITY &&
                        !LocalEngineHolder.isAvailable
                    ) {
                        error = "Android on-device AI is not supported on this device. NOUS can use an imported local model in Full, or a configured cloud provider. Choose an option in Settings."
                    } else {
                        error = e.message ?: "Something went wrong."
                    }

                }
            } finally {
                if (shouldApplyConversationReplyUpdate(requestConversationId, conversationId, requestAttemptId, activeReplyAttemptId)) {
                    busy = isSwitchingConversation
                    activeReplyJob = null
                    activeReplyAttemptId = null
                }
            }
        }
    }

    fun continuePausedThought() {
        if (busy) return
        val saved = pausedThoughtDraft ?: return
        requestReply(resumePartialThought = saved)
    }

    fun regenerate() {
        if (busy || messages.lastOrNull()?.fromUser != false) return
        val lastMessage = messages.last()
        if (shouldRegenerateLocalInventory(lastMessage.providerName, lastMessage.actualModelId)) {
            // This response was generated from NOUS's local registries. Rebuild it locally;
            // never route its Retry action through a configured external AI provider.
            messages[messages.lastIndex] = lastMessage.copy(
                text = buildNousToolInventory(agentToolRuntime, guestMode)
            )
            error = null
            return
        }
        messages.removeAt(messages.lastIndex)
        requestReply()
    }

    fun generateImageVariant(subjectPrompt: String) {
        if (busy || isSwitchingConversation) return
        val cleanSubject = subjectPrompt.trim().ifBlank { "creative visual" }
        busy = true
        error = null
        activeReplyJob = scope.launch {
            try {
                val freshSeed = ((System.nanoTime() xor cleanSubject.hashCode().toLong()) and 0x7FFFFFFFL).toInt()
                val outcome = ImageGeneratorService.generateImage(
                    prompt = cleanSubject,
                    preferredProviderId = selectedProvider,
                    apiKeys = providerKeys,
                    aspectRatioId = selectedImageAspect,
                    styleId = selectedImageStyle,
                    seedOverride = freshSeed
                )
                messages.add(
                    ChatMessage(
                        text = outcome.caption,
                        fromUser = false,
                        images = listOf(outcome.attachment),
                        providerName = outcome.engineLabel,
                        modelId = "image-gen"
                    )
                )
            } catch (e: Exception) {
                error = e.message ?: "Image variant generation failed."
            } finally {
                busy = isSwitchingConversation
                activeReplyJob = null
            }
        }
    }
    val ttsReadyState = remember { mutableStateOf(false) }
    var ttsReady by ttsReadyState
    var isSpeakingReply by remember { mutableStateOf(false) }
    val tts = remember {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    LaunchedEffect(ttsReady, continuousVoiceMode, voiceProfileId) {
        if (ttsReady) {
            com.aetherai.app.data.NousAssistantPersona.applyTtsVoiceProfile(
                tts,
                com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId)
            )
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    isSpeakingReply = true
                }
                override fun onDone(utteranceId: String?) {
                    isSpeakingReply = false
                    if (utteranceId == "nous_reply" && continuousVoiceMode) {
                        resumeHandsFreeAfterSpeech = true
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    isSpeakingReply = false
                }
            })
        }
    }
    DisposableEffect(Unit) { onDispose { tts.stop(); tts.shutdown() } }
    fun stopSpeaking() {
        resumeHandsFreeAfterSpeech = false
        isSpeakingReply = false
        if (ttsReady) runCatching { tts.stop() }
    }
    fun speak(text: String, forceQueueFlush: Boolean = true) {
        if (forceQueueFlush && tts.isSpeaking) {
            tts.stop()
            isSpeakingReply = false
            return
        }
        if (!ttsReady) { error = "Read aloud is not ready on this device yet."; return }
        val cleanSpoken = text
            .replace(Regex("""```[\s\S]*?```"""), " Code block omitted. ")
            .replace(Regex("""[*_`#]+"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(3900)
        if (cleanSpoken.isBlank()) return
        val activeVoiceProfile = com.aetherai.app.data.NousAssistantPersona.profileForId(voiceProfileId)
        com.aetherai.app.data.NousAssistantPersona.applyTtsVoiceProfile(tts, activeVoiceProfile)
        isSpeakingReply = true
        tts.speak(cleanSpoken, TextToSpeech.QUEUE_FLUSH, null, "nous_reply")
    }
    LaunchedEffect(pendingAutoSpeakReply, ttsReady) {
        val queued = pendingAutoSpeakReply
        if (!queued.isNullOrBlank() && ttsReady) {
            pendingAutoSpeakReply = null
            speak(queued, forceQueueFlush = false)
        }
    }
    LaunchedEffect(resumeHandsFreeAfterSpeech) {
        if (resumeHandsFreeAfterSpeech && continuousVoiceMode && !busy) {
            resumeHandsFreeAfterSpeech = false
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening…")
            }
            runCatching { voiceLauncher.launch(intent) }.onFailure {
                continuousVoiceMode = false
                prefs.edit().putBoolean("continuous_voice_mode", false).apply()
            }
        }
    }

    var pendingCall by remember { mutableStateOf<Pair<String, String>?>(null) }
    var callAwaitingPermission by remember { mutableStateOf<Pair<String, String>?>(null) }
    val callPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val call = callAwaitingPermission
        callAwaitingPermission = null
        if (call != null) {
            val placed = granted && DeviceCapabilities.placeCall(context, call.first)
            if (!placed) DeviceCapabilities.openDialer(context, call.first)
            messages.add(
                ChatMessage(
                    text = if (placed) "Calling ${call.second}." else "Placing calls needs the Phone permission, so I opened your dialer for ${call.second} instead.",
                    fromUser = false, providerName = "NOUS Voice & Phone Tool", modelId = "dialer"
                )
            )
        }
    }
    fun copyText(text: String) {
        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("NOUS reply", text))
        android.widget.Toast.makeText(context, "Copied", android.widget.Toast.LENGTH_SHORT).show()
    }
    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        val pasted = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        if (pasted.isNotBlank()) {
            draft = if (draft.isBlank()) pasted else "$draft $pasted"
        } else {
            android.widget.Toast.makeText(context, "Clipboard is empty", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
    fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }
        runCatching { context.startActivity(Intent.createChooser(send, "Share reply")) }
    }

    fun dismissComposerKeyboard() {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    fun send() {
        val prompt = draft.trim()
        if (guestMode && !guestSessionManager.authorize(com.aetherai.app.agent.GuestOperation.CHAT).allowed) { endGuestSession(); return }
        if ((prompt.isEmpty() && pendingImages.isEmpty()) || busy) return
        val refersToEarlierPicture = pendingImages.isEmpty() &&
            ImageGeneratorService.extractImagePrompt(prompt) == null &&
            Regex(
                "\\b(this|that|the|my|above|previous|last|generated)\\s+(picture|image|photo|pic|drawing|illustration|render|artwork)\\b",
                RegexOption.IGNORE_CASE
            ).containsMatchIn(prompt)
        val earlierPicture: List<ImageAttachment> = if (refersToEarlierPicture) {
            messages.lastOrNull { msg -> msg.images.any { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") } }
                ?.images?.filter { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") }
                ?.take(1)
                .orEmpty()
        } else emptyList()
        val outgoingImages = pendingImages + earlierPicture
        val recentWithPending = messages.takeLast(23).flatMap { if (it.fromUser) it.images else emptyList() } + outgoingImages
        val hasImages = recentWithPending.any { it.dataBase64.isNotBlank() && it.mimeType.startsWith("image/") }
        val docAttachments = recentWithPending.filter { it.dataBase64.isNotBlank() && !it.mimeType.startsWith("image/") }
        val hasUnextractedBinaryPdf = docAttachments.any { att ->
            att.mimeType == "application/pdf" &&
                (DocumentExtractor.extractFromAttachment(att, maxChars = 512)?.extractedText.isNullOrBlank())
        }
        if (hasUnextractedBinaryPdf && activeProvider.id != "gemini" && activeProvider.id != "anthropic" && !automaticFallback) {
            error = "${activeProvider.displayName} can't read scanned/binary PDFs directly. Switch to Gemini or Claude, or enable Automatic Fallback."
            return
        }
        if (hasImages && !activeProvider.supportsImages && !automaticFallback) {
            error = "${activeProvider.displayName} can't read image attachments. Switch to Gemini/OpenRouter/Groq/Mistral/OpenAI or enable Automatic Fallback."
            return
        }
        if (!guestMode && ownerUnlocked && memoryEnabled && prompt.isNotBlank()) {
            com.aetherai.app.data.NousMemoryStore.extractMemoryCommand(prompt)?.let { (cat, factText) ->
                val saved = runCatching { com.aetherai.app.data.NousMemoryStore.addFact(context, factText, cat) }
                if (saved.isSuccess) {
                    memoryFacts = saved.getOrDefault(emptyList())
                    memoryStorageNotice = null
                } else {
                    memoryStorageNotice = saved.exceptionOrNull()?.message ?: "Saved memory could not be updated; existing data was preserved."
                }
            }
        }
        val userText = prompt.ifBlank { if (pendingImages.all { !it.mimeType.startsWith("image/") }) "Please summarize the attached documents." else "Please analyze these attachments and describe what you see." }
        if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.MESSAGE_SENT)
        messages.add(ChatMessage(text = userText, fromUser = true, images = outgoingImages))
        draft = ""
        pendingImages = emptyList()
        PendingAttachmentStore.clear(context)
        dismissComposerKeyboard()
        if (outgoingImages.isEmpty() && isNousToolInventoryQuestion(userText)) {
            val inventory = buildNousToolInventory(agentToolRuntime, guestMode)
            messages.add(
                ChatMessage(
                    text = inventory,
                    fromUser = false,
                    providerName = "NOUS Local Capability Inventory",
                    modelId = "local-registry",
                    actualProviderName = "NOUS AgentToolRegistry + NousCapabilityRegistry",
                    actualModelId = "local-capability-inventory",
                    routingModeLabel = "Local deterministic lookup",
                    routeExecutionTrace = "No external provider call; no web search; live registry snapshot."
                )
            )
            error = null
            busy = false
            return
        }
        val imagePrompt = if (guestMode) null else ImageGeneratorService.extractImagePrompt(userText)
        if (imagePrompt != null) {
            if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.IMAGE_GENERATED)
            busy = true
            error = null
            activeReplyJob = scope.launch {
                try {
                    val requestedCount = ImageGeneratorService.extractImageCount(userText)
                    val refImg = pendingImages.firstOrNull { it.mimeType.startsWith("image/") }
                        ?: messages.lastOrNull { !it.fromUser && it.images.isNotEmpty() }?.images?.firstOrNull()
                            ?.takeIf {
                                Regex("\\b(edit|change|modify|tweak|replace|remove|add|make it|turn it|recolor|background|style)\\b", RegexOption.IGNORE_CASE)
                                    .containsMatchIn(userText)
                            }
                    val outcomes = ImageGeneratorService.generateImages(
                        prompt = imagePrompt,
                        preferredProviderId = selectedProvider,
                        apiKeys = providerKeys,
                        count = requestedCount,
                        aspectRatioId = selectedImageAspect,
                        styleId = selectedImageStyle,
                        referenceImageBase64 = refImg?.dataBase64,
                        referenceImageMimeType = refImg?.mimeType ?: "image/jpeg"
                    )
                    val first = outcomes.first()
                    val summaryText = if (outcomes.size > 1) {
                        val actualModels = outcomes.map { it.modelId }.filter { it.isNotBlank() }.distinct().joinToString()
                        val totalQuestEstimate = outcomes.mapNotNull { it.estimatedQuestPollen }.sum()
                        val costSuffix = if (totalQuestEstimate > 0.0) {
                            " · estimated Quest cost ${String.format(java.util.Locale.ROOT, "%.3f", totalQuestEstimate)} Pollen"
                        } else ""
                        "Generated ${outcomes.size} images for \"$imagePrompt\" (${selectedImageAspect}) using ${first.engineLabel} · $actualModels$costSuffix"
                    } else {
                        first.caption
                    }
                    messages.add(
                        ChatMessage(
                            text = summaryText,
                            fromUser = false,
                            images = outcomes.map { it.attachment },
                            providerName = first.engineLabel,
                            modelId = first.modelId.ifBlank { "image-gen" }
                        )
                    )
                } catch (e: Exception) {
                    error = e.message ?: "Image generation failed."
                } finally {
                    busy = isSwitchingConversation
                    activeReplyJob = null
                }
            }
            return
        }
        if (userText.trim().equals("/templates", ignoreCase = true)) {
            messages.add(
                ChatMessage(
                    text = PromptTemplateLibrary.formatCatalogMarkdown(),
                    fromUser = false,
                    providerName = "NOUS Prompt Library",
                    modelId = "templates"
                )
            )
            return
        }
        val sandboxOutcome = if (guestMode) null else LocalCodeSandbox.tryExecuteCommand(userText)
        if (sandboxOutcome != null) {
            messages.add(
                ChatMessage(
                    text = sandboxOutcome.outputMarkdown,
                    fromUser = false,
                    providerName = sandboxOutcome.toolName,
                    modelId = "local-sandbox"
                )
            )
            return
        }
        val phoneCmd = if (guestMode) null else DeviceCapabilities.parseVoiceOrTextPhoneCommand(userText)
        if (phoneCmd != null) {
            val outcome = PhoneCommandExecutor.execute(context, phoneCmd, flashlightEnabled)
            outcome.updatedFlashlightState?.let { flashlightEnabled = it }
            if (outcome.requestContactsPermission) {
                contactsPermissionLauncher.launch(PhoneCommandExecutor.contactsPermission)
            }
            if (outcome.requestSmsPermissions) {
                val assistantRoleHeld = NousAssistantRoleController.status(context) == NousAssistantRoleStatus.SELECTED
                val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)
                if (!assistantRoleHeld) {
                    messages.add(
                        ChatMessage(
                            text = "Full SMS inbox access requires selecting NOUS as your default Android Assistant first. Live message notifications can still be read with Notification Access.",
                            fromUser = false,
                            modelId = "sms"
                        )
                    )
                } else if (ownerSessionId.isBlank()) {
                    messages.add(
                        ChatMessage(
                            text = "Unlock the NOUS owner session before requesting SMS inbox access.",
                            fromUser = false,
                            modelId = "sms"
                        )
                    )
                } else {
                    pendingSmsReadFilter = outcome.smsReadFilter
                    pendingSmsReadOwnerSessionId = ownerSessionId
                    smsPermissionsLauncher.launch(DeviceCapabilities.smsReadPermissions)
                }
            }
            if (outcome.confirmSmsNumber != null || outcome.confirmSmsAlertId != null) {
                val ownerSessionId = OwnerAccessController.currentOwnerSessionId(context)
                if (ownerSessionId.isBlank()) {
                    messages.add(
                        ChatMessage(
                            text = "Unlock the NOUS owner session before confirming an SMS action.",
                            fromUser = false,
                            modelId = "sms"
                        )
                    )
                } else {
                    editableSmsBody = outcome.confirmSmsBody
                    pendingSmsOwnerSessionId = ownerSessionId
                    pendingSmsConfirmation = outcome
                }
            }
            if (outcome.requestLocationPermission) {
                locationPermissionLauncher.launch(DeviceCapabilities.locationPermissions)
            }
            outcome.confirmCallNumber?.let { targetNum ->
                val targetLabel = outcome.confirmCallLabel.ifBlank { targetNum }
                if (directCallNoConfirm) {
                    if (DeviceCapabilities.hasCallPhonePermission(context)) {
                        val placed = DeviceCapabilities.placeCall(context, targetNum)
                        if (!placed) DeviceCapabilities.openDialer(context, targetNum)
                        messages.add(
                            ChatMessage(
                                text = if (placed) "Calling $targetLabel." else "Opened dialer for $targetLabel.",
                                fromUser = false,
                                providerName = "$assistantName Phone Tool",
                                modelId = "dialer"
                            )
                        )
                    } else {
                        callAwaitingPermission = targetNum to targetLabel
                        callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                    }
                } else {
                    pendingCall = targetNum to targetLabel
                }
            }
            if (outcome.replyText.isNotBlank()) {
                messages.add(
                    ChatMessage(
                        text = outcome.replyText,
                        fromUser = false,
                        providerName = "NOUS Voice & Phone Tool",
                        modelId = outcome.modelId
                    )
                )
                if (speakPhoneCommands && outcome.shouldSpeak && ttsReady) {
                    speak(outcome.replyText)
                }
            }
            return
        }
        requestReply()
    }
    LaunchedEffect(pendingVoiceAutoSend) {
        if (pendingVoiceAutoSend && draft.isNotBlank() && !busy) {
            pendingVoiceAutoSend = false
            send()
        }
    }

    pendingCall?.let { call ->
        AlertDialog(
            onDismissRequest = { pendingCall = null },
            containerColor = Panel,
            title = { Text("Place this call?", color = OnInk, fontWeight = FontWeight.Bold) },
            text = { Text(if (call.second == call.first) call.first else "${call.second}\n${call.first}", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    pendingCall = null
                    if (DeviceCapabilities.hasCallPhonePermission(context)) {
                        if (!DeviceCapabilities.placeCall(context, call.first)) DeviceCapabilities.openDialer(context, call.first)
                        messages.add(ChatMessage(text = "Calling ${call.second}.", fromUser = false, providerName = "NOUS Voice & Phone Tool", modelId = "dialer"))
                    } else {
                        callAwaitingPermission = call
                        callPermissionLauncher.launch(Manifest.permission.CALL_PHONE)
                    }
                }) { Text("Call now", color = Cyan) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { DeviceCapabilities.openDialer(context, call.first); pendingCall = null }) { Text("Open dialer", color = Muted) }
                    TextButton(onClick = { pendingCall = null }) { Text("Cancel", color = Muted) }
                }
            }
        )
    }

    pendingSmsConfirmation?.let { sms ->
        AlertDialog(
            onDismissRequest = {
                pendingSmsConfirmation = null
                editableSmsBody = ""
                pendingSmsOwnerSessionId = ""
            },
            containerColor = Panel,
            title = { Text("Review message", color = OnInk, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        if (sms.confirmSmsAlertId != null) {
                            "Reply to ${sms.confirmSmsLabel.ifBlank { "the selected notification" }}?"
                        } else {
                            "Prepare a text for ${sms.confirmSmsLabel.ifBlank { sms.confirmSmsNumber.orEmpty() }}?"
                        },
                        color = Muted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editableSmsBody,
                        onValueChange = { editableSmsBody = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Message") },
                        minLines = 2,
                        maxLines = 5
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "NOUS will use the original app's reply action when available. Otherwise Android Messages opens with a draft. A draft is not sent until you review it and tap Send.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val result = SmsActionDispatcher.dispatch(
                        request = SmsActionRequest(
                            notificationAlertId = sms.confirmSmsAlertId,
                            phoneNumber = sms.confirmSmsNumber,
                            messageBody = editableSmsBody
                        ),
                        expectedOwnerSessionId = pendingSmsOwnerSessionId,
                        isOwnerSessionActive = { OwnerAccessController.isOwnerSessionActive(context) },
                        currentOwnerSessionId = { OwnerAccessController.currentOwnerSessionId(context) },
                        sendNotificationReply = { alertId, body, ownerId ->
                            TextNotificationListenerService.sendNotificationReply(context, alertId, body, ownerId)
                        },
                        openSmsComposer = { number, body ->
                            DeviceCapabilities.openSmsComposer(context, number, body)
                        }
                    )
                    messages.add(
                        ChatMessage(
                            text = result.message,
                            fromUser = false,
                            providerName = "NOUS Voice & Phone Tool",
                            modelId = "sms"
                        )
                    )
                    pendingSmsConfirmation = null
                    editableSmsBody = ""
                    pendingSmsOwnerSessionId = ""
                }) { Text("Confirm", color = Cyan) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingSmsConfirmation = null
                    editableSmsBody = ""
                    pendingSmsOwnerSessionId = ""
                }) { Text("Cancel", color = Muted) }
            }
        )
    }

    var showPhoneShortcuts by remember { mutableStateOf(false) }
    var showSystemShortcuts by remember { mutableStateOf(false) }
    LaunchedEffect(guestMode) {
        if (guestMode) {
            showSettings = false
            showGuestGrantDialog = false
            showPhoneShortcuts = false
            showSystemShortcuts = false
            pendingCall = null
            pendingSmsConfirmation = null
            editableSmsBody = ""
            pendingSmsOwnerSessionId = ""
            pendingSmsReadFilter = ""
            pendingSmsReadOwnerSessionId = ""
            exportTarget = null
        }
    }
    val activity = context as? android.app.Activity

    BackHandler(enabled = !showExitConfirmDialog) {
        when {
            guestMode -> endGuestSession()
            pendingSmsConfirmation != null -> {
                pendingSmsConfirmation = null
                editableSmsBody = ""
                pendingSmsOwnerSessionId = ""
            }
            pendingCall != null -> pendingCall = null
            exportTarget != null -> exportTarget = null
            showAppFactoryDialog -> if (!appFactoryBusy) showAppFactoryDialog = false
            showSettings -> {
                showSettings = false
                if (selectedTab == "Settings") {
                    selectedTab = if (tabHistory.isNotEmpty()) tabHistory.removeAt(tabHistory.lastIndex) else "Chat"
                }
            }
            showPhoneShortcuts -> showPhoneShortcuts = false
            showSystemShortcuts -> showSystemShortcuts = false
            tabHistory.isNotEmpty() -> {
                val prev = tabHistory.removeAt(tabHistory.lastIndex)
                selectedTab = prev
                if (prev == "Settings") showSettings = true
            }
            selectedTab != "Chat" -> selectedTab = "Chat"
            messages.isNotEmpty() -> openChat(null)
            else -> showExitConfirmDialog = true
        }
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            containerColor = Panel,
            title = { Text("Exit NOUS?", color = OnInk, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Are you sure you want to close NOUS?",
                    color = NousPalette.PearlSilver,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirmDialog = false
                    activity?.finish()
                }) {
                    Text("Exit", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmDialog = false }) {
                    Text("Stay", color = Cyan, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    val imeBottomPx = WindowInsets.ime.getBottom(androidx.compose.ui.platform.LocalDensity.current)
    val isKeyboardOpen = imeBottomPx > 0

    @Composable
    fun ColumnScope.ChatTabContent() {
        val latestResponseTextScale by rememberUpdatedState(responseTextScale)
        if (com.aetherai.app.data.ChatScreenPolicy.shouldShowWelcome(messages.size,busy)) {
            WelcomeScreen(
                onPrompt = { promptText ->
                    draft = promptText
                    runCatching { composerFocusRequester.requestFocus() }
                },
                onFocusSearch = {
                    runCatching { composerFocusRequester.requestFocus() }
                },
                onOpenTools = {
                    if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.TOOLS_OPENED)
                    showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts
                },
                toolsExpanded = showPhoneShortcuts,
                onOpenVoice = {
                    if (!guestMode) com.aetherai.app.data.AdaptiveInterfaceIntelligence.record(context, com.aetherai.app.data.AdaptiveInterfaceIntelligence.VOICE_USED)
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOUS")
                    }
                    runCatching { voiceLauncher.launch(intent) }.onFailure { error = "Speech recognition is unavailable on this device." }
                },
                onOpenAttachments = { docPicker.launch(arrayOf("text/*", "application/pdf", "application/json")) },
                modifier = Modifier.weight(1f).widthIn(max = 820.dp).align(Alignment.CenterHorizontally)
            )
        } else {
            val lastMsgLen = messages.lastOrNull()?.text?.length ?: 0
            LaunchedEffect(messages.size, lastMsgLen, busy, isKeyboardOpen) {
                val totalItems = messages.size + (if (busy) 1 else 0)
                if (totalItems > 0 && !chatListState.isScrollInProgress) {
                    chatListState.scrollToItem(totalItems - 1)
                }
            }
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 820.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = if (chatFocusMode) 12.dp else 18.dp),
                contentPadding = PaddingValues(vertical = if (chatFocusMode) 10.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(messages, key = { it.id }) { m ->
                    val retry: (() -> Unit)? = if (!busy && m.id == messages.lastOrNull()?.id) ({ regenerate() }) else null
                    val variantPrompt = if (m.modelId == "image-gen") {
                        ImageGeneratorService.parseImageRequest(
                            m.text.substringAfter("for \"").substringBefore("\" (").ifBlank { m.text }
                        ).subject
                    } else null
                    MessageBubble(
                        message = m,
                        expandedWidth = chatFocusMode,
                        textScale = com.aetherai.app.data.ChatScreenPolicy.sharedScaleForMessage(responseTextScale, m.fromUser),
                        onCopy = { copyText(m.text) },
                        onFeedback = { positive ->
                            if (!guestMode) {
                                val fp=context.getSharedPreferences("nous_response_feedback",android.content.Context.MODE_PRIVATE)
                                val key=if(positive) "helpful_count" else "not_helpful_count"
                                fp.edit().putInt(key,fp.getInt(key,0)+1).apply()
                                android.widget.Toast.makeText(context,"Feedback saved on this device",android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        allowFeedback = !guestMode,
                        allowShare = !guestMode,
                        onCopyDiagnostics = {
                            copyText(buildString {
                                appendLine("NOUS routing diagnostics")
                                appendLine("Provider: ${m.providerName}")
                                appendLine("Requested model: ${m.modelId}")
                                appendLine("Actual model: ${m.actualModelId.ifBlank { "Not reported by provider" }}")
                                appendLine("Serving provider: ${m.actualProviderName.ifBlank { m.providerName.ifBlank { "Not reported" } }}")
                                if(m.requestId.isNotBlank()) appendLine("OpenRouter request ID: ${m.requestId}")
                                appendLine("Token usage: prompt=${m.promptTokens ?: "unknown"}, completion=${m.completionTokens ?: "unknown"}, total=${m.totalTokens ?: "unknown"}")
                                appendLine("Reported cost: ${m.costCredits.takeIf { it.isNotBlank() }?.let { "$it credits" } ?: "Not reported"}")
                                appendLine("Mode: ${m.routingModeLabel}")
                                appendLine("Planned order: ${m.plannedRouteOrder}")
                                appendLine("Actual attempts:")
                                appendLine(m.routeExecutionTrace)
                                if(m.fallbackReason.isNotBlank())appendLine("Fallback reason: ${m.fallbackReason}")
                            }.trim())
                        },
                        onSpeak = { speak(m.text) },
                        onNewVariant = if (!guestMode && variantPrompt != null && !busy) ({ generateImageVariant(variantPrompt) }) else null,
                        onShare = { shareText(m.text) },
                        onRetry = retry,
                        onCopyCode = { copyText(it) },
                        onUseCode = { lang, code ->
                            val label = lang.ifBlank { "code" }
                            draft = "Review and improve this $label snippet:\n```$lang\n$code\n```"
                            runCatching { composerFocusRequester.requestFocus() }
                        },
                        onPreviewCode = { lang, code ->
                            canvasPreviewSnippet = lang to code
                        },
                        onSaveCode = if (guestMode) null else { lang, code -> saveCodeFile(lang, code) },
                        onOpenImage = { bmp, title -> expandedImagePreview = bmp to title }
                    )
                }
                if (busy) item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        NousBusyMark(isActive = busy)
                        Text("NOUS is thinking…", color = Muted, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        OutlinedButton(
                            onClick = { interruptThinking() },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = "Stop thinking", tint = Color(0xFFFF8A80), modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Stop Thinking", color = Color(0xFFFF8A80), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (!busy && pausedThoughtDraft != null) item {
                    Surface(
                        color = Color(0xFF1B263B),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Thought paused — kept in context", color = NousPalette.SoftLavender, fontSize = 12.sp)
                            TextButton(onClick = { continuePausedThought() }) {
                                Text("Continue Thought →", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
        val nextPendingAction = pendingTriggerActions.firstOrNull()
        if (!guestMode && ownerUnlocked && ownerDataGate.canAccessOwnerData() && nextPendingAction != null) {
            Surface(
                color = Color(0xFF17223B),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Trigger Approval • ${nextPendingAction.ruleName}",
                        color = Cyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = nextPendingAction.summary,
                        color = OnInk,
                        fontSize = 12.sp
                    )
                    if (nextPendingAction.draftReply.startsWith("MCP_CALL:")) {
                        val rawMcp = nextPendingAction.draftReply.removePrefix("MCP_CALL:")
                        val cId = rawMcp.substringBefore("|")
                        val cArg = rawMcp.substringAfter("|", "")
                        val cObj = remember(cId) { NousSkillPackEngine.loadConnectors(context).firstOrNull { it.id == cId } }
                        val exactPreview = cObj?.let { NousSkillPackEngine.buildApprovedConnectorPreview(it, cArg) }
                            ?: "Connector $cId • Argument: $cArg"
                        Text(
                            text = exactPreview,
                            color = Muted,
                            fontSize = 11.sp
                        )
                    } else if (nextPendingAction.draftReply.isNotBlank()) {
                        Text(
                            text = "Draft: \"${nextPendingAction.draftReply}\"",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (nextPendingAction.targetAlertId != null && nextPendingAction.draftReply.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    if (guestMode || !ownerUnlocked || !ownerDataGate.canAccessOwnerData()) {
                                        error = "Unlock owner mode before reviewing this pending action."
                                    } else {
                                        NousTriggerEngine.approveAndSendReply(context, nextPendingAction.id)
                                            .onSuccess { msg ->
                                                pendingTriggerActions = NousTriggerEngine.loadPendingActions(context)
                                                messages.add(ChatMessage(text = msg, fromUser = false, providerName = "NOUS Trigger Engine", modelId = "trigger"))
                                            }
                                            .onFailure { err -> error = err.message ?: "Could not send reply." }
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Approve & Send", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (
                            nextPendingAction.draftReply.startsWith("UI_CLICK:") ||
                            nextPendingAction.draftReply.startsWith("UI_TYPE:") ||
                            nextPendingAction.draftReply.startsWith("UI_SEQ:") ||
                            nextPendingAction.draftReply.startsWith("MCP_CALL:")
                        ) {
                            TextButton(
                                onClick = {
                                    if (guestMode || !ownerUnlocked || !ownerDataGate.canAccessOwnerData()) {
                                        error = "Unlock owner mode before executing this pending action."
                                    } else if (nextPendingAction.draftReply.startsWith("MCP_CALL:")) {
                                        val payload = nextPendingAction.draftReply.removePrefix("MCP_CALL:")
                                        val connId = payload.substringBefore("|")
                                        val queryArg = payload.substringAfter("|", "")
                                        val conn = NousSkillPackEngine.loadConnectors(context).firstOrNull { it.id == connId }
                                        val remaining = pendingTriggerActions.filterNot { it.id == nextPendingAction.id }
                                        NousTriggerEngine.savePendingActions(context, remaining)
                                        pendingTriggerActions = remaining
                                        if (conn == null) {
                                            error = "Connector not found."
                                        } else {
                                            scope.launch {
                                                NousDeepControlGuard.recordAudit(context, "CONNECTOR_APPROVED", "${conn.name} (${conn.method})", "EXECUTING")
        NousSkillPackEngine.executeApprovedConnectorAction(context, conn, queryArg)
                                                    .onSuccess { out ->
                                                        messages.add(ChatMessage(text = "[${conn.name} Output]\n$out", fromUser = false, providerName = "NOUS Connector", modelId = "mcp"))
                                                    }
                                                    .onFailure { err ->
                                                        error = err.message ?: "Connector execution failed."
                                                    }
                                            }
                                        }
                                    } else {
                                        val svc = NousAccessibilityControlService.instance
                                        val execRes = if (svc == null) {
                                            Result.failure(IllegalStateException("Accessibility UI service is not connected."))
                                        } else if (nextPendingAction.draftReply.startsWith("UI_CLICK:")) {
                                            svc.clickElementByLabel(nextPendingAction.draftReply.removePrefix("UI_CLICK:"))
                                        } else if (nextPendingAction.draftReply.startsWith("UI_TYPE:")) {
                                            svc.inputTextIntoFocusedField(nextPendingAction.draftReply.removePrefix("UI_TYPE:"))
                                        } else {
                                            val seqSteps = nextPendingAction.draftReply.removePrefix("UI_SEQ:").split("->")
                                            svc.executeBoundedSequence(seqSteps)
                                        }
                                        val remaining = pendingTriggerActions.filterNot { it.id == nextPendingAction.id }
                                        NousTriggerEngine.savePendingActions(context, remaining)
                                        pendingTriggerActions = remaining
                                        execRes.onSuccess { msg ->
                                            messages.add(ChatMessage(text = msg, fromUser = false, providerName = "NOUS Screen Control", modelId = "screen-ui"))
                                        }.onFailure { err ->
                                            error = err.message ?: "Screen action failed."
                                        }
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Confirm & Execute", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        TextButton(
                            onClick = {
                                if (guestMode || !ownerUnlocked || !ownerDataGate.canAccessOwnerData()) {
                                    error = "Unlock owner mode before editing this pending action."
                                } else {
                                    draft = nextPendingAction.draftReply.ifBlank { nextPendingAction.summary }
                                    val remaining = pendingTriggerActions.filterNot { it.id == nextPendingAction.id }
                                    NousTriggerEngine.savePendingActions(context, remaining)
                                    pendingTriggerActions = remaining
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Edit", color = Violet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        TextButton(
                            onClick = {
                                if (guestMode || !ownerUnlocked || !ownerDataGate.canAccessOwnerData()) {
                                    error = "Unlock owner mode before dismissing this pending action."
                                } else {
                                    val remaining = pendingTriggerActions.filterNot { it.id == nextPendingAction.id }
                                    NousTriggerEngine.savePendingActions(context, remaining)
                                    pendingTriggerActions = remaining
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Dismiss", color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        error?.let { errMsg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .background(Color(0xFF2B161B), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectionContainer(modifier = Modifier.weight(1f)) {
                    Text(
                        text = errMsg,
                        color = Color(0xFFFF9B9B),
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = { copyText(errMsg) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy error message",
                        tint = Color(0xFFFF9B9B),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
        var selectedSocialPlatform by remember { mutableStateOf(SocialHubHelper.platforms.first()) }
        var socialPostDraft by remember { mutableStateOf("") }
        if (showSocialHubDialog) {
            AlertDialog(
                onDismissRequest = { showSocialHubDialog = false },
                containerColor = Panel,
                title = { Text("Share a draft", color = Cyan, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SocialHubHelper.platforms.forEach { spec ->
                                FilterChip(
                                    selected = selectedSocialPlatform.id == spec.id,
                                    onClick = { selectedSocialPlatform = spec },
                                    label = { Text(spec.name, fontSize = 11.sp) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = socialPostDraft,
                            onValueChange = { socialPostDraft = it.take(8_000) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Draft for ${selectedSocialPlatform.name}") },
                            placeholder = { Text("Write or paste text to share…", fontSize = 12.sp) },
                            minLines = 3,
                            maxLines = 6
                        )
                        Text(
                            "NOUS opens the selected app or Android share sheet. Review and publish there; NOUS does not sign in to social accounts or store social cookies.",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val textToShare = socialPostDraft.ifBlank { draft }
                        val (ok, message) = SocialHubHelper.shareToSocialPlatform(
                            context,
                            selectedSocialPlatform.id,
                            textToShare
                        )
                        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
                        if (ok) {
                            socialPostDraft = ""
                            showSocialHubDialog = false
                        }
                    }) { Text("Share", color = Cyan) }
                },
                dismissButton = {
                    TextButton(onClick = { showSocialHubDialog = false }) { Text("Close", color = Muted) }
                }
            )
        }
        if (showPhoneShortcuts) {
            Surface(
                color = Panel,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Attach Files & Media",
                            color = Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    showPhoneShortcuts = false
                                    showSystemShortcuts = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    "System Shortcuts",
                                    color = Violet,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { showPhoneShortcuts = false },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close attachments", tint = Muted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                imagePicker.launch("image/*")
                            },
                            label = { Text("Image", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                docPicker.launch(DOCUMENT_MIME_TYPES.toTypedArray())
                            },
                            label = { Text("Document", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                runCatching {
                                    val captureDir = File(context.cacheDir, "camera").apply {
                                        if (!exists()) check(mkdirs()) { "Could not create camera cache directory." }
                                    }
                                    captureDir.listFiles { f -> f.name.startsWith("nous_capture_") || f.name.startsWith("aether_capture_") }?.forEach { it.delete() }
                                    val file = File(captureDir, "nous_capture_${System.currentTimeMillis()}.jpg")
                                    val generatedUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    cameraUri = generatedUri
                                    cameraPrefs.edit().putString("pending_camera_uri", generatedUri.toString()).apply()
                                    cameraLauncher.launch(generatedUri)
                                }.onFailure { error = "Camera could not be opened. Check camera availability." }
                            },
                            label = { Text("Camera", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                pasteFromClipboard()
                            },
                            label = { Text("Paste", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                draft = if (draft.isBlank()) "/imagine " else "/imagine ${draft.trim()}"
                                runCatching { composerFocusRequester.requestFocus() }
                            },
                            label = { Text("Create Image", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                draft = if (draft.isBlank()) "/research " else "/research ${draft.trim()}"
                                runCatching { composerFocusRequester.requestFocus() }
                            },
                            label = { Text("Deep Research", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showPhoneShortcuts = false
                                draft = "/templates"
                                runCatching { composerFocusRequester.requestFocus() }
                            },
                            label = { Text("Templates", fontSize = 12.sp) }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Img Ratio:", color = Muted, fontSize = 11.sp)
                        ImageAspectPreset.entries.forEach { aspect ->
                            FilterChip(
                                selected = selectedImageAspect == aspect.id,
                                onClick = {
                                    selectedImageAspect = aspect.id
                                    prefs.edit().putString("image_aspect", aspect.id).apply()
                                },
                                label = { Text(aspect.id, fontSize = 11.sp) }
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text("Style:", color = Muted, fontSize = 11.sp)
                        ImageStylePreset.entries.forEach { st ->
                            FilterChip(
                                selected = selectedImageStyle == st.id,
                                onClick = {
                                    selectedImageStyle = st.id
                                    prefs.edit().putString("image_style", st.id).apply()
                                },
                                label = { Text(st.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }
        if (showSystemShortcuts) {
            Surface(
                color = Panel,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "System Shortcuts",
                            color = Violet,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = {
                                    showSystemShortcuts = false
                                    showPhoneShortcuts = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    "Attachments",
                                    color = Cyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            TextButton(
                                onClick = { speakPhoneCommands = !speakPhoneCommands },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    if (speakPhoneCommands) "Voice Readback: ON" else "Voice Readback: OFF",
                                    color = if (speakPhoneCommands) Cyan else Muted,
                                    fontSize = 12.sp
                                )
                            }
                            TextButton(
                                onClick = {
                                    continuousVoiceMode = !continuousVoiceMode
                                    prefs.edit().putBoolean("continuous_voice_mode", continuousVoiceMode).apply()
                                    if (!continuousVoiceMode) stopSpeaking()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Text(
                                    if (continuousVoiceMode) "Hands-Free: ON" else "Hands-Free: OFF",
                                    color = if (continuousVoiceMode) Violet else Muted,
                                    fontSize = 12.sp
                                )
                            }
                            IconButton(
                                onClick = { showSystemShortcuts = false },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Close system shortcuts", tint = Muted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = voiceAutoExecute,
                            onClick = {
                                showSystemShortcuts = false
                                voiceAutoExecute = true
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a phone command (e.g., Turn on flashlight)")
                                }
                                runCatching { voiceLauncher.launch(intent) }.onFailure {
                                    voiceAutoExecute = false
                                    error = "Speech recognition is unavailable on this device."
                                }
                            },
                            label = { Text("Voice Cmd", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = flashlightEnabled,
                            onClick = {
                                val nextState = !flashlightEnabled
                                DeviceCapabilities.setFlashlight(context, nextState)
                                    .onSuccess { applied ->
                                        flashlightEnabled = applied
                                        DeviceCapabilities.vibratePulse(context, 60L)
                                        android.widget.Toast.makeText(
                                            context,
                                            if (applied) "Flashlight ON" else "Flashlight OFF",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .onFailure { err ->
                                        error = err.message ?: "Flashlight unavailable on this device."
                                    }
                            },
                            label = { Text(if (flashlightEnabled) "Flashlight: ON" else "Flashlight", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                if (!DeviceCapabilities.hasLocationPermission(context)) {
                                    locationPermissionLauncher.launch(DeviceCapabilities.locationPermissions)
                                } else {
                                    val loc = DeviceCapabilities.readCurrentLocation(context)
                                    val msg = loc?.let { "What is at my current GPS location (${it.formattedLine()})?" }
                                        ?: "Check my current GPS location and help me locate nearby services."
                                    draft = msg
                                }
                            },
                            label = { Text("GPS Location", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                val clockStr = DeviceCapabilities.formatCurrentClock()
                                android.widget.Toast.makeText(context, clockStr, android.widget.Toast.LENGTH_SHORT).show()
                                draft = "Current time is $clockStr. Help me check my schedule or set a reminder."
                            },
                            label = { Text("Device Clock", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                val sys = DeviceCapabilities.readSystemStatus(context).formattedSummary()
                                draft = "Device status: $sys. Summarize my phone health and connectivity."
                            },
                            label = { Text("Battery & Net", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                DeviceCapabilities.openDialer(context, "")
                            },
                            label = { Text("Phone Dialer", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                DeviceCapabilities.openSmsComposer(context)
                            },
                            label = { Text("SMS / Text", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                if (!DeviceCapabilities.hasContactsPermission(context)) {
                                    contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                } else {
                                    val topContacts = DeviceCapabilities.searchContacts(context, "", 5)
                                    draft = if (topContacts.isNotEmpty()) {
                                        "My saved contacts include: ${topContacts.joinToString("; ")}."
                                    } else {
                                        "No contacts found on device."
                                    }
                                }
                            },
                            label = { Text("Contacts", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                DeviceCapabilities.openClockApp(context)
                            },
                            label = { Text("Alarms & Clock", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                DeviceCapabilities.openEmailApp(context)
                            },
                            label = { Text("Email App", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = showSocialHubDialog,
                            onClick = {
                                showSystemShortcuts = false
                                showSocialHubDialog = true
                            },
                            label = { Text("Social Session", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                val mode = DeviceCapabilities.adjustVolume(context, AudioManager.ADJUST_SAME)
                                android.widget.Toast.makeText(context, "Ringer mode: $mode", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            label = { Text("Ringer / Vol", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                showSystemShortcuts = false
                                DeviceCapabilities.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS)
                            },
                            label = { Text("Wi-Fi Settings", fontSize = 12.sp) }
                        )
                    }
                }
            }
        }
        if (!chatFocusMode && showChatTips) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hoverTipVisible) "Tips" else "Tip",
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                if (hoverTipVisible) {
                                    hoverTipVisible = false
                                } else {
                                    composerTipIdx = (0 until chatEfficiencyTips.size).random()
                                    hoverTipVisible = true
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                if (hoverTipVisible) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Panel.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, Muted.copy(alpha = 0.22f)),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = chatEfficiencyTips[composerTipIdx % chatEfficiencyTips.size],
                                color = OnInk,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    composerTipIdx = (composerTipIdx + 1) % chatEfficiencyTips.size
                                }) { Text("Next Tip") }
                                TextButton(onClick = { hoverTipVisible = false }) { Text("Close") }
                            }
                        }
                    }
                }
            }
        }
        if (!chatFocusMode && showLargeChatBubble) {
            androidx.compose.material3.Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(26.dp),
                color = Panel.copy(alpha = (panelTransparencyPct / 100f).coerceIn(0.45f, 0.98f)),
                tonalElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "NOUS Chat Bubble",
                            color = Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hide",
                            color = Muted,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clickable { showLargeChatBubble = false }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = remember(messages) { derivedStateOf { messages.lastOrNull { !it.fromUser }?.text?.take(220) } }.value
                            ?: "Type a quick reply below to chat directly from this bubble.",
                        color = OnInk,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        maxLines = 4,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val submitBubbleReply = {
                            val outgoing = bubbleReplyText.trim()
                            if (outgoing.isNotEmpty() && !busy) {
                                bubbleReplyText = ""
                                dismissComposerKeyboard()
                                requestReply(outgoing)
                            }
                        }
                        OutlinedTextField(
                            value = bubbleReplyText,
                            onValueChange = { bubbleReplyText = it },
                            placeholder = { Text("Reply from bubble…", fontSize = 12.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { submitBubbleReply() }),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = submitBubbleReply,
                            enabled = bubbleReplyText.isNotBlank() && !busy
                        ) {
                            Text("Send", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        val trimmedSlashDraft = draft.trimStart()
        if (trimmedSlashDraft.startsWith("/") && !trimmedSlashDraft.contains(" ")) {
            val allAvailablePacks = remember(showSkillPackDialog, draft) {
                NousSkillPackEngine.loadPacks(context).filter { it.enabled }
            }
            val matchingPacks = allAvailablePacks.filter {
                it.slashCommand.startsWith(trimmedSlashDraft, ignoreCase = true)
            }
            if (matchingPacks.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Skills:", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    matchingPacks.forEach { pack ->
                        FilterChip(
                            selected = trimmedSlashDraft.equals(pack.slashCommand, ignoreCase = true),
                            onClick = {
                                draft = "${pack.slashCommand} "
                                runCatching { composerFocusRequester.requestFocus() }
                            },
                            label = {
                                Text(
                                    "${pack.slashCommand} • ${pack.name}",
                                    fontSize = 11.sp,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }
        Composer(
            value = draft,
            onValueChange = {
                draft = it
            },
            onSend = { send() },
            enabled = !busy,
            isBusy = busy,
            onStop = { interruptThinking() },
            onVoice = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to NOUS")
                }
                runCatching { voiceLauncher.launch(intent) }.onFailure { error = "Speech recognition is unavailable on this device." }
            },
            onPickImages = { imagePicker.launch("image/*") },
            onPickFiles = { docPicker.launch(arrayOf("text/*", "application/pdf", "application/json")) },
            onOpenTools = { showSystemShortcuts = false; showPhoneShortcuts = !showPhoneShortcuts },
            toolsExpanded = showPhoneShortcuts,
            pendingImages = pendingImages,
            onRemoveImage = { index -> pendingImages = pendingImages.filterIndexed { i, _ -> i != index } },
            focusRequester = composerFocusRequester,
            compactMode = chatFocusMode,
            allowAttachments = !guestMode,
            allowTools = !guestMode,
            modifier = Modifier.widthIn(max = 820.dp).align(Alignment.CenterHorizontally)
        )
    }
    val adaptiveWindowConfig = androidx.compose.ui.platform.LocalConfiguration.current
    val adaptiveLayout = NousAdaptiveWindowLayoutPolicy.forWindow(
        adaptiveWindowConfig.screenWidthDp,
        adaptiveWindowConfig.screenHeightDp
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.systemBars,
        containerColor = Ink,
        bottomBar = {
            if (com.aetherai.app.data.shouldShowBottomNavigation(adaptiveLayout, guestMode, isKeyboardOpen, selectedTab, chatFocusMode)) {
                NavigationBar(containerColor = LocalNousUi.current.barColor, contentColor = OnInk) {
                listOf("Chat", "Tasks").forEach { tab ->
                    val activeTint = if (selectedTab == tab) Cyan else Muted
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            showNavigationOverflow = false
                            showSystemShortcuts = false
                            showPhoneShortcuts = false
                            navigateToTab(tab)
                        },
                        icon = {
                            when (tab) {
                                "Chat" -> NousCustomIcon(type = NousIconType.CHAT, tint = activeTint, size = 21.dp)
                                "Research" -> Icon(Icons.Default.Search, contentDescription = null, tint = activeTint, modifier = Modifier.size(21.dp))
                                "Tasks" -> Icon(Icons.Default.Assignment, contentDescription = null, tint = activeTint, modifier = Modifier.size(21.dp))
                                else -> NousCustomIcon(type = NousIconType.TOOLS, tint = activeTint, size = 21.dp)
                            }
                        },
                        label = { Text(tab) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan,
                            selectedTextColor = Cyan,
                            indicatorColor = LocalNousUi.current.highlightColor,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
                NavigationBarItem(
                    selected = com.aetherai.app.data.NousNavigationPolicy.isOverflowSelected(selectedTab),
                    onClick = { showNavigationOverflow = true },
                    icon = {
                        Box {
                            Icon(
                                Icons.Default.MoreHoriz,
                                contentDescription = "More destinations",
                                tint = if (com.aetherai.app.data.NousNavigationPolicy.isOverflowSelected(selectedTab)) Cyan else Muted,
                                modifier = Modifier.size(21.dp)
                            )
                            DropdownMenu(
                                expanded = showNavigationOverflow,
                                onDismissRequest = { showNavigationOverflow = false }
                            ) {
                                (com.aetherai.app.data.NousNavigationPolicy.overflowTabs + com.aetherai.app.data.NousNavigationPolicy.primaryTabs.filterNot { it == "Chat" || it == "Tasks" }).distinct().forEach { tab ->
                                    DropdownMenuItem(
                                        text = { Text(tab) },
                                        leadingIcon = {
                                            NousAdaptiveTabIcon(
                                                tab,
                                                if (selectedTab == tab) Cyan else Muted
                                            )
                                        },
                                        onClick = {
                                            showNavigationOverflow = false
                                            showSystemShortcuts = false
                                            showPhoneShortcuts = false
                                            navigateToTab(tab)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    label = { Text("More") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Cyan,
                        selectedTextColor = Cyan,
                        indicatorColor = LocalNousUi.current.highlightColor,
                        unselectedIconColor = Muted,
                        unselectedTextColor = Muted
                    )
                )
            }
            }
        }
    ) { padding ->
        Row(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Ink)
        ) {
            if (!guestMode && adaptiveLayout.navigation != com.aetherai.app.data.NousNavigationLayout.BOTTOM_BAR) {
                NousAdaptiveNavigation(
                    selectedTab = selectedTab,
                    layout = adaptiveLayout.navigation,
                    onNavigate = { tab ->
                        showSystemShortcuts = false
                        showPhoneShortcuts = false
                        navigateToTab(tab)
                    },
                    onSettings = { showSettings = true }
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .imePadding()
                    .background(Ink)
            ) {
            val currentChatTitle = chats.firstOrNull { it.id == conversationId }?.title ?: "NOUS Conversation"
            if (guestMode) {
                GuestSessionTopBar(remainingSeconds = guestRemainingSeconds, onEnd = { endGuestSession() })
            } else if (selectedTab == "Chat") {
                ChatTopBar(
                    title = currentChatTitle,
                    hasMessages = messages.isNotEmpty(),
                    isExpanded = chatFocusMode,
                    responseTextScale = responseTextScale,
                    onSetResponseTextScale = { updateResponseTextScale(it) },
                    routingMode = com.aetherai.app.data.ChatScreenPolicy.effectiveRoutingMode(
                        selectedMode = routingMode,
                        freeOnlyMode = freeOnlyMode
                    ),
                    onSelectRoutingMode = { modeKey ->
                        routingMode = com.aetherai.app.data.ChatScreenPolicy.normalizeRoutingMode(modeKey)
                        when (routingMode) {
                            "free_only" -> freeOnlyMode = true
                            "auto" -> freeOnlyMode = false
                        }
                        prefs.edit()
                            .putString("routing_mode", routingMode)
                            .putBoolean("free_only_mode", freeOnlyMode)
                            .apply()
                    },
                    onNewChat = { openChat(null) },
                    onHistory = { navigateToTab("History") },
                    onNavigateTab = { navigateToTab(it) },
                    onSettings = { showSettings = true },
                    onCopyChat = { copyText(buildConversationClipboard(messages)) },
                    onExport = { exportTarget = currentChatTitle to messages.toList() },
                    onGrantGuest = { showGuestGrantDialog = true },
                    onLock = {
                        com.aetherai.app.data.OwnerAccessController.clearSession(context)
                        guestSessionManager.revokeSession()
                        ownerDataGate.ownerUnlocked = false
                        ownerDataGate.guestMode = false
                        ownerUnlocked = false
                    },
                    onToggleExpand = {
                        chatFocusMode = !chatFocusMode
                        if (chatFocusMode) {
                            showPhoneShortcuts = false
                            showSystemShortcuts = false
                        }
                    }
                )
            } else {
                Header(title = selectedTab, onSettings={showSettings=true}, canExport=messages.isNotEmpty(),
                    onExport={exportTarget=currentChatTitle to messages.toList()},
                    onCopyChat={copyText(buildConversationClipboard(messages))}, onLock={ com.aetherai.app.data.OwnerAccessController.clearSession(context); guestSessionManager.revokeSession(); ownerDataGate.ownerUnlocked=false; ownerDataGate.guestMode=false; ownerUnlocked=false; guestMode=false })
            }
            if (flashlightEnabled) {
                Surface(
                    color = Color(0xFF2B2310),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FlashlightOn,
                                contentDescription = "Flashlight active",
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Flashlight is ON",
                                color = Color(0xFFFFE082),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = {
                                DeviceCapabilities.setFlashlight(context, false)
                                    .onSuccess {
                                        flashlightEnabled = false
                                        DeviceCapabilities.vibratePulse(context, 50L)
                                    }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text("Turn Off", color = Color(0xFFFFD54F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            androidx.compose.animation.Crossfade(
                targetState = selectedTab,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                animationSpec = androidx.compose.animation.core.tween(
                    durationMillis = if (ValueAnimator.areAnimatorsEnabled()) 170 else 0
                ),
                label = "nous-primary-navigation"
            ) { destination ->
                when (destination) {
                "Chat" -> Column(Modifier.fillMaxSize()) {
                    ChatTabContent()
                }
                "Tasks" -> AgentTasksScreen(
                    tasks = recoveredAgentTasks,
                    loading = recoveredAgentTasksLoading,
                    errorMessage = recoveredAgentTasksError,
                    jobs = recoveredAgentJobs,
                    onQueue = { goal ->
                        val queued = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.queueTaskForOwnerReview(goal)
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        queued != null
                    },
                    onCancelJob = { jobId ->
                        val cancelled = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.cancelOwnerJob(jobId) == true
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        cancelled
                    },
                    onDeleteJob = { jobId ->
                        val removed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.removeOwnerJob(jobId) == true
                        }
                        recoveredAgentJobs = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.listOwnerJobs().orEmpty()
                        }
                        removed
                    },
                    onUseGoal = { goal ->
                        draft = goal
                        selectedTab = "Chat"
                    },
                    onDismiss = { taskId ->
                        scope.launch {
                            try {
                                val dismissed = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    agentToolRuntime?.removeTaskHistoryEntry(taskId) == true
                                }
                                if (dismissed) recoveredAgentTasks = recoveredAgentTasks.filterNot { it.taskId == taskId }
                            } catch (_: Exception) {
                                recoveredAgentTasksError = "The task history entry could not be removed. It has not been deleted."
                            }
                        }
                    },
                    pendingApprovals = if (ownerUnlocked && !guestMode) pendingApprovalRequests else emptyList(),
                    privateNotes = if (ownerUnlocked && !guestMode) recoveredOwnerNotes else emptyList(),
                    actionOutcomeReviews = if (ownerUnlocked && !guestMode) recoveredActionOutcomeReviews else emptyList(),
                    ownerSessionActive = ownerUnlocked && !guestMode && !agentToolRuntime?.currentOwnerSessionId().isNullOrBlank(),
                    paidBudgetVerified = false,
                    onApproveApproval = { request, provenanceAcknowledged ->
                        agentToolRuntime?.approvePendingAction(request, provenanceAcknowledged)
                    },
                    onDenyApproval = { request -> agentToolRuntime?.denyPendingAction(request) },
                    onCreateLocalNote = { title, body ->
                        val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                            agentToolRuntime?.createOwnerApprovedLocalNote(title, body)
                                ?: com.aetherai.app.agent.AgentToolResult(
                                    com.aetherai.app.agent.AgentToolResultStatus.UNAVAILABLE,
                                    "Agent tools are unavailable in this session."
                                )
                        }
                        if (result.status == com.aetherai.app.agent.AgentToolResultStatus.SUCCEEDED) {
                            recoveredOwnerNotes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                agentToolRuntime?.listOwnerPrivateNotes().orEmpty()
                            }
                        }
                        result
                    },
                    onOpenWorkCenter = { navigateToTab("Work Center") }
                )
                "Tools" -> ToolsScreen(
                    agentToolRuntime = agentToolRuntime,
                    guestMode = guestMode,
                    onCopyInventory = { copyText(buildNousToolInventory(agentToolRuntime, guestMode)) },
                    flashlightEnabled = flashlightEnabled,
                    speakPhoneCommands = speakPhoneCommands,
                    onToggleSpeakPhoneCommands = { speakPhoneCommands = !speakPhoneCommands },
                    onToggleFlashlight = {
                        val nextState = !flashlightEnabled
                        DeviceCapabilities.setFlashlight(context, nextState)
                            .onSuccess { applied ->
                                flashlightEnabled = applied
                                DeviceCapabilities.vibratePulse(context, 60L)
                                android.widget.Toast.makeText(
                                    context,
                                    if (applied) "Flashlight ON" else "Flashlight OFF",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                            .onFailure { err ->
                                error = err.message ?: "Flashlight unavailable on this device."
                            }
                    },
                    onVoiceCommand = {
                        voiceAutoExecute = true
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a phone command (e.g., Turn on flashlight)")
                        }
                        runCatching { voiceLauncher.launch(intent) }.onFailure {
                            voiceAutoExecute = false
                            error = "Speech recognition is unavailable on this device."
                        }
                    },
                    onInsertPrompt = { promptText ->
                        navigateToTab("Chat")
                        draft = promptText
                        runCatching { composerFocusRequester.requestFocus() }
                    },
                    onRequestLocationPermission = {
                        locationPermissionLauncher.launch(DeviceCapabilities.locationPermissions)
                    },
                    onRequestContactsPermission = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onOpenSocialHub = { showSocialHubDialog = true },
                    onOpenAppFactory = { showAppFactoryDialog = true },
                    onOpenLocalModelGuide = { showLocalModelGuideDialog = true },
                    onOpenTriggerManager = { showTriggerManagerDialog = true },
                    onOpenDeepControl = { showDeepControlDialog = true },
                    onOpenSkillPacks = { showSkillPackDialog = true },
                    onPickLocalDocForQa = {
                        navigateToTab("Chat")
                        draft = "Analyze and answer questions strictly from my attached local file(s): "
                        docPicker.launch(arrayOf("text/*", "application/pdf", "application/json"))
                    },
                    onReportError = { msg -> error = msg }
                )
                "Explore" -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
                "Agents" -> com.aetherai.app.agent.A2aAgentWorkspaceScreen(
                    ownerUnlocked = ownerUnlocked,
                    guestMode = guestMode,
                    onDiscover = { cardUrl ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .discoverA2aAgent(cardUrl)
                    },
                    onIsPaired = { profile ->
                        agentToolRuntime?.isA2aAgentPaired(profile) == true
                    },
                    onPair = { profile ->
                        agentToolRuntime?.pairA2aAgent(profile, ownerConfirmed = true) == true
                    },
                    onRevoke = { profile ->
                        agentToolRuntime?.revokeA2aAgent(profile) == true
                    },
                    onSubmit = { profile, taskText, approved ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .submitA2aTask(profile, taskText, approved)
                    },
                    onRefresh = { profile, remoteTaskId, approved ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .refreshA2aTask(profile, remoteTaskId, approved)
                    },
                    onCancel = { profile, remoteTaskId, approved ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .cancelA2aTask(profile, remoteTaskId, approved)
                    },
                    onDismissUnknownOutcome = { localId ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .dismissA2aUnknownOutcomeAfterOwnerReview(localId)
                    },
                    onDismissAmbiguousGroup = { localId, expectedGroupLocalIds ->
                        requireNotNull(agentToolRuntime) { "NOUS agent runtime is unavailable." }
                            .dismissA2aAmbiguousTaskGroupAfterOwnerReview(localId, expectedGroupLocalIds)
                    },
                    onListTasks = {
                        if (ownerUnlocked && !guestMode) agentToolRuntime?.listA2aRemoteTasks().orEmpty()
                        else emptyList()
                    },
                    initialTaskText = draft
                )
                "Work Center" -> {
                    var remoteJournalEntries by remember {
                        mutableStateOf(emptyList<com.aetherai.app.data.A2aRemoteTaskJournalEntry>())
                    }
                    var remoteJournalUnavailable by remember { mutableStateOf(false) }
                    var remoteJournalRetryNonce by remember { mutableStateOf(0) }
                    LaunchedEffect(ownerUnlocked, guestMode, agentToolRuntime, remoteJournalRetryNonce) {
                        if (ownerUnlocked && !guestMode) {
                            try {
                                val runtime = requireNotNull(agentToolRuntime) {
                                    "The agent runtime is not initialized; remote task history is unavailable."
                                }
                                remoteJournalEntries = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    runtime.listA2aRemoteTasks()
                                }
                                remoteJournalUnavailable = false
                            } catch (failure: kotlinx.coroutines.CancellationException) {
                                throw failure
                            } catch (_: Exception) {
                                // Preserve the distinction between an unavailable snapshot and a
                                // confirmed empty journal so unresolved remote work is not hidden.
                                remoteJournalUnavailable = true
                                remoteJournalEntries = emptyList()
                            }
                        } else {
                            remoteJournalEntries = emptyList()
                            remoteJournalUnavailable = false
                        }
                    }
                    val latestAssistant = messages.lastOrNull { !it.fromUser }
                    val activeStatuses = setOf(
                        com.aetherai.app.agent.AgentJobStatus.QUEUED,
                        com.aetherai.app.agent.AgentJobStatus.SCHEDULED,
                        com.aetherai.app.agent.AgentJobStatus.WAITING_FOR_OWNER,
                        com.aetherai.app.agent.AgentJobStatus.READY_FOR_OWNER,
                        com.aetherai.app.agent.AgentJobStatus.RUNNING,
                        com.aetherai.app.agent.AgentJobStatus.PAUSED,
                        com.aetherai.app.agent.AgentJobStatus.NEEDS_REVIEW
                    )
                    com.aetherai.app.ui.SignalLoomWorkCenter(
                        remoteJournalUnavailable = remoteJournalUnavailable,
                        snapshot = com.aetherai.app.ui.SignalLoomWorkCenterPolicy.forOwnerSession(
                            com.aetherai.app.ui.SignalLoomWorkCenterSnapshot(
                            activeTasks = recoveredAgentJobs.count { it.status in activeStatuses },
                            remoteAgentActiveTasks = remoteJournalEntries.count {
                                it.state in setOf(
                                    com.aetherai.app.data.A2aRemoteJournalState.SUBMITTING,
                                    com.aetherai.app.data.A2aRemoteJournalState.SUBMITTED,
                                    com.aetherai.app.data.A2aRemoteJournalState.WORKING,
                                    com.aetherai.app.data.A2aRemoteJournalState.INPUT_REQUIRED
                                )
                            },
                            remoteAgentNeedsReview = remoteJournalEntries.count {
                                it.state in setOf(
                                    com.aetherai.app.data.A2aRemoteJournalState.UNKNOWN_OUTCOME,
                                    com.aetherai.app.data.A2aRemoteJournalState.INTERRUPTED_NEEDS_REVIEW,
                                    com.aetherai.app.data.A2aRemoteJournalState.IDENTITY_AMBIGUOUS
                                )
                            },
                            remoteAgentCompletedTasks = remoteJournalEntries.count {
                                it.state == com.aetherai.app.data.A2aRemoteJournalState.COMPLETED
                            },
                            pendingApprovals = if (ownerUnlocked && !guestMode) pendingApprovalRequests.size else 0,
                            savedNotes = if (ownerUnlocked && !guestMode) recoveredOwnerNotes.size else 0,
                            unresolvedActionOutcomes = if (ownerUnlocked && !guestMode) recoveredActionOutcomeReviews.size else 0,
                            actualProvider = latestAssistant?.actualProviderName?.takeIf { it.isNotBlank() } ?: "Not reported yet",
                            actualModel = latestAssistant?.actualModelId?.takeIf { it.isNotBlank() } ?: "Not reported yet",
                            routeMode = latestAssistant?.routingModeLabel?.takeIf { it.isNotBlank() } ?: "Awaiting first response",
                            freeOnly = freeOnlyMode,
                            strictPrivacy = com.aetherai.app.data.OpenRouterPrivacyRoutingPolicy.isEnabled(prefs),
                            recentActivity = recoveredAgentJobs.sortedByDescending { it.updatedAt }.take(6).map { job ->
                                com.aetherai.app.ui.SignalLoomActivityItem(
                                    id = job.jobId,
                                    title = job.goal,
                                    detail = job.summary,
                                    status = job.status.name,
                                    updatedAtLabel = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(job.updatedAt))
                                )
                            }
                        ), ownerUnlocked = ownerUnlocked, guestMode = guestMode),
                        onNewChat = { navigateToTab("Chat"); openChat(null) },
                        onOpenTasks = { navigateToTab("Tasks") },
                        onOpenResearch = { navigateToTab("Research") },
                        onOpenModels = { showSettings = true },
                        onOpenApprovals = { navigateToTab("Tasks") },
                        onOpenNotes = { navigateToTab("Tasks") },
                        onOpenAgents = { navigateToTab("Agents") },
                        onRetryRemoteJournal = { remoteJournalRetryNonce += 1 }
                    )
                }
                "Research" -> ResearchWorkspaceScreen(
                    store = remember(context) { ResearchWorkspaceStore.create(context) },
                    onInsertPrompt = { prompt -> navigateToTab("Chat"); draft = prompt }
                )
                "History" -> HistoryScreen(
                    chats = chats, currentId = conversationId, search = { store.search(it) },
                    onOpen = { openChat(it) }, onNew = { openChat(null) },
                    onRename = { id, name ->
                        runCatching { store.rename(id, name) }.onFailure { error = it.message ?: "Conversation could not be renamed." }
                        chats = store.list()
                        if (store.lastReadError != null) error = store.lastReadError
                    },
                    onExport = { chat ->
                        val loaded = if (chat.id == conversationId) messages.toList() else store.load(chat.id)
                        exportTarget = chat.title to loaded
                    },
                    onDelete = { id ->
                        val deleteSucceeded = runCatching { store.delete(id) }
                            .onFailure { error = it.message ?: "Conversation could not be deleted." }
                            .getOrDefault(false)
                        if (deleteSucceeded && id == conversationId) {
                            messages.clear()
                            pendingImages = emptyList()
                            conversationId = store.newId()
                        } else if (!deleteSucceeded && error.isNullOrBlank()) {
                            error = "Conversation was not deleted; the active transcript was preserved."
                        }
                        chats = store.list()
                        if (store.lastReadError != null) error = store.lastReadError
                    }
                )
                else -> ExploreScreen(onChoose = { navigateToTab("Chat"); draft = it }, onOpenAppFactory = { showAppFactoryDialog = true }, onOpenSkillPacks = { showSkillPackDialog = true })
                }
            }
            if (
                adaptiveLayout.showContextInspector &&
                selectedTab == "Chat" &&
                !guestMode &&
                !isKeyboardOpen
            ) {
                val latestAssistantMessage by remember { derivedStateOf { messages.lastOrNull { !it.fromUser } } }
                val selectedSpec = ProviderCatalog.byId(selectedProvider)
                NousAdaptiveContextInspector(
                    message = latestAssistantMessage,
                    primaryProvider = selectedSpec.displayName,
                    primaryModelId = providerModels[selectedSpec.id].orEmpty().ifBlank { selectedSpec.defaultModel },
                    routingMode = routingMode,
                    freeOnly = freeOnlyMode,
                    fallbackEnabled = automaticFallback,
                    strictPrivacy = OpenRouterPrivacyRoutingPolicy.isEnabled(prefs),
                    ownerTaskCount = recoveredAgentJobs.size,
                    onCopyDiagnostics = {
                        copyText(
                            buildNousRouteDiagnostics(
                                latestAssistantMessage,
                                selectedSpec.displayName,
                                providerModels[selectedSpec.id].orEmpty().ifBlank { selectedSpec.defaultModel },
                                routingMode,
                                freeOnlyMode,
                                automaticFallback,
                                OpenRouterPrivacyRoutingPolicy.isEnabled(prefs)
                            )
                        )
                    },
                    onOpenTasks = { navigateToTab("Tasks") }
                )
            }
        }
        }
    }

        canvasPreviewSnippet?.let { (snippetLang, snippetCode) ->
            val htmlDoc = remember(snippetLang, snippetCode) {
                com.aetherai.app.data.CodeCanvasExporter.wrapAsHtmlDocument(snippetLang, snippetCode)
            }
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { canvasPreviewSnippet = null },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    color = Color(0xF7060913),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "NOUS Live Canvas (${snippetLang.ifBlank { "HTML" }.uppercase()})",
                                color = OnInk,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { saveCodeFile(snippetLang, snippetCode) }
                            ) {
                                Text("Export", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { copyText(snippetCode) }
                            ) {
                                Text("Copy", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            IconButton(onClick = { canvasPreviewSnippet = null }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Canvas",
                                    tint = Cyan,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        androidx.compose.ui.viewinterop.AndroidView(
                            factory = { ctx ->
                                android.webkit.WebView(ctx).apply {
                                    com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
                            },
                            update = { webView ->
                                webView.loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, Cyan.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        )
                    }
                }
            }
        }

        expandedImagePreview?.let { (previewBmp, imageLabel) ->
        var zoomScale by remember(previewBmp) { mutableStateOf(1f) }
        var panOffset by remember(previewBmp) { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { expandedImagePreview = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = Color(0xF5060913),
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = imageLabel,
                            color = OnInk,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val androidBmp = runCatching {
                                    val w = previewBmp.width.coerceAtLeast(1)
                                    val h = previewBmp.height.coerceAtLeast(1)
                                    val out = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                                    val buf = IntArray(w * h)
                                    previewBmp.readPixels(buf, 0, w, 0, 0, w, h)
                                    out.setPixels(buf, 0, w, 0, 0, w, h)
                                    out
                                }.getOrNull()
                                if (androidBmp != null) {
                                    saveBitmapToGallery(context, androidBmp, imageLabel)
                                        .onSuccess { savedMsg ->
                                            android.widget.Toast.makeText(context, savedMsg, android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                        .onFailure { err ->
                                            error = err.message ?: "Could not save image."
                                        }
                                } else {
                                    error = "Could not decode image for saving."
                                }
                            }
                        ) {
                            Text("Save", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        if (zoomScale > 1.01f || panOffset != androidx.compose.ui.geometry.Offset.Zero) {
                            TextButton(
                                onClick = {
                                    zoomScale = 1f
                                    panOffset = androidx.compose.ui.geometry.Offset.Zero
                                }
                            ) {
                                Text("Reset", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        IconButton(onClick = { expandedImagePreview = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close full-screen image",
                                tint = Cyan,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .pointerInput(previewBmp) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (zoomScale * zoom).coerceIn(1f, 5f)
                                    zoomScale = nextScale
                                    panOffset = if (nextScale <= 1.01f) {
                                        androidx.compose.ui.geometry.Offset.Zero
                                    } else {
                                        androidx.compose.ui.geometry.Offset(
                                            x = (panOffset.x + pan.x * nextScale).coerceIn(-900f, 900f),
                                            y = (panOffset.y + pan.y * nextScale).coerceIn(-900f, 900f)
                                        )
                                    }
                                }
                            }
                            .pointerInput(previewBmp) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (zoomScale > 1.05f) {
                                            zoomScale = 1f
                                            panOffset = androidx.compose.ui.geometry.Offset.Zero
                                        } else {
                                            zoomScale = 2.25f
                                        }
                                    }
                                )
                            }
                    ) {
                        Image(
                            bitmap = previewBmp,
                            contentDescription = imageLabel,
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = zoomScale,
                                    scaleY = zoomScale,
                                    translationX = panOffset.x,
                                    translationY = panOffset.y
                                )
                        )
                    }
                    Text(
                        text = if (zoomScale > 1.05f) "Zoom: ${String.format("%.1fx", zoomScale)} · Tap Reset to return to fit" else "Tap Save to export to Pictures/NOUS or tap × to close",
                        color = Muted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
    if (showDeepControlDialog) {
        var policy by remember { mutableStateOf(NousDeepControlGuard.loadPolicy(context)) }
        var auditEntries by remember { mutableStateOf(NousDeepControlGuard.loadAuditLog(context)) }
        var newAllowedPkg by remember { mutableStateOf("") }
        var scheduleRuleName by remember { mutableStateOf("") }
        var scheduleRulePrompt by remember { mutableStateOf("") }
        var mediaFeedback by remember { mutableStateOf<String?>(null) }
        var statusMsg by remember { mutableStateOf<String?>(null) }
        val a11yServiceActive = NousAccessibilityControlService.isAccessibilityServiceEnabled(context)
        val armedMinutesLeft = policy.remainingArmMinutes()

        AlertDialog(
            onDismissRequest = { showDeepControlDialog = false },
            containerColor = Panel,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Deep Phone Control",
                        color = OnInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = if (policy.isArmedNow()) Color(0xFF3B1822) else Color(0xFF17223B),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (policy.isArmedNow()) "ARMED ${armedMinutesLeft}m" else "LOCKED SAFE",
                            color = if (policy.isArmedNow()) Color(0xFFFF8A80) else Cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "All deep device capabilities start LOCKED OFF. Enable only what you consciously choose, and use Emergency Disarm anytime.",
                        color = Muted,
                        fontSize = 11.sp
                    )

                    // Emergency Kill Switch
                    Button(
                        onClick = {
                            policy = NousDeepControlGuard.emergencyDisarmAll(context)
                            NousHeartbeatWorker.syncSchedule(context, policy)
                            auditEntries = NousDeepControlGuard.loadAuditLog(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("EMERGENCY DISARM ALL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))

                    // 1. Accessibility Screen UI Control (Conscious Opt-In + Timed Session Arming)
                    Text("1. Screen UI & Accessibility Control", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (a11yServiceActive) "Android Accessibility Service: ON" else "Android Accessibility Service: OFF",
                            color = if (a11yServiceActive) Cyan else Color(0xFFFFB74D),
                            fontSize = 11.sp
                        )
                        TextButton(onClick = { NousAccessibilityControlService.openAccessibilitySettings(context) }) {
                            Text("System Settings", color = Cyan, fontSize = 11.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Allow Screen UI Control (Opt-In)", color = OnInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = policy.accessibilityUiEnabled,
                            onCheckedChange = { checked ->
                                val updated = if (checked) {
                                    policy.copy(accessibilityUiEnabled = true)
                                } else {
                                    policy.copy(accessibilityUiEnabled = false, armedUntilMillis = 0L)
                                }
                                NousDeepControlGuard.savePolicy(context, updated)
                                NousDeepControlGuard.recordAudit(context, "UI_OPT_IN", "Screen UI Control", if (checked) "ENABLED" else "LOCKED_OFF")
                                policy = updated
                                auditEntries = NousDeepControlGuard.loadAuditLog(context)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Require Approval Before Each Tap/Type", color = OnInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = policy.requirePerActionConfirm,
                            onCheckedChange = { checked ->
                                val updated = policy.copy(requirePerActionConfirm = checked)
                                NousDeepControlGuard.savePolicy(context, updated)
                                policy = updated
                            }
                        )
                    }
                    if (policy.accessibilityUiEnabled) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(15, 30, 60).forEach { mins ->
                                OutlinedButton(
                                    onClick = {
                                        policy = NousDeepControlGuard.armUiAutomationSession(context, mins)
                                        auditEntries = NousDeepControlGuard.loadAuditLog(context)
                                    },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                                ) {
                                    Text("Arm ${mins}m", color = Cyan, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Text(
                        text = "Safety Blocklist Active: Banking, wallets, crypto, password managers & System Settings are hard-blocked.",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = newAllowedPkg,
                            onValueChange = { newAllowedPkg = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            label = { Text("Allowlist package (optional)", fontSize = 11.sp) }
                        )
                        TextButton(onClick = {
                            val clean = newAllowedPkg.trim()
                            if (clean.isNotEmpty() && !policy.allowedPackages.contains(clean)) {
                                val updated = policy.copy(allowedPackages = policy.allowedPackages + clean)
                                NousDeepControlGuard.savePolicy(context, updated)
                                policy = updated
                                newAllowedPkg = ""
                            }
                        }) {
                            Text("Add", color = Cyan, fontSize = 11.sp)
                        }
                    }
                    if (policy.allowedPackages.isNotEmpty()) {
                        Text(
                            text = "Allowlist (${policy.allowedPackages.size}): ${policy.allowedPackages.joinToString(", ")}",
                            color = Cyan,
                            fontSize = 10.sp
                        )
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))

                    // 2. Media Playback & Now Playing Control
                    Text("2. Media Playback & Now Playing", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enable Media Transport Controls", color = OnInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = policy.mediaControlEnabled,
                            onCheckedChange = { checked ->
                                val updated = policy.copy(mediaControlEnabled = checked)
                                NousDeepControlGuard.savePolicy(context, updated)
                                NousDeepControlGuard.recordAudit(context, "MEDIA_OPT_IN", "Media Controls", if (checked) "ENABLED" else "LOCKED_OFF")
                                policy = updated
                                auditEntries = NousDeepControlGuard.loadAuditLog(context)
                            }
                        )
                    }
                    if (policy.mediaControlEnabled) {
                        Text(
                            text = NousMediaControlHelper.getNowPlayingSummary(context),
                            color = OnInk,
                            fontSize = 11.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = {
                                    mediaFeedback = NousMediaControlHelper.dispatchMediaAction(context, MediaControlAction.PREVIOUS)
                                        .getOrElse { it.message }
                                    auditEntries = NousDeepControlGuard.loadAuditLog(context)
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) { Text("Prev", color = Cyan, fontSize = 11.sp) }
                            OutlinedButton(
                                onClick = {
                                    mediaFeedback = NousMediaControlHelper.dispatchMediaAction(context, MediaControlAction.PLAY_PAUSE)
                                        .getOrElse { it.message }
                                    auditEntries = NousDeepControlGuard.loadAuditLog(context)
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) { Text("Play/Pause", color = Cyan, fontSize = 11.sp) }
                            OutlinedButton(
                                onClick = {
                                    mediaFeedback = NousMediaControlHelper.dispatchMediaAction(context, MediaControlAction.NEXT)
                                        .getOrElse { it.message }
                                    auditEntries = NousDeepControlGuard.loadAuditLog(context)
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) { Text("Next", color = Cyan, fontSize = 11.sp) }
                        }
                        mediaFeedback?.let { fb ->
                            Text(fb, color = Violet, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))

                    // 3. Scheduled Cron Heartbeat (WorkManager)
                    Text("3. Scheduled Background Heartbeat (Cron)", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Enable Periodic Heartbeat Worker", color = OnInk, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = policy.scheduledHeartbeatEnabled,
                            onCheckedChange = { checked ->
                                val updated = policy.copy(scheduledHeartbeatEnabled = checked)
                                NousDeepControlGuard.savePolicy(context, updated)
                                NousHeartbeatWorker.syncSchedule(context, updated)
                                NousDeepControlGuard.recordAudit(context, "HEARTBEAT_OPT_IN", "Cron Worker (${updated.heartbeatIntervalMinutes}m)", if (checked) "ENABLED" else "LOCKED_OFF")
                                policy = updated
                                auditEntries = NousDeepControlGuard.loadAuditLog(context)
                            }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(15, 60, 240).forEach { intervalMins ->
                            val selected = policy.heartbeatIntervalMinutes == intervalMins
                            OutlinedButton(
                                onClick = {
                                    val updated = policy.copy(heartbeatIntervalMinutes = intervalMins)
                                    NousDeepControlGuard.savePolicy(context, updated)
                                    NousHeartbeatWorker.syncSchedule(context, updated)
                                    policy = updated
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) {
                                Text(
                                    text = if (intervalMins < 60) "${intervalMins}m" else "${intervalMins / 60}h",
                                    color = if (selected) Violet else Cyan,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Text(
                        "Quick-start presets (one tap fills & enables hands-off check-ins):",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                scheduleRuleName = "Morning Brief"
                                scheduleRulePrompt = "Give me a quick morning summary of priorities, alerts, and today's top tasks."
                                val updated = policy.copy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 240)
                                NousDeepControlGuard.savePolicy(context, updated)
                                NousHeartbeatWorker.syncSchedule(context, updated)
                                NousTriggerEngine.addRule(
                                    context = context,
                                    name = scheduleRuleName,
                                    triggerType = "schedule",
                                    matchPattern = "cron",
                                    promptOrReplyTemplate = scheduleRulePrompt,
                                    autoExecute = false
                                )
                                policy = updated
                                statusMsg = "Hands-off Morning Brief enabled every 4h."
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("Morning Brief", color = Cyan, fontSize = 10.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                scheduleRuleName = "Alert Watch"
                                scheduleRulePrompt = "Check recent notifications and flag anything needing my attention."
                                val updated = policy.copy(scheduledHeartbeatEnabled = true, heartbeatIntervalMinutes = 60)
                                NousDeepControlGuard.savePolicy(context, updated)
                                NousHeartbeatWorker.syncSchedule(context, updated)
                                NousTriggerEngine.addRule(
                                    context = context,
                                    name = scheduleRuleName,
                                    triggerType = "schedule",
                                    matchPattern = "cron",
                                    promptOrReplyTemplate = scheduleRulePrompt,
                                    autoExecute = false
                                )
                                policy = updated
                                statusMsg = "Hands-off Alert Watch enabled every 1h."
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("Alert Watch", color = Cyan, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                    statusMsg?.let { msg ->
                        Text(msg, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedTextField(
                        value = scheduleRuleName,
                        onValueChange = { scheduleRuleName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Schedule task name (optional — defaults to Morning Brief)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = scheduleRulePrompt,
                        onValueChange = { scheduleRulePrompt = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Check-in prompt (optional)", fontSize = 11.sp) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                run {
                                    val resolvedTaskName = scheduleRuleName.ifBlank { "Morning Brief" }
                                    val resolvedPrompt = scheduleRulePrompt.ifBlank { "Summarize recent alerts and tasks." }
                                    NousTriggerEngine.addRule(
                                        context = context,
                                        name = resolvedTaskName,
                                        triggerType = "schedule",
                                        matchPattern = "cron",
                                        promptOrReplyTemplate = resolvedPrompt,
                                        autoExecute = false
                                    )
                                    statusMsg = "Saved '$resolvedTaskName' check-in rule." 
                                    scheduleRuleName = ""
                                    scheduleRulePrompt = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Add Cron Rule", fontSize = 11.sp) }
                        OutlinedButton(
                            onClick = {
                                NousHeartbeatWorker.runImmediateCheck(context)
                                pendingTriggerActions = NousTriggerEngine.loadPendingActions(context)
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Run Now", color = Cyan, fontSize = 11.sp) }
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))

                    // 4. Default Digital Assistant Role (`ACTION_ASSIST`)
                    Text("4. Default Digital Assistant Role", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val assistantRoleStatus = NousAssistantRoleController.status(context)
                    Text(
                        text = when (assistantRoleStatus) {
                            NousAssistantRoleStatus.SELECTED -> "Android assistant role: NOUS is selected."
                            NousAssistantRoleStatus.AVAILABLE_NOT_SELECTED -> "Android assistant role: available; owner selection required."
                            NousAssistantRoleStatus.ROLE_UNAVAILABLE -> "Android assistant role is unavailable on this device."
                            NousAssistantRoleStatus.UNSUPPORTED_ANDROID_VERSION -> "Android assistant role request requires Android 10 or newer."
                        },
                        color = if (assistantRoleStatus == NousAssistantRoleStatus.SELECTED) Cyan else Muted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Use the Android assistant shortcut (power button / corner gesture where supported). This lightweight mode does not run an always-on microphone or hotword listener; voice capture starts only when you explicitly use voice.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    OutlinedButton(
                        onClick = {
                            val roleIntent = NousAssistantRoleController.createOwnerRequestIntent(context)
                            if (roleIntent != null) {
                                context.startActivity(roleIntent)
                            } else {
                                runCatching {
                                    context.startActivity(
                                        Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }.onFailure {
                                    DeviceCapabilities.openSystemSettings(context, android.provider.Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (assistantRoleStatus == NousAssistantRoleStatus.SELECTED)
                                "Manage Default Assistant" else "Set NOUS as Default Assistant",
                            color = Cyan,
                            fontSize = 11.sp
                        )
                    }

                    // 5. Recent Security Audit Log
                    if (auditEntries.isNotEmpty()) {
                        HorizontalDivider(color = Muted.copy(alpha = 0.25f))
                        Text("Recent Control Audit Log (${auditEntries.size}):", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        auditEntries.take(6).forEach { entry ->
                            Text(
                                text = "• [${entry.capability}] ${entry.target} -> ${entry.status}",
                                color = OnInk,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDeepControlDialog = false }) {
                    Text("Close", color = Cyan)
                }
            }
        )
    }

    if (showTriggerManagerDialog) {
        var rulesList by remember { mutableStateOf(NousTriggerEngine.loadRules(context)) }
        var newRuleName by remember { mutableStateOf("") }
        var newRulePattern by remember { mutableStateOf("") }
        var newRuleReply by remember { mutableStateOf("") }
        val listenerReady = TextNotificationListenerService.isNotificationAccessEnabled(context)
        val recentCaptured = TextNotificationListenerService.recentAlerts(6)
        AlertDialog(
            onDismissRequest = { showTriggerManagerDialog = false },
            containerColor = Panel,
            title = { Text("Triggers & Inbox Watcher", color = OnInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (listenerReady) "Notification Access: ACTIVE" else "Notification Access: OFF",
                            color = if (listenerReady) Cyan else Color(0xFFFFB74D),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { TextNotificationListenerService.openNotificationAccessSettings(context) }) {
                            Text("System Settings", color = Cyan, fontSize = 11.sp)
                        }
                    }
                    OutlinedTextField(
                        value = newRuleName,
                        onValueChange = { newRuleName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Rule name (e.g., VIP Email Reply)") }
                    )
                    OutlinedTextField(
                        value = newRulePattern,
                        onValueChange = { newRulePattern = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Match sender or keyword") }
                    )
                    OutlinedTextField(
                        value = newRuleReply,
                        onValueChange = { newRuleReply = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Draft reply template") }
                    )
                    Button(
                        onClick = {
                            if (newRulePattern.isNotBlank() || newRuleName.isNotBlank()) {
                                NousTriggerEngine.addRule(
                                    context = context,
                                    name = newRuleName.ifBlank { "Inbox Rule" },
                                    triggerType = "notification",
                                    matchPattern = newRulePattern,
                                    promptOrReplyTemplate = newRuleReply.ifBlank { "Got your message, will follow up shortly." },
                                    autoExecute = false
                                )
                                rulesList = NousTriggerEngine.loadRules(context)
                                newRuleName = ""
                                newRulePattern = ""
                                newRuleReply = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Trigger Rule")
                    }
                    if (rulesList.isNotEmpty()) {
                        Text("Saved Rules (${rulesList.size}):", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        rulesList.forEach { rule ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(rule.name, color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${if (rule.enabled) "Active" else "Paused"} • Match: ${rule.matchPattern.ifBlank { "Any" }}",
                                        color = if (rule.enabled) Cyan else Muted,
                                        fontSize = 11.sp
                                    )
                                }
                                Switch(
                                    checked = rule.enabled,
                                    onCheckedChange = {
                                        rulesList = NousTriggerEngine.toggleRuleEnabled(context, rule.id)
                                    }
                                )
                                TextButton(onClick = {
                                    val updated = rulesList.filterNot { it.id == rule.id }
                                    NousTriggerEngine.saveRules(context, updated)
                                    rulesList = updated
                                }) {
                                    Text("Remove", color = Color(0xFFFF8A80), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Text("Recent Captured Alerts (${recentCaptured.size}):", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (recentCaptured.isEmpty()) {
                        Text("No recent email or messaging notifications captured yet.", color = Muted, fontSize = 11.sp)
                    } else {
                        recentCaptured.forEach { alert ->
                            Text("• ${alert.sender}: ${alert.message}", color = OnInk, fontSize = 11.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTriggerManagerDialog = false }) {
                    Text("Close", color = Cyan)
                }
            }
        )
    }

    if (showSkillPackDialog) {
        var skillPacks by remember { mutableStateOf(NousSkillPackEngine.loadPacks(context)) }
        var connectors by remember { mutableStateOf(NousSkillPackEngine.loadConnectors(context)) }
        var playbooks by remember { mutableStateOf(NousSkillPackEngine.loadPlaybooks(context)) }
        var newPackName by remember { mutableStateOf("") }
        var newPackSlash by remember { mutableStateOf("") }
        var newPackInstruction by remember { mutableStateOf("") }
        var newConnName by remember { mutableStateOf("") }
        var newConnUrl by remember { mutableStateOf("") }
        var newConnMethod by remember { mutableStateOf("MCP_JSONRPC") }
        var newConnPostSchema by remember { mutableStateOf("JSON_ACTION") }
        var newConnTool by remember { mutableStateOf("") }
        var newConnToken by remember { mutableStateOf("") }
        var newConnReadOnly by remember { mutableStateOf(true) }
        var newPbName by remember { mutableStateOf("") }
        var newPbPkg by remember { mutableStateOf("") }
        var newPbSteps by remember { mutableStateOf("") }
        var packStatusMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showSkillPackDialog = false },
            containerColor = Panel,
            title = {
                Text("Skill Packs, MCP Connectors & Playbooks", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Hands-off mode: pick a preset or type /android-fix, /docs, or /clip in Chat. No manual config required.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    OutlinedButton(
                        onClick = {
                            val recommendedIds = setOf("builtin_android_debug", "builtin_docs_lookup", "builtin_stream_clip")
                            val updated = skillPacks.map { p ->
                                if (p.id in recommendedIds) p.copy(enabled = true) else p
                            }
                            NousSkillPackEngine.savePacks(context, updated)
                            skillPacks = updated
                            packStatusMsg = "Enabled /android-fix, /docs & /clip packs."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("1-Tap Enable Core Packs (/android-fix, /docs, /clip)", color = Cyan, fontSize = 11.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val added = NousSkillPackEngine.installPresetPacks(context)
                                skillPacks = NousSkillPackEngine.loadPacks(context)
                                packStatusMsg = if (added > 0) {
                                    "Installed $added preset packs (/research, /brief, /audit)."
                                } else {
                                    "All preset packs (/research, /brief, /audit) already installed."
                                }
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("+ Install Presets", color = Violet, fontSize = 11.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val exported = NousSkillPackEngine.exportSkillPacksJson(context)
                                copyText(exported)
                                packStatusMsg = "Copied ${skillPacks.size} skill packs JSON to clipboard."
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Export JSON", color = Cyan, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    packStatusMsg?.let { msg ->
                        Text(msg, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }

                    val penpotStore = remember { PenpotOAuthEncryptedStore(context) }
                    val canAccessPenpot = ownerDataGate.canAccessOwnerData()
                    if (canAccessPenpot) {
                        oauthStatusBanner?.let { status ->
                            Text(status, color = Cyan, fontSize = 11.sp)
                        }
                    }
                    Text(
                        if (!canAccessPenpot) "Unlock owner mode to manage Penpot authorization."
                        else if (penpotStore.hasStoredToken()) "Penpot account authorization: saved securely"
                        else "Penpot account authorization: not connected",
                        color = if (canAccessPenpot && penpotStore.hasStoredToken()) Cyan else Muted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedButton(
                        onClick = {
                            if (!ownerDataGate.canAccessOwnerData()) {
                                packStatusMsg = "Unlock owner mode before connecting a personal Penpot account."
                            } else {
                                packStatusMsg = "Discovering Penpot OAuth capabilities…"
                                scope.launch {
                                    runCatching {
                                        val discovery = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                            McpOAuthMetadataDiscovery().discover(
                                                PenpotOAuthClientMetadata.RESOURCE,
                                                PenpotOAuthClientMetadata.RESOURCE_METADATA_URL
                                            )
                                        }
                                        val prepared = PenpotOAuthFlowBuilder.prepare(discovery)
                                        penpotStore.savePending(prepared.pending)
                                        ProviderAccountLinker.launchCustomTab(context, Uri.parse(prepared.authorizationUrl))
                                    }.onSuccess {
                                        packStatusMsg = "Penpot sign-in opened. Review the NOUS client and approve only if you want to authorize this app."
                                    }.onFailure { err ->
                                        packStatusMsg = err.message ?: "Could not start Penpot sign-in."
                                    }
                                }
                            }
                        },
                        enabled = canAccessPenpot,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (canAccessPenpot && penpotStore.hasStoredToken()) "Reconnect Penpot" else "Connect Penpot (OAuth)", color = Cyan, fontSize = 11.sp)
                    }
                    if (canAccessPenpot && penpotStore.hasStoredToken()) {
                        OutlinedButton(
                            onClick = { showPenpotKeyCopyDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy MCP key for read-only plugin", color = Cyan, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                penpotStore.clearToken()
                                packStatusMsg = "Local Penpot token removed from NOUS secure storage. Revoke the authorization separately in Penpot if needed."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Remove local Penpot token", color = Color(0xFFFF8A80), fontSize = 11.sp)
                        }
                    }
                    if (canAccessPenpot) {
                        OutlinedButton(
                            onClick = {
                                copyText(PenpotOAuthClientMetadata.PLUGIN_MANIFEST_URL)
                                packStatusMsg = "Copied the NOUS Penpot Read-Only Bridge manifest URL."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Copy read-only plugin install URL", color = Cyan, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                if (!ownerDataGate.canAccessOwnerData()) {
                                    packStatusMsg = "Unlock owner mode before checking Penpot bridge availability."
                                } else {
                                    penpotBridgeCheckLoading = true
                                    scope.launch {
                                        val checked = PenpotBridgeManifestChecker.check()
                                        if (ownerDataGate.canAccessOwnerData()) {
                                            penpotBridgeCheckResult = checked
                                            packStatusMsg = checked.message
                                        }
                                        penpotBridgeCheckLoading = false
                                    }
                                }
                            },
                            enabled = canAccessPenpot && !penpotBridgeCheckLoading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (penpotBridgeCheckLoading) "Checking bridge availability…" else "Check plugin install readiness",
                                color = Cyan,
                                fontSize = 11.sp
                            )
                        }
                        penpotBridgeCheckResult?.let { checked ->
                            Text(
                                "Bridge status: " + checked.state.name,
                                color = if (checked.state == PenpotBridgeManifestChecker.State.AVAILABLE) Cyan else Color(0xFFFFB86B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(checked.message, color = Muted, fontSize = 10.sp)
                        }
                    }
                    Text(
                        "Optional standalone bridge: install from the copied pinned raw-GitHub manifest URL. If the readiness check reports AVAILABLE, the manifest and assets have browser CORS access; GitHub Pages is not required. If it reports CORS_BLOCKED, stop and update the approved static-host pin before installing. Paste the MCP key only into this read-only plugin, then keep its UI and Penpot tab open.",
                        color = Muted,
                        fontSize = 10.sp
                    )

                    Text(
                        "Security: use the NOUS Read-Only Bridge only. Penpot's official integrated MCP plugin requests global project/team management and delete permissions in addition to write access.",
                        color = Color(0xFFFFB86B),
                        fontSize = 10.sp
                    )
                    if (showPenpotKeyCopyDialog) {
                        AlertDialog(
                            onDismissRequest = { showPenpotKeyCopyDialog = false },
                            title = { Text("Copy Penpot MCP key?") },
                            text = {
                                Text(
                                    "This copies the encrypted-stored Penpot bearer key to Android's clipboard so you can paste it into the NOUS Read-Only Bridge. The key is not shown or logged. NOUS marks it sensitive on supported Android versions and attempts to clear it after 60 seconds. Anyone with clipboard access could read it while present. Do not paste it into chat or the official integrated plugin."
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showPenpotKeyCopyDialog = false
                                    if (!ownerDataGate.canAccessOwnerData()) {
                                        packStatusMsg = "Owner access closed; the Penpot key was not copied."
                                    } else {
                                        val token = penpotStore.loadToken(
                                            PenpotOAuthClientMetadata.ISSUER,
                                            PenpotOAuthClientMetadata.RESOURCE
                                        )?.accessToken
                                        if (token.isNullOrBlank()) {
                                            packStatusMsg = "No valid Penpot key is available. Reconnect Penpot first."
                                        } else if (!ownerDataGate.canAccessOwnerData()) {
                                            packStatusMsg = "Owner access closed; the Penpot key was not copied."
                                        } else if (PenpotMcpClipboard.copy(context, token)) {
                                            packStatusMsg = "Penpot MCP key copied. Paste it into the NOUS Read-Only Bridge within 60 seconds."
                                        } else {
                                            packStatusMsg = "Clipboard unavailable; the Penpot key was not copied."
                                        }
                                    }
                                }) {
                                    Text("Copy key")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showPenpotKeyCopyDialog = false }) {
                                    Text("Cancel")
                                }
                            }
                        )
                    }
                    Text("Penpot design tabs", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Open a Penpot tab, choose its MCP menu, and copy the session ID. Paste it here. NOUS verifies that exact tab, then waits for your separate selection—even if it is the only tab.",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    var penpotSessionIdInput by remember { mutableStateOf("") }
                    var penpotSessions by remember { mutableStateOf(PenpotSessionRegistry.snapshot()) }
                    var selectedPenpotSessionId by remember { mutableStateOf(PenpotSessionRegistry.selectedSessionId()) }
                    LaunchedEffect(canAccessPenpot) {
                        if (!canAccessPenpot) {
                            PenpotSessionRegistry.clear()
                            penpotSessions = emptyList()
                            selectedPenpotSessionId = null
                            penpotSessionIdInput = ""
                        }
                    }
                    OutlinedTextField(
                        value = penpotSessionIdInput,
                        onValueChange = { penpotSessionIdInput = it.trim().take(PenpotSessionRegistry.MAX_SESSION_ID_LENGTH) },
                        label = { Text("Penpot MCP session ID") },
                        placeholder = { Text("o37vgcqsvt") },
                        singleLine = true,
                        enabled = canAccessPenpot && penpotStore.hasStoredToken(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = {
                            if (!canAccessPenpot) {
                                packStatusMsg = "Unlock owner mode before managing Penpot tabs."
                            } else {
                                packStatusMsg = "Verifying the exact Penpot tab with a read-only metadata probe…"
                                scope.launch {
                                    runCatching {
                                        check(ownerDataGate.canAccessOwnerData()) {
                                            "Unlock NOUS owner mode before reading the saved Penpot token."
                                        }
                                        val token = penpotStore.loadToken(
                                            PenpotOAuthClientMetadata.ISSUER,
                                            PenpotOAuthClientMetadata.RESOURCE
                                        ) ?: error("Authorize Penpot first.")
                                        val verified = McpSdkConnectorClient().verifyPenpotSession(
                                            ownerDataGate,
                                            token.accessToken,
                                            penpotSessionIdInput.trim()
                                        )
                                        check(ownerDataGate.canAccessOwnerData()) {
                                            "Owner access closed before the Penpot tab could be added."
                                        }
                                        check(PenpotSessionRegistry.observeVerifiedSession(verified, System.currentTimeMillis())) {
                                            "NOUS already holds the maximum number of verified Penpot tabs. Remove one before adding another."
                                        }
                                        penpotSessions = PenpotSessionRegistry.snapshot()
                                        selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                        penpotSessionIdInput = ""
                                        verified
                                    }.onSuccess { verified ->
                                        packStatusMsg = if (verified.workspaceState == "ready") {
                                            "Verified: " + (verified.fileName ?: "Penpot design tab") + ". Tap Select below; NOUS has not selected it automatically."
                                        } else {
                                            "Penpot tab verified, but no ready file is open. Open a file in that tab and verify its session ID again."
                                        }
                                    }.onFailure { err ->
                                        packStatusMsg = err.message ?: "Could not verify that Penpot tab."
                                    }
                                }
                            }
                        },
                        enabled = canAccessPenpot && penpotStore.hasStoredToken() &&
                            penpotSessionIdInput.length == PenpotSessionRegistry.MAX_SESSION_ID_LENGTH,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Verify & add Penpot tab", color = Cyan, fontSize = 11.sp)
                    }
                    if (!canAccessPenpot) {
                        Text("Unlock owner mode to view or manage verified Penpot tabs.", color = Muted, fontSize = 10.sp)
                    } else if (penpotSessions.isEmpty()) {
                        Text("No Penpot tabs have been verified in this NOUS session.", color = Muted, fontSize = 10.sp)
                    } else {
                        penpotSessions.forEach { session ->
                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text(session.label + " • " + session.status.name, color = if (session.status == PenpotSessionRegistry.Status.ACTIVE) Cyan else Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "Session: " + session.sessionId + " • File: " + (session.fileId ?: "none") + " • Workspace: " + session.workspaceState.name.lowercase(),
                                    color = Muted,
                                    fontSize = 9.sp
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val selected = PenpotSessionRegistry.selectSession(session.sessionId)
                                            selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                            packStatusMsg = if (selected) {
                                                "Owner selected " + session.label + ". Future design operations must use this exact tab; no fallback is allowed."
                                            } else {
                                                "This tab is not ready. Open a Penpot file and verify it again."
                                            }
                                        },
                                        enabled = canAccessPenpot && session.status == PenpotSessionRegistry.Status.ACTIVE
                                    ) {
                                        Text(if (selectedPenpotSessionId == session.sessionId) "Selected" else "Select", fontSize = 10.sp)
                                    }
                                    TextButton(
                                        onClick = {
                                            PenpotSessionRegistry.disconnectSession(session.sessionId)
                                            penpotSessions = PenpotSessionRegistry.snapshot()
                                            selectedPenpotSessionId = PenpotSessionRegistry.selectedSessionId()
                                            packStatusMsg = "Removed this tab from the NOUS in-memory session registry."
                                        },
                                        enabled = canAccessPenpot
                                    ) {
                                        Text("Remove", color = Color(0xFFFF8A80), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    Text("1. Workflow & Skill Packs (${skillPacks.size})", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    skillPacks.forEach { pack ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${pack.name} (${pack.slashCommand})", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text(pack.description, color = Muted, fontSize = 10.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        showSkillPackDialog = false
                                        navigateToTab("Chat")
                                        draft = "${pack.slashCommand} "
                                        runCatching { composerFocusRequester.requestFocus() }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Use", color = Violet, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = pack.enabled,
                                    onCheckedChange = { checked ->
                                        skillPacks = NousSkillPackEngine.togglePackEnabled(context, pack.id, checked)
                                    }
                                )
                                if (!pack.isBuiltIn) {
                                    TextButton(
                                        onClick = { skillPacks = NousSkillPackEngine.removePack(context, pack.id) },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text("×", color = Color(0xFFFF8A80), fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newPackName,
                        onValueChange = { newPackName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("New pack name (e.g. Scrap Pricing Check)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newPackSlash,
                        onValueChange = { newPackSlash = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Slash command (e.g. /scrap)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newPackInstruction,
                        onValueChange = { newPackInstruction = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Pack system instruction", fontSize = 11.sp) }
                    )
                    Button(
                        onClick = {
                            if (newPackName.isNotBlank() && newPackInstruction.isNotBlank()) {
                                skillPacks = NousSkillPackEngine.addCustomPack(
                                    context = context,
                                    name = newPackName,
                                    slashCommand = newPackSlash.ifBlank { "/custom" },
                                    description = "Custom workflow pack",
                                    systemInstruction = newPackInstruction
                                )
                                newPackName = ""
                                newPackSlash = ""
                                newPackInstruction = ""
                                packStatusMsg = "Saved & enabled custom skill pack."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Custom Skill Pack", fontSize = 11.sp)
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))
                    Text("2. Remote MCP & REST Connectors (${connectors.size})", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    connectors.forEach { conn ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                val modeTag = if (conn.readOnly) "Read-Only" else "Approval-Gated • ${conn.method}${if (conn.method == "POST") " (${conn.postSchema})" else ""}"
                                Text("${conn.name} [$modeTag]", color = OnInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(conn.endpointUrl, color = Muted, fontSize = 10.sp)
                            }
                            if (conn.id != "builtin_context7_mcp") {
                                TextButton(onClick = { connectors = NousSkillPackEngine.removeConnector(context, conn.id) }) {
                                    Text("Remove", color = Color(0xFFFF8A80), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newConnName,
                        onValueChange = { newConnName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Connector name (e.g. Personal Webhook)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newConnUrl,
                        onValueChange = { newConnUrl = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("HTTPS MCP / REST URL", fontSize = 11.sp) }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("MCP_JSONRPC" to "MCP RPC", "GET" to "GET", "POST" to "POST").forEach { (mKey, mLabel) ->
                            FilterChip(
                                selected = newConnMethod == mKey,
                                onClick = {
                                    newConnMethod = mKey
                                    if (mKey == "POST") newConnReadOnly = false
                                },
                                modifier = Modifier.weight(1f),
                                label = {
                                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text(mLabel, fontSize = 10.sp, maxLines = 1, softWrap = false)
                                    }
                                }
                            )
                        }
                    }
                    if (newConnMethod == "POST") {
                        Text("POST Payload Schema", color = Muted, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(
                                "JSON_ACTION" to "JSON Action",
                                "WEBHOOK_TEXT" to "Webhook",
                                "SLACK_DISCORD_TEXT" to "Chat Hook"
                            ).forEach { (sKey, sLabel) ->
                                FilterChip(
                                    selected = newConnPostSchema == sKey,
                                    onClick = { newConnPostSchema = sKey },
                                    modifier = Modifier.weight(1f),
                                    label = {
                                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                            Text(sLabel, fontSize = 10.sp, maxLines = 1, softWrap = false)
                                        }
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = newConnTool,
                        onValueChange = { newConnTool = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (newConnMethod == "POST") "Operation name (optional)" else "MCP tool name (optional)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newConnToken,
                        onValueChange = { newConnToken = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Bearer token (stored in SecureKeyVault)", fontSize = 11.sp) }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Read-Only (off = require approval before call)", color = OnInk, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Switch(
                            checked = newConnReadOnly,
                            onCheckedChange = { checked ->
                                newConnReadOnly = checked
                                if (checked && newConnMethod == "POST") newConnMethod = "MCP_JSONRPC"
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                connectors = NousSkillPackEngine.addConnector(
                                    context = context,
                                    name = newConnName,
                                    endpointUrl = newConnUrl,
                                    method = newConnMethod,
                                    toolName = newConnTool,
                                    readOnly = newConnReadOnly,
                                    bearerToken = newConnToken,
                                    postSchema = newConnPostSchema
                                )
                                newConnName = ""
                                newConnUrl = ""
                                newConnTool = ""
                                newConnToken = ""
                                packStatusMsg = "Connector saved securely."
                            }.onFailure { err ->
                                packStatusMsg = err.message ?: "Invalid connector settings."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Remote Connector", color = Cyan, fontSize = 11.sp)
                    }

                    HorizontalDivider(color = Muted.copy(alpha = 0.25f))
                    Text("3. Bounded Multi-Step UI Playbooks (${playbooks.size})", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    playbooks.forEach { pb ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(pb.name, color = OnInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Text(pb.steps.joinToString(" -> "), color = Muted, fontSize = 10.sp)
                            }
                            TextButton(onClick = {
                                NousSkillPackEngine.queuePlaybookForApproval(context, pb)
                                pendingTriggerActions = NousTriggerEngine.loadPendingActions(context)
                                packStatusMsg = "Queued '${pb.name}' in Chat banner for Confirm & Execute."
                            }) {
                                Text("Queue", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                newPbName = "Quick Scroll Down"
                                newPbSteps = "SCROLL_FORWARD -> SCROLL_FORWARD -> SCROLL_FORWARD"
                                packStatusMsg = "Filled Quick Scroll preset — tap Save UI Playbook."
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("Preset: Scroll", color = Cyan, fontSize = 10.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                newPbName = "Tap Search Box"
                                newPbSteps = "CLICK:Search"
                                packStatusMsg = "Filled Tap Search preset — tap Save UI Playbook."
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text("Preset: Tap Search", color = Cyan, fontSize = 10.sp, maxLines = 1)
                        }
                    }
                    OutlinedTextField(
                        value = newPbName,
                        onValueChange = { newPbName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Playbook name (optional)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newPbPkg,
                        onValueChange = { newPbPkg = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Target app package (optional)", fontSize = 11.sp) }
                    )
                    OutlinedTextField(
                        value = newPbSteps,
                        onValueChange = { newPbSteps = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Action sequence (optional — defaults to 2x scroll)", fontSize = 11.sp) }
                    )
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                val resolvedName = newPbName.ifBlank { "Quick Screen Action" }
                                val resolvedSteps = newPbSteps.ifBlank { "SCROLL_FORWARD -> SCROLL_FORWARD" }
                                playbooks = NousSkillPackEngine.addPlaybook(context, resolvedName, newPbPkg, resolvedSteps)
                                newPbName = ""
                                newPbPkg = ""
                                newPbSteps = ""
                                packStatusMsg = "Saved UI playbook '$resolvedName'."
                            }.onFailure { err ->
                                packStatusMsg = err.message ?: "Invalid playbook steps."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save UI Playbook", color = Cyan, fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSkillPackDialog = false }) {
                    Text("Close", color = Cyan)
                }
            }
        )
    }
exportTarget?.let { (chatTitle, chatMessages) ->
        var selectedFormat by remember(chatTitle) { mutableStateOf(ExportFormat.MARKDOWN) }
        AlertDialog(
            onDismissRequest = { exportTarget = null },
            containerColor = Panel,
            title = { Text("Export conversation", color = OnInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Choose a format for \"$chatTitle\" (${chatMessages.size} messages):", color = Muted, fontSize = 14.sp)
                    ExportFormat.entries.forEach { fmt ->
                        FilterChip(
                            selected = selectedFormat == fmt,
                            onClick = { selectedFormat = fmt },
                            label = { Text(fmt.label, fontSize = 13.sp) }
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        val exported = ConversationExporter.formatConversation(chatTitle, chatMessages, selectedFormat)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, chatTitle)
                            putExtra(Intent.EXTRA_TEXT, exported)
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share conversation")) }
                        exportTarget = null
                    }) { Text("Share", color = Cyan) }
                    Button(onClick = {
                        val exported = ConversationExporter.formatConversation(chatTitle, chatMessages, selectedFormat)
                        pendingExportContent = exported
                        pendingExportMime = selectedFormat.mimeType
                        val fileName = ConversationExporter.suggestedFileName(chatTitle, selectedFormat)
                        exportTarget = null
                        runCatching { exportFileLauncher.launch(fileName) }
                            .onFailure { error = "Could not open file saver." }
                    }) { Text("Save file") }
                }
            },
            dismissButton = {
                TextButton(onClick = { exportTarget = null }) { Text("Cancel", color = Muted) }
            }
        )
    }

    if (showSettings) {
        val currentSpec = ProviderCatalog.byId(selectedProvider)
        val currentModel = providerModels[currentSpec.id].orEmpty().ifBlank { currentSpec.defaultModel }
        val currentKey = providerKeys[currentSpec.id].orEmpty()
        val settingsSectionState = remember { mutableStateOf(0) }
        var settingsSection by settingsSectionState
        val showSetupGuideState = remember(currentSpec.id) { mutableStateOf(false) }
        var showSetupGuide by showSetupGuideState
        val providerKeysWithFactoryDraft = {
            CredentialDraftMergePolicy.includePendingFactoryTokenDraft(
                currentProviderKeys = providerKeys,
                verifiedProviderKeys = verifiedProviderKeysSnapshot.value,
                factoryTokenDraft = ghFactoryToken
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Ink
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                val chosenProviderId = ProviderCatalog.byId(selectedProvider).id
                                selectedProvider = chosenProviderId
                                val keysToSave = providerKeysWithFactoryDraft()
                                val settingsSaved = onSaveSettings(
                                    chosenProviderId,
                                    keysToSave,
                                    linkedAccounts,
                                    providerModels,
                                    customEndpointUrl,
                                    upgradeServiceUrl,
                                    instructions,
                                    webSearch,
                                    freeOnlyMode,
                                    automaticFallback,
                                    allowPaidApi,
                                    fallbackOrder,
                                    false,
                                    true,
                                    publishCommittedProviderKeys,
                                    publishCommittedLinkedAccounts
                                )
                                if (settingsSaved) {
                                    providerKeys = keysToSave
                                    ghFactoryToken = keysToSave["github_factory"].orEmpty()
                                    verifiedProviderKeysSnapshot.value = keysToSave.toMap()
                                    verifiedLinkedAccountsSnapshot.value = linkedAccounts.toMap()
                                    showSettings = false
                                    if (selectedTab == "Settings") {
                                        selectedTab = if (tabHistory.isNotEmpty()) tabHistory.removeAt(tabHistory.lastIndex) else "Chat"
                                    }
                                } else {
                                    android.widget.Toast.makeText(context, "Settings were not fully saved. Resolve the credential-vault warning and retry.", android.widget.Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            NousVectorIcon(icon = NousExtraIcon.BACK, tint = NousPalette.PearlSilver, size = 18.dp)
                        }
                        Text("Settings", color = OnInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    NousChamferButton(
                        label = "Save & Exit",
                        onClick = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            val chosenProviderId = ProviderCatalog.byId(selectedProvider).id
                            selectedProvider = chosenProviderId
                            val keysToSave = providerKeysWithFactoryDraft()
                            val settingsSaved = onSaveSettings(
                                chosenProviderId,
                                keysToSave,
                                linkedAccounts,
                                providerModels,
                                customEndpointUrl,
                                upgradeServiceUrl,
                                instructions,
                                webSearch,
                                freeOnlyMode,
                                automaticFallback,
                                allowPaidApi,
                                fallbackOrder,
                                false,
                                true,
                                publishCommittedProviderKeys,
                                publishCommittedLinkedAccounts
                            )
                            if (settingsSaved) {
                                providerKeys = keysToSave
                                ghFactoryToken = keysToSave["github_factory"].orEmpty()
                                verifiedProviderKeysSnapshot.value = keysToSave.toMap()
                                verifiedLinkedAccountsSnapshot.value = linkedAccounts.toMap()
                                android.widget.Toast.makeText(
                                    context,
                                    "Saved · Provider: ${ProviderCatalog.byId(chosenProviderId).displayName}",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                                showSettings = false
                            } else {
                                android.widget.Toast.makeText(context, "Some settings were not saved. Your credential drafts remain available; resolve the vault warning and retry.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        accent = Cyan,
                        compact = true
                    )
                }
                if (!isCredentialVaultHealthy()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Saved credentials could not be read. Existing data is protected; credential writes are disabled until a secure reload succeeds.",
                            color = Muted,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                try {
                                    val reloaded = onReloadCredentialVault()
                                    // Keep the separate App Factory field draft when it differs from
                                    // the last authenticated provider snapshot. A failed save can leave
                                    // that explicit edit outside providerKeys.
                                    val factoryTokenDraftWasEdited =
                                        ghFactoryToken != verifiedProviderKeysSnapshot.value["github_factory"].orEmpty()
                                    // Publish each independently authenticated domain even if the other
                                    // domain remains unreadable. A global health gate here would discard
                                    // the successful map after its per-domain write barrier is cleared.
                                    val providerReadable = isProviderKeysVaultReadable()
                                    val linkedReadable = isLinkedAccountsVaultReadable()
                                    if (providerReadable) {
                                        val mergedProviderDraft = com.aetherai.app.data.CredentialDraftMergePolicy.merge(
                                            verifiedProviderKeysSnapshot.value,
                                            providerKeys,
                                            reloaded.first
                                        )
                                        verifiedProviderKeysSnapshot.value = reloaded.first.toMap()
                                        providerKeys = mergedProviderDraft
                                        if (!factoryTokenDraftWasEdited) {
                                            ghFactoryToken = providerKeys["github_factory"].orEmpty()
                                        }
                                    }
                                    if (linkedReadable) {
                                        val mergedLinkedDraft = com.aetherai.app.data.CredentialDraftMergePolicy.merge(
                                            verifiedLinkedAccountsSnapshot.value,
                                            linkedAccounts,
                                            reloaded.second
                                        )
                                        verifiedLinkedAccountsSnapshot.value = reloaded.second.toMap()
                                        linkedAccounts = mergedLinkedDraft
                                    }
                                    vaultStatusMsg = when {
                                        isCredentialVaultHealthy() ->
                                            "Credential vault recovered and authenticated. Recovered values are active; unsaved owner edits were preserved. Normal credential saves are enabled."
                                        providerReadable || linkedReadable ->
                                            "Part of the credential vault recovered. Verified values were restored; the unreadable domain remains protected and cannot be overwritten."
                                        else ->
                                            "Credential recovery is still incomplete. Existing encrypted data remains protected and credential writes stay disabled."
                                    }
                                } catch (error: Exception) {
                                    vaultStatusMsg = error.message
                                        ?: "Credential recovery is still incomplete. Drafts were preserved and credential writes remain disabled."
                                }
                            }
                        ) {
                            Text("Retry", fontSize = 12.sp)
                        }
                        if (!vaultStatusMsg.isNullOrBlank()) {
                            Text(
                                vaultStatusMsg.orEmpty(),
                                color = if (isCredentialVaultHealthy()) Cyan else Muted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Providers", "Behavior", "About").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = settingsSection == idx,
                            onClick = { settingsSection = idx },
                            modifier = Modifier.weight(1f),
                            label = {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = if (settingsSection == idx) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        )
                    }
                }
                HorizontalDivider(color = Color(0xFF202B43), modifier = Modifier.padding(top = 8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    when (settingsSection) {
                        0 -> {
                            ProviderSettingsSection(
                                bindings = ProviderSettingsBindings(
                                    context = context,
                                    prefs = prefs,
                                    scope = scope,
                                    providersMap = providersMap,
                                    selectedProvider = selectedProviderState,
                                    providerKeys = providerKeysState,
                                    linkedAccounts = linkedAccountsState,
                                    pendingOAuthSession = pendingOAuthSessionState,
                                    oauthStatusBanner = oauthStatusBannerState,
                                    providerModels = providerModelsState,
                                    customEndpointUrl = customEndpointUrlState,
                                    localModelPath = localModelPathState,
                                    localAcceleratorId = localAcceleratorIdState,
                                    importedLocalModels = importedLocalModelsState,
                                    localEngineStatus = localEngineStatusState,
                                    localFallbackEnabled = localFallbackEnabledState,
                                    showLocalAiAdvantagesDialog = showLocalAiAdvantagesDialogState,
                                    showLocalModelGuideDialog = showLocalModelGuideDialogState,
                                    showVaultBackupDialog = showVaultBackupDialogState,
                                    vaultPendingRestoreJson = vaultPendingRestoreJsonState,
                                    vaultStatusMsg = vaultStatusMsgState,
                                    showSetupGuide = showSetupGuideState,
                                    ownerAppLockEnabled = ownerAppLockEnabledState,
                                    appFunctionsEnabled = appFunctionsEnabledState,
                                    onOwnerAppLockChanged = { enabled ->
                                        ownerAppLockEnabled = enabled
                                        prefs.edit().putBoolean("owner_app_lock_enabled", enabled).apply()
                                        if (enabled) {
                                            com.aetherai.app.data.OwnerAccessController.clearSession(context)
                                            ownerDataGate.ownerUnlocked = false
                                            ownerUnlocked = false
                                        } else {
                                            com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                                            ownerDataGate.ownerUnlocked = true
                                            ownerDataGate.guestMode = false
                                            ownerUnlocked = true
                                            guestMode = false
                                        }
                                    },
                                    importLocalModel = { importLocalModelLauncher.launch(arrayOf("*/*")) },
                                    importVault = { importVaultLauncher.launch(arrayOf("application/json", "*/*")) }
                                )
                            )
                        }
                        1 -> {
                            BehaviorSettingsSection(
                                bindings = BehaviorSettingsBindings(
                                    context = context,
                                    prefs = prefs,
                                    scope = scope,
                                    settingsSection = settingsSectionState,
                                    accentColor = accentColorState,
                                    allowAdultContent = allowAdultContent,
                                    allowPaidApi = allowPaidApiState,
                                    assistantName = assistantNameState,
                                    assistantNameDraft = assistantNameDraftState,
                                    attitudeStyle = attitudeStyle,
                                    automaticFallback = automaticFallbackState,
                                    customBgHex = customBgHexState,
                                    customEndpointUrl = customEndpointUrl,
                                    customFontHex = customFontHexState,
                                    directCallNoConfirm = directCallNoConfirmState,
                                    fallbackOrder = fallbackOrderState,
                                    freeOnlyMode = freeOnlyModeState,
                                    instructions = instructionsState,
                                    linkedAccounts = linkedAccounts,
                                    localAutoSetupEnabled = localAutoSetupEnabledState,
                                    localEngineStatus = localEngineStatusState,
                                    localFallbackEnabled = localFallbackEnabledState,
                                    localModelPath = localModelPathState,
                                    importedLocalModels = importedLocalModelsState,
                                    memoryEnabled = memoryEnabledState,
                                    memoryFacts = memoryFactsState,
                                    memoryStorageNotice = memoryStorageNoticeState,
                                    newMemoryDraft = newMemoryDraftState,
                                    onAppearanceChanged = onAppearanceChanged,
                                    onAttitudeStyleChanged = onAttitudeStyleChanged,
                                    onPersonalityPresetChanged = onPersonalityPresetChanged,
                                    onResponseStyleChanged = onResponseStyleChanged,
                                    onToggleAdultContent = onToggleAdultContent,
                                    onToggleChatTips = onToggleChatTips,
                                    onToggleProactiveFollowUps = onToggleProactiveFollowUps,
                                    onVoiceStyleChanged = onVoiceStyleChanged,
                                    panelTransparencyPct = panelTransparencyPctState,
                                    pendingLocalImportUri = pendingLocalImportUriState,
                                    pendingLocalPreflight = pendingLocalPreflightState,
                                    personalityPreset = personalityPreset,
                                    proactiveFollowUps = proactiveFollowUps,
                                    providerKeys = providerKeys,
                                    providerModels = providerModels,
                                    refreshIntervalMin = refreshIntervalMinState,
                                    responseStyle = responseStyle,
                                    selectedProvider = selectedProviderState,
                                    showChatTips = showChatTips,
                                    showLocalAiAdvantagesDialog = showLocalAiAdvantagesDialogState,
                                    showLocalAiSetupPromptDialog = showLocalAiSetupPromptDialogState,
                                    showLocalModelGuideDialog = showLocalModelGuideDialogState,
                                    speak = { text -> speak(text) },
                                    textScale = textScaleState,
                                    themeMode = themeModeState,
                                    tts = tts,
                                    ttsReady = ttsReady,
                                    voiceProfileId = voiceProfileIdState,
                                    voiceStyle = voiceStyle,
                                    wakeWordEnabled = wakeWordEnabledState,
                                    webSearch = webSearchState,
                                    widgetBgAlpha = widgetBgAlphaState,
                                    widgetBgHex = widgetBgHexState,
                                    widgetFontHex = widgetFontHexState,
                                    widgetScalePct = widgetScalePctState,
                                    widgetSizePreset = widgetSizePresetState,
                                    importLocalModel = { importLocalModelLauncher.launch(arrayOf("*/*")) }
                                )
                            )
                        }
                        else -> {
                            val (verName, verCode) = remember { AppUpdateManager.getCurrentVersionInfo(context) }
                            val signingSha256 = remember { AppUpdateManager.getInstalledSigningSha256(context) }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Panel, RoundedCornerShape(16.dp))
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    NousLogoMark(size = 44.dp)
                                    Column(Modifier.weight(1f)) {
                                        Text("NOUS", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Text("Version $verName (Build $verCode)", color = Cyan, fontSize = 14.sp)
                                        Text("Package: ${context.packageName}", color = Muted, fontSize = 12.sp)
                                    }
                                }
                                HorizontalDivider(color = Color(0xFF202B43))
                                Text(
                                    "API keys are encrypted locally using Android Keystore and Google Tink AES256-GCM. Deep-control audit targets redact bearer tokens and secrets automatically.",
                                    color = Muted,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Ink, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Signing SHA-256: ${signingSha256.take(20)}…",
                                        color = Cyan,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { copyText(signingSha256) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        border = BorderStroke(1.dp, Cyan.copy(alpha = 0.45f))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy signing SHA-256",
                                            tint = Cyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copy", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                                    }
                                }
                                Button(
                                    onClick = { showUpdateChecker = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(vertical = 14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        NousCustomIcon(type = NousIconType.UPDATE, tint = Color.White, size = 20.dp)
                                        Text("Check for App Updates", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFirstLaunchKeyPrompt) {
        AlertDialog(
            onDismissRequest = {
                SecureKeyVault.setFirstLaunchRestorePromptDismissed(prefs, true)
                showFirstLaunchKeyPrompt = false
            },
            containerColor = Panel,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 24.dp)
                    Text("Set Up or Restore API Keys", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "No API keys are loaded in this install yet. Restore an existing NOUS System Backup file in one tap, or open Settings to add your Pollinations / Gemini / OpenAI keys.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Button(
                        onClick = {
                            SecureKeyVault.setFirstLaunchRestorePromptDismissed(prefs, true)
                            showFirstLaunchKeyPrompt = false
                            vaultStatusMsg = null
                            firstLaunchRestoreRequested = true
                            importVaultLauncher.launch(arrayOf("application/json", "*/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Restore System Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = {
                            SecureKeyVault.setFirstLaunchRestorePromptDismissed(prefs, true)
                            showFirstLaunchKeyPrompt = false
                            showSettings = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Enter New API Key in Settings", color = Cyan, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    SecureKeyVault.setFirstLaunchRestorePromptDismissed(prefs, true)
                    showFirstLaunchKeyPrompt = false
                }) { Text("Use Keyless Free Mode", color = Muted) }
            }
        )
    }

    if (showVaultBackupDialog) {
        AlertDialog(
            onDismissRequest = {
                markRestorePromptHandled()
                showVaultBackupDialog = false
                vaultPendingRestoreJson = null
            },
            containerColor = Panel,
            title = { Text("System Backup & Restore", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 17.sp) },
            text = {
                Column(modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Create one encrypted NOUS system backup (AES-256-GCM). It includes provider API keys, linked-account tokens, routing and app settings, conversations, saved chat previews, trigger rules, and pending trigger actions. Android permissions and downloaded local models must be restored separately; original full-resolution attachments not retained by chat history are excluded and listed in the manifest.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    OutlinedTextField(
                        value = vaultPassphrase,
                        onValueChange = { vaultPassphrase = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("System Backup Passphrase (20+ characters for new backups)") }
                    )
                    vaultStatusMsg?.let { msg ->
                        Text(msg, color = Cyan, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    val backupHistory = runCatching { JSONArray(prefs.getString("system_backup_history_json", "[]")) }.getOrElse { JSONArray() }
                    if (backupHistory.length() > 0) {
                        Text("Backup History", color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        for (i in maxOf(0, backupHistory.length() - 5) until backupHistory.length()) {
                            val entry = backupHistory.optJSONObject(i) ?: continue
                            val stamp = entry.optLong("createdAt")
                            val dateLabel = android.text.format.DateFormat.getDateFormat(context).format(java.util.Date(stamp)) + " " + android.text.format.DateFormat.getTimeFormat(context).format(java.util.Date(stamp))
                            val sizeKb = entry.optLong("sizeBytes") / 1024L
                            Text(dateLabel + " · v" + entry.optString("appVersion") + " · " + sizeKb + " KB · " + if (entry.optBoolean("verified")) "verified" else "unverified", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (vaultPassphrase.trim().length < 12) {
                                    vaultStatusMsg = "Use a passphrase of at least 12 characters first."
                                } else {
                                    exportVaultLauncher.launch("NOUS-System-Backup.json")
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Create Full System Backup", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                importVaultLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Restore System Backup", color = Cyan, fontSize = 12.sp)
                        }
                    }
                    if (vaultPendingRestoreJson != null) {
                        Text("Choose what to restore", color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreCredentialsSelected, onCheckedChange = { restoreCredentialsSelected = it })
                            Text("API keys, linked accounts & connector credentials", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreSettingsSelected, onCheckedChange = { restoreSettingsSelected = it })
                            Text("Routing, app and appearance settings", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreConversationsSelected, onCheckedChange = { restoreConversationsSelected = it })
                            Text("Conversation history and saved previews", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreAssistantDataSelected, onCheckedChange = { restoreAssistantDataSelected = it })
                            Text("Assistant memory, persona, skills and safety settings", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreTriggersSelected, onCheckedChange = { restoreTriggersSelected = it })
                            Text("Triggers and pending actions", color = Muted, fontSize = 12.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = restoreResearchWorkspaceSelected, onCheckedChange = {
                                restoreResearchWorkspaceSelected = it
                                if (!it) restoreResearchWorkspaceReplaceConfirmed = false
                            })
                            Text("Research Workspace (projects, tasks and evidence)", color = Muted, fontSize = 12.sp)
                        }
                        if (restoreResearchWorkspaceSelected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = restoreResearchWorkspaceReplaceConfirmed, onCheckedChange = {
                                    restoreResearchWorkspaceReplaceConfirmed = it
                                })
                                Text("Replace existing Research Workspace if it already contains records", color = Muted, fontSize = 11.sp)
                            }
                        }
                        Button(
                            onClick = {
                                var rollbackStorageSnapshot = runCatching {
                                    SecureKeyVault.captureSystemRestoreRollbackSnapshot(context, store)
                                }.getOrElse {
                                    vaultStatusMsg = "Restore was not started because a secure rollback journal could not be prepared: " + (it.message ?: "secure storage unavailable")
                                    return@Button
                                }
                                val rollbackUiSnapshot = VaultRestoreUiSnapshot(
                                    providerKeys, linkedAccounts, selectedProvider, providerModels,
                                    customEndpointUrl, upgradeServiceUrl, instructions, voiceStyle,
                                    attitudeStyle, personalityPreset, responseStyle, proactiveFollowUps,
                                    allowAdultContent, tipsEnabled, webSearch, freeOnlyMode, routingMode,
                                    automaticFallback, allowPaidApi, fallbackOrder, themeMode,
                                    textScale, accentColor
                                )
                                val providerReadFailureBeforeRestore = !isProviderKeysVaultReadable()
                                val linkedReadFailureBeforeRestore = !isLinkedAccountsVaultReadable()
                                var restoreMutationStarted = false
                                runCatching {
                                    val selectedRaw = vaultPendingRestoreJson.orEmpty()
                                    if (JSONObject(selectedRaw).optString("format") == "nous-workspace-bundle-v1") {
                                        val legacy = JSONObject(selectedRaw)
                                        if (!restoreConversationsSelected && !restoreTriggersSelected) throw IllegalArgumentException("Select conversations or triggers to restore from this legacy bundle.")
                                        restoreMutationStarted = true
                                        val legacyChatReport = if (restoreConversationsSelected) {
                                            SecureKeyVault.restoreAllConversationsDetailed(
                                                store,
                                                legacy.optJSONArray("conversations")?.toString().orEmpty()
                                            ) { importedId ->
                                                rollbackStorageSnapshot = SecureKeyVault.recordRestoreConversationIntent(
                                                    context, rollbackStorageSnapshot, importedId
                                                )
                                            }
                                        } else SecureKeyVault.ConversationRestoreReport(0, 0, 0, 0, 0)
                                        val legacyChats = legacyChatReport.imported
                                        val legacyWorkspace = JSONObject().put("triggerRules", legacy.optJSONArray("triggerRules") ?: JSONArray())
                                            .put("pendingTriggerActions", JSONArray())
                                        val legacyRules = SecureKeyVault.restoreWorkspaceData(context, legacyWorkspace.toString(), restoreTriggers = restoreTriggersSelected, restoreSettings = false, restoreAssistantData = false, restoreConnectorTokens = false).first
                                        chats = store.list()
                                        check(SecureKeyVault.markSystemRestoreCommitted(context)) { "Legacy restore could not be marked committed." }
                                        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
                                        vaultPendingRestoreJson = null
                                        vaultPassphrase = ""
                                        restoreCredentialsSelected = true
                                        restoreSettingsSelected = true
                                        restoreConversationsSelected = true
                                        restoreAssistantDataSelected = true
                                        restoreTriggersSelected = true
                                        restoreResearchWorkspaceSelected = true
                                        restoreResearchWorkspaceReplaceConfirmed = false
                                        vaultStatusMsg = "Legacy workspace bundle imported: " + legacyChats + " conversation(s), " + legacyRules + " trigger rule(s). This older format was not encrypted; new System Backups are encrypted."
                                        return@runCatching
                                    }
                                    if (!(restoreCredentialsSelected || restoreSettingsSelected || restoreConversationsSelected || restoreAssistantDataSelected || restoreTriggersSelected || restoreResearchWorkspaceSelected)) {
                                        throw IllegalArgumentException("Choose at least one category to restore.")
                                    }
                                    val restoreSettingsWereSelected = restoreSettingsSelected
                                    val enteredPass = vaultPassphrase.trim()
                                    if (enteredPass.isBlank()) {
                                        throw IllegalArgumentException("Enter the passphrase used when this backup was created.")
                                    }
                                    val restored = SecureKeyVault.importEncryptedVaultBackup(
                                        rawJson = vaultPendingRestoreJson.orEmpty(),
                                        passphrase = enteredPass
                                    )
                                    val cleanRestoredKeys: Map<String, String> = if (restoreCredentialsSelected) {
                                        restored.keys.mapNotNull { (k, v) ->
                                            val ck = k.trim().lowercase()
                                            val cv = v.trim()
                                            if (ck.isNotBlank() && cv.isNotBlank()) ck to cv else null
                                        }.toMap()
                                    } else {
                                        emptyMap()
                                    }
                                    val restoredLinked: Map<String, LinkedProviderAccount> = if (restoreCredentialsSelected) ProviderAccountLinker.parseLinkedAccountsJson(restored.linkedAccountsJson) else emptyMap()
                                    // Recovery eligibility is determined from authenticated backup records only,
                                    // never from credentials typed into or retained in the live UI state.
                                    if (restoreCredentialsSelected) {
                                        SecureKeyVault.requireNonEmptyRecoveryDomains(
                                            providerKeyCount = cleanRestoredKeys.count { it.value.isNotBlank() },
                                            linkedAccountCount = restoredLinked.size,
                                            providerReadFailureActive = !isProviderKeysVaultReadable(),
                                            linkedReadFailureActive = !isLinkedAccountsVaultReadable()
                                        )
                                    }
                                    val mergedKeys = providerKeys + cleanRestoredKeys
                                    val mergedLinked = linkedAccounts + restoredLinked
                                    restoreMutationStarted = true
                                    providerKeys = mergedKeys
                                    linkedAccounts = mergedLinked

                                    if (restoreSettingsSelected) {
                                        restored.settings["provider"]?.toString()?.takeIf { it.isNotBlank() }?.let { selectedProvider = it }
                                        restored.settings["provider_models_json"]?.toString()?.takeIf { it.isNotBlank() }?.let {
                                            providerModels = providerModels + parseStringMap(it)
                                        }
                                        restored.settings["custom_endpoint_url"]?.toString()?.let { customEndpointUrl = it }
                                        restored.settings["upgrade_service_url"]?.toString()?.let { upgradeServiceUrl = it }
                                        restored.settings["system_prompt"]?.toString()?.let { instructions = it }
                                        restored.settings["voice_style"]?.toString()?.let { voiceStyle = it }
                                        restored.settings["attitude_style"]?.toString()?.let { attitudeStyle = it }
                                        restored.settings["personality_preset"]?.toString()?.let { personalityPreset = it }
                                        restored.settings["response_style"]?.toString()?.let { responseStyle = it }
                                        (restored.settings["proactive_followups"] as? Boolean)?.let { proactiveFollowUps = it }
                                        (restored.settings["allow_adult_content"] as? Boolean)?.let { allowAdultContent = it }
                                        (restored.settings["show_chat_tips"] as? Boolean)?.let { tipsEnabled = it }
                                        (restored.settings["web_search"] as? Boolean)?.let { webSearch = it }
                                        (restored.settings["free_only_mode"] as? Boolean)?.let { freeOnlyMode = it }
                                        routingMode = com.aetherai.app.data.ChatScreenPolicy.initialRoutingMode(
                                            restored.settings["routing_mode"]?.toString(),
                                            freeOnlyMode
                                        )
                                        (restored.settings["automatic_fallback"] as? Boolean)?.let { automaticFallback = it }
                                        (restored.settings["allow_paid_api"] as? Boolean)?.let { allowPaidApi = it }
                                        (restored.settings["fallback_priority_csv"] as? String)?.let { csv ->
                                            fallbackOrder = csv.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                        }
                                        val rTheme = restored.settings["theme_mode"]?.toString()?.takeIf { it.isNotBlank() } ?: themeMode
                                        val rScale = (restored.settings["text_scale"] as? Number)?.toFloat() ?: textScale
                                        val rAccent = restored.settings["accent_color"]?.toString()?.takeIf { it.isNotBlank() } ?: accentColor
                                        themeMode = rTheme
                                        textScale = rScale
                                        accentColor = rAccent
                                        onAppearanceChanged(rTheme, rScale, rAccent)
                                    }

                                    if (restoreCredentialsSelected || restoreSettingsSelected) check(onSaveSettings(
                                        selectedProvider,
                                        mergedKeys,
                                        mergedLinked,
                                        providerModels,
                                        customEndpointUrl,
                                        upgradeServiceUrl,
                                        instructions,
                                        webSearch,
                                        freeOnlyMode,
                                        automaticFallback,
                                        allowPaidApi,
                                        fallbackOrder,
                                        restoreCredentialsSelected,
                                        restoreCredentialsSelected,
                                        { _ -> },
                                        { _ -> }
                                    )) {
                                        "Backup data was decrypted, but selected settings or credentials were not committed. Restore will roll back."
                                    }
                                    if (restoreCredentialsSelected) {
                                        val persistedProviderKeys = SecureKeyVault.loadProviderKeys(context, prefs)
                                        check(SecureKeyVault.providerKeyMapsMatch(cleanRestoredKeys, persistedProviderKeys)) {
                                            "Backup decrypted, but one or more restored API keys could not be saved securely. No successful credential-restore status was recorded."
                                        }
                                        val persistedLinkedAccounts = ProviderAccountLinker.parseLinkedAccountsJson(
                                            SecureKeyVault.loadLinkedAccountsJson(context, prefs)
                                        )
                                        check(persistedLinkedAccounts == mergedLinked) {
                                            "Backup decrypted, but one or more linked provider accounts or labels do not match the selected restore. No successful credential-restore status was recorded."
                                        }
                                    }
                                    if (restoreSettingsSelected) prefs.edit().apply {
                                        restored.settings.forEach { (key, value) ->
                                            // Apply the same sensitive-key policy as workspace preference restore.
                                            if (!SecureKeyVault.isRestorableBackupPreferenceKey(key)) return@forEach
                                            when (value) {
                                                is Boolean -> putBoolean(key, value)
                                                is Int -> putInt(key, value)
                                                is Long -> putLong(key, value)
                                                is Double -> putFloat(key, value.toFloat())
                                                is String -> putString(key, value)
                                            }
                                        }
                                    }.commit().also { check(it) { "Restored settings could not be committed." } }
                                    val chatReport = if (restoreConversationsSelected) {
                                        SecureKeyVault.restoreAllConversationsDetailed(store, restored.conversationsJson) { importedId ->
                                            rollbackStorageSnapshot = SecureKeyVault.recordRestoreConversationIntent(
                                                context, rollbackStorageSnapshot, importedId
                                            )
                                        }
                                    } else SecureKeyVault.ConversationRestoreReport(0, 0, 0, 0, 0)
                                    val restoredChats = chatReport.imported
                                    val (restoredRules, restoredPending) = SecureKeyVault.restoreWorkspaceData(
                                        context, restored.workspaceDataJson,
                                        restoreTriggers = restoreTriggersSelected,
                                        restoreSettings = restoreSettingsSelected,
                                        restoreAssistantData = restoreAssistantDataSelected,
                                        restoreConnectorTokens = restoreCredentialsSelected,
                                        restoreResearchWorkspace = restoreResearchWorkspaceSelected,
                                        replaceExistingResearchWorkspace = restoreResearchWorkspaceReplaceConfirmed
                                    )
                                    // Workspace preference files are restored after top-level settings and
                                    // may contain a conflicting or malformed Chat Tips value. Normalize it
                                    // while the encrypted rollback journal is still active, before COMMITTED.
                                    val committedChatTipsValue =
                                        com.aetherai.app.data.ChatTipsRestorePolicy.restoredValue(
                                            settingsSelected = restoreSettingsWereSelected,
                                            committedPreferenceValue = prefs.all["show_chat_tips"]
                                        )
                                    if (committedChatTipsValue != null && prefs.all["show_chat_tips"] !is Boolean) {
                                        check(prefs.edit().putBoolean("show_chat_tips", committedChatTipsValue).commit()) {
                                            "Restored Chat Tips preference could not be normalized safely."
                                        }
                                    }
                                    if (restoredChats > 0) chats = store.list()
                                    check(SecureKeyVault.markSystemRestoreCommitted(context)) { "Restore could not be marked committed; recovery will restore the previous data." }
                                    SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
                                    if (restoreCredentialsSelected) {
                                        verifiedProviderKeysSnapshot.value = mergedKeys.toMap()
                                        verifiedLinkedAccountsSnapshot.value = mergedLinked.toMap()
                                    }
                                    // The App Factory has a separate in-memory token draft. Publish the
                                    // imported value only after the durable restore commit, so a later
                                    // rollback can never leave an uncommitted token active in this session.
                                    if (restoreCredentialsSelected) {
                                        ghFactoryToken = mergedKeys["github_factory"].orEmpty()
                                    }
                                    vaultPendingRestoreJson = null
                                    vaultPassphrase = ""
                                    markRestorePromptHandled()
                                    val manifest = JSONObject(restored.backupManifestJson)
                                    val excluded = manifest.optJSONArray("excluded")?.let { a -> (0 until a.length()).joinToString(", ") { a.optString(it) } }.orEmpty()
                                    val workspacePayload = JSONObject(restored.workspaceDataJson.ifBlank { "{}" })
                                    val preferenceFiles = workspacePayload.optJSONObject("preferenceFiles")
                                    val preferenceValueCount = preferenceFiles?.let { files ->
                                        files.keys().asSequence().mapNotNull { files.optJSONObject(it) }.sumOf { it.length() }
                                    } ?: 0
                                    val connectorTokenCount = workspacePayload.optJSONObject("connectorTokens")?.length() ?: 0
                                    val researchWorkspaceCount = if (restoreResearchWorkspaceSelected) {
                                        workspacePayload.optString("researchWorkspaceSnapshot").takeIf { it.isNotBlank() }?.let { raw ->
                                            val snapshot = JSONObject(raw)
                                            (snapshot.optJSONArray("projects")?.length() ?: 0) +
                                                (snapshot.optJSONArray("tasks")?.length() ?: 0) +
                                                (snapshot.optJSONArray("evidence")?.length() ?: 0)
                                        } ?: 0
                                    } else 0
                                    val totalImported = (if (restoreCredentialsSelected) cleanRestoredKeys.size + restoredLinked.size + connectorTokenCount else 0) +
                                        (if (restoreSettingsSelected) restored.settings.size else 0) + restoredChats + restoredRules + restoredPending + preferenceValueCount + researchWorkspaceCount
                                    val chatDetail = if (restoreConversationsSelected) " Chats: ${chatReport.imported} imported, ${chatReport.duplicates} duplicates, ${chatReport.malformed} invalid, ${chatReport.failed} failed." else ""
                                    vaultStatusMsg = if (totalImported == 0) {
                                        "Backup decrypted, but NO records were imported. Check selected categories and backup contents.$chatDetail"
                                    } else {
                                        "Backup restore finished: $totalImported item(s) imported. Credentials: ${cleanRestoredKeys.size + restoredLinked.size}; settings: ${restored.settings.size}; chats: $restoredChats; rules: $restoredRules; pending actions: $restoredPending; workspace preference values: $preferenceValueCount; Research Workspace records: $researchWorkspaceCount.$chatDetail Excluded: $excluded. Re-grant Android permissions where requested."
                                    }
                                    android.widget.Toast.makeText(
                                        context,
                                        if (totalImported == 0) "Backup decrypted; nothing imported" else "Restored $totalImported item(s)",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                    // UI publication is deliberately outside the rollback transaction:
                                    // a presentation callback failure must never try to undo a committed restore.
                                    committedChatTipsValue?.let { committedValue ->
                                        tipsEnabled = committedValue
                                        runCatching { onChatTipsRestored(committedValue) }
                                    }
                                    restoreCredentialsSelected = true
                                    restoreSettingsSelected = true
                                    restoreConversationsSelected = true
                                    restoreAssistantDataSelected = true
                                    restoreTriggersSelected = true
                                }.onFailure { failure ->
                                    if (restoreMutationStarted) {
                                        val rollbackFailures = SecureKeyVault.rollbackSystemRestore(context, store, rollbackStorageSnapshot)
                                        val restoredReadState = SecureKeyVault.credentialReadFailureStateAfterRestoreRollback(
                                            previousProviderFailureActive = providerReadFailureBeforeRestore,
                                            previousLinkedAccountsFailureActive = linkedReadFailureBeforeRestore,
                                            rollbackFailures = rollbackFailures
                                        )
                                        onRestoreRollbackReadState(restoredReadState.providerKeys, restoredReadState.linkedAccounts)
                                        providerKeys = rollbackUiSnapshot.providerKeys
                                        linkedAccounts = rollbackUiSnapshot.linkedAccounts
                                        selectedProvider = rollbackUiSnapshot.selectedProvider
                                        providerModels = rollbackUiSnapshot.providerModels
                                        customEndpointUrl = rollbackUiSnapshot.customEndpointUrl
                                        upgradeServiceUrl = rollbackUiSnapshot.upgradeServiceUrl
                                        instructions = rollbackUiSnapshot.instructions
                                        voiceStyle = rollbackUiSnapshot.voiceStyle
                                        attitudeStyle = rollbackUiSnapshot.attitudeStyle
                                        personalityPreset = rollbackUiSnapshot.personalityPreset
                                        responseStyle = rollbackUiSnapshot.responseStyle
                                        proactiveFollowUps = rollbackUiSnapshot.proactiveFollowUps
                                        allowAdultContent = rollbackUiSnapshot.allowAdultContent
                                        tipsEnabled = rollbackUiSnapshot.tipsEnabled
                                        webSearch = rollbackUiSnapshot.webSearch
                                        freeOnlyMode = rollbackUiSnapshot.freeOnlyMode
                                        routingMode = rollbackUiSnapshot.routingMode
                                        automaticFallback = rollbackUiSnapshot.automaticFallback
                                        allowPaidApi = rollbackUiSnapshot.allowPaidApi
                                        fallbackOrder = rollbackUiSnapshot.fallbackOrder
                                        themeMode = rollbackUiSnapshot.themeMode
                                        textScale = rollbackUiSnapshot.textScale
                                        accentColor = rollbackUiSnapshot.accentColor
                                        onAppearanceChanged(rollbackUiSnapshot.themeMode, rollbackUiSnapshot.textScale, rollbackUiSnapshot.accentColor)
                                        chats = store.list()
                                        vaultStatusMsg = if (rollbackFailures.isEmpty()) {
                                            "Restore failed; all selected categories were rolled back to their previous state. " + (failure.message ?: "")
                                        } else {
                                            "Restore failed and rollback was incomplete for: " + rollbackFailures.joinToString(", ") + ". Do not assume the previous state is fully restored. " + (failure.message ?: "")
                                        }
                                    } else {
                                        SecureKeyVault.clearSystemRestoreRollbackSnapshot(context)
                                        vaultStatusMsg = failure.message ?: "Failed to decrypt backup."
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Verify & Restore System Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    markRestorePromptHandled()
                    showVaultBackupDialog = false
                    vaultPendingRestoreJson = null
                }) { Text("Done", color = Cyan) }
            }
        )
    }

    if (showAppFactoryDialog) {
        val latestAssistantMsg = remember { derivedStateOf { messages.lastOrNull { !it.fromUser }?.text.orEmpty() } }.value
        val parsedBundle = remember(latestAssistantMsg) {
            GitHubAppBuilder.parseAppBundle(latestAssistantMsg)
        }
        AlertDialog(
            onDismissRequest = { if (!appFactoryBusy) showAppFactoryDialog = false },
            containerColor = NousPalette.MidnightPearlDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 26.dp)
                    Text("GitHub App Factory", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Build separate standalone Android APKs in your own GitHub repo (`apps/<app-name>/`) via GitHub Actions without modifying NOUS.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(Modifier.weight(1f)) {
                            Text("App Factory Prompt Mode", color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Format replies as full multi-file Android projects", color = Muted, fontSize = 11.sp)
                        }
                        Switch(checked = appFactoryMode, onCheckedChange = { appFactoryMode = it })
                    }
                    OutlinedTextField(
                        value = ghFactoryRepo,
                        onValueChange = { ghFactoryRepo = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("GitHub Repo (owner/repo)") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ghFactoryBranch,
                            onValueChange = { ghFactoryBranch = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            label = { Text("Branch") }
                        )
                        OutlinedTextField(
                            value = ghFactoryWorkflow,
                            onValueChange = { ghFactoryWorkflow = it },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f),
                            label = { Text("Workflow file") }
                        )
                    }
                    OutlinedTextField(
                        value = ghFactoryToken,
                        onValueChange = { ghFactoryToken = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Fine-grained GitHub Token") }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                prefs.edit()
                                    .putString("gh_factory_repo", ghFactoryRepo.trim())
                                    .putString("gh_factory_branch", ghFactoryBranch.trim().ifBlank { "main" })
                                    .putString("gh_factory_workflow", ghFactoryWorkflow.trim().ifBlank { "build-app.yml" })
                                    .apply()
                                val updatedKeys = if (ghFactoryToken.isBlank()) {
                                    providerKeys - "github_factory"
                                } else {
                                    providerKeys + ("github_factory" to ghFactoryToken.trim())
                                }
                                runCatching {
                                    SecureKeyVault.saveProviderKeys(
                                        context, prefs, updatedKeys,
                                        startupReadFailureActive = !isProviderKeysVaultReadable()
                                    )
                                    providerKeys = updatedKeys
                                    verifiedProviderKeysSnapshot.value = updatedKeys.toMap()
                                    appFactoryStatus = "Saved GitHub App Factory settings."
                                }.onFailure { err ->
                                    appFactoryStatus = err.message ?: "Encryption unavailable; token not saved."
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Config", fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                copyText(GitHubAppBuilder.starterFactoryWorkflowYaml())
                                appFactoryStatus = "Copied .github/workflows/build-app.yml to clipboard."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy Workflow YAML", fontSize = 12.sp)
                        }
                    }

                    if (parsedBundle != null) {
                        Text(
                            "Detected generated project: ${parsedBundle.appSlug} (${parsedBundle.files.size} files)",
                            color = Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Button(
                            enabled = !appFactoryBusy,
                            onClick = {
                                appFactoryBusy = true
                                appFactoryStatus = "Pushing ${parsedBundle.files.size} files to GitHub and triggering APK build…"
                                scope.launch {
                                    runCatching {
                                        GitHubAppBuilder.pushBundleAndTriggerBuild(
                                            ownerRepo = ghFactoryRepo,
                                            branch = ghFactoryBranch,
                                            githubToken = ghFactoryToken,
                                            bundle = parsedBundle,
                                            workflowFileName = ghFactoryWorkflow
                                        )
                                    }.onSuccess { res ->
                                        appFactoryStatus = res.summary
                                    }.onFailure { err ->
                                        appFactoryStatus = err.message ?: "Failed to push project to GitHub."
                                    }
                                    appFactoryBusy = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (appFactoryBusy) "Building on GitHub…" else "Push & Build APK on GitHub")
                        }
                    } else {
                        Text(
                            "Turn on App Factory Prompt Mode, then ask in Chat (e.g. \"Build me a weather lookup Android app\") to generate a pushable project bundle.",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }

                    OutlinedButton(
                        enabled = !appFactoryBusy && ghFactoryRepo.isNotBlank() && ghFactoryToken.isNotBlank(),
                        onClick = {
                            appFactoryBusy = true
                            scope.launch {
                                runCatching {
                                    GitHubAppBuilder.fetchLatestRunStatus(ghFactoryRepo, ghFactoryToken)
                                }.onSuccess { status ->
                                    appFactoryStatus = status
                                }.onFailure { err ->
                                    appFactoryStatus = err.message ?: "Could not check GitHub Actions runs."
                                }
                                appFactoryBusy = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Latest GitHub APK Runs", fontSize = 12.sp)
                    }

                    appFactoryStatus?.let { st ->
                        Text(st, color = Cyan, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !appFactoryBusy,
                    onClick = {
                        appFactoryMode = true
                        showAppFactoryDialog = false
                        navigateToTab("Chat")
                        if (draft.isBlank()) {
                            draft = "Build me a standalone Android app that looks up live weather by city or GPS."
                        }
                    }
                ) {
                    Text("Start Building in Chat", color = Cyan)
                }
            },
            dismissButton = {
                TextButton(enabled = !appFactoryBusy, onClick = { showAppFactoryDialog = false }) {
                    Text("Close", color = Muted)
                }
            }
        )
    }

    if (showUpdateChecker) {
        var serviceUrlInput by remember(upgradeServiceUrl) { mutableStateOf(upgradeServiceUrl) }
        var checkingUpdate by remember { mutableStateOf(false) }
        var updateCheckGeneration by remember { mutableStateOf(0L) }
        var installingUpdate by remember { mutableStateOf(false) }
        var statusText by remember {
            mutableStateOf(
                "Enter an upgrade service URL (JSON manifest with apkUrl/versionCode or direct .apk URL) and check for upgrades."
            )
        }
        var pendingDownloadUrl by remember { mutableStateOf<String?>(null) }
        var pendingDownloadSha256 by remember { mutableStateOf<String?>(null) }
        var canInstallVerifiedUpdate by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!checkingUpdate && !installingUpdate) showUpdateChecker = false },
            containerColor = NousPalette.MidnightPearlDark,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 28.dp)
                    Text("Auto Update Checker", color = NousPalette.PearlSilver, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val (curVerName, curVerCode) = remember { AppUpdateManager.getCurrentVersionInfo(context) }
                    val signingSha256 = remember { AppUpdateManager.getInstalledSigningSha256(context) }
                    Text("Installed build: $curVerName ($curVerCode)", color = Muted, fontSize = 12.sp)
                    Text(
                        "Android requires a higher versionCode (>${curVerCode}) and an APK signed with the exact same key as the installed app.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Signing Key SHA-256: ${signingSha256.take(23)}…",
                            color = Cyan,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { copyText(signingSha256) },
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy signing certificate SHA-256",
                                tint = Muted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = serviceUrlInput,
                        onValueChange = {
                            updateCheckGeneration += 1L
                            checkingUpdate = false
                            serviceUrlInput = it
                            upgradeServiceUrl = it
                            pendingDownloadUrl = null
                            pendingDownloadSha256 = null
                            canInstallVerifiedUpdate = false
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Upgrade Service URL") },
                        placeholder = { Text("https://example.com/nous-update.json") },
                        trailingIcon = {
                            if (serviceUrlInput.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        updateCheckGeneration += 1L
                                        checkingUpdate = false
                                        serviceUrlInput = ""
                                        upgradeServiceUrl = ""
                                        pendingDownloadUrl = null
                                        pendingDownloadSha256 = null
                                        canInstallVerifiedUpdate = false
                                        statusText = "Upgrade URL cleared. Enter a manifest or APK URL to check."
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear upgrade URL",
                                        tint = Muted
                                    )
                                }
                            }
                        }
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SelectionContainer(modifier = Modifier.weight(1f)) {
                            Text(statusText, color = NousPalette.SoftLavender, fontSize = 12.sp)
                        }
                        IconButton(
                            onClick = { copyText(statusText) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy update status",
                                tint = Muted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    if (!AppUpdateManager.canRequestPackageInstalls(context)) {
                        TextButton(onClick = { AppUpdateManager.openUnknownSourcesSettings(context) }) {
                            Text("Allow 'Install unknown apps' for NOUS", color = NousPalette.NeonViolet, fontSize = 12.sp)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            enabled = !checkingUpdate && !installingUpdate && serviceUrlInput.isNotBlank(),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val requestedUrl = serviceUrlInput.trim()
                                val requestGeneration = updateCheckGeneration + 1L
                                updateCheckGeneration = requestGeneration
                                checkingUpdate = true
                                pendingDownloadUrl = null
                                pendingDownloadSha256 = null
                                canInstallVerifiedUpdate = false
                                statusText = "Contacting upgrade service…"
                                scope.launch {
                                    val result = runCatching {
                                        AppUpdateManager.checkUpgradeService(context, requestedUrl)
                                    }
                                    // A result is eligible only for the exact URL and request
                                    // generation that the owner checked. Editing/clearing the field
                                    // invalidates every outstanding completion.
                                    if (requestGeneration != updateCheckGeneration ||
                                        serviceUrlInput.trim() != requestedUrl
                                    ) return@launch
                                    result.onSuccess { res ->
                                        pendingDownloadUrl = res.downloadUrl
                                        pendingDownloadSha256 = res.publishedSha256
                                        canInstallVerifiedUpdate = res.isUpdateAvailable && !res.publishedSha256.isNullOrBlank()
                                        statusText = buildString {
                                            append(res.summaryMessage)
                                            if (res.isUpdateAvailable && !canInstallVerifiedUpdate) {
                                                append("\n\nInstall is disabled: this update has no trusted SHA-256 digest.")
                                            }
                                            if (res.releaseNotes.isNotBlank()) {
                                                append("\n\n")
                                                append(res.releaseNotes)
                                            }
                                        }
                                    }.onFailure { err ->
                                        statusText = "Check failed: ${err.message ?: "Unable to reach upgrade service."}"
                                    }
                                    checkingUpdate = false
                                }
                            }
                        ) {
                            Text(if (checkingUpdate) "Checking…" else "Check Upgrade", color = NousPalette.PearlSilver, fontSize = 12.sp)
                        }

                        Button(
                            enabled = !checkingUpdate && !installingUpdate && canInstallVerifiedUpdate,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (!AppUpdateManager.canRequestPackageInstalls(context)) {
                                    statusText = "Enable 'Install unknown apps' for NOUS first so Android can upgrade in-place."
                                    AppUpdateManager.openUnknownSourcesSettings(context)
                                    return@Button
                                }
                                val targetUrl = pendingDownloadUrl ?: serviceUrlInput.trim()
                                installingUpdate = true
                                scope.launch {
                                    runCatching {
                                        AppUpdateManager.downloadAndTriggerInstall(
                                            context = context,
                                            apkUrl = targetUrl,
                                            expectedSha256 = pendingDownloadSha256
                                        ) { progressMsg ->
                                            statusText = progressMsg
                                        }
                                    }.onSuccess {
                                        statusText = "Installer launched. If Android blocks the upgrade, make sure the new APK uses the exact same signing key as the installed app."
                                    }.onFailure { err ->
                                        statusText = "Upgrade error: ${err.message ?: "Could not download or install upgrade."}"
                                    }
                                    installingUpdate = false
                                }
                            }
                        ) {
                            Text(if (installingUpdate) "Installing…" else "Install Upgrade", fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !checkingUpdate && !installingUpdate,
                    onClick = { showUpdateChecker = false }
                ) { Text("Close", color = Cyan) }
            }
        )
    }

    val activePreflight = pendingLocalPreflight
    val activeImportUri = pendingLocalImportUri
    if (activePreflight != null && activeImportUri != null) {
        var secondPermissionChecked by remember(activeImportUri) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = {
                if (!importingLocalModelBusy) {
                    pendingLocalPreflight = null
                    pendingLocalImportUri = null
                }
            },
            containerColor = Panel,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 24.dp)
                    Text("Double-Permission: Install Local Model?", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Step 1 of 2 complete (file selected). Confirm Step 2 below before NOUS allocates device storage for this optional offline model:",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Selected File: ${activePreflight.fileName}", color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text("Storage Space Required: ${activePreflight.fileSizeFormatted}", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Free Internal Storage: ${activePreflight.freeInternalStorageFormatted} (${if (activePreflight.hasEnoughDiskSpace) "OK" else "Low Space"})",
                            color = if (activePreflight.hasEnoughDiskSpace) OnInk else Color(0xFFF87171),
                            fontSize = 12.sp
                        )
                        Text(
                            "Device RAM: ${activePreflight.availableRamMb} MB free / ${activePreflight.totalRamMb} MB total (${if (activePreflight.hasEnoughRam) "Good Fit" else "Tight RAM"})",
                            color = if (activePreflight.hasEnoughRam) OnInk else Color(0xFFFBBF24),
                            fontSize = 12.sp
                        )
                        activePreflight.matchedCatalogSpec?.let { spec ->
                            Text(
                                "Matched Tier: ${spec.name} · ${spec.capabilities}",
                                color = NousPalette.SoftLavender,
                                fontSize = 11.sp
                            )
                        }
                    }
                    activePreflight.warningMessage?.let { warn ->
                        Text(
                            warn,
                            color = Color(0xFFFBBF24),
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(LocalNousUi.current.highlightColor, RoundedCornerShape(10.dp))
                            .clickable(enabled = !importingLocalModelBusy) { secondPermissionChecked = !secondPermissionChecked }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(
                            checked = secondPermissionChecked,
                            onCheckedChange = { if (!importingLocalModelBusy) secondPermissionChecked = it }
                        )
                        Text(
                            "I give second permission to copy ${activePreflight.fileSizeFormatted} into NOUS storage (optional; delete anytime in Settings).",
                            color = OnInk,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !importingLocalModelBusy && secondPermissionChecked,
                    onClick = {
                        importingLocalModelBusy = true
                        scope.launch {
                            LocalDeviceProvider.importModelFromUri(context, activeImportUri, activePreflight.fileName)
                                .onSuccess { info ->
                                    localModelPath = info.absolutePath
                                    localFallbackEnabled = true
                                    prefs.edit()
                                        .putString("local_model_path", info.absolutePath)
                                        .putBoolean("local_ai_fallback_enabled", true)
                                        .apply()
                                    importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                    localEngineStatus = "Ready: ${info.name} (${info.sizeFormatted})"
                                    android.widget.Toast.makeText(
                                        context,
                                        "Installed ${info.name} (${info.sizeFormatted})",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .onFailure { err ->
                                    error = err.message ?: "Could not import local model file."
                                }
                            importingLocalModelBusy = false
                            pendingLocalPreflight = null
                            pendingLocalImportUri = null
                        }
                    }
                ) {
                    Text(
                        if (importingLocalModelBusy) "Copying Model…" else "Confirm & Install (2/2)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !importingLocalModelBusy,
                    onClick = {
                        pendingLocalPreflight = null
                        pendingLocalImportUri = null
                    }
                ) {
                    Text("Keep 0 MB (Cancel)", color = Muted)
                }
            }
        )
    }

    if (showLocalModelGuideDialog) {
        val hwReport = remember { LocalDeviceProvider.inspectHardware(context) }
        val freeStorageBytes = remember {
            runCatching { android.os.StatFs(context.filesDir.absolutePath).availableBytes }.getOrDefault(0L)
        }
        AlertDialog(
            onDismissRequest = { showLocalModelGuideDialog = false },
            containerColor = Panel,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NousLogoMark(size = 24.dp)
                    Text(
                        "Offline Model Sizes & Device Guide",
                        color = OnInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = { showLocalModelGuideDialog = false },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("CLOSE", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Your Phone Hardware Check", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Chipset: ${hwReport.socSummary}", color = OnInk, fontSize = 12.sp)
                        Text("RAM: ${hwReport.availableRamMb} MB free / ${hwReport.totalRamMb} MB total", color = OnInk, fontSize = 12.sp)
                        Text("Free App Storage: ${LocalDeviceProvider.formatByteSize(freeStorageBytes)}", color = OnInk, fontSize = 12.sp)
                        Text("Verified Starter: Qwen3 0.6B INT4 · 347 MB", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Text(
                        "NOUS keeps model weights outside the APK. The recommended starter is Qwen3 0.6B INT4 (NO-THINK): 347 MB, Apache 2.0, no account, licence click-through or API key. Download is optional, starts only after your confirmation, and is verified with a pinned SHA-256 before installation.",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "The starter model is designed for fast, concise everyday Q&A; it is not a replacement for larger models on complex reasoning or long tasks. Wi-Fi is recommended.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    if (starterDownloadBusy) {
                        Text(
                            "Downloading verified starter model: ${LocalDeviceProvider.formatByteSize(starterDownloadProgressBytes)} of 347 MB",
                            color = Cyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "You can close this panel at any time. The download continues while NOUS remains open; use Cancel download to stop it.",
                            color = Muted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        LinearProgressIndicator(
                            progress = { (starterDownloadProgressBytes.toFloat() / LocalDeviceProvider.STARTER_MODEL_SIZE_BYTES.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    starterDownloadStatus?.let { status ->
                        Text(status, color = if (status.startsWith("Ready", true)) Cyan else Muted, fontSize = 11.sp)
                    }
                    if (starterDownloadBusy) {
                        TextButton(onClick = { starterDownloadJob?.cancel() }) {
                            Text("Cancel download", color = Color(0xFFFBBF24))
                        }
                    }
                    if (!LocalEngineHolder.isAvailable) {
                        Text(
                            "On-device model execution requires the NOUS Full build. You can still import or inspect model files in this build.",
                            color = Color(0xFFFBBF24),
                            fontSize = 11.sp
                        )
                    }

                    Text("Available Model Downloads", color = OnInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    LocalDeviceProvider.recommendedCatalog.filter { it.downloadUrl != null }.forEach { tier ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Ink, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                if (tier.id == "qwen2.5-1.5b") "${tier.name} · Recommended larger option" else tier.name,
                                color = if (tier.id == "qwen2.5-1.5b") Cyan else OnInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "${tier.approxSizeLabel} · Minimum RAM: ${tier.minTotalRamGb} GB+",
                                color = OnInk,
                                fontSize = 11.sp
                            )
                            Text(tier.capabilities, color = Muted, fontSize = 11.sp)
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(tier.downloadUrl)))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("Download ${tier.name}", color = Cyan, fontSize = 11.sp)
                            }
                            tier.downloadNote?.let { note ->
                                Text(note, color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                        }
                    }
                    Text(
                        "Downloads open the model host in your browser. After the .litertlm file finishes downloading, return to NOUS and tap Import an existing model. Import checks available storage and model-file constraints; a successful download alone does not guarantee that a model will initialize on this phone.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Text(
                        "2 Important Rules Before Installing:\n• Temporary 2× Disk Space: Importing copies your download into NOUS's private vault—delete the copy in Downloads afterward to free space.\n• 30% RAM Rule: Keep model size under ~30% of total phone RAM so Android keeps the app responsive.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                // Keep all guide actions in one vertical group. AlertDialog places its
                // confirm/dismiss slots side-by-side, which caused the old Column + Row
                // combination to collide on narrow phone screens. The title already
                // provides the single Close action.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Button(
                        enabled = !starterDownloadBusy && LocalEngineHolder.isAvailable,
                        onClick = { showStarterDownloadConfirm = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (starterDownloadBusy) "Downloading…" else "Download Starter · 347 MB",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    TextButton(
                        enabled = !starterDownloadBusy,
                        onClick = {
                            showLocalModelGuideDialog = false
                            importLocalModelLauncher.launch(arrayOf("*/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Import an existing model", color = Cyan, fontSize = 12.sp, maxLines = 1)
                    }
                    TextButton(
                        onClick = {
                            showLocalModelGuideDialog = false
                            showLocalAiAdvantagesDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Benefits", color = NousPalette.SoftLavender, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        )
        if (showStarterDownloadConfirm && !guestMode && ownerDataGate.canAccessOwnerData()) {
            fun startStarterDownload(allowMetered: Boolean) {
                if (guestMode || !ownerDataGate.canAccessOwnerData()) {
                    starterDownloadStatus = "Unlock owner mode before setting up a persistent local model."
                    showStarterDownloadConfirm = false
                    return
                }
                if (!allowMetered && !LocalDeviceProvider.hasUnmeteredNetwork(context)) {
                    starterDownloadStatus = "No Wi-Fi/unmetered connection detected. Connect to Wi-Fi or explicitly choose Use mobile data (347 MB)."
                    return
                }
                showStarterDownloadConfirm = false
                starterDownloadBusy = true
                starterDownloadProgressBytes = 0L
                starterDownloadStatus = "Preparing secure download…"
                starterDownloadJob = scope.launch {
                    try {
                        LocalDeviceProvider.downloadVerifiedStarterModel(
                            context = context,
                            allowMetered = allowMetered
                        ) { downloaded, total ->
                            starterDownloadProgressBytes = downloaded
                            starterDownloadStatus =
                                "Downloading ${LocalDeviceProvider.formatByteSize(downloaded)} of ${LocalDeviceProvider.formatByteSize(total)}"
                            localEngineStatus =
                                "Downloading local model: ${LocalDeviceProvider.formatByteSize(downloaded)} of ${LocalDeviceProvider.formatByteSize(total)}"
                        }.onSuccess { info ->
                            // Guest sessions may use chat but cannot activate persistent owner models.
                            if (guestMode || !ownerDataGate.canAccessOwnerData()) {
                                // Roll back only a newly promoted pending candidate. A reused
                                // accepted model must remain accepted if this recheck loses owner access.
                                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                    val unloaded = runCatching { LocalEngineHolder.unloadAndWait(info.absolutePath) }.isSuccess
                                    if (unloaded && !info.reusedAcceptedModel) LocalDeviceProvider.rejectModelActivationAndRestorePrevious(java.io.File(info.absolutePath))
                                }
                                importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                starterDownloadStatus = if (info.reusedAcceptedModel) {
                                    "Existing accepted model retained; owner access ended before the runtime recheck."
                                } else {
                                    "Download completed, but owner access ended before activation. The model was not enabled."
                                }
                                localEngineStatus = starterDownloadStatus.orEmpty()
                                return@onSuccess
                            }
                            // Verify the actual Full LiteRT-LM runtime before making this model
                            // eligible for routing. A verified file alone is not an inference-ready model.
                            try {
                                localEngineStatus = "Download verified — initializing and testing local inference…"
                                val acceleratorMode = LocalAcceleratorMode.fromId(localAcceleratorId)
                                val session = com.aetherai.app.data.LocalModelPathCoordinator.withModelUse("single-native-engine") {
                                    LocalEngineHolder.getOrInitialize(
                                        context,
                                        info.absolutePath,
                                        acceleratorMode
                                    )
                                }
                                // Engine.initialize() alone does not prove that a Conversation
                                // can answer. Run one short, local-only smoke prompt before enabling
                                // this artifact as a route for the owner's real questions.
                                val smokeProvider = LocalDeviceProvider(
                                    context,
                                    modelPathProvider = { info.absolutePath },
                                    acceleratorModeProvider = { acceleratorMode },
                                    allowPendingCandidateActivation = !info.reusedAcceptedModel
                                )
                                val smokeReply = smokeProvider.generateReply(
                                    history = listOf(ChatMessage(text = "Reply with exactly OK.", fromUser = true)),
                                    apiKey = "",
                                    model = "auto-local",
                                    options = ChatOptions()
                                )
                                check(smokeReply.isNotBlank()) { "Local model returned an empty smoke-test response." }
                                if (guestMode || !ownerDataGate.canAccessOwnerData()) {
                                    kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                        val unloaded = runCatching { LocalEngineHolder.unloadAndWait(info.absolutePath) }.isSuccess
                                        if (unloaded && !info.reusedAcceptedModel) LocalDeviceProvider.rejectModelActivationAndRestorePrevious(java.io.File(info.absolutePath))
                                    }
                                    starterDownloadStatus = if (info.reusedAcceptedModel) {
                                        "Existing accepted model retained; owner access ended before activation recheck."
                                    } else {
                                        "Owner access ended before activation. The downloaded model was not enabled."
                                    }
                                    localEngineStatus = starterDownloadStatus.orEmpty()
                                    return@onSuccess
                                }
                                check(LocalDeviceProvider.markModelActivationAccepted(java.io.File(info.absolutePath))) {
                                    "The activated model could not be recorded as accepted."
                                }
                                localModelPath = info.absolutePath
                                localFallbackEnabled = true
                                prefs.edit()
                                    .putString("local_model_path", info.absolutePath)
                                    .putBoolean("local_ai_fallback_enabled", true)
                                    .putBoolean(KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY, true)
                                    .apply()
                                showLocalAiSetupPromptDialog = false
                                importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                localEngineStatus = "Runtime ready: ${info.name} · ${session.activeBackendLabel} · automatically enabled as local fallback."
                                starterDownloadStatus = "Ready: ${info.name} verified and runtime-initialized. NOUS can route to it automatically."
                            } catch (activationFailure: CancellationException) {
                                // A downloaded candidate that never passed smoke inference must
                                // not be rediscovered as an accepted model after restart.
                                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                    val unloaded = runCatching { LocalEngineHolder.unloadAndWait(info.absolutePath) }.isSuccess
                                    if (unloaded && !info.reusedAcceptedModel) LocalDeviceProvider.rejectModelActivationAndRestorePrevious(java.io.File(info.absolutePath))
                                }
                                importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                throw activationFailure
                            } catch (activationFailure: Exception) {
                                // A failed smoke inference must remain outside model inventory
                                // and all automatic path resolution, not merely unload from RAM.
                                kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                                    val unloaded = runCatching { LocalEngineHolder.unloadAndWait(info.absolutePath) }.isSuccess
                                    if (unloaded && !info.reusedAcceptedModel) LocalDeviceProvider.rejectModelActivationAndRestorePrevious(java.io.File(info.absolutePath))
                                }
                                importedLocalModels = LocalDeviceProvider.listImportedModels(context)
                                val failureReason = activationFailure.message ?: "unsupported runtime"
                                localEngineStatus = if (info.reusedAcceptedModel) {
                                    "Existing accepted model retained, but its runtime recheck failed: $failureReason."
                                } else {
                                    "Download verified, but this device could not initialize the model: $failureReason. It was not activated."
                                }
                                starterDownloadStatus = if (info.reusedAcceptedModel) {
                                    "Existing model retained; runtime recheck failed."
                                } else {
                                    "File verified; inference runtime unavailable. No model activation was claimed."
                                }
                                error = localEngineStatus
                            }
                        }.onFailure { failure ->
                            starterDownloadStatus = failure.message ?: "Starter model download failed."
                            localEngineStatus = "Model download failed: ${starterDownloadStatus}"
                            error = starterDownloadStatus
                        }
                    } catch (cancelled: CancellationException) {
                        starterDownloadStatus = "Download cancelled. The incomplete file was discarded."
                        localEngineStatus = starterDownloadStatus ?: "Download cancelled."
                        throw cancelled
                    } finally {
                        starterDownloadBusy = false
                        starterDownloadJob = null
                    }
                }
            }
            AlertDialog(
                onDismissRequest = { if (!starterDownloadBusy) showStarterDownloadConfirm = false },
                containerColor = Panel,
                title = { Text("Download the Qwen3 starter model?", color = Cyan, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Download 347 MB into NOUS's private model folder. By default this is Wi-Fi/unmetered only. Mobile data is a separate explicit choice and may consume 347 MB of your plan. The Apache 2.0 file is checked against its exact size and SHA-256. No API key or account is required.",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                },
                confirmButton = {
                    Column(horizontalAlignment = Alignment.End) {
                        TextButton(
                            enabled = !starterDownloadBusy,
                            onClick = { startStarterDownload(allowMetered = false) }
                        ) { Text("Download on Wi-Fi", color = Cyan) }
                        TextButton(
                            enabled = !starterDownloadBusy,
                            onClick = { startStarterDownload(allowMetered = true) }
                        ) { Text("Use mobile data · 347 MB", color = Color(0xFFFBBF24)) }
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !starterDownloadBusy,
                        onClick = { showStarterDownloadConfirm = false }
                    ) { Text("Cancel", color = Muted) }
                }
            )
        }
    }

    // Keep a visible cancel/progress surface after the model guide is closed.
    // The download job remains owned by the Activity composition until it finishes or is cancelled.
    if (starterDownloadBusy && !showLocalModelGuideDialog) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = Panel,
            title = { Text("Starter model download in progress", color = Cyan, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${LocalDeviceProvider.formatByteSize(starterDownloadProgressBytes)} of 347 MB",
                        color = OnInk,
                        fontSize = 12.sp
                    )
                    LinearProgressIndicator(
                        progress = { (starterDownloadProgressBytes.toFloat() / LocalDeviceProvider.STARTER_MODEL_SIZE_BYTES.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        "The verified download continues while NOUS remains open. You can reopen the Local Model Guide to see details.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { starterDownloadJob?.cancel() }) {
                    Text("Cancel download", color = Color(0xFFFBBF24))
                }
            }
        )
    }

    if (showLocalAiSetupPromptDialog && !guestMode && ownerDataGate.canAccessOwnerData()) {
        fun markLocalSetupPromptHandled(): Boolean {
            if (guestMode || !ownerDataGate.canAccessOwnerData()) {
                showLocalAiSetupPromptDialog = false
                error = "Unlock owner mode before changing local model setup."
                return false
            }
            prefs.edit().putBoolean(KeylessSetupPromptPolicy.FULL_SETUP_PROMPT_SEEN_KEY, true).apply()
            showLocalAiSetupPromptDialog = false
            return true
        }
        val hwReport = remember { LocalDeviceProvider.inspectHardware(context) }
        AlertDialog(
            onDismissRequest = {
                if (markLocalSetupPromptHandled()) showSettings = true
                else showLocalAiSetupPromptDialog = false
            },
            containerColor = Panel,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 24.dp)
                    Text(
                        if (LocalEngineHolder.isAvailable) "Set Up On-Device Local AI?"
                        else "NOUS Full Required for Offline AI",
                        color = OnInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "NOUS checked your storage and didn't find a local .litertlm model file yet, so On-Device NPU/GPU mode couldn't be turned on automatically.",
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Text(
                        "Detected Hardware: ${hwReport.socSummary} (${hwReport.availableRamMb} MB free RAM · Recommended: ${hwReport.recommendedBackend.label})",
                        color = Cyan,
                        fontSize = 12.sp
                    )
                    if (LocalEngineHolder.isAvailable) {
                        Text(
                            "You can download the verified Qwen3 starter or import a compatible .litertlm model file. NOUS checks available storage and verifies downloaded bytes before activating a model.",
                            color = OnInk,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        Button(
                            onClick = {
                                showLocalAiSetupPromptDialog = false
                                showLocalModelGuideDialog = true
                                showStarterDownloadConfirm = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Download Starter Model · 347 MB", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = {
                                showLocalAiSetupPromptDialog = false
                                importLocalModelLauncher.launch(arrayOf("*/*"))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Import an Existing .litertlm Model", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF2B2518),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF8A682B))
                        ) {
                            Text(
                                "Model installer unavailable in Lite. Install the NOUS Full APK first; its first-run screen includes the Qwen3 download and import controls. Your online AI providers continue to work here.",
                                modifier = Modifier.padding(12.dp),
                                color = Color(0xFFFFD98A),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                showLocalAiSetupPromptDialog = false
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/rjmjr69/Nous/actions")))
                                }.onFailure { error = "Could not open the NOUS Full APK builds." }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Open NOUS Full APK builds", color = Cyan, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    TextButton(
                        onClick = {
                            showLocalAiSetupPromptDialog = false
                            showLocalModelGuideDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Model sizes and device requirements", color = Muted, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (markLocalSetupPromptHandled()) showSettings = true
                }) {
                    Text("Choose Provider", color = Muted)
                }
            }
        )
    }

    if (showLocalAiAdvantagesDialog) {
        val hwReport = remember { LocalDeviceProvider.inspectHardware(context) }
        AlertDialog(
            onDismissRequest = { showLocalAiAdvantagesDialog = false },
            containerColor = Panel,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NousLogoMark(size = 24.dp)
                    Text("Advantages of On-Device NPU / GPU AI", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Running a local model via LiteRT-LM taps directly into your phone's dedicated AI silicon (${hwReport.socSummary}):",
                        color = Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "1. 100% Offline & Dead-Zone Proof: Works in airplane mode, basements, rural roads, or during outages with zero internet connection.",
                        color = OnInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "2. Complete Privacy: Your prompts, notes, and drafts never leave your phone or touch external cloud servers.",
                        color = OnInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "3. Zero API Keys, Rate Limits, or Token Costs: Unlimited local queries with no 429 quota errors or subscription bills.",
                        color = OnInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "4. NPU / GPU Power Efficiency: Offloads matrix math onto your phone's NPU or GPU instead of burning CPU battery and generating excess heat.",
                        color = OnInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "5. Automatic Safety Net: Even when you primarily use cloud models (Gemini, OpenRouter, Groq), NOUS automatically fails over to your local model if your signal drops.",
                        color = OnInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        "Trade-off to know: Local models use ~1.5–3 GB of RAM while loaded and are smaller (0.6B–4B parameters) than massive cloud models, so NOUS lets you unload RAM anytime with one tap.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocalAiAdvantagesDialog = false
                        importLocalModelLauncher.launch(arrayOf("*/*"))
                    }
                ) {
                    Text("Turn On & Import Model", fontSize = 12.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocalAiAdvantagesDialog = false }) {
                    Text("Close", color = Cyan)
                }
            }
        )
    }

    if (showGuestGrantDialog && ownerUnlocked && !guestMode) {
        AlertDialog(
            onDismissRequest = { showGuestGrantDialog = false },
            title = { Text("Grant temporary guest access", color = OnInk) },
            text = { Text("Guests can chat using free routes only. Your configured free-tier provider keys may be used and their free quotas may be consumed; paid routes are blocked. Guests cannot access your conversation history, settings, API keys, linked accounts, memory, device controls, or agent tools. The session ends when its timer expires or the app goes into the background.", color = Muted) },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    listOf(5L to "5 minutes", 15L to "15 minutes", 60L to "1 hour", 240L to "4 hours", 480L to "8 hours").forEach { (minutes, label) ->
                        TextButton(onClick = { startGuestSession(minutes * 60_000L) }) { Text(label, color = Cyan) }
                    }
                }
            },
            dismissButton = { TextButton(onClick = { showGuestGrantDialog = false }) { Text("Cancel", color = Muted) } },
            containerColor = Panel
        )
    }

    if (!ownerUnlocked && !guestMode) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = {},
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            OwnerAccessGate(
                configured = ownerConfigured,
                onRegister = { pin ->
                    val code = com.aetherai.app.data.OwnerAccessController.register(context, pin)
                    if (code != null) ownerConfigured = true
                    code
                },
                onVerify = { pin -> com.aetherai.app.data.OwnerAccessController.verifyPin(context, pin) },
                onRecover = { code, pin -> com.aetherai.app.data.OwnerAccessController.resetPinWithRecovery(context, code, pin) },
                onUnlock = {
                    guestSessionManager.revokeSession()
                    ownerDataGate.guestMode = false
                    ownerDataGate.ownerUnlocked = true
                    com.aetherai.app.data.OwnerAccessController.startOwnerSession(context)
                    ownerUnlocked = true
                    guestMode = false
                    guestExpiresAtMillis = 0L
                    runCatching { SecureKeyVault.recoverPendingSystemRestore(context, store) }
                    if (store.migrateLegacyData()) {
                        val legacy = loadMessages(prefs.getString("chat_history", "[]").orEmpty())
                        if (store.lastReadError == null && store.list().isEmpty() && legacy.isNotEmpty()) {
                            val legacyId = store.newId()
                            runCatching { store.save(legacyId, legacy) }
                            if (runCatching { store.load(legacyId) == legacy }.getOrDefault(false)) prefs.edit().remove("chat_history").commit()
                        }
                    }
                    chats = store.list()
                    if (store.lastReadError != null) error = store.lastReadError
                    val latestOwnerChat = chats.firstOrNull()
                    conversationId = latestOwnerChat?.id ?: store.newId()
                    messages.clear()
                    if (latestOwnerChat != null) messages.addAll(store.load(latestOwnerChat.id))
                    ownerGateError = ""
                },
                errorText = ownerGateError,
                onError = { ownerGateError = it }
            )
        }
    }

}

@Composable
private fun OwnerAccessGate(
    configured: Boolean,
    onRegister: (String) -> String?,
    onVerify: (String) -> String?,
    onRecover: (String, String) -> String?,
    onUnlock: () -> Unit,
    errorText: String,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    var mode by remember(configured) { mutableStateOf(if (configured) "unlock" else "setup") }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var recovery by remember { mutableStateOf("") }
    var recoveryCode by remember { mutableStateOf<String?>(null) }
    val isRecoveryReset = mode == "recover"
    Surface(color = Ink, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            NousLogoMark(size = 68.dp)
            Spacer(Modifier.height(18.dp))
            Text(if (recoveryCode != null) "Save your recovery code" else if (mode == "setup") "Secure your NOUS assistant" else if (isRecoveryReset) "Recover owner access" else "Owner verification",
                color = OnInk, fontSize = 25.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(if (recoveryCode != null) "This code can reset your owner PIN. It is shown only once each time it is rotated. Store it somewhere private."
                else if (mode == "setup") "Create an owner PIN. Only the owner should know it. If App Lock is enabled, NOUS asks for this PIN after your phone screen locks."
                else if (isRecoveryReset) "Enter your recovery code and choose a new 6–12 digit owner PIN."
                else "Enter your owner PIN to unlock your personal assistant.", color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            if (recoveryCode != null) {
                Surface(color = Panel, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, Cyan.copy(alpha = 0.5f)), modifier = Modifier.fillMaxWidth()) {
                    Text(recoveryCode.orEmpty(), color = Cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(18.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                    clipboard?.setPrimaryClip(android.content.ClipData.newPlainText("NOUS recovery code", recoveryCode.orEmpty()))
                    android.widget.Toast.makeText(context, "Recovery code copied", android.widget.Toast.LENGTH_SHORT).show()
                }, modifier = Modifier.fillMaxWidth()) { Text("Copy recovery code") }
                Button(onClick = { recoveryCode = null; pin = ""; confirm = ""; recovery = ""; onUnlock() }, modifier = Modifier.fillMaxWidth()) {
                    Text("I've saved my recovery code")
                }
            } else {
                if (isRecoveryReset) {
                    OutlinedTextField(value = recovery, onValueChange = { recovery = it.uppercase().take(24) },
                        label = { Text("Recovery code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                }
                val submitOwnerPin: (String) -> Unit = { candidate ->
                    if (mode == "unlock" && candidate.length in 6..12) {
                        onError("")
                        val failure = onVerify(candidate)
                        if (failure == null) onUnlock() else onError(failure)
                    }
                }
                OutlinedTextField(value = pin, onValueChange = { entered ->
                    val next = entered.filter(Char::isDigit).take(12)
                    pin = next
                    val expectedLength = com.aetherai.app.data.OwnerAccessController.expectedPinLength(context)
                    if (mode == "unlock" && expectedLength in 6..12 && next.length == expectedLength) {
                        submitOwnerPin(next)
                    }
                },
                    label = { Text(if (mode == "unlock") "Owner PIN" else "New owner PIN") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword,
                        imeAction = if (mode == "unlock") ImeAction.Done else ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitOwnerPin(pin) }),
                    modifier = Modifier.fillMaxWidth())
                if (mode != "unlock") {
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = confirm, onValueChange = { confirm = it.filter(Char::isDigit).take(12) },
                        label = { Text("Confirm PIN") }, singleLine = true, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                }
                if (errorText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(errorText, color = Color(0xFFFF9B9B), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    onError("")
                    if (mode == "unlock") {
                        val failure = onVerify(pin)
                        if (failure == null) onUnlock() else onError(failure)
                    } else if (!com.aetherai.app.data.OwnerAccessPolicy.isValidPin(pin)) {
                        onError("Choose a PIN containing 6–12 digits.")
                    } else if (pin != confirm) {
                        onError("The PIN entries do not match.")
                    } else if (mode == "setup") {
                        val code = onRegister(pin)
                        if (code == null) onError("Secure owner registration failed. Check Android Keystore availability and try again.") else recoveryCode = code
                    } else {
                        val code = onRecover(recovery, pin)
                        if (code == null) onError("Recovery code is incorrect, expired by lockout, or secure storage is unavailable.") else recoveryCode = code
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (mode == "unlock") "Unlock NOUS" else if (mode == "setup") "Create owner security" else "Reset PIN") }
                if (configured && mode == "unlock") {
                    TextButton(onClick = { mode = "recover"; pin = ""; confirm = ""; onError("") }) { Text("Forgot PIN? Use recovery code", color = Cyan) }
                } else if (configured && isRecoveryReset) {
                    TextButton(onClick = { mode = "unlock"; recovery = ""; pin = ""; confirm = ""; onError("") }) { Text("Back to owner PIN", color = Cyan) }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("Owner security is local to this device. Your PIN is never sent to an AI provider.", color = Muted, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

private fun saveBitmapToGallery(context: android.content.Context, bitmap: android.graphics.Bitmap, displayTitle: String): Result<String> {
    return runCatching {
        val cleanName = displayTitle.replace(Regex("[^A-Za-z0-9._-]"), "_").take(36).ifBlank { "nous_image" }
        val fileName = "${cleanName}_${System.currentTimeMillis()}.png"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(android.provider.MediaStore.Images.Media.RELATIVE_PATH, android.os.Environment.DIRECTORY_PICTURES + "/NOUS")
                put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Unable to create gallery entry.")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)) { "Failed to encode PNG." }
                } ?: error("Unable to open gallery output stream.")
                values.clear()
                values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
            "Saved to Pictures/NOUS/$fileName"
        } else {
            @Suppress("DEPRECATION")
            val picsDir = java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES), "NOUS").apply { mkdirs() }
            val outFile = java.io.File(picsDir, fileName)
            java.io.FileOutputStream(outFile).use { out ->
                check(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)) { "Failed to encode PNG." }
            }
            "Saved to ${outFile.absolutePath}"
        }
    }
}

@Composable
private fun GuestSessionTopBar(remainingSeconds: Long, onEnd: () -> Unit) {
    val minutes = (remainingSeconds.coerceAtLeast(0L) / 60L)
    val seconds = remainingSeconds.coerceAtLeast(0L) % 60L
    Row(
        Modifier.fillMaxWidth().background(LocalNousUi.current.bgColor).padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        NousLogoMark(size = 32.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("Temporary Guest Session", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Chat only · owner data protected · ${String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)} remaining", color = Muted, fontSize = 10.sp)
        }
        TextButton(onClick = onEnd) { Text("End session", color = Cyan, fontWeight = FontWeight.SemiBold) }
    }
    HorizontalDivider(color = Color(0xFF202B43))
}

@Composable
private fun NousBusyMark(isActive: Boolean) {
    val shouldAnimate = com.aetherai.app.data.BusyMarkMotionPolicy.shouldAnimate(
        isActive = isActive,
        systemAnimationsEnabled = ValueAnimator.areAnimatorsEnabled()
    )
    if (shouldAnimate) {
        val transition = rememberInfiniteTransition(label = "nous-busy-mark")
        val alpha by transition.animateFloat(
            initialValue = 0.62f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 950),
                repeatMode = RepeatMode.Reverse
            ),
            label = "nous-busy-mark-alpha"
        )
        Box(
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { this.alpha = alpha }
                .semantics { contentDescription = "NOUS is working" },
            contentAlignment = Alignment.Center
        ) {
            NousLogoMark(size = 18.dp)
        }
    } else {
        Box(
            modifier = Modifier
                .size(22.dp)
                .semantics { contentDescription = "NOUS is working" },
            contentAlignment = Alignment.Center
        ) {
            NousLogoMark(size = 18.dp)
        }
    }
}

@Composable
private fun ChatTopBar(title:String,hasMessages:Boolean,isExpanded:Boolean,responseTextScale:Float=1f,onSetResponseTextScale:(Float)->Unit={},routingMode:String="auto",onSelectRoutingMode:(String)->Unit={},onNewChat:()->Unit,onHistory:()->Unit,onNavigateTab:(String)->Unit,onSettings:()->Unit,onCopyChat:()->Unit,onExport:()->Unit,onLock:()->Unit={},onGrantGuest:()->Unit={},onToggleExpand:()->Unit) {
    val ui = LocalNousUi.current
    var menu by remember { mutableStateOf(false) }
    var showResponseModeOptions by remember { mutableStateOf(false) }
    var showTextSizeOptions by remember { mutableStateOf(false) }
    fun dismissMenu() {
        menu = false
        showResponseModeOptions = false
        showTextSizeOptions = false
    }
    val responseModeLabel = com.aetherai.app.data.ChatScreenPolicy.routingModeLabel(routingMode)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ui.bgColor)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
        // The identity mark stands on its own: no rotating halo, enclosing ring or particles.
        NousAetherSigil(size = 36.dp, accent = ui.accentColor, secondary = ui.primaryColor, animated = com.aetherai.app.data.BusyMarkMotionPolicy.shouldAnimateSigil(ValueAnimator.areAnimatorsEnabled()))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text("NOUS", color = ui.textPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = 1.0.sp)
            Text("Your assistant", color = ui.textMuted, fontSize = 11.sp, maxLines = 1)
        }
        IconButton(
            onClick = { menu = true },
            modifier = Modifier.size(48.dp).semantics { contentDescription = "More options" }
        ) {
            NousOriginalGlyph(type = NousOriginalGlyphType.MORE, tint = ui.textPrimary, size = 22.dp)
        }
        DropdownMenu(expanded = menu, onDismissRequest = { dismissMenu() }) {
            DropdownMenuItem(text = { Text("New chat") }, leadingIcon = { Icon(Icons.Default.Add, null) }, onClick = { dismissMenu(); onNewChat() })
            DropdownMenuItem(text = { Text("Conversation history") }, leadingIcon = { Icon(Icons.Default.History, null) }, onClick = { dismissMenu(); onHistory() })
            DropdownMenuItem(text = { Text("Explore") }, leadingIcon = { Icon(Icons.Default.Explore, null) }, onClick = { dismissMenu(); onNavigateTab("Explore") })
            DropdownMenuItem(text = { Text("Phone tools") }, leadingIcon = { Icon(Icons.Default.Build, null) }, onClick = { dismissMenu(); onNavigateTab("Tools") })
            DropdownMenuItem(text = { Text("Connected agents") }, onClick = { dismissMenu(); onNavigateTab("Agents") })
            DropdownMenuItem(
                text = { Text("Response text · ${(responseTextScale * 100).toInt()}%") },
                trailingIcon = { Icon(if (showTextSizeOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = if (showTextSizeOptions) "Collapse response text controls" else "Show response text controls") },
                onClick = {
                    showTextSizeOptions = !showTextSizeOptions
                    showResponseModeOptions = false
                }
            )
            DropdownMenuItem(
                text = { Text("Response mode · ${responseModeLabel}") },
                trailingIcon = { Icon(if (showResponseModeOptions) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = if (showResponseModeOptions) "Collapse response mode controls" else "Show response mode controls") },
                onClick = {
                    showResponseModeOptions = !showResponseModeOptions
                    showTextSizeOptions = false
                }
            )
            if (showResponseModeOptions) {
                listOf(
                    "auto" to "Smart",
                    "free_only" to "Free Only",
                    "speed" to "Fastest",
                    "reasoning" to "Reasoning"
                ).forEach { (modeKey, modeLabel) ->
                    DropdownMenuItem(
                        modifier = Modifier.semantics {
                            stateDescription = if (responseModeLabel == modeLabel) "Selected" else "Not selected"
                        },
                        text = { Text("${modeLabel}${if (responseModeLabel == modeLabel) " · selected" else ""}") },
                        onClick = {
                            dismissMenu()
                            onSelectRoutingMode(modeKey)
                        }
                    )
                }
            }
            if (showTextSizeOptions) {
                DropdownMenuItem(
                    text = { Text("    Smaller text") },
                    enabled = responseTextScale > 0.8f,
                    onClick = { dismissMenu(); onSetResponseTextScale(com.aetherai.app.data.ChatScreenPolicy.scaleResponseText(responseTextScale, 1f / 1.12f)) }
                )
                DropdownMenuItem(
                    text = { Text("    Larger text") },
                    enabled = responseTextScale < 2.4f,
                    onClick = { dismissMenu(); onSetResponseTextScale(com.aetherai.app.data.ChatScreenPolicy.scaleResponseText(responseTextScale, 1.12f)) }
                )
                DropdownMenuItem(
                    text = { Text("    Reset to 100%") },
                    enabled = responseTextScale != 1f,
                    onClick = { dismissMenu(); onSetResponseTextScale(1f) }
                )
            }
            DropdownMenuItem(text = { Text(if (isExpanded) "Exit full screen" else "Full-screen chat") }, leadingIcon = { Icon(Icons.Default.Fullscreen, null) }, onClick = { dismissMenu(); onToggleExpand() })
            if (hasMessages) {
                DropdownMenuItem(text = { Text("Copy conversation") }, leadingIcon = { Icon(Icons.Default.ContentCopy, null) }, onClick = { dismissMenu(); onCopyChat() })
                DropdownMenuItem(text = { Text("Export conversation") }, leadingIcon = { Icon(Icons.Default.FileDownload, null) }, onClick = { dismissMenu(); onExport() })
            }
            HorizontalDivider()
            DropdownMenuItem(text = { Text("Settings & models") }, leadingIcon = { Icon(Icons.Default.Tune, null) }, onClick = { dismissMenu(); onSettings() })
            DropdownMenuItem(text = { Text("Grant temporary guest access") }, leadingIcon = { Icon(Icons.Default.PersonAdd, null) }, onClick = { dismissMenu(); onGrantGuest() })
            DropdownMenuItem(text = { Text("Lock NOUS") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, onClick = { dismissMenu(); onLock() })
        }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            ui.accentColor.copy(alpha = 0.32f),
                            ui.primaryColor.copy(alpha = 0.24f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
private fun Header(
    title: String,
    onSettings: () -> Unit,
    canExport: Boolean = false,
    onExport: () -> Unit = {},
    onCopyChat: () -> Unit = {},
    onLock: () -> Unit = {},
    showExpandToggle: Boolean = false,
    isExpanded: Boolean = false,
    onToggleExpand: () -> Unit = {}
) {
    val ui = LocalNousUi.current
    var menuExpanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier.fillMaxWidth().background(ui.bgColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(start = 22.dp, end = 12.dp, top = 14.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "NOUS / WORKSPACE",
                    color = ui.accentColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 2.1.sp
                )
                Text(
                    title.ifBlank { "Workspace" },
                    color = ui.textPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(ui.panelColor.copy(alpha = 0.72f))
                    .border(1.dp, ui.borderColor.copy(alpha = 0.72f), CircleShape)
            ) {
                Icon(Icons.Default.MoreHoriz, contentDescription = "More workspace options", tint = ui.textPrimary)
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                if (showExpandToggle) {
                    DropdownMenuItem(
                        text = { Text(if (isExpanded) "Exit full screen" else "Full-screen view") },
                        leadingIcon = { Icon(Icons.Default.Fullscreen, null) },
                        onClick = { menuExpanded = false; onToggleExpand() }
                    )
                }
                if (canExport) {
                    DropdownMenuItem(
                        text = { Text("Copy conversation + source trace") },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                        onClick = { menuExpanded = false; onCopyChat() }
                    )
                    DropdownMenuItem(
                        text = { Text("Export conversation") },
                        leadingIcon = { Icon(Icons.Default.FileDownload, null) },
                        onClick = { menuExpanded = false; onExport() }
                    )
                    HorizontalDivider()
                }
                DropdownMenuItem(
                    text = { Text("Settings & models") },
                    leadingIcon = { Icon(Icons.Default.Tune, null) },
                    onClick = { menuExpanded = false; onSettings() }
                )
                DropdownMenuItem(
                    text = { Text("Lock NOUS") },
                    leadingIcon = { Icon(Icons.Default.Lock, null) },
                    onClick = { menuExpanded = false; onLock() }
                )
            }
        }
        Box(
            Modifier.fillMaxWidth().height(1.dp).background(
                Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        ui.accentColor.copy(alpha = 0.32f),
                        ui.primaryColor.copy(alpha = 0.24f),
                        Color.Transparent
                    )
                )
            )
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun WelcomeScreen(
    onPrompt: (String) -> Unit,
    onFocusSearch: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    toolsExpanded: Boolean = false,
    onOpenVoice: () -> Unit = {},
    onOpenAttachments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val ui = LocalNousUi.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                ui.accentColor.copy(alpha = 0.22f),
                                ui.primaryColor.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        ),
                        CircleShape
                    )
            )
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                ui.panelColor.copy(alpha = 0.94f),
                                ui.bgColor.copy(alpha = 0.86f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(ui.accentColor.copy(alpha = 0.42f), ui.primaryColor.copy(alpha = 0.28f))
                        ),
                        RoundedCornerShape(34.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                NousLogoMark(size = 68.dp)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "How can I help?",
            modifier = Modifier.semantics { heading() },
            color = ui.textPrimary,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.7).sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(9.dp))
        Text(
            "Ask, create, plan, or get something done.",
            color = ui.textMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    expandedWidth: Boolean = false,
    textScale: Float = 1f,
    onCopy: () -> Unit = {},
    onFeedback: (Boolean) -> Unit = {},
    onCopyDiagnostics: () -> Unit = {},
    onSpeak: () -> Unit = {},
    onShare: () -> Unit = {},
    allowShare: Boolean = true,
    allowFeedback: Boolean = true,
    onNewVariant: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onCopyCode: (String) -> Unit = {},
    onUseCode: ((String, String) -> Unit)? = null,
    onPreviewCode: ((String, String) -> Unit)? = null,
    onSaveCode: ((String, String) -> Unit)? = null,
    onOpenImage: ((androidx.compose.ui.graphics.ImageBitmap, String) -> Unit)? = null
) {
    var routeDetailsExpanded by rememberSaveable(message.id) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        val bubbleMod = Modifier.fillMaxWidth(if (message.fromUser) 0.90f else 1f).widthIn(max = 780.dp)
        val bubbleShape = RoundedCornerShape(if (message.fromUser) 22.dp else 18.dp)
        val assistantBubbleBorder = if (message.fromUser) null else BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(
                    LocalNousUi.current.accentColor.copy(alpha = 0.30f),
                    LocalNousUi.current.primaryColor.copy(alpha = 0.38f),
                    LocalNousUi.current.accentColor.copy(alpha = 0.22f)
                )
            )
        )
        Surface(
            color = if (message.fromUser) LocalNousUi.current.userBubbleColor else LocalNousUi.current.panelColor.copy(alpha = 0.22f),
            shape = bubbleShape,
            border = assistantBubbleBorder,
            shadowElevation = if (message.fromUser) 0.dp else 3.dp,
            modifier = bubbleMod
        ) {
            Column(Modifier.padding(horizontal=if(message.fromUser) 15.dp else 7.dp,vertical=if(message.fromUser) 12.dp else 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                        if(!message.fromUser) NousLogoMark(size=21.dp)
                        Text(text=if(message.fromUser) "YOU" else "NOUS",
                            color=if(message.fromUser) LocalNousUi.current.userBubbleHeaderColor else Cyan,
                            fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
                    }
                    if (!message.fromUser && (message.providerName.isNotBlank() || message.modelId.isNotBlank())) {
                        val badgeLabel = buildString {
                            if (message.didFailOver) append("Fallback → ")
                            if (message.providerName.isNotBlank()) append(message.providerName)
                            if (message.modelId.isNotBlank()) {
                                if (isNotEmpty()) append(" · ")
                                append(message.modelId)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .background(
                                    if (message.didFailOver) NousPalette.DeepPurple else NousPalette.VoidBlack,
                                    RoundedCornerShape(999.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                color = if (message.didFailOver) NousPalette.PearlSilver else NousPalette.SoftLavender,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (!message.fromUser && (message.routingModeLabel.isNotBlank() || message.providerName.isNotBlank() || message.actualProviderName.isNotBlank() || message.routeExecutionTrace.isNotBlank())) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .heightIn(min = 48.dp)
                            .semantics { stateDescription = if (routeDetailsExpanded) "Route details expanded" else "Route details collapsed" }
                            .clickable(role = Role.Button) { routeDetailsExpanded = !routeDetailsExpanded }
                            .padding(vertical = 5.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (routeDetailsExpanded) "Hide route details" else "Route details",
                            color = Muted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            if (message.didFailOver) "Fallback used" else "Route selected",
                            color = if (message.didFailOver) Color(0xFFFFC078) else Muted.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(
                            if (routeDetailsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (routeDetailsExpanded) "Hide route details" else "Show route details",
                            tint = Muted,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    AnimatedVisibility(
                        visible = routeDetailsExpanded,
                        enter = fadeIn(animationSpec = tween(180)) + expandVertically(animationSpec = tween(180)),
                        exit = fadeOut(animationSpec = tween(120)) + shrinkVertically(animationSpec = tween(120))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                        text = "Route: ${message.routingModeLabel} · ${message.eligibleRouteCount} routes eligible · ${if (message.didFailOver) "fallback used" else "first route succeeded"}",
                        color = Muted,
                        fontSize = 10.sp
                    )
                    if (message.plannedRouteOrder.isNotBlank()) {
                        Text("Planned order: ${message.plannedRouteOrder}", color = Muted.copy(alpha = 0.82f), fontSize = 10.sp, maxLines = 2)
                    }
                    val hasProviderExecutionMetadata = message.providerName.isNotBlank() ||
                        message.modelId.isNotBlank() || message.actualProviderName.isNotBlank() ||
                        message.actualModelId.isNotBlank()
                    if (hasProviderExecutionMetadata) {
                        Text(
                            "Requested: ${message.providerName.ifBlank { "not reported" }} · ${message.modelId.ifBlank { "not reported" }}\n" +
                                "Served by: ${message.actualProviderName.ifBlank { "not reported" }} · ${message.actualModelId.ifBlank { "not reported" }}",
                            color = Cyan,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                    if (message.requestId.isNotBlank()) {
                        Text("Request ID: ${message.requestId}", color = Muted, fontSize = 10.sp, maxLines = 2)
                    }
                    val usage = listOfNotNull(
                        message.promptTokens?.let { "in $it" },
                        message.completionTokens?.let { "out $it" },
                        message.totalTokens?.let { "total $it" }
                    ).joinToString(" · ")
                    if (usage.isNotBlank() || message.costCredits.isNotBlank()) {
                        Text(
                            "Usage: ${usage.ifBlank { "tokens unavailable" }}${if (message.costCredits.isNotBlank()) " · Cost ${message.costCredits} credits" else ""}",
                            color = Muted,
                            fontSize = 10.sp
                        )
                    }
                    if (message.routeExecutionTrace.isNotBlank()) {
                        Text("Actual attempts:\n${message.routeExecutionTrace}", color = if (message.didFailOver) Color(0xFFFFC078) else Muted, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 7)
                        TextButton(
                            onClick = onCopyDiagnostics,
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Copy diagnostics", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (message.fallbackReason.isNotBlank()) {
                        Text("Fallback reason: ${message.fallbackReason}", color = Color(0xFFFFC078), fontSize = 10.sp, lineHeight = 14.sp, maxLines = 3)
                    }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                if (message.images.isNotEmpty()) {
                    val imageAttachments = message.images.filter { it.mimeType.startsWith("image/") }
                    val docAttachments = message.images.filter { !it.mimeType.startsWith("image/") }
                    if (imageAttachments.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            imageAttachments.forEach { attachment ->
                                val rawB64 = attachment.dataBase64.ifBlank { attachment.previewBase64 }
                                val preview = remember(rawB64) {
                                    runCatching {
                                        val bytes = Base64.decode(rawB64, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                                    }.getOrNull()
                                }
                                if (preview != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF0D1526))
                                            .clickable(enabled = onOpenImage != null) {
                                                onOpenImage?.invoke(preview, attachment.label.ifBlank { "NOUS Image" })
                                            }
                                    ) {
                                        Image(
                                            bitmap = preview,
                                            contentDescription = attachment.label.ifBlank { "Chat image" },
                                            contentScale = androidx.compose.ui.layout.ContentScale.FillWidth,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 140.dp, max = if (expandedWidth) 460.dp else 320.dp)
                                        )
                                        Surface(
                                            color = Color(0xAA060913),
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                text = "Tap to expand",
                                                color = Cyan,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Surface(color = Color(0xFF243653), shape = RoundedCornerShape(10.dp)) {
                                        Text("Image preview unavailable", color = Cyan, modifier = Modifier.padding(12.dp), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (docAttachments.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            docAttachments.forEach { attachment -> DocChip(attachment.label, attachment.mimeType) }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
                if (message.text.isNotBlank()) {
                    SelectionContainer {
                        if (message.fromUser) {
                            val fs = LocalNousUi.current.fontScale; Text(message.text, color = LocalNousUi.current.textBody, fontSize = (15f * fs).sp, lineHeight = (22f * fs).sp)
                        } else {
                            var messagePinchScale by rememberSaveable(message.id) { mutableStateOf(1f) }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pointerInput(message.id) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            do {
                                                val event = awaitPointerEvent()
                                                val pointers = event.changes.filter { it.pressed }.take(2)
                                                if (pointers.size == 2) {
                                                    val oldX = pointers[0].previousPosition.x - pointers[1].previousPosition.x
                                                    val oldY = pointers[0].previousPosition.y - pointers[1].previousPosition.y
                                                    val newX = pointers[0].position.x - pointers[1].position.x
                                                    val newY = pointers[0].position.y - pointers[1].position.y
                                                    val oldDistance = kotlin.math.sqrt(oldX * oldX + oldY * oldY)
                                                    val newDistance = kotlin.math.sqrt(newX * newX + newY * newY)
                                                    val zoom = if (oldDistance > 0f) newDistance / oldDistance else 1f
                                                    if (zoom.isFinite() && zoom > 0f && zoom != 1f) {
                                                        messagePinchScale = com.aetherai.app.data.ChatScreenPolicy.scaleResponseText(messagePinchScale, zoom)
                                                    }
                                                    event.changes.forEach { it.consume() }
                                                }
                                            } while (event.changes.any { it.pressed })
                                        }
                                    }
                                    .pointerInput(message.id) {
                                        detectTapGestures(onDoubleTap = { messagePinchScale = 1f })
                                    }
                            ) {
                                RichMessageText(
                                    text = message.text,
                                    textScale = textScale * messagePinchScale,
                                    onCopyCode = onCopyCode,
                                    onUseCode = onUseCode,
                                    onPreviewCode = onPreviewCode,
                                    onSaveCode = onSaveCode,
                                    onOpenImage = onOpenImage
                                )
                            }
                        }
                    }
                }
                if (message.text.isNotBlank()) {
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) { NousCustomIcon(type = NousIconType.COPY, tint = Muted, size = 17.dp) }
                        if (!message.fromUser) {
                            IconButton(onClick=onSpeak,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.SPEAK,tint=Muted,size=17.dp)}
                            if (allowShare) IconButton(onClick=onShare,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.SHARE,tint=Muted,size=17.dp)}
                            if (allowFeedback) {
                                IconButton(onClick={onFeedback(true)},modifier=Modifier.size(34.dp)){Icon(Icons.Default.ThumbUp,contentDescription="Helpful response",tint=Muted,modifier=Modifier.size(16.dp))}
                                IconButton(onClick={onFeedback(false)},modifier=Modifier.size(34.dp)){Icon(Icons.Default.ThumbDown,contentDescription="Not helpful response",tint=Muted,modifier=Modifier.size(16.dp))}
                            }
                            if(onRetry!=null) IconButton(onClick=onRetry,modifier=Modifier.size(34.dp)){NousCustomIcon(type=NousIconType.RETRY,tint=Muted,size=17.dp)}
                            if (onNewVariant != null) {
                                TextButton(
                                    onClick = onNewVariant,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("New Variant", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    enabled: Boolean,
    isBusy: Boolean = false,
    onStop: () -> Unit = {},
    onVoice: () -> Unit,
    onPickImages: () -> Unit = {},
    onPickFiles: () -> Unit = {},
    onOpenTools: () -> Unit = {},
    toolsExpanded: Boolean = false,
    pendingImages: List<ImageAttachment>,
    onRemoveImage: (Int) -> Unit,
    focusRequester: FocusRequester = remember { FocusRequester() },
    compactMode: Boolean = false,
    allowAttachments: Boolean = true,
    allowTools: Boolean = true,
    modifier: Modifier = Modifier
) {
    var actionMenuExpanded by remember { mutableStateOf(false) }
    val ui = LocalNousUi.current
    Surface(
        color = ui.panelColor.copy(alpha = 0.97f),
        shape = RoundedCornerShape(if (compactMode) 22.dp else 28.dp),
        shadowElevation = 8.dp,
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                listOf(
                    ui.accentColor.copy(alpha = 0.50f),
                    ui.borderColor.copy(alpha = 0.76f),
                    ui.primaryColor.copy(alpha = 0.38f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (compactMode) 12.dp else 20.dp, vertical = if (compactMode) 7.dp else 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            if (pendingImages.isNotEmpty()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${pendingImages.size}/$MAX_IMAGES_PER_PROMPT attachments",
                        color = ui.accentColor,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("Tap × to remove", color = ui.textMuted, fontSize = 10.sp)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pendingImages.forEachIndexed { index, image ->
                        Box {
                            val bytes = remember(image.previewBase64) { Base64.decode(image.previewBase64, Base64.DEFAULT) }
                            val bitmap = remember(image.previewBase64) { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }
                            if (!image.mimeType.startsWith("image/")) {
                                DocChip(image.label, image.mimeType)
                            } else if (bitmap != null) {
                                Image(
                                    bitmap,
                                    contentDescription = "Selected image ${index + 1}",
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(ui.bgColor)
                                )
                            }
                            IconButton(
                                onClick = { onRemoveImage(index) },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(25.dp)
                                    .background(Color(0xDD0B1020), CircleShape)
                            ) {
                                NousVectorIcon(icon = NousExtraIcon.CLEAR, tint = Color.White, size = 13.dp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (shouldShowComposerActionMenu(allowAttachments, allowTools, enabled)) {
                    Box {
                        IconButton(
                            onClick = { actionMenuExpanded = true },
                            enabled = enabled,
                            modifier = Modifier
                                .size(48.dp)
                                .semantics { contentDescription = "Attachments and tools" }
                                .clip(CircleShape)
                                .background(ui.bgColor.copy(alpha = 0.62f))
                        ) {
                            NousVectorIcon(
                                icon = if (toolsExpanded) NousExtraIcon.CLEAR else NousExtraIcon.ADD,
                                tint = if (toolsExpanded) ui.accentColor else ui.textPrimary,
                                size = 21.dp
                            )
                        }
                        DropdownMenu(
                            expanded = actionMenuExpanded,
                            onDismissRequest = { actionMenuExpanded = false }
                        ) {
                            if (allowAttachments) {
                                DropdownMenuItem(
                                    text = { Text("Photos and images") },
                                    leadingIcon = { Icon(Icons.Default.Image, null) },
                                    onClick = { actionMenuExpanded = false; onPickImages() }
                                )
                                DropdownMenuItem(
                                    text = { Text("Files and documents") },
                                    leadingIcon = { Icon(Icons.Default.Description, null) },
                                    onClick = { actionMenuExpanded = false; onPickFiles() }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Voice input") },
                                leadingIcon = { Icon(Icons.Default.Mic, null) },
                                onClick = { actionMenuExpanded = false; onVoice() }
                            )
                            if (allowTools) {
                                DropdownMenuItem(
                                    text = { Text("Tools and shortcuts") },
                                    leadingIcon = { Icon(Icons.Default.Build, null) },
                                    onClick = { actionMenuExpanded = false; onOpenTools() }
                                )
                            }
                        }
                    }
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .padding(horizontal = 5.dp, vertical = 12.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        color = ui.textPrimary,
                        fontSize = (16f * ui.fontScale).sp
                    ),
                    cursorBrush = Brush.linearGradient(listOf(ui.accentColor, ui.primaryColor)),
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    decorationBox = { inner ->
                        if (value.isEmpty()) {
                            Text("Message NOUS", color = ui.textMuted, fontSize = (16f * ui.fontScale).sp)
                        }
                        inner()
                    }
                )
                if (value.isNotEmpty()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        enabled = enabled,
                        modifier = Modifier.size(48.dp)
                    ) {
                        NousVectorIcon(icon = NousExtraIcon.CLEAR, tint = ui.textMuted, size = 16.dp)
                    }
                }
                if (isBusy) {
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Stop response" }
                            .background(Color(0xFFB32632), CircleShape)
                    ) {
                        NousVectorIcon(icon = NousExtraIcon.STOP, tint = Color.White, size = 18.dp)
                    }
                } else if (shouldShowComposerSendAction(value.isNotBlank(), pendingImages.isNotEmpty())) {
                    IconButton(
                        onClick = onSend,
                        enabled = enabled,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Send message" }
                            .background(
                                Brush.linearGradient(listOf(ui.accentColor, ui.primaryColor)),
                                CircleShape
                            )
                    ) {
                        NousCustomIcon(type = NousIconType.SEND, tint = Color.White, size = 19.dp)
                    }
                } else {
                    IconButton(
                        onClick = onVoice,
                        enabled = enabled,
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = "Voice input" }
                    ) {
                        NousCustomIcon(type = NousIconType.MIC, tint = ui.textPrimary, size = 20.dp)
                    }
                }
            }
        }
    }
}

internal fun shouldShowComposerSendAction(hasText: Boolean, hasAttachments: Boolean): Boolean =
    hasText || hasAttachments

internal fun shouldShowComposerActionMenu(
    allowAttachments: Boolean,
    allowTools: Boolean,
    enabled: Boolean
): Boolean = allowAttachments || allowTools || enabled

private data class ToolShortcutItem(
    val title: String,
    val subtitle: String,
    val category: String,
    val badge: String? = null,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun ToolsScreen(
    agentToolRuntime: com.aetherai.app.agent.NousAgentToolRuntime?,
    guestMode: Boolean,
    onCopyInventory: () -> Unit,
    flashlightEnabled: Boolean,
    speakPhoneCommands: Boolean,
    onToggleSpeakPhoneCommands: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onVoiceCommand: () -> Unit,
    onInsertPrompt: (String) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onOpenSocialHub: () -> Unit,
    onOpenAppFactory: () -> Unit,
    onOpenLocalModelGuide: () -> Unit = {},
    onOpenTriggerManager: () -> Unit = {},
    onOpenDeepControl: () -> Unit = {},
    onOpenSkillPacks: () -> Unit = {},
    onPickLocalDocForQa: () -> Unit = {},
    onReportError: (String) -> Unit
) {
    val context = LocalContext.current
    var pickerTitle by remember { mutableStateOf<String?>(null) }
    var pickerChoices by remember { mutableStateOf<List<DeviceCapabilities.InstalledAppChoice>>(emptyList()) }
    var pickerEmptyHint by remember { mutableStateOf("") }

    val installedNotebooks = remember {
        val byPkg = DeviceCapabilities.findInstalledAppsByPackages(context, DeviceCapabilities.notebookPackages)
        val byEdit = DeviceCapabilities.findInstalledAppsByAction(
            context,
            Intent(Intent.ACTION_EDIT).apply { type = "text/plain" }
        )
        (byPkg + byEdit).distinctBy { it.packageName }
    }
    val installedTerminals = remember {
        DeviceCapabilities.findInstalledAppsByPackages(context, DeviceCapabilities.terminalPackages)
    }
    val installedOfficeApps = remember {
        val byPkg = DeviceCapabilities.findInstalledAppsByPackages(context, DeviceCapabilities.officePackages)
        val byPdf = DeviceCapabilities.findInstalledAppsByAction(
            context,
            Intent(Intent.ACTION_VIEW).apply { type = "application/pdf" }
        )
        (byPkg + byPdf).distinctBy { it.packageName }
    }

    fun openAppGroup(
        groupTitle: String,
        apps: List<DeviceCapabilities.InstalledAppChoice>,
        emptyFallbackHint: String,
        fallbackAction: (() -> Unit)? = null
    ) {
        when {
            apps.size == 1 -> {
                if (!DeviceCapabilities.launchPackageApp(context, apps.first().packageName)) {
                    onReportError("Could not launch ${apps.first().label}.")
                }
            }
            apps.size > 1 -> {
                pickerTitle = groupTitle
                pickerChoices = apps
                pickerEmptyHint = emptyFallbackHint
            }
            fallbackAction != null -> fallbackAction()
            else -> {
                pickerTitle = groupTitle
                pickerChoices = emptyList()
                pickerEmptyHint = emptyFallbackHint
            }
        }
    }

    val allTools = listOf(
        // Productivity, Research & Writing Apps
        ToolShortcutItem(
            title = "Notebook & Notes",
            subtitle = if (installedNotebooks.isEmpty()) "Open notes app or start structured research notes in Chat"
            else "Launch installed notes app (${installedNotebooks.joinToString(", ") { it.label }})",
            category = "Research, Writing & Office",
            badge = if (installedNotebooks.isNotEmpty()) "${installedNotebooks.size} Found" else "Built-In",
            icon = Icons.Default.EditNote,
            onClick = {
                openAppGroup(
                    groupTitle = "Choose Notebook App",
                    apps = installedNotebooks,
                    emptyFallbackHint = "No dedicated notes app detected (Keep, Obsidian, Notion, Joplin, Samsung Notes). Opening scratchpad prompt in Chat.",
                    fallbackAction = {
                        onInsertPrompt("Create a structured research notebook page with Key Findings, Sources, Action Items, and Open Questions on: ")
                    }
                )
            }
        ),
        ToolShortcutItem(
            title = "Terminal & Shell",
            subtitle = if (installedTerminals.isEmpty()) "No terminal app found (Termux, JuiceSSH, Acode) — open shell helper"
            else "Launch terminal / SSH client (${installedTerminals.joinToString(", ") { it.label }})",
            category = "Research, Writing & Office",
            badge = if (installedTerminals.isNotEmpty()) "${installedTerminals.size} Found" else "CLI Helper",
            icon = Icons.Default.Terminal,
            onClick = {
                openAppGroup(
                    groupTitle = "Choose Terminal / Code App",
                    apps = installedTerminals,
                    emptyFallbackHint = "No terminal app installed (such as Termux, ConnectBot, or Acode). Inserting a shell command helper in Chat.",
                    fallbackAction = {
                        onInsertPrompt("Write and explain the exact shell / Termux commands to accomplish: ")
                    }
                )
            }
        ),
        ToolShortcutItem(
            title = "Office Suite & Docs",
            subtitle = if (installedOfficeApps.isEmpty()) "Open document viewer or draft a formatted report in Chat"
            else "Select installed office/PDF app (${installedOfficeApps.take(3).joinToString(", ") { it.label }})",
            category = "Research, Writing & Office",
            badge = if (installedOfficeApps.isNotEmpty()) "${installedOfficeApps.size} Found" else "Docs",
            icon = Icons.Default.Description,
            onClick = {
                openAppGroup(
                    groupTitle = "Choose Office / Document App",
                    apps = installedOfficeApps,
                    emptyFallbackHint = "No Office suite detected (Google Docs/Sheets, Microsoft 365, WPS, Collabora). Starting an executive document draft in Chat.",
                    fallbackAction = {
                        onInsertPrompt("Draft a polished, publication-ready document with headings, summary table, and citations about: ")
                    }
                )
            }
        ),
        ToolShortcutItem(
            title = "Academic & Web Research",
            subtitle = "Open Google Scholar in browser or launch deep multi-source research mode",
            category = "Research, Writing & Office",
            badge = "Scholar",
            icon = Icons.Default.TravelExplore,
            onClick = {
                DeviceCapabilities.openBrowserSearch(context, "https://scholar.google.com")
            }
        ),
        ToolShortcutItem(
            title = "Literature & Citation Synthesis",
            subtitle = "Insert a structured research synthesis, literature review, and APA/IEEE citation prompt",
            category = "Research, Writing & Office",
            badge = "Writing",
            icon = Icons.Default.MenuBook,
            onClick = {
                onInsertPrompt("Conduct a thorough literature synthesis with key claims, counterarguments, methodology caveats, and formatted citations for: ")
            }
        ),
        ToolShortcutItem(
            title = "Device Files & Downloads",
            subtitle = "Browse local storage, PDFs, Markdown files, and NOUS system backup files",
            category = "Research, Writing & Office",
            badge = "Storage",
            icon = Icons.Default.FolderOpen,
            onClick = {
                if (!DeviceCapabilities.openFileManagerApp(context)) {
                    onReportError("Could not open device file manager.")
                }
            }
        ),
        ToolShortcutItem(
            title = "Triggers & Inbox Watcher",
            subtitle = "Manage notification/email trigger rules, pending reply approvals, and Notification Access",
            category = "Automation, Connectors & Control",
            badge = "Automation",
            icon = Icons.Default.NotificationsActive,
            onClick = onOpenTriggerManager
        ),
        ToolShortcutItem(
            title = "Deep Phone Control & Locks",
            subtitle = "Conscious opt-in switches for Screen UI automation, Media controls, Cron heartbeat & Default Assistant",
            category = "Automation, Connectors & Control",
            badge = "Opt-In Guard",
            icon = Icons.Default.Security,
            onClick = onOpenDeepControl
        ),
        ToolShortcutItem(
            title = "Skill Packs, MCP & Playbooks",
            subtitle = "Reusable slash-command skill packs (/android-fix, /docs, /clip), remote MCP connectors & UI playbooks",
            category = "Automation, Connectors & Control",
            badge = "Plugins",
            icon = Icons.Default.Extension,
            onClick = onOpenSkillPacks
        ),
        ToolShortcutItem(
            title = "Local File & Note Q&A",
            subtitle = "Attach local .txt, .md, .json, .csv, or .pdf files on-device for grounded Q&A",
            category = "Research, Writing & Office",
            badge = "Local RAG",
            icon = Icons.Default.FindInPage,
            onClick = onPickLocalDocForQa
        ),
        ToolShortcutItem(
            title = "Offline Local AI Guide & Sizes",
            subtitle = "Inspect your phone's RAM/SoC, compare .litertlm model sizes (289 MB – 3.9 GB), and import offline models",
            category = "Research, Writing & Office",
            badge = "Offline AI",
            icon = Icons.Default.Memory,
            onClick = onOpenLocalModelGuide
        ),
        ToolShortcutItem(
            title = "GitHub App Factory",
            subtitle = "Generate and push Android/Kotlin project files directly to your GitHub repository",
            category = "Research, Writing & Office",
            badge = "Builder",
            icon = Icons.Default.Build,
            onClick = onOpenAppFactory
        ),

        // Hardware, Sensors & Phone Utilities
        ToolShortcutItem(
            title = "Voice Command",
            subtitle = "Speak hands-free commands to trigger device actions or dictate prompts",
            category = "Device Hardware & Sensors",
            badge = "Hands-Free",
            icon = Icons.Default.Mic,
            onClick = onVoiceCommand
        ),
        ToolShortcutItem(
            title = if (flashlightEnabled) "Flashlight (Active)" else "Flashlight Torch",
            subtitle = "Toggle the rear camera LED flashlight on or off with haptic feedback",
            category = "Device Hardware & Sensors",
            badge = if (flashlightEnabled) "ON" else "OFF",
            icon = Icons.Default.FlashlightOn,
            onClick = onToggleFlashlight
        ),
        ToolShortcutItem(
            title = "GPS Coordinates & Nearby",
            subtitle = "Read live GPS latitude/longitude and query nearby places or local context",
            category = "Device Hardware & Sensors",
            badge = "GPS",
            icon = Icons.Default.LocationOn,
            onClick = {
                if (!DeviceCapabilities.hasLocationPermission(context)) {
                    onRequestLocationPermission()
                } else {
                    val loc = DeviceCapabilities.readCurrentLocation(context)
                    val msg = loc?.let { "What is at my current GPS location (${it.formattedLine()})?" }
                        ?: "Check my current GPS location and help me locate nearby services."
                    onInsertPrompt(msg)
                }
            }
        ),
        ToolShortcutItem(
            title = "Battery, Network & System",
            subtitle = "Inspect battery level, charging state, Wi-Fi/5G signal, and device health",
            category = "Device Hardware & Sensors",
            badge = "Telemetry",
            icon = Icons.Default.BatteryChargingFull,
            onClick = {
                val sys = DeviceCapabilities.readSystemStatus(context).formattedSummary()
                onInsertPrompt("Device status: $sys. Summarize my phone health and connectivity.")
            }
        ),
        ToolShortcutItem(
            title = "Device Clock & Schedule",
            subtitle = "Capture exact local date/time and plan reminders or daily schedules",
            category = "Device Hardware & Sensors",
            icon = Icons.Default.Schedule,
            onClick = {
                val clockStr = DeviceCapabilities.formatCurrentClock()
                android.widget.Toast.makeText(context, clockStr, android.widget.Toast.LENGTH_SHORT).show()
                onInsertPrompt("Current time is $clockStr. Help me check my schedule or set a reminder.")
            }
        ),
        ToolShortcutItem(
            title = "Calendar & Events",
            subtitle = "Open your Android Calendar app to inspect upcoming dates and deadlines",
            category = "Device Hardware & Sensors",
            icon = Icons.Default.Event,
            onClick = {
                if (!DeviceCapabilities.openCalendarApp(context)) {
                    onReportError("No calendar app found on this device.")
                }
            }
        ),
        ToolShortcutItem(
            title = "Calculator & Math",
            subtitle = "Launch the system calculator for quick arithmetic and unit checks",
            category = "Device Hardware & Sensors",
            icon = Icons.Default.Calculate,
            onClick = {
                if (!DeviceCapabilities.openCalculatorApp(context)) {
                    onReportError("No calculator app found on this device.")
                }
            }
        ),

        // Communications & System Settings
        ToolShortcutItem(
            title = "Phone Dialer",
            subtitle = "Open the phone keypad or prepare a call directly from NOUS",
            category = "Communications & System",
            icon = Icons.Default.Phone,
            onClick = { DeviceCapabilities.openDialer(context, "") }
        ),
        ToolShortcutItem(
            title = "SMS / Text Messages",
            subtitle = "Open your default messaging app to compose or check text threads",
            category = "Communications & System",
            icon = Icons.Default.Sms,
            onClick = { DeviceCapabilities.openSmsComposer(context) }
        ),
        ToolShortcutItem(
            title = "Contacts Lookup",
            subtitle = "Search saved contacts on your phone to draft messages or calls",
            category = "Communications & System",
            icon = Icons.Default.Contacts,
            onClick = {
                if (!DeviceCapabilities.hasContactsPermission(context)) {
                    onRequestContactsPermission()
                } else {
                    val topContacts = DeviceCapabilities.searchContacts(context, "", 5)
                    onInsertPrompt(
                        if (topContacts.isNotEmpty()) "My saved contacts include: ${topContacts.joinToString("; ")}."
                        else "No contacts found on device."
                    )
                }
            }
        ),
        ToolShortcutItem(
            title = "Email Client",
            subtitle = "Launch your installed email app to review or send messages",
            category = "Communications & System",
            icon = Icons.Default.Email,
            onClick = { DeviceCapabilities.openEmailApp(context) }
        ),
        ToolShortcutItem(
            title = "Social Hub Session",
            subtitle = "Open persistent browser sessions for social workflows and account tools",
            category = "Communications & System",
            icon = Icons.Default.Public,
            onClick = onOpenSocialHub
        ),
        ToolShortcutItem(
            title = "Alarms & Timers",
            subtitle = "Open the system Clock app to set alarms, countdowns, or stopwatches",
            category = "Communications & System",
            icon = Icons.Default.Alarm,
            onClick = { DeviceCapabilities.openClockApp(context) }
        ),
        ToolShortcutItem(
            title = "Ringer & Volume Check",
            subtitle = "Check current ringer/silent/vibrate mode and audio profile",
            category = "Communications & System",
            icon = Icons.Default.VolumeUp,
            onClick = {
                val mode = DeviceCapabilities.adjustVolume(context, AudioManager.ADJUST_SAME)
                android.widget.Toast.makeText(context, "Ringer mode: $mode", android.widget.Toast.LENGTH_SHORT).show()
            }
        ),
        ToolShortcutItem(
            title = "Wi-Fi & Network Settings",
            subtitle = "Jump straight to Android Wi-Fi and internet connection controls",
            category = "Communications & System",
            icon = Icons.Default.Wifi,
            onClick = { DeviceCapabilities.openSystemSettings(context, Settings.ACTION_WIFI_SETTINGS) }
        )
    )

    val preferredOrder = listOf(
        "Automation, Connectors & Control",
        "Research, Writing & Office",
        "Device Hardware & Sensors",
        "Communications & System"
    )
    val categories = preferredOrder.filter { cat -> allTools.any { it.category == cat } } +
        allTools.map { it.category }.distinct().filterNot { it in preferredOrder }
    var expandedToolCategory by remember { mutableStateOf(categories.firstOrNull().orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text("Tools & Utilities", color = OnInk, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Launch installed apps, research utilities, and phone hardware shortcuts",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
            FilterChip(
                selected = speakPhoneCommands,
                onClick = onToggleSpeakPhoneCommands,
                leadingIcon = {
                    Icon(
                        Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = { Text(if (speakPhoneCommands) "TTS ON" else "TTS OFF", fontSize = 11.sp) }
            )
        }

        val registeredAgentTools = agentToolRuntime?.registry?.listTools().orEmpty().sortedBy { it.name }
        val activeOwnerSession = if (guestMode) "" else agentToolRuntime?.currentOwnerSessionId().orEmpty()
        Surface(
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, LocalNousUi.current.borderColor.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                Modifier.fillMaxWidth().padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("NOUS agent runtime", color = OnInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${registeredAgentTools.size} registered handlers · ${com.aetherai.app.data.NousCapabilityRegistry.all.size} declared Android access surfaces · ${allTools.size} local shortcuts",
                            color = Muted, fontSize = 11.sp
                        )
                    }
                    Surface(color = LocalNousUi.current.highlightColor, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            if (guestMode) "GUEST LIMITED" else if (activeOwnerSession.isNotBlank()) "OWNER SESSION" else "LOCKED",
                            color = Cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
                if (registeredAgentTools.isEmpty()) {
                    Text("The agent tool runtime is not initialized; no registered handler list is available.", color = Muted, fontSize = 12.sp)
                } else {
                    registeredAgentTools.forEach { spec ->
                        val executable = activeOwnerSession.isNotBlank() &&
                            agentToolRuntime?.registry?.isExecutableForOwner(spec.name, activeOwnerSession) == true
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(spec.name, color = OnInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("${spec.description} · ${spec.risk}" + if (spec.requiresApproval) " · owner approval required" else "", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                            }
                            Text(
                                when {
                                    guestMode -> "Guest blocked"
                                    executable && spec.requiresApproval -> "Approval per action"
                                    executable -> "Ready"
                                    activeOwnerSession.isBlank() -> "Locked"
                                    spec.availability == com.aetherai.app.agent.AgentToolAvailability.NEEDS_CONNECTION -> "Connect"
                                    spec.availability == com.aetherai.app.agent.AgentToolAvailability.NEEDS_PERMISSION -> "Permission"
                                    spec.availability == com.aetherai.app.agent.AgentToolAvailability.BLOCKED -> "Blocked"
                                    else -> "Unavailable"
                                },
                                color = if (executable) Cyan else Muted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Text(
                    "Declared Android access surfaces are not proof of granted permissions or complete tool implementations. NOUS checks owner access, capability grants and action approval separately.",
                    color = Muted, fontSize = 10.sp, lineHeight = 14.sp
                )
                OutlinedButton(
                    onClick = onCopyInventory,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text("Copy full capability inventory", fontSize = 12.sp)
                }
            }
        }

        categories.forEach { category ->
            val categoryTools = allTools.filter { it.category == category }
            val expanded = expandedToolCategory == category
            Surface(
                color = Panel,
                shape = RoundedCornerShape(13.dp),
                border = BorderStroke(1.dp, LocalNousUi.current.borderColor.copy(alpha = 0.48f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .clickable {
                                expandedToolCategory = if (expanded) "" else category
                            }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                category,
                                color = if (expanded) Cyan else OnInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("${categoryTools.size} available shortcuts", color = Muted, fontSize = 10.sp)
                        }
                        Icon(
                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse $category" else "Expand $category",
                            tint = if (expanded) Cyan else Muted
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(visible = expanded) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                            categoryTools.forEachIndexed { index, tool ->
                                Surface(
                                    onClick = tool.onClick,
                                    color = Color.Transparent,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .padding(horizontal = 8.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(34.dp)
                                                .background(LocalNousUi.current.highlightColor, RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(tool.icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(18.dp))
                                        }
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Text(
                                                    tool.title,
                                                    color = OnInk,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                tool.badge?.let { badgeText ->
                                                    Text(
                                                        badgeText,
                                                        color = Cyan,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        modifier = Modifier.background(
                                                            LocalNousUi.current.highlightColor,
                                                            RoundedCornerShape(5.dp)
                                                        ).padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                tool.subtitle,
                                                color = Muted,
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp,
                                                maxLines = 2,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (index != categoryTools.lastIndex) {
                                    HorizontalDivider(
                                        color = LocalNousUi.current.borderColor.copy(alpha = 0.28f),
                                        modifier = Modifier.padding(start = 50.dp, end = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pickerTitle?.let { dialogTitle ->
        AlertDialog(
            onDismissRequest = { pickerTitle = null },
            containerColor = Panel,
            title = { Text(dialogTitle, color = OnInk, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pickerChoices.isEmpty()) {
                        Text(pickerEmptyHint, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                    } else {
                        Text("Select an installed app to open:", color = Muted, fontSize = 13.sp)
                        pickerChoices.forEach { choice ->
                            Surface(
                                onClick = {
                                    pickerTitle = null
                                    if (!DeviceCapabilities.launchPackageApp(context, choice.packageName)) {
                                        onReportError("Could not open ${choice.label}.")
                                    }
                                },
                                color = LocalNousUi.current.highlightColor,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(choice.label, color = OnInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text(choice.packageName, color = Muted, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerTitle = null }) {
                    Text("Close", color = Cyan)
                }
            }
        )
    }
}

@Composable
private fun ExploreScreen(onChoose: (String) -> Unit, onOpenAppFactory: () -> Unit = {}, onOpenSkillPacks: () -> Unit = {}) {
    var selectedPreset by remember { mutableStateOf("Bell (2q)") }
    val simResult = remember(selectedPreset) {
        when (selectedPreset) {
            "GHZ (3q)" -> QuantumCircuitSimulator.simulate(3, QuantumCircuitSimulator.ghzStateCircuit(3))
            "Superposition (1q)" -> QuantumCircuitSimulator.simulate(1, listOf(com.aetherai.app.data.QuantumGate.H(0)))
            else -> QuantumCircuitSimulator.simulate(2, QuantumCircuitSimulator.bellStateCircuit())
        }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Explore tools", color = OnInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Your AI workspace, ready to expand.", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 14.dp))

        // On-device quantum circuit simulator card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Panel, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Quantum Circuit Simulator (On-Device)", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("A classical simulation of 1 to 6 qubits on your phone. No quantum hardware is involved.", color = Muted, fontSize = 11.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Superposition (1q)", "Bell (2q)", "GHZ (3q)").forEach { label ->
                    val active = selectedPreset == label
                    FilterChip(
                        selected = active,
                        onClick = { selectedPreset = label },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
            Text(simResult.summaryText, color = OnInk, fontSize = 12.sp)
            TextButton(
                onClick = {
                    onChoose(
                        "Analyze this on-device quantum statevector simulation (${simResult.summaryText}) and show how to implement it in Qiskit with measurement shots."
                    )
                }
            ) {
                Text("Ask NOUS about this circuit →", color = Cyan, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(12.dp))

        // Skill Packs, Remote MCP Connectors & UI Playbooks card
        Surface(
            onClick = onOpenSkillPacks,
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(Color(0xFF1E3A4A), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Extension, null, tint = Cyan)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("Skill Packs, MCP Connectors & Playbooks", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Toggle slash-command workflow packs, remote MCP endpoints, and bounded UI playbooks", color = Muted, fontSize = 11.sp)
                }
                Text("›", color = Cyan, fontSize = 24.sp)
            }
        }

        // GitHub App Factory card (standalone new APK builder)
        Surface(
            onClick = onOpenAppFactory,
            color = Panel,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
        ) {
            Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(Color(0xFF2B1E4A), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Code, null, tint = Violet)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f)) {
                    Text("GitHub App Factory (Build Standalone APKs)", color = OnInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Generate new Android apps and trigger GitHub Actions APK builds without touching NOUS", color = Muted, fontSize = 11.sp)
                }
                Text("›", color = Cyan, fontSize = 24.sp)
            }
        }

        val tools = listOf(
            Triple("Deep research", "Turn a question into a research brief", Icons.Default.Search),
            Triple("Writing studio", "Draft, rewrite, and polish content", Icons.Default.EditNote),
            Triple("Code assistant", "Build, debug, and understand code", Icons.Default.Code),
            Triple("Image understanding", "Ask questions about an image", Icons.Default.Image),
            Triple("Document analyst", "Summarize and explore documents", Icons.Default.Description),
            Triple("Voice assistant", "Hands-free conversations", Icons.Default.Mic)
        )
        tools.forEach { (name, description, icon) ->
            Surface(onClick = { onChoose("Help me with $name. $description") }, color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Color(0xFF243653), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Cyan) }
                    Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(name, color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(description, color = Muted, fontSize = 11.sp) }
                    Text("›", color = Muted, fontSize = 24.sp)
                }
            }
        }
        QuantumCircuitSimulator.quantumPrompts().forEach { (qTitle, qPrompt) ->
            Surface(onClick = { onChoose(qPrompt) }, color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Color(0xFF243653), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Code, null, tint = Violet) }
                    Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(qTitle, color = OnInk, fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text("Quantum circuit & AI workflow prompt", color = Muted, fontSize = 11.sp) }
                    Text("›", color = Muted, fontSize = 24.sp)
                }
            }
        }
        Text("Image understanding and voice dictation are available from the chat composer. Research, document, and quantum cards run locally or launch guided prompts.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun HistoryScreen(
    chats: List<ConversationInfo>, currentId: String, search: (String) -> List<ConversationInfo>,
    onOpen: (String) -> Unit, onNew: () -> Unit, onRename: (String, String) -> Unit,
    onExport: (ConversationInfo) -> Unit, onDelete: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var renaming by remember { mutableStateOf<ConversationInfo?>(null) }
    var deleting by remember { mutableStateOf<ConversationInfo?>(null) }
    val shown = remember(query, chats) { if (query.isBlank()) chats else search(query) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search chats") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear chat search", tint = Muted)
                        }
                    }
                }
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = onNew) { Text("New chat", maxLines = 1, softWrap = false) }
        }
        if (chats.isNotEmpty()) {
            Text(
                if (query.isBlank()) "${chats.size} saved conversation${if (chats.size == 1) "" else "s"}"
                else "Showing ${shown.size} of ${chats.size} conversation${if (chats.size == 1) "" else "s"}",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        if (shown.isEmpty()) Text(
            if (query.isBlank()) "No saved chats yet. Start one from the Chat tab." else "No chats match your search.",
            color = Muted, fontSize = 14.sp, modifier = Modifier.padding(top = 24.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(shown, key = { it.id }) { chat ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (chat.id == currentId) Color(0xFF263653) else Panel, RoundedCornerShape(14.dp))
                        .clickable { onOpen(chat.id) }
                        .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(chat.title, color = OnInk, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(android.text.format.DateUtils.getRelativeTimeSpanString(chat.updatedAt).toString(), color = Muted, fontSize = 12.sp)
                    }
                    IconButton(onClick = { onExport(chat) }) { NousCustomIcon(type = NousIconType.EXPORT, tint = Muted, size = 18.dp) }
                    IconButton(onClick = { renaming = chat }) { NousCustomIcon(type = NousIconType.EDIT, tint = Muted, size = 18.dp) }
                    IconButton(onClick = { deleting = chat }) { NousCustomIcon(type = NousIconType.DELETE, tint = Muted, size = 18.dp) }
                }
            }
        }
    }
    renaming?.let { chat ->
        var name by remember(chat.id) { mutableStateOf(chat.title) }
        AlertDialog(
            onDismissRequest = { renaming = null }, containerColor = Panel,
            title = { Text("Rename chat", color = OnInk) },
            text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true) },
            confirmButton = { TextButton(onClick = { onRename(chat.id, name); renaming = null }) { Text("Save name", color = Cyan) } },
            dismissButton = { TextButton(onClick = { renaming = null }) { Text("Cancel", color = Muted) } }
        )
    }
    deleting?.let { chat ->
        AlertDialog(
            onDismissRequest = { deleting = null }, containerColor = Panel,
            title = { Text("Delete this chat?", color = OnInk) },
            text = { Text("\"${chat.title}\" and its messages will be removed from this device.", color = Muted) },
            confirmButton = { TextButton(onClick = { onDelete(chat.id); deleting = null }) { Text("Delete chat", color = Color(0xFFFF9B9B)) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep chat", color = Muted) } }
        )
    }
}


@Composable
private fun NousAdaptiveNavigation(
    selectedTab: String,
    layout: com.aetherai.app.data.NousNavigationLayout,
    onNavigate: (String) -> Unit,
    onSettings: () -> Unit
) {
    val ui = LocalNousUi.current
    val tabs = listOf("Chat", "Tasks")
    val overflowTabs = (com.aetherai.app.data.NousNavigationPolicy.overflowTabs + com.aetherai.app.data.NousNavigationPolicy.primaryTabs.filterNot { it == "Chat" || it == "Tasks" }).distinct()
    var overflowExpanded by remember { mutableStateOf(false) }
    val overflowSelected = com.aetherai.app.data.NousNavigationPolicy.isOverflowSelected(selectedTab)

    if (layout == com.aetherai.app.data.NousNavigationLayout.RAIL) {
        NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = ui.barColor,
            contentColor = ui.textPrimary
        ) {
            tabs.forEach { tab ->
                NavigationRailItem(
                    selected = selectedTab == tab,
                    onClick = { onNavigate(tab) },
                    icon = { NousAdaptiveTabIcon(tab, if (selectedTab == tab) ui.accentColor else ui.textMuted) },
                    label = { Text(tab, fontSize = 10.sp) },
                    alwaysShowLabel = false,
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = ui.accentColor,
                        selectedTextColor = ui.accentColor,
                        indicatorColor = ui.highlightColor,
                        unselectedIconColor = ui.textMuted,
                        unselectedTextColor = ui.textMuted
                    )
                )
            }
            NavigationRailItem(
                selected = overflowSelected,
                onClick = { overflowExpanded = true },
                icon = {
                    Box {
                        Icon(
                            Icons.Default.MoreHoriz,
                            contentDescription = "More destinations",
                            tint = if (overflowSelected) ui.accentColor else ui.textMuted,
                            modifier = Modifier.size(21.dp)
                        )
                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { overflowExpanded = false }
                        ) {
                            overflowTabs.forEach { tab ->
                                DropdownMenuItem(
                                    text = { Text(tab) },
                                    leadingIcon = { NousAdaptiveTabIcon(tab, ui.textMuted) },
                                    onClick = { overflowExpanded = false; onNavigate(tab) }
                                )
                            }
                        }
                    }
                },
                label = { Text("More", fontSize = 10.sp) },
                alwaysShowLabel = false,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ui.accentColor,
                    selectedTextColor = ui.accentColor,
                    indicatorColor = ui.highlightColor,
                    unselectedIconColor = ui.textMuted,
                    unselectedTextColor = ui.textMuted
                )
            )
        }
    } else if (layout == com.aetherai.app.data.NousNavigationLayout.DRAWER) {
        Surface(
            modifier = Modifier.width(188.dp).fillMaxHeight(),
            color = ui.barColor
        ) {
            Column(
                modifier = Modifier.fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "NOUS",
                    color = ui.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(start = 10.dp, bottom = 12.dp)
                )
                tabs.forEach { tab ->
                    val selected = selectedTab == tab
                    Surface(
                        color = if (selected) ui.highlightColor else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                            .selectable(selected = selected, role = Role.Tab, onClick = { onNavigate(tab) })
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            NousAdaptiveTabIcon(tab, if (selected) ui.accentColor else ui.textMuted)
                            Text(
                                tab,
                                color = if (selected) ui.textPrimary else ui.textMuted,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
                Box {
                    Surface(
                        color = if (overflowSelected) ui.highlightColor else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                            .clickable { overflowExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                        ) {
                            Icon(Icons.Default.MoreHoriz, contentDescription = null,
                                tint = if (overflowSelected) ui.accentColor else ui.textMuted)
                            Text("More", color = if (overflowSelected) ui.textPrimary else ui.textMuted,
                                fontSize = 13.sp, fontWeight = if (overflowSelected) FontWeight.SemiBold else FontWeight.Normal)
                        }
                    }
                    DropdownMenu(expanded = overflowExpanded, onDismissRequest = { overflowExpanded = false }) {
                        overflowTabs.forEach { tab ->
                            DropdownMenuItem(
                                text = { Text(tab) },
                                leadingIcon = { NousAdaptiveTabIcon(tab, ui.textMuted) },
                                onClick = { overflowExpanded = false; onNavigate(tab) }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = ui.borderColor)
                TextButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = ui.textMuted)
                    Spacer(Modifier.width(7.dp))
                    Text("Settings", color = ui.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun NousAdaptiveTabIcon(tab: String, tint: Color) {
    when (tab) {
        "Chat" -> NousCustomIcon(type = NousIconType.CHAT, tint = tint, size = 21.dp)
        "Explore" -> NousCustomIcon(type = NousIconType.EXPLORE, tint = tint, size = 21.dp)
        "Work Center" -> Icon(Icons.Default.Dashboard, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        "History" -> NousCustomIcon(type = NousIconType.HISTORY, tint = tint, size = 21.dp)
        "Research" -> Icon(Icons.Default.Search, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        "Tasks" -> Icon(Icons.Default.Assignment, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        else -> NousCustomIcon(type = NousIconType.TOOLS, tint = tint, size = 21.dp)
    }
}

@Composable
private fun NousAdaptiveContextInspector(
    message: ChatMessage?,
    primaryProvider: String,
    primaryModelId: String,
    routingMode: String,
    freeOnly: Boolean,
    fallbackEnabled: Boolean,
    strictPrivacy: Boolean,
    ownerTaskCount: Int,
    onCopyDiagnostics: () -> Unit,
    onOpenTasks: () -> Unit
) {
    val ui = LocalNousUi.current
    val actualProvider = message?.actualProviderName?.takeIf { it.isNotBlank() } ?: "Not reported yet"
    val actualModel = message?.actualModelId?.takeIf { it.isNotBlank() } ?: "Not reported yet"
    val routeMode = message?.routingModeLabel?.takeIf { it.isNotBlank() } ?: when (routingMode) {
        "quota" -> "Quota-aware"
        "fastest" -> "Fastest eligible"
        "balanced" -> "Balanced"
        else -> routingMode.ifBlank { "Default" }
    }
    val routeOrder = message?.plannedRouteOrder?.takeIf { it.isNotBlank() } ?: "Calculated for the next request"
    Surface(
        modifier = Modifier.width(288.dp).fillMaxHeight().padding(start = 10.dp),
        color = ui.panelColor,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, ui.borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("LIVE CONTEXT", color = ui.textMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("Route & activity", color = ui.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("LATEST SERVING ROUTE", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(actualProvider, color = ui.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(actualModel, color = ui.textMuted, fontSize = 11.sp)
            }
            HorizontalDivider(color = ui.borderColor)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("CURRENT PREFERENCE", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(primaryProvider, color = ui.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(primaryModelId, color = ui.textMuted, fontSize = 11.sp)
                Text("Routing: " + routeMode, color = ui.textPrimary, fontSize = 12.sp)
                Text("Free Only: " + if (freeOnly) "ON" else "OFF", color = ui.textPrimary, fontSize = 12.sp)
                Text("Automatic fallback: " + if (fallbackEnabled) "ON" else "OFF", color = ui.textPrimary, fontSize = 12.sp)
                Text(
                    "OpenRouter strict privacy: " + if (strictPrivacy) "ON (ZDR + data collection deny)" else "OFF",
                    color = if (strictPrivacy) ui.accentColor else ui.textMuted,
                    fontSize = 11.sp
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ELIGIBLE ROUTE ORDER", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(routeOrder, color = ui.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
                Text("Eligible routes: " + (message?.eligibleRouteCount ?: 0), color = ui.textPrimary, fontSize = 11.sp)
                Text("Fallback used: " + if (message?.didFailOver == true) "Yes" else "No / not reported", color = ui.textPrimary, fontSize = 11.sp)
            }
            Surface(color = ui.highlightColor, shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OWNER TASK INBOX", color = ui.accentColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(pluralStringResource(R.plurals.nous_saved_task_count, ownerTaskCount, ownerTaskCount), color = ui.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.nous_tasks_review_only), color = ui.textMuted, fontSize = 11.sp, lineHeight = 15.sp)
                    TextButton(onClick = onOpenTasks, contentPadding = PaddingValues(0.dp)) {
                        Text("Open task inbox", color = ui.accentColor, fontSize = 12.sp)
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = ui.accentColor, modifier = Modifier.size(15.dp))
                    }
                }
            }
            OutlinedButton(onClick = onCopyDiagnostics, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(7.dp))
                Text("Copy diagnostics", fontSize = 12.sp)
            }
        }
    }
}

internal fun isNousToolInventoryQuestion(prompt: String): Boolean {
    val q = prompt.trim().lowercase().replace(Regex("\\s+"), " ")
    return q.length <= 180 && (
        Regex("^what (?:tools|capabilities) (?:does|do) nous (?:have|possess|include|support)[?.!]*$").matches(q) ||
        Regex("^what (?:tools|capabilities) nous (?:has|have|possess|include|support)[?.!]*$").matches(q) ||
        Regex("^what tools (?:do you|can you) (?:have|use|possess)(?: (?:in nous|for nous|available in nous|available here))?[?.!]*$").matches(q) ||
        Regex("^\\s*(?:list|show|describe) (?:the )?(?:available )?(?:nous )?(?:tools|capabilities)(?: (?:available|in nous|for nous))?\\s*[?.!]*$").matches(q) ||
        Regex("^what can nous do[?.!]*$").matches(q) ||
        Regex("^what are your tools(?: (?:in nous|available in nous|available here))?[?.!]*$").matches(q)
    )
}

/**
 * Reports the live app-owned registry separately from Android permission surfaces.
 * A declared platform capability is not evidence that permission is granted or that
 * a complete task handler is installed.
 */
private fun buildNousToolInventory(
    runtime: com.aetherai.app.agent.NousAgentToolRuntime?,
    guestMode: Boolean
): String = buildString {
    appendLine("NOUS TOOL & CAPABILITY INVENTORY")
    appendLine("Generated locally from NOUS registries. No web search or external AI provider was used for this inventory.")
    appendLine()
    val registry = runtime?.registry
    if (registry == null) {
        appendLine("Registered agent tools: unavailable (agent runtime is not initialized).")
    } else {
        val tools = registry.listTools().sortedBy { it.name }
        val ownerSession = if (guestMode) "" else runtime.currentOwnerSessionId()
        appendLine("REGISTERED AGENT TOOL HANDLERS (${tools.size})")
        if (tools.isEmpty()) appendLine("- No handlers are currently registered.")
        tools.forEach { spec ->
            val executable = ownerSession.isNotBlank() && registry.isExecutableForOwner(spec.name, ownerSession)
            val state = when {
                guestMode -> "not executable in guest mode"
                executable -> "registered and executable in the current owner session"
                spec.availability == com.aetherai.app.agent.AgentToolAvailability.NEEDS_CONNECTION -> "needs a connected account"
                spec.availability == com.aetherai.app.agent.AgentToolAvailability.NEEDS_PERMISSION -> "needs Android/owner permission"
                spec.availability == com.aetherai.app.agent.AgentToolAvailability.BLOCKED -> "blocked by policy"
                spec.availability == com.aetherai.app.agent.AgentToolAvailability.NEEDS_IMPLEMENTATION -> "not implemented/available"
                ownerSession.isBlank() -> "owner session required"
                else -> "registered but not currently executable"
            }
            appendLine("- ${spec.name}: ${spec.description}")
            appendLine("  State: $state; risk: ${spec.risk}; cost: ${spec.cost}; approval required: ${spec.requiresApproval}.")
            if (spec.requiredConnections.isNotEmpty()) appendLine("  Connections: ${spec.requiredConnections.sorted().joinToString()}")
            if (spec.requiredPermissions.isNotEmpty()) appendLine("  Permissions: ${spec.requiredPermissions.sorted().joinToString()}")
        }
    }
    appendLine()
    val surfaces = com.aetherai.app.data.NousCapabilityRegistry.all
    appendLine("DECLARED ANDROID CAPABILITY SURFACES (${surfaces.size})")
    appendLine("These are permission/access categories described by the app, not a claim that every feature is implemented, enabled, or granted:")
    surfaces.forEach { capability ->
        appendLine("- ${capability.title} [${capability.id}]: access=${capability.accessClass}; sensitivity=${capability.sensitivity}; per-action owner approval=${capability.requiresPerActionApproval}; minimum Android API=${capability.minimumApi}.")
    }
    appendLine()
    appendLine("IMPORTANT LIMITS")
    appendLine("- A listed Android capability is not the same thing as an executable agent tool.")
    appendLine("- Android permission, owner grant, account connection, tool registration and per-action approval are separate gates.")
    appendLine("- The model cannot create new tools or grant itself permissions. Tool calls are proposals validated by NOUS's app-owned registry.")
    appendLine("- The Tools & Utilities screen separately exposes local app/device shortcuts; installed-app availability and Android permissions are device-specific.")
    appendLine("- This inventory covers the current registered agent handlers and declared Android access surfaces; it is not a claim that NOUS can operate every app or use every Android API.")
    appendLine("- Background scheduling is not a continuously running autonomous agent; queued work is surfaced for owner review.")
    appendLine("- Provider/model routes are inference backends, not independent autonomous agents. The current client-side tool loop advertises registered tools only on eligible OpenRouter tool-capable routes.")
    appendLine("- No remote A2A agent is currently connected to the default runtime. Agent Card parsing/discovery is a separate integration step and does not itself authorize remote execution.")
    appendLine("- The optional local FunctionGemma tool-selection router is still a separate Full-only proof of concept and is not wired into the default chat path.")
}
 
/**
 * Clipboard export keeps the human-readable conversation together with only the
 * routing/tool provenance actually retained by ChatMessage. Missing fields are
 * called out as unrecorded rather than guessed.
 */
private fun buildConversationClipboard(messages: List<ChatMessage>): String = buildString {
    appendLine("NOUS conversation + execution trace")
    appendLine("The trace below contains metadata retained by this conversation; it does not invent missing agent or source records.")
    appendLine()
    messages.forEachIndexed { index, message ->
        val role = when {
            message.fromUser -> "YOU"
            message.protocolRole.equals("tool", ignoreCase = true) -> "TOOL RESULT" + message.toolName.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            else -> "NOUS"
        }
        appendLine("[$index] $role")
        appendLine(com.aetherai.app.data.DiagnosticExportRedactor.redact(message.text, maxChars = Int.MAX_VALUE))
        if (!message.fromUser) {
            val trace = mutableListOf<String>()
            if (message.providerName.isNotBlank()) trace += "Requested/selected provider: ${message.providerName}"
            if (message.modelId.isNotBlank()) trace += "Requested model: ${message.modelId}"
            if (message.actualProviderName.isNotBlank()) trace += "Serving provider: ${message.actualProviderName}"
            if (message.actualModelId.isNotBlank()) trace += "Serving model: ${message.actualModelId}"
            if (message.requestId.isNotBlank()) trace += "Request ID: ${message.requestId}"
            if (message.routingModeLabel.isNotBlank()) trace += "Routing mode: ${message.routingModeLabel}"
            if (message.eligibleRouteCount > 0) trace += "Eligible routes: ${message.eligibleRouteCount}"
            if (message.plannedRouteOrder.isNotBlank()) trace += "Planned route order: ${message.plannedRouteOrder}"
            if (message.routeExecutionTrace.isNotBlank()) trace += "Actual route attempts: ${message.routeExecutionTrace}"
            trace += "Fallback used: ${message.didFailOver}"
            if (message.fallbackReason.isNotBlank()) trace += "Fallback reason: ${message.fallbackReason}"
            val usage = listOfNotNull(
                message.promptTokens?.let { "input=$it" },
                message.completionTokens?.let { "output=$it" },
                message.totalTokens?.let { "total=$it" }
            ).joinToString(", ")
            if (usage.isNotBlank()) trace += "Token usage: $usage"
            if (message.costCredits.isNotBlank()) trace += "Reported cost: ${message.costCredits}"
            if (message.protocolRole.isNotBlank()) trace += "Protocol role: ${message.protocolRole}"
            if (message.toolName.isNotBlank()) trace += "Tool handler/result name: ${message.toolName}"
            if (message.toolCallId.isNotBlank()) trace += "Tool call ID: ${message.toolCallId}"
            if (message.toolExecutionTrace.isNotBlank()) trace += "Tool execution outcomes: ${message.toolExecutionTrace}"
            if (message.toolProposalTrace.isNotBlank()) trace += "Model-proposed tool calls (proposal is not proof of execution): ${message.toolProposalTrace}"
            if (trace.isEmpty()) trace += "Provider, agent, tool and routing provenance: not recorded for this message."
            appendLine()
            appendLine("EXECUTION PROVENANCE")
            appendLine(
                com.aetherai.app.data.DiagnosticExportRedactor.redact(
                    trace.joinToString("\n") { "- $it" },
                    maxChars = 12_000
                )
            )
            if (message.sourceContextSummary.isNotBlank()) {
                appendLine("SOURCE CONTEXT SENT TO THE MODEL")
                appendLine(message.sourceContextSummary)
            } else {
                appendLine("Source context: no separate source/context block was recorded for this message; any citations in the answer text above are preserved.")
            }
        }
        appendLine()
    }
} 
 
private fun buildNousRouteDiagnostics(
    message: ChatMessage?,
    primaryProvider: String,
    primaryModelId: String,
    routingMode: String,
    freeOnly: Boolean,
    fallbackEnabled: Boolean,
    strictPrivacy: Boolean
): String = buildString {
    appendLine("NOUS route diagnostics")
    appendLine("Requested provider: " + primaryProvider)
    appendLine("Requested model: " + primaryModelId)
    appendLine("Actual provider: " + (message?.actualProviderName?.ifBlank { "Not reported" } ?: "No response yet"))
    appendLine("Actual model: " + (message?.actualModelId?.ifBlank { "Not reported" } ?: "No response yet"))
    appendLine("Routing mode: " + (message?.routingModeLabel?.ifBlank { routingMode } ?: routingMode))
    appendLine("Eligible routes: " + (message?.eligibleRouteCount ?: 0))
    appendLine("Planned route order: " + (message?.plannedRouteOrder?.ifBlank { "Not reported" } ?: "Not reported"))
    appendLine("Fallback used: " + (message?.didFailOver ?: false))
    appendLine("Free Only: " + freeOnly)
    appendLine("Automatic fallback enabled: " + fallbackEnabled)
    appendLine("OpenRouter strict privacy: " + if (strictPrivacy) "Enabled (ZDR + data collection deny requested)" else "Disabled (provider defaults)")
}
