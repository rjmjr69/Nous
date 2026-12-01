#!/usr/bin/env python3
from pathlib import Path
import re,sys
root=Path(sys.argv[1]); app=root/'app/src/main/java/com/aetherai/app'
def rep(path,old,new,label):
 s=path.read_text(); n=s.count(old)
 if n!=1: raise SystemExit(f'{label}: expected 1 anchor, found {n}')
 path.write_text(s.replace(old,new,1))
p=app/'data/AiProvider.kt'
rep(p,'    val eligibleRouteCount: Int = 0\n)\n\n/** Structured failure reason','''    val eligibleRouteCount: Int = 0,
    val routeExecutionTrace: String = "",
    val fallbackReason: String = ""
)

/** Structured failure reason''','event fields')
p=app/'data/ChatMessage.kt'
rep(p,'    val eligibleRouteCount: Int = 0\n)','''    val eligibleRouteCount: Int = 0,
    val routeExecutionTrace: String = "",
    val fallbackReason: String = ""
)''','message fields')
p=app/'data/OpenAiCompatibleProvider.kt'; s=p.read_text(); stream=s.index('    fun streamExecute(')
old='''        var lastError: Throwable? = null
        val providersWithRejectedCredentials = mutableSetOf<String>()
        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId in providersWithRejectedCredentials) continue
            val provider = providers[route.providerId] ?: continue
            if ((hasImages && !provider.supportsImages) || (hasNonImageDocs && provider.id != "gemini" && provider.id != "anthropic")) {'''
new='''        var lastError: Throwable? = null
        val providersWithRejectedCredentials = mutableSetOf<String>()
        val routeExecutionTrace = mutableListOf<String>()
        for ((index, route) in eligibleRoutes.withIndex()) {
            if (route.providerId in providersWithRejectedCredentials) {
                routeExecutionTrace.add("${route.providerId}:${route.model} — skipped: credentials already rejected")
                continue
            }
            val provider = providers[route.providerId]
            if (provider == null) {
                routeExecutionTrace.add("${route.providerId}:${route.model} — skipped: provider not registered")
                continue
            }
            if ((hasImages && !provider.supportsImages) || (hasNonImageDocs && provider.id != "gemini" && provider.id != "anthropic")) {
                routeExecutionTrace.add("${provider.displayName}:${route.model} — skipped: unsupported attachment capability")'''
pos=s.index(old,stream); s=s[:pos]+s[pos:].replace(old,new,1)
old='''                lastError = missingKey
                providersWithRejectedCredentials.add(provider.id)
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw missingKey
                continue
            }
            val perCallOptions = options.copy('''
new='''                lastError = missingKey
                routeExecutionTrace.add("${provider.displayName}:${route.model} — skipped: missing or invalid API key")
                providersWithRejectedCredentials.add(provider.id)
                if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw missingKey
                continue
            }
            val perCallOptions = options.copy('''
pos=s.index(old,stream); s=s[:pos]+s[pos:].replace(old,new,1)
old='''            val didFailOver = index > 0
            var emittedAnyChunk = false
            var latestText = ""

            try {'''
new='''            var emittedAnyChunk = false
            var latestText = ""
            routeExecutionTrace.add("${provider.displayName}:${route.model} — request started")
            val currentAttemptIndex = routeExecutionTrace.lastIndex
            val actualFallback = routeExecutionTrace.dropLast(1).any { it.contains(" — failed:") || it.contains(" — skipped:") }
            val fallbackReason = routeExecutionTrace.dropLast(1).filter { it.contains(" — failed:") || it.contains(" — skipped:") }.joinToString("; ")

            try {'''
pos=s.index(old,stream); s=s[:pos]+s[pos:].replace(old,new,1)
old='''                if (latestText.isNotBlank()) {
                    emit(
                        StreamRouteEvent('''
new='''                if (latestText.isNotBlank()) {
                    routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — succeeded"
                    emit(
                        StreamRouteEvent('''
pos=s.index(old,stream); s=s[:pos]+s[pos:].replace(old,new,1)
end=s.index('\n    }\n}',stream); part=s[stream:end]
part=part.replace('didFailOver = didFailOver,','didFailOver = actualFallback,',2)
part=part.replace('''                            eligibleRouteCount = eligibleRoutes.size
                        )''','''                            eligibleRouteCount = eligibleRoutes.size,
                            routeExecutionTrace = routeExecutionTrace.joinToString("\\n"),
                            fallbackReason = fallbackReason
                        )''',2)
s=s[:stream]+part+s[end:]
needle='''                    return@flow
                }
            } catch (ex: ProviderException) {'''
replacement='''                    return@flow
                } else {
                    val emptyResponse = ProviderException(
                        providerId = provider.id,
                        model = route.model,
                        kind = ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE,
                        message = "Provider returned an empty response."
                    )
                    lastError = emptyResponse
                    routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — failed: MODEL_OR_SERVICE_UNAVAILABLE — Provider returned an empty response"
                    if (!options.automaticFallback || index == eligibleRoutes.lastIndex) throw emptyResponse
                }
            } catch (ex: ProviderException) {'''
pos=s.index(needle,stream); s=s[:pos]+s[pos:].replace(needle,replacement,1)
old='''            } catch (ex: ProviderException) {
                lastError = ex
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {'''
new='''            } catch (ex: ProviderException) {
                lastError = ex
                val status = ex.statusCode?.let { " HTTP ${it}" }.orEmpty()
                val detail = ex.message.orEmpty().replace('\\n', ' ').replace('\\r', ' ').take(180)
                routeExecutionTrace[currentAttemptIndex] = "${provider.displayName}:${route.model} — failed: ${ex.kind}${status} — ${detail}"
                if (ex.kind == ProviderFailureKind.MISSING_OR_INVALID_KEY) {'''
pos=s.index(old,stream); s=s[:pos]+s[pos:].replace(old,new,1); p.write_text(s)

p=app/'MainActivity.kt'; s=p.read_text()
for imp in ['import androidx.compose.foundation.gestures.awaitEachGesture\n','import androidx.compose.foundation.gestures.awaitFirstDown\n','import androidx.compose.ui.input.pointer.calculateZoom\n']:
 if imp.strip() not in s: s=s.replace('import androidx.compose.foundation.gestures.detectDragGestures\n','import androidx.compose.foundation.gestures.detectDragGestures\n'+imp,1)
rep(p,'.put("plannedRouteOrder", message.plannedRouteOrder)\n                .put("eligibleRouteCount", message.eligibleRouteCount)','.put("plannedRouteOrder", message.plannedRouteOrder)\n                .put("eligibleRouteCount", message.eligibleRouteCount)\n                .put("routeExecutionTrace", message.routeExecutionTrace)\n                .put("fallbackReason", message.fallbackReason)','serialize')
rep(p,'            plannedRouteOrder = item.optString("plannedRouteOrder", ""),\n            eligibleRouteCount = item.optInt("eligibleRouteCount", 0)','            plannedRouteOrder = item.optString("plannedRouteOrder", ""),\n            eligibleRouteCount = item.optInt("eligibleRouteCount", 0),\n            routeExecutionTrace = item.optString("routeExecutionTrace", ""),\n            fallbackReason = item.optString("fallbackReason", "")','deserialize')
rep(p,'                        plannedRouteOrder = event.plannedRouteOrder,\n                        eligibleRouteCount = event.eligibleRouteCount\n                    )','                        plannedRouteOrder = event.plannedRouteOrder,\n                        eligibleRouteCount = event.eligibleRouteCount,\n                        routeExecutionTrace = event.routeExecutionTrace,\n                        fallbackReason = event.fallbackReason\n                    )','stream message')
rep(p,'    @Composable\n    fun ColumnScope.ChatTabContent() {\n        if (messages.isEmpty()) {','    @Composable\n    fun ColumnScope.ChatTabContent() {\n        var chatTextScale by remember { mutableStateOf(1f) }\n        if (messages.isEmpty()) {','chat state')
rep(p,'''.fillMaxWidth()
                    .padding(horizontal = if (chatFocusMode) 10.dp else 16.dp),
                contentPadding = PaddingValues(vertical = if (chatFocusMode) 8.dp else 14.dp),''','''.fillMaxWidth()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                if (event.changes.count { it.pressed } >= 2) {
                                    val pointers = event.changes.filter { it.pressed }.take(2)
                                    if (pointers.size == 2) {
                                        val oldX = pointers[0].previousPosition.x - pointers[1].previousPosition.x
                                        val oldY = pointers[0].previousPosition.y - pointers[1].previousPosition.y
                                        val newX = pointers[0].position.x - pointers[1].position.x
                                        val newY = pointers[0].position.y - pointers[1].position.y
                                        val oldDistance = kotlin.math.sqrt(oldX * oldX + oldY * oldY)
                                        val newDistance = kotlin.math.sqrt(newX * newX + newY * newY)
                                        val zoom = if (oldDistance > 0f) newDistance / oldDistance else 1f
                                        if (zoom.isFinite() && zoom != 1f) chatTextScale = (chatTextScale * zoom).coerceIn(0.8f, 2.4f)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    }
                    .pointerInput(Unit) { detectTapGestures(onDoubleTap = { chatTextScale = 1f }) }
                    .padding(horizontal = if (chatFocusMode) 10.dp else 16.dp),
                contentPadding = PaddingValues(vertical = if (chatFocusMode) 8.dp else 14.dp),''','chat pinch')
rep(p,'                        message = m,\n                        expandedWidth = chatFocusMode,','                        message = m,\n                        expandedWidth = chatFocusMode,\n                        textScale = chatTextScale,','bubble call')
rep(p,'text = "Route: ${message.routingModeLabel} · ${message.eligibleRouteCount} eligible · ${if (message.didFailOver) "failover used" else "first route succeeded"}",','text = "Route: ${message.routingModeLabel} · ${message.eligibleRouteCount} routes eligible · ${if (message.didFailOver) "fallback used" else "first route succeeded"}",','route label')
rep(p,'''                    if (message.plannedRouteOrder.isNotBlank()) {
                        Text("Planned route order: ${message.plannedRouteOrder}", color = Muted.copy(alpha = 0.82f), fontSize = 9.sp, maxLines = 2)
                    }''','''                    if (message.plannedRouteOrder.isNotBlank()) {
                        Text("Planned order: ${message.plannedRouteOrder}", color = Muted.copy(alpha = 0.82f), fontSize = 10.sp, maxLines = 2)
                    }
                    if (message.routeExecutionTrace.isNotBlank()) {
                        Text("Actual attempts:\\n${message.routeExecutionTrace}", color = if (message.didFailOver) Color(0xFFFFC078) else Muted, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 5)
                    }
                    if (message.fallbackReason.isNotBlank()) {
                        Text("Fallback reason: ${message.fallbackReason}", color = Color(0xFFFFC078), fontSize = 10.sp, lineHeight = 14.sp, maxLines = 3)
                    }''','diagnostics UI')
rep(p,'private fun MessageBubble(\n    message: ChatMessage,\n    expandedWidth: Boolean = false,','private fun MessageBubble(\n    message: ChatMessage,\n    expandedWidth: Boolean = false,\n    textScale: Float = 1f,','bubble signature')
rep(p,'val fs = LocalNousUi.current.fontScale; Text(message.text, color = LocalNousUi.current.textBody, fontSize = (15f * fs).sp, lineHeight = (22f * fs).sp)','val fs = LocalNousUi.current.fontScale * textScale; Text(message.text, color = LocalNousUi.current.textBody, fontSize = (15f * fs).sp, lineHeight = (22f * fs).sp)','user text scale')
rep(p,'RichMessageText(text = message.text, onCopyCode = onCopyCode, onUseCode = onUseCode, onPreviewCode = onPreviewCode, onSaveCode = onSaveCode, onOpenImage = onOpenImage)','RichMessageText(text = message.text, textScale = textScale, onCopyCode = onCopyCode, onUseCode = onUseCode, onPreviewCode = onPreviewCode, onSaveCode = onSaveCode, onOpenImage = onOpenImage)','rich text call')
p.write_text(s)

p=app/'RichMessageRenderer.kt'; s=p.read_text()
rep(p,'fun RichMessageText(\n    text: String,\n    textColor: Color = LocalNousUi.current.textBody,','fun RichMessageText(\n    text: String,\n    textColor: Color = LocalNousUi.current.textBody,\n    textScale: Float = 1f,','renderer signature')
rep(p,'    val fs = ui.fontScale','    val fs = ui.fontScale * textScale.coerceIn(0.8f, 2.4f)','renderer scale')

p=root/'app/src/test/java/com/aetherai/app/RouterAndExportTest.kt'; s=p.read_text()
anchor='''    @Test
    fun streamEventsExposeActualProviderModelAndRoutingPlan() = runBlocking {'''
test='''    @Test
    fun streamTraceShowsEachGeminiModelFailureBeforePollinationsSucceeds() = runBlocking {
        val gemini = FakeProvider("gemini", "Google Gemini", supportsImages = true) { model ->
            val code = if (model == "gemini-3.8-flash") 404 else 429
            val kind = if (code == 404) ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE else ProviderFailureKind.QUOTA_OR_RATE_LIMIT
            throw ProviderException("gemini", model, kind, if (code == 404) "Model not found" else "Quota exceeded", code)
        }
        val pollinations = FakeProvider("pollinations", "Pollinations") { "Actual Pollinations answer" }
        val router = QuotaAwareRouter(
            providers = mapOf("gemini" to gemini, "pollinations" to pollinations),
            apiKeys = mapOf("gemini" to "gemini-key", "pollinations" to "pollinations-key")
        )
        val events = router.streamExecute(
            routes = listOf(
                ProviderRoute("gemini", "gemini-3.8-flash", isFreeTier = true),
                ProviderRoute("gemini", "gemini-3.5-flash-lite", isFreeTier = true),
                ProviderRoute("pollinations", "openai", isFreeTier = true)
            ),
            history = listOf(ChatMessage(text = "Explain an alternator", fromUser = true)),
            options = ChatOptions(freeOnlyMode = true, automaticFallback = true, routingModeLabel = "Smart")
        ).toList()
        val final = events.last()
        assertEquals("pollinations", final.providerId)
        assertTrue(final.didFailOver)
        assertTrue(final.routeExecutionTrace.contains("gemini-3.8-flash — failed: MODEL_OR_SERVICE_UNAVAILABLE HTTP 404"))
        assertTrue(final.routeExecutionTrace.contains("gemini-3.5-flash-lite — failed: QUOTA_OR_RATE_LIMIT HTTP 429"))
        assertTrue(final.routeExecutionTrace.contains("Pollinations:openai — succeeded"))
        assertTrue(final.fallbackReason.contains("Model not found"))
        assertTrue(final.fallbackReason.contains("Quota exceeded"))
    }

    @Test
    fun streamEventsExposeActualProviderModelAndRoutingPlan() = runBlocking {'''
assert s.count(anchor)==1,'trace test anchor'; s=s.replace(anchor,test,1); p.write_text(s)

p=root/'app/build.gradle.kts'; s=p.read_text()
s,n1=re.subn(r'versionCode\s*=\s*185','versionCode = 186',s,count=1)
s,n2=re.subn(r'versionName\s*=\s*"1\.10\.139"','versionName = "1.10.140"',s,count=1)
if n1!=1 or n2!=1: raise SystemExit(f'version anchors {n1}/{n2}')
p.write_text(s)
(root/'BUILD186_CHANGELOG.md').write_text("""# NOUS Build 186 — Provider execution evidence and chat-only text zoom

- Record actual provider/model attempts, skipped routes, success, typed failure, HTTP status, and fallback reason inside the streaming router.
- Show actual attempt history separately from planned route order; provider/model badge identifies the adapter that returned the answer.
- Add a multi-provider regression test covering two Gemini model failures followed by Pollinations success.
- Add pinch-to-zoom for conversation text only (80%–240%); double-tap in the conversation window resets to 100%.
- Preserve one-finger scrolling and leave composer, navigation, buttons, and app-wide text unchanged.
- No new runtime dependencies. Version 1.10.140 (versionCode 186).
""")
print("Applied Build186 provider execution trace and chat-only pinch zoom.")
