# Build275 — Approval grant TTL coordination

**Target:** NOUS 1.10.228 / versionCode 275  
**Branch:** `feature/build275-approval-ttl-coordination`  
**Base:** verified Build270.

## Change
The authorization envelope defaults to 180 seconds and approval grants default to 120 seconds. If the owner reviews a proposal after part of the envelope lifetime has elapsed, the previous manager rejected the default grant because it could outlive the remaining envelope. Build275 computes the remaining lifetime using one monotonic-clock reading and clamps the single-use grant to the smaller of the requested TTL and remaining envelope lifetime.

If less than one second remains, the approval is rejected and the UI must request a fresh envelope. No TTL is extended. Grant expiry cannot exceed envelope expiry.

## Regression coverage
- Delayed owner confirmation clamps grant expiry exactly to envelope expiry.
- Less than one second remaining is rejected and creates no pending grant.
- Existing owner-session, exact-action binding, replay prevention and risk tests remain.

## Safety boundary
This is an authorization-lifetime correctness fix only. It does not add an approval UI, new tool category, connected-service write, destructive operation, financial capability or paid-provider authorization. Runtime remains read-only/fail-closed.
