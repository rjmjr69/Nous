# NOUS Lean Core and Feature Trim Audit

**Audit date:** 2026-12-17  
**Repository:** `rjmjr69/Nous`  
**Workstream:** PR #210, `feature/unified-capability-catalog-20261216`  
**Build under validation:** Build380 / 1.10.326 / versionCode 380  
**Status:** Initial source-tree and manifest audit complete; measured APK-size attribution and usage tracing are still required before destructive cleanup.

## Executive decision

NOUS should be an Android-native assistant and capability orchestrator, not a bundle of unrelated standalone apps. Keep the core small, reliable and permission-minimal. Make specialist features optional, discoverable extensions. Do not remove the capability broker, owner authorization, safe task execution, local AI, interoperability adapters or reliability infrastructure.

**Important distinction:** source-file count and source bytes are not installed APK size. R8, resource shrinking, dependency reachability, native libraries, model assets and flavor configuration determine packaged size. This audit does not claim that removing a source file saves its full source size in the APK.

## Current measurable findings

Repository tree and source review on the active branch found:

- 130 Kotlin source files in the app's main source tree.
- `MainActivity.kt` is approximately 692 KB and 12,222 lines. It currently owns chat, settings, provider account setup, restore UI, trigger/heartbeat controls, Social Hub UI, navigation, Explore and research routing. This is a maintainability and change-risk hotspot; splitting it is not itself an APK-size optimization.
- 16 direct app runtime dependencies are declared in `AetherAI/app/build.gradle.kts` (including Compose UI/Material, Activity/Core/Browser/AppFunctions, Guava, OkHttp, Ktor, MCP SDK, ML Kit GenAI, coroutines, WorkManager, DataStore and Tink). The Full flavor additionally includes LiteRT-LM 0.20.1; Lite does not.
- `io.ktor:ktor-client-okhttp` is currently used by `McpSdkConnectorClient.kt`; it is not an unused duplicate of OkHttp. Do not remove it without replacing the MCP SDK transport.
- `androidx.work:work-runtime-ktx` backs scheduled background heartbeat work. It is a candidate for an optional background feature boundary, not safe to delete while that feature is enabled.
- `com.google.mlkit:genai-prompt:1.0.0` is the keyless Android-managed Gemini Nano adapter. Keep it in the core while the product supports AICore on compatible devices; its model weights are not bundled in the APK.
- LiteRT-LM is isolated to `fullImplementation`, which is the correct pattern for keeping the Lite flavor lean.
- `material-icons-extended` is declared, but its actual packaged contribution must be measured after R8/resource shrinking before replacing it.
- The manifest declares broad optional capability permissions (location, phone, SMS, camera, microphone, contacts, Bluetooth, local network, package install) and registers accessibility, notification-listener, AppFunctions and widgets. Permission declarations and runtime grants are different: most runtime prompts can remain deferred until the user invokes a capability. Do not delete declarations until every corresponding implementation and test has been traced.
- The manifest package-visibility queries include a fixed list of third-party productivity apps. Review each against live discovery/launch code and remove stale package queries only when proven unused.
- The built-in provider catalog currently has 11 entries: Pollinations, Gemini cloud, OpenRouter, Groq, Cerebras, Mistral, DeepSeek, Anthropic, OpenAI, Gemini Nano and local-device AI, plus a custom OpenAI-compatible endpoint path. This is too much provider choice for first-run UX; it does not mean every adapter should be deleted.
- Several standalone features compete for first-class UI space: Social Hub (embedded social login/posting), GitHub App Factory (builds separate Android apps), a quantum-circuit teaching simulator, image generation, and a research workspace. These are not all part of the essential first-run assistant loop.
- The active process has exact-head Android Full/Lite CI and process-death tests running on source SHA `afe731b1941bc7be1f1c9ea075866f30755e7b28`; Docs hygiene and Continuity passed on that SHA. No new APK or package-size reduction is claimed.

## Post-trim source metrics — 2026-12-17

A fresh recursive Git tree check after the five trims reports:

- Kotlin app production source files: **127**, down from the baseline **130**.
- `MainActivity.kt`: **686,715 bytes**, down from the baseline **692,335 bytes** (5,620 source bytes removed from the activity through Explore simplification).
- Removed production files: `QuantumCircuitSimulator.kt`, `GitHubAppBuilder.kt`, and `PromptTemplateLibrary.kt`.
- The native social-share adapter was reduced from a WebView/session browser helper to a small ACTION_SEND/Sharesheet adapter; the stale OpenSocialSession execution path was removed.
- The direct runtime dependency count remains 16. Inspection found active call sites for DataStore, Ktor/MCP, OkHttp, WorkManager, Tink, AndroidX Browser and ML Kit GenAI. No dependency is currently proven unused.
- `ACCESS_WIFI_STATE` is used indirectly through `WifiManager`; `BLUETOOTH_CONNECT` is used through `BluetoothManager` and capability metadata. Do not remove either based only on literal permission-string searches.

These are source-tree metrics only. Full/Lite APK size, DEX, native-library, resources, R8 usage and dependency contribution remain **UNVERIFIED** until exact-head build artifacts and reports are available.

## Keep in the NOUS core

These are foundational and should not be cut to reduce the feature list:

1. Chat, conversation persistence, attachments, voice input/output, rendering and history.
2. Owner identity/lock, guest isolation, encrypted credential/backup storage, restore integrity and data-loss protections.
3. Capability catalog, discovery, policy evaluation, authorization envelope, approval grants, task state machine, idempotency and process-death/no-replay recovery.
4. Deterministic local actions and Android intent/AppFunctions interoperability, with per-capability permissions requested only when invoked.
5. Keyless Gemini Nano/AICore where supported, local model adapter boundaries and truthful runtime readiness.
6. A generic provider interface and routing policy. Remote providers remain optional connections; no API keys in first-run.
7. MCP interoperability with owner-reviewed endpoints, scoped trust, pinned definitions and data-egress disclosure.
8. Minimal background scheduling only for owner-enabled, bounded work; no permanent resident loop or idle polling.
9. Diagnostics, privacy-safe audit evidence, build provenance, SBOM and security validation.

## Candidates to remove from the default product surface

| Candidate | Recommendation | Reason | Safe disposition |
|---|---|---|---|
| Embedded Social Hub browser/login/posting | **Remove from core UI; consider deletion after usage confirmation** | It is a separate social client, creates a second credential/session surface, adds WebView/cookie handling, and is not required for system-wide interoperability. | Prefer Android Sharesheet/native app intents for posting. Preserve a user-approved share workflow if needed; do not migrate social passwords/cookies. |
| GitHub App Factory | **Move to optional extension/companion** | Building unrelated standalone APKs is a developer utility, not core assistant orchestration. | Keep GitHub repository/issue/PR integrations as optional connected capabilities; move the app-factory workflow out of the base app before deleting code. |
| Quantum circuit simulator | **Remove from default Explore surface; optional educational pack or delete** | A classical educational simulator is not an essential assistant capability. | Retain only if owner explicitly values it; otherwise remove its UI, prompt templates, source and tests together after usage confirmation. |
| Image generation | **Optional extension, not first-run/core dependency** | Cloud image generation needs a disclosed remote provider and may require credentials or cost approval. | Keep image understanding/attachments in core; route generation through an optional provider capability with cost and data-egress checks. |
| Research workspace | **Collapse into task/research capability** | Separate workspace UI and persistence duplicate the assistant's task-oriented research model. | Keep useful source collection and export; remove duplicate navigation/workspace state only after data migration and restore compatibility are proven. |
| Trigger manager / periodic heartbeat | **Default off; consolidate** | Multiple background controls can make setup confusing and create battery/privacy concerns. | Keep one simple opt-in Automations capability. Use event-driven/WorkManager scheduling, explicit owner grants, bounded execution and visible pause/disable. |
| Provider chooser and API-key screens | **Remove from first-run; retain under Connections / Advanced** | The user should not have to understand providers, models, URLs or keys to start using NOUS. | Default to built-in local/system intelligence; expose optional account linking only when a task needs it. Do not delete remote adapters until a keyless fallback is configured and verified. |
| Large fixed third-party app query list | **Trim after reference audit** | Package visibility should follow actual discovery/launch needs. | Remove only package queries with no remaining implementation or tests. Prefer Android intents and user-selected content URIs. |

## Second completed trim — compact capability discovery UI

**Changed:** `ExploreScreen` is now a compact **Capabilities** entry rather than a catalogue of generic task-prompt cards. Removed the standalone GitHub App Factory card from the default Explore surface and removed static Deep Research / Writing Studio / Code Assistant / Image Understanding / Document Analyst / Voice Assistant prompt tiles. The screen now explains that those tasks are handled directly from chat and keeps one entry to optional Skills, MCP connections and Playbooks.

**Preserved:** this change does not delete the underlying optional integrations, provider adapters, image/document/voice chat capabilities, or task execution. It removes duplicated navigation/prompt scaffolding so the assistant can discover capabilities from the unified catalog instead of asking the user to choose a tool first.

**Expected benefit:** less UI clutter and fewer redundant navigation surfaces; no APK-size saving is claimed. Exact-head Full/Lite CI and visual acceptance are required.

## Third completed trim — remove unreachable GitHub App Factory

**Removed:** `GitHubAppBuilder.kt` (304 lines) and its dedicated `GitHubAppBuilderTest.kt`. The App Factory card had already been removed from Explore. A repository-wide code search found no production call sites for `GitHubAppBuilder`, `GeneratedAppBundle` or `buildAppFactorySystemPrompt`; after removing the UI entry, the implementation and tests were unreachable. The GitHub App Factory was a separate APK generator, not the GitHub repository/issue/PR interoperability capability required by NOUS.

**Preserved:** no GitHub repository, issue, pull-request, workflow or source-control connector was removed. No credentials, user data or backup formats were changed.

**Expected benefit:** approximately 304 fewer production Kotlin source lines plus its test, less dead maintenance surface. Actual APK savings remain UNVERIFIED until exact-SHA R8 and Full/Lite artifacts are inspected.

## Fourth completed trim — remove embedded social login/session browser

**Changed:** `SocialHubHelper` is now a small native Android sharing adapter. Removed WebView login/session configuration, cookie read/delete APIs, third-party-cookie handling, authenticated-page scraping compatibility, URL allowlists, login URL metadata, compose URL construction that had no production caller, and the stale `OpenSocialSession` command/executor path. Updated tests to cover social share command parsing and platform resolution.

**Preserved:** drafting a social post and handing it to a selected installed social app or Android Sharesheet remains supported. NOUS does not attempt to log in to social networks, retain their cookies, scrape authenticated pages, or publish without the owner reviewing in the destination app. This also removes a stale command response that referred to a Social Session UI which no longer existed.

**Expected benefit:** less source and WebView/session complexity; fewer credential/session surfaces. No special Android permission is required for native text sharing. Actual APK-size savings are UNVERIFIED until R8 and APK analysis.

## Fifth completed trim — remove unused prompt-template catalogue

**Removed:** `PromptTemplateLibrary.kt`, including `NousPromptTemplate`, `builtInTemplates` and `formatCatalogMarkdown()`. Repository-wide code search found no production call sites for any of these symbols outside the file. The current product already accepts natural-language requests in chat and routes capabilities dynamically; this static catalogue was redundant metadata.

**Preserved:** the actual chat, skill-pack engine, research, image generation, local calculation and capability implementations. No task execution or user data was changed.

**Expected benefit:** removes unreachable source and prevents the old prompt-tile model from returning as a second capability-discovery mechanism. APK-size impact is unverified pending R8/artifact analysis.

## Dependency and APK optimization priorities

1. **Measure before cutting.** Capture Full and Lite APK sizes, APK Analyzer/Dex/native/resource breakdowns, dependency graph and R8 usage report from the exact same source SHA. Record per-flavor numbers.
2. **Preserve the Lite split.** LiteRT-LM remains Full-only. Do not bundle local model weights in either base APK.
3. **Check dependency reachability.** Review Compose icons, AppFunctions/Guava, WorkManager, Ktor/MCP and OkHttp separately. Do not remove dependencies based only on their names or source imports; inspect resolved runtime classpaths and packaged DEX/native contents.
4. **Avoid duplicate network stacks.** MCP Kotlin SDK currently requires Ktor transport; other HTTP provider code uses OkHttp. Investigate whether a single supported transport can cover both without breaking MCP, TLS/DNS policy, streaming or credential redaction. Do not replace until contract tests pass.
5. **Keep model assets out of the APK.** For Play distribution, evaluate on-demand AI packs. For direct GitHub APKs, use only a future verified model manifest/download route with license, SHA-256, size/storage/RAM preflight and explicit owner consent.
6. **Modularize the 12k-line activity.** Extract independent Compose screens and state holders into feature files/modules with behavior-preserving tests. This reduces maintenance cost and enables future feature exclusion; do not present it as a direct APK-size saving.
7. **Separate optional features at build time only when worthwhile.** A feature module/dynamic feature has delivery/installation tradeoffs. Compare actual Full/Lite sizes and install flows before adding modular complexity.

## Permission and setup simplification

- First launch should show chat, not a provider selector or a wall of permission toggles.
- Do not request SMS, phone, contacts, camera, microphone, location, notification-listener or accessibility access at startup.
- Ask at the point of use, explain why the permission is needed, show the Android system prompt/settings route, and allow the user to skip.
- Keep OS permission state separate from NOUS owner authorization.
- Display a single optional capability center with simple enable/disable controls and truthful readiness. No capability is READY merely because its permission is declared.
- Avoid package-wide app scanning. Use intents and user-selected URI grants wherever possible.

## First completed trim — 2026-12-17

**Removed:** the standalone on-device quantum teaching simulator from the Explore screen, its 182-line implementation file `AetherAI/app/src/main/java/com/aetherai/app/data/QuantumCircuitSimulator.kt`, and its dedicated test file `AetherAI/app/src/test/java/com/aetherai/app/QuantumCircuitSimulatorTest.kt`. The stale import, three-qubit/Bell/superposition demo card, quantum prompt list and Explore footer claim were removed from `MainActivity.kt`.

**Why:** this was an isolated educational demo, not a capability needed for the new assistant/orchestrator mission. A repository-wide code search showed no remaining production references after the UI removal; the remaining references were confined to the implementation and its test. No user data, task execution, provider routing, owner authorization or backup schema was changed.

**Expected benefit:** smaller source surface and less first-class UI clutter. Packaged APK savings are UNVERIFIED and likely modest because this was a small pure-Kotlin component; compare exact-SHA Full/Lite artifacts and R8 output before claiming a size improvement.

**Validation:** source edits are committed on the existing PR #210 branch. Exact-head Android tests, lint, APK assembly, process-death, docs hygiene and continuity must pass on the new source head before this trim is considered validated.

## Execution plan

### Phase 1 — low-risk cleanup and proof
- Complete this inventory and classify every direct runtime dependency, manifest permission, service, receiver, provider and third-party package query as CORE / OPTIONAL / LEGACY / UNKNOWN.
- Generate exact-SHA Full/Lite APK Analyzer, R8, dependency and native-library evidence.
- Audit feature call sites, tests, backup/restore dependencies and user data migration before any removal.
- Move provider configuration out of first-run and preserve it in Advanced Connections.

### Phase 2 — simplify the product surface
- Replace Explore's catalogue of standalone tools with a small capability discovery entry point.
- Remove Social Hub from the default surface and prefer native Android sharing.
- Move GitHub App Factory and educational quantum simulation to optional extensions or remove them with owner confirmation.
- Consolidate trigger and heartbeat settings into one opt-in Automations screen.

### Phase 3 — reduce packaged size
- Use evidence from Phase 1 to remove genuinely unreachable libraries/assets and optional feature code.
- Consider separate optional modules for local model runtime and image generation only if measured size benefits exceed install/maintenance cost.
- Compare Full/Lite APK sizes on identical build conditions and require no regressions in startup, chat, routing, task execution, restore or security.

### Phase 4 — validate
- Full/Lite unit tests, lint, R8, APK assembly and size budgets.
- Capability routing, owner approval, no-key first-run, process-death/no-replay, backup/restore and permission preflight regression tests.
- Verify manifest permissions and app-query declarations after each feature cut.
- Physical ARM64 acceptance and user-visible setup walkthrough.
- Update changelog, roadmap, project map, handoff and state ledger for every accepted change.

## Guardrails

- Do not delete user data, credentials, restore formats, owner security or reliability code as part of a UI trim.
- Do not remove a provider until fallback and no-key behavior have been validated on supported and unsupported devices.
- Do not silently turn on a paid provider, model download or background action.
- Do not equate fewer menu items with less APK size; record actual artifacts and hashes.
- Do not merge PR #210 or claim a reduced APK until its exact-head checks and package evidence pass.

## Immediate next actions

1. Finish Build380 exact-head CI and process-death validation on `afe731b1941bc7be1f1c9ea075866f30755e7b28`.
2. Capture APK Analyzer / dependency / R8 size breakdowns from the successful run artifacts.
3. Build a call-site and data-compatibility matrix for Social Hub, GitHub App Factory, quantum simulator, image generation, research workspace and background automation.
4. Implement the first approved low-risk UI simplification in the existing PR #210 branch, not a new orphan branch.


## R8 narrowing experiment — 2026-12-17

The blanket keep rule for all classes and members under com.aetherai.app.data was removed in commit f08fdef17bc9103b6b48247bd8966af2db21ab86. Source inspection found explicit JSON/SharedPreferences/DataStore persistence for the key vault, linked accounts, trigger rules, conversations and agent jobs; no Class.forName, Java reflection, Gson, Moshi or Kotlin serializer use was found by repository code search. AppFunctions DTOs use generated KSP serialization in the agent package and are not covered by the old data-package keep rule.

This removal is a **validation experiment**, not a claimed size improvement. The exact-head workflow must complete Full/Lite release lint and R8 minification, unit tests, debug APK assembly and size budgets. If R8 identifies a missing entry point, add a narrow keep rule and regression test. Compare Full/Lite DEX and APK category reports before accepting the change.

### Existing compression already enforced in CI

The build pipeline already converts two large NOUS brand PNG resources to pixel-identical lossless WebP in the CI workspace. The script verifies pinned source SHA-256 values, exact decoded RGBA pixels, valid WebP output and a strict size reduction; the regression test requires more than 100 KB total savings. Original PNG source assets remain committed and are preserved in the source archive, so this is a deterministic build transform rather than a destructive source edit.

The APK size analyzer reports compressed and uncompressed totals for DEX, native libraries, resources, assets and other ZIP entries, then records the 15 largest entries. Full/Lite budgets are currently 55 MiB and 28 MiB respectively. The next report should show whether the R8 change reduces DEX, and whether the Full/Lite difference is dominated by LiteRT-LM native libraries.

## Deep optimization research — 2026-12-17

### High-priority R8 audit candidate

The current AetherAI/app/proguard-rules.pro includes the broad rule **-keep class com.aetherai.app.data.** { *; }**. This keeps all classes and all members in the app's data package. It is likely broader than the actual reflection/serialization/JNI contract and can suppress useful R8 shrinking, optimization and obfuscation. It is **not yet removed**. Before narrowing it:
1. Inventory every reflective lookup, serializer, persisted type discriminator, JNI/native entry point and backup/restore contract.
2. Identify classes whose names or members are externally persisted or referenced by platform/library reflection.
3. Add explicit narrow keep rules only for those types/members.
4. Run Full/Lite release minification and all backup/restore, credential, AppFunctions, MCP and local-model tests.
5. Compare R8 usage, mapping, DEX and native/resource sizes against the previous exact-head artifact.
6. Reject any change that saves bytes but breaks restore compatibility, dynamic discovery, owner authorization or native inference.

### Current toolchain and release facts

- Kotlin 2.5.0 is stable. KSP evidence is contradictory: the official quickstart uses KGP 2.5.0 + KSP 2.3.15 and KSP2's release docs say versions are decoupled, while the KSP overview table still lists KGP through 2.4.x. This is not a confirmed blocker. After Build380 is green, run an isolated canary with KGP/Compose 2.5.0 + current AGP 9.1.1 / Gradle 9.3.1 / KSP 2.3.15 and verify AppFunctions code generation, Full/Lite, R8 and process-death before production upgrade.
- LiteRT-LM upstream v0.20.2 is newer than the Android Maven artifact currently listed (0.20.1). Keep the pinned Android artifact until Google publishes/validates 0.20.2 for Android.
- AGP 9.1.1 already enables optimized resource shrinking and default R8 class repackaging. Do not adopt AGP 9.3-only DSL prematurely.
- Model weights remain outside APKs. The Qwen3 starter is quantized INT4 and is now Wi-Fi/unmetered by default; mobile data requires a separate explicit 347 MB consent action.
- Play AI packs are a future Play App Bundle path (install-time, fast-follow, on-demand, device/RAM targeting); they do not solve direct GitHub APK model distribution.
- APK Analyzer, R8 usage, DEX/native/resource attribution and Full/Lite artifact comparison are required before claiming APK-size reductions.

### Compression / footprint work queue

1. **P0 — prove the broad data-package keep rule is needed, then narrow it safely.** This has the strongest potential size impact and highest compatibility risk.
2. **P1 — measure native runtime cost by flavor.** Confirm Lite contains no LiteRT-LM native binaries and Full contains only ARM64 production libraries. Keep x86_64 as CI-only.
3. **P1 — inspect dependency graph and duplicate classes.** Do not remove Ktor/MCP, WorkManager, Tink, DataStore, Browser or ML Kit without call-site and behavior evidence.
4. **P2 — evaluate Material Icons Extended and unused resources** using APK Analyzer and R8 reports; replace only when measurable.
5. **P2 — add App Bundle splits / Play AI packs** only when a Play distribution track exists; retain direct APK outputs for current owner testing.
6. **P3 — add Baseline Profiles** to improve startup and common interaction latency after correctness and crash stability are green.

No APK-size saving is claimed by this audit. Current Build378 verified sizes remain the comparison baseline until Build380 artifacts complete.


## LiteRT-LM engine and model-vault safety audit — 2026-12-17

Upstream Android guidance requires Engine and Conversation thread confinement. Build380 now owns each loaded LiteRT-LM Engine on one dedicated single-thread dispatcher; model initialization, Conversation creation/streaming and Engine.close are serialized. Unload waits for active generation, new work is rejected after close starts, initialization cancellation propagates, and the dispatcher is shut down after close. A failed initialize() is discarded rather than closed, matching the documented AutoCloseable contract.

Model import is cancellable between 64 KB chunks, capped at 6 GB, and preserves 512 MB free internal storage. Deleting a selected model clears its selected path and waits for engine shutdown before removing the file from the private vault. A regression test covers close waiting for active work and rejecting later operations. This is reliability and lifecycle hardening; no APK-size savings are claimed.
