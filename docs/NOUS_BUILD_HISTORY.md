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
