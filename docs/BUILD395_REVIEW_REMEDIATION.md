## 2026-12-21 — Ported PR #279 crash-safe model-promotion state machine

The branch comparison found that PR #279 had eight unique commits after the point where PR #280 forked. The critical model-promotion code and regression coverage have now been ported rather than dropping that work:
- Pending state written before either rename, with distinct previous/no-previous states.
- Recovery processes both backups and marker-only transactions.
- Rejected candidates cannot become rollback sources.
- Marker deletion precedes backup consumption during rollback.
- Smoke activation accepts only the exact managed candidate with the final rejected marker.
- Tests cover process-death windows and exact candidate resolution.

PR #280 already contains the OpenRouter free-router quota alias guard; the unique PR #260 commit does not need a separate cherry-pick. Current source checkpoint: de377a56a65ec33f7933ebdab66440040acf0e4d. Exact-head CI and independent review remain pending.

---

## 2026-12-21 — Activity recreation export edge case

The pending generated-code export no longer stores the potentially large source text only in transient Compose state. It writes the payload to a temporary app-cache file, saves only that file path with rememberSaveable, streams the file to the user-selected destination, and deletes the temporary file on success, failure, or picker cancellation. The path is validated to remain directly inside NOUS's cache directory before reading.

Current exact source checkpoint: '0751b1896113d83baccb52974de49814cecf6d1c'. Exact-head validation is pending.

---

## 2026-12-21 — Additional review findings addressed

- **Fallback/data egress:** Unsupported-capability errors are no longer automatic failover-eligible errors. Gemini Nano and local-device preflight capability failures stop before a cloud route; settings copy now discloses that enabled backups receive conversation/context.
- **Saved local model selections:** every nonblank local_device model ID is Free Only eligible, preserving imported and legacy selections without allowing cloud billing.
- **Penpot callbacks:** intent intake and callback dispatch now compare against the installed BuildConfig.APPLICATION_ID; tests cover Full, Lite, and test IDs.
- **FreeAI authorization lifecycle:** the provider settings surface cancels its pending job on disposal and checks coroutine activity before saving the token.
- **FreeAI provenance:** intermediate SSE chunks now carry response metadata already observed, preserving it if the stream later fails.
- **Gemini Nano context, updater suffix, JSON Authorization redaction, continuation tool-trace duplication and exact inventory-question matching** were corrected in earlier commits in this same candidate.
- **Still outstanding:** inspect the full CodeRabbit review for any remaining findings (including any low-priority Activity-recreation edge cases), run exact-head CI and device acceptance separately, and obtain independent approval before merge.

Current source checkpoint: '46fdd6321f3ef8eece45f3cd51cca11ea3b56fe4'. Prior green checks are stale.

---

## 2026-12-21 — Exact-candidate activation smoke test and action-safety policy

- Verified and fixed CodeRabbit's major starter-model issue: pending candidates are excluded from normal routing by design, so the activation smoke test must not use normal resolver fallback. PR #280 now uses a candidate-only resolver under the model-use lease and has a regression test for exact candidate selection.
- Owner-access loss immediately after download now attempts non-cancellable engine unload and rollback before returning.
- Marker-aware recovery removes the rejection marker before consuming the backup; failed marker writes route through recovery.
- Adopted five general safety principles in `docs/NOUS_ACTION_SAFETY_PRINCIPLES.md`; explicitly rejected NOCA integration, dependency, controllers, sandbox and runtime.
- **Still outstanding:** CodeRabbit identified additional review issues (Gemini Nano context preservation, fallback/data-egress consent, FreeAI attempt ownership, updater test-suffix comparison, redaction edge cases, tool-trace duplication, and other correctness findings). These must be individually verified, fixed or documented as false positives, tested, and reviewed before merge. Green checks from the prior SHA are not current validation.

---

## 2026-12-21 — FreeAI downstream privacy disclosure

The FreeAI connection UI now explicitly warns that FreeAI routes prompts to third-party model providers, that providers may receive prompts/outputs and some may retain or use inputs for training, and that users should not send passwords, private keys, sensitive personal information or confidential material without checking the selected provider's terms. This closes the privacy-UX gap identified in the official FreeAI API documentation. The warning is separate from the Free Only billing restriction; free pricing does not imply private processing.

---

## 2026-12-21 — Final Build395 review-remediation checkpoint

- Fixed the exact-head Kotlin compile failure in `ProviderSettingsSection`: `localFallbackEnabled` is now included in `ProviderSettingsBindings`, delegated in the composable, and passed from the owning state.
- Hardened model replacement so a previously rejected candidate is not treated as the known-good rollback file. The stale rejected bytes and marker are removed before replacement; a new starter candidate is marked pending after the previous accepted file is safely backed up and before the new bytes become the target.
- Added a regression test for replacing a rejected candidate without preserving it as the previous model.
- The preceding exact-head run failed compilation at `MainActivity.kt:1553` because the binding was missing. That run is superseded; final-head Full/Lite, process-death, docs hygiene, continuity and release-workflow checks must be verified after this checkpoint.
- PR #280 is the consolidated main-target candidate; PR #279, #276, #245 and #244 are predecessor branches and must not be merged separately. Preserve Build380 and do not claim device acceptance or production signing.

---

# Build395 independent-review remediation

**Observed:** 2026-12-21T13:57:20.477Z  
**Consolidated main-target PR:** https://github.com/rjmjr69/Nous/pull/280 (supersedes PR #279)  
  
**Branch:** `fix/build395-review-findings`  
**Code head before this documentation checkpoint:** `e59c099fd66fbb3dd18b8fe172aac5256210a5c3`  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c`  
**State:** Source changes committed; PR #280 is ready for review; exact-head validation pending.

## Review findings fixed

1. **Quoted cookie redaction:** The diagnostic redactor now handles JSON-quoted `Cookie` and `Set-Cookie` header names and quoted values, including arbitrary cookie names such as `sid`. Regression test added.
2. **Conversation-copy truncation:** Conversation text is redacted without the diagnostic 48,000-character global cap. Provenance additions remain separately bounded; long conversation regression test added.
3. **New Chat while replying:** The UI now calls the conversation-switch coordinator directly. That coordinator owns cancellation, join and persistence, avoiding the prior interrupt-then-switch guard race.
4. **Tool provenance retention:** Stream message replacement carries forward completed tool outcomes; tool-loop failure exits return accumulated trace; a regression test covers a later incomplete provider stream.
5. **Lite test identity:** Updater edition detection now recognizes package segment `lite` in both `com.aetherai.app.lite` and `com.aetherai.app.lite.test`; Full/Lite release/test identities are covered.
6. **Release preview consistency:** Release workflow consumes the same `NOUS_DEV_KEYSTORE_BASE64` secret as build CI and validates actual test package/version suffixes, preserving side-by-side installation with Build380.
7. **Penpot callback routing:** Runtime redirect URI now derives from `BuildConfig.APPLICATION_ID`, matching the existing `${applicationId}` manifest intent filter. Hosted client metadata branch `penpot-cimd-v3` advertises Full/Lite release/test redirect URIs; metadata commit `653b0e3fba8057fafa6232756687eace157d9b8b`.
8. **Freebuff access boundary:** Documentation now limits use to manually supplied sanitized advisory packets. GitHub repository read/write integration is blocked unless the owner separately changes policy.
9. **Local model recovery and fallback:** Saved model-path validation now runs after promotion-backup recovery. Deleting the selected model disables local fallback.
10. **Local model concurrency/cancellation:** Starter initialization acquires the single-engine model lease. HTTP connection disconnect is registered for cancellation onset rather than job completion.
11. **Unload status:** UI status reports Unloading immediately while native close is queued.
12. **Conversation persistence test:** Cancellation test now asserts the save actually completed, not merely that it started.
13. **Pending promotion boundary:** The activation-rejection marker is written after the prior file is safely backed up but before the candidate is renamed into the live path. Cancellation in this window restores the prior accepted model under the mutation lease. Regression coverage verifies pending promotion rollback.
14. **Acceptance contract:** Updated the legacy Build378 source contract to assert the new Lite package-segment helper and `.lite.test` coverage rather than the obsolete `.endsWith(".lite")` implementation.
15. **FreeAI route provenance:** FreeAI Auto responses now capture the actual served model, provider (when supplied) and token usage in response metadata for both JSON and SSE responses; regression tests cover the `auto/chat:free` route.
16. **Starter model source pin:** The Qwen3 no-think artifact URL is pinned to the reviewed immutable Hugging Face revision. Live redirect metadata confirmed HTTPS 302 to the allowlisted `us.aws.cdn.hf.co`, final 200, expected 347,251,840-byte size and SHA-256; regression coverage locks URL, size, hash and host.

## Validation status

Prior PR #279 exact-head evidence at `031135d1b861a0047c302d3a08722579df66afeb` (the final PR #280 head is different):
- Process-death/no-replay: success (run 50814393498).
- Agent continuity: success (run 50814393564).
- Docs hygiene: success (run 50814393464).
- Full/Lite Gradle tests, lint, R8, APK assembly, SBOM/OSV: passed on predecessor PR #279 (run 50814393510; 969 tests per variant, zero failures/errors).
- CodeRabbit: skipped by service review limit; no fresh CodeRabbit approval is claimed.
- Copilot review: requested; no completed independent response recorded yet.

The remediation branch has not yet been validated at its final exact head. PR #280 carries the full PR #279 ancestry plus these review fixes. Initial preflights caught an invalid agent-state status enum, a stale Build378 source-contract assertion, and a stale release-evidence SHA; all were corrected. A subsequent Gradle attempt reached project configuration but could not resolve the CycloneDX 3.6.1 plugin from the configured repositories before compilation; the failed job was retried. Treat this as dependency-resolution infrastructure failure, not a source compile result. All exact-head checks must pass on PR #280's final head before mainline merge. Inspect test reports, APK hashes, signer metadata, SBOM and OSV output. No Galaxy S23 acceptance is claimed.

## Protected boundaries

- Build380 and `main` remain untouched.
- No production signing keys, secrets, provider credentials, Free Only behavior or owner permissions changed.
- Freebuff did not receive repository access; no external coding-agent task or result is claimed.
- The Penpot metadata update is limited to callback URI declarations for the existing public client; no token or secret material was added.

## Next action

Wait for PR #280's latest exact-head Full/Lite and process-death runs; inspect APK hashes/signers/SBOM/OSV and obtain independent review. PR #279 is now a superseded predecessor and must not be merged separately. Merge PR #280 to main only after every required gate passes.


## 2026-12-23 — delete failure-path remediation

Independent review found that the previous implementation ignored the return value of `File.delete()` and the MainActivity caller could clear the active transcript after a failed store operation. Remediation on current branch:
- `ConversationStore.delete(id)` returns Boolean and throws on durable I/O failure.
- The transcript index is updated under the store monitor; if transcript deletion fails, the old index is restored. If index persistence fails before the delete commit, the in-memory tombstone is removed and the original conversation remains accessible.
- If rollback also fails, the tombstone remains in memory so the current process does not expose or save the conversation.
- MainActivity clears the active transcript only on a confirmed `true` result.
- Added fault-injection tests for file-delete failure and index-write failure.

Current exact head `a7b20b494289bd322a70f28fff9bafbf85e7c66f`; fresh Full/Lite, process-death, docs, continuity and release checks queued as runs `51230047289`, `51230047120`, `51230047334`, `51230047118`, `51230047141`. The new Full native-engine lifecycle test seam remains outstanding; do not mark Build395 complete until those tests and exact-head gates pass.


# Build395 review follow-up — 2026-12-23

**PR #280** · `fix/build395-review-findings` · code/test checkpoint `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` · **ahead/behind:** 505 / 0
**Status:** targeted review fixes committed; exact-head validation is running. PR #280 remains blocked from standalone merge because PR #210 is the required Build380/Jarvis integration parent.

## Review findings and changes

1. **Late model rollback race — fixed.** `rejectModelActivationAndRestorePrevious()` now requires the candidate's pending/rejected marker to still exist. It no longer synthesizes a new rejection marker after startup recovery or acceptance has consumed the marker. Added regressions for late cancellation after recovery and late cancellation after acceptance with backup cleanup interrupted.
2. **Preview updater package mismatch — fixed.** Release preview assets are explicitly named `NOUS-Full-Test-...` / `NOUS-Lite-Test-...`. The updater matches test assets only to installed `.test` packages, and production packages cannot select those preview assets. Before opening Android's installer, the downloaded APK package identity must exactly match the installed application ID; an unreadable or mismatched APK is deleted and rejected.
3. **Conversation resurrection finding — verified already fixed in current source.** `ConversationStore` tombstones deleted IDs for the store lifetime, rejects stale saves for tombstoned IDs, and has a regression that saves, deletes, then attempts a stale save and confirms file/index/load/search remain absent. No duplicate change was made.
4. **CI acceptance contract — corrected.** The source-contract test expected the old updater test method name after the test was renamed for test-variant isolation. Updated it to assert the new updater tests, package-identity check, test-only release asset names, rollback guard and deleted-ID tombstone coverage.

## Commits

- `102e09811f18677b2f8d9c0f3534190ed56f1345` — prevent late rollback from rejecting restored model
- `0dc0a4e78d8b20c221c4da3f6a0447d0c8d02c7d` — late rollback/accepted-model regression tests
- `bdfbf26ea02b049ee7882e0cc7acf4b94f01327b` — updater test-variant and package-identity enforcement
- `98100ac953e9dc8779cb9e574e227b71b88a2efc` — updater regression tests
- `0cb91f897a5f9cc785753e530175280d84b0cf3c` — test-preview release asset naming
- `6fa9bbee2d3c4110a06a6c65bb073ca67c688049` — update CI acceptance contract for the new safeguards

## Exact-head checks on `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`

- Docs hygiene `51425324685`, job `158904082116`: passed.
- Agent continuity `51425324705`, job `158904081921`: passed.
- Release workflow validation `51425324723`, job `158904082186`: running.
- Android Full/Lite `51425324682`, job `158904082496`: running.
- Process-death/no-replay `51425324733`, job `158904132773`: running.

The preceding Android run `51425081604` on `0cb91f8` failed before Gradle compilation because the Python acceptance contract still expected the old test method name. The exact assertion was updated in `6fa9bbee`; that failure is superseded and is not evidence of a Kotlin test or APK failure. Do not carry earlier green checks forward to a different head.

No merge, owner-signed APK, or physical-device acceptance is claimed. Preserve Build380/381 and keep PR #280 separate until PR #210 completes its exact-head validation/review and the approved selective integration route is ready.
