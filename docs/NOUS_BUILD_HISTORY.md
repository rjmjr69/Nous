## December 5, 2026 — Build267 parallel implementation

- Branch `feature/build267-penpot-install-readiness`, target 1.10.221 / versionCode 267.
- Adds explicit app-side check of the public NOUS Penpot bridge manifest and plugin.js/icon.svg assets, validates exact workspace/read-only permissions and pinned HTTPS host, with bounded response size/timeouts and no credentials.
- Workflow #1003 passed the initial Build267 code; it was superseded by stricter raw-host/CORS validation. Workflow #1012 has passed patcher/validator and CodeQL initialization; Android build/tests are underway.

---

## December 5, 2026 — Build265 verified; Build266 connection health underway

- **Build265 CI success:** workflow #989 completed successfully on `feature/build265-penpot-key-handoff`, commit `f1cd5f537a8f8579c701598f3e2bc07ef2709dbf`. Version 1.10.219 / versionCode 265. The Gradle Full/Lite APK build and unit-test step, CodeQL, Android Lint and artifact uploads all completed successfully. Full/Lite debug APK bundle, source archive and diagnostics artifacts were uploaded. Artifacts expire 2027-01-04. Workflow: https://github.com/rjmjr69/Nous/actions/runs/47545974702.
- Build265 provides owner-confirmed copy of the encrypted Penpot key to the standalone bridge, with sensitive clipboard metadata on Android 13+, exact-key conditional timeout clearing, owner-lock cleanup and a copy-manifest URL. It does not establish a live Penpot connection.
- **Build266 started:** branch `feature/build266-penpot-connection-health`, target 1.10.220 / versionCode 266. Adds a local Penpot failure classifier, safe recovery messages and affected-session invalidation. It wraps the initial Penpot overview and fixed session metadata probe. It preserves coroutine cancellation and never emits raw exception text.
- Penpot issue #13458 shows that OAuth/transport can succeed while no plugin tab is ready. Possible causes include stale plugin/server versions, missing editor API, origin rejection, initialization timeout, connection replacement and a possible old token issuer mismatch. The issue does not confirm one definitive production cause.
- Build266 workflow #1002 passed patchers/validators, Full/Lite compilation/unit tests and CodeQL; Android Lint and artifact upload remain pending.

---

## December 5, 2026 — Build259 parser correction and CI rerun

- Build259's first two CI attempts (#913 and #914) stopped at the source validator due to a Python quoting/syntax defect in the validator itself; they did not reach Kotlin compilation. The validator was repaired and its quote-detection expression now matches the actual Kotlin source syntax.
- During manual source review, found and corrected a separate parser cursor defect: after recognizing a comma-separated Bearer parameter, the parser advanced beyond the next parameter name. It now resumes at the parameter name so `resource_metadata` and `scope` are parsed rather than silently skipped. Existing tests cover quoted commas, multiple parameters, mixed Basic/Bearer challenges and unsafe metadata rejection.
- Runs #915–#918 were cancelled as newer commits superseded earlier attempts. **Run #919** is the current CI attempt, triggered from the corrected parser source. Its final result must be checked before claiming Build259 validation, compilation or APK success.
- No live metadata fetch, OAuth browser, token exchange, vault write, Penpot file operation or model tool dispatch is part of Build259. This build remains a tested-policy-primitives stage only.

---

## December 5, 2026 — Build258 verified; Build259 OAuth coordinator primitives underway

- **Build258 verification is complete:** workflow #909 (head `4083db3ffc1ed9b61049eddd1caffa18b11b9887`) succeeded end-to-end. Android Full/Lite APK assembly and unit tests passed; CodeQL completed; Android Lint completed; Full/Lite debug APK and source/diagnostic artifacts were uploaded. This verifies CI compilation/tests, not live Penpot OAuth or physical-device acceptance.
- **Build258 artifacts:** Full/Lite debug APK artifact `NOUS-v1.10.212-Build258-full-and-lite-debug-APKs-run-909`; source archive `NOUS-v1.10.212-Build258-source-run-909`. Artifact expiry reported as 2027-01-04. Workflow: https://github.com/rjmjr69/Nous/actions/runs/47496867084
- **Build259 branch created:** `feature/build259-mcp-oauth-coordinator-foundation`, based exactly on the verified Build258 CI head commit above. It does not include later documentation-only commits from Build258; Build259 docs are being maintained on this branch.
- **Build259 target:** NOUS 1.10.213 / versionCode 259. Added bounded `WWW-Authenticate` parsing for Bearer challenges, quoted parameter handling, duplicate-parameter rejection, safe HTTPS `resource_metadata` validation, RFC9207 authorization-response `iss` validation rules, and issuer-bound pre-registration → CIMD → legacy DCR registration preference. Added unit tests and CI patch/validator steps. These are pure host policy primitives; no network fetch, browser launch, token exchange, credential persistence, or tool authorization is enabled yet.
- **Security detail:** if `resource_metadata` is present but unsafe, Build259 rejects that challenge rather than silently falling back to a root metadata URL. Issuer validation compares every present `iss` exactly and requires it when the selected authorization-server metadata advertises support.
- **Current CI state:** Build259 workflow has been wired into `.github/workflows/build.yml`; no completed Build259 run is confirmed yet. Do not claim Build259 compiles until CI finishes.

### Updated external research
- Penpot 2.20 release notes (Dec 3, 2026) describe remote OAuth sign-in, multi-file agent workflows, and MCP feedback. Official help now explicitly documents: sign-in grants the client the Penpot MCP key; allowing access does not connect a design file; the owner must open a file/tab and choose MCP → Connect. Remote sessions are tab/session-specific and require a session ID; remote `import_image` from local filesystem is unavailable and remote `export_shape` is more limited than local mode. NOUS will keep `execute_code` blocked and will not expose the `userToken` query-string compatibility route.
- The current MCP authorization spec (2026-07-28) requires Protected Resource Metadata for discovery; clients support RFC8414 and OIDC discovery; registration priority is issuer-bound pre-registration, then CIMD when advertised, then DCR only for backwards compatibility. RFC9207 issuer response validation is required before code exchange according to metadata advertisement rules.
- Kotlin MCP SDK 0.16.0 release notes confirm Streamable HTTP is preferred and SSE deprecated. Its client reports a 404 on the GET event stream through `onError`; it does not automatically create a replacement session. NOUS must add explicit stale-session detection/reconnect and avoid assuming Penpot tab/session lifetime is permanent.
- Sources: https://penpot.app/release-notes ; https://help.penpot.app/mcp/ ; https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx ; https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/client-registration.mdx ; https://github.com/modelcontextprotocol/kotlin-sdk/releases

### Next gates
1. Run Build259 CI and resolve real Kotlin/Gradle/test failures before proceeding.
2. Build260: bounded metadata fetcher and redirect/issuer validation using existing HTTP stack; no auth headers sent to metadata URLs and no cross-origin credential forwarding.
3. Build261: reuse ProviderAccountLinker/Custom Tabs/PKCE callback and encrypted Keystore/Tink vault for token exchange and lifecycle, gated on owner approval and live provider support.
4. Build262: Penpot session inventory, explicit owner-selected session, stale-session detection and reconnect; read-only allowlist only.
5. Only later, add host-authored typed design write tools with preview, exact file/session scope, one-use owner approval and audit. Never expose `execute_code`.

---

## December 5, 2026 — Build258 CI diagnosis and corrected branch status

- **Latest Build258 CI:** run #904 failed at the Build257 patch-application step, before Build257 validation, Build258 application, Gradle, tests, CodeQL or lint. It did not produce an APK.
- **Root cause confirmed from the job log and source:** both patchers used `Path(__file__).resolve().parent` even though the scripts are stored in `<repo>/ci/`, then appended `ci/overlays/...`. That incorrectly resolved to `<repo>/ci/ci/overlays/...`. The reviewed files do exist at `<repo>/ci/overlays/build257/` and `build258/`.
- **Correction committed:** both patcher root calculations now use `Path(__file__).resolve().parents[1]` on the Build258 branch. The Build257 standalone branch's Build257 patcher received the same correction in a separate commit. No force-push or merge.
- **Next verification gate:** rerun Build258 workflow and confirm Build257 source/test overlays are copied, Build257 validator passes, Build258 patch and validator pass, then Gradle/unit tests, CodeQL, lint and APK artifact upload. Until then Build258 remains unverified.
- **Protocol research correction:** the current MCP 2026-07-28 authorization spec requires clients to use Protected Resource Metadata, support RFC8414 and OIDC discovery, and supports CIMD/pre-registration with DCR retained for backward compatibility. It also requires validating the authorization-response issuer (`iss`, RFC9207) before sending the authorization code to a token endpoint. Build258 currently binds the expected issuer but does **not yet parse/validate callback `iss`**; add that before enabling token exchange. See https://github.com/modelcontextprotocol/modelcontextprotocol/blob/main/docs/specification/2026-07-28/basic/authorization/index.mdx and https://blog.cloudflare.com/mcp-v2/.
- **SDK compatibility:** Kotlin MCP SDK 0.16.0's 2025 protocol generation must not be described as full 2026-07-28 support. Keep the compatibility limitation explicit and test Penpot's legacy path before live use.
- No OAuth credentials collected, no paid inference, no GUI change, no release signing and no merge to main.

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

# December 5, 2026 — Build257 generic MCP connector (staged; CI pending)

**Target:** NOUS 1.10.211 / versionCode 257. Branch `feature/build257-generic-mcp-sdk-client`, based on Build255. This upgrades the existing generic connector with official Kotlin MCP SDK 0.16.0 and Ktor Streamable HTTP. It adds a host-authored Context7 resolve/query profile and Penpot overview-first read-only discovery. Generic MCP writes are blocked until exact schema arguments can be bound to owner approval; raw Penpot `execute_code` is blocked. No UI or OAuth work is included. CI must be manually dispatched on this branch; no Build257 APK is verified.

## December 5, 2026 — Build256 compatibility experiment

Build256 target 1.10.210 / code 256 on `feature/build256-penpot-mcp-client-foundation`. Run #882 failed at Gradle dependency resolution because of a nonexistent separate Ktor SSE artifact. The dependency was removed from the patcher/validator. Corrected run #884 passed Android build/unit tests and CodeQL; Android Lint and artifact uploads passed; Full debug APK 46.50 MiB and Lite debug APK 24.74 MiB. Debug artifacts only. Treat Build256 as a compatibility experiment, not the permanent connector architecture.

---

# December 5, 2026 — Build255 encrypted owner-data workstream

**Target:** NOUS 1.10.209 / versionCode 255. Branch feature/build255-encrypted-owner-memory-conversations. Patch application passed on run #873, but the source validator failed on portable-memory backup patch persistence. The stale write was corrected; run #878 is pending. Gradle tests, CodeQL, lint and APK artifact stages have not yet been verified. No APK success is claimed yet. Build255 is separate from Build254 Scorecard CI-only work and adds no GUI redesign or paid runtime dependency.

---

# December 4, 2026 — Build254 CI/security workstream

**Build254 is not an Android APK build and does not increment versionCode.** It adds an isolated OpenSSF Scorecard workflow on feature/build254-openssf-scorecard, with its research report. The workflow runs only on default-branch push, weekly schedule and branch-protection changes. It has not produced a score; owner-approved integration and a successful default-branch run are required. No production merge has occurred.

---

# Current Development Status — December 5, 2026

**Repository:** https://github.com/rjmjr69/Nous  
**Current active reliability branches:** Build251, Build252 and Build253.  
**Verified recent baseline:** Build250 / NOUS 1.10.204 / versionCode 250; Actions run #862 passed all workflow steps and uploaded Full/Lite debug APKs.

## Verified recent build matrix

| Build | Focus | Workflow | Current result |
|---:|---|---:|---|
| 248 | OpenRouter Free Only account-vs-upstream quota routing regression | #859 | Passed; Full/Lite debug APK artifact |
| 249 | Incomplete tool-call stream cannot execute a tool | #857 | Passed; Full/Lite debug APK artifact |
| 250 | Provider response health requires observed provider + terminal event | #862 | Passed all CI steps; Full/Lite debug APK artifact |
| 251 | Redact credential-shaped provider error details before route trace persistence | #863 | In progress; patch and validator passed, Gradle running |
| 252 | Extract OpenRouter limit_source from raw HTTP error body through shared classifier | #864 | In progress; Build251/252 patch and validators passed, Gradle running |
| 253 | Fail closed on unreadable encrypted agent-job state without overwriting ciphertext | #865 | In progress; Build251/252/253 patch and validators passed, build environment setup running |

Successful workflow links:
- [Build248 run #859](https://github.com/rjmjr69/Nous/actions/runs/47469571088)
- [Build249 run #857](https://github.com/rjmjr69/Nous/actions/runs/47469387941)
- [Build250 run #862](https://github.com/rjmjr69/Nous/actions/runs/47469738137)
- [Build251 run #863](https://github.com/rjmjr69/Nous/actions/runs/47477993259)
- [Build252 run #864](https://github.com/rjmjr69/Nous/actions/runs/47478147413)
- [Build253 run #865](https://github.com/rjmjr69/Nous/actions/runs/47478267810)

Build248–250 APKs are CI debug artifacts, not production-signed releases. Physical-device acceptance remains pending. Build251–253 results are not complete until their workflows finish.

## Penpot integration

Hosted editor: https://design.penpot.app. The official export route is the dashboard file-card download action or the open workspace main-menu download action. Export the native `.penpot` file and attach it to this conversation. Direct Penpot MCP is documented, but this ChatGPT mobile workspace currently has no Penpot connector/remote-MCP registration. See [Penpot hosted MCP connection runbook](NOUS_PENPOT_HOSTED_MCP_CONNECTION_RUNBOOK_2026-12-05.md). No Penpot token has been requested or stored.

## Cross-audit correction — Research Workspace storage

The original Build207 source asset in `ci/build207/ResearchWorkspace.kt` is plaintext SharedPreferences, but it is not the current integrated runtime source by itself. Build231's documented source chain integrates Build228's local Keystore/Tink encryption and adds portable passphrase-encrypted workspace export/import; generic SharedPreferences backup is excluded for the workspace. Do not start a duplicate encryption patch from the old Build207 asset. Any further storage work must inspect the Build231/236 integrated source chain and preserve its migration, backup and restore guarantees.

## Branch and release guardrails

- Keep each workstream on its own branch; no concurrent writers on the same branch.
- No merge to `main`, production GUI implementation, production signing or release publishing without explicit owner approval.
- Free Only remains fail-closed; paid provider use requires explicit owner authorization.
- WorkManager is a wake-up mechanism only; it cannot approve or execute consequential model-generated actions.
- CI debug APK success is not physical-device acceptance.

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
# Current status — 2026-12-04

### Build229 — verified CI baseline
- NOUS 1.10.183 / versionCode 229.
- Branch: `feature/build229-intent-observation-boundary`.
- CI run #653 passed source validation, Kotlin/Android build, unit tests, CodeQL, Android Lint and artifact uploads.
- Debug APK: 46,110,710 bytes; artifact 15810718164. Device acceptance pending.

### Build226 — OpenRouter endpoint routing
- Branch: `feature/build226-openrouter-endpoint-routing`.
- Run #656 failed Kotlin compilation due duplicate `OpenRouterModelCatalog.allModels` overloads caused by a patcher insertion guard.
- Patcher now checks for any `fun allModels(` signature; validator asserts exactly one method.
- Run #659 is current; CI outcome pending.

### Build230 — least-privilege capability necessity
- Branch: `feature/build230-permission-necessity`.
- Run #657 failed before compile due a patcher test-root variable typo.
- Patcher was corrected; run #660 is current; CI outcome pending.

### Build230 — adaptive expressive GUI (design only)
- Branch: `feature/build230-adaptive-expressive-interface-design`.
- Editable mockups and design/research only; no production app source changes.
- Figma: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies

### Build231 — portable encrypted Research Workspace backup
- Branch: `feature/build231-encrypted-workspace-backup-portability`.
- Target NOUS 1.10.185 / code 231.
- Integrates Build228 encryption into Build229 source and adds portable snapshot export/import inside the passphrase-encrypted backup.
- Local patch SHA-256: `9383005477e3fd668b667e0cbadc419b8410e468bb4e3e03819207000c9167c5`.
- Zero-fuzz patch, static validator and idempotency pass; GitHub CI pending.

# Current status — 2026-12-03

### Build214 — verified CI/APK baseline
- **Version:** NOUS 1.10.168 / versionCode 214.
- **Branch:** `feature/build214-openrouter-chat-tool-loop`; built commit `34b4a467557d01cfbbf7899687f0d537fc0ab2a6`.
- **Workflow:** [Run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- **Tests:** 48 suites / 194 tests; 0 failures, 0 errors, 0 skipped.
- **APK:** 44 MB debug APK; SHA-256 `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **Artifacts:** [APK](https://github.com/rjmjr69/Nous/actions/runs/47036046238/artifacts/15685443730) · [diagnostics/test reports](https://github.com/rjmjr69/Nous/actions/runs/47036046238/artifacts/15685289122).
- **Acceptance:** CI verified; owner phone install and functional acceptance pending.

### Build215 — verified tool-loop coordinator
- **Target:** NOUS 1.10.169 / versionCode 215.
- **Branch:** `feature/build215-tool-loop-coordinator`.
- **Latest workflow:** [Run #568](https://github.com/rjmjr69/Nous/actions/runs/47090790226) completed successfully: APK compilation, 213 unit tests, CodeQL, advisory Android Lint and artifact uploads passed. Debug APK SHA-256 `ac4db328ca821328aac6f0b59acfb758d8d0c36e9884beef9543c430991dcd19`.
- **Scope:** OpenRouter read-only tool-loop coordinator; executable/advertised tool allowlist; owner/guest/session rechecks; untrusted source-content labeling; reasoning and encrypted reasoning-details preservation; exact model pinning; retained tool definitions with `tool_choice=none` for final synthesis; bounded aggregate result payloads; cancellation; Canvas/social WebView hardening; Android backup-rule cleanup.
- **Acceptance:** do not install failed-run artifacts or call Build215 complete until a successful CI run and exact APK artifact are verified.

### Build216 — Free Only and IPv6/DNS hardening
- **Target:** NOUS 1.10.170 / versionCode 216.
- **Branch:** `feature/build216-free-only-security-hardening`.
- **Latest workflow:** [Run #569](https://github.com/rjmjr69/Nous/actions/runs/47090811002) completed successfully: source validation, APK compilation, all 213 unit tests, CodeQL and advisory Android Lint passed. Debug APK 46,028,786 bytes (43.90 MiB); SHA-256 `0db1f0ce82823ebf143327bde2065ab3efa1e8c4fbd1a2199ddc79ead5dd21df`. Run #535 had two compile defects (the older Canvas patcher and OkHttp Dns SAM assumption); both are corrected in the current branch.
- **Scope:** fail-closed account-billing classification for Gemini, Mistral, Groq, Cerebras and Pollinations; secondary Gemini fallback no longer bypasses Free Only; research-preview DNS answers are pinned to the actual connection and each redirect is revalidated.
- **Behavioral note:** those API providers remain UNKNOWN and are blocked by Free Only until account-level free-tier verification exists. Local models and fresh zero-priced OpenRouter models remain eligible.
- **Acceptance:** Run #578 is verified by source archive inspection, 216 passing tests, CodeQL, Android Lint, uploaded artifacts and SHA-256 verification. Device acceptance remains separate.

### Review coverage and permissions
- CodeRabbit's completed PR #5 review covered 11 changed workflow, patcher and documentation files—not the Kotlin application source extracted from the ZIP. PR #4's full-review attempt failed after the documentation-only PR was closed.
- CodeRabbit's GitHub App permissions have not been verified as read-only. Do not enable Autofix or grant Contents: Read & write; pause further CodeRabbit reviews until the owner confirms the permission screen. Independent source review and CI scans continue.
- The independent review is a targeted first-pass audit, not a line-by-line certification of every source file. Findings and authoritative references are documented in [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).


---



## 2026-12-02 — Live verification and Build207 research workspace implementation

### Build205 — verified CI/APK result
- **Version:** NOUS 1.10.159 / versionCode 205.
- **Branch:** `feature/guest-agent-foundation`; commit built: `3dd77f74dd4a9c61a2d18eb1ff7dc8feab1c348c`.
- **Workflow:** [Run #422](https://github.com/rjmjr69/Nous/actions/runs/46962357840) — SUCCESS.
- **Tests:** 38 suites; 158 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,881,418 bytes (43.76 MiB); SHA-256 `8bc54cfd94a964d7f9d530dbb3db7c2aa0568dc2cc6b585b88ad79f8e95b5ac9`.
- **Artifacts:** debug APK ID `15648887369`; patched source ID `15649811417`; diagnostics ID `15648557719`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`.
- **Scope:** optional screen-lock-only App Lock and keyguard-gated screen-off behavior. The CI patch includes App Lock preference and regression tests.
- **Remaining acceptance:** phone-side restore through Android's document picker, phone lock/unlock with the setting enabled/disabled, app switching and guest expiry.

### Build206 — verified CI/APK result
- **Version:** NOUS 1.10.160 / versionCode 206.
- **Branch:** `feature/build206-capability-manager`; commit built: `6c5e91e13c1b8842f2fd10eac66eda17296368bb`.
- **Workflow:** [Run #423](https://github.com/rjmjr69/Nous/actions/runs/46962457381) — SUCCESS.
- **Tests:** 39 suites; 163 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,897,802 bytes (43.77 MiB); SHA-256 `57ec8499253a7f0237f490cef7d8c9057477e78bf47d5619687fdf6d1a81bee5`.
- **Artifacts:** debug APK ID `15647994438`; patched source ID `15649499035`; diagnostics ID `15650310165`.
- **Signing:** APK v2 certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, identical to Build205. This confirms development-signature continuity between those two APKs.
- **Scope limitation:** CapabilityManager is a typed catalog, deterministic gap analyzer and proposal model. It does not install modules, grant permissions, or execute arbitrary tools.
- **Remaining acceptance:** owner/device review of the new capability model and the Build205 App Lock behavior.

### Build207 — Research & Engineering Workspace (implementation in progress)
- **Branch:** `feature/build207-research-workspace`, created from the verified Build206 branch; Build205 and Build206 branches remain unchanged.
- **Target:** NOUS 1.10.161 / versionCode 207.
- Adds an owner-facing Research tab, bounded project/task/source-evidence records, explicit evidence review states, and a prompt handoff into chat.
- Persists project data locally in app-private SharedPreferences and adds that preference file to the existing encrypted System Backup/restore allowlist.
- The workspace warns users not to store passwords, API keys or private tokens; local workspace preferences are not encrypted by this feature.
- The workspace records evidence but does not claim to fetch, validate or independently verify source URLs. It does not execute generated code or activate add-ons.
- Existing `LocalCodeSandbox` was inspected: it supports constrained math, JSON formatting, hashing/encoding and statistics—not arbitrary Kotlin/Python execution. Existing task execution and capability registry remain separate and are not represented as an autonomous research runner.
- Patch script was locally syntax-checked and applied twice to a clean Build206 source snapshot; the second application made no duplicate UI, backup or version edits. This is patcher verification only; Gradle compilation, tests and APK production remain pending CI.


### Build207 first CI attempt — run #424 (diagnosis and correction)
- **Run:** [#424](https://github.com/rjmjr69/Nous/actions/runs/46983276163), commit `a1037b4990cc4b843bcf0a9a16042625ad3916ef`.
- **Compilation:** `assembleDebug` succeeded for NOUS 1.10.161 / versionCode 207.
- **APK produced:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; artifact ID `15660003698`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching Build205/206 development signing.
- **Tests:** 170 completed; 169 passed; 1 failed; 0 errors; 0 skipped. The six ResearchWorkspacePolicy tests passed. ResearchWorkspaceStoreTest failed at Robolectric test-class initialization, before its three test methods ran.
- **Exact cause:** Robolectric 4.14.1 supports through API 35, while the app manifest targetSdkVersion is 37: `Package targetSdkVersion=37 > maxSdkVersion=35`. This is a test-runner compatibility problem, not an Android compilation failure or a failing store assertion.
- **Correction:** remove Robolectric from this test and provide a small in-memory implementation of the SharedPreferences interface. This tests the JSON persistence contract without lowering the app target SDK, upgrading a test dependency, or introducing new dependencies.
- **Artifacts:** diagnostics ID `15658629370`; patched source ID `15659783714`; APK ID `15660003698`.
- **Status:** Build207 is not complete. APK exists, but the CI test gate failed. Corrected tests are committed separately and must pass in the next run before the APK is offered for phone installation.


### Build207 — CI, test suite and debug APK verified (run #425)
- **Version:** NOUS 1.10.161 / versionCode 207.
- **Branch:** feature/build207-research-workspace.
- **Commit built:** `1debccbbfe3fe7a0f177e87ce5b2b2f09efe59e9`.
- **Workflow:** [Run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793) — SUCCESS.
- **Build:** Android `assembleDebug` succeeded; unit-test task succeeded.
- **Tests:** 41 suites; 172 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`.
- **Artifacts:** debug APK ID `15661314113`; patched source ID `15661915608`; diagnostics ID `15662190447`; original source archive ID `15659814056`.
- **Signing:** APK v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205 and Build206, so the development signing identity is continuous.
- **Size comparison:** Build206 was 45,897,802 bytes; Build207 is +49,152 bytes (+48 KiB), with no new runtime dependency.
- **Correction history:** Run #424 had a test-only Robolectric initialization mismatch (API 35 maximum vs targetSdk 37). Run #425 replaced that test runner dependency with an in-memory SharedPreferences fake and passed all 172 tests. The app target SDK was not downgraded.
- **Remaining acceptance:** owner phone install and functional checks for Research navigation, create/save/reopen, source links, chat handoff, guest isolation and encrypted backup/restore. CI success is not phone testing.


## 2026-12-02 — Build208 Research Source Intelligence (implementation staged; CI pending)

- **Branch:** `feature/build208-research-source-intelligence`; parent: Build207 docs commit `698f305bcd7e2430eec8a7fc1ee23bec83c70f95`.
- **Target:** NOUS 1.10.162 / versionCode 208.
- **Implementation:** owner-triggered Fetch preview on saved Research evidence; reuse `WebSearchHelper.htmlToReadableText`; capture requested URL, final redirected URL, retrieval timestamp, bounded 1,800-character excerpt, excerpt SHA-256 and retrieval state.
- **Network controls:** no automatic/background retrieval; 8-second connect and 12-second read timeouts; at most four redirects; every redirect target is revalidated; block local/private/link-local/loopback/shared-address destinations, credentials and nonstandard ports; accept text-like content only; cap response at 1 MiB.
- **Evidence semantics:** retrieval is not fact verification. The source remains UNREVIEWED until the owner reviews it. Failed retrieval never upgrades evidence status.
- **Compatibility:** schema version 2 reads Build207 schema-version-1 records with NOT_FETCHED defaults; encrypted backup continues using the existing preference allowlist.
- **Tests added:** private/local fetch-target checks, Build207-to-Build208 persistence migration, and retrieval metadata round-trip coverage.
- **Local validation:** patcher Python syntax and two-pass idempotency passed on a clean Build207 source archive. Local Gradle could not download its distribution because `services.gradle.org` DNS/network was unavailable. No Android compile/test/APK claim is made before GitHub Actions.
- **Status:** source and CI pipeline staged; CI verification pending. No new runtime dependency was added.


## Build208 — CI, tests and debug APK independently verified (run #426)

- **Version:** NOUS 1.10.162 / versionCode 208.
- **Branch/source commit:** `feature/build208-research-source-intelligence`; source commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`.
- **Workflow:** [Run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735) — SUCCESS.
- **Build/test:** Gradle `assembleDebug` and `testDebugUnitTest` succeeded. JUnit XML independently totals 42 suites / 175 tests, 0 failures, 0 errors, 0 skipped.
- **APK:** 45,963,338 bytes (43.83 MiB); SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`.
- **Size:** Build207 was 45,946,954 bytes; Build208 is +16,384 bytes (+16 KiB). No new runtime dependency.
- **Artifacts:** APK ID `15665181032`; patched source ID `15664607925`; diagnostics/test reports ID `15664573010`; original source archive ID `15663219106`.
- **Signing:** APK v2 certificate SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match the Build205/206/207 development signing identity.
- **Device acceptance:** still pending. CI does not prove the Fetch preview UI/network flow on a physical phone. This is a debug APK, not release-signed.

## Build211 — backup provider-key restore verification (CI verified)

- **Version:** NOUS 1.10.165 / versionCode 211.
- **Branch/source:** `feature/build211-restore-keys-pin-autounlock`; source commit `254a570513198fe4f398044ac8b4e42185fd9b93`.
- **Workflow:** [Run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) — SUCCESS.
- **Tests:** 45 suites / 185 tests; zero failures, errors or skips.
- **APK:** 45,979,722 bytes (43.85 MiB); SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`.
- **Artifacts:** APK `15673432828`; diagnostics `15673432818`; patched source `15673574147`.
- **Scope:** encrypted provider-key persistence now commits synchronously and verifies decrypted read-back; restore checks the nonblank restored key map before credential success is reported.
- **Acceptance:** owner phone restore test pending. CI does not prove Android Keystore and document-picker behavior on device.

## Build212 — encrypted credential round-trip and linked-account durability (CI in progress)

- **Branch:** `feature/build212-credential-restore-roundtrip`; target NOUS 1.10.166 / versionCode 212.
- **Workflow:** [Run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722).
- **Scope:** synchronous encrypted linked-account persistence/read-back; independent linked-account verification after restore; Robolectric-backed encrypted backup credential round-trip and wrong-passphrase tests using synthetic credentials only.
- **Status:** workflow has applied the Build212 patch and is running Gradle build/unit tests. No Build212 APK is claimed until run #449 completes successfully and its artifact is verified.

## Build212 — encrypted credential restore hardening (CI verified)

- **Version:** NOUS 1.10.166 / versionCode 212.
- **Branch/source:** feature/build212-credential-restore-roundtrip; source commit `f7e70a8c39cd46c6929164e07ac4d55bac945cb1`.
- **Workflow:** [Run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS.
- **Tests:** 46 suites / 187 tests; 0 failures, 0 errors, 0 skipped. Both SystemBackupCredentialRoundTripTest cases passed.
- **APK:** 45,979,722 bytes (43.85 MiB); SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`.
- **Artifacts:** debug APK `15674259019`; diagnostics/test reports `15674986310`; patched source `15674139199`; original source archive `15675775412`.
- **Scope:** provider API-key persistence/read-back from Build211; linked-account encrypted persistence changed to synchronous commit and decrypt/read-back; restore verifies both API-key map and linked-account IDs; encrypted backup round-trip and wrong-passphrase tests use synthetic test credentials. Backup format and PBKDF2/AES-GCM parameters are unchanged.
- **Test harness correction:** use java.util.Base64 in backup export/import for standard unwrapped Base64, allowing crypto round-trip tests to run on the JVM without Robolectric's API 35 ceiling. NOUS target SDK remains unchanged.
- **Owner acceptance:** phone-side restore of a copied backup containing real configured keys/accounts is still pending. This build is a debug APK, not a release-signed APK.

## Build213 — owner-bound trusted tool runtime foundations (verified)

- Version: NOUS 1.10.167 / versionCode 213.
- Source branch: feature/build213-trusted-tool-runtime; tested SHA `5817f74951f0dda903dd913857fe62989e09de6d`.
- Workflow: run #457 SUCCESS — https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Tests: 47 suites / 190 tests; 0 failures, 0 errors, 0 skipped.
- APK: 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.
- Diagnostics artifact 15674618839; source archive artifact 15674264394.
- Device acceptance remains pending.
 

## Build214 — bounded OpenRouter chat tool loop (CI verified; phone acceptance pending)

- **Version:** NOUS 1.10.168 / versionCode 214.
- **Branch:** `feature/build214-openrouter-chat-tool-loop`.
- **Source commit:** `34b4a467557d01cfbbf7899687f0d537fc0ab2a6`.
- **Workflow:** [Run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- **Build/test:** Gradle `assembleDebug` and `testDebugUnitTest` succeeded.
- **Tests:** 48 suites / 194 tests; 0 failures, 0 errors, 0 skipped. JUnit XML was independently aggregated from the diagnostics artifact.
- **APK:** 45,996,106 bytes (43.87 MiB); SHA-256 `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **Artifacts:** debug APK `15685443730`; patched source `15686094455`; diagnostics/test reports `15685289122`.
- **Signing:** extracted APK v2 signer certificate and independently computed SHA-256 `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33` and SHA-1 `CF28333AF482908E5161C6B93B19D9A9079B2BC8`; both match Build205–213 development signing.
- **Fix:** Build214 run #462 exposed literal escaped newline sequences in the patcher's generated Kotlin import blocks. The patch script was corrected to emit real line breaks; run #463 then passed.
- **Scope:** assistant tool-call and tool-result transcript support; bounded two-round/four-call OpenRouter loop; exact route capability gating; app-owned read-only handlers; owner-session and guest checks; output bounds; visible progress; cancellation handling and provider metadata.
- **Limitations:** only two read-only web research tools are available. No email/SMS, file writes, purchases, destructive operations or device-control tools are enabled. CI does not replace physical-device acceptance.
- **Owner acceptance:** install on the Android phone and test a tool-capable OpenRouter model's read-only search/source-preview flow, visible activity, guest isolation, cancellation and ordinary chat fallback. This is a debug APK, not a production release.

### Build217 — verified integrated build
- Original Build217 branch preserved; its run #575 passed 220 tests but used the older Build216 patcher.
- Integration branch: `feature/build217-integrated-from-build216`.
- Run #579 passed Build214/215/216/217 source validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact uploads.

### Build218 — strict OpenRouter tool-batch handling
- Branch: feature/build218-strict-openrouter-tool-batches; target NOUS 1.10.172 / versionCode 218.
- Strict non-stream and streaming parsing rejects malformed or over-limit batches without partial execution; coordinator revalidates JSON-object arguments.
- Run #581 passed Build214–218 source validation and patch idempotency. CodeQL initialization is running; compile, tests and APK verification remain pending.


## Build219 — combined strict OpenRouter and notification expiry hardening (CI verified)

- Version: NOUS 1.10.173 / versionCode 219.
- Branch: `feature/build219-combined-openrouter-notification-hardening`; commit `6ef49505059be0f8c4c23467e53a4df6ce726d2f`.
- Workflow: [run #584](https://github.com/rjmjr69/Nous/actions/runs/47211205534) — SUCCESS.
- Tests: 52 suites / 239 tests; 0 failures, 0 errors, 0 skipped.
- APK: 46,028,786 bytes; SHA-256 `119175a9b81432912eebfcfad0da69e1c3fe9db7aa018ae70fa065856f01c1a1`; debug-signed.
- Strict OpenRouter tool-call batch parsing rejects malformed, duplicate, over-limit, non-contiguous and invalid JSON-object argument batches before any handler executes.
- Notification reply handles and pending approvals expire after 15 minutes; clock rollback fails closed, including at the reply-handle registry.
- Device acceptance remains pending.

## Build220 — restore prompt lifecycle and main navigation UX (in progress)

- Branch: `feature/build220-restore-navigation-ux`.
- Target: NOUS 1.10.174 / versionCode 220.
- Restore dialog is version-gated when a locked backup is discovered: first launch after install/update may prompt once; subsequent launches on the same version do not. Manual Restore from Settings remains available.
- Main bottom navigation is visible on Chat by default; it hides only while the keyboard is open, in guest mode, or when the owner explicitly enables chat-focus mode.
- Automated policy tests cover first install, update, same-version suppression, next update and no-backup behavior. CI/build and phone acceptance are pending.



## Build220 — restore prompt lifecycle and main navigation (CI/APK verified)

- **Version:** NOUS 1.10.174 / versionCode 220.
- **Branch/source commit:** `feature/build220-restore-navigation-ux`; workflow source SHA `3bacf2545cab317879c300915e0ff6bd6c9fc5c2`.
- **Workflow:** [Run #585](https://github.com/rjmjr69/Nous/actions/runs/47213132649) — SUCCESS.
- **Tests:** 52 suites / 245 tests; 0 failures, 0 errors, 0 skipped (JUnit HTML report independently inspected).
- **Checks:** source validators, APK compilation, CodeQL analysis, Android Lint and all artifact uploads succeeded.
- **Android Lint:** 157 advisory warnings; 0 fatal findings. Largest categories: UseKtx 105, IconLauncherShape 10, HardcodedText 8, GradleDependency 7.
- **APK:** 46,028,786 bytes (43.90 MiB), debug APK; SHA-256 `09dd06148013ef94e69e86d9274366766ab8bad3757a2e8becacb90f24193cff`.
- **Artifacts:** APK [15777946993](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15777946993); diagnostics/JUnit/Lint [15778896665](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15778896665); source [15779071591](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15779071591).
- **Scope:** restore prompt version gating, owner-invoked manual restore retained, Chat bottom navigation visible by default outside keyboard/guest/explicit focus mode.
- **Acceptance:** CI artifact independently inspected; physical phone testing still required for fresh install, update, repeated relaunch, manual restore and navigation. Debug APK; do not uninstall existing NOUS if Android reports a signature conflict.



## Build221 implementation status — 2026-12-03

**Branch:** `feature/build221-durable-task-checkpoints`  
**Target:** NOUS 1.10.175 / versionCode 221.  
**Status:** first implementation stage prepared; GitHub CI compilation and Android unit-test verification pending.

### Implemented in source patch

- Reuses the existing Tink AES-256-GCM / Android Keystore keyset via purpose-separated local-data encryption APIs in `SecureKeyVault`.
- Adds `AgentTaskCheckpointStore` with encrypted SharedPreferences persistence, a maximum of 20 tasks, a seven-day retention ceiling, a 128 KiB plaintext cap, bounded goal/summary/step metadata, expiry cleanup and deletion.
- Integrates optional `AgentTaskCheckpointRecorder` into `AgentTaskExecutor`; each state transition records the goal, status and IDs of verified steps only.
- On process-death recovery, all nonterminal states including approval-waiting work become `INTERRUPTED_NEEDS_REVIEW`. No task is automatically resumed.
- The checkpoint schema deliberately omits approval grants, owner-session identifiers, credentials, raw tool arguments and tool outputs.
- Adds deterministic tests for encrypted-at-rest representation (using a fake test cipher), restart review, approval invalidation, completed-task retention, expiry, input bounds and the 20-task cap.

### Verification still required

- GitHub Actions compilation, complete unit-test run, CodeQL, Android Lint, APK metadata and artifact upload.
- Device-level verification that Android Keystore/Tink encrypt/decrypt works across process death and app restart.
- Later phases must wire task-list/review UI and WorkManager scheduling; this patch does not yet create background scheduling or automatic resume.
- No foreground service or permanent process is introduced.

### Safety boundary

A checkpoint is a recovery note, not a permission token. Process death always invalidates live approval and requires owner review before any further action. External writes must be independently checked for idempotency before a user-approved retry.


## Build242 — Secure Full/Lite Optional Local Runtime (1.10.196 / 242)

- Branch: `feature/build242-secure-full-lite-local-runtime`
- Base: verified Build241.
- CI run #842 passed: Full 68 suites / 342 tests; Lite 68 suites / 342 tests; zero failures/errors/skips.
- CodeQL passed; advisory lint completed.
- Full debug APK: 46,176,618 bytes; SHA-256 `66d65f1b880e4c274647f7dec733b8767f111d7c4a0067425c6fe9f42ad86831`.
- Lite debug APK: 22,100,186 bytes; SHA-256 `f8c68062e3f798a64f9045afdbc443c20b93f6df4c8e21cd291d0f9332e04687`.
- Lite saves 24,076,432 bytes (52.1%) and excludes `liblitertlm_jni.so`; Full retains local runtime.
- Owner-phone install, offline inference, data-isolation and long-run thermal/memory checks remain outstanding. See `docs/NOUS_BUILD242_STATUS.md`.
- **Standalone bridge diagnostics workstream:** branch `feature/penpot-bridge-diagnostics`; plugin workflow #19 succeeded. Built and validated the new safe diagnostics panel, artifact `15955430541` (22,291 bytes). Pages deploy was skipped because the repository Pages site is not enabled/configured. No live Penpot connection acceptance yet.
- **Build266 workflow #1001 failed a custom validator because explicit session verification did not check MCP `CallToolResult.isError`. The patcher was corrected. Workflow #1002 has passed patchers/validators and Full/Lite APK compilation plus unit tests; CodeQL is running, with Lint/artifact upload pending.
## December 6, 2026 — Build270 verified; Build271 semantic loop guard started
- Build270 branch `feature/build270-agent-approval-timeout-recovery`, version 1.10.224 / code270, passed GitHub Actions run #1048 end-to-end.
- Full and Lite each passed 87 suites / 478 tests; zero failures, errors or skips. CodeQL passed and Android Lint completed with advisory findings.
- Full debug APK 48,889,001 bytes, SHA-256 `79e0f03c901f5fcc5f7053f6a2504c121ec10edce3f8b1739d186017c4e322f7`. Lite debug APK 26,075,119 bytes, SHA-256 `a3e395306c84028498940cce38c334045af0d9ed4b221d85c3afaeb2c85cc814`.
- All four Build270 artifact destinations and sizes were verified in Dropbox. Run: https://github.com/rjmjr69/Nous/actions/runs/47592434761.
- Build271 branch `feature/build271-semantic-tool-loop-guard`, target 1.10.225 / code271. Adds bounded semantic duplicate-call detection using canonicalized arguments and ephemeral SHA-256 fingerprints; regression tests cover same-batch and cross-round repeats. CI pending.
## December 6, 2026 — Build272 owner-controlled task inbox started
- Branch `feature/build272-owner-task-inbox`, target NOUS 1.10.226 / code272, based on verified Build270.
- Connects existing encrypted AgentJobStore and WorkManager wake worker to the Tasks screen. Adds owner-only queue, status, cancel/remove, and Review in chat.
- WorkManager remains a wake-only mechanism; no background model or tool execution is added.
- Adds two store lifecycle regression tests verifying ready-for-owner transitions do not increment execution attempts.
- CI validation and Full/Lite build pending.
## December 6, 2026 — Build271 verified; Build272 CI active
- Build271 1.10.225 / code271 passed run #1052: Full/Lite 480 tests each, zero failures/errors/skips; CodeQL passed; Lint completed; all four Dropbox artifacts verified.
- Build272 1.10.226 / code272: task inbox patcher and validator passed in run #1061; Full/Lite compile/tests pending.

