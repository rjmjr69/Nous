# NOUS — Build and CI History
**Last updated:** 2026-12-02  
The detailed current state and next actions are in docs/NOUS_MASTER_HANDOFF.md.

| Milestone | Branch / run | Result | Notes |
|---|---|---|---|
| Build194 | Historical primary development | Success; 103 tests passed | Smart fallback ordering; OpenRouter actual-provider/model reporting verified on device. |
| Build195 | Historical primary development | Success; 109 tests passed | OpenRouter local usage ledger and monthly budget guard; not a concurrency-safe pre-request reservation system. |
| Build197 | Historical primary development | Success; 111 tests passed | System Backup v2 and Gemini diagnostics foundation. |
| Build198 | Historical primary development | Success; 111 tests passed | System Backup v3, AES-256-GCM/PBKDF2, backup history and selective restore. Temporary debug certificate differs from later development signing. |
| Build199 | Run #381 | APK compiled; test stage failed | Maven Central HTTP 429 blocked dependency resolution during tests; source compile succeeded. |
| Build200 patch attempt | Run #383, ID 46829106549 | Failed before compile | First-launch restore patch failed version metadata check against selected source archive. |
| Build200 correction | Run #385, ID 46830896213 | SUCCESS | Corrected patch/version check; workflow and APK completed. First-launch restore still needs device validation and shared format-aware import path. |
| Build201 guest foundation | feature/guest-agent-foundation, run #387, ID 46845884305 | SUCCESS | GuestSessionManager and tests added; versionName 1.10.155 / versionCode 201. APK 45,783,114 bytes; SHA-256 7651cb4fe5c91ba3c18301333a463e8c3432e62ff3af70608045d819abac3f32. Artifact was mislabeled Build200. |
| Intermediate Build201 attempt | Run #386, ID 46845851248 | Cancelled | Superseded by corrected run #387. |

## Direct workflow links
- Build200 failed patch: https://github.com/rjmjr69/Nous/actions/runs/46829106549
- Build200 successful correction: https://github.com/rjmjr69/Nous/actions/runs/46830896213
- Build201 guest foundation: https://github.com/rjmjr69/Nous/actions/runs/46845884305

## Build201 contents and caveats
- GuestSessionManager.kt: process-local session, owner-approval argument, 5-minute to 8-hour duration, expiry, revocation, authorization decision.
- GuestSessionManagerTest.kt: owner approval, expiry, allowed low-risk capabilities, blocked owner/sensitive operations, revocation, non-persistence, invalid duration.
- The manager is not yet wired into app lock UI, data repositories, persistence, or trusted tool dispatch. It is not a complete guest mode.
- Workflow artifact label is stale/misleading (NOUS-Build200-debug-APK-run-387) even though the source patch sets Build201 versionName/versionCode. Fix artifact naming.
- Workflow log confirms Gradle build and test tasks completed successfully, but exact test count was not extracted. Do not claim a count without inspecting reports.

## Operational rules
- Inspect workflow job steps and logs, not only run titles.
- Record cancelled runs as cancelled, not failures or successes.
- Record patch success separately from Android compile, unit tests, APK upload, and real-device verification.
- Record APK SHA-256 and signing certificate fingerprint separately.
- Do not ask the owner to install an APK until version, artifact contents, package ID, and signing fingerprint are verified.
- Never recommend uninstall/data-clear without a verified external backup.


## 2026-12-02 — Build200 corrected stability build verified

- **Build:** NOUS 1.10.154 / versionCode 200.
- **Branch:** `chatgpt-write-access-test`.
- **Workflow:** [Run #392](https://github.com/rjmjr69/Nous/actions/runs/46849274473) — SUCCESS.
- **Commit:** `79b11ca46f85abf09e6b5defa85451e21418a9d9`.
- **Source patches:** Build183–188, Build191, Build192–197, Build198 selective backup/restore, Build200 first-launch restore flow, and the restored Build189 owner-only access patch.
- **Tests:** 30 suites; 114 tests; 0 failures; 0 errors; 0 skipped.
- **APK artifact:** `NOUS-v1.10.154-Build200-debug-APK-run-392`; extracted APK size 45,799,498 bytes (43.68 MiB).
- **APK SHA-256:** `466763240312de46cd6a2ed6b2b4c7fa33749e9bafcb3706fa98272e0c121057`.
- **Signing:** NOUS development signing certificate; SHA-256 fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`. Matches the expected Build199 development certificate. It is not a release-signed APK and differs from Build198's temporary runner certificate.
- **Source verification:** Packaged source confirms versionCode 200 / versionName 1.10.154, OwnerAccessController.kt, OwnerAccessGate, Lock NOUS UI, and PhoneCommandExecutor owner-session guard.
- **Status:** CI, unit tests, APK creation, artifact naming, APK hash, source version, and signing fingerprint verified. Device-level owner PIN/recovery, first-launch restore, and install/upgrade acceptance remain pending.
- **Artifact ID:** `15587229468`; source artifact ID `15588577120`; diagnostics artifact ID `15586994711`.
- **Important install note:** Build200's signing fingerprint matches Build199, not Build198. Preserve a verified backup before changing installation state.


## 2026-12-02 — Build201 guest-session foundation verified

- **Build:** NOUS 1.10.155 / versionCode 201.
- **Branch:** `feature/guest-agent-foundation`.
- **Workflow:** [Run #393](https://github.com/rjmjr69/Nous/actions/runs/46849279241) — SUCCESS.
- **Commit:** `c54cd1be899f8ce4c3525a7014974e7498d700d1`.
- **Source patches:** Build183–188, Build191, Build192–197, Build198 selective backup/restore, Build200 first-launch restore flow, Build201 guest-session foundation, and Build189 owner-only access applied after all other source patches.
- **Tests:** 31 suites; 118 tests; 0 failures; 0 errors; 0 skipped.
- **APK artifact:** `NOUS-v1.10.155-Build201-debug-APK-run-393`; extracted APK size 45,799,498 bytes (43.68 MiB).
- **APK SHA-256:** `ce58b1398050ae7acb7a31c32427d789508111c5e68f0282447f8087b1317e68`.
- **Signing:** NOUS development signing certificate; SHA-256 fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`. Matches Build199 and Build200 development signing identity; not a release signature.
- **Source verification:** Packaged source confirms versionCode 201 / versionName 1.10.155, `GuestSessionManager.kt`, its test suite, `OwnerAccessController.kt`, owner access gate, and PhoneCommandExecutor owner-session guard.
- **Important scope limitation:** GuestSessionManager is only a process-local foundation. It is not yet integrated into owner-granted UI, conversation-store isolation, memory access, tab restrictions, or the trusted tool dispatcher. Do not describe Build201 as complete guest mode.
- **Status:** CI, unit tests, APK creation, artifact naming, APK hash, source version, and signing fingerprint verified. Guest feature integration and device acceptance remain pending.
- **Artifact ID:** `15587258835`; source artifact ID `15586794266`; diagnostics artifact ID `15586884202`.
- **Next:** Integrate guest sessions end-to-end, then proceed to the trusted agent execution engine.


## 2026-12-02 — Build202 end-to-end guest integration verified

- **Build:** NOUS 1.10.156 / versionCode 202.
- **Branch:** `feature/guest-agent-foundation`.
- **Workflow:** [Run #403](https://github.com/rjmjr69/Nous/actions/runs/46854186886) — SUCCESS.
- **Commit:** `910c705d16c8f7b2a8dbd638aa5614a54e0d2f41`.
- **Source patches:** Build183–188, Build191, Build192–197, Build198 selective backup/restore, Build200 first-launch restore, Build201 guest foundation, Build189 owner security, Build202 guest integration.
- **Tests:** 32 suites; 124 tests; 0 failures; 0 errors; 0 skipped.
- **APK artifact:** `NOUS-v1.10.156-Build202-debug-APK-run-403`; APK size 45,815,882 bytes (43.69 MiB).
- **APK SHA-256:** `b1f2246420f9ae6ba4f7a15fe4b1236dc4745b8ce36829564a1f12a6ed5e9c8d`.
- **Signing:** NOUS development signing certificate; SHA-256 fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`. Matches Build199, Build200 and Build201. Not a release signature.
- **Source verification:** Packaged source confirms version 1.10.156 / 202, `GuestSessionManager`, `OwnerDataAccessGate`, conversation-store read/write enforcement, owner backup auto-mirror guard, guest-session UI/lifecycle logic, and `AgentToolRegistry` requiring `GuestSessionManager`.
- **Guest restrictions:** Guest sessions are temporary, owner-approved and revocable; chat-only; owner history and store operations blocked; guest conversation persistence and adaptive analytics blocked; attachments/image generation/device context/agent tools hidden or blocked; Free Only routing forced and paid routes disabled. Owner grant dialog warns that configured free-tier provider keys may be used and free quotas consumed.
- **Backup protection:** Auto-mirror is now gated on authenticated owner access so a guest-visible empty conversation list cannot overwrite the owner's encrypted backup.
- **Size report:** APK 43.69 MiB; native libraries 21.65 MiB (49.6% of stored ZIP contents); DEX 20.17 MiB stored (46.2%); resources 1.77 MiB. The 21.64 MiB `liblitertlm_jni.so` remains the largest single entry.
- **Build delta:** +16,384 bytes versus Build201 debug APK (45,799,498 bytes). This is a debug APK comparison, not optimized release size.
- **Device acceptance pending:** Install/upgrade, owner PIN/recovery, guest grant, countdown, background auto-revocation, manual revocation, owner-data isolation and backup preservation still need physical-device acceptance. Do not ask the owner to uninstall/clear data without verifying backup and certificate state.
- **Artifacts:** APK artifact ID `15589653865`; source artifact ID `15590976087`; diagnostics artifact ID `15590667678`.
- **Status:** CI, unit tests, APK creation, artifact name, APK hash, packaged source/version, and signing fingerprint verified. Feature is code-integrated; device acceptance remains pending.
- **Next:** Begin Phase 2 trusted agent execution engine using docs/NOUS_AGENT_EXECUTION_DESIGN.md; retain Build202 APK as the guest-session baseline.


## 2026-12-02 — Build200 stability rerun with automated APK size report

- **Build:** NOUS 1.10.154 / versionCode 200.
- **Branch:** `chatgpt-write-access-test`.
- **Workflow:** [Run #399](https://github.com/rjmjr69/Nous/actions/runs/46853437762) — SUCCESS.
- **Purpose:** Validate the new APK-size reporting step on the stable Build200 branch.
- **Tests:** 30 suites; 114 tests; 0 failures; 0 errors; 0 skipped.
- **APK:** 45,799,498 bytes (43.68 MiB).
- **APK SHA-256:** `466763240312de46cd6a2ed6b2b4c7fa33749e9bafcb3706fa98272e0c121057` (identical to Run #392).
- **Size report:** `diagnostics/apk-size-report.md` generated and attached to diagnostics artifact ID `15590151773`. Breakdown: native libraries 21.65 MiB (49.6%); DEX stored 20.14 MiB (46.2%); Android resources 1.77 MiB (4.1%); other 0.06 MiB.
- **APK artifact:** `NOUS-v1.10.154-Build200-debug-APK-run-399`; artifact ID `15589727610`.
- **Status:** Stability rerun and automated size-report pipeline verified.


## 2026-12-02 — Build203 scoped approval and task-state foundation verified

- **Build:** NOUS 1.10.157 / versionCode 203.
- **Branch:** `feature/guest-agent-foundation`.
- **Workflow:** [Run #405](https://github.com/rjmjr69/Nous/actions/runs/46856047385) — SUCCESS.
- **Commit:** `7f0db439fbcd9ec9997137a99005d2c73dba74d2`.
- **Tests:** 34 suites; 137 tests; 0 failures; 0 errors; 0 skipped.
- **APK artifact:** `NOUS-v1.10.157-Build203-debug-APK-run-405`; APK size 45,832,266 bytes (43.71 MiB).
- **APK SHA-256:** `75a89448d0a8f9bc0cd8604c5b5d33418e4d58652550d7e927dc266ab258ec87`.
- **Signing:** NOUS development signing certificate; SHA-256 fingerprint `2583B6C750F65D4FF7EEDEA07C0393CDB7864EBF17623C26DDE8424E9C113A33`. Matches Build199–202; not a release signature.
- **Source verification:** Packaged source confirms version 1.10.157 / 203; `AgentApprovalGrantManager.kt`, `AgentTaskStateMachine.kt`, and updated `AgentToolRegistry.kt`; no `userApproved` Boolean remains in the registry.
- **Scoped approval design:** One-time process-local grants bind exact task ID, step ID, tool name, SHA-256 of canonical arguments, risk class, owner-session ID and expiry (maximum 2 minutes). Grants are atomically consumed once; replay, changed arguments/task/tool, expired grants or inactive owner sessions are rejected. Pending grants are bounded and can be revoked.
- **Registry guard:** AgentToolRegistry now requires both GuestSessionManager and an owner-session validator; it checks owner authentication before dispatch and again immediately before invoking a trusted handler. Consequential tools require a scoped grant.
- **Task state machine:** Adds app-owned states for draft, planning, validation, approval wait, ready, running, verifying, completed, partial, failed, cancelled, blocked and needs-user-input; invalid transitions are rejected.
- **Scope limitation:** This is the security/task-state foundation, not a complete agent runtime. No provider-neutral planner/executor, owner approval UI, production registry wiring, real external tools, independent result verifier or durable task recovery is complete yet. Do not enable real side-effect tools until those layers are integrated and tested.
- **Size report:** 43.71 MiB debug APK; native libraries 21.65 MiB (49.6%); DEX stored 20.18 MiB (46.2%); Android resources 1.77 MiB (4.1%). Largest entry remains `liblitertlm_jni.so` at 21.64 MiB.
- **Build delta:** +16,384 bytes versus Build202 debug APK (45,815,882 bytes).
- **Device acceptance:** Build202 guest mode and owner lock/recovery still require physical-device acceptance.
- **Artifacts:** APK artifact ID `15590799487`; source artifact ID `15590829304`; diagnostics artifact ID `15590834363`.
- **Status:** CI, tests, APK creation, artifact name, hash, source version, source inspection, signing fingerprint and size report verified.
- **Next:** Build204 — provider-neutral planner/executor foundation, scoped approval UI handoff, bounded task loop, progress/cancellation and verification; preserve the rule that model output never authorizes or verifies actions.


## 2026-12-02 — Build205 source patch staged; CI dispatch pending

- **Target build:** NOUS 1.10.159 / versionCode 205.
- **Branch:** `feature/guest-agent-foundation`.
- **Patch:** Optional App Lock; automatic owner lock only on Android screen-off when Keyguard reports the phone locked; no owner lock on Activity ON_STOP; App Lock toggle in Settings; backward-compatible enabled default for already PIN-configured installs; new installs are not forced to enable it; guest sessions still expire on background/screen-off; FLAG_SECURE remains active while the owner gate is displayed.
- **Source commits:** `3edd82bdb765093c9f653d0c7acfdf505fcd8f1c` (patch file); `18a384c03619330e5e49c8b9135aff84e7158fe1` (workflow step); `79d27b262377e8e6d2b5d5a06448d60dcec44f33` (screen-lock/guest lifecycle correction).
- **Local verification:** Python patcher syntax check passed; patch applied successfully and idempotently to the captured Build204 MainActivity source snapshot; Build205 version metadata set to 1.10.159 / 205. Kotlin/Gradle CI has not yet run.
- **Workflow status:** No Build205 Actions run is currently associated with the patch commit. The repository workflow supports manual dispatch; a manual Run workflow on `feature/guest-agent-foundation` is required to obtain Gradle/test/APK evidence.
- **APK/artifact/hash/signing:** Not yet available for Build205.
- **Device acceptance:** Pending; specifically test backup restore through Android's OpenDocument picker with App Lock enabled and disabled, plus phone lock/unlock and guest expiry.



## 2026-12-02 — Capability engineering/self-development roadmap approved

- **Owner direction:** When NOUS lacks an add-on or encounters a coding limitation, it should diagnose the gap, find legitimate alternatives, explain what is needed, and proactively research/design/code/test a solution rather than stopping at a bare refusal.
- **Design:** docs/NOUS_CAPABILITY_ENGINEERING_DESIGN.md (new).
- **Planned sequence:** Build205 remains app-lock/backup-restore reliability and requires CI plus device acceptance. Build206 Capability Manager and gap detection; Build207 evidence-backed research and isolated engineering workspace; Build208 isolated build/test/security/supply-chain gate; Build209+ owner-approved module activation, rollback and continuation of the original task.
- **Security/cost:** Autonomous work is limited to bounded research and isolated reversible prototypes. Production install, privileged permissions, OAuth scopes, private-data transfer, paid use, external side effects and consequential actions require explicit owner authorization. No bypass of authentication, quotas, paywalls, licenses, platform security or terms.
- **Verification:** Documentation/design only. No implementation, APK, CI run or feature acceptance is claimed by this entry.
- **Status:** Product requirement and design recorded; implementation queued behind Build205 reliability verification.
