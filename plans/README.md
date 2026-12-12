# Implementation Plans — Phase 0

Reviewed: 2026-12-12
Repository main at review: b46f8ec9cadc510c4449cce568f09da967754a20
Source audit: forensic audit at 8e55ac3e, retained as historical evidence. These plans are not permission to run destructive owner-only steps.

The five plans are residual work only after checking the current repository state. Do not execute from stale line numbers or a stale branch head. Every plan must run its drift check against live main and the current PR #156 merge commit before editing.

## Current execution gate

PR #156 (security/audit-remediation-p0) is still open at exact head 48409d7a5d786b294898586ae373986ffff567a7. Android CI #2795 is running and the latest CodeRabbit review is still in progress. The branch has not merged and is not merge-ready: architecture findings remain under review, including credential-only recovery semantics, migration atomicity, linked-account value verification, first-launch restore retry state, and binding the update digest to the selected update-check result. Do not execute plans 001 or 005 against main until #156 is fully reviewed, merged, and mainline-verified.

## Execution order and status

Plan 002 is independent of #156 and must be addressed before changing repository-wide settings. However, Plan 002 is BLOCKED until an always-running integration gate exists on main and is verified on both docs-only and app-code PRs. Do not set branch protection to require the path-filtered Android build job directly.

| Order | Plan | Priority | Depends on | Status |
|---:|---|---|---|---|
| 1 | 002 — Make main require the always-running integration gate and block admin bypass | P1 | Always-running gate merged and proven | BLOCKED — gate not implemented/verified |
| 2 | 003 — Cut the token and secret blast radius | P1 | 002 | TODO — owner-admin settings; wait for 002 |
| 3 | 004 — Remove the Penpot workflow that can push to main | P2 | #156 / 002 | BLOCKED — run supersession check after #156 merge |
| 4 | 001 — Preserve credentials when legacy migration fails | P2 | #156 merged | TODO — blocked pending #156 |
| 5 | 005 — Restore Gradle caching after wrapper switch | P3 | #156 merged | TODO — blocked pending #156 |

Status values: TODO | IN PROGRESS | DONE | BLOCKED (with one-line reason) | REJECTED (with one-line rationale).

## Dependency and safety notes

- Plan 002 must not be applied until the stable integration gate is merged and proven on both docs-only and app-code PRs. The required context must be the always-running gate, not a path-filtered Android build job.
- Plan 003 is an owner-admin settings operation. Capture before-state, apply only after 002, read back every setting, and preserve a rollback payload. Never inspect or print secret values.
- Plan 004 must test whether #156 already removed the publish/write path before its drift check. If all supersession conditions are true, mark it REJECTED rather than attempting the old deletion.
- Plans 001 and 005 must wait for #156 to merge and pass post-merge mainline verification. Re-read the live merge SHA and all in-scope files before acting.
- Do not run two authors against SecureKeyVault/MainActivity simultaneously. Security remediation and any residual vault migration fix must be sequenced.
- Owner-only actions include secret deletion/rotation, repository settings, signing material changes, and any irreversible operation. Stop and report instead of guessing.

## Historical findings and rejected approaches

- The original audit proposed a ProviderKeyReadState enum and readProviderKeys result type. PR #156 took an exception-based approach; Plan 001 explicitly does not reintroduce the withdrawn API.
- Rewriting historical archive cross-links is not required for correctness; update only links that are broken or actively misleading.
- Deleting historical documentation outright is rejected; git mv into docs/archive preserves evidence.
- Requiring an approving review is not viable with one write collaborator. Keep the approval count at zero until a second independent reviewer exists; require successful checks and conversation resolution instead.
- A linear-history rule should wait until the merge strategy is decided.
- BUILD*_CHANGELOG files require a separate release-notes pass.

## PR #156 overlap

The current #156 branch has changed beyond its original audit head. Its latest exact head and CI/review state are in the live PR; the snapshot below is a point-in-time description only.

- SecureKeyVault now throws on unreadable provider/linked-account data and uses per-domain write barriers. The backup recovery path must be independently verified for the case where existing device ciphertext is permanently unreadable.
- AppUpdateManager currently has a process-wide URL-to-digest cache. The selected update result must carry its own validated digest to the install call; an earlier manifest's digest must never authorize a later selected release.
- Vault migration must not publish replacement ciphertext and then separately remove legacy data without an unambiguous crash-recovery marker or atomicity proof.
- Restore success must verify exact linked-account values, not just that provider IDs exist.
- A fresh-install restore prompt must remain pending if vault read failure prevented automatic restore.
- The Penpot workflow has been shortened on the PR branch, but main remains unchanged until the PR is merged and mainline-verified.

Rule for all plans: run the live drift check first. If an in-scope file has changed since the plan's last reviewed state, stop and rewrite the plan; never force an old patch onto new code.
