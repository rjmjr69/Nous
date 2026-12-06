# Build298 — Signal Loom Work Center Navigation

**Version:** 1.10.285 / versionCode 298  
**Base:** Build297 Pollinations redirect hardening, itself based on Build296

## User-facing changes
- Adds Work Center to adaptive navigation overflow on phones and to the full destination set on larger layouts.
- Wires the Signal Loom Work Center to host-owned state: active task count, pending approvals, encrypted private-note count, actual provider/model, route mode, Free Only, strict-privacy preference and recent task activity.
- Fetches owner task/job/note state only when the owner session is unlocked and guest mode is off.
- Adds Work Center navigation-policy tests for known destination and overflow selection.
- Existing Chat, Tasks, Research, Explore, History and Tools destinations remain available.

## Safety
- Guest sessions cannot navigate to Work Center; existing guest navigation guard remains in force.
- No tasks are created or executed by the Work Center. It is a read-only dashboard; action cards navigate to existing screens.
- Recent activity comes only from stored job records; empty states do not invent events.
- Private notes and pending approvals are only supplied when owner session is active.
- No new Android permission, provider scope, external write or background execution.

## Validation
Fresh Full/Lite tests, Android Lint, debug APKs, source archive, metadata and diagnostics are required. Phone acceptance must verify compact navigation overflow, owner/guest isolation, live state refresh, large-screen rail/drawer and keyboard transitions.


## Integration sync note

- Reconciled the latest Build297 base into this branch. The merged tree retains the Quest-only Pollinations redirect hardening and the Build295 Work Center component before navigation wiring.
