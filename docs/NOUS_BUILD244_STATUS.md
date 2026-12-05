# Build244 — OpenRouter Limit-Source-Aware Quota Classification

**Branch:** `feature/build244-openrouter-limit-source-intelligence`  
**Base:** Build243 adaptive/activity branch  
**Target:** NOUS 1.10.198 / versionCode 244  
**Status:** source patch and validator passed in CI run #851; APK/tests still pending.

## Scope
- Prioritize OpenRouter `error.metadata.limit_source` over the older `provider_code` heuristic.
- Classify OpenRouter free-tier per-minute/daily limits, in-flight budget, key limits and credit errors as account-scoped.
- Classify upstream provider shared-pool capacity errors as provider/model-scoped.
- Preserve conservative legacy fallback for unknown/new limit-source values.
- Add regression tests for explicit mappings and unknown-value fallback.

## Security and Free Only
- An account-wide free-tier limit blocks all free model IDs; model rotation cannot evade it.
- Upstream capacity failover is permitted only to another currently eligible provider/model.
- No automatic paid fallback, credit purchase, or provider policy change.
- Paid routes remain blocked unless the owner explicitly authorizes them under existing controls.

## CI evidence
- Run #849 failed because the workflow attempted to execute the Build244 patcher before the file had been present in the checked-out commit; this was a repository commit-order/race issue, not a Kotlin test result.
- Run #850 was cancelled during the corrected sequential file commit.
- Run #851 successfully applied and validated Build244 patch and tests. Full CodeQL/Gradle/tests/APK pipeline is still in progress.
- Do not mark Build244 verified until all unit tests pass and APK artifacts are available.

## Research
See `docs/NOUS_RESEARCH_REPORT_BUILD244_OPENROUTER_LIMIT_SOURCE_2026-12-05.md`.
