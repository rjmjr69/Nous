
## Build235 verified milestone — December 4

Build235 run #753 completed full CI: Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed; Android build/unit tests passed (59 suites / 288 tests, zero failures/errors); CodeQL and Android Lint passed. Debug APK 46,110,706 bytes; SHA-256 c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; not release-signed or device-tested. Legacy test fixtures now explicitly declare FREE; production missing-cost UNKNOWN default remains fail-closed.


## Parallel development refresh — December 4, 2026

- **Build233 portable Research Workspace v4:** full CI passed run #747; 56 suites / 289 tests, zero failures/errors; CodeQL and Android Lint passed. APK size 46,094,322 bytes; SHA-256 2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; device acceptance pending.
- **Build231 portable workspace:** full CI passed run #716; 58 suites / 290 tests; CodeQL and Android Lint passed. Debug APK/source/diagnostics verified in Dropbox.
- **Build235 capability-aware task planning:** run #751 is in Android compilation/unit tests; CodeQL and Lint pending. No full pass yet.
- **Build226 OpenRouter routing:** full CI passed run #739; artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; artifacts verified in Dropbox.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build230 adaptive GUI:** research/mockup branch only; MagicPath now has five concept directions, including Owner-Led Adaptation. No production UI code was changed.
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 45/50 used (5 remaining). Reset dates and Firecrawl trial cancellation reminder are in the canonical main handoff.
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate the independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Parallel CI update — December 4

- **Build231 portable workspace backup:** full CI passed in run #716 (58 suites / 290 tests, zero failures/errors; CodeQL and Android Lint passed). Debug APK 46,110,706 bytes, SHA-256 8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f. APK/source/diagnostics archived in verified Dropbox paths under /NOUS/Builds/. Device tests remain pending.
- **Build233 portable workspace backup follow-on:** run #747 has passed patchers, validator, Android compilation and unit tests; CodeQL is running and Android Lint/artifact verification remain pending. The timestamped-envelope comparison defect from run #745 was fixed by comparing normalized snapshot records.
- **Build235 capability-aware task planning:** latest run #751 is active after enabling Build235/Build231 branch CI triggers on main. It is progressing through the cumulative patch chain. No Build235 pass is claimed.
- **Build226 OpenRouter routing:** full CI passed run #739; debug artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; debug artifacts verified in Dropbox.
- Debug builds are not release-signed or device-tested. Do not merge branches solely because their CI passes.

## Build234 run #741 — FULL CI PASSED

- Build206 capability integration patcher passed.
- Build234 Capability Explorer patcher and validator passed.
- Android compilation and all unit tests passed.
- CodeQL passed.
- Android Lint completed successfully (advisory findings remain subject to baseline review).
- Debug APK generated: 46,127,090 bytes.
- APK SHA-256: `01c8aa0a6751769c71882e454f11cfdf55930f3bf3fc6dd5e18ab12dd08df367`.
- APK, patched source and diagnostics are uploaded to Dropbox and verified:
  - `/NOUS/Builds/APK/Build234-debug-APK-run741.zip`
  - `/NOUS/Builds/Source/Build234-patched-source-run741.zip`
  - `/NOUS/Builds/Diagnostics/Build234-diagnostics-run741.zip`
- This is a CI-generated debug APK, not release-signed and not yet device-tested.

---


## Build234 run #741 — build milestone
Android build and unit tests passed. CodeQL, Android Lint and artifact packaging/upload remain pending. No full CI pass yet.

---


## Build234 run #741 build milestone
Patchers, validator, Android compilation and unit tests passed. CodeQL, Android Lint and artifact checks remain pending; no full CI pass yet.

---

## Build234 run #741 — in progress
- Corrected validator passed after separating policy tests from catalog integration tests.
- Build206 capability registry integration and Build234 UI patcher passed.
- Android build/unit tests are running; run ID `47275160963`.
- Await CodeQL, Android Lint and artifact verification; no full pass/APK claim yet.

---

## Build234 CI update — run #738
- Build206 registry integration and Build234 UI patchers succeeded.
- Validator failed because it searched for the unknown-cost regression in `CapabilityExplorerPolicyTest.kt` rather than `CapabilityCatalogIntegrationTest.kt`.
- Corrected validator to read the catalog integration suite separately in commit `1ed15b760d61fb2e1a2f8c1fa37ca84a76a6556c`. Fresh CI pending.
- No compile/tests/CodeQL/Lint/APK result from run #738.

---

## Research tool balance snapshot — December 4
- Firecrawl: 783/1,000 remaining; historical endpoint usage today is 250 scrape + 79 search credits; no per-job attribution. Four honest feedback submissions were attempted, but refunds were not individually confirmed. Avoid unnecessary Firecrawl scraping until the next period.
- Scite: 145/250 used, 105 remaining, pay-as-you-go 0.
- MagicPath: 38/50 used, 12 remaining.

---

## Build234 CI correction — December 4
- Run #670 failed at Build227 patch application because the integrated Build206 registry/catalog patch was applied too early and changed the exact AgentToolRegistry patch context.
- Restored original Build206 staging patcher order; moved catalog integration to a separate Build234 patcher after Build229.
- Cost classification now fails closed: UNKNOWN is the AgentToolSpec default, PAID/UNKNOWN map to NEEDS_OWNER_DECISION, and existing public web research tools explicitly declare FREE_TIER_LIMITED.
- Build234 retry is not yet verified; await a new CI run before claiming source/compile/test success.

---

## Build234 continuation — Capability Explorer

- Branch `feature/build234-capability-explorer`, target 1.10.188 / code 234, based on CI-verified Build229.
- Integrated Build206 capability catalog patcher and catalog integration tests are carried forward; this corrects the older Build229 source chain that had the analyzer but not the registry catalog integration.
- New read-only owner-only Capability Explorer is placed inside existing Explore screen to avoid another bottom-navigation item.
- Displays registered capability state, risk, cost, required connections and permissions. Guest/locked sessions receive no inventory.
- Research shortcut only creates a chat draft for NEEDS_MODULE, NEEDS_IMPLEMENTATION, ALTERNATIVE_AVAILABLE and TEMPORARILY_UNAVAILABLE states. It explicitly forbids installation, activation, permission grants, paid calls and execution. Owner must review/send the draft.
- No add-on install/update or permission UI. Add-on Studio admission and isolated execution remain separate work.
- Files: `docs/NOUS_BUILD234_CAPABILITY_EXPLORER_DESIGN.md`, `docs/NOUS_BUILD234_STATUS.md`, `BUILD234_CHANGELOG.md`, `BUILD234_TEST_REPORT.md`.
- CI run #670 / ID 47272576757 is in progress. No compile/test/CodeQL/Lint/APK pass is claimed until completion.

---

# NOUS current engineering handoff — 2026-12-03

## Latest verified CI build — Build219

- **Version:** NOUS 1.10.173 / versionCode 219.
- **Branch:** `feature/build219-combined-openrouter-notification-hardening`; source commit `6ef49505059be0f8c4c23467e53a4df6ce726d2f`.
- **Workflow:** [Run #584](https://github.com/rjmjr69/Nous/actions/runs/47211205534) — SUCCESS.
- **Tests:** 52 suites / 239 tests; zero failures, errors or skips (JUnit XML aggregated from diagnostics artifact).
- **Checks:** source patch validators, idempotency checks, CodeQL workflow, Android Lint, APK build and artifact uploads succeeded.
- **APK:** 46,028,786 bytes (43.90 MiB), debug APK.
- **APK SHA-256:** `119175a9b81432912eebfcfad0da69e1c3fe9db7aa018ae70fa065856f01c1a1`.
- **Artifacts:** APK [15777691947](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15777691947) · diagnostics/JUnit [15778875297](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778875297) · patched source [15778880309](https://github.com/rjmjr69/Nous/actions/runs/47211205534/artifacts/15778880309).
- **Scope:** strict OpenRouter tool-batch rejection and 15-minute owner-approved notification reply expiry, including clock-rollback-safe handle invalidation.
- **Device acceptance:** not yet confirmed. Debug signing; do not uninstall existing NOUS if Android reports a signature conflict.

## Active development — Build220

- **Branch:** `feature/build220-restore-navigation-ux`.
- **Target:** NOUS 1.10.174 / versionCode 220.
- **Scope:** show a discovered locked-backup prompt only once per installed version (first launch after install/update), retain manual Restore access in Settings, and keep the primary bottom navigation visible on Chat unless keyboard or explicit chat-focus mode is active.
- **CI:** branch trigger and Build220 patch/validator are being wired; source patch validation and tests are pending.
- **Owner-reported defect:** Build210/Build219 startup restore/import screen reappears after ordinary app relaunch. Root cause candidate is the unconditional `initialLockedVaultJson != null` dialog initialization combined with locked backup discovery when provider keys remain empty. Build220 version-gates the prompt and persists the version handled.
- **Navigation finding:** current source suppresses bottom navigation on Chat via `selectedTab != "Chat"`; Build220 removes that suppression.

# NOUS current engineering handoff — 2026-12-03

## Latest verified build

- **Latest verified APK:** NOUS 1.10.171 / Build217, versionCode 217.
- **Workflow:** [Build217 integrated run #579](https://github.com/rjmjr69/Nous/actions/runs/47176128966) — success.
- **Tests:** 222 passed; zero failures or skips.
- **Checks:** Build214/215/216/217 patch validation and idempotency, APK compilation, CodeQL, advisory Android Lint and all artifact uploads passed.
- **Lint:** 0 fatal findings, 156 warnings (same warning baseline as Build216 #578).
- **APK:** 46,028,786 bytes (43.90 MiB), debug-signed, not release-signed.
- **SHA-256:** `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.
- **Artifacts:** [Build217 debug APK](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15759678766) · [diagnostics and JUnit reports](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761036534) · [patched source archive](https://github.com/rjmjr69/Nous/actions/runs/47176128966/artifacts/15761401276).
- **Device acceptance:** not yet confirmed. The APK is a debug build and may not upgrade an existing installation if its signing certificate differs. Do not uninstall existing NOUS data to resolve a signature conflict; report it first.

## Preserved branches and safe integration

- **Build215:** `feature/build215-tool-loop-coordinator`, head `b552222319dbdb3c0f01306df85812af3b1adbdf`. Run #568 passed 213 tests, CodeQL, Android Lint and artifact upload.
- **Build216:** `feature/build216-free-only-security-hardening`, head `dea581bff66f51fecdb369131a4361dac7ce9248`. Run #578 passed 216 tests and the explicit IPv6 security regression suite.
- **Original Build217:** `feature/build217-notification-owner-session-hardening`, head `653496d1a959b25da1b5bc35b7e36248839933b3`. Preserved unchanged; its run #575 passed 220 tests but used the older Build216 patcher.
- **Integrated Build217:** `feature/build217-integrated-from-build216`, current head `75fae3b64ad89850c108bc072a9842a43f258540`. It was created from Build216 and selectively carries Build217 notification/heartbeat hardening. Run #579 is the authoritative integrated APK.
- Build215 and Build216 contain identical Build215 coordinator, patcher and validator files; no cherry-pick was necessary. Their workflow files differ only in branch-trigger coverage.
- Build215/216 remain divergent (merge base `5e360a729f262bf54174c48be76e1a36a707f2c2`). Build217 is also divergent; do not merge either original Build217 or Build215 wholesale into the integration line.

## Build215 — OpenRouter tool-loop coordinator

- App-owned read-only tool allowlist, owner/guest/session rechecks, untrusted-source labeling, reasoning transcript preservation, exact model pinning, bounded calls/results and cancellation.
- Run #568 passed 213 unit tests, CodeQL, Android Lint and artifact upload.

## Build216 — Free Only and DNS/IPv6 hardening

- Unknown API account billing is UNKNOWN and blocked by Free Only; no static model-name assumption can silently enable billable Gemini/Mistral/Groq/Cerebras/Pollinations routes.
- Source previews resolve once per redirect hop, reject private and special-purpose addresses, disable proxies and pass the validated address set directly to OkHttp.
- Explicit IPv6 regression coverage rejects `2001:2::/48`, `2001:20::/28` and `2620:4f:8000::/48`; public IPv6 literals are normalized before pinning.
- Run #578 passed 216 tests, CodeQL, Android Lint and artifact upload. APK SHA-256: `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.

## Build217 — notification and owner-session privacy

- Bounded, expiring, one-shot notification reply handles; removal/disconnect cleanup; exact active owner-session recheck at the final PendingIntent send boundary; 24-hour pending approval expiry.
- Scheduled heartbeat skips before reading owner rules or notification previews while locked/guest.
- Run #579 passed 222 tests, CodeQL, Android Lint and artifact upload. This integrated candidate retains the Build216 IPv6 controls.

## Build218 — strict OpenRouter tool-batch handling (active)

- Branch: feature/build218-strict-openrouter-tool-batches.
- Target: NOUS 1.10.172 / versionCode 218.
- CI: run #581; all Build214–218 source validators and patch-idempotency checks passed. CodeQL initialization is running; APK compilation and tests are next.
- The parser rejects malformed, duplicated, over-limit, non-contiguous, wrong-type or non-JSON-object tool-call batches as a whole. It no longer truncates arrays, skips malformed entries, clamps stream indexes or silently drops oversized calls.
- The coordinator independently rejects invalid JSON arguments before any handler runs. Full unit tests and artifact verification remain pending.

## Independent quality and security controls

- **CodeRabbit coverage is limited:** PR #5's completed review selected 11 changed workflow, patcher and documentation files; it did not inspect the Kotlin source extracted from the versioned ZIP. PR #4's final review attempt failed because the documentation-only PR was already closed. No full-repository CodeRabbit review has been completed.
- **CodeRabbit permissions are not verified as read-only.** Its GitHub App can post PR review comments/statuses, and its standard integration documentation requests write permissions. Do not enable Autofix or grant Contents: Read & write. Pause further CodeRabbit reviews until the owner confirms the installed permission screen. Independent read-only source review and CI scanning continue meanwhile.
- CodeRabbit's two major OpenRouter findings (reasoning-details transcript preservation and retaining tool schemas after the call budget) plus the aggregate-output budget issue are addressed in the Build215 coordinator patch and regression tests; Build215 run #568 passed.
- Build214's Android Lint baseline had 3 fatal backup-rule findings and 158 warnings. Build216 run #578 now reports zero fatal findings and 156 warnings; Build215 removed redundant Tink keyset exclusions without adding the keyset to backups and hardened the JavaScript-enabled WebViews. See [Android Lint triage](NOUS_ANDROID_LINT_TRIAGE.md).
- Build215 run #568, Build216 run #578 and integrated Build217 run #579 completed CodeQL analysis against the extracted and patched Kotlin/Android source. The code-scanning alert count is not available through the downloaded artifacts; do not interpret scan success as zero alerts.
- The independent source audit found account-billing uncertainty and a DNS-rebinding/TOCTOU gap; Build216 now fails closed on unknown billing and pins validated DNS answers to the actual connection. IPv6 special-purpose exclusions are tested. Remaining findings are tracked in [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md).
- Full plan: [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) · [Security Review Checklist](NOUS_SECURITY_REVIEW_CHECKLIST.md) · [PR template](../.github/pull_request_template.md).

## Owner assistance

No phone-side action is required for the current CI work. The one unresolved account-security check is CodeRabbit: when convenient, open https://github.com/settings/installations, select CodeRabbit, and send a screenshot of its permission list before any further review is run. If Contents is Read & write, uninstall it for a strict no-write policy. This does not block Build215/216 development. Ask for phone-side installation and acceptance only after a successful APK is verified. Never ask the owner to expose API keys, signing secrets or private session tokens in chat.
---

## Build210 device acceptance update — 2026-12-02

Owner installed Build210 and confirmed the upgrade worked. Two failures remain: provider API keys did not import during System Backup restore, and the correct PIN still required a manual Unlock button press. These are confirmed device defects, despite Build210's passing CI tests.

Build211 branch: `feature/build211-restore-keys-pin-autounlock`.
- Encrypted provider key saves now use synchronous persistence and immediate decrypt/read-back validation.
- Restore flow independently reloads the encrypted vault and checks that all restored nonblank credentials are present before claiming credential success.
- Added tests for exact key-map match, missing/changed credentials and blank values.
- PIN behavior is accepted as-is: one manual first unlock on legacy installations, then automatic unlock on subsequent correct entries. No further PIN work planned.
- CI run #448: https://github.com/rjmjr69/Nous/actions/runs/47008308834 — validation pending at handoff update.

Important: first unlock of a legacy installation with no saved PIN-length metadata can still require manual submission; after a successful verification, subsequent entries should auto-submit. If that does not occur on Build211, inspect Compose field event handling separately.

Next after Build211 CI: finish device-feedback fixes, then continue OpenRouter trusted tool execution wiring and persistent agent jobs. Keep owner permissions, guest isolation, paid-route restrictions and independent verification intact.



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


## Immediate Build207 next steps
1. Complete CI integration on `feature/build207-research-workspace`; run the full Gradle compile and unit-test suite.
2. If CI fails, inspect the failing job/log and correct only the Build207 branch; rerun until successful.
3. Inspect JUnit XML, APK metadata, source archive and APK v2 signing certificate; compare with Build205/206 certificate fingerprint.
4. Update Build207 history/changelog/handoff with exact run, test count, APK size, SHA-256 and artifact IDs.
5. Ask the owner only for the required phone-side install and Research/App Lock/backup acceptance tests.
6. Continue the next safe roadmap work while device acceptance is pending; do not merge or overwrite the Build205/206 branches.

**Current repository branch:** `feature/build207-research-workspace`. **Parent:** Build206 commit `6c5e91e13c1b8842f2fd10eac66eda17296368bb`. Build207 CI has not yet run at the time of this handoff update.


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


## Immediate action after run #424

The Build207 debug APK exists, but it must not be offered as a verified install because the CI test gate failed. The failure was precisely identified as Robolectric 4.14.1's SDK 35 ceiling versus app targetSdk 37. The new StoreTest uses an in-memory SharedPreferences fake and avoids Robolectric entirely. Run #425 must confirm all 172 expected tests pass, then re-check APK metadata/signature and update this handoff again. No owner action is needed for this test fix.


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


## Next required owner action

Install the Build207 debug APK from the run #425 artifact and perform the phone acceptance checklist: (1) Research tab visible in owner mode and unavailable in guest mode; (2) create a project, task and source, close/reopen NOUS and confirm persistence; (3) open a saved source and use Continue in chat; (4) export encrypted System Backup and verify research records are restored; (5) verify Build205 App Lock still ignores document-picker/app-switch transitions and only responds to the configured phone-lock behavior. The development certificate matches Build205/206, so Build207 should install as an in-place update over those debug builds.

Do not call Build207 release-ready: this is a debug APK, and no phone test or release-signing step has occurred.


## 2026-12-02 — Current handoff superseding earlier Build207-only status

**Current branch:** `feature/build208-research-source-intelligence`. Build207 remains the last CI-verified APK: NOUS 1.10.161, run #425, 172 tests, APK SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. Owner phone acceptance remains pending.

**Build208 target:** NOUS 1.10.162 / code 208. The new Research evidence action fetches a bounded preview only when the owner taps Fetch preview. It stores requested/final URL, retrieval timestamp, excerpt, excerpt SHA-256 and retrieval state. It uses manual redirects with per-hop private/local destination checks, caps response bytes at 1 MiB and preserves the distinction between retrieval and owner review. Existing Build207 JSON records migrate with empty retrieval metadata. No new runtime dependency or background service is introduced.

**Validation:** patcher syntax and two-pass idempotency passed locally against a clean Build207 source archive. The local Gradle wrapper could not fetch Gradle 9.3.1 because `services.gradle.org` DNS/network resolution failed. Therefore Build208 has not yet been compiled, unit-tested or packaged. The new GitHub Actions branch trigger and patch step are included; CI is the next authoritative validation gate.

**New ChatGPT benchmark research:** OpenAI's December 2 Dots announcement highlights persistent responsibilities, proactive monitoring, task activity visibility, connected apps, multiple access channels and delegation. These are product-design references only. The owner's current ChatGPT Free plan is not listed among Dots eligible plans; NOUS remains free-first and must not depend on Dots or paid cloud infrastructure. See `NOUS_CHATGPT_DOTS_RESEARCH.md`.

**Next engineering actions:** inspect Build208 workflow, run CI, inspect failing logs rather than guessing, fix only the Build208 branch, then verify JUnit XML, APK hash/size/signature and source archive. Continue OpenRouter, Gmail/Drive and Android capability tracks in parallel. Do not merge or overwrite Build205/206 branches. Device installation/acceptance remains an owner-only step.


### Build208 live CI status — 2026-12-02

Workflow [run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), triggered by source/CI commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`, has successfully applied the Build208 patch, recognized NOUS 1.10.162 / code 208 and completed Java/Gradle setup. At the time of this note, `assembleDebug` / unit tests are still running; no result or APK is claimed yet. Later commits on this branch are documentation-only and do not alter the source built by run #426.

A further source audit for the Dots benchmark found that NOUS already has WorkManager 2.12.0 and an opt-in `NousHeartbeatWorker`, but the heartbeat only queues approval drafts. The agent task state machine and approval grants are process-local. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`; this informs a later Build209 durable job store/activity center rather than duplicating the existing scheduler.


## Build208 final CI handoff — run #426

**Verified:** NOUS 1.10.162 / versionCode 208, [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735), source commit `d9130fc1489a1326aaa7ac3b0740b4507ac442f3`. Gradle build and unit tests succeeded. JUnit XML independently totals **42 suites / 175 tests / 0 failures / 0 errors / 0 skipped**.

**APK:** 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. APK v2 certificate SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`. Both match Build205/206/207. Build208 is +16 KiB versus Build207 and introduces no runtime dependency.

**Artifacts:** APK `15665181032`; patched source `15664607925`; diagnostics/JUnit reports `15664573010`; source archive `15663219106`.

**Device acceptance remains outstanding:** install as an in-place debug update; create a source record; tap Fetch preview; confirm title/excerpt/final URL/retrieval time/excerpt hash; confirm status remains UNREVIEWED; test offline/failure behavior; restart and verify persistence; test backup/restore. This remains a debug build, not release-signed.

**Next engineering milestone:** Build209 Persistent Agent Job Center. Reuse WorkManager 2.12.0 and the existing opt-in heartbeat. Audit confirms the heartbeat queues drafts only; AgentTaskStateMachine is in-memory and approval grants are process-local. Add durable job state/event history, checkpointed bounded steps, fresh approvals after restart, and an activity center. See `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.


## Build209 active handoff — OpenRouter tool-call protocol

**Branch:** `feature/build209-openrouter-tool-calling`; source commit `61f0190f9e717f917ef83a5d8877372a2e8e0847`; target NOUS 1.10.163 / code 209. GitHub Actions run #427 has started; compile/test/APK result is pending.

Build209 adds provider tool definitions (empty by default), a structured ProviderToolCall representation, bounded parsing of OpenRouter non-stream and SSE tool calls, stream-router propagation including tool-only responses, and model capability detection from fresh `supported_parameters`. Only client-defined function tools are supported; definitions are routed only to OpenRouter models whose catalog advertises tool support. Calls are sequential (`parallel_tool_calls=false`), max 8 per response, max 16 KiB arguments. Non-stream tool requests fail explicitly. No server-hosted OpenRouter tools are enabled, no tools are executed by the app yet, and no UI currently passes tool definitions. This is protocol groundwork, not a claim that NOUS can execute tools end-to-end.

Build209 tests cover message tool-call parsing, SSE delta accumulation, function-schema validation/uniqueness, function-tool payload shape and catalog capability detection. Expected +5 tests over Build208 (175 → 180) if all pass; CI is authoritative.

**Next:** Build210 wires the app-owned typed registry and a constrained read-only tool loop into chat, with proper tool-result message roles, owner-session/guest isolation and approvals for writes. Build211 then persists jobs and adds the activity center using existing WorkManager. See `NOUS_OPENROUTER_TOOL_CALLING_DESIGN.md` and `NOUS_PERSISTENT_AGENT_JOBS_RESEARCH.md`.

## Current handoff — 2026-12-03

### Build211 verified
- NOUS 1.10.165 / versionCode 211; branch `feature/build211-restore-keys-pin-autounlock`.
- GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) succeeded.
- 45 suites / 185 tests; zero failures, errors or skipped tests.
- APK: 45,979,722 bytes; SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`; artifact 15673432828.
- Download delivered to owner. The API-key restore behavior still requires real-device confirmation. PIN first-unlock behavior is accepted; do not revisit absent a regression.

### Build212 CI/APK verification completed successfully; owner phone restore acceptance remains pending.nch: `feature/build212-credential-restore-roundtrip`; target NOUS 1.10.166 / versionCode 212.
- Adds durable encrypted linked-account credential writes, post-restore linked-account read-back verification, and Robolectric encrypted backup round-trip/wrong-passphrase tests with dummy keys only.
- CI run #451: https://github.com/rjmjr69/Nous/actions/runs/47011134722.

### Next engineering priorities
1. Complete and inspect Build212 CI and its new tests; download and hash the APK only after success.
2. Owner phone retest: restore a copy of a backup containing API keys; verify provider IDs/keys appear without exposing key values. Keep original backup and keys safe.
3. Continue OpenRouter trusted tool execution: wire advertised client tools to the app-owned AgentToolRegistry/AgentTaskExecutor, preserve guest isolation and owner session binding, enforce paid-route/Free Only policy, and require approval for consequential writes.
4. Continue durable Agent Job Center using WorkManager and bounded local JSON state; approval grants remain process-local and must be renewed after restart.

## Current handoff — 2026-12-03 (Build212 verified)

### Latest verified APK
- **NOUS 1.10.166 / Build212 / versionCode 212**.
- Branch: feature/build212-credential-restore-roundtrip.
- Workflow [run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722) — SUCCESS; source SHA f7e70a8c39cd46c6929164e07ac4d55bac945cb1.
- Tests: 46 suites / 187 tests; zero failures, errors or skipped.
- APK: 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`.
- APK artifact 15674259019; diagnostics 15674986310; patched source 15674139199.
- Download: [NOUS Build212 APK](https://github.com/rjmjr69/Nous/actions/runs/47011134722/artifacts/15674259019).

### What Build212 changes
- Provider API-key encrypted storage remains synchronous and read-back verified from Build211.
- Linked-account credentials now use synchronous encrypted persistence and immediate decrypt/read-back verification.
- Restore independently verifies provider API-key values and linked-account IDs before credential success can be reported.
- Added two cryptographic backup regression tests using synthetic test credentials only: successful credential round-trip and incorrect-passphrase rejection.

### Required owner phone test
Install Build212 as an upgrade. Use a COPY of the existing encrypted System Backup, select the API keys/linked accounts category, restore with its passphrase, and check that the configured providers/accounts appear. Do not delete the old backup or manually expose/copy API key values. Report the exact success or error text; a screenshot of the restore result is useful, but must not show any secrets.

### Next engineering priorities
1. Await and record owner device acceptance of Build212 backup restore.
2. Implement Build213 owner-session ID binding and app-owned trusted read-only tool runtime; follow docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md.
3. Implement the OpenRouter tool-call transcript loop only after the app-owned tool registry, owner session binding, guest gate and bounded result handling are tested.
4. Continue durable Agent Job Center with WorkManager and bounded local state. Approval grants remain process-local and require fresh owner approval after restart.

## Build213 active engineering handoff — 2026-12-03

- Branch: feature/build213-trusted-tool-runtime; target NOUS 1.10.167 / versionCode 213.
- Current CI run #455: https://github.com/rjmjr69/Nous/actions/runs/47012186423.
- Adds random opaque owner-session IDs bound to the current authenticated session and cleared on lock; strict app-owned function-schema generation; runtime composition of registry, approval manager, plan validator and executor; two read-only tools (bounded public search and safe source preview).
- The runtime is instantiated by MainActivity but is not yet connected to the OpenRouter chat tool-call loop. No model-requested tool is executed in chat yet.
- Build214 is planned for the bounded transcript/tool-result loop, visible progress and cancellation. External writes remain disabled until exact-action owner approval UI is implemented.

### Build213 CI retry update — 2026-12-03

- Run #455 failed one new schema test because the test expected required argument insertion order; production schema intentionally sorts keys. The test now expects deterministic alphabetical order.
- Run #456 was cancelled by CI concurrency while the follow-up workflow file change triggered the newer run.
- Run #457 is currently running: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Build212 remains the latest verified APK. Do not install the failed-run Build213 APK artifact.

### Build214 design

The bounded OpenRouter chat tool-call loop is specified in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`. Key requirements: backward-compatible ChatMessage transcript roles; proper assistant tool_calls/tool result serialization; exact route supportsTools gating; max two rounds/four calls; strict JSON/size limits; owner-session and guest rechecks immediately before each execution; trusted registry/plan executor; independent provenance-aware result verification; cancellation and visible progress. If no eligible tool-capable model exists, ordinary provider routing must still work. No external writes.

### Build213 final verified result — 2026-12-03

- NOUS 1.10.167 / versionCode 213; CI run #457 SUCCESS: https://github.com/rjmjr69/Nous/actions/runs/47014268348.
- Tested source SHA: `5817f74951f0dda903dd913857fe62989e09de6d`.
- 47 suites / 190 tests; 0 failures/errors/skips.
- APK artifact 15675078572; size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`.
- Verified APK download available as NOUS-Build213.apk in the current conversation.
- Device acceptance remains pending for the Build212 backup restore and Build213 owner/guest read-only tool controls.

### Build214 current implementation

Branch: `feature/build214-openrouter-chat-tool-loop`. The patch now adds assistant tool-call/tool result transcript serialization, bounded recent-history handling, app-owned read-only call execution via the plan validator/executor, owner-session/guest rechecks, capability preflight and a bounded two-round/four-call chat loop. Run #458 is the first validation attempt; later queued commits tighten four-call parser limits, duplicate IDs and aggregate result size. Do not call Build214 complete until the final queued run passes and its APK is verified.

### Build214 compile correction

Build214 run #458 failed at Kotlin compile because the new transcript/runtime symbols were not imported in MainActivity and NousAgentToolRuntime. The missing imports are now included in the patcher. Additional queued corrections enforce a four-call parser cap, unique per-turn call IDs, aggregate result-output bounds and OpenRouter-only routing after a tool transcript has begun. Latest queued CI run #462: https://github.com/rjmjr69/Nous/actions/runs/47015760111. Build213 remains latest verified APK.


## Current handoff — 2026-12-03 (Build214 CI verified)

### Latest verified APK
- **NOUS 1.10.168 / Build214 / versionCode 214**.
- Branch: `feature/build214-openrouter-chat-tool-loop`.
- Workflow [run #463](https://github.com/rjmjr69/Nous/actions/runs/47036046238) — SUCCESS.
- Tests: 48 suites / 194 tests; zero failures, errors or skipped.
- APK size: 45,996,106 bytes (43.87 MiB).
- APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- APK artifact: `15685443730`; diagnostics `15685289122`; patched source `15686094455`.
- APK signing certificate SHA-256: `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`, matching Build205–213.
- Download: [NOUS Build214 APK](https://github.com/rjmjr69/Nous/actions/runs/47036046238/artifacts/15685443730).

### Build214 feature boundary
The chat loop now connects OpenRouter client tool calls to NOUS's app-owned runtime. It is limited to two read-only research tools, bounded tool rounds/calls/output, owner-session/guest checks, capability metadata, progress/cancellation and structured transcript messages. It does not enable email, messaging, file writes, purchases, destructive actions or Android device control.

### Required owner phone acceptance
Install the Build214 debug APK as an upgrade and test:
1. OpenRouter model with client tool support: ask a question requiring a public search, then inspect source-preview behavior.
2. Confirm visible progress and actual provider/model attribution.
3. Switch to guest mode and confirm tools are unavailable.
4. Cancel a tool request and confirm it does not resume.
5. Select a model without tool support and confirm normal chat still works.
6. Confirm Free Only / paid-provider settings were not changed.

Do not expose API keys or other secrets in screenshots or messages. Keep the existing backup intact.

### Next engineering priorities — proceed while phone acceptance is pending
1. Add a generated-source sanity check for patcher output and verify patch idempotency on clean source snapshots.
2. Add Android Lint in advisory mode, capture the report, then triage existing warnings before making new high-confidence findings blocking.
3. Prepare CodeQL for actual extracted Kotlin/Java source; do not claim ZIP metadata scanning is source analysis.
4. Add dependency inventory/SBOM and vulnerability scanning after manifests/lockfiles are discoverable to the CI tools.
5. Continue the durable Agent Job Center design/implementation using existing WorkManager and the owner-approved execution model.
6. Evaluate either SonarQube or Qodana first; do not install both or incur recurring costs without explicit owner approval.

## Build221 — planned assistant availability foundation

- The owner approved implementing a reliable, low-battery assistant availability experience.
- Existing WorkManager heartbeat is opt-in and disabled by default; it supports 15–720 minute intervals, skips when the owner session is inactive, and queues approval drafts rather than executing external actions.
- Build221 will focus on durable task resumption, status transparency, event-driven triggers, and narrowly scoped foreground execution only for genuinely long-running owner-started tasks. No permanent always-on foreground service or network polling.
- See [Build221 Assistant Availability](NOUS_BUILD221_ASSISTANT_AVAILABILITY.md).


## Latest verified CI build — Build220 (2026-12-03)

- **Version:** NOUS 1.10.174 / versionCode 220.
- **Branch:** `feature/build220-restore-navigation-ux`; workflow built source SHA `3bacf2545cab317879c300915e0ff6bd6c9fc5c2`.
- **Workflow:** [Run #585](https://github.com/rjmjr69/Nous/actions/runs/47213132649) — SUCCESS.
- **Tests:** 52 suites / 245 tests; 0 failures, 0 errors, 0 skipped.
- **CodeQL:** analysis completed successfully. Do not infer zero alerts from workflow success.
- **Android Lint:** 157 advisory warnings, zero fatal findings.
- **APK:** 46,028,786 bytes (43.90 MiB); SHA-256 `09dd06148013ef94e69e86d9274366766ab8bad3757a2e8becacb90f24193cff`; debug-signed.
- **Artifacts:** APK [15777946993](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15777946993) · diagnostics/JUnit/Lint [15778896665](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15778896665) · source [15779071591](https://github.com/rjmjr69/Nous/actions/runs/47213132649/artifacts/15779071591).
- **Phone acceptance:** pending. Specifically test restore prompt once on first install/update, no repeat on ordinary relaunch, manual Restore from Settings, and visible Chat navigation. If Android reports a signature conflict, do not uninstall the existing app.
- **Next engineering phase:** Build221 assistant availability and durable task resumption, documented in `NOUS_BUILD221_ASSISTANT_AVAILABILITY.md`. This will preserve safe progress but never persist reusable owner approvals or keep a permanent background service alive.


## Current development branch — Build221

- Branch: `feature/build221-durable-task-checkpoints`, based on verified Build220.
- Target: 1.10.175 / versionCode 221.
- First-stage implementation adds Tink/Android-Keystore-encrypted task checkpoints and records verified step IDs at executor state transitions.
- Process restart converts all active/approval states to `INTERRUPTED_NEEDS_REVIEW`; no auto-resume, no persisted approvals, credentials, owner-session IDs, arguments or tool outputs.
- Patch and static/idempotency validator are integrated into CI; build/test/CodeQL/Lint/APK results are pending.
- Local patch application and validator passed twice against the exact Build220 source archive. Local Gradle execution could not run because this environment cannot resolve `services.gradle.org`; GitHub Actions is the authoritative build/test check.
- Phone acceptance and WorkManager/UI integration remain later steps. Do not call Build221 installable until its artifact is independently inspected.


# Authoritative development handoff — 2026-12-04

This section supersedes earlier historical checkpoints above. Preserve the older sections as build history; use this section for the current working state.

## Latest verified build — Build224

- **Version:** NOUS 1.10.178 / versionCode 224.
- **Branch:** `feature/build224-durable-agent-jobs`; tested source head `9d8fa21882b1c108d31f38c358adc556c46a6c14`.
- **Workflow:** [Run #597](https://github.com/rjmjr69/Nous/actions/runs/47254632197) — SUCCESS.
- **Tests:** 268 passed, zero failures, zero errors, zero skipped.
- **Checks:** CodeQL and Android Lint completed; Lint reported 159 advisory warnings. Workflow success is not proof of zero CodeQL alerts.
- **APK:** 46,077,938 bytes (43.94 MiB); SHA-256 `1cba18e941e986e4d6d91b7fd5b1cb79008b62d43ab33459660817120dcd1d0b`.
- **Artifacts:** APK [15803234150](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803234150) · diagnostics [15803373953](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803373953) · patched source [15802064304](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15802064304).
- **Phone acceptance:** still pending. This is a debug APK. Do not uninstall an existing install if Android reports a signature conflict.

## Active follow-on — Build225 job-store integrity

- **Branch:** `feature/build225-agent-job-store-integrity`.
- **Target:** NOUS 1.10.179 / versionCode 225.
- **Defect:** Build224's bounded store silently retained only the newest 20 jobs, which could discard a still-queued or active job.
- **Test-first evidence:** run #598 ([workflow](https://github.com/rjmjr69/Nous/actions/runs/47257129697)) failed exactly the new regression test: 268 tests completed, one failure, `capacityLimitRejectsOverflowWithoutEvictingExistingJobs`. This confirmed the bug.
- **Correction:** Build225 now rejects overflow before writing, preserves all existing records and retains explicit terminal-job deletion. The Build225 patcher and validator passed; the Build224 test asset was restored and the changed test is kept under `ci/build225`.
- **Current CI:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) — SUCCESS. 268 tests passed; CodeQL and Android Lint completed (159 advisory warnings). APK SHA-256: `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`. APK, patched source and diagnostics uploads completed to the three Build225 paths in Dropbox. See [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md) for exact artifact IDs, paths and verification.
- Runs #599 and #600 were cancelled by subsequent commits; they are not failed builds.

## Research and next engineering priority — Build226

- Full research memo: [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).
- Key security direction: authorization is derived only from owner intent; app content and tool output remain untrusted; read access is not disclosure permission; host-observed effects determine completion; generated add-ons use the same host admission boundary as downloaded add-ons.
- **OpenRouter is the next major feature track.** Build224 already contains a model catalog, usage ledger, tool-call parser/coordinator and actual-provider/model diagnostics. The remaining gap is endpoint-level routing: current Free Only classifies model-level prices and does not send provider-level allowlists or price ceilings. Build226 should use authenticated `/models/user` when available, inspect per-model endpoints, allow only verified zero-priced endpoint tags, send `provider.only`, `allow_fallbacks: false`, `require_parameters: true` and zero `max_price` ceilings in Free Only, and fail closed when pricing is unknown.
- Preserve the separate Build206 capability manager, Build207/208 research workspace/source intelligence, Build209/214/215 OpenRouter protocol/tool-loop, Build210/212 backup/restore, and Build216/217 security-hardening branches. Do not merge or overwrite without branch reconciliation.
- Build225 is now CI-verified; create Build226 from the verified Build225 line. Research Workspace encryption migration and capability-aware task-intake integration remain independent follow-on tracks.

## Research-tool status and reminder

- Firecrawl and Scite are available and have been exercised on primary documentation and research papers. Current Firecrawl balance: 1,026 credits against a 1,000-credit plan allocation.
- Scite reports 238 of 250 trial uses remaining, pay-as-you-go disabled and estimated cost $0; its trial status resets 11 December 2026.
- Superpowers development skills are available and test-first/verification practices are being applied.
- Context7 still reports as not installed in the current connected-tool registry, despite the installation attempt; do not claim it was tested. Firecrawl developer documentation search is being used for current API references.
- Firecrawl cancellation reminder is scheduled for **9 December 2026, 9:00 a.m. Eastern**, ahead of the seven-day deadline.

## Operating requirements

- One active writer per branch. Parallel work uses separate branches.
- Keep source commits and documentation-only commits clearly distinguished; a CI result proves only the exact source head tested.
- Never claim a build, merge, Dropbox upload or device acceptance unless independently confirmed.
- Workers may wake and update job state; they do not approve actions or act as owner.
- Paid provider usage requires explicit owner authorization. Free Only must be enforced at provider-endpoint level, not only by model labels.

## Build227 continuation — December 4, 2026

- New independent branch: feature/build227-action-provenance-envelope, based on verified Build225 rather than unfinished Build226.
- Target: NOUS 1.10.181 / versionCode 227.
- Feature: host-generated Action Provenance and Authorization Envelope, verified-output provenance ledger, exact approval binding, owner/guest/paid-use policy checks and task-finally cleanup.
- 31 targeted local regression tests passed; patch SHA-256 is 788847483acd4bf8c81890976a02ba4db867c6b8710c75f9033f523a7edaff3d; zero-fuzz apply, idempotency and static validator passed.
- Full Android CI has not yet been confirmed. Build227 is not yet CI-verified or phone-tested.
- Known limitations: no new external-write handler or approval screen; provenance covers selected verified tool outputs only; exact-value matching does not detect every paraphrase; this is not an OS-enforced executable add-on sandbox.
- Required next: trigger/inspect full CI, fix compile/test issues, archive APK/source/diagnostics to Dropbox, then build a host-owned approval review UI and broaden provenance coverage.
- Mandatory persistent research protocol: docs/NOUS_RESEARCH_STANDARDS.md. Research report: docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_SECURITY_2026-12-03.md.


## Persistent research standard and December 4 findings

Every future chat must read the canonical project-wide research standard: https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_STANDARDS.md. New primary research on mobile agent permission over-granting, accessibility-layer injection, screen-perception attacks, ADB shell injection and trajectory verification is documented at https://github.com/rjmjr69/Nous/blob/main/docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md. The report includes source limitations and community/field evidence.


## Build229 continuation

Branch feature/build229-intent-observation-boundary was created from the CI-verified Build227 source. Target 1.10.183 / code 229. It is design-only; no runtime source changes or APK are claimed. First audit the actual Build227 source for task-intake/plan lifecycle, provenance ledger, action envelope and command/shell entry points. Then write failing tests before implementation. Scope: immutable host-owned task intent, untrusted observation provenance, exact action binding and production no-shell static guard. See docs/NOUS_BUILD229_INTENT_OBSERVATION_BOUNDARY_DESIGN.md and BUILD229_TEST_PLAN.md. Read the canonical research standard and report on main before code work.


Security architecture references on the canonical main branch: docs/NOUS_ADDON_SECURITY_MODEL.md, docs/NOUS_AGENT_EXECUTION_DESIGN.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md. These include the December 4 requirements for untrusted observations, immutable task intent, permission necessity, no model-facing shell and trajectory verification.

## Build229 trusted intent continuation — December 4, 2026

- Branch: feature/build229-intent-observation-boundary.
- Target: NOUS 1.10.183 / versionCode 229; baseline verified Build227.
- Host-created intent lock binds original user request, host task ID and owner session. Goal drift is blocked before tool execution.
- Latest user turn is carried through the OpenRouter chat tool loop into the trusted runtime.
- Observation ledger stores source metadata, hashes and parent lineage only; external sources default to untrusted; model summaries cannot upgrade trust.
- Run #639 failed compile due missing observation ledger property and escaped newline. Patcher corrected at 4be88ec80b7252f6d22fdc74451a468852c90ae3. Run #653 pending.
- No CI/device verification claim until all gates pass.
- Mandatory research protocol: docs/NOUS_RESEARCH_STANDARDS.md.


## Current continuation handoff — December 4, 2026 (supersedes earlier pending notes)

### Verified status at handoff
- **Build229** — NOUS 1.10.183 / versionCode 229; branch `feature/build229-intent-observation-boundary`; GitHub Actions run **#653 / 47269269886** passed the source validators, Kotlin/Android build, unit-test task, CodeQL, Android Lint and artifact uploads. APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`; APK is approximately 44 MiB. Artifact IDs: APK `15810718164`, diagnostics `15810552033`, Build229 source `15810437118`, source archive `15810351404`. Not device-tested, release-signed or released.
- **Build206** — capability manager branch `feature/build206-capability-manager`; run #643 / 47268823609 passed compile and unit-test task. Capability-gap analyzer exists; task-intake and route-resolution integration remains a priority.
- **Build227** — action provenance branch; run #613 / 47264298421 passed CI. APK SHA-256 `b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb`. Device acceptance pending.
- **Build228** — encrypted research workspace; run #623 / 47265440759 passed CI. Dropbox archive was separately verified for APK, diagnostics and source archive. Device migration/recovery tests and portable encrypted export/import remain.
- **Build226** — OpenRouter endpoint-aware Free Only routing; branch `feature/build226-openrouter-endpoint-routing`. The gzip recovery test and direct patch apply now pass. Run #652 exposed a Kotlin unresolved import for `OpenRouterEndpointCatalog`; patcher and validator now explicitly insert/check the import. **Run #656 / 47270541970 is in progress** against patcher commit `d404541f62b6078ccc0cc9568d69f36cec573707`. Do not report success until all gates pass.

### Build229 feature boundary
Build229 binds planner execution to the original user-authored request, host task ID and owner session; blocks goal drift before tool execution; carries the latest user-authored turn through the OpenRouter tool loop; records metadata-only observation lineage; defaults external observations to untrusted; and prevents model summaries from upgrading trust. It is not a complete permission broker, Add-on Studio sandbox or device acceptance result.

### Parallel engineering priorities
1. **Build226:** monitor run #656. If compile passes, review unit tests, CodeQL, lint, version/hash and artifacts. If it fails, inspect the first Kotlin error and repair only this branch.
2. **Build230:** permission-necessity enforcement and capability provenance. All permission grants must be justified by the exact action; read access cannot imply upload/share/write.
3. **Build231:** action trajectory and outcome verification; no task can be marked complete from a model assertion alone.
4. **Build232:** multi-turn task drift, UI observation, prompt injection and screen-perception regressions.
5. **Build233:** portable encrypted export/import for Build228 research workspace, including wrong passphrase, corruption, key loss, interrupted export and restore tests.
6. **Build206 follow-up:** wire the existing capability gap analyzer into task intake, provider/tool routing and capability acquisition proposals without granting privileges.
7. **OpenRouter:** preserve model catalog, endpoint catalog, exact model/provider diagnostics, zero-priced endpoint verification, disabled provider fallback, usage ledger and explicit paid-use authorization.
8. **Device acceptance:** run on physical Android only after APK identity/hash and test report are checked. Do not equate CI with phone testing.

### GUI direction — design-only, not production implementation
Owner wants a sleek minimalist interface with contextual controls/shortcuts that appear when useful, and owner-controlled adaptation of layout, theme and accent. NOUS may use an activity/status glyph to show actual system state (working, considering, waiting, needs clarification, completed, paused, error). An optional smile/frown skin must not imply that NOUS has feelings or has inferred the owner's mood. Heartbeat-like animation may represent NOUS activity; actual biometric data requires separate explicit opt-in and must never be an authorization signal.

Editable mockup file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production
Current board: https://www.tldraw.com/f/iuJ0h96lWgEJYv-dF1_t3
Research report: `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`
Current Figma screens: Chat Home, Task Center and Research Workspace. The next concept iteration should show contextual shortcut reveal, the NOUS state glyph, owner mood/theme controls, and undo/reset. No production GUI code has been committed for this idea. Keep GUI exploration independent from OpenRouter/security code and do not let it block the active builds.

### Research tools used in this session
Firecrawl: two focused adaptive-interface searches (4 credits total). Scite: mobile adaptive UI, user control/personalization, and affective computing/emotion-detection searches. Results and limitations are documented in the adaptive GUI research report. Search metadata/abstract excerpts are not treated as full-paper review. Continue reading primary papers, official Android Compose/accessibility docs, upstream source and community failure reports under `docs/NOUS_RESEARCH_STANDARDS.md`.

### Owner constraints and safety
- Free-first, local-first, low storage/network/battery/API cost.
- No automatic paid provider use; explicit owner approval required.
- Add-ons and AI-generated workflows cannot self-approve, mint owner credentials, access secrets or widen capabilities.
- Keep branches isolated; do not merge or overwrite other work without review.
- User works primarily from Android phone; avoid workflows that require a desktop unless necessary.
- No device test or release signing has been completed for Build229.
- Firecrawl trial reminder remains scheduled; verify it has not been duplicated and remind the owner before the cancellation deadline. The reminder does not cancel the subscription.

### Immediate continuation
Continue active work, not just planning. First check Build226 run #656, then continue Build230 permission necessity and Build233 encrypted workspace export/import as independent branches. Update each branch's status, changelog, test report, README/Start Here, master handoff and roadmap when material state changes. Preserve the research standard in all handoffs.


## Authoritative handoff update — 2026-12-04

### Latest verified — Build229
- NOUS 1.10.183 / code 229; branch `feature/build229-intent-observation-boundary`; tested source commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- [Run #653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) SUCCESS. APK 46,110,710 bytes; SHA-256 `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`.
- Artifacts: APK 15810718164; diagnostics/JUnit 15810552033; patched source 15810437118; source archive 15810351404.
- Compile, unit-test task, CodeQL, Android Lint and uploads passed. Do not invent a test count until JUnit XML is extracted. Debug APK; physical device acceptance pending.
- Scope: host-bound original user intent, host-generated task ID, goal-drift prevention before tools run, metadata-only observation lineage, untrusted-source propagation and static no-shell/process guard. Not a universal permission broker.

### Parallel work — do not serialize
1. **Build226 OpenRouter endpoint routing:** `feature/build226-openrouter-endpoint-routing`; last observed run #656 / ID 47270541970 was in progress. Repair compressed patch integrity while preserving CRC, size, SHA-256 and zero-fuzz checks. Enforce provider endpoint Free Only policy; unknown pricing fails closed.
2. **Build228 encrypted Research Workspace:** run #623 passed. Device migration/restart/Keystore tests pending. Workspace encryption is device-key-bound; portable encrypted export/import remains a recovery gap.
3. **Build227 Action Provenance:** run #613 passed full CI; device acceptance pending.
4. **Build230 proposed — encrypted workspace export/import:** create a separate branch from verified Build229 source. Add bounded encrypted export/import, authenticated metadata, schema/version checks, owner-selected document picker, rollback-safe restore and round-trip/negative tests. Never export Keystore private key material.
5. **Capability-aware task intake:** continue Build206 capability catalog integration separately from OpenRouter.
6. **Adaptive GUI:** research/mockups only. See [design specification](NOUS_ADAPTIVE_INTERFACE_RESEARCH_2026-12-04.md) and [Figma concepts](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-%E2%80%94-GUI-Concept-Studies-%28Non-Production%29).

### Owner's GUI direction
Sleek minimalist interface; context-relevant shortcuts appear naturally; reversible local habit learning; curated themes; a small NOUS operational-state indicator. The indicator may signal listening/thinking/working/uncertain/blocked/complete, but must not claim literal AI emotions. Mood-responsive styling is owner-controlled; no passive camera/microphone/heart-rate sensing by default. Adaptation changes presentation, never permissions. Preserve a stable ChatGPT-like shell and permanently discoverable safety/settings controls.

### Research tools used
Scite literature discovery/citation context plus Firecrawl search and full-page extraction were used for adaptive UI, affective computing, ACM IUI 2026 ReLay, MindMirror arXiv, emotional-data privacy and Android Compose accessibility. Limitations and source classes are documented in the GUI research memo. Continue using research plugins heavily on consequential questions, inspect original papers/code and contradictory evidence, and follow `docs/NOUS_RESEARCH_STANDARDS.md`.

### Next chat instructions
Read research standards first; inventory live branches/runs; one writer per branch; continue Build226 and Build230 independently; keep capability intake moving; update README, Start Here, Master Handoff, roadmap, Build History, build status, changelog and test report. Do not merge or commit production GUI changes without review.


## GUI mockup update — December 4, 2026

The Figma concept study has been extended from three to five editable screens: Chat Home, Task Center, Research Workspace, Adaptive Chat with contextual shortcut emergence, and Presence & Appearance with owner-selected mood palettes and a truthful NOUS activity indicator. Screens 4 and 5 were visually checked and corrected. Research report: `docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md`. Dedicated design-only branch: `feature/build230-adaptive-expressive-interface-design`. No production GUI code has been committed.

## Multiple Build230 forks — coordination correction

There are several independent forks using the Build230 label. They are not one combined release candidate:
- `feature/build230-permission-necessity`: exact-scope capability enforcement (based on Build229).
- `feature/build230-workspace-export-import`: portable encrypted Research Workspace backup/restore (based on Build228).
- `feature/build230-adaptive-expressive-interface-design`: GUI design research and mockups only.
- `feature/build230-encrypted-workspace-export-import`: earlier portability exploration branch.
- `feature/build231-encrypted-workspace-backup-portability`: portability follow-up.

Keep these branches isolated, reconcile their target version codes before integration, and never copy artifacts across branches without checking their source baseline.


## Run #741 security milestone
Android compilation/unit tests and CodeQL have passed. Android Lint and final artifact packaging/upload remain pending. Do not claim full CI until the workflow completes and APK metadata is verified.


## Run #741 quality gates
Android build/unit tests, CodeQL and Android Lint have all passed. Patched source and diagnostics artifacts are being packaged/uploaded; debug APK upload and final workflow conclusion remain pending. Verify the APK artifact before calling the build complete.
