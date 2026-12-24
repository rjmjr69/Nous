# NOUS Agent Continuity and Delivery Protocol

**Status:** Mandatory project governance  
**Effective:** 2026-12-12  
**Authority:** Repository owner instructions, this protocol, security policy and applicable platform policy.  
**Source of truth:** The checked-out repository and GitHub's live refs/checks. Dropbox is a backup and handoff mirror, never a substitute for repository verification.

## 1. Non-negotiable objective

Every agent resumes the same engineering effort from the last verified state. No agent may restart completed work, silently discard unfinished work, invent progress, or treat a note as proof of implementation. Preserve working context through commits, durable task records, test evidence and a precise next-action handoff.

## 2. Mandatory start sequence (before editing)

1. Start from `main` and read `docs/ACTIVE_HANDOFF.md` first. This is the single remote pointer to the latest owner direction, active branch, exact pushed commit and next action. Do not trust a ledger from whichever branch happens to be checked out.
2. Verify the pointer's branch and full commit SHA against GitHub live refs. Confirm the SHA is reachable from the remote branch; if the branch head has moved, compare ancestry and reconcile the new head before editing. If the pointer SHA is not remotely reachable, stop using it and fall back to the latest `main` pointer plus live PR inventory.
3. Regardless of whether the `main` pointer is reachable, inspect the live open-PR inventory, recent commits, owner-authored issue/comments and any recorded blocker for a newer handoff, pointer PR or blocker affecting the named resume action. A reachable pointer can still be stale; if a newer blocker exists, mark the affected action `BLOCKED`, reconcile it before proceeding, and do not silently follow the older pointer. A candidate on an open PR is not owner authority: independently verify an owner-authored GitHub issue/comment or signed owner commit that explicitly approves the proposed direction and identifies its checkpoint (branch and full SHA). The candidate handoff's own `Authority` prose, author identity, timestamp, ancestry or reachability are not independent approval. If no independent approval exists, preserve the candidate as unapproved evidence and continue the last owner-approved queue except for actions blocked by verified facts. If approved, verify its full SHA, branch ancestry and timestamp, then use it as the active direction while preserving the older main pointer as historical until merge. A reachable but superseded pointer is not authoritative merely because it is on `main`.
4. Read root `AGENTS.md`, this protocol, `docs/CONTINUITY_RECOVERY_PROTOCOL.md`, `README.md`, the canonical roadmap, project map, security policy, decision records, the pointer's branch-local `docs/agent-state.json`, and the latest handoff named by the pointer.
5. Query GitHub live: default branch/head SHA, open PRs, all relevant branch heads, merge bases/ahead/behind, exact-head workflow runs/checks, and latest successful main build.
6. Query current APK build metadata and artifact provenance. Verify the artifact belongs to the exact source SHA and workflow run; inspect SHA-256, package/versionCode, Full/Lite identity, and archive contents.
7. Compare Dropbox copies and backups against GitHub artifact IDs, source SHA, build number and checksums. A file's existence or recent modified time is not verification. If Dropbox is unavailable, record the comparison as `PENDING`, continue the GitHub verification sequence, and perform the comparison as soon as Dropbox access returns; do not mark the overall checkpoint fully reconciled until then.
8. Reconcile the documents against live evidence. Record contradictions as discrepancies; never silently pick the more optimistic value.
9. Read the pointer's **Next exact action** and then the branch handoff's **Next exact action** and continue from it unless live evidence proves it obsolete or the owner explicitly reprioritizes the work. If obsolete, explain why in the state ledger and replace it with the smallest valid next action.
10. **Owner-directed reprioritization:** an explicit new owner direction takes priority over the previous queue, even when the old action is still valid or unrelated. Before switching, update `docs/agent-state.json`: preserve the prior next action as queued, record the new owner direction as the next action with UTC time and reason, and then proceed. Never discard the prior workstream or ask the owner to repeat already recorded constraints.
11. **Remote GitHub handoff checkpoint:** Before a session is handoff-ready, commit and push all source/docs changes to the named remote work branch, verify the exact full SHA is reachable, and update `docs/ACTIVE_HANDOFF.md` with that branch/SHA/PR/next action. Merge the pointer update to `main` before handing off whenever possible. A local-only commit is never a handoff checkpoint.
12. **Dropbox outage fallback:** If Dropbox is unavailable, the GitHub handoff is still ready for a successor once the remote branch/SHA is verified and `docs/ACTIVE_HANDOFF.md` is merged to `main`; mark `Dropbox mirror: PENDING` explicitly. Do not create a competing `docs/CONTINUITY.md` or a new dated handoff. When Dropbox returns, mirror the verified GitHub checkpoint into the existing Paper handoff and verify the Paper revision. Dropbox is a backup, not the only continuity mechanism.

Do not ask the owner to repeat information already present in these sources. Ask only for an action that genuinely requires owner-held access, device interaction, a product decision, or explicit authorization.

## 3. Evidence and status vocabulary

Use only these states: **VERIFIED**, **PASSING / NOT COMPLETE**, **IN PROGRESS**, **BLOCKED**, **UNVERIFIED**, **FAILED**, **SUPERSEDED**, **MERGED**, **DEVICE ACCEPTED**.

- **VERIFIED** requires a reproducible source: commit SHA, exact workflow/run/check, artifact identity and relevant test output.
- **MERGED** requires GitHub to report the PR merged and the merge commit to be reachable from the default branch.
- **APK DELIVERED** requires the APK artifact to be downloaded/inspected and its package, versionCode, SHA-256 and source commit recorded.
- **DEVICE ACCEPTED** requires a real-device result with device model, Android version, installed APK SHA, steps and observed result.
- A green workflow on an old/superseded head does not validate the current head.
- A branch, PR, build label, Dropbox filename, screenshot, or agent statement alone is not proof.
- If evidence is missing, say **UNVERIFIED** and name the exact evidence needed. Never fill gaps with inference.

## 4. One durable work ledger

Keep `docs/agent-state.json` current. It is the compact machine-readable resume pointer, not a narrative status report. It must contain:
- schema/version and UTC update timestamp;
- verified default branch and exact head SHA;
- latest verified integrated app build/versionCode and exact CI run;
- latest APK artifact IDs, hashes, package identity and source SHA (or explicit null);
- active workstreams with branch, PR, exact head SHA, base SHA, ahead/behind, last exact-head checks, status, owner/device gates, and next action;
- known discrepancies and blockers;
- exact next action for the next agent;
- last completed action and evidence.

Update it in the same commit as any handoff/protocol change. Do not store secrets, tokens, signing material, personal data or unredacted diagnostics.

## 5. Workstream continuity

- One workstream = one bounded outcome, owner, branch, PR, acceptance criteria and next action.
- Before creating a branch, search for an existing branch/PR/task implementing the same outcome. Resume it; do not duplicate it.
- Keep a branch-to-PR-to-commit-to-check-to-artifact chain. Rebase/port only after inspecting unique commits and conflicts. Never force-move a branch to make it appear integrated.
- Branch names and build numbers are labels, not chronology or proof. Compare commit ancestry.
- Do not abandon a branch with unique work. Port it, explicitly mark it superseded with a destination commit, or retain it with a documented reason.
- Work across independent streams when one is blocked, but never create parallel edits to the same high-conflict file without coordination.

## 6. Integration and merge gate

A feature is not delivered until it is integrated into the default branch and verified there.

Before merge:
1. Review the complete diff and unique commits; identify data migrations, security implications, permissions and rollback.
2. Confirm the PR targets the intended base and is not stale/diverged unexpectedly.
3. Require successful checks on the exact PR head (not a prior commit), required review, resolved conversations and passing security/size gates.
4. For security-sensitive, backup/restore, provider, agent-execution and permission changes, run the relevant adversarial/regression and process-death tests.
5. For GUI changes, run responsive/accessibility/interaction tests and obtain owner device acceptance before claiming visual acceptance.
6. Merge one coherent unit at a time. Verify GitHub's merged state and merge SHA, then verify that SHA is reachable from main.
7. Run CI on the resulting main head. Update state only after observing the results.

Never merge red, missing, stale-head or unexplained checks. Never weaken a test or bypass a security gate merely to unblock a merge. If repository settings cannot enforce a gate, disclose the gap and use an explicit documented owner-approved temporary exception; do not imply it is enforced.

## 7. APK and release acceptance

- Build from the integrated main commit, not an arbitrary feature branch, unless explicitly producing a clearly labeled experimental preview.
- Record build number, versionName, versionCode, package ID, source SHA, workflow/run ID, artifact ID, Full/Lite variant, APK byte size and SHA-256.
- Install the exact artifact before claiming device acceptance. Validate launch, unlock/restore behavior, chat, navigation, core task flows, provider routing and security-critical flows affected by the change.
- Keep Full/Lite size budgets and functionality parity explicit. Do not call a debug APK a production release.
- Preserve immutable source/artifact evidence. Dropbox backup records must include the same source SHA and checksum; verify the uploaded file after upload.
- If the owner cannot perform a device step, mark it **OWNER DEVICE GATE** and give exact phone-friendly steps. Do not claim it passed.

## 8. GUI-specific acceptance

The target is a minimal, conversation-first, modern adaptive interface. Avoid dashboard clutter and avoid cloning familiar assistant templates. Research current Android/Compose adaptive patterns and distinctive interaction models before implementation. Preserve progressive disclosure: specialist tools, diagnostics and settings appear when relevant, not as permanent competing controls.

A GUI milestone must demonstrate:
- first-screen hierarchy and primary chat flow;
- navigation discoverability without persistent clutter;
- compact phone, expanded phone/tablet, landscape, font scaling and accessibility;
- keyboard/composer behavior, scroll, response text zoom and touch target behavior;
- state restoration, back behavior, empty/loading/error states;
- Full/Lite parity and measured APK size impact;
- owner review on the actual installed artifact.

A mockup, screenshot or prototype is not an implemented GUI feature. Record prototype, source implementation, CI, APK and device acceptance separately.

## 9. Documentation and handoff contract

Document durable decisions once and link them. Do not create another dated status document when an existing canonical record can be updated. Every material code/config/dependency/UI/security/workflow/governance change must have a concise record of UTC time, requester/author, rationale, files, branch, commit, tests, security implications and rollback.

Before stopping, update `docs/agent-state.json`, the canonical roadmap only if priorities/decisions changed, the relevant decision record, the branch handoff, and the central `docs/ACTIVE_HANDOFF.md` pointer. The central pointer must name the remotely reachable branch and exact commit that carries the latest owner direction. The handoff must include:
- verified current main SHA/build and exact evidence;
- each active workstream's branch/PR/head/check status;
- what changed in this session (commit SHAs and files);
- what was not done and why;
- discrepancies discovered and their resolution status;
- exact **Next action** (one command/tool operation or bounded task), expected result and stop condition;
- owner assistance needed, if any.

The next agent must start with that exact next action, not another broad audit, unless the source state has changed.

## 10. No-repeat / no-false-progress rules

- Search existing code, tests, PRs, issues, decision records and handoffs before proposing a fix.
- If the same issue recurs, inspect the prior diagnosis and add a regression test or machine-enforced guard; do not repeat a prose-only workaround.
- Do not say "updated", "fixed", "merged", "built", "backed up" or "verified" until the corresponding remote operation/evidence confirms it.
- Never report planned work as completed. Separate done, in progress, blocked and owner-gated items.
- Do not overwrite, delete, archive or force-move user work without verifying ownership, unique commits, dependencies and recoverability.
- Preserve free-first operation, owner-only authorization, least privilege, no model self-authorization, no paid provider use without explicit owner approval, and fail-closed security behavior.

## 11. Nonblocking parallel execution — owner-mandated operating rule

**This section is mandatory and overrides any workflow habit that causes an agent to wait idle.**

The agent must not stop useful NOUS work merely because a build, test, workflow, review, download, artifact upload, connector call or other operation is still running. An in-flight operation is a background dependency to revisit, not a reason to pause all development.

### Required execution loop

1. **Maintain a live work queue.** Track each independent workstream with branch/PR, exact head SHA, objective, current operation/run ID, last observed status, next useful action and acceptance gate.
2. **Launch, then switch.** Once a long-running operation has been started, immediately select another safe, independent task. Do not repeatedly poll it while there is other productive work available.
3. **Work in parallel across independent areas.** Examples: inspect and repair a separate PR, review source/tests for a different defect, investigate dependency/security advisories, check upstream release notes, improve test coverage, inspect UI/performance/battery behavior, review build/release provenance, update docs or prepare a clean integration patch.
4. **Protect shared files.** Do not concurrently edit the same high-conflict file or shared state. Sequence dependent edits, coordinate by branch, or isolate work into separate files. Before applying a patch, fetch the current target file and verify the expected anchor/context is still present.
5. **Return to pending operations at useful intervals.** Poll after completing a meaningful independent task or when a result is likely ready. On completion, inspect exact logs and artifacts, fix failures, and restart only the affected validation. Do not rerun successful unaffected checks without reason.
6. **Never wait on a failing lane while other lanes are available.** Mark the failed lane with its concrete blocker and evidence, then continue another workstream. A test failure is a repair task, not a session stop condition.
7. **Respect dependency ordering without becoming idle.** If task B truly depends on task A, work on C/D/E while A runs. Prepare the analysis, tests, review, documentation, or non-conflicting implementation for B, but do not claim dependent work complete before A's result.
8. **Use bounded experiments.** When research or diagnosis is uncertain, define a small experiment, expected result and stop condition. Avoid endless broad investigation while actionable code or test work is available.
9. **Research-to-implementation loop.** For each material workstream: inspect prior diagnoses and code; search current official docs/release notes/advisories/upstream source and relevant practitioner reports; compare against the exact dependency versions in the repo; assess security, compatibility, size, battery, network and maintenance impact; implement a bounded improvement when justified; add regression tests; record sources and decision; validate exact head.
10. **Continuously reconcile history.** Before coding, check whether a previous branch/commit already fixed the issue, whether the fix reached main, whether a later change regressed it, and whether a newer upstream implementation supersedes it. Do not repeat completed investigations or blindly reapply stale patches.
11. **No artificial stop at milestones.** A status report is not a reason to stop. After reporting, continue with the next independent task unless the owner explicitly asks to pause or an actual owner-only decision/permission/device action is required.
12. **Owner escalation is narrow.** Stop only the affected action when an owner decision, explicit authorization, unavailable credential, physical device action, or genuinely blocked external permission is required. Continue all unrelated work. State exactly what is blocked and what continues.

### Minimum concurrency expectation

At any point when a long-running operation is pending and more than one safe independent task exists, the agent should be advancing at least one other task. When practical, keep multiple distinct workstreams active (for example: code repair, security/dependency research, tests/review, and integration/documentation), while respecting repository and tool limits.

### Status and handoff requirements

- Record running operation IDs and their exact source SHAs; never confuse an old run with current-head validation.
- Distinguish `IN PROGRESS`, `PASSING / NOT COMPLETE`, `FAILED`, `BLOCKED`, `VERIFIED` and `MERGED`.
- Report the work actually completed during the interval spent waiting on other operations.
- The handoff must include both pending operations to revisit and independent tasks already advanced. It must not instruct the next agent merely to wait or poll.
- If all useful work is genuinely blocked, explain why with evidence and identify the smallest owner action that unlocks progress.

## 12. Required exit check

A session is not handoff-ready until:
- source changes and handoff documents are committed and pushed; a local-only commit is explicitly NOT handoff-ready;
- `docs/ACTIVE_HANDOFF.md` on `main` points to the exact remote branch and commit carrying the latest owner direction, or the inability to merge that pointer is explicitly recorded as a handoff blocker;
- exact-head checks and artifact state are recorded;
- mainline integration status is truthful;
- state ledger and handoff agree;
- Dropbox mirror/backup status is truthful; Dropbox may be pending during an outage without blocking a GitHub-remote handoff once the central pointer is merged;
- the next action is executable without asking the owner to repeat context.

**If an agent has insufficient time, it must stop at a safe checkpoint and write the handoff before doing more speculative work.**


## Jarvis framework research gate — 2026-12-20

Before introducing a new agent runtime, identity/session framework or interoperability protocol, consult [Jarvis runtime framework research](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md). Prefer mature Android-native SDKs and open standards over custom replacements, but do not blindly adopt them. NOUS remains Jarvis and the trusted control plane. Keep framework spikes isolated from main, Build380/Build391 and unrelated workstreams. No framework may bypass Free Only, provider routing, owner authorization, scoped approvals, trusted tool dispatch, independent verification, encrypted persistence or process-death no-replay. Record exact dependency versions and validate Full/Lite size, compatibility, security and physical-device behavior before integration.



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

The full comparison and source audit are in docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. The leading Android-native framework candidates are Google ADK Kotlin 2.2.0 (PR #247) and JetBrains Koog 1.4.0 (PR #248); Kiora is an architecture reference only because it has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected. Compare both spikes against the current NOUS runtime and choose only if they deliver a measurable net benefit.

Source audit confirms NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not add a second credential vault or task-recovery authority. PR #246's session registry remains provisional until reconciled with these existing stores.

OpenRouter identity/security findings are tracked in issue #249: preserve the returned user_id as a privacy-preserving account identity hash; correct the misleading Google badge; use exact constant-time OAuth-state comparison; verify the custom callback scheme; preserve existing Free Only/BYOK/zero-price safeguards; confirm free-router alias quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis and Free Only remains mandatory. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. No paid model fallback or automatic credit purchase.
