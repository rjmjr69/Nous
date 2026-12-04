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
