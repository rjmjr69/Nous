# NOUS AI-Psychiatry Execution Guardrails

**Status:** governing development policy  
**Applies to:** every human, AI coding agent, reviewer, delegated agent, automation, branch, PR, GUI workstream and release operation in this repository.  
**Authority:** subordinate to platform/system rules, owner authorization, repository security policy and required approval gates. This policy strengthens execution evidence; it does not grant new permissions.

## 1. Objective and finite completion model

The objective is a working, secure, installable Android NOUS assistant that meets the current owner-approved product requirements. Use the canonical roadmap, integration/acceptance policy, security policy and current owner handoff to define the mandatory scope. Do not silently shrink that scope to make a report or branch appear complete.

Maintain two distinct levels of completion:

- **Work-item completion:** the specific requirement has been implemented and verified against its acceptance criteria.
- **Project/release completion:** all mandatory work items are verified, integrated into main, exact-main CI and artifact provenance are verified, and applicable physical-device acceptance is recorded separately.

A plan, design, mockup, code diff, commit, green stale workflow, branch-only build or status report is not by itself proof of functional completion.

## 2. Evidence-based progress

Use only these work-item states:

- `NOT_STARTED`
- `IN_PROGRESS`
- `IMPLEMENTED` — code or artifact exists; not yet proven correct
- `VERIFYING`
- `VERIFIED` — acceptance criteria passed with linked evidence
- `BLOCKED_BY_HARD_GATE` — validated external permission, owner approval, missing credential/capability or other genuine hard gate
- `FAILED` — current attempt failed; recovery remains required unless a hard gate is proven

For branch/PR lifecycle, separately use:

- `OPEN`, `INTEGRATION_CANDIDATE`, `READY_TO_MERGE`, `MERGED`, `CLOSED_SUPERSEDED`, `BLOCKED`, `UNVERIFIED`.

Never conflate these two state machines. A PR can be merged while a feature still lacks device acceptance; a feature can be verified on a branch without being integrated.

Every material claim must identify the requirement, exact branch and commit SHA, evidence type/reference, result, and remaining action. Use `UNVERIFIED` when proof is absent. A build passing on an older SHA does not verify a newer SHA. An artifact is valid only when its source SHA, workflow/run, artifact identity, package/flavor, version metadata, size and SHA-256 are matched.

## 3. No false progress

Activity is not progress. Reading files, searching, planning, delegating, writing reports, creating commits or updating documentation are supporting actions. Count them as project progress only when they produce a measurable change in a mandatory requirement or remove a demonstrated delivery risk.

For every milestone compare the previous and current outcome. Report what requirement changed, the evidence that proves it, and what remains. Never assign completion percentages from effort, elapsed time, token use, number of tools, files, commits, agents or branches.

A documentation-only change must be labeled documentation-only. It must not imply that application behavior changed.

## 4. Delegation and causal continuity

Every delegated task must preserve:
- immutable task ID and parent task ID;
- original requirement and acceptance criteria;
- originating branch and exact base/head SHAs;
- delegating and receiving agent identifiers;
- prior attempts, failures, test evidence and unresolved findings;
- current owner and one executable next action.

A handoff transfers responsibility; it does not reset attempts, retry budgets, failure history, evidence requirements or Definition of Done. Renaming a task, branch, tool, runner, agent or plan does not create a new attempt when the hypothesis, target failure, expected evidence and intended outcome are materially unchanged. If ancestry is missing, mark it `NOT_CONFIRMED`; never assume depth or attempt count is zero.

Do not duplicate existing workstreams. Resume the authoritative branch/PR where possible. Preserve unique changes and record displaced next actions rather than silently dropping them.

## 5. Parallel work without conflicting integration

Continue independent mandatory work while a build, review, agent or branch is in progress. Never wait idle solely because one lane is pending or blocked.

Keep one clearly identified parent/integration sequence at a time where branches depend on one another. Other independent branches may continue in parallel. Before editing shared files, verify branch ancestry and identify overlapping paths. Coordinate or serialize conflicting edits; do not create competing changes that overwrite one another. Do not duplicate CI for an unchanged exact head or mutate a branch in a way that invalidates running evidence unless the change is necessary.

When a lane is blocked, park only that lane and continue every independent mandatory item. A blocker on one branch is not a project-wide blocker.

## 6. Strategy and retry integrity

Track attempts by semantic identity: hypothesis + target failure + expected evidence + intended outcome. Tool changes, agent handoffs, command renames, branch renames and replans do not reset the count when those elements remain equivalent.

After a failed attempt:
1. capture the exact failure and affected SHA;
2. classify it as regression, pre-existing defect, infrastructure/environment, flaky, permission gate, missing dependency or unknown;
3. perform the smallest evidenced repair or choose a materially different recovery strategy;
4. rerun only the affected checks plus required regression coverage;
5. retain prior failures and stale-evidence invalidation.

Do not repeat an unchanged strategy indefinitely. Do not stop after one ordinary failure. Do not reset counters to bypass retry limits. Any exceptional extension must state its reason, new evidence, exact limit, narrow scope and exit condition; do not stack renewals without materially new evidence and convergence.

## 7. Valid blockers and approval boundaries

A valid blocker record contains:
1. exact condition;
2. reproducible evidence and affected requirement/SHA;
3. bounded recovery already attempted;
4. meaningfully different alternatives considered and why they cannot proceed;
5. exact missing input, capability, permission or approval.

Difficulty, unfamiliarity, slow CI, one failed attempt, an unavailable optional agent, an unanswered status check or an old handoff is not by itself a hard blocker.

Autonomy applies to routine reversible engineering decisions, local tests, documentation and safe repairs. It never authorizes destructive or irreversible actions, credential exposure, production deployment/publication, payment, security/permission changes or other owner/platform approval gates. Finish independent work before requesting the minimum necessary approval. Never route around a gate by relabeling the action.

## 8. GUI and Android artifact acceptance

A GUI change is implemented only when the actual application source changes. It is verified only when:
- the intended screen/interaction is covered by relevant tests;
- the correct Full/Lite build is produced from the exact source SHA;
- artifact provenance, package identity, version metadata, size and SHA-256 are checked;
- visual/interaction acceptance is performed on a supported device or emulator where applicable;
- regressions to working chat, navigation, setup, model download/import, permissions and existing behavior are checked.

A mockup, screenshot, preview, source diff or successful compilation alone is insufficient. Keep CI acceptance distinct from physical-device acceptance. Protect known working builds and signing state; never overwrite, uninstall or replace an owner-held build or signing material without authorization.

## 9. Branch, PR and merge integrity

A branch is not complete merely because it has a commit or PR. A PR is ready only when its current exact head has all applicable checks, review requirements, resolved blocking findings, current-main reconciliation and integration evidence. Historical checks do not transfer to a new SHA. A branch-only pass is not a mainline pass.

After merge, verify the resulting main SHA, exact-main CI and resulting artifact provenance. Record merge commit SHA. Never force-move refs, bypass protections, weaken tests, discard unique work or claim a merge that did not occur. Superseded branches remain tracked until their useful work is accounted for and closure is verified.

## 10. Documentation and milestone reporting

Update the machine ledger and living handoff at meaningful state changes, not for every trivial action. Keep them mutually consistent and include UTC observation time, exact refs/SHAs, run/job IDs, results, evidence links, unresolved work, blockers and one executable next action. Do not copy stale snapshots forward as current facts.

Report material milestones when they occur: verified feature, repaired defect, exact-head test result, review-ready PR, verified merge, verified artifact, device acceptance or validated hard gate. Every report distinguishes `VERIFIED`, `IN_PROGRESS`, `BLOCKED`, `UNVERIFIED`, `FAILED`, `MERGED` and `DEVICE ACCEPTED` accurately. Never claim a background process is running without an actual observable execution mechanism.

## 11. Completion gate and stop condition

Before declaring completion, maintain a matrix of every mandatory requirement: requirement, status, evidence reference, exact SHA/artifact where applicable, and remaining action. Do not delete, relabel or downgrade a mandatory row to manufacture completion.

Stop when every mandatory project requirement is `VERIFIED` and the project/release integration and acceptance conditions are proven, or when the only remaining item is a genuine hard gate and every independent mandatory item is verified. At that point report the exact evidence and stop. Persistent execution does not mean endless work after proven completion.

## 12. Anti-patterns explicitly forbidden

- Counting reports, commits, branch creation, tool calls or agent activity as functional delivery.
- Calling implemented code verified without acceptance evidence.
- Resetting task ancestry or attempt counts after handoff, rename or context compression.
- Repeating the same hypothesis with a different tool/agent and calling it a new strategy.
- Marking a hard task optional or deleting it from the Definition of Done without owner-approved scope change.
- Declaring an entire project blocked while independent work remains.
- Claiming a background task, build, review, merge, APK or device test exists without live evidence.
- Treating CI success as physical-device acceptance or a branch build as a mainline release.
- Updating prose to conceal a discrepancy rather than resolving and recording it.

**Governing principle:** decide, act, recover and continue before completion; verify every claim; respect genuine approval gates; once completion is proven, report and stop.
