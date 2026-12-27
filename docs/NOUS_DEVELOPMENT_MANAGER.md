# NOUS Read-Only Development Manager

## Purpose

The recovery snapshot and development manager provide a durable, read-only view of open pull requests, exact branch heads, GitHub Actions jobs, review state, and prioritized next actions. They do not modify source, merge or close pull requests, rerun workflows, change permissions, or affect installed APKs.

## Scope-aware validation policy

The manager reads the changed file paths for each open pull request and selects required validation gates by scope. It then checks only workflow runs whose `head_sha` exactly matches the current pull request head.

Every pull request requires:
- **Docs hygiene** (runs on every PR).

Additional gates follow the exact branch and path filters in their workflow files:
- **NOUS Agent Continuity Gate** only for PRs targeting `main` when changed paths match that workflow's configured path filter (repository instructions, documentation, continuity checker/tests, and relevant repository configuration/workflows).
- **NOUS Android CI — committed source** only for PRs targeting `main` with paths matching `.github/workflows/build.yml` (`AetherAI/**`, `ci/**`, and the build workflow).
- **NOUS Android agent process-death recovery test** only for PRs targeting `main` when changed paths match that workflow's explicit filter (agent/A2A lifecycle sources and tests, lifecycle-policy/trigger/grant-store durability tests, manifests, Gradle wrapper inputs, and the process-death scripts/workflow). The manager's path set is regression-tested against the workflow's `pull_request.paths` block; the stacked repair also updates the parent branch's PR filter so it includes the four lifecycle/durability test paths already present in its push filter.
- **NOUS Agent Recovery Snapshot** for any PR base branch when changed paths match its explicit filter (`ci/nous_development_manager.py`, its tests, snapshot scripts/tests or its workflow).

Stacked PRs targeting another PR branch defer main-targeted hard gates to their eventual main-targeting parent. Some parent branches may opt into broader stacked-PR workflows, so exact-head child runs are useful additional evidence; however, the manager uses the conservative main-targeting gate set for hard-required status. The parent must still pass its own main-targeted gates after child integration.


A required gate is counted as passed only when a workflow run has the expected exact workflow name **and workflow file path**, is completed with conclusion `success`, and its `head_sha` equals the current PR head. A same-named run from a different workflow file cannot satisfy the gate. Missing, queued, in-progress, waiting, skipped, cancelled, timed-out, action-required, and failed checks are not passes. The report distinguishes missing, pending, failed, and passed gates.

Changed-file paths are collected from the GitHub pull-request-files API with pagination. If the safety cap is reached, the report explicitly marks the scope list as potentially incomplete; it must not be treated as definitive.

## Review and API limits

Review decisions are counted only for the current head and only using each reviewer's latest submitted decision. Review-thread or review-submission page caps are surfaced. An unavailable review query is not interpreted as zero unresolved threads or zero changes requested.

The PR `updated_at` value is only an inactivity proxy. It does not prove that no commits or external work occurred.

## Operator workflow

1. Read the exact PR head and base SHA.
2. Inspect changed paths to classify scope.
3. Verify each required workflow run against the exact current PR head.
4. Inspect failed job logs and address the underlying failure.
5. Triage unresolved review threads and obtain independent approval.
6. Recheck all gates after any new commit; previous-head results do not validate a newer commit.
7. Keep integration blocked while any required gate is missing, pending, failed, or based on a stale head.

## Verification coverage

The manager's unit tests cover:
- Every PR where Docs Hygiene passes but main-targeted Continuity/Android/process-death gates are deferred because the base branch is not main.
- Main-targeting docs/governance paths where Continuity is required.
- Main-targeting Android paths where Android CI is required.
- Main-targeting lifecycle-critical paths where process-death validation is required.
- Stacked Android child PRs with additional exact-head runs but no hard requirement for main-only gates.
- Manager/snapshot files where Recovery Snapshot is required on any PR base.
- Current-head review decisions, failed runs, stale PR signals, and review pagination limits.

## Safety boundary

This automation is deliberately read-only. Any future action-taking capability requires a separate design, least-privilege permissions, explicit owner authorization, audit logging, and tests proving that observation and mutation paths cannot be confused.
