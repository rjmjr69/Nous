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

## Validation evidence

On final PR #332 head `0d86b75d8678aa50508e0baa2d1db5a952d6af5a`:
- Android Full/Lite CI `51646754942` — SUCCESS.
- Docs Hygiene `51646754954` — SUCCESS.
- Agent Continuity `51646755054` — SUCCESS.
- Full/Lite debug APK artifact `17793557315`; diagnostics/test reports `17792319952`; supply-chain evidence `17793716872`.
- Process-death/no-replay was not run specifically on this child because the change is a stateless per-provider history projection and does not alter lifecycle, persistence, or replay behavior. This is a scope-based non-run, not a passing child check.
- Parent PR #210 later passed its full integration validation and was merged to main. Current main Build396 exact-head Android, Docs Hygiene, and Recovery Snapshot runs are `51984608728`, `51984608694`, and `51984608699`, respectively.

## Integration status — updated 2026-12-27

- PR #332 merged into parent PR #210 at `a668d5ee803b1708ec8dc29dad8286e06b8b8c4c` on 2026-12-24.
- Parent PR #210 merged into main at `d01483a7703d05338029a2b28957d03ad67d02b4` on 2026-12-25. The per-provider-attempt projection is therefore integrated through the parent stack; parent reconciliation is complete.
- **Independent privacy review remains PENDING.** PR #332 has no submitted independent review. The prior review request is not evidence that a review occurred.
- Owner Galaxy S23 acceptance remains a separate pending gate. Automated CI does not establish device acceptance or production privacy acceptance.
- Do not describe the privacy workstream as fully accepted until the independent review and owner acceptance are recorded.

## Rollback

Revert the integrated change through the owning mainline history if a verified defect is found. No data migration is required; local transcript storage is unchanged. Build380 was not modified or replaced.

## Historical ledger correction — 2026-12-24

The first documentation-ledger update used two status values not accepted by `ci/check_agent_state.py`. Exact-head checks on documentation head `9cba1098d6096b5c2f9ac55b8e73db424b4a6ae1` therefore failed the Agent Continuity gate; Android CI stopped during source/continuity verification before Gradle tests and APK assembly. Docs Hygiene passed. This was a ledger-schema error, not an observed application test failure. Corrected `docs/agent-state.json` in commit `3a54973fe0aae74701fce151ddbe17c498c11294`; the earlier Android Full/Lite pass on code head `7a71a022eca25a18f45d816d35dd07834ed2c83c` remains valid for that code snapshot only.
