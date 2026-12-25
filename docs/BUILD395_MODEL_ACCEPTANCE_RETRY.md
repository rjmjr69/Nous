## 2026-12-21 — PR #279 promotion transaction ported to PR #280

The PR #279 branch comparison exposed a crash-safe promotion state machine missing from the PR #280 fork. The essential behavior is now in PR #280, with additional safeguards:
- A pending marker is persisted before either rename.
- Marker values distinguish a pending replacement with a previous model from one with no previous model.
- Startup recovery handles marker-only states as well as .previous backups.
- Rollback removes the marker before consuming the backup, so a crash between those operations is recoverable on the next startup.
- An incomplete/unknown marker with an existing target is not treated as proof of acceptance.
- The smoke-only resolver accepts the exact managed candidate only after the final activation-rejected marker has been written.
- Regression tests cover interrupted-before-rename, no-previous candidate recovery, retained backup, rejected candidate replacement, and exact pending candidate resolution.

The current source checkpoint is de377a56a65ec33f7933ebdab66440040acf0e4d. Later documentation/ledger commits do not change source; all checks from earlier heads are stale and must be rerun on the final ledger head.

---

## 2026-12-21 — Follow-up review hardening

The exact-candidate smoke fix is now accompanied by cancellation-boundary recovery, rollback-marker recovery, and owner-access rollback. Additional cross-cutting repairs on the consolidated candidate:
- Legacy local model IDs remain Free Only eligible because local inference has no provider/API billing.
- Unsupported on-device capability no longer authorizes silent cloud failover; owner-facing fallback copy explains data transfer to backups.
- Gemini Nano retains bounded leading runtime context in a separate data-only system context while its native turn list remains USER-first.
- All Full/Lite/test Penpot callback schemes derive from the installed application ID.
- FreeAI authorization is cancelled when its settings surface is disposed and cannot save a token after cancellation; partial stream chunks retain metadata already observed.

The current source checkpoint is '46fdd6321f3ef8eece45f3cd51cca11ea3b56fe4'. Exact-head validation is pending; no prior check is carried forward as evidence for this head.

---

## 2026-12-21 — Exact-candidate smoke-test correction

The CodeRabbit major finding was verified: normal local-model routing intentionally excludes a pending activation marker, so using that same resolver for the starter smoke test either failed on a fresh install or could fall through to a different accepted model. Corrected at `fb9d76ac6c1b133e5a784766988839705d80a895`:
- Added an activation-only resolver that accepts only the exact managed candidate path while its pending marker exists.
- Added an explicit opt-in constructor flag used only by the one-time starter acceptance smoke provider; normal routing remains unchanged and cannot see pending candidates.
- Added a regression test proving the resolver selects only the exact marked candidate and rejects an already-accepted model and a path outside NOUS's private model directory.
- Owner-access loss immediately after download now attempts non-cancellable unload and marker-aware rollback before leaving the flow.
- Recovery now removes the rejection marker before consuming the previous-model backup, preserving recovery if the process dies between those steps. A failed marker write uses the same recovery path.

**Validation:** The source commit is pushed to PR #280. The prior five green checks at `4f26e72c8742244ad2340ca09e0593d1df1e20cd` do not validate this correction. Exact-head Full/Lite CI, process-death, docs hygiene, continuity and release-workflow checks are required on the final documentation head. Independent review remains open. No device acceptance is claimed.

---

# Build395 first-run model acceptance and retry repair

**Observed:** 2026-12-21T13:42:53.063Z  
**Consolidated candidate:** https://github.com/rjmjr69/Nous/pull/280 (supersedes PR #279)  
**Branch:** `fix/build395-model-acceptance-retry`  
**Source repair head:** `680a2928f5fe2ffa6d99635a32b51435574d0c37`.  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (PR #279 now carries the Build395 consolidated ancestry previously proposed by PR #276).  
**State:** Implemented on the repair branch and included in consolidated PR #280; exact-head validation pending.

## Defect confirmed

The previous flow persisted the first-run prompt as handled when the owner selected Download or launched the import picker, before confirmation, download, runtime initialization or smoke inference succeeded. A failed smoke inference unloaded the engine but left the downloaded `.litertlm` file visible to imported-model inventory and automatic path resolution. This could make an unaccepted candidate appear ready after restart and suppress the setup retry prompt.

## Repair

- Added an activation-rejection marker. Pending or failed candidates remain on disk for diagnosis/retry but are excluded from imported-model inventory, configured-path resolution and automatic discovery.
- The verified starter downloader retains the prior target as `.previous` until runtime smoke inference is accepted.
- The rejection marker is persisted after the previous file is safely backed up but before the candidate is renamed into the live target. If the process dies or the download is cancelled in that window, recovery restores the prior accepted file.
- Failed activation, activation cancellation and loss of owner access close the runtime before rollback. If a prior model exists, the rejected candidate is removed and the prior model restored. If no prior model exists, the candidate remains marked and excluded.
- Startup promotion recovery recognizes the rejection marker and restores the previous model after process death; download cancellation also attempts rollback under the same mutation lease.
- Successful smoke inference clears the marker and removes the retained backup.
- Download selection and picker launch no longer persist the prompt as handled. Successful activation or an explicit owner dismissal/provider choice does.
- First-run prompt evaluation is suppressed while a download is actively running, then becomes eligible again after cancellation/failure.

## Regression coverage added

- Rejected model is absent from inventory and automatic path resolution.
- A later successful activation clears rejection and restores eligibility.
- Rejected activation immediately restores the previous model.
- Startup recovery restores the previous accepted model after process death with a pending marker.

## Preserved constraints

- Qwen3 starter URL, exact byte count and SHA-256 pin unchanged.
- Temporary download, HTTPS redirect allowlist, network-change checks, unmetered default and explicit metered-data consent unchanged.
- Owner access gate, Free Only policy, provider routing, credentials, permissions, signing and secrets unchanged.
- Build380 and `main` untouched.

## Starter model source verification (2026-12-21)

- Artifact: `qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm` from `litert-community/Qwen3-0.6B-int4`.
- Immutable Hugging Face file revision: `677c3daa175e7950962460ef052355a7f92e3049`; the app URL is now pinned to that revision rather than the mutable `main` branch.
- Upstream file metadata: 347,251,840 bytes; SHA-256 `2df6821ec12702dafd33915e7a1a1adc7c4b053f3672fd9555dfaf3a114c4139`; Apache-2.0 license.
- Live redirect check returned HTTPS 302 to `us.aws.cdn.hf.co`, then HTTP 200 with matching content length and `x-linked-etag` SHA-256. That final host is in the app's allowlist and covered by a unit test.
- Upstream model card documents a chat-template incompatibility for the separate thinking variant on LiteRT-LM 0.18+; NOUS selects the distinct `nothink` artifact. This distinction does **not** replace the required on-device smoke-inference acceptance test. No Galaxy S23 runtime acceptance is claimed yet.

## Verification and remaining acceptance

No exact-head CI or artifact is claimed in this record. PR #279 must pass Full/Lite compilation and tests, lint, R8, APK size, SBOM/OSV, process-death, docs hygiene and continuity on its final head. Independent review must inspect the final diff. Galaxy S23 acceptance remains separate and must not overwrite or uninstall Build380.

## Rollback

Revert the repair commit(s) on the isolated branch. The existing downloader's verified-byte and backup-recovery behavior remains in the parent commit; no schema migration or credential change is introduced.


## 2026-12-23 — late rollback and preview-updater isolation

Code/test checkpoint: `6fa9bbee2d3c4110a06a6c65bb073ca67c688049`.

- Late starter-model cancellation rollback now requires the pending/rejected marker to remain present. It cannot synthesize a new rejection marker after startup recovery or successful acceptance consumed the marker. Tests cover both late rollback after recovery and late rollback after acceptance.
- Release previews are explicitly named `NOUS-Full-Test-...` and `NOUS-Lite-Test-...`; the updater only offers test assets to test package IDs and refuses production-to-preview upgrades.
- The downloaded APK archive package ID is verified against `context.packageName` before Android's installer is launched. Missing or mismatched identity deletes the downloaded file and fails closed.
- The Python source-acceptance contract was updated after its old test-method-name assertion failed on the prior head.

Exact-head checks: docs hygiene `51425324685` and continuity `51425324705` passed; release validation `51425324723`, Android Full/Lite `51425324682`, and process-death/no-replay `51425324733` were running. Prior run `51425081604` failed only because the acceptance script expected the pre-rename test function; this was corrected in `6fa9bbee`. No old run is carried forward as proof for a later head.
