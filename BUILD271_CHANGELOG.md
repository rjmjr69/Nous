# Build271 — Semantic duplicate tool-call loop guard

**Target:** NOUS 1.10.225 / versionCode 271  
**Branch:** `feature/build271-semantic-tool-loop-guard`  
**State:** Verified — GitHub Actions run #1052 passed end-to-end.

## Change
The OpenRouter client-side tool loop previously rejected repeated call IDs but did not detect a model issuing the same semantic operation again with a fresh ID. Build271 computes an ephemeral SHA-256 fingerprint from:
- Tool name.
- Canonicalized JSON arguments (object keys sorted recursively; arrays preserve order; equivalent numeric representations normalized).

The loop rejects a duplicate in the same response batch or a later round before invoking the repeated handler.

## Privacy and safety
- Raw tool arguments are not stored in the fingerprint set.
- Fingerprints exist only in memory for the current tool loop and are bounded by the existing per-turn call limit.
- No new tool or permission is introduced.
- Read-only runtime, exact owner-session checks, provider/model pinning, tool schema checks, Free Only, and explicit paid-use controls are unchanged.
- Duplicate detection is a stop condition, not an automatic retry or alternative action.

## Regression coverage
- Same-batch duplicate calls with different IDs and reordered JSON keys / equivalent number formatting are rejected before any handler runs.
- Cross-round duplicate calls with a fresh ID are rejected before a second execution.

## Validation
See `BUILD271_TEST_REPORT.md` and GitHub Actions run linked from the report.
## Final validation
- 480 Full tests and 480 Lite tests passed; zero failures/errors/skips.
- CodeQL passed; Android Lint completed with advisory findings.
- Both APKs and all supporting artifacts were backed up and verified in Dropbox.

