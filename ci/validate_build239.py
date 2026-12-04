#!/usr/bin/env python3
from pathlib import Path
import sys
root = Path(sys.argv[1])
gradle = (root / "app/build.gradle.kts").read_text()
manager = (root / "app/src/main/java/com/aetherai/app/data/OpenRouterFreeQuotaManager.kt").read_text()
provider = (root / "app/src/main/java/com/aetherai/app/data/OpenAiCompatibleProvider.kt").read_text()
activity = (root / "app/src/main/java/com/aetherai/app/MainActivity.kt").read_text()
tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterFreeQuotaManagerTest.kt").read_text()
router_tests = (root / "app/src/test/java/com/aetherai/app/data/OpenRouterAccountQuotaFallbackTest.kt").read_text()
if "versionCode = 239" not in gradle or 'versionName = "1.10.193"' not in gradle:
    raise SystemExit("Build239 version identity missing.")
for marker in ("free_model_daily_requests", "MAX_REQUESTS_PER_MINUTE = 20", "MAX_AGE_MILLIS", "PREF_KEY_FINGERPRINT", "keyFingerprint != requestedFingerprint", "accountQuotaScope", "recordPlatformRateLimit", "utcDay"):
    if marker not in manager: raise SystemExit(f"Missing quota manager safeguard: {marker}")
if "is_free_tier" in manager: raise SystemExit("Do not infer quota tier from is_free_tier.")
for marker in ("OpenRouterFreeQuotaManager.acquire(model, apiKey)", 'ex.quotaScope == "account"', "openRouterQuotaScope(response.code, body)", 'val streamError = obj.optJSONObject("error")'):
    if marker not in provider: raise SystemExit(f"Missing provider enforcement: {marker}")
for marker in ("OpenRouterFreeQuotaManager.restore(prefs)", "OpenRouterFreeQuotaManager.refreshIfStale(openRouterKey)", "Free-model daily quota:"):
    if marker not in activity: raise SystemExit(f"Missing owner-visible quota status: {marker}")
for marker in ("parsesDocumentedDailyQuotaWithoutInferringFromIsFreeTier", "malformedOrMissingQuotaFailsClosed", "dailyExhaustionBlocksEveryFreeVariant", "staleQuotaSnapshotFailsClosed", "freeModelRequestsShareOnePersistedTwentyPerMinuteWindowAcrossModels", "platform429IsAccountScopedAndBlocksAllOpenRouterFreeModelsUntilReset", "differentApiKeyInvalidatesCachedQuotaBeforeRequest", "accountCreditAndBudgetErrorsAreNeverTreatedAsModelOnly"):
    if marker not in tests: raise SystemExit(f"Missing quota regression: {marker}")
for marker in ("accountScoped429SkipsAllRemainingOpenRouterModelsAndUsesOtherEligibleProvider", "providerScoped429CanTryAnotherOpenRouterEndpoint"):
    if marker not in router_tests: raise SystemExit(f"Missing Build239 router fallback regression: {marker}")
print("Build239 quota, RPM, API-key cache binding, SSE/HTTP account-429 and fallback validation passed.")
