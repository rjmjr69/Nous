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



## December 4, 2026 — Device observation and command boundary

Recent mobile-agent research (see docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md) shows that app-controlled UI content, accessibility nodes, OCR, notifications and tool outputs can act as indirect instructions. Add-ons must therefore treat all such observations as untrusted data, not authority. Any derived summary or plan inherits the source provenance; transformation cannot upgrade trust.

The production extension contract must not expose arbitrary shell or command execution. Do not register adb shell, Runtime.exec, ProcessBuilder or a general command tool for model/add-on use. Prefer typed, narrowly scoped Android/host operations. A host argument array does not make adb shell safe when ADB forwards a command string to another shell parser. Development-only shell utilities must be excluded from production APK capability registration.

Task intent must be host-owned and immutable for the duration of a task. Add-ons may propose steps but cannot replace the original goal, broaden destinations, request unrelated permissions or create owner approvals. A change in goal, target, data scope, recipient or permission requires owner clarification and a new exact-action authorization envelope.

When screen or accessibility control is introduced, observations must include source package, surface kind, visibility, capture timestamp, content hash and sensitivity. Sensitive password/OTP fields and accessibility events must be redacted before persistence and cloud submission. Screenshot observations must be immutable and bound to window/package identity to prevent stale-target and time-of-check/time-of-use errors.

Permission requests are a separate host-owned decision: evaluate necessity against the exact task and capability; do not grant broader access because it improves completion rate. Risk scores and model judges may recommend confirm/reflect/abort, but they cannot authorize.
