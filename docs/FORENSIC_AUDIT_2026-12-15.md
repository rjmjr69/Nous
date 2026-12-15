# NOUS Forensic Audit — 2026-12-15

**Audit scope:** live GitHub main, open PR heads, merge-base divergence, unresolved inline review threads, current branch source for selected high-risk findings, workflow runs, release baseline and documentation consistency.

**Evidence rule:** a workflow on an ancestor commit is historical evidence only. It does not validate the current PR head. A review thread remaining unresolved is not proof the code remains defective; inspect the current source and tests before disposition.

## Executive result

- Verified GitHub `main` before this documentation synchronization: `1581f4a729154e373353f99d5e85ad1f86a67830`.
- Latest verified integrated application baseline remains Build378, version 1.10.324, versionCode 378, app source `b3f969c62f8faea92257b52856cb43a7dbda673f`. No Build379 APK is verified.
- Five PRs remain open: #195, #199, #200, #201 and #203. PR #202 is closed/superseded.
- No current PR head has matching exact-head workflow evidence in the live run inventory. Previous successful checks are on ancestor SHAs and are stale for merge acceptance.
- All five PRs are behind current main and GitHub reports merge conflicts/dirty mergeability. No PR is merge-ready.
- Dropbox's current mirror is not independently verified against the latest GitHub source/artifact evidence. README language that implied a verified backup was too strong and is corrected.
- Physical ARM64 owner-device acceptance remains pending.

## Live integration inventory

| PR | Branch | Current head | Ahead | Behind | Unresolved current review threads |
|---|---|---:|---:|---:|---:|
| #195 | `feature/background-scheduler-reconciliation-current-mainline` | `9001688dd5adae3a5642bdadd53065141506a6c6` | 521 | 32 | 87 |
| #199 | `security/html-cdata-linear-parser-20261214` | `d1b253819c35540efc816d875345f0b71b4eddf3` | 115 | 23 | 17 |
| #200 | `security/credential-commit-durability-20261214` | `af6290d8afa074a16624424ff9d63bc6a039cb78` | 121 | 23 | 19 |
| #201 | `deps/gradle-9-9-4-security-only` | `e81994656e87261493acf7cc022f08bb3c1f1000` | 72 | 23 | 26 |
| #203 | `ui/message-metadata-progressive-disclosure-20261215` | `72ffe74d756400be1809b10dc5f09364a4044ea8` | 58 | 23 | 9 |

The divergence counts are against the observed main ref above and are not merge estimates. The branches share different merge bases; overlapping work must be reviewed by file and commit, not merged wholesale. All 158 unresolved threads are current according to GitHub's thread metadata. The current source must still be checked before deciding whether each finding is fixed, invalid, duplicated or outstanding.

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

**Disposition:** these are source-confirmed remediation candidates, not yet accepted fixes. Their review threads remain unresolved and the latest branch head has no matching passing CI. Keep each thread open until the exact-head tests and independent review verify the behavior.

Additional current review areas requiring individual disposition include lifecycle completion acknowledgement, scheduler retry occurrence identity, process-death test cleanup/restoration, updater atomic replacement and concurrent partial-download isolation, restore rollback snapshot reload, SMS package visibility, and policy/trigger state after failed persistence.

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
2. For #195, map every unresolved thread to current source/tests. Close only findings proven fixed, with test references; repair any remaining confirmed defect and rerun targeted tests.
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

These repairs do not make the PRs merge-ready. Their branches remain behind main, current review threads remain unresolved, and no current-head workflow runs were found. Keep prior ancestor-SHA workflow results historical. Reconcile the latest branch heads with main and run exact-head CI before resolving the related review threads or merging.


## Branch-local documentation synchronization — 2026-12-15

To prevent the focused workstream notes from continuing to describe older code checkpoints, the following documentation-only commits were added on the existing PR branches:
- PR #199: `4a9864b145fe123b495cd588eeafb31f610d899f` (parser repair note; code repair remains `9c63913`).
- PR #200: `bf3d0948b17a0a4dd6c2b7feeba1bd857fa20d39` (credential rollback note; code checkpoint remains `af6290d`).
- PR #201: `abb854597d90bf69a68b35441a83efe04c9d6d27` (Gradle bootstrap note; code repair remains `03b9c88`).
- PR #203 remains at code head `e465e2a9f891b7c57738e41dd5f8bcef9773afa2`.

These documentation commits do not create validation evidence. No exact-head workflow run was found for the current branch heads listed in the active handoff. The code repair commits are still pending exact-head Full/Lite and process-death validation after mainline reconciliation.


## PR #195 critical compile repair — 2026-12-15

The current #195 source review found that `restoreAssistantDataWereSelected` (and the sibling selection snapshots) were declared inside the `runCatching` transaction body but referenced from its separate `onFailure` lambda. Kotlin lexical scope made the rollback references unresolved, so the current branch could fail compilation. Fixed on the existing branch in commit `9001688dd5adae3a5642bdadd53065141506a6c6` by capturing the original owner restore selections immediately before `runCatching`, inside the enclosing restore transaction, and removing the inner declarations. Both the transaction and its failure/rollback handler now share the same immutable selection snapshot.

The latest #195 head is `9001688dd5adae3a5642bdadd53065141506a6c6`, 521 ahead / 32 behind current main at the audit refresh, still dirty/non-mergeable, with 87 unresolved current review threads. No workflow run was found for this exact head. This is a source-level compile repair; exact-head Full/Lite CI is still required.

The same current-source review verified that several older major review findings are already addressed in this branch: camera capture now uses the declared `cache/nous-captures/` FileProvider path; SMS composer drafts are package-pinned to the default SMS app and the `SMS_DELIVER` visibility query is declared; audit writes require checked `commit()` and fail closed before SMS/connector dispatch; screen approvals recheck live owner session and retire from the live queue; heartbeat occurrence reservation and durable enqueue carry the owner session and use the restore/queue locks; scheduler marker keys are excluded from backup restore; WorkManager completion waits occur outside the owner-policy lock; and the restore rollback reloads confirmed snapshots. These are source-verified, but exact-head CI and review disposition remain outstanding.
