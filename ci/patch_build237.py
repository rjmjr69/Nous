#!/usr/bin/env python3
"""Port Build226 endpoint-aware OpenRouter routing onto the verified Build235 capability baseline."""
from pathlib import Path
import re
import shutil
import sys

root = Path(sys.argv[1]).resolve()
repo_root = Path(__file__).resolve().parents[1]
asset_dir = repo_root / "ci/build237"
gradle = root / "app/build.gradle.kts"
ai_types = root / "app/src/main/java/com/aetherai/app/data/AiProvider.kt"
model_catalog = root / "app/src/main/java/com/aetherai/app/data/OpenRouterModelCatalog.kt"
provider = root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt"
activity = root / "app/src/main/java/com/aetherai/app/MainActivity.kt"

# MainActivity lives in com.aetherai.app; explicitly import the new data-layer catalog.

for path in (gradle, ai_types, model_catalog, provider, activity):
    if not path.is_file():
        raise SystemExit(f"Required Build225 source is missing: {path}")

version = gradle.read_text()
if "versionCode = 237" in version and 'versionName = "1.10.191"' in version:
    if (root / "app/src/main/java/com/aetherai/app/data/OpenRouterEndpointCatalog.kt").is_file() and (root / "app/src/main/java/com/aetherai/app/data/OpenRouterByokConfirmation.kt").is_file() and "openRouterByokDisabledConfirmed" in ai_types.read_text():
        print("Build226 direct source patch is already applied.")
        raise SystemExit(0)
if "versionCode = 235" not in version or 'versionName = "1.10.189"' not in version:
    raise SystemExit("Expected verified Build235 source (1.10.189 / 235); refusing an unknown baseline.")

def copy_source(name: str, target: Path):
    source = asset_dir / name
    if not source.is_file():
        raise SystemExit(f"Build226 source/test input is missing: {source}")
    target.parent.mkdir(parents=True, exist_ok=True)
    content = source.read_text()
    if target.exists() and target.read_text() != content:
        raise SystemExit(f"Refusing to overwrite different existing source: {target}")
    target.write_text(content)

copy_source("OpenRouterEndpointCatalog.kt", root / "app/src/main/java/com/aetherai/app/data/OpenRouterEndpointCatalog.kt")
copy_source("OpenRouterProviderRoutingPolicy.kt", root / "app/src/main/java/com/aetherai/app/data/OpenRouterProviderRoutingPolicy.kt")
copy_source("OpenRouterByokConfirmation.kt", root / "app/src/main/java/com/aetherai/app/data/OpenRouterByokConfirmation.kt")
for name in (
    "OpenRouterEndpointCatalogTest.kt",
    "OpenRouterProviderRoutingPolicyTest.kt",
    "OpenRouterByokConfirmationTest.kt",
    "QuotaAwareRouterOpenRouterPolicyTest.kt",
    "OpenRouterModelCatalogRoutingTest.kt",
):
    copy_source(name, root / "app/src/test/java/com/aetherai/app/data" / name)

# Extend request and route contexts with host-derived endpoint allowlists.
source = ai_types.read_text()
old = """    val toolDefinitions: List<ProviderToolDefinition> = emptyList(),
    val toolChoice: String? = null
)"""
new = """    val toolDefinitions: List<ProviderToolDefinition> = emptyList(),
    val toolChoice: String? = null,
    val openRouterAllowedProviders: List<String> = emptyList(),
    val openRouterToolProviders: List<String> = emptyList(),
    val openRouterByokDisabledConfirmed: Boolean = false
)"""
if old in source:
    source = source.replace(old, new, 1)
elif "openRouterToolProviders: List<String> = emptyList()" not in source:
    raise SystemExit("Unexpected ChatOptions shape; refusing to guess.")
old = """    val isFreeTier: Boolean = true,
    val supportsWebSearch: Boolean = false,
    val supportsTools: Boolean = false
)"""
new = """    val isFreeTier: Boolean = true,
    val supportsWebSearch: Boolean = false,
    val supportsTools: Boolean = false,
    val openRouterAllowedProviders: List<String> = emptyList(),
    val openRouterToolProviders: List<String> = emptyList()
)"""
if old in source:
    source = source.replace(old, new, 1)
elif "openRouterAllowedProviders: List<String> = emptyList()" not in source:
    raise SystemExit("Unexpected ProviderRoute shape; refusing to guess.")
ai_types.write_text(source)

# Use the authenticated /models/user catalog and preserve the existing public fallback.
source = model_catalog.read_text()
source = source.replace(
    ' const val CATALOG_URL="https://openrouter.ai/api/v1/models"',
    ' const val CATALOG_URL="https://openrouter.ai/api/v1/models"\n const val USER_CATALOG_URL="https://openrouter.ai/api/v1/models/user"\n fun catalogUrlFor(apiKey:String)=if(apiKey.isNotBlank()) "$USER_CATALOG_URL?output_modalities=all" else "$CATALOG_URL?output_modalities=all"',
    1
)
source = source.replace(".url(CATALOG_URL)", ".url(catalogUrlFor(apiKey))", 1)
if "fun allModels(" not in source:
    source = source.replace(
        " fun verifiedFreeModels(now:Long=System.currentTimeMillis())=if(isFresh(now))models.values.filter{it.tier==ModelBillingTier.FREE}.sortedBy{it.id}else emptyList()",
        " fun allModels(now:Long=System.currentTimeMillis())=if(isFresh(now))models.values.sortedBy{it.id}else emptyList()\n fun verifiedFreeModels(now:Long=System.currentTimeMillis())=if(isFresh(now))models.values.filter{it.tier==ModelBillingTier.FREE}.sortedBy{it.id}else emptyList()",
        1
    )
# Some Build225 source snapshots already contain allModels(); the earlier
# insertion logic could leave an identical second declaration after a retry.
# Remove only byte-identical duplicate declarations; fail closed on distinct overloads.
all_models_lines = [
    line for line in source.splitlines()
    if line.lstrip().startswith("fun allModels(")
]
if len(all_models_lines) > 1:
    if len(set(line.strip() for line in all_models_lines)) != 1:
        raise SystemExit("Conflicting allModels declarations found; refusing automatic source rewrite.")
    kept = False
    normalized = []
    for line in source.splitlines():
        if line.lstrip().startswith("fun allModels("):
            if kept:
                continue
            kept = True
        normalized.append(line)
    source = "\n".join(normalized) + "\n"
if source.count("fun allModels(") != 1:
    raise SystemExit("Expected exactly one allModels declaration after normalization.")
if "fun catalogUrlFor(apiKey:String)" not in source:
    raise SystemExit("Build226 could not add the authenticated model-catalog URL.")
model_catalog.write_text(source)

# Build226's Free Only policy requires a verified provider endpoint allowlist.
# Older generic router tests must supply a fixture allowlist rather than assuming
# a model-level :free suffix is sufficient evidence.
router_tests = root / "app/src/test/java/com/aetherai/app/RouterAndExportTest.kt"
if not router_tests.is_file():
    raise SystemExit("Required router regression tests are missing.")
router_test_source = router_tests.read_text()
route_fixtures = (
    (
        'ProviderRoute("openrouter", "openrouter/free", isFreeTier = true)',
        'ProviderRoute("openrouter", "openrouter/free", isFreeTier = true, openRouterAllowedProviders = listOf("free-test"))'
    ),
    (
        'ProviderRoute("openrouter", "nvidia/nemotron-3.5-super-vl:free", isFreeTier = true)',
        'ProviderRoute("openrouter", "nvidia/nemotron-3.5-super-vl:free", isFreeTier = true, openRouterAllowedProviders = listOf("free-test"))'
    ),
)
for old_route, new_route in route_fixtures:
    if old_route in router_test_source:
        router_test_source = router_test_source.replace(old_route, new_route, 1)
    elif new_route not in router_test_source:
        raise SystemExit("Could not safely update OpenRouter test fixture with a verified endpoint allowlist.")
for old_options, new_options in (
    (
        'options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false)\n        ).toList()',
        'options = ChatOptions(freeOnlyMode = true, automaticFallback = true, allowPaidApi = false, openRouterByokDisabledConfirmed = true)\n        ).toList()'
    ),
    (
        'options = ChatOptions(freeOnlyMode = true, automaticFallback = true)\n        )\n        assertEquals("Vision reply from OpenRouter", res.text)',
        'options = ChatOptions(freeOnlyMode = true, automaticFallback = true, openRouterByokDisabledConfirmed = true)\n        )\n        assertEquals("Vision reply from OpenRouter", res.text)'
    ),
):
    if old_options in router_test_source:
        router_test_source = router_test_source.replace(old_options, new_options, 1)
    elif new_options not in router_test_source:
        raise SystemExit("OpenRouter fallback regression fixture must model explicit owner BYOK confirmation.")
router_tests.write_text(router_test_source)

# Enforce provider-level endpoint pinning in both request construction and router selection.
source = provider.read_text()
old = """        if (id == "openrouter") {
            OpenRouterToolCalling.addToolConfiguration(payload, options)
        }"""
new = """        if (id == "openrouter") {
            OpenRouterToolCalling.addToolConfiguration(payload, options)
            if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options)) {
                if (!options.openRouterByokDisabledConfirmed) {
                    throw ProviderException(
                        providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                        message = "OpenRouter Free Only is blocked until you confirm no BYOK key can apply to this NOUS API key."
                    )
                }
                val tags = if (options.toolDefinitions.isNotEmpty()) options.openRouterToolProviders else options.openRouterAllowedProviders
                val providerConfig = OpenRouterProviderRoutingPolicy.buildProviderConfig(tags, requireParameters = options.toolDefinitions.isNotEmpty())
                    ?: throw ProviderException(
                        providerId = id, model = model, kind = ProviderFailureKind.UNSUPPORTED_CAPABILITY,
                        message = "No verified zero-priced OpenRouter endpoint is available for this model; the request was skipped."
                    )
                payload.put("provider", providerConfig)
            }
        }"""
if old not in source:
    raise SystemExit("Could not locate OpenRouter provider request configuration.")
source = source.replace(old, new, 1)

old = """    private fun filterEligibleRoutes(routes: List<ProviderRoute>, options: ChatOptions): List<ProviderRoute> {
        // Paid routes require the explicit Allow Paid Fallback authorization.
        val eligible = routes.filter { route ->
            if (route.providerId == "openrouter") when (NousSecurityHardening.classifyModelBillingTier(route.providerId, route.model)) {
                ModelBillingTier.FREE -> true
                ModelBillingTier.PAID -> !OpenRouterBudgetPolicy.shouldBlockPaid(options.openRouterMonthSpendCredits, options.openRouterBudgetCredits, options.freeOnlyMode, options.allowPaidApi)
                ModelBillingTier.UNKNOWN -> false
            } else route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi)
        }"""
new = """    internal fun filterEligibleRoutes(routes: List<ProviderRoute>, options: ChatOptions): List<ProviderRoute> {
        // OpenRouter endpoint prices are authoritative whenever paid API use is not explicitly enabled.
        val eligible = routes.filter { route ->
            if (route.providerId == "openrouter") {
                if (OpenRouterProviderRoutingPolicy.isFreeOnlyEnforced(options)) {
                    val tags = if (options.toolDefinitions.isNotEmpty()) route.openRouterToolProviders else route.openRouterAllowedProviders
                    OpenRouterProviderRoutingPolicy.isFreeOnlyRouteEligible(options, tags)
                } else when (NousSecurityHardening.classifyModelBillingTier(route.providerId, route.model)) {
                    ModelBillingTier.FREE -> true
                    ModelBillingTier.PAID -> !OpenRouterBudgetPolicy.shouldBlockPaid(options.openRouterMonthSpendCredits, options.openRouterBudgetCredits, options.freeOnlyMode, options.allowPaidApi)
                    ModelBillingTier.UNKNOWN -> false
                }
            } else route.isFreeTier || (!options.freeOnlyMode && options.allowPaidApi)
        }"""
if old not in source:
    raise SystemExit("Could not locate OpenRouter route eligibility policy.")
source = source.replace(old, new, 1)
old_options = """toolDefinitions = if (provider.id == "openrouter" && route.supportsTools) options.toolDefinitions else emptyList()
            )"""
new_options = """toolDefinitions = if (provider.id == "openrouter" && route.supportsTools) options.toolDefinitions else emptyList(),
                openRouterAllowedProviders = route.openRouterAllowedProviders,
                openRouterToolProviders = route.openRouterToolProviders
            )"""
count = source.count(old_options)
if count < 2:
    raise SystemExit(f"Expected both OpenRouter request paths to carry endpoint allowlists; found {count}.")
source = source.replace(old_options, new_options)
provider.write_text(source)

# Restore the endpoint cache and refresh a small bounded set before building candidate routes.
source = activity.read_text()
if "import com.aetherai.app.data.OpenRouterEndpointCatalog" not in source:
    package_line = "package com.aetherai.app\n"
    if not source.startswith(package_line):
        raise SystemExit("Unexpected MainActivity package header; refusing to insert imports blindly.")
    source = source.replace(package_line, package_line + "\nimport com.aetherai.app.data.OpenRouterEndpointCatalog\n", 1)
if "import com.aetherai.app.data.OpenRouterByokConfirmation" not in source:
    source = source.replace(
        "import com.aetherai.app.data.OpenRouterEndpointCatalog\n",
        "import com.aetherai.app.data.OpenRouterEndpointCatalog\nimport com.aetherai.app.data.OpenRouterByokConfirmation\n",
        1
    )
if "OpenRouterEndpointCatalog.restore(prefs)" not in source:
    source = source.replace(
        "OpenRouterModelCatalog.restore(prefs)",
        "OpenRouterModelCatalog.restore(prefs)\n        OpenRouterEndpointCatalog.restore(prefs)",
        1
    )
refresh_anchor = """                val routes = buildList {
                    val primarySpec = ProviderCatalog.byId(selectedProvider)"""
refresh_block = """                val openRouterKey = providerKeys["openrouter"].orEmpty()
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
                    val primarySpec = ProviderCatalog.byId(selectedProvider)"""
if refresh_anchor not in source:
    raise SystemExit("Could not locate MainActivity route construction.")
source = source.replace(refresh_anchor, refresh_block, 1)

source = source.replace(
    "supportsTools = primarySpec.id == \"openrouter\" && OpenRouterModelCatalog.supportsTools(primaryModel)\n                        )",
    "supportsTools = primarySpec.id == \"openrouter\" && OpenRouterModelCatalog.supportsTools(primaryModel),\n                            openRouterAllowedProviders = if (primarySpec.id == \"openrouter\") OpenRouterEndpointCatalog.freeProviderTagsFor(primaryModel) else emptyList(),\n                            openRouterToolProviders = if (primarySpec.id == \"openrouter\") OpenRouterEndpointCatalog.freeProviderTagsFor(primaryModel, requireTools = true) else emptyList()\n                        )",
    1
)
old_fallback = """if (primarySpec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == primaryModel }.take(4).forEach { add(ProviderRoute("openrouter", it.id, true, true, OpenRouterModelCatalog.supportsTools(it.id))) }"""
new_fallback = """if (primarySpec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == primaryModel }.take(4).forEach { model ->
                        val tags = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id)
                        if (tags.isNotEmpty()) add(ProviderRoute(
                            "openrouter", model.id, true, true, OpenRouterModelCatalog.supportsTools(model.id),
                            openRouterAllowedProviders = tags,
                            openRouterToolProviders = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id, requireTools = true)
                        ))
                    }"""
if old_fallback not in source:
    raise SystemExit("Could not locate primary OpenRouter fallback route builder.")
source = source.replace(old_fallback, new_fallback, 1)
old_remaining = """add(ProviderRoute(spec.id, modelId, isFree, spec.supportsWebSearch, spec.id == "openrouter" && OpenRouterModelCatalog.supportsTools(modelId)))
                        if (spec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == modelId }.take(4).forEach { add(ProviderRoute("openrouter", it.id, true, true, OpenRouterModelCatalog.supportsTools(it.id))) }"""
new_remaining = """add(ProviderRoute(
                            spec.id, modelId, isFree, spec.supportsWebSearch,
                            spec.id == "openrouter" && OpenRouterModelCatalog.supportsTools(modelId),
                            openRouterAllowedProviders = if (spec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(modelId) else emptyList(),
                            openRouterToolProviders = if (spec.id == "openrouter") OpenRouterEndpointCatalog.freeProviderTagsFor(modelId, requireTools = true) else emptyList()
                        ))
                        if (spec.id == "openrouter") OpenRouterModelCatalog.verifiedFreeModels().filterNot { it.id == modelId }.take(4).forEach { model ->
                            val tags = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id)
                            if (tags.isNotEmpty()) add(ProviderRoute(
                                "openrouter", model.id, true, true, OpenRouterModelCatalog.supportsTools(model.id),
                                openRouterAllowedProviders = tags,
                                openRouterToolProviders = OpenRouterEndpointCatalog.freeProviderTagsFor(model.id, requireTools = true)
                            ))
                        }"""
if old_remaining not in source:
    raise SystemExit("Could not locate remaining-provider route builder.")
source = source.replace(old_remaining, new_remaining, 1)
options_anchor = """                    openRouterMonthSpendCredits = openRouterUsageLedger.monthToDateSpendCredits()
                )"""
options_replacement = """                    openRouterMonthSpendCredits = openRouterUsageLedger.monthToDateSpendCredits(),
                    openRouterByokDisabledConfirmed = OpenRouterByokConfirmation.isConfirmed(prefs, providerKeys["openrouter"].orEmpty())
                )"""
if options_anchor not in source:
    raise SystemExit("Could not locate MainActivity ChatOptions builder for BYOK confirmation.")
source = source.replace(options_anchor, options_replacement, 1)

ui_anchor = """            Text(catalog.size.toString() + " catalog entries · " + free + " verified free · " + paid + " paid. " + status,
                color = if (OpenRouterModelCatalog.isFresh()) Muted else Color(0xFFFFC66D), fontSize = 11.sp, lineHeight = 15.sp)

            val ledger ="""
ui_replacement = """            Text(catalog.size.toString() + " catalog entries · " + free + " verified free · " + paid + " paid. " + status,
                color = if (OpenRouterModelCatalog.isFresh()) Muted else Color(0xFFFFC66D), fontSize = 11.sp, lineHeight = 15.sp)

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

            val ledger ="""
if ui_anchor not in source:
    raise SystemExit("Could not locate OpenRouter settings block for BYOK confirmation.")
source = source.replace(ui_anchor, ui_replacement, 1)

activity.write_text(source)

version = gradle.read_text()
version = version.replace("versionCode = 235", "versionCode = 237", 1)
version = version.replace('versionName = "1.10.189"', 'versionName = "1.10.191"', 1)
gradle.write_text(version)
print("Build237 OpenRouter endpoint catalog, strict free endpoint routing, provider request pinning and tests applied.")
