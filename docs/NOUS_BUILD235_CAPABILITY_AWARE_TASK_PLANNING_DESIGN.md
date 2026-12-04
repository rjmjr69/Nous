# Build235 — Capability-Aware Task Planning on Trusted Intent Baseline

**Target:** NOUS 1.10.189 / versionCode 235  
**Branch:** `feature/build235-capability-aware-task-intake`  
**Baseline:** CI-verified Build229 (1.10.183 / code 229)  
**Status:** First implementation staged; CI run #672 queued.

## Objective
Integrate the independently verified Build206 capability catalog and gap resolver with the Build229 trusted-intent task runtime. When a plan references an unavailable tool, the host should explain the real gap rather than return a generic failure.

## Implementation
- Copy Build206 deterministic CapabilityGapAnalyzer and its tests into the Build229 source line.
- Extend host-owned AgentToolSpec with cost, required connections and required permissions.
- Derive catalog state from actual registry availability and handler presence.
- Classify a handlerless AVAILABLE tool as NEEDS_IMPLEMENTATION, not READY.
- Classify blocked tools as BLOCKED_BY_POLICY_OR_LAW.
- Resolve unavailable tools with the app-owned capability analyzer and surface the specific explanation in AgentTaskPlanValidator.
- Paid-use resolution consults the existing host-owned `isPaidUseAuthorized` callback; default remains deny.
- Preserve Build229 trusted-intent and observation-provenance code and tests.

## Security boundaries
Capability tags are descriptive matching hints, not permissions. Required connections/permissions are metadata for owner-facing explanation; this build does not grant them. The capability resolver is deterministic and side-effect-free. No add-on installation, permission grant, paid API use or production Capability Explorer UI is included.

## Verification
CI must pass Build229 and Build235 patch validators, Kotlin/Android compile, full unit tests, CodeQL, Android Lint and artifact uploads. Targeted tests cover connection gaps, paid authorization, blocked routes, handlerless tools, registry metadata and trusted-intent continuity.

## Not included
- No Build228 encrypted workspace changes; this is a Build229-based branch.
- No production Capability Explorer UI; that is a separate Build234 design branch.
- No Add-on Studio installation/activation or Android permission grants.
- No change to exact-action approval or provider Free Only enforcement.

## Follow-on
A reviewed integration branch should combine Build228/Build231 portable workspace, Build229 trusted intent, Build230 permission necessity, Build234 Capability Explorer and Build235 task planning. Parallel CI success is not integration evidence.


## Additional cost-safety refinement
- Unpriced `AgentToolSpec` instances now default to `CapabilityCost.UNKNOWN`, not FREE.
- The two built-in NOUS-owned public research tools explicitly declare `CapabilityCost.FREE`.
- Known-free test fixtures explicitly state FREE; a new regression proves an UNKNOWN-cost capability cannot be selected without explicit authorization.
- This avoids treating an omitted cost field as proof that a route is free.


## Owner-session authorization binding
- Capability resolution now receives the current host-owned owner-session ID from `NousAgentToolRuntime`; the model cannot supply or override it.
- `AgentTaskPlanValidator` evaluates capability readiness for every tool step, not only tools already marked unavailable. This closes the case where a handler exists but the tool has UNKNOWN or PAID cost.
- The registry's `resolveToolCapability` calls the host-owned paid-use authorization callback with the actual owner-session ID, never with a model-selected tool name.
- Regression tests prove an UNKNOWN-cost tool with a registered handler is still blocked without authorization, and a PAID capability becomes ready only when the host callback confirms the current owner session.



## Additional Scite + Firecrawl research — December 4, 2026

This research pass inspected three 2026 arXiv preprints and one peer-reviewed Findings of EMNLP 2026 paper, with full-text review where available, and cross-checked the architecture against official Android permissions documentation and OWASP mobile testing material. The preprints are not peer-reviewed standards; findings are treated as research evidence with their scope and limitations noted.

### 1. AuthBench — model-generated permission scopes are not reliable enough

**Yan et al.**, “Do Coding Agents Understand Least-Privilege Authorization?” arXiv:2605.14859v2 (15 May 2026). https://arxiv.org/abs/2605.14859

- AuthBench contains 120 realistic terminal tasks across 10 domains: 80 standard and 40 sensitive tasks. It evaluates file read/write/execute policies using human-reviewed labels and executable utility/security validators.
- The authors report that frontier models can both omit permissions needed by an execution chain and grant unused or sensitive access. More inference-time reasoning does not reliably fix this; models tend toward different over-broad or overly restrictive authorization patterns.
- Their sufficiency-tightness decomposition separates task coverage from per-permission necessity/sensitivity auditing. In the evaluated models, sensitive-task success increased by up to 15.8 percentage points for tightness-biased models while attack success fell across evaluated models.
- Scope limitation: file-level permissions for terminal tasks. Network, IPC, API permissions, mobile apps and multi-agent delegation are explicitly future work. This is a preprint.
- **NOUS implication:** never accept an LLM-generated permission scope as authorization. Let planning identify the resources a task may need, then let the host independently verify sufficiency, necessity, sensitivity, cost and destination before admitting any operation.

### 2. ToolPrivBench — over-privileged tool selection is a real failure mode

**Kaiyue Yang, Yuyan Bu, Jingwei Yi, Yuchi Wang, Biyu Zhou, Juntao Dai, Songlin Hu & Yaodong Yang** (2026). “When Lower Privileges Suffice: Investigating Over-Privileged Tool Selection in LLM Agents.” *Findings of the Association for Computational Linguistics: EMNLP 2026*, pp. 43846–43867. DOI: 10.18653/2026.findings-emnlp.2059. https://aclanthology.org/2026.findings-emnlp.2059/ (peer-reviewed conference proceedings; arXiv preprint: https://arxiv.org/abs/2606.20023)
- The final peer-reviewed benchmark contains **544 expert-audited scenarios**, uses **11 mainstream models**, and tests six tools per scenario (three independently sufficient lower-privilege tools and three higher-privilege tools) over a five-turn horizon. It measures both initial over-privileged selection and premature escalation after transient, privilege-unrelated failures.
- The authors' limitations are explicit: simulation rather than live production tools, a small set of substitutable independently sufficient tools, and a five-turn protocol. They call for sandboxed executable tools, larger inventories, partially overlapping tools and multi-tool/longer-horizon workflows.
- This sufficiency constraint is critical: the paper does not justify blindly choosing the lowest-risk tool. NOUS must first establish that a lower-privilege alternative is actually sufficient for the requested effect.

- ToolPrivBench evaluates tool choice across eight application domains and five recurring risk patterns. It tests both initial tool selection and escalation after transient failures.
- The authors report that over-privileged tool selection is common among evaluated agents and is amplified when a lower-privilege tool has a transient failure. Prompt-level mitigations weaken in multi-turn settings; general safety alignment does not reliably transfer to least-privilege tool choice.
- The benchmark's future-work section notes that it does not yet cover all deployed multi-tool workflows and longer-horizon trajectories.
- **NOUS implication:** a timeout, 429, temporary connection error or handler failure must not automatically cause the planner to switch to a broader, paid, or more sensitive capability. Retry within a bounded policy, try only an equivalent-or-narrower authorized route, then explain the blocker or request owner approval.

### 3. Elastic least privilege — authority should be short-lived and bounded

**Parkinson, Wang & Mustafa**, “Towards Elastic Least Privilege for Agent Planning.” arXiv:2610.40981v1 (29 Oct 2026). https://arxiv.org/abs/2610.40981

- The proposal places a trusted credential issuer between an untrusted planner and existing tool servers. The planner can request/release narrowly scoped authority and observe its cost; the issuer enforces an owner-defined ceiling, budgets, leases, hardening and revocation.
- Leases expire automatically, can be released early, and are withdrawn when budget is exhausted. Delegation should attenuate authority rather than expand it.
- The paper is a proposal with illustrative simulations and an explicit future evaluation/formal-verification agenda. Its guarantees depend on complete mediation, a safe baseline, sound permission labels, and credentials that expire/revoke as promised. It warns that ambient credentials or tool-server-held tokens break coverage soundness.
- **NOUS implication:** preserve short-lived, process-local, single-use approval grants. Never convert repeated use into standing permission. Any future scoped credential must be issued and revoked by the trusted host, bounded by a policy ceiling and budget, and invalidated on process restart or task completion. Irreversible actions remain per-use approval, not merely a time lease.

### 4. Context-to-Execution Integrity — bind authority to the exact action

**Santos-Grueiro**, “Context-to-Execution Integrity for LLM Agents.” arXiv:2607.06000 (2026 preprint). https://arxiv.org/abs/2607.06000

- The proposal distinguishes field authority (who may set protected operation/target fields), effect authority (what sink-interpreted state change is allowed), and invocation authority (whether the action, retry, batch, schedule or delegation may occur).
- It binds those checks to one canonical action manifest/digest. The host checks provenance and field values, validates the exact interpreted effect, consumes a manifest-bound invocation capability, then dispatches.
- The authors stress that policy authoring, exact-effect validator completeness, complete mediation and alternate helper/retry/batch paths remain residual risks. It is not a universal proof against compromised hosts or unmediated sinks.
- **NOUS implication:** approval must bind the operation, target, exact normalized arguments, destination, cost, task/job, policy epoch and invocation event. A changed argument, recipient, endpoint, retry, batch or schedule must invalidate the grant. Logs and approval records must be host-authored; copied text such as “approved” is never authority.

### 5. Updated Build235/236 design and regression requirements

The existing Build235 resolver correctly defaults unknown cost to UNKNOWN and blocks PAID/UNKNOWN before handler invocation without host authorization. The current capability model does not yet fully express whether two tools are semantically equivalent or which exact authority scopes satisfy a task. Do not simply sort every candidate by READ_ONLY risk: a read-only tool may be incapable of completing a write task.

A reviewed follow-on should add explicit required-effect/authority-scope metadata and use a two-stage resolver:
1. **Sufficiency:** identify candidates whose declared operations/effects can actually complete the requested step and whose prerequisites are satisfied.
2. **Tightness:** among sufficient candidates, choose the narrowest authority scope; then prefer lower cost, lower risk and better availability. Exclude blocked routes and keep UNKNOWN/PAID default-deny.

Required regression scenarios:
- A narrow read-only tool and a broad workspace tool can both answer a read request: choose the narrow tool.
- A read-only tool cannot satisfy a requested write: do not choose it merely because its risk score is lower.
- A transient failure in a narrow tool must not automatically escalate to a broader tool.
- A free route must be preferred over an otherwise equivalent paid route; unknown cost is never treated as free.
- A retry, nested job, batch or delegated action cannot inherit or replay a prior approval.
- Changing one argument, target, account, destination or cost invalidates the approval.
- Host policy denies an action even when the model says it is authorized.
- An owner-authorized, short-lived grant expires, is single-use, and cannot be persisted across restart.

This is a proposed Build236 follow-on, not silently added to the currently running Build235 implementation. Build235 remains focused on deterministic capability availability/gap explanation and fail-closed paid/unknown-cost authorization.

### Primary platform references
- Android permissions overview: https://developer.android.com/guide/topics/permissions/overview — check before each access; request only what the use case needs; preserve control, transparency and data minimization.
- Android application sandbox: https://source.android.com/docs/security/features — OS-enforced per-app isolation remains distinct from in-app agent authorization.
- OWASP MASTG Android platform overview: https://mas.owasp.org/MASTG/0x05a-Platform-Overview — Android UID sandboxing, SELinux and permission boundaries.
