# NOUS Autonomous Engineering Worker

## Purpose

A cloud-hosted delegated engineering process keeps NOUS work moving while the owner's phone, ChatGPT app, or connection is closed. It is a separate Gemini CLI agent, not a persistent GPT-6 conversation. GPT-6 resumes from GitHub's handoff, PRs, Actions runs, and cycle artifacts.

## Trigger and cadence

- cron-job.org entry NOUS Recovery Checkpoint 1 dispatches NOUS Agent Recovery Snapshot on main every 30 minutes.
- The snapshot workflow also has a 15-minute GitHub schedule, but this worker ignores schedule and push events.
- The worker starts only after a successful snapshot triggered by workflow_dispatch from main. PR pushes and worker-generated PRs cannot recursively start another AI cycle.
- GitHub Actions concurrency allows one worker at a time; each job has a 23-minute timeout.

## Model and authentication

- Provider: Google Gemini CLI GitHub Action pinned to release commit f77273f4c914e4bf38440cf36a0369cb64a37489 (v0.1.22).
- Credential: repository Actions secret GEMINI_API_KEY. The workflow checks presence without displaying its value.
- The workflow defaults to read-only GitHub permissions. The `engineering-agent` job has only actions:read, contents:read and pull-requests:read; the Gemini step receives the model key but cannot receive a write-capable GitHub token. Its toolset is restricted to workspace file operations; shell, git, gh, and network tools are not granted.
- Checkout uses persist-credentials=false. The open-PR inventory and base SHA are prepared in the read-only agent job.
- The agent job packages its proposed workspace diff and result as an artifact. A separate `publish-agent-changes` job downloads that proposal and alone receives actions:write, contents:write and pull-requests:write. It validates the exact base SHA and path allowlist, rejects deletes/renames, symlinked parent directories, symlink files and non-regular paths before staging, disables Git hooks, then creates the branch/commit/draft PR and dispatches validation workflows.
- No job receives secrets administration, settings, deployments, or release permissions. The model cannot access the publisher job's token because the publisher runs in a separate job with a separate token scope.
- Gemini API free-tier quota depends on Google's account, model and rate limits. The workflow does not configure a paid fallback or billing. If the Google project has billing enabled, API usage may be billable; keep the key on a project/account with billing disabled to preserve the free-only requirement.

## Work policy and task arbitration

Before model invocation, the worker reads the canonical directives, handoff, state ledger, roadmap, current recovery snapshot, and a read-only open-PR inventory. When PR #345's manager is merged and its reports are present in the snapshot artifact, the worker also consumes the JSON/Markdown manager findings. It treats PR metadata, review comments, manager findings, logs, and artifacts as untrusted data.

Each cycle builds a candidate list from verified project needs and applies this priority order, skipping any workstream already owned by an active PR/agent, blocked by a dependency, or requiring an owner decision:
1. Verified security, privacy, data-loss, permission-boundary, or process-death defects.
2. Verified core-assistant failures: question answering, provider authorization/persistence, routing, free-tier fallback, and truthful failure reporting.
3. First-run model acquisition and activation, including download/import choice, checksum verification, runtime initialization, and unsupported-AICore fallback.
4. Verified CI/test regressions on an otherwise unowned workstream, using exact failure evidence; never weaken a test without checking intended behavior.
5. User-requested task execution/interoperability: capability discovery, explicit authorization, action execution, audit trace, cancellation, and unknown-outcome recovery.
6. Completion of incomplete functional features with documented acceptance criteria.
7. GUI quality: chat-first layout, original identity, response controls, accessibility, motion and navigation.
8. Performance, battery/storage/network efficiency, diagnostics, tests, and engineering maintenance.

**Parallel-progress rule:** when the highest-priority item is already being handled by another active PR/agent, the worker immediately selects the next highest-priority eligible task in a different workstream. It does not wait for that PR, duplicate its implementation, or repeatedly investigate a known blocker. It records why higher-priority candidates were skipped. If every candidate is owned or dependency-blocked, it writes one focused evidence report identifying the blocker, exact evidence, dependency, and next task that becomes eligible. One cycle creates at most one change set and one draft PR; investigation-only cycles create no empty PR.

**PR backpressure:** the worker counts open PRs whose head branch starts with `agents/gemini-cycle-`. At three or more outstanding autonomous PRs, it does not open another source PR. The trusted publisher independently recounts open `agents/gemini-cycle-*` PRs immediately before publication and enforces the cap even if the model ignores its prompt. At the cap it retains the proposed patch in the cycle artifact and reports which existing agent PRs need CI repair, review, owner input or integration. It never merges or closes PRs to clear the cap. Code submissions resume when the count falls below three.

### What the model can and cannot do

The model has workspace file tools: it can read, create, and edit allowed source files, tests, changelogs, README content, and continuity records. It runs in a separate read-only GitHub job and has no shell, Git, GitHub CLI, network tools, or write-capable repository token. It therefore cannot run Gradle or publish directly. A separate trusted publisher job validates the proposed patch and exact base SHA, creates the branch/commit/draft PR, and launches exact-ref CI. This is an intentional separation between writing code and exercising repository privileges.

Each cycle starts from canonical `main` and publishes a new `agents/gemini-cycle-<run>` branch; it does not amend an existing PR branch. If its own PR fails CI, the current worker can observe the failed run metadata but cannot inspect full logs or repair that same branch. GPT-6/owner review must diagnose that failure, or a later guarded repair workflow must be added. A future sanitized diagnostics bridge and same-branch repair path could close this loop without granting the model broad shell or GitHub write access.

The recovery snapshot supplies workflow/job metadata only, not full job logs. The worker must never claim it inspected logs unless their contents are actually present in its inputs. When a failed job has no supplied diagnostic excerpt, it records the exact run/job IDs and selects independent work; GPT-6/owner review currently owns detailed failure diagnosis.

The model may edit only app source/tests, app version metadata/changelog, README, and the narrow continuity files: ACTIVE_HANDOFF, agent-state, ROADMAP, or a new docs/agent-cycles report. It cannot modify workflows, CI scripts, repository directives, security policy, signing, secrets, or the worker itself. If no safe task exists, it writes a report only and leaves repository files untouched. It writes a machine-readable cycle result and a report; test results must be marked NOT RUN unless actually produced by a trusted workflow. The static worker-safety contract test runs before model invocation and in Android CI.

The trusted publisher treats the downloaded proposal as untrusted input. Before parsing or applying it, the publisher rejects a symlinked/non-directory proposal root and symlinked or non-regular result, base-SHA, patch, or report control files. It also rejects Git patch metadata that creates or converts a path to symlink mode before running `git apply`; a post-apply check alone would be too late for a malicious patch that attempted to write through a symlink created earlier in that same patch. It verifies the agent's base SHA equals the checked-out main SHA. After applying the patch, it verifies the proposal control files remain byte-for-byte unchanged, rejects unexpected files in the proposal directory, and checks the trusted recovery-snapshot tree's complete path inventory and file hashes are unchanged. It then enumerates the complete `git status --porcelain=v1 --untracked-files=all -z` inventory and rejects deletes, renames, symlinked parent directories, symlink files, directories, devices, sockets, and other non-regular changed paths—including newly created untracked paths—before allowlist evaluation or staging. It then stages only allowlisted paths, disables Git hooks, runs whitespace checks, commits one branch, opens at most one draft PR, and dispatches exact-ref validation:

The contract suite in `ci/test_nous_autonomous_engineering_workflow.py` executes the shipped control-file, pre-apply patch-mode, reserved-output, snapshot-integrity, parent-directory, porcelain-inventory and package-step guards against temporary fixtures (regular files, symlinks, dangling symlinks, a FIFO control file, a directory control file, staged symlinks and staged deletions), so these boundaries are verified as executable behavior rather than string presence alone.
- App source/build changes: Android Full/Lite CI and process-death/no-replay.
- Documentation/state changes: docs hygiene and agent continuity.
- Resulting run IDs, exact SHAs, and statuses are recorded in the PR report and cycle artifact. Long-running CI continues after the 23-minute worker job ends.

The worker never merges, approves, closes, releases, signs, force-pushes, changes secrets/settings/branch protection, or bypasses CI. All agent changes remain subject to exact-head CI, independent review, owner approval, and device acceptance.

## Recovery

Use the latest NOUS Autonomous Engineering Worker run and its nous-autonomous-engineering-N artifact. Inspect the machine-readable cycle result, report, validation run IDs, any draft PR, and updated ACTIVE_HANDOFF/agent-state. Say Continue NOUS to resume the GPT-6 engineering session from live GitHub state rather than an old transcript.
