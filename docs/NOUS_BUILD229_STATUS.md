# Build229 Status — Trusted Intent Lock and Observation Trust Boundary

**Target:** NOUS 1.10.183 / versionCode 229  
**Branch:** feature/build229-intent-observation-boundary  
**Baseline:** Build227 / NOUS 1.10.181 / code 227, full CI verified  
**Current state:** Design-only branch created. No runtime source changes, test results or APK are claimed.

## Scope

- Host-owned immutable task intent.
- Typed provenance for untrusted app/UI/environment observations.
- Provenance propagation through summaries and plans.
- Exact task/target/argument/destination binding in action authorization.
- Source audit and static guard against arbitrary production shell execution.
- Negative tests for multi-turn task drift, hidden content, accessibility injection, stale screenshots and approval replay.

## Research basis

Read the canonical project research standard and the December 4 mobile-agent security report before implementation. The new research covers permission over-granting, environmental injection, hybrid trajectory verification, risk-controlled interventions, multi-turn persuasion, accessibility-layer injection, screen-perception attacks and a published external ADB shell-injection advisory.

## Current limitations

- The source archive must be inspected before selecting exact integration points.
- No claim is made that NOUS currently contains or is vulnerable to the external ADB shell issue.
- No AccessibilityService, ADB shell or permission-grant capability is added in this design-only step.
- Full test-first implementation, CI and physical-device acceptance remain future gates.

## Next

1. Audit Build227 source for task-intake/plan lifecycle, provenance ledger, action envelope and all command/shell entry points.
2. Write failing tests for immutable intent and untrusted observations.
3. Implement the smallest host-owned integration that passes those tests.
4. Run full Android CI, CodeQL and Android Lint.
