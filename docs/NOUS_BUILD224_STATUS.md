# NOUS Build224 — Durable Agent Job Foundation

**Target:** NOUS 1.10.178 / versionCode 224  
**Branch:** `feature/build224-durable-agent-jobs`  
**Base:** Build223 verified head `b1618fd375d8eb8cff8b4805959ac00f2bab827a`

## Current implementation

- Added `AgentJobStore.kt`: encrypted SharedPreferences-backed business-state store using a separate Tink/Android Keystore AEAD purpose (`agent_jobs_v1`).
- Bounded to 20 jobs, 30 compact events per job, 4,000-character goals, 500-character summaries and seven-day expiry.
- Added explicit lifecycle transitions and bounded attempt counts.
- Added process-death recovery: RUNNING and READY_FOR_OWNER records become NEEDS_REVIEW. No plan, tool arguments, tool output, credentials, session IDs or approvals are persisted.
- Added WorkManager unique wake-up work. The worker only changes a scheduled job to READY_FOR_OWNER or WAITING_FOR_OWNER after checking owner-session activity. It does not execute tools or model-generated plans.
- Added deterministic unit tests for encryption boundary, transitions, attempts, recovery, expiry, job/event bounds, terminal-only deletion and background eligibility policy.
- Added patcher and validator scripts; workflow includes the Build224 branch and applies/validates the new patch after Build223.
- No new runtime dependencies; reuses WorkManager 2.12.0 and Tink 1.24.0.

## Safety limits

The job store is metadata, not an authorization store. A job record does not grant permission. Consequential actions remain unavailable to the background worker. Any future execution slice must revalidate the current capability registry, active owner session, guest state, idempotency semantics and exact-action approval. Process restart requires owner review and a fresh plan.

## Verification

- Patcher/validator Python syntax checks: passed locally.
- Patch applied to a fresh Build223 source tree: passed.
- Validator checks: passed locally.
- Second patch application: idempotent; no source overwritten.
- GitHub Actions run #595 / ID `47251795402`: in progress at this handoff snapshot.
- Kotlin compilation, unit tests, CodeQL, Android Lint and APK artifact remain unverified until run #595 completes.

## Next steps

1. Inspect run #595 job steps and diagnostics; fix any compile/test/validation failures.
2. Verify Build224 APK version, SHA-256, signer continuity and test totals.
3. Archive APK, patched source and diagnostics to Dropbox.
4. Integrate job history into the Tasks center with explicit owner controls.
5. Implement bounded foreground continuation and only then evaluate opt-in background slices for app-owned idempotent read-only tools.
6. Audit capability-manager, research workspace/source-intelligence, OpenRouter, backup/restore and quality-engineering branches independently. Do not merge or overwrite them as part of Build224.
7. Keep physical-device acceptance separate from CI.

## Research

See [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md) for the source review and research basis: UC Berkeley/USENIX ExoFlow (OSDI 2023), NIST AI RMF Generative AI Profile (AI 600-1), NIST manufacturing cybersecurity SP 1800-10, NIST human-in-the-loop smart-manufacturing research, and Android WorkManager guidance.

### Live CI checkpoint — run #595

The run is testing source/CI commit `ed2ebda2b53f5c64edc81866380a5686c57842e1`. The Build224 source-application step (#63) and Build224 validator step (#64) both completed successfully. CodeQL initialization also completed successfully. At the latest poll, the overall job was still in progress and the APK build/unit-test, CodeQL analysis and Android Lint steps had not yet completed. Documentation-only commits made after the run's head do not change the tested source snapshot.

