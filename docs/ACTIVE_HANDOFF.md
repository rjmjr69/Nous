# CURRENT RESUME POINTER — 2026-12-17

**This section is the authoritative resume point.** Older sections below are retained as history; verify live refs and exact-head checks before resuming.

## Mission and operating contract

NOUS is an interoperable Android assistant and task-execution orchestrator. The owner states an outcome; NOUS discovers legitimate capabilities, applies policy, requests authorization at the right boundary, executes bounded work and verifies the result. First run should be install-and-use with visual/permission setup, not user-pasted AI API keys. Prefer deterministic local capabilities and Android-managed inference. Remote services disclose data egress and remain Free Only unless the owner explicitly approves paid use. No embedded shared secrets, automatic model downloads, hidden permissions, remote credential forwarding or arbitrary tool execution. Discovery is never execution authority.

## Mainline and active integration

- **Main:** `6c360b88e494770e09a364e6989e048a12eaa951`; latest integrated app remains **Build378 / 1.10.324 / versionCode 378**.
- **Active PR:** [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`.
- **Current PR/source head:** `d953f5dd690e30b2a4b241b427d2a0023d623874`; base main; **375 ahead / 0 behind**, 68 changed files. Candidate **Build380 / 1.10.326 / versionCode 380**.
- Main is an ancestor; no merge has occurred. PR #210 remains open and mergeable, but independent human approval is still required.
- PR #210 consolidates the stale-tool-transcript reliability slice from PR #207. Do not merge #207 separately.

## Exact-head validation at this checkpoint

All run IDs below target source head `d953f5dd690e30b2a4b241b427d2a0023d623874`:

- Android Full/Lite unit tests, lint, R8 and APK assembly: run `49987602120` — **in progress**.
- Process-death/no-replay on Lite: run `49987602045` — **in progress**.
- Docs hygiene: run `49987602074` — **passed**.
- Continuity: run `49987602097` — **passed**.
- Earlier source head `400aa9c` failed compilation on two issues (wrong ML Kit opt-in import and an out-of-scope UI error state). Both were fixed in `c428c081` and `d953f5d`; the new exact-head build is the validation run.
- **No Build380 APK is verified or ready yet.** Build378 remains the latest integrated app.

## Build380 implementation

- Keyless Android-managed Gemini Nano through ML Kit Prompt API 1.0.0 / AICore. No user Gemini API key or model weights bundled. Runtime availability checks are authoritative; do not claim Galaxy S23/S23 Ultra support without a positive runtime result.
- First-run presents keyless mode by default; provider credentials are optional advanced configuration. No paid route is enabled without owner approval.
- Gemini Nano uses native USER/MODEL content turns, a separate system instruction, bounded history/output and tool-transcript filtering. Tool execution remains in NOUS's trusted runtime, not the model.
- Optional Qwen3 0.6B INT4 NO-THINK starter model: 347,251,840 bytes, Apache-2.0, pinned SHA-256. Download requires owner confirmation, defaults to unmetered network, supports progress/cancellation, writes to private model storage and verifies exact size/hash before acceptance. Manual import is bounded and vault-contained.
- LiteRT-LM engine/Conversation lifecycle is serialized; cancellation and model-vault containment are covered by tests. Qualcomm NPU selection requires the matching SoC, packaged QNN/HTP runtime and exact SoC model match; otherwise AUTO falls back to GPU/CPU.
- Unsupported local capability is fallback-eligible only to another already-eligible route. This does not bypass Free Only, provider credentials, egress classification or owner consent. Firebase AI Logic remains the recommended no-user-key cloud fallback, but requires one-time owner-side Firebase project/App Check configuration; no project config exists in the repo.
- Unified read-only capability catalog composes local tools, provider metadata, Android AppFunctions and owner-reviewed MCP definitions. Discovery does not grant execution, permission, payment or approval authority.
- Lean-core cleanup removed the obsolete GitHub App Factory UI/token-draft helper, old social WebView/session flow, unused PromptTemplateLibrary and classical quantum teaching simulator. Native Android sharing replaces embedded social sessions. No APK size reduction is claimed until release artifacts/R8 reports are inspected.

## GitHub cleanup and parallel workstreams

- PR #210 is the primary Build380 integration candidate.
- PR #211 (FunctionGemma local tool-router POC) and #212 (Android assistant-role/AppFunctions privilege probe) remain separate experiments; neither is merged or assumed production-ready.
- Draft PRs #195, #199, #200, #201, #203, #204 and #205 contain separate scheduler, parser, credential durability, bootstrap, chat UI and integration work. Their branches diverge; do not delete or close them as duplicates without a commit-level port/reconciliation review.
- PR #210 currently has 21 unresolved inline threads, all outdated, and zero non-outdated active threads. Recheck each finding against current code/tests before resolving; do not bulk-resolve merely because a line moved.
- The Dropbox Paper continuation handoff is dated December 15 and the master handoff December 6. GitHub docs are the current engineering source; syncing the Dropbox copies requires a separate confirmed Dropbox edit.

## Immediate next actions

1. Finish exact-head Android Full/Lite, R8, APK, SBOM/OSV and process-death gates; repair failures on the same branch without weakening assertions.
2. Retrieve and inspect Full/Lite artifacts: package IDs, version, size, SHA-256, signing/provenance, SBOM/OSV and 16 KB native/ZIP alignment.
3. Install on physical ARM64 owner device; test ordinary Q&A, Gemini Nano availability/fallback, Qwen load/inference, thermal behavior and GUI.
4. Reconcile the remaining open workstreams by porting minimal tested changes; preserve unique branches until their work is integrated.
5. Keep Kotlin 2.5.0/KSP and Firebase AI Logic as isolated follow-up gates; do not mix them into an unverified release.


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
