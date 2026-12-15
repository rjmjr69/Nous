# Active NOUS Agent Handoff

**Updated:** 2026-12-14 (forensic audit continuation)
**Authority:** Owner direction is to finish verified work into `main`, continue parallel workstreams, and never report branch-only work as integrated.  
**Source of truth:** GitHub `main`. Dropbox mirror is **not verified current**.  
**Resume rule:** Read `AGENTS.md`, `docs/AGENT_CONTINUITY_PROTOCOL.md`, `docs/INTEGRATION_ACCEPTANCE_POLICY.md`, `docs/GUI_RESEARCH_AND_DIRECTION.md`, `docs/ROADMAP.md`, this handoff and `docs/agent-state.json`; then verify live refs and exact-head checks.

## Live status — 2026-12-14 22:22 UTC (authoritative)

This section supersedes every historical status and merge-order statement below. Re-query live refs and exact-head checks before acting.

### Mainline baseline

- Current main: `159e88e92e689749839cbd2ec81bae9de85f53fe`.
- Last verified integrated app: Build378, versionName `1.10.324`, versionCode `378`.
- App checkpoint `cb82bdb343488f97c329a5cf49917a461e891f6c` passed Full/Lite and process-death/no-replay. Later main commits are documentation and process-death harness hardening only.
- Build378 Lite debug APK: 28,936,332 bytes, SHA-256 `0d5021ab2bd437adea511a68e94f00f592f8cb48df69194e1ff9440eaca13896`; Full: 49,972,358 bytes, SHA-256 `1a5736f32da00911e9b3805e9aa1303bc0691df77d132d1cdc412d62c60687b1`. Lite is 423,796 bytes below the 28 MiB cap. These are debug/test APKs, not production-signed releases.
- Dropbox archival and physical ARM64 owner-device acceptance remain unverified. No new installable artifact is claimed from the open branches.

### Active pull requests and exact validation

| PR | Branch / current head | State | Exact-head evidence / next gate |
|---|---|---|---|
| #195 | `feature/background-scheduler-reconciliation-current-mainline` / `71398380e55902f8295a0eb2baaf584cba4284ff` | Synchronized to current main by merge commit `fe6ba1287c3b4dcc10c7aca411cfff926a42228a`; compare is 300 ahead / 0 behind; GitHub reports mergeable=true, checks/review still block merge. | Full/Lite `49402955546` and process-death `49402955667` running; docs hygiene `49402955527` and continuity `49402955703` passed. Fresh CodeRabbit review requested on the synchronized head. Do not merge until all exact-head gates pass. |
| #199 | `security/html-cdata-linear-parser-20261214` / `67cb38426e287e92a5ed47b6d8b195dd0af41a6a` | Mergeable, blocked by checks/review. | Full/Lite `49401287535` and process-death `49401287762` running; docs hygiene `49401287435` and continuity `49401287421` passed. Latest scanner limits CDATA searching to the range before each candidate and splits CDATA inside title/textarea into literal segments. |
| #200 | `security/credential-commit-durability-20261214` / `e1ee4ab1ec9a35002a1d2021c7f138f9753787e0` | Dirty against main; current branch includes updated slow-emulator harness. | Full/Lite passed on code head `7a808272fb1aad31440c975584fcce1e6e9bd61f` (`49397558593`). Process-death failed on that old head before the NOUS probe launched because emulator `com.android.phone` repeatedly ANR'd; rerun of the updated harness on `e1ee...` is still required. Docs hygiene `49397558496` and continuity `49397558549` passed on the old code head. |
| #202 | `deps/gradle-9-9-4-isolated-toolchain-trial` / `3572fd6c5ada729e1271b0069199d3ce460712e0` | Isolated toolchain trial; mergeable, blocked pending checks/review. | Full/Lite `49401236465` and process-death `49401236419` running; docs hygiene `49401236510` and continuity `49401236393` passed. Previous Full/Lite passed and measured Lite 28,985,516 bytes with 374,612 bytes headroom. Require current exact-head pass and fresh review. |
| #194 | `deps/gradle-wrapper-9-9-4-hardened-bootstrap` / `ce8f503a3ee14e3f6b63ef80021510a87a545f7f` | Superseded by isolated PR #202 for toolchain validation; broad branch remains mixed and dirty. | Old broad head exceeded Lite cap by 1,875,243 bytes. Keep unique dependency/migration changes for separate review; do not merge wholesale. |
| #197 | `fix/backup-restore-refresh-active-ui` / `d7ac63c73eff8ba50e195d09e813f1d70d0b9570` | Reference branch; restore finality/cache-refresh work ported into PR #195. | Its backup round-trip and research tests are already present on PR #195; credential rollback coverage is more fully covered by PR #200. Keep as reference until #195/#200 integrate, then close rather than merging overlapping files wholesale. |

### PR #195 forensic repairs now present on the branch

- **Mainline reconciliation:** the branch now has a merge commit with current main as first parent and the full scheduler/security branch as second parent. GitHub reports no behind commits and `mergeable=true`; this is branch synchronization only, not a main merge.
- **Scheduler lock/race:** policy read and WorkManager enqueue remain ordered under the policy lock, but `Operation.result.get` runs after the lock is released. Completion rechecks generation before committing; superseded callbacks are suppressed again at main-thread delivery. Added a race test proving a slow scheduler wait does not block an owner policy save.
- **Heartbeat replay:** scheduled occurrence ID and approval-queue entry are committed with a durable deduplication tombstone in the same preferences transaction. The tombstone survives dismissal, so retry cannot recreate a dismissed approval if completion marking fails. Explicit Run Now requests have unique retry-stable IDs separate from periodic intervals.
- **Trigger rules:** same-name/type rules with distinct prompts are preserved; exact duplicates remain idempotent. Re-selecting an identical paused preset durably reactivates it without changing its ID.
- **SMS/phone:** inbox fallback is bound to the selected notification's exact canonical numeric sender. New SMS uses an owner-confirmed `ACTION_SENDTO` system composer; active notification replies use their one-time `RemoteInput` action. NOUS does not request `SEND_SMS`/`RECEIVE_SMS` and has no `SmsManager.sendTextMessage` path. Audit targets mask phone numbers; SMS-read and Contacts permission requests are dispatched independently.
- **Updater:** unique staging files remain isolated; abandoned `nous-upgrade-*.apk.part` files older than 24 hours are reclaimed only when an OS file lock can be acquired. Atomic promotion preserves the last known-good APK on failure.
- **Restore:** durable `COMMITTED` is final; rollback refuses committed, invalid or unreadable terminal markers. Legacy and encrypted restore paths report journal cleanup failure without undoing committed data. Scheduler handoff failure no longer aborts restored UI publication. Persistent-memory enablement is restored independently of fact payload.
- **Startup/process-death:** Application startup recovers interrupted restore before scheduler reconciliation. The debug probe waits for startup reconciliation, restores original owner policy on failure, and exposes cleanup for host aborts. The host script now allows 90 seconds for slow Android launcher/system-service startup and uses `am start -W`.
- **CI policy:** `ci/verify_committed_source.py` no longer asserts brittle literal source layout. It validates build metadata and parses the manifest permission policy as XML. Behavioral guarantees live in unit tests.
- These are still branch-only until PR #195 is merged and revalidated on main. The exact-head Full/Lite and process-death runs above are in progress; do not claim success yet.

### Size investigation and toolchain decision

- Build378 mainline Lite: 28,936,332 bytes (423,796 bytes headroom). Broad PR #194 head `e7767bd`: 31,235,371 bytes (1,875,243 over cap); candidate DEX grew by 2,223,880 bytes and resources by 71,633 bytes. WebP assets were already optimized and pixel-identical; image optimization saved 454,873 bytes, so images are not the regression.
- The broad #194 candidate's Compose BOM jump to `2026.12.00` changed Compose UI/runtime/Material3 from 1.11.0/1.3.1 to 1.13.1/1.5.0; its Lite APK grew by 2.30 MB. Causality is not fully proven.
- PR #202 isolates only Gradle/AGP/KGP and leaves Compose BOM/runtime dependencies unchanged. Its first build passed: Full 50,037,926 bytes; Lite 28,985,516 bytes; Lite headroom 374,612 bytes. The process-death gate remains outstanding due emulator startup instability.
- Do not raise the Lite cap, remove core features, minify debug variants or claim a size win without exact-head evidence.

### Next actions and merge order

1. Finish PR #195 exact-head Full/Lite and process-death runs; fix any failures and obtain fresh review. It is now synchronized and mergeable, so no more blind rebase is needed.
2. Finish PR #199 parser Full/Lite/process-death and review; correct any test failures before merge.
3. Re-run PR #200 process-death with the slow-emulator harness; preserve the passing Full/Lite result on its code head and rerun if source changes.
4. Finish PR #202 exact-head Full/Lite/process-death/review. Keep Lite <=28 MiB with >=100 KB headroom.
5. Merge only after all gates pass. Then verify resulting main SHA, Full/Lite artifact sizes, package/version metadata, signer and SHA-256; archive exact artifacts to Dropbox and obtain physical ARM64 acceptance.

### PR #195 forensic repairs now present on the branch

- **Scheduler lock/race:** policy read and WorkManager enqueue remain ordered under the policy lock, but `Operation.result.get` now runs after the lock is released. The completion path rechecks generation before committing completion; superseded callbacks are suppressed again at main-thread delivery. Added a race test proving a slow scheduler wait does not block an owner policy save.
- **Heartbeat replay:** a scheduled occurrence ID and its approval-queue entry are now committed with a durable deduplication tombstone in the same preferences transaction. The tombstone survives dismissal, so a retry cannot recreate a dismissed approval after `markCompleted` fails. A failed first queue commit does not write the tombstone. Explicit Run Now requests receive a unique retry-stable identity distinct from the periodic interval.
- **Trigger rules:** same-name/type rules with distinct prompts are preserved; exact duplicates remain idempotent. Re-selecting an identical paused preset durably reactivates it without changing its ID.
- **SMS/phone:** inbox fallback is bound to the selected notification's exact canonical numeric sender; a named or mismatched sender cannot borrow another inbox number. Inbox-only replies remain supported. New SMS uses `SmsComposerGateway`/`ACTION_SENDTO`; active notification replies use their one-time `RemoteInput` action. NOUS does not request `SEND_SMS`/`RECEIVE_SMS` and has no `SmsManager.sendTextMessage` path. Audit/authorization exceptions now fail closed inside the `Result` boundary.
- **Updater:** unique staging files remain isolated; abandoned `nous-upgrade-*.apk.part` files older than 24 hours are reclaimed only when an OS file lock can be acquired. Active downloads and the last known-good cached APK are preserved. Added stale/active/cached-file regression coverage.
- **Restore:** durable `COMMITTED` is final; rollback refuses committed, invalid or unreadable terminal markers. Both legacy and encrypted restore paths report journal cleanup failure without undoing committed data. Scheduler handoff failure no longer aborts restored UI publication. Scheduler generation/pending markers are excluded from portable backups and malformed legacy marker types are repaired before startup reconciliation. Persistent-memory enablement is restored independently of fact payload; facts are parsed once through the memory store's own read-back verification.
- **Startup/process-death:** Application startup recovers an interrupted restore before reading/reconciling scheduler policy. The debug probe waits for startup reconciliation, restores the original owner policy on verification/preparation failure, and exposes cleanup for host aborts. The host EXIT trap is armed before the test policy can be persisted.
- **CI policy:** `ci/verify_committed_source.py` no longer asserts literal source layout or test-name strings; it is restricted to required files, build metadata and forbidden legacy build inputs. Behavioral guarantees belong in tests.
- All of the above are branch-only until merged and revalidated on main. No tests are claimed passed for the latest PR #195 head.

### Size investigation and toolchain decision

- Exact artifact comparison: mainline Lite APK 28,936,332 bytes (423,796 bytes headroom); candidate head `e7767bd` Lite APK 31,235,371 bytes (1,875,243 over cap). Candidate DEX grew by 2,223,880 bytes and resources by 71,633 bytes. Lossless WebP assets were pixel-identical and already optimized; image optimization saved 454,873 bytes, so images are not the regression.
- The broad #194 candidate's Compose BOM jump to `2026.12.00` changed Compose UI/runtime/Material3 from mainline's 1.11.0/1.3.1 to 1.13.1/1.5.0; its Lite APK grew by 2.30 MB and exceeded the cap. The causal share of Compose versus other dependency changes is not proven.
- PR #202 isolates only the Gradle/AGP/KGP toolchain on current main and leaves the Compose BOM/runtime dependencies unchanged. Its exact Full/Lite run will establish whether the security-patched wrapper/toolchain can pass the size gate without runtime growth.
- Do not raise the Lite cap, remove core features, minify debug variants or claim a size win until the exact-head APK report proves <=28 MiB with >=100 KB headroom.

### Next actions and merge order

1. Keep PR #199 and #200 running independently; inspect logs as they finish, fix exact-head failures, request fresh review, and merge each only when Full/Lite, process-death, docs/continuity and review gates pass.
2. Validate isolated PR #202 against current main. Require Full/Lite, process-death, docs/continuity, exact-head review and `--warning-mode all`; keep Lite <=28 MiB with >=100 KB headroom. Close broad PR #194 as superseded after #202 and #199/#200 are safely integrated.
3. Reconcile PR #195 against current main and the eventual #199/#200/#202 merges. Preserve all unique scheduler/trigger/phone/updater/camera/restore work and the merged #198 race protection. Then require exact-head Full/Lite, process-death/no-replay, docs hygiene, continuity and fresh CodeRabbit review.
4. Keep PR #197 draft until its remaining unique restore UI behavior is reconciled; do not merge stale overlapping files wholesale.
5. After merges, verify exact resulting main SHA, Full/Lite artifact sizes, package/version metadata, signer and SHA-256. Archive exact artifacts to Dropbox and obtain physical ARM64 acceptance before claiming delivery.

## Historical forensic checkpoint — superseded by live status above (December 14, 2026)

This section is authoritative; older PR #193 and earlier integration tables below are historical snapshots unless they agree with the live refs here.

- **Main:** `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`, Build378 / `1.10.324` / code 378. Mainline Full/Lite and process-death evidence is recorded in the Build378 section; no new merged APK is claimed by the open branches.
- **PR #194 — Gradle/toolchain hardening:** branch `deps/gradle-wrapper-9-9-4-hardened-bootstrap`, head `92fb87befdb9f0c4eb55e07a1287f42ea727ff31`, 32 ahead / 0 behind main, mergeable at last check. Android CI [49331512681](https://github.com/rjmjr69/Nous/actions/runs/49331512681) and process-death [49331512766](https://github.com/rjmjr69/Nous/actions/runs/49331512766) are in progress; docs hygiene [49331512591](https://github.com/rjmjr69/Nous/actions/runs/49331512591) and continuity [49331512682](https://github.com/rjmjr69/Nous/actions/runs/49331512682) passed. The earlier source-verifier `ROOT` NameError was fixed to use `repo_root`; only the current exact-head checks count.
- **PR #195 — scheduler and restore hardening:** branch `feature/background-scheduler-reconciliation-current-mainline`, code head before ledger/handoff refresh `290a356eb7d4a276d74c0db1e94a232924768db2`, 117 ahead / 0 behind main, mergeable at last check. Android Full/Lite CI [49332788084](https://github.com/rjmjr69/Nous/actions/runs/49332788084) is in progress; scheduler process-death [49332788028](https://github.com/rjmjr69/Nous/actions/runs/49332788028) is queued. Docs hygiene [49332788154](https://github.com/rjmjr69/Nous/actions/runs/49332788154) passed; continuity [49332788029](https://github.com/rjmjr69/Nous/actions/runs/49332788029) failed because the ledger used an invalid candidate status and truncated three exact-head SHA fields. The ledger correction is committed in `0bcf01a52dd2dfc6274af8fa202ef1bbd070776b`; fresh docs/continuity checks are required after this handoff update.
- **PR #195 source safeguards:** restore is blocked during active replies; unreadable conversation snapshots abort before the restore transaction is committed; memory state refresh is limited to memory payloads actually present in the backup. Corrupt trigger rules, pending approvals and heartbeat occurrence ledgers now fail closed instead of being interpreted as empty and overwritten. New regression tests cover all three corruption cases and full UUID identities for rule/action IDs.
- **PR #195 process-death harness:** Full debug APK assembly occurs before emulator boot; the emulator script performs readiness, installation and process-death verification before teardown. ADB calls in host/test scripts are bounded; workflow includes Bash syntax validation before boot.
- **Source integrity:** a duplicated MainActivity block was detected in an intermediate commit and removed. The current source file is back to one copy (12,377 lines); CI must confirm compilation and tests on the corrected head.
- **PR #197 — backup UI refresh:** draft, head `1659f6b4a0a587f4d10643d2caa2b9a8bc5e10c4`, 13 ahead / 0 behind main. Keep draft and do not merge separately: its restore safeguards are ported into PR #195. Its own Android CI [49331142394](https://github.com/rjmjr69/Nous/actions/runs/49331142394) and process-death [49331142400](https://github.com/rjmjr69/Nous/actions/runs/49331142400) remain in progress on its branch.
- **Merge order:** finish #194 exact-head Full/Lite and process-death checks plus fresh review; merge it first if green. Reconcile #195 against the resulting main SHA, require exact-head Full/Lite, scheduler process-death, docs/continuity and fresh review, then merge. Verify mainline CI and retrieve artifacts only from the resulting merged main SHA.
- **Not yet claimed:** no open-branch work is merged; scheduler process-death is not yet proven; no new installable APK has been verified from these branches; Dropbox archive and physical ARM64 owner-device acceptance remain outstanding.

## Historical mainline checkpoint (superseded by live status above)

- Latest observed main: `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8` (PR #193 merged).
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

## Historical PR #193 — Build378 post-merge correctness (merged at current main)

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

1. Poll PR #194 exact-head Android Full/Lite and process-death runs; inspect any failure logs and obtain fresh review before merging.
2. Reconcile PR #195 against the merged #194 main SHA, then require exact-head Full/Lite, scheduler process-death/no-replay, docs hygiene, continuity and fresh review.
3. Keep PR #197 draft/superseded; its active-reply, restore read-error and backup-memory scope fixes are ported into #195.
4. Verify the new main SHA and its own Full/Lite CI and process-death result. Retrieve only artifacts built from that exact main SHA, verify package identity, version, sizes, signatures and SHA-256, then archive the exact files to Dropbox.
5. Perform separate physical ARM64 owner-device acceptance for ordinary Q&A, backup restore, background scheduling, GUI, keyboard/landscape/resizing and accessibility.

## Owner gates

- Physical ARM64 owner-device acceptance is pending; test ordinary Q&A, backup restore, AppFunctions, GUI, keyboard/landscape/resizing and accessibility.
- Owner-admin GitHub branch protection/ruleset settings require owner review; integration cannot read the full protection configuration.
- Google Connected Apps/AppFunctions enrollment and Android 16+ support remain separate owner/platform gates.
- Dropbox authorization/archive is not verified current; upload only exact merged-main artifacts and independently verify hashes.


## Current integration checkpoint — December 14, 2026

**Mainline:** PR #193 is merged at `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`. This is Build378 / versionName `1.10.324` / versionCode `378`. Mainline Full/Lite CI run [49322286830](https://github.com/rjmjr69/Nous/actions/runs/49322286830) and process-death run [49322287016](https://github.com/rjmjr69/Nous/actions/runs/49322287016) are running; docs hygiene [49322286793](https://github.com/rjmjr69/Nous/actions/runs/49322286793) and continuity [49322286951](https://github.com/rjmjr69/Nous/actions/runs/49322286951) passed. The previous Build378 APK hashes/artifacts remain tied to their earlier source SHA until this mainline run finishes.

### Active integration PRs, all rebased onto current main

| PR | Exact code head | Current validation |
|---|---|---|
| [#194 Gradle 9.9.4](https://github.com/rjmjr69/Nous/pull/194) | `ec08c1dfa055361b324dbb8519be954b779467f0` | Android CI [49322673289](https://github.com/rjmjr69/Nous/actions/runs/49322673289) and process-death [49322673264](https://github.com/rjmjr69/Nous/actions/runs/49322673264) running; docs hygiene passed. Diff now only changes wrapper pin and source guard. |
| [#195 Durable scheduler](https://github.com/rjmjr69/Nous/pull/195) | `cc44790f03dd33214c7d760f5eb9231d86d45440` | Android CI [49323213004](https://github.com/rjmjr69/Nous/actions/runs/49323213004) and process-death [49323213118](https://github.com/rjmjr69/Nous/actions/runs/49323213118) running; docs hygiene passed. |
| [#197 Backup restore UI refresh](https://github.com/rjmjr69/Nous/pull/197) | `01e6ebf5982d6c0506fb1e0cef989b4fff93b4f0` | Android CI [49322879227](https://github.com/rjmjr69/Nous/actions/runs/49322879227) and process-death [49322879634](https://github.com/rjmjr69/Nous/actions/runs/49322879634) running; docs hygiene passed. PR remains draft pending review and validation. |

### Correctness notes

- PR #195's heartbeat deduplication test now marks the reserved next occurrence complete before asserting that a duplicate in the same bucket is rejected.
- Confirmed trigger, heartbeat-occurrence and deep-control policy snapshots reload only after a successful restore commit, or after rollback completes without failures. WorkManager schedule reconciliation follows the reloaded policy.
- When #195 and #197 are combined, the UI must publish pending-trigger state only after those committed snapshots reload; do not capture a stale pending-action list before the transaction commit.
- Do not report a successful installable APK until the final mainline Full/Lite artifacts are downloaded, inspected, and their package identity, size and SHA-256 verified.

### Next actions

Poll the exact-head checks above; fix only reproducible failures; merge #195 and #197 after their restore/scheduler interaction is reconciled; merge #194 after the 9.9.4 checks; then verify a fresh mainline build and archive the exact artifacts. Physical-device acceptance and Dropbox synchronization remain separate and unclaimed.


## Forensic hardening update — pending approval queue integrity

- Review found that the 25-item pending-approval cap previously truncated with `takeLast(25)`, which could silently discard an older, unreviewed owner approval when a new background or manual action arrived.
- The scheduler enqueue path now rejects overflow without mutating the confirmed queue; an existing matching action ID remains idempotently successful so WorkManager retries cannot duplicate it.
- The shared queue serializer no longer truncates data. The generic save path rejects oversized lists, and both scheduled and manual queue producers preserve existing approvals when capacity is exhausted.
- Regression test: `fullApprovalQueueRejectsNewItemsWithoutDroppingExistingApprovals`.
- Validation is pending on the new exact branch head. This is a source-level correctness fix, not yet a device-acceptance claim.


## Forensic hardening pass — 2026-12-14

- Current main SHA `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8` passed Android Full/Lite CI run [49322286830](https://github.com/rjmjr69/Nous/actions/runs/49322286830), process-death run [49322287016](https://github.com/rjmjr69/Nous/actions/runs/49322287016), docs hygiene [49322286793](https://github.com/rjmjr69/Nous/actions/runs/49322286793) and continuity [49322286951](https://github.com/rjmjr69/Nous/actions/runs/49322286951).
- Build378 Full debug APK: 49,972,358 bytes; SHA-256 `1a5736f32da00911e9b3805e9aa1303bc0691df77d132d1cdc412d62c60687b1`.
- Build378 Lite debug APK: 28,936,332 bytes; SHA-256 `0d5021ab2bd437adea511a68e94f00f592f8cb48df69194e1ff9440eaca13896`. Lite is 423,796 bytes under the 28 MiB budget. Both debug APKs are under their enforced size budgets.
- Mainline Full/Lite tests, lint, R8 release minification, size analysis, CycloneDX SBOM and OSV scan all passed. Physical ARM64 acceptance and Dropbox archive remain separate.
- PR #195 queue hardening now rejects new pending approvals at capacity instead of evicting an older unreviewed item. New regression test covers both durable scheduler enqueue and manual queue paths.
- Forensic gap: the original process-death workflow only validated agent action no-replay, not WorkManager scheduler restoration. PR #195's debug-only process-death probe is being extended to persist a pending heartbeat policy, force-stop the package, relaunch, and require `NousApplication` to recreate the unique WorkManager periodic request before restoring the prior policy.
- The PR #194 process-death failure was an emulator/system startup failure under concurrent emulator load (the app process failed startup before the probe assertion), not a replay assertion. Retry after other emulator jobs finish; do not mark it as passed.


## Forensic hardening continuation — 2026-12-14

### Mainline Build378 evidence

- Exact main SHA: `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`. Android CI [49322286830](https://github.com/rjmjr69/Nous/actions/runs/49322286830), process-death [49322287016](https://github.com/rjmjr69/Nous/actions/runs/49322287016), docs hygiene [49322286793](https://github.com/rjmjr69/Nous/actions/runs/49322286793), continuity [49322286951](https://github.com/rjmjr69/Nous/actions/runs/49322286951) passed.
- Lite debug APK: 28,936,332 bytes; SHA-256 `0d5021ab2bd437adea511a68e94f00f592f8cb48df69194e1ff9440eaca13896`; 423,796 bytes below the 28 MiB budget.
- Full debug APK: 49,972,358 bytes; SHA-256 `1a5736f32da00911e9b3805e9aa1303bc0691df77d132d1cdc412d62c60687b1`; below the 55 MiB budget.
- Full APK compressed payload: DEX 27,917,460 bytes; native libraries 20,450,464 bytes; resources 1,428,898 bytes; assets 52,074 bytes. Lite: DEX 27,353,721 bytes; native libraries 20,472 bytes; resources 1,417,828 bytes; assets 52,074 bytes.
- Two brand images were converted to lossless WebP, pixel-identical, saving 454,873 bytes. Full's large native runtime is the deliberate Full/Lite distinction; do not remove it to reduce Full size without an explicit product decision.
- R8 release minification/resource shrinking passed. R8 usage reports contain 102,044 Full and 99,498 Lite lines describing removed code; those are not unique class counts. The downloadable artifacts remain debug APKs, not signed production releases.
- CycloneDX SBOM was generated; OSV scanner returned an empty findings array. This is a clean scan result, not a guarantee of zero vulnerabilities.

### PR #195 — current candidate

- Candidate code head before this ledger commit: `c7422a82371532cdd5e3bb38ddebe0f0d6a1a801`; 93 commits ahead / 0 behind main; mergeable at last check.
- Pending-approval queue now refuses new items at the 25-entry limit instead of silently evicting an unreviewed approval. Existing duplicate IDs remain idempotent; a full queue is audited as `QUEUE_FULL` and retried.
- Regression test `fullApprovalQueueRejectsNewItemsWithoutDroppingExistingApprovals` covers scheduled and manual enqueue paths.
- Backup restore now defers UI publication until the durable restore journal is committed. It reloads confirmed trigger/heartbeat/policy snapshots, restores scheduler policy through the durable save/reconciliation path, refreshes the active conversation and pending approvals, and publishes credential/memory/assistant-profile state only after commit. Rollback refreshes active conversation and pending approvals; incomplete rollback retains confirmed in-memory snapshots.
- Debug-only process-death test now cancels the unique heartbeat request, persists an enabled 15-minute policy and pending marker, force-stops the package, relaunches, and verifies Application startup recreated the WorkManager request and policy before restoring the original policy. Fresh exact-head Full/Lite and process-death runs are pending; superseded runs were cancelled during branch updates.
- PR #197's substantive MainActivity additions were ported into #195. Keep #197 draft; close it as superseded only after #195 merges.

### PR #194 — dependency and Gradle hardening

- Candidate head: `c0418c627c81c2cb2af163b83fb6bc985b4552b7`.
- Compose 1.13.1 required compile SDK API 37.1 while the branch was configured for API 37.0. Fixed by declaring API 37 minor level 1 in the compile SDK block, retaining targetSdk 37, installing the Android 37 platform in CI, and verifying the declaration in `ci/verify_committed_source.py`.
- Toolchain is AGP 9.4.1, Kotlin Compose 2.5.0, Gradle 9.9.4. Wrapper distribution URL and SHA-256 remain pinned. Exact-head Android CI [49330586786](https://github.com/rjmjr69/Nous/actions/runs/49330586786) and process-death [49330586776](https://github.com/rjmjr69/Nous/actions/runs/49330586776) are in progress; docs hygiene and continuity passed.
- Android's official AGP compatibility table lists AGP 9.3.1 as the minimum for API 37.1 and AGP 9.4.0 for API 37.2; this branch uses 9.4.1. See [AGP/API compatibility](https://developer.android.com/build/releases/about-agp) and [compileSdk minor API configuration](https://developer.android.com/reference/tools/gradle-api/9.5/com/android/build/api/dsl/CompileSdkSpec).

### Remaining gates

- Do not report either PR as merged or scheduler process-death as passed until exact-head checks are green.
- Dropbox remains NOT CURRENT; Build378 artifacts were retrieved and inspected locally but are not yet archived there.
- Physical ARM64 owner-device acceptance remains separate from CI.


## Latest forensic checkpoint — 2026-12-14

This checkpoint supersedes the earlier PR #195 candidate-head and PR #194 compile-SDK notes above.

### Exact current candidates
- **Main baseline:** `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`. Build378 exact-main Full/Lite CI, process-death recovery, docs hygiene and agent continuity all passed.
- **PR #195:** current code head `16b221e622a2f00a55d98ac2d83e38cb9fbf154e`, 114 commits ahead / 0 behind main, mergeable at last check. Android Full/Lite run [49332531071](https://github.com/rjmjr69/Nous/actions/runs/49332531071) and process-death run [49332531152](https://github.com/rjmjr69/Nous/actions/runs/49332531152) are pending; docs hygiene [49332531237](https://github.com/rjmjr69/Nous/actions/runs/49332531237) and continuity [49332531068](https://github.com/rjmjr69/Nous/actions/runs/49332531068) passed.
- **PR #194:** current candidate head `92fb87befdb9f0c4eb55e07a1287f42ea727ff31`, 32 commits ahead / 0 behind main. Android Full/Lite run [49331512681](https://github.com/rjmjr69/Nous/actions/runs/49331512681) and process-death run [49331512766](https://github.com/rjmjr69/Nous/actions/runs/49331512766) remain in progress; docs hygiene and continuity passed.
- **PR #197:** keep draft/superseded. Its active restore UI refresh work is included in #195; do not merge it independently.

### Security and reliability fixes now in PR #195
- Per-action approval is now consistent across click, type, scroll, bounded sequence and global navigation. The pending approval must persist before the executor reports that it is queued.
- Backup restore now filters counts by selected category and importer allowlists, verifies persisted preferences by read-back, verifies saved-memory state, and publishes UI/runtime refresh only after the durable commit. Complete rollback refreshes state; incomplete rollback does not publish unconfirmed state.
- SMS permission handling is independent of Contacts permission. Inbox reading requests **READ_SMS only**. New outbound messages use `SmsComposerGateway` with an `ACTION_SENDTO` `smsto:` intent so the owner reviews and sends in the installed messaging app. A reply to an active notification may use that notification's one-time `RemoteInput` action after owner-session and audit checks. NOUS does not request `SEND_SMS` or `RECEIVE_SMS`, and there is no `SmsManager.sendTextMessage` path.
- Corrupt trigger and heartbeat occurrence ledgers now fail closed instead of silently becoming empty state; full UUID identity is retained. New tests cover corrupt state and idempotency.
- The ordinary-question transcript sanitizer is already on main and covered by the coordinator regression tests; exact-main Full/Lite tests passed.

### Dependency/toolchain candidate in PR #194
- AGP 9.4.1, Kotlin Compose plugin 2.5.0, Gradle 9.9.4, Compose BOM 2026.12.00, coroutines 1.11.0.
- Compose metadata exposed an SDK mismatch. The branch now targets compileSdk API **37.2** (targetSdk remains 37) and both Full/Lite and process-death workflows install `platforms;android-37.2`. The source verifier enforces that all three declarations stay aligned.
- Do not merge until exact-head Full/Lite and process-death gates finish. Gradle 9.9.4 is newer than the Kotlin 2.5.0 compatibility matrix's fully supported Gradle ceiling; inspect CI warnings and actual test results before deciding whether to retain it.

### Forensic findings still open
- The capability registry/grant store has no confirmed production execution path in `PhoneCommandExecutor`; per-capability allow/deny grants are not yet proven to gate real device actions. Wire the grant policy into the runtime and owner settings before claiming per-permission enforcement.
- Review dormant manifest permissions, especially microphone and local-network access, and define runtime consent paths for Bluetooth status access.
- The broad R8 keep rule for `com.aetherai.app.data` is a measurable size-optimization target. Narrow it only after enumerating serialization/reflection requirements and preserving restore compatibility.
- Lite debug APK is 28,936,332 bytes—only 423,796 bytes under the 28 MiB budget. Full is 49,972,358 bytes. Build378 artifacts are debug/test-only; release signing and production release size are not verified.
- Mainline OSV scan returned zero findings and SBOM includes 296 components; this is evidence, not a guarantee of no vulnerabilities.
- Dropbox archive and physical ARM64 owner-device acceptance remain outstanding.

### Next gate
Poll PR #195 runs 49332531071 / 49332531152 and PR #194 runs 49331512681 / 49331512766. Merge only after exact-head Full/Lite CI, process-death/no-replay and review gates pass; then verify the resulting main SHA and produce an actual signed release build.


## Credential durability follow-up — 2026-12-14 16:40 UTC

- Current main checkpoint is 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8; Build378 / 1.10.324 / versionCode 378 remains integrated.
- This branch now includes the credential-write durability repair: failed ciphertext commits do not publish same-instance SharedPreferences readback as verified state; only a typed post-commit legacy-cleanup failure permits a readback refresh after ciphertext verification. Regression coverage checks the distinction for both provider keys and linked accounts.
- Source checkpoint for this workstream is 3230d0398203ed25fba630b75c89593f25f4342a; it is 164 commits ahead of current main with zero behind. The ledger records PR #194, #195, #197 and #198 as separate active workstreams with exact heads.
- Exact-head Full/Lite, process-death/no-replay, docs, continuity and CodeRabbit checks must be rerun after this state/handoff update. No merge, release, Dropbox archive or owner-device acceptance is claimed.


## Scheduler compile repair — 2026-12-14 16:43 UTC

- PR #195 process-death run 49337293085 failed before emulator boot because NousTriggerEngine.savePendingActions and enqueuePendingAction called commitPendingActions without the required confirmedActions snapshot. The compiler reported NO_VALUE_FOR_PARAMETER at NousTriggerEngine.kt:266.
- Fixed both call sites: savePendingActions now passes the exact list being committed; enqueuePendingAction passes the updated list. This keeps confirmed snapshots coupled to the durable commit result and preserves the rollback-on-failure behavior.
- Current code checkpoint is a3d4d47380ab82418eed20251def4877e15bdf8b, based on main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. The failed run on de5fa is historical and not evidence for the corrected head. Fresh exact-head Android Full/Lite, process-death/no-replay, docs, continuity and CodeRabbit validation are required.
- Credential durability fix is also present: failed ciphertext commits do not advance verified UI snapshots; only the typed post-commit cleanup failure allows readback publication.


## Emulator host-script repair — 2026-12-14 16:47 UTC

- PR #195's previous process-death run failed before emulator boot because the scheduler queue commit call was missing its confirmedActions snapshot. That is fixed on the prior source head.
- A follow-up audit found PR #195 still reset the ADB daemon after the emulator action had booted the device. Removed kill-server/start-server and the extra sleeps; the action-owned ADB connection is retained, with bounded readiness/unlock/install/logcat operations. Emulator allocation is now 4 GB / 4 cores, matching the other repaired branches.
- Current source checkpoint: d266edac17e9cddb969b718723ba7b41150466fc, based on main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite and process-death checks are required; no emulator pass is claimed yet.


## Emulator runner CPU alignment — 2026-12-14 16:55 UTC

- The process-death failure on PR #198 showed that emulator-options requested -cores 4 while the Android emulator action itself still reported Cores: 2. ActivityManager logged startup failures for both the app and Android system services under severe CPU pressure.
- PR #195 now explicitly sets the emulator action input cores: 4 as well as -cores 4 and 4096 MB RAM. The ADB server reset remains removed; bounded ADB timeouts remain in place.
- Current source checkpoint 002135b5820664ee96e4724de691d5fb105bf6f1 is 172 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite and process-death/no-replay checks are required; no pass is claimed yet.


## Parser consolidation into scheduler integration — 2026-12-14 16:59 UTC

- PR #195 now carries the bounded parser implementation from the Gradle/toolchain repair candidate: 1 MB external HTML cap, context-aware forward CDATA scan with collision-resistant marker restoration, complete XML element-name parsing (including underscore and period), bounded metadata attribute scanning, and bounded search-link extraction.
- The scheduler branch's older global CDATA regex and placeholder fold are removed. The consolidated WebSearchHelper test suite has 22 tests, including an added many-unterminated-CDATA-openers timing regression test.
- Current source checkpoint 147f93890f1fcc5f5af63546578d4e73debb1af0 is 175 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. This branch now contains the parser/restore/credential fixes in addition to the scheduler work; fresh exact-head Full/Lite and process-death validation is required.


## Credential rollback cache protection — 2026-12-14 17:02 UTC

- The final credential review found that the scheduler candidate had adopted the typed post-commit cleanup exception but still lacked the pre-write SharedPreferences cache snapshot rollback used by the toolchain candidate. A failed commit could therefore leave a rejected encrypted blob in Android's in-memory preference map and allow a later unrelated commit to persist it.
- Ported the verified rollback behavior for both provider-key and linked-account blobs: capture prior blob/authoritative-marker presence and values; on failed ciphertext commit, restore those exact values in the in-memory preferences cache before throwing. Post-commit legacy cleanup failures remain a distinct typed exception and may refresh the UI only after ciphertext verification.
- Added Robolectric regression tests for restoring a prior blob/marker and removing keys that were previously absent. Current source checkpoint 54a494ed6ccbfa5bb2147a4181490a9db1ceae4b is 178 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite and process-death checks are required.


## Nullable provider metadata hardening — 2026-12-14 17:06 UTC

- Ported PR #198's two nullable-conversion fixes into the scheduler integration candidate: app-function JSON wrapping now safely handles a null result, and OpenAI-compatible usage cost extraction no longer dereferences a nullable JSONObject value.
- PR #195 now contains the scheduler, backup-restore, bounded parser, credential rollback and nullable metadata changes, plus the shared no-ADB-reset/4 GB/4-core process-death workflow. The current source checkpoint is 961749c90b571e47eb24b882b6b953adc6bf654f, 180 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8.
- Fresh exact-head Full/Lite, process-death/no-replay, docs, continuity and CodeRabbit validation is required. The earlier PR #198 Full/Lite pass is useful evidence for the nullable change but does not replace testing the integrated scheduler candidate.


## Credential rollback helper compile correction — 2026-12-14 17:08 UTC

- The latest PR #197 build exposed an incomplete port: both credential write paths called restoreFailedCredentialBlobCache, but the helper definition had not been inserted into the branch. Added the helper to PR #195 as well, preserving the prior blob and authoritative-marker state in the in-memory SharedPreferences map on failed writes.
- The Robolectric rollback tests now exercise both restore-old-values and remove-previously-absent-key cases. This source checkpoint is aac1bdc79056afbf7aa6e57be463eee960d5f1ec, 182 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. The earlier compile failure is not a pass; fresh exact-head build and process-death runs are required.


## Scheduler regression test fixes — 2026-12-14 17:12 UTC

- Full/Lite CI on the prior candidate completed 903 tests with three failures. Two failures were test harness setup: NousDeepControlGuardDurabilityTest called RuntimeEnvironment without a Robolectric runner. Added @RunWith(RobolectricTestRunner::class).
- The SMS policy failure was a reflection assertion that compared unmangled Java method names exactly. Kotlin internal methods are JVM-mangled, so the gateway test now matches the stable method-name prefix while still asserting that the methods are absent from DeviceCapabilities and present on SmsSendGateway.
- Current source checkpoint dbb868311682ef7b09c8438bb731225124d85337 is 184 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. The prior three-test failure is not a pass; fresh exact-head Full/Lite and process-death runs are required.


## Scheduler startup ordering repair — 2026-12-14 17:38 UTC

- PR #195 now routes application-startup reconciliation through the same single-threaded `reconcileAsync` executor used by owner policy changes. Startup reads persisted policy inside that executor, so its work is ordered with policy changes and cannot leave an older startup snapshot as the final scheduler state.
- Earlier exact-head CI exposed a missing `confirmedActions` argument at both pending-action commit sites; those calls now pass the exact immutable queue snapshot. The Robolectric runner import omission in the deep-control durability test was also corrected. Fresh CI is running on the updated branch head.
- Exact-head CI and process-death evidence must complete before merge. This remains branch-only; no main merge is claimed.


## Repair continuation — 2026-12-14 19:40 UTC

- Main advanced to `cb82bdb343488f97c329a5cf49917a461e891f6c` by merging PR #198 (emulator/nullability hardening and serialized scheduler policy race repair). Mainline Docs hygiene and Agent Continuity passed; the exact-main Full/Lite and process-death workflows were still running at the last check. The previous Build378 / 1.10.324 / versionCode 378 remains the last verified integrated app build.
- PR #195 remains open and is now one commit behind main (201 ahead / 1 behind). Its last exact-head Android CI and process-death attempts on `0a21613246e9f1b28eb9c62bca705417f1b488a2` failed; later code repairs have not yet received fresh exact-head CI. Do not merge while GitHub reports the branch dirty.
- PR #195 repair commits added: a dedicated FileProvider cache subdirectory for camera captures (preserving narrowed provider exposure); strict SMS recipient validation before normalization and no alphanumeric-to-number coercion; retention of distinct custom trigger rules sharing a display name with duplicate identity idempotency; and immediate refresh of the approval banner after phone commands enqueue per-action scroll/navigation approvals.
- Earlier PR #195 review findings still require current-head re-review. Some prior comments are stale relative to later code; validate each against current source before closing. The branch also needs a deliberate reconciliation with PR #198's mainline scheduler serialization changes before rebase/merge.
- PR #199 parser-only and PR #200 credential-durability candidates were rebuilt as single-parent snapshots on main `cb82bdb...` to remove their one-commit base lag. New heads: #199 `b11f8f50ef60ff12e9ad69ffaa9d4c3f2476bbe0` before a final regression-comment commit; #200 `ab1b79f46b0b5bae131222daf2fd34a8805fb2e9` before a final regression-comment commit. Their older exact-head checks do not validate the rebased snapshots. #200's earlier Full/Lite failure was one faulty test fixture (the linked-account test used a deliberately undecryptable fake AEAD while asserting readback); this was corrected to use the authenticated pass-through test AEAD. The earlier process-death failure was emulator PackageManager/storage-service instability during APK install, not an app assertion; main's PR #198 emulator improvements should be included in fresh validation.
- Latest PR #195 source head after the banner refresh: `6d37762d523b8ff1e7afb869a522e6990fe6552b`. Exact-head Android CI, process-death/no-replay and CodeRabbit review remain unverified on this head. Physical ARM64 acceptance, production-signed release validation and Dropbox archive remain separate gates.


## Updater cache integrity repair — 2026-12-14 19:50 UTC

- Addressed two updater findings in PR #195. Each download now receives a unique temporary staging file, so a cancelled/late download cannot delete another request's partial bytes. A fully verified APK is promoted with same-directory `Files.move(ATOMIC_MOVE, REPLACE_EXISTING)`; the previous cached APK is never deleted before replacement succeeds.
- Added regression tests for atomic replacement of an existing cache entry and preservation of the prior APK when the staging file is missing. The Android minimum API is 26, so the `java.nio.file` APIs are within the supported runtime floor.
- Latest PR #195 branch head is `7072787630d13147683093ce4e44f483f820ea01`, 206 commits ahead and 1 behind main `cb82bdb343488f97c329a5cf49917a461e891f6c`. GitHub still reports the branch as dirty. The latest known Android CI/process-death failures are from an earlier head; no fresh exact-head validation has been observed after these updater and approval-banner repairs.


## Mainline validation update — 2026-12-14 19:55 UTC

- Exact main SHA `cb82bdb343488f97c329a5cf49917a461e891f6c`: process-death/no-replay passed in run `49373621544`; Docs hygiene passed in `49373621566`; Agent Continuity passed in `49373621522`.
- Full/Lite Android CI run `49373621541` remains in progress. Do not call the post-merge mainline build fully green until this run completes.
- PR #199 current head `b55c09079138db90ca91acecf403bf9a5b0a19e9`: docs hygiene passed; Full/Lite CI is running. Its previous pre-rebase Full/Lite pass is not evidence for this head.
- PR #200 current head `b5dd6ddb4875f20e6674430e1a808249c4b663c9`: docs hygiene passed; Full/Lite CI and process-death/no-replay are running. Its prior failing test fixture has been corrected, but only the new exact-head runs can validate it.


## Restore transaction finality and cache refresh — 2026-12-14 21:27 UTC

- PR #195 now includes the restore-finalization repair previously isolated in PR #197: once the durable `COMMITTED` marker is written, later UI/summary failures do not enter rollback. Both legacy and encrypted restore paths track secure-journal cleanup failure and report restart-required cleanup retry without reversing committed data.
- `SecureKeyVault.rollbackSystemRestore` now refuses to roll back when the durable marker is `COMMITTED`, refuses unsafe rollback when the marker is unreadable/invalid, and treats `ROLLED_BACK` as terminal cleanup only. Added a regression test proving committed restored preferences survive an accidental later rollback call and startup cleanup.
- Restore post-commit UI refresh no longer aborts all panel publication when the background scheduler handoff fails. It reports the scheduler warning separately while continuing to publish chats, credentials, memory, trigger state and other restored UI state.
- Added regression tests for reloading cached trigger rules/pending approvals and Deep Control policy after external preference-file restore. This matters because PR #195 introduced confirmed in-memory snapshots; restore must invalidate/reload those snapshots or the UI/runtime can keep showing pre-restore values.
- Latest code checkpoint before ledger/handoff update: `4e94d3ad95dbf66b6c43c831bbd0a48663012222`. Current branch includes these restore repairs and tests; fresh exact-head validation is not yet recorded.
- Current comparison against main `4f96492e83de500df8b286feeeda3a4bee1e0d06`: 232 ahead / 10 behind, diverged. This branch remains blocked for deliberate reconciliation; preserve all unique owner-action, scheduler, updater, camera and trigger durability changes.


## SMS recipient canonicalization repair — 2026-12-14 21:30 UTC

- `SmsComposerGateway.normalizedRecipient` converts Unicode decimal digits to ASCII and validates the recipient before constructing the system `ACTION_SENDTO` composer intent. The messaging app, not NOUS, sends the new message.
- The notification-reply path uses a one-time notification `RemoteInput` action; the inbox fallback is now offered only when its numeric sender matches the selected notification sender. Inbox-only replies remain supported.
- Owner-session rechecks and Deep Control audit persistence are enforced at the final side-effect boundary; audit exceptions now return a failed `Result` and do not launch the composer or notification action.
- This is a narrow PR #195 repair; it has not yet received exact-head Android CI or process-death validation. Do not merge based on the older run on `0a216132...`.


## Phone action security correction — 2026-12-14 22:12 UTC

- Replaced the direct `SmsManager` gateway with `SmsComposerGateway`, which creates an `ACTION_SENDTO` `smsto:` intent and pre-fills the owner-confirmed draft. NOUS does not declare or request `SEND_SMS`/`RECEIVE_SMS` and does not claim that an external message was sent; the user reviews and taps Send in their messaging app.
- Notification-action replies remain a distinct route through `TextNotificationListenerService`; the dialog now labels that action separately from opening the SMS app.
- Phone-number audit targets are masked to the last four digits. SMS read and Contacts permission dispatch remain independent. Manifest policy is validated as parsed XML rather than brittle Kotlin source-layout matching.
- Added intent, recipient-normalization, and permission-dispatch tests. Exact-head Android CI is still required; this change is not merged or release-validated.


## PR #195 compiler repair — 2026-12-14 22:30 UTC

- Exact-head Android CI exposed two source-level issues in the scheduler/phone integration: `NousTriggerEngine` used `takeLast` directly on `Set<String>` and left the `buildSet` element type implicit; `MainActivity` called the top-level `dispatchPhonePermissionRequests` helper without importing it from the `data` package.
- Fixed the occurrence ledger to explicitly build `Set<String>`, serialize the insertion-ordered set via `toList().takeLast(...)`, and retain only the newest bounded IDs using `LinkedHashSet`. This preserves deterministic FIFO retention rather than discarding insertion order or failing compilation.
- Added the missing `dispatchPhonePermissionRequests` import. The helper itself already existed in `PhoneCommandExecutor.kt`; this was an integration/import omission, not a missing implementation.
- Commits: `55c691086e1a12e8e1f2f223089dd71f5d30f405` and `ab52a58b45276d22a32f9c26cf42cf104abbb023`.
- These changes have not yet received exact-head CI. The latest previously observed PR #195 Full/Lite failure is now understood to be a Kotlin compile failure in this code, not an emulator issue. Process-death run also stopped at its Full debug APK build because of the same compile errors.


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
- **PR #197:** the critical restore transaction-finality and cache-reload protections have been ported into PR #195. Preserve its unique tests and remaining UI details for comparison; do not port stale MainActivity/SecureKeyVault/WebSearchHelper/process-death files wholesale.
- Latest verified integrated app remains Build378 / `1.10.324` / versionCode 378. No newer APK is verified or archived in Dropbox. Physical ARM64 acceptance and artifact archive remain separate gates.


## PR #195 merge integration repair — 2026-12-14 22:50 UTC

- The latest PR #195 head is being reconciled as a real two-parent merge against main `e7fe77dba88a2106075e5e6a31761c85852be8f2`; the branch had diverged and GitHub reported it dirty. This integration preserves PR #195's unique source/test changes while retaining current-main versions of the process-death workflow, authoritative state ledger, and runner script.
- The PR branch's eight-stage process-death probe remains intact. The runner script now builds Full debug after emulator readiness, performs bounded PackageManager preflight/retries, and avoids restarting ADB.
- Scheduler occurrence-ledger compile defects, missing permission-dispatch import, bounded tombstone retention regression test, SMS Unicode digit canonicalization and camera/updater/restore repairs remain in the candidate tree. Exact-head CI and fresh review are still mandatory.


## SMS recipient fail-closed repair — 2026-12-14 23:12 UTC

- A deeper route audit found that `PhoneCommandExecutor.SendSms` still stripped non-digits from the original recipient before creating the owner-confirmation draft. That could turn a malformed label such as `Customer 555 1234` into `5551234`, bypassing the strict normalizer's rejection.
- Replaced destructive filtering with `normalizedSmsConfirmationRecipient`, which validates the original recipient string and message length before any confirmation can be offered. Invalid recipients now return a clear no-action response; they are not passed to a fallback composer.
- Hardened `DeviceCapabilities.openSmsComposer` as well: a blank recipient remains available for the explicit blank-composer UI entry point, but any supplied recipient must pass the same strict normalizer; malformed text is never stripped into a different number.
- Added a regression test for alphanumeric text coercion, multiple plus signs, blank body and Unicode decimal-digit canonicalization. NOUS continues to open the system messaging app; it does not send SMS directly or request SEND_SMS.
- Exact-head Full/Lite and process-death validation are pending for the new commits.


## PR #195 Full/Lite compile-failure repair — 2026-12-14 23:35 UTC

The exact-head Full/Lite run on `6522c6c` exposed three test-source compile issues (not application-source failures):

- `NousTriggerEngineDurabilityTest` treated `toggleRuleEnabled()` as a single rule even though it returns the updated `List<NousTriggerRule>`; the assertion now selects the target rule from the returned list.
- `SystemRestoreTransactionTest` used `SecureKeyVault.aeadForTests`, but the scheduler/restore integration branch lacked the internal test override that exists in the credential workstream. Added the scoped `@Volatile internal` AEAD override and checked it before the production cached/keyset path.
- `NousBackgroundLifecycleCoordinatorRaceTest` imported `android.os.Looper` twice; removed the duplicate import.

These fixes are committed on the PR #195 branch. A fresh exact-head Full/Lite run is required; the prior run remains FAILED and must not be counted as passing. The process-death run on `6522c6c` is still in progress and includes the runtime SMS recipient validation repair.


## PR #195 source-verifier and mainline bootstrap alignment — 2026-12-14 23:45 UTC

- The previous branch carried an older committed-source verifier that hard-coded Gradle 9.3.1 and omitted current Compose/Chat and OpenRouter quota checks. Replaced it with the current main verifier, then retained PR #195's security guard: READ_SMS must remain explicit, while SEND_SMS and RECEIVE_SMS must remain absent because sending goes through the owner-confirmed system composer.
- Ported current main's Gradle bootstrap syntax/integrity checks into the PR build workflow (`sh -n AetherAI/gradlew` and `ci/test_gradle_bootstrap.py`). This keeps the branch from regressing the latest mainline build reliability controls.
- Exact-head CI is required again after these integration updates; earlier test compilation failures are repaired but not yet revalidated.


## PR #195 exact-head repair and mainline ancestry update — 2026-12-15 00:12 UTC

- Exact-head Full unit tests on `ffa51c35...` exposed two test-only failures: a plain JVM test invoked Android `Uri.fromParts` without Robolectric, and a scheduler race assertion required exactly two enqueue callbacks even though duplicate idempotent latest-generation enqueue was observed. The SMS test class now runs under Robolectric. The scheduler assertion now checks the actual safety invariant: disabled initial policy first, latest enabled policy subsequently, and no stale disabled policy after the newer generation; callback success and durable enabled state remain asserted.
- Added these focused repairs in commits `e0226e25...` and `f78c6743...`. Updated `docs/PR195_SCHEDULER_SERIALIZATION_REPAIR.md` with exact failure evidence and the rationale. These changes still need fresh exact-head Android CI.
- Integrated the two current-main commits (`42f7fa11...` and `b3f969c6...`) with a merge commit `5fd6b993...`. This brings the independently pinned Gradle distribution checksum regression test and the latest URL regex correction into the PR branch. Current main is now an ancestor of this branch (347 commits ahead, 0 behind at the last compare).
- The prior process-death attempts failed before the probe launcher ran: emulator system services stalled (`com.android.phone` startup failures, binder errors and settings-service broken pipe). This is an emulator infrastructure failure, not a replay assertion result. Keep the process-death gate open and do not claim success until a new run reaches the force-stop/relaunch assertions.
- Latest source head: `5fd6b993a2e7e37af5c9ee38410e46d03121ef3d`. Exact-head Full/Lite, process-death, docs hygiene, continuity and review are required before merge.


## SMS Robolectric test compile correction — 2026-12-15 00:26 UTC

- The first exact-head build after the scheduler assertion and Robolectric conversion reached Kotlin compilation, then failed because the SMS test file already imported `RunWith` and `RobolectricTestRunner`; the repair had inserted duplicate imports.
- Removed only the duplicate imports in commit `bf5e56d70b0bfb50e6fa21746ec34b4b044ba456`. The `@RunWith(RobolectricTestRunner::class)` annotation remains on `SmsPermissionPolicyTest`, and the separate `SmsComposerGatewayTest` retains its own runner annotation.
- This was a test-source compilation error, not a production SMS implementation failure. Fresh exact-head Full/Lite CI is required; no pass is claimed.


## Process-death ANR diagnostics added — 2026-12-15 00:31 UTC

- Corrected the earlier emulator-only assessment: ActivityManager also reports the NOUS app process itself failed to complete startup before the debug probe could run. The guest was under severe CPU pressure (96% aggregate CPU; CPU pressure avg10 52.93 / avg60 64.49), and `com.android.phone` repeatedly ANR'd as well. No replay assertion was reached.
- Added `dumpsys activity lastanr`, app exit history, and `/proc/pressure/{cpu,memory,io}` capture to the host process-death diagnostics (`ee3f960...`). The next run should reveal the app main-thread stack. Root cause remains open pending that trace.
- SMS recipient regression now covers Arabic-Indic and fullwidth decimal digits. Duplicate Robolectric imports were removed after the exact-head compiler failure.


## Build378 Dropbox archive completed — 2026-12-15 00:30 UTC

- Uploaded and confirmed the installer bundle at `/NOUS/Builds/APK/NOUS-Build378-Installers-and-Verification.zip` (66,198,688 bytes; includes Full and Lite APKs plus verification report).
- Uploaded exact CI source archive at `/NOUS/Builds/Source-Archives/NOUS-Build378-source-archive-run3554.zip` (2,809,612 bytes).
- Uploaded build diagnostics at `/NOUS/Builds/Diagnostics/NOUS-Build378-diagnostics-run3554.zip` (86,297,085 bytes).
- Uploaded supply-chain evidence at `/NOUS/Builds/Diagnostics/NOUS-Build378-supply-chain-evidence-run3554.zip` (67,012,076 bytes).
- All four Dropbox uploads returned `completed`; the existing archive folders were used, and no new folder structure was created.
