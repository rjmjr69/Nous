# Current engineering status — December 6, 2026

- **Build271:** CI passed (run #1052). Semantic duplicate tool-call loop protection.
- **Build272:** CI passed (run #1061). Encrypted owner Task Inbox, wake-only worker, review-only recovery.
- **Build273:** Full CI passed in run #1067 (1.10.227/code273). Pollinations Quest-only key verification protects paid balance. A follow-up regex/BOM-tolerant import hardening run #1075 is in progress.
- **Build274:** Initial CI passed in run #1066. Corrected dependency-report parser is running in #1073. Full/Lite APKs: 48,889,001 bytes / 26,075,119 bytes; Lite saves 22,813,882 bytes (~46.7%). The 21.64 MiB LiteRT-LM JNI library accounts for nearly all of the size gap.
- **Build275:** Approval-grant TTL clamp and validator passed; full CI run #1070 is at Android Lint.
- **Build276:** New adaptive Signal Loom shell, route inspector and responsive navigation are implemented in the feature patch; patch and validator passed. Full/Lite build and tests are running in #1071.
- **Build277 preparation:** Owner Approval Review UI research and Figma design proposal are ready; no consequential tool is enabled.

**GUI:** Figma concept file key `hTohsme2uru1kP5M3vDXxP`. Expanded workspace frame `9:48`; sample approval screen frame `10:55` (card `10:65`). These are editable design proposals, not production screenshots.

**Size policy:** [NOUS App Size and Modular Delivery](docs/NOUS_APP_SIZE_AND_MODULAR_DELIVERY_POLICY_2026-12-06.md). No new runtime dependency in Build276. Do not merge isolated branches into main or treat separate CI-green branches as one integrated release.

**Next-chat handoff:** [Build276 handoff](docs/NOUS_HANDOFF_NEXT_CHAT_2026-12-06_BUILD276.md).  
**Build276 spec:** [Adaptive Signal Loom](docs/NOUS_BUILD276_ADAPTIVE_SIGNAL_LOOM_SPEC_2026-12-06.md).  
**Build277 research:** [Owner Approval Review](docs/NOUS_BUILD277_OWNER_APPROVAL_REVIEW_RESEARCH_2026-12-06.md).

---

## December 6, 2026 — Current verified project status (Build271; Build272 in progress)

- Latest verified app build: **NOUS 1.10.225 / versionCode 271**. Run #1052 passed end-to-end: https://github.com/rjmjr69/Nous/actions/runs/47594612314
- Full/Lite each passed 480 tests across 87 suites; zero failures, errors or skipped. CodeQL passed; Android Lint completed.
- Full debug APK SHA-256: `0e4fa57bebf290da809310cc02d9b8e8d03d2cf06571a6f2171ac7b629381e03`; Lite: `f26639c27d91a455917580f96e6295b6af89ffefee04f21f2c9f598403584954`.
- All four Build271 artifacts verified in Dropbox under `/NOUS/Builds/`.
- Build270 remains verified on run #1048; Dropbox recovery/prevention policy remains in force.
- **Build272:** `feature/build272-owner-task-inbox`, target 1.10.226 / code272. Adds owner-only encrypted Task Inbox, WorkManager wake-only status, cancel/remove, Review in chat, process-death review guard and no-auto-send behavior. Run #1061 patcher/validator passed; build/tests pending.
- Build271 and Build272 remain isolated feature branches. No merge to main is authorized.
- Living Interface production redesign remains pre-design only.

## Latest build evidence
- Build271: `BUILD271_CHANGELOG.md`, `BUILD271_TEST_REPORT.md`
- Build272: `BUILD272_CHANGELOG.md`, `BUILD272_TEST_REPORT.md`
- Roadmap: `docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md`
- Build history: `docs/NOUS_BUILD_HISTORY.md`
- Master handoff: `docs/NOUS_MASTER_HANDOFF.md`


> **Integration gate:** Main still reports Build241 and is diverged from the Build270 feature line (1,566 ahead / 76 behind). Build271/272 are not merged. See `docs/NOUS_BRANCH_INTEGRATION_PLAN_2026-12-06.md` before integration.
---

## December 5, 2026 — Build261 verified; Build262 OAuth and Build263 session selection in progress

- **Build261 CI #928 passed:** [workflow #928](https://github.com/rjmjr69/Nous/actions/runs/47537928310), commit `d297474b6891bcba36f1e965dcf4644f91bcb3f4`. Full and Lite each passed 414 tests with 0 failures, 0 errors and 0 skipped. CodeQL and Android Lint completed; Lint reported 176 advisory warnings / 0 errors and no findings in the new metadata-discovery code.
- **Build261 APK evidence:** Full Debug 48,807,037 bytes, SHA-256 `b4cc1701461ae111e1f49f82b882dd9dab92142f16fbf119c8c79217818441cf`; Lite Debug 25,993,135 bytes, SHA-256 `129c5a805af0963e960f95dd8b315c8e53d04f2009fce9bf3812e30167eddbdd`. Debug only, not release-signed. Source artifact `15940935178`, diagnostics `15940731053`, APK artifact `15940701199`.
- **Build262 branch:** `feature/build262-penpot-oauth-pkce-vault`, target 1.10.216 / versionCode 262. Adds owner-triggered Penpot OAuth, reverse-domain callback, strict state/issuer checks, public-client code exchange, and separate purpose-bound encrypted pending/token envelopes. Workflow #945 is in progress; its patcher and validator passed, with Gradle build/tests still running. No Build262 APK acceptance yet.
- **Build263 branch:** `feature/build263-penpot-session-selection`, target 1.10.217 / versionCode 263. Adds owner-pasted session ID verification, fixed read-only workspace probe, in-memory tab metadata, explicit selection and encrypted-token routing. Workflow #950 passed the Build263 patcher and validator; Full/Lite Gradle build and unit tests are running. #949 failed only because the validator inspected a Path object instead of file contents; corrected in #950. CodeQL, Lint and APK packaging remain pending.
- **Penpot session research:** no public `list_sessions` MCP tool exists. The owner copies the ID from Penpot's MCP menu; NOUS verifies that exact ID and waits for a separate owner tap, even when only one tab exists. See `docs/NOUS_PENPOT_SESSION_DISCOVERY_RESEARCH_2026-12-05.md` on branch `penpot-cimd-v3`.
- **Build260 CI #921 passed:** [workflow #921](https://github.com/rjmjr69/Nous/actions/runs/47531700731), commit `91e4b217e2a2c1dc198bba7239a82ae2ccb2ad6d`. The complete job passed patching, validators, Full/Lite APK assembly, unit tests, CodeQL, Android Lint and artifact uploads.
- **Tests:** 402 Full Debug tests and 402 Lite Debug tests passed, with 0 failures, 0 errors and 0 skipped in each variant. The new Penpot session registry contributed 9 passing tests.
- **Lint:** 176 advisory warnings, 0 errors; no findings were attributed to the new Penpot session-registry files.
- **APK:** Full 48,790,653 bytes, SHA-256 `68c65456a780ff33511f9ac976472e028ef45897369f394a288fbf3fd376cfb8`; Lite 25,993,135 bytes, SHA-256 `daca3e5bc9ee4470f91a468751abedd9297fd0c12d1ca21575a5db761a3001bd`. These are debug APKs, not release-signed builds.
- **Artifacts:** source `15938002454`, diagnostics `15937763119`, Full/Lite APKs `15937099639`; expire January 4, 2027.
- **Build261 isolated branch:** `feature/build261-mcp-oauth-metadata-discovery`; target 1.10.215 / versionCode 261. Adds bounded, unauthenticated OAuth metadata fetch, exact resource/issuer binding, same-origin redirect limits, PKCE S256/public-client capability checks, authorization-code grant validation and CIMD-first registration policy. Legacy DCR now requires explicit opt-in. Live Penpot SaaS challenge and both metadata documents have been verified.
- **Live Penpot OAuth research now verified:** an unauthenticated MCP initialize returned a 401 challenge pointing to `https://design.penpot.app/api/mcp/oauth/resource`; its JSON binds the resource to `https://design.penpot.app/mcp/stream` and advertises issuer `https://design.penpot.app/api/mcp/oauth`. Live AS metadata advertises authorization-code, PKCE S256, public-client `none`, CIMD and RFC9207 response issuer. No user credentials were supplied and no tools were invoked. See the Build261 research note. Build261 CI #928 passed; live owner consent, token exchange and physical-device callback acceptance remain separate gates.
- Details: `docs/NOUS_BUILD261_MCP_OAUTH_METADATA_DISCOVERY_2026-12-05.md`.

---

## December 5, 2026 — Build260 Penpot session lifecycle foundation

- **Branch:** `feature/build260-penpot-session-registry`; base is the exact successful Build259 CI head `8cb7c369ace7c483db74c3daba8ebc6ae9c4ef3c`; target NOUS 1.10.214 / versionCode 260.
- Adds an in-memory, bounded Penpot session registry, explicit owner selection, per-tab session state and reconnect/authentication distinctions. No implicit target selection or cross-session fallback.
- Patcher, validator, Full/Lite build and tests, CodeQL, Lint and artifact packaging all completed successfully in workflow #921. See the verified Build260 report above.
- Build259 is verified: workflow #920 passed Android build/unit tests, CodeQL, Android Lint and Full/Lite debug APK packaging. [Run #920](https://github.com/rjmjr69/Nous/actions/runs/47499247401).
- New research correction: Penpot's tool reference says deep design reads and mutations both use `execute_code`; it accepts a Penpot `sessionId` argument. NOUS will never expose raw model-authored JavaScript. A future typed host-owned read adapter must construct fixed reviewed templates and serialize validated arguments. See `docs/NOUS_PENPOT_SAFE_READ_ONLY_EXECUTION_DESIGN_2026-12-05.md`.
- No live Penpot session discovery, OAuth exchange, token persistence, design read/write, or device acceptance is included in Build260. Build261 metadata discovery passed CI. Build262 implements the OAuth callback/token vault; Build263 adds explicit session verification and owner selection.

---

## December 5, 2026 — Build258 MCP OAuth security foundation

- **Branch:** `feature/build258-mcp-oauth-security-foundation`; target NOUS 1.10.212 / versionCode 258; based on Build257 generic MCP client.
- Adds reusable protected-resource metadata and authorization-server discovery URL construction, RFC8414/OIDC discovery ordering, exact issuer binding, PKCE S256 request generation, OAuth resource indicator binding, strict callback URI/state validation and an in-memory single-use pending authorization store.
- Includes regression tests for discovery ordering, HTTPS/userinfo/query rejection, issuer mismatch, PKCE/resource binding, unsafe redirect URIs, duplicate callback parameters, authorization denial and callback replay.
- No new dependency; no browser launch, network metadata fetch, token exchange, credential persistence, UI or MCP write permission yet. Future integration must reuse existing ProviderAccountLinker and SecureKeyVault/Tink rather than duplicate them.
- Research correction: MCP 2026-07-28 prefers Client ID Metadata Documents (CIMD) over legacy Dynamic Client Registration (DCR); DCR is compatibility-only. Support CIMD first when advertised, DCR only when necessary.
- Penpot hosted MCP OAuth approval does not connect a file automatically. Owner must connect a dashboard/file tab; multiple sessions require explicit selection. Tab suspension/unloading can stale a session.
- **CI status:** not yet verified. Build257 source patch path defect was found and corrected on its branch; run #892 exposed a second test-overlay path mismatch and failed before Gradle. That path was corrected afterward; a fresh CI run is still required. Build258 must be manually dispatched after the branch's staged files are complete.
- No tokens/secrets collected, no paid inference, no production GUI change, no merge to main, no release signing.
- Full research: `docs/NOUS_BUILD258_MCP_OAUTH_RESEARCH_2026-12-05.md`.

## December 5, 2026 — Build257 generic MCP client upgrade (in progress)

- **Branch:** `feature/build257-generic-mcp-sdk-client`; target NOUS 1.10.211 / versionCode 257; based on Build255.
- **Architecture correction:** the source audit found NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`. Build257 upgrades that connector with the official Kotlin MCP SDK rather than retaining a separate Penpot-only transport.
- The staged implementation uses official Streamable HTTP transport, repairs the built-in Context7 resolve-library → query-docs workflow, adds Penpot overview-first read-only discovery, pins official endpoints, marks remote output as untrusted and blocks MCP writes until exact schema arguments can be bound to owner approval.
- Raw Penpot `execute_code` remains blocked. No production GUI changes, OAuth token collection, paid inference or release signing.
- Kotlin SDK 0.16.0 supports protocol versions through 2025-11-25, not the newer 2026-07-28 revision. Penpot's current server has a legacy compatibility path, but live SaaS compatibility still requires testing.
- Build257 CI is not yet verified. Manually dispatch the workflow on this branch when ready. See [Build257 MCP research report](docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md).

### Build256 compatibility experiment
- Corrected run #884 has passed APK build/unit tests and CodeQL; Android Lint and final artifact uploads also passed. Full debug APK: 46.50 MiB; Lite debug APK: 24.74 MiB. Debug artifacts only; no production signing or device acceptance. The first run #882 failed because of a nonexistent Ktor SSE artifact declaration; the extra dependency was removed. Build256 remains a compatibility experiment, not the permanent architecture.
- [Run #884](https://github.com/rjmjr69/Nous/actions/runs/47483597943)

---

## December 5, 2026 — Build255 encrypted owner-data security workstream

- **Branch:** feature/build255-encrypted-owner-memory-conversations. Build255 patch application passed, but run #873 exposed a validator failure caused by a stale-write ordering bug in the portable-memory backup patch. The patcher was corrected; run #878 is pending for a clean rerun. Gradle/unit tests, CodeQL, lint and APK build remain pending. Target: NOUS 1.10.209 / versionCode 255.
- Build255 closes source-confirmed plaintext persistence in persistent memory and conversation history, gates memory/conversation hydration behind owner unlock, adds validated migration and fail-closed corruption handling, and keeps portable backup encrypted under the user's passphrase.
- The existing Penpot runbook now records hosted MCP, archived plugin repo consolidation, sample plugin reuse and the actual empty starter export. No production GUI changes.
- See docs/NOUS_RESEARCH_REPORT_BUILD255_ENCRYPTED_OWNER_MEMORY_CONVERSATIONS_2026-12-05.md and docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md.

---

## December 4, 2026 — Build254 security workstream

- **Build254 — OpenSSF Scorecard supply-chain baseline:** branch feature/build254-openssf-scorecard. Adds a least-privilege, public-repository Scorecard workflow and a research report. This is CI/security infrastructure only; no Android version bump, runtime dependency, paid service or app GUI change. It will produce a genuine default-branch score only after owner-approved merge and a completed run. See [Build254 research report](docs/NOUS_RESEARCH_REPORT_BUILD254_OPENSSF_SCORECARD_2026-12-04.md).
- Penpot research now favors Penpot's hosted OAuth MCP over the archived standalone MCP repository. The current ChatGPT mobile session still cannot register arbitrary MCP servers; use the exported native .penpot file bridge until a compatible client is available.

---

## December 5, 2026 — Build253 and parallel reliability work

### Verified builds
- **Build248:** NOUS 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** NOUS 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** NOUS 1.10.204 / code 250, run #862 passed all workflow steps; Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active branches
- **Build251:** `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Patch/validator passed; Gradle build/test stage in progress at last check.
- **Build252:** `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252, run #864. Build251 and Build252 patch/validator stages passed; CodeQL setup in progress at last check.
- **Build253:** `feature/build253-agent-job-store-corruption-guard`, target 1.10.207 / code 253. Adds typed fail-closed handling for unreadable encrypted job state; original ciphertext is preserved and the WorkManager wake worker fails safely. Tests cover decryption failure and malformed payload. CI result pending.

### Penpot
Hosted editor: https://design.penpot.app. Export the native `.penpot` file using the dashboard file-card download option or the open workspace main-menu download option, then attach it here. Runbook: [Penpot hosted MCP connection](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md).

Debug APK artifacts are not production-signed releases. Device acceptance remains outstanding. No production GUI changes, merges to main, or automatic paid-provider use are authorized.

---

## December 5, 2026 — parallel builds and current evidence

### Verified
- **Build248:** 1.10.202 / code 248, run #859 passed; Full/Lite debug APK artifact present. OpenRouter account-vs-upstream quota routing tests passed with valid Free Only fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249:** 1.10.203 / code 249, run #857 passed; Full/Lite debug APK artifact present. Partial tool-call stream without terminal completion cannot execute tools. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250:** 1.10.204 / code 250, run #862 passed all CI steps including APK/tests, CodeQL, lint, metadata and uploads. Full/Lite debug APK artifact present. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

### Active
- **Build251:** branch `feature/build251-provider-diagnostic-secret-redaction`, target 1.10.205 / code 251, run #863. Build251 patch and validator passed; environment inspection is progressing; Gradle and artifacts are not yet confirmed. It sanitizes provider-controlled error details before route trace persistence.
- **Build252:** branch `feature/build252-openrouter-error-body-parser`, target 1.10.206 / code 252. Adds direct tests for extracting `error.metadata.limit_source` from raw OpenRouter HTTP error bodies and routes production parsing through the established classifier. CI result pending.

These are debug APKs, not production-signed releases. Physical-device acceptance remains outstanding. No merges to main, production GUI changes, or automatic paid provider usage are authorized.

### Penpot
Use https://design.penpot.app. Export a native `.penpot` file from the dashboard file-card download menu or from the open design's main menu download option, then attach it here. See [Penpot Hosted MCP Connection Runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). No credential/token required for export/import.

---

## December 5, 2026 — Build248–251 parallel development update

### Verified builds and artifacts
- **Build248 — OpenRouter Free Only quota regression:** NOUS 1.10.202 / code 248, run #859 **passed**. Full/Lite debug APK artifact is present. Account-scoped free-tier limits and upstream shared-pool limits are covered with eligible-route fixtures. [Run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- **Build249 — incomplete tool stream safety:** NOUS 1.10.203 / code 249, run #857 **passed**. Full/Lite debug APK artifact is present. A partial tool-call stream without a terminal event does not execute the proposed tool call. [Run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- **Build250 — provider response health telemetry:** NOUS 1.10.204 / code 250, run #862 **passed**. Full/Lite debug APK artifact is present. Provider success requires a known observed provider and terminal response; incomplete known-provider streams count as errors; unknown attribution does not alter provider counters. [Run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)

These are successful CI debug APK artifacts, not production-signed releases. Device installation and acceptance remain outstanding. Artifacts expire January 4, 2027.

### New workstream
- **Build251 — provider diagnostic secret redaction:** `feature/build251-provider-diagnostic-secret-redaction`, target NOUS 1.10.205 / code 251. Redacts bearer tokens, named API/access/refresh-token values, credential query parameters, common OpenAI/OpenRouter `sk-` keys and Google `AIza` keys before provider error details are persisted in route traces. Adds regression tests and a validator. CI verification pending.

### Penpot
Hosted editor: https://design.penpot.app. Official export steps: from the dashboard use the file-card download option; from an open design use the main-menu download option. Export the native `.penpot` file and attach it to this conversation. See [Penpot hosted MCP runbook](docs/NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). ChatGPT mobile currently has no direct Penpot connector; no token requested or stored.

### Guardrails
No merges into `main`, no production GUI code changes, no release signing, no paid provider use without explicit owner authorization. Free Only, exact owner-session checks, bounded tool execution, cancellation and truthful completion remain hard requirements.

Build251 research report: [Provider diagnostic secret redaction](docs/NOUS_RESEARCH_REPORT_BUILD251_PROVIDER_DIAGNOSTIC_REDACTION_2026-12-05.md).

---

## December 5, 2026 — Build250 provider health telemetry

**Verified baseline:** Build245 / NOUS 1.10.199 / versionCode 245; run #853 passed.

### Active parallel workstreams
- **Build250 — provider response health telemetry:** `feature/build250-provider-response-health-telemetry`, target 1.10.204 / code 250. Gates provider success counters on an actual terminal provider response; incomplete streams count as provider errors. Adds focused unit tests. CI result pending.
- **Build248 — OpenRouter Free Only quota test fixture correction:** `feature/build248-openrouter-account-quota-router-guard`, target 1.10.202 / code 248. Adds endpoint allowlist tags and BYOK-disabled confirmation to test fixtures; no production router change. Corrected run #859 is in progress.
- **Build249 — incomplete tool-loop stream safety:** `feature/build249-tool-loop-incomplete-stream-guard`, target 1.10.203 / code 249, run #857. Patch and validator passed; Gradle Full/Lite build/test stage is in progress.
- **Penpot:** hosted OAuth MCP route documented in separate research branch. Direct ChatGPT mobile connector unavailable; no token requested. Export/import bridge documented.

Do not conflate provider-response success with end-to-end task success. A terminal provider answer can still contain a tool call that NOUS safely rejects; an incomplete stream without a terminal event is a provider response failure. Free Only, explicit paid-use consent, owner-session checks, bounded tools and truthful task completion remain hard boundaries.

Research report: [Build250 provider response health](NOUS_RESEARCH_REPORT_BUILD250_PROVIDER_RESPONSE_HEALTH_2026-12-05.md).

---

# NOUS — Current Development Status
**Updated:** December 4, 2026, 18:40 EST  
**Active integration branch:** [Build241 — Secure OpenRouter Unified](https://github.com/rjmjr69/Nous/tree/feature/build241-secure-openrouter-unified)  
**Current CI:** [Run #834](https://github.com/rjmjr69/Nous/actions/runs/47448827503) — in progress.

## Verified parallel build matrix

| Build | Focus | CI | Tests | APK evidence |
|---:|---|---|---:|---|
| 236 | Exact-scope permissions + authenticated backup v4 + transactional restore | #804 passed | 313 / 61 suites | 46,143,474 B |
| 237 | OpenRouter universal endpoint routing + BYOK attestation | #808 passed | 306 / 64 suites | 46,127,090 B |
| 238 | Optional local runtime; Full/Lite variants | #816 passed | 307 Full + 307 Lite | 46,127,466 B Full; 22,051,034 B Lite |
| 239 | OpenRouter account quota intelligence | #827 passed | 316 / 66 suites | 46,143,474 B |
| 240 | Attempted Build239-to-Build236 security port | #829–832 failed at integration gates | No APK/test acceptance | Superseded; not a candidate |
| 241 | Build236 security/backup base + Build237/239 OpenRouter | #834 running | Pending | Pending |

All listed successful test results have zero failures, errors and skips. Builds236–239 are debug builds; CI success does not establish physical-device acceptance or production signing.

### Verified APK SHA-256

- Build236: `60e1b4dcfeba566a03ec8ca0cc045a25a5a38cb5ff073d646819f652d9738a37`
- Build237: `2690d4f5161db95695753cd0ac1d43bb35ae75a26bbe1c4d943207fd081dafad`
- Build238 Full: `4edd9c49862b404709463cfd6b6b4a388b5f90708a519cbe4cdaa31ced7fc098`
- Build238 Lite: `08c0dfa04afdc0f0fae795a3eb4c5ad591f77f7048ea687f4405bb373dcf0771`
- Build239: `8d28a750d5bcfb60ae85e75ccfb29537884c669aec4adfd782915bfc8dc22950`

### Parallel workstream boundaries

- **Build236** remains the secure backup/restore and exact-scope permission foundation.
- **Build237 + Build239** remain the verified OpenRouter routing and quota line.
- **Build238** remains the separate Full/Lite packaging experiment; its Lite variant saves 24,076,432 bytes.
- **Build241** combines the compatible foundations in a new branch. No existing product branch is overwritten or merged.
- **Build240** is retained as an experiment only. Its Build239 base lacked Build231 encrypted ResearchWorkspace restore APIs, so Build236's transaction patch could not be applied safely.

### Next actions

1. Complete Build241 patch chain and inspect CI run #834.
2. Fix only evidence-backed failures; rerun on the same isolated branch.
3. Inspect test XML, APK metadata/hash, source ZIP and CodeQL/Lint outputs.
4. Update README, roadmap, build history and handoff with the actual result.
5. Keep device acceptance, release signing, and merge approval as separate owner gates.

---
## Build231 run #716 — FULL CI PASSED

- Workflow run: `47273831950` / run #716.
- Build229 trusted-intent baseline, Build228 encryption and Build231 portability patchers/validators passed.
- Android APK compilation and all unit tests passed: **58 suites / 290 tests, zero failures and zero errors**.
- CodeQL passed.
- Android Lint completed successfully.
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f`.
- APK, patched source and diagnostics are uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build231-debug-APK-run716.zip`
  - `/NOUS/Builds/Source/Build231-patched-source-run716.zip`
  - `/NOUS/Builds/Diagnostics/Build231-diagnostics-run716.zip`
- Debug build only; not release-signed or device-tested. Real two-device restore and Keystore invalidation tests remain required.

---

# Current development status — 2026-12-04

- **Latest CI-verified feature line:** Build229 / NOUS 1.10.183 / code 229, run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) passed source validation, Kotlin/Android build, unit tests, CodeQL, Android Lint and artifact uploads. Debug APK 46,110,710 bytes; device acceptance pending.
- **Build226 OpenRouter endpoint routing:** current run #677 is active after correcting duplicate `allModels` insertion and adding explicit free-endpoint allowlists to test fixtures. Earlier gzip integrity and fixture failures are not yet fully cleared; final compile/test status pending.
- **Build230 permission necessity:** run #660 passed CI after correcting a test-directory variable typo. Runtime/device acceptance remains separate.
- **Build230 adaptive/expressive GUI:** design-only exploration; editable mockups and research, no production UI code changes. See [GUI concept file](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies), `docs/NOUS_GUI_ADAPTIVE_EXPERIENCE_CONCEPT.md` and `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`.
- **Build231:** portable encrypted Research Workspace backup/restore, based on verified Build229 plus Build228 encryption. Run #667 hit Maven Central HTTP 429 while Robolectric fetched its runtime SDK; run #694 is active after switching the test-only runtime repository to the GCS mirror. See `docs/NOUS_BUILD231_STATUS.md`.
- **Build228:** encrypted Research Workspace passed run #623, but was a separate branch and was not yet integrated into Build229. Build231 performs that integration and adds portable export/import.
- **Build227:** action provenance/authorization envelope passed run #613. Build206 capability manager passed run #643. Feature branches remain separate until source integration is reviewed.
- **Owner acceptance:** physical-device tests, real two-device workspace restore, and release signing remain pending. These are debug CI artifacts, not a released APK.

Always read `docs/NOUS_RESEARCH_STANDARDS.md` before research. Current handoff: `docs/NOUS_MASTER_HANDOFF.md`; current start guide: `docs/NOUS_START_HERE.md`.




## Current development status — 2026-12-03

- **Latest verified APK:** NOUS 1.10.168 / Build214, CI run #463; 48 suites / 194 tests, zero failures/errors/skips. Debug APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Phone acceptance remains pending.
- **Build215:** branch `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Run #568 completed successfully: source validation, APK compilation, 213 unit tests, CodeQL and advisory Android Lint passed.
- **Build216:** branch `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Debug APK SHA-256 `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.
- **CodeRabbit:** completed PR #5 review covered 11 changed workflow/patcher/docs files, not the extracted Kotlin source. PR #4's review attempt failed after the docs-only PR closed. GitHub App permissions are not confirmed read-only; no Autofix or Contents write is authorized.
- The Android source is assembled from a versioned ZIP by the CI patch pipeline. Build-specific patch scripts and regression tests live under `ci/`.
- Project continuity and decisions are indexed in [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Build History](docs/NOUS_BUILD_HISTORY.md).

## Latest verified Build207 result

NOUS 1.10.161 / Build207 passed GitHub Actions run #425: 41 suites, 172 tests, zero failures/errors/skips. Debug APK: 45,946,954 bytes; SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. The APK artifact is attached to [run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793). Owner phone testing is still pending; it is not a release build.


## Build208 status — CI verified

NOUS 1.10.162 / Build208 passed [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735): 42 suites, 175 tests, zero failures/errors/skips. Debug APK: 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Its development signing certificate matches Build205–207. Owner phone acceptance is pending; this is not a release build.

Build208 adds an owner-triggered, bounded Research source preview with requested/final URL, retrieval time, excerpt, excerpt hash and separate review status. No background crawling or new runtime dependency was added.


Build208 (NOUS 1.10.162 / code 208) stages an owner-triggered source preview in the Research workspace. It reuses existing HTML extraction, records requested/final URL, retrieval time, bounded excerpt and excerpt SHA-256, and keeps retrieval state separate from owner review. Redirects are manually limited and every hop is checked against local/private destinations; response size is capped at 1 MiB. Existing Build207 records migrate from schema v1. The patcher passed local syntax and two-pass idempotency checks. Local Gradle could not download Gradle 9.3.1 because DNS/network access to services.gradle.org was unavailable. GitHub Actions is the authoritative next compile/test/APK gate; Build208 is not yet verified.


## Build209 development status

Build209 (NOUS 1.10.163 / code 209) is implementing the OpenRouter client tool-calling protocol: model capability detection, bounded structured tool-call parsing and router event propagation. This is protocol groundwork only; no model-requested function is executed yet. Build210 will connect app-owned tools and approvals; Build211 will add persistent jobs using existing WorkManager. GitHub Actions [run #427](https://github.com/rjmjr69/Nous/actions/runs/46992784375) is running. Build208 remains the latest verified APK until Build209 passes CI.

## Current development status — 2026-12-03

- Latest verified APK: **Build211 / NOUS 1.10.165**. GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) passed 45 suites / 185 tests with zero failures/errors/skips. APK SHA-256: `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`.
- Build211's phone-side API-key restore acceptance is pending. Do not treat automated CI as proof of a successful device restore.
- Active development: `feature/build212-credential-restore-roundtrip`, target Build212 / NOUS 1.10.166. Run #449 adds linked-account persistence/read-back checks and encrypted backup credential round-trip tests; currently in progress.
- PIN behavior is accepted: legacy installs may require one manual first unlock; subsequent correct PIN entries auto-unlock.
- See [Build History](docs/NOUS_BUILD_HISTORY.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Universal Assistant Roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) for current status and acceptance boundaries.

## Latest verified development build — 2026-12-03

**NOUS 1.10.166 / Build212** passed [GitHub Actions run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722): 46 suites / 187 tests, zero failures/errors/skips. Debug APK size 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`. APK artifact 15674259019.

Build212 adds synchronous encrypted linked-account persistence and restore read-back verification, alongside provider API-key checks. The encrypted backup round-trip and wrong-passphrase tests pass. Real-device restore acceptance is still pending; this is not a release-signed APK.

Next milestone: Build213 owner-session binding and trusted read-only tool runtime foundations. See [OpenRouter Runtime Wiring Audit](docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md).

## Active development — Build213

Build212 / NOUS 1.10.166 is the latest verified CI APK (run #451, 46 suites / 187 tests). Owner phone restore acceptance is pending.

Build213 / NOUS 1.10.167 is under development on feature/build213-trusted-tool-runtime. It adds owner-session-bound trusted runtime foundations and two read-only research tools. It is not yet an end-to-end chat tool executor; that is the next Build214 milestone. Current CI run: [#455](https://github.com/rjmjr69/Nous/actions/runs/47012186423).

## Latest verified development build — Build213

NOUS 1.10.167 / versionCode 213 passed [GitHub Actions run #457](https://github.com/rjmjr69/Nous/actions/runs/47014268348): 47 suites / 190 tests, zero failures/errors/skips. APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.

Build213 establishes owner-session-bound trusted runtime foundations and two read-only tools. The bounded end-to-end OpenRouter chat tool loop is planned for Build214; see [design](docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).

- **Build217 integration:** branch `feature/build217-integrated-from-build216` adds notification reply and heartbeat owner-session hardening on top of Build216. Run #579 completed successfully: all source validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact uploads passed. Debug APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

- **Build218 active:** `feature/build218-strict-openrouter-tool-batches`, target 1.10.172 / versionCode 218. Run #581 passed all source validators and patch idempotency; CodeQL initialization succeeded, APK compilation and tests remain pending.

## Build227 — Action Provenance and Authorization Envelope

- Target NOUS 1.10.181 / versionCode 227 on branch feature/build227-action-provenance-envelope.
- Adds task-scoped provenance, host-generated action envelopes and exact approval binding.
- 31 targeted local regression tests passed; full Android CI run #613 passed compilation, unit tests, CodeQL, Android Lint and APK generation. Device acceptance and Dropbox archival remain pending. APK SHA-256: `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`.
- See [Build227 status](docs/NOUS_BUILD227_STATUS.md), [design](docs/NOUS_BUILD227_ACTION_PROVENANCE_DESIGN.md), [changelog](BUILD227_CHANGELOG.md) and [test report](BUILD227_TEST_REPORT.md).
- All future development chats must follow [NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 — Trusted Intent and Observation Boundary (design stage)

New branch feature/build229-intent-observation-boundary is based on the verified Build227 source. It is design-only: no runtime source change or APK is claimed yet. The scope is a host-owned immutable task intent, untrusted observation provenance for app/UI content, exact action binding and a production no-shell guard. See docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md.

Mandatory research standard and December 4 report are canonical on main: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md and https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md.


## Active development workstreams — December 4, 2026

NOUS is being advanced in parallel, isolated branches rather than serially blocking on one feature:

- Build236: integrated least-privilege capability policy, authenticated portable backup and crash-safe restore recovery.
- Build237: OpenRouter first-class provider routing, endpoint-level free-price checks and owner-controlled BYOK exclusion.
- Build238: optional local inference runtime packaging, preserving the Full app while offering a separate Lite APK.

See [the active development handoff](docs/NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md) for exact branches, CI status, research reports and owner/device gates. These branches are isolated and have not been merged into main.


## Active parallel delivery — December 4, 2026

The current work is tracked across isolated branches: Build236 security/backup recovery, Build237 OpenRouter endpoint routing and short-lived BYOK confirmation, Build238 Full/Lite runtime packaging, and Build239 OpenRouter free-quota intelligence. No branch is merged into `main`. See [the active parallel workstreams handoff](docs/NOUS_HANDOFF_2026-12-04_ACTIVE_PARALLEL_WORKSTREAMS.md), [the GUI concept review](docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md), and the per-build status/research reports.


### Build238 packaging milestone and Build239 quota work

Build238 run #816 passed both Full and Lite variants (64 suites / 307 tests each), CodeQL and advisory lint; the Lite APK is 52.2% smaller and excludes the LiteRT-LM JNI library. Both APKs are published. Build239 adds OpenRouter account quota tracking and account-vs-provider rate-limit handling; run #827 is in progress. See the current branch audit and handoff for evidence. No merges are authorized.


## Build242 Full/Lite verification — December 4, 2026

Build242 (`1.10.196`, code 242) carries the verified Build241 security/OpenRouter stack into separate Full and Lite Android packages. CI run #842 passed 68 suites / 342 tests in each flavor, CodeQL and advisory lint. Full is 46,176,618 bytes; Lite is 22,100,186 bytes and excludes `liblitertlm_jni.so`, saving 24,076,432 bytes (52.1%). Device acceptance remains pending; these are debug APKs, not release-signed. See [Build242 status](docs/NOUS_BUILD242_STATUS.md), [research report](docs/NOUS_RESEARCH_REPORT_BUILD242_OPTIONAL_LOCAL_RUNTIME_2026-12-04.md), and [Build242/GUI handoff](docs/NOUS_HANDOFF_BUILD242_GUI_2026-12-04.md). No merges are authorized.
