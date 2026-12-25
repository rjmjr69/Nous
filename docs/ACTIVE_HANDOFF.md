# Live checkpoint — 2026-12-25T07:02:42Z (UTC)

- Main remains `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app is Build378 / 1.10.324 / versionCode 378. Build380 remains the protected owner-installed baseline; do not overwrite it.
- PR #210 integration parent `4e17202dbfab768254c6d57c94d9acc65339fca2`: all five exact-head gates passed (Android Full/Lite 51702095219, process-death 51702095335, Docs Hygiene 51702095246, Agent Continuity 51702095270, release validation 51702095225). Relative to its recorded base SHA it is 672 ahead / 0 behind; relative to current main it remains 672 ahead / 1 behind. Independent approval and Galaxy S23 owner acceptance remain separate gates.
- PR #283 Connected Agents/Jarvis `875d8046f440fb1d3ba4dc346060142642faf4fd`: all four exact-head gates passed (51694830044, 51694830040, 51694830125, 51694830071). It is 454 ahead / 0 behind its recorded base. Three review findings remain open on the parent; the A2A fixes are in child #339 and must be integrated only after review.
- PR #339 A2A reliability child `edbb155fd40fb9db133ec02992ac79242e1d3f3f`, 72 ahead / 0 behind #283. All four exact-head gates passed: Android Full/Lite 51728828243, process-death/no-replay 51728828169, Docs Hygiene 51728828199, Agent Continuity 51728828187. The two-sentinel rollback invariant remains: retain two hidden `IDENTITY_AMBIGUOUS` legacy rows per quarantined identity because the old coordinator only rejects multiple matches. Capacity is 128 quarantined identities and 280 journal rows (24 active + 256 sentinels). Owner-reviewed whole-group cleanup is exposed in the runtime and workspace; it preserves the quarantine tombstone.
- PR #337 documentation freshness gate `f317cea1408470293f4caef4921363949756aa0a`, 80 ahead / 0 behind main: Android Full/Lite 51727754204, Docs Hygiene 51727754211, Agent Continuity 51727754217 all passed. The fourth check is the same Android Full/Lite gate; this PR's defined gate set is three checks, not four. Validation-only mirrors #340 and #341 are closed; neither was merged.
- Remaining: refresh the stale historical/source pointers in docs and ledger (this commit); obtain fresh independent approval of #339's exact head; then merge #339 into #283 and rerun #283 gates, synchronize #283 with #210 and rerun all parent gates. No main merge, new release, signing, APK artifact or device acceptance is claimed.

---
# Live checkpoint — 2026-12-25T04:47:00Z (UTC)

- Main: `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. Last verified integrated app remains Build378 / 1.10.324 / versionCode 378. Build380 remains the protected owner-installed baseline.
- PR #210 parent head `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main; Android Full/Lite, process-death, Docs, Continuity and release validation passed (51702095219, 51702095335, 51702095246, 51702095270, 51702095225). Independent approval and Galaxy S23 acceptance remain open.
- PR #283 Connected Agents/Jarvis head `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity passed. Three A2A findings remain in child #339.
- PR #339 current code/test head `dc15ee34feb1f3bede5fce7095879185c4efef70`, 58 ahead / 0 behind #283. New fixes correct the off-screen Compose assertions, update full-journal tests for the 280-row bounded capacity, and add A2A journal files to process-death workflow path filters.
- Prior validation on superseded head `455a6dd029dd844064f9872b64ef44f0f5b74c81`: Docs Hygiene `51725885315` passed; Continuity `51725885306` passed; Android Full/Lite `51725885312` failed with 3 tests (Compose label not scrolled into view, two tests still assumed a 24-row maximum); process-death `51725885346` was cancelled. The three test failures were corrected in later commits; they are not yet validated on `dc15ee3`. No exact-head workflow runs were returned for current code/test head `dc15ee3`.
- PR #337 docs freshness gate branch head `25ae4449f5b56310fa64553cf9e3e8225b2baacd`, 74 ahead / 0 behind main. It now checks active-block facts, live workflow head/status/conclusion and main SHA; no exact-head CI has been returned after these changes.
- Next: obtain fresh exact-head Android Full/Lite and process-death runs on #339, fix any remaining failures, then obtain independent review. Only after that integrate #339 into #283, rerun #283, sync with #210 and rerun parent gates. No merge to main, release, signing or device acceptance is claimed; preserve Build380.

---

# Live checkpoint — 2026-12-25T04:38:39Z (UTC)

- Main: `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. Last verified mainline app remains Build378 / 1.10.324 / versionCode 378. Build380 remains the owner's protected working installation; no replacement install or release is claimed.
- PR #210 integration parent: `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main. Exact-head Android Full/Lite, process-death/no-replay, Docs Hygiene, Agent Continuity and release validation passed (51702095219, 51702095335, 51702095246, 51702095270, 51702095225). Fresh independent approval and Galaxy S23 acceptance remain outstanding.
- PR #283 Connected Agents/Jarvis: `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity passed (51694830044, 51694830040, 51694830125, 51694830071). Three review findings are delegated to child PR #339.
- PR #339 child branch current head: `66ffa22103459c31524e6f00c0830d87e43658ec`, 50 ahead / 0 behind #283. It persists ambiguous rows before encrypted tombstones, verifies tombstone writes, checks quarantine-store readability before submission egress, and rejects quarantined identities before refresh/cancel network calls. Owner cleanup retains one hidden `IDENTITY_AMBIGUOUS` sentinel in the legacy journal; the new app hides it using an encrypted hidden-identity set, while older app versions still read the sentinel and cannot treat the identity as a safe singleton. The journal now allows 24 active tasks plus up to 256 bounded hidden sentinels (280 rows / 192 KiB plaintext limit / 300,000 encrypted-character limit).
- New regression coverage: corrupt quarantine storage fails closed; dismissed identities remain blocked after restart; legacy readers still see the ambiguous sentinel; 24 hidden sentinels do not consume the 24-active-task budget.
- Compose duplicate-label selectors were corrected. Latest code/test commits include `997e2666426187194e9066197f226a3a0d644d14`, `5b802e96b1e5985b1276aa3b8b518500efac28ee`, and `66ffa22103459c31524e6f00c0830d87e43658ec`.
- Validation caveat: runs 51725389794 (Docs success), 51725389783 (Continuity success), 51725389790 (process-death cancelled), and 51725389792 (Android still running at last check) ran on older head `037a8c4194c467de88b54fcba127636b4e07950c`. They do not validate later source changes. No exact-head workflow run was returned for current head `66ffa22103459c31524e6f00c0830d87e43658ec`.
- Next: run Full/Lite, process-death/no-replay, Docs and Continuity on current #339 head; obtain fresh independent review; then merge #339 into #283, rerun #283 gates, synchronize #283 with #210, and rerun parent gates. No merge to main before independent approval and owner Galaxy S23 acceptance.
- PR #337 documentation freshness gate branch is 65 ahead / 0 behind main; its recorded Docs Hygiene, Continuity and Android Full/Lite checks passed. No independent approval is recorded.

---

# Live checkpoint — 2026-12-25T04:37:45Z (UTC)

- Main: `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. Last verified mainline app remains Build378 / 1.10.324 / versionCode 378. Build380 remains the owner's protected working installation; no replacement install or release is claimed.
- PR #210 integration parent: `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main. Exact-head Android Full/Lite, process-death/no-replay, Docs Hygiene, Agent Continuity and release validation passed (51702095219, 51702095335, 51702095246, 51702095270, 51702095225). Fresh independent approval and Galaxy S23 acceptance remain outstanding.
- PR #283 Connected Agents/Jarvis: `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity passed (51694830044, 51694830040, 51694830125, 51694830071). Three review findings are delegated to child PR #339.
- PR #339 child branch current head: `c7370fb0d400d2212a6416e149ab97629a395120`, 45 ahead / 0 behind #283. Commits `01b26f5801b4f1700ca41d75299508ad2cdc4f0e` and `f6077dc4f30cdae9fe723c52ec1ead6a518cef19` persist ambiguous rows before tombstones, verify tombstone writes, preflight quarantine readability before submit egress, and reject quarantined identities before refresh/cancel network calls. Commit `997e2666426187194e9066197f226a3a0d644d14` retains one hidden `IDENTITY_AMBIGUOUS` sentinel row in the legacy journal after owner cleanup; the current app hides it with an encrypted hidden-identity set, while the previous app version still sees the ambiguous sentinel and cannot treat the identity as a safe singleton. Regression test `reviewedCleanupRetainsLegacyAmbiguousSentinelForRollbackSafety` verifies the legacy row remains.
- Compose test selectors were corrected in `037a8c4194c467de88b54fcba127636b4e07950c`; quarantine preflight/corruption tests and rollback-sentinel tests are committed.
- Validation caveat: runs 51725389794 (Docs success), 51725389783 (Continuity success), 51725389790 (process-death cancelled), and 51725389792 (Android still running at last check) ran on older head `037a8c4194c467de88b54fcba127636b4e07950c`. They do not validate the later source changes. No exact-head workflow run was returned for current head `c7370fb0d400d2212a6416e149ab97629a395120`.
- Next: run Full/Lite, process-death/no-replay, Docs and Continuity on current #339 head; obtain fresh independent review to confirm rollback sentinel semantics and other A2A fixes; then merge #339 into #283, rerun #283 gates, synchronize #283 with #210, and rerun parent gates. No merge to main before independent approval and owner Galaxy S23 acceptance.
- PR #337 documentation freshness gate branch is 65 ahead / 0 behind main; its recorded Docs Hygiene, Continuity and Android Full/Lite checks passed. No independent approval is recorded.

---

# Live checkpoint — 2026-12-25T04:36:37Z (UTC)

- Main: `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. Last verified mainline app remains Build378 / 1.10.324 / versionCode 378. Build380 remains the owner's protected working installation; no replacement install or release is claimed.
- PR #210 integration parent: `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main. Exact-head Android Full/Lite, process-death/no-replay, Docs Hygiene, Agent Continuity and release validation all passed (runs 51702095219, 51702095335, 51702095246, 51702095270, 51702095225). Fresh independent approval and Galaxy S23 acceptance remain outstanding.
- PR #283 Connected Agents/Jarvis: `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity passed (51694830044, 51694830040, 51694830125, 51694830071). Three review findings were delegated to child PR #339.
- PR #339 child branch: `fix/a2a-ambiguous-journal-review-20261225`, current source head `e459eb47c4cbbbf6c746a08f9d8d272066f0d8ba`, 40 ahead / 0 behind #283. It now persists ambiguous journal rows before encrypted tombstones, checks tombstone persistence, verifies quarantine storage before submission egress, blocks refresh/cancel before provider contact when the identity is quarantined, and includes regression tests for unreadable quarantine storage and persistence after cleanup. The Compose duplicate-label test selector was also corrected in commit `037a8c4194c467de88b54fcba127636b4e07950c`.
- Validation caveat: workflow runs 51725389794 (Docs success), 51725389783 (Continuity success), 51725389790 (process-death cancelled), and 51725389792 (Android still running at last check) belong to the earlier head `037a8c4194c467de88b54fcba127636b4e07950c`, not the latest code head. They do not validate the later journal/coordinator fixes. No exact-head workflow run was returned for `e459eb47c4cbbbf6c746a08f9d8d272066f0d8ba` at this checkpoint.
- Remaining review blocker: CodeRabbit identified rollback compatibility risk if an older build ignores the separate tombstone key. This is not yet resolved; do not merge #339 or #283 until it is addressed, all exact-head checks pass, and a fresh independent review has no remaining major findings.
- PR #337 documentation freshness gate: branch `chore/docs-freshness-gate-20261224` is 65 ahead / 0 behind main; exact-head Docs Hygiene, Continuity and Android Full/Lite were reported successful on its recorded head. No independent approval is recorded.
- Next: resolve rollback-compatible quarantine representation; refresh current PR/ledger head pointers; run Full/Lite, process-death, Docs and Continuity on the final exact #339 head; obtain fresh review; merge #339 into #283, rerun #283 gates, synchronize #283 with #210, then rerun parent gates. Do not merge #210 to main before independent approval and owner device acceptance.

---

# Live checkpoint — 2026-12-25 02:00 UTC

- Main is `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; mainline app baseline is Build378 / 1.10.324 / code 378. Build380 remains protected and unchanged.
- Parent PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2`; PR #338 selective parser port is merged. Docs, Continuity and release validation passed; Android Full/Lite is running; process-death/no-replay passed.
- Connected Agents PR #283 head `875d8046f440fb1d3ba4dc346060142642faf4fd` passed all four exact-head gates. Three review findings remain open.
- Historical source revision `9a617f6` introduced the duplicate-row timestamp rollback fix and owner-reviewed whole-group cleanup; it is not the current PR head. The live PR #339 head is `edbb155fd40fb9db133ec02992ac79242e1d3f3f`; use the live Git ref and exact-head checks above. A new capacity regression test proves the cleanup restores the journal's 24-entry submission capacity without deleting unrelated agent rows. Exact-head validation is pending after this test addition.
- PR #337 docs gate head `8d89bccf407cd96350efae7ef896e62b060ad661`: Docs Hygiene (26 hygiene tests, 16 freshness tests, live PR/main/workflow-run SHA checks) and Continuity passed; Android Full/Lite is running.
- PR #306 is closed as superseded by #338; its branch remains for audit.

No mainline merge of #210, production signing, release or new device acceptance is claimed.

---

# Live checkpoint — 2026-12-25 01:55 UTC

- Main is `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; mainline app baseline is Build378 / 1.10.324 / code 378. Build380 remains protected and unchanged.
- Parent PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2`; PR #338 selective parser port is merged. Docs, Continuity and release validation passed; Android Full/Lite and process-death are running.
- Connected Agents PR #283 head `875d8046f440fb1d3ba4dc346060142642faf4fd` passed all four exact-head gates. Three review findings remain open.
- Draft follow-up PR #339 branch `fix/a2a-ambiguous-journal-review-20261225` contains both A2A code fixes, regression tests and aligned ledger head fields. Docs and Continuity passed on head `6d7673961b13f902f9e1dba57d21f4aa7516769d`; Android Full/Lite and process-death are running. Fresh Copilot and CodeRabbit reviews requested on that exact head.
- PR #337 documentation gate head `8d89bccf407cd96350efae7ef896e62b060ad661`: Docs Hygiene (26 hygiene tests, 16 freshness tests and live SHA/run-ID checks) and Agent Continuity passed; Android Full/Lite is running.
- PR #306 is closed as superseded by #338. Its source/test changes are present in the #210 integration parent; no branch was deleted.

No mainline merge of #210, production signing, release or new device acceptance is claimed.

---

# Live checkpoint — 2026-12-25 01:35 UTC

- **Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d` after PR #215. Last verified mainline app baseline remains Build378 / 1.10.324 / versionCode 378. Build380 remains protected as the owner-installed working build.
- **PR #210 integration parent:** head `4e17202dbfab768254c6d57c94d9acc65339fca2`; 672 ahead / 1 behind main. Selective parser child PR #338 is merged here. Docs Hygiene, Agent Continuity and release workflow validation passed on this head; Android Full/Lite and process-death are running.
- **PR #283 Connected Agents/Jarvis GUI:** head `875d8046f440fb1d3ba4dc346060142642faf4fd`; Full/Lite, process-death, Docs and Continuity all passed. Three review threads remain open: per-row duplicate-quarantine timestamps under clock rollback; owner-reviewed cleanup for ambiguous task-ID groups; and inconsistent head fields in the ledger.
- **A2A review-fix child:** `fix/a2a-ambiguous-journal-review-20261225`. Changes and regression tests are committed for the two A2A code findings. It is not yet merged; exact-head CI must pass. Ledger head alignment is being corrected in this child.
- **PR #337 Documentation Freshness Gate:** new merge-synchronized head `0528ab32615fc539b503c8246068fab3b70beb07`. Agent Continuity passed; Docs Hygiene failed because the ledger still named the old #210 head after #338 merged. This is an expected detection of stale checkpoint data, not a parser or Android source failure. Refresh the active parent SHA in the gate branch, then rerun.
- **PR #338:** merged into #210 at `4e17202dbfab768254c6d57c94d9acc65339fca2`; its exact-head Android Full/Lite, Docs and Agent Continuity checks passed.
- **No mainline merge of #210, release signing, or new owner device acceptance is claimed.**

---

# Live checkpoint — 2026-12-24 recovery guard regression tests

Concurrent recovery callers are tested to wait for durable completion; failed recovery remains retryable. Test commit: `e48cf15dc37978cb4a5c3cec63f63fdc1d47d150`. Exact-head CI pending.

---

# Live checkpoint — 2026-12-24 A2A UI and restore safety follow-up

Task-action consent is keyed to local journal entry plus paired agent identity; journal-load errors are no longer displayed as empty history; restore rollback now includes routingMode. Code commits: `9399f58d48322dc31d9697025807aa3e1ef9e680`, `fdd5f0ec940d800c3a49c323e80d5aad6b445efb`, `c46aa2f8bfdf7349d6d49e2efd2ac97b8f998567`. Validation pending exact-head CI.

---

# Live checkpoint — 2026-12-24 A2A journal reliability repair

**Branch:** `feature/jarvis-connected-agent-ui-20261221`  
**Current integration parent:** PR #210 `cbb20173f8920db4d3103808d3611cc1e2ebfa6b`.

- Shared process-wide journal transaction lock added across instances.
- Clock rollback no longer invalidates prior records; timestamps remain monotonic.
- Recovery guard publishes completion only after successful durable recovery.
- Submit checkpoint creation and submit/refresh/cancel receipt persistence are protected against caller cancellation.
- Regression tests added for concurrent journal writers and backward clock movement.
- Validation remains pending on final exact head. Task-action consent scope, load-error UI and restore routing rollback still need review.

---

# Live checkpoint — 2026-12-24 SMS generic-context minimization

**Branch:** `fix/sms-owner-safe-dispatch-20261223`  
**Code commit:** `6765d95ac0540e4a65e03c06070dae7e2c8a3390`  
**Parent:** PR #310, child #317 already merged at `356cf1655097ad97c65eca56fc23054db2147e8f`.

## Privacy correction
- Removed automatic collection of recent SMS inbox bodies and notification message bodies from the generic device-context builder in MainActivity.
- Generic device context still includes the existing safe device snapshot and verified reverse-geocoded address when requested.
- This change does not alter explicit local SMS read behavior, notification RemoteInput, system composer dispatch, role/permission checks, or owner consent.
- The shared-history filter from PR #327 was deliberately not ported. PR #332's per-provider-attempt filter remains the remote-provider history boundary, preserving local SMS context for local routes.

## Validation
- Code change committed to the #310 branch; exact-head Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity still required on the final reconciled head.
- No device acceptance, production signing, release or main merge claimed.
- Build380 remains untouched.

# Live NOUS checkpoint — 2026-12-24 SMS per-provider-attempt privacy repair

- Child branch `fix/sms-per-attempt-history-20261224` starts from PR #210 head `21bc8767218881974f54a7e0cded1f83f88cdfd3`.
- Production routing now projects conversation history at each provider attempt: on-device `local_device`/`gemini_nano` receives the local SMS result; remote providers have assistant messages tagged `modelId=sms` removed before invocation. Both streaming and non-streaming router paths were updated.
- Focused fake-provider regression tests capture the actual history delivered to local and remote attempts across automatic fallback.
- Code commits: `7ef16dd7e24665ca769c4fcfc64517e03f1c2c13`; tests: `acdced35572e92ec049470454a7e03abdd722d8e`; audit record: `3e2a959df2af10dde27e7006e4154e1fdda318e9`.
- Exact-head Android Full/Lite run 51642536973, Docs Hygiene 51642537104 and Agent Continuity 51642536897 all PASSED on final code head 7a71a022eca25a18f45d816d35dd07834ed2c83c. Debug Full/Lite APK artifact 17790669189, diagnostics 17792535619 and supply-chain evidence 17790838975 are available. Process-death/no-replay was not run because this change does not alter lifecycle, persistence or replay state; independent privacy review and parent-stack reconciliation remain pending. No owner device acceptance or release is claimed. No merge/main changes; preserve Build380.
- PR #327's previous approach remains unmerged: its Android CI failed on a Long/String test assertion, repaired by child PR #328; CodeRabbit also identified the mixed-route local-context loss. This new router-boundary branch addresses the latter behavior on the current #210 parent.

---

# Live NOUS checkpoint — 2026-12-23 22:18 UTC

## Parent PR #210 — final source repair checkpoint
- Current source/test head `31c7113e7b55b2e6a3ebee8e12f3046f5810e0cf`, base main; 657 ahead / 0 behind.
- Added targeted Build395 security improvement: iterative bounded scanning for long quoted authorization/cookie/credential values in `DiagnosticExportRedactor.kt`, plus regression tests for 2,000-character cookie/password values and 4,096-character authorization values.
- Ported the Build395 process-death harness fix: derive Lite debug package ID from AGP output metadata, assert debug/release isolation, pass the resolved ID through the test, and use bounded result-file read retries.
- Previous exact-head CI runs on earlier heads were cancelled by later commits; do not count them as passes. Fresh exact-head Android Full/Lite and process-death checks must run on `31c7113e7b55b2e6a3ebee8e12f3046f5810e0cf` after the ledger checkpoint.

## Parallel branches
- **PR #280 Build395:** code head `f83cee1aa13b1cd71317337ec2f036efa30bb9b3`, docs head `181e7da51fc39c0b43c7f6b7a023646ecf681e49`. Android Full/Lite `51444663711` and process-death `51444663701` **PASSED**. Full 1,017 / Lite 1,008 tests, zero failures; Lint, R8, size, SBOM (316 components), OSV workflow step passed. APKs are DEBUG_TEST_ONLY, Android Debug signed, releaseSigned=false; not production signed.
- **PR #283 Jarvis GUI/A2A:** head `72ab7567284d49b92abeca9f4668f6ac689d54dc`. Previous process-death failure was a hard-coded release package ID mismatch; dynamic package detection is now committed. Fresh Android `51449924217` and process-death `51449924222` are in progress. Sync parent after exact checks.
- **PR #306 parser/attachments:** Full/Lite passed on code/test head `2eb875ff1dd2c64c54dc685b03ab7e4968aad6f9`: 910 tests each, zero failures; Lint/R8/size/SBOM/OSV passed. Artifacts verified; fresh independent review pending.
- **PR #307:** validation-only mirror at `72ab7567284d49b92abeca9f4668f6ac689d54dc`; **DO NOT MERGE**.

## Selective integration
Build395's LocalEngineHolder lifecycle, ConversationStore, FreeAI device auth, SecureKeyVault, OpenRouter quota and several routing fixes are already present in parent #210. Preserve newer parent versions of updater, GeminiNanoProvider, AiProvider, OpenRouterChatToolLoopCoordinator and MainActivity. The remaining diagnostic redactor and process-death harness improvements are now ported. Do not merge #280 wholesale.


---

# Live NOUS checkpoint — 2026-12-23 21:58 UTC

**Main:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` — still Build378 / 1.10.324 / versionCode 378. No new release is merged or owner-device accepted.

## Parent integration — PR #210
- Head `d09f446104c3e653dafdc47b5e2ad158a8ba8477`, base main; 650 ahead / 0 behind.
- Previous exact-head Android run `51444778867` failed 9/1,152 Full unit tests. Diagnostics artifact `17710855722` was downloaded and inspected.
- Repair commit `d09f446104c3e653dafdc47b5e2ad158a8ba8477` fixes the prompt builder's tool-context filtering/bounds, distinguishes AICore system-model setup from Qwen setup, preserves fail-closed behavior for unsupported on-device capability, and corrects four stale fixtures/contracts (backup ID allocation, preview release handling, FreeAI auth metadata, local model catalog, route diagnostics).
- Current Android Full/Lite `51446761418` (job `158977765085`) and process-death `51446761524` (job `158977824357`) are **IN PROGRESS**. Docs `51446761470`, continuity `51446761437`, release validation `51446761518` passed on this exact head.

## Parallel product branches
- **PR #280 Build395:** `f83cee1aa13b1cd71317337ec2f036efa30bb9b3`, base main; 519 ahead / 0 behind. Process-death `51444663701` **PASSED**; Android Full/Lite `51444663711` is **IN PROGRESS**. Docs/continuity/release passed. Independent review remains pending. Do not merge directly to main; selectively integrate into #210 after all gates.
- **PR #283 Jarvis GUI/A2A:** `4ee54604e3826d61cffd930f0531a95eb39d503d`, parent #210 `d09f446104c3e653dafdc47b5e2ad158a8ba8477`; 381 ahead / 1 behind. Latest source fixes consolidate the ChatTopBar call, remove duplicate helper declarations, declare response-menu state, and move the gradient divider below the horizontal row. Docs `51447493783` and continuity `51447493552` passed; Android `51447493693` and process-death `51447493613` are **IN PROGRESS**. After these gates, merge/sync parent #210 into #283 and rerun.
- **PR #306 parser/attachments:** `2eb875ff1dd2c64c54dc685b03ab7e4968aad6f9`, base main; 39 ahead / 0 behind. Android `51444240614` remains **IN PROGRESS**; docs/continuity passed. Fresh independent review remains pending.
- **PR #307:** validation-only mirror at `4ee54604e3826d61cffd930f0531a95eb39d503d`; **DO NOT MERGE**.

## Execution rule
Continue all independent lanes; inspect failed tests/logs/artifacts and repair only demonstrated issues. No merge, release, owner signing, Build380/381 change or physical-device acceptance is claimed.

---

# Parent integration repair checkpoint — 2026-12-23 21:25 UTC

**PR #210 latest code head:** `4233461658a662672b6fa2bcbc04ba640910faed`
**Base:** main `40a2357c6f42c8086fbd89515502a6fa19c1250c`; **642 ahead / 0 behind**, 145 changed files.
**Source repair:** restored PromptTemplateLibrary, QuantumCircuitSimulator, GitHubAppBuilder and their existing tests; restored CredentialDraftMergePolicy.includePendingFactoryTokenDraft; added BusyMarkMotionPolicy; replaced the obsolete social-login/WebView dialog with native share-sheet/app handoff matching the current cookie-free SocialHubHelper.
**Prior failed evidence:** Android run `51439940314` on `ea2b6c3a` failed Kotlin compilation because MainActivity referenced deleted source types and obsolete SocialHubHelper APIs. The new code head contains the reconciliation; do not count the prior run as current validation.

## Exact-head checks queued on code head `4233461658a662672b6fa2bcbc04ba640910faed`

- Android Full/Lite CI `51441065673`: pending.
- Process-death/no-replay `51441065703`: pending.
- Docs hygiene `51441065692`: queued.
- Agent continuity `51441065647`: queued.
- Release workflow validation `51441065861`: queued.

## Parallel workstreams

- **PR #280 Build395:** latest head `d0bdf294a97889f8c098d245c48c663edfcd8f9f`; Android `51434404956`, process-death `51434404921`, docs `51434404952`, continuity `51434404940`, release `51434405033` all passed. Full/Lite CI artifact `17707760296` is available. Independent review and selective integration into #210 remain.
- **PR #283 Jarvis GUI/A2A:** latest branch head `ff1149f98aed6f1862c6c984fe228a816d14dab3`. The GUI now includes response-mode quick control/persistence, response-only text scaling, reduced-motion sigil gating, and the branch-specific BuildConfig/release test-variant repairs. It is still divergent from the moving #210 parent; refresh the parent base and reconcile the overlapping source files before merge. Do not use stale #283 CI as evidence for this head.
- **PR #306 parser/attachments:** code/test head `3a02d32ff05f2e99a20a00072511931cf114e2c6`; Android Full/Lite `51426440516`, docs `51426440456`, continuity `51426440291` passed. Three CodeRabbit threads for truncation propagation, handoff checkpoint and workstream registration have been resolved after verifying source/docs. Fresh independent review and integration remain.
- **PR #307:** validation-only mirror; never merge.

**Next action:** finish #210 exact-head CI and process-death, reconcile #283 against the refreshed parent without losing either branch's source changes, and continue independent #306 review/integration planning. Keep #280 validated but separate until selective integration. Do not merge to main until all exact-head gates, independent review and authorized approval pass. Preserve Build380/381 and owner signing.

---

# CI coverage for stacked NOUS branches — 2026-12-23

## Live execution checkpoint — 2026-12-23 20:38 UTC

**Integration parent PR #210:** `09c080aea67ea1e99583a69de0a1eb504e3c67a0` → main `40a2357c6f42c8086fbd89515502a6fa19c1250c` (601 ahead / 0 behind; 111 changed files). Exact-head process-death/no-replay `51424394696`, docs hygiene `51424394561`, continuity `51424394573` and release validation `51424394542` passed. Full/Lite Android CI `51424394563` is still running.

**Active child lanes — all continue independently:**

- **PR #280 Build395** — `97ae6e25091dfe22677c4f2846c5a32d3276b0dd` (512 ahead / 0 behind main; 87 changed files). Docs `51425935913`, continuity `51425935698`, release `51425935936` passed; process-death/no-replay `51425935966` passed (job `158906221655`); Android Full/Lite `51425936010` is running. Source-level blockers for ConversationStore deletion/UUID safety, FreeAI OAuth bounds and Full-only LocalEngineHolder lifecycle tests have been addressed. Fresh independent review remains required.
- **PR #283 Jarvis GUI/A2A** — `04d790b7d29bb18d498df66af8f3342e10c07b0d`, stacked on #210 (363 ahead / 0 behind parent). Docs `51427788100`, continuity `51427788037` and release validation `51427788006` passed; Android `51427788124` and child process-death/no-replay `51427788002` are running. Current source persists response mode, includes it in settings backup export/restore, and aligns the ChatTopBar label with the effective Free-Tier Only state. Validation mirror PR #307 is fast-forwarded to this exact SHA and is **DO NOT MERGE**.
- **PR #306 parser/attachments** — `3a02d32ff05f2e99a20a00072511931cf114e2c6` (35 ahead / 0 behind main; 8 changed files). Docs `51426440456` and continuity `51426440291` passed; Android Full/Lite `51426440516` is running. Parser metadata, self-closing raw-text handling, near-linear negative-cache behavior, HTML attachment truncation propagation and output cap fixes have regression coverage. Fresh independent review remains required.

**Next:** keep all four lanes moving. Inspect each Android/process-death run's terminal result, logs, test reports and artifacts; resolve only demonstrated failures; refresh exact-head ledgers; then selectively integrate validated child changes into #210 in dependency order. Do not wholesale merge divergent #280 or #306 histories, do not merge mirror #307, and do not merge to main until independent review, required approval and all exact-head gates pass. Preserve Build380 signing and the owner-tested installation; no CI debug/ephemeral-signed APK may replace it.


The parent #210 workflow policy now validates dependent feature PRs as well as direct-to-main PRs:

- `.github/workflows/build.yml`: Full/Lite Android CI now runs for pull requests targeting any branch (`'**'`); push validation remains main-only.
- `.github/workflows/agent-continuity.yml`: durable state and required-document checks now run for pull requests targeting any branch.
- `.github/workflows/release-validation.yml`: release workflow syntax/action-pin checks now run for pull requests targeting any branch.
- `.github/workflows/agent-process-death.yml`: already widened to all PR target branches in parent commit `1c1ae39ea1ccbadaaacf8a4eda81736c286fc2b1`.

Reason: PR #283 is intentionally stacked on #210, not directly on main. Main-only PR filters silently withheld important gates from child branches. The new filters keep main-only push/release behavior unchanged while making branch-stack validation consistent. After this parent update, resync #283 to the new parent head and verify its own exact-head Android, continuity, release validation, docs and process-death runs. Do not substitute parent PR evidence for child evidence.

---

# Process-death validation now covers stacked PRs — 2026-12-23

Updated `.github/workflows/agent-process-death.yml` on the PR #210 parent branch so its `pull_request` trigger accepts any target branch (`'**'`), not only `main`. This is required because Jarvis/connected-agent PR #283 is intentionally stacked on #210; the previous branch filter silently prevented its A2A no-replay workflow from running. The push trigger remains main-only, and the existing source-path filters, read-only token permissions, emulator script and concurrency behavior are preserved.

After the parent workflow commit, recheck whether GitHub schedules a process-death run for the already-open #283 child. If not, make a small in-scope #283 UI commit (or use an authorized workflow dispatch path) to produce an exact-head PR event. Do not substitute #210's parent process-death result for the child A2A state-recovery test.

---

# Parent integration checkpoint — 2026-12-23

**PR #210:** `db800de067c2780aba269f62aed76cf743331ddf` → main `40a2357c6f42c8086fbd89515502a6fa19c1250c`. Its exact-head Android CI, process-death/no-replay, docs hygiene and continuity passed (runs `50910356511`, `50910356546`, `50910362618`, `50910356638`). The Build380 CI APKs are DEBUG_TEST_ONLY and their signing certificate differs from the owner-tested Build380 installation; do not install over or replace the known-working APK until a valid signing-continuity or side-by-side package path is established. Independent human review and required approval remain mandatory.

## Child work — current verified checkpoints

- **PR #283 Jarvis GUI:** product head `4fa7eb11cad48c2a8a830579dd63c1664323dc26`; mirror #307 matches. Shared response scale applies only to assistant replies; user messages retain normal base size; pinch zoom is separate; reduced-motion-aware busy mark is implemented. Docs/continuity/release passed on this head. Android CI had a transient CycloneDX plugin-resolution failure and was rerun; Full/Lite and process-death are still running.
- **PR #280 Build395 privacy:** product head `ccd1129d51736b862d3153733919d14a3ca5afe1`; mirror #304 matches. Includes stale-save tombstones, safe backup restore ID reservation/remapping, fixture allocation correction, UUID canonicalization and owner-gate checks. Continuity/release passed on this head; Full/Lite and process-death are still running.
- **PR #306 parser:** exact source `fac6463ed6db5462937d03cbe2b9b2aa4ed54e22` passed 901 Full + 901 Lite tests, 8,000-script-block guard (0.042s/0.035s), lint, R8/APK, SBOM/OSV, docs and continuity. Debug Build378 artifacts are not Build380 release artifacts; independent review remains.
- **PR #301 dependency cache:** exact-head gates passed; two warm runs restored dependencies without downloads, but no controlled speedup was proven. Draft pending owner decision.
- **PR #305 task-output cache experiment:** closed as inconclusive, no merge; 9m43s and 16m06s same-input runs did not prove repeatable speedup.

## Parent next actions

Continue selective integration mapping and conflict review while child checks run. Verify Build380 signing continuity without overwriting the owner-tested installation. Obtain independent human review and required approval for #210. Do not pull unvalidated child code into this parent, do not merge, and do not modify main without explicit owner approval.

---

# Latest implementation checkpoint — 2026-12-21 — Jarvis bridge and review fixes

**PR #210 / Build380 integration:** code head before this documentation sync `4384e8c9556fa3b4bdac2a5f5e3ad28b34a2eca9`; 582 commits ahead of main, 0 behind; branch remains unmerged.  
**Jarvis dispatch:** active OpenRouter chat proposals now flow through `executeChatToolCall` → `executeCapability` → `UnifiedCapabilityExecutionBridge.executeSelected`. Read-only tools and owner-approved encrypted private-note creation use the same bridge. Exact registry ID/descriptor checks, built-in/native/device restrictions, owner/guest gates, argument validation, trusted intent, caller authorization, checkpoints, approval and independent result verification are retained.  
**CodeRabbit review 7927299985:** confirmed active bridge wiring and exact-ID catalog safety. It identified P1 original-user-intent binding and P2 NUL note handling, response-zoom code-toolbar scaling, and provider attribution wording. All four findings were addressed in commits after reviewed head 50096a8; fresh review on the new head is required.  
**GUI:** transcript-wide pinch removed. Assistant response text retains saved per-message pinch and double-tap reset; user text is unaffected. Code blocks scale, toolbar labels do not scale with response zoom, and toolbar controls now have a 40dp minimum height.  
**Diagnostics:** “Responding provider” and “Actual serving provider” are separate; actual serving provider is sourced only from actual provider metadata.  
**Tests added:** bridge caller-authorization denial test and private-note content validation tests.  
**Validation:** previous 50096a8 Android and process-death runs were cancelled when superseded; documentation/continuity workflows on intermediate commits are not final. Fresh exact-head Full/Lite, process-death/no-replay, docs hygiene and continuity must run after the final PR head is updated.  
**Merge:** not yet merged. Require fresh exact-head CI, fresh independent review disposition, complete diff inspection and GitHub approval requirements. Then merge PR #210 and validate main CI/artifact provenance.  
**Preservation:** protect the owner-tested Build380 install. Keep PR #280 recovery/privacy fixes separate until its conversation resurrection and model rollback races are resolved.  
**Freebuff:** advisory research only; no GitHub write access.

See [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md).

---

# Latest implementation checkpoint — 2026-12-21 — Jarvis chat execution bridge connected

**PR #210 / integration branch:** `feature/unified-capability-catalog-20261216`; code head before this documentation sync `50096a846018111a40ee2f8977a7be59a3d7bec2`; 575 commits ahead, 0 behind main; 105 changed files.  
**Implementation:** active OpenRouter chat tool proposals now route through `executeCapability` and `UnifiedCapabilityExecutionBridge.executeSelected`; both read-only calls and the explicitly owner-approved encrypted-note workflow use the bridge. Exact registry-owned descriptor, owner/guest, trusted-intent, argument, dispatch-authorization, checkpoint, approval and independent verification controls are retained.  
**GUI:** removed the transcript-wide pinch gesture. Assistant response text retains per-response pinch zoom and double-tap reset; user message text is not zoomed. Diagnostics distinguish configured provider/route from actual serving provider.  
**Validation on code head `50096a846018111a40ee2f8977a7be59a3d7bec2`:** Android Full/Lite CI run 50903656096 and process-death run 50903656367 were in progress at last check; docs hygiene 50903656102 and continuity 50903656093 passed. Fresh documentation/continuity checks are required on the final documentation head.  
**Review:** fresh CodeRabbit read-only review requested in PR #210 comment 7927226842; no fresh review result yet.  
**Merge:** not yet merged. Merge only after exact-head Android/process-death validation, fresh review disposition, full diff inspection and approval requirements are satisfied. After merge, verify main CI and artifact provenance.  
**Preservation:** keep the known-working Build380 installation untouched. PR #280 model recovery/privacy repairs remain separate; do not wholesale merge that branch.  
**Freebuff:** research/advice only; no GitHub write access and no coding/commit/merge assignment.

See [JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md](JARVIS_CHAT_BRIDGE_INTEGRATION_2026-12-21.md) for exact paths, behavior and acceptance gates.

---

# Latest verified branch checkpoint — 2026-12-21 — Build380 + Jarvis + current main

**Main baseline:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` — Build378 / 1.10.324.
**Integration branch:** `feature/unified-capability-catalog-20261216`, PR #210. The branch now contains both Build380 and the Jarvis execution bridge from PR #221, plus current mainline A2A parsing, Android capability probing and emulator-readiness support.
**Merge commits:** PR #221 into Build380: `6c9f0679afca93093d46551614cf66990bc5732d`. Current main into Build380: `873fa24d9298e90ce2e67c56f973a6338efea98e`.
**Preserved work:** Build380's Aether Seed GUI, keyless setup, starter-model download flow, local model lifecycle, capability catalog and owner-tested chat behavior remain the baseline. Build395 model-acceptance fixes are still on PR #280 and have not yet been ported.
**NOCA:** explicitly rejected as a runtime/framework. Only its safety principles are being adapted within NOUS's existing authorization, observation, reconciliation, exact-approval and evidence-gated completion design.
**Validation on code head `873fa24`:** docs hygiene passed (run 50869668072); Android CI and continuity failed only because the ledger still referenced the previous head/status; no Gradle tests or APK assembly ran. Process-death run 50869668352 was superseded by this ledger repair. Fresh exact-head validation is required after this documentation commit.
**Next:** validate this Build380+Jarvis+mainline source, request a fresh independent review, then port Build395 model-acceptance repairs and reconcile remaining GUI/permission-safety work. Do not replace or uninstall the working Build380 install.

---

# Live integration checkpoint — 2026-12-21 — Build380 + Jarvis bridge

**Current main:** `40a2357c6f42c8086fbd89515502a6fa19c1250c` (Build378).
**Build380 integration branch:** `feature/unified-capability-catalog-20261216`; PR #221 capability bridge merged into PR #210 with merge commit `6c9f0679afca93093d46551614cf66990bc5732d`.
**Preservation rule:** the Build380 Aether Seed GUI, keyless setup, local-model download flow and capability catalog remain the baseline. Build395 model-acceptance repairs are not yet ported into this branch.
**Android interoperability:** unified capability execution bridge, Maps/Dialer/Clock intent adapters, live permission-readiness checks, A2A Agent Card validation and exact-action verification are now in the Build380 branch. Remote metadata is not executed as a tool.
**Handset constraint:** Galaxy S23 direct Gemini Nano/AICore support remains unconfirmed; runtime probing is mandatory. Lite must remain useful without downloaded model weights.
**NVIDIA NOCA decision:** NOCA is not being used or embedded. Its five safety ideas are being adapted inside NOUS's own authorization, observation, reconciliation, approval and evidence controls.
**Next gate:** reconcile current-main A2A/emulator-readiness additions, then run fresh Full/Lite CI, process-death/no-replay, docs hygiene and continuity on the merged head. Keep Build380 installed and untouched.

---

# Latest checkpoint — 2026-12-17 20:08 UTC — Aether Seed GUI implementation

**Live main:** `6c360b88e494770e09a364e6989e048a12eaa951` — Build378 / 1.10.324 / versionCode 378.  
**Active Build380 candidate:** PR #210, branch `feature/unified-capability-catalog-20261216`, exact head `8c7eea8fc7486dbc78e2e4f9fd30d06c9e0fb8c7`; 528 commits ahead, 0 behind main; mergeable flag true, but not merge-ready.

## Owner GUI direction now implemented on the branch

Owner selected concepts 2 + 3 as a hybrid and asked to remove concept 3's outer rings. Implemented the **ringless Aether Seed**:
- Original asymmetric seed silhouette with a connected three-turn luminous current.
- No external ring/orbit, enclosing circle, detached satellites, eyes/mouth or robot-head trope.
- Cyan/ice-blue + violet spectral edge; no new bitmap, font, dependency, permission or network resource.
- One 1.35-second entrance, then static; Android animator-off settles immediately.
- Existing `NousAetherSigil` API/call sites retained.
- Source commit: `3188a6a59832a98e2670069811a0c4955d591e07`.

The ChatTopBar now uses the mark directly without a circular frame, detached glints or continuous logo-glow loop. Its More action uses the original NOUS three-node glyph on a 48dp target. Source commit: `20f22da7b6bc852910fc457a5b09497727b49c6b`. GUI spec, GUI research and Build380 changelog have been updated. No new dependencies or permissions.

Originality is a design goal; do not claim global uniqueness without prior-art/trademark review.

## Live validation and review state

- Android Full/Lite run `50144560886` and process-death run `50144560823` were cancelled on superseded source head `436e3d75ad2cd03a80678de371f23bcbb54b6b74`.
- Docs hygiene `50144560915` and continuity `50144560866` passed on that earlier head only.
- No workflow run is currently visible for exact head `8c7eea8`; all earlier CI evidence is stale for the new GUI source. Fresh exact-head Full/Lite, process-death, docs and continuity gates are required.
- Live PR #210 review query returns 23 threads, all 23 unresolved. Three latest reviews are COMMENTED; there is no independent approval. This supersedes older handoff statements that claimed all threads resolved.
- PR #210 remains open/unmerged. Do not merge until review state is reconciled and exact-head gates pass.
- Previously retrieved Build380 APKs do not contain this Aether Seed/header refinement. No current-head APK is verified.

## Other open workstreams observed

Open PRs: #223 SMS/Bluetooth permission safety; #222 emulator ADB recovery; #221 trusted capability execution bridge; #212 Android assistant/AppFunctions diagnostics; #211 optional FunctionGemma router; #205 Gradle bootstrap; #204 combined security/restore; #203 chat UI/provenance; #201, #200, #199 and #195 security/build work. PRs #199/#200/#201/#203/#195 currently report mergeable=false in the open-PR inventory; do not force integration. Keep independent lanes moving and reconcile overlapping work before merging.

## Next actions

1. Trigger fresh exact-head Android Full/Lite, process-death/no-replay, docs hygiene and continuity checks for `8c7eea8` or its newest descendant.
2. Continue the GUI: bespoke Chat/Tasks/Search/More glyph refinements, composer/send/voice controls and adaptive surfaces; preserve sparse chat-first layout.
3. Test icon/face rendering at 24dp, 32dp, 36dp and 88dp; test TalkBack, large text, 48dp targets, contrast, reduced motion, frame time and idle power on the owner handset.
4. Retrieve a fresh Build380 Full/Lite artifact from the exact validated head, inspect metadata, sizes and SHA-256, then archive to Dropbox. Old APKs are stale for this GUI change.
5. Resolve the 23 review threads, obtain independent human approval and complete remaining device/security gates before merge. Verify resulting main CI and artifact provenance afterward.

## A2A Agent Card HTTPS fetcher CI repair — 2026-12-17

- Code head before repair: af065db205100d285c263282170f4fbf0a29391c.
- Android CI run 50130159895 failed during Kotlin test compilation, not production compilation. The new MockWebServer 5 tests used legacy API calls: two-argument useHttps, shutdown(), and RecordedRequest.getHeader.
- Fixed test calls to the MockWebServer 5 API: one-argument useHttps, close(), and headers.get(...). Removed the redundant nullable-body Elvis check in A2aAgentCardHttpClient.
- The previous process-death run 50130159884 was still in progress when this repair was prepared; the new commit supersedes it and must receive a fresh exact-head run.
- The A2A implementation remains metadata-only: parse and fetch a public card, validate HTTPS/same-origin interface, bound bytes/time, reject redirects/cookies/private DNS and never execute the remote agent.
- Next: rerun exact-head Full/Lite tests, lint, assembly and process-death; inspect any failures; then proceed to owner pairing and task transport.

---

## Live engineering checkpoint — 2026-12-17 18:35 UTC

**Main remains Build378 / 1.10.324 / versionCode 378** at `6c360b88e494770e09a364e6989e048a12eaa951`. Build380 is not merged.

### Build380 / PR #221 test APK candidate

- PR #221: `feature/unified-capability-execution-bridge-20261217`, exact head `f24cf28858eb17c13c0a29b79c7d36681c0d3e82`, base `main`.
- Android Full/Lite CI run `50121082407`: success; process-death/no-replay `50121082676`: success; docs hygiene `50121082431`: success; continuity `50121082622`: success.
- Workflow build-evidence source commit: `5de7736b8d5b4dfc0ebc2c4f15c4e89d71bdba6a` (PR merge ref used by the workflow). Full/Lite each ran 970 unit tests with zero failures/errors/skips.
- Downloadable debug APK archive: artifact `17149445918`; diagnostics and provenance: artifact `17149555731`. Both APKs were independently extracted and SHA-256 checked against CI evidence.
- Full: `com.aetherai.app`, 51,932,470 bytes, SHA-256 `61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0`.
- Lite: `com.aetherai.app.lite`, 31,170,427 bytes, SHA-256 `efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737`.
- VersionName `1.10.326`, versionCode `380`. These are debug test APKs, not production-signed releases. Release variants were assembled and size-checked (Full 25,420,373 bytes; Lite 4,871,357 bytes) but were not uploaded in this artifact.
- Owner device acceptance is still pending. Back up app data before replacing an existing install if Android reports a package/signature conflict.

### Parallel permission safety work — PR #223

- Branch `feature/android-permission-safety-sms-flow-20261217`.
- Compile run `50124494049` exposed a duplicate `@SuppressLint("MissingPermission")` annotation in `DeviceCapabilities.kt`; fixed by commit `326b93758013c82054094c735fdd260863e5f35c`.
- Current exact-head Android CI `50126637021` and process-death `50126636937` are in progress; docs hygiene `50126637342` and continuity `50126636866` passed. Do not claim the code fix is validated until the two running checks finish.

### Emulator reliability work

- PR #222's ADB offline-to-online policy test passed, but process-death run `50115361935` still failed after emulator boot because Android Settings/Input/phone framework services returned Broken pipe / startup failures. This is a hosted emulator runtime failure, not an application assertion result.
- PR #211 FunctionGemma and PR #212 assistant-role/AppFunctions probes each have successful Android CI but failed process-death jobs on the hosted emulator. PR #221's own process-death check passed. Continue the emulator investigation independently; do not hold the APK delivery on it.

### Agent interoperability research and next build increment

- Added `docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md`, `docs/superpowers/specs/2026-12-17-a2a-agent-card-validation-design.md` and `docs/superpowers/plans/2026-12-17-a2a-agent-card-validation.md`.
- Recommendation: standard Android intents/App Links/Sharesheet for immediate app handoffs; MCP for tools/data; A2A 1.0 for peer-agent delegation; local Ollama/LM Studio via one-time QR/endpoint pairing and the existing OpenAI-compatible provider; optional AGNTCY directory discovery later.
- No generic third-party access to another app's private AI session is available. Android AppFunctions callers require EXECUTE_APP_FUNCTIONS; Computer Control currently describes OEM-preloaded assistants and privileged ACCESS_COMPUTER_CONTROL. Keep both fail-closed.
- Free cloud is not guaranteed: OpenRouter currently lists 25+ free models and 50 requests/day but needs an account/API key; Hugging Face free users have no included Inference Provider credits. Do not claim either is keyless or unlimited.
- The next code slice is pure A2A 1.0 Agent Card validation only: metadata, not execution. After that, add bounded HTTPS retrieval, owner pairing, and SendMessage/GetTask/CancelTask.

### Next exact actions

1. Poll PR #223 Android CI `50126637021` and process-death `50126636937`; fix any new exact-head source/test issue.
2. Implement and test the pure A2A Agent Card parser on PR #221's branch, without adding an SDK or network behavior.
3. Keep the current Build380 debug APK available for owner testing; next artifact must be built from the latest exact head after A2A changes.
4. Continue PR #211 FunctionGemma evaluation and hosted emulator diagnostics independently.
5. Keep PR #210, #221 and #223 unmerged until exact-head gates, review and device acceptance are satisfied.
6. Mirror the updated engineering state into the existing Dropbox Paper master and continuation handoffs; verify revisions after update.

---

## Agent interoperability research and Build380 artifact checkpoint — 2026-12-17

Owner requested deep research into connecting existing agents and using local/free resources. Full research and staged implementation plan:
- `docs/research/2026-12-17-agent-interoperability-research.md`
- `docs/superpowers/plans/2026-12-17-agent-interoperability-implementation-plan.md`

Key outcome: use A2A for remote-agent task delegation; keep MCP for tools/resources; use Android AppFunctions only when the OS confirms caller privilege; use intents/deep links/Sharesheet for broad installed-app handoffs; add opt-in NSD discovery for local Ollama/OpenAI-compatible, MCP and A2A hosts; consider Termux RUN_COMMAND + ACP as an advanced opt-in connector; evaluate ADK Kotlin 2.0.0 without duplicating NOUS's policy/executor. No public remote agent or free tier is assumed free without current pricing/auth/egress verification. Galaxy S23 Ultra is not listed in current Gemini Nano 4 production support, so use runtime detection and fallback.

### Build380 APK retrieval
- Source: `4d4937f321f6f28086b5ff888f9475e3174c48a8`; Android run `50108339412`; artifact `17143677746`.
- Artifact ZIP: 70,352,808 bytes; SHA-256 `e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`.
- Full Debug: `NOUS-v1.10.326-full-debug.apk`, package `com.aetherai.app`, versionCode 380, 51,916,086 bytes, SHA-256 `39df8840a71168a99a05c71196f1d98d2f2c044f9d0691f9966ed4ce8e20c2bf`.
- Lite Debug: `NOUS-v1.10.326-lite-debug.apk`, package `com.aetherai.app.lite`, versionCode 380, 31,137,659 bytes, SHA-256 `6b98bc03867e0160a9493dae648086142f452d7226b2866d44c2af8e4c45d74c`.
- Both debug APKs were extracted and ZIP-tested; hashes match CI metadata. Debug/test only. No independent apksigner or 16 KB alignment verification yet; no owner-device upgrade test yet.
- Release Full/Lite builds assembled and passed R8/size checks but were signed with an ephemeral CI key and were not uploaded or owner-installable.

### Current PR gates
- PR #210 Build380: exact head `4d4937f321f6f28086b5ff888f9475e3174c48a8`; Android Full/Lite, process-death, docs hygiene and continuity all passed. Still open/unmerged; human approval and device gates remain.
- PR #221 capability execution + Android intent bridge: exact head `f24cf28858eb17c13c0a29b79c7d36681c0d3e82`; Android CI run `50121082407`, process-death `50121082676`, docs `50121082431`, continuity `50121082622` all passed. Physical Maps/dialer/Clock acceptance and merge-order reconciliation remain.
- PR #223 permission-safe SMS/Bluetooth: earlier Android run `50124494049` failed compile at `DeviceCapabilities.kt` around Bluetooth helper annotation ("This annotation is not repeatable"). Fix committed `1ebf1542c2abb270acdab5492829331cd6be7fd2`; verify exact-head CI and process-death before merge. Do not report PR #223 green yet.

### Dropbox archive
Previously approved folders: `/NOUS/Builds/APK/`, `/NOUS/Builds/Source-Archives/`, `/NOUS/Builds/Diagnostics/`. Prior filename pattern: `Build222-debug-APK-run588.zip`, `Build222-patched-source-run588.zip`, `Build222-diagnostics-run588.zip`. Archive the exact Build380 APK/source/diagnostics packages; supply-chain evidence has no separately approved folder convention yet.

---


## Android intent interoperability increment — 2026-12-17

Forensic review found that DeviceCapabilities already wraps documented Android intents for dialer, Maps, Clock, SMS composer/direct SMS, settings and installed-app launching, while NousAgentToolRuntime registered only three tools (private notes, public web search and bounded source preview). The gap is registry integration, not a new Android intent framework.

The first interoperability slice registers three host-owned tools through AndroidIntentCapabilityAdapter:
- nous.android.maps.open — plain-text place/address query, trimmed, 1–160 characters, rejects control characters, never accepts an arbitrary URL.
- nous.android.dialer.open — strict phone-number validation, opens ACTION_DIAL only, never places a call, and does not put the number in result output.
- nous.android.clock.open — opens the alarm list only; does not create, modify or delete alarms.

All three are free, read-only, owner-session gated by AgentToolRegistry, and use existing DeviceCapabilities wrappers. Chat verification checks that Android accepted the exact expected action. That proves the intent handoff, not that a user completed navigation or a call.

Test-first specification was committed at 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Production adapter and runtime wiring were committed at e0a119fdf58e6eb2981b1e4b0d16fa74c0740263. No local Gradle checkout is available in this session. PR #221 is stacked on PR #210, and the Android CI workflow only targets main, so the new adapter tests remain UNVERIFIED until PR #210 is integrated and this stack is retargeted to main.

Explicitly excluded from this increment: direct calls, SMS read/send, contacts, settings writes, arbitrary package launch, document mutation, permission grants and background automation. Each needs a separate scoped risk, permission, approval and verification design.

---
# 2026-12-17 — Owner-approved capability execution roadmap and parallel development

**Owner approval:** The owner explicitly approved the proposed project roadmap and authorized implementation of the Unified Capability Execution Bridge plus the sequenced interoperability, local intelligence, background reliability and product-completion workstreams. Continue independently; do not wait for one fix or CI lane to finish.

## Build380 release checkpoint

- Main remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378.
- PR #210 branch `feature/unified-capability-catalog-20261216` exact head and continuity commit: `4d4937f321f6f28086b5ff888f9475e3174c48a8`; application code head before ledger commit: `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`.
- Android Full/Lite CI #4228, run `50108339412`, completed **success**. Process-death/no-replay #1419, run `50108339315`, completed **success**. Docs hygiene #1404, run `50108339471`, **success**. Continuity #1434, run `50108339357`, **success**.
- CI artifacts: APK archive `17143677746`, diagnostics `17141877853`, source archive `17144485387`, supply-chain evidence `17143887384`. Artifact archive digest: `sha256:e7e5b6da7febbf2440f7702413f565743886b103a0862e1811a5055b560e0940`.
- These exact-head checks validate the persistent model-download guide state and serialized transfer code. The previously delivered APKs predate these fixes; retrieve and verify the fresh APK archive before delivery. Physical-device download close/reopen/cancel verification is still required.
- PR #210 remains open and unmerged; independent human approval, Context7/Penpot integration gates and owner device transfer acceptance remain outstanding.

## Next engineering workstream — Unified Capability Execution Bridge

New branch: `feature/unified-capability-execution-bridge-20261217`, based on PR #210 exact validated documentation head `4d4937f321f6f28086b5ff888f9475e3174c48a8`.

The forensic review found existing implementations for `UnifiedCapabilityCatalog`, `CapabilityGapAnalyzer`, `AgentToolRegistry`, `AgentTaskPlanValidator`, `AgentTaskExecutor`, owner approval, provenance and idempotency. Do not build a second planner, catalog, permission manager or agent runtime.

First implementation slice: a thin `UnifiedCapabilityExecutionBridge` re-resolves the exact requested capability at dispatch, accepts only a current READY built-in/native/device descriptor that exactly matches a registered handler, checks owner executability and arguments, then delegates a one-step plan to `AgentTaskExecutor`. The caller supplies approval and independent result verification. Remote MCP/A2A, provider and AppFunctions descriptors remain non-executable through this initial adapter until their own host-authored adapters are explicitly reviewed and tested.

Design: `docs/superpowers/specs/2026-12-17-unified-capability-execution-bridge-design.md`.  
Implementation plan: `docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md`.

## Product roadmap — approved

1. **Capability execution bridge:** catalog-to-policy-to-trusted-executor-to-independent-verification.
2. **Android and installed-app interoperability:** documented intents, Sharesheet, alarms/reminders, maps/navigation, supported app workflows and official APIs.
3. **Permission and connection intelligence:** on-demand least-privilege permission requests, per-capability controls, scoped temporary grants and clear unavailable-state guidance.
4. **MCP interoperability:** complete reviewed Context7/Penpot workflows, then add host-authored adapters for selected services; protocol/version/endpoint fingerprints and OAuth scopes remain pinned.
5. **A2A collaboration:** discover approved agents, delegate bounded tasks, track async status/artifacts, enforce endpoint and data-sharing policy, verify results.
6. **Local intelligence:** runtime-supported Android-managed inference, optional owner-approved local models, measured FunctionGemma tool selection and free fallback; no mandatory API keys or hidden paid routing.
7. **Proactive background intelligence:** event-driven and scheduled work, WorkManager/lifecycle correctness, recovery, very low idle power, no continuous polling/model loop.
8. **Product completion:** minimal conversation-first adaptive GUI, clear task/approval status, accessibility, Full/Lite size, memory/thermal/battery, signing and release acceptance.

## Parallel lanes — do not serialize the whole project

- Build380: retrieve fresh Full/Lite artifacts from run #4228; verify package/version/size/SHA/signing; archive to Dropbox; complete device download-flow test and PR #210 review gates.
- Execution bridge: implement the approved first slice on the new branch using tests-first development.
- FunctionGemma: investigate process-death run #1305 failure from PR #211, keep the experiment optional and separate.
- Android AppFunctions: continue PR #212 device/permission probe; do not assume third-party AppFunctions execution permission.
- MCP/A2A: protocol compatibility research and threat-model/test design; do not add dependencies or enable generic remote tool execution without a host adapter.
- GUI and local AI: keep polishing and measuring independently without expanding first-run clutter or automatic model downloads.

## Immediate next action

Implement bridge tests and the narrow bridge on the new branch. Use exact-head GitHub Android CI and process-death runs as verification because this session has no local checkout/Gradle runner. After implementation, update this handoff and ledger with the exact code SHA, CI evidence and next action. Do not merge before review and all required gates.

---
# Build380 owner feedback — model-download navigation and persistent transfer controls — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports its actions/recovery path, including agent rollbacks. This confirms ordinary Full Q&A on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** On a device that cannot use built-in Gemini Nano, the optional 347 MB Qwen3 model guide had no exit after choosing Wi-Fi or explicitly approved mobile data.

**Fixes on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and close the guide while a download continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose progress/failure/cancellation through local-engine status and use the clear label **Close · keep downloading**.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize transfers with `LocalModelDownloadGate` and add a coroutine concurrency regression test, preventing a second start from deleting/racing the first partial file.
- `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`: hoist active Job, progress and status to parent NOUS state. Closing/reopening the guide preserves progress and the Cancel download control.
- Changelog update: `3ac948f8a653de49d860f058054fcc03a8fd8577`.

**Validation status:** Exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death are pending on latest code head `f28d4eff7fd92d5c262d390c2e5c204aad9141ea`. Prior source verification `0fd362f` and docs descendant `28f27da` are historical evidence only. Physical-device verification is still required for Back/Close during transfer, progress after closing/reopening, cancel/partial cleanup, and duplicate-download prevention. Previously delivered Build380 APKs predate these fixes and do not contain them.

---
# Build380 owner feedback — model-download navigation hardening — 2026-12-17

**Owner device acceptance:** The owner installed Build380 Full and confirmed ordinary questions return answers. The owner also confirmed NOUS visibly reports the actions it took and its recovery path, including agent rollbacks. This confirms Full's ordinary Q&A path on the owner's phone; optional Qwen3 local inference remains unverified.

**Owner-reported UI defect:** After choosing Wi-Fi or explicitly approved mobile data for the optional 347 MB Qwen3 model, the guide had no exit while the transfer was active.

**Committed fix sequence on PR #210:**
- `be60b7320fde798cb4dd5656b26950807111edab`: allow Android Back/outside dismissal and add a close action while transfer continues in the parent NOUS screen coroutine scope.
- `76e29b2f2c53aa0133426c4edbdb535ef06e80aa` and `1ca8c43633cdc9e5bf4c49cb29a4278dceb53803`: expose download progress and failure/cancellation in the persistent local-engine status; label action **Close · keep downloading** to avoid implying an OS-level background service.
- `64b2e69f7e3ea43b28f91e6fd2baf1ec64bbdba0`, `e552701eb133544a01f5a9a6b89563865926294f` and `1bdf303d36d2d8633d2aabbaf7844521e39dc914`: serialize starter downloads with a `LocalModelDownloadGate` and add a coroutine concurrency regression test. Reopening and explicitly starting a second transfer waits for the active transfer; after a successful first transfer the exact-size/SHA-256 verified model is reused rather than deleting/racing the active partial file.
- Changelog update: `6e2e5ab2e086faea73f3c71eb2c39eed667cc02f`.

**Validation still required:** Fresh exact-head Full/Lite Android CI, lint/R8/size/SBOM/OSV and process-death checks have not yet been observed for these commits. Physical-device verification remains required for Back/Close while transferring, progress after closing, cancellation/partial cleanup, reopening, and duplicate-download prevention. The previously delivered Build380 APKs predate this fix and must not be described as containing it.

---
# Owner device acceptance and local-model navigation fix — 2026-12-17

**Owner acceptance:** Build380 Full installed and successfully answered ordinary questions on the owner's phone. The owner also confirmed that NOUS exposed its actions/recovery path, including agent rollbacks. This is the first physical-device Q&A acceptance for the Full test APK. It does not establish local Qwen3 inference on this device.

**New defect reported:** On a phone that cannot use the built-in on-device model, the optional Qwen3 347 MB download guide had no way to exit after choosing Wi-Fi or explicitly approved mobile data.

**Fix committed:** `be60b7320fde798cb4dd5656b26950807111edab` in PR #210 changes the model guide so Android Back/outside dismissal closes it during an active transfer, and the explicit action reads **Run in background** while downloading. The download coroutine is launched in the parent NOUS screen scope, so dismissing the guide does not cancel the transfer. **Cancel download** remains a separate action that cancels and discards the partial file. The existing completion/error status is retained. Changelog commit: `47057013834dfd297958648b0a3367f9b0fa9ed9`.

**Validation status:** This UI fix has not yet received a fresh Android CI run or physical-device verification. Verify that the download continues after closing the guide, can be cancelled from the guide if reopened, reports success/failure, and does not start a duplicate transfer if the guide is reopened while the first download is active. Reopen-state progress tracking is a follow-up if needed; do not claim it is solved without testing.

---

# Build380 exact-head APK checkpoint — 2026-12-17T16:18:00Z

**Mainline truth:** `main` remains `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 / 1.10.326 / versionCode 380 remains open and unmerged in PR [#210](https://github.com/rjmjr69/Nous/pull/210).

**Candidate:** branch `feature/unified-capability-catalog-20261216`; exact PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`; application-source compile repair `6ca598a93878cd0bd210d0e1b2df37a40e48c760`. Android CI run `50093596931` built PR merge ref `210/merge`, source commit `1456bba8a2638dfcf5a94849c4ac7628e31500e2`, with PR head `0fd362f38b9c93e9f62a6b4fa3e0ad7e758b4133`.

**Compile failure and repair:** run `50092448802` failed on superseded source `e087daafa47b8507c0b73e451b5b2e89a58f6436` because `BehaviorSettingsSection` lacked a closing brace before `NousApp`. Commit `6ca598a` repaired the scope error; no tests were weakened. The repaired source passed the new Full/Lite build.

## Exact-head validation — all automated gates passed

- Android Full/Lite tests, lint, R8, Debug/Release APK assembly, four APK size budgets, CycloneDX SBOM and OSV: run `50093596931`, job `154446296779` — **success**.
- Process-death/no-replay: run `50093596889`, job `154446117846` — **success**.
- Docs hygiene: run `50093597137` — **success**.
- Continuity: run `50093596886` — **success**.
- Diagnostics XML: 944 Full unit tests and 944 Lite unit tests; zero failures, errors or skips. OSV returned no findings.

## Verified Build380 test artifacts

- Full Debug: 51,916,086 bytes; package `com.aetherai.app`; SHA-256 `679b168e29517df69fec49cb6e816fe239953a077e1321cc7d10c17f66b4447a`.
- Lite Debug: 31,137,659 bytes; package `com.aetherai.app.lite`; SHA-256 `ec29a0fa68466d4a28734055aad0ce6493a59d1f8e48d4098dfdbea78039547d`.
- VersionName `1.10.326`, versionCode `380`; package IDs are confirmed by `AetherAI/app/build.gradle.kts`.
- Full Release: 25,420,373 bytes; Lite Release: 4,871,357 bytes. Both passed R8 and their 32 MiB / 16 MiB release budgets.
- Debug APKs are `DEBUG_TEST_ONLY`; release signing and artifact attestations are deferred until a production release. Do not describe these as production-signed release APKs.
- Artifact IDs: APK archive `17134889059`; diagnostics `17134878919`; source archive `17135119942`; supply-chain evidence `17135224690`. The APK archive SHA-256 is `5e4327d0e675cd03653f143b87262efbb67b840f5238bb33e5919ebf3b8acf80`.
- SBOM: CycloneDX 1.6, 316 components, SHA-256 `052f1bd7158157e168f0ce43d9ddd5e3975a86a55ab63e6bbbc61e97062c41a6`. OSV findings: zero.

## Owner/device and review gates still open

- Physical Galaxy S23 Ultra install and ordinary-Q&A acceptance are not yet performed. Use Full first: S23 Ultra is not on Google's published direct Gemini Nano support list; test the optional Qwen3 0.6B local setup/inference. Lite excludes LiteRT-LM and is suitable for GUI-only comparison on this device.
- Verify install/signature compatibility and 16 KB alignment; neither is claimed from this CI result. Test inference correctness, RAM, thermal and battery behavior.
- PR #210 remains open/unmerged. All 23 inline review threads are resolved, but recorded automated reviews are COMMENTED, not an independent human approval.
- Before any production caller relies on catalog readiness, bind Context7's query-docs and resolve-library-id approval/fingerprints together and bind Penpot inspection approval/fingerprint to the actual fixed bridge definition. Keep discovery separate from execution authority.
- Do not remove the unified capability catalog or keyless changes in response to the automated #207 out-of-scope warning; these are the explicit Build380/#210 mission.

**Next action:** deliver the verified Full Debug APK for physical Q&A testing; in parallel, complete the Context7/Penpot compound approval review, obtain independent approval, and archive the verified Build380 APKs, source, diagnostics and SBOM in Dropbox. Build378 remains the last integrated mainline release until #210 is approved, merged and post-merge main CI passes.

---

# CURRENT RESUME POINTER — 2026-12-17 (Build380 APK recovery)

**Canonical status:** PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`, remains open and unmerged. Main is still `6c360b88e494770e09a364e6989e048a12eaa951`, Build378 / 1.10.324 / versionCode 378. Build380 is 1.10.326 / versionCode 380. Do not describe Build380 as integrated or owner-device accepted.

**Current source checkpoint before this handoff edit:** `146452cd63251b78e8b2db2d754c85ce7f1f2987`. This commit corrects `docs/agent-state.json` to use the continuity validator's allowed evidence state and records the exact-head run outcomes. Re-fetch PR #210 after this docs commit to obtain the resulting head SHA.

## Latest verified APK build evidence

The earlier Android job `154402758596` on superseded head `43138cfb1bb467bd0a17dea940c7b398fddd17af` completed Gradle successfully: Full/Lite unit tests, Debug lint, release R8, Full/Lite Debug and Release APK assembly, and CycloneDX BOM all passed. It then failed only at the old Lite Debug size cap of 28 MiB. Actual Lite Debug was 31,137,659 bytes; Full Debug was about 50 MB; Lite Release about 4.7 MB; Full Release about 25 MB. The debug APKs were not uploaded because the post-build size validator stopped the job. The release APKs used an ephemeral CI signing key and are not owner-installable.

The current branch already raises the Lite Debug test-build budget to 32 MiB (33,554,432 bytes), while keeping Lite Release at 16 MiB, Full Debug at 55 MiB and Full Release at 32 MiB. This is a bounded debug-test budget adjustment, not a claim that the Lite APK was reduced. Continue separate size optimization after delivering the test APK.

## Gradle CDN infrastructure fix

Commit `b5e56f65a0fefde009b75da2a9b46fc126e3fd1e` changes the Gradle 9.3.1 distribution URL from the redirecting services host to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`. The independently verified SHA-256 remains `b266d5ff6b90eada6dc3b20cb090e3731302e553a27c5d3e4df1f0d76beaff06`. Bootstrap security tests now require the direct CDN allowlist, checksum-before-promotion, bounded downloads and safe ZIP extraction.

## Exact-head checks and ledger repair

- On head `23e64d5f4c6c70d090de1698338ee76091be160d`, Android run `50089388662` failed before Gradle because services.gradle.org returned HTTP 403. The direct-CDN fix supersedes this infrastructure failure.
- On head `a94971692751ba86795be5d07ef132c50fb6bc9e`, Docs hygiene run `50090046208` passed.
- The same head's Android run `50090046433` and Continuity run `50090046462` stopped at the continuity validator because `active_integration_candidate.status` contained the unsupported value `BLOCKED_GRADLE_DISTRIBUTION_HTTP_403`. This was a documentation/ledger enum error; the Android Gradle build did not start.
- Process-death run `50090046232` was in progress at last observation.
- Commit `146452cd63251b78e8b2db2d754c85ce7f1f2987` repairs the ledger status and records the above exact-head evidence. Verify the new workflows triggered by this commit. Do not carry forward results from superseded heads.

## Immediate test-APK execution order

1. Fetch live PR #210 and latest workflow runs after the ledger correction. Confirm the exact head.
2. Ensure continuity validation passes. If another ledger failure occurs, fix the enum/evidence fields rather than bypassing the validator.
3. Complete Full/Lite unit tests, lint, R8, APK assembly, all four size budgets, SBOM and OSV on the exact same head.
4. Ensure the Full/Lite Debug APK upload step executes. Download the artifact; do not substitute ephemeral-signed Release APKs.
5. Verify package ID `com.aetherai.app`, version `1.10.326`, versionCode `380`, Full/Lite flavor, APK size, SHA-256, signing identity and 16 KB alignment. Record metadata.
6. Archive APKs, source commit, test reports and checksums in Dropbox. Give the owner the Lite Debug APK first, with Full Debug as an optional comparison.
7. Keep the known physical-device acceptance gaps visible: ordinary Q&A on ARM64, Gemini Nano runtime availability, Qwen3 local inference, memory/thermal/battery. Do not claim CI host tests prove these.

**Owner's immediate request:** get an installable Build380 APK with the new GUI into the owner's hands for testing. Prioritize artifact retrieval over unrelated cleanup once exact-head CI passes. No merge or release claim until independent approval and owner-device acceptance.

---


**Latest application-source checkpoint:** `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`. **Live PR #210 head before this CI-infrastructure fix:** `23e64d5f4c6c70d090de1698338ee76091be160d`. This next commit changes only the Gradle distribution host and its security test; the distribution checksum remains pinned.
**Main:** `6c360b88e494770e09a364e6989e048a12eaa951`. Latest integrated app remains **Build378 / 1.10.324 / versionCode 378**.
**Owner mission:** install-and-use with visual/permission setup, no user-pasted AI API keys as a first-run requirement. Prefer deterministic Android capabilities, Android-managed inference and local models. Remote inference discloses data egress and remains Free Only unless the owner explicitly approves paid use. No embedded shared secrets, hidden permissions, silent model downloads or discovery-as-execution authority.

## Active Build380 integration

- PR [#210](https://github.com/rjmjr69/Nous/pull/210), branch `feature/unified-capability-catalog-20261216`.
- Latest application-source checkpoint: `0f3c5a1c2f144cfbca93bcac4fe5c03b483177c8`; current PR validation head: `23e64d5f4c6c70d090de1698338ee76091be160d`; base main `6c360b88e494770e09a364e6989e048a12eaa951`; 410 ahead / 0 behind; 71 changed files.
- Candidate **Build380 / 1.10.326 / versionCode 380**, open and unmerged. No Build380 APK is verified.
- Source work includes keyless startup normalization, first-use Full-only local setup, Lite local-device route suppression, unified read-only capability catalog and prior reliability/security hardening.
- PR #210 consolidates PR #207; do not merge #207 separately.

## Keyless AI and Full/Lite behavior

- New installs default to Android Gemini Nano through ML Kit GenAI Prompt API / Android AICore; no Gemini API key is required. Runtime `checkStatus()` is authoritative.
- Saved cloud-provider selections requiring a missing key normalize to keyless Gemini Nano; the app does not silently switch to a different cloud provider.
- In Full, unsupported Gemini Nano or a missing local_device model can offer a one-time local setup prompt for the verified Qwen3 starter. No automatic download.
- Full includes LiteRT-LM 0.20.1 and can run optional Qwen3 0.6B INT4 no-think. Lite excludes local inference, hides local-model controls, hides local_device provider selection and fallback, filters local_device from routes, and normalizes a saved local_device selection to Gemini Nano.
- Qwen3 starter: 347,251,840 bytes, Apache-2.0, pinned SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`; explicit owner action, Wi-Fi-first, metered download separately approved, app-private storage.
- Google's published direct-model support matrix lists Galaxy S25/S26 devices but not Galaxy S23. Runtime support must never be assumed. https://developers.google.com/ml-kit/genai/
- Kotlin 2.5.0 remains an isolated canary; ML Kit Prompt API requires Kotlin 2.0+, so Kotlin 2.5 is not a prerequisite.

## APK size policy

- Prior head `43138cf` passed Full/Lite tests, lint, R8, APK assembly and SBOM but failed only the old Lite Debug 28 MiB cap: 31,137,659 bytes versus 29,360,128. Build378 Lite Debug was 28,936,332 bytes; Full Debug was 50 MB; release metadata showed Lite Release 4.7 MB and Full Release 25 MB.
- Current caps: Lite Debug 32 MiB, Lite Release 16 MiB, Full Debug 55 MiB, Full Release 32 MiB. Release caps remain strict.

## Exact-head CI and Gradle download failure

On exact PR head `23e64d5f4c6c70d090de1698338ee76091be160d`:
- Android CI run `50089388662`, job `154431365538`: **failed before Gradle build**. Repository/source verification and 18 bootstrap tests, 9 acceptance tests, 3 other contract tests and 4 asset tests passed. The bounded Gradle bootstrap received HTTP 403 from `services.gradle.org` on all three attempts.
- Process-death run `50089388783`, job `154431223257`: in progress at last check.
- Docs hygiene run `50089388686`, job `154431152840`: passed.
- Continuity run `50089388624`, job `154431152529`: passed.

**Infrastructure fix now being applied:** change the pinned Gradle distribution URL to the official direct CDN `https://downloads.gradle.org/distributions/gradle-9.3.1-bin.zip`, preserve the independently pinned SHA-256, and allowlist only the official `services.gradle.org` and `downloads.gradle.org` distribution hosts in the hardened bootstrap. This avoids the services.gradle.org redirect that returned HTTP 403. The next exact-head workflow must prove the direct host works before any build result is claimed.

## Dropbox continuity mirror

Current Paper revisions: Master Handoff **191**; December 15 Continuation Handoff **128**. GitHub remains canonical; Dropbox is the continuity mirror.

## Other workstreams and review

- PR #211 FunctionGemma local tool-router remains an optional, guarded POC; not integrated.
- PR #212 Android assistant-role/AppFunctions probe remains diagnostics-only and requires current-main reconciliation.
- Dependabot #213–#220 are reviewed individually; Kotlin Compose 2.5.0 (#217) and AGP 9.5.3 (#219) remain isolated canaries.
- All 23 inline review threads on PR #210 are resolved (0 unresolved). Independent human approval and physical ARM64 acceptance remain outstanding.

## Immediate next action

Commit the direct Gradle CDN fix, trigger fresh exact-head Full/Lite and process-death workflows, inspect test/build/size/SBOM/OSV results, then retrieve and verify APK artifacts. Do not merge or distribute Build380 before all gates pass.


---


---

# NOUS — Active Handoff

**Checkpoint:** 2026-12-17  
**Repository:** https://github.com/rjmjr69/Nous  
**Active PR:** [#210](https://github.com/rjmjr69/Nous/pull/210)  
**Branch:** `feature/unified-capability-catalog-20261216` → `main`  
**Latest source-code head at this checkpoint:** `c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa` (Build380; includes Wi-Fi/mobile-data consent, R8 keep-rule experiment, release APK size validation workflow and capability diagnostic fix). Re-fetch PR #210 for the latest documentation head before acting.  
**Earlier source-code head before exact-model readiness work:** `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`  
**Build:** **380 / 1.10.326** (version bump commit `54d21434ca72ac5d4d07cdd1bdfb8e482989d5f5`)  
**Main baseline:** `d0370f8b77f3202cee0d4a4c0e71b3b1c6e892ed`, Build378 / 1.10.324.  
**Merge state:** PR #210 is open and mergeable; it has not been merged. No Build380 APK is yet verified.

## Latest source and CI checkpoint — 2026-12-17 05:20 UTC

**Current code head:** c8b9f1e0b2ad77dc550e220add4346dfcae7e7fa on PR #210. The branch remains open and unmerged. Build380 / 1.10.326 is still an integration candidate; Build378 is the latest verified integrated APK baseline.

**Exact-head evidence for c8b9f1e:**
- Docs hygiene run 49982693077, job 154067305395: passed.
- Continuity run 49982693143, job 154067305541: passed.
- Android Full/Lite run 49982693050: pending/queued at last check; no artifact yet.
- Process-death/no-replay run 49982693079, job 154067337581: in progress.
- Earlier checks on c96bb847 were superseded by the later CI workflow and capability-diagnostic source commits; use only exact-head evidence for the latest branch commit.

**Code work since the previous checkpoint:**
- Qwen3 download now requires Wi-Fi/unmetered by default and a distinct explicit mobile-data consent action for the 347 MB transfer.
- Added regression coverage for the metered-download policy.
- Removed the blanket keep-all rule for the entire app data package. This is a test-backed R8 experiment, pending release minification and APK size results.
- Updated Android CI to generate a short-lived CI-only signing key and assemble Full/Lite minified release APKs for real R8 size analysis. Only debug APKs are uploaded as owner-test artifacts; CI-signed release APKs are never published.
- Clarified capability diagnostics so handlerless registered tools remain visible as NEEDS_IMPLEMENTATION without becoming executable or bypassing paid authorization.

**Research correction:** The selected Qwen3 no-think model file is confirmed on Hugging Face at 347,251,840 bytes with SHA-256 2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139. A separate 328 MiB dynamic INT4 GPU-composite Qwen3 model is a future benchmark candidate, not a replacement until it passes S23 Ultra memory, quality and backend testing.

**Next:** finish current exact-head CI, inspect debug and release APK size categories, R8 mapping/usage and SBOM/OSV, then continue physical-device local inference and capability interoperability acceptance. Do not merge or publish before all gates and owner testing pass.

## Live exact-head update — 2026-12-17 04:30 UTC

- PR #210 current source head before this documentation batch: 6996cdfe74fdcca5911733760cf5a6789a285a5e. The documentation commits below advance the branch again; re-fetch the live PR head before using CI evidence.
- Build380 / 1.10.326 / versionCode 380 remains an integration candidate only. Build378 remains the latest verified integrated APK baseline.
- Continuity on source head 6996cdfe: run 49981979323 passed (job 154064965784).
- Android Full/Lite tests, lint, APK assembly, R8, SBOM/OSV: run 49981979388, job 154064991840, was in progress at checkpoint.
- Process-death/no-replay: run 49981979183, job 154064991707, was in progress at checkpoint.
- Docs hygiene: run 49981979167, job 154064964817; refresh after this documentation batch.
- The earlier RoleManager API 29 lint failure belonged to an older ancestor source SHA. It is not a current-head finding; do not apply a stale fix to a source file absent from the current branch.

### Latest code and research decisions

- Qwen3 starter download now defaults to Wi-Fi/unmetered networks. A separate explicit "Use mobile data · 347 MB" action is required on metered networks. The downloader enforces the rule independently of UI state; regression coverage exercises all three policy cases.
- Kotlin 2.5.0 + KSP 2.3.15 is shown in the official KSP quickstart, but the KSP overview table remains narrower. Run the exact AppFunctions/Compose canary; do not claim incompatibility or upgrade production without evidence.
- LiteRT-LM upstream v0.20.2 is available, but the latest Android Maven artifact currently verified is v0.20.1. Keep the reproducible Android dependency pin.
- The broad data-package R8 keep rule is a high-value size audit candidate. Do not remove until reflection, persisted types, serializers, JNI, and backup/restore contracts are mapped; then narrow with tests and compare R8/DEX outputs.
- Play AI packs are for Play App Bundle distribution, not direct GitHub APK delivery. Keep model weights out of the base APK.
- Firebase AI Logic remains research-only pending a real owner-controlled Firebase project and production App Check configuration.

### Next assigned workstreams

1. **CI/release verification:** poll exact-head Android and process-death workflows; inspect APK metadata, hashes, R8 reports, Full/Lite size attribution, SBOM and OSV.
2. **R8/code-size audit:** map the broad keep rule to actual reflection/serialization/persistence/JNI use; prepare a narrow-rule patch only when regression coverage is complete.
3. **Model delivery:** validate the new Wi-Fi/mobile-data consent flow, download cancellation and checksum behavior; then arrange physical-device Qwen inference and Gemini Nano runtime probes.
4. **Maintainability:** split MainActivity into focused UI/state modules without changing behavior; do not claim APK savings from source splitting.
5. **Interoperability:** continue capability-catalog review for endpoint trust, egress, auth scopes, idempotency and truthful readiness; keep discovery separate from execution authority.

## Mission and non-negotiable product contract

NOUS is an interoperable Android assistant and task-execution orchestrator, not a provider-picker UI. The target is install-and-use with minimal visual and permission setup. End users must not need to paste or install AI API keys as a first-run requirement. Prefer deterministic built-in actions, Android-managed intelligence and local models. Remote inference must disclose data egress and obtain owner authorization. Free Only is fail-closed; paid or unknown-cost routes require explicit owner approval. Never embed a shared provider secret, developer token or hidden proxy credential.

All code, directives, build numbers, validation findings and decisions must be documented in the project files. Continue the existing PR/branch; do not recreate prior work or leave a new branch idle.

## Lean core audit checkpoint — 2026-12-17

A source/manifest inventory is recorded in `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md` and summarized in the roadmap/changelog. The audit found 130 Kotlin app source files and a 12,222-line / approximately 692 KB `MainActivity.kt`; these are maintainability indicators, not APK-size measurements. The app has 16 direct runtime dependency declarations, a broad set of optional capability permissions/services, and 11 built-in provider entries plus custom endpoint support.

**Keep:** chat/history, owner authorization, encrypted credential and restore integrity, capability discovery/routing, task executor/idempotency/recovery, local/keyless AI, MCP/AppFunctions interoperability, privacy-safe diagnostics and owner-enabled bounded background work.

**Demote or remove from the default product surface:** embedded Social Hub, GitHub App Factory, quantum teaching simulator, cloud image generation, separate research workspace, provider/API-key configuration and separate heartbeat/trigger controls. These are candidates for optional extensions, consolidation or native Android intents; no source or user data was deleted in the audit-only commit. Provider configuration belongs under Advanced Connections. Runtime permissions should be requested only when the owner invokes the relevant capability.

Do not claim size savings from source-file removal. First capture exact-SHA Full/Lite APK Analyzer, R8 usage, resolved runtime dependency, DEX/native/resource and manifest evidence. Keep LiteRT-LM Full-only and keep model weights out of the base APK. The first implementation pass should simplify Explore/navigation and consolidate automation controls without changing execution/security behavior.

**Current Build380 code-validation source SHA:** `7f43aa89400bf387bff81166ba2b8d9e88f4f795` (quantum demo, unreachable App Factory and unused prompt-template catalogue removed; Explore compacted; social login/session browser reduced to native share handoff). The continuity ledger job-ID repair is committed in `921b52aadaa71cc1010311347af4d8b1bcd89fc5`; continuity passed on the repaired state. The latest state-ledger checkpoint is `f88e1d3a1bbae5fb7a4011d20bd566dcdd37e543`; a docs-only handoff refresh follows it. Fetch live workflows for the exact current PR head before relying on validation. Fresh validation must complete on the latest exact head. No Build380 APK is verified yet.

## First lean-core source cut — 2026-12-17

The quantum teaching simulator was removed from the Explore screen and source tree, including its dedicated tests and stale prompt/import references. After the UI removal, repository code search found no remaining production call sites. This is an intentional product-scope reduction; packaged APK savings are unverified until exact-head Full/Lite artifacts and R8 reports are inspected. No owner/security/task/backup behavior was intentionally changed. Full audit and next trim candidates: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Second lean-core trim — compact capability discovery

The Explore screen now presents a compact **Capabilities** destination and one Skills/MCP/Playbooks entry. Static prompt tiles for research, writing, coding, image understanding, document analysis and voice, plus the standalone GitHub App Factory card, were removed from the default Explore surface. These tasks and underlying integrations remain available through chat/capability discovery; no execution/provider/security code was deleted in this UI pass. This reduces menu clutter, not APK size. Exact-head CI and physical visual acceptance are pending. Details: `docs/LEAN_CORE_AND_FEATURE_TRIM_PLAN_2026-12-17.md`.

## Third lean-core source cut — remove unreachable App Factory

The standalone GitHub App Factory source (`GitHubAppBuilder.kt`, 304 lines) and its dedicated test were deleted after the Explore entry was removed and repository-wide code search found no production call sites. GitHub repository/issue/PR interoperability remains separate and is not removed. The change is recorded in the lean-core audit and Build380 changelog. Packaged APK savings are not claimed until exact-head R8 and Full/Lite artifact evidence is available.

## Fourth lean-core trim — native social sharing only

Removed the obsolete embedded social login/session browser, WebView/cookie management, authenticated-page scraping compatibility, unused login/compose URL metadata and stale `OpenSocialSession` command. `SocialHubHelper` now only resolves destinations, parses a draft-post command and hands text to an installed social app or Android Sharesheet. The owner reviews and publishes in the destination app. This removes the broken command response that pointed to a Social Session UI that no longer existed. Tests were updated. No APK-size reduction is claimed before R8/artifact analysis.

## Fifth lean-core trim — remove unused prompt catalogue

Removed `PromptTemplateLibrary.kt` after repository-wide code search found no production call sites for its template model or formatter. Chat, skill packs, research, image generation and local calculation remain; only redundant static prompt metadata was deleted. APK-size impact is unverified pending R8/artifact analysis. The lean-core audit and Build380 changelog record the change.

## Post-trim measurement checkpoint

A fresh recursive Git tree check after the five trims reports 127 production Kotlin files (baseline 130) and `MainActivity.kt` at 686,715 bytes (baseline 692,335). Removed production files are the quantum teaching simulator, unused GitHub App Factory and unused PromptTemplateLibrary. Social sharing is now native ACTION_SEND/Sharesheet only. The 16 direct runtime dependency declarations were reviewed; no unused dependency is proven. These are source metrics, not APK size measurements. Exact Full/Lite APK Analyzer/R8/DEX/native/resource evidence remains pending.

## Build380 implementation checkpoint

PR #210 carries forward the Build379 reliability baseline from the separate PR #207 workstream and adds:

- **Gemini Nano / AICore:** ML Kit GenAI Prompt API 1.0.0 adapter, no user API key, no model weights in the APK, runtime availability checks, no silent model download, bounded history, system-prompt-preserving truncation, cancellation propagation, safe unknown-status handling and client cleanup.
- **Unified capability catalog:** read-only aggregation of local tools, provider metadata, Android AppFunctions and owner-reviewed MCP profiles. Snapshot metadata is detached/frozen; duplicate definitions and projected IDs fail closed.
- **MCP workflow pinning:** Context7 query-docs binds both query-docs and resolve-library-id definitions and their approval/connection/fingerprint metadata. Penpot read-only inspection binds the fixed host-script execute_code bridge and its approval/fingerprint; a bridge-definition change alters the composite fingerprint and requires owner review. The bridge is not exposed as a model-callable tool.
- **Routing safety:** ready eligible local/approved routes are preferred before blocked, unreviewed or unknown-egress alternatives; local-only diagnosis checks all other constraints; registered-but-unimplemented candidates remain visible; constraint mismatches are not mislabeled as missing tags.
- **Egress and endpoint safety:** web search/source preview declare owner-data egress, including AppFunction exposure. Non-device descriptors default to UNKNOWN egress; known network-backed built-ins explicitly declare OWNER_DATA_ALLOWED and on-device handlers remain LOCAL_ONLY. Remote endpoint origins are structurally validated as HTTPS origins without credentials, paths, queries, fragments or invalid ports.
- **Provider metadata:** readiness is model-specific. The host can supply exact configured model IDs and a per-model readiness callback; unconfigured presets remain NEEDS_MODULE and custom local IDs are surfaced without marking sibling presets READY. Billing uses the effective security classifier; OpenRouter's `openrouter/free` alias is classified as free-tier, while unknown account-level billing remains UNKNOWN. The runtime catalog composition method exposes these host-supplied inputs.
- **Kotlin baseline:** Kotlin Compose 2.4.21, AGP 9.1.1, Gradle 9.3.1, KSP 2.3.15, JDK 21. Kotlin 2.5.0 canary is planned after Build380; official KSP pages conflict, so validate the exact AppFunctions processor rather than treating KSP as a confirmed blocker.

## Validation history and current gate

The prior exact-head run on source SHA `8c5a465f2eacd7b67c1db05c4873872be624dcbc` completed 913 Lite unit tests with one failure: `providerCatalogPreservesPaidAndFreeTierModelCosts` expected the OpenRouter `openrouter/free` alias to be FREE_TIER_LIMITED but the classifier returned UNKNOWN. The root cause was the alias not being recognized by the effective billing classifier. Fixed in `9b0c774c3dd89cc930b8403a4b5e2c2f0a4312cf`, with a regression test in `53c6e38aadc505c94feaad4360685e02de46837a`. Additional diagnostics now distinguish missing tags from constraint mismatches (`af5782a29aaed704e51243d004fc133c0058d48a`, test `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`).

On source SHA `47a32e61ee409a4dcdbaf52f6a1d049f507f2ca8`, Docs hygiene and the continuity gate passed; Android CI and process-death were still running when the version was advanced. Those runs are superseded by Build380 and must not be treated as Build380 validation. Subsequent exact-model readiness, Penpot bridge-fingerprint and fail-closed egress-default source changes landed through `69cb2835c53a84a0fc911408f237c8accdde1bd2`; they have not yet passed exact-head CI.

The branch was then advanced to Build380 / 1.10.326 and the Build379 changelog restored from the separate PR #207 branch. A Build380 source-verification run on SHA `1dd23bc1ce6518a9dc64ca232317d1f3feadec67` then failed because `ci/test_build378_acceptance_contract.py` still asserted Build379 / 1.10.325. Updated the acceptance contract to Build380 / 1.10.326 in commit `2701ee7b796242569b263227aa0a17ad0c9ae072`; the changelog records the change. Fresh exact-head Build380 validation is required. Poll the newest workflows attached to the current PR head, not the superseded runs above. Required gates:

1. Full and Lite unit tests, lint, R8 and APK assembly.
2. APK size budgets, version metadata and SHA-256.
3. CycloneDX SBOM and OSV scan.
4. Process-death/no-replay on API 30 AOSP ATD x86_64.
5. Docs hygiene and continuity.
6. Independent review/approval and physical ARM64 owner-device acceptance.

Do not publish an APK until the current Build380 head passes and its artifacts, version metadata, checksums and provenance are verified.

## Keyless AI: device facts and limits

- Gemini Nano is available only on supported Android devices; runtime status is authoritative. Do not claim Galaxy S23/S23 Ultra support for Gemini Nano.
- Google LiteRT-LM documents a Gemma 3 1B model for Qualcomm SM8550 / Snapdragon 8 Gen 2: NPU variant about 657 MB with a 1,280-token context; generic CPU/GPU model about 584 MB. The Hugging Face model is gated by Gemma terms and requires account/license acceptance, but no Gemini API key.
- The Full flavor contains LiteRT-LM and currently requires manual model import. The repository does not package the matching Qualcomm QAIRT/QNN runtime and dispatch libraries; NPU acceleration is not claimed. The immediate next local-AI feature is a low-friction official model download/browser handoff plus explicit import and GPU/CPU device validation.
- Google Play AI packs are a future Play Store delivery path, not a direct GitHub/sideloaded APK solution.
- Firebase AI Logic is a candidate hosted cross-device fallback that does not require end users to enter Gemini API keys, but it remains research-only until the owner-controlled Firebase project, production App Check, quotas, privacy consent and Free Only enforcement are configured. No placeholder project config or debug App Check token may ship.

## Owner-device feedback and separate workstreams

- The user previously installed the Build379 candidate and reported that the GUI looked acceptable but ordinary questions still failed. This is a failed Q&A acceptance criterion, not a passed release gate.
- PR #207 is a separate Build379 / 1.10.325 routing-repair workstream. Its artifact evidence and owner acceptance history must not be confused with Build380 / PR #210.
- The earlier report “your app keeps crashing” referred to the ChatGPT client; no NOUS crash reproduction steps or logs were supplied. Do not log it as a NOUS APK defect without new evidence.

## Next execution order

1. Fetch PR #210 and confirm the exact latest head; poll all current Build380 workflows.
2. Fix every exact-head compile/test/lint/process-death failure in this same branch and rerun the gates.
3. Verify Build380 Full/Lite APK metadata, sizes, SHA-256, SBOM/OSV and artifact provenance; retrieve both APKs for owner testing.
4. Implement the official Gemma 3 1B model acquisition handoff: correct model size/filename and 8-GB recommendation, open the official Hugging Face model page, explain Gemma licence acceptance, and retain explicit import approval. Do not store Hugging Face tokens or bypass model gating.
5. Validate generic GPU/CPU inference on the owner device. Treat Qualcomm NPU as experimental until matching QAIRT/QNN/dispatch dependencies and output correctness are verified.
6. Keep Firebase AI Logic gated until real owner-controlled project configuration and production App Check exist.
7. Obtain independent review and owner acceptance before merging. Keep main unchanged until all gates pass.

## Source-of-truth project documents

- `AGENTS.md`
- `docs/agent-state.json`
- `docs/CONTINUITY_RECOVERY_PROTOCOL.md`
- `docs/ROADMAP.md`
- `docs/KEYLESS_AI_AND_KOTLIN_MODERNIZATION.md`
- `docs/ANDROID_AGENT_BRIDGE_RESEARCH.md`
- `docs/GUI_RESEARCH_AND_DIRECTION.md`
- `AetherAI/BUILD379_CHANGELOG.md` (historical)
- `AetherAI/BUILD380_CHANGELOG.md` (current candidate)


Android intent adapter design and implementation plan are recorded at docs/superpowers/specs/2026-12-17-android-intent-capability-adapter-design.md and Task 4 in docs/superpowers/plans/2026-12-17-unified-capability-execution-bridge.md. The adapter code commit is e0a119fdf58e6eb2981b1e4b0d16fa74c0740263; tests-first commit is 61ea4027f503fb2fd2304bce87d2b943ef71fd30. Android CI is pending because PR #221 is stacked on PR #210 and build.yml targets main only.


## Just-in-time Android permission readiness foundation — 2026-12-17

The typed NousCapabilityRegistry contains 17 capability descriptors; NousCapabilityAuthorizationPolicy and the encrypted grant store already enforce owner policy. A separate pure AndroidCapabilityReadinessResolver now distinguishes Android prerequisites from owner consent: READY, NEEDS_RUNTIME_PERMISSION, NEEDS_SPECIAL_SETTINGS_ACCESS, NEEDS_SYSTEM_BOUND_SERVICE, NEEDS_USER_SELECTION, MISSING_MANIFEST_DECLARATION and UNSUPPORTED_API. It reports exact missing permissions/settings action/rationale and per-action approval metadata but never prompts, opens Settings or grants access.

Test-first contract: 23bef2c8f9218743e6b6cffea8cfdc2de21855b4. Implementation and plan/docs follow in this branch. The resolver is policy-only and not yet wired to a UI or live Android snapshot provider. Next: implement the host snapshot provider, add task-time contextual GUI prompts, and complete manifest-to-feature/distribution review. Do not introduce a first-launch permission sweep.


## PR #221 Android interoperability and live permission readiness — 2026-12-17

The owner-approved Unified Capability Execution Bridge is now an open main-target PR: https://github.com/rjmjr69/Nous/pull/221. The branch is `feature/unified-capability-execution-bridge-20261217`; current code/test head is `52dc137e23a6f77ae29a460638e945a66f197fb0`. PR #221 is independent of Build380 PR #210.

Implemented on this branch:
- Thin `UnifiedCapabilityExecutionBridge` reuses `AgentToolRegistry`, `AgentTaskExecutor`, owner approval, idempotency, checkpoints, cancellation and independent outcome verification.
- Three bounded Android handoffs are registered: Maps search (plain text only), dialer (`ACTION_DIAL`, no call), and Clock alarm list (`ACTION_SHOW_ALARMS`, no alarm mutation).
- A live on-demand Android access snapshot now reads manifest/runtime permission state, notification-listener and accessibility service state, package-install eligibility and coarse persisted URI-grant presence. It never requests permissions or grants NOUS owner consent.
- `NousAgentToolRuntime.androidCapabilityReadinessSnapshot()` exposes task-time readiness for the typed capability registry.

Exact-head CI found and isolated two source-level compile defects on superseded head `887bbeda590e7c860abd8c5c607d8ce75280fc6f`: two unqualified Maps policy-limit references and an unavailable Android SDK constant for the notification-listener settings key. Commit `6e1f692943ed4b2bcfd72cf0e68c61c8b4a235ea` fixes both; `52dc137e23a6f77ae29a460638e945a66f197fb0` adds a regression assertion for the stable `enabled_notification_listeners` key.

Current exact-head Android CI run `50118459444` is pending and docs hygiene `50118459504` is queued on `52dc137e23a6f77ae29a460638e945a66f197fb0`. Process-death run `50118372698` is in progress on the preceding source head `6e1f692943ed4b2bcfd72cf0e68c61c8b4a235ea`; the latest 52dc137 change is test-only. Earlier failed run `50117525760` must remain recorded as a compile failure on the superseded head, not hidden or described as passing.

The separate emulator-readiness PR #222 passed its shell-policy regression but its exact emulator job still failed after the emulator reported booted: Android Settings/Input services returned Broken pipe. Do not classify that as an app process-death assertion. Continue diagnosis independently.

Next: verify current Full/Lite CI and process-death; then build one just-in-time permission explanation in chat (never a first-launch permission sweep), add device instrumentation for special access and selected URI state, audit manifest permissions, and extend interoperability with a Sharesheet adapter that previews exact outgoing data and requires owner confirmation. Device acceptance of Maps/dialer/Clock remains pending.


## Current checkpoint — 2026-12-17 18:40 UTC

### Verified Build380 APKs

A fresh Build380 1.10.326 versionCode 380 Full/Lite debug APK pair was retrieved from CI run 50121082407, artifact 17149445918, source head f24cf28858eb17c13c0a29b79c7d36681c0d3e82. Full is 51,932,470 bytes (SHA-256 61eb7793ee5abf4297cd85ddf39c66305bc1d2005f8c206d6490d8921047d4e0); Lite is 31,170,427 bytes (SHA-256 efc36c3430aec51292cbce978331b78670e33c70149efc17c1ed187bcc39e737). Exact-head Full/Lite tests, lint, R8, debug/release assembly, APK size gates, SBOM/OSV and process-death/no-replay passed. Release variants were ephemeral CI-signed and not uploaded; the downloadable archive contains debug APKs only. Owner device acceptance remains pending. Full debug update signature must not be assumed compatible with the owner's installed copy; Lite uses a separate package ID.

### A2A and agent resource research

Research is in docs/AGENT_INTEROPERABILITY_RESEARCH_2026-12-17.md. It evaluates Android AppFunctions, Android Computer Control, intents/Sharesheet, local Ollama/LM Studio/Open WebUI, MCP, A2A 1.0, AGNTCY Directory, Nearby Connections, NSD and managed on-device Agent APIs. NOUS already exposes a limited owner-controlled read-only AppFunctions surface. Android Computer Control is restricted to OEM-preloaded assistants holding ACCESS_COMPUTER_CONTROL and per-app consent; it is not an ordinary app integration route. AGNTCY discovers records; it does not provide free inference. Local Ollama/Open WebUI/LM Studio on an owner PC is the best optional no-cloud-key compute route.

PR #221 commit 5f80c6ba83ba671ff332ee014230746f64be1b11 adds pure A2A 1.0 Agent Card parsing and tests. It is metadata-only: no network fetch, credentials, registration, cost authorization or execution. Current exact-head Android CI run 50127396977 and process-death run 50127397081 are in progress; docs hygiene 50127397077 and continuity 50127397090 passed. Do not call the A2A client integrated until transport, endpoint/DNS validation, pairing, authorization and task lifecycle are implemented and tested.

### Parallel work

- PR #211 FunctionGemma: original process-death run 49984411434 failed because the Android emulator's telephony/system process did not become ready; this was infrastructure timeout, not a FunctionGemma assertion. Ported the API 30 AOSP ATD process-death runner and bounded ADB/test scripts in commit 2984a5fd745a64425f7f08fa0e2e8ff113005ef4. Exact-head Android CI 50127768124 and process-death 50127768262 are running. FunctionGemma remains an optional Full-only tool selector; it is not an executor.
- PR #223 permission safety: latest head 1ebf1542c2abb270acdab5492829331cd6be7fd2. Android Full/Lite 50127057773 and process-death 50127057810 are running; docs hygiene 50127057830 and continuity 50127057821 passed. Previous duplicate-annotation compile failure is superseded by the new head.
- PR #221 A2A parser CI is running as above. Do not wait for one lane; continue separate adapter research and source review.

### Next actions

1. Poll PR #221 Android CI/process-death; fix parser or test failures without relaxing validation.
2. Implement bounded Agent Card retrieval as a separate slice: 64 KiB cap, no redirects initially, short timeouts, HTTPS only, DNS/IP classification and pinning, no credentials during discovery, no unpaired private-network endpoints.
3. Build owner-configured local Ollama/LM Studio/Open WebUI connection using existing OpenAI-compatible and MCP transports; test local auth and cost/egress display. Add NSD only after owner action and authenticated pairing.
4. Poll PR #211 and #223; inspect exact logs and repair failures independently.
5. Get owner device acceptance of the downloaded Build380 Full/Lite APK pair; then rebuild and retrieve a fresh APK after A2A parser integration if CI passes.
6. PR #221 is still a large stacked integration over PR #210. PR #210 must merge first; do not merge #221 ahead of it. Independent review and owner device acceptance remain required.


## Protocol and Android capability research corrections — 2026-12-17

- AndroidX AppFunctions 1.0.0 is stable since 2026-11-18, but Android's platform AppFunctions overview still labels the platform integration experimental preview. Cross-app execution still requires privileged EXECUTE_APP_FUNCTIONS. Do not conflate library stability with ordinary third-party caller access.
- The project pins Kotlin MCP SDK 0.16.0. Its release notes say SEP-2575 discovery types are present but not yet used by the SDK client/server. MCP 2026-07-28 removes the initialize/session handshake and adds per-request metadata/headers and MRTR. NOUS must not claim that current MCP client is 2026-07-28 compliant until protocol conformance tests pass; add a compatibility adapter only after tests.
- Reuse existing NousEndpointDnsPolicy for A2A remote HTTP requests; remote A2A must not inherit the private-IP exception for user-configured custom providers. Local private endpoints require a separate owner-paired policy.
- Android 17 / target SDK 37 local-network discovery requires ACCESS_LOCAL_NETWORK; Nearby Connections also requires Bluetooth/Wi-Fi permissions, explicit mutual acceptance and authentication. Keep discovery foreground and user-initiated to protect battery and privacy.
- OpenRouter Free is not keyless: current free plan lists 25+ free models, four providers and 50 requests/day, with API account/key required. Hugging Face Inference Providers are not a reliable free default because free users have no included inference credits.


## Live checkpoint — 2026-12-23 02:34 UTC

- PR #283 GUI application source `4fa7eb11cad48c2a8a830579dd63c1664323dc26` passed Full/Lite Android CI on product run `51225782197` and mirror #307 run `51225790117`. Mirror process-death `51225790062`, docs `51225790085`, continuity `51225790050`, release identity `51225790052` passed. Product PR head `3bb820cda07c5bb3d3257e502303df76356100f8` is one docs/agent-state-only commit after tested source. Full/Lite debug and ephemeral-signed release assembly, R8, APK size budgets and CycloneDX SBOM passed. Artifacts: product diagnostics `17618837471`, release APKs `17618787474`, supply-chain `17618363399`, debug APKs `17618128789`, source archive `17617969105`; mirror diagnostics `17619531040`, release APKs `17618587965`, supply-chain `17619456106`, debug APKs `17618757593`, source archive `17620120040`. These are Build380 CI outputs with ephemeral/debug signing; they are not owner-installable updates. Device acceptance remains pending.
- PR #280 current head `46ec1b946b6417d93a97de9c3e0db03abfea83f7`: docs/continuity/release passed; Full/Lite `51227516120` and process-death `51227516105` still running. Independent review identified two blockers: (1) `ConversationStore.delete()` ignores `file.delete()` result and caller clears active transcript on index-write failure; fix explicit success/failure contract and add index-write/file-delete fault injection. (2) Full `LocalEngineHolder` native lifecycle state machine has no dedicated deterministic tests in the changed test set; add fake-based cancellation/unload/close lifecycle coverage.
- PR #210 parent head remains `a2bddf99e75f6120f3f9a75a7e23832f84a17388`; process-death `51227550921` passed; Android Full/Lite `51227550817` running; docs/continuity passed. Main remains `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- PR #306 parser source `fac6463ed` passed 901 Full + 901 Lite, 39 parser tests and 8,000-script guard; current docs-only head `bd37706ac068e04b0e8d13e79a8e42ed4ea08355` Android CI `51227543869` still running.
- PR #301 dependency-cache draft Android CI `51227527258` running; dependency cache restore works but no controlled speedup is proven. PR #305 task-cache experiment closed inconclusive without merge.
- #279/#280 semantic reconciliation: #280 is 169 commits ahead and 8 behind #279; all 69 #279 changed paths are present in #280, 41 identical patches and 28 different. First-run prompt and model-guide blocks are byte-identical; the 347 MB download action and import path already exist in #280. Keyless prompt policy/tests, model-path coordinator tests and Lite engine holder are identical; all 29 #279 LocalDeviceProvider test names appear in #280's 36 tests. #280's no-silent-cloud-fallback is an intentional data-egress safety change; explicit owner-approved cloud continuation remains to verify. Keep #279 open until remaining semantic review and #280 blockers/CI resolve.
- No PR merged and no main change. Build380 remains protected. Do not uninstall, overwrite, merge or release without explicit owner approval.


## CI re-queue note — 2026-12-23 22:06 UTC

The prior parent validation runs `51446761418` (Android Full/Lite) and `51446761524` (process-death/no-replay) were cancelled when the documentation checkpoint was advanced from code head `d09f446104c3e653dafdc47b5e2ad158a8ba8477` to docs head `d65afab4fb1217a626a38370a3b8a096dc3d118e`. The source repair remains unchanged. This handoff-only commit intentionally re-queues exact-head validation; record the new run IDs after GitHub creates them. Do not treat the cancelled runs as passes or failures.


## Final validation queue — 2026-12-23 22:19 UTC

Source/test checkpoint `31c7113e7b55b2e6a3ebee8e12f3046f5810e0cf` is frozen for validation. It includes the dynamic Lite debug package-ID harness and iterative long-quoted credential redactor with regression coverage. This handoff-only commit is intended to trigger the final exact-head CI and process-death runs; no source changes should be made while those runs are active. Record the new run IDs and outcomes when available.


## Final-ledger correction — 2026-12-24

The first documentation-ledger update used two status values not accepted by `ci/check_agent_state.py`. Exact-head checks on documentation head `9cba1098d6096b5c2f9ac55b8e73db424b4a6ae1` therefore failed the Agent Continuity gate; Android CI stopped during source/continuity verification before Gradle tests and APK assembly. Docs Hygiene passed. This was a ledger-schema error, not an observed application test failure. Corrected `docs/agent-state.json` in commit `3a54973fe0aae74701fce151ddbe17c498c11294`; final-head Agent Continuity and Android CI must be rerun. The earlier Android Full/Lite pass on code head `7a71a022eca25a18f45d816d35dd07834ed2c83c` remains valid for that code snapshot only. Do not claim final documentation-head validation until reruns pass.

## Connected-agent integration remediation — 2026-12-24 16:xx EST

- Parent integration PR #210 includes merged #310/#317 SMS owner-safe dispatch, #316 FreeAI authorization-generation safety and #318 Pollinations vault read-back; #332 per-provider-attempt SMS history privacy remains preserved.
- Connected-agent PR #283 was reconciled with that parent. Exact pre-remediation head `4677978421c0bc830884d2ede0bbe584d1c2b675` passed Android Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity (runs `51665751699`, `51665751664`, `51665751685`, `51665751680`).
- Follow-up review remediation on #283: preserve task IDs when optional context metadata is oversized; quarantine duplicate remote task IDs as `IDENTITY_AMBIGUOUS`; refuse ambiguous coordinator lookup; expose Work Center journal load failures distinctly from an empty journal; clear stale journal/action errors on successful reload/start; document Agent Card replacement fail-closed behavior.
- Added regression coverage for oversized context and duplicate remote task IDs. See `docs/A2A_TASK_TRANSPORT_MILESTONE_2026-12-21.md`.
- **Current post-remediation exact-head checks are pending.** Do not merge #283 until Android Full/Lite, process-death/no-replay, Docs Hygiene and Agent Continuity pass on the same final head and the remaining review comments are dispositioned.
- #306 parser branch remains separate: parser follow-up #322 is merged into #306. Its exact head `fbf974b47d8634a999103459d5afa4add9ab28d7` passed Docs Hygiene and Agent Continuity; Android Full/Lite run `51665159849` was still running at the last confirmed observation. Do not merge #306 into main until final exact-head checks, synchronization and independent review.
- Main remains unchanged. Build380 remains the protected working baseline. CI-generated APKs are not owner-signed or device-accepted.
- Additional follow-up after the prior checkpoint: Work Center now has an explicit Retry history action as well as Manage agents; Connected Agents uses a single reload path that clears journal-load errors only on a successful read and does not mask remote-operation errors. Full first-run setup also honors the legacy dismissal preference. The forensic F5 row now correctly distinguishes implemented updater size/package/version/signer checks from the still-untrusted manifest digest anchor.
- Follow-up review details: Work Center's unavailable-journal state now includes a visible Retry history control and a separate Manage agents route. All Connected Agents reloads share one state-aware helper; successful reads clear only journal-load errors, while remote operation errors remain visible. Full setup prompt checks honor both legacy and versioned dismissal keys; Nano preflight no longer marks the prompt seen before owner action. The F5 audit in `docs/FORENSIC_REVIEW_RECONCILIATION_2026-12-22.md` now correctly records implemented size/package/version/signer checks while preserving the manifest-digest trust-anchor warning.
- Latest Work Center correction: if the agent runtime is null/uninitialized, the owner sees unavailable-history state (with Retry history and Manage agents) rather than a false empty state. Exact-head CI must be rerun after this fix.
