
## Parallel development refresh — December 4, 2026

- **Build233 portable Research Workspace v4:** full CI passed run #747; 56 suites / 289 tests, zero failures/errors; CodeQL and Android Lint passed. APK size 46,094,322 bytes; SHA-256 2d638efa58576176f035be97eb5dd9fd7c4a5ab173b5d36f43acf5dceccf84e9. APK/source/diagnostics verified in Dropbox under /NOUS/Builds/. Debug only; device acceptance pending.
- **Build231 portable workspace:** full CI passed run #716; 58 suites / 290 tests; CodeQL and Android Lint passed. Debug APK/source/diagnostics verified in Dropbox.
- **Build235 capability-aware task planning:** run #751 is in Android compilation/unit tests; CodeQL and Lint pending. No full pass yet.
- **Build226 OpenRouter routing:** full CI passed run #739; artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; artifacts verified in Dropbox.
- **Build228 encrypted Research Workspace:** full CI passed run #623; device migration/Keystore invalidation tests remain pending.
- **Build230 adaptive GUI:** research/mockup branch only; MagicPath now has five concept directions, including Owner-Led Adaptation. No production UI code was changed.
- Research usage snapshot: Firecrawl 777/1,000 remaining; Scite 150/250 used (100 remaining); MagicPath 45/50 used (5 remaining). Reset dates and Firecrawl trial cancellation reminder are in the canonical main handoff.
- Proposed Build236 follow-on: explicit required-effect/authority scopes, sufficiency-first then tightness selection, and no privilege escalation after transient failures. It is a proposal, not Build235 implementation.
- Main branch run #749 failed on legacy Build178 source archive because MainActivity Compose generated method exceeded the JVM method-size limit; this does not invalidate the independently verified feature branches.
- All debug APKs remain unsigned for production and not device-tested. Do not merge feature branches without explicit review.


## Parallel CI update — December 4

- **Build231 portable workspace backup:** full CI passed in run #716 (58 suites / 290 tests, zero failures/errors; CodeQL and Android Lint passed). Debug APK 46,110,706 bytes, SHA-256 8f08d99e90ffb3d1a66038b47e07031ca323412f4077a9305d0c6a4ec8e2879f. APK/source/diagnostics archived in verified Dropbox paths under /NOUS/Builds/. Device tests remain pending.
- **Build233 portable workspace backup follow-on:** run #747 has passed patchers, validator, Android compilation and unit tests; CodeQL is running and Android Lint/artifact verification remain pending. The timestamped-envelope comparison defect from run #745 was fixed by comparing normalized snapshot records.
- **Build235 capability-aware task planning:** latest run #751 is active after enabling Build235/Build231 branch CI triggers on main. It is progressing through the cumulative patch chain. No Build235 pass is claimed.
- **Build226 OpenRouter routing:** full CI passed run #739; debug artifacts verified in Dropbox.
- **Build234 Capability Explorer:** full CI passed run #741; debug artifacts verified in Dropbox.
- Debug builds are not release-signed or device-tested. Do not merge branches solely because their CI passes.


## Build233 latest CI update — run #742

Production APK compilation succeeded, but unit-test compilation failed because the inserted `ResearchWorkspaceStoreTest` tests lacked an `assertFalse` import and referenced a nonexistent `sampleSnapshot()` helper. The patcher and validator now correct both. Run #745 (`47276479032`) is pending. No Build233 full CI pass or verified APK yet.

---


## Build233 CI correction — December 4

Run #740 reached Kotlin compilation but failed on an unsupported escaped null character in generated `SecureKeyVault.kt`. The patcher now emits the correct Kotlin `\u0000` character literal (commit `62f66d4582a4093768cd581ce9e67760562f013a`). Run #742 (`47275754880`) is testing the fix; no Build233 APK/full CI pass yet.

---

# Build228 Status — Encrypted Research Workspace

**Version:** 1.10.182  
**Version code:** 228  
**Branch:** feature/build228-encrypted-research-workspace  
**Baseline:** verified Build225 / 1.10.179 / code 225  
**Feature:** Encrypt Research Workspace records at rest and safely migrate existing plaintext data.

## Implemented

- SecureResearchWorkspaceCipher uses existing Android Keystore-backed Tink AEAD through SecureKeyVault.
- Purpose-specific associated data uses `research_workspace_v2`.
- New encrypted SharedPreferences key; legacy plaintext key is read only for one-time migration.
- Atomic migration encrypts first, then commits ciphertext and removes legacy plaintext in the same commit.
- Corrupt, blank or oversized encrypted records fail closed; no fallback to stale plaintext.
- Failed migration preserves the legacy record; failed saves do not claim success or overwrite unreadable data.
- UI explains encryption and surfaces migration/corruption/save status.
- SecureKeyVault allows a bounded 1.5 MB workspace payload while retaining existing limits for other purposes.

## Local verification

- Patch SHA-256: 7c4b2456b8572815b0c9e432700461350095fb44b0f4e24cbf3136081786bf27
- Base64/gzip decode and hash check passed.
- Zero-fuzz dry-run and patch application passed.
- Patched files matched the working tree; idempotency passed.
- Static Build228 validator passed.
- Regression tests added for legacy migration, corrupt and blank ciphertext, migration failure retention, save protection and encrypted reload.
- Full Gradle/JUnit test execution has not yet been completed locally.

## CI status

<badge color="success">CI verified</badge> GitHub Actions run #623 (ID 47265440759) passed Build228 source validation, Kotlin/Android compilation, the complete unit-test task, APK generation, CodeQL, Android Lint and artifact upload. APK size: 46,077,938 bytes. APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

## Dropbox archive

All three run #623 artifacts are archived and upload operations completed:
- APK: /NOUS/Builds/APK/Build228-debug-APK-run623.zip (33,492,203 bytes)
- Diagnostics: /NOUS/Builds/Diagnostics/Build228-diagnostics-run623.zip (302,204 bytes)
- Patched source: /NOUS/Builds/Source-Archives/Build228-source-run623.zip (1,716,521 bytes)

Physical-device migration/key-invalidation tests remain pending.
## Important recovery caveat

The encryption key is device-bound. Android Auto Backup is disabled in the existing manifest. The current Build228 feature does not yet provide portable encrypted export/import. The existing backup/restore workstream must be extended before users treat this workspace as their sole copy. Never silently erase unreadable ciphertext or overwrite it with an empty workspace.

## Next

1. Complete CI and archive verified APK/source/diagnostics.
2. Integrate encrypted workspace export/import into the backup/restore branch.
3. Perform a real Build207/208 plaintext migration test on Android hardware.
4. Add Keystore key-invalidation and process-restart instrumentation tests.


## Portable recovery follow-on — December 4, 2026

The missing portable export/import for the dedicated Research Workspace is being addressed on `feature/build233-portable-research-workspace-backup`, based on this Build228 source line. The design reuses Build212's existing passphrase-encrypted backup, includes the workspace snapshot in memory, and re-encrypts it under the destination device's own Android Keystore key. Until Build233 passes full CI and real-device testing, the workspace must not be treated as the sole copy.


## Build233 implementation follow-on — December 4
The follow-on branch `feature/build233-portable-research-workspace-backup` now contains a staged patcher/validator and regression tests for portable Research Workspace backup. It embeds the normalized snapshot in the existing encrypted backup payload, re-encrypts under the destination device's Keystore key, and adds a separate restore checkbox plus explicit replacement confirmation. New exports use authenticated System Backup v4; legacy v2/v3 import remains. Latest known CI run #718 was cancelled during rapid updates; no successful Build233 CI or APK is claimed yet.
