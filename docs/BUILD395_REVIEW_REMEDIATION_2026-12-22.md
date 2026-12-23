
## 2026-12-23 follow-up — canonical imported UUID handling

A final security review found that UUID validation intentionally accepts upper-case hexadecimal and trims whitespace, while the file-path and encryption-purpose helpers preserve different portions of the raw identifier. Without canonicalization, an uppercase/whitespace-padded backup UUID could be treated as distinct from the same lower-case indexed UUID.

Repair on PR #280:
- `ConversationStore.newId(preferredId)` now trims and lowercases the preferred UUID using `Locale.ROOT`, checks indexed/allocated/tombstoned IDs case-insensitively, and consults the owner-data gate before reading the encrypted index.
- `SecureKeyVault.restoreAllConversationsDetailed` canonicalizes imported IDs before duplicate lookup and reservation.
- Added a regression test for uppercase/whitespace normalization and case-insensitive collision avoidance.
- This preserves the stale-save tombstone and explicit restore behavior; it does not weaken the ID allocation guard.

Source/test checkpoint: `a7b0f8c894b628b045e935e6482cdff1f28dd64c`. All earlier CI runs on `1e464fade4223ec260fa0616d83a7ca1c3b3b59b` are superseded for this change; fresh exact-head validation is required.


## 2026-12-23 validation follow-up — test fixture allocation correction

Fresh mirror run `51224248657` on product checkpoint `c1347cae51705e598acffba4b83f20bcb71afbcf` ran 995 Full tests and failed one assertion in `BackupRestoreReportTest.restoreOperationReportsImportsDuplicatesMalformedAndFailedSaves`: expected one imported conversation but observed two. The diagnostic XML shows the new tombstoned-restore regression passed. The actual issue was the older test fixture seeding its "existing duplicate" via `store.save(duplicateId, ...)` without first allocating that UUID. The new production guard correctly rejected that fixture write, so the subsequent backup restore was no longer a duplicate.

Correction on PR #280:
- The fixture now calls `store.newId(duplicateId)` and asserts the requested UUID was reserved before saving the existing conversation.
- No production behavior was weakened or changed for this correction.
- New deleted-ID explicit restore test passed in the same failed run.
- Test-fixture correction commit: `094c6aafc198fdcc7a535a5265fc72620e17eba1`.

Other gates on the same checkpoint: docs hygiene `51224248823` passed; continuity `51224248900` passed; release workflow identity `51224248916` passed. Process-death/no-replay `51224248776` remains in progress. Fresh exact-head Full/Lite, lint, R8/APK assembly, process-death and supporting gates are required after this test-only fix.

## 2026-12-23 follow-up — explicit backup restore reservation

The first exact-head Android run after tombstone protection exposed one compatibility regression: `SecureKeyVault.restoreAllConversationsDetailed` imports valid UUIDs from user-selected backups, but the new store guard correctly rejected them because they had not been allocated in this store. The failing test was `BackupRestoreReportTest.restoreOperationReportsImportsDuplicatesMalformedAndFailedSaves` (Full unit test run `51222330011`; 994 tests, one failed). This was a real restore-path bug, not a reason to weaken tombstones.

Repair on PR #280:
- `ConversationStore.newId(preferredId)` explicitly reserves a preferred valid UUID only when it is not already indexed, allocated, or tombstoned; otherwise it generates a fresh UUID.
- Explicit restore checks duplicates against the existing index, reserves the imported ID through that API, and only then writes the transcript.
- A deleted UUID in the current store instance is never reused by backup restore; an explicit restore gets a fresh ID. The old UUID remains unreadable.
- Added regression coverage for explicit restore after deletion, including remapped ID and restored message verification.
- Updated Build395 changelog.

Code/test checkpoint: `5375af16859c99f9e963e2f8e85f7899911459db`. Changelog checkpoint: `fb6cc7c7c5820932606a1c841e8fe974549bacf5`. Fresh exact-head Full/Lite, lint, R8/APK, process-death/no-replay, docs hygiene, continuity and release workflow checks must be run after the final docs/ledger sync. The prior failed run does not validate this repair.

---

## 2026-12-23 — deleted-conversation resurrection repair

**PR #280 branch:** `fix/build395-review-findings`  
**Code/test checkpoint:** `855f0eb4f0259912e4a8bbcd56e0cc8a21c6143a`  
**Base:** `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**Status:** implemented on the existing candidate; exact-head CI and independent review pending. This does not remove PR #210's integration prerequisite and does not authorize a standalone merge to main.

### Finding and repair

A synchronized stale `save(id, snapshot)` could previously recreate both a deleted transcript file and its index entry because any missing UUID was treated as a new conversation. Synchronization alone did not prevent the ordering where a queued save acquired the monitor after delete.

The repair:
- Tracks IDs issued by `newId()` and permits a missing index entry to be created only for an ID allocated by this store instance.
- Records deleted IDs in a process-lifetime tombstone set before disk mutation; stale saves, loads, list results, renames and searches cannot revive or surface them.
- Serializes allocation, save, delete, load, list and search through the store monitor. Existing indexed conversations remain writable; newly allocated IDs remain saveable.
- Adds deterministic tests for save → delete → stale save, absence from the transcript file/index/load/search, and successful save/load of a newly allocated ID.

### Validation

The code and test changes are committed on this branch. GitHub Actions runs triggered during the repair sequence were superseded by subsequent exact-head corrections; no passing test result is claimed from those earlier heads. Run fresh Full/Lite unit tests, lint, R8/APK assembly/size, process-death/no-replay, docs hygiene, continuity and release-workflow identity against the final documented head. Preserve Build380 and keep PR #280 blocked from standalone main merge.

---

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


## Activation-marker test correction — 2026-12-23

- Validation mirror PR #304 run `51206683614` reached Full unit tests and reported six failures in `LocalDeviceProviderTest`.
- Root cause: the prior `android.system.Os.rename` wrapper did not replace an existing marker under Robolectric as expected; the marker content remained at the pending state. In addition, `markModelActivationRejected` ignored the Boolean returned by the atomic writer and always reported success. This could make a rejected candidate appear accepted and cause recovery to discard the previous backup.
- Replaced the marker publication primitive with Java NIO `Files.move(temp, marker, ATOMIC_MOVE, REPLACE_EXISTING)`. The temporary file is still fully written and `fd.sync()` is called before the same-directory atomic move. The API is available at the project's minSdk 26.
- `markModelActivationRejected` now returns success only when the atomic write succeeds and the published marker contains the expected rejection value. `rejectModelActivationAndRestorePrevious` stops if it cannot publish the rejection marker.
- Added regression tests for an unreadable marker blocking promotion without touching the target and for a failed marker publication being reported.
- Source commits: `f0a4ccb917f542eec292211b58295f21b0cbf922`; tests: `f2c4ea75d8a399c597a8592e09915f46c7d4d1a5`, `bafc46c6217a403726c69eed8566ccedbecb86cd`.
- The six failing tests and process-death run `51206683653` were on the prior head; fresh exact-head validation is required. No Build395 APK is validated yet.


## 2026-12-23 follow-up — FreeAI device-flow hardening and UUID identity boundaries

PR #280 received a focused remediation batch on the product branch `fix/build395-review-findings`.

### FreeAI device authorization

- OAuth polling now accepts a 2xx access token only when the OAuth `error` field is blank; an unknown non-empty error fails closed even if a token is present.
- Server-provided polling intervals are clamped to 1–30 seconds. Repeated `slow_down` signals cannot grow without bound, and each delay is capped by the remaining authorization deadline. Session expiry is bounded to 30–900 seconds.
- Device, token-poll and token-test response bodies are read with a 64 KiB ceiling; oversized bodies fail with an explicit error instead of being fully buffered.
- Device code, user code and verification URL lengths are bounded before values are retained or used. Verification URLs accept only HTTPS on `freeai.com` / `www.freeai.com`, with the default port or explicit port 443.
- Regression coverage now includes unknown OAuth error plus token, alternate HTTPS port rejection, interval overflow/repeated-increment boundaries, remaining-deadline delay, oversized body rejection, and device-field length limits.

### Conversation UUID identity

- All public ConversationStore load/save/rename/delete paths normalize valid UUIDs to lowercase using `Locale.ROOT`; encryption purposes and tombstones use the same canonical identity.
- Legacy index records are normalized and case-variant duplicates collapse to the newest record.
- Safe file resolution prefers the canonical lowercase filename and can locate an existing legacy uppercase filename without relaxing canonical-path containment.
- Loading now requires an indexed or newly allocated identity, and preferred-ID allocation refuses to reuse an orphaned legacy file. This prevents an unindexed leftover file from resurfacing after deletion.
- Added a regression that converts a stored transcript and index record to uppercase, reads/renames it through the alternate spelling, deletes it through lowercase, and verifies alternate-case stale operations cannot restore it.
- Backup restore already canonicalizes imported IDs and reserves them through `newId(preferredId)`; the new store-boundary normalization closes the remaining mismatch.

### Source commits

- FreeAI bounds and fail-closed logic: `611dbb0bc84d93e9e50e24cbe28d11d22cdee727`, `c79cae0e8a651dd2f1255b0f43c715d7ef0fda12`, `bc2cb8acdc68d4ab24e6260f29736506d8b6c26d`, `536a18ce9a0ddd4b818e5883add60f61285cf6bf`, `ab9c0d44f049a04ed6b4f201b4f599296c8b9487`.
- Conversation identity normalization and regression: `d9433813abe9512ee67cec8d37fc758f0d6cc6f8`, `96cd68253ea53457225cb7568418769c5a79d0b6`, `25afe4b4bcab09f6fdbadba6a9fde381f7f8b9e1`, `1161d350b162663b69650130a5033d4a2a7904b0`, `ed292e4a9c07761ec34efa174ef8b2721f11153f`.

### Still open

- Deterministic fake-based tests for the Full `LocalEngineHolder` lifecycle are still required: active-stream cancellation exactly once, Conversation-before-Engine close, replacement waiting for close, failed cancel/close poisoning, and post-publication caller cancellation/handoff.
- The above source changes have not yet been validated by fresh exact-head Android Full/Lite CI. All prior run IDs are stale for this changed source. Run Full/Lite tests, lint, R8, APK/size, SBOM/OSV, process-death/no-replay, docs hygiene, continuity and release identity on the final documented head.
- No merge, owner signing, Build380/381 modification, or device acceptance is claimed.
