# SMS per-provider-attempt history privacy — 2026-12-24

**Parent:** PR #210, branch `feature/unified-capability-catalog-20261216`, starting SHA `21bc8767218881974f54a7e0cded1f83f88cdfd3`.  
**Child branch:** `fix/sms-per-attempt-history-20261224`.  
**Scope:** provider-attempt history projection and focused router regression tests. No MainActivity, permissions, SMS dispatch, signing, secrets, or Build380 changes.

## Finding addressed

The earlier PR #327 privacy helper filtered SMS-tagged assistant messages once in MainActivity whenever any remote route was eligible. Because the router can attempt an on-device provider first and then fall back to a remote provider, that shared projection removed the SMS result before the local attempt too. This weakened local follow-up context even though it prevented remote egress.

## Correction implemented

- Added `historyForProviderAttempt(history, providerId)` at the router boundary.
- On-device providers `local_device` and `gemini_nano` receive the original conversation history.
- Every other provider receives a projection with assistant messages tagged `modelId=sms` removed.
- Applied the projection in both non-streaming `executeWithMetadata` and streaming `streamExecute`, so automatic remote fallback cannot receive the local SMS result.
- Added fake-provider tests that capture the actual history received by each attempt, including on-device failure followed by remote fallback in both execution modes.

## Validation status

- Code and regression tests committed; exact-head Android Full/Lite CI, Docs Hygiene, Agent Continuity and process-death validation are pending.
- Independent review and parent-stack reconciliation are pending.
- No APK, physical-device acceptance, release, merge, or production privacy acceptance is claimed.

## Integration and rollback

- Keep this branch as a child of the current PR #210 head; do not merge to main.
- Reconcile PR #327 only after the per-attempt behavior is independently reviewed and the current parent stack is synchronized.
- Rollback by reverting this branch's code and test commits. No data migration is required; local transcript storage is unchanged.
