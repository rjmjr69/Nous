# Build230 Changelog — Least-Privilege Capability Requirements

**Target:** NOUS 1.10.184 / code 230  
**Branch:** feature/build230-permission-necessity  
**Baseline:** verified Build229

## Added
- Exact-scope capability requirement model with owner-facing rationale and data sensitivity.
- Host-owned capability evaluation and default-deny behavior for tools with declared scopes.
- Wildcard/broad-scope rejection and bounded requirement counts.
- Owner-grant-aware model tool advertisement filtering.
- Unit tests for grants, missing permissions, broad scope rejection, rationale validation, duplicate scopes and bounds.

## Verification
- First run #657 failed in patcher due to a Python variable typo; fixed in commit b4b71fc.
- Run #660 is currently in progress. APK/unit-test tasks passed at last inspection; remaining security/lint/artifact gates are pending.
- Not yet device-tested, release-signed or released.
