# Build236 Integration Plan — Capability, Backup and Authorization

**Date:** December 4, 2026  
**Status:** Proposal only — no Build236 branch or source changes created  
**Target if approved:** NOUS 1.10.190 / versionCode 236  
**Recommended branch:** feature/build236-integrated-security-backup-capability

## 1. Why this integration is needed

The current work is distributed across successful but non-identical branches:

- Build231 is based on Build229 + Build228 and includes action provenance, trusted intent, Keystore-encrypted Research Workspace and portable workspace backup v3.
- Build233 is based on Build228 and adds the authenticated System Backup v4 envelope, stronger portable workspace codec and replacement/migration safeguards, but does not include Build229 trusted-intent/action-provenance code.
- Build235 is based on Build227 + Build229 and adds capability catalog integration, deterministic task-gap explanations and fail-closed cost handling, but does not include Build228 encryption/Build233 backup v4.
- Build230 permission-necessity is based on Build229 and adds exact-scope capability requirements and a host-owned grant callback, default-deny. It is not integrated into Build235 and has no owner-facing durable grant manager.

All of these branches passed their stated CI gates independently. They must not be merged wholesale or treated as one cumulative version line.

## 2. Recommended integration baseline

Start from the Build231 line, not Build235. Build231 already contains the encryption and trusted-intent foundations needed for portable workspace restore. Its source patch sequence can be reproduced from the verified Build178 source archive through Build227, Build228, Build229 and Build231.

Then add one new Build236 patcher that carefully ports:
- Build233's authenticated v4 outer backup envelope and portable workspace codec;
- Build235's capability catalog, cost classification and deterministic task-plan gap explanations;
- Build230's exact-scope capability requirement model and owner-grant callback.

This preserves the existing branches unchanged. Build236 is a new integration fork, not a merge into main or a replacement of any existing branch.

## 3. Required host authorization model

Keep these controls distinct and cumulative:

1. **Capability availability:** does a host-registered handler exist and is it operational?
2. **Capability grant:** does the owner have the exact declared scope required by this tool?
3. **Task sufficiency:** can the candidate actually perform the requested effect?
4. **Least privilege:** among sufficient candidates, which requires the narrowest authority?
5. **Cost policy:** FREE may be eligible; UNKNOWN and PAID remain denied unless explicit host-side paid authorization exists.
6. **Exact action approval:** external writes, destructive, financial and other protected actions require a separate single-use approval bound to the exact normalized operation, target, arguments, destination and cost.
7. **Invocation authority:** retries, batches, nested jobs and delegation cannot replay or widen an earlier approval.

No model, add-on or worker can mint owner grants or action approvals. A capability grant is not an action approval; neither implies paid-use authorization.

## 4. Required least-privilege selection

The AuthBench and peer-reviewed ToolPrivBench research shows why model-selected scopes and prompt-only mitigations are insufficient. Implement two stages:

- **Sufficiency:** filter candidates by declared effects/operations and task requirements. A read-only capability must not be selected for a write request simply because its risk rating is lower.
- **Tightness:** among sufficient candidates, select the narrowest exact authority scope, then prefer lower cost/risk and better availability.

A transient timeout, 429, network failure or tool error must not automatically escalate to a broader or paid tool. Retry within a bounded policy, try only an equivalent-or-narrower sufficient route, then stop and explain/request owner approval.

## 5. Backup and restore transaction requirements

Port Build233's v4 format while retaining Build231/Build229 code. Do not import source-device Keystore ciphertext.

Before release, resolve two source-level issues identified in Build233:
- Stage candidate workspace ciphertext and verify it before commit; if post-commit read-back fails, restore the prior encrypted/legacy preference values and verify rollback.
- Preflight every selected restore category before mutating provider credentials, settings, conversations or workspace. Prevent silent partial restore; either stage/rollback all selected categories or present explicit per-category results with recovery.

Preserve v1/v2/v3 import compatibility and v4 authenticated header metadata. Validate passphrase, schema, KDF bounds, cipher, purpose, payload size, destination replacement confirmation and destination-key re-encryption.

## 6. Patch and test sequence

1. Establish Build231 as the reproducible CI baseline; record exact source archive hash.
2. Add Build236 patcher and validator with explicit source anchors; zero-fuzz patching, SHA-256 and idempotency checks.
3. Port v4 backup envelope changes and portable codec from Build233; add transactional rollback/preflight tests.
4. Port Build235 capability catalog/cost logic; preserve UNKNOWN default-deny and owner-session binding.
5. Port Build230 exact-scope capability requirements/grant callback; reconcile AgentToolSpec and registry changes rather than applying either patcher blindly.
6. Add sufficiency-first/tightness-second selection and transient-failure no-escalation tests.
7. Add authorization regression tests: exact argument binding, destination substitution, changed cost, approval replay, retry, batch, nested workflow, worker, guest-to-owner, policy epoch, stale owner session, grant widening and grant expiry.
8. Run all Build227–235 relevant validators and the full Android unit suite, CodeQL, Android Lint and APK artifact verification.
9. Archive APK/source/diagnostics to Dropbox and publish a new handoff.
10. Real-device acceptance: cross-device export/import, wrong passphrase, tampered header, corrupt payload, replacement confirmation, process restart, Keystore invalidation, credential restore and owner/guest action isolation.

## 7. Explicit non-goals

- No production GUI redesign in this build; the adaptive GUI remains a separate MagicPath concept branch.
- No new paid provider, automatic paid fallback or hidden API use.
- No model/add-on generated code execution in a privileged process.
- No signing-key or Keystore export.
- No branch merge or main release as part of CI.

## 8. Evidence and sources

- Build231 status and source archive: docs/NOUS_BUILD231_STATUS.md; Dropbox /NOUS/Builds/Source/Build231-patched-source-run716.zip
- Build233 design/status: docs/NOUS_BUILD233_STATUS.md; docs/NOUS_BUILD233_PORTABLE_BACKUP_RESEARCH.md
- Build235 design/status: docs/NOUS_BUILD235_CAPABILITY_AWARE_TASK_PLANNING_DESIGN.md; docs/NOUS_BUILD235_STATUS.md
- Build230 exact-scope permission model: feature/build230-permission-necessity / docs/NOUS_BUILD230_STATUS.md
- Least-privilege research: docs/NOUS_RESEARCH_REPORT_LEAST_PRIVILEGE_AGENT_AUTHORIZATION_2026-12-04.md
- Peer-reviewed ToolPrivBench: https://aclanthology.org/2026.findings-emnlp.2059/
- AuthBench preprint: https://arxiv.org/abs/2605.14859
- Elastic Least Privilege preprint: https://arxiv.org/abs/2610.40981
- Context-to-Execution Integrity preprint: https://arxiv.org/abs/2607.06000

## 9. Owner decision required before implementation

Approve a new isolated Build236 integration branch using the Build231 baseline and the sequence above, or keep Build230 permission necessity, Build231/233 backup and Build235 capability planning as separate independent candidates for a later integration review.

No source implementation or branch creation should begin until this direction is confirmed.
