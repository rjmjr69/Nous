# Free external agent fleet and compute options — 2026-12-24

**Purpose:** identify legitimate, no-subscription coding agents and execution hosts that can contribute to Project NOUS without requiring the owner to operate a desktop IDE or purchase API credits.
**Recommendation:** use a layered fleet: Kilo CLI Auto Free and OpenCode free models as independent coding agents; Google Antigravity CLI as an additional free-quota route; OpenHands Cloud for browser-hosted work; GitHub Actions public runners for disposable automated work; Google Cloud Shell for a low-friction interactive host; Oracle Cloud Always Free as an optional persistent host; OpenHands Agent Canvas as an optional self-hosted control surface.
**Important:** no provider currently guarantees unlimited free model inference. Free software, free compute and free model tokens are different things. Free model rosters, quotas and terms change. Do not bypass quotas through duplicate accounts, IP rotation or other circumvention.

## Executive comparison

| Option | What is free | What it is good for | Limits / trade-offs | Setup effort |
|---|---|---|---|---|
| Kilo CLI + Auto Free | Open-source CLI and free model tier; official docs describe automatic routing to available free models | Best first additional coding agent; interactive and CLI workflows; works on a remote Linux host | Free upstream models may rate-limit; catalog changes; Auto Free may route to providers that log prompts/use data for improvement, including NVIDIA trial endpoints. Never send secrets or private owner data. | Low |
| Gemini CLI + Gemini Code Assist Individual | Open-source CLI and free Google-account tier; official quota page currently lists up to 1,000 model requests/user/day | Strong second independent coding agent; can work in terminal, inspect/edit/test repository | Per-minute limits and availability apply; daily quota is not an unlimited token budget. Google account OAuth required. | Low |
| OpenCode CLI + free OpenCode models | Open-source MIT CLI; a rotating catalog of $0 models is available through OpenCode | Alternative coding agent and model diversity; local or remote host | Free roster is not permanent or guaranteed unlimited; some free offers are limited-time and provider privacy terms differ. Current docs say free models are specific to OpenCode clients. | Low |
| GitHub Actions public runners | Standard hosted runners are free and unlimited for public repositories | Disposable worker machines for scheduled/manual agent cycles, lint/test/review, artifact creation and bounded PR automation | Ephemeral VM/container; not an always-on server; inference still needs a legitimate free model route; workflow permissions must be tightly scoped. | Low–medium |
| Oracle Cloud Always Free VM | Up to 2 Ampere A1 OCPUs and 12 GB RAM (or micro VMs), plus eligible storage | Persistent Linux host for Kilo/Gemini/OpenCode, job orchestration and OpenHands | Signup normally requires phone + credit/debit card verification; capacity may be unavailable; no GPU; idle VMs may be reclaimed after a 7-day low-use window. | Medium (one-time account/VM setup) |
| OpenHands Agent Canvas | Open-source self-hosted agent UI/orchestrator | Browser-based control plane, multiple backends, project workspaces and automations | Does not provide unlimited free model inference; needs a host and model/ACP backend. Agent server can read/write files, execute shell and access network; harden before remote exposure. | Medium–high |

## Option 1 — Kilo CLI with Auto Free (recommended first)

Official pages:
- Product and install: https://kilo.ai/
- CLI install: https://kilo.ai/docs/code-with-ai/platforms/cli
- Free model routing: https://kilo.ai/docs/getting-started/using-kilo-for-free
- Authentication and remote device-code login: https://kilo.ai/docs/getting-started/setup-authentication
- Rate limits/costs: https://kilo.ai/docs/getting-started/rate-limits-and-costs
- Source: https://github.com/Kilo-Org/kilocode

Why it is attractive:
- The agent CLI is free/open source.
- Auto Free (`kilo-auto/free`) routes to currently available free models; no separate provider API key is required for that free tier.
- Kilo's current official free-model documentation does not promise a fixed request allowance; upstream models may rate-limit, and the available catalog changes.
- CLI authentication supports a device-code flow on SSH/headless hosts.

Setup on a Linux VM or workstation:

```bash
npm install -g @kilocode/cli
kilo --version
kilo account login --device
```

Open the verification URL on the phone, enter the displayed code and approve the Kilo account login. Then:

```bash
cd ~/Nous
kilo
```

In the agent TUI, select `kilo-auto/free` from `/models`. Confirm the primary model and the background/small model are both free. Never enable auto top-up, paid credits or cloud compute. Kilo Cloud Agent compute is billed separately and is not part of this free recommendation.

Privacy guard:
- Auto Free may route prompts to providers that log prompts/outputs and use them to improve services. NVIDIA trial endpoints explicitly warn against submitting personal or confidential data.
- Use it on public repository source and sanitized task briefs only. Exclude .env files, credentials, signing keys, private owner data, private issue contents and unredacted logs.
- Use a separate worktree/branch per task and require human review before integration.

## Option 2 — Google Antigravity CLI (free personal quota; use after reset if exhausted)

Official pages:
- Antigravity CLI install: https://antigravity.google/docs/getting-started/?app=antigravity&tab=cli
- Authentication: https://antigravity.google/docs/install/?tab=cli
- Plans and quotas: https://antigravity.google/docs/plans/
- CLI commands: https://antigravity.google/docs/cli/reference/
- Google announcement that Gemini CLI individual free OAuth ended June 18, 2026: https://developers.googleblog.com/an-important-update-transitioning-gemini-cli-to-antigravity-cli/

Google replaced the individual Gemini CLI OAuth path with Antigravity CLI. Personal Google accounts on the free plan receive a meaningful quota refreshed weekly; Google does not promise a fixed request count. The quota depends on available capacity and the work done by the agent. The user has already reached an Antigravity usage limit in a prior session, so this is a legitimate additional route after its quota resets—not the primary option for immediate work.

Install on Linux / Cloud Shell / Oracle VM:

```bash
curl -fsSL https://antigravity.google/cli/install.sh | bash
agy --version
agy login --no-browser
```

Open the printed authorization URL on the phone, sign in with a personal Google account, and paste the one-time code into the terminal. Then run `agy`, choose the free-plan model, and use `/usage` or `agy usage` to monitor quota. In `/config`, keep AI-credit overages OFF. Do not connect a Google Cloud billing project or enable purchased AI credits for this free-only project.

Important: Gemini CLI free individual Google-account OAuth requests stopped on June 18, 2026. The separate Gemini API-key free tier is still documented as up to 250 requests/user/day for Flash models only. The existing NOUS PR #312 uses this API-key route, not the retired individual OAuth route.

## Option 3 — OpenCode CLI with free OpenCode models

Official pages:
- OpenCode: https://opencode.ai/
- Install/docs: https://opencode.ai/docs
- Model selection and free models: https://opencode.ai/docs/models/
- Provider setup: https://opencode.ai/docs/providers/
- Open-source repository: https://github.com/anomalyco/opencode

Install on Linux:

```bash
curl -fsSL https://opencode.ai/v2/install | bash
opencode --version
opencode
```

Run `opencode auth login` or start `opencode` and use `/connect`; sign in to an OpenCode Console account. The OpenCode provider is absent while signed out. Then use `/models` and select a model explicitly marked free. Verify both input/output pricing and data terms before sending source context. The catalog changes, and some offers are limited-time. Do not assume a free model is unlimited or available in every region.

OpenCode can also use local Ollama/LM Studio/vLLM endpoints, so the same agent can later switch to a locally hosted model if a suitable machine becomes available.

## Option 4 — GitHub Actions public runners as disposable agent workers

Official pages:
- Public runner specifications: https://docs.github.com/en/actions/reference/runners/github-hosted-runners
- Billing: https://docs.github.com/en/actions/concepts/billing-and-usage
- Secure workflow permissions: https://docs.github.com/en/actions/security-for-github-actions/security-guides/automatic-token-authentication

GitHub currently documents standard hosted runners for public repositories as free and unlimited. Standard Ubuntu runners provide 4 vCPU and 16 GB RAM; the runner is a fresh disposable VM for a job. This is excellent for bounded agent jobs and Android CI, but it is not a persistent VPS. Private-repository quotas and paid usage rules differ.

Recommended NOUS pattern:
1. Use a manual `workflow_dispatch` trigger or a trusted, label-gated issue event.
2. Run one bounded task in an ephemeral worktree/branch.
3. Use a free inference route (Kilo Auto Free or Gemini CLI OAuth) only when the relevant credentials can be safely supplied as repository/environment secrets.
4. Set `permissions: contents: write, pull-requests: write` only for the job that must push a branch/open a PR; default every other job to read-only.
5. Never run untrusted fork code with write-capable secrets. Do not trigger privileged workflows from `pull_request_target` while checking out untrusted head code.
6. Agent can create a branch and draft PR, but cannot merge, publish releases, access signing secrets or change repository settings.
7. Use timeouts, concurrency groups, retry caps, path allowlists and artifact retention. Do not loop or poll endlessly.

The public runner is free compute; it does not make model inference free by itself. Model provider quotas still apply.

## Option 5 — Google Cloud Shell (easiest no-VPS host)

Official pages:
- Open Cloud Shell: https://shell.cloud.google.com/
- How it works: https://docs.cloud.google.com/shell/docs/how-cloud-shell-works
- Quotas and limits: https://docs.cloud.google.com/shell/docs/quotas-limits
- Start and use it: https://docs.cloud.google.com/shell/docs/using-cloud-shell

Cloud Shell is a free browser terminal for a Google Cloud account. It provides a temporary Debian-based VM, 5 GB of persistent home storage and a default weekly usage quota of 50 hours. The session VM is discarded after 40 minutes of inactivity and each session is capped at 12 hours. Non-interactive sessions are ended automatically after 40 minutes. It is therefore an excellent interactive development station, but not a 24/7 daemon.

Phone-friendly setup:
1. Open https://shell.cloud.google.com/ in the phone browser and sign in to the Google account.
2. Tap **Activate Cloud Shell**.
3. In the terminal, install Kilo:

```bash
npm install -g @kilocode/cli
kilo --version
kilo account login --device
```

4. Open the printed verification URL on the phone, enter the code, and complete the free Kilo account sign-in.
5. Clone the public NOUS repository and start the agent:

```bash
git clone https://github.com/rjmjr69/Nous.git
cd Nous
kilo
```

6. Use `/models`, type `free`, and select a model labeled free. Set the small/background model to free as well. Start with a single bounded research or documentation task; do not give the agent repository secrets or merge authority.

For Antigravity instead of Kilo, install `agy` with the official installer and use `agy login --no-browser`; its free quota is weekly and may already be exhausted. Cloud Shell itself is free, but the model provider's limits still apply.

Cloud Shell is the easiest setup because it avoids a new VPS account, credit card verification and local PC installation. It is not a persistent 24/7 host.

## Option 5 — Oracle Cloud Always Free VM for persistent execution

Official pages:
- Free Tier: https://www.oracle.com/cloud/free/
- Always Free resources and quotas: https://docs.oracle.com/en-us/iaas/Content/FreeTier/freetier_topic-Always_Free_Resources.htm
- Signup steps: https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/signingup_topic-Sign_Up_for_Free_Oracle_Cloud_Promotion.htm
- First VM tutorial: https://docs.oracle.com/en-us/iaas/Content/GSG/Tasks/launchinginstance.htm

Current Always Free allowance includes up to 2 Ampere A1 OCPUs and 12 GB RAM total, or up to two AMD micro VMs, subject to the current storage/home-region rules. The A1 allowance is a persistent compute resource, not a GPU. It is suitable for agent orchestration, CLI workers, Git operations and lightweight test preparation—not large local LLM inference or a full Android emulator farm.

Signup facts:
- Oracle says most signups require a mobile phone number and credit card; an eligible debit card may work.
- Oracle says the card is not charged unless the account is upgraded; a temporary verification hold may appear.
- Select the home region carefully; Always Free compute is provisioned in that region.
- Capacity can be temporarily unavailable.
- Oracle may reclaim an Always Free VM if, over a 7-day period, the 95th-percentile CPU utilization, network utilization and (for A1) memory utilization are all below 20%. Do not defeat this with artificial busy loops; use the machine for genuine scheduled/interactive work and maintain independent backups.
- Set cloud budget/alerts and never upgrade to Pay As You Go for this project without explicit owner approval.

Suggested provisioning:
- Ubuntu ARM64, VM.Standard.A1.Flex, 2 OCPUs / 12 GB RAM, default eligible boot volume.
- Restrict inbound traffic to SSH from trusted addresses; do not expose agent ports publicly.
- Create a non-root `nous-agent` user; enable unattended security updates; use SSH keys; disable password SSH; enable a host firewall.
- Keep credentials in root-owned or service-user-owned secret files with mode 600; never put tokens in repo files or shell history.
- Run Kilo/Gemini/OpenCode in isolated worktrees and keep GitHub write access scoped to a dedicated fine-grained credential or GitHub App.
- Back up worktrees only after commits; do not treat VM storage as the sole copy.

## Option 7 — OpenHands Cloud (hosted, browser-based coding agent)

Official pages:
- OpenHands Cloud: https://app.all-hands.dev/
- Getting started: https://docs.openhands.dev/openhands/usage/cloud/openhands-cloud
- Product overview: https://docs.openhands.dev/overview/introduction
- Pricing / free single-user plan: https://www.openhands.dev/pricing
- BYOK setup announcement: https://hub.openhands.dev/blog/bring-your-own-llm-is-now-available-to-all-openhands-cloud-users

OpenHands Cloud is the hosted version of the open-source OpenHands agent. It provides hosted sandboxes and GitHub/GitLab/Bitbucket integration, so no VPS or local IDE is required. The free single-user BYOK tier has limits on daily and parallel conversations. It does not include unlimited free model inference: bring a legitimate free API key or use paid OpenHands provider credits (not recommended for NOUS).

Phone-friendly setup:
1. Open https://app.all-hands.dev/ and choose **Log in with GitHub**.
2. Review the requested GitHub permissions and grant access only to the NOUS repository if the authorization screen offers repository selection.
3. In the OpenHands settings, choose **Language Model (LLM)** and configure a supported provider.
4. For a free model route, create a Gemini API key in Google AI Studio and confirm the project remains on the unpaid/free tier. Gemini API free-tier documentation currently lists up to 250 requests/user/day for Flash models only. Do not attach a billing account or enable paid usage.
5. Give OpenHands one task from the NOUS work queue with bounded file scope, a separate branch/PR, and no merge permission. Review every diff and run exact-head GitHub CI.

OpenHands Cloud is a strong low-effort browser option, but its conversation limits and the provider's API limits still apply. The agent can edit repository code, so keep GitHub permissions and secrets tightly scoped.

## Option 6 — OpenHands Agent Canvas as a self-hosted control surface

Official pages:
- OpenHands: https://github.com/OpenHands/OpenHands
- Agent Canvas overview: https://docs.openhands.dev/openhands/usage/agent-canvas/overview
- Setup: https://docs.openhands.dev/openhands/usage/agent-canvas/setup
- VM self-hosting/security: https://github.com/OpenHands/OpenHands/blob/main/docs/SELF_HOSTING.md

OpenHands is an open-source agent control plane with conversations, terminals, file access, backends and automations. It can run on a VM and connect to Docker/VM/cloud backends or ACP-compatible agents. It does not create free inference: connect it to a free model/provider or an agent backend such as a compatible CLI.

For the Oracle A1 VM, use the official self-hosting guide and follow its security section. Keep port 8000 bound to localhost and use an SSH tunnel or a properly authenticated private network. Do not expose the agent server directly to the public internet: an agent server can read/write files, run commands and access the network. Generate a strong session key, firewall all agent ports, and avoid placing production secrets on the host.

OpenHands is a good phase-two addition after one CLI worker has proven stable. It is not the first setup step because it adds another service to secure and maintain.

## Existing NOUS agent infrastructure already proposed in GitHub

The repository already contains several agent-related PRs. These are useful building blocks, but an open PR or profile file does not mean an agent is currently running.

| PR | Current verified state | What it provides | Remaining condition |
|---|---|---|---|
| [#311](https://github.com/rjmjr69/Nous/pull/311) | Open, non-draft, targets main; exact-head Android CI, Docs Hygiene, Agent Continuity and Recovery Snapshot checks passed at observed head `1768d96cf9ccc719701db491b5c4e771e618c7b1` | Read-only NOUS development manager and recovery snapshot automation | Independent review and merge still required; it is a monitor/triage manager, not a code-writing agent. |
| [#312](https://github.com/rjmjr69/Nous/pull/312) | Open draft, targets main; exact-head Android CI, Docs Hygiene and Agent Continuity passed at observed head `bd4b8753257fb914644617264e3f02c78c9b3d4b` | Bounded Gemini background engineering cycle with isolated read-only model job and separate trusted publisher job | Not enabled on main; requires `GEMINI_API_KEY` Actions secret (existence unverified), security review, and safe child integration. No successful autonomous worker cycle is currently verified. |
| [#313](https://github.com/rjmjr69/Nous/pull/313) | Open draft, child of #312; Docs Hygiene passed at observed head `9bc01556cd2586dabf539f3c4e333399f1efe1c5` | Adds publisher protection against symlink and non-regular file paths | Must be reviewed and integrated into #312 before enabling the worker. It is a security child, not an agent. |
| [#324](https://github.com/rjmjr69/Nous/pull/324) | Open draft, targets main; Docs Hygiene passed at observed head `5470550db7c9d39f2915b817b1a4aabed766be89` | Five reusable specialist profiles: Android, AI runtime, research, security and QA | Profiles are role instructions, not running agents or inference capacity. Root `AGENTS.md` in PR #326 explicitly makes every profile inherit the master directive, Sections 18 and 20. |
| [#326](https://github.com/rjmjr69/Nous/pull/326) | Open governance PR targeting main; exact-head validation in progress | Canonical master directive, shared policy, work queue and free-agent research | Must pass exact-head gates and independent review before merge. |

### Existing Gemini worker safety note

PR #312's architecture is promising: Gemini receives a read-only GitHub token in a separate job; a trusted publisher job receives scoped write permissions only after checking the proposed patch, exact base SHA and path allowlist. However, the publisher path needs the symlink/non-regular-file hardening from #313. The worker uses a Gemini API key rather than the retired individual Google-account OAuth path, so a free-only setup requires the Google AI Studio unpaid/free-tier key (currently documented at up to 250 requests/user/day for Flash models only) and a Google project with billing disabled. Never add a secret until the owner confirms the free-tier/billing state; do not assume the secret exists. The workflow is not live on main and no autonomous Gemini cycle should be claimed until an actual worker run produces a commit/PR.

PR #324's five specialist profiles can help organize tasks once they are available to the chosen agent runtime. They do not provide model access, compute, or independent execution by themselves.

## What not to mistake for unlimited compute

- Google Colab Free offers no-cost notebook compute, sometimes GPU/TPU, but resources are not guaranteed or unlimited and sessions can be interrupted. Use it for experiments, not persistent autonomous workers. https://research.google.com/colaboratory/faq.html
- Hugging Face ZeroGPU gives free users a small daily shared-GPU allowance (currently documented as 5 minutes/day) and up to two hosted ZeroGPU Spaces for eligible free accounts. Useful for model demos/experiments, not continuous coding agents. https://huggingface.co/docs/hub/spaces-zerogpu
- Hugging Face static Spaces are free, but compute-backed Gradio/Docker Spaces generally require a paid plan unless a ZeroGPU/community grant applies. https://huggingface.co/docs/hub/spaces-overview
- Kilo Cloud Agent compute is billed per second; do not use it for the free plan. https://kilo.ai/docs/code-with-ai/platforms/cloud-agent

## Recommended NOUS deployment sequence

### Phase 1 — no new VPS account required
1. Enable a dedicated Kilo Auto Free CLI worker on a host that already exists (or use a trusted GitHub Actions public runner for a short pilot).
2. Authenticate using device code; select `kilo-auto/free`; verify no paid balance/auto-recharge is enabled.
3. Give it one isolated task from `docs/engineering-work-queue.json`, with a separate branch/worktree and strict acceptance criteria.
4. Require an agent-authored commit/PR and exact-head Full/Lite CI. No merge rights.

### Phase 2 — persistent free host
1. Owner creates Oracle Cloud Free Tier account and provisions an Always Free A1 VM.
2. Install Git, Node, Kilo CLI and/or Gemini CLI; authenticate through device flow.
3. Use a restricted GitHub credential. Prefer a GitHub App or fine-grained PAT scoped only to this repository with Contents read/write, Pull Requests read/write, Issues read and Actions read. Do not grant Administration, Secrets, Workflows or branch-protection permissions.
4. Run one agent at a time initially. Increase concurrency only after isolation, no-collision and exact-head validation are proven.
5. Monitor Oracle idle policy and preserve independent backups.

### Phase 3 — multi-agent control plane
1. Add OpenHands Agent Canvas only if browser-based management and automation materially improve the workflow.
2. Add separate agent profiles for Kilo, Gemini CLI and OpenCode; assign each one bounded workstreams.
3. Keep the work queue canonical in GitHub; agent sessions are disposable workers, not the source of truth.
4. Use GitHub Actions for repeatable tests and validation, not as an unbounded autonomous loop.

## Minimal owner actions

The lowest-effort useful start is Kilo CLI sign-in via device code, followed by one bounded PR assignment. A persistent 24/7 host requires the owner to create the Oracle account and VM once; this cannot safely be done on the owner's behalf because account verification, billing safeguards and SSH identity belong to the owner. No API keys or passwords should be pasted into ChatGPT.

## Decision

Proceed with Kilo Auto Free as the first new coding agent, Gemini CLI as a second independent free-model coder, and GitHub Actions public runners for disposable tasks. Add Oracle A1 only after the first agent pilot demonstrates value. Add OpenHands later as the management UI. There is no honest basis to promise unlimited free model inference; this stack maximizes legitimate free capacity while preserving cost and security boundaries.
