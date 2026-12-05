# NOUS — Current Development Status

**Updated:** December 5, 2026  
**Verified provider-routing baseline:** [Build245](https://github.com/rjmjr69/Nous/tree/feature/build245-openrouter-reset-header-resilience)  
**Build245 CI:** [Run #853 — passed](https://github.com/rjmjr69/Nous/actions/runs/47459904699)  
**Build246 CI:** [Run #854 — failed Kotlin test compilation](https://github.com/rjmjr69/Nous/actions/runs/47460003120)  
**Build247 repair branch:** [feature/build247-quota-router-test-fixture-fix](https://github.com/rjmjr69/Nous/tree/feature/build247-quota-router-test-fixture-fix)

## Current build matrix

| Build | Focus | Status |
|---:|---|---|
| 242 | Optional Full/Lite local runtime packaging | CI passed; device acceptance pending |
| 243 | Owner-controlled adaptive presentation and truthful activity | CI passed |
| 244 | OpenRouter limit-source-aware quota classification | CI passed |
| 245 | OpenRouter reset-header and Retry-After resilience | CI passed; Full/Lite APKs and tests passed |
| 246 | Quota-source-to-router integration tests | Failed test compilation; APK assembly succeeded |
| 247 | Repair regression test fixture placement | New isolated branch; CI pending |

## Build246 diagnostic finding

The Build246 patch appended test methods after the closing brace of `OpenRouterAccountQuotaFallbackTest.kt`. The methods were therefore outside the fixture class and could not access `seedFreeModels`, `FakeProvider`, `routes`, and `options`. This is a deterministic test-source placement defect, not an OpenRouter runtime failure or transient dependency failure.

## Build247 correction

Build247 is based on the verified Build245 branch. It inserts the same account-wide and upstream-pool limit-source integration tests inside the existing fixture class and validates their unique presence and placement. Free Only remains explicit and paid API use remains disabled in both tests.

## Penpot / GUI research

Penpot can be used without a local installation through its hosted editor and hosted MCP server. However, this ChatGPT workspace currently has no Penpot connector, so direct canvas editing is not yet available from this session. Never place a Penpot MCP key in chat, source code, or GitHub. GUI work remains mockup/research only; no production GUI changes are authorized.

## Release and acceptance boundaries

All CI APKs discussed here are debug artifacts. CI success is not physical-device acceptance, release signing, or production publication. Do not merge to main or release without owner approval. Full research and branch history: `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`.
