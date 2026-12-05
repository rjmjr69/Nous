## December 5, 2026 — Penpot 2.20 compatibility incident research

- New primary-source review of Penpot issue #13458 (closed Dec 3, 2026; milestone 2.20.0) found that the Dec 1 hosted 2.20 rollout was rolled back after remote MCP sessions repeatedly disconnected. The report shows `initialize` and `tools/list` could succeed while session-bound operations failed with `No Penpot sessions are connected`.
- The issue's investigation identifies a likely plugin/server version skew: cached 2.19.5 plugin code could be paired with a 2.20 MCP server requiring connection metadata, and the reverse mismatch occurred after rollback. This is documented by the reporter as a likely cause, not conclusively proven by production logs. Do not state the root cause is confirmed merely because the issue is closed.
- Other failure conditions listed include Host/Origin allowlist rejection, missing initialization metadata, a 10-second initialization timeout, invalid connection-init schema, rejected session registration, and a newer connection displacing the previous one. The plugin may stop reconnecting after a policy close (1008).
- Design consequence: Build260 must not equate successful OAuth + MCP `initialize` + `tools/list` with a usable Penpot design session. It needs an explicit owner-selected session record, per-session state/last-seen/connection status, version/compatibility diagnostics where available, and clear recovery guidance. Do not expose `execute_code` as a health check. Keep all Penpot file operations read-only and allowlisted.
- Penpot's current help documentation confirms several tabs can connect independently; when multiple sessions exist, the client should explicitly select a session ID. If a tab is suspended, focus it and wait for reconnect; if unloaded/reloaded, reconnect and use its new session ID. Session IDs stay stable while navigating within a connected tab, but tab reload/unload can invalidate them.
- Build259 CI: runs #913/#914 failed at validator-only Python syntax checks; #915–#918 were superseded/cancelled. The validator syntax and Bearer-parameter cursor defects were corrected. Run #920 is the current attempt after the direct-call test correction; its result is pending and must be checked before claiming a successful Build259 build.
- Sources: https://github.com/penpot/penpot/issues/13458 ; https://help.penpot.app/mcp/ ; https://penpot.app/release-notes/2-20-harder-better-faster-stronger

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

# December 5, 2026 — Current parallel branch audit correction

**Repository:** `rjmjr69/Nous`  
**Branch count:** approximately 60 named branches returned by the current GitHub inventory; many are historical or experimental branches, not active release candidates.

## Current verified matrix

| Workstream | Branch/build | Current evidence | Disposition |
|---|---|---|---|
| Provider diagnostics | Build251 | Run #863 passed | Preserve |
| OpenRouter error-body parsing | Build252 | Run #864 passed | Preserve |
| Agent-job corruption guard | Build253 | Run #865 passed | Preserve |
| Supply-chain posture | Build254 | OpenSSF Scorecard CI-only proposal; no default-branch score | Keep isolated pending owner-approved integration |
| Owner memory/conversations | Build255 | Run #878 is the pending verification gate in the current handoff | Do not claim APK success yet |
| Penpot-specific MCP spike | Build256 | Run #882 failed on extra Ktor SSE artifact; corrected #884 passed build/tests and CodeQL, lint and artifact uploads passed; Full 46.50 MiB and Lite 24.74 MiB debug APKs | Compatibility experiment only |
| Generic MCP client | Build257 | Branch and patcher/validator staged; CI not dispatched | Preferred integration architecture |

## Parallel workstream grouping

- **Provider/Free Only reliability:** Builds209, 214–219, 237, 239, 244–245 and Builds251–253. Reuse the existing router, quota classification, diagnostics and error-redaction work; do not create another routing stack.
- **Backup, restore and privacy:** Builds210–212, 228, 230–233, 236 and Build255. Reuse existing encrypted workspace/backup/key primitives; Build255's persistent memory/conversation work remains separately gated.
- **Agent runtime and task recovery:** Builds213, 221–227, 231, 234–235. Reuse the durable job store, checkpoints, provenance and bounded tool runtime.
- **Packaging:** Build238 Full/Lite. Keep packaging separate from feature work.
- **Quality/security:** Build254 and `feature/quality-engineering-roadmap`. Scorecard is not an app feature and has no verified score until default-branch execution.
- **GUI/design research:** Build230 adaptive GUI and Penpot/AI Kit research. No production GUI changes were made by Builds256/257.

## Branch safety

- Build256 compares as heavily diverged from `main` (996 commits ahead / 76 behind at the last comparison). Do not merge or rebase it automatically.
- Build257 is based on Build255, not Build256, to avoid carrying a duplicate Penpot-specific client.
- Build257's branch workflow has a branch filter entry, but the default branch's workflow filter does not yet include Build257. Manual workflow dispatch is required.
- Preserve each branch's history. Do not force-push, merge to `main`, release-sign or claim device acceptance without the relevant approval/evidence.

## Detailed MCP research

See `NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`. It records the existing connector audit, official SDK protocol-version limitation, Penpot legacy compatibility path, read-only policy and Build257 test gates.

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

# NOUS Parallel Branch and Pull Request Audit — 2026-12-04

This inventory is a coordination aid. It does not merge, close, rebase, delete or force-push any branch.

## Current feature branches

| Track | Latest observed head | Latest relevant CI evidence | Coordination status |
|---|---|---|---|
| Build206 capability manager | `6c5e91e13c1b8842f2fd10eac66eda17296368bb` | Run #423 succeeded | Preserve as capability workstream; Build223 pipeline also applies the Build206 patch. |
| Build207 research workspace | `698f305bcd7e2430eec8a7fc1ee23bec83c70f95` | Latest commit is documentation-only; inspect branch status doc for its earlier build gate | Preserve; research UI and Build224 job history are separate concerns. |
| Build208 research source intelligence | `d1f61dbb0f52cdd27e0cc8c18c643437a316d250` | Latest commit is documentation-only; inspect branch status doc for its earlier build gate | Preserve; source provenance is relevant to future job audit trails. |
| Build209 OpenRouter tool calling | `c9a37c4e708f9e0df2bc90a4de8cf7d99f3cf732` | Latest commit is documentation-only; protocol patch is applied in Build223 CI | Preserve provider protocol foundation. |
| Build214 OpenRouter chat tool loop | `025360df7d4cec22e55b9bc1ea338426590c8727` | Run #467 succeeded | PR #5 remains open; no merge performed. |
| Build215 tool-loop coordinator | `b552222319dbdb3c0f01306df85812af3b1adbdf` | Run #568 succeeded | Preserve coordinator track. |
| Build216 free-only/security hardening | `dea581bff66f51fecdb369131a4361dac7ce9248` | Run #578 succeeded | Preserve; do not let security hardening block feature delivery. |
| Build217 integrated hardening | `63e75f217b3a736468074f7c9fff3e33d32ea74c` | Run #582 succeeded | Contains later notification approval hardening; preserve as integration reference. |
| Build210 backup/restore reliability | `8f28741b43092d06ec0a73a10cb7ec50fad84d49` | Latest commit is documentation-only | Preserve restore track; Build223 workflow replays its patch sequence. |
| Build212 credential restore round-trip | `73cb6cab373944a1125c8fe2dbac5f43edbca192` | Latest commit is documentation-only | Preserve; Build223 workflow replays its patch sequence. |
| Build223 Agent Task Center | `3aacac03e1a8d9355533424e367bbaeb2f124818` (docs); tested source `b1618fd375d8eb8cff8b4805959ac00f2bab827a` | Run #594 succeeded; 258 tests passed | Verified source snapshot; later status-doc commit only; artifacts archived in Dropbox. |
| Build224 durable jobs | `36c308b0a5976e7a3e95152e333c933c5582b759` (branch head at Build225 fork); tested source `9d8fa21882b1c108d31f38c358adc556c46a6c14` | Run #597 succeeded; 268 tests passed; CodeQL and Android Lint completed; APK SHA recorded in status doc | CI-verified source snapshot; phone acceptance pending. |
| Build225 job-store integrity | `2af1f9f393d1d52be3c74f43257466f8c444c250` (tested source/workflow head) | Run #601 SUCCESS; 268 tests; CodeQL and Android Lint completed; APK SHA in status doc; artifacts archived in Dropbox | CI-verified source snapshot; phone acceptance pending. |
| Quality engineering | `fceaaef2ebbb9b1cf78a1fcfb4388b14d015bfda` | Documentation-only update | Release-only provenance/SBOM research recorded; implementation waits for signed release candidate. |

## Open pull requests

- **PR #5 — Build214 bounded OpenRouter read-only tool loop.** Open, based on Build213. Build223's workflow applies the Build214 patch and later tool-loop hardening, but this PR remains a separate review object. Preserve it for review/history; do not merge or close it automatically.
- **PR #3 — CodeRabbit integration probe.** Documentation-only test PR, explicitly says do not merge.
- **PR #1 — Initial repository documentation/workflow.** Draft PR; historical base and Build178 compiler issue documented. Do not merge into the current build line.

## Coordination rules

1. Never run two chats or workers against the same branch head simultaneously.
2. One active writer per feature branch; parallel work uses separate branches.
3. Before cherry-picking or merging, compare base/head, inspect patch order, replay source patchers from the exact archive, run validators, then CI.
4. Do not merge a stale branch simply because its historical CI passed.
5. The Build223/224 CI chain is the current integrated build line; isolated feature branches remain review and research tracks until explicitly reconciled.
6. Do not close PRs or delete branches without owner approval.
7. Treat documentation-only commits after a tested source head as distinct from the code snapshot that produced an APK.
8. Build226 is planned as a separate OpenRouter endpoint-aware routing branch after Build225 passes all CI gates.


## December 4, 2026 — active branch audit update

| Branch | Base | Scope | Current evidence | Merge state |
|---|---|---|---|---|
| `feature/build236-integrated-security-backup-capability` | Build231 | Integrated security, capability planning and transactional restore | Run #791 in progress; #783 exposed a Robolectric targetSdk mismatch, now pinned to API 35 | Isolated; not merged |
| `feature/build237-openrouter-universal-provider` | Build235 | OpenRouter model/endpoint catalog, free-only provider ordering and BYOK owner confirmation | Run #774 passed 301 tests / 63 suites before BYOK gate; updated gate still requires CI verification | Isolated; not merged |
| `feature/build238-optional-local-runtime` | Build237 | Full/Lite flavor split and LiteRT-LM dependency isolation | Run #793 in progress; #781 exposed a source comment extraction issue, now corrected | Isolated; not merged |

The GUI mockup workstream remains separate and unchanged. Enforce one writer per branch, compare exact base/head SHAs, replay patch order on a fresh verified source archive, and never merge based on CI alone.


## Build236 latest verification — December 4, 2026

`feature/build236-integrated-security-backup-capability` implementation head `d2c767325fe088899b16ff78930a4d83c5ef2a83` passed run #804: 61 suites / 313 tests / zero failures/errors/skips; CodeQL and advisory lint passed; APK/source/diagnostics uploaded. Debug only; physical acceptance pending. This is a CI milestone, not merge authorization.


## December 4, 2026 — latest branch audit

| Build | Branch | Latest code head | CI evidence | Current state |
|---|---|---|---|---|
| 236 | `feature/build236-integrated-security-backup-capability` | `d2c767325fe088899b16ff78930a4d83c5ef2a83` | #804 passed: 61 suites / 313 tests; CodeQL and advisory lint passed | CI-verified; physical restore/Keystore tests pending |
| 237 | `feature/build237-openrouter-universal-provider` | `91f38bb9fdd36eb2cfbbb71324b0fa951b6c15f9` | #808 passed: 64 suites / 306 tests; CodeQL and advisory lint passed | BYOK attestation expires after 15 minutes; workspace state still requires owner restriction/attestation |
| 238 | `feature/build238-optional-local-runtime` | `2b8045d534cdb2c80f0e6a8d4f3a1a3822e5ed18` | #806 passed: Full and Lite each 64 suites / 305 tests; Lite 24,076,432 bytes smaller. #816 revalidates latest BYOK and artifact upload fixes | New full CI in progress; APK artifact upload must be confirmed |
| 239 | `feature/build239-openrouter-quota-intelligence` | `e92953b494ef8de95c9028eff7daffdab0cc2f09` | #814 in progress | New quota manager, 20 RPM guard, account-vs-provider 429 and SSE error handling |

The GUI concept review is documentation-only. Preserve one writer per branch, do not merge, and do not overwrite any parallel branch.


## December 4, 2026 — Build238 passed; Build239 in progress

| Build | Branch | Latest implementation | CI | State |
|---|---|---|---|---|
| 236 | `feature/build236-integrated-security-backup-capability` | `d2c767325fe088899b16ff78930a4d83c5ef2a83` | #804 passed: 61 suites / 313 tests; CodeQL and advisory lint passed | Physical restore/Keystore acceptance pending |
| 237 | `feature/build237-openrouter-universal-provider` | `91f38bb9fdd36eb2cfbbb71324b0fa951b6c15f9` | #808 passed: 64 suites / 306 tests; CodeQL and advisory lint passed | BYOK owner attestation expires in 15 minutes; workspace state remains owner-verified |
| 238 | `feature/build238-optional-local-runtime` | `2457b87035ddaf6332f182e1df2cf7931c5db033` | #816 passed: Full/Lite 64 suites / 307 tests each; CodeQL/lint passed; APKs uploaded | Device acceptance pending |
| 239 | `feature/build239-openrouter-quota-intelligence` | `0250bab139e0b6dc651090bb9a140fb38fd93709` | #827 in progress; patcher/validator passed | Android build/test pending |

No branches are merged. GUI remains documentation-only; see `docs/NOUS_GUI_CONCEPT_REVIEW_2026-12-04.md`.


## December 5, 2026 — Build248–255 branch matrix

| Workstream | Branch | CI evidence | Current state |
|---|---|---|---|
| Build248 | `feature/build248-openrouter-account-quota-router-guard` | Run #859 passed | Debug APKs uploaded; device acceptance pending |
| Build249 | `feature/build249-tool-loop-incomplete-stream-guard` | Run #857 passed | Debug APKs uploaded; device acceptance pending |
| Build250 | `feature/build250-provider-response-health-telemetry` | Run #862 passed | Full CI passed; debug APKs uploaded; device acceptance pending |
| Build251 | `feature/build251-provider-diagnostic-secret-redaction` | Run #863 passed | Full/Lite debug APKs uploaded; device acceptance pending |
| Build252 | `feature/build252-openrouter-error-body-parser` | Run #864 passed | Full/Lite debug APKs uploaded; device acceptance pending |
| Build253 | `feature/build253-agent-job-store-corruption-guard` | Run #865 passed | Full/Lite debug APKs uploaded; device acceptance pending |
| Build254 security | `feature/build254-openssf-scorecard` | No default-branch run by design | CI-only Scorecard workflow; requires owner-approved merge to produce a score |
| Build255 | `feature/build255-encrypted-owner-memory-conversations` | Run #873 validator failed due patcher stale-write bug; corrected patcher pending run #878 | Gradle/tests, CodeQL, lint and APK artifact pending |

Branches remain independent. No merge to main, production GUI changes or release signing performed.
