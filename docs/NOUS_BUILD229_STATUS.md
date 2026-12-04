# Build229 — Trusted Intent and Observation Boundary

**Target:** NOUS 1.10.183 / versionCode 229  
**Branch:** feature/build229-intent-observation-boundary  
**Baseline:** verified Build227, 1.10.181 / code 227  
**CI run:** #653 / ID 47269269886 — pending

## Implemented in the source patch

- Host-created AgentTrustedTaskIntent binds a task to the original user-authored request, host task ID and owner-session ID using SHA-256 digests.
- Planner-selected task IDs are replaced with host-generated UUIDs in AgentTaskOrchestrator.
- A planner goal that differs from the original request is blocked before any tool executes.
- OpenRouter chat tool-loop extracts the latest user-authored turn and passes it to the trusted runtime; when no bounded user intent is available, tools are not offered.
- NousAgentToolRuntime requires the original user intent and passes a host-created lock into AgentTaskExecutor.
- AgentObservationLedger stores metadata, hashes and parent lineage only; raw observed content is not retained.
- Accessibility, web, notification, clipboard, file and other external observation sources default to untrusted; model summaries cannot upgrade parent trust.
- Verified external tool outputs are converted to observation metadata before they enter the existing data-provenance ledger.
- Production Kotlin source is checked for general-purpose shell/process execution sinks.

## Regression tests staged

- Intent matches after whitespace/case normalization.
- Task ID and owner session are bound.
- Goal drift is rejected.
- Planner drift is blocked before a tool handler runs.
- Accessibility and web observations default to untrusted.
- Model summaries cannot upgrade untrusted parent content.
- Unknown provenance remains unknown through summaries.
- Missing parents and duplicate observation IDs are rejected.
- Existing coordinator tests verify original user intent is passed through the tool-loop callback.

## CI history

- Run #639 failed at Kotlin compilation because the observation ledger property had not been inserted and the cleanup line contained a literal escaped newline.
- Corrected in patcher commit `4be88ec80b7252f6d22fdc74451a468852c90ae3`.
- Run #653 is the current verification attempt. Do not call Build229 verified until Kotlin compilation, all unit tests, CodeQL, Android Lint, APK version/hash and artifact uploads all pass.

## Important boundaries

This is not a universal permission broker. It binds model-proposed task execution to the user request and records observation lineage, but external action approvals, app-to-app access and Add-on Studio admission still require their own host-enforced checks. Physical Android device acceptance remains outstanding.

## Research

All work follows [NOUS_RESEARCH_STANDARDS.md](NOUS_RESEARCH_STANDARDS.md). The branch includes [Agent Security and Device Trust research](NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md).


## CI verification update — December 4, 2026

**Verified:** GitHub Actions run [#653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) completed successfully. Source validators, Kotlin/Android compilation, the unit-test task, CodeQL, Android Lint and artifact uploads passed. Debug APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`; approximately 44 MiB. Artifact IDs: APK `15810718164`, diagnostics `15810552033`, Build229 source `15810437118`, source archive `15810351404`.

Build229 is CI-verified, not device-tested, release-signed or released. This supersedes the earlier pending status above. Continue with Build230 permission necessity and Build231 action trajectory verification. The GUI design exploration is documented separately in [Adaptive GUI research](NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md) and remains non-production.

# Build229 — Trusted Intent and Observation Boundary

**Target:** NOUS 1.10.183 / versionCode 229  
**Branch:** feature/build229-intent-observation-boundary  
**Baseline:** verified Build227  
**CI:** [Run #653](https://github.com/rjmjr69/Nous/actions/runs/47269269886) — SUCCESS  
**Tested source:** `4be88ec80b7252f6d22fdc74451a468852c90ae3`

## CI/APK result
- Android APK build and unit-test task succeeded.
- CodeQL analysis and Android Lint completed.
- Patch/source validation and artifact upload succeeded.
- APK size: 46,110,710 bytes (43.97 MiB).
- APK SHA-256: `867b1cc1b077b4e32902371411d8db8d75e2e1303871a3142d79a8ba53792171`.
- Artifacts: APK 15810718164; diagnostics/JUnit 15810552033; patched source 15810437118; original source archive 15810351404.
- Physical device acceptance pending; debug APK only.

## Implemented
- Host-created AgentTrustedTaskIntent binds original user-authored request, host task ID and owner session.
- Planner-selected task IDs replaced with host-generated UUIDs.
- Goal drift rejected before tool execution.
- Bounded user intent passed from OpenRouter chat loop into trusted runtime; missing intent means tools are not offered.
- AgentObservationLedger retains metadata, hashes and parent lineage only; raw external text is not retained.
- External observations default to untrusted; summaries cannot upgrade parent trust.
- Static production-source guard checks general-purpose shell/process execution sinks.

## Regression coverage
Intent normalization, task/session binding, goal drift, block-before-handler, untrusted accessibility/web sources, no trust upgrade through summaries, unknown provenance propagation, missing parents, duplicate observation IDs and coordinator intent propagation.

## Boundaries
Not a universal permission broker. App-to-app access, external writes, Add-on Studio admission and device-control authorization still require independent host-enforced checks.

## Research/design
Follow `docs/NOUS_RESEARCH_STANDARDS.md`; see [Agent Security and Device Trust](NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md) and [Adaptive Interface Research](NOUS_ADAPTIVE_INTERFACE_RESEARCH_2026-12-04.md).
