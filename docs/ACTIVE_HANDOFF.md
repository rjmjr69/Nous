# Live checkpoint — 2027-01-01

**Canonical live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21`. Integrated application Build396 / 1.10.342 / versionCode 396 remains DEBUG_TEST_ONLY. Preserve the working Build380 installation and Build381 recovery history. **Active integration candidate:** PR #348 exact head `2b3f034ccc6bcd5007ef63c1fbf361fdf7f7b208` (base main `112e4dbe94bca51975d0beaebeabbab14a146a21`); Android `52792572585`, Docs `52792572564`, and Continuity `52792572611` all SUCCESS on that exact head.

**This section supersedes stale run/head claims in the historical checkpoint sections below.** Historical entries are retained as history and must not be interpreted as current status.

## PR #348 — documentation candidate
- Branch `chore/docs-audit-mainline-20261227`; exact head `2b3f034ccc6bcd5007ef63c1fbf361fdf7f7b208`; base main `112e4dbe94bca51975d0beaebeabbab14a146a21`; 83 ahead / 0 behind; OPEN / DRAFT / MERGEABLE.
- Android Full/Lite run `52792572585`, job `163409534518`: SUCCESS.
- Docs Hygiene `52792572564`: SUCCESS.
- Agent Continuity `52792572611`: SUCCESS.
- Artifacts from Android run: APK archive `18260001594`; diagnostics `18258319192`; source archive `18260320251`; supply-chain evidence `18259920783`. All verified unexpired and tied to the exact head.
- The older `828cf69...` runs and Android IN_PROGRESS status are historical only. Independent review and owner device acceptance remain pending.

## PR #349 — A2A workspace
- Exact head `50e353378ac7f9f08cffe934bf2bff7f376885ce`; base main `112e4dbe94bca51975d0beaebeabbab14a146a21`; OPEN / DRAFT / MERGEABLE; 31 ahead / 0 behind; 21 changed files.
- Android `52789708168` / job `163399453061`, process-death `52789708114`, Docs `52789708049`, Continuity `52789708082`: all SUCCESS on exact head.
- Artifacts: APK `18257567413`; diagnostics `18256753884`; source `18257537395`; supply chain `18258850369`; all unexpired and tied to exact head.
- Existing review is COMMENTED on historical head `fb6fb888...`; no fresh independent APPROVED review. Owner Galaxy S23 acceptance pending. Preserve #283; all 21 changed paths overlap #283, so no wholesale merge/cherry-pick.

## PR #352 — Bluetooth status permission guard
- Current exact head `32149d059e78e2551c0568a75fff4c18f03aa8a4`; base main `112e4dbe94bca51975d0beaebeabbab14a146a21`; OPEN / DRAFT / MERGEABLE; 15 commits / 6 changed files.
- Android Full/Lite run `53167611202`, job `164642124107`: **SUCCESS**. Docs Hygiene `53167611010`: **SUCCESS**. Agent Continuity `53167610996`: **SUCCESS**. All three are tied to exact head `32149d...`.
- Exact-head artifacts from Android run `53167611202`: APK archive `18413838253` (SHA-256 `6ef3fdd9dd62503ac3f65476b79c9baae72ff7bbf3cb78baf62cd93baf09cfdc`); diagnostics `18413554305` (SHA-256 `eb486ddd7c4efc2a7ebe1ef0a75afa16e46acb43ca3438718e525cb938cfa507`); source `18413891850` (SHA-256 `36385f2aa77b89d1362c337b81976fcbc5ba75338e3c3fc36aba45b0df68a405`); supply-chain `18414535467` (SHA-256 `720e9f256e116a21179df20e9650045753935dbde0adf5e14dab4f699cc3c7cd`). All were verified unexpired and linked to this exact head.
- Individual uploaded debug APK files, verified from the Android job's `apk-metadata.txt`: Full `NOUS-v1.10.342-full-debug.apk` (31 MiB), SHA-256 `847cabd96b086104c6f8ce7a835022de5b4c71881eaf9949202ab977923cb524`; Lite `NOUS-v1.10.342-lite-debug.apk` (11 MiB), SHA-256 `3df14a56ee2122c31237b23cbec65dc072c1ed377dbc668fbde5d716c9f4f8a8`. These are debug-signed CI artifacts; release APKs were signed with an ephemeral CI-only key and were not uploaded.
- CodeRabbit review thread `PRRT_kwDOV8g9ac7LAlIJ` is resolved and outdated; it addressed stale evidence on prior head `cdab7cd...`. The review submission remains COMMENTED, not APPROVED, and is not an independent security approval of `32149d...`.
- Physical Galaxy S23 acceptance and fresh independent security review remain pending. CI artifacts are test-only, not production-signed. Do not merge or claim device acceptance. Build380 remains untouched.

## PR #356 — documentation checkpoint follow-up
- Branch `chore/live-checkpoint-refresh-20270101`; based on PR #348 branch `chore/docs-audit-mainline-20261227`; OPEN / DRAFT; three documentation files changed.
- This is a docs-only follow-up. It has no Android artifact/build claim and is not mainline integration.
- Independent review remains pending. Do not merge this stacked PR independently of its #348 base.

## External coding-agent ownership
- FreeAI owns the read-only Android/UI audit, then one isolated UI fix only after coordinator verifies audit evidence.
- OpenHands owns the read-only AI-runtime/provider/authentication/routing audit, then one isolated runtime fix only after coordinator verifies audit evidence.
- Current assigned branches `agent/freeai-android-ui-audit-20261229` and `agent/openhands-runtime-audit-20261229` were not found in the five-page 458-branch enumeration. No attributable new audit, commit, PR or CI evidence. Do not claim private agent activity.
- Keep ownership disjoint: FreeAI SignalLoomWorkCenter/UI tests; OpenHands ProviderExecutionOutcomePolicy/runtime tests. Neither edits shared handoff/state/roadmap files. Stop and report conflicts.

## Protected gates
No merge, signing, release, secrets/branch-protection changes, or Build380 modification. CI success is not independent security approval or device acceptance. Build396 remains DEBUG_TEST_ONLY.

---

# Live checkpoint — 2026-12-30

**Live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21`. **Integrated application:** Build396 / 1.10.342 / versionCode 396 (DEBUG_TEST_ONLY; not production-signed or owner-device accepted). Preserve Build380.

**Active documentation candidate:** PR #348, branch `chore/docs-audit-mainline-20261227`, last verified branch tip before this documentation refresh `828cf69b8a10ff6d36892f0e4a9e25ec072e2850`, base main `112e4dbe94bca51975d0beaebeabbab14a146a21`; 80 commits ahead / 0 behind, 12 changed files. Last checkpoint with successful Docs Hygiene and Agent Continuity evidence in the candidate ledger: `65824dcbc4951128b5bae0fe52b65688d7880949`. Candidate code baseline before documentation-only audit commits: `15f6063d1e2a762aef7579b2fde27e61e173f574`.

## PR #348 exact-head evidence
- On branch tip `828cf69b8a10ff6d36892f0e4a9e25ec072e2850`: Docs Hygiene run `52792216634`, job `163408114014` — **SUCCESS**; Agent Continuity run `52792216627`, job `163408114157` — **SUCCESS**.
- Android Full/Lite run `52792216636`, job `163408295200` — **IN PROGRESS** in Full/Lite unit tests, Android Lint and APK assembly.
- Prior Android run `52791232917` on checkpoint `65824dcbc...` was **CANCELLED** after a later docs-only commit superseded its PR merge ref. The intermediate Docs Hygiene failure `52791834882` was caused by the stale cancelled-run record; it has been corrected and is preserved as historical evidence.

## Current related workstreams
- PR #349 current head `50e353378ac7f9f08cffe934bf2bff7f376885ce`, 31 ahead / 0 behind, 21 changed files. Docs Hygiene `52789708049`, Agent Continuity `52789708082`, and process-death/no-replay `52789708114` all **PASSED**. Android Full/Lite `52789708168`, job `163399453061`, remains **IN PROGRESS** in tests/lint/APK assembly. One COMMENTED review exists only on historical head `fb6fb888ec6b308be1451ddea5df03a8332b3397`; fresh independent APPROVED security review and owner Galaxy S23 acceptance remain pending. Preserve #283; do not merge #349 wholesale.

## PR #348 status and next action
**PARTIAL VALIDATION PASS / NOT COMPLETE.** PR #348 remains OPEN / DRAFT / unmerged; no independent review submissions exist. Verify Android Full/Lite on the current tip and rerun exact-head checks after this documentation refresh. Then request independent review/approval. Build396 remains DEBUG_TEST_ONLY. No mainline merge, release signing, or Build380 change is authorized or claimed.


---
**Live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21` (PR #345 merge). **Active integration candidate:** PR #348, branch `chore/docs-audit-mainline-20261227`, recorded code candidate head `ebd9f486863d30bc926546ced76d145e814b2713` (the PR branch has later ledger-only commits). Integrated app: **Build396 / 1.10.342 / versionCode 396**. Build396 is DEBUG_TEST_ONLY, not production-signed or owner-device accepted. Preserve Build380.

## PR #349 A2A endpoint-pairing hardening
- Branch `feature/a2a-agent-workspace-current-main-20261227`, exact source head `06a6f4ddedf782c976647e6ed0b2983cc76b8933`; base main `112e4dbe94bca51975d0beaebeabbab14a146a21`, 24 ahead / 0 behind.
- Pairing now pins the canonical full selected endpoint URL plus the Agent Card fingerprint. Same-origin path substitution cannot inherit an existing pairing; encrypted registry schema is version 2 and fails closed on older/unverified records.
- Regression coverage added in `A2aAgentPairingStoreTest`; milestone documentation updated. Exact-head Docs Hygiene run `52649338508` and Agent Continuity run `52649338499` passed. Android Full/Lite run `52649338494` and process-death/no-replay run `52649338497` are still running.
- PR #349 remains draft. Independent security/code review and owner Galaxy S23 acceptance remain pending; no merge, signing or release is claimed. Build380 remains untouched.

## SMS/Bluetooth integration child disposition
- PR #234 branch `integration/android-permission-safety-build381-20261217`, head `eaf3da9a615df7681999880fda18c19eb0a2c8d8`, base `5a9aebe42ba0887e8b9835565b41ee45b9c7fadc`; compared with current main `112e4dbe94bca51975d0beaebeabbab14a146a21`: 118 ahead / 49 behind, mergeable=false. Its old exact-head CI passed (Android `50199626661`, process-death `50199626639`, Docs `50199626685`, Continuity `50199626697`), but those results do not validate current main.
- SMS core is already present on current main: `SmsAccessPolicy`, owner-session-bound `SmsActionDispatcher`, MainActivity confirmation/permission flow, and `SmsActionDispatcherTest`. Current main's dispatcher includes safer recipient normalization and body trimming than the stale PR #234 version. Do not merge or wholesale port #234.
- One unique Bluetooth status safeguard remains unported: current-main `DeviceCapabilities` reads `BluetoothAdapter.name` without checking `BLUETOOTH_CONNECT`; the PR #234 version gates adapter inspection on API 31+ permission and catches failures. Android's API reference documents `BLUETOOTH_CONNECT` for `getName()` on Android 12/API 31+ (https://developer.android.com/reference/kotlin/android/bluetooth/BluetoothAdapter).
- Next after PR #349's current exact-head gates: selectively port the Bluetooth status permission gate and regression tests onto a clean current-main branch. Keep PR #234 preserved as historical source; do not touch Build380.


---

# Live checkpoint — 2026-12-28T05:18:00Z

**Live main:** `112e4dbe94bca51975d0beaebeabbab14a146a21` (PR #345 merge). Integrated app baseline: **Build396 / 1.10.342 / versionCode 396**. Exact-main Android Full/Lite `52052733399`, Docs Hygiene `52052733371`, Agent Recovery Snapshot `52052733363`, process-death/no-replay `52052733415`, and Agent Continuity `52052733358` passed on this exact SHA. Build380 remains the protected owner installation. Build396 is DEBUG_TEST_ONLY; no production release or Build396 owner-device acceptance is claimed.

## Mainline artifact verification

- APK archive artifact `17953983349`; diagnostics `17953927653`; source archive `17954455491`; supply-chain evidence `17953809072`. All were unexpired at verification.
- Downloaded Full/Lite archive SHA-256: `d9ea0b81cd38918c3a05e7ac46f13be3d202bcf752edb6597e2e7093b20d2f1c`.
- Full debug APK: 31,504,098 bytes; SHA-256 `1af4ea4488aacba6db28ad7ed678d850d4f4ff0bacc653f2e75273a355dfc930`.
- Lite debug APK: 10,905,906 bytes; SHA-256 `074c40810869d40f25fce39a6de0b44ab457eb50b905b29d907f2d2f9a779533`.
- APK hashes/sizes independently match the downloaded archive, diagnostics `apk-metadata.txt` and supply-chain `SHA256SUMS`. Build evidence ties them to source `112e4dbe94bca51975d0beaebeabbab14a146a21`, run `52052733399`, Build396 metadata, 318 CycloneDX components and zero OSV findings. DEBUG_TEST_ONLY only; not production signed or device accepted.

## Current-main open PRs

### PR #348 — documentation freshness and reconciliation
- Open, non-draft; branch `chore/docs-audit-mainline-20261227`; observed head `ebd9f486863d30bc926546ced76d145e814b2713`; base `112e4dbe94bca51975d0beaebeabbab14a146a21`; 52 ahead / 0 behind; 12 changed files.
- Exact-head Android Full/Lite `52144965082`, Docs Hygiene `52144965130`, and Agent Continuity `52144965078` all COMPLETED SUCCESS on `ebd9f486863d30bc926546ced76d145e814b2713`. Android job completed successfully; Full/Lite debug APK archive artifact `17991411585`, diagnostics `17991476301`, source archive `17991476245`, supply-chain evidence `17990638491`. These are branch CI artifacts, not release or device acceptance.
- Independent review/approval remains pending. Live review query returned no submitted reviews or inline threads. Do not merge.

### PR #349 — A2A connected-agent workspace
- Open draft, mergeable; branch `feature/a2a-agent-workspace-current-main-20261227`; head `fb6fb888ec6b308be1451ddea5df03a8332b3397`; base `112e4dbe94bca51975d0beaebeabbab14a146a21`; 21 ahead / 0 behind; 18 changed files.
- Android Full/Lite `52061713347`, process-death/no-replay `52061713290`, Docs `52061713355`, Continuity `52061713289` all PASSED on the exact head. Artifacts: APK `17957018709`, diagnostics `17957417903`, source `17957905571`, supply chain `17957875331`.
- No review submissions or inline threads are recorded. Keep draft pending independent security/code review and owner Galaxy S23 acceptance.

### PR #350 — OpenRouter OAuth exact-state repair
- Open draft, mergeable; branch `security/openrouter-oauth-exact-state-mainline-20261227`; head `99a9795a14981863d9784c8b1eeaad3cfc10e018`; base `112e4dbe94bca51975d0beaebeabbab14a146a21`; 3 ahead / 0 behind; 3 changed files.
- Android Full/Lite `52080655631` (job `161036326182`), Continuity `52080655642` (job `161036326526`), Docs `52080655746` (job `161036326696`) all PASSED. Artifacts: APK `17964604222`, diagnostics `17964604215`, source `17965008248`, supply chain `17964913664`.
- Exact byte comparison and regression tests cover whitespace, case, truncation, extension and missing state. This does not fix callback-sender authentication or token lifecycle. No independent review; keep draft.

### PR #351 — OpenRouter null-pricing fail-closed repair
- Open draft, mergeable; branch `security/openrouter-null-price-fail-closed-20261227`; head `7ec3c3f07a0718d603f3a7c0b530091a36c00fe0`; base `112e4dbe94bca51975d0beaebeabbab14a146a21`; 3 ahead / 0 behind; 3 changed files.
- Android Full/Lite `52088780476` (job `161062336042`), Continuity `52088780532` (job `161062336156`), Docs `52088780508` (job `161062336068`) all PASSED. Artifacts: APK `17968392470`, diagnostics `17969090525`, source `17967774625`, supply chain `17968677445`.
- Explicit null or unparseable additional pricing fields now classify as UNKNOWN rather than FREE. No independent review; keep draft.

## External coding-agent coordination

- Owner-directed FreeAI Android/UI and OpenHands provider/runtime/auth audits are specified in PR #320 comment `8125964210`, including isolated branch expectations, forbidden files, acceptance tests and stop/report conditions.
- **Neither audit has attributable execution evidence yet.** Historical FreeAI-named branches exist, but no new audit branch/commit/PR/report was found. No OpenHands-named branch was found. Do not claim either agent started.
- PR #283 remains a large divergent source (current comparison to main: 1,214 ahead / 34 behind; 201 changed files). All 18 of PR #349's changed files overlap #283's changed-file set, including MainActivity, A2A workspace, pairing, delegation, journal, task client and tests. Preserve #283; do not merge wholesale or assign duplicate ownership. Preserve it; do not merge wholesale or assign overlapping implementation. The previous handoff's statement that FreeAI was actively executing is not supported by current evidence and is superseded.

## Additional source reconciliation

- Issue #252's original global `maxNumTokens=2048` override is absent from current main. `LocalEngineHolder.kt` now leaves artifact-declared KV-cache metadata intact. A source-evidence comment was posted (`8125982861`); the explicit regression assertion and physical-device multi-turn inference acceptance remain outstanding, so the issue stays open.
- Current main's first-run setup contains a direct 347 MB starter-model download choice, verified download flow, explicit mobile-data choice, cancellation/progress handling and a separate model-guide close action. Download success alone is not runtime acceptance.
- Issue #249's current-main OAuth audit confirms additional gaps: custom `aetherai://` callback is not among OpenRouter's documented HTTPS/localhost choices; the exchange parser drops optional `user_id`; the authorization URL omits bounded expiry/spend-limit prefill and defaults are no limit/no expiry; setup guidance's zero-dollar suggestion conflicts with the documented positive-limit requirement. PR #350 only repairs exact state comparison. OpenHands must audit these before one isolated fix. Official references: https://openrouter.ai/docs/guides/overview/auth/oauth and https://openrouter.ai/docs/api/api-reference/o-auth/exchange-auth-code-for-api-key. Issue comment: `8126118232`.
- The OpenRouter chat Free Only route was rechecked on main with tests: owner-confirmed BYOK exclusion, provider `only` allowlist, zero prompt/completion/request/image caps, paid/UNKNOWN route blocking and account-scoped quota checks are present. Keep these guards intact while auditing auth.

## Next actions

1. Obtain independent review and approval for #348; do not merge without it.
2. Obtain independent security/code reviews for #349, #350 and #351; resolve findings and rerun exact-head checks if any commit changes.
3. Obtain attributable FreeAI and OpenHands audit branches/commits before assigning their one isolated fixes; preserve existing file ownership.
4. Complete the #252 regression assertion and owner-device inference acceptance without overlapping #283 or replacing Build380.
5. Arrange owner Galaxy S23 acceptance for current Build396 and #349 when ready. CI success is not device acceptance.

No merge, production signing, release, secret/protection change or Build380 installation change was performed.
---

## Historical queue — superseded by the 2026-12-27T05:00:00Z live checkpoint

### PR #337 — documentation freshness and provenance gate
- Pre-checkpoint head `bd7b0290299ad0afd0cfd359f8d582f243a15d82`; Android `52048227946`, Docs `52048228146`, Continuity `52048227934` all passed.
- The checker validates exact run SHA, PR association, base/head branch, expected workflow path, main ancestry and merge-commit ancestry; it fails closed on malformed state.
- Independent review/approval is pending. Do not merge until an eligible independent approval and fresh post-checkpoint exact-head checks pass.

### PR #344 — OpenRouter OAuth state validation
- Head `d3ef21ac183759a473231120200232c0cbba0872`; Android `52030317744`, Docs `52030317725`, Continuity `52030317698` all passed.
- Scope is exact opaque UTF-8 state comparison using constant-time byte comparison. Callback URI safety, callback-sender identity and key lifecycle remain separate issue #249 work.
- CodeRabbit's review was COMMENTED with no actionable findings, not APPROVED. Independent security approval remains pending.

### PR #345 — Development Manager and recovery snapshot
- Head `0e242becea5fbe0bb8901cdba7caa3892ead21ea`; Android `52047556384`, Docs `52047556330`, Continuity `52047556380`, Recovery Snapshot `52047556390`, and process-death/no-replay `52047556395` all passed.
- The manager is read-only and binds required checks to exact workflow name and file path. Independent review remains pending; no merge is claimed.

### PR #346 — Gemini autonomous engineering worker
- Head `1ed8a6a309a8b4c2bdd4ff5dcdc3ab7e4f4446cf`; Android `52048600020`, Docs `52048600009`, Continuity `52048600057`, and worker/publisher contract `52048600022` all passed.
- Parent includes publisher safeguards for symlinked parent directories, symlink files and non-regular proposal paths before staging.
- PR remains DRAFT and disabled. Independent security review and owner verification of Gemini credential authorization/billing remain mandatory. No worker cycle has been enabled or dispatched.

### PR #313 — publisher security child
- Closed unmerged as superseded by #346. Its old-base implementation must not be merged independently; the hardened parent now contains the publisher safeguards and expanded contract tests. Historical evidence is retained.

### PR #283 — Jarvis connected agents and GUI
- Head `e8218b77dc980782f126098adcf6428d6116b8bc`, based on feature branch `feature/unified-capability-catalog` at `a787dcda3f553d82d45d89d251662c17b59766af`, not current main.
- Android `51748265858`, process-death/no-replay `51748266064`, Docs `51748265976`, and Continuity `51748265898` passed on that head.
- PR is DRAFT. Current-main comparison is divergent (merge base `8e5f8c990de392563c1bb99f6de516f4b7915c40`, 1,214 commits ahead / 4 behind); its 55-file mixed diff must not be merged wholesale. Preserve the UI/A2A work and selectively port it to a clean current-main branch with dependencies and exact-head tests.

### PR #332 — SMS provider-attempt privacy
- Implementation is integrated through #210 into main. Independent privacy review and owner Galaxy S23 acceptance remain pending; CI is not physical-device acceptance.

## External-agent attribution
- OpenHands: no attributable acknowledgement, branch, commit, PR or audit report is visible for the Dec 26 #249 runtime/auth audit.
- FreeAI: no accepted source-verified report branch, commit or PR is visible for the Dec 26 #225/#283 UI audit. Do not infer private agent progress.

## Next actions
1. Obtain eligible independent reviews/approvals for #337, #344 and #345; obtain independent security approval for #346.
2. Keep #346 DRAFT/disabled until the owner verifies Gemini credential authorization and billing state.
3. Selectively port #283's intended Jarvis/A2A UI work onto a clean branch from current main; preserve the original branch and all unique functionality.
4. Complete independent privacy review and Galaxy S23 acceptance for #332.
5. Preserve Build380; do not treat debug CI artifacts as a replacement, production release or device acceptance.

---



---

## Historical checkpoint — 2026-12-26T17:33:36Z (superseded by the current checkpoint above)

**Main SHA:** `744cdba207ae6064b1c4228785a5c06ac81db9f6`. **Integrated application:** Build396 / `1.10.342` / versionCode `396`. PR #218's Coroutines 1.11.0 update is merged at `744cdba207ae6064b1c4228785a5c06ac81db9f6`. Build380 remains the protected working installation; Build396 artifacts are debug/test-only, not device acceptance or production release.

**Latest owner direction pointer:** branch `chore/docs-freshness-gate-20261224`, source commit `82a0bbb8c16ca320cd270de4ead7065d4dcdc8f2` (PR #337). This commit carries the latest owner-authorized documentation and workstream direction; the current review-fix commit will descend from it.

## Mainline
- PR #210 Build396 integration remains at `d01483a7703d05338029a2b28957d03ad67d02b4`; PR #218 merged Coroutines 1.11.0 at `744cdba207ae6064b1c4228785a5c06ac81db9f6`. Build396 version metadata is unchanged.
- Main push after #218: Docs Hygiene `51981935275` passed; Agent Recovery Snapshot `51981935271` passed; Android Full/Lite `51981935280` remains in progress.
- Build380 remains protected. Build381 recovery history remains preserved.

## Development Manager — PR #311
- Current synchronized head `fe56be77a863eba10f4048395c6c1e6ac45e0b0f`, base main `744cdba207ae6064b1c4228785a5c06ac81db9f6`, 22 ahead / 0 behind.
- Child #329 merged at `76ecadff3160b7b8d9018b2b48beb32d517f9376`; child #342 merged at `0e550dfd72c14e44dcf070845d2d1d77a31725a4`.
- Exact-head Docs `51982024427`, Continuity `51982024371`, Recovery Snapshot `51982024369` passed; Android `51982024377` and process-death `51982024372` are running.
- Independent approval remains unavailable: CODEOWNERS names only `@rjmjr69`, who authored this PR.

## Documentation freshness — PR #337
- Active PR #337 source baseline before the review-fix commit: `82a0bbb8c16ca320cd270de4ead7065d4dcdc8f2`; base main `744cdba207ae6064b1c4228785a5c06ac81db9f6`, 138 ahead / 0 behind.
- Previous baseline runs on `82a0bbb`: Docs `51982624072` and Continuity `51982624089` passed; Android `51982624070` was running when review fixes began. Those runs will not be reused as proof for the review-fix head.
- The review-fix adds validation that every recorded workflow run belongs to candidate PR #337 and carries its exact candidate head. The candidate ledger is reset to unverified for the new code head; fresh checks are required.
- CodeRabbit's earlier review also identified stale historical checkpoint headings, process-registry PR associations and sentinel-count wording; these are being reconciled in this commit.

## Jarvis / connected agents — PR #283
- Head `e8218b77dc980782f126098adcf6428d6116b8bc`; base `feature/unified-capability-catalog-20261216`, not main. Preserve unique GUI/A2A functionality and do not wholesale merge.
- FreeAI owns Android/UI audit and one isolated UI fix. OpenHands owns provider/authentication/routing audit and one isolated runtime fix. No attributable new child branch/commit/PR evidence has been found; do not infer private agent progress.

## Dependency branches
- #218 Coroutines 1.11.0 merged at `744cdba207ae6064b1c4228785a5c06ac81db9f6` after owner approval and exact-head Android/Docs success.
- #216 org.json 20261213 and #220 AndroidX Browser 1.10.0 are synchronized with main and have owner approvals; Docs passed, Android checks remain in progress.
- #217 Kotlin 2.5.0 remains stale-base/unmergeable. #219 AGP 9.5.3 failed source verification; coordinate wrapper/guard repair before reconsideration.
- #312/#313 remain drafts pending owner-controlled secret authorization and independent security review. #320/#326 have shared-document overlap; reconcile after #337/#311.

## Next action
Run fresh exact-head Docs Hygiene, Agent Continuity and Android Full/Lite validation on the PR #337 review-fix commit. Expected result: all three pass and each recorded workflow run is verified as belonging to PR #337 at the same candidate head. Stop on any failed gate or missing PR association; do not merge without eligible independent approval.

---





## Historical checkpoint — 2026-12-25T20:11:21Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated app:** Build378 / `1.10.324` / versionCode `378`. Preserve installed Build380 and Build381 recovery history.

## PR #210 — Build380 integration parent
- Exact head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind; all five exact-head gates passed: Android `51838113810`, process-death `51838113781`, Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775`.
- Build396 Full/Lite debug candidate: `com.aetherai.app`, versionName `1.10.342`, versionCode `396`, DEBUG_TEST_ONLY, not production-signed. Source evidence commit `b8192b8c1cf5da12113d2c55caa4c494c48263b3` has parents main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d` and PR head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`.
- APK archive `17869428996` SHA-256 `fdb3b84c44579e7484158a6fda30e5e0f8720be1cb567dd1c1f146016373d526`; Full APK 31,504,094 bytes SHA-256 `f332889424d318d418e83b571f2ba371be3ca9d25d7064e102dd0c409804b6dc`; Lite APK 10,905,906 bytes SHA-256 `a3f70fc0fbfb9fe3e7df29d1dc116d386f99a181e81693300fd7864c3f05cdc1`. Diagnostics `17869882102`, supply-chain evidence `17869986540`, source archive `17870155531`, process-death report `17868799316`; downloaded archives and hashes verified.
- Diagnostics: 2,373 tests, 0 failures/errors/skips; lint passed with 203 warnings and 17 hints; OSV 0 vulnerabilities; CycloneDX 318 components. Process-death host report verifies handler_count=1 and review_count=1 after restart; replay rejected.
- Remaining gates: independent review/approval and owner Galaxy S23 acceptance. Build396 shares the app ID with Build380; do not install over the working Build380. No signing/release action.

## PR #311 / #329 — Development manager
- #311 `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Android `51838454064`, Docs `51838454107`, Continuity `51838454164`, Recovery Snapshot `51838454119` all passed.
- #329 `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs `51839070588` and manager-test Recovery Snapshot `51839070724` passed. Review/approval remains open before child integration.

## PR #312 / #313 — Gemini worker and publisher security
- #312 `88c1aeb2129530b316926256780ccce8a162e289`, 62 ahead / 0 behind main. Docs `51840659307`, Continuity `51840659304`, worker contract `51840659343` (12/12) passed; Android `51840659481` still running. Privileged jobs correctly skipped. Draft; GEMINI_API_KEY presence/authorization is owner-controlled and unverified; no secret touched.
- #313 `64da04fbc1a6372109fe1ab1c2969565d93f3b68`, 28 ahead / 0 behind #312. Worker/publisher security `51840683479` (19/19) and Docs Hygiene `51840683481` (45/45) passed. Reserved-output symlink/path traversal guard and control-file integrity checks are implemented. Privileged jobs skipped. Draft; independent security review remains.

## PR #283 — Connected agents / FreeAI
- Head `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind #210. Owner confirms FreeAI is actively executing the authorized UI audit and isolated fix. Preserve its ownership and base; sync only after its child branch/PR and focused tests are published.

## PR #337 — Documentation freshness
- Last verified code/checkpoint head `1f81af2b3ad984252778494aa96698383a6e81f1`, 119 ahead / 0 behind main. Docs Hygiene `51841334694` and Agent Continuity `51841334658` passed; Android `51841334670` remains in progress. This handoff/ledger refresh requires new exact-head Docs/Continuity validation.
- Workflow-name/path binding and process-registry timestamp fixes are implemented. No independent approval is recorded; CodeRabbit's fresh review was skipped.

## Governance dependencies
- #320 remains 11 ahead / 14 behind current #210 and overlaps ACTIVE_HANDOFF/agent-state; reconcile only after parent integration.
- #326 remains 69 ahead / 1 behind main and overlaps #337 in ACTIVE_HANDOFF/ROADMAP/agent-state; sequence after #337.
- #280 Build395 core implementation is superseded by #210; verified Full/Lite LocalEngineHolder and provider-outcome files/tests match, while #210 has newer FreeAI authorization semantics. Preserve #280; do not merge standalone.

## Next actions
1. Finish #312 Android `51840659481` and #337 Android `51841334670`; inspect exact-head failures/artifacts.
2. Obtain independent review/approval for #210, #311/#329, #312/#313 and #337. No open PR is confirmed approved.
3. Preserve FreeAI's active UI work; reconcile #283 after its child handoff and rerun its four gates.
4. Sequence #320/#326 shared documentation after #210/#337; physical Galaxy S23 acceptance remains separate. No production release or signing is authorized.

---

## Historical checkpoint — 2026-12-25T20:08:44Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated application:** Build378 / `1.10.324` / versionCode `378`. The working Build380 installation remains protected; Build381 recovery history remains preserved.

## Build380 integration parent — PR #210
- Exact head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, synchronized with main, 677 ahead / 0 behind. All five exact-head gates passed: Android `51838113810`, process-death `51838113781`, Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775`.
- Build396 Full/Lite debug candidate: versionName `1.10.342`, versionCode `396`, package `com.aetherai.app`, class `DEBUG_TEST_ONLY`, not production-signed. Build evidence source commit `b8192b8c1cf5da12113d2c55caa4c494c48263b3` has parents current main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d` and PR head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`.
- APK archive `17869428996` SHA-256 `fdb3b84c44579e7484158a6fda30e5e0f8720be1cb567dd1c1f146016373d526`; Full APK 31,504,094 bytes SHA-256 `f332889424d318d418e83b571f2ba371be3ca9d25d7064e102dd0c409804b6dc`; Lite APK 10,905,906 bytes SHA-256 `a3f70fc0fbfb9fe3e7df29d1dc116d386f99a181e81693300fd7864c3f05cdc1`. Diagnostics `17869882102`, supply-chain `17869986540`, source archive `17870155531`; all archive digests verified against GitHub and local downloads.
- Diagnostics: 2,373 unit tests, 0 failures/errors/skips; lint passed with 203 warnings and 17 hints; OSV reported 0 vulnerabilities; CycloneDX BOM has 318 components. Process-death host report `17868799316` verifies handler_count=1 and review_count=1 after restart; replay is rejected.
- Remaining gates: independent review/approval and owner device acceptance. Do not replace or uninstall Build380; no release/signing action.

## Development manager — PR #311 and child #329
- #311 head `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind main. Android `51838454064`, Docs `51838454107`, Continuity `51838454164`, Recovery Snapshot/manager tests `51838454119` all passed.
- #329 head `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311. Docs `51839070588` and Recovery Snapshot/manager tests `51839070724` passed. #329 remains a stacked child and needs independent review/approval before integration.

## Gemini worker and publisher security — PR #312 / #313
- #312 head `88c1aeb2129530b316926256780ccce8a162e289`, 62 ahead / 0 behind main. Docs `51840659307`, Continuity `51840659304`, and worker contract `51840659343` (12/12 tests) passed; Android `51840659481` remains in progress. Privileged agent/publisher jobs were skipped on the PR event. This remains draft; `GEMINI_API_KEY` presence/authorization is owner-controlled and unverified; no secret was inspected or changed.
- #313 head `64da04fbc1a6372109fe1ab1c2969565d93f3b68`, 28 ahead / 0 behind #312. Worker/publisher security contract `51840683479` passed 19/19 tests, Docs Hygiene `51840683481` passed 45/45. Reserved-output symlink/path-traversal guard is in source and regression tests. Privileged jobs were skipped. Draft; independent security review and owner secret verification remain required.

## Connected agents — PR #283 / FreeAI
- #283 head `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind #210. Owner confirms FreeAI is actively executing its authorized Android/UI audit and one isolated fix. Preserve its exact branch base and UI file ownership; do not duplicate. Sync #283 only after its child branch/PR and focused test evidence are published.

## Documentation freshness and governance — PR #337 / #320 / #326
- #337 head at last verified checkpoint `838682b390749390dfe5fa41f08db423ba6c3a9b`; Docs `51839739442` and Continuity `51839739462` passed; Android `51839739448` remains in progress. This handoff/ledger update requires new exact-head Docs/Continuity validation. Workflow-name/path binding and process timestamp fixes are implemented.
- #320 remains 11 ahead / 14 behind current #210 and overlaps `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json`; defer shared-doc reconciliation until parent integration.
- #326 remains 69 ahead / 1 behind main and overlaps #337 in handoff, roadmap and agent-state; sequence after #337 and reconcile shared docs.
- #280 Build395 is superseded for core implementation by #210: Full/Lite LocalEngineHolder and provider-outcome files/tests match; #210 has newer FreeAI authorization decision semantics. Preserve #280 history; do not merge standalone.

## Next sequence
1. Finish #312 Android `51840659481` and #337 Android `51839739448`; inspect exact-head artifacts and failures, if any.
2. Obtain independent review/approval for #210, #311/#329, #312/#313 and #337. No open PR is currently confirmed approved.
3. Preserve FreeAI's UI work until its isolated child handoff, then reconcile #283 against #210 and rerun four gates.
4. Sequence #320/#326 shared documentation after the current parent/freshness work. Physical Galaxy S23 acceptance remains a separate owner action; no production release is authorized.

---

## Historical checkpoint — 2026-12-25T19:55:46Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated application:** Build378 / `1.10.324` / versionCode `378`. Preserve the working Build380 installation and Build381 recovery history.

## Build380 integration parent — PR #210
- Exact head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`; synchronized with main, 677 ahead / 0 behind.
- Docs Hygiene `51838113671`, Agent Continuity `51838113757`, Release validation `51838113775`, and process-death/no-replay `51838113781` passed on this exact head. Android Full/Lite `51838113810` remains in progress.
- Process-death artifact `17868799316` (`NOUS-Build380-process-death-host-test`) downloaded and verified: ZIP 619 bytes, SHA-256 `b4a71bb1c4d86242918b567dd2a1d3f70673b18cf32aa278d61fab132f053054`. Its host log confirms a fresh process was started, the consequential handler and review counts remained 1, and the replay attempt was rejected (`status=UNAVAILABLE`, `replay=true`).
- No independent approval or Galaxy S23 acceptance yet. Android Full/Lite is the remaining #210 CI gate before review/merge readiness.

## Other active streams
- #283 / FreeAI: head `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind #210. Owner confirms FreeAI is actively executing the authorized UI audit/fix. Preserve its files/base; sync after its child branch/PR is published.
- #311: head `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Docs, Continuity and Recovery Snapshot passed; Android `51838454064` still running.
- #329: head `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs `51839070588` and manager-test Recovery Snapshot `51839070724` passed.
- #337: head before this ledger update `9b5882d687f8e61563b4826e70847a737f50783d`; Docs `51839383817` and Continuity `51839383897` passed; Android `51839383829` remains in progress. This checkpoint update requires new exact-head Docs/Continuity validation.
- #320 remains 11 ahead / 14 behind current #210 with overlap in ACTIVE_HANDOFF and agent-state; #326 remains 69 ahead / 1 behind main and shares ACTIVE_HANDOFF/ROADMAP/agent-state with #337. Reconcile only in the documented sequence.

## Next exact actions
1. Finish #210 Android Full/Lite run `51838113810`; inspect reports/artifacts and record exact provenance.
2. Finish #311 Android run `51838454064`; #329 manager tests and Docs are already passed, but independent review/approval remains.
3. Preserve FreeAI's UI ownership; after its child handoff, sync #283 with current #210 and rerun its four gates.
4. Finish #337 Android/Docs/Continuity on the latest checkpoint head and obtain independent review/approval.
5. No merge until all applicable exact-head gates and required review pass; device acceptance remains separate.

---

## Historical checkpoint — 2026-12-25T19:52:44Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated app:** Build378 / `1.10.324` / versionCode `378`. Preserve the working Build380 installation and Build381 recovery history.

## Build380 parent — PR #210
- Head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`; main synchronized, 677 ahead / 0 behind. Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775` passed. Android `51838113810` and process-death `51838113781` remain in progress on this exact head. No independent approval or Galaxy S23 acceptance.

## Connected agents — PR #283 / FreeAI
- Head `e8218b77dc980782f126098adcf6428d6116b8bc`; 543 ahead / 7 behind the current #210 parent. Owner confirms FreeAI is actively executing its authorized UI audit and one isolated fix. Preserve its branch base and UI files; wait for the child branch/PR before synchronizing #283. Do not duplicate its work.

## Development manager — PR #311 and child #329
- #311 head `717fc7a06dd71e6852cdf1021b20d979b9264f3d`; 17 ahead / 0 behind main. Docs `51838454107`, Continuity `51838454164`, Recovery Snapshot/manager tests `51838454119` passed; Android `51838454064` remains in progress.
- #329 head `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`; 16 ahead / 0 behind #311. Docs Hygiene `51839070588` and Recovery Snapshot/manager regression suite `51839070724` passed. It preserves A2A process-death path filters and current Gradle setup action v6.5.0. No independent approvals recorded.

## Documentation freshness — PR #337
- Head before this ledger refresh: `ea0523b35835f77342c4a1729afe35ddc96ff0f1`; Docs `51839191509` and Continuity `51839191521` passed; Android `51839191548` remains in progress. This ledger update requires fresh exact-head Docs/Continuity and Android validation.
- Checker now binds each check name to a fixed workflow path; regression test rejects swapping both run ID and path. Process registry uses actual GitHub job start times and stable job IDs. Six historical run states have been reconciled.

## Governance and fleet sequencing — PR #320 / #326
- #320 head `440e13316baa42146e0cca31d5ac331a59513506` remains based on old #210 SHA `21bc8767218881974f54a7e0cded1f83f88cdfd3`; against current parent it is 11 ahead / 14 behind. Its changed-file set overlaps current #210 in `docs/ACTIVE_HANDOFF.md` and `docs/agent-state.json`; do not blindly sync. Reconcile after #210 integration while preserving fleet policy/research/work queue.
- #326 head `773a4fd09814613e75431d682b28c022689c583e` is 69 ahead / 1 behind main and overlaps #337 in `docs/ACTIVE_HANDOFF.md`, `docs/ROADMAP.md`, and `docs/agent-state.json`. Sequence after #337 and reconcile those shared docs before independent validation/review.
- Older drafts #230, #232 and #223 remain preserved but stale; #233, #221 and #339 are confirmed merged at their recorded merge SHAs; #222 is closed unmerged. No stale branch was deleted.

## Next sequence
1. Finish #210 Android and process-death exact-head gates; inspect any concrete failure and rerun affected gates.
2. Finish #311 Android; #329 manager tests and Docs have passed. Obtain independent review/approval before main integration.
3. Preserve FreeAI's UI scope until its child branch/PR and focused tests appear; then sync #283 to current #210 and rerun four gates.
4. Finish #337 exact-head Android/Docs/Continuity after this ledger refresh; secure independent approval.
5. Reconcile #320/#326 shared documentation only in the planned order. After any application merge, verify main CI, APK provenance/metadata/checksums; Galaxy S23 acceptance remains an owner action.

---

## Historical checkpoint — 2026-12-25T19:50:59Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated app:** Build378 / `1.10.324` / versionCode `378`. Preserve working Build380 and Build381 recovery history.

## Integration parent — PR #210
- Head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`; synchronized with main, 677 ahead / 0 behind. Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775` passed; Android `51838113810` and process-death `51838113781` remain in progress on this exact head. No approval or device acceptance.

## Connected-agent child — PR #283 / FreeAI
- Head `e8218b77dc980782f126098adcf6428d6116b8bc`; 543 ahead / 7 behind current #210 parent. Owner confirms FreeAI is actively executing the authorized UI audit/fix. Preserve its exact base and UI file ownership; do not duplicate. Sync #283 only after FreeAI publishes its child work.

## Development manager — PR #311 and child #329
- #311 head `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind main. Docs `51838454107`, Continuity `51838454164`, Recovery Snapshot `51838454119` passed; Android `51838454064` remains in progress.
- #329 latest head `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311. It preserves A2A-specific process-death paths and the Gradle v6.5.0 pin; its documentation now accurately describes workflow path filters. Docs Hygiene `51839070588` passed; Recovery Snapshot/manager tests `51839070724` are in progress.

## Documentation freshness — PR #337
- Checker binds supported check names to immutable expected workflow paths; the new regression rejects swapping both run ID and path. Process-registry job start times are now exact. Six historical stale run entries have terminal conclusions, and #311/#329 validation runs are recorded with job IDs.
- Latest source/checkpoint head before this refresh: `2a7d696bc4ab273e14c53cb2a238b522f646bd69`; Docs Hygiene `51838859798` and Continuity `51838859758` passed. This ledger/handoff refresh requires new exact-head checks. CodeRabbit has not produced a fresh approval; its Verify billing notice and incremental-review behavior prevent treating old COMMENTED reviews as approval.

## Next actions
1. Finish #210 Android and process-death checks; repair concrete failures only, rerun affected exact-head gates.
2. Finish #311 Android CI and #329 recovery snapshot/manager tests; get independent review before main integration.
3. Preserve FreeAI's UI ownership until its isolated branch/PR and tests are published; then reconcile #283 with the current #210 parent and rerun four gates.
4. Finish #337 exact-head Docs/Continuity after this checkpoint update; secure independent approval.
5. After application merge, verify exact-main CI and APK provenance/metadata/checksums; Galaxy S23 acceptance remains an owner action.

---

## Historical checkpoint — 2026-12-25T19:47:22Z

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last integrated application:** Build378 / `1.10.324` / versionCode `378`. Preserve the working Build380 installation and Build381 recovery history.

## Integration parent — PR #210
- Current head: `195ff3498b1b65ba4c30dc93c7daba90e6c57231`; main ancestor, 677 ahead / 0 behind.
- Mainline workflow synchronization committed; current process-death workflow keeps stacked-PR triggering, Gradle setup-gradle v6.5.0 pin, persistence test path filters, and Build380 artifact label.
- Exact-head Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775` passed. Android Full/Lite `51838113810` and process-death `51838113781` remain in progress. Earlier SHA checks are historical.
- Independent approval and Galaxy S23 acceptance remain open. No merge or release.

## Connected-agent work — PR #283 / FreeAI
- PR #283 remains at `e8218b77dc980782f126098adcf6428d6116b8bc`, now 543 ahead / 7 behind #210. The owner confirms FreeAI is actively executing the authorized Android/UI audit and isolated fix. Preserve its ownership, child-branch base and UI files; do not duplicate its work.
- After FreeAI publishes its child branch/commit and focused test evidence, reconcile #283 with #210 `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, selectively merge overlapping MainActivity/workflow/continuity changes, then rerun Android Full/Lite, process-death, Docs and Continuity on one exact head.
- OpenHands remains assigned to the separate provider-outcome policy audit; no OpenHands-authored public commit/branch/PR has been found. Do not infer private execution state.

## Development manager — PR #311 and child #329
- PR #311 synchronized with main at `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind. Docs Hygiene `51838454107` and Continuity `51838454164` passed; Android Full/Lite `51838454064` remains in progress; Recovery Snapshot `51838454119` passed.
- PR #329 synchronized with #311 at `c539c406a7f30c028f2c2ace61df5a978ee8b32e`, 15 ahead / 0 behind. It preserves A2A-specific path filters and current Gradle action pin. Docs Hygiene `51838541335` passed. No independent approvals are recorded for either PR.

## Documentation freshness — PR #337
- Checker now maps each recognized check name to its fixed expected workflow path; it no longer trusts a ledger-supplied path when both run ID and path are swapped. A regression test covers that exact swap.
- Corrected process_registry started_at values to actual GitHub job start times and added the synchronized #311/#329 validation runs with exact job IDs.
- Previous exact-head Android/Docs/Continuity runs on `bfe40750620ffdf640a9e2b23314c617b8f2471e` are stale after these fixes. New exact-head CI must pass before merge. Three outdated review threads and the current inline workflow-identity thread are resolved; CodeRabbit's latest general review reported the two findings now addressed. Fresh independent approval is still not recorded.

## Next sequence
1. Finish #210 Android and process-death gates; repair only concrete failures and rerun affected exact-head checks.
2. Finish #311 Android CI and #329 review/validation; obtain independent approval before merging either into main.
3. Preserve FreeAI's current UI work and wait for its actual GitHub child handoff before reconciling #283.
4. Finish #337 exact-head Android/Docs/Continuity validation and obtain independent review/approval.
5. After an application merge, verify exact main SHA CI, APK provenance, package/version metadata, sizes and hashes. Physical Galaxy S23 acceptance remains a separate owner action.

---

## Historical checkpoint — 2026-12-25T19:42:53Z

**Current main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. **Last verified integrated app:** Build378 / `1.10.324` / versionCode `378`. Preserve the owner's working Build380 installation and all Build381 recovery history; no uninstall or replacement is authorized.

## Active integration parent — PR #210
- Branch: `feature/unified-capability-catalog-20261216`; exact head: `195ff3498b1b65ba4c30dc93c7daba90e6c57231`; base main: `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; GitHub compare: 677 ahead / 0 behind; current main is an ancestor through a two-parent synchronization commit.
- The synchronization commit reconciles `.github/workflows/agent-process-death.yml`: retains stacked-PR validation, adopts current main's pinned Gradle setup-gradle v6.5.0, includes the persistence test paths in PR filtering, and preserves the Build380 artifact label.
- Exact-head checks: Android Full/Lite run `51838113810` pending; process-death/no-replay `51838113781` in progress; Docs Hygiene `51838113671` success; Agent Continuity `51838113757` success; Release validation `51838113775` success. Earlier checks on `6dfe122e` are historical and do not validate this new head.
- PR #210 remains open. Fresh independent approval and owner Galaxy S23 acceptance remain required. Do not equate passing CI with device acceptance or release readiness.

## Connected-agent child — PR #283 / FreeAI
- PR #283 remains at `e8218b77dc980782f126098adcf6428d6116b8bc`, stacked on #210; it is now 543 ahead / 7 behind the synchronized parent. Its old exact-head checks are not sufficient for the synchronized tree.
- The owner confirms FreeAI is actively working under the authorized process. FreeAI owns the Android/UI audit and one isolated UI fix; preserve its assigned child-branch base and owned files. Do not duplicate or edit its UI scope. Record its contribution only from the branch/commit/PR and tests it publishes.
- After FreeAI reports/pushes the isolated child, reconcile #283 with #210 head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, selectively resolve the MainActivity/shared-file overlap, and rerun Android Full/Lite, process-death, Docs Hygiene and Agent Continuity on one exact #283 head.

## Documentation freshness — PR #337
- Exact head before this checkpoint refresh: `f2011812f96ecc0e41cb8015cf784c1ccc9fa4bb`; its Android, Docs and Continuity checks passed on that SHA. This checkpoint update changes the ledger/handoff/roadmap and therefore requires new exact-head validation.
- Three outdated inline review threads were resolved after source/test verification. One current workflow-identity thread remains open; a fresh independent CodeRabbit review was requested. No approval is recorded.

## External-agent coordination
- FreeAI: actively working per owner confirmation; wait for GitHub evidence before recording code/test completion. No changes by coordinator to FreeAI-owned UI files.
- OpenHands: runtime/provider audit assignment remains separate; no public branch/commit/PR evidence found in this checkpoint. Do not claim it is running. Continue independent non-overlapping work.

## Continuity correction
- Six stale process_registry entries were reconciled against live GitHub run state: `49668097053` success; `49699092316` cancelled; `49699616290` failure; `51727342937` cancelled; `51727563611` failure; `51727563557` cancelled. Exact run IDs and historical SHAs are retained.
- The five new #210 exact-head runs above are recorded in `docs/agent-state.json` with current states.

## Next executable actions
1. Finish #210 Android Full/Lite and process-death exact-head gates; inspect failed steps/logs if either fails.
2. Obtain independent review/approval for #210; then merge only after all current-head and integration gates pass.
3. Preserve FreeAI's child branch; once delivered, sync #283 to the newly current parent and rerun its four gates.
4. Finish #337 review and exact-head validation after this checkpoint update; merge documentation policy only with independent approval.
5. After any application merge, verify exact resulting main CI, APK artifact provenance/metadata/checksums; device acceptance remains a separate owner action.

---

## Historical checkpoint — 2026-12-25T08:38:53Z

- Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app Build378 / versionName `1.10.324` / versionCode 378. Build380 remains the protected owner-installed working build.
- Parent integration PR #210 current head `6dfe122e5b989ff5956677a970061f59acfe7bdc`, 675 ahead / 1 behind main. Five exact-head gates passed: Android Full/Lite `51746955321`, process-death `51746955258`, Docs Hygiene `51746955257`, Agent Continuity `51746955372`, and release validation `51746955296`. Fresh independent approval and Galaxy S23 owner acceptance remain outstanding; do not merge to main yet.
- Connected Agents PR #283 current head `e8218b77dc980782f126098adcf6428d6116b8bc`; four exact-head gates passed: Android Full/Lite `51748265858`, process-death `51748266064`, Docs Hygiene `51748265976`, and Agent Continuity `51748265898`. It is 543 commits ahead / 4 behind current #210 and must be synchronized with #210 before rerunning all four gates.
- A2A reliability PR #339 was merged into #283 on 2026-12-25 at 07:28:06Z; merge commit `4725d04ba17bc821112580552c00bdf11487123d`. The two-hidden-sentinel rollback invariant, owner-reviewed cleanup, encrypted quarantine tombstones, and fail-closed remote-control checks are now in the #283 branch. This is a stacked-branch merge, not a main merge.
- Documentation freshness PR #337 now includes test-fixture repairs in commit `df75c49aca46c10ba45fca1abbda41f29f40e602` and live ledger synchronization in `533e0e580dc922b1c12c38d7f70f1de9eadf47fe`. New exact-head CI is pending; prior head `fa78d12` Docs Hygiene failed six unit tests because fixtures did not match the checker’s required source-SHA/workflow-path metadata and version token boundary. The branch still needs fresh exact-head validation and independent approval.
- Additional candidates: PR #280 Build395 review repairs passed Android Full/Lite, process-death, Docs and Continuity on head `27ba37f`, but is 5 commits behind main and lacks approval. PR #311 development manager passed Android, Docs, Continuity and Recovery Snapshot on head `959d956`, but is 5 behind main and lacks approval; child PR #329 has Docs and Recovery Snapshot passing on `3cad56f`.
- No main feature merge, new APK, signing, or Galaxy S23 acceptance is claimed. Preserve the installed Build380; Build378 remains the last verified integrated release baseline.
- Next: finish PR #337 current-head validation; synchronize #283 to #210 and rerun exact-head gates; request independent review; complete owner-device acceptance before main integration.
---

## Historical checkpoint — 2026-12-25T04:51:24Z

- Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app Build378 / 1.10.324 / versionCode 378. Build380 remains protected.
- Parent PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main; five exact-head gates passed. Independent approval and Galaxy S23 acceptance remain outstanding.
- Connected Agents PR #283 head `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity passed.
- A2A child PR #339 current head `eda8b260821a003ee9e471d842ce8789aa9f2835`, 69 ahead / 0 behind #283. Rollback cleanup retains two hidden `IDENTITY_AMBIGUOUS` legacy rows per identity because the previous coordinator rejects only multiple matches. Quarantine cap is 128 identities; journal capacity is 280 rows (24 active + 256 sentinel rows). Exact-head runs 51727337626 Continuity (queued), 51727337634 Docs (queued), 51727337638 Android Full/Lite (pending), 51727337608 process-death (pending); validation mirror #340 must not be merged.
- PR #337's docs checker now validates only active checkpoint facts, exact workflow head and live conclusion, requires run IDs for claimed success, and checks live main on PR/main-push events. Validation mirror #341 is the current exact-head CI route; do not merge it.
- Dropbox continuation handoff, master handoff, Control Center and roadmap are refreshed at 2026-12-25 04:50 UTC (revisions 180, 268, 321, 248 respectively); Build History revision 213 unchanged.
- Next: finish #339 exact-head gates and independent review; integrate #339 into #283 and rerun; sync #283 with #210 and rerun parent gates. No main merge, new APK, signing or device acceptance is claimed. Protect Build380.

---

## Historical checkpoint — 2026-12-25T04:43:18Z

- Main is `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app remains Build378 / 1.10.324 / versionCode 378. Build380 remains the protected owner-installed baseline.
- Parent PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2` is 672 ahead / 1 behind main. Exact-head Android Full/Lite `51702095219`, process-death/no-replay `51702095335`, Docs `51702095246`, Continuity `51702095270`, and release validation `51702095225` passed. Fresh independent approval and Galaxy S23 acceptance remain outstanding.
- Connected Agents PR #283 head `875d8046f440fb1d3ba4dc346060142642faf4fd` passed Full/Lite, process-death, Docs and Continuity. Three A2A review findings are being addressed by child PR #339.
- Draft PR #339 current branch head `455a6dd029dd844064f9872b64ef44f0f5b74c81` is 53 ahead / 0 behind #283. Docs Hygiene `51725885315` and Agent Continuity `51725885306` passed; Android Full/Lite `51725885312` and process-death/no-replay `51725885346` are still running. Its source changes persist ambiguous rows before encrypted tombstones, preflight quarantine before remote egress, retain one hidden legacy `IDENTITY_AMBIGUOUS` sentinel for rollback safety, and reserve bounded capacity for 24 active tasks plus up to 256 sentinels.
- PR #337 documentation freshness gate branch is 70 ahead / 0 behind main before this checkpoint update. Its checker now validates facts only in the active checkpoint, verifies each recorded workflow run's exact head and live outcome, requires run IDs for claimed success, and checks live main on PR and main-push events. Fresh exact-head CI is required after these checker changes.
- No merge to main, new APK, release signing or device acceptance is claimed. Next: finish #339 exact-head checks and independent review; integrate #339 into #283 and rerun; synchronize #283 with #210 and rerun; then obtain independent approval and owner Galaxy S23 acceptance before main integration. Protect Build380.

---

## Historical checkpoint — 2026-12-25 03:50 UTC

- Main is `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; mainline app baseline remains Build378 / 1.10.324 / code 378. Build380 remains protected and unchanged.
- Parent PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2` is 672 ahead / 1 behind main. Exact-head Android Full/Lite `51702095219`, process-death/no-replay `51702095335`, Docs Hygiene `51702095246`, Agent Continuity `51702095270`, and release validation `51702095225` all passed.
- Connected Agents PR #283 head `875d8046f440fb1d3ba4dc346060142642faf4fd` passed Full/Lite, process-death, Docs and Continuity. Three review findings remain open pending child integration.
- Draft PR #339 current head `45cb7057b38c608b839e3b021a2feaf2ef12e183` preserves per-row timestamps; stores encrypted persistent identity-quarantine tombstones; binds owner cleanup to exact reviewed group membership; identifies the paired agent; and blocks coordinator refresh/cancel for a single tombstoned identity. Docs `51719709855` and Continuity `51719709709` passed; Android Full/Lite `51719709767` and process-death `51719709769` are running.
- PR #337 docs freshness gate head `8d89bccf407cd96350efae7ef896e62b060ad661`: Docs Hygiene `51703224375`, Agent Continuity `51703224390`, and Android Full/Lite `51703224392` all passed. The branch now records the completed parent gates and the current #339 follow-up head.
- PR #306 is closed as superseded by #338; its branch remains retained for audit.

No mainline merge of #210, production signing, release or new device acceptance is claimed.

---

## Historical checkpoints


## Historical checkpoint — 2026-12-17 20:50 UTC

**Main:** `b2b552d6a85a550773e19326586fdac8844154d2` (PR #212 merged).
**Current test artifact:** Build378 / 1.10.324 / versionCode 378, Full and Lite debug APKs built from this exact main SHA. This is an interim testable mainline build, not Build380.
- Full: 49,988,742 bytes; SHA-256 `5db46d5a00f8a5544be230ad28142444070d5f8520c9f7ceeb765512293b47a4`.
- Lite: 28,952,716 bytes; SHA-256 `34b00ae059b25db4beabb14deb169692ce8cd6d1e2a374f01b3633dd2f57b5e1`.
- Artifact ZIP: 66,914,255 bytes; SHA-256 `a9668d2d805a693f5b174b302f98c21b56bdafb23577c09b7d6b0465c977b717`.
- Source Android CI run `50150690547`: Full/Lite unit tests, lint and APK assembly **passed**. Process-death/no-replay run `50150691065`: **passed**. Recovery snapshot run `50150690518`: **passed**. Docs hygiene and continuity also **passed** on this main commit.
- The APK artifact was downloaded and ZIP contents / per-APK byte sizes / SHA-256 values verified. Physical-device installation and acceptance have not yet been performed.

## Integration queue after PR #212
- #212 merged as `b2b552d6a85a550773e19326586fdac8844154d2`; assistant-role/AppFunctions probe is now on main.
- #204 combined security/restore/credential candidate is mergeable against main; its cancelled Android Full/Lite job was re-run as job `154660559528` and is currently in progress. Do not merge until exact-head Android CI and all required gates pass.
- #210 Build380, #211 FunctionGemma, #221 trusted execution, #222 emulator recovery and #223 SMS/Bluetooth safety have passing historical exact-head CI records but now conflict with main after #212. Reconcile/port changes and rerun exact-head gates; do not force merge.
- #205 Gradle bootstrap, #203 chat/provenance, #201/#200/#199/#195 older security work remain to be reconciled. #201 is superseded by #205; #195/#200 are consolidated in #204. Preserve useful changes, avoid duplicate merges.
- Current open PR count after #212 merge: 12. No other PR is merged by this checkpoint.

## Research update
See [ANDROID_AGENT_RUNTIME_RESEARCH_2026-12-17.md](ANDROID_AGENT_RUNTIME_RESEARCH_2026-12-17.md). Key findings: AICore/Gemini Nano is a device-dependent keyless local route; Gemini Nano 4 function calling is experimental and only proposes tools; ML Kit Agent API is preview and requires eligible Android 14+ devices; LiteRT-LM is a broader optional local runtime with larger model/storage costs; A2A and MCP require explicit trust, authentication and egress controls. Keep NOUS's trusted executor as the only authority for Android actions.

---

# Active NOUS Agent Handoff

**Live checkpoint:** 2026-12-16 02:28 UTC, verified against live GitHub refs, Actions and build artifacts.
**Current main before this timezone-import repair commit:** 7d06a77497857bd26da3e9e8b5d0810e89c4528c. Main docs hygiene and recovery snapshot passed; Android source verification and continuity failed with a missing timezone import in ci/check_agent_state.py. The import is corrected in this commit; rerun all gates on the new SHA.
**Dropbox:** Paper revisions 117/289/216/213 are synced to parent 4426258. Build378 archive remains verified; refresh the Paper checkpoint after main validator repair passes.
**Owner direction:** keep independent workstreams moving; do not wait idle for CI; do not merge without exact-head evidence, current-main reconciliation, independent review and owner authorization.

## Current live integration status

### Mainline baseline
- Latest integrated application remains **Build378**, version **1.10.324**, versionCode **378**, app source b3f969c62f8faea92257b52856cb43a7dbda673f.
- Full APK: 49,988,742 bytes; SHA-256 afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770.
- Lite APK: 28,936,332 bytes; SHA-256 9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8.
- The new process-registry timestamp validator is being repaired after a missing timezone import caused both source verification and continuity validation to fail before tests ran.

### PR #204 — security, restore and credential durability
- Branch integration/pr195-combined-mainline-20261215; exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind.
- Docs hygiene 49699092307 and continuity 49699092247 passed; process-death/no-replay 49699092336 passed.
- Android Full/Lite 49699092316 remains in progress.
- Restore-policy test expectation corrected to IllegalArgumentException, matching Kotlin require() in production.

### PR #205 — bounded Gradle bootstrap hardening
- Branch integration/pr201-gradle-bootstrap-mainline-20261215; exact head 9fd37711a034d828fb7f42f7761f1ac2c8579e41; 55 ahead / 20 behind.
- Android Full/Lite 49699616243, Linux bootstrap 49699616218, Windows bootstrap 49699616260, docs 49699616382 and continuity 49699616310 passed. Process-death/no-replay 49699616290 remains active.
- Android CI produced a PR merge-ref build from source commit e49138fcd9c923a18cf43f834628e50dfbb5f4f1 (parents: main 4426258 and PR head 9fd3771). Full/Lite are debug-only, versionName 1.10.324 / versionCode 378; they are not Build379 or a new GUI release.
- Full APK: 49,988,742 bytes, SHA-256 f47a51a1c9aeb155fb9e1acb1108f95cfd7c2b14d8c09d8994b5c11f7f9c30f3. Lite APK: 28,936,332 bytes, SHA-256 ccfc0c2b45fd0a74bdcde6b8a6a8c9e50b3d2b9a7e24c3a6a6e1c8b2b9a1d7a5.
- All APK ZIP entry payloads match Build378; whole-file hashes differ due signing/ZIP metadata. SBOM contains 296 components; OSV scan returned no findings.
- Gradle diagnostics contain 557 warning lines, primarily AGP/plugin deprecations. Track the upstream toolchain warnings before Gradle 10/11; do not misclassify them as app-source defects.
- Three CodeRabbit inline findings are resolved; independent review/approval remains required.

### Remaining workstreams
- PR #199 parser/archive security: head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind; GitHub mergeable=false / dirty; 17/17 inline review threads resolved; no exact-head CI. Port only minimal coherent parser/archive changes.
- PR #203 chat-first GUI/provider provenance: head 66cbd34c8d130046fe346b9f03823615fd488fc4; 72 ahead / 102 behind; GitHub mergeable=false / dirty; 9/9 inline review threads resolved; latest provider-label sink fix lacks exact-head CI. Port only minimal UI/provenance changes.
- PR #195/#200 are superseded by #204; PR #201 is superseded by #205.
- Branch-protection read remains unavailable (GitHub API 403); do not claim settings were verified or changed.

## Immediate next actions
1. Verify the timezone-import repair with main docs hygiene, continuity and Android source verification.
2. Monitor PR204 Android 49699092316; process-death passed.
3. Monitor PR205 process-death 49699616290; Android, Linux/Windows bootstrap, docs, continuity, SBOM and OSV passed.
4. Reconcile #204 (24 behind) and #205 (20 behind) with current main without overwriting candidate code; rerun exact-head gates after reconciliation.
5. Obtain fresh independent review and authorized approval; resolved inline comments are not approval.
6. Refresh Dropbox Paper after main validator repair passes; keep Build378 as the last verified integrated release until a new mainline Full/Lite build is verified.

---

## Current verified release baseline

- Latest integrated application remains **Build378**, version **1.10.324**, versionCode **378**, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`.
- Build378 exact-main Android CI run `49412900410`; these are the latest verified integrated APKs. No Build379 mainline APK or physical ARM64 acceptance is verified.

## Live mainline checks and continuity repair

Main is currently `4ca8293bb351e2e453e3ef00e3e088be2d470b08`.
- Docs hygiene run `49682219201`: **passed**.
- Recovery snapshot run `49682219141`: **passed**.
- Continuity run `49682219116`, job `153034261917`: **failed** before regression tests because the machine ledger has invalid UTC timestamp formatting, missing candidate fields/invalid status, one unsupported check status, and five GitHub Actions records without job IDs.
- This is a confirmed documentation/ledger defect, not an application failure. The exact validator output is recorded in this checkpoint; repair the ledger and rerun the continuity gate on the resulting main SHA.

## Live integration queue — exact current heads

| PR | Workstream | Exact head | Ahead / behind main | Exact-head validation | State |
|---|---|---|---:|---|---|
| #204 | Combined scheduler/restore/owner-action + credential durability | `5e96edca41d18608c6bd2e4c105258979c13e975` | 53 / 19 | Android run `49672683674` in progress; process-death `49672683600`, docs `49672683601`, continuity `49672683651` passed | Candidate; reconcile 19 main commits, finish Android CI, fresh review/approval |
| #205 | Gradle 9.9.4 bounded POSIX/Windows bootstrap | `c24403cd01cfee14b2476228faeff6af33fe267a` | 41 / 15 | Android `49680568060` passed; Linux `49680568039`, Windows `49680568222`, docs `49680568107`, continuity `49680568003` passed; process-death retry in progress | Candidate; emulator retry, Gradle/Kotlin compatibility disposition, fresh review, mainline reconciliation |
| #199 | HTML/CDATA parser and bounded document extraction | `6a01e1395d7212dcb689efd45cfadd7b53f606e3` | 121 / 97 | No exact-head workflow runs | Blocked; preserve unique parser/archive fixes, reconcile carefully, validate |
| #203 | Minimal chat/progressive route disclosure and provider attribution | `373a990a3425af20c983a007b5bbfe6810eeb308` | 70 / 97 | No exact-head workflow runs; PR currently non-mergeable | Blocked; reconcile UI/provenance scope, validate accessibility and exact head |

Historical PRs #195 and #200 are Draft/superseded by combined candidate #204; do not merge independently. Historical PR #201 is Draft/superseded by #205; do not merge independently.

## Exact-head forensic findings

- PR #204: process-death/no-replay, docs hygiene and continuity all passed on exact head `5e96edc`; Android Full/Lite run `49672683674` remains in progress. No artifacts yet.
- PR #205: Android Full/Lite run `49680568060` passed on exact head and produced branch artifacts: APK archive `16945802979`, diagnostics `16946352483`, supply-chain evidence `16945952884`, source archive `16945623449`. Artifact metadata exists, but APK package/version/size/SHA verification is still pending. These are branch artifacts, not mainline release assets.
- PR #205 process-death initial attempt failed because the emulator lost Android system services (including `settings` and `activity`) and the foreground probe timed out; logs show emulator/ADB instability, not a confirmed NOUS replay assertion. Failed job was rerun; current retry job `153043000529` is in progress on the same exact source head.
- Gradle 9.9.4 remains a compatibility exception with Kotlin 2.4.21; the fully supported Gradle range documented by the project ends at 9.7.0. Require an explicit compatibility disposition and warning review before merge.
- PR #199 and #203 are substantially diverged from main; do not merge wholesale or treat ancestor CI as current evidence.

## Merge and release gates

1. Repair `docs/agent-state.json` and rerun continuity on the resulting main SHA.
2. Continue #204 Android CI and #205 process-death retry; inspect completed logs and artifacts without restarting active jobs.
3. Verify PR #205 APK package/versionCode/variant/size/SHA from its exact-head artifact before calling its branch artifacts verified.
4. Reconcile #204 and #205 with current main's documentation-only commits, then rerun all affected exact-head gates.
5. Obtain fresh independent review; verify required review and status-check protection. Main reports protection enabled but no required status-check contexts were present in the branch metadata.
6. Continue independent #199 parser and #203 UI/provenance reviews while builds run. Do not claim any of these workstreams merged.
7. After an approved merge, verify resulting main SHA, post-merge CI, artifact provenance and hashes. Physical ARM64 acceptance remains separate.

## Next exact action

Repair the machine ledger schema defects listed above, record the live main SHA and exact run/job IDs, then rerun the continuity gate. In parallel, continue monitoring #204 Android CI and #205 process-death retry; do not idle or merge on stale evidence.

---

**Live checkpoint:** refreshed December 15, 2026 against live GitHub refs.  
**Observed main immediately before this documentation refresh:** `bbda83e36e18bd5df429111a09dc4a013f0952fa`; re-fetch main after this checkpoint commit.  
**Owner direction:** continue forensic review, repair confirmed defects, keep independent workstreams moving, and finish validated work into main. Do not wait idle for CI, do not leave new branches parked, and do not claim branch-only work integrated.  
**Authority:** live GitHub refs, current source, exact-SHA workflow evidence and owner instructions. Dropbox is an archive/mirror layer; the current source/documentation mirror is not yet verified against the live main SHA.

## Current verified release baseline

- Latest integrated app: **Build378**, version **1.10.324**, versionCode **378**, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: **49,988,742 bytes**, SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`, package `com.aetherai.app`.
- Lite APK: **28,936,332 bytes**, SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`, package `com.aetherai.app.lite`.
- Build378 Full/Lite Android CI: run `49412900410`; APK sizes and hashes were independently verified. **No Build379 APK is verified.**
- Latest successful process-death/no-replay evidence remains run `49373621544` on older source `cb82bdb343488f97c329a5cf49917a461e891f6c`, not Build378 or current main.
- On main `27f67fe9cda5bda80f819c47f03185b89676bc6b`, Docs hygiene run `49650001823`, Continuity Gate run `49650001652`, and Recovery Snapshot run `49650001722` all passed. Snapshot artifact `16930973342`, SHA-256 `c5f942a1bc8e12acb7411849f55ac886f3b9471bf3bbdaac75b02fef2ad80ab5`, expires 2027-01-14.
- The preceding docs checkpoint `49b36ec9867ed29958ef9ddcb404deb343889aa0` passed Docs hygiene but initially failed Continuity because process_registry entries lacked job IDs. The ledger was repaired; Continuity and Docs hygiene both passed on `27f67fe9cda5bda80f819c47f03185b89676bc6b`. This failure is closed with exact passing evidence.
- Physical ARM64 owner-device acceptance remains pending.

## Live integration queue — observed 2026-12-15 21:20 UTC

| PR | Workstream | Exact head | Ahead / behind main | Review threads resolved / open | Exact-head CI | State |
|---|---|---|---:|---:|---|---|
| #195 | Scheduler, restore and owner actions | `94cb221992057d8f8699b9e807ea92f78c979cfd` | 575 / 67 | 87 / 0 | Not found | Blocked; must inherit #200 credential fence |
| #199 | HTML/CDATA parser security | `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` | 114 / 68 | 17 / 0 | Not found | Blocked pending validation/reconciliation |
| #200 | Credential durability | `5c42af63696be24648852a03895c764683cd58c3` | 147 / 68 | 19 / 0 | Not found | First security integration candidate |
| #201 | Gradle/recovery infrastructure | `7f99e3686626e800427afc4924feca4878f18e9f` | 92 / 68 | 26 / 0 | Not found | Blocked pending validation/reconciliation |
| #203 | Minimal chat/progressive route details | `e7384b85502169d70acc36fd4b76e1e164d31f96` | 55 / 68 | 9 / 0 | Not found | Blocked pending validation/reconciliation |

All five PRs remain open, diverged from main and reported non-mergeable. All **158/158** inline review threads are resolved. Latest review submissions are COMMENTED, with zero approvals on the current heads. Branch-protection settings could not be read through this integration (403); verify the approval requirement in GitHub before merging. PR #202 remains closed/superseded.

## New forensic repairs committed

### PR #200 — credential durability

Current branch head: `5c42af63696be24648852a03895c764683cd58c3`.

- The shared preference writer fence covers credential save/read-back/cleanup and backup/restore snapshot publication.
- Added a fail-closed recovery gate for the case where both the primary credential commit and compensating rollback fail. Both credential domains and the shared vault state are marked unverified; ordinary writes are blocked until restart/re-read, and authenticated owner-selected backup restore remains the recovery override.
- Added regression coverage for confirmed versus unconfirmed rollback and unrelated exceptions.
- Code commits: `6dd997b3d40c3fa35586c2131fa09d7b88e85046`, `172a73de34bf148371d92ad0baad1a231321ba9c`, `16b4d2336350065b9d21c4c0bd8bfe7622f04c99`. Workstream repair documentation and PR description were synchronized.
- Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh independent review are still required.

### PR #201 — bounded Gradle bootstrap

Current branch head: `7f99e3686626e800427afc4924feca4878f18e9f`.

- The production downloader now rejects NaN/infinite environment timeout and retry values, non-finite explicit deadlines, and negative/non-finite explicit retry delays. Zero retry delay remains supported for deterministic tests.
- Added regression coverage for NaN, positive/negative infinity and invalid retry delays.
- Code commits: `95b454105ee568a1482277cc24f8ac954003331f`, `ab7f8c7b98c1920d7beb7df3476ac083c890e015`, `873ac3989f13c6f2be9545258c28d8c7f1af4424`. Workstream hardening documentation and PR description were synchronized.
- Exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity, Windows runtime and fresh independent review are still required.

### Independent source reviews

- #199 parser implementation and regression tests were inspected. The parser uses bounded input, safe-prefix behavior, explicit CDATA segments, raw-text handling and monotonic scanning; no additional confirmed defect was established in this pass. Exact-head CI remains absent.
- #203 GUI source was inspected. Fallback reason remains visible, verbose route order/attempt trace is collapsed behind progressive disclosure, and actual serving-provider attribution is not inferred from the configured provider. Physical accessibility/device acceptance and exact-head CI remain pending.
- Historical #201 process-death run `49463681995` failed at the foreground probe launcher timeout after emulator boot/system instability. It did not report a NOUS replay assertion failure; it remains a failed infrastructure-sensitive gate, not a pass.

## Integration order and execution rules

1. Validate #200 on its exact current head, obtain fresh independent review, then reconcile it against live main.
2. Integrate the complete #200 credential fence before reconciling #195. Preserve scheduler/restore behavior and the restore-lock ordering; never accept either overlapping file wholesale.
3. Continue #199 parser review and #203 GUI validation independently while #200/#201 checks run.
4. Continue #201 Linux/Windows bootstrap and recovery-snapshot validation independently; keep #202 closed.
5. Reconcile each PR against the latest main SHA. No merge until exact-head gates, review, conflicts and branch-protection requirements pass.
6. After every merge, verify the resulting main SHA and run applicable mainline checks. Build and verify a new Full/Lite release only from validated main.
7. Reconcile Dropbox source/docs and archive artifacts by exact SHA/hash. Physical ARM64 acceptance remains a separate gate.

## Exact next actions

- Start or request fresh exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity validation for #200 and #201; inspect logs and distinguish app assertions from emulator/system failures.
- Continue forensic review and targeted repairs on #195, #199 and #203 without waiting on those workflows.
- Reconcile the current branch heads with live main and request fresh review on updated code.
- Keep the Build378 artifact baseline intact until a later mainline build is verified. Do not claim Build379 or Dropbox-current status prematurely.
- Update this handoff and `docs/agent-state.json` after each meaningful milestone.

---

## Historical checkpoint (superseded; historical record only) — 2026-12-15 03:55 UTC (authoritative; re-fetch live refs before acting) (superseded; not authoritative)

- Main checkpoint observed before this handoff update: `3f0d164df1299e37ae9ae1a48386959dd849da61`. The ledger and this handoff update create newer documentation commits; always fetch the live main ref at the start of the next session.
- Cross-chat recovery protocol: `docs/CONTINUITY_RECOVERY_PROTOCOL.md`.
- Automated recovery monitor: `.github/workflows/agent-recovery-snapshot.yml`, scheduled every 15 minutes and manually dispatchable. It is read-only and uploads a JSON snapshot artifact for 30 days.
- First automated snapshot succeeded: run `49444960865`, artifact `16835535156`, SHA-256 `93b8f56212abe695c4775b5634a3703aa034ea07f3ad15292384fa549dfe5e89`. It captured six open PRs and eleven active jobs; snapshot main SHA was `4b04668ae2f5f2b70535350beec3c5b045b827f8`. Prefer any newer scheduled snapshot when available.
- Collector/tests: `ci/snapshot_agent_processes.py`, `ci/test_snapshot_agent_processes.py`. The monitor cannot preserve uncommitted local workspace changes or resurrect a lost interactive session.

### Active PRs and exact current heads

| PR | Workstream | Exact head | Current exact-head checks |
|---|---|---|---|
| #200 | Credential rollback integrity and shared settings writer lock | `36e3ccd7501147b8e3105d5a5546822370ed8bbb` | Full/Lite `49446926183` and API 30 process-death `49446926152` in progress; docs `49446926252` and continuity `49446926154` passed. Earlier `847f82` runs were cancelled after the branch advanced; do not attribute them to this head. |
| #195 | Scheduler, owner actions, SMS, restore, updater and durable policy | `5b751316f2e50a4f0fbae9e6455554e50a8d4b7c` | Full/Lite `49446399921` and process-death `49446399906` in progress; docs `49446399893` and continuity `49446399898` passed. Race tests assert only the first startup read, preserve the async supersession test and surface worker exceptions. |
| #199 | Linear HTML/CDATA parser | `3fc9a9c2479ad65fce8686ec0ac03f46c7532674` | Full/Lite `49446921166` and process-death `49446921257` in progress; docs `49446921237` and continuity `49446921098` passed. |
| #201 | Gradle wrapper-only security update | `32b1e9944aa6225fce714f95f8865b5401a774b7` | Full/Lite `49447080554` and process-death `49447080549` in progress; docs `49447080653` and continuity `49447080648` passed. Includes interruptible urllib child transfer, slow-trickle deadline regression and `--warning-mode=all` warning summary. |
| #202 | Isolated Gradle/AGP/Kotlin toolchain trial | `d1b42a7da3f08d7f070ef700fb3c50fc13bdffad` | Full/Lite `49447170073` and process-death `49447169996` in progress; docs `49447170010` and continuity `49447170133` passed. The child-process urllib fallback and slow-trickle regression are now ported here too. Keep isolated; do not merge alongside #201. |
| #203 | Build379 progressive route-details GUI | `b104692e605aa9ce3859f5530db2781c7b087cac` | Full/Lite `49446935287` and process-death `49446935259` in progress; docs `49446935266` and continuity `49446935286` passed. Includes provider-agnostic execution provenance, 11sp route metadata legibility and regression coverage. |

### Integration and review state

- All six PRs reported mergeable=true at the last live inspection. Re-fetch current PR heads and mergeability before merging because main and branch heads continue to advance.
- PR #200 remains first integration target. The quota manager routes quota commits through `AetherSettingsPreferenceWriteLock.commit`; `restoreWorkspaceData` and `rollbackSystemRestore` use `backupPreferenceFile(context, fileName)` so credential-bearing `aether_settings` restore writes share the same commit fence. The acceptance contract verifies both restore call sites.
- #200 CodeRabbit comments on stale handoff/ledger and old run attribution were resolved. The most recent CodeRabbit review is still on older commit `2b86602`; a fresh review was requested on the current PR but has not yet been returned.
- PR #195 follows #200 because the branches overlap in vault, MainActivity and process-death infrastructure. The scheduler test's failure came from asserting the startup-disabled state on a later legitimate async read; the hook now asserts only the first callback. Preserve both scheduler race tests.
- #199 parser and #203 GUI continue independently. GUI remains a priority: minimal, polished, adaptive and fluid; readable metadata; accessible controls; reduced-motion support; no always-running expensive effects.
- #201 and #202 are mutually exclusive toolchain paths. Keep #202 isolated; compare actual warning output, KSP compatibility, Full/Lite sizes and process-death results before choosing either.

### Deferred work — retain in active queue

- **PR #159 Phase 0 plan refresh:** refresh all five original plans against current Build378/main architecture, owner settings and authorization boundaries; remove stale API/library references; preserve owner-only settings gates. Record destination and verification for each plan.
- **PR #163 OpenRouter OAuth atomicity port:** after credential-vault integration (#200/#195), port the bounded AtomicFile OAuth transaction journal, PKCE account validation, read-back verification and rollback/recovery tests onto the current vault. Do not merge the obsolete branch wholesale.
- These remain deferred until a successor PR or verified completion is recorded in `docs/agent-state.json`.

### Current release baseline

- Build378 remains the latest verified mainline APK baseline: version 1.10.324, versionCode 378, source `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`. Four Build378 archives remain verified in Dropbox.
- Build379 remains a PR #203 candidate. No Build379 APK is yet claimed as a current-head verified mainline artifact. Physical ARM64 owner-device acceptance remains pending.

### Immediate continuation

1. Poll the 12 exact-head Full/Lite and process-death jobs in `docs/agent-state.json`; inspect failed test XML and emulator diagnostics, not just summary conclusions.
2. PR #200 first: wait for exact-head Full/Lite and process-death, then fresh independent review; merge only if all gates pass.
3. Diagnose PR #195 with the first-callback-only startup hook and preserved async supersession test; reconcile it after #200.
4. Keep #199 parser and #203 GUI moving while builds run; validate #201 slow-trickle fallback and compare #202 only as an alternative.
5. After validated merges, build a new Full/Lite APK from exact main, verify package/version/size/signer/SHA-256, and archive APKs, source, diagnostics and SBOM in Dropbox.


## Historical checkpoint — 2026-12-15 02:08 UTC (authoritative; read this first) (superseded; not authoritative)

### Continuity recovery is now implemented

- New protocol: `docs/CONTINUITY_RECOVERY_PROTOCOL.md`, committed as `0e99e618c84590c15c9493e429effafd74c9368c`.
- Live process registry: `docs/agent-state.json`, updated at commit `afe421024c688a12a6f02f9c3b04cbe134da08fa`. It records nine recovered GitHub Actions run IDs, exact PR heads, job IDs, statuses and next actions.
- Current main SHA at this checkpoint: `afe421024c688a12a6f02f9c3b04cbe134da08fa`. The Build378 application source and APKs are unchanged; this is documentation-only continuity work.
- Recovery rule: query actual GitHub/connected task state before restarting. A new chat cannot inherit arbitrary in-flight tool execution or uncommitted local workspace state, but GitHub Actions jobs continue independently and can be recovered by run/job ID.

### Mainline and release baseline

- Build378 / 1.10.324 / versionCode 378 source: `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Exact-main CI `49412900410` passed Full/Lite tests, lint, R8, APK assembly, size budgets and SBOM. Verified APK sizes and SHA-256 hashes remain in `docs/agent-state.json`.
- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; 423,796 bytes under the 29,360,128-byte ceiling.
- Four Build378 archives are in Dropbox; Dropbox content_hash is not SHA-256. Physical ARM64 owner-device validation remains pending.

### Active PRs and exact current heads

| PR | Workstream | Exact head | Recovered CI state |
|---|---|---|---|
| #200 | Credential rollback integrity and process-wide aether_settings writer lock | `75453ccd5531d2d3ed852b085b2ab6ac08b24b8f` | Full/Lite run `49441884289` and API 30 process-death run `49441884123` are in progress; docs and continuity passed on this head. Merge before #195 only after exact gates and review pass. |
| #195 | Scheduler, owner actions, SMS, restore, updater and durable policy | `e8dd33266952a8a450ba7beb82c60e592538f154` | Full/Lite `49441892785` and process-death `49441892576` are in progress; docs and continuity passed. Review threads currently all resolved. A lock-order helper and source-contract test centralize restore → policy → reconciliation preference ordering. The callback's generation-only read intentionally uses the policy lock without restore because it does not inspect restore-owned state. |
| #199 | Linear HTML/CDATA parser | `d0b0cda854d46d42b9d8cd731157aa45a6b3a331` | Full/Lite `49442516183` and process-death `49442516260` are in progress; docs and continuity passed. |
| #203 | Build379 progressive route-details GUI | `2180fa092a525985c38888cdde22fff838d48109` | Full/Lite `49442382537` and process-death `49442382278` are in progress; docs and continuity passed. Existing Build379 artifacts were built on an earlier application-code head; latest-head artifact must be regenerated after final merge. |
| #201 | Gradle 9.9.4 wrapper-only security option | `10d49aad7ba5c6bbde974caf66407c30441320ce` | Full/Lite passed run `49440246959`; process-death `49440247435` remains in progress. Alternative only; compare against #202 and do not merge both. |
| #202 | Isolated Gradle 9.9.4 / AGP 9.4.1 / Kotlin 2.5.0 trial | `e69c702e8db2ec1f3490c48c5a5124798b0e7a6d` | Current exact-head checks not yet observed. Keep isolated until warning-mode output, KSP compatibility, Lite size and process-death are verified. |

### Merge blockers and next integration order

- Main has advanced five documentation commits beyond the common code base `6392472dad5014054ba5ae73e6e095a764819c96`. Current comparisons show the PR branches are behind main; GitHub currently reports mergeable=false on the inspected snapshots. Do not interpret that as code conflicts until the actual conflict files are inspected. Sync the new continuity protocol, handoff and ledger to each active PR branch, then rerun exact-head gates.
- #200 remains the first integration candidate because #195 overlaps its credential, MainActivity and process-death changes. Merge #200 only after exact-head Full/Lite, API 30 AOSP ATD no-replay and fresh independent review pass.
- Reconcile #195 with the merged #200 code, preserving scheduler, SMS, backup/restore, updater and all owner authorization behavior; rerun all exact-head checks before merge.
- Continue #199 parser and #203 GUI independently. The GUI remains an explicit ongoing priority: keep refining the minimal, polished, fluid chat interface while preserving accessibility, low idle power and Full/Lite size.
- Keep #201/#202 as mutually exclusive toolchain candidates pending compatibility research; no production toolchain change until warning and regression evidence is complete.
- No new Build380 APK is claimed yet. Build379 branch artifacts do not include #200 credential durability changes. After integration, build a higher versionCode from exact main, verify both APKs and archive source, diagnostics and SBOM.

### Scheduler lock-order audit note

The inspected scheduler policy path already acquires the system restore monitor before the policy serialization monitor and reconciliation preference monitor. The coordinator now uses one explicit `withPolicyStateLock` boundary for reconciliation reads/enqueues/completion checks, and CI source-contract coverage checks this order. The callback's generation-only read is intentionally limited to policy serialization because it does not read restore-owned state. Treat this as a lock-order consistency hardening, not as a proven deadlock defect. WorkManager waits must remain outside the restore and policy locks.


### Deferred work preserved from superseded PRs

- **PR #159 — Phase 0 plan refresh:** closed unmerged; five plans remain to be refreshed against the current Build378/mainline architecture, owner settings, provider policy and permission model. Keep this deferred until #195/#200 security integration is complete. Do not treat the closed PR as completed.
- **PR #163 — OpenRouter OAuth atomicity:** closed unmerged and based on a superseded credential vault. Port the bounded AtomicFile OAuth transaction journal, PKCE/account validation and durable read-back/rollback tests onto the integrated credential-vault implementation after #200. Do not merge the old branch wholesale.

### Immediate continuation actions

1. Poll the nine run/job records in `docs/agent-state.json`; inspect logs on failure and distinguish emulator infrastructure failures from NOUS assertions.
2. Synchronize the continuity protocol, latest handoff and ledger into #200/#195/#199/#201/#202/#203 branches. Each new head invalidates old exact-head checks.
3. Refresh PR descriptions and request fresh review for #200 and #195 after synchronization.
4. Inspect merge conflicts and unique diffs; integrate #200 first only when green, then rebase/reconcile #195.
5. Keep #203 GUI and #199 parser moving while CI runs; evaluate #201/#202 separately.
6. Produce and verify the next mainline Full/Lite APK set after merges; archive all release evidence in Dropbox.

## Historical checkpoint — 2026-12-15 01:48 UTC (authoritative; supersedes historical sections below) (superseded; not authoritative)

### Mainline and verified artifacts

- Application source checkpoint: Build378 / versionName `1.10.324` / versionCode `378`, source SHA `b3f969c62f8faea92257b52856cb43a7dbda673f`. The live main documentation checkpoint before this handoff refresh was `550da4a062b489a2c3459b602a8e4786ed370a20`; it does not change the Build378 application source.
- Exact-main Android CI run `49412900410` passed Full/Lite tests, lint, release minification, APK assembly, size checks and SBOM generation.
- Full debug APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite debug APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`. Lite is 423,796 bytes below the 29,360,128-byte ceiling.
- Build378 installer, source, diagnostics and supply-chain archives are uploaded to canonical Dropbox folders. File IDs, sizes and Dropbox content_hash values are recorded in `docs/agent-state.json`; Dropbox content_hash is not SHA-256. The independent APK and GitHub archive SHA-256 values remain recorded separately.
- Process-death/no-replay last passed on `cb82bdb343488f97c329a5cf49917a461e891f6c`; no new pass is claimed for current main. Physical ARM64 owner-device acceptance remains pending.

### Active workstreams and current gates

| PR | Workstream | Current code head | Current state |
|---|---|---|---|
| #200 | Credential durability, SharedPreferences writer lock and process-death CI profile | `cf07a63ec357e57208afcabe0797e3544666e22e` | Full/Lite and API 30 AOSP ATD process-death running; docs and continuity passed on prior exact head. All previous review threads resolved; fresh review requested. A ledger-only sync to current main is committed as `39653338cafdf49d482199568d98d7ed6a48e63f`; exact-head checks must complete on the latest branch head. |
| #195 | Scheduler durability, owner actions, SMS, restore and updater security | `73d1df96f2058becf2c8cfbb8e2527a6ba8cc6f9` | Full/Lite and process-death running; docs and continuity passed. All 45 prior review threads resolved. Overlaps #200 in SecureKeyVault, MainActivity and the process-death script; reconcile rather than merge independently. |
| #199 | Linear/context-aware HTML and CDATA parsing | `6961e66577cb2f7af5bbb77e379195eff5863e2f` | Full/Lite and process-death running; docs and continuity passed. All prior review threads resolved. |
| #201 | Gradle 9.9.4 wrapper-only security alternative | `10d49aad7ba5c6bbde974caf66407c30441320ce` | Full/Lite and process-death running; docs and continuity passed. Portable bounded downloader and bootstrap tests were ported into #202. Keep as an alternative; do not merge both toolchain candidates. |
| #202 | Isolated Gradle 9.9.4 / AGP 9.4.1 / Kotlin 2.5.0 trial | `5deac26d6513e2023f717ca11b0bf20ad2a63c7c` | Full/Lite queued, process-death and docs checks running, continuity passed. Parser, checksum, duplicate-property and portable bootstrap hardening committed. Treat as a compatibility trial; inspect `--warning-mode all`, KSP behavior and Lite budget before any production promotion. |
| #203 | Progressive route-detail disclosure and Build379 GUI polish | `83438d6746986813cc4fde0f46491f37a3a38461` | Build379 / 1.10.325 / versionCode 379. Full/Lite and process-death running; docs and continuity passed. Route details are collapsed by default, expand with a short fade/size transition, and expose diagnostics copy as a button. |

### Integration order and operating rules

1. Finish #200 exact-head Full/Lite and AOSP ATD process-death. If both pass and fresh review is clean, integrate #200 first.
2. Reconcile #195 against #200's stronger credential rollback and shared-writer lock before merging scheduler/SMS/restore changes. Preserve all unique functionality and rerun exact-head tests.
3. Finish #199 parser validation and review; do not let a stale continuity ledger block source verification.
4. Finish #203 Build379 GUI Full/Lite, size, process-death and physical-device visual acceptance.
5. Keep #201/#202 isolated until the compatibility and warning evidence is conclusive. Never merge both toolchain alternatives.
6. Continue parallel research, coding and documentation while CI runs. A failed emulator startup is a failed acceptance gate, not proof of an application assertion failure and not a pass.

## Historical checkpoint — 2026-12-14 22:28 UTC (authoritative; supersedes historical sections below) (superseded; not authoritative)

### Mainline and release evidence

- Current main SHA: `159e88e92e689749839cbd2ec81bae9de85f53fe`.
- Last verified integrated app: Build378 / `1.10.324` / versionCode `378`. Full debug APK 49,972,358 bytes (SHA-256 `1a5736f32da00911e9b3805e9aa1303bc0691df77d132d1cdc412d62c60687b1`); Lite 28,936,332 bytes (SHA-256 `0d5021ab2bd437adea511a68e94f00f592f8cb48df69194e1ff9440eaca13896`). Lite has 423,796 bytes headroom under 28 MiB.
- Build378 app checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` passed Full/Lite and process-death/no-replay. Main's later process-death host harness now waits up to 90 seconds for launcher startup and uses `am start -W`; run `49400529060` is in progress. Docs hygiene `49400529200` and continuity `49400529111` passed on current main.
- These are debug/test APKs, not production-signed releases. No Dropbox archive or physical ARM64 owner-device acceptance is confirmed.

### Active pull requests

- **PR #195** — `feature/background-scheduler-reconciliation-current-mainline`, head `70b0bd90fd2a0c88710dfb51924affd3236a7755`. Mainline sync commit `fe6ba1287c3b4dcc10c7aca411cfff926a42228a` puts current main as first parent; compare 301 ahead / 0 behind and GitHub reports mergeable=true. Full/Lite `49402955546` and process-death `49402955667` were running on the immediately preceding code head; docs hygiene `49402955527` and continuity `49402955703` passed there. The current handoff-only commit needs its own docs/continuity checks. Fresh CodeRabbit review requested. Do not merge until all exact-head gates pass.
- **PR #199** — `security/html-cdata-linear-parser-20261214`, head `67cb38426e287e92a5ed47b6d8b195dd0af41a6a`. Full/Lite `49401287535` and process-death `49401287762` running; docs hygiene `49401287435` and continuity `49401287421` passed. Current scanner bounds CDATA searches to each candidate close token and preserves literal CDATA inside title/textarea. Fresh review requested.
- **PR #200** — `security/credential-commit-durability-20261214`, head `e1ee4ab1ec9a35002a1d2021c7f138f9753787e0`. Full/Lite passed on code head `7a808272fb1aad31440c975584fcce1e6e9bd61f` (`49397558593`). Process-death failed on that old head before the NOUS probe launched because emulator `com.android.phone` repeatedly ANR'd; the slow-emulator harness update is on `e1ee...`, but a fresh process-death run is still required. Docs/continuity passed on the old code head. Fresh review requested.
- **PR #202** — `deps/gradle-9-9-4-isolated-toolchain-trial`, head `3572fd6c5ada729e1271b0069199d3ce460712e0`. Full/Lite `49401236465` and process-death `49401236419` running; docs/continuity passed. Earlier Full/Lite passed with Lite 28,985,516 bytes and 374,612 bytes headroom. Require exact current-head validation and review.
- **PR #194** is a broad mixed branch superseded by isolated toolchain PR #202; preserve unique dependency/migration work separately. **PR #197** restore finality/cache-refresh work is ported into #195; backup/research tests are already present there and credential rollback coverage is more comprehensive in #200. Do not merge either branch wholesale.

### Nonblocking operating rule and next actions

Do not wait idle for any workflow, review or artifact operation. Keep independent research, code review, fixes, tests and documentation moving, then revisit in-flight results. Current order: (1) finish PR #195 exact-head Full/Lite and process-death; (2) finish PR #199 parser validation/review; (3) rerun PR #200 process-death on the updated harness; (4) finish PR #202 exact-head Full/Lite/process-death/review; (5) merge only after every gate passes. After merge, verify main SHA, APK metadata, size, signer and SHA-256; archive exact artifacts to Dropbox and obtain physical ARM64 acceptance.

## Mainline checkpoint

- Latest observed main before PR #193: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Integrated app: Build378, versionName `1.10.324`, versionCode `378`.
- Build378 integration PR #171 merged at `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- Exact merge-SHA Android CI passed in run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), and process-death recovery passed in [49183136384](https://github.com/rjmjr69/Nous/actions/runs/49183136384).
- Exact merge-SHA Build378 debug APKs are recorded below. They are not signed production releases or physical-device acceptance.
- Main Android CI on `1c2f4ea8b4971a42bc05365c1d4ffac7952d078b` passed in run [49187546429](https://github.com/rjmjr69/Nous/actions/runs/49187546429), before the dependency maintenance batch. A fresh combined current-mainline build is required after the dependency merges; PR #193's Full/Lite build supplies that validation.
- Mainline docs hygiene and continuity on `eef80769...` passed. Mainline process-death run [49190573768](https://github.com/rjmjr69/Nous/actions/runs/49190573768) was pending at last observation.
- No GitHub Release is published. No Dropbox sync or owner-device acceptance is claimed.

## Dependency maintenance merged

These nine PRs were individually validated on their submitted heads and squash-merged:

| PR | Change | Merge SHA |
|---|---|---|
| #176 | actions/setup-node 7.2.0 | `4845d77f31bc7b9a2312625324ee04b12ef43f88` |
| #177 | org.json 20260814 | `9f09b22e561702637019bef7c05625d005eefc90` |
| #178 | actions/setup-python 7.1.0 | `0fa94c67a69077358e1b8b8ce0896867bab616f0` |
| #179 | actions/checkout 7.0.1 | `bd27cfb01f6059933c2c27a09dc9723678420e50` |
| #180 | actions/download-artifact 8.0.2 | `52083af2c5e34a23064b862b87eb98da621bc10b` |
| #181 | gradle/actions/setup-gradle 6.4.1 | `eef80769a724874aa17d090d006a8c51e9b85cc9` |
| #183 | Guava 33.8.0-android | `de32da4f2668ab154a012d3e7483ac7963e66cce` |
| #184 | OkHttp 5.5.1 | `ff2dcef586bccb40d0de7dace117df1cadf99036` |
| #185 | LiteRT-LM 0.20.1 | `553f31733923c71e8be8c25c79f910dff106fe45` |

PR #182 was superseded by open PR #194 (Gradle wrapper 9.9.4). PR #194's earlier Full/Lite CI passed; process-death was still in progress. The branch now calls the committed `AetherAI/gradlew` from the host script and runs emulator readiness/test inside the emulator action script. Fresh Full/Lite and process-death checks are pending on the updated head; CodeRabbit's Gradle-wrapper and emulator-ordering findings need fresh review. Do not merge until exact-head Full/Lite, process-death and review all pass.

## Active PR #193 — Build378 post-merge correctness

- PR: [#193](https://github.com/rjmjr69/Nous/pull/193)
- Branch: `mainline/build378-postmerge-hardening-current`
- Base: `eef80769a724874aa17d090d006a8c51e9b85cc9`.
- Latest app/test code head before continuity-ledger/handoff refresh: `e16d2f44593e3ba1a798f0c7a0b64c3cb3abcfad` (22 commits ahead of main, 0 behind at that checkpoint).
- Ledger refresh commit: `3203c09a69b39457ee839345b1ae93a8333312d2`; the following handoff refresh is documentation-only. Re-query the live PR head before treating checks as exact-head evidence.
- Scope: persist pending GitHub App Factory token drafts on Settings Save & Exit; bind updater SHA-256 to the accepted response; harden quote-aware HTML comment and active-content parsing; fix Kotlin newline escapes; add regression tests; require `docs/ACTIVE_HANDOFF.md` in the continuity gate.
- The earlier PR #191 head failed Full/Lite compilation because the new helper was not imported and the newline character literal was malformed. Those defects were fixed in #193.
- A later Full/Lite run failed one HTML regression: the `<script-widget>` element was misclassified as raw-text `<script>`. The scanner now parses full custom-element names including hyphens and colons.
- Additional reviewed cases are covered: CSS `<a` text before script removal, CDATA apostrophes and literal tag text, textarea literal markup-like content, and preservation of unsaved provider/linked-account/Factory-token drafts during vault read-back.
- The process-death workflow now performs emulator readiness and test execution inside the emulator action's script, before the action tears down the emulator.
- Fresh exact-head Android CI, process-death, docs hygiene and continuity checks were triggered after these fixes; results were pending at handoff. CodeRabbit must re-review the updated head.
- Do not merge until exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh review pass.

## Closed or held workstreams — do not treat as merged

| PR | Verified state | Required next step |
|---|---|---|
| #187 background scheduler/lifecycle | Closed unmerged. Later head `1e549269...` failed Android CI; process-death was cancelled and continuity failed. Earlier head `12cf19d8...` passed Android CI but process-death remained in progress. | Preserve branch. After #193, port only unique async WorkManager reconciliation, durable policy generation, trigger persistence and UI confirmation onto latest main; add fresh tests and validate. |
| #151 original lifecycle branch | Closed, superseded; stale. | Do not merge wholesale. |
| #159 Phase 0 plans | Closed unmerged. Five plans still need refresh against current Build378/mainline and owner settings. | Refresh all five plans and stale-reference checks; preserve owner-only settings gates. |
| #163 OpenRouter OAuth atomicity | Closed unmerged; based on superseded vault. | Port bounded AtomicFile OAuth transaction journal, PKCE account validation and read-back/rollback tests onto current vault after #193. |
| #182 Gradle wrapper | Open, held by explicit 9.3.1 guard failure. | Update policy/guard deliberately, then test current main. |
| #191 and #192 post-merge hardening | Closed as superseded by #193. | Retain refs for traceability; do not merge. |

PRs #168 (docs cleanup) and #175 (process-death path coverage) are merged. PR #171 includes Build378 GUI, restore/security, AppFunctions and MCP trust integration. Do not reopen superseded branches or delete branch refs that still contain unique work.

## Build378 exact-mainline debug APK evidence

From exact merge-SHA CI run [49183136360](https://github.com/rjmjr69/Nous/actions/runs/49183136360), source SHA `186d407fd4a24458b1f9cadb58fdb7493cd984c2`, artifact ID `16705501427`:

| Edition | Size | SHA-256 |
|---|---:|---|
| Full | 51,749,938 bytes | `205d32f91f1e48b29f36a400d0f6e815ed2105583bd7e830c5ea380fe1d852e3` |
| Lite | 28,919,948 bytes (27.58 MiB) | `825fcaa138dddc2225ca6e3d2a4de2bb971f8cf9ac51b940585e439cef693b7e` |

Lite is 440,180 bytes below the 28 MiB budget (29,360,128 bytes). Package IDs: Full `com.aetherai.app`, Lite `com.aetherai.app.lite`. Artifact ZIP SHA-256: `e0db576a86b64c703b98cb2a0d0878e65115b9158981396c009e4a51e571ac57`. These are debug/test APKs, not production-signed releases.

## Security and product invariants

- Free-first/local-first; paid APIs/providers require explicit owner approval.
- Owner-only access; connected assistants default off; per-request consent and revocation; generic remote MCP execution remains disabled.
- Credential/restore state fails closed; unreadable data is not an empty store; do not overwrite recoverable credentials.
- Portable backups exclude device-local vault authority. Updates require exact accepted SHA-256 and Android signer checks.
- Lite APK size limit remains 28 MiB; do not raise it to conceal an overage.
- GUI remains conversation-first, adaptive and reduced-motion-aware. CI is not owner-device acceptance.

## Immediate resume order

1. Poll #193 exact-head Full/Lite, process-death, docs hygiene and continuity after the current source/ledger/handoff refresh; inspect logs and fix any root cause.
2. Obtain fresh CodeRabbit review on the current #193 head, resolve actionable findings and merge only after every required check passes.
3. Poll #194 exact-head Full/Lite and process-death after the committed-wrapper and emulator-script fixes; obtain fresh review and merge only when green.
4. Verify resulting main SHA and its own Android CI, process-death, docs and continuity results. Rebuild/re-hash APKs if app source changed.
5. Port unique scheduler/lifecycle behavior from closed #187/#151 onto fresh main and validate independently.
6. Refresh the five #159 Phase 0 plans and port #163 OAuth atomicity as separate focused workstreams.

## Owner gates

- Physical ARM64 owner-device acceptance is pending; test ordinary Q&A, backup restore, AppFunctions, GUI, keyboard/landscape/resizing and accessibility.
- Owner-admin GitHub branch protection/ruleset settings require owner review; integration cannot read the full protection configuration.
- Google Connected Apps/AppFunctions enrollment and Android 16+ support remain separate owner/platform gates.
- Dropbox authorization/archive is not verified current; upload only exact merged-main artifacts and independently verify hashes.


## Forensic audit — 2026-12-14 16:xx UTC

- Audited live main at 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8, open PRs #194, #195 and #197, the committed-source build workflow, process-death workflow/scripts, and targeted application source.
- Confirmed latest main app checkpoint remains Build378 / 1.10.324 / versionCode 378; this is not evidence that later open-PR work is integrated.
- Confirmed a concrete CI reliability defect from the latest process-death run: the host script killed and restarted the ADB server after the emulator action had booted the device. Logs showed repeated ADB disconnects, Android system service startup failures and a replay-result timeout. Removed the ADB server reset and raised emulator allocation from 2 GB/2 cores to 4 GB/4 cores to reduce system-service starvation.
- Corrected two Kotlin nullable-value compiler warnings in AppFunctions citation serialization and OpenAI-compatible provider cost metadata; nullable values now use safe conversion with empty-string fallback.
- Changes are isolated on fix/forensic-emulator-and-nullability-hardening; they are not merged or claimed verified until exact-head CI and process-death tests pass.
- Remaining forensic gates: validate the backup restore refresh work in PR #197 with its tests and owner-visible state; inspect the scheduler durability/recovery behavior in PR #195; validate Gradle 9.9.4 wrapper bootstrap and policy alignment in PR #194; run combined Full/Lite, lint, R8, SBOM/OSV and device process-death checks on exact resulting main; complete runtime Q&A and backup restore checks on an owner device.


## Forensic repair follow-up — 2026-12-14 16:27 UTC

- Current main is `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`; the previous dependency checkpoint `eef80769a724874aa17d090d006a8c51e9b85cc9` is two commits behind (UI depth/highlights and Build378 updater/credential/web parsing hardening). Build378 / 1.10.324 / versionCode 378 remains the integrated app version.
- PR #198 branch `fix/forensic-emulator-and-nullability-hardening` now has exact head `6cd193a9f496908660b5df74f30954062c8da360`, based directly on current main, seven commits ahead and zero behind. It retains the 4 GB/4-core emulator allocation, removes the destructive ADB server reset, and bounds host ADB commands (including unlock and install) with explicit timeouts. It also contains the two nullable metadata conversion fixes.
- Prior exact-head Full/Lite CI on PR #198 head `148458fe6ebb176a75a2e7be8762d92fc36fb757` passed. New exact-head Full/Lite, process-death, docs and continuity checks were triggered on `6cd193a9...`; they are pending. The earlier process-death run had not completed and is not counted as a pass.
- The agent-state ledger has been synchronized to current main and records PRs #194, #195 and #197 as open workstreams requiring rebase/reconciliation. Those branches still target the older `eef80769...` checkpoint and must not be merged on stale checks.
- Next: inspect current exact-head CI results, address any process-death failure, and then reconcile the Gradle/toolchain, scheduler and backup-restore branches one at a time against `01e5643a...`. No merge, release, Dropbox archive or owner-device acceptance is claimed.

- Ledger reconciliation commit now records the current PR #198 source/checkpoint head `8f22de5a29375e119d1d9124faf4a2a71989a8e7`; code changes were made through `6cd193a9f496908660b5df74f30954062c8da360`, with subsequent commits limited to state/handoff synchronization. Exact-head Full/Lite and process-death runs on `8f22de5a...` are still running; docs hygiene and continuity passed.


## Emulator runner CPU alignment — 2026-12-14 16:57 UTC

- PR #198 Full/Lite CI passed on the preceding source checkpoint, but the process-death test failed during emulator boot. ActivityManager reported the NOUS process and Android system processes failing startup under high CPU pressure. The runner log exposed the mismatch: emulator-options requested -cores 4 while the emulator action input remained at its default Cores: 2.
- PR #198 now explicitly sets the action input cores: 4, matching -cores 4 and 4096 MB RAM. The ADB daemon reset remains removed and all host ADB operations remain bounded.
- Current source checkpoint bbcad604e20597612c00f20a905adee49b7a7aab is 13 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Full/Lite must be rerun on the final head and process-death/no-replay must pass; the prior success/failure pair is not final validation.


## Startup scheduler race repair — 2026-12-14 17:34 UTC

- Addressed the major review finding in PR #198: startup reconciliation previously captured a policy snapshot on a background thread and could apply that stale snapshot after an owner policy change had already enqueued heartbeat work.
- `NousBackgroundLifecycleCoordinator` now serializes policy persistence plus WorkManager reconciliation with startup read-and-reconcile under one shared lock. Startup reads the latest persisted policy only after acquiring that lock. Policy persistence uses synchronous `commit()` and checks the result before scheduling.
- Added `NousBackgroundLifecycleCoordinatorRaceTest`, which pauses startup after reading the disabled policy, attempts a concurrent enable/save, verifies the save blocks until startup finishes, and confirms the final scheduled policy is enabled. Test seams are internal and null in production.
- This is a branch-only repair. Exact-head Full/Lite, process-death/no-replay, docs, continuity and fresh review must pass before merge. No merge or release is claimed.


## Owner operating directive and live checkpoint — 2026-12-14 20:05 UTC

This section supersedes older live-status text above where it conflicts. Recheck live GitHub refs and runs before each integration action.

### Mandatory execution behavior

The owner explicitly directed that agents must never idle while waiting for a build, test, workflow, review, artifact, download or other operation. Launch a long-running task, then immediately advance other independent work: inspect/repair another PR, research upstream release notes and advisories, compare current dependencies, improve tests, review security/performance/power, or update the implementation/docs. Return to pending operations after meaningful independent progress; inspect logs, fix failures and restart only the affected gate. Do not repeatedly poll or report progress without doing work. Keep multiple safe workstreams active, avoid concurrent edits to shared high-conflict files, and stop only the affected action for a genuine owner-only blocker. The detailed mandatory procedure is in `docs/AGENT_CONTINUITY_PROTOCOL.md`, section 11.

### Live GitHub facts at 20:05 UTC

- Main is `cb82bdb343488f97c329a5cf49917a461e891f6c`.
- Build378 / versionName `1.10.324` / versionCode `378` remains the last verified integrated app build. Newer build is not claimed.
- Exact-main Full/Lite CI run [49373621541](https://github.com/rjmjr69/Nous/actions/runs/49373621541) completed successfully. Exact-main process-death/no-replay [49373621544](https://github.com/rjmjr69/Nous/actions/runs/49373621544), docs hygiene [49373621566](https://github.com/rjmjr69/Nous/actions/runs/49373621566) and Agent Continuity [49373621522](https://github.com/rjmjr69/Nous/actions/runs/49373621522) also passed.
- PR #195 current branch `feature/background-scheduler-reconciliation-current-mainline`, head `2896b682e23b1f455dcde9b1f2a65a2dd5e348e9`, targets main but is reported dirty and is 1 commit behind main. Its code fixes remain branch-only; rebase/reconciliation and fresh exact-head checks are required.
- PR #194 head `e7767bd78d5dd6ee50a53938e2eb6fa3f03a0deb` and PR #197 head `c21f191057f656d887c28186223699b7271199b4` are also dirty against the prior base. Inspect unique commits and reconcile them; do not wait on #195 to inspect independent #197 backup/restore behavior.
- PR #199 head `b55c09079138db90ca91acecf403bf9a5b0a19e9` and PR #200 head `b5dd6ddb4875f20e6674430e1a808249c4b663c9` are based on current main and GitHub reports them mergeable but blocked by review/required gates. Their current exact-head Full/Lite and (for #200) process-death runs were still in progress at last observation. Continue independent review and inspect their exact run logs when ready; do not idle waiting.
- Dropbox artifact archive and physical ARM64 device acceptance remain unverified. Build378 debug APKs are not production-signed.
- Important forensic follow-up: capability-grant store/registry policy is not yet confirmed wired end-to-end into PhoneCommandExecutor and owner controls. Do not claim per-capability allow/deny enforcement until this is wired and tested. Audit runtime permission flows, including microphone/local-network and Bluetooth as applicable, before claiming broad device control is complete.
- Lite size headroom is narrow (423,796 bytes below the 28 MiB budget on Build378); any new dependency/asset needs measured Full/Lite impact and a justified replacement/benefit.

### Next parallel work queue

1. Reconcile PR #195 with the current main scheduler serialization commit, inspect unique commits/conflicts, and run fresh exact-head Full/Lite, process-death/no-replay, docs/continuity and security review. Do not merge while dirty or unvalidated.
2. Independently inspect PR #197's backup-restore active-state refresh and process-death behavior; identify whether its changes are already present or conflict with #195, then prepare a safe port/rebase.
3. Review PR #194's Gradle/Kotlin/AGP compatibility and unique changes; compare declared versions with official release notes and compatibility matrices before deciding whether to retain, split or reject the toolchain changes.
4. Inspect current exact-head CI and process-death results for #199/#200; review their code and tests while the runs execute. Merge only after all exact-head checks and review gates are satisfied.
5. Audit the capability-grant execution path and declared Android permissions; wire missing enforcement with tests if safe and within existing owner-approved scope.
6. Research current Android/Jetpack/Kotlin/Gradle security and release notes; only implement upgrades that are compatible, materially beneficial, and measured against APK size, startup, battery and maintenance constraints.
7. Keep Build378 as the artifact baseline until a new integrated main build is produced, inspected and archived. Update Dropbox only with exact source SHA, workflow/artifact ID and verified checksums.

Do not ask the owner to repeat this operating directive. It is persistent project governance.


## Nonblocking repair continuation — 2026-12-14 21:15 UTC

- Owner operating rule is now explicit in root `AGENTS.md` item 14 and remains detailed in Section 11 of `docs/AGENT_CONTINUITY_PROTOCOL.md`: launch long-running checks, move immediately to independent safe work, revisit completed/failed runs after meaningful progress, and never treat a status report as a stop point. The root instruction commit is `18e0f7e3490a40c3fd962e8f2881aab7e9da9d24`; Docs hygiene `49393852976` and Agent Continuity `49393852886` passed on that docs-only commit.
- Latest integrated app remains Build378 / `1.10.324` / versionCode 378. The app-code checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` passed Full/Lite `49373621541`, process-death `49373621544`, docs `49373621566`, continuity `49373621522`. No later APK artifact has been verified or archived.
- PR #195 branch head is `ca90ecc225234861c1bafda77e7e9202c22c0e59`; compare against current main `18e0f7e3490a40c3fd962e8f2881aab7e9da9d24` is 225 ahead / 5 behind. It now contains the shared scheduler policy lock, owner policy persistence serialization, generation-safe asynchronous reconciliation and a concurrency regression test. It remains divergent/dirty relative to current main; no exact-head validation is recorded. Preserve PR #195's unique SMS/phone authorization, trigger persistence, updater atomic promotion and camera FileProvider work while resolving its 5-commit mainline divergence. Do not merge yet.
- PR #199 parser head `c13242a4ab5d12925c803bc348796e1e2d68c5ac`: exact-head Full/Lite passed (`49385302420`), docs hygiene passed (`49385302318`), continuity passed (`49385302140`). Process-death attempt `49385302376` failed during emulator APK installation/Android PackageManager and system-service instability, not a NOUS assertion. The failed job was rerun; its result is pending. Parser changes keep CDATA as literal segments and decode ordinary HTML entities only outside CDATA; alternate result-link scans now remain bounded by the input limit.
- PR #200 credential head `6ee704d0a87d904ad5c43501251f4e2bd8133068`: a test compile error was corrected by calling the authenticated `saveProviderKeysFromVerifiedRestore` API for malformed-marker repair. Fresh Full/Lite (`49393789505`) and process-death (`49393789502`) checks are running on this exact head; docs hygiene (`49393789447`) and continuity (`49393789536`) passed. Earlier process-death failure was emulator PackageManager instability during install; do not treat it as an app assertion or as a pass.
- The state ledger was updated with these exact heads, run IDs, statuses and next actions. Dropbox archive remains NOT CURRENT. Physical ARM64 owner-device acceptance remains separate.
- **Next action:** inspect the latest PR #199 rerun and PR #200 exact-head runs, then continue PR #195 reconciliation and the PR #194/#197 independent audits without waiting idle.


## Parallel repair and toolchain trial update — 2026-12-14 21:34 UTC

- **Operating rule:** Root `AGENTS.md` now requires nonblocking parallel work. The durable procedure is in `docs/AGENT_CONTINUITY_PROTOCOL.md` Section 11: start long operations, advance independent work, revisit results after meaningful progress, and do not end work after a status report.
- **PR #195:** latest head recorded as `094afb56908af2be8df4976b89e1909fca466de8`, 249 ahead / 10 behind main `4f96492e83de500df8b286feeeda3a4bee1e0d06`; GitHub reports dirty. It now carries scheduler lock/generation serialization, restore COMMITTED-marker finality and secure cleanup retry, post-restore cache refresh, updater unique staging + atomic APK promotion, narrow camera FileProvider cache, trigger durability, approval-banner refresh and Unicode decimal-digit canonicalization for SMS recipients. No fresh exact-head CI is recorded; older CI failures are stale. Do not merge until reconciled and fully validated.
- **PR #199:** exact head `1a32fd9ff4fb58522015cc34a229072cb5d6f7c0`. Parser now caches the next CDATA opener while scanning raw-text closing tokens, avoiding repeated suffix scans when attacker-controlled HTML contains many close-like tokens before a CDATA section. Added a large near-match regression. Full/Lite and process-death are running (`49396566676`, `49396566660`); docs and continuity passed (`49396566796`, `49396566737`).
- **PR #200:** exact head `7a808272fb1aad31440c975584fcce1e6e9bd61f`. The previous test failure was a test expectation defect: preserving a malformed authority marker must also preserve fail-closed reads, not make the old credential readable. The regression now checks the original blob and marker type are restored and that reads throw `SecureVaultReadException` until authenticated recovery. Fresh Full/Lite and process-death are running (`49397558593`, `49397558724`); docs and continuity passed (`49397558496`, `49397558549`).
- **PR #202:** created an isolated toolchain trial from main; only Gradle 9.9.4, AGP 9.4.1, Kotlin Compose 2.5.0, an exact toolchain allowlist/test and compatibility documentation are changed. It intentionally excludes app dependency/Compose BOM changes so APK size impact is attributable. Initial Full/Lite run failed resolving CycloneDX plugin 3.6.1; the job was rerun to determine whether this is transient. Process-death is running and docs/continuity are pending/passed on the current head (`49397282721`, `49397282745`, `49397282756`). Keep the 28 MiB Lite limit and >=100 KB headroom.
- **PR #194:** broad mixed branch is superseded for toolchain validation by PR #202. Its unique dependency/credential migration changes still need review; do not merge the branch wholesale. The prior Lite over-budget and emulator failures are not current-head evidence.
- **PR #197:** closed as superseded after file-by-file verification. Restore transaction finality/cache-reload protections are in PR #195; CredentialDraftMergePolicy and ResearchSourceIntelligence tests plus continuity-validator hardening are already in main; newer parser work is tracked in PR #199. Do not reopen or merge the stale branch wholesale.
- Latest verified integrated app remains Build378 / `1.10.324` / versionCode 378. No newer APK is verified or archived in Dropbox. Physical ARM64 acceptance and artifact archive remain separate gates.


## Gradle bootstrap network and integrity hardening — 2026-12-14 23:25 UTC

- Replaced unbounded direct Gradle distribution downloads with bounded curl/wget/Python fallbacks, unique `mktemp` staging, SHA-256 verification against the repository pin, and atomic promotion only after verification. The previous good canonical archive is no longer deleted on a failed checksum.
- Preserved the ZIP extraction safety limits and added `sh -n AetherAI/gradlew` plus `ci/test_gradle_bootstrap.py` to build CI.
- Research and pinned checksum evidence are recorded in `docs/GRADLE_BOOTSTRAP_HARDENING.md`; this is bootstrap/build reliability hardening, not an application runtime dependency change.
- Mainline CI must validate the new bootstrap before this change is considered complete.


## Build378 mainline APK verification — 2026-12-15 00:19 UTC

- Main SHA: `b3f969c62f8faea92257b52856cb43a7dbda673f`; exact-main Android CI run `49412900410` passed committed-source verification, Full/Lite tests, lint, release minification, APK assembly, size checks and SBOM generation.
- Downloaded the Full/Lite archive artifact `16819738839` (`nous-source-build-full-lite-apks-run-3554`) and independently extracted and hashed both APKs.
- Full: `NOUS-v1.10.324-full-debug.apk`, 49,988,742 bytes, SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`, package `com.aetherai.app`.
- Lite: `NOUS-v1.10.324-lite-debug.apk`, 28,936,332 bytes, SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`, package `com.aetherai.app.lite`. Lite remains 423,796 bytes under the 29,360,128-byte (28 MiB) limit, comfortably above the required 100 KB headroom.
- ZIP archive: 66,905,180 bytes, SHA-256 `421e342a6f679d4de07c01747c031b640b5cad6e78c84feffdd02d20c172feb4`.
- The latest successful process-death/no-replay result remains run `49373621544` on `cb82bdb`; subsequent main commits changed only the Gradle bootstrap regression test. Do not claim a new process-death pass on `b3f969c`.
- Dropbox `/NOUS/Builds/APK/` currently has Build376 but not Build378. The new Build378 artifact has been retrieved and verified locally; Dropbox transfer is still pending, so do not claim it is archived.


## PR #194 broad branch retired — 2026-12-15 00:21 UTC

- Closed PR #194 without merging its mixed branch. Its changes were split across focused candidates: scheduler/restore/updater/SMS in PR #195; HTML parser in PR #199; credential durability in PR #200; isolated Gradle/AGP/Kotlin toolchain trial in PR #202.
- Ported the remaining unique `SecureKeyVaultMigrationValidationTest` cases from #194 to PR #200, including failed SharedPreferences cache rollback and restore-journal write-boundary tests.
- Confirmed the app build configuration and process-death runner from #194 are already present in current main. Do not merge the broad branch wholesale; exact-head validation remains required on the focused PRs.


## Build378 Dropbox archive completed — 2026-12-15 00:30 UTC

- Uploaded and confirmed the installer bundle at `/NOUS/Builds/APK/NOUS-Build378-Installers-and-Verification.zip` (66,198,688 bytes; includes Full and Lite APKs plus verification report).
- Uploaded exact CI source archive at `/NOUS/Builds/Source-Archives/NOUS-Build378-source-archive-run3554.zip` (2,809,612 bytes).
- Uploaded build diagnostics at `/NOUS/Builds/Diagnostics/NOUS-Build378-diagnostics-run3554.zip` (86,297,085 bytes).
- Uploaded supply-chain evidence at `/NOUS/Builds/Diagnostics/NOUS-Build378-supply-chain-evidence-run3554.zip` (67,012,076 bytes).
- All four Dropbox uploads returned `completed`; the existing archive folders were used, and no new folder structure was created.


## Credential-writer integration dependency (#200 before #195)

A direct branch-to-branch source comparison confirms that PR #195 does **not** contain the shared `AetherSettingsPreferenceWriteLock` introduced by PR #200. In #195, both MainActivity preference handles are created directly with `getSharedPreferences("aether_settings", MODE_PRIVATE)`; the #200 branch wraps those handles and routes the AppFunctions consent writer through the same reentrant lock. The lock serializes credential reads/snapshots, commit/apply and compensating rollback so a failed credential write cannot be flushed by an unrelated concurrent preference writer.

Therefore #195 must not be merged independently of #200. Integrate and validate #200 first, then rebase/reconcile #195 on top of the integrated writer fence, preserving the scheduler/restore lock order and all restore-specific changes. Both PRs modify SecureKeyVault.kt and MainActivity.kt extensively, so resolve the overlap by behavior/tests rather than accepting either file wholesale. If #200 cannot pass exact-head gates, port the complete tested writer fence into #195 with the same concurrency regression coverage before either branch is considered safe to integrate.


## Live refresh — December 15, 2026 (current connector observation)

- Live main immediately before this refresh: `8bc6ec6b08f0dad3405125bb55b3da2191d568a5`. Docs hygiene run `49650300113`, Continuity Gate run `49650300147`, and Recovery Snapshot run `49650300133` all completed successfully on that exact main SHA. Snapshot artifact `16932615007` (`nous-agent-recovery-snapshot-55`) is available and not expired.
- Current PR heads and comparisons against `8bc6ec6b08f0dad3405125bb55b3da2191d568a5`: #195 `10ed80503cac72faef9af32ddafbbec31d06a131` (473 ahead / 47 behind); #199 `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` (114 / 54); #200 `5c42af63696be24648852a03895c764683cd58c3` (147 / 54); #201 `7f99e3686626e800427afc4924feca4878f18e9f` (92 / 54); #203 `e7384b85502169d70acc36fd4b76e1e164d31f96` (55 / 54). All five remain diverged; do not merge wholesale.
- Live review-thread query confirms all 158/158 inline threads resolved (87, 17, 19, 26 and 9 respectively). Latest recorded review submissions are COMMENTED, not approvals. Branch-protection settings remain inaccessible to this integration (403).
- Exact-head workflow-run lookup returned no runs for the five current PR heads. Ancestor-head runs remain historical only. Build378 is still the latest verified integrated Full/Lite release; no Build379 APK or current-head process-death pass is claimed.
- Integration order remains #200 credential fence before #195 scheduler/restore. #199 parser, #201 build bootstrap and #203 GUI can be reviewed independently while integration conflicts are reconciled.


## Additional PR #195 restore finding — branch-only

The current #195 source was inspected specifically against the reported “backup restore finished but visible app state did not change” symptom. The encrypted restore path now stages restored provider/model, endpoint, prompt/persona, routing, appearance and other settings into Compose state with rollback snapshots; it reads back restored conversations before COMMITTED; and its post-commit callback reloads conversation, trigger, pending-action, heartbeat, credential, memory and assistant-persona caches. A scheduler handoff failure after durable commit is reported separately and does not suppress publication of other restored panels. This was documented in branch commit `c289493229d0a9749bec01a4d8cf6eb755dba1bc` in `docs/PR195_SCHEDULER_SERIALIZATION_REPAIR.md`.

This is not yet integrated or validated on the updated PR head. A focused Compose-level test that asserts restored settings are visible in the running screen remains desirable. Current PR #195 comparison against main `c98064f00aad0914a3072f69c12bf989e41fe497` is 524 ahead / 49 behind; exact-head CI and fresh review remain required.


## Mainline documentation validation refresh — December 15, 2026

- Live main immediately before this refresh: `1af5e8fa692a097c7e3c405210d8179c7fb74917`. Docs hygiene run `49652156662` and Continuity Gate run `49652156689` both passed on that exact SHA. Recovery Snapshot run `49652156790` completed successfully; artifact `16932028384` (`nous-agent-recovery-snapshot-59`) is available.
- Recomputed PR comparisons against this main SHA: #195 524/51, #199 114/58, #200 147/58, #201 92/58, #203 55/58 (ahead/behind). All remain diverged.
- PR #195 current head is `c289493229d0a9749bec01a4d8cf6eb755dba1bc`; its PR description and repair document now record the backup-restore UI publication audit. Exact-head Android/process-death CI and fresh independent review are still absent.
- No Build379 APK is verified. Build378 Full/Lite remains the latest verified release baseline; physical ARM64 acceptance and current Dropbox source mirror remain outstanding.


## Gemini Free-Only routing repair — December 15, 2026 (PR #195 branch-only)

- Forensic trace found the production route builder set Gemini `isFreeTier` using an account-tier classifier that intentionally returned UNKNOWN. Free-Only removed that route. Existing optimizer tests used hand-built Gemini routes marked free, so they missed the production path. This explains a concrete class of question failures when Gemini is the only configured route and no other verified free route is available.
- PR #195 now includes a key-bound owner attestation in Settings > Behavior, default-off and not included in portable NOUS settings backups. It stores only a SHA-256 fingerprint of the current Gemini key, is invalidated by key changes, and is never honored in guest sessions. Only Gemini 3.8 Flash, 3.6 Flash and 3.5 Flash-Lite can pass after confirmation. Paid routes remain blocked unless the separate existing Allow Paid Fallback permission is explicitly enabled.
- Retired/superseded Gemini model IDs are normalized on both provider-model map load and legacy `gemini_model` preference load. Free-Only now produces a specific diagnostic when a configured Gemini key is blocked because its account Free Tier has not been confirmed.
- Tests added for the allowlist, model migrations, unverified/verified routing and diagnostics. Current PR #195 head `103aafaaa16245d5c4819b5dc5817ab8fa151b42`; comparison against main `41c81bcf3a5a80784b70894afff0a8425f3773ca` is 545 ahead / 53 behind. Exact-head CI was not found; no merge or build is claimed.
- Official Google sources: Gemini API pricing `https://ai.google.dev/gemini-api/docs/pricing`; deprecations `https://ai.google.dev/gemini-api/docs/deprecations`. Verified model lifecycle: 2.5 Flash routes to 3.5 Flash-Lite; 3.5 Flash routes to 3.6 Flash; 3.7 Flash routes to 3.8 Flash.

## Mainline validation refresh — December 15, 2026

- Main `41c81bcf3a5a80784b70894afff0a8425f3773ca`: Docs hygiene `49652470784`, Continuity Gate `49652470762`, Recovery Snapshot `49652470812` all passed on the exact SHA. Snapshot artifact `16932498416` (`nous-agent-recovery-snapshot-61`) is available and not expired.
- Recomputed comparisons: #195 545/53, #199 114/60, #200 147/60, #201 92/60, #203 55/60 (ahead/behind). All remain divergent and not merge-ready.


## Gemini route UI consistency follow-up — December 15, 2026

- PR #195 head advanced to `bc9b52cba34536e0f98cb35d0ac973112c37fb60`. The Provider settings model-eligibility label now reads the same key-bound owner attestation as the route builder. Legacy `gemini_model` preference loading is normalized, in addition to the provider-model JSON map.
- Comparison against main `772076264dc879604fb216760964e30a002e2872`: #195 547/55, #199 114/62, #200 147/62, #201 92/62, #203 55/62 (ahead/behind). All five remain diverged; no exact-head Android CI found for PR #195.
- Main `772076264dc879604fb216760964e30a002e2872` passed Docs hygiene `49653887816`, Continuity Gate `49653887753`, and Recovery Snapshot `49653887817`; artifact `16931713627` (`nous-agent-recovery-snapshot-64`) is available.


## Dropbox documentation and Build378 archive sync — December 15, 2026

- Dropbox Paper continuation handoff is now titled `NOUS CONTINUATION HANDOFF — December 15, 2026`, revision 104. The Project Control Center is revision 277, the Universal Assistant Roadmap is revision 204, and the Build/Integration History is revision 205. Each includes a current checkpoint based on GitHub main `c4bc62519d1bfead5692e2de2412ed40089e5665` and the current PR queue.
- Build378 Dropbox files were located and metadata-verified: installer bundle `/NOUS/Builds/APK/NOUS-Build378-Installers-and-Verification.zip` (66,198,688 bytes); source archive `/NOUS/Builds/Source-Archives/NOUS-Build378-source-archive-run3554.zip` (2,809,612 bytes); diagnostics `/NOUS/Builds/Diagnostics/NOUS-Build378-diagnostics-run3554.zip` (86,297,085 bytes); supply-chain evidence `/NOUS/Builds/Diagnostics/NOUS-Build378-supply-chain-evidence-run3554.zip` (67,012,076 bytes).
- These are Build378 artifacts. The latest PR #195 branch source archive has not been uploaded; do not claim Dropbox contains the current branch source. No Build379 artifact is available.
- Main `c4bc62519d1bfead5692e2de2412ed40089e5665` passed Docs hygiene `49654140145`, Continuity Gate `49654140194`, and Recovery Snapshot `49654140072`; recovery artifact `16931604586` is available.


## PR #195 final branch review — December 15, 2026

- PR #195 current head: `7faab865d9f26de0ada3f9d2e405ab8ca82b5af5`. It now includes: restore UI state publication/rollback handling; a key-bound, owner-only Gemini Free Tier attestation defaulting off; guest/locked-owner exclusion; current Gemini model catalog and legacy model migration; actionable Free-Only diagnostics; synchronized provider eligibility UI; tests for attestation allowlist, session ownership, model migration and route filtering.
- The API-key-specific diagnostic is emitted only when a Gemini API key is configured. Linked-account-only Gemini sessions remain blocked by Free-Only and are not directed to an API-key confirmation control they cannot use.
- Comparison against main `0fffd52635639bd27f6bbe10a459f2f6cb616dbe`: #195 555/59, #199 114/66, #200 147/66, #201 92/66, #203 55/66 (ahead/behind). All remain diverged. No exact-head Android CI/status checks were found for current PR heads.
- Mainline docs/continuity/recovery last passed on `c4bc62519d1bfead5692e2de2412ed40089e5665`; subsequent main commits were documentation-only. No Build379 APK is verified.


## Dropbox sync and exact-main validation — December 15, 2026 (22:30 UTC)

- Dropbox Paper continuation handoff revision 105, Project Control Center revision 278, Universal Assistant Roadmap revision 205, and Build/Integration History revision 205 now carry the December 15 live status. Build378 installer/source/diagnostics/supply-chain archive metadata remains verified; current PR #195 source archive is not uploaded.
- Current main before this refresh: `2a0c4259feba7c9d14fe3f0b1c41c38ce816b611`. Docs hygiene run `49655300814`, Continuity Gate `49655302396`, and Recovery Snapshot `49655300829` all passed on that exact SHA. Recovery artifact `16934256463` (`nous-agent-recovery-snapshot-70`) is available and not expired.
- Current PR heads against this main: #195 `7faab865d9f26de0ada3f9d2e405ab8ca82b5af5` (555/61); #199 `ba8c9f0dfc4c348ffefd1f0f7ad43a4ea731e6a9` (114/68); #200 `5c42af63696be24648852a03895c764683cd58c3` (147/68); #201 `7f99e3686626e800427afc4924feca4878f18e9f` (92/68); #203 `e7384b85502169d70acc36fd4b76e1e164d31f96` (55/68). All remain diverged; no exact-head Android CI/status checks found.


## Backup restore persistence correction — December 15, 2026

- A further audit found the generic preference restore could overwrite the normalized provider-model map with the raw legacy backup string after `onSaveSettings` had already persisted the normalized Compose state. The live UI and persisted preference could therefore disagree after import, and a legacy-only `gemini_model` backup could fail to replace the current selection.
- PR #195 now uses `ProviderCatalog.normalizeRestoredProviderModelSettings` to merge current and restored provider selections, normalize superseded Gemini IDs, prefer a modern Gemini entry, fall back to legacy `gemini_model` when the modern map omits Gemini, and preserve other provider selections. The same normalized settings map is used for Compose state and final read-back-verified persistence. Malformed JSON fails closed and rolls back.
- Tests cover modern/legacy precedence, legacy-only override, other-provider preservation, malformed JSON, and Robolectric persistence/read-back. This is branch-only and not yet exact-head CI/device validated.
- PR #195 current head `27c8853841f7630be4a50726b20335660b4867e8`; comparison against main `239ffbb8bcb7782a8157063c0ae8e25ad61e13e1`: 563 ahead / 63 behind. Other PR comparisons: #199 114/70, #200 147/70, #201 92/70, #203 55/70. All remain diverged.


## Dropbox restore-persistence sync — December 15, 2026 (22:45 UTC)

- Dropbox continuation handoff revision 106, Project Control Center revision 279 and Roadmap revision 206 now include the PR #195 provider-model restore persistence correction. Build/Integration History remains revision 205 because no new integrated build exists.
- PR #195 current head is `27c8853841f7630be4a50726b20335660b4867e8`; the restore path now normalizes and merges modern/legacy provider model preferences before both Compose state publication and final preference read-back. Added unit and Robolectric tests cover legacy-only override, modern map precedence, other-provider preservation, malformed JSON and persistence.
- Current main before this handoff update: `239ffbb8bcb7782a8157063c0ae8e25ad61e13e1`; PR comparisons: #195 563/63, #199 114/70, #200 147/70, #201 92/70, #203 55/70. No exact-head CI is available; do not merge or claim Build379.


## Credential durability overlap integrated into PR #195 — December 15, 2026

- PR #195 current head `94cb221992057d8f8699b9e807ea92f78c979cfd` now contains a source-level port of PR #200's credential durability changes while preserving the restore journal and UI publication work.
- Ported `AetherSettingsPreferenceWriteLock`, locked MainActivity preference handles, durable encrypted-blob commit and exact-type rollback, malformed authority-marker fail-closed reads, nondurable-commit failure gating, OpenRouter free-quota and AppFunctions consent write fencing, and consistent lock use for backup export/system-restore snapshots and restore/rollback writes.
- Ported 15 SecureKeyVault read/concurrency regression tests and the shared preference lock test suite. The four non-overlapping PR #200 source/test files now match PR #200's hardened versions; SecureKeyVault's four core load/save functions also match. MainActivity retains PR #195's restore and Gemini fixes plus PR #200's save-failure handling.
- PR #200 remains open but should not be merged independently while this combined branch is validated; a comment was added to #200 explaining the port. This is not a merge. Exact-head Full/Lite, lint/R8/size, credential concurrency, process-death/no-replay and device restore validation remain required.
- Main `bbda83e36e18bd5df429111a09dc4a013f0952fa`: Docs hygiene `49656214068`, Continuity Gate `49656214029`, Recovery Snapshot `49656214174` all passed on the exact SHA; artifact `16934590117` is available. PR comparisons against this main: #195 575/67, #199 114/74, #200 147/74, #201 92/74, #203 55/74. No exact-head PR Android CI/status checks found.


## Final checkpoint before continuation — December 15, 2026 (22:55 UTC)

- Current main before this handoff update: `666155b2f7415416c6f0c8b708a122403f006115`; commits after validated parent `bbda83e36e18bd5df429111a09dc4a013f0952fa` are documentation-only. Docs hygiene `49656214068`, Continuity Gate `49656214029`, and Recovery Snapshot `49656214174` passed on bbda83e; artifact `16934590117` is available.
- Dropbox Paper continuation handoff/control-center/roadmap/build-history revisions are now 108/281/208/205. Build378 archives remain metadata-verified; PR #195 current source archive is not uploaded.
- PR #195 current head `94cb221992057d8f8699b9e807ea92f78c979cfd` includes restore persistence fixes, Gemini Free-Only owner attestation and the source-level credential durability port from PR #200. Current comparison against main 666155b: #195 575/69, #199 114/76, #200 147/76, #201 92/76, #203 55/76 (ahead/behind). All remain diverged; exact-head Android CI/status checks are absent.
- PR #200 must not be merged independently while its credential durability changes are already ported into #195. Combined branch still needs exact-head Full/Lite, lint/R8/size, concurrency, process-death/no-replay, Compose restore and owner-device validation.


## Clean combined integration candidate — PR #204 — December 15, 2026

- Created draft PR #204 `integration: validate PR195 combined security and restore work against current main`, head branch `integration/pr195-combined-mainline-20261215`, base `main`. Current exact head: `e5a290ea7fd474922f8ea920ee66f73d6cb94a93`; comparison against main `7dcc9e4723778e83f788c0bb5c9bdb039b80d64d`: 40 ahead / 0 behind. It is a clean main-based candidate and remains draft/non-merge-ready.
- Scope consolidates scheduler/restore/SMS/deep-control changes from PR #195 with credential durability and shared preference-write serialization from PR #200. Do not merge PR #200 separately if PR #204 is accepted. Original PR #195/#200 remain open and divergent; no supersession/closure has been done.
- Exact-head workflow runs and commit statuses are currently absent for #204. GitHub workflow definitions include PR triggers for the changed Android/workflow paths, but no execution has appeared. No local build/test was run in this environment. Treat all new tests as unexecuted until CI evidence is obtained.
- Added `verifiedGeminiFreeTierPassesFinalRouterWhileUnverifiedTierIsBlocked` to `RouterAndExportTest.kt`: it checks that an unverified Gemini route is blocked without provider invocation and that the same model is admitted only when the attestation-derived route flag is true.
- Rechecked the final router boundary: non-OpenRouter routes are filtered by `route.isFreeTier`; MainActivity builds the Gemini route flag from `ProviderCatalog.isModelFreeTier(..., geminiFreeTierVerifiedForSession)`. The generic billing classifier is used in the OpenRouter-specific branch; the suspected direct Gemini classifier bypass is not present. This corrects the preliminary concern raised during investigation.
- Required before merge: exact-head Full/Lite tests, lint, R8, APK assembly, Lite size budget, SBOM, process-death/no-replay, docs hygiene, continuity, independent review, and physical ARM64 owner-device restore/authorization acceptance. Build378 remains the latest verified integrated release; no Build379 APK is claimed.


## Parallel clean integration candidates — December 15, 2026 (23:17 UTC)

**Main checkpoint:** `003e51e85ed2f023142f7dd61e184f33506d21a7`. Main Docs hygiene `49668502839`, Continuity `49668502798`, and Recovery Snapshot `49668502762` passed; artifact `16937869817` is available. Build378 remains latest verified Full/Lite release; no Build379 APK.

### PR #204 — combined scheduler/restore + credential durability
- Branch `integration/pr195-combined-mainline-20261215`, head `2baec372158259fce337fc498a435bd45fc3d80b`, 52 ahead / 4 behind main. It consolidates PR #195 scheduler/restore/SMS/deep-control with PR #200 credential durability and shared preference-write serialization. Keep original #195/#200 open; do not merge #200 separately if #204 is selected.
- Latest exact-head Docs hygiene `49671793441` passed; Continuity `49671793144` passed. Full/Lite `49671793219` and process-death/no-replay `49671793240` are in progress.
- The previous exact-head Full run completed 919 tests with two failures. The test report was downloaded and inspected. One exposed a production race: restore snapshot capture released the credential preference lock before durable journal publication. The current head now holds the preference-write monitor before the restore journal monitor across snapshot capture, pending recovery and rollback. The second was a test timing defect: the scheduler is intentionally asynchronous; the race test now waits for the owner-enabled schedule callback. These fixes are not validated until the current run passes.
- The Gemini final-router test passed in the previous 919-test run: unverified Gemini is blocked without provider invocation; the attestation-derived free route is admitted.

### PR #205 — isolated Gradle bootstrap security
- Branch `integration/pr201-gradle-bootstrap-mainline-20261215`, head `3fd71347e0c0c692d26a5a769a065ecc60928295`, 24 ahead / 0 behind main. Isolated from the divergent historical PR #201.
- Exact-head Windows bootstrap `49670807819`, Docs hygiene `49670808003`, and Continuity `49670807805` passed. Android Full/Lite `49670807812` and process-death/no-replay `49670807878` remain in progress.
- Includes a 256 MiB POSIX streaming download ceiling, Windows PowerShell SHA-256 via .NET, quote-safe Windows Gradle project path, safe staged extraction/cache promotion, retry/deadline tests, Gradle warning capture, and SHA-pinned Node 24-compatible checkout/setup-java/setup-python actions.
- Compatibility caveat: Kotlin 2.4.21's fully supported Gradle range ends at 9.7.0; Gradle 9.9.4 is a security-first compatibility exception and warning output must be reviewed. Do not claim a fully supported matrix solely because CI compiles.

### Legacy divergent branches
- #195 `c46f55e85e415367597187ac4a76dcedd5a6f5df`: 578 / 75 ahead/behind.
- #199 `4a9864b145fe123b495cd588eeafb31f610d899f`: 117 / 82.
- #200 `5c42af63696be24648852a03895c764683cd58c3`: 147 / 82.
- #201 `7f99e3686626e800427afc4924feca4878f18e9f`: 92 / 82.
- #203 `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`: 63 / 82.
- All legacy branches remain divergent. #204/#205 are the clean current-main candidates for the first two workstreams. No feature merge is claimed.

**Next:** finish current-head Full/Lite and process-death jobs for #204/#205, inspect any failure artifacts, obtain fresh independent reviews, reconcile documentation-only main commits, then merge sequentially only after exact-head gates and physical ARM64 owner-device acceptance. Dropbox Paper handoff/control-center/roadmap/build-history are synchronized at revisions 111/284/211/208.


## Live integration and cleanup checkpoint — December 15, 2026 (23:55 UTC)

### Mainline and continuity
- Current observed main before this handoff update: `6fc279542d2dea094ad9f6932063e5cb8c657052`.
- Exact-main Docs hygiene `49672253465`, Continuity Gate `49672253320`, and Recovery Snapshot `49672253400` all passed. Recovery artifact `16942002399` (`nous-agent-recovery-snapshot-86`) is available and not expired.
- Build378 (`1.10.324`, versionCode 378) remains the latest verified integrated Full/Lite release. Build379 has not been produced or verified.

### Current integration candidates
- **PR #204**: `integration/pr195-combined-mainline-20261215`, current head `5e96edca41d18608c6bd2e4c105258979c13e975`, 53 ahead / 6 behind main. Exact-head Android Full/Lite run `49672683674` is still in progress; bootstrap and committed-source verification passed, with Full/Lite tests/lint/APK assembly running. Exact-head process-death/no-replay `49672683600` passed. Docs hygiene `49672683601` and Continuity Gate `49672683651` passed. Gemini owner-confirmation final-router regression is included but has not yet been executed by Android CI. Six mainline commits are missing from this candidate; reconcile before merge and rerun affected gates.
- **PR #205**: `integration/pr201-gradle-bootstrap-mainline-20261215`, latest head after this handoff's companion Gradle doc checkpoint `c24403cd01cfee14b2476228faeff6af33fe267a`, 41 ahead / 2 behind main. No exact-head workflow run or commit status was found. Earlier head `3fd71347e0c0c692d26a5a769a065ecc60928295` passed Windows bootstrap, Android Full/Lite, docs hygiene and continuity; its process-death/no-replay run was cancelled. Gradle 9.9.4 remains a compatibility exception because Kotlin 2.4.21's supported Gradle range ends at 9.7.0. Keep explicit compatibility review as a gate.
- **Legacy PRs #195/#199/#200/#201/#203** remain open and divergent: #195 578/77, #199 117/84, #200 147/84, #201 92/84, #203 63/84 ahead/behind main. PR #200 credential durability is included in #204; do not merge it separately if #204 is accepted. PR #201 Gradle work is represented by #205; do not merge both.
- All 158 historical inline review threads across legacy PRs are resolved, but current approvals are zero; resolved threads are not approval of the latest heads. Branch-protection read remains unavailable to the GitHub integration (403).

### Cleanup / merge discipline
- Only seven PRs are currently open: #195, #199, #200, #201, #203, #204 and #205. #204 and #205 are isolated current-main integration candidates; #199 and #203 still need independent reconciliation.
- Do not close legacy PRs or delete source branches until their replacement candidates have passed exact-head CI, independent review and merge. Once #204/#205 are accepted, close only the superseded PRs explicitly and preserve their history.
- Do not publish Build379 until candidate branches are reconciled with main, exact-head Android Full/Lite and process-death/no-replay pass, security/supply-chain review is complete, independent approval is recorded, and the resulting main SHA is validated.
- Dropbox Build378 archive metadata remains verified. PR #204/#205 source archives are not yet archived.

### Immediate next actions
1. Finish run `49672683674` on PR #204; inspect all test failures, lint/R8/size/SBOM output and artifact metadata.
2. Reconcile the six missing mainline commits on #204 and two on #205 without rewriting or dropping candidate work; rerun exact-head workflows.
3. Get current-head CI for #205 (including POSIX and Windows bootstrap, Android Full/Lite and process-death/no-replay); review Gradle compatibility warnings.
4. Reconcile PR #199 parser hardening and PR #203 UI/provenance work as separate current-main candidates; avoid creating more abandoned branches.
5. Update this handoff and `docs/agent-state.json` after every material change. Keep Dropbox Paper in sync only after GitHub source-of-truth records are current.


## Validation update — December 15, 2026 (19:15 EST)

- Main observed before this update: `3ed7e94d3a47099a19e39064d6a8f73329429dd7`.
- PR #204 remains at `5e96edca41d18608c6bd2e4c105258979c13e975`, now 53 ahead / 9 behind main. Exact-head process-death, docs hygiene and continuity passed; Android Full/Lite run `49672683674` remains in progress, with no APK artifacts yet.
- PR #205 latest head is `c24403cd01cfee14b2476228faeff6af33fe267a`, 41 ahead / 5 behind main. Exact-head Linux/POSIX bootstrap `49680568039`, Windows bootstrap `49680568222`, docs hygiene `49680568107` and continuity `49680568003` passed. Android Full/Lite `49680568060` and process-death/no-replay `49680568023` are in progress.
- PR #199 parser branch received a validation checkpoint commit `4065be4036ae92c3e5b4952b950fb0442bd42d91`; PR #203 GUI branch received checkpoint commit `72ea67a4157d8f2d3842282ee0f5cdbd1a0fadfe`. Neither has an exact-head workflow run discovered yet. Their divergence remains high (118/87 and 64/87 ahead/behind respectively).
- PR #205's current Gradle compatibility exception and PR #204's missing mainline commits remain blockers. No branch has been merged and no Build379 is claimed.


## Superseded-PR safety and UI hardening — December 15, 2026 (19:20 EST)

- Legacy PRs #195, #200 and #201 are now Draft with explicit notices identifying their replacement candidates (#204 for #195/#200; #205 for #201). Their branches remain preserved; no source deletion or PR closure was performed.
- PR #203 now includes ProviderAttributionFormatter hardening: provider-supplied labels are whitespace-normalized, non-whitespace ISO control characters removed, and bounded to 80 characters. Regression tests cover missing attribution, actual provider preservation, newline/control injection and output bounds. Current head 8514c51c25c6d18e7a68b3dd3c2b1eb1fd9be2ef plus test and normalization commits ending bf95998a98b98da0155d843280c2e1079f404f4a; no exact-head CI found, so this remains unvalidated.
- PR #199 current checkpoint head 4065be4036ae92c3e5b4952b950fb0442bd42d91; no exact-head CI found. Its scope spans parser, document extraction, research workspace, lifecycle tests and workflows; reconcile minimally against main.
- PR #204/205 validation status remains as above: #204 Android Full/Lite running with process-death/docs/continuity passed; #205 Android and process-death running with Linux/Windows/docs/continuity passed. No APK artifacts available yet.
- Keep all legacy PRs open as Draft until replacements pass and merge. Do not delete branches or publish Build379 prematurely.


## Forensic security and branch-state delta — December 15, 2026 (19:25 EST)

- Current main before this handoff update: `45658ea3c9213c3199c43823fc1714cd412142a8`.
- PR #199 source repair now bounds DOCX/XLSX ZIP expansion (8 MiB per XML entry, 64 MiB total expanded data, 256 entries) and fails closed with an explicit warning. Added an oversized-DOCX regression. Source head `4170e28d5dcbaa0de09f1d51ce48b076627863fe`, followed by docs checkpoint `6a01e1395d7212dcb689efd45cfadd7b53f606e3`. Not compiled or executed. Current compare 121 ahead / 91 behind.
- PR #203 provider attribution now sanitizes untrusted upstream labels (whitespace normalization, control-character removal, 80-character cap). Test now uses an actual newline and NUL. Current head `bd17cba095d62d6c6ef41cc24d40ecb02c0bf3cf`. Not compiled or executed. Current compare 68 ahead / 91 behind.
- PR #204 remains at 53 ahead / 13 behind; exact-head process-death/docs/continuity passed; Full/Lite CI still running.
- PR #205 remains at 41 ahead / 9 behind; exact-head Linux/Windows/docs/continuity passed; Full/Lite and process-death still running.
- Legacy #195/#200/#201 are Draft with supersession notices; their branches remain preserved. #199/#203 remain separate workstreams, not merge-ready.
- Dropbox Paper current revisions before this delta: handoff 113, control center 286, roadmap 213, build history 210. Refresh after the canonical GitHub ledger is updated.


## Provider-attribution sink closure — December 15, 2026 (19:30 EST)

A final display-sink audit found two raw provider-name outputs remaining after the initial formatter integration: the Live Context snapshot and copied route-diagnostics text. Both now call ProviderAttributionFormatter, matching the transcript path. Persisted ChatMessage metadata is deliberately unchanged to preserve raw upstream evidence; only presentation sinks are sanitized.

- PR #203 current branch head after this code and documentation update: `373a990a3425af20c983a007b5bbfe6810eeb308`, 70 ahead / 94 behind main `3aa613eac8ff860325424f322cea64040fb0d34b`.
- Provider label formatter normalizes whitespace/newlines, removes non-whitespace ISO control characters and caps output at 80 characters. Tests include actual newline and NUL input.
- No exact-head CI or process-death result found for this PR; all sanitizer changes remain unvalidated.
- PR #199 latest head remains `6a01e1395d7212dcb689efd45cfadd7b53f606e3`, 121 ahead / 94 behind; bounded archive extraction repair is unvalidated.
- PR #204/#205 exact-head workflows remain in progress. Do not close the draft legacy PRs or publish Build379.


## 2026-12-17 AppFunctions privilege probe correction

Commits `0ca66165f2e3d21c8a40882e0731cabe19990adb` and `e59cea9474ba76c61533a14e022b8702a765fca4` correct the diagnostic so a held assistant role plus `EXECUTE_APP_FUNCTIONS_SYSTEM` is not falsely reported as lacking cross-app invocation privilege. Runtime availability is based on `AppFunctionManager.getInstance(appContext)` rather than AndroidX class presence alone; system privilege still does not bypass NOUS host-adapter or owner-authorization gates. Exact-head Android and process-death checks are pending; Docs and continuity passed.

Follow-up regression coverage: the pre-API-36 fail-closed test now sets both AppFunctions execution permission facts to granted and still asserts cross-app/system invocation remains unavailable when the platform API/runtime is unsupported.

## Live integration checkpoint — 2026-12-17 (22:10 UTC)

**Verified main:** `7cefca9e03a797d2144b97d18b7510fdf09941b3`. Build378 (`1.10.324`, versionCode 378) remains the last verified integrated Full/Lite APK pair. Do not describe Build381 as a mainline release or claim a downloadable APK until its exact-head CI artifacts are retrieved and checked.

### Completed integration

- PR #231 merged to main as `4826a13fee72ac86221b42ac6c851c64f49a6ac3`: bounded A2A Agent Card metadata parser and unit tests (2 new files, 303 additions). The parser performs no network access or remote execution. A follow-up main commit clarified that hostname syntax checks do not constitute DNS resolution or SSRF protection.
- Main documentation now records the A2A parser's scope and the security requirements for any future HTTP discovery client.

### Active exact-head work

- PR #230 — Build381 GUI / Copy Chat provenance. Branch `feature/gui-redesign-20261217`; head `62fc60e52711e415a04f3f2e191c984cc2fd5d6a`; base main `7cefca9e03a797d2144b97d18b7510fdf09941b3`. Version `1.10.327`, code 381. Docs and continuity pass; Full/Lite Android CI and process-death are running. The diagnostic redactor now covers generic tokens/secrets, private keys, session IDs and X-API-Key in addition to bearer credentials, passwords, cookies, JWTs and common provider tokens. The feature remains owner-initiated; source and tool provenance are not shown in ordinary chat.
- PR #232 — optional Full-only FunctionGemma local tool router. Head `34b9ace0230bc8736b8afbabd03b896875eaf1aa`; base current main. Docs and continuity pass; Full/Lite Android CI and process-death are running. It remains a non-default, owner-imported model POC that proposes at most one registered read-only tool; it is not a chat provider or executor.
- PR #233 — current-main emulator ADB readiness recovery. Head `f278a6e185995f1d4564923284b6644ffd35e75c`; base current main. Docs and continuity pass; process-death is running. It adds bounded offline-transport reconnect, host-side success/failure tests and workflow integration. The local host-side test passed.

### Preserved work awaiting clean integration

- PR #221 unified capability execution: now Draft. Its old branch is 9 commits behind and carries a broad 468-commit divergent history plus MainActivity changes that overlap Build381. Do not merge it directly; selectively port the runtime and tests after Build381 is integrated.
- PR #223 Android permission-safe SMS/Bluetooth: now Draft. Keep its source and tests; port onto the validated Build381 MainActivity after #230 merges, then run exact-head Full/Lite and process-death checks.
- PR #222 emulator recovery: closed as superseded by #233. Its original branch remains preserved.

### Next sequence

1. Finish #230 exact-head Full/Lite tests, lint, APK assembly and process-death/no-replay. Retrieve both APKs and verify package IDs, version metadata, sizes, SHA-256 and artifact provenance.
2. Merge #230 only after those checks pass; verify resulting main CI and retrieve the mainline Build381 APK pair.
3. Rebase/merge #232 and #233 onto the resulting main commit, rerun exact-head checks, and merge only after their gates pass.
4. Port #223 permission-safe messaging and Bluetooth work onto the new mainline GUI; then selectively recover #221 unified capability execution.
5. Update this handoff and agent-state after each merge. Build378 remains the release checkpoint until the above evidence is complete.
