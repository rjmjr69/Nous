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

# December 5, 2026 — Build257 (staged; not a release)

- Upgrades the existing generic MCP connector using the official Kotlin SDK Streamable HTTP transport.
- Adds Context7 resolve-library/query-docs flow and Penpot overview-first read-only discovery.
- Marks external connector output as untrusted, pins Context7/Penpot endpoints and fails closed on MCP writes pending exact schema-bound approval.
- Raw Penpot `execute_code` is blocked. No GUI, OAuth onboarding, paid provider or release-signing changes.
- Target 1.10.211 / code 257. CI is pending manual dispatch; no APK success is claimed.

---

# December 5, 2026 — Build256 compatibility experiment (not a release)

- Corrected run #884 passed Android APK build/unit tests and CodeQL after removal of an unnecessary Ktor SSE artifact dependency. Android Lint and artifact uploads passed. Full debug APK 46.50 MiB; Lite debug APK 24.74 MiB. Debug artifacts only.
- Build256 remains an isolated compatibility experiment; Build257 is the generic-client architecture.

---

# December 5, 2026 — Build255 (in progress; not a release)

- Added source patch for encrypted persistent memory and conversation storage using existing Keystore/Tink; purpose-bound AEAD, verified legacy migration, corruption-preserving fail-closed behavior, owner/guest gating and portable passphrase backup re-encryption.
- CI patch application passed on run #873; the source validator failed due to a patcher stale-write bug affecting portable-memory backup. The patcher was corrected and run #878 is pending. Gradle/tests, CodeQL, lint and APK build are not yet verified. No production release or device acceptance.

---

# December 4, 2026 — CI/security infrastructure (not an app release)

- Added an isolated OpenSSF Scorecard workflow proposal on feature/build254-openssf-scorecard with SHA-pinned actions and job-scoped permissions. No Android runtime code, dependency, GUI, APK version or paid service changed. A Scorecard result is pending default-branch integration and execution.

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

### 2026-12-03 — Build214 verified; Build215 security and tool-loop work in progress

- Verified Build214 / NOUS 1.10.168 / versionCode 214 in GitHub Actions run #463: 48 suites, 194 tests, zero failures/errors/skips. Debug APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- Build215 targets NOUS 1.10.169 / versionCode 215 and is active on `feature/build215-tool-loop-coordinator`; run #526 was pending at the time of this entry.
- Added the testable OpenRouter read-only tool-loop coordinator, strict per-request advertised-tool enforcement, untrusted external-source labeling, exact responding-model pinning, and preservation of reasoning/reasoning_details (including encrypted data and signatures) across tool continuations.
- Tool-call budget exhaustion now retains function schemas and uses `tool_choice=none` for final synthesis. Aggregate output accounting reserves room for failure envelopes so the hard output limit cannot be exceeded by fallback messages.
- Hardened the Canvas WebView as offline-only with restrictive CSP, network blocking, no file/content access or external navigation; restricted social login WebView to HTTPS allowlisted hosts, Safe Browsing and no third-party cookies or JavaScript bridge.
- Removed redundant Android backup-rule exclusions for the Tink keyset while preserving the allowlist that keeps the keyset out of platform backups.
- Added advisory CodeQL analysis of the extracted/patched Kotlin source, weekly Dependabot GitHub Actions updates, and an Android Lint triage record. Gradle dependency automation remains deferred until manifests are tracked outside the ZIP.
- CodeRabbit's substantive Build214 review identified reasoning-transcript, final tool-schema, aggregate output-budget and documentation/encoding issues; the fixes are being carried into Build215.
- **Status:** Build215 is not yet CI verified; no APK or test success is claimed until the current workflow completes.

### 2026-12-02 — Build210 phone retest and Build211 correction in progress

- Owner confirmed Build210 upgrades successfully, but API keys still fail to import from System Backup The legacy PIN flow may require one manual first submission; subsequent correct entries auto-unlock, and the owner accepts this behavior.
- Build211 adds synchronous encrypted provider-key persistence, post-save decryption/read-back verification, and restore-path verification before credential success can be reported.
- PIN behavior is accepted as-is; no additional PIN changes are planned.
- Added regression tests for missing/changed/blank provider key entries. Build211 CI run #448 is pending; no APK or test success is claimed until it completes.



### 2026-12-02 — Verify Build205 and Build206 CI/APK outputs
- **Timestamp:** 2026-12-02; exact verification time is recorded by the current GitHub Actions run and this documentation commit.
- **Changed by:** ChatGPT AI project assistant (verification and documentation).
- **Requested/approved by:** NOUS project owner; explicitly authorized continued GitHub coding, research, CI and APK work.
- **Area:** CI, APK artifacts, signing continuity, capability foundation.
- **What changed:** Independently inspected Build205 run #422 and Build206 run #423 job steps, Gradle logs, JUnit XML reports, APK metadata, patched source and APK signing blocks. Confirmed 158 tests for Build205 and 163 tests for Build206, both with zero failures/errors/skips. Extracted both APKs and compared their APK v2 certificate SHA-256 fingerprints; they match.
- **Why:** Replace stale “pending” handoff entries with evidence-backed status and establish safe development APK upgrade continuity.
- **Files/components:** Build205/206 workflow artifacts, test reports, APKs, docs/NOUS_BUILD_HISTORY.md, docs/NOUS_MASTER_HANDOFF.md, docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md.
- **Verification:** Build205 APK 45,881,418 bytes, SHA-256 `8bc54cfd94a964d7f9d530dbb3db7c2aa0568dc2cc6b585b88ad79f8e95b5ac9`; Build206 APK 45,897,802 bytes, SHA-256 `57ec8499253a7f0237f490cef7d8c9057477e78bf47d5619687fdf6d1a81bee5`; both certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`.
- **Status:** CI, test, APK and signing comparison verified; phone/device acceptance remains pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46962357840; https://github.com/rjmjr69/Nous/actions/runs/46962457381.

### 2026-12-02 — Implement Build207 Research & Engineering Workspace foundation
- **Timestamp:** 2026-12-02; exact commit timestamp is authoritative.
- **Changed by:** ChatGPT AI project assistant (implementation and documentation).
- **Requested/approved by:** NOUS project owner; authorized direct GitHub development and requested continuous progress toward a completed APK.
- **Area:** Research workspace, project memory, local persistence, backup/restore, UI and CI.
- **What changed:** Added owner-facing Research navigation, local project/task/evidence records, validation and bounded normalization, evidence review states, chat handoff, and System Backup preference allowlist integration. Added policy and persistence regression tests. Created a dedicated Build207 feature branch from Build206.
- **Why:** Give NOUS a persistent place to organize research and engineering tasks without falsely claiming automated retrieval, arbitrary code execution or self-installing capabilities.
- **Files/components:** ci/patch_build207.py; ci/build207/ResearchWorkspace.kt; ci/build207/ResearchWorkspaceScreen.kt; ci/build207/ResearchWorkspacePolicyTest.kt; ci/build207/ResearchWorkspaceStoreTest.kt; .github/workflows/build.yml; docs/NOUS_RESEARCH_WORKSPACE_DESIGN.md and project continuity documents.
- **Verification:** Python patcher syntax check passed; patch applied twice to a clean Build206 source snapshot without duplicate changes; version metadata set to 1.10.161 / 207. Gradle compile, automated tests, APK production and device acceptance are pending the Build207 CI run.
- **Status:** Implementation committed to feature branch; CI pending.
- **References:** feature/build207-research-workspace; parent Build206 run #423.


### 2026-12-02 — Diagnose Build207 CI test-runner failure and remove Robolectric dependency from store test
- **Timestamp:** 2026-12-02; exact GitHub commit/run timestamps are authoritative.
- **Changed by:** ChatGPT AI project assistant (diagnosis, test correction and documentation).
- **Requested/approved by:** NOUS project owner; authorized direct GitHub development and CI troubleshooting.
- **Area:** Build207 persistence tests and CI reliability.
- **What changed:** Run #424 compiled the APK and ran 170 tests; 169 passed and the new ResearchWorkspaceStoreTest failed during Robolectric initialization because Robolectric 4.14.1 supports at most API 35 while the app target SDK is 37. Replaced the Robolectric application-context dependency with an in-memory SharedPreferences test double so the store serialization/load contract can be tested without changing targetSdk or adding/upgrading dependencies.
- **Why:** Fix the actual compatibility issue without weakening the Android target or masking a product-code failure.
- **Files/components:** ci/build207/ResearchWorkspaceStoreTest.kt; docs/NOUS_BUILD_HISTORY.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_RESEARCH_WORKSPACE_DESIGN.md.
- **Verification:** Android assembleDebug succeeded; APK 45,946,954 bytes, SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. Run #424 test gate failed only at Robolectric class initialization; the replacement test source passed a local Kotlin compile check. Full Android CI rerun is required.
- **Status:** Test correction committed; Build207 remains incomplete until next CI passes.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46983276163.


### 2026-12-02 — Build207 CI verification completed
- **Timestamp:** 2026-12-02; exact GitHub run/commit timestamps are authoritative.
- **Changed by:** ChatGPT AI project assistant (verification and documentation).
- **Requested/approved by:** NOUS project owner; authorized continuous GitHub development through a verified APK.
- **Area:** Research Workspace, Android build, persistence tests, APK artifact and project documentation.
- **What changed:** Corrected the Build207 persistence test to use an in-memory SharedPreferences fake rather than Robolectric 4.14.1, whose API 35 ceiling conflicted with targetSdk 37. Run #425 then completed successfully and uploaded the debug APK, patched source and diagnostics. Updated all project continuity documents with the verified result.
- **Why:** Preserve targetSdk 37 and validate persistence without changing production behavior or adding a dependency.
- **Files/components:** ci/build207/ResearchWorkspaceStoreTest.kt; docs/NOUS_BUILD_HISTORY.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md; docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md; docs/NOUS_RESEARCH_WORKSPACE_DESIGN.md; README.md; NOUS_PROJECT_BLUEPRINT.md.
- **Verification:** GitHub Actions run #425 passed; 41 suites / 172 tests, zero failures/errors/skips. APK 45,946,954 bytes, SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; signing SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`.
- **Status:** CI build, tests and APK artifact verified. Device acceptance pending.
- **References:** https://github.com/rjmjr69/Nous/actions/runs/46984617793.


### 2026-12-02 — Stage Build208 Research Source Intelligence
- **Area:** Research workspace, source retrieval, provenance, network safety and persistence migration.
- **What changed:** Added an explicit owner-triggered Fetch preview action. The capture stores requested and final URL, retrieval time, bounded excerpt, excerpt SHA-256 and retrieval state. Existing WebSearchHelper HTML extraction is reused; no new runtime dependency is introduced.
- **Safety:** No background polling; redirect limit of four; each redirect is revalidated; private/local/link-local/loopback/shared-address destinations, credentials and nonstandard ports are rejected; response body capped at 1 MiB; retrieval never marks evidence reviewed or verified.
- **Compatibility:** Schema v2 reads Build207 schema v1 with default NOT_FETCHED metadata. Existing encrypted System Backup preference allowlist remains the backup path.
- **Verification:** Patcher syntax and idempotency verified locally. Local Gradle could not download its distribution due unavailable DNS/network to services.gradle.org. GitHub Actions compile/tests/APK are pending; no Build208 APK is claimed.


### 2026-12-02 — Build208 CI and APK verified
- **Version/branch:** NOUS 1.10.162 / code 208; `feature/build208-research-source-intelligence`.
- **Workflow:** run #426 SUCCESS; Gradle build and test task succeeded.
- **Tests:** 42 suites, 175 tests, 0 failures, 0 errors, 0 skipped (independently summed from JUnit XML).
- **APK:** 45,963,338 bytes (43.83 MiB); SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`.
- **Signing:** v2 SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching prior debug builds.
- **Artifacts:** APK `15665181032`, source `15664607925`, diagnostics `15664573010`, original source `15663219106`.
- **Device status:** phone acceptance pending; debug build only.


### 2026-12-02 — Stage Build209 OpenRouter tool-calling protocol
- Added model-specific `supportsTools` metadata from OpenRouter's `supported_parameters` catalog, defaulting to false for stale/legacy cache entries.
- Added typed client function definitions and untrusted tool-call records; bounded to 8 calls and 16 KiB arguments.
- Added OpenRouter-only function schema request payloads, streamed delta accumulation, non-stream parsing, tool-only router success and structured event propagation.
- Router now refuses to route tool definitions to providers/models that do not advertise support; no automatic fallback silently drops a requested tool capability.
- No server-hosted tools, tool execution, or user-visible chat tool loop is enabled yet. This milestone is protocol-only; Build210 wires trusted app-side dispatch and approvals.
- CI run #427 is in progress; no Build209 build/test/APK success is claimed.

### 2026-12-03 — Verify Build211 and stage Build212 credential restore hardening

- **Build211 verification:** NOUS 1.10.165 / versionCode 211; GitHub Actions run #448 succeeded with 45 suites / 185 tests and zero failures/errors/skips. APK SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`; artifact 15673432828.
- **Build212 implementation:** add synchronous encrypted linked-account credential persistence and decrypt/read-back verification; independently verify linked-account IDs after restore; add encrypted System Backup credential round-trip and incorrect-passphrase regression tests using dummy credentials.
- **Branch:** `feature/build212-credential-restore-roundtrip`; CI run #451 is in progress. Device acceptance remains pending; CI success alone is not proof of phone-side API key restore.

### 2026-12-03 — Build212 encrypted credential restore hardening verified

- **Version:** NOUS 1.10.166 / versionCode 212.
- **Workflow:** [GitHub Actions run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS.
- **Tests:** 46 suites / 187 tests; zero failures, errors or skipped. New encrypted backup credential round-trip and wrong-passphrase tests passed.
- **Implementation:** synchronous encrypted linked-account writes, immediate decrypt/read-back comparison, independent post-restore linked-account ID verification, and JVM-only encrypted backup tests using synthetic credentials.
- **APK:** 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`; artifact 15674259019.
- **Status:** CI/APK verified; owner phone restore acceptance remains pending.

### 2026-12-03 — Stage Build213 owner-bound trusted tool runtime foundations

- **Target:** NOUS 1.10.167 / versionCode 213; branch feature/build213-trusted-tool-runtime.
- Added random opaque owner-session IDs to bind app-owned execution approvals to the authenticated session; IDs rotate on new session and clear on lock.
- Added strict function-schema generation from app-owned tool specs and a trusted runtime composition root for registry, approval manager, plan validator and executor.
- Registered only two read-only handlers: bounded public web search and safe text-only source preview. Both are withheld in guest mode and without an active owner session.
- **Important limitation:** provider tool-call protocol is still not connected to chat. No model-requested tool is executed in MainActivity yet. Build214 will add transcript/tool-result loop and UI progress/cancellation.
- CI run #455: https://github.com/rjmjr69/Nous/actions/runs/47012186423; validation pending.

### 2026-12-03 — Build213 trusted runtime foundations verified

- NOUS 1.10.167 / versionCode 213 passed GitHub Actions run #457.
- 47 suites / 190 tests; zero failures/errors/skips.
- Added opaque owner-session binding, strict app-owned function schemas, runtime composition and two fixed read-only research handlers, gated by owner session and guest status.
- APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.
- End-to-end OpenRouter chat execution remains next milestone; this build does not yet consume model-returned calls in MainActivity.


### 2026-12-03 — Build214 verified; repair patcher import generation

- **Version:** NOUS 1.10.168 / versionCode 214.
- **Workflow:** [run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — successful Android build and unit tests.
- **Tests:** 48 suites / 194 tests; zero failures, errors or skips.
- **APK:** 45,996,106 bytes; SHA-256 `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- **Signing:** signer certificate matches the established Build205–213 development certificate.
- **Defect fixed:** Build214 patcher inserted literal backslash-n sequences in Kotlin imports. Corrected the patcher's Python replacement strings and reran the complete CI pipeline successfully.
- **CodeRabbit:** reviewed the separate quality/security roadmap PR #4; no actionable comments; minimal merge risk. The roadmap was merged into the active development branch.
- **Status:** CI/APK verified; physical-device acceptance pending.
