# NOUS Agent Execution and Security Design — Current State December 11, 2026

## Authority model
The model may propose plans and tool arguments; the Android host owns identity, permissions, exact-action approval, action identity, persistence, dispatch, cancellation, verification, provenance and recovery. Model output cannot authorize itself.

## Current mainline
Build305 / 1.10.292 / code305 is main. PR #54 added the encrypted metadata-only idempotency journal. PR #54 is merged. Build306 dispatch enforcement and later cumulative work are candidates, not mainline.

## Required consequential-action lifecycle
1. Parse the request into a bounded task/step plan.
2. Resolve a registered host capability.
3. Validate arguments and bind them to task/step identity.
4. Re-check owner session, guest mode, capability grants and exact fresh approval.
5. Find the latest task/step attempt; never mint a new key while an earlier attempt is unresolved.
6. Atomically reserve the action and persist DISPATCH_STARTED before handler entry.
7. Execute with bounded waits and cancellation propagation.
8. Independently verify the result using host-owned evidence.
9. Record CONFIRMED_SUCCEEDED only after verification; record CONFIRMED_NOT_APPLIED only when the handler could not have run or authoritative evidence proves non-application.
10. Otherwise persist OUTCOME_UNKNOWN and require owner review.
11. Preserve provenance and display truthful status.

## Idempotency journal and dispatch enforcement
Build305 provides encrypted DataStore persistence with SecureKeyVault Android-Keystore-backed AEAD. Metadata-only records bind a host UUID to a SHA-256 fingerprint of validated arguments and the complete app-owned authorization envelope. States: PREPARED, DISPATCH_STARTED, CONFIRMED_SUCCEEDED, CONFIRMED_NOT_APPLIED and OUTCOME_UNKNOWN.

Build306 PR #55 passed push #1958 and PR #1959. Its dispatch enforcement is superseded by the cumulative clean-mainline integration candidate #69; do not merge #55 independently. #69 Build318 passed PR #2116 and includes dispatch enforcement, Tasks shortcut and owner outcome review. #70 Build319 passed #2171 and adds provenance acknowledgement. #72 Build320 passed code-bearing PR #2173 and applies strict privacy to actual OpenRouter requests.

## Journal integrity
Build328 PR #81 passed push #2332 and PR #2333. Empty persisted bytes, decryption failure, malformed plaintext, unsupported schema and oversized journal data are classified as DataStore CorruptionException. The default rethrow behavior is retained; corrupted bytes are not replaced with an empty snapshot. This preserves unresolved DISPATCH_STARTED/OUTCOME_UNKNOWN evidence.

## Process-death proof
Build321 PR #74 uses a host-controlled adb harness and a debug-only isolated service. The latest host workflow #67 and Android PR CI #2361 are in progress on head `1a662420f018fdfd12a51fd0dfbfe47dac34f16d`. Host #61 is invalid: no first handler result, no PID/replay assertion, tee masked the child failure. A pass requires force-stop, a different restarted PID, same encrypted journal reopened, replay blocked before handler entry, and durable handler count exactly one. Do not claim success from job conclusion alone; inspect the complete host report and logs.

## Provenance and privacy
Build319 #70 requires owner acknowledgement for external/derived provenance. Build320 #72 applies `zdr=true` and `data_collection=deny` to actual OpenRouter requests when strict privacy is enabled. Account-level retention settings remain a separate owner configuration requirement; request flags do not prove account-wide zero retention.

## Automation boundary
WorkManager may wake or surface bounded owner-review work. It is not an autonomous agent runner. No automatic retry/resume for unknown side effects. A remote endpoint without server-side idempotency or authoritative lookup can still produce an ambiguous result.

## Current candidates
- #69 Build318 — cumulative clean-mainline dispatch, Tasks and owner outcome review; passed #2116.
- #70 Build319 — provenance acknowledgement; passed #2171.
- #72 Build320 — strict OpenRouter request privacy; passed #2173.
- #74 Build321 — actual process-death test; host #67 and Android PR #2361 in progress.
- #81 Build328 — journal corruption fail-closed; passed #2332/#2333.

## Security rules
- Exact fresh host-issued approval for consequential owner actions.
- No model self-authorization.
- No guest access to owner-private data.
- No credentials, raw arguments, outputs, approval grants or owner-session IDs in journal records.
- Unknown side effects remain OUTCOME_UNKNOWN until authoritative evidence or owner resolution.
- No automatic retry or resume.
- No paid provider fallback without explicit owner authorization.
