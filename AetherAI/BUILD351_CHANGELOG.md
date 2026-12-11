# Build351 — owner-request attention priority correction

**Branch:** `agent/build351-owner-request-attention-priority`  
**Base:** current `main`  
**Status:** deterministic planner policy + regression tests; no scheduler, background service, permission or model behavior changed.

## Change

- Explicit owner requests now rank ahead of all non-owner attention signals, including high-priority or near-deadline proactive follow-ups.
- The existing authorization boundary is preserved: the planner does not execute tools or grant permissions.
- A consequential owner request still produces `REQUEST_OWNER_APPROVAL` before any immediate-execution decision.
- Tie-breaking among non-owner signals remains priority, deadline, confidence and stable signal ID.

## Why

The prior scoring combined priority, deadline and owner boosts. A deadline-saturated non-owner signal could outscore an explicit owner request. Owner instructions should be the primary attention source; proactive work is subordinate.

## Validation

- Added a regression test where a near-deadline priority-100 signal competes with a low-priority owner request.
- Added a regression test confirming consequential owner requests remain approval-gated.
- Full/Lite unit tests, lint and APK assembly must pass on the exact PR head before acceptance.

## Preserved constraints

- No periodic polling or artificial heartbeat.
- No background model inference.
- Existing authorized-signal provenance, quiet hours, battery and thermal deferral remain unchanged.
- WorkManager remains a durable wake/reconciliation mechanism, not an execution authority.
