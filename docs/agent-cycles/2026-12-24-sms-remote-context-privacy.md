# SMS content local-only privacy repair — 2026-12-24

**Parent workstream:** PR #310 (`fix/sms-owner-safe-dispatch-20261223`)  
**Parent head:** `4a803cf1bdcb2651cacb5bb100fa7385678e6d35`  
**Child branch:** `fix/sms-local-only-context-20261224`  
**Scope:** Android runtime source, focused unit tests and continuity records. Build380 installation, signing material and release state were not touched.

## Verified finding

The current #310 MainActivity still assembled recent notification bodies and SMS inbox bodies into `textCtx` whenever the latest prompt contained words such as "text", "sms", "message", "inbox" or "reply to". That context was appended to `deviceContextText`, which was inserted into the provider request history. This meant a request that merely mentioned messages could cause private message content to be transmitted to the selected remote model without a separate disclosure/consent step.

There was a second exposure path: explicit local SMS reads were returned as assistant chat messages with `modelId = "sms"`. The conversation history builder previously copied recent messages into subsequent remote requests without excluding those local SMS results. Even if the initial read remained local, a later unrelated cloud turn could receive the previous SMS body.

## Correction implemented

1. Removed automatic SMS/notification body collection from the generic remote device-context builder.
2. Added `RemoteHistoryPrivacyPolicy.filterForRemoteModel()`, which removes local assistant messages tagged with `modelId = "sms"` from the outbound model-history projection.
3. Applied that filter when constructing `baseHistory` for remote provider requests.
4. Kept the original SMS result in the local chat transcript and conversation store. The filter changes only the remote request projection; it does not erase the owner's local result.
5. Added regression tests for local visibility, remote exclusion, case-insensitive tagging, preservation of user requests/order and unrelated assistant messages.

## Safety boundary

Explicit message retrieval remains a local phone-command operation with the existing owner-session and permission checks. This patch does not add a new route for sending message contents to a remote provider. If future product behavior intentionally allows remote analysis of message contents, it must have a separate explicit disclosure/consent flow and tests; default behavior remains local-only.

## Validation required

- Focused `RemoteHistoryPrivacyPolicyTest`.
- Android Full/Lite CI on the exact child head.
- Process-death/no-replay validation because the patch changes conversation-history projection and touches MainActivity.
- Docs Hygiene and Agent Continuity on exact child head.
- Independent review of the privacy boundary and the interaction with sibling PR #317.
- No physical-device acceptance claimed until owner tests the resulting APK.

## Rollback

Revert the child commits or close the child PR. The parent #310 branch remains unchanged. The patch is isolated to MainActivity, one pure data-policy helper, tests and continuity documentation.
