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

<badge>CI verified</badge> GitHub Actions [run #597](https://github.com/rjmjr69/Nous/actions/runs/47254632197) succeeded for tested source head `9d8fa21882b1c108d31f38c358adc556c46a6c14`.

- **Build:** NOUS 1.10.178 / versionCode 224; debug APK produced.
- **Tests:** 268 passed, 0 failures, 0 errors, 0 skipped.
- **Security/quality:** CodeQL completed successfully; Android Lint completed with 159 advisory warnings. Workflow success does not imply zero CodeQL alerts.
- **APK:** 46,077,938 bytes (43.94 MiB); SHA-256 `1cba18e941e986e4d6d91b7fd5b1cb79008b62d43ab33459660817120dcd1d0b`.
- **Artifacts:** APK artifact [15803234150](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803234150) · diagnostics [15803373953](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15803373953) · patched source [15802064304](https://github.com/rjmjr69/Nous/actions/runs/47254632197/artifacts/15802064304).
- **Phone acceptance:** pending. The APK is a CI debug build; signer continuity and install/upgrade behavior must be checked on device. Do not uninstall the existing app if Android reports a signature conflict.
- The later documentation-only commits do not change the tested Build224 source snapshot.

## Next steps

1. Complete owner-controlled phone acceptance for Build224.
2. Integrate durable job history into the Tasks Center with visible states, capacity handling and fresh foreground owner review.
3. Keep WorkManager as a durable wake-up mechanism only; no worker may approve or execute model-generated consequential actions.
4. Continue independent capability-manager, research-workspace, OpenRouter and backup/restore workstreams. Preserve branch history and do not merge without reconciliation.
5. Maintain separate CI verification and phone acceptance records.

## Research

See [NOUS_BUILD224_AGENT_JOB_DESIGN.md](NOUS_BUILD224_AGENT_JOB_DESIGN.md) for the original job foundation. The broader December research is recorded in [NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md](NOUS_AGENT_RESEARCH_FINDINGS_DEC2026.md).

## Add-on security gate

The [NOUS_ADDON_SECURITY_MODEL.md](NOUS_ADDON_SECURITY_MODEL.md) and [NOUS_MASTER_HANDOFF.md](NOUS_MASTER_HANDOFF.md) define the host-owned authorization boundary as a release requirement: AI-generated add-ons and jobs are untrusted proposals, cannot represent the owner, cannot mint approvals, and cannot change host policy. The malicious self-approval, nested delegation, approval replay and prompt-injection abuse cases must become runtime tests before privileged add-ons ship.
