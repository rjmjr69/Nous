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
