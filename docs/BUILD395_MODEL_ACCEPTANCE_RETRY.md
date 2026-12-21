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

## Verification and remaining acceptance

No exact-head CI or artifact is claimed in this record. PR #279 must pass Full/Lite compilation and tests, lint, R8, APK size, SBOM/OSV, process-death, docs hygiene and continuity on its final head. Independent review must inspect the final diff. Galaxy S23 acceptance remains separate and must not overwrite or uninstall Build380.

## Rollback

Revert the repair commit(s) on the isolated branch. The existing downloader's verified-byte and backup-recovery behavior remains in the parent commit; no schema migration or credential change is introduced.
