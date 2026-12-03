#!/usr/bin/env python3
"""Apply Build215 testable OpenRouter tool-loop coordinator."""
from pathlib import Path
import sys

if len(sys.argv) != 2:
    raise SystemExit("Usage: patch_build215.py <AetherAI project directory>")

root = Path(sys.argv[1])
app = root / "app"
main = app / "src/main/java/com/aetherai/app/MainActivity.kt"
source_coordinator = Path("ci/build215/OpenRouterChatToolLoopCoordinator.kt")
source_test = Path("ci/build215/OpenRouterChatToolLoopCoordinatorTest.kt")
target_coordinator = app / "src/main/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinator.kt"
target_test = app / "src/test/java/com/aetherai/app/data/OpenRouterChatToolLoopCoordinatorTest.kt"
gradle = app / "build.gradle.kts"
settings = root / "settings.gradle.kts"

for path in (main, source_coordinator, source_test, gradle, settings):
    if not path.is_file():
        raise SystemExit(f"Required Build215 input is missing: {path}")

target_coordinator.parent.mkdir(parents=True, exist_ok=True)
target_test.parent.mkdir(parents=True, exist_ok=True)
target_coordinator.write_text(source_coordinator.read_text(encoding="utf-8"), encoding="utf-8")
target_test.write_text(source_test.read_text(encoding="utf-8"), encoding="utf-8")

# Chat-driven tool advertisement is deliberately narrower than the general
# registry: only executable READ_ONLY tools may be offered to a model.
builder = app / "src/main/java/com/aetherai/app/agent/AgentToolSchemaBuilder.kt"
runtime = app / "src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt"
builder_test = app / "src/test/java/com/aetherai/app/agent/AgentToolSchemaBuilderTest.kt"
backup_rules = app / "src/main/res/xml/backup_rules.xml"
data_extraction_rules = app / "src/main/res/xml/data_extraction_rules.xml"
canvas = app / "src/main/java/com/aetherai/app/data/CodeCanvasExporter.kt"
social = app / "src/main/java/com/aetherai/app/data/SocialHubHelper.kt"
canvas_test = app / "src/test/java/com/aetherai/app/CodeCanvasExporterTest.kt"
social_test = app / "src/test/java/com/aetherai/app/SocialHubHelperTest.kt"
ai_provider = app / "src/main/java/com/aetherai/app/data/AiProvider.kt"
chat_message = app / "src/main/java/com/aetherai/app/data/ChatMessage.kt"
tool_calling = app / "src/main/java/com/aetherai/app/data/OpenRouterToolCalling.kt"
compatible_provider = app / "src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
transcript_test = app / "src/test/java/com/aetherai/app/data/OpenRouterToolTranscriptTest.kt"
calling_test = app / "src/test/java/com/aetherai/app/OpenRouterToolCallingTest.kt"
for path in (builder, runtime, builder_test, backup_rules, data_extraction_rules, canvas, social, canvas_test, social_test, ai_provider, chat_message, tool_calling, compatible_provider, transcript_test, calling_test):
    if not path.is_file():
        raise SystemExit(f"Required Build215 tool-schema source is missing: {path}")

s = builder.read_text(encoding="utf-8")
if "fun executableReadOnlyDefinitions" not in s:
    method = '''
    /** Chat only advertises executable read-only handlers; approval-gated actions use a separate owner UI. */
    fun executableReadOnlyDefinitions(registry: AgentToolRegistry): List<ProviderToolDefinition> =
        registry.listTools()
            .filter { it.risk == AgentActionRisk.READ_ONLY && registry.isExecutable(it.name) }
            .map(::fromSpec)
'''
    marker = "    /** Only tools with registered trusted handlers are eligible for model advertisement. */"
    if marker not in s:
        raise SystemExit("Tool schema builder insertion point is missing")
    s = s.replace(marker, method + "\n" + marker, 1)
    builder.write_text(s, encoding="utf-8")

s = runtime.read_text(encoding="utf-8")
if "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)" not in s:
    old_definitions = "AgentToolSchemaBuilder.executableDefinitions(registry)"
    if old_definitions not in s:
        raise SystemExit("Runtime tool-definition call site is missing")
    s = s.replace(old_definitions, "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)", 1)
    runtime.write_text(s, encoding="utf-8")

s = builder_test.read_text(encoding="utf-8")
if "chatAdvertisementIncludesOnlyExecutableReadOnlyTools" not in s:
    new_test = '''
    @Test
    fun chatAdvertisementIncludesOnlyExecutableReadOnlyTools() {
        val grants = AgentApprovalGrantManager({ false })
        val registry = AgentToolRegistry(GuestSessionManager(), grants) { false }
        registry.register(
            AgentToolSpec(
                name = "nous.read",
                description = "Read-only test capability.",
                argumentTypes = mapOf("query" to AgentArgumentType.STRING),
                requiredArguments = setOf("query"),
                risk = AgentActionRisk.READ_ONLY,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "ok") }
        )
        registry.register(
            AgentToolSpec(
                name = "gmail.send",
                description = "Approval-gated external write.",
                argumentTypes = mapOf("to" to AgentArgumentType.STRING),
                requiredArguments = setOf("to"),
                risk = AgentActionRisk.EXTERNAL_WRITE,
                availability = AgentToolAvailability.AVAILABLE
            ),
            AgentToolHandler { AgentToolResult(AgentToolResultStatus.SUCCEEDED, "sent") }
        )

        assertEquals(
            listOf("nous.read"),
            AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry).map { it.name }
        )
    }

'''
    marker = "    @Test\n    fun rejectsExtraArgumentsAtRegistryBoundary()"
    if marker not in s:
        raise SystemExit("Tool schema test insertion point is missing")
    s = s.replace(marker, new_test + marker, 1)
    builder_test.write_text(s, encoding="utf-8")

# The backup allowlists include only the app settings file and explicit app
# directories. The Tink keyset is therefore already excluded; remove redundant
# exclusions that Android Lint correctly reports as outside included paths.
for rules_path in (backup_rules, data_extraction_rules):
    rules_text = rules_path.read_text(encoding="utf-8")
    rules_text = rules_text.replace(
        '    <exclude domain="sharedpref" path="aether_tink_keyset_prefs.xml" />\n',
        ''
    )
    rules_path.write_text(rules_text, encoding="utf-8")

# The Canvas intentionally executes local snippets, but it must not have
# network, file, content-provider or external-navigation access.
s = canvas.read_text(encoding="utf-8")
if "fun configurePreviewWebView" not in s:
    if "import android.annotation.SuppressLint" not in s:
        s = s.replace("import android.content.Context", "import android.annotation.SuppressLint\nimport android.content.Context", 1)
    if "import android.webkit.WebView" not in s:
        s = s.replace("import androidx.core.content.FileProvider", "import android.webkit.WebView\nimport android.webkit.WebViewClient\nimport android.webkit.WebSettings\nimport androidx.core.content.FileProvider", 1)
    start = s.index("    fun wrapAsHtmlDocument(language: String, code: String): String {")
    end = s.index("    fun exportCodeSnippet", start)
    method = '''    private const val CANVAS_CSP = "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data: blob:; font-src data:; media-src data: blob:; connect-src 'none'; frame-src 'none'; object-src 'none'; base-uri 'none'; form-action 'none'"

    private fun applyCanvasContentSecurityPolicy(html: String): String {
        val meta = """<meta http-equiv="Content-Security-Policy" content="$CANVAS_CSP">"""
        val head = Regex("(?i)<head[^>]*>")
        val headMatch = head.find(html)
        if (headMatch != null) return html.replaceRange(headMatch.range.last + 1, headMatch.range.last + 1, meta)
        val htmlTag = Regex("(?i)<html[^>]*>")
        val htmlMatch = htmlTag.find(html)
        if (htmlMatch != null) return html.replaceRange(htmlMatch.range.last + 1, htmlMatch.range.last + 1, "<head>$meta</head>")
        return "<!DOCTYPE html><html><head>$meta</head><body>$html</body></html>"
    }

    fun wrapAsHtmlDocument(language: String, code: String): String {
        val norm = language.trim().lowercase(Locale.US)
        val trimmed = code.trim()
        val html = when {
            trimmed.contains("<html", ignoreCase = true) || trimmed.startsWith("<!DOCTYPE", ignoreCase = true) -> trimmed
            norm == "css" -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>$trimmed</style></head>
<body><div class="preview-card"><h2>CSS Preview</h2><p>Styled sample content inside NOUS Canvas.</p><button>Sample Button</button></div></body></html>"""
            norm == "js" || norm == "javascript" -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>body{font-family:system-ui,sans-serif;background:#090d1a;color:#eef2ff;padding:16px;}pre{background:#12182b;padding:12px;border-radius:10px;overflow:auto;}</style>
</head><body><h3>JS Canvas Output</h3><pre id="out"></pre>
<script>
const out = document.getElementById('out');
const log = (...a) => { out.textContent += a.map(x => typeof x === 'object' ? JSON.stringify(x, null, 2) : String(x)).join(' ') + '\\n'; };
console.log = log; console.warn = log; console.error = log;
try {
$trimmed
} catch (e) { log('Error:', e.message); }
</script></body></html>"""
            norm == "svg" || trimmed.startsWith("<svg", ignoreCase = true) -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>html,body{margin:0;padding:16px;background:#090d1a;display:flex;justify-content:center;align-items:center;min-height:90vh;}svg{max-width:100%;height:auto;}</style>
</head><body>$trimmed</body></html>"""
            else -> """<!DOCTYPE html>
<html><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>body{font-family:system-ui,-apple-system,sans-serif;background:#090d1a;color:#eef2ff;padding:16px;line-height:1.5;}</style></head>
<body>$trimmed</body></html>"""
        }
        return applyCanvasContentSecurityPolicy(html)
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configurePreviewWebView(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            blockNetworkLoads = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            safeBrowsingEnabled = true
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean = true
        }
    }

'''
    s = s[:start] + method + s[end:]
    canvas.write_text(s, encoding="utf-8")

# The social login WebView requires JavaScript, but only HTTPS navigation to
# known social/auth hosts is allowed; local file/content access and mixed
# content remain disabled, with Safe Browsing enabled.
s = social.read_text(encoding="utf-8")
if "fun configureSecureSocialWebView" not in s:
    if "import android.annotation.SuppressLint" not in s:
        s = s.replace("import android.content.Context", "import android.annotation.SuppressLint\nimport android.content.Context", 1)
    webview_imports = [
        "import android.webkit.WebChromeClient",
        "import android.webkit.WebResourceRequest",
        "import android.webkit.WebSettings",
        "import android.webkit.WebView",
        "import android.webkit.WebViewClient"
    ]
    for declaration in webview_imports:
        if declaration not in s:
            s = s.replace("import android.webkit.CookieManager", "import android.webkit.CookieManager\n" + declaration, 1)
    method = '''
    private val socialBrowserAllowedHosts = setOf(
        "x.com", "twitter.com", "reddit.com", "instagram.com", "facebook.com",
        "tiktok.com", "threads.net", "bsky.app", "linkedin.com",
        "accounts.google.com", "appleid.apple.com", "login.microsoftonline.com"
    )

    fun isAllowedBrowserNavigation(rawUrl: String): Boolean {
        val uri = runCatching { java.net.URI(rawUrl) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (uri.rawUserInfo != null || uri.rawFragment != null) return false
        if (uri.port != -1 && uri.port != 443) return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
        return socialBrowserAllowedHosts.any { host == it || host.endsWith(".$it") }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configureSecureSocialWebView(webView: WebView, initialUrl: String) {
        require(isAllowedBrowserNavigation(initialUrl)) { "Social browser URL is not on the HTTPS allowlist." }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            safeBrowsingEnabled = true
            userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        }
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                return request.isForMainFrame && !isAllowedBrowserNavigation(url)
            }
        }
        webView.webChromeClient = WebChromeClient()
        webView.loadUrl(initialUrl)
    }

'''
    marker = "    private val client = OkHttpClient.Builder()"
    if marker not in s:
        raise SystemExit("SocialHubHelper insertion point is missing")
    s = s.replace(marker, method + marker, 1)
    social.write_text(s, encoding="utf-8")

# Replace direct JavaScript-enabled WebView construction with the hardened helpers.
s = main.read_text(encoding="utf-8")
old_social = '''                                    WebView(ctx).apply {
                                        CookieManager.getInstance().setAcceptCookie(true)
                                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                                        settings.allowFileAccess = false
                                        settings.allowContentAccess = false
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                                        webViewClient = WebViewClient()
                                        webChromeClient = WebChromeClient()
                                        loadUrl(socialBrowserUrl)
                                        activeSocialWebView = this
                                    }
'''
new_social = '''                                    WebView(ctx).also { webView ->
                                        SocialHubHelper.configureSecureSocialWebView(webView, socialBrowserUrl)
                                        activeSocialWebView = webView
                                    }
'''
if old_social in s:
    s = s.replace(old_social, new_social, 1)
elif "SocialHubHelper.configureSecureSocialWebView(webView, socialBrowserUrl)" not in s:
    raise SystemExit("Social browser WebView construction anchor is missing")

old_canvas = '''                                android.webkit.WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    webViewClient = android.webkit.WebViewClient()
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
'''
new_canvas = '''                                android.webkit.WebView(ctx).apply {
                                    com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
'''
if old_canvas in s:
    s = s.replace(old_canvas, new_canvas, 1)
elif "                                    CodeCanvasExporter.configurePreviewWebView(this)" in s:
    # Build214 may already have installed the helper with an unqualified name.
    # Normalize only that unqualified line; do not duplicate an existing package.
    s = s.replace(
        "                                    CodeCanvasExporter.configurePreviewWebView(this)",
        "                                    com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)",
        1
    )
elif "com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)" not in s:
    raise SystemExit("Canvas WebView construction anchor is missing")

canvas_test_text = canvas_test.read_text(encoding="utf-8")
if "canvasDocumentsBlockExternalResources" not in canvas_test_text:
    canvas_test_text = canvas_test_text.replace(
        '        val fullDoc = "<!DOCTYPE html><html><body>Ready</body></html>"\n        assertEquals(fullDoc, CodeCanvasExporter.wrapAsHtmlDocument("html", fullDoc))',
        '''        val fullDoc = "<!DOCTYPE html><html><head></head><body>Ready</body></html>"
        val protectedDoc = CodeCanvasExporter.wrapAsHtmlDocument("html", fullDoc)
        assertTrue(protectedDoc.contains("Content-Security-Policy"))
        assertTrue(protectedDoc.contains("connect-src 'none'"))
        assertTrue(protectedDoc.contains("<body>Ready</body>"))'''
    )
    new_canvas_test = '''
    @Test
    fun canvasDocumentsBlockExternalResources() {
        val html = CodeCanvasExporter.wrapAsHtmlDocument(
            "javascript",
            "console.log('offline preview')"
        )
        assertTrue(html.contains("script-src 'unsafe-inline'"))
        assertTrue(html.contains("connect-src 'none'"))
        assertTrue(html.contains("form-action 'none'"))
    }

'''
    canvas_test_text = canvas_test_text.rsplit("\n}", 1)[0] + "\n" + new_canvas_test + "}\n"
    canvas_test.write_text(canvas_test_text, encoding="utf-8")

social_test_text = social_test.read_text(encoding="utf-8")
if 'assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://user@x.com/"))' not in social_test_text:
    social_test_text = social_test_text.replace(
        'assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://evil.example/"))',
        'assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://evil.example/"))\n        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://user@x.com/"))\n        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://x.com:8443/"))',
        1
    )
if "import org.junit.Assert.assertFalse" not in social_test_text:
    social_test_text = social_test_text.replace(
        "import org.junit.Assert.assertEquals",
        "import org.junit.Assert.assertEquals\nimport org.junit.Assert.assertFalse",
        1
    )
if "socialBrowserNavigationRequiresHttpsAndKnownHosts" not in social_test_text:
    new_social_test = '''
    @Test
    fun socialBrowserNavigationRequiresHttpsAndKnownHosts() {
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://x.com/i/flow/login"))
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://m.facebook.com/login/"))
        assertTrue(SocialHubHelper.isAllowedBrowserNavigation("https://accounts.google.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("http://x.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("javascript:alert(1)"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://evil.example/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://user@x.com/"))
        assertFalse(SocialHubHelper.isAllowedBrowserNavigation("https://x.com:8443/"))
    }

'''
    social_test_text = social_test_text.rsplit("\n}", 1)[0] + "\n" + new_social_test + "}\n"
    social_test.write_text(social_test_text, encoding="utf-8")

# Preserve OpenRouter reasoning context across tool calls. OpenRouter requires the
# complete ordered reasoning_details sequence to be returned with the assistant
# tool-call message; encrypted/signed blocks must never be silently dropped.
s = ai_provider.read_text(encoding="utf-8")
if "val toolChoice: String? = null" not in s:
    s = s.replace(
        "val toolDefinitions: List<ProviderToolDefinition> = emptyList()",
        "val toolDefinitions: List<ProviderToolDefinition> = emptyList(),\n    val toolChoice: String? = null",
        1
    )
if "reasoningDetailsComplete: Boolean = true" not in s:
    s = s.replace(
        "data class ProviderStreamChunk(val text: String, val metadata: ProviderResponseMetadata? = null, val toolCalls: List<ProviderToolCall> = emptyList())",
        """data class ProviderStreamChunk(
    val text: String,
    val metadata: ProviderResponseMetadata? = null,
    val toolCalls: List<ProviderToolCall> = emptyList(),
    val reasoningText: String? = null,
    val reasoningDetailsJson: String? = null,
    val reasoningDetailsComplete: Boolean = true
)""",
        1
    )
    route_start = s.index("data class StreamRouteEvent(")
    route_tail = s[route_start:]
    route_tail = route_tail.replace(
        "    val toolCalls: List<ProviderToolCall> = emptyList()\n)",
        "    val toolCalls: List<ProviderToolCall> = emptyList(),\n    val reasoningText: String? = null,\n    val reasoningDetailsJson: String? = null,\n    val reasoningDetailsComplete: Boolean = true\n)",
        1
    )
    s = s[:route_start] + route_tail
ai_provider.write_text(s, encoding="utf-8")

s = chat_message.read_text(encoding="utf-8")
if "val reasoningDetailsJson: String? = null" not in s:
    s = s.replace(
        '    val toolName: String = ""\n)',
        '    val toolName: String = "",\n    val reasoningText: String? = null,\n    val reasoningDetailsJson: String? = null,\n    val reasoningDetailsComplete: Boolean = true\n)',
        1
    )
chat_message.write_text(s, encoding="utf-8")

s = tool_calling.read_text(encoding="utf-8")
if "MAX_REASONING_DETAILS_CHARS" not in s:
    s = s.replace(
        "    const val MAX_ARGUMENTS_CHARS = 16_384",
        "    const val MAX_ARGUMENTS_CHARS = 16_384\n    const val MAX_REASONING_DETAILS_CHARS = 256 * 1024",
        1
    )
    marker = "    fun buildFunctionTools(definitions: List<ProviderToolDefinition>): JSONArray {"
    helpers = '''
    fun parseMessageReasoningDetails(message: JSONObject): String? =
        message.optJSONArray("reasoning_details")?.toString()

    fun isReasoningDetailsComplete(json: String?): Boolean =
        json == null || (json.length <= MAX_REASONING_DETAILS_CHARS && !json.contains("[REDACTED]"))

    fun addToolConfiguration(payload: JSONObject, options: ChatOptions) {
        if (options.toolDefinitions.isEmpty()) return
        val choice = options.toolChoice?.takeIf { it in setOf("auto", "none", "required") } ?: "auto"
        payload.put("tools", buildFunctionTools(options.toolDefinitions))
            .put("tool_choice", choice)
            .put("parallel_tool_calls", false)
    }

    data class ReasoningDetailsSnapshot(val json: String?, val complete: Boolean)

    class ReasoningDetailsDeltaAccumulator {
        private val ordered = mutableListOf<JSONObject>()
        private val byKey = mutableMapOf<String, JSONObject>()
        var complete: Boolean = true
            private set

        fun add(deltaArray: JSONArray?) {
            if (!complete || deltaArray == null) return
            for (index in 0 until deltaArray.length()) {
                val incoming = deltaArray.optJSONObject(index) ?: continue
                val item = JSONObject(incoming.toString())
                val type = item.optString("type", "")
                val id = item.optString("id", "")
                val itemIndex = item.optInt("index", -1)
                val format = item.optString("format", "")
                val key = when {
                    id.isNotBlank() -> "$type|$id"
                    itemIndex >= 0 -> "$type|$itemIndex|$format"
                    else -> ""
                }
                val existing = key.takeIf { it.isNotBlank() }?.let { byKey[it] }
                if (existing == null) {
                    ordered += item
                    if (key.isNotBlank()) byKey[key] = item
                } else {
                    listOf("text", "summary", "data").forEach { field ->
                        if (item.has(field) && !item.isNull(field)) {
                            existing.put(field, existing.optString(field) + item.optString(field))
                        }
                    }
                    if (item.has("signature") && !item.isNull("signature")) {
                        existing.put("signature", item.opt("signature"))
                    }
                    val keys = item.keys()
                    while (keys.hasNext()) {
                        val field = keys.next()
                        if (!existing.has(field)) existing.put(field, item.opt(field))
                    }
                }
                if (item.toString().contains("[REDACTED]")) complete = false
                if (ordered.joinToString("") { it.toString() }.length > MAX_REASONING_DETAILS_CHARS) {
                    complete = false
                    return
                }
            }
        }

        fun build(): ReasoningDetailsSnapshot {
            if (ordered.isEmpty()) return ReasoningDetailsSnapshot(null, complete)
            val json = JSONArray().apply { ordered.forEach { put(it) } }.toString()
            val valid = complete && json.length <= MAX_REASONING_DETAILS_CHARS && !json.contains("[REDACTED]")
            return ReasoningDetailsSnapshot(json.takeIf { it.length <= MAX_REASONING_DETAILS_CHARS }, valid)
        }
    }

'''
    if marker not in s:
        raise SystemExit("OpenRouter tool configuration insertion point is missing")
    s = s.replace(marker, helpers + marker, 1)

old_assistant = '''    fun assistantToolCallMessage(content: String, calls: List<ProviderToolCall>): JSONObject {
        require(calls.isNotEmpty() && calls.size <= MAX_CALLS_PER_TURN)
        val array = JSONArray()
        calls.forEach { call ->
            require(call.id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
            require(call.name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
            require(call.argumentsJson.length <= OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            array.put(JSONObject().put("id", call.id).put("type", "function")
                .put("function", JSONObject().put("name", call.name).put("arguments", call.argumentsJson)))
        }
        return JSONObject().put("role", "assistant").put("content", content).put("tool_calls", array)
    }
'''
new_assistant = '''    private fun addReasoningFields(
        message: JSONObject,
        reasoningText: String?,
        reasoningDetailsJson: String?
    ): JSONObject {
        reasoningText?.takeIf { it.isNotBlank() }?.let { message.put("reasoning", it) }
        reasoningDetailsJson?.takeIf { it.isNotBlank() }?.let {
            require(it.length <= OpenRouterToolCalling.MAX_REASONING_DETAILS_CHARS)
            message.put("reasoning_details", JSONArray(it))
        }
        return message
    }

    fun assistantMessage(
        content: String,
        reasoningText: String? = null,
        reasoningDetailsJson: String? = null
    ): JSONObject = addReasoningFields(
        JSONObject().put("role", "assistant").put("content", content),
        reasoningText,
        reasoningDetailsJson
    )

    fun assistantToolCallMessage(
        content: String,
        calls: List<ProviderToolCall>,
        reasoningText: String? = null,
        reasoningDetailsJson: String? = null
    ): JSONObject {
        require(calls.isNotEmpty() && calls.size <= MAX_CALLS_PER_TURN)
        val array = JSONArray()
        calls.forEach { call ->
            require(call.id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
            require(call.name.matches(Regex("[a-z][a-z0-9_.-]{1,63}")))
            require(call.argumentsJson.length <= OpenRouterToolCalling.MAX_ARGUMENTS_CHARS)
            array.put(JSONObject().put("id", call.id).put("type", "function")
                .put("function", JSONObject().put("name", call.name).put("arguments", call.argumentsJson)))
        }
        return addReasoningFields(
            JSONObject().put("role", "assistant").put("content", content).put("tool_calls", array),
            reasoningText,
            reasoningDetailsJson
        )
    }
'''
if old_assistant in s:
    s = s.replace(old_assistant, new_assistant, 1)
elif "fun addReasoningFields(" not in s:
    raise SystemExit("Assistant transcript serializer anchor is missing")
tool_calling.write_text(s, encoding="utf-8")

s = compatible_provider.read_text(encoding="utf-8")
old_tool_config = '''        if (id == "openrouter" && options.toolDefinitions.isNotEmpty()) {
            payload.put("tools", OpenRouterToolCalling.buildFunctionTools(options.toolDefinitions))
                .put("tool_choice", "auto")
                .put("parallel_tool_calls", false)
        }
'''
new_tool_config = '''        if (id == "openrouter") {
            OpenRouterToolCalling.addToolConfiguration(payload, options)
        }
'''
if old_tool_config in s:
    s = s.replace(old_tool_config, new_tool_config, 1)
elif "OpenRouterToolCalling.addToolConfiguration(payload, options)" not in s:
    raise SystemExit("OpenRouter request tool configuration anchor is missing")

s = s.replace(
    "OpenRouterToolTranscript.assistantToolCallMessage(item.text, item.toolCalls)",
    "OpenRouterToolTranscript.assistantToolCallMessage(item.text, item.toolCalls, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete })",
    1
)
s = s.replace(
    'messages.put(JSONObject().put("role", "assistant").put("content", item.text))',
    'messages.put(OpenRouterToolTranscript.assistantMessage(item.text, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete }))',
    1
)
old_plain_assistant = '''                } else messages.put(JSONObject().put("role", if (item.fromUser) "user" else "assistant").put("content", item.text))
'''
new_plain_assistant = '''                } else if (!item.fromUser && id == "openrouter") {
                    messages.put(OpenRouterToolTranscript.assistantMessage(
                        item.text, item.reasoningText?.takeIf { item.reasoningDetailsComplete }, item.reasoningDetailsJson?.takeIf { item.reasoningDetailsComplete }
                    ))
                } else messages.put(JSONObject().put("role", if (item.fromUser) "user" else "assistant").put("content", item.text))
'''
if 'else if (!item.fromUser && id == "openrouter") {' not in s:
    if old_plain_assistant in s:
        s = s.replace(old_plain_assistant, new_plain_assistant, 1)
    else:
        raise SystemExit("Plain assistant reasoning serialization anchor is missing")

old_json_chunk = '''                    val toolCalls = if (id == "openrouter") OpenRouterToolCalling.parseMessageToolCalls(message) else emptyList()
                    if (full.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                    emit(ProviderStreamChunk(full, metadata.takeIf { id == "openrouter" }, toolCalls))
'''
new_json_chunk = '''                    val toolCalls = if (id == "openrouter") OpenRouterToolCalling.parseMessageToolCalls(message) else emptyList()
                    val reasoningText = if (id == "openrouter") message.optString("reasoning", "").takeIf { it.isNotBlank() && it != "null" } else null
                    val reasoningDetails = if (id == "openrouter") OpenRouterToolCalling.parseMessageReasoningDetails(message) else null
                    val reasoningComplete = OpenRouterToolCalling.isReasoningDetailsComplete(reasoningDetails)
                    if (full.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                    emit(ProviderStreamChunk(
                        full, metadata.takeIf { id == "openrouter" }, toolCalls,
                        reasoningText, reasoningDetails, reasoningComplete
                    ))
'''
if old_json_chunk in s:
    s = s.replace(old_json_chunk, new_json_chunk, 1)
elif "parseMessageReasoningDetails(message)" not in s:
    raise SystemExit("Non-streaming reasoning parse anchor is missing")

if "val reasoningTextAccumulator = StringBuilder()" not in s:
    s = s.replace(
        "                val toolCallAccumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()",
        "                val toolCallAccumulator = OpenRouterToolCalling.ToolCallDeltaAccumulator()\n                val reasoningTextAccumulator = StringBuilder()\n                val reasoningDetailsAccumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()",
        1
    )
if "reasoningDetailsAccumulator.add(deltaObject.optJSONArray" not in s:
    s = s.replace(
        "                    toolCallAccumulator.add(deltaObject.optJSONArray(\"tool_calls\"))",
        "                    toolCallAccumulator.add(deltaObject.optJSONArray(\"tool_calls\"))\n                    if (id == \"openrouter\") {\n                        val reasoningDelta = deltaObject.optString(\"reasoning\", \"\")\n                        if (reasoningDelta.isNotEmpty()) reasoningTextAccumulator.append(reasoningDelta)\n                        reasoningDetailsAccumulator.add(deltaObject.optJSONArray(\"reasoning_details\"))\n                    }",
        1
    )
old_stream_final = '''                val toolCalls = if (id == "openrouter") toolCallAccumulator.build() else emptyList()
                if (accumulated.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                emit(ProviderStreamChunk(accumulated.toString(), metadata.takeIf { id == "openrouter" }, toolCalls))
'''
new_stream_final = '''                val toolCalls = if (id == "openrouter") toolCallAccumulator.build() else emptyList()
                val reasoningSnapshot = if (id == "openrouter") reasoningDetailsAccumulator.build() else OpenRouterToolCalling.ReasoningDetailsSnapshot(null, true)
                val reasoningText = reasoningTextAccumulator.toString().takeIf { it.isNotBlank() }
                if (accumulated.isBlank() && toolCalls.isEmpty()) throw ProviderException(providerId=id, model=model, kind=ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE, message="The provider returned an empty response.")
                emit(ProviderStreamChunk(
                    accumulated.toString(), metadata.takeIf { id == "openrouter" }, toolCalls,
                    reasoningText, reasoningSnapshot.json, reasoningSnapshot.complete
                ))
'''
if old_stream_final in s:
    s = s.replace(old_stream_final, new_stream_final, 1)
elif "reasoningDetailsAccumulator.build()" not in s:
    raise SystemExit("Streaming reasoning finalization anchor is missing")

if "var latestReasoningText: String? = null" not in s:
    s = s.replace(
        "            var latestToolCalls = emptyList<ProviderToolCall>()",
        "            var latestToolCalls = emptyList<ProviderToolCall>()\n            var latestReasoningText: String? = null\n            var latestReasoningDetailsJson: String? = null\n            var reasoningDetailsComplete = true",
        1
    )
if "if (chunk.reasoningText != null)" not in s:
    s = s.replace(
        "                    if (chunk.toolCalls.isNotEmpty()) latestToolCalls = chunk.toolCalls",
        "                    if (chunk.toolCalls.isNotEmpty()) latestToolCalls = chunk.toolCalls\n                    if (chunk.reasoningText != null) latestReasoningText = chunk.reasoningText\n                    if (chunk.reasoningDetailsJson != null) latestReasoningDetailsJson = chunk.reasoningDetailsJson\n                    if (!chunk.reasoningDetailsComplete) reasoningDetailsComplete = false",
        1
    )
s = s.replace(
    "                            toolCalls = chunk.toolCalls\n",
    "                            toolCalls = chunk.toolCalls,\n                            reasoningText = latestReasoningText,\n                            reasoningDetailsJson = latestReasoningDetailsJson,\n                            reasoningDetailsComplete = reasoningDetailsComplete\n",
    1
)
s = s.replace(
    "                            toolCalls = latestToolCalls\n",
    "                            toolCalls = latestToolCalls,\n                            reasoningText = latestReasoningText,\n                            reasoningDetailsJson = latestReasoningDetailsJson,\n                            reasoningDetailsComplete = reasoningDetailsComplete\n",
    1
)
compatible_provider.write_text(s, encoding="utf-8")

# Add focused regression coverage for signed/encrypted reasoning and tool_choice=none.
s = transcript_test.read_text(encoding="utf-8")
if "assistantToolCallMessagePreservesReasoningBlocks" not in s:
    test = '''
    @Test fun assistantToolCallMessagePreservesReasoningBlocks() {
        val call = ProviderToolCall("call_reasoning", "nous.web_search", """{"query":"NOUS"}""")
        val details = """[{"type":"reasoning.encrypted","data":"ciphertext","id":"r1","format":"anthropic-claude-v1"}]"""
        val assistant = OpenRouterToolTranscript.assistantToolCallMessage(
            "Searching", listOf(call), "reasoning text", details
        )
        assertEquals("reasoning text", assistant.getString("reasoning"))
        assertEquals("ciphertext", assistant.getJSONArray("reasoning_details").getJSONObject(0).getString("data"))
    }

'''
    class_end = s.rfind("\n}")
    if class_end < 0:
        raise SystemExit("Build215 could not find the enclosing test class terminator.")
    s = s[:class_end] + "\n" + test + "\n" + s[class_end:]
    transcript_test.write_text(s, encoding="utf-8")

s = calling_test.read_text(encoding="utf-8")
if "reasoningDetailsAccumulatorMergesFragmentsInOrder" not in s:
    test = '''
    @Test fun reasoningDetailsAccumulatorMergesFragmentsInOrder() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.text").put("id", "r1").put("index", 0)
            .put("text", "first ").put("signature", JSONObject.NULL)))
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.text").put("id", "r1").put("index", 0)
            .put("text", "second").put("signature", "sig-1")))
        val snapshot = accumulator.build()
        val item = JSONArray(snapshot.json).getJSONObject(0)
        assertTrue(snapshot.complete)
        assertEquals("first second", item.getString("text"))
        assertEquals("sig-1", item.getString("signature"))
    }

    @Test fun encryptedReasoningDataFragmentsAreConcatenatedWithoutLoss() {
        val accumulator = OpenRouterToolCalling.ReasoningDetailsDeltaAccumulator()
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.encrypted").put("id", "enc-1")
            .put("data", "cipher-part-a").put("format", "provider-signed-v1")))
        accumulator.add(JSONArray().put(JSONObject()
            .put("type", "reasoning.encrypted").put("id", "enc-1")
            .put("data", "cipher-part-b").put("signature", "signature-1")))
        val snapshot = accumulator.build()
        val item = JSONArray(snapshot.json).getJSONObject(0)
        assertTrue(snapshot.complete)
        assertEquals("cipher-part-acipher-part-b", item.getString("data"))
        assertEquals("signature-1", item.getString("signature"))
    }

    @Test fun toolChoiceNoneKeepsFunctionDefinitionsInRequest() {
        val options = com.aetherai.app.data.ChatOptions(
            toolDefinitions = listOf(ProviderToolDefinition("nous.web_search", "Search", """{"type":"object"}""")),
            toolChoice = "none"
        )
        val payload = JSONObject()
        OpenRouterToolCalling.addToolConfiguration(payload, options)
        assertEquals("none", payload.getString("tool_choice"))
        assertEquals(1, payload.getJSONArray("tools").length())
    }

'''
    class_end = s.rfind("\n}")
    if class_end < 0:
        raise SystemExit("Build215 could not find the enclosing test class terminator.")
    s = s[:class_end] + "\n" + test + "\n" + s[class_end:]
    calling_test.write_text(s, encoding="utf-8")

s = main.read_text(encoding="utf-8")
# Re-apply WebView construction changes after loading MainActivity again; the
# reasoning-model patch above edits other files and deliberately reloads it.
old_social = '''                                    WebView(ctx).apply {
                                        CookieManager.getInstance().setAcceptCookie(true)
                                        CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                                        settings.allowFileAccess = false
                                        settings.allowContentAccess = false
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
                                        webViewClient = WebViewClient()
                                        webChromeClient = WebChromeClient()
                                        loadUrl(socialBrowserUrl)
                                        activeSocialWebView = this
                                    }
'''
new_social = '''                                    WebView(ctx).also { webView ->
                                        SocialHubHelper.configureSecureSocialWebView(webView, socialBrowserUrl)
                                        activeSocialWebView = webView
                                    }
'''
if old_social in s:
    s = s.replace(old_social, new_social, 1)
elif "SocialHubHelper.configureSecureSocialWebView(webView, socialBrowserUrl)" not in s:
    raise SystemExit("Social browser WebView construction anchor is missing")

old_canvas = '''                                android.webkit.WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    webViewClient = android.webkit.WebViewClient()
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
'''
new_canvas = '''                                android.webkit.WebView(ctx).apply {
                                    com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
'''
if old_canvas in s:
    s = s.replace(old_canvas, new_canvas, 1)
elif "                                    CodeCanvasExporter.configurePreviewWebView(this)" in s:
    s = s.replace(
        "                                    CodeCanvasExporter.configurePreviewWebView(this)",
        "                                    com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)",
        1
    )
elif "com.aetherai.app.data.CodeCanvasExporter.configurePreviewWebView(this)" not in s:
    raise SystemExit("Canvas WebView construction anchor is missing")

import_line = "import com.aetherai.app.data.OpenRouterChatToolLoopCoordinator"
if import_line not in s:
    anchor = "import com.aetherai.app.data.OpenRouterToolTranscript"
    if anchor not in s:
        raise SystemExit("MainActivity Build214 tool transcript import anchor is missing")
    s = s.replace(anchor, anchor + "\n" + import_line, 1)

old_start = "                var lastAnsweredProviderId = selectedProvider\n                val loopHistory = effectiveHistory.toMutableList()"
end_marker = "                val elapsedMs = (android.os.SystemClock.elapsedRealtime() - requestStartMs).coerceAtLeast(1L)"
if old_start in s:
    start = s.index(old_start)
    end = s.index(end_marker, start)
    replacement = '''                var lastAnsweredProviderId = selectedProvider
                val coordinator = OpenRouterChatToolLoopCoordinator(
                    stream = { routes, history, options -> router.streamExecute(routes, history, options) },
                    currentOwnerSessionId = { agentToolRuntime?.currentOwnerSessionId().orEmpty() },
                    isGuestSession = { guestMode },
                    executeReadOnlyCall = { call, ownerSession ->
                        agentToolRuntime?.executeReadOnlyCall(call, ownerSession)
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
                        lastAnsweredProviderId = event.providerId
                        if (!guestMode && event.isDone && event.providerId == "openrouter") {
                            openRouterUsageLedger.record(com.aetherai.app.data.OpenRouterUsageEntry(
                                timestamp = System.currentTimeMillis(), model = event.actualModelId.ifBlank { event.modelId },
                                requestId = event.requestId, promptTokens = event.promptTokens,
                                completionTokens = event.completionTokens, totalTokens = event.totalTokens,
                                reportedCostCredits = event.costCredits
                            ))
                        }
                        val combinedText = if (!resumePartialThought.isNullOrBlank()) {
                            resumePartialThought.trimEnd() + "\\n" + event.accumulatedText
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
                        val idx = messages.indexOfLast { it.id == streamMsgId }
                        if (idx >= 0) messages[idx] = messages[idx].copy(text = progress)
                    }
                )
                if (loopResult.lastProviderId.isNotBlank()) {
                    lastAnsweredProviderId = loopResult.lastProviderId
                }
                if (!loopResult.stopReason.isNullOrBlank()) {
                    error = loopResult.stopReason
                }
'''
    s = s[:start] + replacement + s[end:]
elif "val loopResult = coordinator.execute(" not in s:
    raise SystemExit("Build214 MainActivity loop block is missing and Build215 coordinator wiring is absent")

old_cancel = '''            } catch (_: CancellationException) {
                if (latestAccumulated.isNotBlank()) {
                    pausedThoughtDraft = latestAccumulated
                }
'''
new_cancel = '''            } catch (_: CancellationException) {
                if (latestAccumulated.isNotBlank()) {
                    pausedThoughtDraft = latestAccumulated
                }
                val cancelledIndex = messages.indexOfLast { it.id == streamMsgId }
                if (cancelledIndex >= 0) {
                    messages[cancelledIndex] = messages[cancelledIndex].copy(
                        text = latestAccumulated.ifBlank { "Request cancelled." }
                    )
                }
'''
if "text = latestAccumulated.ifBlank { \"Request cancelled.\" }" in s:
    pass
elif old_cancel in s:
    s = s.replace(old_cancel, new_cancel, 1)
else:
    raise SystemExit("MainActivity cancellation cleanup anchor is missing")
main.write_text(s, encoding="utf-8")

# Prefer the public Google Cloud Storage mirror of Maven Central, retaining
# Maven Central as fallback to reduce transient HTTP 429 build failures.
settings_text = settings.read_text(encoding="utf-8")
mirror = 'maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }'
plugin_old = "google(); mavenCentral(); gradlePluginPortal()"
plugin_new = f"google(); {mirror}; mavenCentral(); gradlePluginPortal()"
dependency_old = "repositories { google(); mavenCentral() }"
dependency_new = f"repositories {{ google(); {mirror}; mavenCentral() }}"
if plugin_old in settings_text:
    settings_text = settings_text.replace(plugin_old, plugin_new, 1)
elif plugin_new not in settings_text:
    raise SystemExit("Build215 plugin repository mirror anchor is missing")
if dependency_old in settings_text:
    settings_text = settings_text.replace(dependency_old, dependency_new, 1)
elif dependency_new not in settings_text:
    raise SystemExit("Build215 dependency repository mirror anchor is missing")
settings.write_text(settings_text, encoding="utf-8")

s = gradle.read_text(encoding="utf-8")
s = s.replace('versionName = "1.10.168"', 'versionName = "1.10.169"', 1)
s = s.replace("versionCode = 214", "versionCode = 215", 1)
if 'versionName = "1.10.169"' not in s or "versionCode = 215" not in s:
    raise SystemExit("Build215 version metadata could not be applied")
gradle.write_text(s, encoding="utf-8")

print("Applied Build215 testable tool-loop coordinator and end-to-end tests.")
