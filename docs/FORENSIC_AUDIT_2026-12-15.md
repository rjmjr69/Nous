# NOUS Forensic Audit — 2026-12-15

**Audit scope:** live GitHub main, open PR heads, merge-base divergence, inline review-thread resolution and review submissions, current branch source for selected high-risk findings, workflow runs, release baseline and documentation consistency.

**Evidence rule:** a workflow on an ancestor commit is historical evidence only. It does not validate the current PR head. A review thread remaining unresolved is not proof the code remains defective; inspect the current source and tests before disposition.

## Executive result

- Verified GitHub `main` before this documentation synchronization: `27f67fe9cda5bda80f819c47f03185b89676bc6b`.
- Latest verified integrated application baseline remains Build378, version 1.10.324, versionCode 378, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`. No Build379 APK is verified.
- Five PRs remain open: #195, #199, #200, #201 and #203. PR #202 is closed/superseded.
- No current PR head has matching exact-head workflow evidence in the live run inventory. Previous successful checks are on ancestor SHAs and are stale for merge acceptance.
- All five PRs are behind current main and GitHub reports merge conflicts/dirty mergeability. No PR is merge-ready.
- Dropbox's current mirror is not independently verified against the latest GitHub source/artifact evidence. README language that implied a verified backup was too strong and is corrected.
- Physical ARM64 owner-device acceptance remains pending.

## Live integration inventory

| PR | Branch | Current head | Ahead | Behind | Resolved / unresolved inline threads |
|---|---|---:|---:|---:|---:|
| #195 | `feature/background-scheduler-reconciliation-current-mainline` | `9001688dd5adae3a5642bdadd53065141506a6c6` | 521 | 46 | 87 / 0 |
| #199 | `security/html-cdata-linear-parser-20261214` | `4a9864b145fe123b495cd588eeafb31f610d899f` | 117 | 50 | 17 / 0 |
| #200 | `security/credential-commit-durability-20261214` | `5c42af63696be24648852a03895c764683cd58c3` | 147 | 53 | 19 / 0 |
| #201 | `deps/gradle-9-9-4-security-only` | `7f99e3686626e800427afc4924feca4878f18e9f` | 92 | 53 | 26 / 0 |
| #203 | `ui/message-metadata-progressive-disclosure-20261215` | `e465e2a9f891b7c57738e41dd5f8bcef9773afa2` | 63 | 53 | 9 / 0 |

The divergence counts are against the observed main ref above and are not merge estimates. The branches share different merge bases; overlapping work must be reviewed by file and commit, not merged wholesale. GitHub currently reports all 158 inline review threads resolved (87 on #195, 17 on #199, 19 on #200, 26 on #201 and 9 on #203); zero remain unresolved. This is not equivalent to approval of the latest branch heads. All latest review submissions are `COMMENTED`, with zero `APPROVED` and zero `CHANGES_REQUESTED` reviews. The latest review commits predate the current code/doc heads. The branch-protection endpoint returned 403 to this integration, so the required-approval rule cannot be independently confirmed here. Obtain a fresh independent review on the updated heads and verify branch protection in repository settings before merging.

## Exact-head workflow evidence

| PR | Latest observed successful/failed evidence | Tested SHA | Current head | Assessment |
|---|---|---|---|---|
| #195 | Android CI success; docs success; continuity success; process-death failure | `0184a1f102e059a2e13c07553299d70a5fc5e458` | `2b2470e...` | Stale; process-death failed before NOUS assertion due emulator/system startup failure |
| #199 | Android CI, process-death, docs and continuity success | `970b219482e1054b75175da2ffc2a723d18e8024` | `d1b2538...` | Stale |
| #200 | Android CI, process-death, docs and continuity success | `35cbcf88018ca7d9d1fb8f437e6a854bcf4f56b4` | `af6290d...` | Stale |
| #201 | Android CI, docs and continuity success; process-death failure | `7058f0fa338a6c8a9aeb749a3c0e0ae7611fa31f` | `e819946...` | Stale; process-death failure requires log-level classification |
| #203 | Android CI, process-death, docs and continuity success | `cda7393b91b2accd6f5862ea2e97bce9ef326349` | `72ffe74...` | Stale |

A previous failure on #195's process-death run showed Android emulator/system startup instability (including `com.android.phone` ANR and device readiness failure). This is not a NOUS replay assertion result. The branch script now contains one wrapper invocation and no duplicate `-p "$ROOT/AetherAI"` argument; the historical duplicate-argument review comment does not match the inspected current script. A fresh exact-head run is still mandatory.

## Forensic source findings and disposition

### Scheduler, policy and trigger persistence (#195)

Current branch source inspection confirms that several formerly reported findings already have code-level remediation in the current head:

- Policy save snapshots prior policy/generation/pending values and restores the SharedPreferences cache after a failed commit.
- Reconciliation completion checks generation and restores the cached marker state if its commit fails.
- Trigger rules and pending actions maintain confirmed snapshots and restore preference cache after failed writes.
- Scheduled occurrence enqueue writes the approval queue and completion tombstone in one serialized preference commit.
- Custom trigger rules with identical display names but different patterns are preserved; rule identity is not the display name.
- Heartbeat occurrence completion restores the confirmed preference cache on commit failure.
- Restore and policy access are serialized with the system restore lock; the heartbeat commit coordinator revalidates owner session, policy and rule state before durable enqueue.
- The inspected process-death runner builds via the wrapper from the `AetherAI` working directory and does not add a duplicate project `-p` argument.

**Disposition:** these are source-confirmed remediation candidates, not yet accepted fixes. Their inline threads are resolved, but the latest branch head has no matching passing CI and the latest review submissions predate the current head. Re-review the updated source and tests before integration; do not equate resolved threads with approval.

Remaining #195 test work is exact-head validation of lifecycle completion acknowledgement, scheduler retry occurrence identity, process-death probe cleanup/restoration, updater atomic replacement and concurrent partial-download isolation, and failure injection across all durable preference writes. SMS package visibility, camera FileProvider paths, audit-write gating, live owner-session checks and restore snapshot reload are source-verified fixes in the current branch and must be retained in regression coverage.

### Credential durability (#200)

Previous exact-head Full/Lite and process-death checks passed on `35cbcf8`; current head `af6290d` has advanced. Recheck all credential-bearing writers to `aether_settings`, restore rollback, snapshot publication, read-back verification and shared lock ordering against the current mainline before integration.

### HTML/parser and research integrity (#199)

Previous full validation passed on `970b219`; current head `d1b2538` is unvalidated. Re-run malformed markup, repeated CDATA, hostile raw-text, bounded-time and excerpt-byte/hash consistency tests on the exact head.

### Gradle/recovery (#201)

Previous Android CI passed but process-death failed on `7058f0f`; current head `e819946` is unvalidated. Re-run wrapper checksum/atomic promotion, bounded download, interruption/slow-trickle, snapshot pagination and run-attempt-bound job retrieval tests. Keep the isolated toolchain trial #202 closed/superseded.

### GUI (#203)

The current branch diff advances Build378 metadata/progressive route details toward Build379. Previous full validation on `cda7393` does not validate current head `72ffe74`. The diff contains a critical provenance requirement: a configured route label must not be shown as the actual upstream serving provider when the response does not report one. Display “not reported” for missing actual-provider metadata and label the configured provider separately. Re-run UI tests, Full/Lite, process-death, TalkBack/state restoration and physical ARM64 acceptance.

## Documentation and governance defects corrected

1. Historical handoff sections were presented as multiple “authoritative” checkpoints. The current handoff now has one top-level live checkpoint; earlier checkpoints are explicitly historical.
2. The machine ledger carried obsolete main SHA, PR heads and in-flight run IDs. Its live observation is refreshed and all ancestor-SHA checks are marked historical/stale.
3. README implied Dropbox was a verified mirror. It now states that Dropbox is an archive layer and each mirror must be checked against current artifact provenance.
4. The roadmap's live integration queue and GUI research implementation notes were stale. Their current status blocks now point to the live branch heads and Build378 baseline.
5. Current review counts, divergence and exact-head validation rules are documented here and in the active handoff.

Historical records and archived reports are retained for traceability; they are not silently rewritten to appear current.

## Repair and continuation queue

1. Refresh exact-head CI for all five current PR heads; prioritize #200 and #195 because their credential/restore state overlaps. Do not start duplicate jobs while matching jobs are active.
2. For #195, verify that the resolved findings remain fixed against the current source; request fresh review on the updated head, repair any remaining confirmed defect and rerun targeted tests.
3. Review #200's shared writer fence against #195 before merging either. Merge #200 only after fresh exact-head CI, independent review, and conflict-free integration; then rebase/reconcile #195 and rerun all gates.
4. Validate #199 parser independently while credential/scheduler work proceeds.
5. Reconcile #203's GUI diff and provenance display; retain minimal chat-first design.
6. Validate #201 wrapper/recovery independently; do not reopen #202 absent evidence that the isolated toolchain upgrade is necessary.
7. After each verified merge, run the required checks on the exact resulting main SHA. Build and publish a new Full/Lite release only after mainline provenance and checksums verify.
8. Reconcile Dropbox archives and handoff only after checking the actual uploaded file hashes and source references.
9. Continue the deferred #159 plan refresh and #163 OAuth AtomicFile/PKCE port; do not lose them when superseding old queues.

## Release baseline

Build378 / version 1.10.324 / versionCode 378 / app source `b3f969c62f8faea92257b52856cb43a7dbda673f`.

- Full APK: 49,988,742 bytes; SHA-256 `afbd0068f312bb5ee1882f7971ea5aa7f9a7d21e688f1b367323d7357a7aa770`; package `com.aetherai.app`.
- Lite APK: 28,936,332 bytes; SHA-256 `9f1fba0b2ecd89991b1de9c6985fa1d5de84f75c4b660b7efa425a6282f8e0a8`; package `com.aetherai.app.lite`.
- Android CI run `49412900410` verified the Build378 source/artifacts. Process-death/no-replay last passed on earlier source `cb82bdb343488f97c329a5cf49917a461e891f6c`, not Build378.
- No Build379 artifact is claimed. Physical ARM64 acceptance and Dropbox re-verification remain pending.


## Follow-up repairs after the initial audit — 2026-12-15

The following confirmed issues were repaired on their existing PR branches (no new branch was created):

| PR | Repair commit | Change | Current-head CI |
|---|---|---|---|
| #199 | `9c639130ce4a5447c1a87c55ff522d214d41c84f` | Process-death result-file reads now check the ADB `cat` result explicitly, retry only within the bounded deadline, and fail with diagnostics instead of returning false success after a command-substitution read failure. | No workflow run found for this exact head |
| #201 | `03b9c887143a8d8313293f90617d513cf39a9a89` | Same process-death result-read hardening. The current Gradle bootstrap also uses the repository-local Python download driver with a shared monotonic deadline, bounded child processes, interruptible urllib fallback, checksum-before-promotion and extraction safety. Snapshot collector includes `pending`/`requested` active states and tests. | No workflow run found for this exact head |
| #203 | `a679a35dd634155f743bbef542818c0f448ad1de` and `e465e2a9f891b7c57738e41dd5f8bcef9773afa2` | Same process-death result-read hardening. Added `ProviderAttributionFormatter` and tests; chat UI and copied diagnostics now distinguish configured provider from actual upstream serving provider and never infer actual provider when it is absent. | No workflow run found for final exact head |

Additional source/test verification:
- PR #199 currently has regression coverage for literal CDATA entity references, exact CDATA whitespace, adjacent paragraph newlines, CDATA inside title/textarea, repeated CDATA closing-tag candidate reuse, and input-bound enforcement for alternate result-link ordering. Current source uses bounded HTML for both link regex branches and preserves CDATA as structural literal segments. These are source/test-confirmed fixes but remain unverified by fresh CI on `9c63913`.
- PR #201 currently avoids a GNU `timeout` prerequisite in `AetherAI/gradlew`; the Python driver uses a single monotonic total deadline for retries and child-process transfers. The retry-count test uses a controlled clock/process mock, separate from the real-child deadline test. The snapshot collector recognizes queued, pending, requested, in-progress and waiting states and has dedicated regression tests.
- PR #203's visible message metadata already displayed missing upstream provider as “not reported”; the forensic pass found the copied-diagnostics path still fell back to the configured provider. The new formatter closes that inconsistency and has direct unit tests.

These repairs do not make the PRs merge-ready. Their branches remain behind main, all inline threads are resolved but latest reviews are stale/COMMENTED (zero approvals), and no current-head workflow runs were found. Keep prior ancestor-SHA workflow results historical. Reconcile the latest branch heads with main and run exact-head CI before resolving the related review threads or merging.


## Branch-local documentation synchronization — 2026-12-15

To prevent the focused workstream notes from continuing to describe older code checkpoints, the following documentation-only commits were added on the existing PR branches:
- PR #199: `4a9864b145fe123b495cd588eeafb31f610d899f` (parser repair note; code repair remains `9c63913`).
- PR #200: `bf3d0948b17a0a4dd6c2b7feeba1bd857fa20d39` (credential rollback note; code checkpoint remains `af6290d`).
- PR #201: `abb854597d90bf69a68b35441a83efe04c9d6d27` (Gradle bootstrap note; code repair remains `03b9c88`).
- PR #203 remains at code head `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`.

These documentation commits do not create validation evidence. No exact-head workflow run was found for the current branch heads listed in the active handoff. The code repair commits are still pending exact-head Full/Lite and process-death validation after mainline reconciliation.


## PR #195 critical compile repair — 2026-12-15

The current #195 source review found that `restoreAssistantDataWereSelected` (and the sibling selection snapshots) were declared inside the `runCatching` transaction body but referenced from its separate `onFailure` lambda. Kotlin lexical scope made the rollback references unresolved, so the current branch could fail compilation. Fixed on the existing branch in commit `9001688dd5adae3a5642bdadd53065141506a6c6` by capturing the original owner restore selections immediately before `runCatching`, inside the enclosing restore transaction, and removing the inner declarations. Both the transaction and its failure/rollback handler now share the same immutable selection snapshot.

The latest #195 head is `9001688dd5adae3a5642bdadd53065141506a6c6`, 521 ahead / 35 behind current main at this audit refresh, still dirty/non-mergeable, with 87 resolved inline review threads and zero unresolved. No workflow run was found for this exact head. This is a source-level compile repair; exact-head Full/Lite CI is still required.

The same current-source review verified that several older major review findings are already addressed in this branch: camera capture now uses the declared `cache/nous-captures/` FileProvider path; SMS composer drafts are package-pinned to the default SMS app and the `SMS_DELIVER` visibility query is declared; audit writes require checked `commit()` and fail closed before SMS/connector dispatch; screen approvals recheck live owner session and retire from the live queue; heartbeat occurrence reservation and durable enqueue carry the owner session and use the restore/queue locks; scheduler marker keys are excluded from backup restore; WorkManager completion waits occur outside the owner-policy lock; and the restore rollback reloads confirmed snapshots. These are source-verified, but exact-head CI and review disposition remain outstanding.


## Review metadata correction — 2026-12-15

An earlier audit iteration incorrectly reported all 158 inline review threads as unresolved because it read the connector's snake_case `is_resolved` field using a camelCase property. The live GitHub response uses `is_resolved`; rechecking that exact field shows **158 resolved, 0 unresolved** across the five open PRs. This correction supersedes every earlier unresolved-thread count in this report.

Resolved inline threads do not equal approval of the current PR heads. The latest review submissions for #195/#199/#200/#201/#203 are all `COMMENTED`; the API shows zero `APPROVED` and zero `CHANGES_REQUESTED` reviews. Their latest review commit SHAs predate the current branch heads. The branch-protection API returned 403 (resource not accessible by integration), so the current approval requirement must be checked in GitHub repository settings. All five branches remain behind main, dirty/non-mergeable, and without exact-current-head CI; no PR is merge-ready.


## Credential-writer integration dependency (#200 before #195)

A direct branch-to-branch source comparison confirms that PR #195 does **not** contain the shared `AetherSettingsPreferenceWriteLock` introduced by PR #200. In #195, both MainActivity preference handles are created directly with `getSharedPreferences("aether_settings", MODE_PRIVATE)`; the #200 branch wraps those handles and routes the AppFunctions consent writer through the same reentrant lock. The lock serializes credential reads/snapshots, commit/apply and compensating rollback so a failed credential write cannot be flushed by an unrelated concurrent preference writer.

Therefore #195 must not be merged independently of #200. Integrate and validate #200 first, then rebase/reconcile #195 on top of the integrated writer fence, preserving the scheduler/restore lock order and all restore-specific changes. Both PRs modify SecureKeyVault.kt and MainActivity.kt extensively, so resolve the overlap by behavior/tests rather than accepting either file wholesale. If #200 cannot pass exact-head gates, port the complete tested writer fence into #195 with the same concurrency regression coverage before either branch is considered safe to integrate.


## PR #200 follow-up: backup and restore snapshot fencing — 2026-12-15

The credential writer fence initially protected credential blob commit/rollback and the main app/service writers, but the forensic pass found two remaining read-side gaps: portable backup serialization and restore rollback snapshot capture copied `aether_settings` via `SharedPreferences.all` without acquiring the writer fence. A failed commit can expose a candidate in the in-memory cache before compensating rollback; those readers could have captured that candidate as backup/rollback state.

Fixed on the existing #200 branch:
- Added `snapshotBackupPreferenceFile`, which acquires the same reentrant writer monitor for `aether_settings` reads.
- Routed portable backup export and restore rollback snapshots through that helper.
- Held the writer monitor through rollback snapshot capture and durable restore-journal publication, closing the window for a concurrent credential write between snapshot and journal.
- Wrapped provider-key and linked-account save, validation, read-back and legacy cleanup in the same writer monitor.
- Added a concurrency test proving a backup preference snapshot blocks while the credential writer fence is held.

Code repair commits: `e606e511def779d6b3b99d3ca41094b0166ddf0b`, `06b5a5e2f38b59864fd8c6b1843ec07c3cf24053`, `76cc0ae38421fa3696b8c1b4615939b1b2f7df47`, `974afe14de39ed9a6fbd7dddd53f51800f96a49f`, `53747d7275eb91503f5688edadff5892261a9086`, `047f57d8dce3681347d15321ace46e5c83fb364a`. Current branch documentation head: `0ef127415393771f0561619cc97a479c5bcec1bb`.

No workflow run was found for the current #200 head. All 19 inline review threads are resolved, but the latest review submission is COMMENTED on an older commit and there are zero approvals. Re-review these snapshot/read-fence changes and run exact-head Full/Lite, process-death, docs and continuity before merge.


## PR #200 restore-snapshot publication race test — 2026-12-15

The follow-up fence now spans not only the snapshot read but the entire rollback-snapshot publication boundary. A deterministic test hook pauses after reading the preference snapshot but before journal publication; the test starts a competing credential write, proves it is blocked on the shared monitor, then verifies that it is rejected after the unresolved restore journal is published. The test-only hook is reset after each test.

Code checkpoint: `0832dbeea2d04ab24bc66a293f10c8f464a1b628`. Current PR branch/documentation head: `aa5f884c2561c01f4f0c798bf33f70d700194a54`. The test cleanup now joins both capture and writer threads before clearing the journal and resetting hooks (commit `59715a08bf02eeda493632e59a2e3263b5865c92`). No exact-head workflow run exists. PR #200 is now 134 ahead / 49 behind main and remains dirty/non-mergeable; its 19 inline review threads are resolved, but the latest review is COMMENTED on an older commit and there are zero approvals.


## PR #201 Windows Gradle bootstrap parity repair — 2026-12-15

The forensic review found a platform gap: Unix `AetherAI/gradlew` used the bounded Python downloader, but Windows `AetherAI/gradlew.bat` still used unbounded `Invoke-WebRequest`, with no total timeout, streamed byte cap, staging extraction or atomic cache promotion. This left Windows builds vulnerable to indefinite slow downloads and partial cache races.

Fixed on the existing #201 branch:
- Added `AetherAI/ci/gradle_download_bootstrap.ps1` using .NET HttpClient with a shared deadline across exclusive cache-lock acquisition and two bounded download attempts, cancellable streamed reads, TLS 1.2 and a 256 MiB cap.
- Requires the pinned wrapper SHA-256; validates ZIP entry count, expanded size, top-level directory, duplicate paths, traversal and symlinks.
- Extracts to a unique staging directory and promotes by same-volume directory move, restoring the prior cache if promotion fails.
- Uses a `FileShare.None` lock so concurrent Windows Gradle launches cannot race cache replacement; closes partial streams before retry cleanup.
- Replaced the batch wrapper's `Invoke-WebRequest` block with the PowerShell bootstrap.
- Extended `ci/test_gradle_bootstrap.py` to assert Windows security invariants and added `.github/workflows/windows-gradle-bootstrap.yml`, which runs the contract tests and two concurrent `gradlew.bat --version` launches on Windows with Java 17.

Code checkpoint: `f9bca0c94a6b6904ca998bf5c487c41e3e137830`; current branch documentation head: `040a6083eaca75c58eb8acbb9d65ae06f6029d3b`. No workflow run has yet been observed for the current PR head. The Windows runtime gate must execute on a Windows runner before this work is accepted; Linux static checks alone are insufficient.


## Live refresh — 2026-12-15 21:18 UTC

Observed main is `647042ba21ea3ac9d5f3bc1a5f67edbd8bc992fb`. On this SHA, Docs hygiene run `49625329901`, Continuity Gate run `49625329868` and Recovery Snapshot run `49625329867` passed. Snapshot artifact `16919132913` has SHA-256 `b7b96039c8c86b4fb10655e561ec43bdee4ef118b9a18c37a4697279e6e8169b`. Build378 remains the latest verified app build; no Build379 APK is verified. Full/Lite sizes and hashes remain those recorded in the active handoff.

PR #200 has advanced to `5c42af63696be24648852a03895c764683cd58c3`. The newest repair handles the case where both the primary credential commit and rollback commit fail: the UI marks both credential domains unverified, blocks ordinary writes until restart/re-read and requires authenticated owner-selected backup recovery if startup cannot verify the vault. Regression coverage was added; exact-head CI remains absent.

PR #201 has advanced to `7f99e3686626e800427afc4924feca4878f18e9f`. The production Gradle downloader now rejects NaN/infinite timeout and retry settings and invalid explicit budgets, with regression tests. Exact-head CI and Windows runtime validation remain absent.

Current comparison against main: #195 521/44, #199 117/51, #200 147/51, #201 92/51, #203 63/51 (ahead/behind). All 158 inline review threads are resolved (zero open), but latest review submissions are COMMENTED with zero approvals on the current heads. No exact-head workflow run is recorded for any current PR head; no PR is merge-ready. Branch-protection settings remain unreadable through the integration (403).

The historical #201 process-death run `49463681995` failed at the foreground probe launcher timeout after emulator/system instability; the log did not show a NOUS replay assertion failure. This remains a failed infrastructure-sensitive gate, not a pass. The latest successful process-death/no-replay pass is still run `49373621544` on older source `cb82bdb343488f97c329a5cf49917a461e891f6c`.


## Live refresh — 2026-12-15 21:20 UTC

Observed main is `27f67fe9cda5bda80f819c47f03185b89676bc6b`. Docs hygiene run `49650001823`, Continuity Gate run `49650001652` and Recovery Snapshot run `49650001722` all passed on this SHA. Snapshot artifact `16930973342` has SHA-256 `c5f942a1bc8e12acb7411849f55ac886f3b9471bf3bbdaac75b02fef2ad80ab5`. The previous docs checkpoint `49b36ec9867ed29958ef9ddcb404deb343889aa0` passed Docs hygiene but failed Continuity because the newly replaced process_registry omitted GitHub job IDs. The exact job IDs were added; both Continuity and Docs hygiene passed on `27f67fe9cda5bda80f819c47f03185b89676bc6b`. This validation defect is closed.

PR #200 current head remains `5c42af63696be24648852a03895c764683cd58c3`; PR #201 current head remains `7f99e3686626e800427afc4924feca4878f18e9f`. Their new credential-rollback and finite-timeout repairs remain unvalidated on exact PR heads. Current ahead/behind comparisons against `27f67fe9cda5bda80f819c47f03185b89676bc6b`: #195 521/46, #199 117/53, #200 147/53, #201 92/53, #203 63/53. All 158 inline threads are resolved; zero approvals are recorded on current heads. No PR has exact-head CI and no PR is merge-ready.

