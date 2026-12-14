# Gradle bootstrap hardening

**Date:** 2026-12-14  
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
