# Build234 — Capability-Aware Task Planning on Trusted Intent Baseline

**Target:** NOUS 1.10.188 / versionCode 234  
**Branch:** `feature/build234-capability-aware-task-intake`  
**Baseline:** CI-verified Build229 (1.10.183 / code 229)  
**Status:** First implementation staged; GitHub Actions run #668 is validating it.

## Objective

Bring the independently verified Build206 capability-gap analyzer into the Build229 trusted-intent runtime. A model-generated task plan should not fail with a generic "tool unavailable" message when the host can explain whether the real gap is a missing connection, permission, implementation, module, blocked route or paid/unknown cost.

## Changes staged

- Copies the deterministic Build206 capability model and its regression tests into the Build229 source line.
- Extends host-owned AgentToolSpec with cost, required connections and required permissions.
- Builds a capability catalog from the actual registered tool specifications, availability and handler presence.
- Maps handlerless AVAILABLE tools to NEEDS_IMPLEMENTATION rather than READY.
- Maps blocked tools to BLOCKED_BY_POLICY_OR_LAW.
- Resolves a concrete tool requirement through the app-owned CapabilityGapAnalyzer.
- Uses the resolver in AgentTaskPlanValidator to report the actual gap and explanation.
- Paid capability is considered only if the host's existing `isPaidUseAuthorized` callback explicitly authorizes the provider/tool. The default callback remains deny.
- Preserves Build229 trusted intent and observation lineage; no model or planner can set capability state, mint grants or authorize paid use.

## Security and behavior

- The capability resolver is deterministic and side-effect-free.
- Capability tags are descriptive matching hints, not permission grants.
- Required permissions and connections are metadata for owner-facing explanation; this build does not grant them.
- A tool marked AVAILABLE but without a host-registered handler cannot be represented as ready.
- Unknown or paid cost must never silently become free. The default for existing local/app-owned tools remains FREE unless a nonzero estimated cost is present; provider-specific unknown pricing remains fail-closed in the provider router.
- This feature does not replace exact-action approval, the permission-necessity model, or the Add-on Studio admission boundary.

## Verification

CI must pass the Build229 validator, Build234 patcher/validator, Kotlin compile, full unit tests, CodeQL and Android Lint. Tests cover capability ranking, connection gaps, paid authorization, blocked alternatives, registry metadata, handlerless tools and trusted-intent continuity.

## Not included

- No new Capability Explorer production UI. The owner-facing UI is a separate design/approval step.
- No generated code installation or module activation.
- No new Android permission or OAuth grant.
- No paid API call or paid fallback.
- No integration of Build228 encrypted workspace; Build234 is a Build229-based feature branch.

## Follow-on

A reviewed integration branch should combine Build228/Build231 portable workspace, Build229 trusted intent, Build230 permission necessity and Build234 capability-aware task planning. Do not infer integration from parallel CI passes.
