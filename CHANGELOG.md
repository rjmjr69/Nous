# Changelog

Notable project changes are recorded here. Entries describe source changes known to have been made; they do not imply that a build passed CI or was verified on a device unless explicitly stated.

## Unreleased

### Build215 — verified CI build
- Added an owner/guest/session-bound OpenRouter read-only tool-loop coordinator with bounded calls and output, exact model pinning, cancellation and transcript integrity protections.
- Preserved signed/encrypted OpenRouter reasoning details across assistant tool-call transcripts and retained tool definitions for final synthesis while disabling further tool selection after the call budget is exhausted.
- Hardened Canvas/social WebViews and Android backup-rule allowlists.
- Run #568 passed source validation, APK compilation, 213 unit tests, CodeQL, Android Lint and artifact upload.

### Build216 — verified CI build
- Fail closed under Free Only when the provider API account's billing tier is unknown; model-name flags alone are not proof of a free account.
- Corrected the secondary Gemini fallback so it cannot bypass Free Only classification.
- Pin the DNS addresses validated for research source previews to the actual HTTP connection; revalidate every redirect and enforce an overall request timeout.
- Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, Android Lint and artifact upload. Debug APK SHA-256: `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.


## 1.10.136 — Build 182

- Hardened provider routing so paid routes remain blocked unless **Allow Paid Fallback** is explicitly enabled, even if **Free-Tier Only** is switched off.
- Added credential-aware failover to avoid retrying alternate models after a provider rejects its API key.
- Classified Gemini quota exhaustion, unavailable models, and transient network failures for safe fallback.
- Corrected streaming requests to use the selected routing mode's computed route order and options.
- Added regression coverage for paid authorization, missing credentials, Gemini error classification, and fallback.
- Corrected CI source packaging and produced the patched Build 182 source archive.
- **Validation:** GitHub Actions run 268 succeeded; 21 test suites, 80 tests, 0 failures, 0 errors, 0 skipped. Debug APK generated. Physical-device validation remains pending.


- Repository documentation and contribution guidance.
- GitHub issue and pull-request templates.
- Clearer CI/build-status and release-signing guidance.

## 1.10.132 — Build 178

- Packaged source baseline recorded in the repository as `NOUS-v1.10.132-Build178.zip`.
- Prior source maintenance notes for this archive:
  - Moved Compose state declarations into the `NousApp()` composable.
  - Restored the `@Composable` annotation immediately before `NousApp()`.
  - Corrected the memory-store facts key reference from `KEY_FACTS_JSON` to the existing `KEY_FACTS` constant.
- **Validation status:** archive integrity had been checked previously; a successful Gradle build and physical-device verification are not established by this changelog entry. Consult GitHub Actions for current results.

### Build216 — verified CI build
- Fail-closed Free Only account-billing classification; unknown account billing cannot route automatically.
- DNS-pinned source-preview fetches with per-redirect validation and a shared 20-second request deadline.
- CI run #569 passed 213 unit tests, CodeQL analysis and advisory Android Lint.
- Debug APK SHA-256: `0db1f0ce82823ebf143327bde2065ab3efa1e8c4fbd1a2199ddc79ead5dd21df`.

### Build217 — integrated validation in progress
- Notification reply handles are bounded, expiring and one-shot; removal/disconnect cleanup is enforced.
- Reply sends require a fresh exact owner-session check at the PendingIntent boundary; scheduled heartbeat skips private processing while locked/guest.
- Integrated run #579 passed all source validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact uploads. Debug APK SHA-256: `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

### Build218 — strict OpenRouter tool-batch validation (in progress)
- Reject malformed or over-limit tool-call batches as a whole; no truncation, silent skipping, index clamping or partial execution.
- Strict streaming/non-stream JSON object validation; coordinator independently validates arguments before any handler runs.
- Run #581 passed Build214–218 source validation and idempotency. CodeQL initialization succeeded; APK build, tests, Android Lint and artifact upload remain pending.


### Build222 — production agent task recovery (CI pending)
- Connect the existing encrypted checkpoint recorder to the production task executor.
- Add once-per-process interrupted-task recovery, owner/guest gating, Tasks bottom-navigation screen and recovery-note dismissal.
- No automatic resume/retry, no replay, and no persistence/restoration of approvals, credentials, tool arguments or tool outputs.
- Local source validator: 10/10 checks passed against the exact Build221 source archive. Android compilation, unit tests, CodeQL, Android Lint and device verification are pending CI.


### Build222 refinement — Keystore threading
- Move recovery and production executor checkpoint persistence to `Dispatchers.IO` so synchronous Keystore-backed cryptography and preference commits do not block the UI thread.
- Add a static validation check for the IO dispatch boundary. CI must re-run before the Build222 APK is considered final.


### Build222 — CI verified
- Commit `f0ea15a2d9c5cfc7daeac4eaf6cd87cd7f10bec2`; run #588 passed APK build, unit tests, CodeQL and Android Lint.
- Source validator passed 11/11 checks, including IO dispatcher boundary.
- Debug APK SHA-256: `c25f20775707365c35c0b7b5710df923374caec93672d54742277e442f7b464e`; size 46,061,554 bytes (43.93 MiB).
- Physical-device lifecycle/Keystore acceptance remains outstanding; APK is not release-signed.
- Added legacy-build retention policy: 50-versionCode milestones, rolling 10 milestone sets, permanent x01 anchors and useful-build fallback exceptions.
