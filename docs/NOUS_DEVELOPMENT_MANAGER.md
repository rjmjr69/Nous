# NOUS Read-Only Development Manager

## Purpose

The recovery snapshot and development manager provide a durable, read-only view of open pull requests, exact branch heads, GitHub Actions jobs, review state, and prioritized next actions. They do not modify source, merge or close pull requests, rerun workflows, change permissions, or affect installed APKs.

## Scope-aware validation policy

The manager reads the changed file paths for each open pull request and selects required validation gates by scope. It then checks only workflow runs whose `head_sha` exactly matches the current pull request head.

Every pull request requires:
- **Docs hygiene** (runs on every PR).

Additional gates follow the exact branch and path filters in their workflow files:
- **NOUS Agent Continuity Gate** only for PRs targeting `main` with paths matching `.github/workflows/agent-continuity.yml` (docs, continuity state, selected repository governance and workflow files).
- **NOUS Android CI — committed source** only for PRs targeting `main` with paths matching `.github/workflows/build.yml` (`AetherAI/**`, `ci/**`, and the build workflow).
- **NOUS Android agent process-death recovery test** only for PRs targeting `main` with paths matching `.github/workflows/agent-process-death.yml` (agent/lifecycle/permission persistence, MainActivity/manifest, SecureKeyVault, debug harness, Gradle wrapper and process-death scripts).
- **NOUS Agent Recovery Snapshot** for any PR base branch when changed paths match its explicit filter (`ci/nous_development_manager.py`, its tests, snapshot scripts/tests or its workflow).

Stacked PRs targeting another PR branch cannot trigger workflows whose `pull_request.branches` filter is `main`. Do not mark those child PRs as missing a main-only gate. Defer the gate to the eventual main-targeting parent after the child is integrated. Exact-head workflow runs that happen to exist on a stacked child are useful evidence, but do not change the configured required-check policy.


A required gate is counted as passed only when a workflow run with the expected exact workflow name is completed with conclusion `success` and its `head_sha` equals the current PR head. Missing, queued, in-progress, waiting, skipped, cancelled, timed-out, action-required, and failed checks are not passes. The report distinguishes missing, pending, failed, and passed gates.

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
- Every PR where Docs Hygiene passes but a main-only Continuity gate is ineligible because the base branch is not main.
- Main-targeting docs/governance paths where Continuity is required.
- Main-targeting Android paths where Android CI is required.
- Main-targeting lifecycle-critical paths where process-death validation is required.
- Stacked Android child PRs where main-only gates are deferred to the parent.
- Manager/snapshot files where Recovery Snapshot is required on any PR base.
- Current-head review decisions, failed runs, stale PR signals, and review pagination limits.

## Safety boundary

This automation is deliberately read-only. Any future action-taking capability requires a separate design, least-privilege permissions, explicit owner authorization, audit logging, and tests proving that observation and mutation paths cannot be confused.
