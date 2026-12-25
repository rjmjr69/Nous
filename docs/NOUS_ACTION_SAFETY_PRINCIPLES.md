# NOUS action-safety principles (Android-native implementation)

**Decision (2026-12-21):** NOUS will not adopt NVIDIA NOCA, embed it, depend on it, or replace its Android-native runtime with it. The external computer-agent research is closed as a product/framework selection. Only the following general engineering lessons are retained for implementation inside NOUS.

## Required principles

1. **Separate proposal from authority.** A model may propose an action; deterministic NOUS policy, the active owner session, granted Android permissions, and explicit approvals decide whether it may execute. A model response is never authorization.
2. **Bind UI actions to fresh observations.** Before acting on a changing screen, verify the current app/window/accessibility state and ensure the intended target still matches. Reject stale coordinates, nodes, or screen assumptions and observe again.
3. **Reconcile after uncertainty.** Every consequential task receives a durable operation ID and state. After timeout, process death, cancellation, or lost acknowledgement, inspect the real-world/app state before retrying. Never blindly replay an action whose outcome is unknown.
4. **Approve exact actions.** Owner approval must be tied to the specific operation, target, parameters, data scope, and expiry. A broad or stale approval cannot authorize a materially different action.
5. **Gate completion on evidence.** Report success only when the executor confirms the intended postcondition and records a concise evidence trail. Otherwise report partial, blocked, failed, or unknown status without claiming completion.

## Android and privacy constraints

- Keep execution Android-first and use supported platform APIs, Accessibility only with explicit user enablement, and least-privilege permissions.
- Keep owner-only gates and permission toggles authoritative. Do not elevate privileges or silently switch from local processing to a cloud provider.
- Provider fallback after an on-device capability failure is a data-egress decision, not merely a reliability setting. Disclose it clearly and require the applicable owner choice.
- Preserve idempotency, cancellation, process-death recovery, auditability, and user-visible rollback for side-effecting operations.
- Keep idle resource use low; observation and reconciliation should be event-driven and bounded.

## Adoption status

These are architecture requirements and review criteria, not a new dependency or framework. Implement incrementally in existing NOUS components, with focused tests and documented migration/rollback. Do not rewrite the app or change the provider/runtime stack solely because of this research.

## Explicit exclusions

- No NOCA source, package, CLI, controller, OpenShell sandbox, model route, or runtime is included in NOUS.
- No external desktop agent is granted NOUS credentials, repository write access, signing material, or owner permissions.
- No claim is made that these principles alone provide a security guarantee; each control must be enforced and tested at the execution boundary.
