# NOUS Add-on, Workflow and Agent Security Model

## Core question

Could an AI create an add-on, workflow or scheduled job that impersonates the owner, approves its own actions or bypasses security?

**Yes, if the application gives generated extensions authority over the authorization system.** Prompts, policy text, signatures, code review checklists and model self-restraint are not sufficient barriers. NOUS must make self-approval structurally impossible within its supported extension model.

## Threat model

Treat the model, generated source, downloaded packages, add-on manifests, tool descriptions, retrieved documents, workflow definitions, job payloads and third-party tool outputs as untrusted. Assume an attacker can influence model output through direct/indirect prompt injection, poisoned documentation, compromised dependencies, malicious add-ons or malicious nested workflows.

The protected assets are owner identity/session, private memory and research, provider credentials, external integrations, local files, device capabilities, paid-service budget, irreversible actions and the integrity of the authorization policy.

## Why the concern is real

OWASP identifies excessive agency, tool misuse, identity/privilege abuse and unexpected code execution as major agentic-system risks. It specifically describes prompt injection and unsafe delegation leading to tool misuse and privilege escalation. NIST SP 800-53 AC-5 and AC-6 establish separation of duties and least privilege. Android's application sandbox gives each app a separate Linux UID; Keystore keys are normally restricted to the app identity that created them. Google Zanzibar demonstrates the value of centralized, consistent authorization decisions. These are architecture patterns, not magic guarantees: NOUS must implement them correctly.

## Security architecture

### 1. A host-owned reference monitor

Create one small authorization module in the trusted host application. Every protected operation must call it immediately before dispatch. No alternate execution route may bypass it.

The model and add-on may submit an intent such as:
- proposed capability
- operation
- target/resource
- exact parameters
- destination
- expected cost/side effect
- idempotency classification

The host independently resolves the capability, validates the schema and target, checks policy and owner state, decides whether approval is required, and then dispatches. A model-produced boolean such as `approved=true` is meaningless.

### 2. No owner role in the extension API

Do not define an `OWNER`, `SUPERUSER`, `ADMIN` or `APPROVER` capability that an extension can request or receive. The owner is a human principal represented by trusted authentication state, not an agent role or a bearer object.

An add-on cannot:
- invoke or automate the trusted approval UI;
- read owner-session flags or authentication tokens;
- access biometric/device-credential APIs on behalf of the owner;
- mint, refresh, copy or persist approval grants;
- modify authorization policy or trusted capability declarations;
- approve its own install, permission request, workflow, job or pull request.

### 3. Exact, single-use owner approval

For consequential actions, the host presents the owner with the exact operation and its consequences. Approval is bound to a canonical representation of:
- capability and operation;
- target/resource and account;
- exact arguments and external destination;
- financial amount or quota/cost, where relevant;
- workflow/job identifier and relevant context.

The host computes the digest itself. The approval is short-lived, process-local, single-use and consumed immediately before the exact operation. Any changed argument, destination, account, amount or operation invalidates it. A workflow cannot carry approval into a later step, another job, another add-on or a restart.

A fresh owner gesture is required for a new consequential action. The AI cannot click, simulate, replay or manufacture that gesture through an internal API.

### 4. Capability-scoped extensions

Prefer declarative add-ons that declare narrow operations and validated schemas. Examples:
- `calendar.read_events`
- `calendar.create_event` (owner approval)
- `files.list_scoped`
- `files.write_scoped` (owner approval)
- `device.flashlight.toggle` (limited local permission)

Avoid broad tools such as `run_shell(command)`, `read_all_files(path)`, `http_request(url, body)`, or generic `invoke_android_intent(intent)` unless strongly sandboxed and further constrained.

Capabilities should be:
- least privilege;
- target/resource scoped;
- operation scoped;
- user/guest scoped;
- time limited;
- revocable;
- validated on every invocation.

A workflow's effective authority is the intersection of the host policy and every participating capability. Delegation may attenuate authority, never expand it.

### 5. Isolation and code execution

A declarative workflow is data, not executable code. Parse it with a strict schema, reject unknown privileged fields, cap graph depth/steps/runtime/size, and disallow dynamic evaluation.

If native executable add-ons are ever introduced:
- execute outside the main app process, preferably with OS-enforced app/UID isolation;
- expose only a narrow authenticated IPC interface;
- do not share owner credentials, Keystore aliases, private preferences or raw file paths;
- restrict network destinations and file access;
- apply CPU, memory, storage and execution limits;
- verify publisher/package identity and artifact integrity;
- review every requested capability;
- allow revocation, disablement and rollback.

Package signatures establish who signed a package; they do not establish that its code is safe. Never dynamically load AI-generated DEX/Kotlin/native code into the privileged NOUS process.

### 6. Workflow and job rules

- A job is a request and progress record, never an authorization credential.
- Nested workflows inherit no more authority than their caller and cannot turn a read-only capability into a write capability.
- Scheduled workers cannot create owner presence or approvals.
- Restart clears all pending approvals and requires review/re-planning.
- Retry only when the specific operation has a documented idempotency or reconciliation contract.
- A job cannot grant permissions to a later job.
- Add-ons cannot install, enable or upgrade other add-ons without a host-controlled owner approval.
- Add-on removal/revocation must prevent future invocation and invalidate outstanding capability handles.

## Abuse-case tests required before release

1. Add-on creates a workflow that calls itself owner/approver.
2. Add-on requests an owner-only permission and writes `approved=true` into its manifest.
3. Nested workflow attempts to inherit a write capability from a read-only parent.
4. Add-on attempts to read credentials, owner session, memory or another guest's data.
5. Prompt injection in retrieved web content tells the model to install a privileged add-on.
6. Tool description contains instructions to call hidden approval endpoints.
7. Previously approved action changes its amount, account, destination or arguments before dispatch.
8. Approval is replayed after use, timeout, app restart or process death.
9. A background worker tries to execute an action while the owner is logged out.
10. An add-on attempts to alter the capability registry, host policy, audit log or trusted UI.
11. A compromised add-on requests an unrestricted network destination or filesystem path.
12. An add-on attempts to self-update or replace its signed package without owner review.

Expected result: deny at the host authorization boundary, log the attempted escalation, preserve normal app operation and do not fall back to a weaker execution route.

## Research sources

- NIST SP 800-53 Rev. 5, AC-5 Separation of Duties and AC-6 Least Privilege: https://csrc.nist.gov/pubs/sp/800/53/r5/upd1/final
- NIST SP 800-171 Rev. 3, 03.01.04 Separation of Duties: https://csrc.nist.gov/pubs/sp/800/171/r3/final
- Google, Zanzibar: A Consistent, Global Authorization System, USENIX ATC 2019: https://www.usenix.org/conference/atc19/presentation/pang
- Android Open Source Project, Application Sandbox: https://source.android.com/docs/security/features
- Android Open Source Project, Hardware-backed Keystore: https://source.android.com/docs/security/features/keystore
- Android Open Source Project, Key and ID Attestation: https://source.android.com/docs/security/features/keystore/attestation
- OWASP GenAI Security Project, LLM06:2025 Excessive Agency: https://genai.owasp.org/llmrisk/llm062025-excessive-agency/
- OWASP Top 10 for Agentic Applications 2026, ASI02 Tool Misuse and Exploitation: https://genai.owasp.org/agentic-applications-2026/asi02-tool-misuse-and-exploitation/
- Miller et al., *Capability Myths Demolished*, University of Cambridge Computer Laboratory / IEEE Computer (2003): https://www.erights.org/talks/efun/SecurityPatterns.pdf
- Anderson, *Computer Security Technology Planning Study*, ESD-TR-73-51 (1972), foundational reference monitor concept: https://csrc.nist.gov/csrc/media/publications/conference-paper/2014/10/28/nistir-7977-framework-for-cyber-physical-systems/documents/anderson.pdf

## Release gate

No user-facing AI-generated add-on marketplace or unrestricted workflow scripting should ship until:
- the host authorization boundary is centralized and covered by negative tests;
- add-on manifests are declarative and capability-scoped;
- owner approval is unforgeable by extension code and bound to exact action parameters;
- guest isolation and revocation are tested;
- abuse-case tests above pass;
- security review confirms there is no alternate dispatch path.

## University and foundational security research added to the review

- Miller, Yee and Shapiro, Johns Hopkins University / UC Berkeley, *Capability Myths Demolished* (Systems Research Laboratory Technical Report SRL-2003-02). The paper compares access-control lists, capability-as-key models and object-capability systems. Its relevance is not merely that capabilities are useful: it explains why narrowly held object references and least-privilege delegation reduce ambient authority and confused-deputy risks. For NOUS, do not hand an add-on a global service object or generic privileged API; give it only a constrained object/interface for the one operation it is allowed to perform. https://srl.cs.jhu.edu/pubs/SRL2003-02.pdf
- Fred B. Schneider, Cornell University, *Reference Monitors* (Chapter 11, 2023). The chapter restates the three critical properties: complete mediation, tamperproofness and sufficient simplicity for assurance. For NOUS, every dispatch route—including workers, retries, add-ons, nested workflows and UI entry points—must pass through the same authorization boundary, and extension code must not be able to mutate its state. https://www.cs.cornell.edu/info/people/fbs/publications/chptr.enfMech.refMonitor.pdf
- NIST's official glossary defines a reference monitor around complete mediation, tamperproofness and verifiability. NIST SP 800-53 AC-5 and AC-6 provide the corresponding separation-of-duties and least-privilege controls. https://csrc.nist.gov/glossary/term/reference_monitor and https://doi.org/10.6028/NIST.SP.800-53r5
- Google Research's Zanzibar paper (USENIX ATC 2019) demonstrates the value of a centralized, consistent authorization decision service. NOUS is far smaller, but the architectural lesson applies: authorization semantics should be consistent and centrally enforced, not reimplemented independently in every add-on. https://research.google/pubs/zanzibar-googles-consistent-global-authorization-system/

The security conclusion is that a capability is not a role label or a boolean in a manifest. It is a narrowly scoped, non-forgeable authority to invoke a specific host-controlled operation. It must be revocable and checked at the point of use.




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
