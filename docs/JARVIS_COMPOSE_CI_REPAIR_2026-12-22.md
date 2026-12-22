# Jarvis Compose CI repair — 2026-12-22

## Scope

Test-only repair on the existing product branch `feature/jarvis-connected-agent-ui-20261221`. No production UI, authorization, transport, journal, provider, model, release-signing or Build380 code was changed.

## Failure evidence

- Product PR: #283.
- Failed exact-head Android CI run: [51170667920](https://github.com/rjmjr69/Nous/actions/runs/51170667920).
- Source head under test: `3a43a76c0ce19526247f87ac034fa8842748c19a`.
- Diagnostics artifact: [17595226169](https://github.com/rjmjr69/Nous/actions/runs/51170667920/artifacts/17595226169).
- Full debug unit tests: 1,065 executed, 2 failed.
- Docs hygiene run: 51170667814 passed on the same source head.
- The failed run produced no APK artifact.

### Failure 1 — owner acknowledgement test

`unknownOutcomeRequiresOwnerAcknowledgementBeforeLocalDismissal` clicked a generic toggleable semantics node and immediately asserted that the local-record dismissal button was enabled. The captured semantics tree showed the button still disabled at that assertion.

Repair: after the click, wait for Compose to become idle, assert that the acknowledgement control is checked, then assert that the button is enabled. The owner acknowledgement requirement and warning remain unchanged.

### Failure 2 — chat draft handoff test

`chatDraftIsNotHydratedUntilOwnerUnlocks` timed out waiting for the explanatory draft-review note after starting discovery.

Repair: instrument the test callback with atomic discovery/pairing observations and a captured parse failure; wait for the pairing check or explicit parse failure; then assert the discovered agent identity and paired state before asserting the review-only note and exact draft text. This preserves the privacy boundary: the draft must remain absent while locked and may appear only after owner unlock plus successful discovery of the already-paired agent.

## Repair commit

- Commit: `f29f7e6f0b265b3e2412ed3d56caff0581368440`.
- Changed file: `AetherAI/app/src/test/java/com/aetherai/app/agent/A2aAgentWorkspaceScreenTest.kt`.
- No production source changed.

## Validation status

- Exact-head CI on `f29f7e6`: pending; GitHub did not report a run immediately after the contents-API commit.
- Exact-head docs hygiene, continuity and process-death/no-replay: pending.
- APK artifact and signing verification: pending; no install candidate approved.
- PR #287 is stale: its base SHA is `bee8fe3a27a59a0433e31d84e6456c9111067c29`, while PR #283 now points to `f29f7e6f0b265b3e2412ed3d56caff0581368440`; GitHub reports #287 mergeable=false. Reconcile/rebase only after #283 is validated.

## Integration constraints

- PR #283 remains stacked on PR #210's `feature/unified-capability-catalog-20261216` branch.
- PR #210's current head is `db800de067c2780aba269f62aed76cf743331ddf`; its earlier green checks target an older head, and independent human approval remains outstanding.
- Do not merge PR #283 or #210 until exact-head checks and required review/approval are satisfied.
- Preserve the owner-tested Build380 installation. Do not recommend uninstalling it or replacing it with an unverified artifact.

## Next action

Create a main-targeted validation-only mirror of the repaired product source to trigger exact-head Full/Lite, docs, continuity and process-death workflows. Mark that mirror DO NOT MERGE, inspect all results, then repair any remaining failures on the product branch.
