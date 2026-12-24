# NOUS Read-Only Development Manager

## Purpose

The recovery snapshot and development manager provide a durable, read-only view of open pull requests, exact branch heads, GitHub Actions jobs, review state, and prioritized next actions. They do not modify source, merge or close pull requests, rerun workflows, change permissions, or affect installed APKs.

## Scope-aware validation policy

The manager reads the changed file paths for each open pull request and selects required validation gates by scope. It then checks only workflow runs whose `head_sha` exactly matches the current pull request head.

Every pull request requires:
- **Docs hygiene**
- **NOUS Agent Continuity Gate**

Pull requests that change Android application source or Android/Gradle build configuration additionally require:
- **NOUS Android CI — committed source** (Full/Lite tests, lint, APK assembly and committed-source checks)

The process-death workflow is a narrower, path-scoped gate. Require **NOUS Android agent process-death recovery test** only when both conditions hold:
- The PR targets `main` (the workflow's pull_request base-branch filter).
- At least one changed path matches the `pull_request.paths` filter in `.github/workflows/agent-process-death.yml` (agent/lifecycle/permission persistence, MainActivity/manifest, SecureKeyVault, debug harness, Gradle wrapper or process-death scripts).

Stacked PRs targeting another PR branch do not run this main-targeted workflow. Defer process-death validation to the eventual main-targeting parent after the child is integrated. Do not mark the child missing a workflow that cannot trigger for its base branch. The path list in the manager code must remain aligned with the workflow filter.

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
- Documentation-only changes where Docs Hygiene passes but Agent Continuity is missing.
- Android changes where Android CI is missing despite other checks passing.
- Main-targeting lifecycle-critical Android changes where process-death validation is absent.
- Stacked Android child PRs where the process-death workflow is not eligible because the base branch is not main.
- Android source changes outside the process-death workflow's path filter.
- Current-head review decisions, failed runs, stale PR signals, and review pagination limits.

## Safety boundary

This automation is deliberately read-only. Any future action-taking capability requires a separate design, least-privilege permissions, explicit owner authorization, audit logging, and tests proving that observation and mutation paths cannot be confused.
