# Build235 Test Report

**Target:** NOUS 1.10.189 / versionCode 235  
**Branch:** feature/build235-capability-aware-task-intake  
**Baseline:** CI-verified Build229

## Tests included
- Build206 CapabilityGapAnalyzer unit tests.
- Capability catalog/registry integration tests.
- Build229 trusted-intent and observation-provenance regression tests.
- Static validator checks catalog, resolver, task-plan diagnostic and paid-use gate.

## CI
Initial run #672 queued at initial report. Do not call verified until patcher, Kotlin compile, full tests, CodeQL, Android Lint and artifact uploads pass.

## Device acceptance
Pending. Debug APK only if generated; no release signing or release publication.
