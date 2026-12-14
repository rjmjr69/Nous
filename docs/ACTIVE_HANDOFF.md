# Active NOUS Agent Handoff

**Updated:** 2026-12-14 16:31 UTC  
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


## Current restore and parser repair — 2026-12-14 16:31 UTC

- Current main checkpoint: `01e5643a1ad16ba9c427e3dec5a8567e7f749bb8`; Build378 / versionName `1.10.324` / versionCode `378` remains integrated. The two latest main commits add restrained GUI depth/highlights and updater/credential/web parsing hardening. A fresh Android CI run on this exact main SHA has not yet been recorded.
- PR #197 branch `fix/backup-restore-refresh-active-ui` has code head `e59df7a6e74813bb38b77df464dd3c05fc986e90`, 18 commits ahead of current main and zero behind. It now checks active conversation index/load read errors before committing a restore, defers UI publication until after the transaction commit, blocks restore while a reply is active, and only makes persistent-memory readback fatal when the backup actually restored memory.
- The same PR closes parser findings: complete XML element names now include underscore/period characters; CDATA is handled in the existing context-aware forward scanner rather than a global backtracking regex; unclosed CDATA stops scanning at the first malformed section; literal ampersands are protected with a per-input collision-resistant marker restored only after entity decoding. Regression tests cover comment-contained CDATA, many unterminated openers, marker-like input and XML names.
- Process-death host script changes remove the ADB daemon reset, retain bounded ADB calls and raise emulator resources to 4 GB / 4 cores. Exact-head Full/Lite, process-death, docs, continuity and fresh review are pending after these updates.
- PR #194, #195 and #198 remain active workstreams with their exact heads recorded in `docs/agent-state.json`; do not merge based on older CI. Dropbox sync and owner-device acceptance remain unverified.


## Credential durability follow-up — 2026-12-14 16:40 UTC

- Current main checkpoint is 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8; Build378 / 1.10.324 / versionCode 378 remains integrated.
- This branch now includes the credential-write durability repair: failed ciphertext commits do not publish same-instance SharedPreferences readback as verified state; only a typed post-commit legacy-cleanup failure permits a readback refresh after ciphertext verification. Regression coverage checks the distinction for both provider keys and linked accounts.
- Source checkpoint for this workstream is 6041159929c2ba847058f294a2b95ff8e00cd797; it is 23 commits ahead of current main with zero behind. The ledger records PR #194, #195, #197 and #198 as separate active workstreams with exact heads.
- Exact-head Full/Lite, process-death/no-replay, docs, continuity and CodeRabbit checks must be rerun after this state/handoff update. No merge, release, Dropbox archive or owner-device acceptance is claimed.


## Emulator runner CPU alignment — 2026-12-14 16:56 UTC

- Process-death diagnostics on PR #198 showed that the emulator runner's explicit cores input remained at its default of 2 even though the emulator-options string requested 4. Android ActivityManager reported startup failures for the NOUS process and Android system services under high CPU pressure.
- PR #197 now explicitly sets the action input cores: 4, matching -cores 4 and 4096 MB RAM. The script retains the action-owned ADB daemon, bounded ADB operations and no server reset.
- Current source checkpoint 83b78c354900354770290297ca71e0c1989af808 is 26 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite and process-death/no-replay validation is required.


## Credential rollback cache protection — 2026-12-14 17:03 UTC

- The backup-restore branch now also restores the prior encrypted provider/account blob and authoritative marker in SharedPreferences' in-memory map when a ciphertext commit fails. This prevents a rejected value from being flushed by a later unrelated preference commit.
- A typed cleanup exception remains reserved for the different case where the ciphertext was durably committed and verified but removal of legacy plaintext values failed. UI readback is allowed only for that durable case.
- Added Robolectric regression tests for provider and linked-account rollback behavior, including restoration of a previously absent blob/marker. Current source checkpoint 34e65ec4e4b6a98a454a73f0b7ec25fb5334413a is 29 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. Fresh exact-head Full/Lite and process-death validation is required.


## Credential rollback helper compile correction — 2026-12-14 17:09 UTC

- The latest PR #197 Full/Lite build exposed that the credential rollback call sites were present but the helper definition had not been inserted. Added restoreFailedCredentialBlobCache to the branch, preserving the prior encrypted blob and authoritative marker in the in-memory SharedPreferences map on failed writes.
- Added Robolectric regression tests for restoring previous values and removing keys that were previously absent. Current source checkpoint cbdeb04de687cb7225f3e38a058a345c87b02cb8 is 31 commits ahead and 0 behind main 01e5643a1ad16ba9c427e3dec5a8567e7f749bb8. The earlier compile failure is not a pass; exact-head Full/Lite and process-death tests must rerun.
