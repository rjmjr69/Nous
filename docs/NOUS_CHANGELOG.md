# NOUS — Engineering Change Log

This is the permanent, append-only record of meaningful project changes. Keep detailed implementation notes here or link to the relevant build/PR/commit.

## Required entry format

Every meaningful change must record:

- **Timestamp:** ISO 8601 with timezone (also record UTC when practical).
- **Changed by:** Human owner, AI assistant/agent, or named contributor. Never attribute an AI-generated change to the owner.
- **Requested/approved by:** Record the owner when the work was owner-directed; distinguish request/approval from implementation.
- **Area:** App, routing, security, backup, UI, docs, build/CI, integration, etc.
- **What changed:** Concise factual description.
- **Why:** User need, defect, security issue, maintenance reason, or roadmap objective.
- **Files/components:** Main affected paths or components.
- **Verification:** Tests, build/run link, APK details, device validation, or explicitly “not yet verified”.
- **Status:** Implemented, tested, device-verified, pending, reverted, or superseded.
- **Related references:** Commit, PR, issue, workflow, build history, roadmap, conversation archive.

## Attribution rules

1. **Changed by** identifies who actually made the change (for example, “ChatGPT AI coding assistant” or a GitHub contributor identity), not who requested it.
2. **Requested/approved by** identifies the person who directed or authorized it.
3. If the actor cannot be verified, say “Unknown — attribution not verified”; do not guess.
4. For automated changes, identify the workflow/bot and the human or agent who initiated it when known.
5. Preserve original entries. Corrections are new entries that link to the corrected entry; do not silently rewrite history.

## Timestamp rules

- Use ISO 8601, including an explicit timezone offset; prefer an IANA timezone label alongside it.
- Record both local time and UTC where available.
- Use the actual time the change was made/committed, not the time it was later documented.
- For historical changes whose exact time is unavailable, use the known date and mark time as “not recorded”.
- Git commit timestamps and workflow timestamps are authoritative for repository/build events; conversation timestamps are evidence for requests and decisions.

## Entry template

```markdown
### YYYY-MM-DD — Short change title
- **Timestamp:** YYYY-MM-DDTHH:MM:SS±HH:MM (IANA zone); UTC: YYYY-MM-DDTHH:MM:SSZ
- **Changed by:** Name/role
- **Requested/approved by:** Name/role or “not applicable”
- **Area:**
- **What changed:**
- **Why:**
- **Files/components:**
- **Verification:**
- **Status:**
- **References:**
```

---

## Initial governance entry

### 2026-12-02 — Establish timestamped change attribution and conversation knowledge archive
- **Timestamp:** 2026-12-02T04:11:38-05:00 (America/New_York); UTC: 2026-12-02T09:11:38Z
- **Changed by:** ChatGPT AI project assistant (documentation contributor)
- **Requested/approved by:** NOUS project owner; explicitly requested timestamped changes, reasons, authorship, and consolidation of prior project conversations.
- **Area:** Project governance, documentation, continuity.
- **What changed:** Establishes this append-only engineering change log and its required metadata/attribution rules. A companion conversation archive is being introduced to consolidate accessible NOUS discussions, ideas, decisions, constraints, experiments, and unresolved work.
- **Why:** Prevent loss of important project decisions across separate ChatGPT chats; make every meaningful change traceable and explain why it happened and who made it.
- **Files/components:** docs/NOUS_CHANGELOG.md; docs/NOUS_CONVERSATION_ARCHIVE.md; documentation index and master handoff.
- **Verification:** Repository file creation/update and commit SHA to be recorded after GitHub confirms the writes. This entry is not considered committed until verified.
- **Status:** Documentation change in progress at time of entry; repository commit confirmation pending.
- **References:** docs/NOUS_START_HERE.md; docs/NOUS_MASTER_HANDOFF.md; docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md.
