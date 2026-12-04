
## Build235 verified milestone — December 4

Build235 run #753 completed full CI: Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed; Android build/unit tests passed (59 suites / 288 tests, zero failures/errors); CodeQL and Android Lint passed. Debug APK 46,110,706 bytes; SHA-256 c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; not release-signed or device-tested. Legacy test fixtures now explicitly declare FREE; production missing-cost UNKNOWN default remains fail-closed.


## Post-CI restore transaction review — Build236 release gate

A source-level review of the verified Build233 source archive found two follow-on integrity issues that are not covered by the current 289-test suite:

1. ResearchWorkspaceStore.restoreFromBackup() writes the new encrypted snapshot through save(), then performs read-back verification. If the post-commit verification fails, it returns false but does not restore the previous encrypted/legacy preference values. Normal successful read-back is tested; failure-after-commit rollback is not.
2. The MainActivity full-backup restore flow applies selected provider keys/settings/conversations before calling restoreWorkspaceData(), where a Research Workspace restore failure can throw. This can leave a partially applied multi-category restore even though the UI reports failure.

These do not invalidate the CI pass, but they are release blockers for claiming an atomic restore. Build236 should:
- preflight/decode/validate every selected category before mutating destination data;
- stage workspace encryption and verify the candidate before committing;
- snapshot prior encrypted/legacy values and restore them if post-commit verification fails;
- stage selected preferences/credentials/conversations or report explicit per-category partial outcomes with safe rollback;
- test a forced post-commit read-back failure and prove the old workspace remains intact;
- test a multi-category restore where the workspace fails and ensure no earlier selected category is silently half-applied;
- display the number of existing destination records and require the explicit replace confirmation already present in Build233.

Keep Build233 as a verified CI artifact, but do not mark device/release acceptance complete until the Build236 transaction/recovery tests and real-device tests pass.


## Backup branch divergence — integration warning

Build233 passes full CI but is based on Build228, not Build231/Build229. It adds the v4 authenticated backup envelope and safer portable workspace codec, but its source archive lacks Build229's AgentTrustedIntent and AgentActionAuthorizationEnvelope additions present in Build231. Do not merge Build233 wholesale over Build231 or Build235. A future Build236 integration should port the v4 backup changes onto the Build235/Build229 line and verify the action-provenance and trusted-intent regression suite.

## Build233 run #747 — FULL CI PASSED

- Android build and all unit tests passed: **56 suites / 289 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint completed successfully (findings remain advisory pending baseline review).
- Debug APK: **46,094,322 bytes**.
- APK SHA-256: `2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9`.
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build233-debug-APK-run747.zip`
  - `/NOUS/Builds/Source/Build233-patched-source-run747.zip`
  - `/NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip`
- This is a CI-generated debug APK, not release-signed or device-tested. Real-device export/import, wrong-passphrase, replacement-confirmation and Keystore invalidation tests remain outstanding.

---

## Build233 CI update — run #737

Build228 patch/validator passed; Build233 patcher failed because its test-file path pointed into the agent package rather than the app package. Corrected in `9c4bb9f206ed1d1860803514e680900afe6df6d5`; fresh CI pending. No Build233 compile, test, CodeQL, Lint or APK verification is claimed.

---

## 2026-12-04 — Build233 portable encrypted Research Workspace backup

Branch `feature/build233-portable-research-workspace-backup`, target 1.10.187 / code 233, based on Build228. The patcher/validator and tests are now staged. Portable workspace data is included inside the existing encrypted backup payload and re-encrypted with the destination device's Keystore key. New exports use authenticated System Backup v4 (GCM AAD, bounded PBKDF2 310,000–600,000, 20-character passphrase); legacy v2/v3 import remains.

Restore has a separate Research Workspace checkbox and explicit replacement confirmation for non-empty destinations. Corrupt local workspace state is preserved. CI run #718 was cancelled during rapid branch updates; no successful CI or APK is claimed. Next: fresh CI, then real-device cross-device and replacement tests.

---

## 2026-12-03 — Build215/216 implementation and security expansion

**Verified baseline:** Build214 / NOUS 1.10.168 / versionCode 214 passed run #463 with 48 suites / 194 tests and zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Owner phone acceptance remains pending.

**Build215:** active on `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Corrected CI run [#568](https://github.com/rjmjr69/Nous/actions/runs/47090790226) completed successfully with 213 tests, CodeQL and advisory Android Lint. It extracts a testable OpenRouter read-only tool-loop coordinator, preserves signed/encrypted reasoning transcript data, pins tool transcripts to the exact model, keeps schemas for final synthesis while disabling further tool selection, and enforces bounded calls/results, cancellation, owner/guest/session checks and untrusted-source labeling.

**Build216:** active in parallel on `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Original CI run [#569](https://github.com/rjmjr69/Nous/actions/runs/47090811002) passed 213 tests, CodeQL and advisory Android Lint. Follow-up [#578](https://github.com/rjmjr69/Nous/actions/runs/47175232737) adds explicit IPv6 special-purpose exclusions and literal-host pinning; source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload all passed. It fails closed when API account billing status is unknown, fixes a secondary Gemini fallback that bypassed Free Only, and pins validated DNS addresses to source-preview connections with per-redirect revalidation.

**Universal-assistant engineering priorities:**
- Complete safe model-to-app-owned read-only tool execution with exact tool allowlisting, owner/guest/session rechecks, bounded outputs, cancellation and visible progress.
- Preserve reasoning and encrypted reasoning details across tool calls; pin transcripts to the exact responding model; retain tool schemas and use `tool_choice=none` for final synthesis after the call budget.
- Keep retrieved content explicitly untrusted and separate source evidence from instructions.
- Enforce Free Only against account-level billing status, not static model names. UNKNOWN must never be routed automatically. Local models and fresh zero-priced OpenRouter models remain eligible.
- Harden source fetching against DNS rebinding, private/reserved destinations, redirect abuse and slow responses.
- Continue notification-handle cleanup, owner-session checks for background notification processing, encrypted owner memory/conversations, and Android SMS permission release review.
- Build a layered quality system: source-aware CodeQL, Android Lint, unit tests, patch idempotency, dependency/SBOM checks and independent review.

**Build217 integration:** branch `feature/build217-integrated-from-build216` is based on Build216's latest IPv6 security work. Run #579 passed all Build214–217 source validators, APK compilation, 222 unit tests, CodeQL, advisory Android Lint and artifact upload. The original Build217 branch remains preserved.
- Add an owner-visible, per-provider billing verification flow bound to a hash of the exact API key, with an expiry/reverification requirement. Only an explicitly owner-verified free account may restore Gemini/Groq eligibility under Free Only; Mistral API and other non-zero-priced models remain blocked unless explicitly authorized as paid. Never infer free entitlement from a model name.
- Bound notification reply handles, remove them when notifications disappear, expire stale handles, and recheck the active owner session immediately before sending.
- Prevent heartbeat/background processing from consuming private notification previews while the owner session is locked unless the owner explicitly enables that behavior.
- Strictly reject malformed or over-limit OpenRouter tool-call batches rather than silently truncating/merging them.
- Continue the owner-data boundary work: load memory/conversations only after authentication and encrypt owner data at rest with Android Keystore-backed authenticated encryption.

**CodeRabbit review limitation:** completed PR #5 review selected 11 changed workflow/patcher/documentation files; it did not inspect the Kotlin source extracted from the ZIP. PR #4's full-review attempt failed after the docs-only PR closed. CodeRabbit's GitHub App permissions are not verified read-only; no Autofix or Contents write is authorized. Independent source review and CI scans continue.

See [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md), [Build215 hardening](NOUS_BUILD215_TOOL_LOOP_HARDENING.md), [Build216 security hardening](NOUS_BUILD216_FREE_ONLY_DNS_HARDENING.md) and [Android Lint triage](NOUS_ANDROID_LINT_TRIAGE.md).
---

## 2026-12-02 — Build210 device feedback and Build211 reliability correction

Build210 was installed on the owner's Android phone. The app upgrade succeeded, but API keys were still not imported by backup restore and PIN entry still required the Unlock button. These are device-confirmed acceptance failures and take priority for correction without pausing the other roadmap tracks.

**Build211 — Backup credential durability (PIN behavior accepted):** save encrypted provider credentials synchronously; decrypt/read back the stored vault immediately; compare the restored nonblank key set after the restore callback; report failure if any credential is absent or changed; add regression tests. PIN behavior is accepted: legacy installs may need one manual submission, then subsequent correct entries auto-unlock. No additional PIN work planned. CI run #448 is pending. The first unlock on an old installation may require one manual verification if no digit-count metadata exists; later unlocks should auto-submit.

**Parallel development continues:** once this reliability patch is validated, resume the planned trusted OpenRouter tool execution and durable agent-job work. Do not treat CI as a substitute for the owner's on-device restore/PIN retest.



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


### Build207 scope clarification

Build207 starts the Research & Engineering Workspace with local project/task/evidence organization and a chat handoff. Automated web evidence retrieval, source verification, isolated general-purpose code execution and controlled module promotion remain later work; they must not be inferred from the workspace UI.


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


## Parallel Google Workspace integration track

The Build206 source audit found no Gmail or Drive API implementation. The generic HTTPS connector and encrypted token vault are reusable foundations, but Gmail/Drive require dedicated OAuth and typed API adapters. See [Google Workspace Integration Research](NOUS_GOOGLE_INTEGRATION_RESEARCH.md). Build the least-privilege, owner-invoked read-only path first; add sending and Drive mutations only behind separate app-owned confirmations.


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


### Next active work after Build207

1. Owner phone acceptance of Build207.
2. Build208 Research Source Intelligence: reuse existing WebSearchHelper and DocumentExtractor for evidence discovery/extraction; retain source URLs, retrieval timestamps and provenance; distinguish snippets from independently reviewed evidence.
3. Continue OpenRouter real-device routing/usage acceptance and Gmail/Drive OAuth/API implementation as parallel tracks.
4. Keep agent execution bounded and approval-gated; do not promote arbitrary generated code or self-installed modules.


## 2026-12-02 — Dots capability research and Build208 priorities

OpenAI's December 2 Dots expansion is a useful product benchmark: persistent delegated responsibilities, proactive monitoring, a task activity view, connected-app workflows, multi-channel reachability and subagent delegation. The official announcement lists Plus, Pro and Business plans (with Enterprise availability); Plus rollout is gradual. NOUS must not assume this paid ChatGPT capability is available on the owner's Free plan or make it a dependency.

**NOUS adaptation (free-first and owner-controlled):**
1. Durable job/task records with explicit owner, goal, acceptance criteria, next action, status, timestamps and result references.
2. An activity center showing queued/running/paused/completed/blocked jobs, recent changes, approvals waiting and verified outcomes.
3. Opt-in event-driven monitors with explicit schedules, bounded battery/network use, pause/disable controls and no hidden always-on polling.
4. A connector catalog with scopes, prerequisites, privacy impact, free/paid classification, connection health and last-used time.
5. A persistent approval ledger: exact action, target, scope, expiry, owner decision and post-action verification.
6. Later, bounded specialist subagents that return evidence and proposed actions to the parent task; no independent permission granting or uncontrolled tool execution.
7. Cross-channel notifications only where Android permissions and owner setup explicitly permit them; no cloud service is required for the local job manager.

**Build208 — Research Source Intelligence:** add user-triggered source preview retrieval to saved evidence; capture requested/final URL, retrieval time, excerpt, excerpt hash and retrieval state; bounded response/redirects; reject private/local destinations; preserve legacy records; keep review status separate from retrieval. Reuse existing WebSearchHelper parsing and the existing OkHttp/coroutines dependencies. No new runtime dependency, background polling or paid API.

**Parallel tracks remain active:** OpenRouter route/usage acceptance, Gmail/Drive incremental OAuth and read-only APIs, Android capability discovery, and Build205/206 device acceptance. See `NOUS_CHATGPT_DOTS_RESEARCH.md` and `NOUS_RESEARCH_SOURCE_INTELLIGENCE_DESIGN.md`.


## Existing persistent-work foundation audit — 2026-12-02

Before adding Dots-like background features, Build207 source was audited for existing scheduling and execution infrastructure:

- `androidx.work:work-runtime-ktx:2.12.0` is already included. Do not add another scheduler dependency.
- `NousHeartbeatWorker` already uses WorkManager periodic and one-time work. Scheduled heartbeat is opt-in and defaults off; the interval is clamped to 15–720 minutes. It reads enabled schedule rules and recent notification context, then queues draft actions for owner review. It does **not** autonomously invoke the model or run the AgentTaskExecutor.
- `NousTriggerEngine` persists trigger rules and pending actions as bounded SharedPreferences/JSON. Pending actions are capped at 25 and primarily represent notification replies/connector drafts, not general agent jobs with durable step progress.
- `AgentTaskStateMachine` keeps status/events in memory. `AgentTaskExecutor` validates plans, uses trusted tool registry dispatch, requires app-owned approval for consequential steps and independently verifies results; it has a 5-minute task budget and 30-second per-step default.
- `AgentApprovalGrantManager` grants are process-local, single-use and expire within 2 minutes. They must never be serialized to resume a task. A resumed consequential step must be revalidated and obtain a fresh owner confirmation.
- The app does not currently include Room; avoid adding it until measured transactional/concurrent data requirements justify the dependency. WorkManager itself persists scheduled work in its internal SQLite database.

### Build209 proposal — Persistent Agent Job Center

1. Add a bounded `AgentJobStore` for job metadata, current state, current step, attempt count, timestamps, idempotency key and compact event history. Keep secrets, approval grants and raw private payloads out of the store.
2. Use WorkManager unique one-time work per job. Execute bounded steps and checkpoint after each verified step rather than trying to run an entire long task inside one worker. WorkManager's worker execution limit is finite; it must not be treated as an unlimited cloud computer.
3. On process restart, reload the job, revalidate the plan against the current capability registry and current owner session, and request fresh approval for consequential steps. Never replay a non-idempotent write without a verified idempotency/reconciliation check.
4. Add an Activity Center showing queued/running/paused/blocked/awaiting approval/completed/failed/partial/cancelled, last event, next step, verification and owner decisions. Provide pause/cancel/resume controls.
5. Reuse the existing opt-in heartbeat only for user-configured checks and approval drafts. Keep it disabled by default; do not silently turn on monitoring or send messages.
6. Use WorkManager constraints for network/battery/charging where appropriate, unique work to prevent duplicate scheduling and bounded exponential backoff for transient failures.

Official Android guidance: [persistent background work](https://developer.android.com/develop/background-work/background-tasks/persistent), [defining work and backoff](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work), and [managing unique work](https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/manage-work).


## Build208 verification completed — 2026-12-02

Build208 / NOUS 1.10.162 passed run #426: 42 suites / 175 tests, zero failures/errors/skips. APK 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. The APK v2 certificate matches Build205–207. Device acceptance is pending. See Build History and Master Handoff.

**Next milestone: Build209 Persistent Agent Job Center.** Reuse existing WorkManager 2.12.0 and the opt-in heartbeat rather than adding another scheduler. First add a durable job store and event history; checkpoint bounded steps; revalidate after restart; require fresh owner approval for consequential steps; add pause/cancel/resume and a transparent activity center. Do not turn the existing heartbeat into hidden autonomous execution.


## Build209–211 sequence after the Build208 CI milestone

**Build209 — OpenRouter client tool-calling protocol (in CI):** detect model-specific tool support from the fresh OpenRouter `supported_parameters` catalog; add strict client-defined function schemas; parse non-streaming and streamed `tool_calls`; carry structured calls through router events; cap calls/argument size; force sequential calls; never pass function definitions to non-OpenRouter fallback routes. Tool calls are untrusted proposals and are not executed by this milestone. No OpenRouter hosted/server tools are enabled, avoiding unpriced server-side tool charges and preserving Free Only.

**Build210 — App-owned Agent Runtime:** wire the typed AgentToolRegistry into the chat flow; expose only owner-authorized read-only tools initially (public web search/source fetch and owner-selected local document extraction); validate every argument; treat tool output as untrusted; append proper tool-result messages; enforce owner session and guest isolation; add approval UI before consequential writes; independently verify actions. This follows the audit finding that AgentTaskExecutor and AgentToolRegistry exist but have no app-level runtime instantiation.

**Build211 — Persistent Agent Job Center:** after the execution loop is proven, add durable job/event state, bounded WorkManager checkpointed steps, activity center, pause/cancel/resume, idempotent retry and fresh owner approval after process restart. Reuse WorkManager 2.12.0 and the existing opt-in heartbeat; do not add a second scheduler or hidden monitoring.

The sequence is deliberate: protocol → trusted execution → persistence. Persistent jobs without an operational tool runtime would create a task dashboard that cannot do useful work.

## 2026-12-03 — Build211 verified; Build212 credential hardening underway

**Build211 (NOUS 1.10.165 / 211) CI verified:** run #448 succeeded; 45 suites / 185 tests, zero failures/errors/skips. APK SHA-256: `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`. Owner-side API-key restore acceptance remains pending.

**Build212 (target 1.10.166 / 212):** extends the restore reliability work to linked-account tokens, uses synchronous encrypted persistence and read-back checks, and adds actual encrypted-backup credential round-trip and wrong-passphrase tests. Run #449 is in progress. PIN behavior remains accepted; no further PIN work is planned.

After credential restore is confirmed on-device, return to the planned OpenRouter tool execution integration and durable Agent Job Center. Do not let the backup work block safe parallel documentation/research, but do not claim credential restore is fixed until the phone test passes.

## 2026-12-03 — Build212 CI verified; return to trusted execution roadmap

**Build212 (NOUS 1.10.166 / code 212) passed** GitHub Actions run #451: 46 suites / 187 tests, zero failures/errors/skips. APK SHA-256: `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`. It adds durable encrypted linked-account persistence/read-back, linked-account restore verification, and real encrypted-backup credential round-trip/wrong-passphrase tests.

**Remaining owner acceptance:** install Build212 and test restoring a copy of a backup containing API keys and linked accounts. Keep the original backup and credentials untouched. Do not claim the phone-side issue is fixed until that test succeeds.

**Next engineering milestone:** Build213 owner-session binding and trusted read-only tool runtime foundations, followed by a bounded OpenRouter transcript/tool loop. The source audit is in NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md. Consequential actions remain approval-gated; guest sessions cannot invoke tools; paid routes remain owner-authorized only.

## 2026-12-03 — Build213 trusted tool runtime foundations in progress

Build213 target NOUS 1.10.167 / code 213 adds opaque owner-session IDs, strict JSON schema generation from app-owned AgentToolSpec, and an app-owned NousAgentToolRuntime composition root. It registers only bounded read-only public search and safe source preview handlers, with guest-session and owner-session checks. CI run #455 is in progress.

This is not yet the completed OpenRouter chat tool loop: MainActivity does not yet pass tool definitions or consume returned tool calls. Build214 is planned to add transcript roles, bounded execution rounds, structured tool results, progress/cancellation and provider metadata gating. Consequential writes remain unavailable until a separate exact-action approval UI exists.

## Build214 design locked — bounded OpenRouter chat tool execution

The detailed design is recorded in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`. The implementation will complete the missing assistant tool-call/tool-result transcript protocol and connect only app-owned read-only handlers through the existing plan validator and executor. It will enforce owner-session/guest rechecks, capability metadata, 2 tool rounds / 4 calls per turn, output bounds, cancellation and visible progress. No external write tools or hosted OpenRouter tools are included. Build213 CI must pass before coding this stage.

## 2026-12-03 — Build213 CI verified

Build213 / NOUS 1.10.167 passed run #457 (47 suites / 190 tests, zero failures/errors/skips). APK SHA-256: `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`. The app-owned runtime and owner-session/guest gates are now CI-verified. Next is Build214: end-to-end OpenRouter transcript/tool-result loop with bounded read-only execution, as detailed in `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`.


## Quality engineering and security program — 2026-12-03

The independent quality and security program is now a first-class cross-cutting roadmap item. See [NOUS Quality Engineering & Security Roadmap](NOUS_QUALITY_ENGINEERING_ROADMAP.md) for the detailed rollout and acceptance criteria.

**Planned layers:** existing Gradle/Kotlin/unit-test CI and Android Lint; CodeRabbit PR review; GitHub CodeQL on the actual extracted Kotlin/Java source; Gradle dependency vulnerability alerts and SBOM generation; one selected independent code-quality analyzer (SonarQube or Qodana); and optional Snyk evaluation only if free-tier, privacy and data-sharing terms are acceptable.

**NOUS-specific security gates:** explicit owner consent for paid APIs; no credential or session-token leakage; trusted app-owned tool handlers only; immediate owner/guest/session rechecks; exact-action approval for consequential operations; safe provider failover; memory/backup privacy; and transparent actual provider/model metadata.

**Implementation order:** stabilize Build214 first; add low-cost native checks and patch-script idempotency validation; then CodeQL and dependency scanning after the ZIP-based source pipeline is made analyzable; finally evaluate one external quality analyzer without duplicating tools or creating recurring costs.

No paid service, new subscription, data upload, secret, paid API usage or repository visibility change is authorized by this roadmap.

## 2026-12-03 — Build214 CI verified; next parallel tracks

**Build214 / NOUS 1.10.168 / versionCode 214** passed GitHub Actions run #463. The build and unit tests succeeded: 48 suites / 194 tests, zero failures/errors/skips. APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. The APK signer certificate matches the Build205–213 development signing identity. Physical-device acceptance is still required.

**Next engineering work while owner phone testing is pending:**
- Add a generated Kotlin source sanity check and clean-archive patch idempotency gate.
- Add Android Lint in advisory mode and triage baseline warnings.
- Prepare CodeQL and dependency/SBOM scanning only after CI exposes the actual extracted Kotlin/Java/Gradle source.
- Continue durable Agent Job Center using the existing WorkManager foundation, bounded state, pause/cancel/resume and fresh approval after restart.
- Compare SonarQube and Qodana before selecting one optional analyzer. Snyk remains optional and only after free-tier/privacy review.

The quality/security roadmap is linked at [NOUS_QUALITY_ENGINEERING_ROADMAP.md](NOUS_QUALITY_ENGINEERING_ROADMAP.md). No paid subscription, external data upload or paid API use is authorized by these plans.

**IPv6 source-preview update:** Explicit regression tests reject IANA 2001:2::/48, 2001:20::/28 and 2620:4f:8000::/48, while confirming a public IPv6 literal is normalized and pinned. See [IANA IPv6 Special-Purpose Registry](https://www.iana.org/assignments/iana-ipv6-special-registry).

**Build218 — strict OpenRouter tool-call batches:** branch `feature/build218-strict-openrouter-tool-batches`, target 1.10.172 / code 218. Run #581 passed Build214–218 source validation and idempotency. CodeQL initialization succeeded; APK build and tests are pending. The parser rejects malformed, over-limit, duplicated and non-contiguous tool-call batches without partial execution.


## 2026-12-04 — Build223 Agent Task Center

Build223 (target NOUS 1.10.177 / versionCode 223) extends the encrypted checkpoint-based Tasks destination into an owner-only recent task history. It shows task status, progress summary, verified-step count and last-updated time. On entry, the existing process recovery guard converts stale active/approval-waiting records into interrupted review-only records before history is displayed. No task is replayed or resumed.

History removal is restricted to terminal or interrupted records; active task states cannot be removed through this UI. Guest sessions remain excluded by the existing owner-task access check. The existing encrypted metadata schema and seven-day expiry remain unchanged. The Build223 CI run is the acceptance gate for compilation and regression tests; device acceptance for Keystore persistence and owner/guest isolation remains separate.

## 2026-12-04 — Build223 verified; Build224 durable jobs started

**Build223 / NOUS 1.10.177 / versionCode 223** passed GitHub Actions [run #594](https://github.com/rjmjr69/Nous/actions/runs/47247342032) on branch `feature/build223-agent-task-orchestration`, head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`. The workflow's source validation, Build221–223 patch sequence, Kotlin compilation, unit tests, CodeQL step, advisory Android Lint and APK upload completed successfully. Diagnostics show **54 suites / 258 tests / 0 failures / 0 errors / 0 skipped**. APK SHA-256: `196e47a8fac2170529d7212222f2469ec528d516fc32d9ba7856df80cb5901a9`; size 46,061,554 bytes (43.93 MiB). This is a debug APK; phone acceptance is still pending.

**Build223 artifact archival completed in Dropbox:**
- `/NOUS/Builds/APK/Build223-debug-APK-run594.zip`
- `/NOUS/Builds/Source-Archives/Build223-patched-source-run594.zip`
- `/NOUS/Builds/Diagnostics/Build223-diagnostics-run594.zip`

**Build224 — Durable Agent Job Foundation** started on a separate branch, `feature/build224-durable-agent-jobs`, based on the verified Build223 head. Design/research document: [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md). It formalizes a bounded encrypted job store, lifecycle/event history, unique WorkManager scheduling, owner-session rechecks, restart review, and idempotency-aware retry. Existing WorkManager 2.12.0 and Tink 1.24.0 are to be reused; no new runtime dependency or paid service is planned.

**Research informing Build224:**
- UC Berkeley / USENIX OSDI 2023 ExoFlow separates execution from recovery and shows why exactly-once semantics require task semantics and careful treatment of external effects: https://www.usenix.org/system/files/osdi23-zhuang.pdf
- NIST AI 600-1 (2024) grounds lifecycle governance, monitoring, transparency and human oversight: https://doi.org/10.6028/NIST.AI.600-1
- NIST SP 1800-10 applies allowlisting, integrity checks, change control, authentication and authorization to manufacturing ICS: https://doi.org/10.6028/NIST.SP.1800-10
- NIST human-in-the-loop smart-manufacturing architecture reinforces explicit collaboration between operators, software and cyber-physical systems: https://www.nist.gov/publications/conceptual-architecture-digital-twins-human-loop-based-smart-manufacturing
- Android WorkManager supports unique persistent work, constraints and bounded exponential backoff; it is a scheduler, not an unlimited execution environment: https://developer.android.com/develop/background-work/background-tasks/persistent

**Parallel development rule:** do not collapse all work into Build224. Keep and audit the capability manager, research workspace/source intelligence, OpenRouter tool protocol/runtime, backup/restore and quality-engineering branches independently. Prioritize feature delivery while security hardening continues as a separate workstream.

## 2026-12-04 — Build224 durable Agent Job Foundation implementation underway

Branch `feature/build224-durable-agent-jobs`, target NOUS 1.10.178 / versionCode 224, is based on verified Build223 head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`. The design and research record is in [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md); implementation status is in [NOUS_BUILD224_STATUS.md](NOUS_BUILD224_STATUS.md).

The initial source patch adds an encrypted Tink/Android Keystore job metadata store with a separate AEAD purpose, bounded job/event retention, explicit lifecycle transitions, bounded attempts, terminal-only deletion and restart-to-review recovery. It adds a unique WorkManager wake-up worker using `ExistingWorkPolicy.KEEP`; the worker only marks a job ready for foreground owner review or waiting for an owner session. It never executes a model plan. The existing WorkManager 2.12.0 and Tink 1.24.0 dependencies are reused.

The patcher, validator and CI workflow integration are committed. GitHub Actions [run #595](https://github.com/rjmjr69/Nous/actions/runs/47251795402) is the first Build224 compile/test gate and was in progress at the time of this update. Do not claim Build224 verified until the run completes and APK/test evidence is inspected.

### Parallel branch review directive

Build224 is not a replacement for the other tracks. Continue separate status and merge-readiness checks for:
- `feature/build206-capability-manager` — capability discovery and gap analysis.
- `feature/build207-research-workspace` and `feature/build208-research-source-intelligence` — saved research, provenance and source retrieval.
- `feature/build209-openrouter-tool-calling`, `feature/build214-openrouter-chat-tool-loop`, and later tool-loop hardening branches — provider protocol and safe tool execution.
- `feature/build210-backup-restore-reliability` through `feature/build212-credential-restore-roundtrip` — restore reliability.
- `feature/quality-engineering-roadmap` — independent review, supply-chain and CI improvements.

Keep security hardening separate from feature delivery. Preserve all existing branches; do not force-push or merge unreviewed work.

The current branch and open-PR inventory is maintained in [NOUS_PARALLEL_BRANCH_AUDIT.md](NOUS_PARALLEL_BRANCH_AUDIT.md). Historical CI success is not a merge approval; all feature branches and open PRs are preserved pending explicit reconciliation.

## Universal Assistant direction and add-on security handoff

The product charter is now recorded in [NOUS_MASTER_HANDOFF.md](NOUS_DEVELOPMENT_HANDOFF.md): **think big in a small package**. NOUS should grow into a modular universal personal assistant that can research, reason, plan, create safe add-ons/workflows, orchestrate tasks and use local/device/service capabilities—while remaining free-first, local-first, efficient and owner-controlled.

A critical security concern is now documented in [NOUS_ADDON_SECURITY_MODEL.md](NOUS_ADDON_SECURITY_MODEL.md): an AI must never be able to create an extension that acts as owner, approves its own work or changes host authorization policy. The host must be the non-bypassable reference monitor. Add-ons are untrusted, least-privilege proposals; approval comes only from a trusted owner-controlled UI and is exact-action, short-lived and single-use. The model includes explicit abuse-case tests.

Build224 run #597 succeeded: 268 tests passed, CodeQL and Android Lint completed, and the 1.10.178 / versionCode 224 debug APK was produced. Its SHA-256 and artifact references are recorded in `NOUS_BUILD224_STATUS.md`. Phone acceptance remains pending.



## 2026-12-04 — Build224 verified, Build225 reliability fix, OpenRouter endpoint routing next

**Build224:** CI run #597 is verified (268 tests, zero failures/errors/skips; CodeQL and Android Lint completed). The tested source head is `9d8fa21882b1c108d31f38c358adc556c46a6c14`; the exact APK hash and artifact links are in [NOUS_BUILD224_STATUS.md](NOUS_BUILD224_STATUS.md). Device acceptance remains a separate gate.

**Build225:** active on `feature/build225-agent-job-store-integrity`, target 1.10.179 / versionCode 225. The test-first run #598 exposed silent eviction of an existing queued job when the 20-job store reached capacity. The fix rejects overflow without mutating existing records; Build225 run #601 is fully CI-verified: 268 tests passed, CodeQL and Android Lint completed (159 advisory warnings), and the 1.10.179 / versionCode 225 debug APK was archived to Dropbox. Its SHA-256 and artifact provenance are recorded in [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md). Phone acceptance remains pending.

**Research-driven next build — Build226 OpenRouter endpoint-aware routing:** the existing model catalog, tool-call parser/coordinator, usage ledger and actual-provider diagnostics are already present. The gap is that Free Only currently classifies model-level pricing while the request sends no provider-level allowlist or price ceiling. Build226 should inspect per-model endpoint records, use the authenticated /models/user catalog when a key exists, admit only verified zero-priced endpoint tags under Free Only, set provider.max_price to zero, disable provider fallbacks and fail closed when endpoint pricing is unknown. The full research is in [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).

The separate research-workspace encryption and capability-aware task-intake workstreams remain on their existing branches. Do not let the OpenRouter or security track block their independent progress.


## 2026-12-04 — Build225 verified; Build226 starts OpenRouter endpoint enforcement

**Build225:** [Run #601](https://github.com/rjmjr69/Nous/actions/runs/47258026844) completed successfully. NOUS 1.10.179 / versionCode 225; 268 tests passed with zero failures/errors/skips; CodeQL and Android Lint completed. APK SHA-256: `07057e2fc198cc874404ca07919d8b133bdc8177207ae785aaa35d5426df64e3`. APK, patched source and diagnostics are archived in Dropbox under the Build225 run601 paths documented in [NOUS_BUILD225_STATUS.md](NOUS_BUILD225_STATUS.md). Device acceptance remains pending.

**Build226:** begin from the verified Build225 line. Scope: OpenRouter endpoint-aware model catalog, key-specific `/models/user` discovery, per-model endpoint pricing/capability metadata, strict provider-level Free Only allowlists, zero price ceilings and no paid fallback. Unknown or incomplete endpoint pricing must be ineligible. Preserve existing tool-loop coordination, usage ledger and actual-provider/model diagnostics.

Keep research-workspace encryption and capability-aware task intake as independent workstreams; do not serialize all feature development behind the OpenRouter work.

## Build228 — Encrypted Research Workspace

**Status:** Implemented in source patch; static validator passes; full CI pending.

Build228 encrypts Research Workspace data at rest using the existing Android Keystore-backed Tink AEAD. It introduces a purpose-specific encrypted key and migrates Build207/208 plaintext JSON by encrypting the normalized snapshot before committing ciphertext and removing the old key. Corrupt, blank, oversized or undecryptable encrypted records fail closed and do not fall back to stale plaintext. Failed saves preserve the previous data and the UI reports failure instead of claiming success.

Local patch integrity, SHA-256 pinning, zero-fuzz apply, idempotency and static validation passed. Full Android CI is pending. The encryption key is device-bound; Android Auto Backup is disabled, so encrypted portable export/import must be integrated into the existing backup/restore workstream before release. See docs/NOUS_BUILD228_ENCRYPTED_RESEARCH_WORKSPACE_DESIGN.md.

All branches and chats must follow docs/NOUS_RESEARCH_STANDARDS.md and seek contradictory evidence, primary papers, code, standards and community field reports.


## December 4 research-driven priority update

Build228 is CI-verified (run #623). APK SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. Next priorities from new mobile-agent security research: Build229 immutable host-owned task intent and untrusted observation provenance; Build230 permission necessity broker; Build231 trajectory verifier/outcome taxonomy; Build232 multi-turn/screen-perception red-team suite; Build233 portable encrypted workspace export/import; Build234 production no-shell policy guard. See the canonical report and standard on main.


## Build229 continuation branch

The next security feature has its own branch, feature/build229-intent-observation-boundary, based on the CI-verified Build227 source. Target NOUS 1.10.183 / code 229. Design-only at this stage; no runtime source changes or APK are claimed. Scope: host-owned immutable task intent, provenance for untrusted UI/app observations, exact action binding and a production no-shell guard. See that branch's design and test plan.


Security architecture references on the canonical main branch: docs/NOUS_ADDON_SECURITY_MODEL.md, docs/NOUS_AGENT_EXECUTION_DESIGN.md and docs/NOUS_SECURITY_REVIEW_CHECKLIST.md. These include the December 4 requirements for untrusted observations, immutable task intent, permission necessity, no model-facing shell and trajectory verification.


## December 4, 2026 — Deep mobile-agent research

Added docs/NOUS_RESEARCH_REPORT_AGENT_EXECUTION_AND_MOBILE_PERMISSIONS_2026-12-04.md, based on full-text indexed passages from MATE, AgentCap, MiniScope and PACE plus related research leads. Priorities: common host authorization gateway, exact action-bound one-shot approvals, task-scoped minimum permissions, argument/data provenance, and device action envelopes with postcondition verification. All papers are identified as preprints where applicable; benchmark claims are recorded with assumptions and are not treated as deployment guarantees. Build228 APK/source/diagnostics archive is confirmed in Dropbox.


## Authenticated backup envelope v4

The Build233 implementation now also upgrades new system backups to `nous_system_backup_v4`. The existing v3 wrapper was inspected and found to use PBKDF2-HMAC-SHA256 (310,000 iterations) and AES-256-GCM without authenticating the wrapper header as AAD. Build233 v4 binds the format, schema, backup type, KDF name/iterations, cipher, purpose, salt and nonce as GCM associated data. New exports require a 20-character passphrase; v1/v2/v3 restore remains supported.

The v4 test suite includes tampered-header rejection, KDF-bound checks, short-export-passphrase rejection and v2/v3 compatibility. See the design and research docs for NIST SP 800-132, NIST SP 800-38D and OWASP sources. CI is still running; no verification claim until all jobs pass.


Build233 run #740 (`47275021254`) passed patcher and validator and is currently in Android build/unit tests. Await full CI result; no APK or device-test claim yet.


## CI run #740 — Kotlin compile failure and correction
- Build228 and Build233 patchers/validators passed; Android compilation reached `SecureKeyVault.kt`.
- Kotlin reported `Unsupported escape sequence` at the generated `passChars.fill('\\u0000')`: the patcher emitted two backslashes in the Kotlin char literal.
- Corrected the Python patcher escape so generated Kotlin contains the single `\u0000` escape in commit `62f66d4582a4093768cd581ce9e67760562f013a`.
- Run #742 (`47275754880`) is now running against the correction. Run #740 is failed; no APK/build verification is claimed.


## CI run #742 — unit-test source failure and correction
- Kotlin production APK compilation succeeded; the unit-test Kotlin compilation failed in `ResearchWorkspaceStoreTest.kt`.
- Two patcher defects: the inserted tests used `assertFalse` without importing it, and the new replacement test referenced a nonexistent `sampleSnapshot()` helper.
- Corrected the patcher to add the `assertFalse` import and construct the existing snapshot inline. The validator now checks both and rejects the stale helper reference.
- Fix commits: patcher `df01310da21e4361202fe0e3258e9bac09ede338` / newline correction `8e6ac03b3b10b8ccec2d9555e277e8b820f6e638`; validator `47c78da522ba11d81b9b35b4e326314d4ba36e05`.
- Run #745 (`47276479032`) is pending against the fixes. Run #742 failed unit-test compilation; CodeQL/Lint were skipped. No full CI pass is claimed.


## Run #745 diagnosis and correction — December 4

The diagnostic ZIP and JUnit XML were inspected directly. The APK compiled, but two restore tests failed at the successful-restore assertions. Root cause: `ResearchWorkspacePortableBackup.encode()` embeds a fresh `exportedAt` timestamp on every serialization. `restoreFromBackup()` compared two independently encoded JSON envelopes byte-for-byte, so a correct restored workspace always appeared different. The same defect caused both the fresh-destination restore and explicit-replacement test to fail.

Correction committed:
- Patcher commit `5f60ae68378ce01d935f5b3813774e5ca054884a`: compare normalized `ResearchWorkspaceSnapshot` records after read-back, not timestamped transport JSON.
- Validator commit `8de1ba5c13d40a0baf550bf7b5d3ee5dc6f4b9c6`: require normalized-record read-back verification.
- This preserves the actual integrity check over projects/tasks/evidence while correctly ignoring the transport envelope's changing export timestamp.

Run #745 remains failed (289 tests; 2 restore tests failed on retries). The new commits should trigger the next CI run. No passing Build233 APK is claimed until the new run completes.


## CI run #747 — corrected restore verification under test

- Patcher and validator passed after correcting a deterministic read-back bug.
- The cause in run #745 was confirmed from JUnit XML: portable JSON embeds a new exportedAt timestamp, so comparing two serialized envelopes made a valid restored snapshot fail equality.
- The fix compares normalized ResearchWorkspaceSnapshot records after read-back, preserving the projects/tasks/evidence integrity check while excluding transport timestamps.
- Run #747 (47295491725) has passed all Build220–228 patchers, Build233 patcher/validator, CodeQL initialization, Java/Gradle setup and source capture. Android build/unit tests are currently running.
- No Build233 full CI pass or verified APK yet. Await unit tests, CodeQL, Android Lint and artifact verification.


## Run #747 — Android build and unit tests passed

The corrected portable-workspace restore implementation now passes Android compilation and the full unit-test task. The workflow has advanced to CodeQL; Android Lint and final APK/source/diagnostics artifact verification are still pending. This is not yet a full CI pass.
