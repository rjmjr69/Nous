# Build206 Test Report

**Build:** NOUS 1.10.160 / code 206  
**CI run:** #643 / 47268823609  
**Result:** Passed

## New integration tests

1. Capability catalog reflects tool availability, action risk, cost and prerequisites.
2. Task-plan validation reports a missing connection through the capability resolver.
3. Paid capabilities are not reported ready without explicit authorization.
4. Handlerless tools marked AVAILABLE are classified as needing implementation.

## Full CI

- Kotlin/Android compile: passed.
- Unit tests: 167 passed, 0 failed, 0 skipped.
- CodeQL: passed.
- Android Lint: passed.
- APK generated and version verified.
- Source, diagnostics and APK artifacts uploaded to Dropbox and confirmed.

## APK identity

- Size: 45,897,802 bytes.
- SHA-256: e8b9562f38d4cbe0efbcfc022f84af403686658e6f630bddcdaec08bbf30086c.

## Not yet verified

- Physical Android device behavior.
- End-to-end owner-facing Capability Explorer UI.
- Runtime integration with Build229's trusted intent and observation lineage.
