# NOUS Integration and Acceptance Policy

**Effective:** 2026-12-12 UTC  
**Applies to:** all NOUS contributors, coding agents, reviewers, CI workflows, and release operators.  
**Authority:** root `AGENTS.md`, the Agent Continuity Protocol, this policy and live GitHub evidence.


## Current forensic checkpoint — 2026-12-15 21:20 UTC

Live main observed: `27f67fe9cda5bda80f819c47f03185b89676bc6b`. Docs hygiene `49650001823`, Continuity Gate `49650001652` and Recovery Snapshot `49650001722` all passed on this SHA. The preceding checkpoint `49b36ec9867ed29958ef9ddcb404deb343889aa0` initially failed Continuity because the process_registry omitted job identifiers; the ledger was repaired and the gate passed on `27f67fe9cda5bda80f819c47f03185b89676bc6b`. Build378 / 1.10.324 / versionCode 378 / source `b3f969c62f8faea92257b52856cb43a7dbda673f` remains the latest verified integrated app build; no Build379 APK is verified.

Five PRs remain open: #195, #199, #200, #201 and #203; #202 is closed/superseded. Their current heads are recorded in `docs/ACTIVE_HANDOFF.md`. Their ahead/behind comparisons against `27f67fe9cda5bda80f819c47f03185b89676bc6b` are #195 521/46, #199 117/53, #200 147/53, #201 92/53, #203 63/53. All 158 inline review threads are resolved, but latest review submissions are COMMENTED with zero approvals on current heads. Branch-protection settings could not be read through this integration (403); verify required approvals in GitHub before merge. No current PR head has matching exact-head CI; ancestor-SHA results are historical only. No PR is merge-ready.

PR #200 remains the first integration candidate because #195 lacks its shared credential writer fence. A new #200 repair marks both credential domains unverified when the primary encrypted commit and compensating rollback both fail; exact-head validation is pending. PR #201 also has a new finite-timeout validation repair; exact-head CI and Windows runtime validation are pending. Continue independent review/repairs on #199 and #203 while builds run. Dropbox's current source/documentation mirror and physical ARM64 acceptance remain separate release gates.

## The non-negotiable definition

A change is not complete because it was coded, committed, documented, or passed CI on a feature branch. It is complete only at the level of evidence achieved:

| State | Required evidence | Claim permitted |
|---|---|---|
| Implemented | Changed source at exact branch + SHA | Implemented on branch |
| Branch-verified | Applicable CI passed on exact head SHA | Branch CI passed |
| Reviewed | Blocking findings resolved on same SHA | Reviewed |
| Merged | PR merged; GitHub merge SHA recorded | Merged to main |
| Mainline-verified | Main workflow passed on merge SHA | Integrated and mainline-verified |
| Artifact-verified | Mainline artifact tied to SHA; metadata/checksum inspected | Build artifact verified |
| Device-accepted | Physical device + OS + owner inspection recorded | Owner/device accepted |

The word **integrated** is reserved for merged code whose post-merge mainline validation passed. If a later state is missing, say exactly which state is missing.

## Required evidence before merge

- Live comparison to current main, including ahead/behind, merge base, unique commits, changed files, and overlapping PRs.
- Dependency order and conflict review. Never merge overlapping vault, authorization, backup, persistence, or other state-machine work as independent PRs.
- All blocking review comments resolved or explicitly dispositioned with rationale.
- Exact-head CI after the last commit. Any subsequent commit invalidates prior CI and artifacts.
- Application/build-input changes: Full/Lite unit tests, lint, R8/minification, APK assembly, strict size budgets, source checks, SBOM/evidence, and targeted security/process-death tests as applicable.
- Documentation-only changes: once the docs-hygiene workflow is merged to main, require its check. Until then, run its checker and tests locally on the exact docs PR head; do not claim the hosted docs gate is active.
- Workflow-only changes: validate YAML, triggers, permissions, action pinning, least privilege, and affected workflow behavior.
- UI changes: prove the modified composable is used by the active screen and verify navigation, overflow, keyboard-open behavior, window resizing, accessibility, and state restoration.
- Final diff inspection and a rollback path.

## Required evidence after merge

1. Record PR number, merge timestamp, merge SHA, and changed application version metadata when applicable.
2. Verify the appropriate workflow on the exact merge SHA:
   - Application/build-input changes: Android CI must pass.
   - Documentation-only changes: docs-hygiene check must pass on the merge SHA once available.
   - Workflow-only changes: the changed workflow's applicable validation must pass on the merge SHA.
   A skipped, absent, cancelled, or stale applicable run is not a pass.
3. If the required mainline check fails, stop further feature merges. Repair or revert; rerun on the resulting main SHA.
4. For application/build-input changes, inspect mainline artifacts. The embedded/source manifest SHA must match main. Record run ID, artifact ID, Full/Lite filename, package ID, versionName, versionCode, size, SHA-256, and signing type.
5. For docs-only or workflow-only changes that do not alter APK inputs, record APK inspection as not applicable; do not trigger an unnecessary APK rebuild.
6. Physical device acceptance is a separate gate for user-visible behavior. Record device model, Android version, installed APK variant/hash, tested paths, and result.

## CI evidence integrity

- Freeze the branch during exact-head validation.
- Do not reuse a successful run from an earlier SHA, another PR, a prior build, or a different main commit.
- A cancelled run is neither a code failure nor a pass.
- Distinguish infrastructure failures from application test failures.
- A branch-only artifact cannot be delivered as a mainline build.
- If branch protection does not require the checks, report that governance gap. Never imply a workflow alone blocks a merge.

## Documentation and handoff

Every material change must have one durable record containing UTC date/time, branch, exact SHA, requester/author, what/why, affected paths, verification evidence, state reached, security impact, and rollback. Use one living Dropbox Paper continuation handoff, not one new handoff per agent/session. The handoff must begin with live main SHA and UTC audit time, list actual open/queued/running work, exact branch heads and last valid checks, unresolved blockers, failure diagnoses and the single next concrete action per workstream. Update the Project Control Center's top summary and Build History only when a verified build/integration state changes. A new agent resumes from that pointer and must not repeat settled investigations unless live evidence contradicts them. An explicit owner reprioritization supersedes the previous next action; preserve the old action in the queue and update `docs/agent-state.json` before switching. If Dropbox is unavailable, the GitHub state ledger is the durable fallback; commit it and reconcile it into the existing Paper handoff when Dropbox returns. Do not create competing handoff files.

## Release and backup gate

A release requires a signed version tag, versionCode/versionName increment, exact-main validation, Full and Lite APKs, SHA-256 manifest, SBOM, source archive, known-issues/upgrade notes, and explicit release authorization. Dropbox is current only after the exact artifacts have been uploaded and Dropbox metadata and checksums independently verified. Debug/test APKs must be labelled as such and never described as release-signed.

## Known current governance gap

The connected GitHub integration does not expose a branch-protection mutation action. The repository owner must configure required checks, stale-review dismissal, required conversation resolution, and admin bypass policy in GitHub settings. Until verified, checks are evidence but are not a guaranteed merge barrier.


## Additional acceptance policy — Jarvis framework integration (2026-12-20)

A framework integration is not accepted merely because it compiles. The Jarvis product and NOUS trusted control plane must remain authoritative. The framework must not bypass Free Only, provider routing, owner permissions, exact-action approvals, allowlisted tools, independent verification or no-replay recovery. Validate exact-head Full/Lite builds, DEX/APK size, dependency conflicts, license/SBOM/OSV, encrypted session persistence, malicious tool-description handling, process-death behavior and physical-device performance. Keep the existing runtime until an isolated spike demonstrates a net benefit.

Research baseline and staged gates: [Jarvis runtime framework research (2026-12-20)](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md)



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.
