# Current implementation and safety position — 2026-12-03

- **Latest verified APK:** NOUS 1.10.176 / Build222 / versionCode 222, run #588, commit `f0ea15a2d9c5cfc7daeac4eaf6cd87cd7f10bec2`. 256 tests passed, zero failures/errors/skips; CodeQL and Android Lint passed (158 advisory lint warnings remain for review). APK SHA-256 `c25f20775707365c35c0b7b5710df923374caec93672d54742277e442f7b464e`, 46,061,554 bytes (43.93 MiB). Debug APK; phone acceptance and release signing remain pending.
- **Build222:** production task checkpoint/recovery integration is CI-verified; recovery is owner-only, review-only and never automatically replayed. Physical Keystore/process-death/owner-guest acceptance remains outstanding.
- **Current branch head:** `feature/build222-agent-task-runtime-recovery`, commit `b9ae81c6f7faba75f88c0564e49130d795fff664` (documentation update after workflow correction `e5c7d0b7e14356392e907a0131770d7a916238bd`). The retention workflow correction is not yet CI-verified; see `docs/NOUS_BUILD222_STATUS.md`.
- **Paid-use invariant:** Free Only must reject UNKNOWN account billing status. A model preset saying "free" is not proof that the exact provider account/API key is on a free plan. Only fresh zero-priced OpenRouter models and local models are currently eligible without account-level billing verification. Paid/unknown routes must not be silently selected.
- **Owner authority invariant:** model-generated tool calls are proposals, not authorization. Only registered app-owned handlers can execute; owner/guest/session state is rechecked at the execution boundary; consequential external writes require fresh, exact owner approval.
- **Code review scope:** CodeRabbit's completed PR #5 review covered 11 changed workflow/patcher/docs files, not the extracted Kotlin source. PR #4's attempted full review failed after the docs-only PR closed. CodeRabbit's GitHub App permissions are not verified as read-only; no Autofix or Contents write is authorized. Continue independent source review and CI scanning.
- **Active security follow-up:** notification reply-handle expiry/cleanup, heartbeat access to notification previews while locked, encryption of owner memory/conversations at rest, SMS permission release compliance and strict rejection of malformed/over-limit tool-call batches.



## Live development position — 2026-12-02

- Build205 / 1.10.159: GitHub Actions run #422 succeeded; 38 suites / 158 tests passed; APK SHA-256 `8bc54cfd94a964d7f9d530dbb3db7c2aa0568dc2cc6b585b88ad79f8e95b5ac9`; phone acceptance pending.
- Build206 / 1.10.160: GitHub Actions run #423 succeeded; 39 suites / 163 tests passed; APK SHA-256 `57ec8499253a7f0237f490cef7d8c9057477e78bf47d5619687fdf6d1a81bee5`; capability catalog/gap analyzer is a foundation, not a tool executor.
- Build205 and Build206 APKs share development certificate fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`.
- Build207 / 1.10.161 adds a local Research & Engineering Workspace, evidence records and encrypted System Backup inclusion. Automated web retrieval, independent source verification, arbitrary code execution and module activation remain future milestones.
- Maintain separate feature branches, inspect pre-existing code before adding dependencies, and update the roadmap, build history, changelog, conversation archive and master handoff for every meaningful milestone.


### Build207 first CI attempt — run #424
- **Run:** [#424](https://github.com/rjmjr69/Nous/actions/runs/46983276163), commit `a1037b4990cc4b843bcf0a9a16042625ad3916ef`.
- **Compilation:** `assembleDebug` succeeded for NOUS 1.10.161 / versionCode 207.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`; artifact ID `15660003698`.
- **Signing:** SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`; SHA-256 `25:83:B6:C7:50:F6:5D:4F:F7:EE:DE:A0:7C:03:93:CD:B7:86:4E:BF:17:62:3C:26:DD:E8:42:4E:9C:11:3A:33`, matching Build205/206.
- **Tests:** 170 completed; 169 passed; 1 failed; 0 errors; 0 skipped. Six ResearchWorkspacePolicy tests passed. ResearchWorkspaceStoreTest failed before its methods ran.
- **Cause:** Robolectric 4.14.1 max SDK 35 conflicts with NOUS targetSdkVersion 37 (`Package targetSdkVersion=37 > maxSdkVersion=35`). This is a test-runner initialization failure, not a product compile failure.
- **Fix:** replace Robolectric with an in-memory SharedPreferences test double; preserve targetSdk 37 and avoid adding/upgrading dependencies.
- **Artifacts:** diagnostics ID `15658629370`; source ID `15659783714`; APK ID `15660003698`.
- **Status:** APK produced, but Build207 is not complete until the corrected test suite passes.


Google Workspace research is now documented separately. The generic connector framework is not to be represented as Gmail/Drive API integration until OAuth, typed API operations, scope/approval tests and device verification exist.


### Build207 — CI and APK verified (run #425)
- **Version:** NOUS 1.10.161 / versionCode 207; branch feature/build207-research-workspace; commit `1debccbbfe3fe7a0f177e87ce5b2b2f09efe59e9`.
- **Workflow:** [Run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793) — SUCCESS.
- **Tests:** 41 suites; 172 tests; zero failures, errors or skips.
- **APK:** 45,946,954 bytes (43.82 MiB); SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`.
- **Artifacts:** APK ID `15661314113`; source ID `15661915608`; diagnostics ID `15662190447`.
- **Signing:** SHA-1 `CF:28:33:3A:F4:82:90:8E:51:61:C6:B9:3B:19:D9:A9:07:9B:2B:C8`, matching Build205/206.
- **Device status:** Not yet phone-tested. This is a debug APK, not a release-signed build.


Build207 is CI-verified but not device-verified. The owner must confirm Research navigation, local persistence, source opening, chat handoff, guest isolation and encrypted backup/restore before this milestone is considered fully accepted.

## Live development position — 2026-12-03

- Build211 / NOUS 1.10.165 / code 211: CI run #448 passed, 45 suites / 185 tests, zero failures/errors/skips. APK SHA-256 `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`. Owner-side API-key restore acceptance is still pending.
- Build212 / target 1.10.166 / code 212: adds synchronous encrypted linked-account persistence and restore read-back checks plus encrypted backup round-trip/wrong-passphrase tests. CI run #451 is underway.
- PIN legacy first-unlock behavior is accepted by the owner; do not spend additional work on it absent a regression.
- After restore reliability is confirmed on-device, resume OpenRouter trusted tool execution and durable Agent Job Center implementation. Model tool calls remain untrusted proposals; only app-owned registry/approval gates may authorize actions.

## Live development position — 2026-12-03 (Build212 verified)

- Latest verified APK: NOUS 1.10.166 / Build212 / versionCode 212; GitHub Actions run #451 passed 46 suites / 187 tests with zero failures/errors/skips.
- APK SHA-256: `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`; artifact 15674259019.
- Build212 adds durable encrypted linked-account persistence/read-back and independent restore verification for both provider keys and linked accounts. Phone-side acceptance remains pending.
- PIN legacy first-unlock behavior is accepted by the owner; do not spend additional work on it absent a regression.
- Build213 is planned for owner-session binding and trusted read-only tool runtime foundations; see docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md. Consequential actions remain owner-approved, guest-isolated and paid-route restricted.

## Active milestone — Build213 trusted tool runtime foundations

- Branch feature/build213-trusted-tool-runtime; target NOUS 1.10.167 / code 213; CI run #455 in progress.
- Adds owner-session UUID binding, strict app-owned tool JSON schemas, runtime composition and two fixed read-only tools (web search and safe source preview).
- Does not yet execute model-returned tool calls from chat. Build214 is the bounded OpenRouter transcript/result loop milestone.
- Latest verified APK remains Build212 / 1.10.166. Build212 device restore acceptance remains pending.

## Latest verified build — Build213

- NOUS 1.10.167 / Build213 / versionCode 213 passed run #457: 47 suites / 190 tests, zero failures/errors/skips.
- APK SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.
- Build213 adds opaque owner-session binding, strict tool schemas and an app-owned runtime with two read-only research tools. Chat execution is not yet connected.
- Build214 design: `docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md`.


## 2026-12-03 — Build214 verified and quality/security roadmap adopted

- Latest CI-verified build: NOUS 1.10.168 / Build214 / versionCode 214; run #463 succeeded.
- Tests: 48 suites / 194 tests; zero failures/errors/skips.
- APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`.
- Development signing certificate matches Build205–213.
- Build214 completes the bounded OpenRouter client tool-call loop for app-owned read-only research tools; physical-device acceptance remains pending.
- The quality/security program is a cross-cutting requirement: see [docs/NOUS_QUALITY_ENGINEERING_ROADMAP.md](docs/NOUS_QUALITY_ENGINEERING_ROADMAP.md). Paid services remain unauthorized; free/open-source tools are preferred.

- **Build217 integration:** `feature/build217-integrated-from-build216` carries bounded notification reply handles, one-shot owner-approved sends and locked-heartbeat privacy on the Build216 security baseline. Run #579 passed all patch validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact upload. APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.


## Active milestone — Build222 production agent task recovery

- Branch: `feature/build222-agent-task-runtime-recovery`; target version 1.10.176 / versionCode 222.
- Build221 baseline: commit `9418c96b47b6481201f8c50a01579c3d4ac79135`; run #586 succeeded. Build221 is a debug APK, not release-signed.
- Build221 source review found that the encrypted checkpoint recorder existed but was not passed into the production `NousAgentToolRuntime` executor.
- Build222 wires the recorder, adds process-scoped recovery, an owner-only Tasks destination and note-only dismissal. Interrupted work is never auto-resumed; approvals and tool payloads are never restored.
- Local Build222 source validator: 10/10 checks passed against the exact Build221 source archive. Kotlin compilation, unit-test execution, CI and device acceptance are pending until the Build222 workflow reports them.
- Research basis: official Android Activity lifecycle and Keystore guidance, plus UC Davis provenance-based workflow recovery and OOPSLA LiveDroid research. See `docs/NOUS_BUILD222_STATUS.md`.


### Build222 refinement — threading and recovery correctness
- Recovery and checkpoint writes are explicitly dispatched to `Dispatchers.IO`; the synchronous Android Keystore/Tink and SharedPreferences work must not block Compose's UI thread.
- UC Berkeley's USENIX OSDI 2023 ExoFlow research reinforces that replaying tasks with external effects requires explicit application semantics. Build222 therefore provides review-only recovery, not automatic replay.


## Build archive policy
- Dropbox `/NOUS` is the compact durable archive; GitHub remains authoritative for source and CI provenance.
- Archive every 50-versionCode milestone from 201, retain the latest 10 milestone sets and preserve every x01 milestone permanently.
- Keep selected known-good/security/major-feature builds as fallback exceptions.
- Store APK, matching canonical source, compact checksums/build metadata and essential diagnostics only; exclude caches, duplicate archives and secrets.
- See `docs/NOUS_BUILD_ARCHIVE_RETENTION.md`.


## 2026-12-04 — Build223 Agent Task Center implementation

- Active feature branch: `feature/build223-agent-task-orchestration`; target NOUS 1.10.177 / Build223 / versionCode 223.
- Build223 expands the existing owner-only Tasks destination into recent task history with status, progress summary, verified-step count and updated timestamp.
- Loading history first invokes the process-scoped recovery guard. Stale active and approval-waiting tasks become `INTERRUPTED_NEEDS_REVIEW`; no task is automatically resumed and no approval is restored.
- History removal accepts only terminal or interrupted records. Active records are not removable through the Tasks UI.
- Existing encrypted checkpoint storage, seven-day TTL, bounded record count and guest-session isolation are retained. No new dependencies or persisted approval material are introduced.
- CI workflow now applies the Build223 patch on the feature branch. Run #592 was triggered by workflow wiring; final compilation/test results must be recorded from that run before calling Build223 verified.
