# Live integration update — 2027-01-01

**Current main:** `112e4dbe94bca51975d0beaebeabbab14a146a21`. Build396 / 1.10.342 / versionCode 396 remains DEBUG_TEST_ONLY; preserve Build380 and Build381 recovery history.

**Active integration candidate:** PR #348, branch `chore/docs-audit-mainline-20261227`, exact head `2b3f034ccc6bcd5007ef63c1fbf361fdf7f7b208`, base main `112e4dbe94bca51975d0beaebeabbab14a146a21`, 83 ahead / 0 behind, 12 changed files. Android `52792572585`, Docs `52792572564`, and Continuity `52792572611` all passed on this exact head. It remains OPEN / DRAFT pending independent review and owner device acceptance.

**Related verified workstreams:** PR #349 head `50e353378ac7f9f08cffe934bf2bff7f376885ce` has Android `52789708168`, process-death `52789708114`, Docs `52789708049`, and Continuity `52789708082` all passed. PR #352 head `cdab7cd46a202d0d6816ea4d62fd8597df50bc62` has Android `53060016119`, Docs `53060016112`, and Continuity `53060016114` all passed. #352 artifacts: APK `18370585801`, diagnostics `18369672908`, source `18369549768`, supply-chain `18369089560`. Independent review and device gates remain.

**PR #356** is the follow-up ledger correction based on #348's validated head. Current head `c601a1021e40071df14fd03e25d6a2c332b3fc45` is OPEN / DRAFT / MERGEABLE, with base `chore/docs-audit-mainline-20261227` at `2b3f034ccc6bcd5007ef63c1fbf361fdf7f7b208`. Docs Hygiene run `53153074087` and Agent Continuity run `53153074078` both **SUCCESS** on the exact current head. The initial docs failure on the preceding PR #356 revision was corrected; no Android build is in scope because this follow-up changes only documentation. Independent review remains pending; this is not a mainline change.

---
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
**Active branch:** chore/docs-audit-mainline-20261227 (PR #348)  
**Live head before this documentation sync:** 15f6063d1e2a762aef7579b2fde27e61e173f574  
**Base main:** 112e4dbe94bca51975d0beaebeabbab14a146a21  
**PR state:** OPEN, not merged; 64 commits, 12 changed files. No independent review submissions were present at the live check.

## Exact-head CI — PR #348 head 15f6063d
- Agent Continuity: run 52781883378, job 163372592319 — **SUCCESS**.
- Docs Hygiene: run 52781883405, job 163372590356 — **SUCCESS**.
- Android Full/Lite: run 52781883458, job 163372770207 — **SUCCESS**.
- These results are for 15f6063... only. The documentation commits below create a new head; rerun and verify all three checks on that final documentation SHA.

## Current related workstream state
- PR #349 current documentation-reconciled head: 45188bb71a70faed867ea28df8ac4eb58080a42a. Its exact-head Docs Hygiene run 52786327464 and Agent Continuity run 52786327439 passed; Android Full/Lite run 52786327461 and process-death/no-replay run 52786327535 were IN PROGRESS at this checkpoint. Keep #349 draft; no formal APPROVED security review or owner Galaxy S23 acceptance. Its current changed-file set is 21 files.
- PR #283 current head: e8218b77dc980782f126098adcf6428d6116b8bc; base a787dcda3f553d82d45d89d251662c17b59766af; 55 changed files. A fresh filename comparison found all 21 files in #349's current changed-file set overlap #283. Preserve both workstreams; do not merge/rebase/cherry-pick either wholesale or duplicate ownership.

## External-agent coordination — refreshed assignment is authoritative
- Use PR #320 comment 8187166811 (Dec 29) as the current FreeAI/OpenHands assignment; older comment 8125964210 is historical and superseded.
- FreeAI audit branch expectation: agent/freeai-android-ui-audit-20261229. OpenHands audit branch expectation: agent/openhands-runtime-audit-20261229.
- Exact branch searches at this checkpoint returned no matching branch for either name. The assignments remain UNVERIFIED / NO EVIDENCE; do not infer private progress or mark either agent started.
- The refreshed PR #320 assignment records the FreeAI UI audit's three allowed files and OpenHands' reserved ProviderExecutionOutcomePolicy/test pair; both prohibit shared handoff/roadmap/agent-state/work-queue edits. Require exact branch, commit, changed files, report/PR, focused tests and exact-head workflow evidence.

## Reconciliation of stale records
- The prior audit on 07f66448... is preserved as historical evidence, not treated as current head.
- The former PR #348 candidate ebd9f486... and runs 52144965082 / 52144965130 / 52144965078 are historical snapshots; current live head is 15f6063... and its checks are the three 527818... runs above.
- The former PR #349 statuses showing runs 52649338494 / 52649338497 in progress are stale. Those runs completed successfully on source head 06a6f4dd...; later docs head 45188bb... has its own current checks as listed above.
- PR #320 assignment reference updated from 8125964210 to 8187166811; changed-file collision count updated from 18 to 21 for current #349 vs 55 for current #283.

## Status and next action
**PR #348: exact-head CI PASSING / NOT COMPLETE.** Commit this documentation reconciliation, then verify exact-head Android Full/Lite, Docs Hygiene and Agent Continuity on the resulting SHA. Refresh PR #348 description to that final SHA and run IDs. Obtain a fresh independent review/approval before any merge consideration. No merge or mainline change is authorized. Preserve Build380.

---

# Live integration update — 2026-12-30T00:52:00Z

Live main `112e4dbe94bca51975d0beaebeabbab14a146a21`; active integration candidate PR #348 has recorded code head `ebd9f486863d30bc926546ced76d145e814b2713` (the branch contains later ledger-only commits). Integrated application **Build396 / 1.10.342 / versionCode 396**. Build396 is DEBUG_TEST_ONLY; preserve Build380.

## PR #349 A2A endpoint-pairing hardening

Current source head `06a6f4ddedf782c976647e6ed0b2983cc76b8933`, base main `112e4dbe94bca51975d0beaebeabbab14a146a21`, 24 ahead / 0 behind. Pairing binds the canonical full selected endpoint URL plus card fingerprint; same-origin path substitution is rejected. Encrypted pairing schema version 2 fails closed on old/unverified records. Docs Hygiene `52649338508` and Agent Continuity `52649338499` passed; Android Full/Lite `52649338494` and process-death `52649338497` remain in progress. Keep PR #349 draft pending all exact-head checks, independent review and Galaxy S23 acceptance.

## SMS/Bluetooth child disposition

PR #234 (`integration/android-permission-safety-build381-20261217`) is stale/diverged: head `eaf3da9a615df7681999880fda18c19eb0a2c8d8`, base `5a9aebe42ba0887e8b9835565b41ee45b9c7fadc`, 118 ahead / 49 behind current main, mergeable=false. Its old checks passed but are not current-main evidence. The SMS safety core is already present on main with newer owner-session-bound dispatch, normalization and tests. The unique remaining item is the Bluetooth status permission guard: current main reads `BluetoothAdapter.name` without a `BLUETOOTH_CONNECT` check, while PR #234 gates adapter inspection on API 31+ permission. Selectively port that guard and tests after PR #349 validation; do not merge #234 wholesale.


---

# Live integration update — 2026-12-28T05:18:00Z

Live main `112e4dbe94bca51975d0beaebeabbab14a146a21`; integrated application **Build396 / 1.10.342 / versionCode 396**. Exact-main Android `52052733399`, Docs `52052733371`, Recovery Snapshot `52052733363`, process-death `52052733415` and Continuity `52052733358` passed. Full/Lite debug artifacts are tied to this exact main SHA and independently hash-verified. They are DEBUG_TEST_ONLY, not production-signed or device accepted. Preserve Build380.

## Current priorities

1. **PR #348 — docs freshness/reconciliation:** current observed head `ebd9f486863d30bc926546ced76d145e814b2713`, base `112e4dbe94bca51975d0beaebeabbab14a146a21`, 52 ahead / 0 behind, 12 files. Exact-head Android Full/Lite `52144965082`, Docs Hygiene `52144965130`, and Agent Continuity `52144965078` all passed. Branch artifacts are DEBUG_TEST_ONLY; no device acceptance. Independent review/approval remains pending; do not merge.
2. **PR #349 — A2A workspace:** `fb6fb888ec6b308be1451ddea5df03a8332b3397`, base `112e4dbe94bca51975d0beaebeabbab14a146a21`, 21 ahead / 0 behind, 18 files. Android `52061713347`, process-death `52061713290`, Docs `52061713355`, Continuity `52061713289` all passed. Draft; independent security review and Galaxy S23 acceptance pending.
3. **PR #350 — OAuth state:** `99a9795a14981863d9784c8b1eeaad3cfc10e018`, base `112e4dbe94bca51975d0beaebeabbab14a146a21`, 3 ahead / 0 behind, 3 files. Android `52080655631`, Continuity `52080655642`, Docs `52080655746` passed. Draft; independent security review pending. Callback-sender authentication is not solved by this patch.
4. **PR #351 — null pricing:** `7ec3c3f07a0718d603f3a7c0b530091a36c00fe0`, base `112e4dbe94bca51975d0beaebeabbab14a146a21`, 3 ahead / 0 behind, 3 files. Android `52088780476`, Continuity `52088780532`, Docs `52088780508` passed. Draft; independent security review pending. Unknown/unparseable additional pricing fails closed.
5. **External coding agents:** FreeAI UI and OpenHands provider/runtime/auth audits are assigned in PR #320 comment `8125964210`; neither has attributable new branch/commit/PR/report evidence. Do not infer private progress. The previous PR #283 FreeAI-active statement is superseded. #283 is 1,214 ahead / 34 behind main (201 changed files); all 18 of #349's changed files overlap #283. Preserve, do not merge wholesale.
6. **Issue #249:** OpenHands must audit the current-main OpenRouter callback, account identity, expiry and spend-limit gaps. PR #350 is only the exact-state sub-fix; do not treat it as complete OAuth security.
7. **Issue #252:** the global 2048-token override is already absent on main; explicit source-contract test and physical-device multi-turn acceptance remain open.
8. **Device acceptance:** Build396 and #349 require owner Galaxy S23 testing; Build380 remains protected.

## Build396 artifact provenance

Main run `52052733399`; APK archive artifact `17953983349`; diagnostics `17953927653`; source `17954455491`; supply chain `17953809072`. Downloaded archive SHA-256 `d9ea0b81cd38918c3a05e7ac46f13be3d202bcf752edb6597e2e7093b20d2f1c`. Full APK SHA-256 `1af4ea4488aacba6db28ad7ed678d850d4f4ff0bacc653f2e75273a355dfc930` (31,504,098 bytes); Lite SHA-256 `074c40810869d40f25fce39a6de0b44ab457eb50b905b29d907f2d2f9a779533` (10,905,906 bytes). 318 CycloneDX components; OSV returned zero findings. No production signing or device acceptance.

## Next actions

- Secure independent review/approval on #348 and independent security review on #349–#351.
- Verify FreeAI/OpenHands audit branch/commit evidence before assigning isolated fixes; preserve ownership boundaries.
- Add the #252 source-contract regression and complete eligible ARM64 device inference acceptance.
- Preserve Build380 and do not merge/release based on branch CI alone.
---

## Historical integration update — 2026-12-25T20:11:21Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated application Build378 / `1.10.324` / versionCode 378. Preserve working Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind; all five exact-head gates passed. Build396 Full/Lite debug artifacts and evidence verified; 2,373 tests passed, lint 203 warnings/17 hints, OSV 0 vulnerabilities, BOM 318 components. Process-death report confirms no duplicate execution. Independent approval and Galaxy S23 acceptance remain.
- **PR #311 Development Manager:** `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Android, Docs, Continuity and Recovery Snapshot passed.
- **PR #329 Manager child:** `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs and manager tests passed; independent review required.
- **PR #312 Gemini worker:** `88c1aeb2129530b316926256780ccce8a162e289`, 62 ahead / 0 behind; Docs/Continuity and 12 worker tests passed; Android `51840659481` running. Draft, secret unverified, privileged jobs skipped.
- **PR #313 Publisher security child:** `64da04fbc1a6372109fe1ab1c2969565d93f3b68`, 28 ahead / 0 behind #312; 19 security tests and 45 Docs tests passed; reserved-output symlink guard verified. Draft, review required.
- **PR #283 Connected Agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind #210. FreeAI actively executing owner-authorized UI audit/fix; preserve its ownership until child handoff.
- **PR #337 Docs freshness:** `1f81af2b3ad984252778494aa96698383a6e81f1`, Docs/Continuity passed; Android `51841334670` running. This checkpoint refresh requires new exact-head Docs/Continuity validation.
- **PR #320/#326:** shared-document overlap sequencing recorded; defer until #210/#337 integration. **PR #280:** core implementation superseded by #210; preserve history, do not merge standalone.

Next: finish #312/#337 Android lanes; obtain independent reviews/approvals; preserve Build380 and require owner device acceptance without replacing it; then integrate in dependency order. No merge, production release or device acceptance is claimed.

---

## Historical integration update — 2026-12-25T20:08:44Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated app Build378 / `1.10.324` / versionCode 378. Preserve installed Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind; all five exact-head gates passed. Build396 Full/Lite debug APKs verified (versionCode 396, versionName 1.10.342, DEBUG_TEST_ONLY). 2,373 tests passed; lint 203 warnings/17 hints; OSV 0 vulnerabilities; BOM 318 components. Process-death artifact verifies no replay after restart. Independent approval and device acceptance remain.
- **PR #311 Development Manager:** `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Android, Docs, Continuity and Recovery Snapshot passed.
- **PR #329 Manager process-death child:** `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs and manager tests passed; independent review required.
- **PR #312 Gemini worker:** `88c1aeb2129530b316926256780ccce8a162e289`, 62 ahead / 0 behind; Docs/Continuity and 12 worker tests passed; Android run `51840659481` in progress. Draft; secret unverified; privileged jobs skipped.
- **PR #313 Publisher security child:** `64da04fbc1a6372109fe1ab1c2969565d93f3b68`, 28 ahead / 0 behind #312; 19 security tests and 45 Docs tests passed. Reserved-output symlink guard verified. Draft; review/secret-owner gate remains.
- **PR #283 Connected Agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind #210. FreeAI actively executing owner-authorized UI audit/fix; preserve ownership until child handoff.
- **PR #337 Docs freshness:** `838682b390749390dfe5fa41f08db423ba6c3a9b`, Docs/Continuity passed; Android run `51839739448` in progress. Current checkpoint update requires fresh exact-head checks.
- **PR #320/#326:** shared documentation overlaps are recorded; defer reconciliation until #210/#337 sequence is resolved. **PR #280** core implementation is superseded by #210; preserve history, do not merge standalone.

Next: finish #312/#337 Android lanes; secure independent reviews/approvals; obtain Galaxy S23 acceptance without replacing Build380; then integrate in dependency order. No merge, production release or device acceptance is claimed.

---

## Historical integration update — 2026-12-25T19:55:46Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated app Build378 / `1.10.324` / versionCode 378. Preserve Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind. Docs, Continuity, Release validation and process-death passed; Android Full/Lite `51838113810` is still running. Process-death artifact `17868799316` was downloaded and SHA-256 verified: `b4a71bb1c4d86242918b567dd2a1d3f70673b18cf32aa278d61fab132f053054`. Host log confirms no duplicate consequential handler/review after process restart.
- **PR #283 Connected Agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind. FreeAI is actively executing the owner-authorized UI task; preserve its work until child handoff.
- **PR #311 Development Manager:** `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Docs, Continuity and Recovery Snapshot passed; Android still running.
- **PR #329 Process-death scope child:** `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs and manager regression tests passed.
- **PR #337 Docs freshness:** Docs/Continuity passed on `9b5882d687f8e61563b4826e70847a737f50783d`; Android is in progress. This checkpoint update requires new exact-head validation.
- **PR #320/#326 governance:** shared-document overlaps are recorded; sequence after parent/freshness integration to avoid overwriting handoff/ledger.

Next: finish #210/#311 Android and #337 exact-head CI; then secure independent approval before merging. Preserve FreeAI work and synchronize #283 only after its isolated child handoff. No main merge, release or device acceptance claimed.

---

## Historical integration update — 2026-12-25T19:52:44Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated app Build378 / `1.10.324` / versionCode 378. Preserve Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind; Docs, Continuity and Release passed; Android `51838113810` and process-death `51838113781` running.
- **PR #283 Connected Agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind. FreeAI is actively executing its owner-authorized UI task; preserve its ownership and wait for child handoff before syncing.
- **PR #311 Development Manager:** `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Docs, Continuity and Recovery Snapshot passed; Android running.
- **PR #329 Process-death scope child:** `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs Hygiene and manager regression suite passed.
- **PR #337 Docs freshness:** checker workflow identity and process timestamps repaired; Docs/Continuity passed on `ea0523b35835f77342c4a1729afe35ddc96ff0f1`, Android run `51839191548` in progress. Latest ledger refresh requires new exact-head checks.
- **PR #320 Fleet governance:** 11 ahead / 14 behind current #210, overlaps handoff and agent-state; wait for parent integration before shared-doc reconciliation.
- **PR #326 Master Directive:** 69 ahead / 1 behind main, overlaps #337's handoff, roadmap and agent-state; sequence after #337.

Next: finish #210/#311 Android and process-death gates, #329 review, #337 exact-head checks and independent approval; preserve FreeAI's current work before #283 synchronization. No main merge/release/device acceptance claimed.

---

## Historical integration update — 2026-12-25T19:50:59Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated application Build378 / `1.10.324` / versionCode 378. Preserve Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind; Docs, Continuity and Release validation passed; Android `51838113810` and process-death `51838113781` still running.
- **PR #283 Connected Agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind parent. FreeAI is actively executing the owner-authorized UI audit/fix; preserve its base and ownership until child handoff.
- **PR #311 Development Manager:** `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Docs, Continuity and Recovery Snapshot passed; Android CI remains in progress.
- **PR #329 Process-death scope child:** `75afcab73f2195aa31fce2c7fd6e12d2a7408dd4`, 16 ahead / 0 behind #311; Docs Hygiene `51839070588` passed; Recovery Snapshot/manager tests `51839070724` in progress.
- **PR #337 Docs freshness:** workflow identity is now bound to check name; exact run/path swap regression and process timestamp corrections are in place. Docs/Continuity passed on prior head `2a7d696bc4ab273e14c53cb2a238b522f646bd69`; this checkpoint refresh requires new exact-head checks and independent approval remains outstanding.

Next: complete #210 and #311 Android/process-death lanes, #329 manager tests, and #337 current-head docs gates. Preserve FreeAI work; synchronize #283 after its child handoff. No main merge, release or device acceptance is claimed.

---

## Historical integration update — 2026-12-25T19:47:22Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last integrated application Build378 / `1.10.324` / versionCode 378. Preserve Build380 and Build381 recovery.

- **PR #210 Build380 parent:** `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind. Docs, Continuity and Release validation pass; Android `51838113810` and process-death `51838113781` run on exact head. Independent approval and Galaxy S23 acceptance remain pending.
- **#283 connected agents:** `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind parent. FreeAI is actively executing its owner-authorized UI audit/fix; preserve its work and reconcile after its child branch is delivered.
- **#311 development manager:** synchronized `717fc7a06dd71e6852cdf1021b20d979b9264f3d`, 17 ahead / 0 behind; Docs/Continuity and Recovery Snapshot passed, Android is running.
- **#329 process-death scope child:** synchronized `c539c406a7f30c028f2c2ace61df5a978ee8b32e`, 15 ahead / 0 behind #311; Docs Hygiene passed.
- **#337 freshness:** fixed workflow-name/path binding and added a regression for swapping both run ID and path; corrected exact job start times in process registry. New exact-head checks required after these fixes; no approval yet.

Next: finish current #210/#311 Android and process-death lanes, obtain independent review, then complete #283 after FreeAI's handoff. No merge/release/device acceptance is claimed. CI debug APKs do not replace the installed Build380.

---

## Historical integration update — 2026-12-25T19:42:53Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated application Build378 / `1.10.324` / versionCode 378. Preserve working Build380 and Build381 recovery history.

- **PR #210 parent:** synchronized branch head `195ff3498b1b65ba4c30dc93c7daba90e6c57231`, 677 ahead / 0 behind main. Exact-head Docs `51838113671`, Continuity `51838113757`, Release validation `51838113775` passed; Android `51838113810` pending; process-death `51838113781` in progress. No merge/approval/device acceptance yet.
- **PR #283 connected agents:** head `e8218b77dc980782f126098adcf6428d6116b8bc`, 543 ahead / 7 behind current parent. FreeAI is actively executing its owner-authorized UI audit/fix. Preserve its branch and ownership; reconcile #283 after it publishes its child work, then rerun four gates.
- **PR #337 freshness gate:** prior head `f2011812f96ecc0e41cb8015cf784c1ccc9fa4bb` had Android/Docs/Continuity passing. Three outdated review threads resolved; one current workflow-identity thread awaits independent review. This checkpoint refresh invalidates prior exact-head checks for #337.
- **Continuity:** six stale process-registry entries have been reconciled against live run conclusions; five new #210 runs are recorded in agent-state.
- **Owner/device gate:** Galaxy S23 acceptance remains pending. Build380 must not be uninstalled or overwritten. CI debug APKs are not production-signed releases.

Next: complete #210's two running gates and independent review; then synchronize #283 after FreeAI's isolated handoff. Preserve separate workstreams and do not merge until exact-head checks and approvals pass.

---

## Historical integration update — 2026-12-25T08:38:53Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app Build378 / versionName `1.10.324` / versionCode 378. Preserve the installed Build380.

PR #210 is the current integration parent at head `6dfe122e5b989ff5956677a970061f59acfe7bdc`, 675 ahead / 1 behind main. Android Full/Lite, process-death, Docs Hygiene, Agent Continuity and release validation all passed on this exact head. Fresh independent approval and Galaxy S23 acceptance remain outstanding.

PR #339 was merged into connected-agent PR #283 at merge commit `4725d04ba17bc821112580552c00bdf11487123d`. Current #283 head is `e8218b77dc980782f126098adcf6428d6116b8bc`; its Android Full/Lite, process-death, Docs and Continuity gates passed. It is 543 ahead / 4 behind current #210; synchronize and rerun all four gates before integration.

PR #337 documentation-freshness gate has a test-fixture repair commit `df75c49aca46c10ba45fca1abbda41f29f40e602` and current-ledger refresh `533e0e580dc922b1c12c38d7f70f1de9eadf47fe`. Fresh exact-head CI is pending. Previous Docs Hygiene failed six unit tests due fixture metadata/token-boundary mismatches; no merge is authorized until current tests pass and independent approval is recorded.

PR #280 Build395 repair checks passed on its prior exact head but it is 5 commits behind main. PR #311 development-manager checks passed on its exact head but it is also 5 behind main; child #329 has Docs and Recovery Snapshot passing. Both require reconciliation, current-head validation and independent approval.

No feature branch has been merged into main in this checkpoint. Build378 remains the last verified integrated release; no new APK, signing or owner-device acceptance is claimed.
---

## Historical integration update — 2026-12-25T04:51:24Z

Main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated app Build378 / `1.10.324` / versionCode 378. Build380 remains protected.

PR #210 parent `4e17202dbfab768254c6d57c94d9acc65339fca2` is 672 ahead / 1 behind main; five exact-head gates passed. PR #283 `875d8046f440fb1d3ba4dc346060142642faf4fd` passed Full/Lite, process-death, Docs and Continuity.

PR #339 current head `eda8b260821a003ee9e471d842ce8789aa9f2835`, 69 ahead / 0 behind #283. Rollback cleanup retains two hidden `IDENTITY_AMBIGUOUS` rows per quarantined identity; the previous coordinator rejects multiple matches. Quarantine cap is 128 identities; journal capacity 280 rows (24 active + 256 sentinels). Exact-head Continuity 51727337626 and Docs 51727337634 are queued; Android 51727337638 and process-death 51727337608 are pending. PR #340 is validation-only.

PR #337 checker improvements include active-block-only fact matching, exact workflow head and live conclusion, required run IDs for claimed success, and live-main checks on PR/main-push. Validation mirror #341 carries the exact current code head; do not merge it.

Dropbox canonical handoff/master/control/roadmap are synchronized at revisions 180/268/321/248. No main merge, new APK, signing or device acceptance is claimed. Preserve Build380.
 
---

## Historical integration update — 2026-12-25T04:43:18Z

Main is `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; last verified integrated application is Build378 / `1.10.324` / versionCode `378`. Build380 remains the protected owner-installed baseline.

PR #210 is the integration parent at `4e17202dbfab768254c6d57c94d9acc65339fca2`, 672 ahead / 1 behind main. Exact-head Android Full/Lite, process-death/no-replay, Docs Hygiene, Agent Continuity and release validation passed (51702095219, 51702095335, 51702095246, 51702095270, 51702095225). Independent approval and Galaxy S23 acceptance remain open.

PR #283 Connected Agents/Jarvis at `875d8046f440fb1d3ba4dc346060142642faf4fd` passed Full/Lite, process-death, Docs and Continuity. Three A2A review findings are being addressed by child PR #339.

PR #339 current branch head `455a6dd029dd844064f9872b64ef44f0f5b74c81`, 53 ahead / 0 behind #283: Docs Hygiene `51725885315` and Continuity `51725885306` passed; Android Full/Lite `51725885312` and process-death/no-replay `51725885346` remain in progress. It persists ambiguous rows before tombstones, checks quarantine before remote requests, retains a hidden legacy ambiguous sentinel for rollback safety, and supports 24 active tasks plus up to 256 hidden sentinels.

PR #337 documentation freshness gate branch was 70 ahead / 0 behind main before this checkpoint update. The checker now restricts fact checks to the active checkpoint and verifies live workflow status/conclusion and exact head, plus main SHA on pull-request and main-push events. Its new exact-head CI is required before merge.

Execution order: finish #339 exact-head Android/process-death and independent review; merge #339 into #283 and rerun all #283 gates; synchronize #283 with #210 and rerun parent gates; obtain fresh independent approval and owner Galaxy S23 acceptance before main integration. No merge, new APK or release is claimed. Preserve Build380.

---

## 2026-12-25 active integration checkpoint

The docs freshness gate validates active checkpoint dates, cross-document agreement, live main and PR #210 head, Gradle build metadata, and each recorded workflow run ID against the exact candidate SHA.

PR #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2` has passed all five exact-head gates: Android Full/Lite `51702095219`, process-death/no-replay `51702095335`, Docs Hygiene `51702095246`, Agent Continuity `51702095270`, and release validation `51702095225`. It remains 672 ahead / 1 behind main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`; do not merge to main until review, owner approval and device acceptance.

PR #283 passed all four exact-head checks on `875d8046f440fb1d3ba4dc346060142642faf4fd`, but three review findings remain open. Draft child PR #339 at `45cb7057b38c608b839e3b021a2feaf2ef12e183` adds encrypted persistent identity quarantine, exact group-membership acknowledgement, agent identity disclosure and coordinator-level rejection of status/cancel for tombstoned tasks. Docs and Continuity passed; Full/Lite and process-death are running.

PR #337's docs gate at `8d89bccf407cd96350efae7ef896e62b060ad661` passed Docs Hygiene, Agent Continuity and Android Full/Lite. Its active docs are refreshed to the completed parent gates and latest child status; fresh exact-head validation is required after this documentation update.

PR #306 is closed as superseded by #338; its branch remains for audit. Build380 remains protected and unchanged.

---

## 2026-12-25 active integration checkpoint

PR #338's selective parser correction is merged into parent PR #210 at `4e17202dbfab768254c6d57c94d9acc65339fca2`. Exact-head Full/Lite, Docs Hygiene and Agent Continuity passed; parent Android Full/Lite and process-death remain in progress. The parent is 672 commits ahead / 1 behind main `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`.

PR #283's exact-head Full/Lite, process-death, Docs Hygiene and Agent Continuity passed on `875d8046f440fb1d3ba4dc346060142642faf4fd`, but three review findings remain open. Draft child PR #339 addresses both A2A code findings and the continuity-ledger head mismatch; exact-head validation is pending.

PR #337's freshness gate detected the stale #210 head in its ledger after #338 merged. The current active checkpoint and workstream fields are now refreshed to #210 head `4e17202dbfab768254c6d57c94d9acc65339fca2`; rerun the gate before merging it.

Build380 remains protected. Do not merge #210 to main until independent approval and owner device acceptance are recorded.

---

## Historical integration update — 2026-12-25 verified repository checkpoint

**Main:** `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`.
**Main app baseline:** Build378 / `1.10.324` / versionCode `378`. The current main branch's Gradle configuration is the evidence for the version; the latest successful Android CI recorded in the ledger is still tied to app source `b3f969c62f8faea92257b52856cb43a7dbda673f`, not asserted to be an exact build of the current documentation-only main SHA.
**Current integration parent:** PR #210, head `a787dcda3f553d82d45d89d251662c17b59766af`, 671 ahead / 1 behind (main advanced by workflow-only PR #215; synchronize or validate the combined merge before mainline integration) main. Five exact-head workflows passed (Full/Lite `51665528458`; process-death `51665528428`; Docs `51665528370`; Agent Continuity `51665528368`; release validation `51665528426`). Fresh independent approval and owner device acceptance remain outstanding.
**Children:** #283 is CI-green at `d4a5662d846fb4b11b1fa881cc8c5e3a8eec1367` but has open major review blockers; #306 is CI-green at `c5caeb35ecf12f287260f0fd9c3f0b3b160d085b` and must be selectively ported rather than merged wholesale; #309 is CI-green at `2952b6c0dbd2900955a90473689f92a846a0efbb` but GitHub reports mergeable=false. #310/#316/#318/#332 are merged into #210; #331 is merged into #283; #322 is merged into #306.
**Main validation:** Docs hygiene `51694199415` passed on the current main SHA; Agent Continuity `51694199401` is queued, Recovery Snapshot `51694199378` and process-death `51694199472` are in progress. Do not represent these as Android Full/Lite validation.
**Owner device:** preserve the known-working Build380 installation; no new APK or physical-device acceptance is claimed by this checkpoint.

**Recent branch work:** PR #215 is merged at `55aec770c2639f39f17dd0978d2c1dfcb1d0f34d`. PR #337 contains the docs freshness gate; its latest checkpoint refresh triggered a new exact-head Docs/Continuity/Full-Lite run set, so prior-head results are not current. PR #338 parser selective-port head `95b98140603b9af051446cc0ce07e0d06924c556` has Docs/Continuity pass and Full/Lite running. PR #336 SMS role/permission test child is merged into #283 at `875d8046f440fb1d3ba4dc346060142642faf4fd`; #283's new exact-head gates are running. PR #309 is closed as superseded; PR #306 must not be merged wholesale.

The dated integration queue and build records below this current checkpoint are historical audit records unless explicitly superseded by a later dated checkpoint. They must not be used as current branch or build status.

---


# NOUS Roadmap v2 — Build System That Cannot Drift

**Status:** canonical roadmap; it supersedes the archived `NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md` checkpoint stack and coordinates with `README.md`
**Last synchronized against main:** `7d06a77497857bd26da3e9e8b5d0810e89c4528c` (2026-12-16)
**Owner:** repository owner
**Rule of this document:** a rule that has no enforcement mechanism is deleted, not written down.

## Historical integration order — 2026-12-16 (retained for audit; superseded by the live checkpoint above)

**Verified release baseline:** Build378 / 1.10.324 / versionCode 378 / app source b3f969c62f8faea92257b52856cb43a7dbda673f. Full/Lite APK hashes and sizes are recorded in agent-state.json. No Build379 mainline artifact or physical ARM64 acceptance is verified.

**Current main before this roadmap commit:** ace2447c657174fc4161f5a4b795c34554a43a63. Main docs hygiene 49685054763 and recovery snapshot 49685054826 passed on parent d0e58d96ee2be1083b27fd0335f76904f5f92b32. The continuity gate must be verified on the resulting documentation commit; never infer success from a previous SHA.

1. **PR #204 — combined security/restore candidate.** Exact head 440d28c0885295b76febd6d562bcd5cfdceb038f; 54 ahead / 24 behind main. Docs hygiene 49699092307 and continuity 49699092247 passed; Android Full/Lite 49699092316 is running; process-death/no-replay 49699092336 passed. A test expectation defect was fixed: the restore policy uses Kotlin require() and therefore throws IllegalArgumentException, not IllegalStateException. PR #195 and #200 are superseded and must not be merged separately. Reconcile current-main commits and rerun all exact-head gates before merge.
2. **PR #205 — Gradle bootstrap and recovery infrastructure.** Exact head 8ff45d450813f8ed5fdfab4d5f593e10eb2a9275; 55 ahead / 20 behind main. Exact-head Linux bootstrap 49698971323, Windows bootstrap 49698971199, docs hygiene 49698971238 and continuity 49698971270 passed. POSIX installer lock now records the real PID; Windows response-body reads enforce a single deadline through per-read timeouts; verified-cache backup cleanup is outside the rollback block. Android run 49698971281 is on attempt 2 after attempt 1 could not resolve the external CycloneDX Gradle plugin marker; process-death run 49698971277 is queued. Earlier process-death attempt on older head failed due emulator Android system-service startup/foreground probe instability, not a proven NOUS assertion. Three current review threads were resolved after fixes; fresh independent review and exact-head Android/process-death evidence remain required. PR #201 is superseded.
3. **PR #199 — parser/research integrity.** Head 6a01e1395d7212dcb689efd45cfadd7b53f606e3; 121 ahead / 102 behind. No exact-head CI evidence. Preserve HTML/CDATA, malformed-input safe-prefix and bounded archive extraction changes, but port/reconcile the smallest scope against current main; do not merge the historical branch wholesale.
4. **PR #203 — GUI progressive disclosure and provider provenance.** Head 373a990a3425af20c983a007b5bbfe6810eeb308; 72 ahead / 102 behind; GitHub reports mergeable=false / dirty; all 9 review threads are resolved, but the latest provider-label sink fix has no exact-head CI. Port only minimal chat-first UI and truthful upstream-provider attribution changes onto current MainActivity. Preserve uncluttered navigation; require accessibility and physical ARM64 visual acceptance.
5. **Superseded workstreams.** PR #195/#200 remain Draft/superseded by #204; PR #201 remains Draft/superseded by #205. Keep them closed out only after their replacement candidate has passed, merged and been validated on main.

**Merge gate:** exact-head Full/Lite tests, lint, R8/APK evidence, process-death/no-replay, docs hygiene, continuity, fresh independent review and current-main reconciliation are mandatory. Resolved inline comments are not approvals. Branch-protection read returned GitHub API 403; confirm approval requirements through authorized repository settings. Do not claim branch protection was verified or changed.

**Parallel-work rule:** keep #204/#205 CI moving while independently reviewing #199/#203, research compatibility warnings, and maintain the handoff/ledger. Never wait idle for one workflow and never create a branch that is left unvalidated.

## 1. Why the previous process failed

Five root causes. Each one is a design error in the process, not a lapse in effort.

| # | Root cause | Evidence | What it produced |
|---|---|---|---|
| R1 | Rules were obligations in prose, not gates in machines | Branch protection has no required checks; PRs #139/#141/#142 each merged 6–8 s after opening | "Verified" claims that nothing verified |
| R2 | `main` was declared documentation-only, so code lived on branches | Old roadmap: "Main owns documentation and coordination only"; 264 branches besides main, 22 with zero commits ahead | 253–265 branch inventories, rebase/port cycle, no releasable trunk |
| R3 | Status was hand-written per build | 99 of last 300 commits are `docs:`; README wrong in 4 measurable ways within hours | Documentation churn that consumed the time it was meant to protect |
| R4 | No immutable artifacts | No tags, no releases; artifacts expire in 30–90 days; `versionCode` fixed at 335 while labels reached Build377 | Build numbers that resolve to nothing; evidence that evaporates |
| R5 | One file held the whole app | `MainActivity.kt` 11,441 lines; every open security PR edits it | Guaranteed conflicts, untestable logic, three competing vault fixes |

The old roadmap also carried good ideas — Free Only, owner authorization, evidence over assertion, device acceptance separate from CI. Those survive below. What does not survive is the checkpoint-preparation habit, the branch-per-build model, and documentation as the source of truth.

---

## 2. Operating model

Four decisions replace the old process. Everything in Section 3 follows from them.

**M1 — Trunk-based, always releasable.** `main` is the only long-lived branch and it must always build, test and ship. Work happens on short-lived branches (target: under 3 days, one PR, one concern). No branch is named after a build number. No branch is a documentation channel. If a change cannot merge within a few days, it is split, not parked.

**M2 — Releases are the source of truth.** Every shipped state is a signed tag `vX.Y.Z` with `versionCode` bumped, plus a release carrying the APK, its SHA-256, the SBOM and the source archive. Anything not in a release is not claimed. Prose never describes a build that has no tag.

**M3 — Status is generated, not written.** CI publishes: latest green commit on `main`, current `versionCode`, open PR queue, check status, branch count. Nobody hand-writes current state. Hand-written status files are deleted.

**M4 — Decisions are recorded once, in one place.** Durable trade-offs go to `docs/decisions/NNNN-slug.md`. Change notes go in release bodies. The repo keeps a small number of documents and keeps them true.

Corollary: **the documentation rule ("every change updates six documents") is repealed.** It is replaced by: every merge updates code and tests; every release updates the release body and, if a trade-off was decided, one decision record.

---

## 3. Rules and what enforces them

### 3.1 Repository and CI

| Rule | Enforced by | Current state |
|---|---|---|
| `main` requires the `build` and `process-death` checks, up to date, no bypass for routine merges | Branch protection / ruleset | Missing — add |
| Reviews are dismissed on new pushes; conversations must resolve | Branch protection | Missing — add |
| CI runs the repo's own entry point (`./gradlew`), not ambient `gradle` | `build.yml` uses `./gradlew`; commit `gradle-wrapper.jar` or document the bootstrap | Missing — fix |
| No workflow may push to `main` | Remove `publish` job's `git push` in `penpot-readonly-plugin.yml`; review any workflow with `contents: write` | Violated |
| Default workflow token is read-only and cannot approve PRs | Org/repo Actions settings | Violated (`write`, approve allowed) |
| Actions must be SHA-pinned and restricted to an allowlist | `sha_pinning_required: true`, `allowed_actions` reduced | Unenforced |
| Every push to `main` produces a green build or is reverted | Branch protection + a revert-by-default habit | Not enforced |
| No check may assert on literal source text | Ban patterns like `ci/verify_committed_source.py`'s composable-name and AGP-version greps; assertions test behaviour | Violated |

### 3.2 Security

| Rule | Enforced by | Current state |
|---|---|---|
| Fail closed on unreadable credential, journal or backup state | A test per store: init failure, decrypt failure, truncation, wrong AAD — each must throw, never return empty | Violated (`loadProviderKeys`) |
| Every security invariant names its test | `docs/decisions/` invariant list links test path; PR template requires it | Missing |
| Signing material and third-party tokens are environment-scoped, never repo-scoped | Actions environments with required reviewers; delete unused secrets | Violated (7 repo secrets, 3 orphaned Dropbox) |
| A secret with no consumer is deleted within one week | Monthly secret inventory check; CI job lists secret names and fails on allowlist mismatch | Missing |
| Credential-bearing HTTP has one policy object | Single client factory; no second HTTP stack without the same redirect/credential policy | Two stacks (OkHttp + Ktor) |
| Update installs require a published digest | `AppUpdateManager` rejects no-digest unless owner explicitly overrides | Not required |
| Untrusted content is data, never instruction | Tool calls authorized by app policy, not model text; injection trajectory tests for web/screen content | Partially designed, untested |
| High-consequence modules have tests before feature work resumes | `PhoneCommandExecutor`, `NousAccessibilityControlService`, install path | Zero tests today |

### 3.3 Code shape

| Rule | Enforced by | Current state |
|---|---|---|
| No source file over 2,000 lines; no new file over 800 | `ci/check_source_limits.py` in CI with a shrinking allowlist for existing offenders | Violated, unenforced |
| UI composables do not hold credentials or authorization state | Review checklist + the gate lives in a non-UI module with its own tests | Violated (`MainActivity`) |
| Owner/authorization state has exactly one owner object | One controller; UI reads it, never mirrors booleans | Three copies |
| Risky logic is unit-testable without an Activity | New code in plain Kotlin objects; Robolectric only at the Compose boundary | Not the norm |
| Dependencies change through a version catalog, one upgrade per PR | Catalog + Dependabot grouping; size budget gate stays | No catalog, no Dependabot |
| R8 keep rules are justified per line | Keep-rule diff requires a `-printusage` reference in the PR | Broad keeps |

### 3.4 Documentation

| Rule | Enforced by | Current state |
|---|---|---|
| No dated status documents; no per-build handoffs | Delete the families listed in Section 8; a `docs` CI check rejects `*_STATUS_*`, `*_HANDOFF_*BUILD*`, `*_BRANCH_INVENTORY_*`, `RESUME_READ_ORDER*` | ~100 files in `docs/` |
| At most one roadmap, one README, one project map, one security checklist | Same check: fail on a second file matching those roles | Duplicated |
| Release body is the only changelog | Release workflow template | No releases |
| Decision records are append-only | `docs/decisions/` numbering check | None exist |

---

## 4. Phases

Each phase has a hard entry condition and measurable exit criteria. Do not start the next phase early; the failure mode being fixed is exactly "start everything in parallel".

### Phase 0 — Stop the bleeding (week 1)

Goal: `main` becomes trustworthy and nothing unverified ships.

Work:
1. Merge one vault fix (#146), close #149/#150, carry their extra assertions forward as issues. Add the four fail-closed tests.
2. Add required checks, stale-review dismissal, conversation resolution.
3. Read-only default token, approve-reviews off, SHA pinning required, allowed-actions reduced.
4. Delete the three Dropbox secrets; move signing secrets to a `release` environment.
5. Remove the workflow push to `main`; switch CI to `./gradlew`.
6. Tag the current known-good commit and publish the release with APK hashes and SBOM.

Exit criteria:
- A red or missing check blocks merge without an explicit bypass.
- `loadProviderKeys` has no path returning empty on failure, proven by tests.
- No workflow holds `contents: write` on `main`.
- One release exists with a verifiable asset.

### Phase 1 — Trust floor (weeks 2–3)

Goal: the security claims become executable.

Work:
1. Characterization tests for `PhoneCommandExecutor` (confirm-vs-act paths) and `NousAccessibilityControlService` (allowlist denials, audit records).
2. Consolidate owner/authorization state into one controller; delete mirrored booleans.
3. Require update digests on the non-interactive install path.
4. Single HTTP policy object; wrap or remove the second stack.
5. Prompt-injection trajectory tests: web page text and screen text that attempts tool use must not authorize anything.
6. `docs/decisions/0001-security-invariants.md` listing each invariant and its test path.

Exit criteria:
- Every invariant in the decision record maps to a passing test.
- No high-consequence module has zero test references.
- No duplicated authorization state.

### Phase 2 — Architecture extraction (weeks 3–6)

Goal: the app stops being one file.

Order matters; the vault and authorization work must land first or conflicts compound.

1. Extract session/credential state out of `MainActivity` into the existing controller (no behaviour change).
2. Extract TTS/audio host.
3. Split per-destination composables; introduce a screen-level state holder per destination.
4. Introduce `ci/check_source_limits.py` with an allowlist that only shrinks; no new violations.
5. Narrow R8 keeps using existing `-printusage` output; re-measure APK budgets.

Exit criteria:
- No file over 2,000 lines.
- `MainActivity` under 1,500 lines and contains no storage or crypto calls.
- Source-limit check fails the build on a new 900-line file.
- Lite APK within budget after keep-rule narrowing or a documented decision to keep the budget.

### Phase 3 — Distribution decision gate (week 6, blocking)

Goal: decide what this product is allowed to do, before building more of it.

Two viable answers, pick one and record it as a decision:

- **Sideload-first.** Keep SMS, call, install-packages and accessibility. Then the requirements are: signed-update story with digests, public threat model, explicit "installing an APK grant is a root-equivalent trust decision" warning, no store listing claims.
- **Play-first.** Drop `READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `REQUEST_INSTALL_PACKAGES`, and reduce accessibility to declared accessibility use. Then the assistant loses phone automation and the roadmap must say what replaces it.

Exit criteria: `docs/decisions/000X-distribution.md` exists; `AndroidManifest.xml` matches it; README states distribution honestly.

Do not resume feature expansion before this gate.

### Phase 4 — Capability work (post-gate)

The product direction from the previous roadmap is preserved, re-sequenced against the gate:

1. **Provider intelligence** — Free Only enforcement, catalog-grounded eligibility, quota-source distinctions. Already largely built; needs the test and decision record trail.
2. **Agent execution** — durable tasks, idempotency, checkpoints, owner approval. Keep the app-owned tool registry and exact-action approval; add injection trajectory coverage.
3. **Interface** — minimal conversation-first, Work Center behind disclosure. Now extracted, so it can change without touching security code.
4. **Local inference** — Lite/Full split, size budgets, energy and startup measurement.
5. **Release engineering** — provenance attestation, dependency verification, reproducible artifacts. Moves earlier if Phase 0 review shows a supply-chain gap that matters more than features.

---

## 5. Product direction (retained)

NOUS is a local-first, free-first personal assistant that reasons, researches and carries out owner-authorized work, with a transparent Work Center and owner-controlled security. Free Only is the default; paid services need explicit owner approval. No "hack-proof" claims; defense in depth with evidence.

What changes is the claim discipline: a capability is "in the product" when a release contains it and a test proves its boundary. Not when a status file says so.

---

## 6. Additions worth making now

These were not in the previous roadmap and matter given what the app is.

1. **Prompt injection is the primary agent risk.** The app reads web pages, documents and screen text, then acts. App-owned tools plus approval is the right shape, but the boundary must be tested with adversarial content, and tool authorization must never be derivable from model output. Add a decision record and trajectory tests in Phase 1.
2. **Licence.** A public repo with no `LICENSE` is all-rights-reserved; "all free" is not legally true. Choose a licence in Phase 0, or make the repo private. This also determines whether contributions are possible.
3. **Vulnerability disclosure.** Add `SECURITY.md` with a private reporting route. An app with SMS and accessibility access will receive reports; without a route they go public.
4. **Diagnosability without leakage.** The codebase logs almost nothing (`android.util.Log` appears once), which makes device acceptance and field bugs hard to triage. Add a redacted structured logger with an explicit "never log credentials, message bodies or screen text" rule and a test for the redactor.
5. **Backup format versioning.** The v4 envelope accepts a KDF iteration range. Record the compatibility policy and a forward path (v5) before a second format exists, so restores never become guesswork.
6. **Secret inventory and rotation dates.** The audit found live credentials with no consumer. Add rotation dates to the secret policy; an unrotated signing key with no recorded owner is an incident waiting for a trigger.
7. **Metrics over narrative.** Leading indicators catch drift before it becomes another audit: PR age, check bypass count, branch count, files over limit, docs files added, secrets without consumer, tests per high-risk module.

---

## 7. Metrics and thresholds

Collected by CI into one generated status page. Breach is a review trigger, not a crisis.

| Metric | Healthy | Act when |
|---|---|---|
| PRs merged with a red/missing required check | 0 | Any — revert or fix forward same day |
| PR open age (p75) | under 3 days | over 7 days — split or close |
| Remote branches | under 15 | over 30 — prune zero-ahead and stale |
| Files over 2,000 lines | decreasing | any increase — block |
| High-risk modules with zero test references | 0 | any — block feature work |
| Secrets without a consumer | 0 | any — delete within a week |
| Docs files added per month | 0–2 | over 5 — something is being narrated instead of tested |
| Time from tag to release asset | under 1 day | over 3 days — release path is broken |
| Checks cancelled/failing on `main` | 0 | any on `main` — stop merging |

---

## 8. Documentation system

**Keep** (four roles, one file each):
- `README.md` — what it is, how to build and test, where decisions live, distribution status. Under 150 lines.
- `docs/ROADMAP.md` — this document.
- `docs/PROJECT_MAP.md` — module boundaries and ownership. Regenerated when structure changes.
- `docs/SECURITY.md` and `docs/decisions/` — invariants, threat model, one file per trade-off.

**Delete or archive to a single `docs/archive/` folder, then stop referencing:**
- `NOUS_BUILD*_STATUS*.md`, `NOUS_STATUS_*`, `NOUS_BUILD239/240/241_STATUS.md`
- `NOUS_MASTER_HANDOFF*.md` and every `*_HANDOFF_*BUILD*` / `*_HANDOFF_2026-*` variant
- `NOUS_BRANCH_INVENTORY_*` (all dated copies) and `NOUS_GITHUB_CLEANUP*`
- `NOUS_RESUME_READ_ORDER_*`, `NOUS_SESSION_LOG_*`, `NOUS_ARTIFACT_VERIFICATION_*`
- `NOUS_README_HISTORICAL_CHECKPOINTS_*` and the checkpoint stack at the top of the old roadmap
- `NOUS_DOCUMENTATION_COMPLETENESS_DIRECTIVE_*` (superseded by Section 3.4)

**Convert** design/research docs worth keeping into decision records or delete them; a research note that changed no decision is not a durable artifact.

**Rule:** if deleting a document would lose information someone needs, that information belonged in a test, a decision record or a release body.

---

## 9. One-time migration checklist

Ordered; each step is independently verifiable.

1. Land Phase 0 items 1–5 as five small PRs, each with green required checks (the first merges will need a temporary owner bypass — record them).
2. Create the release tag and publish the first release.
3. Move surviving documents into the four roles; archive the rest in one commit; add the `docs` filename check.
4. Add `LICENSE`, `SECURITY.md`, `CODEOWNERS`, PR template, issue templates.
5. Add Dependabot, CodeQL, dependency-review, SBOM scan.
6. Prune branches: zero commits ahead of `main`, no open PR, older than 14 days. Do it from the CLI; keep `archive/build178-*` and any branch with unmerged unique commits until ported or explicitly abandoned.
7. Close the PRs superseded by Phase 0 work, with a one-line reason (they are preserved by branch, not by prose).
8. Publish the generated status page and remove status updates from PR bodies.

---

## 10. Open risks

| Risk | Why it matters | Where handled |
|---|---|---|
| Accessibility + SMS + install permissions | Root-equivalent surface; store-incompatible | Phase 3 gate |
| Untrusted web/screen content driving tools | Injection, exfiltration | Phase 1 trajectory tests |
| Signing key in repo-scoped secret | Any workflow can read it | Phase 0 item 4 |
| Vault silent-empty on main today | Credential loss, overwrite of recoverable state | Phase 0 item 1 |
| God file blocking every security fix | Conflicts, no tests | Phase 2 |
| Distribution undecided | Roadmap and permissions contradict | Phase 3 |
| No licence | "Free" unenforceable, contributions unclear | Phase 0/section 6 |

---

## Appendix A — PR template

```
## What and why
(one paragraph, link the issue)

## Scope
- Files in scope:
- Explicitly out of scope:

## Security invariants touched
- Invariant:
- Test that proves it:

## Verification
- [ ] Full + Lite unit tests
- [ ] Lint
- [ ] R8 minify
- [ ] Lite APK within 29,360,128 bytes
- [ ] Process-death (if durable state touched)
- [ ] Device check (if UI or permissions touched) — device, Android version, result

## Rollback
(revert commit / feature flag / no data migration)
```

## Appendix B — Release checklist

- [ ] `versionCode` and `versionName` bumped in one commit
- [ ] Required checks green on the tagged commit
- [ ] Tag `vX.Y.Z` signed, pushed
- [ ] Release assets: Full APK, Lite APK, `SHA256SUMS`, SBOM, source archive
- [ ] Release body: user-visible changes, security changes, known issues, upgrade notes
- [ ] Decision records referenced from the release body, if any were added
- [ ] Device acceptance recorded (device, OS, result)

## Appendix C — Decision record template

```
# NNNN — Title
Status: proposed | accepted | superseded by NNNN
Date:
Context: (what forced a decision)
Decision: (what we will do)
Alternatives rejected: (and why)
Consequences: (what becomes harder, what becomes possible)
Enforced by: (test path, CI check, or setting)
```

## Appendix D — CI jobs the repo should have

1. `build` — tests, lint, R8, APKs, size budgets, SBOM (exists).
2. `process-death` — durable state recovery (exists, currently red; repair or drop its claims).
3. `supply-chain` — SBOM scan, dependency verification, secret-name allowlist.
4. `source-limits` — file size and banned patterns.
5. `docs-hygiene` — banned filename families, single-role documents, link check.
6. `release` — tag-triggered, produces signed artifacts with checksums and attestation.
