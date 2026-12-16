# Gradle bootstrap hardening

**Date:** 2026-12-15  
**Scope:** repository-local `AetherAI/gradlew` bootstrap. No application runtime dependency or APK behavior changes.

## Why this was changed

The repository uses a small POSIX-shell Gradle bootstrap rather than the standard wrapper JAR. The previous downloader had no total transfer deadline, wrote directly to the canonical ZIP path, and could leave a partial archive after a network failure. A stalled or interrupted download could therefore hold a build runner for an extended period or leave an ambiguous cache entry.

## Implemented controls

- `curl`: 15-second connection timeout, 300-second total transfer timeout, two retries, and retry of transient transport errors.
- `wget`: 30-second network timeout, three attempts, and a 300-second outer process deadline.
- Python fallback: 30-second socket timeout and a 300-second outer process deadline.
- Unique same-directory temporary archive created with `mktemp`; cleanup is registered on shell exit.
- SHA-256 is computed against the temporary archive and compared with the repository-pinned `distributionSha256Sum`. A failed or malformed checksum never replaces the previous canonical archive.
- Only after checksum verification does `mv` atomically promote the temporary archive to the canonical ZIP path.
- Existing extraction guards remain: at most 10,000 entries, at most 1 GiB total expanded size, rejection of absolute/traversal paths and symlinks.
- Build CI now runs `sh -n AetherAI/gradlew` and `ci/test_gradle_bootstrap.py` before Gradle is invoked. The test guards the timeout, checksum-before-promotion and archive-extraction invariants.

## Upstream research and pinned evidence

- Gradle 9.9.4 release notes: https://docs.gradle.org/9.9.4/release-notes.html
- Official release checksums: https://gradle.org/release-checksums/
- Gradle build security guidance: https://docs.gradle.org/current/userguide/best_practices_security.html
- The official Gradle 9.9.4 binary-only ZIP SHA-256 is `b2e9488498a2495d12f499d55c9a16fc48b1961ef051d384e13276e333de9f9b`; the isolated toolchain trial pins this value.
- AGP compatibility reference: https://developer.android.com/build/releases/about-agp
- Kotlin Gradle Plugin compatibility reference: https://kotlinlang.org/docs/gradle-configure-project.html

## Validation

The shell syntax and static invariant tests are part of the Android build workflow. A successful source check is not a substitute for a complete Full/Lite build. Keep the Gradle 9.9.4 / AGP 9.4.1 / Kotlin Compose 2.5.0 change isolated in PR #202 until exact-head Full/Lite, size, process-death, docs, continuity and review gates all pass. Do not increase the Lite APK size budget to accommodate a toolchain upgrade.

## Portable total-deadline downloader — 2026-12-15

The bootstrap no longer requires the GNU `timeout` executable. This matters on macOS/BSD hosts, where the default `timeout` command may be absent even though Python 3 is already required by the checksum and safe-extraction steps.

- Python owns one 330-second monotonic deadline across all download attempts.
- curl and wget are launched with argument arrays (no shell interpolation), bounded transfer/connect timeouts, and one attempt per subprocess.
- `subprocess.run(..., timeout=remaining)` terminates a stalled downloader; the outer loop performs at most three attempts within the same deadline.
- The urllib fallback runs in an isolated child Python process. The parent uses `subprocess.run(..., timeout=remaining)`, so it can terminate a blocked `response.read()` even when a server keeps trickling bytes and never trips the socket inactivity timeout.
- `ci/test_gradle_bootstrap.py` starts a local slow-trickle HTTP server and verifies that the child transfer is terminated by the absolute deadline; this is a behavioral regression test, not only a source-string assertion.
- Partial files are removed before retry; the existing SHA-256 verification, atomic promotion, archive traversal/symlink checks and extraction limits remain unchanged.
- `ci/test_gradle_bootstrap.py` asserts the portable deadline/retry contract and rejects a GNU `timeout --signal` dependency.

This change affects only the wrapper's cold-cache download path. It does not change Gradle, AGP, Kotlin, KSP, application dependencies, version identity or the Lite APK budget. Exact-head CI and host validation remain required.

- The Full/Lite workflow now passes `--warning-mode=all` and writes a compatibility-warning summary from `diagnostics/gradle-build.log`, so Gradle/KGP/AGP deprecation and supported-version warnings can be compared against the isolated toolchain trial.


## Production-driver extraction and retry-loop test — 2026-12-15

The bounded downloader is now isolated in `ci/gradle_download_driver.py`; `AetherAI/gradlew` invokes this same production driver after creating its unique temporary ZIP. This makes the full retry policy directly testable without duplicating or reconstructing a nested heredoc in the test.

- The driver computes one monotonic deadline before the retry loop and recomputes remaining time before every child process and retry delay.
- Curl, wget and urllib are selected explicitly; tests can force urllib without changing production selection.
- The regression test starts a local delayed HTTP server and exercises the production `download()` retry loop with a short shared deadline. It verifies more than one attempt is reached, the overall elapsed time stays bounded, and failed partial output is removed.
- The previous test timed only an isolated urllib child process. That proved child termination but did not protect against a future regression that reset the full deadline for every retry. The extracted-driver test now covers that policy boundary.
- Test-only environment overrides are limited to deadline, retry delay and forced transport; production defaults remain 330 seconds and two-second retry spacing.

No app runtime code, APK dependency, version identity, network endpoint or installed-app behavior changes.
**Live PR #201 checkpoint — 2026-12-15:** current code head inspected `03b9c887143a8d8313293f90617d513cf39a9a89`. The process-death result-read helper has also been hardened on this head. No workflow run was found for this exact SHA; earlier checks on `7058f0f` are historical (Android CI passed, process-death failed). The current source includes the portable Python driver and its shared monotonic deadline, bounded child processes, interruptible urllib fallback, retry tests and checksum-before-promotion. The recovery snapshot collector also recognizes queued/pending/requested/in-progress/waiting and has regression coverage. The branch remains behind main and is not merge-ready. Re-fetch the live PR head and use the main active handoff/audit before integration.



## Windows bootstrap parity repair — 2026-12-15

The forensic review found that the Windows `gradlew.bat` path still used `Invoke-WebRequest` without a bounded total timeout, response-size cap, staged extraction or atomic cache promotion, even though the Unix wrapper had been hardened. This left Windows developers exposed to an indefinite slow-trickle download and partial cache state.

The Windows wrapper now delegates to `AetherAI/ci/gradle_download_bootstrap.ps1`, which:
- Uses `.NET HttpClient` with a single monotonic-style UTC deadline shared by lock acquisition, two bounded download attempts, headers and streamed body reads.
- Applies TLS 1.2, a 256 MiB download cap, a 1 GiB expanded archive cap and a 10,000-entry limit.
- Requires the pinned SHA-256 from `gradle-wrapper.properties`; rejects unsafe paths, duplicate entries and symbolic links.
- Downloads and extracts under a unique staging directory, then promotes the verified Gradle home by same-volume directory move with rollback of the previous cache on promotion failure.
- Uses an exclusive `FileShare.None` lock so concurrent Windows Gradle launches cannot race cache promotion; lock waiting consumes the same total deadline.
- Closes partial download streams before retry cleanup, avoiding Windows file-sharing failures.

The Python bootstrap contract test now statically verifies the Windows wrapper and PowerShell security invariants, including bounded locking, timeout, byte caps, checksum, path traversal, symlink rejection, atomic promotion and rollback. Runtime PowerShell execution still requires a Windows runner; Linux CI cannot prove Windows runtime behavior.

**Current code checkpoint:** `f9bca0c94a6b6904ca998bf5c487c41e3e137830`. No exact-head workflow run found; previous checks on `7058f0f` remain historical.

A dedicated `.github/workflows/windows-gradle-bootstrap.yml` job now runs on `windows-latest`: it executes the portable contract/retry tests, installs Java 17, and launches two concurrent `gradlew.bat --version` processes to exercise the PowerShell download lock, checksum, extraction and cache promotion under Windows. The workflow also supports manual dispatch. No run has yet been observed for the current PR head.


## Finite timeout configuration validation — 2026-12-15

A forensic edge-case review found that Python float parsing accepted `NaN` and infinity for environment-supplied timeout/retry values because the previous guard checked only whether a value was less than or equal to zero. These values do not represent bounded durations and could bypass the intended deadline contract or fail unpredictably inside subprocess/sleep handling.

Repair on the current branch:
- `_positive_float` now rejects every non-finite value as well as zero/negative values.
- Explicit `deadline_seconds` must be finite and strictly positive.
- Explicit `retry_delay_seconds` must be finite and non-negative; zero remains supported for deterministic tests.
- `ci/test_gradle_bootstrap.py` now covers environment and explicit arguments for `NaN`, positive/negative infinity, and negative retry delays. The static contract test requires both finite checks.

Code commits: `95b454105ee568a1482277cc24f8ac954003331f`, `ab7f8c7b98c1920d7beb7df3476ac083c890e015`, `873ac3989f13c6f2be9545258c28d8c7f1af4424`. Exact-head Android Full/Lite, process-death, docs hygiene, continuity and Windows runtime validation remain pending; no pass is claimed for this head.


## Clean mainline integration candidate — December 15, 2026

This is a clean candidate branch created from current main to isolate the Gradle 9.9.4 wrapper/security update from the historical divergent PR #201. It carries only the bounded POSIX/Python and Windows PowerShell bootstrap, wrapper checksum/version, bootstrap regression tests, Windows CI and Gradle warning capture. It deliberately excludes unrelated recovery snapshot and scheduler test edits.

The compatibility caveat remains: Kotlin 2.4.21 is fully supported through Gradle 9.7.0; Gradle 9.9.4 is a deliberate security-first compatibility exception. The CI must capture and review all deprecation/unsupported warnings. Do not claim full support merely because the build compiles.

Exact-head validation, Lite size, process-death/no-replay, Windows bootstrap runtime, SBOM and independent review are still required before merge. Build378 identity remains unchanged.


## POSIX streaming size limit — December 15, 2026

A follow-up forensic pass found the first bounded Python driver had a shared deadline and retry ceiling but no in-transfer byte ceiling. The clean candidate now uses a single streaming urllib child process for POSIX downloads, checks Content-Length when available, and independently counts streamed bytes when it is absent. The default ceiling is 268,435,456 bytes (256 MiB), configurable through `NOUS_GRADLE_DOWNLOAD_MAX_BYTES`. Exceeding the ceiling aborts the child and removes the partial archive before checksum verification or extraction. Regression coverage uses a local HTTP server without Content-Length to exercise the streaming cap. Exact-head tests remain pending.


## Live integration checkpoint — 2026-12-15

- Current candidate head before this checkpoint: `7f1b4b17d313cf01618bae34dd823e1425baf9ab`; current main at inspection: `6fc279542d2dea094ad9f6932063e5cb8c657052`. The branch compares 40 commits ahead / 2 behind. The two mainline commits must be reconciled before merge.
- Latest Windows bootstrap, Android Full/Lite and docs/continuity successes currently available are from earlier head `3fd71347e0c0c692d26a5a769a065ecc60928295`: Windows run `49670807819` passed; Android Full/Lite run `49670807812` passed; Docs hygiene `49670808003` and Continuity Gate `49670807805` passed. Process-death/no-replay run `49670807878` was cancelled.
- A subsequent POSIX lock PID correction changed the source to `7f1b4b17d313cf01618bae34dd823e1425baf9ab`. No exact-head workflow run or commit status was found for that current source head at inspection.
- Gradle 9.9.4 remains a compatibility exception: Kotlin 2.4.21's fully supported Gradle range ends at 9.7.0. Compatibility warnings must be captured and explicitly reviewed; a successful compile alone does not resolve this caveat.
- Required next validation on the post-checkpoint head: POSIX bootstrap contract/retry/size tests, Windows bounded bootstrap/cache promotion/launch, Android Full/Lite tests/lint/R8/APK assembly, Lite size budget, process-death/no-replay, docs hygiene, continuity, SBOM/OSV, and independent review.
- Do not merge this isolated candidate alongside legacy PR #201. If accepted, explicitly supersede the Gradle/bootstrap portion of #201 after all gates pass.

## Forensic review follow-up — 2026-12-16

The exact-head review identified three additional hardening requirements; all were repaired on the integration branch and guarded by the bootstrap contract tests:

- **POSIX stale-lock ownership:** the installer lock now records the invoking shell PID with printf '%s\n' "$$" rather than writing a literal dollar sign. Stale-lock recovery can therefore distinguish a live owner from a dead process. The static contract test asserts the exact PID write.
- **Windows absolute read deadline:** the PowerShell bootstrap now uses synchronous HttpWebRequest response reads. The response-header timeout is bounded by the remaining overall budget, and ReadTimeout is recomputed before each body read from the same absolute deadline. This avoids relying on cancellation tokens that .NET Framework response streams may ignore during a pending read. Partial output and response handles are closed before retry cleanup.
- **Windows cache promotion commit point:** after the staged Gradle home is moved into place, both gradle.bat and a non-empty launcher JAR are verified. This is the promotion commit point. Deleting the old backup is best-effort and occurs outside the rollback block, so a stale-backup cleanup failure cannot remove a valid replacement or restore the obsolete cache.

**Exact-head verification:** Linux bootstrap run 49698971323 and Windows bootstrap run 49698971199 passed on code head 8ff45d450813f8ed5fdfab4d5f593e10eb2a9275. Docs hygiene run 49698971238 and continuity run 49698971270 also passed. Android Full/Lite run 49698971281 attempt 1 failed during external CycloneDX plugin-marker resolution; its job was rerun as attempt 2 (job 153091977265) and is pending completion. Process-death run 49698971277 is queued. The previous process-death retry on older head c24403c failed during emulator Android system-service startup/foreground probing; it did not reach a demonstrated NOUS assertion failure.

The branch remains unmerged until exact-head Android Full/Lite and process-death/no-replay pass, current-main changes are reconciled, and a fresh independent review/approval is obtained. The earlier Build378 artifact from head c24403c is historical and must not be represented as an artifact from this updated head.

The process-death workflow path filters also include this hardening document. Updating the documented bootstrap acceptance contract therefore re-runs the process-death/no-replay gate at the new exact PR head instead of leaving the latest documentation-only checkpoint without a current acceptance run.

## Process-death emulator failure analysis and repair — 2026-12-16

PR205 process-death run 49699616290 failed before the durable replay assertions completed. The host log showed the launcher activity start was accepted, but the expected launch-result file never appeared; run-as also reported that the app's no_backup directory did not exist. The Android 15 emulator log additionally showed system-service instability (including telephony/System UI startup errors) and high load. This points to a test-harness storage initialization weakness compounded by emulator resource pressure; it is not evidence that the production idempotency journal replayed an action.

Repairs in the next candidate head:

- The debug-only launcher activity now creates noBackupFilesDir before writing its launch-result marker and logs any persistence failure.
- The debug-only probe service ensures the same directory exists before opening the durable journal, counter and result files.
- FullDebug APK assembly now runs before emulator boot. The device script consumes the prebuilt APK and only assembles as a local/manual fallback if it is missing. This avoids compiling Gradle while the Android 15 emulator is running and reduces resource contention.
- A source-contract regression test verifies the directory initialization and build-before-emulator ordering.

Rerun the process-death/no-replay workflow on the new PR head. If the emulator still exhibits system-service ANRs after the build is moved off-device, retry with a stable supported emulator image/API configuration and retain the complete host log; do not weaken the replay assertions or report success without the persisted side-effect counter evidence.

