## Build235 run #753 — FULL CI PASSED

- Build227 provenance, Build229 trusted-intent and Build235 capability-planning patchers/validators passed.
- Android compilation and unit tests passed: **59 suites / 288 tests, zero failures, zero errors**.
- CodeQL passed.
- Android Lint passed (advisory findings remain subject to baseline review).
- Debug APK: **46,110,706 bytes**.
- APK SHA-256: `c70812953ebf26778f282f8f7a1c060279b49a796473cdac4bf02cc96c88de8b` (verified against extracted APK).
- APK, patched source and diagnostics uploaded and verified in Dropbox:
  - `/NOUS/Builds/APK/Build235-debug-APK-run753.zip`
  - `/NOUS/Builds/Source/Build235-patched-source-run753.zip`
  - `/NOUS/Builds/Diagnostics/Build235-diagnostics-run753.zip`
- This is a CI-generated debug APK, not release-signed or device-tested.

---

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
