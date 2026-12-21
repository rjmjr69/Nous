# Build395 first-run model acceptance and retry repair

**Observed:** 2026-12-21T13:42:53.063Z  
**PR:** https://github.com/rjmjr69/Nous/pull/279  
**Branch:** `fix/build395-model-acceptance-retry`  
**Source repair head:** `680a2928f5fe2ffa6d99635a32b51435574d0c37`.  
**Base:** `main` at `40a2357c6f42c8086fbd89515502a6fa19c1250c` (PR #279 now carries the Build395 consolidated ancestry previously proposed by PR #276).  
**State:** Implemented on branch; exact-head validation pending; draft/unmerged.

## Defect confirmed

The previous flow persisted the first-run prompt as handled when the owner selected Download or launched the import picker, before confirmation, download, runtime initialization or smoke inference succeeded. A failed smoke inference unloaded the engine but left the downloaded `.litertlm` file visible to imported-model inventory and automatic path resolution. This could make an unaccepted candidate appear ready after restart and suppress the setup retry prompt.

## Repair

- Added an activation-rejection marker. Pending or failed candidates remain on disk for diagnosis/retry but are excluded from imported-model inventory, configured-path resolution and automatic discovery.
- The verified starter downloader now retains the prior target as `.previous` until runtime smoke inference is accepted.
- Failed activation, activation cancellation and loss of owner access close the runtime before rollback. If a prior model exists, the rejected candidate is removed and the prior model restored. If no prior model exists, the candidate remains marked and excluded.
- Startup promotion recovery recognizes the rejection marker and restores the previous model after process death.
- Successful smoke inference clears the marker and removes the retained backup.
- Download selection and picker launch no longer persist the prompt as handled. Successful activation or an explicit owner dismissal/provider choice does.
- First-run prompt evaluation is suppressed while a download is actively running, then becomes eligible again after cancellation/failure.

## Additional crash-window hardening

A second-pass source audit found that the initial repair wrote the activation-rejection marker immediately after the two-rename promotion. A process death between the promotion and marker write could therefore leave the new candidate looking accepted and discard the rollback path at startup. The promotion transaction now writes an explicit pending state before either rename, retains the previous file, and transitions the marker to activation-rejected before reporting success. Startup recovery distinguishes:
- pending replacement with a previous model and no backup: the old target was not renamed, so clear the pending marker and keep it;
- pending replacement with a previous-model backup: remove the candidate and restore the previous model;
- pending replacement without a previous model: keep the candidate excluded from inventory and routing;
- a previously rejected candidate: never treat it as a known-good rollback source during another replacement.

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

## Verification and remaining acceptance

The earlier validation on head `031135d1b861a0047c302d3a08722579df66afeb` passed, but it is superseded by this crash-window hardening. Exact-head CI and artifacts for the current final head are pending. PR #279 must pass Full/Lite compilation and tests, lint, R8, APK size, SBOM/OSV, process-death, docs hygiene and continuity on its final head. Independent review must inspect the final diff. Galaxy S23 acceptance remains separate and must not overwrite or uninstall Build380.

## Rollback

Revert the repair commit(s) on the isolated branch. The existing downloader's verified-byte and backup-recovery behavior remains in the parent commit; no schema migration or credential change is introduced.
