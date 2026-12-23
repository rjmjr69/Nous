# Build395 review remediation — 2026-12-22

## Candidate

- PR: #280 — Build395 model activation and recovery repairs.
- Branch: `fix/build395-review-findings`.
- Prior reviewed head: `4315703fdd0dd0204d2d52104e506b71086b0861`.
- Current code head before this documentation checkpoint: `f8a3f9389e68ab95dcf7b1527ea889de2c1b4298`.
- Base: `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`.
- Status: branch-only; exact-head validation and independent approval are still required.

## Review findings addressed in this repair batch

1. **Gemini Nano runtime context provenance.** Added an explicit ephemeral `ChatMessage.isRuntimeContext` marker. MainActivity marks only host-authored context messages. Gemini Nano extracts only explicitly marked context and excludes those messages from native conversation turns. Retained assistant replies can no longer be mistaken for trusted runtime context when a history window begins with an older assistant message. Regression coverage includes a retained assistant answer.
2. **Crash-safe model activation markers.** Added same-directory atomic marker replacement using a synced temporary file and Android `Os.rename`. Pending, rejected and recovery marker writes now use the atomic helper. A crash cannot leave a deliberately truncated marker as the normal publication path.
3. **First-install rollback correctness.** When a rejected first-install candidate cannot be removed, the rollback result is now false; the pending marker is not cleared merely because there was no previous model.
4. **Repeated starter setup.** `LocalModelFileInfo` records when the downloader reused an already accepted starter model. The activation flow uses normal accepted-model resolution for that case and does not reject/disable the accepted model if a repeated smoke check or owner-session transition fails. Newly downloaded pending candidates retain the exact-candidate acceptance path and rollback behavior.
5. **Code export cache failure.** Cache-file creation now handles write exceptions, removes partial files, surfaces an actionable error and rethrows cancellation after non-cancellable cleanup instead of allowing an uncaught coroutine failure to crash the app.
6. **External GUI-review input boundary.** The FreeAI GUI review brief now permits only sanitized written descriptions/source excerpts; screenshots are not permitted under the existing handoff policy.
7. **Candidate ledger accuracy.** The candidate head and next action are refreshed below; PR #280 must not bypass the PR #210 Build380/Jarvis integration and independent review prerequisite.

## Changed files

- `AetherAI/app/src/main/java/com/aetherai/app/data/ChatMessage.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/GeminiNanoRequestPolicy.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/data/GeminiNanoRequestPolicyTest.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`
- `AetherAI/app/src/main/java/com/aetherai/app/data/LocalDeviceProvider.kt`
- `AetherAI/app/src/test/java/com/aetherai/app/LocalDeviceProviderTest.kt`
- `docs/FREEAI_NOUS_GUI_BUILDER_AGENT.md`
- `docs/agent-state.json`
- `docs/ACTIVE_HANDOFF.md`

## Validation and merge gates

- Follow-up source commit `01ac5bb1b42ceb40a98c5483d10cbd00b79653d4` additionally requires the existing starter to be accepted before it can be tagged as reused; `b9704e9ce3d037d85ceefc784020671fb1bc18a4` corrects UI status for retained accepted models. No exact-head CI result is claimed for these source changes yet.
- Full/Lite tests, lint, R8, APK assembly/size, SBOM/OSV, process-death/model-promotion recovery, docs hygiene and continuity must pass on the final candidate head.
- The previous green PR #280 run targeted the older head `4315703fdd0dd0204d2d52104e506b71086b0861`; it does not validate these changes.
- PR #210's current branch head and approval status must be rechecked before integration. Do not merge PR #280 directly to main as a standalone candidate. After PR #210's Build380/Jarvis branch completes exact-head validation and independent review, selectively rebase/port the Build395 fixes into the approved integration path and validate that combined head.
- Preserve Build380. Do not install an unverified APK or rotate signing identity.


## Validation correction — 2026-12-23

- Main-targeted validation mirror PR #304 initially failed Android CI run `51204961810` at Kotlin compilation: two nullable `String?` status values were assigned to non-null `String` state in `MainActivity.kt` lines 10595 and 10636.
- The process-death run `51204961734` booted the emulator successfully but failed at the same Kotlin compilation step; this is not an ADB/emulator infrastructure failure.
- No unit tests or APK assembly ran on that attempt.
- Fixed both assignments with `.orEmpty()` in commit `e08802b9e785252708f19e73b6f2b5b8392ca61a`.
- Fresh exact-head Full/Lite, process-death, docs and continuity validation is required after this correction. Prior green run `50868008886` and failed run `51204961810` do not validate the corrected head.
