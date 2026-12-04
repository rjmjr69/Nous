# Build230 Test Report

**Target:** NOUS 1.10.184 / versionCode 230  
**Branch:** feature/build230-workspace-export-import  
**Baseline:** CI-verified Build228

## Targeted tests staged
- portablePackageRoundTripsAllWorkspaceRecordTypes
- portablePackageRejectsUnknownFormatAndSchema
- portablePackageRejectsOversizedAndMalformedInput
- decodeNormalizesOrphanedTasksAndInvalidEvidenceUrls

## Verification status
The initial Build230 CI run #664 is in progress. Do not mark tests/build/APK verified until the run finishes and the exact JUnit report, APK metadata and artifact uploads have been inspected.

## Device acceptance
Cross-device restore using two distinct Android Keystore installations remains mandatory and cannot be inferred from CI.
