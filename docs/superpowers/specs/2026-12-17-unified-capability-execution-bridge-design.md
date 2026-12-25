# Unified Capability Execution Bridge — Design

**Date:** 2026-12-17  
**Status:** Owner-approved design; implementation begins on `feature/unified-capability-execution-bridge-20261217`.  
**Owner direction:** Build one interoperable assistant experience that selects legitimate capabilities, applies NOUS policy, executes through trusted host-owned code, and verifies results. Continue independent workstreams while Build380 release gates run.

## Intent

The unified capability catalog already combines local tool metadata, provider metadata, Android AppFunctions and reviewed MCP definitions. The next gap is not another catalog or planner: it is a disciplined bridge from a selected catalog descriptor into the existing trusted execution lifecycle.

The first vertical slice will connect READY built-in native device capabilities to `AgentTaskExecutor` through `AgentToolRegistry`. It will prove the selection-to-execution boundary without inventing a second authorization system.

## Goals

- Re-resolve the requested capability from a fresh catalog snapshot immediately before dispatch.
- Require the requested capability ID to be the exact selected READY descriptor.
- Restrict the first adapter to descriptors that match the current registry projection and are built-in, native, device-local capabilities.
- Check current owner-session executability before handing off.
- Validate arguments and host-lock the original intent when a trusted intent is supplied.
- Delegate approval, paid-use policy, idempotency, cancellation, checkpoints and dispatch to the existing `AgentToolRegistry` and `AgentTaskExecutor`.
- Require a host-supplied independent result verifier.
- Return the catalog resolution, execution result and a clear refusal reason without claiming success when no execution occurred.
- Add regression tests for stale descriptors, wrong IDs, unsupported remote descriptors, inactive owner sessions and successful verified execution.

## Non-goals for this first slice

- Replacing `CapabilityGapAnalyzer`, `AgentTaskPlanValidator`, `AgentToolRegistry` or `AgentTaskExecutor`.
- Executing provider model descriptors as tools. Existing provider routing remains authoritative for model inference.
- Generic execution of arbitrary MCP or A2A server-supplied tool definitions.
- Granting Android permissions, connecting accounts, approving paid use, or silently installing modules.
- Changing the GUI or adding another chat surface.
- Adding a new framework or runtime dependency.

## Approaches considered

1. **Direct catalog-to-handler dispatch.** Rejected: it would bypass existing task planning, approvals, idempotency, cancellation and verification.
2. **A second general-purpose agent runtime.** Rejected: it duplicates the existing trusted registry/executor and increases security and maintenance surface.
3. **Thin capability bridge into the existing executor.** Selected: it revalidates a current descriptor, permits only an exact registered built-in tool in this first increment, then creates a one-step app-owned plan and delegates execution to the existing executor. This provides a narrow, testable seam that future host-authored provider/MCP/Android/A2A adapters can use without granting external metadata execution authority.

## Architecture and contracts

- `UnifiedCapabilityExecutionBridge` receives a fresh `CapabilityCatalogSnapshot` provider, the existing `AgentToolRegistry`, and the existing `AgentTaskExecutor`.
- `resolve(requirement)` uses the existing deterministic `CapabilityGapAnalyzer`.
- `executeSelected(...)` resolves again at dispatch time; a non-READY resolution, mismatched selected ID, changed registry descriptor, non-built-in source, non-native protocol, non-device execution location, non-built-in trust, inactive owner, missing handler or invalid arguments returns without invoking a handler.
- A successful selection becomes a single-step `AgentTaskPlan`. The existing task executor performs plan validation, owner approval, durable idempotency and dispatch. The caller must provide `AgentApprovalRequester` and `AgentToolResultVerifier`; the bridge does not fabricate either.
- `CapabilityExecutionOutcome` carries the resolution, optional task result and optional refusal reason. An absent execution is never reported as success.
- `NousAgentToolRuntime` exposes a host-owned entry point that supplies the live capability snapshot and the existing owner approval inbox. Owner access is checked again by the runtime and registry.

## Security and privacy invariants

- Catalog metadata is descriptive, never an execution grant.
- Models, MCP servers and remote agents cannot register handlers or create owner grants.
- The exact capability ID and current descriptor must match the registry at dispatch.
- Owner session and guest isolation are rechecked at dispatch by the existing registry.
- Paid or unknown-cost routes remain blocked unless existing policy explicitly authorizes them.
- Consequential actions continue through exact-scope owner approval and the durable idempotency journal.
- Cancellation and recovery remain governed by `AgentTaskExecutor`; uncertain side effects are never automatically replayed.
- Data egress and provenance constraints remain enforced by existing descriptors, policy and authorization envelopes.
- Remote MCP/A2A, provider and AppFunction descriptors are not executed by this initial adapter.

## Acceptance criteria

1. A matching READY built-in registry capability executes exactly once through `AgentTaskExecutor` and is marked completed only when the supplied verifier returns true.
2. A stale or changed registry descriptor is refused before handler invocation.
3. A caller-supplied capability ID that is not the resolver's exact selection is refused.
4. Remote MCP/A2A/connected-service descriptors are not sent to the local tool registry.
5. An inactive owner session, missing handler, unavailable tool or invalid arguments cannot dispatch.
6. Existing approval, provenance, paid-use and idempotency tests remain unchanged and pass.
7. Full and Lite Android CI, lint, R8, size/SBOM/OSV and process-death checks pass on the exact implementation head.
8. Documentation and continuity state identify the exact branch, commit, test evidence and remaining gates.

## Rollback

Remove the bridge and runtime entry point; existing catalog, registry, task executor and provider paths remain intact. No persistent data schema or migration is introduced.
