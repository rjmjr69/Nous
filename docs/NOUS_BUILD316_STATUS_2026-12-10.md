# NOUS Build316 status — December 10, 2026

## Candidate

- Branch: integration/build316-mainline-agent-dispatch-port
- Base: main / Build305 commit 3a0ebf814a9b633072a39132e47e5adbdfaa4eda
- Version: 1.10.303 / versionCode 316
- Scope: clean mainline port of the validated Build306 agent action dispatch-enforcement feature.
- Not merged; no release signing or distribution.

## Ported implementation

- Encrypted DataStore journal is injected into production AgentToolRegistry.
- Consequential tools fail closed if the journal is unavailable.
- Atomic per-task/step unresolved-action reservation blocks concurrent different UUID attempts.
- Stale PREPARED records are only resolved CONFIRMED_NOT_APPLIED when no handler could have run.
- DISPATCH_STARTED is durably committed before consequential handler entry.
- Owner session, guest state, registration, capability and paid-use authorization are rechecked immediately before handler entry.
- Cancellation, exceptions, non-success results, failed verification and verification timeout become OUTCOME_UNKNOWN.
- CONFIRMED_SUCCEEDED is written only after independent host-side result verification.
- DataStore 1.3.0 uses an application-scoped IO + SupervisorJob context.
- Build306 executor, registry, journal persistence and concurrency tests were ported.

## Source provenance

Selective source port from PR #55 branch security/build306-agent-dispatch-idempotency-enforcement. The original PR's exact-head push #1958 and PR #1959 passed, but the clean mainline port must run its own validation. Mainline source base is Build305, so no Build306 branch ancestry is imported.

## Pending validation

- Exact-head push CI.
- Exact-head PR CI after opening the integration draft.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, metadata, source archive and artifacts.
- Physical-device owner/guest and interruption acceptance remains owner-gated.

## Next

1. Validate Build316 on exact head; correct any merge-port differences.
2. Port Build307 Work Center shortcut and Build308 outcome-review UI sequentially.
3. Port Build309 provenance summaries and Build311/312 overflow latches, reconciling their shared files.
4. Port Build310 crash-boundary tests without overwriting later provenance tests.
5. Port Build313 compact Tasks scrolling and Build314 OpenRouter strict-privacy/routing/attribution changes.
6. Port Build315 owner provenance acknowledgement after its own CI passes, then set one coherent version/build number.
7. Run combined Full/Lite tests, Lint and APK assembly on the final integrated head before any merge review.

No feature merge, signing, distribution or automatic external-write retry is authorized.
