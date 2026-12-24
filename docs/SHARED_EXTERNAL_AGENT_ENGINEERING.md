# Shared External-Agent Engineering Operating Model

## 0. Governing NOUS directive and milestone visibility

Before claiming or performing any NOUS work, every external coding agent MUST read `AGENTS.md` and `docs/NOUS_MASTER_DIRECTIVE.md`, then follow this shared engineering policy, the live handoff and task ledger. The master directive applies only to Project NOUS; it is not a general instruction set for the agent's other projects. Reuse its structure or selected principles elsewhere only when the owner deliberately establishes a separate project directive.

Follow the complete A–F milestone notification requirements in `docs/NOUS_MASTER_DIRECTIVE.md`, Section 18. Report meaningful milestones and material failures promptly. Updates are informational, never approval gates: continue authorized work without waiting for acknowledgment.


**Effective:** 2026-12-24  
**Applies to:** GPT-6, Gemini, and any other external coding agent contributing to the NOUS repository.  
**Product boundary:** NOUS is the Android application being developed. GPT-6 and Gemini are external development agents. This policy does not request or imply adding an agent-management or GPT/Gemini coordination feature to the NOUS Android application.

## 1. Shared engineering responsibility

GPT-6 and Gemini are co-developers of the same NOUS product. Both are expected to make substantive contributions to application source code, tests, bug fixes, UI, provider/model integrations, agent/task execution, security, performance, build infrastructure, and documentation. Neither agent is relegated to review-only work or limited to one specialty.

Each agent should take the next highest-value eligible implementation task it can complete. Review, research, and reporting are necessary engineering activities, but must not displace available implementation work.

## 2. One canonical assignment ledger

Before starting work, each agent MUST read `docs/engineering-work-queue.json` and verify its claims against live GitHub state. The ledger is a coordination aid, not authority to overwrite another agent's changes.

Every active assignment records:
- stable task ID and concise objective;
- accountable agent or shared ownership;
- exact branch, PR, and current head SHA when known;
- files/modules or bounded implementation scope;
- dependencies and acceptance criteria;
- status, last verified UTC timestamp, and evidence;
- next action and any owner decision required.

Update the ledger when claiming, changing scope, committing, opening/updating a PR, starting validation, becoming blocked, handing off, or completing a task. Do not mark a task complete merely because a PR exists.

## 3. Collision avoidance and parallel execution

Before claiming a task:
1. Read the current ledger.
2. Query live open PRs, branches, commits, reviews, and workflow runs.
3. Inspect the exact branch head and changed-file list for likely overlaps.
4. Claim a bounded scope that is not already actively owned.
5. Record the claim before editing.

Use separate branches and non-overlapping files/modules where possible. If work must touch the same tightly coupled area, coordinate an explicit handoff or divide the work by files/functions/tests. Never silently overwrite, reset, force-push, or discard another agent's work.

If the next task is owned, blocked, or waiting on CI, select the next eligible independent task immediately. Do not duplicate work and do not wait idle. When a task finishes, check the queue and rebalance. Either agent may fix or extend the other's work after checking the latest head and recording the handoff.

## 4. Balanced contribution without quotas

The objective is balanced useful outcomes, not equal activity, commit counts, lines changed or time spent. GPT-6 and Gemini should both receive meaningful implementation opportunities when suitable tasks are available; neither should be permanently restricted to review-only work. Assign work according to priority, dependencies, capability, evidence, and collision risk. Rebalance when an agent is idle while eligible work exists, but never create low-value tasks or commits merely to make contribution appear balanced.

## 5. Definition of done

A work item is complete only when:
- implementation is committed to a traceable branch;
- relevant tests are added or updated and actually run;
- exact-head CI results are inspected;
- documentation and the ledger are updated;
- integration conflicts and review findings are addressed;
- the resulting APK artifact and provenance are verified when the change affects the app/build;
- physical-device acceptance is recorded separately where applicable.

Use VERIFIED, IN PROGRESS, BLOCKED, UNVERIFIED, FAILED, MERGED, and DEVICE ACCEPTED precisely. A proposed change, green stale run, or generated APK alone is not proof of delivery.

## 6. Permissions and owner boundaries

Agents may independently inspect, edit, test, commit, create branches, and open/update draft PRs within their granted repository permissions. Routine source edits must not require two separate human approval sources. A trusted automation publisher's fixed technical safeguards are not a second human approval.

Human authorization remains required for merges when repository policy requires it, production signing/release publication, secrets and billing changes, repository settings/branch protection, destructive branch/file operations, and replacing or uninstalling the owner's working Build380 installation. No agent may request secrets in chat or put credentials in repository files/logs.

## 7. Product priorities

Prioritize the Android product itself:
1. Reliable question answering, provider authorization/persistence, routing, free-tier fallback, and truthful failure reporting.
2. First-run model download/import/activation and unsupported-device fallback.
3. Reliable task execution, interoperability, permissions, cancellation, and recovery.
4. The premium minimal conversation-first GUI, navigation, accessibility, and animation.
5. Security, backup/restore, performance, battery/storage/network efficiency, and Full/Lite build quality.

These priorities are not a rigid serial queue. Parallelize independent fixes and features. Preserve the owner's free-first, owner-authorized, least-privilege requirements and the working Build380 installation.

## 8. Explicit correction of prior misunderstanding

A prior assistant response incorrectly described the shared GPT-6/Gemini engineering arrangement as a potential in-app NOUS feature. That interpretation was wrong. The owner's direction is exclusively about external AI agents collaborating to develop the NOUS Android project. Do not add runtime agent coordination, agent dashboards, GPT/Gemini orchestration, or related product features on the basis of that misunderstanding.

No NOUS Android application source change was made as a result of that mistaken interpretation. PR #313 is a separate CI publisher security hardening change; it is not an in-app agent-management feature.


## 9. Research-first, no-reinvent engineering

Before introducing a library, runtime, provider, protocol, workflow, agent framework, or architectural pattern, each agent MUST perform a proportionate prior-art investigation. At minimum:
- inspect official documentation and upstream repositories/release notes for the current supported version;
- search existing NOUS code, tests, dependency declarations, PRs, issues, handoffs and prior research before proposing new implementation;
- search relevant upstream GitHub issues/discussions and community forums for known defects, compatibility limits, migrations and security pitfalls;
- verify licensing, Android/API compatibility, maintenance activity, free-tier limits, quotas, data handling, and operational cost;
- compare at least one established alternative when the choice materially affects architecture;
- record source links, observed date, conclusion, rejected alternatives and remaining uncertainty in a research note or PR.

Official vendor documentation is authoritative for product eligibility, security guarantees, supported versions and quotas. GitHub issues, discussions and forums are valuable for practical failure reports but are not proof of correctness. Never copy an unverified forum workaround into production. Do not recreate a capability already present in NOUS or a maintained upstream library without documenting why reuse is unsuitable.

Research must support implementation, not replace it. Once sufficient evidence exists, make the bounded code change, add regression tests, run exact-head CI, and record results. If waiting on CI or an external agent, select another independent implementation task.


## 10. Preferred autonomous dispatch pilot: GitHub Agentic Workflows work queue

The experimental `gh aw work-queue` is the preferred candidate for dispatching multiple autonomous workers without building a custom scheduler. It provides a Git-backed queue, priority/FIFO ordering, dependencies, claim-scoped work, retries and Project V2 projection. It is **not deployed yet**. The checked-in `engineering-work-queue.json` remains the temporary cross-agent ledger until a one-pool pilot is compiled, reviewed, run and proven. Do not run two authoritative queues in parallel.

Pilot design:
- one pool named `triage`, one Gemini worker profile initially;
- global/pool concurrency 1 for the first live test, then 2 after quota and collision behavior are measured;
- maximum two attempts, a bounded task deadline and a small pending limit;
- worker must require an assigned claim, receive read-only queue snapshots, and be unable to submit new work;
- use Gemini engine with per-command shell allowlisting; do not switch to experimental Agy because it does not provide the same tool-disable controls;
- use safe outputs for branch/PR creation and same-engine threat detection; no direct model-held GitHub write token;
- protect the `work-queue` branch because it is the authoritative event log.

Project mode makes the GitHub Project a view of task Issues, not the queue database. Use the Project V2 status synchronization and auto-add filter documented in the research report. After the pilot is proven, migrate all active tasks once, archive the JSON ledger as a migration snapshot, and use the queue as the sole automated-worker authority.


## 11. Optional second interactive coder: GitHub Copilot CLI

GitHub Copilot CLI is available on all Copilot plans, including Copilot Free, which has a limited monthly AI-credit allowance and auto model selection only. It is distinct from assigning the GitHub-hosted cloud agent to an issue. Use it as a second interactive coder only if the owner's account shows an active Copilot Free entitlement and included credits.

- Install with `npm install -g @github/copilot` (Node.js 22+).
- Run `copilot`, sign in with `/login`, and inspect `/usage`.
- Use separate clones/worktrees and a separate bounded issue/branch from Gemini.
- Keep normal permission prompts; never use `/allow-all` or `/yolo`.
- Configure a GitHub AI Credits budget of $0 with **Stop usage when budget limit reached** before testing, so no overage is purchased. Copilot session limits are soft and do not replace the billing budget.
- If no free entitlement or credits are available, do not subscribe or enable paid usage; leave the worker inactive.

This is an optional pilot, not an assumption that the account has credits. Record the first successful Copilot-authored commit/PR and its usage before counting Copilot as active.


## 12. Experimental third-party option: Free.ai free-code CLI

Free.ai's `free-code` CLI is a separate product from the `freeai.com` API provider used inside NOUS. It is MIT-licensed and advertises 6,000 free tokens/day anonymously or 30,000/day with a confirmed free account. It supports local coding, web search with citations, diff approvals, test execution and optional phone remote control.

The source repository is very new (alpha 0.3.5, about 3 GitHub stars and 30 commits, no published GitHub releases/tags at the audit). Treat it as an experimental pilot, not a trusted production worker.

Pilot safety:
- Pin the audited version `0.3.5`; disable the dynamic remote tool manifest (`free-code config set manifest false`) and telemetry (`free-code config set feedback false`); keep `safe_mode=true`; turn off sponsor lines if desired (`free-code config set ads false`).
- Use `free-code models --free` and select only a clearly self-hosted free model; do not add token balance or choose premium/external models.
- First run read-only. Then use a separate clone/worktree and one non-overlapping test task.
- Shell commands execute with the host OS user's permissions. Safe mode asks for approval, but the shell tool is not a container sandbox. Never use `--yes`; deny any command that reads credentials, environment variables, `~/.config/gh`, `~/.ssh`, or other private directories.
- Do not put GitHub tokens in the same environment. Have the agent produce a patch/commit locally; review it, then push from a separate trusted shell. Do not connect the Free.ai cloud GitHub integration until its requested repository scopes are reviewed.
- Free.ai's privacy policy says inputs/outputs are processed by the service and some external models/providers receive prompts; self-hosted models run on Free.ai infrastructure. Remote Control relays session text and code the model read to the user's own devices, keeping a rolling 300-event buffer for up to one hour. Do not send secrets or private user data.
- Only after a successful small pilot should this agent receive a larger NOUS task. Do not count it as active until a Free.ai-authored commit and exact-head CI are observed.

Official links:
- CLI install/setup: https://free.ai/code/cli/
- Source (MIT): https://github.com/muddyholdings/free-code
- Privacy: https://free.ai/privacy/
- Free model list: https://free.ai/models/


## 13. Safer second coding worker: official FreeAI MCP delegate

The official `cheaper-inference/freeai-mcp` package is a promising, safer helper than a general local shell agent. It is MIT licensed and exposes eight tools for free model discovery, ask, code review, test generation, isolated cloud task delegation, status, diff retrieval and cancellation. It never reads local files; the calling agent chooses and submits source text. Its delegated sandbox can edit ordinary UTF-8 files in a public GitHub repo, but has no arbitrary shell, test execution, preview, connector or push access. It can run two tasks concurrently per account, up to 12 model steps / eight minutes, with 64 KiB per file, 96 KB diff and 24-hour result retention.

Use this only as an experimental helper (package 0.1.0, repository 1 star / 4 commits / no releases). Connect it to Gemini CLI over MCP with tool confirmations enabled (`trust:false`) and an allowlist of the eight documented tools. Use a FreeAI API token from Settings → API, kept in the user's shell environment and never committed. The API provider may process prompts and source; some model providers may train. Send only public NOUS code, no secrets or private user data. Always compare the returned base SHA, inspect the diff, and run tests separately in GitHub Actions.

This is distinct from the `free.ai` `free-code` CLI and distinct from the NOUS app's FreeAI device-auth flow. It is not yet active; owner token/setup and a bounded pilot are pending.


## 14. Behavioral reliability, evidence and completion control

Apply the behavioral safeguards in AGENTS.md and Section 20 of docs/NOUS_MASTER_DIRECTIVE.md. In practice:

- Start each assignment with one accountable owner, a bounded outcome, explicit acceptance criteria and a finite definition of done.
- Track progress through changed, verified outcomes. Tool calls, research volume, agent count, commits and status-label changes are not progress by themselves.
- Investigate critical unknowns before implementation or completion claims. Once evidence is decision-sufficient, move to implementation or the next useful action instead of extending research without a new question.
- Count semantically equivalent retries as the same strategy even if the command, agent, wording or tool changes. Do not reset retry history by renaming or splitting work.
- After a failure, preserve the evidence, identify the cause where possible, change the approach when warranted and define an observable stop condition.
- Delegated tasks must retain parent/task identifiers, a named owner, bounded file scope, acceptance criteria and a concrete return artifact. Do not permit uncontrolled recursive delegation or duplicate queue claims.
- When the task's mandatory criteria are verified, close the task and report proof. Put optional improvements in a separate queue item rather than extending the definition of done.
- Apply behavioral controls to observable work only. Do not diagnose human or AI psychology, and do not request private chain-of-thought.

The no-idle requirement is not an instruction to manufacture activity: continue only useful, safe, authorized and non-conflicting work. A genuine approval, security or access gate remains a gate.
