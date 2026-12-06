# Build271 test report

**Target:** NOUS 1.10.225 / versionCode 271  
**Branch:** `feature/build271-semantic-tool-loop-guard`

## Required checks
- Python patcher syntax check.
- Build271 source validator.
- Full Android debug build and unit tests.
- Lite Android debug build and unit tests.
- CodeQL.
- Android Lint.
- APK metadata, SHA-256, and artifact packaging.

## Regression tests
1. `semanticallyDuplicateCallsInSameBatchAreBlockedBeforeAnyHandlerRuns`
2. `semanticallyDuplicateCallAcrossRoundsIsBlockedBeforeSecondExecution`

Expected: duplicate requests stop before repeated handler execution; no raw arguments are persisted by the detector.

## CI status
GitHub Actions run #1052 (run ID `47594612314`) completed successfully. Full and Lite builds passed; CodeQL and Android Lint completed; all four artifacts were packaged.

## Release status
Debug validation only. No release signing, publishing, merge to main, or device installation is authorized.
## Verified results
- Full: 87 suites / 480 tests; 0 failures, 0 errors, 0 skipped.
- Lite: 87 suites / 480 tests; 0 failures, 0 errors, 0 skipped.
- Total: 960 successful test executions across both variants.
- CodeQL: passed.
- Android Lint: completed; findings remain advisory pending baseline review.
- Full debug APK: 48,889,001 bytes; SHA-256 `0e4fa57bebf290da809310cc02d9b8e8d03d2cf06571a6f2171ac7b629381e03`.
- Lite debug APK: 26,075,115 bytes; SHA-256 `f26639c27d91a455917580f96e6295b6af89ffefee04f21f2c9f598403584954`.
- Lite saves 22,813,886 bytes (46.7%) compared with Full.
- APK artifact `15963954330`; source artifact `15964845940`; diagnostics `15964442199`; source archive `15963819332`.
- All four Build271 files were uploaded through the connected Dropbox integration and independently verified by fresh folder listings:
  - `/NOUS/Builds/APK/NOUS-Build271-Full-Lite-APKs-run1052.zip` — 61,829,882 bytes.
  - `/NOUS/Builds/Source/NOUS-Build271-source-run1052.zip` — 1,905,351 bytes.
  - `/NOUS/Builds/Diagnostics/NOUS-Build271-diagnostics-run1052.zip` — 633,824 bytes.
  - `/NOUS/Builds/Source-Archives/NOUS-Build271-source-archive-run1052.zip` — 1,716,521 bytes.
- CI: https://github.com/rjmjr69/Nous/actions/runs/47594612314

