#!/usr/bin/env python3
from pathlib import Path
import shutil,sys
root=Path(sys.argv[1]).resolve(); assets=Path(__file__).resolve().parent/"build192"
def p(path,old,new,label):
 f=root/path;s=f.read_text()
 if new in s: print("Already applied",label);return
 if old not in s: raise SystemExit("Missing expected source block: "+label)
 f.write_text(s.replace(old,new,1));print("Applied",label)
for src,dst in [("OpenRouterModelCatalog.kt","app/src/main/java/com/aetherai/app/data/OpenRouterModelCatalog.kt"),("OpenRouterModelCatalogTest.kt","app/src/test/java/com/aetherai/app/OpenRouterModelCatalogTest.kt"),("BUILD192_CHANGELOG.md","BUILD192_CHANGELOG.md")]:
 target=root/dst;target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(assets/src,target)
p("app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt",'''            presetModels = listOf(
                ModelPreset("openrouter/free", "OpenRouter Free Models Router (Auto-Free)", isFreeTier = true),
                ModelPreset("google/gemma-4-31b-it:free", "Gemma 4 31B IT (Free)", isFreeTier = true),
                ModelPreset("google/gemma-4-26b-a4b-it:free", "Gemma 4 26B A4B IT (Free)", isFreeTier = true),
                ModelPreset("nvidia/nemotron-3.5-super-vl:free", "Nemotron 3.5 Super VL (Free)", isFreeTier = true),
                ModelPreset("nvidia/nemotron-3.5-lightning:free", "Nemotron 3.5 Lightning (Free)", isFreeTier = true),
                ModelPreset("nvidia/nemotron-3-ultra:free", "Nemotron 3 Ultra (Free)", isFreeTier = true),
                ModelPreset("baidu/ernie-5.5-flash-preview:free", "ERNIE 5.5 Flash Preview (Free)", isFreeTier = true),
                ModelPreset("deepseek/deepseek-flash", "DeepSeek V4.1 Flash (Paid)", isFreeTier = false),
                ModelPreset("openai/gpt-6.1-terra", "GPT-6.1 Terra (Paid)", isFreeTier = false),
                ModelPreset("anthropic/claude-sonnet-4.6", "Claude Sonnet 4.6 (Paid)", isFreeTier = false)
            ),
''','''            // Live model IDs and billing tiers are supplied by OpenRouterModelCatalog.
            presetModels = emptyList(),
''',"remove static OpenRouter presets")
p("app/src/main/java/com/aetherai/app/data/ProviderCatalog.kt",'''            extraHeaders = mapOf("X-Title" to "NOUS")
''','''            extraHeaders = mapOf("HTTP-Referer" to "https://github.com/rjmjr69/Nous", "X-Title" to "NOUS")
''',"OpenRouter attribution headers")
p("app/src/main/java/com/aetherai/app/data/NousSecurityHardening.kt",'''        val spec = ProviderCatalog.byId(providerId)
        if (!spec.id.equals(providerId.trim(), ignoreCase = true)) return ModelBillingTier.UNKNOWN
        // A custom endpoint can be a paid hosted service; model names alone cannot establish its billing tier.
''','''        val spec = ProviderCatalog.byId(providerId)
        if (!spec.id.equals(providerId.trim(), ignoreCase = true)) return ModelBillingTier.UNKNOWN
        if (spec.id == "openrouter") return OpenRouterModelCatalog.tierFor(cleanModel)
        // A custom endpoint can be a paid hosted service; model names alone cannot establish its billing tier.
''',"use live OpenRouter pricing")
p("app/src/main/java/com/aetherai/app/data/NousSecurityHardening.kt",'''        // A provider's default tier is not proof that an arbitrary model ID is free.
        // Only OpenRouter's explicit :free suffix is accepted as a self-identifying free route.
        if (spec.id == "openrouter" && cleanModel.endsWith(":free", ignoreCase = true)) {
            return ModelBillingTier.FREE
        }
        return ModelBillingTier.UNKNOWN
''','''        // A provider's default tier is not proof that an arbitrary model ID is free.
        return ModelBillingTier.UNKNOWN
''',"remove suffix trust")
p("app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",'''        val eligible = routes.filter { route -> route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi) }
''','''        val eligible = routes.filter { route ->
            if (route.providerId == "openrouter") when (NousSecurityHardening.classifyModelBillingTier(route.providerId, route.model)) {
                ModelBillingTier.FREE -> true
                ModelBillingTier.PAID -> !options.freeOnlyMode && options.allowPaidApi
                ModelBillingTier.UNKNOWN -> false
            } else route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi)
        }
''',"enforce router pricing gate")
m="app/src/main/java/com/aetherai/app/MainActivity.kt"
p(m,"import com.aetherai.app.data.ModelPreset\n","import com.aetherai.app.data.ModelPreset\nimport com.aetherai.app.data.ModelBillingTier\nimport com.aetherai.app.data.OpenRouterModelCatalog\nimport com.aetherai.app.data.NousSecurityHardening\n","imports")
p(m,'''        val prefs = getSharedPreferences("aether_settings", MODE_PRIVATE)
        val store = ConversationStore(filesDir)
''','''        val prefs = getSharedPreferences("aether_settings", MODE_PRIVATE)
        OpenRouterModelCatalog.restore(prefs)
        val store = ConversationStore(filesDir)
''',"restore pricing snapshot")
p(m,'''    var fetchedLiveModels by remember(currentSpec.id) { mutableStateOf<List<String>>(emptyList()) }
''','''    var fetchedLiveModels by remember(currentSpec.id) { mutableStateOf(if (currentSpec.id == "openrouter") OpenRouterModelCatalog.allModels().map { it.id } else emptyList()) }
''',"seed model selector")
p(m,'''        val extras = fetchedLiveModels
            .filterNot { it in existingIds }
            .map { id ->
                ModelPreset(
                    id = id,
                    label = if (id.endsWith(":free")) "$id (Free)" else id,
                    isFreeTier = ProviderCatalog.isModelFreeTier(currentSpec.id, id)
                )
            }
''','''        val extras = fetchedLiveModels.filterNot { it in existingIds }.map { id ->
            val live = if (currentSpec.id == "openrouter") OpenRouterModelCatalog.allModels().firstOrNull { it.id == id } else null
            val tier = if (currentSpec.id == "openrouter") live?.tier ?: ModelBillingTier.UNKNOWN else if (ProviderCatalog.isModelFreeTier(currentSpec.id, id)) ModelBillingTier.FREE else ModelBillingTier.UNKNOWN
            val label = when(tier) { ModelBillingTier.FREE -> "Free · price verified"; ModelBillingTier.PAID -> "Paid"; ModelBillingTier.UNKNOWN -> "Pricing unverified" }
            ModelPreset(id, (live?.name?.takeIf { it.isNotBlank() } ?: id) + " (" + label + ")", tier == ModelBillingTier.FREE)
        }
''',"show actual pricing labels")
p(m,'''    val isCurrentModelFree = ProviderCatalog.isModelFreeTier(currentSpec.id, currentModel)
''','''    val currentModelTier = NousSecurityHardening.classifyModelBillingTier(currentSpec.id, currentModel)
    val currentModelTierLabel = when(currentModelTier) { ModelBillingTier.FREE -> "Free · price verified"; ModelBillingTier.PAID -> "Paid API"; ModelBillingTier.UNKNOWN -> "Pricing unverified" }
''',"distinguish unknown from paid")
p(m,'''                if (isCurrentModelFree) "Free tier" else "Paid API",
''','''                currentModelTierLabel,
''',"show billing status")
p(m,'''                    scope.launch {
                        val ids = prov.fetchAvailableModelIds(currentKey)
                        if (ids.isNotEmpty()) {
                            fetchedLiveModels = ids
                            android.widget.Toast.makeText(context, "Loaded ${ids.size} models", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(context, "No additional models returned", android.widget.Toast.LENGTH_SHORT).show()
                        }
                        fetchingModels = false
                    }
''','''                    scope.launch {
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
''',"refresh and persist catalog")
p(m,'''                Text(if (fetchingModels) "Loading models…" else "Refresh model list", color = Cyan, fontSize = 13.sp)
''','''                Text(if (fetchingModels) "Loading models…" else if (currentSpec.id == "openrouter") "Refresh live catalog & verify pricing" else "Refresh model list", color = Cyan, fontSize = 13.sp)
''',"refresh button label")
p(m,'''        }
    }

    val authMeta = ProviderAccountLinker.metadataFor(currentSpec.id)
''','''        }
        if (currentSpec.id == "openrouter") {
            val catalog = OpenRouterModelCatalog.allModels()
            val free = catalog.count { it.tier == ModelBillingTier.FREE }; val paid = catalog.count { it.tier == ModelBillingTier.PAID }
            val status = if (OpenRouterModelCatalog.isFresh()) "Verified pricing is current." else "Pricing stale or missing; Free Only blocks OpenRouter until refreshed."
            Text(catalog.size.toString() + " catalog entries · " + free + " verified free · " + paid + " paid. " + status,
                color = if (OpenRouterModelCatalog.isFresh()) Muted else Color(0xFFFFC66D), fontSize = 11.sp, lineHeight = 15.sp)
        }
    }

    val authMeta = ProviderAccountLinker.metadataFor(currentSpec.id)
''',"display catalog status")
p(m,'''                    if (primarySpec.id == "gemini" && primaryModel != "gemini-3.5-flash-lite") {
                        add(
                            ProviderRoute(
                                providerId = "gemini",
                                model = "gemini-3.5-flash-lite",
                                isFreeTier = true,
                                supportsWebSearch = true
                            )
                        )
                    }
''','''                    if (primarySpec.id == "gemini" && primaryModel != "gemini-3.5-flash-lite") add(ProviderRoute("gemini", "gemini-3.5-flash-lite", true, true))
                    if (primarySpec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == primaryModel }.take(4).forEach { add(ProviderRoute("openrouter", it.id, true, true)) }
''',"add primary OpenRouter model failover")
p(m,'''                    remaining.forEach { (spec, modelId, isFree) ->
                        add(
                            ProviderRoute(
                                providerId = spec.id,
                                model = modelId,
                                isFreeTier = isFree,
                                supportsWebSearch = spec.supportsWebSearch
                            )
                        )
                    }
''','''                    remaining.forEach { (spec, modelId, isFree) ->
                        add(ProviderRoute(spec.id, modelId, isFree, spec.supportsWebSearch))
                        if (spec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == modelId }.take(4).forEach { add(ProviderRoute("openrouter", it.id, true, true)) }
                    }
''',"add fallback OpenRouter models")
p("app/src/test/java/com/aetherai/app/RouterAndExportTest.kt","import com.aetherai.app.data.OpenAiCompatibleProvider\n","import com.aetherai.app.data.OpenAiCompatibleProvider\nimport com.aetherai.app.data.OpenRouterModelCatalog\nimport com.aetherai.app.data.OpenRouterModelInfo\nimport com.aetherai.app.data.ModelBillingTier\n","router test imports")
p("app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",'''    fun streamsTokensLiveAndFailsOverBeforeFirstChunk() = runBlocking {
        val gemini''','''    fun streamsTokensLiveAndFailsOverBeforeFirstChunk() = runBlocking {
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("openrouter/free","Free",ModelBillingTier.FREE,"0","0",true)))
        val gemini''',"seed streaming route")
p("app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",'''    fun failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider() = runBlocking {
        val gemini''','''    fun failsOverImagePromptsToVisionCapableOpenAiCompatibleProvider() = runBlocking {
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("nvidia/nemotron-3.5-super-vl:free","Vision",ModelBillingTier.FREE,"0","0",true)))
        val gemini''',"seed vision route")
p("app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",'''        assertTrue(ProviderCatalog.isModelFreeTier("openrouter", "some/model:free"))
''','''        assertFalse(ProviderCatalog.isModelFreeTier("openrouter", "some/model:free"))
''',"remove suffix trust test")
p("app/src/test/java/com/aetherai/app/RouterAndExportTest.kt",'''    @Test
    fun catalogIncludesBuiltInProvidersAndModelPresets() {
''','''    @Test
    fun unknownOpenRouterPricingCannotPassFreeOnly() = runBlocking {
        OpenRouterModelCatalog.replace(emptyList()); var called=false
        val fake=FakeProvider("openrouter","OpenRouter",supportsImages=true){called=true;"blocked"}
        val router=QuotaAwareRouter(mapOf("openrouter" to fake),mapOf("openrouter" to "key"))
        val result=runCatching{router.executeWithMetadata(listOf(ProviderRoute("openrouter","vendor/model:free",true)),listOf(ChatMessage(text="test",fromUser=true)),ChatOptions(freeOnlyMode=true,automaticFallback=true,allowPaidApi=false))}
        assertTrue(result.isFailure);assertFalse(called)
    }
    @Test
    fun catalogIncludesBuiltInProvidersAndModelPresets() {
''',"add strict Free Only test")
p("app/src/test/java/com/aetherai/app/NousSecurityHardeningTest.kt","import com.aetherai.app.data.NousSecurityHardening\n","import com.aetherai.app.data.NousSecurityHardening\nimport com.aetherai.app.data.OpenRouterModelCatalog\nimport com.aetherai.app.data.OpenRouterModelInfo\n","security test imports")
p("app/src/test/java/com/aetherai/app/NousSecurityHardeningTest.kt",'''        assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("custom", "unverified-endpoint-model"))
''','''        assertFalse(NousSecurityHardening.isAllowedInFreeOnlyMode("custom", "unverified-endpoint-model"))
        OpenRouterModelCatalog.replace(listOf(OpenRouterModelInfo("provider/model:free","Free",ModelBillingTier.FREE,"0","0",false)))
        assertEquals(ModelBillingTier.FREE,NousSecurityHardening.classifyModelBillingTier("openrouter","provider/model:free"))
        assertEquals(ModelBillingTier.UNKNOWN,NousSecurityHardening.classifyModelBillingTier("openrouter","unlisted/model:free"))
        OpenRouterModelCatalog.replace(emptyList())
''',"test live pricing classifier")
p("app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",'''            code in listOf(500, 502, 503, 504) || "overloaded" in lower || "unavailable" in lower ->
                ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
''','''            code in listOf(404, 500, 502, 503, 504) || "overloaded" in lower || "unavailable" in lower || "no endpoints" in lower ->
                ProviderFailureKind.MODEL_OR_SERVICE_UNAVAILABLE
''',"fail over on missing model or unavailable endpoint")
p("app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt",'''            code == 429 || "quota" in lower || "rate limit" in lower || "insufficient_quota" in lower ->
                ProviderFailureKind.QUOTA_OR_RATE_LIMIT
''','''            code in listOf(402, 429) || "quota" in lower || "rate limit" in lower || "insufficient_quota" in lower ->
                ProviderFailureKind.QUOTA_OR_RATE_LIMIT
''',"fail over on OpenRouter payment or quota gate")
p("app/src/main/java/com/aetherai/app/data/ProviderAccountLinker.kt",'''                "2. If creating manually, click 'Create Key', name it 'NOUS', and leave the credit limit blank for free models.",
''','''                "2. If creating manually, click 'Create Key', name it 'NOUS', and set a strict hard spending limit (prefer a zero-dollar limit if supported); never leave the key unlimited.",
''',"recommend a hard OpenRouter key limit")
p("app/src/main/java/com/aetherai/app/data/ProviderAccountLinker.kt",'''                "3. Copy the key starting with 'sk-or-v1-' and paste it below, then select 'openrouter/free'."
''','''                "3. Copy the key starting with 'sk-or-v1-' and paste it below. Refresh the live catalog and choose a model marked 'Free · price verified'."
''',"guide user to choose a price-verified free model")
p("app/src/main/java/com/aetherai/app/MainActivity.kt",'''            try {
                val routes = buildList {
''','''            try {
                if (!OpenRouterModelCatalog.isFresh() && !providerKeys["openrouter"].isNullOrBlank()) {
                    try {
                        val liveCatalog = OpenRouterModelCatalog.refresh(providerKeys["openrouter"].orEmpty())
                        OpenRouterModelCatalog.persist(prefs, liveCatalog)
                    } catch (_: Exception) {
                        // Stale pricing remains ineligible; continue with other configured free providers.
                    }
                }
                val routes = buildList {
''',"refresh OpenRouter pricing before first fallback attempt")
g=root/"app/build.gradle.kts";s=g.read_text()
if "versionCode = 192" not in s:
 if "versionCode = 191" not in s or 'versionName = "1.10.145"' not in s: raise SystemExit("Unexpected version baseline")
 s=s.replace("versionCode = 191","versionCode = 192",1).replace('versionName = "1.10.145"','versionName = "1.10.146"',1);g.write_text(s)
print("Build192 patch complete")
