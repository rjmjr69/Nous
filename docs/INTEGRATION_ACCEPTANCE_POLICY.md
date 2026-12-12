# NOUS Integration and Acceptance Policy

**Effective:** 2026-12-12 UTC  
**Applies to:** all NOUS contributors, coding agents, reviewers, CI workflows, and release operators.  
**Authority:** this policy and the repository-root AGENTS.md govern integration claims. The live GitHub state is authoritative for commit, PR, workflow, and artifact facts.

## The non-negotiable definition

A change is not complete because it was coded, committed, documented, or passed CI on a feature branch. It is complete only at the level of evidence actually achieved:

| State | Required evidence | What may be claimed |
|---|---|---|
| Implemented | Changed source at exact branch + SHA | Implemented on branch |
| Branch-verified | Applicable CI passed on exact head SHA | Branch CI passed |
| Reviewed | Blocking review findings resolved on same SHA | Reviewed |
| Merged | PR merged; GitHub merge SHA recorded | Merged to main |
| Mainline-verified | Main workflow passed on merge SHA | Integrated and mainline-verified |
| Artifact-verified | Mainline artifact tied to SHA; metadata/checksum inspected | Build artifact verified |
| Device-accepted | Physical device + OS + owner inspection recorded | Owner/device accepted |

The word integrated is reserved for merged code whose post-merge mainline validation passed. If any later state is missing, say exactly which state is missing.

## Required evidence before merge

- Live comparison to current main, including ahead/behind, merge base, unique commits, changed files, and overlapping PRs.
- Dependency order and conflict review. Never merge overlapping vault, authorization, backup, persistence, or other state-machine work as independent PRs.
- All blocking review comments resolved or explicitly dispositioned with rationale.
- Exact-head CI after the last commit. Any subsequent commit invalidates prior CI and artifacts.
- Application/build-input changes: Full/Lite unit tests, lint, release R8/minification, APK assembly, strict size budgets, source checks, SBOM/evidence, and targeted security/process-death tests as applicable.
- Documentation-only changes: when the docs-hygiene workflow has merged to main, require the `Reject superseded documentation families` check from `.github/workflows/docs-hygiene.yml`. It runs `python3 ci/test_check_docs_hygiene.py` and `python3 ci/check_docs_hygiene.py docs`; the checker enforces active roadmap/project-map/security/archive entry points, README length and local links. **Dependency:** PR #160 currently contains that workflow and checker but is not yet merged. Until #160 is on main, run both commands locally on the exact docs PR head and do not claim the hosted docs gate is active. Merge #160 before this policy can be relied upon for subsequent docs-only merges.
- Workflow-only changes: validate YAML, triggers, permissions, action pinning, least privilege, and the affected workflow's actual job behavior. Do not require an application-path demonstration for a workflow-only change.
- UI changes: prove the modified composable is used by the active screen and verify primary navigation, overflow behavior, keyboard-open behavior, window resizing, accessibility, and state restoration.
- Final diff inspection and a rollback path.

## Required evidence after merge

1. Record the PR number, merge timestamp, merge SHA, and changed application version metadata when application metadata changed.
2. Classify the merged scope and verify the appropriate workflow on the exact merge SHA:
   - Application/build-input changes: the Android CI workflow must pass.
   - Documentation-only changes: the `Reject superseded documentation families` job from `.github/workflows/docs-hygiene.yml` must pass on the merge SHA. This workflow has a `push` trigger for relevant documentation paths and `workflow_dispatch`.
   - Workflow-only changes: the changed workflow's applicable validation must pass on the merge SHA; run documentation hygiene too if documentation paths changed.
   A skipped, absent, cancelled, or stale applicable run is not a pass. Until PR #160's workflow is merged to main, a docs-only PR must pass both named checker commands locally and the dependency must be explicitly recorded; no agent may pretend the hosted gate already exists.
3. If the required mainline check fails, stop further feature merges. Repair or revert; rerun on the resulting main SHA.
4. For application/build-input changes, inspect mainline artifacts. The artifact's embedded/source manifest SHA must match the main SHA. Record run ID, artifact ID, Full/Lite filename, package ID, versionName, versionCode, size, SHA-256, and signing type.
5. For docs-only or workflow-only changes that do not alter APK inputs, record APK/artifact inspection as **not applicable** with the reason; do not trigger an unnecessary application rebuild or invent an APK.
6. Do not label an APK with a PR number or build nickname as proof of source identity. Read Android package metadata from the artifact when an APK is applicable.
7. Physical device acceptance is a separate gate for user-visible application behavior. Record device model, Android version, installed APK variant/hash, tested paths, screenshots or owner confirmation, and result. If no physical test occurred, say pending.

## CI evidence integrity

- Freeze the branch during exact-head validation.
- Do not reuse a successful run from an earlier SHA, another PR, a prior build, or a different main commit.
- Do not treat a cancelled run as a failure of the code, but do not treat it as a pass either.
- Distinguish infrastructure failures (runner/emulator/ADB setup) from application test failures; retry infrastructure failures on the same source SHA where possible.
- A docs-only merge does not require an APK rebuild; it must pass the docs-hygiene check on the PR head and resulting main merge SHA. APK inspection is not applicable unless build inputs changed.
- A code/build-input merge requires post-merge mainline Android CI. A branch-only artifact cannot be delivered as a mainline build.
- Workflow-only changes require validation of the affected workflow on the PR head and resulting main merge SHA; an application APK build is not automatically required.
- If GitHub branch protection does not require the checks, report that governance gap. Never imply a workflow alone blocks a merge when branch protection does not enforce it.

## Documentation and handoff

Every material change must have one durable record containing UTC date/time, branch, exact SHA, requester/author, what/why, affected paths, verification evidence, state reached, security impact, and rollback. Update the owning canonical docs; do not create a new per-build handoff to make progress look larger. Use one living Dropbox Paper continuation handoff, not one new handoff per agent/session. If Dropbox is unavailable, record the exact checkpoint in `docs/CONTINUITY.md`, commit it on the active branch, and reconcile it into Paper when Dropbox returns; verify the new Paper revision before marking the fallback mirrored. An explicit new owner direction may reprioritize a valid next action, but preserve the prior action in the queue in the checkpoint before switching. It must begin with live main SHA and UTC audit time, list actual open/queued/running work, exact branch heads and last valid checks, unresolved blockers, failure diagnoses and the single next concrete action per workstream. Update the same document before handoff; the Control Center points to it and Build History changes only for verified build/integration events. A new agent resumes from that pointer and must not repeat settled investigations unless live evidence contradicts them.

## Release and backup gate

A release requires a signed version tag, versionCode/versionName increment, exact-main validation, Full and Lite APKs, SHA-256 manifest, SBOM, source archive, known-issues/upgrade notes, and explicit release authorization. Dropbox is current only after the exact artifacts have been uploaded and Dropbox metadata and checksums independently verified. Debug/test APKs must be labelled as such and never described as release-signed.

## Known current governance gap

As of the effective date, the GitHub connector does not expose a branch-protection mutation action, and the public repository fetch endpoint did not return main's check-runs for the latest documentation-only commit. Therefore the repository owner must configure required checks, stale-review dismissal, required conversation resolution, and admin bypass policy in GitHub settings. Until that is done, checks are evidence but are not a guaranteed merge barrier.
