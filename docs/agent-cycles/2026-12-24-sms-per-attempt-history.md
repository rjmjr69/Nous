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

- Exact-head Android Full/Lite CI run 51642536973 PASSED on 7a71a022eca25a18f45d816d35dd07834ed2c83c, including unit tests, lint, APK assembly, metadata, SBOM and OSV scan.
- Docs Hygiene run 51642537104 PASSED; Agent Continuity run 51642536897 PASSED.
- Full/Lite debug APK artifact 17790669189; diagnostics/test reports 17792535619; supply-chain evidence 17790838975.
- Process-death/no-replay was not run: the change is a stateless per-provider history projection and does not alter lifecycle, persistence or replay behavior. This is a scope-based non-run, not a passing check.
- Independent privacy review and parent-stack reconciliation remain pending. No owner device acceptance, production privacy acceptance, release or merge is claimed.

## Integration and rollback

- Keep this branch as a child of the current PR #210 head; do not merge to main.
- Reconcile PR #327 only after the per-attempt behavior is independently reviewed and the current parent stack is synchronized.
- Rollback by reverting this branch's code and test commits. No data migration is required; local transcript storage is unchanged.
