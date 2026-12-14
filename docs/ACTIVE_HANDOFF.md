# Active NOUS Agent Handoff

**Updated:** 2026-12-14 16:27 UTC  
**Authority:** Owner direction is to finish verified work into `main`, continue parallel workstreams, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`. Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, `docs/GUI_RESEARCH_AND_DIRECTION.md`, `docs/ROADMAP.md`, this handoff and `docs/agent-state.json`; then verify live refs and exact-head checks.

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


## Credential rollback type preservation — 2026-12-14 22:34 UTC

- Renamed `CredentialCommitNotDurableException.cacheRollbackCommitted` to `rollbackDiskCommitSucceeded`. The previous name incorrectly implied that a false `SharedPreferences.commit()` meant the in-memory cache had not been restored; the boolean actually reports whether disk durability of the rollback was confirmed.
- Failure text now distinguishes the in-memory restoration from an unconfirmed disk rollback and explicitly avoids further preference writes in the same settings save.
- Added a regression using a malformed `StringSet` authority marker to verify rollback restores its raw type and values without coercion, while ordinary reads remain fail-closed until authenticated recovery.
- Exact-head Full/Lite and process-death checks are required after this source/test update; no merge or release is claimed.


## Owner operating directive and authoritative CI pointer — 2026-12-14 22:42 UTC

- Synchronized `docs/AGENT_CONTINUITY_PROTOCOL.md` with current main so section 11 is the canonical nonblocking parallel-execution policy. It explicitly requires launching long-running work and then advancing independent workstreams, researching upstream changes before adopting them, inspecting prior work before repairs, and returning to pending operations after meaningful progress.
- `docs/agent-state.json.owner_operating_directive.canonical_policy` now points to that exact section. The protocol is not merely an exit checklist.
- Corrected `main_checkpoint.latest_successful_android_ci` to run `49373621541` on `cb82bdb343488f97c329a5cf49917a461e891f6c`; Build378 / 1.10.324 / versionCode 378 remains the last verified integrated app build until artifact verification completes.
