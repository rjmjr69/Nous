# CURRENT RESUME POINTER — 2026-12-17 06:35 UTC

**This section supersedes every historical checkpoint below.** Query live refs and exact-head checks before resuming.

## Mission and constraints

NOUS is an interoperable Android assistant and task-execution orchestrator. The owner states the outcome; NOUS discovers legitimate capabilities, applies policy, obtains authorization at the correct boundary, executes bounded work and verifies the result. First run should be install-and-use with visual/permission setup, not user-pasted AI API keys. Prefer deterministic local capabilities and Android-managed inference. Remote services must disclose data egress and remain Free Only unless the owner explicitly authorizes paid use. No embedded shared secrets, automatic model downloads, hidden permissions, remote credential forwarding or arbitrary agent/tool execution. Discovery is never execution authority.

## Mainline and Build380 candidate

- Main: `6c360b88e494770e09a364e6989e048a12eaa951`; latest integrated app remains **Build378 / 1.10.324 / versionCode 378**.
- Active code PR: [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`, PR head and latest source-code head **`243402cbcf1f0b67d9cc2d0163d89aefc34928a6`**, base main, **360 ahead / 0 behind**, 65 changed files. Candidate **Build380 / 1.10.326 / versionCode 380**.
- Main history has been reconciled; the branch is 0 commits behind main.
- Exact-head CI on `243402cbcf1f0b67d9cc2d0163d89aefc34928a6`: Android Full/Lite `49986292334` **in progress**; process-death/no-replay `49986292304` **pending**; Docs hygiene `49986292300` **pending**; Continuity `49986292303` **passed**.
- PR #210 remains open and unmerged. No Build380 APK artifact is verified. Independent human approval remains required.

## Build380 implementation

- Unified read-only capability catalog across local tools, provider metadata, Android AppFunctions and owner-reviewed MCP definitions. Discovery does not grant execution authority.
- Keyless Gemini Nano through ML Kit GenAI Prompt API 1.0.0 / Android AICore. No user Gemini API key or bundled model weights; runtime support is device-specific.
- First-run now presents the keyless route as the default: NOUS probes Android-managed AI, with optional local-model download or provider setup later. API-key connections are explicitly optional; paid routes remain disabled unless approved.
- Gemini Nano requests use native alternating ML Kit USER/MODEL content turns, separate system instructions, bounded history/output and tool-transcript filtering. The provider no longer carries duplicate prompt-size constants; the request policy is the single bounds authority.
- Optional Qwen3 0.6B INT4 NO-THINK: 347,251,840 bytes, Apache-2.0, SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`. Download requires owner confirmation, unmetered network by default, exact size/hash verification, progress and cancellation. Manual import is storage-bounded with a 512 MB reserve and 6 GB ceiling.
- Canonical model-vault path checks restrict resolution/deletion to direct child files in NOUS's private `filesDir/models`; tests cover traversal/outside paths and safe deletion.
- LiteRT-LM Engine/Conversation work runs on a dedicated single-thread executor; a session gate serializes generation against unload/model replacement. Collector cancellation propagates; late work is rejected after close begins.
- NPU routing requires a Qualcomm SoC, packaged QNN/HTP runtime and a model matched to that exact SoC. Otherwise AUTO uses GPU then CPU.
- Full includes LiteRT-LM; Lite excludes the native inference runtime. Removed obsolete App Factory/token draft and embedded social WebView; social sharing uses Android's native handoff.
- Process-death/no-replay CI now installs the lean Lite APK and resolves the Lite application ID explicitly. This validates the agent lifecycle path; Full-only local inference still has separate build/device acceptance.
- R8 keep-rule narrowing and minified Full/Lite release APK size measurement remain under validation. No APK-size savings are claimed before reports are inspected.

## Research decisions

- Kotlin 2.5.0 is current stable. The official KSP quickstart demonstrates Kotlin 2.5.0 with KSP 2.3.15; current AGP 9.1.1 and Gradle 9.3.1 fit the KGP matrix. After Build380 stabilizes, test Kotlin/Compose plugin 2.5.0 + KSP 2.3.15 as an isolated canary.
- Compose BOM remains 2024.12.01 while current stable is 2026.12.00; upgrade separately after Build380 stabilization.
- LiteRT-LM upstream source is v0.20.2, but latest verified Android Maven AAR is 0.20.1; keep the pin until 0.20.2 is published.
- ML Kit GenAI Decisions API Alpha can classify/score on Gemini Nano 4 devices only; never use it to authorize permissions, paid routes or tools.
- Firebase AI Logic is the best cross-device cloud fallback without user-entered Gemini keys, but requires an owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only/no-billing defaults. No project config exists in the repository.
- Verify 16 KB ELF and APK ZIP alignment for all native libraries. Android 15+ supports 16 KB devices; Play's published deadline for 64-bit/API35+ apps is 2027-02-01.

## Parallel workstreams

- PR #208 — mission/research docs, PR head `7a23accc99acefadc322feb594dd55be9d267ede`: Docs hygiene `49983600569` and Continuity `49983600583` passed. Its branch ref has additional updates beyond the PR head; reconcile before merge.
- PR #211 — FunctionGemma proposal-only POC, head `921c1976ee760968235d0bf1d90f564072708a52`: Android and process-death jobs were cancelled during branch churn; Docs/Continuity passed. Rerun on a stable head; require 300–500 held-out examples and zero unsafe dispatches.
- PR #212 — assistant-role/AppFunctions diagnostics, head `18d8a4f5ae7f47aedc8e607bccafeac1c770f453`: Android Full/Lite `49983124611` passed; process-death `49983124589` in progress; Docs/Continuity passed. Diagnostics only; never request assistant role or privileged permissions.
- PR #207 is consolidated into #210; do not merge separately.

## Next actions

1. Poll exact-head #210 Full/Lite, process-death/no-replay, docs and continuity.
2. Inspect APK metadata, Full/Lite identity, size, SHA-256, R8 usage/mapping and APK Analyzer categories; verify 16 KB alignment.
3. Test on physical ARM64: ordinary Q&A, Qwen3 load/inference, actual backend, RSS, first-token latency, tokens/sec, thermals and battery.
4. Obtain independent approval; merge only after exact-head gates and device acceptance. Run all gates on resulting main and archive verified artifacts to Dropbox.
5. Obtain Firebase project/App Check setup from the owner before enabling cloud fallback. Keep Compose BOM and Kotlin 2.5 isolated.

## Working rules

Read repository instructions, continuity/acceptance/security docs, agent-state ledger, roadmap and README before edits. Query live GitHub for exact refs, reviews, jobs, logs and artifacts. Preserve existing work; continue independent workstreams while CI runs. Update code, changelog, handoff, roadmap and ledger together. No merge, release, APK claim or device acceptance without exact evidence.


---

# NOUS — Active Handoff

**Checkpoint:** 2026-12-17  
**Repository:** https://github.com/rjmjr69/Nous  
**Active PR:** [#210](https://github.com/rjmjr69/Nous/pull/210)  
**Branch:** `feature/unified-capability-catalog-20261216` → `main`  
**Latest source-code head at this checkpoint:** `c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa` (Build380; includes Wi-Fi/mobile-data consent, R8 keep-rule experiment, release APK size validation workflow and capability diagnostic fix). Re-fetch PR #210 for the latest documentation head before acting.  
**Earlier source-code head before exact-model readiness work:** `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`  
**Build:** **380 / 1.10.326** (version bump commit `54d21434ca72ac5d4d07cdd1bdfb8e482989d5f5`)  
**Main baseline:** `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`, Build378 / 1.10.324.  
**Merge state:** PR #210 is open and mergeable; it has not been merged. No Build380 APK is yet verified.

## Latest source and CI checkpoint — 2026-12-17 05:20 UTC

**Current code head:** c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa on PR #210. The branch remains open and unmerged. Build380 / 1.10.326 is still an integration candidate; Build378 is the latest verified integrated APK baseline.

**Exact-head evidence for c8b9f1e:**
- Docs hygiene run 49982693077, job 154067305395: passed.
- Continuity run 49982693143, job 154067305541: passed.
- Android Full/Lite run 49982693050: pending/queued at last check; no artifact yet.
- Process-death/no-replay run 49982693079, job 154067337581: in progress.
- Earlier checks on c96bb847 were superseded by the later CI workflow and capability-diagnostic source commits; use only exact-head evidence for the latest branch commit.

**Code work since the previous checkpoint:**
- Qwen3 download now requires Wi-Fi/unmetered by default and a distinct explicit mobile-data consent action for the 347 MB transfer.
- Added regression coverage for the metered-download policy.
- Removed the blanket keep-all rule for the entire app data package. This is a test-backed R8 experiment, pending release minification and APK size results.
- Updated Android CI to generate a short-lived CI-only signing key and assemble Full/Lite minified release APKs for real R8 size analysis. Only debug APKs are uploaded as owner-test artifacts; CI-signed release APKs are never published.
- Clarified capability diagnostics so handlerless registered tools remain visible as NEEDS_IMPLEMENTATION without becoming executable or bypassing paid authorization.

**Research correction:** The selected Qwen3 no-think model file is confirmed on Hugging Face at 347,251,840 bytes with SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139. A separate 328 MiB dynamic INT4 GPU-composite Qwen3 model is a future benchmark candidate, not a replacement until it passes S23 Ultra memory, quality and backend testing.

**Next:** finish current exact-head CI, inspect debug and release APK size categories, R8 mapping/usage and SBOM/OSV, then continue physical-device local inference and capability interoperability acceptance. Do not merge or publish before all gates and owner testing pass.

## Live exact-head update — 2026-12-17 04:30 UTC

- PR #210 current source head before this documentation batch: 6996cdfe74fdcca5911733760cf5a6789a285a5e. The documentation commits below advance the branch again; re-fetch the live PR head before using CI evidence.
- Build380 / 1.10.326 / versionCode 380 remains an integration candidate only. Build378 remains the latest verified integrated APK baseline.
- Continuity on source head 6996cdfe: run 49981979323 passed (job 154064965784).
- Android Full/Lite tests, lint, APK assembly, R8, SBOM/OSV: run 49981979388, job 154064991840, was in progress at checkpoint.
- Process-death/no-replay: run 49981979183, job 154064991707, was in progress at checkpoint.
- Docs hygiene: run 49981979167, job 154064964817; refresh after this documentation batch.
- The earlier RoleManager API 29 lint failure belonged to an older ancestor source SHA. It is not a current-head finding; do not apply a stale fix to a source file absent from the current branch.

### Latest code and research decisions

- Qwen3 starter download now defaults to Wi-Fi/unmetered networks. A separate explicit "Use mobile data · 347 MB" action is required on metered networks. The downloader enforces the rule independently of UI state; regression coverage exercises all three policy cases.
- Kotlin 2.5.0 + KSP 2.3.15 is shown in the official KSP quickstart, but the KSP overview table remains narrower. Run the exact AppFunctions/Compose canary; do not claim incompatibility or upgrade production without evidence.
- LiteRT-LM upstream v0.20.2 is available, but the latest Android Maven artifact currently verified is v0.20.1. Keep the reproducible Android dependency pin.
- The broad data-package R8 keep rule is a high-value size audit candidate. Do not remove until reflection, persisted types, serializers, JNI, and backup/restore contracts are mapped; then narrow with tests and compare R8/DEX outputs.
- Play AI packs are for Play App Bundle distribution, not direct GitHub APK delivery. Keep model weights out of the base APK.
- Firebase AI Logic remains research-only pending a real owner-controlled Firebase project and production App Check configuration.

### Next assigned workstreams

1. **CI/release verification:** poll exact-head Android and process-death workflows; inspect APK metadata, hashes, R8 reports, Full/Lite size attribution, SBOM and OSV.
2. **R8/code-size audit:** map the broad keep rule to actual reflection/serialization/persistence/JNI use; prepare a narrow-rule patch only when regression coverage is complete.
3. **Model delivery:** validate the new Wi-Fi/mobile-data consent flow, download cancellation and checksum behavior; then arrange physical-device Qwen inference and Gemini Nano runtime probes.
4. **Maintainability:** split MainActivity into focused UI/state modules without changing behavior; do not claim APK savings from source splitting.
5. **Interoperability:** continue capability-catalog review for endpoint trust, egress, auth scopes, idempotency and truthful readiness; keep discovery separate from execution authority.

## Mission and non-negotiable product contract

NOUS is an interoperable Android assistant and task-execution orchestrator, not a provider-picker UI. The target is install-and-use with minimal visual and permission setup. End users must not need to paste or install AI API keys as a first-run requirement. Prefer deterministic built-in actions, Android-managed intelligence and local models. Remote inference must disclose data egress and obtain owner authorization. Free Only is fail-closed; paid or unknown-cost routes require explicit owner approval. Never embed a shared provider secret, developer token or hidden proxy credential.

All code, directives, build numbers, validation findings and decisions must be documented in the project files. Continue the existing PR/branch; do not recreate prior work or leave a new branch idle.

## Lean core audit checkpoint — 2026-12-17

A source/manifest inventory is recorded in `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md` and summarized in the roadmap/changelog. The audit found 130 Kotlin app source files and a 12,222-line / approximately 692 KB `MainActivity.kt`; these are maintainability indicators, not APK-size measurements. The app has 16 direct runtime dependency declarations, a broad set of optional capability permissions/services, and 11 built-in provider entries plus custom endpoint support.

**Keep:** chat/history, owner authorization, encrypted credential and restore integrity, capability discovery/routing, task executor/idempotency/recovery, local/keyless AI, MCP/AppFunctions interoperability, privacy-safe diagnostics and owner-enabled bounded background work.

**Demote or remove from the default product surface:** embedded Social Hub, GitHub App Factory, quantum teaching simulator, cloud image generation, separate research workspace, provider/API-key configuration and separate heartbeat/trigger controls. These are candidates for optional extensions, consolidation or native Android intents; no source or user data was deleted in the audit-only commit. Provider configuration belongs under Advanced Connections. Runtime permissions should be requested only when the owner invokes the relevant capability.

Do not claim size savings from source-file removal. First capture exact-SHA Full/Lite APK Analyzer, R8 usage, resolved runtime dependency, DEX/native/resource and manifest evidence. Keep LiteRT-LM Full-only and keep model weights out of the base APK. The first implementation pass should simplify Explore/navigation and consolidate automation controls without changing execution/security behavior.

**Current Build380 code-validation source SHA:** `7f43aa89400bf387bff81166ba2b8d9e88f4f795` (quantum demo, unreachable App Factory and unused prompt-template catalogue removed; Explore compacted; social login/session browser reduced to native share handoff). The continuity ledger job-ID repair is committed in `921b52aadaa71cc1010311347af4d8b1bcd89fc5`; continuity passed on the repaired state. The latest state-ledger checkpoint is `f88e1d3a1bbae5fb7a4011d20bd566dcdd37e543`; a docs-only handoff refresh follows it. Fetch live workflows for the exact current PR head before relying on validation. Fresh validation must complete on the latest exact head. No Build380 APK is verified yet.

## First lean-core source cut — 2026-12-17

The quantum teaching simulator was removed from the Explore screen and source tree, including its dedicated tests and stale prompt/import references. After the UI removal, repository code search found no remaining production call sites. This is an intentional product-scope reduction; packaged APK savings are unverified until exact-head Full/Lite artifacts and R8 reports are inspected. No owner/security/task/backup behavior was intentionally changed. Full audit and next trim candidates: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Second lean-core trim — compact capability discovery

The Explore screen now presents a compact **Capabilities** destination and one Skills/MCP/Playbooks entry. Static prompt tiles for research, writing, coding, image understanding, document analysis and voice, plus the standalone GitHub App Factory card, were removed from the default Explore surface. These tasks and underlying integrations remain available through chat/capability discovery; no execution/provider/security code was deleted in this UI pass. This reduces menu clutter, not APK size. Exact-head CI and physical visual acceptance are pending. Details: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Third lean-core source cut — remove unreachable App Factory

The standalone GitHub App Factory source (`GitHubAppBuilder.kt`, 304 lines) and its dedicated test were deleted after the Explore entry was removed and repository-wide code search found no production call sites. GitHub repository/issue/PR interoperability remains separate and is not removed. The change is recorded in the lean-core audit and Build380 changelog. Packaged APK savings are not claimed until exact-head R8 and Full/Lite artifact evidence is available.

## Fourth lean-core trim — native social sharing only

Removed the obsolete embedded social login/session browser, WebView/cookie management, authenticated-page scraping compatibility, unused login/compose URL metadata and stale `OpenSocialSession` command. `SocialHubHelper` now only resolves destinations, parses a draft-post command and hands text to an installed social app or Android Sharesheet. The owner reviews and publishes in the destination app. This removes the broken command response that pointed to a Social Session UI that no longer existed. Tests were updated. No APK-size reduction is claimed before R8/artifact analysis.

## Fifth lean-core trim — remove unused prompt catalogue

Removed `PromptTemplateLibrary.kt` after repository-wide code search found no production call sites for its template model or formatter. Chat, skill packs, research, image generation and local calculation remain; only redundant static prompt metadata was deleted. APK-size impact is unverified pending R8/artifact analysis. The lean-core audit and Build380 changelog record the change.

## Post-trim measurement checkpoint

A fresh recursive Git tree check after the five trims reports 127 production Kotlin files (baseline 130) and `MainActivity.kt` at 686,715 bytes (baseline 692,335). Removed production files are the quantum teaching simulator, unused GitHub App Factory and unused PromptTemplateLibrary. Social sharing is now native ACTION_SEND/Sharesheet only. The 16 direct runtime dependency declarations were reviewed; no unused dependency is proven. These are source metrics, not APK size measurements. Exact Full/Lite APK Analyzer/R8/DEX/native/resource evidence remains pending.

## Build380 implementation checkpoint

PR #210 carries forward the Build379 reliability baseline from the separate PR #207 workstream and adds:

- **Gemini Nano / AICore:** ML Kit GenAI Prompt API 1.0.0 adapter, no user API key, no model weights in the APK, runtime availability checks, no silent model download, bounded history, system-prompt-preserving truncation, cancellation propagation, safe unknown-status handling and client cleanup.
- **Unified capability catalog:** read-only aggregation of local tools, provider metadata, Android AppFunctions and owner-reviewed MCP profiles. Snapshot metadata is detached/frozen; duplicate definitions and projected IDs fail closed.
- **MCP workflow pinning:** Context7 query-docs binds both query-docs and resolve-library-id definitions and their approval/connection/fingerprint metadata. Penpot read-only inspection binds the fixed host-script execute_code bridge and its approval/fingerprint; a bridge-definition change alters the composite fingerprint and requires owner review. The bridge is not exposed as a model-callable tool.
- **Routing safety:** ready eligible local/approved routes are preferred before blocked, unreviewed or unknown-egress alternatives; local-only diagnosis checks all other constraints; registered-but-unimplemented candidates remain visible; constraint mismatches are not mislabeled as missing tags.
- **Egress and endpoint safety:** web search/source preview declare owner-data egress, including AppFunction exposure. Non-device descriptors default to UNKNOWN egress; known network-backed built-ins explicitly declare OWNER_DATA_ALLOWED and on-device handlers remain LOCAL_ONLY. Remote endpoint origins are structurally validated as HTTPS origins without credentials, paths, queries, fragments or invalid ports.
- **Provider metadata:** readiness is model-specific. The host can supply exact configured model IDs and a per-model readiness callback; unconfigured presets remain NEEDS_MODULE and custom local IDs are surfaced without marking sibling presets READY. Billing uses the effective security classifier; OpenRouter's `openrouter/free` alias is classified as free-tier, while unknown account-level billing remains UNKNOWN. The runtime catalog composition method exposes these host-supplied inputs.
- **Kotlin baseline:** Kotlin Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15, JDK 21. Kotlin 2.5.0 canary is planned after Build380; official KSP pages conflict, so validate the exact AppFunctions processor rather than treating KSP as a confirmed blocker.

## Validation history and current gate

The prior exact-head run on source SHA `8c5a465f2eacd7b67c1db05c4873872be624dcbc` completed 913 Lite unit tests with one failure: `providerCatalogPreservesPaidAndFreeTierModelCosts` expected the OpenRouter `openrouter/free` alias to be FREE_TIER_LIMITED but the classifier returned UNKNOWN. The root cause was the alias not being recognized by the effective billing classifier. Fixed in `9b0c774c3dd89cc930b8403a4b5e2c2f0a4312cf`, with a regression test in `53c6e38aadc505c94feaad4360685e02de46837a`. Additional diagnostics now distinguish missing tags from constraint mismatches (`af5782a29aaed704e51243d004fc133c0058d48a`, test `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`).

On source SHA `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`, Docs hygiene and the continuity gate passed; Android CI and process-death were still running when the version was advanced. Those runs are superseded by Build380 and must not be treated as Build380 validation. Subsequent exact-model readiness, Penpot bridge-fingerprint and fail-closed egress-default source changes landed through `69cb2835c53a84a0fc911408f237c8accdde1bd2`; they have not yet passed exact-head CI.

The branch was then advanced to Build380 / 1.10.326 and the Build379 changelog restored from the separate PR #207 branch. A Build380 source-verification run on SHA `1dd23bc1ce6518a9dc64ca232317d1f3feadec67` then failed because `ci/test_build378_acceptance_contract.py` still asserted Build379 / 1.10.325. Updated the acceptance contract to Build380 / 1.10.326 in commit `2701ee7b796242569b263227aa0a17ad0c9ae072`; the changelog records the change. Fresh exact-head Build380 validation is required. Poll the newest workflows attached to the current PR head, not the superseded runs above. Required gates:

1. Full and Lite unit tests, lint, R8 and APK assembly.
2. APK size budgets, version metadata and SHA-256.
3. CycloneDX SBOM and OSV scan.
4. Process-death/no-replay on API 30 AOSP ATD x86_64.
5. Docs hygiene and continuity.
6. Independent review/approval and physical ARM64 owner-device acceptance.

Do not publish an APK until the current Build380 head passes and its artifacts, version metadata, checksums and provenance are verified.

## Keyless AI: device facts and limits

- Gemini Nano is available only on supported Android devices; runtime status is authoritative. Do not claim Galaxy S23/S23 Ultra support for Gemini Nano.
- Google LiteRT-LM documents a Gemma 3 1B model for Qualcomm SM8550 / Snapdragon 8 Gen 2: NPU variant about 657 MB with a 1,280-token context; generic CPU/GPU model about 584 MB. The Hugging Face model is gated by Gemma terms and requires account/license acceptance, but no Gemini API key.
- The Full flavor contains LiteRT-LM and currently requires manual model import. The repository does not package the matching Qualcomm QAIRT/QNN runtime and dispatch libraries; NPU acceleration is not claimed. The immediate next local-AI feature is a low-friction official model download/browser handoff plus explicit import and GPU/CPU device validation.
- Google Play AI packs are a future Play Store delivery path, not a direct GitHub/sideloaded APK solution.
- Firebase AI Logic is a candidate hosted cross-device fallback that does not require end users to enter Gemini API keys, but it remains research-only until the owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only enforcement are configured. No placeholder project config or debug App Check token may ship.

## Owner-device feedback and separate workstreams

- The user previously installed the Build379 candidate and reported that the GUI looked acceptable but ordinary questions still failed. This is a failed Q&A acceptance criterion, not a passed release gate.
- PR #207 is a separate Build379 / 1.10.325 routing-repair workstream. Its artifact evidence and owner acceptance history must not be confused with Build380 / PR #210.
- The earlier report “your app keeps crashing” referred to the ChatGPT client; no NOUS crash reproduction steps or logs were supplied. Do not log it as a NOUS APK defect without new evidence.

## Next execution order

1. Fetch PR #210 and confirm the exact latest head; poll all current Build380 workflows.
2. Fix every exact-head compile/test/lint/process-death failure in this same branch and rerun the gates.
3. Verify Build380 Full/Lite APK metadata, sizes, SHA-256, SBOM/OSV and artifact provenance; retrieve both APKs for owner testing.
4. Implement the official Gemma 3 1B model acquisition handoff: correct model size/filename and 8-GB recommendation, open the official Hugging Face model page, explain Gemma licence acceptance, and retain explicit import approval. Do not store Hugging Face tokens or bypass model gating.
5. Validate generic GPU/CPU inference on the owner device. Treat Qualcomm NPU as experimental until matching QAIRT/QNN/dispatch dependencies and output correctness are verified.
6. Keep Firebase AI Logic gated until real owner-controlled project configuration and production App Check exist.
7. Obtain independent review and owner acceptance before merging. Keep main unchanged until all gates pass.

## Source-of-truth project documents

- `AGENTS.md`
- `docs/agent-state.json`
- `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
- `docs/ROADMAP.md`
- `docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md`
- `docs/ANDROID_AGENT_BRIDGE_RESEARCH.md`
- `docs/GUI_RESEARCH_AND_DIRECTION.md`
- `AetherAI/BUILD379_CHANGELOG.md` (historical)
- `AetherAI/BUILD380_CHANGELOG.md` (current candidate)
