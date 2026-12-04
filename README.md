## Build233 run #747 — FULL CI PASSED

- Android build and all unit tests passed: **56 suites / 289 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint completed successfully (findings remain advisory pending baseline review).
- Debug APK: **46,094,322 bytes**.
- APK SHA-256: `2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9`.
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build233-debug-APK-run747.zip`
  - `/NOUS/Builds/Source/Build233-patched-source-run747.zip`
  - `/NOUS/Builds/Diagnostics/Build233-diagnostics-run747.zip`
- This is a CI-generated debug APK, not release-signed or device-tested. Real-device export/import, wrong-passphrase, replacement-confirmation and Keystore invalidation tests remain outstanding.

---

## Build233 — Portable Encrypted Research Workspace Backup

Branch: `feature/build233-portable-research-workspace-backup` (based on Build228). Research/design documents:
- `docs/NOUS_BUILD233_PORTABLE_BACKUP_DESIGN.md`
- `docs/NOUS_BUILD233_PORTABLE_BACKUP_RESEARCH.md`
- `docs/NOUS_BUILD233_STATUS.md`
- `BUILD233_CHANGELOG.md`
- `BUILD233_TEST_REPORT.md`

Implementation: `ci/patch_build233.py` and `ci/validate_build233.py` now stage portable workspace packaging, destination-device re-encryption, authenticated System Backup v4, separate restore selection and explicit replacement consent. The workspace is embedded in the existing encrypted payload; no device-bound key or ciphertext is exported. The destination's own Keystore key encrypts the restored snapshot. Existing non-empty workspace is never overwritten without owner confirmation. Run #737 failed in the patcher because a System Backup test path pointed to the wrong package. Corrected in `9c4bb9f206ed1d1860803514e680900afe6df6d5`; fresh CI pending. No compile/test/APK is claimed yet.

---



## Current development status — 2026-12-03

- **Latest verified APK:** NOUS 1.10.168 / Build214, CI run #463; 48 suites / 194 tests, zero failures/errors/skips. Debug APK SHA-256: `92dea4f805e034cf579d9848aac98bf373a19be44c2a4d80b271555fb97d7b89`. Phone acceptance remains pending.
- **Build215:** branch `feature/build215-tool-loop-coordinator`, target 1.10.169 / code 215. Run #568 completed successfully: source validation, APK compilation, 213 unit tests, CodeQL and advisory Android Lint passed.
- **Build216:** branch `feature/build216-free-only-security-hardening`, target 1.10.170 / code 216. Run #578 passed source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload. Debug APK SHA-256 `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.
- **CodeRabbit:** completed PR #5 review covered 11 changed workflow/patcher/docs files, not the extracted Kotlin source. PR #4's review attempt failed after the docs-only PR closed. GitHub App permissions are not confirmed read-only; no Autofix or Contents write is authorized.
- The Android source is assembled from a versioned ZIP by the CI patch pipeline. Build-specific patch scripts and regression tests live under `ci/`.
- Project continuity and decisions are indexed in [docs/NOUS_START_HERE.md](docs/NOUS_START_HERE.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Build History](docs/NOUS_BUILD_HISTORY.md).

## Latest verified Build207 result

NOUS 1.10.161 / Build207 passed GitHub Actions run #425: 41 suites, 172 tests, zero failures/errors/skips. Debug APK: 45,946,954 bytes; SHA-256 `2ec3e02f31e0b2641b4f57fc3b9d80de1f984dadea94f0abce7d6340ac06d4b1`. The APK artifact is attached to [run #425](https://github.com/rjmjr69/Nous/actions/runs/46984617793). Owner phone testing is still pending; it is not a release build.


## Build208 status — CI verified

NOUS 1.10.162 / Build208 passed [GitHub Actions run #426](https://github.com/rjmjr69/Nous/actions/runs/46991301735): 42 suites, 175 tests, zero failures/errors/skips. Debug APK: 45,963,338 bytes (43.83 MiB), SHA-256 `f4af3226a9bfbcd3c70f8704be45e0c4949e461cb52850142215aa1879409801`. Its development signing certificate matches Build205–207. Owner phone acceptance is pending; this is not a release build.

Build208 adds an owner-triggered, bounded Research source preview with requested/final URL, retrieval time, excerpt, excerpt hash and separate review status. No background crawling or new runtime dependency was added.


Build208 (NOUS 1.10.162 / code 208) stages an owner-triggered source preview in the Research workspace. It reuses existing HTML extraction, records requested/final URL, retrieval time, bounded excerpt and excerpt SHA-256, and keeps retrieval state separate from owner review. Redirects are manually limited and every hop is checked against local/private destinations; response size is capped at 1 MiB. Existing Build207 records migrate from schema v1. The patcher passed local syntax and two-pass idempotency checks. Local Gradle could not download Gradle 9.3.1 because DNS/network access to services.gradle.org was unavailable. GitHub Actions is the authoritative next compile/test/APK gate; Build208 is not yet verified.


## Build209 development status

Build209 (NOUS 1.10.163 / code 209) is implementing the OpenRouter client tool-calling protocol: model capability detection, bounded structured tool-call parsing and router event propagation. This is protocol groundwork only; no model-requested function is executed yet. Build210 will connect app-owned tools and approvals; Build211 will add persistent jobs using existing WorkManager. GitHub Actions [run #427](https://github.com/rjmjr69/Nous/actions/runs/46992784375) is running. Build208 remains the latest verified APK until Build209 passes CI.

## Current development status — 2026-12-03

- Latest verified APK: **Build211 / NOUS 1.10.165**. GitHub Actions [run #448](https://github.com/rjmjr69/Nous/actions/runs/47008308834) passed 45 suites / 185 tests with zero failures/errors/skips. APK SHA-256: `12091aaae17a6b502c57f93d93dcb6d0e1607c9d1f424d527b33b4cc839946c5`.
- Build211's phone-side API-key restore acceptance is pending. Do not treat automated CI as proof of a successful device restore.
- Active development: `feature/build212-credential-restore-roundtrip`, target Build212 / NOUS 1.10.166. Run #449 adds linked-account persistence/read-back checks and encrypted backup credential round-trip tests; currently in progress.
- PIN behavior is accepted: legacy installs may require one manual first unlock; subsequent correct PIN entries auto-unlock.
- See [Build History](docs/NOUS_BUILD_HISTORY.md), [Master Handoff](docs/NOUS_MASTER_HANDOFF.md), and [Universal Assistant Roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) for current status and acceptance boundaries.

## Latest verified development build — 2026-12-03

**NOUS 1.10.166 / Build212** passed [GitHub Actions run #451](https://github.com/rjmjr69/Nous/actions/runs/47011134722): 46 suites / 187 tests, zero failures/errors/skips. Debug APK size 45,979,722 bytes; SHA-256 `821c832d18d4526df8f23b5fa002089b7c57c4a3bb51da7125a72127bedff51a`. APK artifact 15674259019.

Build212 adds synchronous encrypted linked-account persistence and restore read-back verification, alongside provider API-key checks. The encrypted backup round-trip and wrong-passphrase tests pass. Real-device restore acceptance is still pending; this is not a release-signed APK.

Next milestone: Build213 owner-session binding and trusted read-only tool runtime foundations. See [OpenRouter Runtime Wiring Audit](docs/NOUS_OPENROUTER_RUNTIME_WIRING_AUDIT.md) and [Master Handoff](docs/NOUS_MASTER_HANDOFF.md).

## Active development — Build213

Build212 / NOUS 1.10.166 is the latest verified CI APK (run #451, 46 suites / 187 tests). Owner phone restore acceptance is pending.

Build213 / NOUS 1.10.167 is under development on feature/build213-trusted-tool-runtime. It adds owner-session-bound trusted runtime foundations and two read-only research tools. It is not yet an end-to-end chat tool executor; that is the next Build214 milestone. Current CI run: [#455](https://github.com/rjmjr69/Nous/actions/runs/47012186423).

## Latest verified development build — Build213

NOUS 1.10.167 / versionCode 213 passed [GitHub Actions run #457](https://github.com/rjmjr69/Nous/actions/runs/47014268348): 47 suites / 190 tests, zero failures/errors/skips. APK size 45,996,106 bytes; SHA-256 `fa1461585ea654f416f0b5d9c47c3d7ff1c70661d7f6f1226863e4b2cba0ccc8`; artifact 15675078572.

Build213 establishes owner-session-bound trusted runtime foundations and two read-only tools. The bounded end-to-end OpenRouter chat tool loop is planned for Build214; see [design](docs/NOUS_BUILD214_OPENROUTER_CHAT_TOOL_LOOP.md).

- **Build217 integration:** branch `feature/build217-integrated-from-build216` adds notification reply and heartbeat owner-session hardening on top of Build216. Run #579 completed successfully: all source validators, APK compilation, 222 unit tests, CodeQL, Android Lint and artifact uploads passed. Debug APK SHA-256 `40a5318f8f72b871cff320be94fb9df4a67f2ec9a2a900906827adab8189dd04`.

- **Build218 active:** `feature/build218-strict-openrouter-tool-batches`, target 1.10.172 / versionCode 218. Run #581 passed all source validators and patch idempotency; CodeQL initialization succeeded, APK compilation and tests remain pending.

## Build228 — Encrypted Research Workspace

- Target NOUS 1.10.182 / versionCode 228 on feature/build228-encrypted-research-workspace.
- Adds device-bound Android Keystore-backed encryption for Research Workspace records and atomic migration from the old plaintext key.
- Corrupt/blank encrypted records fail closed; migration failures preserve legacy data; UI does not claim saves that failed.
- Patch SHA-256, zero-fuzz application, idempotency and static validator passed locally. Full Android CI remains pending.
- See [Build228 status](docs/NOUS_BUILD228_STATUS.md), [design](docs/NOUS_BUILD228_ENCRYPTED_RESEARCH_WORKSPACE_DESIGN.md), [changelog](BUILD228_CHANGELOG.md) and [test report](BUILD228_TEST_REPORT.md).
- Persistent research protocol: [NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).


## Build228 CI verification update — December 4, 2026

GitHub Actions run #623 (ID 47265440759) passed source validation, Kotlin/Android compilation, the complete unit-test task, CodeQL, Android Lint and APK generation. The APK is 46,077,938 bytes with SHA-256 d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b. APK, diagnostics and patched source archives were uploaded and confirmed in Dropbox under /NOUS/Builds/{APK,Diagnostics,Source-Archives}/Build228-*-run623.zip. Physical-device migration/key-invalidation tests and portable encrypted export/import remain pending.

New research report: [Secure Mobile Agents, Scoped Authority and Efficient Execution](docs/NOUS_RESEARCH_REPORT_AGENT_EXECUTION_AND_MOBILE_PERMISSIONS_2026-12-04.md). Mandatory persistent research protocol: [NOUS_RESEARCH_STANDARDS.md](docs/NOUS_RESEARCH_STANDARDS.md).

**Current CI:** run #740 (`47275021254`) passed patcher and validator and is running Android build/unit tests. No full pass or APK claim yet.


## CI run #740 — Kotlin compile failure and correction
- Build228 and Build233 patchers/validators passed; Android compilation reached `SecureKeyVault.kt`.
- Kotlin reported `Unsupported escape sequence` at the generated `passChars.fill('\\u0000')`: the patcher emitted two backslashes in the Kotlin char literal.
- Corrected the Python patcher escape so generated Kotlin contains the single `\u0000` escape in commit `62f66d4582a4093768cd581ce9e67760562f013a`.
- Run #742 (`47275754880`) is now running against the correction. Run #740 is failed; no APK/build verification is claimed.


## CI run #742 — unit-test source failure and correction
- Kotlin production APK compilation succeeded; the unit-test Kotlin compilation failed in `ResearchWorkspaceStoreTest.kt`.
- Two patcher defects: the inserted tests used `assertFalse` without importing it, and the new replacement test referenced a nonexistent `sampleSnapshot()` helper.
- Corrected the patcher to add the `assertFalse` import and construct the existing snapshot inline. The validator now checks both and rejects the stale helper reference.
- Fix commits: patcher `df01310da21e4361202fe0e3258e9bac09ede338` / newline correction `8e6ac03b3b10b8ccec2d9555e277e8b820f6e638`; validator `47c78da522ba11d81b9b35b4e326314d4ba36e05`.
- Run #745 (`47276479032`) is pending against the fixes. Run #742 failed unit-test compilation; CodeQL/Lint were skipped. No full CI pass is claimed.


## Run #745 diagnosis and correction — December 4

The diagnostic ZIP and JUnit XML were inspected directly. The APK compiled, but two restore tests failed at the successful-restore assertions. Root cause: `ResearchWorkspacePortableBackup.encode()` embeds a fresh `exportedAt` timestamp on every serialization. `restoreFromBackup()` compared two independently encoded JSON envelopes byte-for-byte, so a correct restored workspace always appeared different. The same defect caused both the fresh-destination restore and explicit-replacement test to fail.

Correction committed:
- Patcher commit `5f60ae68378ce01d935f5b3813774e5ca054884a`: compare normalized `ResearchWorkspaceSnapshot` records after read-back, not timestamped transport JSON.
- Validator commit `8de1ba5c13d40a0baf550bf7b5d3ee5dc6f4b9c6`: require normalized-record read-back verification.
- This preserves the actual integrity check over projects/tasks/evidence while correctly ignoring the transport envelope's changing export timestamp.

Run #745 remains failed (289 tests; 2 restore tests failed on retries). The new commits should trigger the next CI run. No passing Build233 APK is claimed until the new run completes.


## CI run #747 — corrected restore verification under test

- Patcher and validator passed after correcting a deterministic read-back bug.
- The cause in run #745 was confirmed from JUnit XML: portable JSON embeds a new exportedAt timestamp, so comparing two serialized envelopes made a valid restored snapshot fail equality.
- The fix compares normalized ResearchWorkspaceSnapshot records after read-back, preserving the projects/tasks/evidence integrity check while excluding transport timestamps.
- Run #747 (47295491725) has passed all Build220–228 patchers, Build233 patcher/validator, CodeQL initialization, Java/Gradle setup and source capture. Android build/unit tests are currently running.
- No Build233 full CI pass or verified APK yet. Await unit tests, CodeQL, Android Lint and artifact verification.


## Run #747 — Android build and unit tests passed

The corrected portable-workspace restore implementation now passes Android compilation and the full unit-test task. The workflow has advanced to CodeQL; Android Lint and final APK/source/diagnostics artifact verification are still pending. This is not yet a full CI pass.
