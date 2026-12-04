# Research Report — Secure Mobile Agents, Scoped Authority and Efficient Execution

**Date:** 2026-12-04  
**Project:** NOUS Universal Assistant  
**Purpose:** Translate current mobile-agent and agent-security research into implementation priorities for the Android runtime, task system, add-on/workflow model and device-control layer.

## Executive findings

Recent papers converge on a practical architecture: the model should propose an action, but a trusted host-side component must decide whether the exact action may execute. The authorization unit must include more than a tool name. It should bind the user request, principal/session, target resource or app, arguments, data provenance, workflow state, cost/budget and one-shot approval. Enforcement must happen immediately before the side effect, not merely when a prompt is received or an add-on is installed.

For NOUS, five especially relevant directions emerge:

1. **Action-bound mobile guardrails (MATE):** treat each pending Android UI action as a structured record bound to the current app and screen context; approve, block or request human confirmation before dispatch.
2. **Short-lived, attenuated capabilities (AgentCap):** issue request-scoped authority and validate it at the tool boundary; child workflows can only reduce action/resource scope, budget, lifetime and delegation depth.
3. **Task-scoped permission minimization (MiniScope):** derive the minimum permissions needed for a task from documented API scopes and a planned workflow, instead of granting broad standing access.
4. **Provenance-aware effect verification (PACE):** preserve the lineage of untrusted inputs and verify concrete effects and arguments at execution time. Its strongest guarantees depend on explicit and demanding assumptions; do not treat the prototype's benchmark results as a universal proof.
5. **Verified route reuse (MATE):** for repetitive, low-risk device workflows, reuse a verified route and confirm the resulting screen. If app state or verification differs, fall back to normal planning rather than blindly replaying taps.

These ideas are complementary. They should not be copied as a single large framework or a new dependency. NOUS already has pieces of the design in Builds 203–228: owner/guest/session checks, trusted tool runtime, bounded tool loop, provenance envelope, durable jobs, encrypted checkpoints and encrypted research storage. The next work should integrate these controls at the common action boundary and add adversarial regression tests.

## 1. MATE — Mobile Agent Trustworthy Execution for Safe and Efficient Mobile Control

**Source:** Minsuk Jang, Hee-Seon Kim, Hui-Cheol Yu and Changick Kim, KAIST, arXiv:2611.25526v1, 19 November 2026.  
**Status:** arXiv preprint; not treated here as peer-reviewed.  
**Full text:** https://arxiv.org/html/2611.25526

### What it proposes

MATE treats a pending UI action—not an unconstrained natural-language instruction—as the unit of enforcement. Its structured action record combines the instruction, target application, current UI/screen context, primitive (tap, swipe, text entry, etc.) and action arguments. A runtime guardrail (RG) makes an allow/block/user-approval decision before the action reaches the device.

Its Predefined Task Routing (PTR) component stores routes built during setup-time exploration of installed apps. Routes are keyed by application and instruction, use a closed action vocabulary, and are verified before use. A route hit is not treated as inherently safe: the resulting screen is checked against the intended route affordance and user goal. On a miss or verification failure, execution falls back to the step-wise vision/model policy.

The paper explicitly identifies the mobile constraints that matter to NOUS: the phone concentrates private information and financial applications; the foreground screen is shared with the owner; and repeated multimodal calls cost latency, battery and money.

### Reported results

- MobileSafetyBench: reported high-risk blocking increased from 29.7% for the baseline to 97.0% with MATE under GPT-4o.
- AndroidWorld: reported up to 6× fewer LLM calls and 95.7% success for recurring-use tasks.
- PTR stores 33 canonical actions across six task categories under its five-screen-per-app exploration budget.

These are results under the paper's benchmark and model setup, not guarantees for arbitrary Android applications or NOUS devices.

### Important implementation details

- RG uses both semantic checks and deterministic structure: exact package allowlists, screen-coordinate bounds, action-schema validity and risk-specific intent checks.
- Sensitive but confirmable actions can be routed to owner approval; prohibited or clearly unsafe actions are blocked.
- PTR routes are created before benchmark evaluation, then frozen; this avoids learning from evaluation trajectories.
- Verification failure causes fallback, not blind continuation.
- The action context matters: a coordinate or text field has no stable meaning independent of target app and current screen.

### Limitations and caution

MATE's guardrail includes model-based semantic checks, so NOUS must not make that model the sole authorization authority. The deterministic host policy remains the security boundary. The route vocabulary is intentionally closed; unsupported actions fall back to the agent policy. The paper's benchmark coverage does not establish safety across arbitrary third-party apps, dynamic UI changes, accessibility overlays, device OEM variations or rooted devices. Route reuse must never bypass current owner/session checks or action-specific approval.

### NOUS translation

- Add a future DeviceActionIntent envelope with app package, UI snapshot/version, action primitive, target identifier, arguments, originating task, provenance and risk class.
- Run it through the same host-owned authorization gate used by OpenRouter tool calls and add-ons.
- Require fresh UI evidence and post-action verification for any route reuse.
- Permit route reuse only for reversible, low-risk actions until device tests justify broader scope.
- Never store reusable routes that contain passwords, OTPs, payment details or owner-authenticated secrets.
- Measure model-call count, latency, battery impact, failure rate and route-verification failures on actual devices.

## 2. AgentCap — Capability-Based Runtime Authorization for Secure LLM Agent Execution

**Source:** Aravinda Kashyap Kabbinamakki Suresh and Peng Gao, arXiv:2611.00729, updated 3 November 2026.  
**Status:** arXiv preprint; not treated here as peer-reviewed.  
**Full text:** https://arxiv.org/html/2611.00729

### What it proposes

AgentCap separates action selection from action authorization. The model proposes a tool call, but a policy engine issues a signed, short-lived capability only after checking the agent, session, intent, tool catalog, argument provenance, workflow prerequisites, trust state and forbidden combinations. An authorization gateway validates the capability immediately before forwarding the invocation to the MCP server.

Its capability token binds:
- agent and session identity;
- permitted action and resource;
- declared intent and argument provenance;
- issuance and expiry;
- call budget and prerequisites;
- deny-combination groups; and
- an audit-record reference.

Delegation is explicit and parent-to-child. A child capability preserves the parent's action and resource while budget, lifetime and delegation depth can only shrink. Messages between agents do not convey authority by themselves.

AgentCap also performs deployment-time analysis of the policy surface to find over-permissive combinations and workflows that cannot obtain the permissions they need.

### Reported results

The evaluation uses the complete AgentDojo suite (97 benign tasks and 949 attacked instances) and 1,054 attacked InjecAgent instances. The paper reports lower attack success in every evaluated model/benchmark setting, with zero attack success for GPT-5.4 on both benchmarks. Controlled scenarios report that all attempted unauthorized executions were blocked while all legitimate operations exercised were preserved.

Reported median enforcement timings over 10,000 iterations: capability issuance 66.9 microseconds, verification 79.9 microseconds, three-level delegation 151.4 microseconds. These are the paper's test environment results, not a measurement on NOUS/Android.

### Limitations and caution

The authors explicitly trust the policy engine, wrapper, gateway, cryptographic keys and transport. The model is not trusted. Policy, provenance labels and outcome labels are security-critical deployment inputs; an over-permissive policy or incorrect trusted-source classification can still authorize a bad action. The benchmark reports point estimates from single runs, without variance. The guarantee only covers calls that are forced through the mediated interface; an alternate execution path would invalidate the boundary.

### NOUS translation

- Build one CapabilityDecisionPoint in the host app, not separate ad hoc approval checks in each feature.
- Capabilities must be opaque, scoped, short-lived, single-use for side effects and bound to an exact action hash.
- Store the authenticated principal and session in host-owned state; never accept an identity asserted by the model, workflow or add-on.
- Make delegation attenuating only. A nested job cannot gain new tools, resources, cost ceiling, time-to-live or owner authority.
- Add a policy-surface analyzer that detects dangerous combinations such as private-data read + external share/upload.
- Keep owner approval separate from capability issuance. A model cannot mint an owner approval by generating a valid manifest or token.

## 3. MiniScope — A Least-Privilege Framework for Authorizing Tool Calling Agents

**Source:** Jinhao Zhu et al., arXiv:2512.11147.  
**Status:** arXiv preprint; verify current publication status before citing as peer-reviewed.  
**Full text:** https://arxiv.org/html/2512.11147

### What it proposes

MiniScope derives task-specific permissions from a workflow plan and a mapping of API methods to their accepted scopes. It constructs permission hierarchies and solves for the smallest scope set that covers the requested calls. Existing permissions can be retained as fixed constraints while the solver finds only the additional scopes required. The agent begins with no service permissions; additional scopes require user approval. A proxy intercepts tool calls and checks them against a session token before substituting the actual service credentials.

The paper's core insight is that permission prompts need not be either broad permanent grants or one confirmation per tool call. A task-level plan can be translated into a bounded set of scopes.

### Reported results

- The abstract reports 43.4%–89.4% fewer simulated permission confirmations for cautious and typical personas relative to per-method prompting, while mitigating the evaluated privilege-escalation attacks.
- The paper reports 1%–6% runtime overhead for its solver/checker, with no additional operational service cost because it can run locally.
- Its connector audit finds scope overreach in several examined ChatGPT and Claude integrations. Examples include Gmail, Google Calendar, Google Storage, Notion and Dropbox. The authors' scope counts are their own mapping and audit method; they are not a definitive audit of the current ChatGPT connector implementation.
- The user-effort study simulates three months of interactions and four user-approval strategies. It is not a longitudinal study of real NOUS users.

### Limitations and caution

The method depends on accurate API-method-to-scope mappings. The paper notes that mappings are derived from public service documentation and may need provider verification. Permission hierarchy and user-effort results are based partly on simulated workloads and behavior. The system's credential proxy and permission model do not by themselves solve provenance or prompt injection at the content layer.

### NOUS translation

- Generate permissions from the exact workflow's required API methods, not from a generic Gmail access or Dropbox access label.
- Separate read, create, modify, delete, share, export and external-send permissions.
- Ask for only the incremental permissions missing from the current task scope.
- Make grants task-scoped and expire them at task completion or timeout.
- Keep a human-readable preview of the exact data classes and destinations before approving cross-app transfer.
- Revalidate scopes when provider API versions or permission mappings change.

## 4. PACE — Provenance-Aware Capability Enforcement for Tool-Using LLM Agents

**Source:** Fengpeng Li et al., arXiv:2610.01349, updated 2 October 2026.  
**Status:** arXiv preprint; not treated here as peer-reviewed.  
**Full text:** https://arxiv.org/html/2610.01349

### What it proposes

PACE tracks data and action provenance through an append-only episode graph. Before a tool call executes, it freezes the proposal, derives the influence paths from untrusted inputs, checks declared effects against request-derived capabilities, and installs a deterministic action at the execution boundary. The paper separates its certified configuration (PACE-c) from the configuration actually used for evaluation (PACE-p).

### Reported results

Across eight benchmark families, the paper reports lower attack success and at most a three-point loss in native utility compared with the undefended agent. Its reduced-scale adaptive search reports zero successful out-of-authority targets among 30 targets within the stated episode budget. Ablation results attribute most security improvement to effect verification, while boundary adaptation reduces indiscriminate refusal.

### Critical limitations

Do not quote the paper's formal guarantee without its premises. The runtime theorem depends on H1–H5, including complete mediation of relevant effects, complete provenance labels, sound effect labels, valid adapter severance contracts and a fresh action-bound decision at dispatch. Distributed deployment adds assumptions A1–A9. The paper itself says the evaluated PACE-p can restore some calls blocked by the path check and can dispatch declared repairs without final-call recertification; the strongest certified guarantee applies to PACE-c under its assumptions. Unrepresented channels, hidden secondary effects, incomplete schemas, unsound effect registries or missing hooks can invalidate the conclusion.

### NOUS translation

- Extend the Build227 provenance envelope from action metadata to data lineage: where each sensitive argument originated, which retrieved source influenced it and whether the value was owner-provided or untrusted.
- Freeze the final action arguments before approval and hash the exact dispatch payload.
- Re-check that the payload hash, target, destination and policy epoch are unchanged immediately before execution.
- Use a host-owned effect registry for tools: classify read, write, delete, share, upload, send, purchase, settings change and device-control effects.
- Make the CI suite test within-tool argument substitution, not only tool-name allowlisting.
- Do not claim a PACE-style proof unless every required mediation hook and semantic labeling assumption is demonstrated in the actual app.

## 5. Related research leads — Conflux, ToolFence and system-level authorization

Scite's citation-aware literature search surfaced additional 2026 preprints that deserve follow-up:
- **Conflux: Preventing Privilege Escalation with Principal Contexts and System-Level Evaluation** (arXiv:2611.08768). It frames authorization as an intersection of permissions for all principals influencing an action and explicitly warns that value provenance alone may not cover control influence such as tool, branch, recipient or plan-step selection.
- **ToolFence: Fine-Grained Authorization for Secure Tool-Using LLM Agents** (arXiv:2609.37196). It uses task-scoped capabilities and an argument-aware monitor to catch within-tool hijacking, such as changing a recipient or destination while keeping the same tool.
- **Separation of Duties for Privileged LLM Agents** (arXiv:2609.38224). It evaluates a planner/policy-gate/executor/auditor separation with exact-byte, one-shot approvals; its own benchmark and implementation limitations must be read before adopting numerical claims.
- **When the Agent Becomes the Kernel** (arXiv:2609.23700). It systematizes the security implications of agents becoming privileged principals in an AI-native operating environment.

These are research leads, not adopted implementations. They should be read in full and cross-checked against code and benchmark artifacts before design decisions rely on them.

## 6. Combined architecture recommended for NOUS

The research supports a layered control path:

1. **Task intake:** resolve the authenticated principal, task purpose, requested outcome and allowed data boundaries.
2. **Plan compilation:** produce a typed workflow graph and derive the minimum permissions needed for each service/device action.
3. **Provenance tracking:** label user-provided, trusted app state, retrieved/untrusted, model-generated and tool-returned data separately.
4. **Action envelope:** freeze the concrete operation, target app/resource, arguments, destination, expected effect, cost and current UI/resource version.
5. **Policy decision:** deterministic host-owned checks for capability, owner/guest state, task prerequisites, trust, risk, budget, provenance and forbidden combinations.
6. **Owner approval:** where required, trusted NOUS UI displays the exact operation and consequence. Approval is short-lived, single-use and bound to the frozen action hash. The model and add-on cannot create or consume it.
7. **Execution gateway:** the final side effect is dispatched only after the gateway rechecks the action hash, principal/session, policy epoch, token freshness and resource/UI version.
8. **Postcondition verification:** verify the actual resulting state; route mismatch or unexpected result stops the workflow and requires replanning or owner review.
9. **Audit and recovery:** append decision and outcome records; ensure retries are idempotent and cannot replay approvals or expand capability.

## 7. Build mapping and next engineering tasks

| Workstream | Research implication | Proposed next action |
|---|---|---|
| Build227 provenance | PACE / Conflux | Extend provenance from action identity to argument/data lineage and control influence; add recipient/destination substitution tests |
| Build223–225 task/job runtime | AgentCap | Bind every job to an authenticated principal, scoped capability set, action hash, budget, expiry and revocation state |
| Build226 OpenRouter routing | AgentCap / MiniScope | Keep provider routing separate from action authority; require explicit tool permissions and argument validation for model-selected tools |
| Build228 Research Workspace | PACE | Preserve source provenance and review state; encrypted storage does not make retrieved content trusted |
| Future Add-on Studio | AgentCap / MiniScope | Declarative manifests, minimal scopes, static policy-surface analysis, sandboxed test, host-controlled install/approval |
| Future Android device control | MATE | Structured action records, exact package/screen context, pre-execution policy, verified route reuse and postcondition checks |
| Backup/restore | All | Persist data and encrypted artifacts, never reusable approvals or session capabilities |

## 8. Research quality and reproducibility notes

- The four principal papers above were read beyond their abstracts using indexed full-text passages. The report records their reported methods and caveats, not an independent reproduction.
- The papers are preprints in the arXiv records checked for this report; peer-review/publication status must be rechecked before release or external marketing.
- Scite's citation-aware search surfaced related papers and contextual citation snippets; those snippets are discovery evidence, not independent validation of the cited claim.
- MATE's headline numbers, AgentCap's benchmark point estimates, MiniScope's simulated user-effort results and PACE's formal claims have different denominators and assumptions. They must not be compared as if they were one benchmark.
- No implementation from these papers is copied wholesale. Each design is translated into small NOUS-specific invariants and regression tests.

## References

1. Jang et al., *MATE: Mobile Agent Trustworthy Execution for Safe and Efficient Mobile Control*, arXiv:2611.25526v1 (2026). https://arxiv.org/html/2611.25526
2. Suresh and Gao, *AgentCap: Capability-Based Runtime Authorization for Secure LLM Agent Execution*, arXiv:2611.00729 (2026). https://arxiv.org/html/2611.00729
3. Zhu et al., *MiniScope: A Least Privilege Framework for Authorizing Tool Calling Agents*, arXiv:2512.11147. https://arxiv.org/html/2512.11147
4. Li et al., *PACE: Provenance-Aware Capability Enforcement for Tool-Using LLM Agents*, arXiv:2610.01349 (2026). https://arxiv.org/html/2610.01349
5. Buckley and Schroeder de Witt, *Conflux: Preventing Privilege Escalation with Principal Contexts and System-Level Evaluation*, arXiv:2611.08768 (2026). https://arxiv.org/abs/2611.08768
6. Li et al., *ToolFence: Fine-Grained Authorization for Secure Tool-Using LLM Agents*, arXiv:2609.37196 (2026). https://arxiv.org/abs/2609.37196
7. Jing, *Separation of Duties for Privileged LLM Agents: A Governed Execution Architecture with Measured Security-Utility Trade-offs*, arXiv:2609.38224 (2026). https://arxiv.org/abs/2609.38224
8. Zhang et al., *When the Agent Becomes the Kernel: A Systematization of Security on the Path to AI-Native Operating Systems*, arXiv:2609.23700 (2026). https://arxiv.org/abs/2609.23700
