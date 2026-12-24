# NOUS external coding-agent fleet research and setup plan

**Research date (owner's local time):** 2026-12-23  
**Observed at (UTC):** 2026-12-24T01:57:06Z  
**Repository:** rjmjr69/Nous  
**Purpose:** increase the number of independent contributors to the NOUS Android application while preserving free-first operation, secure repository access, balanced implementation work, and collision-free integration.

## Executive recommendation

Use a **GitHub Project V2 board as the visible task board**, a single checked-in engineering work queue as the canonical assignment ledger, and isolated branches/PRs as the workspaces. Start with these contributors:

1. **GPT-6** — active implementation, tests, repairs, GUI, integrations, security and research.
2. **Gemini CLI** — active implementation, tests, repairs and documentation; use Google-account OAuth for an interactive Cloud Shell session, and the existing Actions worker for unattended scheduled cycles after it is enabled.
3. **Copilot CLI** — optional low-cost trial if the account's Copilot Free entitlement exposes usable CLI credits. Do not plan on Copilot cloud-agent issue assignment on a Free plan; GitHub currently documents cloud agent as paid-plan only.
4. **mini-SWE-agent** — optional specialist for one narrowly reproducible bug/issue at a time. It is a small open-source harness, not a model; it still needs a model credential and a sandbox.
5. **OpenHands Agent Canvas** — optional later control center if a desktop, dedicated VM or cloud host is available. It can connect multiple agent backends, but the open-source software does not supply free compute or free model tokens.

Do not add Claude Code, Codex API, or other metered providers to the free-first baseline unless the owner explicitly chooses to pay. Do not multiply Google accounts or rotate keys to evade a quota. A separate account is not a substitute for a legitimate additional developer or an entitlement.

## Research findings and fit

| Candidate | Can make code changes? | Free path | NOUS fit / decision |
|---|---|---|---|
| Gemini CLI | Yes; terminal agent, can inspect/edit/test/commit when granted tools | Google-account Gemini Code Assist Individual currently documents up to 1,000 model requests/user/day; unpaid Gemini API key documents up to 250 requests/user/day on Flash. Per-minute/capacity limits still apply. | **Primary additional coder.** Use Google OAuth in Cloud Shell for interactive work. Use the existing restricted GitHub Actions worker for unattended work after it is enabled. |
| GitHub Copilot cloud agent | Yes; issue assignment creates an agent session and PR; multiple sessions can run in parallel | Cloud agent is documented as available on paid Copilot plans. Copilot Free has limited AI credits/CLI/chat, but that is not the same as free cloud-agent issue assignment. | **Do not count as a free unattended worker.** Try Copilot CLI only if the account UI shows included credits and the authentication path is available. |
| GitHub Agentic Workflows (`gh-aw`) | Yes, through configured engine and safe outputs; can run recurring or event-driven repository tasks | Open-source workflow compiler; model inference still requires an eligible Copilot entitlement or provider credential. | **Useful framework, not an extra free model.** Supports multiple engines, but the Gemini engine is now deprecated and Agy is experimental. Do not replace the current tightly restricted worker with Agy without a security review. |
| OpenHands Agent Canvas | Yes; can use OpenHands, Gemini CLI, Codex, Claude Code, Pi, OpenCode and ACP-compatible agents | Agent Canvas is open source and self-hostable; model access and host compute are separate costs/quotas. | **Later option** if a desktop/server/VM is available. Docker sandbox is preferable; the no-sandbox mode has full host filesystem access. Not the first choice for a phone-only workflow. |
| mini-SWE-agent | Yes; issue-driven CLI agent that can edit code and run tests | Open source/MIT; model and compute are not included. The project says it supersedes the older SWE-agent. | **Optional focused bug-fixer** when a reproducible issue and model quota are available. Do not deploy both SWE-agent and mini-SWE-agent; use mini-SWE-agent. |
| Continue CLI | Yes; terminal and headless modes support file edits and command execution | Open-source CLI, but documented authentication is a Continue account or an API key; it does not itself provide a free model. | Useful if a suitable free model endpoint is available; not a guaranteed zero-cost agent. |
| Aider | Yes; git-aware pair-programming CLI, model-agnostic | Open source, but requires a configured model/provider. | Not a free model or autonomous service by itself; lower priority than Gemini CLI/mini-SWE-agent. |
| Google Jules | Historically yes | No viable new deployment path now. | **Do not onboard.** Google's October 29, 2026 notice says Jules becomes read-only after November 11 and winds down December 31, 2026. |

### Official references

- GitHub Copilot agent eligibility and issue assignment: https://docs.github.com/en/copilot/how-tos/copilot-on-github/use-copilot-agents/overview
- GitHub Copilot CLI install/authentication: https://docs.github.com/en/copilot/how-tos/copilot-cli/set-up-copilot-cli/install-copilot-cli
- GitHub Copilot CLI usage and AI-credit monitoring: https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference
- GitHub Copilot Free plan/AI credits: https://docs.github.com/en/copilot/get-started/plans
- Prevent Copilot overage: https://docs.github.com/en/copilot/reference/copilot-billing/models-and-pricing
- GitHub Copilot plans and AI credits: https://docs.github.com/en/copilot/get-started/plans
- GitHub Agentic Workflows quickstart: https://github.github.com/gh-aw/setup/quick-start/
- GitHub Agentic Workflows CLI: https://github.github.com/gh-aw/setup/cli/
- GitHub Agentic Workflows security architecture: https://github.github.io/gh-aw/introduction/how-they-work/
- Gemini CLI quota/pricing: https://github.com/google-gemini/gemini-cli/blob/main/docs/resources/quota-and-pricing.md
- Gemini CLI source: https://github.com/google-gemini/gemini-cli
- OpenHands Agent Canvas: https://github.com/OpenHands/OpenHands
- mini-SWE-agent: https://github.com/SWE-agent/mini-swe-agent
- Continue CLI: https://docs.continue.dev/cli/quickstart
- Aider: https://github.com/Aider-AI/aider
- Jules shutdown notice: https://jules.google/docs/changelog/

### Community/forum observations

- A March 14, 2026 r/GeminiCLI report described quota exhaustion after roughly 245 requests, including errors, despite the published daily ceiling. This is an individual report, not a quota rule; it reinforces that published ceilings are not guaranteed throughput: https://www.reddit.com/r/GeminiCLI/comments/1rt7w8y/gemini_cli_quota_suddenly_nerfed/
- A mini-SWE-agent discussion highlights the practical conditions that matter on real repositories: clear task definition, reproducible bug, reliable tests and a clean environment. Treat benchmark scores and anecdotes as hypotheses; NOUS acceptance must come from its own exact-head Android CI: https://www.reddit.com/r/LLMDevs/comments/1rjrtkf/has_anyone_tried_minisweagent_on_a_real_project/
- An OpenHands Agent Canvas community discussion specifically raises the need for per-agent permissions, logs and a kill switch. That is consistent with the least-privilege design we should retain: https://www.reddit.com/r/LovingOpenSourceAI/comments/1uiut1g

Official product docs govern eligibility, quota and security. Forum posts are useful for failure modes and operator experience, not for overriding official limits.

## Free compute and where to run agents

### Option A — Google Cloud Shell for interactive Gemini coding (recommended first trial)

Google Cloud Shell currently provides a 50-hour weekly usage quota and 5 GB of persistent home-directory storage. It is browser-accessible, so the owner can use it from an Android phone. It is not an always-on production host and should not be treated as a permanent background worker.

Links:
- Open Cloud Shell: https://shell.cloud.google.com/
- Cloud Shell quotas: https://docs.cloud.google.com/shell/docs/quotas-limits
- Gemini CLI: https://github.com/google-gemini/gemini-cli
- GitHub CLI: https://cli.github.com/

Phone-friendly setup:

1. Open https://shell.cloud.google.com/ and sign in with one Google account.
2. Install Gemini CLI: `npm install -g @google/gemini-cli`.
3. Run `gemini` and choose Google-account sign-in (not an API key) if the interactive login option is offered. Complete Google's browser authorization yourself.
4. In the CLI, inspect `/stats` and confirm the active account/quota before assigning a large task. Do not assume the published maximum will be available at all times.
5. Authenticate GitHub inside Cloud Shell with `gh auth login --web --scopes repo,workflow`. Complete the device/browser sign-in yourself; never paste the resulting token into ChatGPT or a repository file.
6. Clone the repository, read `AGENTS.md`, `docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md`, `docs/engineering-work-queue.json`, the handoff and relevant architecture/tests. Check live PRs and branches before claiming a task.
7. Create a dedicated branch, make one bounded implementation, run focused tests where practical, commit and push, then open a PR. Let GitHub Actions run Full/Lite CI and return its exact run IDs.
8. Do not run the agent with blanket auto-approval or expose secrets. Keep GitHub write access scoped to the repository and use the normal PR/CI path.

This is the fastest way to test whether Gemini can actively contribute before the unattended worker is enabled. Cloud Shell has a weekly quota and inactivity lifecycle; use it for active sessions, not as a substitute for the scheduled worker.

### Option B — GitHub Codespaces

GitHub Free personal accounts currently include 120 core-hours/month and 15 GB-month Codespaces storage. This gives a browser-based development environment and can be useful for running a terminal agent without a local computer. The Android SDK/Gradle toolchain can consume substantial disk and memory; use Codespaces for code editing and let GitHub Actions do the authoritative Full/Lite builds.

- Create/resume Codespaces: https://github.com/codespaces
- Billing/allowances: https://docs.github.com/en/billing/concepts/product-billing/github-codespaces

### Option C — GitHub Actions

NOUS is public. GitHub documents standard GitHub-hosted runner usage as free for public repositories. This is the preferred unattended execution host for bounded agents and CI, subject to artifact/storage/retention rules and workflow security. Do not use self-hosted runners for untrusted PR code: GitHub warns that a compromised runner can expose secrets and write-capable tokens.

- Actions billing: https://docs.github.com/en/actions/concepts/billing-and-usage
- Compromised runner risks: https://docs.github.com/en/actions/concepts/security/compromised-runners

## GitHub Project V2: NOUS Engineering Agent Fleet

A Project board does not itself create coding agents. It provides the shared task pool, assignment visibility and status dashboard. Agents are invoked by GitHub agent integrations or Actions workflows; each must claim a task before editing.

Create one project named **NOUS Engineering Agent Fleet**, linked to `rjmjr69/Nous`.

Recommended views:
1. **Ready queue** — unclaimed tasks, grouped by priority.
2. **Agent lanes** — grouped by Agent (GPT-6, Gemini CLI, Copilot CLI, mini-SWE-agent, OpenHands).
3. **In progress / CI** — active branches and PRs, grouped by status.
4. **Review / integration** — green exact-head PRs awaiting review, base synchronization or owner action.
5. **Roadmap** — grouped by workstream/milestone.

Recommended custom fields:
- Agent (single select): GPT-6, Gemini CLI, Copilot CLI, mini-SWE-agent, OpenHands, Owner.
- Status: Backlog, Ready, Claimed, In Progress, CI, Review, Blocked, Owner Action, Done.
- Priority: P0, P1, P2, P3.
- Workstream: Core Q&A, Providers/Auth, Local Models, Task Execution, GUI, Security, Performance, Build/Release, Research.
- Branch, PR, Head SHA, Base PR, CI run IDs, Blocker, Last verified UTC.

Use repository labels such as `agent`, `bug`, `security`, `android`, and a separate `agent-ready` label for eligible work. In Project settings → Workflows, enable **Auto-add to project** for `rjmjr69/Nous` with filter `is:issue,pr label:agent-ready`. The GitHub Project automatically syncs issue/PR metadata; the checked-in JSON ledger remains the canonical record of file-level collision boundaries and exact SHAs.

Setup references:
- Projects overview: https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/about-projects
- Projects quickstart/auto-add workflow: https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/quickstart-for-projects
- Projects API: https://docs.github.com/en/issues/planning-and-tracking-with-projects/automating-your-project/using-the-api-to-manage-projects

**Creation limitation:** the connected GitHub API integration available to this session can manage repository files, issues and PRs, but does not expose the GitHub Projects V2 create-project GraphQL mutation. Create the Project V2 itself from GitHub's Projects UI (the steps above); do not create a fake substitute issue and call it a Project. Once the board exists, its URL/number can be added to the ledger.

## How to invoke multiple agents without collisions

1. Put a task in the Ready queue with a precise outcome, affected module, acceptance tests and dependencies.
2. The coordinator checks the live ledger, PR changed-file lists, open branches and CI before assigning.
3. Claim one owner per bounded task. Different agents may work concurrently on separate modules/files/tests.
4. Each agent creates its own branch and PR; no agent commits directly to main.
5. An agent blocked by CI must inspect logs, repair its own task where possible, or take another independent Ready task. It must not create duplicate PRs for an already-owned scope.
6. GPT-6 and Gemini both make implementation commits. Cross-review is useful, but review does not replace coding or become an approval prerequisite for ordinary source edits.
7. CI builds Full/Lite; agent-produced test results are not accepted unless run IDs match the exact head SHA.
8. The owner retains merge/release/signing/secrets/billing/device-install decisions.

The GitHub Agentic Workflows project offers an experimental Git-backed priority/FIFO dependency work queue with claim-scoped work, retries, dependency graphs and Project V2 projection. This is the strongest candidate for autonomous multi-agent dispatch, but it must be piloted before replacing the current JSON ledger. Keep the JSON ledger as the only active source of truth until the one-pool pilot passes; then migrate once and archive the JSON snapshot. Do not run two authoritative queues.

## Current NOUS agent reality check — verified live

Observation time: 2026-12-24T01:57:06Z. Repository main: `8e5f8c990de392563c1bb99f6de516f4b7915c40`.

### Gemini is not currently observed doing implementation work

- PR #306's parser assignment was posted on 2026-12-24 01:42 UTC, but the latest branch head remains `6be344973010ea078d5271c906612eaff288ccfb`.
- The latest 12 commits on `androidharness-evaluation` are all authored/committed by `rjmjr69`; no Gemini-authored commit or agent claim was observed.
- Exact-head Android CI run `51476987569` failed: `WebSearchHelper.kt:555` references undefined `MAX_HTML_INPUT_CHARS`. The log confirms Kotlin compilation failed in both variants. Docs hygiene `51476987628` and Agent Continuity `51476987566` passed, but the code is not buildable at this head.
- Therefore, the accurate status is **ASSIGNED, NOT STARTED / NO GEMINI COMMIT OBSERVED**. Do not report Gemini as working merely because an assignment comment exists.

### The unattended Gemini worker is not active on main

- PR #312 (`automation/gemini-background-worker-20261223`, head `bd4b8753257fb914644617264e3f02c78c9b3d4b`) has Android CI `51480869492`, Docs `51480869471`, and Agent Continuity `51480869484` all SUCCESS.
- Those are validation runs for the PR's workflow/source changes, not a Gemini worker execution. The main branch does not contain `.github/workflows/nous-autonomous-engineering.yml`; fetching that path from main returns 404.
- PR #312 is still Draft, is 60 commits ahead and 4 behind main, and has no independent submitted approval recorded in the inspected review list. PR #313 adds a publisher symlink/non-regular-file guard but is also Draft; only Docs hygiene `51482934737` is observed for its head.
- The `GEMINI_API_KEY` secret's presence and the Google project billing state cannot be verified from repository reads. Never expose the key. Verify billing is disabled before enabling an unpaid API key.
- Consequently, no successful autonomous Gemini cycle, Gemini-produced source commit, Gemini PR, or Gemini-generated APK has been observed. The workflow must be reconciled/reviewed and enabled on main before the scheduled recovery trigger can invoke it.

### Current parallel GPT-6 application contributions

- PR #316 FreeAI authorization attempt-generation guard, synchronized head `3c19c34fe63a68447ed08d3a04cac05502b3e5ed`: Android Full/Lite `51487774437` and process-death `51487774373` IN_PROGRESS; Docs `51487774356` and Continuity `51487774381` SUCCESS.
- PR #317 SMS recipient fallback, synchronized head `91b622fbe60cc2c988aa2fb42245d0de3192550b`: Docs `51487814701` SUCCESS; Continuity `51487814814` IN_PROGRESS; Android CI not yet observed on the merge-only head.
- PR #318 Pollinations encrypted-vault persistence, synchronized head `0a94eae3815689e72ef7ab473fec9d315cd09336`: Android Full/Lite `51487789314` QUEUED; process-death `51487789288` IN_PROGRESS; Docs `51487789245` and Continuity `51487789215` SUCCESS.
- PR #210 is still open, based on stale main `40a2357c6f42c8086fbd89515502a6fa19c1250c`; current main is `8e5f8c990de392563c1bb99f6de516f4b7915c40`. It is 4 commits behind main, has 23/23 unresolved review threads and no APPROVED review in the current review list. Do not integrate children based on old parent checks; synchronize and rerun exact-head checks first.

## Immediate implementation order

1. Keep GPT-6 coding on the three independent active PRs while CI runs; inspect exact-head results and repair failures.
2. For Gemini, use the Cloud Shell interactive pilot above to get a real code commit on the already-assigned parser fix, or complete/review/enable the existing Actions worker. Do not claim either path is active until a Gemini-authored commit or a worker run/artifact proves it.
3. Reconcile #312/#313 with current main and perform a security review before any owner-approved merge. Keep the worker's read-only agent job and trusted publisher separation; do not broaden model permissions for convenience.
4. Create the Project V2 board from GitHub UI and attach existing open PRs/issues; use the JSON queue as the precise source of truth until board automation is proven.
5. Add one extra agent only after its model entitlement/credential and compute budget are confirmed. Start with a single isolated task and verify a real PR before scaling the fleet.


## Live coordination update — 2026-12-23 21:04:22 -05:00 (2026-12-24T02:04:22Z)

- PR #210 parent branch was synchronized to current main with merge commit `bf58ac5eff380c2da5412e2352d3ba150400f8b5`. The source tree was preserved. The old main base `40a2357c6f42c8086fbd89515502a6fa19c1250c` and current main `8e5f8c990de392563c1bb99f6de516f4b7915c40` have the same tree SHA `f50d4137558168eeff3b95c1235520437118e3b2`; the four behind commits were content-neutral add/delete corrections. PR #210 is now 664 ahead / 0 behind, mergeable=true.
- **Review-thread count correction:** GitHub returned the field `is_resolved`; all 23 of 23 PR #210 review threads are already resolved (0 unresolved). A prior script read the wrong property name and incorrectly counted all 23 as unresolved. The three submitted reviews are COMMENTED; no APPROVED review is recorded. This corrected count is reflected in the queue/state.
- Parent exact-head checks: Android `51487721644` IN_PROGRESS; process-death `51487721660` IN_PROGRESS; Docs `51487721657` SUCCESS; Continuity `51487721714` SUCCESS; release validation `51487721641` SUCCESS.
- Child branches were synchronized without changing their source trees: #310 `4a803cf1bdcb2651cacb5bb100fa7385678e6d35`; #316 `3c19c34fe63a68447ed08d3a04cac05502b3e5ed`; #317 `91b622fbe60cc2c988aa2fb42245d0de3192550b`; #318 `0a94eae3815689e72ef7ab473fec9d315cd09336`. Exact-head checks are listed in `docs/engineering-work-queue.json`.
- No branch was merged into main. Build380 and installed device state remain untouched.


## Live checkpoint — 2026-12-23 21:10:21 -05:00 (2026-12-24T02:10:21Z)

- PR #210 is synchronized to current main and has 23/23 review threads resolved (0 unresolved), with no APPROVED review. Exact-head Android Full/Lite `51487721644` and process-death `51487721660` remain IN_PROGRESS; Docs, Continuity and release validation passed.
- GPT-6 continues implementation in #316, #317 and #318; exact heads and run IDs are in the canonical engineering queue.
- Issue #263 source audit found that the current parent already includes the service-unavailable recovery trigger, explicit owner fallback precedence, rejected-model activation markers and local smoke inference before enabling Qwen. The missing direct tests for owner fallback precedence are now in PR #321; no Galaxy S23 acceptance is claimed.
- PR #266 was closed as superseded by the production implementation in #210 and test port in #321.
- PR #320's exact head `43fd94df97717dde83f85cace17cda2e6aae53b7` passed Docs hygiene `51488573798` and Agent Continuity `51488573854`. PR #321 has Android CI `51488897416` in progress and Docs/Continuity passed.


## Recommended multi-agent dispatch: GitHub Agentic Workflows work queue

**Research update:** 2026-12-23 21:13:32 -05:00 (2026-12-24T02:13:32Z). The current `gh-aw` work-queue reference documents a purpose-built agent task queue rather than requiring us to invent our own dispatcher. It is experimental, so the recommendation is a bounded pilot—not immediate replacement of the current ledger.

### What it gives NOUS

- Git-backed append-only task/event queue on a dedicated `work-queue` branch.
- Priority/FIFO dispatch, task dependencies and task graphs, claim-scoped work, retries and recovery from interrupted runs.
- Separate producer, dispatcher and worker roles. The agent receives a read-only queue snapshot; a trusted queue-control step owns the queue write token.
- Worker profiles so the same pool can route tasks to different agent workflows.
- Project mode that mirrors queue tasks as GitHub Issues into a Project V2 board; the board is a view, while the queue branch remains authoritative.
- Safe-output PR creation and bundled threat detection before publishing agent changes.

Official references:
- Work queue reference: https://github.github.com/gh-aw/reference/work-queue/
- Gemini engine: https://github.github.com/gh-aw/reference/engines/gemini/
- Safe outputs: https://github.github.com/gh-aw/reference/safe-outputs/
- Threat detection: https://github.github.com/gh-aw/reference/threat-detection/
- Security architecture: https://github.github.com/gh-aw/introduction/how-they-work/
- Quick start: https://github.github.com/gh-aw/setup/quick-start/
- Source repository: https://github.com/github/gh-aw

### NOUS pilot configuration

Start conservatively:
- one pool: `triage`;
- one worker profile: `gemini-code`;
- Gemini engine, with a supported free-tier Flash model explicitly checked at setup time;
- concurrency 1 for the first end-to-end test, then 2 after the API quota and CI throughput are measured;
- `retry.max_attempts: 2`, a bounded deadline (for example 3 days), and a small pending limit;
- worker policy: `require-assignment: true`, `worker: true`, `allow-submit: false`;
- safe output: at most one Draft PR per claim, branch/path allowlists, no merge, no release, no secrets or repository-settings writes;
- use same-engine Gemini threat detection; the current GH AW docs state bundled detection defaults to the main engine. Do not grant Copilot authentication solely for detection.
- restrict Gemini CLI shell commands to the exact Gradle/test commands required; do not grant arbitrary `git push` or `gh` write commands.

The built-in Gemini engine is **deprecated but still supported with no published removal date**. It remains the better fit than experimental Agy for NOUS because it supports per-command bash allowlisting and Google Workload Identity Federation. Agy is experimental and its native shell/edit/web tools cannot be disabled. Gemini lacks native `tools.web-search`; either attach a read-only MCP search integration after evaluating its provider and quota, or have the coordinator supply source links and research notes with each task.

### Project V2 project-mode setup

Create the Project V2 under the same owner as `rjmjr69/Nous`, choose Board layout, and configure:
1. A `Status` field that includes `Not planned`.
2. Enable **Sync with issue status**.
3. Add an Auto-add workflow for `rjmjr69/Nous` using filter `is:issue label:work:triage`.
4. Add existing task issues once; new queue tasks in the `triage` pool are then projected automatically.

This is better than a generic `agent-ready` label once the queue is live. The queue's `work:triage` label is the pool marker. GitHub Free currently allows one auto-add workflow, which is sufficient for the single-pool pilot.

### Cloud Shell setup commands

From https://shell.cloud.google.com/ after signing into the Google account and GitHub account:

```bash
npm install -g @google/gemini-cli
gh extension install github/gh-aw
gh aw --help
gh aw work-queue --help
```

Then use the official quick start to initialize the repository, author the producer/dispatcher/worker workflow sources, and compile them with `gh aw compile`. Commit the Markdown workflow sources and generated lock files together on a branch; open a PR and inspect the compiled permissions, network allowlists, shell restrictions, safe outputs and threat-detection configuration before enabling any schedule. Do not enable a schedule or merge a worker workflow until the exact compiled workflow has been reviewed.

The queue's `work-queue` branch is authoritative; deletion resets queue state. Protect it with an owner-approved branch rule and retain queue snapshots. The worker must not receive queue write credentials.

### Migration rule

The current `docs/engineering-work-queue.json` remains the sole coordination ledger until the gh-aw pilot:
- compiles;
- passes static security review;
- dispatches one real Gemini task;
- creates one Draft PR on an isolated branch;
- builds Full/Lite on exact head;
- records the result and recovers a deliberately interrupted claim without duplicate work.

Only after all seven checks pass should we migrate active tasks to the native queue and mark the JSON ledger as archived. Do not operate both as authorities.


## Second interactive coding agent: GitHub Copilot CLI

Research update: 2026-12-23 21:15:38 -05:00 (2026-12-24T02:15:38Z). GitHub's current docs say Copilot CLI is available on **all Copilot plans**, including Copilot Free. Free has a limited monthly AI-credit allowance and auto model selection only; the docs do not expose a fixed Free allowance in the plan table. Copilot cloud-agent issue assignment is a separate feature and has different plan availability. Therefore, the CLI is a realistic second interactive coder to test, but do not count it as active until the account successfully authenticates and completes a real NOUS commit.

Phone-friendly Cloud Shell setup (same Cloud Shell as Gemini):
1. `npm install -g @github/copilot` (Node.js 22+).
2. Run `copilot`, then `/login`; choose GitHub.com and complete the browser/device flow.
3. Run `/usage` to see AI credits consumed in the session.
4. Before doing coding work, set the GitHub AI Credits budget to **$0 USD** and enable **Stop usage when budget limit reached**. The CLI's per-session credit cap is a soft limit and is not a substitute for the billing budget.
5. Use a separate clone or Git worktree from Gemini; assign a different Ready task, create a unique branch, and keep normal permission prompts. Do not use `/allow-all` or `/yolo`.
6. If the account has no remaining Free credits or asks to subscribe/enable paid usage, stop and leave Copilot inactive. Do not upgrade or add a payment method for this experiment.

Commands:
```bash
npm install -g @github/copilot
copilot
# inside Copilot CLI:
# /login
# /usage
```

Official references:
- Install: https://docs.github.com/en/copilot/how-tos/copilot-cli/set-up-copilot-cli/install-copilot-cli
- CLI quickstart: https://docs.github.com/en/copilot/get-started/cli-quickstart
- CLI command reference (`/usage`, `/limits`): https://docs.github.com/en/copilot/reference/copilot-cli-reference/cli-command-reference
- Copilot Free plan: https://docs.github.com/en/copilot/get-started/plans
- AI credit budgets and Stop usage: https://docs.github.com/en/copilot/reference/copilot-billing/models-and-pricing

This provides a second independent model provider without needing another Google API key. Do not assume the Copilot Free allowance is large enough for full Android tasks; measure one small task first.


## Build395 artifact milestone — 2026-12-23 21:18:08 -05:00 (2026-12-24T02:18:08Z)

PR #310 completed Android Full/Lite tests, lint, APK assembly, release R8/size checks, SBOM generation and process-death validation. Build 395 / version 1.10.341. Debug APKs are `DEBUG_TEST_ONLY`, releaseSigned=false, and are not production releases. Artifact `17728389570` contains Full/Lite debug APKs; supply-chain artifact `17729321380` contains a 318-component CycloneDX SBOM and OSV scan with zero findings. The build source is merge commit `445cd23c0dbb615c08fd2a3a998acae60fe1e222`, with exact parents #210 `bf58ac5...` and #310 `4a803cf...`. SHA-256 values are recorded in the canonical engineering queue. No device acceptance is claimed.


## Experimental free third-party coding agent: Free.ai `free-code`

Research update: 2026-12-23 21:22:06 -05:00 (2026-12-24T02:22:06Z).

This is a distinct product from the `freeai.com` provider used inside NOUS. Free.ai's `free-code` is an MIT-licensed local terminal agent. Its official install page advertises 6,000 free tokens/day without an account and 30,000/day with a confirmed free account. It can read/edit project files, show diffs, run tests, search the web with citations, connect MCP servers and optionally relay a session to the user's phone. The CLI is new: the GitHub repository has approximately 3 stars, 30 commits, alpha package version 0.3.5, and no published GitHub release/tag. This makes it a promising low-cost experiment, not a proven production worker.

### Static security review

Positive:
- File read/write/patch operations resolve symlinks and enforce a project-root boundary.
- Safe mode defaults to true and asks before writes, shell commands, tests, uploads and MCP tools.
- Telemetry is opt-in; first-run default is no.
- The config directory is created mode 0700 and config file mode 0600.
- The install script uses HTTPS/TLS 1.2 and supports version pinning.
- MIT license and source repository are public.

Cautions:
- `shell_command` uses `subprocess.run(..., shell=True)` with the host user's permissions. It is not sandboxed; the dangerous-command blocklist is not a security boundary. Safe mode is an approval gate, not isolation.
- The server tool manifest is refreshed in the background and can add/disable declarative platform tools. It cannot replace local shell/file tools, but the first pilot should disable it.
- Free.ai processes prompts and outputs. Its privacy policy says external model providers may receive prompts when external models are selected or when its own servers are overloaded; some free external providers may log/train. Prefer explicitly self-hosted free models, and send no secrets or private user data.
- Remote Control sends the session transcript/tool summaries and code read to Free.ai servers, retains up to 300 recent events, and deletes them an hour after the session ends.
- The cloud GitHub integration is convenient but requires repository authorization; do not connect until the requested OAuth scopes are reviewed.

### Phone-friendly Cloud Shell pilot

```bash
# Pin the audited alpha release (do not pipe an unreviewed latest version into production)
curl -fsSL https://free.ai/install.sh | FREE_CODE_VERSION=0.3.5 sh

free-code --version
free-code config set safe_mode true
free-code config set manifest false
free-code config set feedback false
free-code config set ads false
free-code models --free
free-code ask "Read AGENTS.md and docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md. Explain the current task boundaries; do not edit files or run commands."
```

Use a separate clone/worktree from Gemini and Copilot. For the first coding task, do not authenticate GitHub in that shell and do not expose `~/.config/gh`, `~/.ssh`, environment variables or Free.ai config. Let free-code produce a local patch/commit; review it and push from a separate trusted shell. Never use `--yes` during the pilot.

Free.ai documents `free-code rc` / Remote Control for monitoring and approving a session from the Free.ai app or a phone browser. This is optional and sends the transcript/code read to Free.ai's relay, so keep it off until explicitly wanted.

Sources:
- https://free.ai/code/cli/
- https://github.com/muddyholdings/free-code
- https://free.ai/privacy/


## Recommended safe helper agent: official FreeAI MCP delegate

Research update: 2026-12-23 21:25:51 -05:00 (2026-12-24T02:25:51Z).

A more tightly bounded helper than a general terminal agent is the official FreeAI MCP server:
- Source: https://github.com/cheaper-inference/freeai-mcp (MIT, package 0.1.0, about 1 star / 4 commits / no published releases at this audit).
- Docs: https://www.freeai.com/mcp
- FreeAI token: https://www.freeai.com/settings/api
- Gemini CLI MCP configuration: https://google-gemini.github.io/gemini-cli/docs/tools/mcp-server.html

It exposes eight tools: `freeai_list_models`, `freeai_ask`, `freeai_review_code`, `freeai_write_tests`, `freeai_delegate_task`, `freeai_task_status`, `freeai_get_diff`, `freeai_cancel_task`. The server does not read local files; the calling agent must explicitly submit the source. Its cloud delegate works on a public GitHub repo in an isolated sandbox. It can edit ordinary UTF-8 files but cannot run arbitrary shell commands, execute tests, preview, use other connectors, or push. Per account: two concurrent tasks, up to 12 model steps/eight minutes, 64 KiB per file, 96 KB maximum diff, results available 24 hours. The API token is used only by the MCP process; no token belongs in the repo or chat.

### Gemini CLI setup

1. Create a FreeAI token in FreeAI.com **Settings → API**. It is separate from the NOUS app's provider authorization. Never paste it into ChatGPT.
2. In Cloud Shell, confirm Node.js 22.14 or newer and install/launch Gemini CLI as documented.
3. Enter the token without echoing it:
   ```bash
   read -rs FREEAI_API_KEY
   export FREEAI_API_KEY
   ```
4. Add the following user-scope MCP server entry to `~/.gemini/settings.json` (merge it with existing settings; do not overwrite them):
   ```json
   {
     "mcpServers": {
       "freeai": {
         "command": "npx",
         "args": ["-y", "freeai-mcp@0.1.0"],
         "env": {"FREEAI_API_KEY": "$FREEAI_API_KEY"},
         "trust": false,
         "includeTools": [
           "freeai_list_models", "freeai_ask", "freeai_review_code",
           "freeai_write_tests", "freeai_delegate_task", "freeai_task_status",
           "freeai_get_diff", "freeai_cancel_task"
         ]
       }
     }
   }
   ```
5. Restart Gemini CLI, run `gemini mcp list`, call `freeai_list_models`, then `freeai_ask` with a harmless "Reply only OK" test. Keep tool confirmation prompts enabled.
6. Delegate at most two non-overlapping, bounded tasks to a new branch. Supply a fresh UUID as `request_id`; reuse the same UUID and exact arguments after a timeout to prevent duplicate submissions.
7. Poll status until completed, fetch the diff, verify its `base_sha` equals the expected branch base, inspect every changed file, and apply only after review. The MCP worker cannot run Gradle; GitHub Actions must run Full/Lite tests and build the APK.

Security / privacy:
- The MCP server has no arbitrary shell, local file read, test runner, preview, GitHub push or connector capability. It only sends approved tool arguments to FreeAI.
- FreeAI says the provider answering sees the prompt; some free providers may train on prompts. Do not submit secrets, signing material, user data or private account content.
- The MCP package is new and low-adoption. Treat it as experimental, keep `trust:false`, and do not allow it to auto-apply patches.

### Important distinction for the existing NOUS FreeAI connection

The current NOUS `ProviderCatalog` endpoint `https://www.freeai.com/api/v1/chat/completions` matches FreeAI's current official API quickstart. The app's device-authorization paths `/api/cli/device` and `/api/cli/token` are not described in the public API quickstart/integration docs I found; the site says its CLI handles browser sign-in but does not publish those endpoint details. Therefore the app's browser-authorization failure is **not yet proven to be an incorrect API base URL**. Keep PR #316's attempt-generation fix, gather sanitized HTTP status/error diagnostics on the next test build, and do not log or expose device codes/access tokens. The official manual API-token path is a diagnostic fallback only if the owner chooses it; it does not replace the requested keyless setup goal.
