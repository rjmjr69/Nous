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
