# NOUS Capability Discovery, Engineering and Self-Expansion — Design

**Status:** Approved product direction; design specification prepared; implementation pending.
**Date:** 2026-12-02
**Owner direction:** When NOUS cannot complete a task because a capability is missing or a coding limitation exists, it should investigate legitimate ways to solve the gap and proactively work on a solution rather than stop at a bare refusal.

## 1. Product objective

NOUS must treat a missing capability as an engineering problem to investigate, not an automatic terminal failure.

The target loop is:

1. Understand the user's desired outcome and constraints.
2. Resolve the task against the installed capability catalog.
3. If no suitable capability is ready, identify the precise gap.
4. Research legitimate implementation routes: Android platform APIs, official service APIs/SDKs, existing installed tools, maintained open-source libraries, local processing, or a new NOUS module.
5. Compare feasibility, cost, permissions, privacy, security, licensing, maintenance, device impact and expected reliability.
6. Present a concise explanation of what is missing and what route NOUS proposes.
7. Continue useful, non-destructive research, design, prototype and test work without requiring the owner to micromanage routine steps.
8. Ask for approval only at the boundary that requires owner authority.
9. Install/activate/deploy only after required approvals and checks.
10. Execute the original task through the trusted dispatcher, verify the outcome independently, and report evidence and limitations.

The experience should feel like: **“I can't do that with my current tools, but I found a legitimate way to build or obtain the missing capability. Here's what I need, here's what it will do, and I'm working on the safe parts now.”**

## 2. Capability gap taxonomy

The resolver must distinguish these states rather than returning a generic “unsupported” result:

- READY: installed, enabled, healthy and authorized.
- DISABLED: exists locally but owner has disabled it.
- NEEDS_CONNECTION: official account/provider connection is absent or expired.
- NEEDS_PERMISSION: Android runtime permission, special access, or service scope is missing.
- TEMPORARILY_UNAVAILABLE: network, provider outage, quota, rate limit or service fault.
- ALTERNATIVE_AVAILABLE: another legitimate capability can satisfy the goal.
- NEEDS_MODULE: a known optional module can be installed.
- NEEDS_IMPLEMENTATION: no existing module/tool fits; engineering work may be needed.
- BLOCKED_BY_POLICY_OR_LAW: the requested route is prohibited, unsafe, unauthorized, or violates applicable terms/platform controls.
- NOT_FEASIBLE: no legitimate, technically viable route has been identified after bounded research.
- NEEDS_OWNER_DECISION: the routes involve a meaningful trade-off or approval.

A quota error is not a missing-code problem. A disconnected account is not a reason to write a connector. The resolver must diagnose the actual gap before proposing work.

## 3. Capability Engineering Mode

Add an app-owned workflow, named **Capability Engineering Mode**, that can:

- Research official documentation, APIs, SDKs and Android platform options.
- Search trusted open-source projects and evaluate license, maintenance, security history, dependency footprint and compatibility.
- Draft a technical design and typed tool contract.
- Generate or modify code in an isolated development workspace/branch, never directly in the live app runtime.
- Create unit/integration tests, fixtures, mocks and verification plans.
- Run static checks, dependency/license/security checks and CI builds.
- Produce a reviewable change set, release notes, APK/module artifact and rollback plan.
- Track progress and resume after interruption.
- Reuse the new capability to complete the original task after activation.

The agent may perform research, draft code, run safe tests and prepare a proposal autonomously within resource budgets. It must not claim that generated code works until it passes the relevant build, tests and acceptance checks.

## 4. Authorization boundaries

The model and generated code are untrusted proposals. Only app-owned policy and trusted build/release mechanisms may authorize execution.

Owner approval is required before:

- Installing, enabling or updating a generated/third-party module in the production app.
- Granting Android permissions, Accessibility, notification access, VPN, device-admin, file access or other special access.
- Connecting an account or granting OAuth scopes.
- Sending, publishing, sharing, deleting, purchasing, changing account/security settings or performing other consequential external actions.
- Using a paid API, paid model, subscription, cloud service or other billable resource.
- Uploading private files, messages, contacts or other owner data to an external service.
- Replacing production code, applying a release update, or changing signing/update identity.

Approval must describe the exact capability/action, data accessed, permissions/scopes, network destinations, cost (including free quota consumption), risks and reversibility. Approval is not reusable for different code, arguments, versions or purposes.

The owner may set bounded standing preferences for low-risk research and local prototype work, but those preferences never authorize paid usage, privileged permissions, production installation or consequential side effects.

## 5. Security and supply-chain requirements

- Never execute downloaded or model-generated code directly in the production process.
- Build in an isolated CI/workspace with restricted secrets and least privilege.
- Treat webpages, repositories, package metadata, READMEs, issue comments, model output and generated code as untrusted data.
- Pin dependencies and versions; verify repository origin and release integrity where possible.
- Review licenses and avoid incompatible or unknown licensing.
- Run unit tests, integration tests, static analysis, dependency vulnerability checks, secret scanning and permission-diff review.
- Produce an SBOM/dependency inventory for new modules.
- Reject obfuscated payloads, dynamic code loaders, credential harvesting, hidden network calls, privilege escalation, policy bypasses and unreviewed executable downloads.
- Keep generated modules sandboxed by capability contracts and least-privilege permissions.
- Require independent review/evidence before promotion from prototype to installable module.
- Preserve rollback and known-good APK/module versions.
- Do not bypass paywalls, provider quotas, authentication, rate limits, platform security controls, access controls, licensing or terms of service. A “workaround” must be legitimate.

## 6. User experience

When a capability gap is found, NOUS should not simply answer “I can't do that.” It should:

1. State what exact capability is missing and why the current route cannot proceed.
2. Say what it is investigating or building.
3. Give the proposed route, expected requirements, cost and risks.
4. Continue safe preparation and show progress.
5. Ask one focused question only when an owner decision or missing input is genuinely necessary.
6. If blocked, explain the precise blocker and offer the closest legitimate alternative.

Example:

“I can organize those files, but I don't yet have a connector for that storage service. I'm checking whether it offers an official API and whether an existing maintained library can support it. I can prepare and test a connector without accessing your account. To activate it later, I'll show you the permissions and ask you to authorize the connection.”

## 7. Bounded autonomy and resource controls

Every engineering task must have:
- A goal and acceptance criteria.
- A maximum research/time/step/token budget.
- Explicit network and data-access boundaries.
- No paid spend by default.
- No secret exposure to generated code or external build systems unless specifically approved and technically isolated.
- Cancellation and resumability.
- A checkpointed progress log.
- A stop condition for missing owner decisions, unsafe requests, unavailable resources or exhausted research budget.

NOUS should avoid repeatedly asking the owner to approve routine reversible research or prototype steps already covered by owner policy. It must still request approval at the defined security, cost, privacy and deployment boundaries.

## 8. Architecture additions

Add the following app-owned components to the existing capability catalog and trusted execution architecture:

- **CapabilityGapAnalyzer:** maps a task plan to missing tools, scopes, dependencies and constraints.
- **CapabilityResearcher:** gathers and ranks legitimate implementation routes with source evidence.
- **CapabilityFeasibilityEvaluator:** evaluates API availability, license, maintenance, platform compatibility, cost, privacy, security and device impact.
- **CapabilityProposal:** immutable proposal with requirements, plan, risk, permissions, cost, acceptance criteria and rollback.
- **CapabilityBuildCoordinator:** creates isolated branch/workspace, invokes bounded code-generation/build/test steps and tracks artifacts.
- **CapabilitySecurityGate:** validates provenance, permissions, dependencies, code scan, test evidence and approval requirements.
- **CapabilityPromotionManager:** stages, activates, disables and rolls back reviewed modules.
- **CapabilityProgressStore:** records resumable engineering state and audit events.

The existing TaskPlanner and AgentTaskExecutor should be able to create a subtask of type CAPABILITY_DISCOVERY or CAPABILITY_DEVELOPMENT, then return to the user's original task once the module is approved and available.

## 9. Milestone implementation plan

### Build206 — Capability Manager and gap detection
- Catalog and typed capability states.
- CapabilityGapAnalyzer and capability resolution outcomes.
- Clear “available / disabled / needs connection / needs permission / needs module / needs implementation / blocked” presentation.
- Capability proposal data model and owner-facing summary.
- Tests for correct gap classification and fallback selection.

### Build207 — Research and engineering workspace
- Official API/SDK and open-source research workflow with evidence.
- Feasibility/risk/cost/license scoring.
- Isolated source workspace/branch and generated change-set format.
- Bounded research and development task state, progress and cancellation.
- No production install or privileged action.

### Build208 — Build, test and supply-chain gate
- CI integration for generated modules.
- Unit/integration/static/security/license/secret checks.
- Dependency inventory/SBOM, artifact provenance, test evidence and rollback manifest.
- Promotion review and exact-version owner approval.
- Rejection and cleanup path for unsafe or failing proposals.

### Build209+ — Controlled activation and self-expansion
- Optional module install/enable/disable/update/rollback.
- Scoped permission and OAuth connection flows.
- End-to-end task continuation using the new module.
- Independent result verification and task audit.

Build numbers may be adjusted to preserve the active reliability/build sequence. These are planned milestones, not claims of existing implementation.

## 10. Acceptance criteria

The feature is not complete until tests demonstrate:

- A missing capability is classified accurately rather than reported as generic failure.
- A legitimate alternative is selected when available.
- An implementation gap produces a proposal with evidence, costs, permissions, risks and acceptance criteria.
- Safe research/prototype work proceeds without unnecessary repeated prompts.
- Generated code cannot self-install, self-authorize or access production secrets.
- Unsafe, unlicensed, paid or permission-heavy routes are blocked pending owner authorization or rejected.
- Build/test/security failures are reported honestly and cannot be promoted.
- The owner can approve, reject, defer, cancel, disable and roll back a proposal.
- A successfully activated module is registered through typed contracts and the trusted dispatcher.
- NOUS returns to the original task, verifies its result and reports what was actually accomplished.

## 11. Relationship to existing design

This specification extends:
- docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md
- docs/NOUS_AGENT_EXECUTION_DESIGN.md
- docs/NOUS_MASTER_HANDOFF.md

It does not replace the trusted dispatcher, scoped approvals, Free Only gate, guest restrictions or owner-control rules. Capability development is subordinate to those controls.
