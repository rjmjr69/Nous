# Temporary NOUS Continuity Fallback

**Status:** INACTIVE — Dropbox Paper is currently available and is the canonical living handoff.
**Purpose:** durable fallback only during a Dropbox outage. Do not create per-session or per-build copies of this file.

## When Dropbox is unavailable

Replace this section with the current checkpoint and commit the change on the active work branch before continuing:

- UTC audit time and live main SHA.
- Active PRs/branches and exact heads.
- Running/queued/completed workflow IDs, exact SHAs and results.
- Review blockers and unresolved threads.
- Completed changes, failure diagnoses and corrections.
- Exact next action for each workstream, ordered by owner priority.
- Artifacts/checksums and device acceptance state, if applicable.

Preserve superseded checkpoints below as dated history rather than deleting evidence. Do not replace a valid queued action without recording why and what new owner direction superseded it.

## Reconciliation when Dropbox returns

1. Read the current Dropbox Paper continuation handoff and revision.
2. Merge this fallback checkpoint into the existing Paper handoff; do not create a new Paper document.
3. Re-read Paper and verify the exact new revision contains the checkpoint and resume queue.
4. Only after verification, change this file's status to MIRRORED and record the verified Paper revision.
5. Keep the Git commit as auditable history. Do not delete or force-rewrite it.

## Current outage checkpoint

No Dropbox outage is active. The canonical continuation handoff remains the existing Dropbox Paper document **NOUS CONTINUATION HANDOFF**.
