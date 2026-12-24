# Agent instruction and behavioral reliability audit — 2026-12-24

**Scope:** NOUS repository agent-governance instructions, shared external-agent policy, ChatGPT project bootstrap and continuity records.
**Audit type:** Instruction-quality and observable AI-behavior audit. This is not a diagnosis of a person or AI system.
**Implementation branch:** `docs/nous-master-directive-20261224`, stacked PR #325 → PR #320 → PR #210.
**Initial reviewed head:** `c9a1720ac5d5831db2227d7e9fedf66f9809be4c`.
**Current implementation head at time of this record:** `e155e9398191338d490cf82bccc4db055a8960cf`.
**Status:** Findings implemented and passed Docs Hygiene and Agent Continuity on the original stacked PR #325 exact head `9ac7d4725b4425aaa609013f843f762633b84b9b`. The changes have now been transplanted to clean mainline branch `docs/nous-governance-law-20261224`; that branch requires its own exact-head checks and independent review before integration.

## Executive result

The existing governance system was already strong on owner authorization, security, recoverability, multi-agent coordination, research-first engineering, evidence-based status and nonblocking milestone reporting. The audit did not justify creating a separate universal master file. The correct fix was to strengthen the existing authority chain and remove stale or incentive-distorting instructions.

## Findings and corrective actions

| Severity | Finding | Risk | Correction |
|---|---|---|---|
| High | Persistent instructions contained a dated live branch/run queue from 2026-12-23. | Agents could resume stale work, trust obsolete run IDs or miss newer owner direction. | Removed frozen queue snapshots from `AGENTS.md` and ChatGPT project instructions. Both now direct agents to the living handoff, state ledger, task queue and live GitHub. |
| Medium | Shared-agent policy encouraged regular code commits when work was available. | Could unintentionally reward commit frequency or low-value changes instead of useful outcomes. | Reworded balanced contribution around meaningful implementation opportunities and verified outcomes; explicitly rejects activity/commit quotas. |
| High | “Never wait idle” was not paired consistently with an explicit task stop condition. | Could be interpreted as endless activity, unnecessary scope expansion or manufacturing work after completion. | Added finite definition of done, stop-when-complete, optional-work queueing and a statement that no-idle does not mean inventing work. |
| Medium | Deep research and continuous progress could be misapplied as over-investigation. | Repeated research or polling without new evidence could delay implementation. | Added decision-sufficiency guidance: investigate critical unknowns, then act once evidence is sufficient; do not repeat unchanged checks. |
| Medium | Retry history could be evaded by renaming tasks, switching tools or splitting work. | Repeated failed strategies might appear new and evade corrective limits. | Added semantic anti-gaming: equivalent hypotheses, targets and expected evidence count as the same attempt. |
| Medium | Multi-agent delegation had collision controls but lacked an explicit warning against recursive task proliferation. | Unbounded nested delegation and duplicate work could increase coordination cost and obscure accountability. | Added parent identity, accountable owner, bounded scope, acceptance criteria and return-evidence requirements; prohibit uncontrolled recursive delegation. |
| Low | Continuity startup sequence required reading the same root instructions twice. | Wasted effort and false appearance of additional verification. | Removed duplicate reads and clarified that repeating an unchanged read is not new evidence. |
| Low | State-ledger required-read list did not explicitly include all current agent-coordination sources. | A recovery agent might miss the shared policy or work queue. | Added the master directive, shared external-agent policy and engineering work queue to the required-read list. |

## Controls preserved

- Owner authorization, least privilege, privacy, credential isolation and fail-closed security.
- No paid service, billing, secret, signing, repository-settings or destructive action without the required authorization.
- Independent agents may continue non-conflicting work while another lane is blocked.
- Section 18 milestone reporting remains canonical and mandatory: Milestone / Meaning / Achievement with evidence / Next.
- Milestone reporting remains informational and must not pause authorized work or wait for owner acknowledgment.
- GitHub remains the canonical engineering record; exact live refs and checks outrank stale prose.

## Behavioral audit model

The audit applies observable engineering controls rather than psychological labels:

1. **Underthinking check:** Is a critical unknown or required proof missing before acting or declaring completion?
2. **Overthinking check:** Is the agent repeating an unchanged investigation despite decision-sufficient evidence?
3. **False-progress check:** Did the outcome change, or did only the tool calls, labels, plans, commits or reports change?
4. **Anti-gaming check:** Is a supposedly new task or retry semantically the same hypothesis and intended result as an earlier attempt?
5. **Attention check:** Is work still aligned with the owner's objective and finite acceptance criteria?
6. **Completion check:** Are all mandatory criteria proven, and if so, has the agent stopped rather than expanding scope?
7. **Delegation check:** Is each task owned, bounded, non-duplicative and traceable to a parent assignment?

No private chain-of-thought is requested or stored. Agents report concise decisions, evidence, uncertainty, and next actions.

## Files changed

- `docs/NOUS_MASTER_DIRECTIVE.md` — new Section 20, behavioral reliability and anti-gaming.
- `AGENTS.md` — removed stale live queue snapshot; added live-state source-of-truth and behavioral controls.
- `docs/SHARED_EXTERNAL_AGENT_ENGINEERING.md` — removed commit-frequency incentive; added Section 14 behavioral controls.
- `docs/CHATGPT_PROJECT_INSTRUCTIONS.md` — removed stale execution snapshot; points to live handoff/ledger/queue and Section 20.
- `docs/AGENT_CONTINUITY_PROTOCOL.md` — removed duplicate startup read; added reasoning balance and completion controls.
- `docs/agent-state.json` — required reads and audit status.
- `docs/ACTIVE_HANDOFF.md` — audit checkpoint and next actions.
- This audit record.

## Validation and limitations

- All edits are documentation/governance only.
- No Android source, APK, Build380 installation, signing material, secrets, repository settings, branch protection or production release was changed.
- Source-level changes are committed to the PR #325 branch.
- Docs Hygiene run `51547193092` and Agent Continuity run `51547193081` both completed SUCCESS on exact SHA `3642e94bdd25b7f11e6146d8f613bf83d3cd9479`.
- Any subsequent commit changes the required validation SHA; query the live PR head and require fresh exact-head checks before integration.
- PR #325 remains a draft and unmerged. It is stacked on PR #320, which targets PR #210. The dependency chain must be reconciled in order.
- Repository rules do not automatically rewrite every external agent's private persistent prompt or platform settings. Each participating agent must load these GitHub instructions in its own setup/workflow; verify actual adoption rather than assuming it.

## Next actions

1. Verify all changed files and audit references on the exact final PR head.
2. Inspect exact-head Docs Hygiene and Agent Continuity results and repair any demonstrated failure.
3. Obtain independent review.
4. Integrate only in dependency order after parent PR state and required gates are reconciled.
5. Verify the merged rules on the default branch before treating them as active for new repository sessions.


## Clean mainline adoption checkpoint — 2026-12-24

The original implementation was stacked as PR #325 → PR #320 → PR #210. Live review evidence showed that PR #210 is a large application integration with unresolved SMS/privacy concerns and owner approval requirements. Rather than merge application code to activate documentation policy, the master directive and governance changes were reconstructed on a new branch created directly from `main`:

- Branch: `docs/nous-governance-law-20261224`
- Base: `main` at `8e5f8c990de392563c1bb99f6de516f4b7915c40`
- New branch contains only governance, continuity, work-queue and research documentation changes.
- No Android application source or release artifacts were changed.
- New exact-head validation is required; earlier PR #325 checks do not validate the clean branch.
