## Outcome
What single user-visible or engineering outcome does this PR deliver?

## Existing workstream and continuity
- Existing issue / PR / branch searched and resumed:
- If new branch: why no existing workstream was suitable:
- Branch:
- Exact head SHA:
- Base branch and current base SHA:
- Unique commits preserved / superseded destination:

## Scope and reuse
- Existing production component(s) reused:
- Files/modules changed:
- Explicitly out of scope:
- Why a new implementation was necessary (if applicable):

## Security, privacy and compatibility
- Invariants and threats considered:
- Tests proving the boundaries:
- Permissions, network egress, data migration and storage impact:
- Rollback / recovery plan:

## Exact-head verification
- [ ] Full tests (when app/build inputs change)
- [ ] Lite tests (when app/build inputs change)
- [ ] Android lint
- [ ] R8 / minified build
- [ ] Full/Lite APK assembly and size budgets
- [ ] Process-death/no-replay tests when relevant
- [ ] Docs hygiene and continuity when docs/governance change
- [ ] Workflow YAML, triggers, permissions and action-pin validation when workflows change
- [ ] Active-path UI, responsive, accessibility and state-restoration tests when UI changes
- [ ] Artifact/secret inspection
- Exact workflow run IDs and job IDs:
- Exact commit SHA tested:
- Skipped/not-applicable gates and reasons:

## Review and integration
- [ ] Complete diff reviewed
- [ ] Blocking threads resolved or dispositioned
- [ ] Independent human approval (author cannot approve own PR)
- [ ] Reconciled against current live main; ahead/behind and merge base recorded
- [ ] No stale-head checks/artifacts
- [ ] Merge SHA recorded
- [ ] Required post-merge main workflow passed on that exact SHA

## Artifact and device acceptance
- [ ] Mainline artifact source SHA verified
- [ ] Full/Lite package, versionName/versionCode, bytes, SHA-256 and signing state recorded
- [ ] Owner device/OS, installed APK hash, test steps and result recorded
- [ ] If device test pending, name the owner gate

## Rollback
How to revert safely and preserve recoverable user data/state.
