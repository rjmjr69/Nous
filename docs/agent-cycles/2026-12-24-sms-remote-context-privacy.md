# SMS local-only conversation-history privacy repair — 2026-12-24

**Parent PR:** #327, branch `fix/sms-local-only-context-20261224`.  
**Parent exact head:** `da42a16a33d955c3f74db49c6ff10e5547e24f27`.  
**This child:** `fix/sms-privacy-test-compile-20261224`, created from that exact parent head.  
**Observation:** 2026-12-24T15:32:28.951Z.

## Confirmed parent CI failure

- Android Full/Lite run: `51572327084` — FAILED.
- Process-death/no-replay: `51572326772` — passed.
- Docs Hygiene: `51572326974` — passed.
- Agent Continuity: `51572326863` — passed.
- The Android compiler rejected `RemoteHistoryPrivacyPolicyTest.kt:63`: `ChatMessage.id` is a `Long`, but the test compared it with the string `"stream"`.

## Isolated repair in this child

- Correct the assertion to compare against the actual fixture ID, `999L`.
- No production source, MainActivity, provider routing, SMS permission, dispatch, Gradle, workflow, signing, secret, or Build380 file is changed.
- The repair is intentionally limited to the failing test and this workstream record.

## Important privacy limitation — not yet VERIFIED

The parent helper has a `hasRemoteRoute` flag and MainActivity derives it from the full eligible route list before constructing one shared history list. In a mixed route set containing both an on-device route and a remote fallback, this can remove local SMS history before the on-device attempt. Therefore the current parent source does **not** yet prove that local routes retain SMS context while remote attempts exclude it.

A complete production correction needs per-attempt history projection in the router: preserve SMS-tagged local assistant messages for an on-device provider attempt, but remove them before every remote provider attempt, including automatic fallback. Add fake-provider regression coverage for both the initial local attempt and remote fallback. Do not claim this privacy boundary is complete until those tests pass on the synchronized source.

## Integration constraints

- PR #210 changes `OpenAiCompatibleProvider.kt` and the OpenRouter coordinator; PR #283 also changes `MainActivity.kt`. The #327 branch is stacked on an older #310 base, so route-level production edits must wait for parent synchronization and conflict review.
- This child does not edit MainActivity or router files.
- Keep the owner-tested Build380 installation untouched. CI debug artifacts are not release/update evidence.

## Validation

- Child exact-head Android Full/Lite, Docs Hygiene, Agent Continuity and process-death checks are pending.
- Independent review is pending.
- No physical-device acceptance, production privacy acceptance, merge, release or installation is claimed.

## Next actions

1. Verify the child test repair compiles and all exact-head checks pass.
2. Synchronize #310 with current #210, then reconcile #327 against that updated stack.
3. Implement and test per-provider history projection without overlapping unresolved MainActivity work.
4. Update this record with the exact verified result; retain a separate owner/device acceptance gate.
