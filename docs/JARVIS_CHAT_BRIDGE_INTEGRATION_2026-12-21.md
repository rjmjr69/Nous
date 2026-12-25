# Jarvis chat execution bridge integration — 2026-12-21

## Scope and source state

- Repository: `rjmjr69/Nous`
- Integration PR: [#210](https://github.com/rjmjr69/Nous/pull/210)
- Working branch: `integration/jarvis-chat-bridge-20261221` (fast-forwarded to the PR branch after source edits)
- Code head before this documentation sync: `50096a846018111a40ee2f8977a7be59a3d7bec2`
- Base/main observed: `40a2357c6f42c8086fbd89515502a6fa19c1250c` (Build378 / 1.10.324)
- PR comparison at code head: 575 commits ahead, 0 behind; 105 changed files.
- Build380 remains the protected, owner-tested baseline. Do not uninstall or overwrite it.

## Implemented on the branch

1. **Active chat path now reaches the unified bridge.** `MainActivity` supplies `NousAgentToolRuntime.executeChatToolCall` to `OpenRouterChatToolLoopCoordinator`. The runtime now routes read-only provider proposals through `executeCapability` and `UnifiedCapabilityExecutionBridge.executeSelected`.
2. **Owner-approved local note writes use the same bridge.** The note workflow still requires explicit note intent, owner session, encrypted destination, approval inbox grant and post-write storage/hash verification.
3. **Exact host-owned capability selection.** The runtime refreshes the catalog and narrows the resolver input to the exact registry-owned capability ID requested by the provider proposal. The bridge then checks exact descriptor equality against the current registry, built-in/native/device source, owner/guest state, arguments and trusted intent. Model output cannot supply or register a descriptor.
4. **Authorization/checkpoint behavior preserved.** The bridge now forwards caller dispatch authorization and checkpoint recording options into `AgentTaskExecutor`. A new unit test proves a denied caller authorization blocks execution before the handler runs.
5. **Read-only result verification retained.** Web search, source preview and Android Maps/Dialer/Clock launches retain their existing independent result-verification rules and safe output-size limit.
6. **Response-only pinch zoom.** Removed transcript-wide pinch/double-tap scaling. Assistant response text retains its per-message saved scale and double-tap reset; user messages no longer inherit a transcript zoom factor.
7. **Diagnostics attribution clarity.** The configured provider/route is labelled separately from the actual serving provider, which remains reported only from actual provider metadata.
8. **Note intent correctness.** The note task's host-locked intent now includes the actual requested title rather than a literal interpolation token.

## Files changed

- `AetherAI/app/src/main/java/com/aetherai/app/agent/UnifiedCapabilityExecutionBridge.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/agent/NousAgentToolRuntime.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/agent/UnifiedCapabilityExecutionBridgeTest.kt`

## Validation state

Exact-head workflows were triggered on code head `50096a846018111a40ee2f8977a7be59a3d7bec2`:

- Android Full/Lite CI: run [50903656096](https://github.com/rjmjr69/Nous/actions/runs/50903656096) — in progress at last check.
- Process-death/no-replay: run [50903656367](https://github.com/rjmjr69/Nous/actions/runs/50903656367) — in progress at last check.
- Docs hygiene: run [50903656102](https://github.com/rjmjr69/Nous/actions/runs/50903656102) — passed.
- Agent continuity: run [50903656093](https://github.com/rjmjr69/Nous/actions/runs/50903656093) — passed.

The documentation commit that follows does not change APK inputs. A fresh documentation/continuity validation is still required on the final PR head. Do not reuse an APK or call the new code device-accepted until artifact metadata, SHA-256, signing and the exact-head source manifest have been inspected.

## Remaining merge gates

- Complete Full/Lite unit tests, lint, R8, APK assembly, size, SBOM and OSV on the final code head.
- Complete process-death/no-replay on the final code head.
- Obtain and disposition a fresh independent review of exact PR head `50096a846018111a40ee2f8977a7be59a3d7bec2` or its final descendant.
- Inspect the full PR diff and verify there are no unintended changes from the 575-commit integration.
- Confirm GitHub approval/branch-protection requirements. Owner instruction to merge does not turn a failing or unreviewed build into a safe merge.
- Merge PR #210 only after the above gates pass; then validate main CI on the merge SHA and inspect the resulting artifact.
- Keep PR #280 model-acceptance repairs separate until its conversation-resurrection and model-rollback races are fixed and selectively ported.

## External-agent boundary

Freebuff is research/advisory only and has no GitHub write access. Coding changes are made by the authorized repository workflow; Freebuff must not be assigned commits, branches, merges or file edits.


## Independent review and remediation — exact reviewed code head `50096a846018111a40ee2f8977a7be59a3d7bec2`

CodeRabbit's read-only review (PR comment 7927299985) confirmed that the active chat path now reaches the unified bridge and that catalog duplicate checks plus exact descriptor equality prevent source substitution. It identified one P1 and three P2 findings:

- **P1 original intent binding — addressed:** `createOwnerApprovedLocalNote` now uses `AgentLocalNoteIntentPolicy.trustedTaskIntent(trustedUserIntent, title)` and binds that original explicit request into the `AgentTrustedTaskIntent`, task goal and approval envelope. Model-proposed title/body remain separately visible action arguments.
- **P2 NUL note mismatch — addressed:** `OwnerLocalNoteStore.isValidContent` rejects NUL characters and invalid bounds; runtime checks it before creating an approval request, and storage repeats the validation rather than silently stripping characters. Added `OwnerLocalNoteStoreValidationTest` for accepted bounds, NUL rejection, blanks and oversized inputs.
- **P2 code-toolbar zoom — addressed:** code content continues to scale with assistant response zoom, while toolbar labels use only the system font scale and controls have a 40dp minimum height.
- **P2 provider label — addressed:** diagnostics call `m.providerName` the “Responding provider”; the separate “Actual serving provider” field continues to use only actual upstream metadata.

These remediation commits are descendants of the reviewed source head. Fresh independent review is required on the new exact PR head; do not treat the previous review as approval of the later commits. The review did not run tests or inspect the UI on a physical device.
