# NOUS Build206 — Capability Catalog Integration

**Version:** 1.10.160  
**Version code:** 206  
**Branch:** feature/build206-capability-manager  
**Baseline:** Build205 source chain  
**CI run:** #643 / ID 47268823609  
**Commit tested:** 4488f7bdca427c25457e0a0e56997e4d21010251

<badge>CI verified</badge>

## What changed

Build206 is no longer only a capability-gap analyzer. The analyzer is now connected to the actual trusted AgentToolRegistry and task-plan validator.

- AgentToolSpec now carries capability cost, required connections and required permissions.
- AgentToolRegistry builds a capability catalog directly from registered tools and their actual handler availability.
- The catalog maps availability, action risk, cost and prerequisites into capability descriptors.
- resolveToolCapability uses the analyzer for a concrete registered tool.
- AgentTaskPlanValidator now reports the actual capability gap rather than a generic unavailable-tool message.
- A tool marked AVAILABLE without a registered handler is classified as NEEDS_IMPLEMENTATION.
- A paid capability without explicit owner authorization is classified NEEDS_OWNER_ACTION.
- The capability resolver is host-side; model output cannot mark a tool ready or grant permission.

## Verification

- GitHub Actions run #643 passed.
- Kotlin/Android compilation passed.
- Unit tests: **167 passed, 0 failed, 0 skipped**.
- CodeQL completed successfully.
- Android Lint completed successfully.
- Debug APK generated and inspected.

**APK:** NOUS 1.10.160 / code 206  
**APK size:** 45,897,802 bytes  
**APK SHA-256:** `e8b9562f38d4cbe0efbcfc022f84af403686658e6f630bddcdaec08bbf30086c`

## Dropbox archive

- APK: `/NOUS/Builds/APK/Build206-debug-APK-run643.zip`
- Diagnostics: `/NOUS/Builds/Diagnostics/Build206-diagnostics-run643.zip`
- Source: `/NOUS/Builds/Source-Archives/Build206-source-run643.zip`

All three uploads completed and were confirmed by Dropbox.

## Remaining work

- Add a user-facing Capability Explorer that explains what NOUS can do, what is missing, required permissions/connections, risk and cost.
- Connect capability-gap recommendations to the Add-on Studio proposal workflow.
- Add runtime tests proving a model cannot change capability state, mark a missing handler ready or authorize paid use.
- Integrate the capability catalog with later task-intent and observation-provenance builds.
- Physical Android device acceptance remains outstanding.

## Research standard

All chats and branches must follow [NOUS_RESEARCH_STANDARDS.md](NOUS_RESEARCH_STANDARDS.md). This branch also carries the [Agent Security and Device Trust research report](NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md).

## Follow-on integration — December 4, 2026

Build234 (`feature/build234-capability-explorer`) carries this integrated Build206 catalog patcher and `CapabilityCatalogIntegrationTest.kt` into the Build229 trusted-intent source chain. It adds a read-only owner-only Capability Explorer inside Explore, with a research-only chat draft for selected gap states. CI run #670 / ID 47272576757 is in progress; no Build234 pass is claimed yet.

Remaining: Add-on Studio proposal admission and isolated execution; runtime negative tests for model attempts to alter capability state or bypass owner approval; physical-device acceptance.
