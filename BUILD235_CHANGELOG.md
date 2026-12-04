# Build235 Changelog

## 1.10.189 / versionCode 235 — Capability-Aware Task Planning
- Integrates Build206's deterministic capability catalog and gap resolver with Build229 trusted task planning.
- Host registry derives capability state from availability and actual handler registration.
- Adds cost, connection and permission metadata.
- Task-plan validation reports the specific capability gap.
- Paid-use resolution consults the host-owned authorization callback; default deny.
- Preserves Build229 trusted intent and observation provenance.
- No production Capability Explorer UI, permission grant or module activation.


## Additional security refinement
- Unpriced capabilities now default to UNKNOWN rather than FREE.
- Built-in NOUS-owned research tools declare FREE explicitly.
- Added a regression proving UNKNOWN-cost capability requires explicit owner authorization.


## Owner-session authorization binding
- Capability resolution now receives the current host-owned owner-session ID from `NousAgentToolRuntime`; the model cannot supply or override it.
- `AgentTaskPlanValidator` evaluates capability readiness for every tool step, not only tools already marked unavailable. This closes the case where a handler exists but the tool has UNKNOWN or PAID cost.
- The registry's `resolveToolCapability` calls the host-owned paid-use authorization callback with the actual owner-session ID, never with a model-selected tool name.
- Regression tests prove an UNKNOWN-cost tool with a registered handler is still blocked without authorization, and a PAID capability becomes ready only when the host callback confirms the current owner session.
