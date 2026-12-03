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

for path in (main, source_coordinator, source_test, gradle):
    if not path.is_file():
        raise SystemExit(f"Required Build215 input is missing: {path}")

target_coordinator.parent.mkdir(parents=True, exist_ok=True)
target_test.parent.mkdir(parents=True, exist_ok=True)
target_coordinator.write_text(source_coordinator.read_text())
target_test.write_text(source_test.read_text())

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

s = builder.read_text()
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
    builder.write_text(s)

s = runtime.read_text()
if "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)" not in s:
    old_definitions = "AgentToolSchemaBuilder.executableDefinitions(registry)"
    if old_definitions not in s:
        raise SystemExit("Runtime tool-definition call site is missing")
    s = s.replace(old_definitions, "AgentToolSchemaBuilder.executableReadOnlyDefinitions(registry)", 1)
    runtime.write_text(s)

s = builder_test.read_text()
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
    builder_test.write_text(s)

# The backup allowlists include only the app settings file and explicit app
# directories. The Tink keyset is therefore already excluded; remove redundant
# exclusions that Android Lint correctly reports as outside included paths.
for rules_path in (backup_rules, data_extraction_rules):
    rules_text = rules_path.read_text()
    rules_text = rules_text.replace(
        '    <exclude domain="sharedpref" path="aether_tink_keyset_prefs.xml" />\n',
        ''
    )
    rules_path.write_text(rules_text)

# The Canvas intentionally executes local snippets, but it must not have
# network, file, content-provider or external-navigation access.
s = canvas.read_text()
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
        if (head.containsMatchIn(html)) return head.replaceFirst(html) { it.value + meta }
        val htmlTag = Regex("(?i)<html[^>]*>")
        if (htmlTag.containsMatchIn(html)) return htmlTag.replaceFirst(html) { it.value + "<head>$meta</head>" }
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
    canvas.write_text(s)

# The social login WebView requires JavaScript, but only HTTPS navigation to
# known social/auth hosts is allowed; local file/content access and mixed
# content remain disabled, with Safe Browsing enabled.
s = social.read_text()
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
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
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
    social.write_text(s)

# Replace direct JavaScript-enabled WebView construction with the hardened helpers.
s = main.read_text()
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
                                    CodeCanvasExporter.configurePreviewWebView(this)
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    loadDataWithBaseURL("https://nous.local/", htmlDoc, "text/html", "UTF-8", null)
                                }
'''
if old_canvas in s:
    s = s.replace(old_canvas, new_canvas, 1)
elif "CodeCanvasExporter.configurePreviewWebView(this)" not in s:
    raise SystemExit("Canvas WebView construction anchor is missing")

canvas_test_text = canvas_test.read_text()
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
    canvas_test.write_text(canvas_test_text)

social_test_text = social_test.read_text()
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
    }

'''
    social_test_text = social_test_text.rsplit("\n}", 1)[0] + "\n" + new_social_test + "}\n"
    social_test.write_text(social_test_text)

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
                            costCredits = event.costCredits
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
main.write_text(s)

s = gradle.read_text()
s = s.replace('versionName = "1.10.168"', 'versionName = "1.10.169"', 1)
s = s.replace("versionCode = 214", "versionCode = 215", 1)
if 'versionName = "1.10.169"' not in s or "versionCode = 215" not in s:
    raise SystemExit("Build215 version metadata could not be applied")
gradle.write_text(s)

print("Applied Build215 testable tool-loop coordinator and end-to-end tests.")
