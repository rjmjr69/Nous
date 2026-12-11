# NOUS Project Map — December 10, 2026

## 1. Product architecture

NOUS is a native Android application built with Kotlin and Jetpack Compose. Its core subsystems are:

- **Conversation/UI:** Chat surface, adaptive navigation, Work Center, Tasks screen, model/provider settings, image generation and diagnostics.
- **Provider layer:** Gemini, OpenRouter and other compatible providers; model catalogs; capability and price metadata; streaming/tool calls; quota-aware routing.
- **Privacy/routing:** Free Only hard provider allowlists, zero-price caps, explicit paid authorization, request-level OpenRouter privacy constraints and truthful provider/model attribution.
- **Agent execution:** Host-owned task plans, exact-action approval, bounded waits, idempotency journal, execution provenance, independent result verification and owner review for unknown outcomes.
- **Secure storage:** SecureKeyVault, Android Keystore-backed encryption, encrypted DataStore checkpoints and owner/guest data isolation.
- **Integrations:** Penpot remote MCP OAuth, encrypted token storage, explicit tab-session verification/selection and bounded host-authored read-only inspection are already present in main. Remaining work is owner-device connection acceptance, not a wholesale port of the historical branches.
- **Image generation:** Pollinations device authorization, Quest-only key policy, live model catalog, image request validation and credential-safe diagnostics.

## 2. Mainline truth

Main remains Build305 / 1.10.292 / code305. Merged PRs #46, #47, #49, #50, #52 and #54. Build305 provides the encrypted metadata-only action journal but does not itself complete registry-level dispatch enforcement. No Build306–326 candidate has been merged.

## 3. Active branch topology

### Agent/security chain
- PR #69 / Build318 — clean-mainline agent dispatch, Tasks shortcut and owner outcome review; exact-head PR CI #2116 passed.
- PR #70 / Build319 — owner acknowledgement for external and derived provenance; exact-head PR CI #2171 passed.
- PR #72 / Build320 — strict privacy applied to actual OpenRouter requests; code-bearing exact-head PR CI #2173 passed.
- PR #74 / Build321 — host-controlled Android process-death test. Android CI #2220 passed; host workflow #30 failed before app execution due missing TCG opt-in. Fix commit c940ff8569b184428dfea7f7dc3a4dfa7ed1d2a4; host push #38 in progress.

### GUI/accessibility
- PR #75 / Build322 — Tasks history scroll on compact phones; code head push #2226 and PR #2227 passed.
- PR #76 / Build323 — compact/medium/expanded Work Center layouts; code head push #2234 and PR #2235 passed.
- PR #77 / Build324 — semantic headings, merged quick-action nodes, grouped metric announcements and Compose/Robolectric tests; exact-head PR CI #2254 passed.

### Provider/security follow-ups
- PR #78 / Build325 — Free Only Fastest uses soft preferred_max_latency p90=3.0 rather than explicit sort=latency; push #2260 pending and PR #2261 in progress.
- PR #79 / Build326 — Pollinations sk_ secret redaction and error/header sanitization; PR #2264 in progress.

## 4. Important implementation boundaries

- Build305 journal is encrypted and metadata-only; registry integration and actual process-death proof are separate candidate work.
- Build321 host test is not green yet. The first failure happened before app execution; the TCG environment fix is being validated.
- Build325's latency preference is soft, not a timeout or SLA. The Free Only allowlist and zero-price caps remain hard.
- Build326 redacts Pollinations sk_ secrets; public pk_ app identifiers are not secrets.
- Penpot code is already on main. Historical branches #256–269 and plugin/bridge branches are superseded development streams; do not merge them. Follow the OAuth-first setup guide and complete the real owner connection/tab-selection test.
- Pollinations real Quest-only generation and physical device behavior remain unverified.

## 5. Branch integration rules

Preserve #69 → #70 → #72 → #74. Treat #75 and #76 as sibling GUI branches; #77 is stacked on #76. Treat #78 and #79 as independent siblings on #72. Earlier #55–68 branches are feature history/intermediate ports represented in later cumulative branches; do not merge them independently or blindly.

## 6. Delivery state

All feature PRs remain draft/open. Main remains Build305. No merge, signing, distribution or device acceptance is authorized.
