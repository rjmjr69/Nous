# Active NOUS Agent Handoff

**Updated:** 2026-12-14 16:27 UTC  
**Authority:** Owner direction is to finish verified work into `main`, continue parallel workstreams, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`. Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, `docs/GUI_RESEARCH_AND_DIRECTION.md`, `docs/ROADMAP.md`, this handoff and `docs/agent-state.json`; then verify live refs and exact-head checks.

## Current live status — 2026-12-15 01:34 UTC (authoritative)

### Mainline and verified APK

- Live main SHA: `6392472dad5014054ba5ae73e6e095a764819c96`. The application source is still Build378; the latest main commit is documentation-only.
- Latest integrated build: Build378 / versionName `1.10.324` / versionCode `378`; successful Android CI run `49412900410` on source SHA `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full debug APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite debug APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`. Lite is 423,796 bytes under the 29,360,128-byte ceiling.
- Dropbox Build378 installer, source, diagnostics and supply-chain uploads are complete. Metadata confirms paths, file IDs, sizes and Dropbox content_hash values; no byte-for-byte source SHA-256 equivalence is claimed. Physical ARM64 owner-device acceptance remains pending.
- Process-death/no-replay last passed on `cb82bdb343488f97c329a5cf49917a461e891f6c`; no fresh pass is claimed for current main SHA `6392472`.

### Active workstreams and exact-head evidence

| PR | Workstream | Current source head | Exact-head status | Next gate |
|---|---|---|---|---|
| #195 | Scheduler, owner actions, restore, SMS and updater security | `73d1df96f2058becf2c8cfbb8e2527a6ba8cc6f9` | Full/Lite and process-death running; docs and continuity passed. Two major review findings were verified fixed in current code and resolved. | Inspect current CI results; process-death must pass; fresh review and physical-device gate remain. |
| #199 | Linear/context-aware HTML and CDATA parsing | Code head `0be72094a7c6552fe445e556cb8345f77eb2f648`; ledger repair commit `ceb6f1c418a9ad8f4a6f34dac3adcbeb22c39be9` | Previous Android CI failed in continuity preflight before Gradle because ledger schema was stale; process-death failed during emulator/system startup. Review threads are resolved. Agent-state schema and live workstream evidence have now been repaired; fresh checks required. | Confirm reruns on the updated branch head, then inspect parser tests and emulator logs. |
| #200 | Credential durability and shared preference writer coordination | `182906dab47d9998ff31982b93e7da4b838b35b1` | Full/Lite running; process-death failed during emulator startup; docs and continuity passed. Quota persistence/clear/reset use the same `AetherSettingsPreferenceWriteLock`; the major quota-writer review finding was verified and resolved. | Complete Full/Lite, synchronize the PR200 ledger checkpoint, retry process-death, and obtain fresh review. |
| #201 | Gradle 9.9.4 wrapper-only security update | `0edad15e4301d147f56b6e8113279498bcf357ca` | Full/Lite, docs and continuity passed; process-death failed during emulator startup. Review still identifies a cold-cache portability issue because the wrapper depends on GNU `timeout`. | Remove the host dependency or explicitly validate supported hosts; fix handoff/archive evidence; rerun exact-head gates. |
| #202 | Combined Gradle 9.9.4 + AGP/Kotlin trial | `2661df48d0963a99872e48490c1d4080cdfe9f95` | Docs and continuity passed; process-death running; Full/Lite failed three toolchain-contract tests due expected exception-message regexes not matching actual validation errors. | Fix tests and compatibility evidence. Do not merge unless Gradle/KGP/KSP support and `--warning-mode all` are demonstrated. Prefer the narrower #201 if viable; never merge both toolchain candidates. |
| #203 | Chat UI progressive disclosure | `31258cfcf4c4bd20adc43d50b3ce1950f96741b1` | Full/Lite and process-death running; docs and continuity passed. | Validate exact-head CI, accessible expansion, and installed-device appearance before merge. |

### GUI direction

The current Build378 interface already has the conversation-first chat surface, adaptive navigation and a subtle animated logo treatment. The next refinement is PR #203: provider/model, cost, routing mode and fallback explanations remain visible, while long route plans and attempt traces are collapsed behind a per-message disclosure control. This reduces transcript clutter without hiding provenance or cost. Continue the visual pass separately: composer polish, consistent surface depth, softer corners, responsive behavior and reduced-motion support. Do not add a new dependency or restore a crowded dashboard.

### Operating and integration rules

- Keep independent workstreams moving while builds and emulators run; do not wait idle for one process.
- Do not merge any branch with failed/unverified exact-head checks or unresolved major security/data-integrity findings.
- PR #195 and #200 are security-critical; do not trade away fail-closed behavior to get a green build.
- Treat emulator startup/ANR failures as failed acceptance gates, not app passes. Retry after inspecting emulator readiness, CPU/system startup and foreground-launch diagnostics.
- After each merge, verify the resulting main SHA, run integrated Full/Lite CI and applicable process-death tests, inspect APK version/package/size/SHA-256, and archive the exact resulting artifacts in Dropbox.
- All code, directive, build, branch and review changes must be reflected in the roadmap, handoff and machine-readable ledger. Branch-only work is never described as integrated.

## Previous live status snapshot — 2026-12-15 01:05 UTC (superseded by the 01:34 UTC refresh above)

### Mainline and release evidence

- Current main SHA: `6392472dad5014054ba5ae73e6e095a764819c96`. The latest main commit is documentation-only; the integrated application source remains Build378.
- Latest verified integrated app: Build378 / `1.10.324` / versionCode `378`. Exact-main Android CI run `49412900410` passed on source SHA `b3f969c62f8faea92257b52856cb43a7dbda673f`.
- Full debug APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite debug APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`. Lite is 423,796 bytes below the 29,360,128-byte (28 MiB) ceiling.
- Dropbox Build378 installer bundle, source archive, diagnostics and supply-chain evidence uploads are complete. Dropbox metadata confirms exact uploaded paths and byte sizes; Dropbox content_hash values are recorded in `docs/agent-state.json`. These are Dropbox content hashes, not SHA-256 values. The installer bundle remains a debug/test package, not a production-signed release.
- Process-death/no-replay last passed on `cb82bdb343488f97c329a5cf49917a461e891f6c`; no new process-death pass is recorded on current main SHA `6392472`. Physical ARM64 owner-device acceptance remains pending.

### Active pull requests

- **PR #195** — `feature/background-scheduler-reconciliation-current-mainline`, head `bc1faf73e92fa748e55e0825dc4c010366f86211`, 357 ahead / 0 behind. Full/Lite run `49429864720` passed; docs `49429865022` and continuity `49429864775` passed. Process-death run `49429864710` failed during emulator/system-process startup; failed job was resubmitted. Eight actionable review threads remain, including durable audit, restore recovery, SMS routing and scheduler persistence. **Do not merge.**
- **PR #199** — `security/html-cdata-linear-parser-20261214`, head `e7e6f708f4c43b3ea2ef283f01652a8f3eff7fbd`, 55 ahead / 0 behind. Parser code is unchanged from the Full/Lite-passing head `af3d922` (run `49430803625`). Added a bounded ADB wrapper inside the child process-death harness, addressing the separate-shell timeout gap. The prior process-death retry on `af3d922` was cancelled when the PR advanced; exact-head process-death, docs and continuity runs are pending on the refreshed handoff/ledger head. No unresolved inline review threads remain; fresh review is required after the documentation and harness updates. This remains the closest focused integration candidate, but it is not merge-ready.
- **PR #200** — `security/credential-commit-durability-20261214`, head `33939ae578f0d03ae048eb3b4905b3ff691f7ce8), 58 ahead / 0 behind. Full/Lite `49431737747` and process-death `49431737689` are running; docs `49431737717` and continuity `49431737677` passed. Credential durability remains isolated; latest review identifies restore/heartbeat concurrency concerns. **Do not merge until review and exact-head checks pass.**
- **PR #201** — `deps/gradle-9-9-4-security-only`, head `0edad15e4301d147f56b6e8113279498bcf357ca`, 12 ahead / 0 behind. Bounded curl retry deadlines and child-process ADB timeouts were added. Full/Lite `49433923300`, docs `49433923352` and continuity `49433923304` are running; process-death is pending. Six actionable review comments remain, including the two new timeout fixes and stale ledger/handoff records. **Do not merge yet.**
- **PR #202** — `deps/gradle-9-9-4-isolated-toolchain-trial`, head `32d370d82addc0986ecf3c4ce7cfa6154f62b71c`, 39 ahead / 0 behind. Process-death `49431785947`, docs `49431785998` and continuity `49431786011` passed; Full/Lite `49431786054` is running. Five actionable scanner/ledger review threads and architecture findings remain. Treat this as an alternative to #201, not an additional upgrade to merge alongside it.

### Nonblocking operating rule and next actions

Do not wait idle for any workflow or review. Continue independent repairs while jobs run. First finish PR #199's handoff/ledger reconciliation and process-death retry; merge only after exact-head validation and fresh review. Continue #195 security remediation independently. Keep #200 isolated for credential/restore review. Compare #201's wrapper-only security update with #202's broader toolchain trial; do not merge both. After each merge, verify the exact main SHA, run mainline CI, and update artifact provenance. Dropbox upload is complete; checksum equivalence and physical-device acceptance remain separate verification gates.

> **Historical material follows:** sections below are retained for traceability and prior decisions. Their old current-status claims are superseded by the live status table above and `docs/agent-state.json`.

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
