# NOUS Autonomous Engineering Worker

## Purpose

The repository uses a cloud-hosted delegated coding agent so engineering can continue while the owner's phone, ChatGPT app, or current connection is closed. The agent is a separate Gemini CLI process, not a persistent GPT-6 conversation. GPT-6 can resume from the committed handoff, PRs, Actions runs, and cycle artifacts.

## Trigger and cadence

- cron-job.org entry NOUS Recovery Checkpoint 1 dispatches the existing NOUS Agent Recovery Snapshot workflow on main every 30 minutes.
- That workflow also runs its own 15-minute GitHub schedule, but the autonomous worker deliberately ignores schedule and push events.
- The worker starts only after a successful snapshot whose event is workflow_dispatch and whose source branch is main. This prevents an internal schedule, PR branch push, or the worker's own PR from recursively starting another AI cycle.
- GitHub Actions concurrency prevents simultaneous worker cycles. Each cycle is bounded by a 23-minute job timeout.

## Model and authentication

- Provider: Google Gemini CLI GitHub Action, pinned to release commit f77273f4c914e4bf38440cf36a0369cb64a37489 (v0.1.22).
- Credential: repository Actions secret GEMINI_API_KEY. The workflow checks only whether it is present; it never prints or reads the secret value into a report.
- The key is stored in GitHub Secrets, not in this repository, logs, artifacts, or NOUS app settings.
- Gemini API free-tier quota is subject to Google's current model, account, and rate limits. The workflow does not enable billing or create a paid fallback. If quota is exhausted, the run fails visibly and can resume on a later checkpoint.
- The action uses the job-scoped GITHUB_TOKEN; permissions are limited to Actions write (used only to dispatch exact-ref validation workflows), contents write, and pull requests write. No secrets administration, settings, deployments, or release permissions are granted.

## Work policy

The worker runs ci/test_nous_autonomous_engineering_workflow.py before invoking Gemini, and the Android CI source-contract stage runs the same test on PR heads. It checks trigger isolation, explicit permissions, immutable action pins, credential handling, cycle bounds, and exact-ref validation dispatch.

Each cycle reads the canonical directives, handoff, state ledger, roadmap, and latest recovery snapshot; inspects active PR heads; and selects one bounded, non-overlapping engineering task. It should prioritize core functionality, safe free/keyless provider and authorization paths, first-run model acquisition, SMS safety, then GUI/A2A. It must not duplicate a task already owned by an open PR.

When code work is safe, the agent creates one new branch and one draft PR against main, updates the handoff and state ledger, runs focused tests, and records exact evidence. Because GitHub does not start pull_request workflows for PRs created with the standard GITHUB_TOKEN, the worker explicitly dispatches the repository's existing validation workflows against the new branch and records their run IDs; long-running checks continue after the worker job ends. If no safe task is available, it writes a forensic report and a machine-readable cycle result. It never merges, closes, approves, signs, releases, changes secrets/settings/branch protection, force-pushes, or bypasses CI.

All agent-produced code remains subject to the existing exact-head CI, security review, independent review, owner approval, and device acceptance rules. A green Gemini run is not a release or device acceptance.

## Recovery

Use the latest GitHub Actions run for NOUS Autonomous Engineering Worker; artifact nous-autonomous-engineering-N; draft PR opened by that cycle, if any; and updated docs/ACTIVE_HANDOFF.md and docs/agent-state.json.

The recovery snapshot and manager remain read-only diagnostics; this worker is the separate bounded coding lane. To resume the human/GPT-6 engineering session, say Continue NOUS and inspect the latest live records rather than relying on a stale chat transcript.
