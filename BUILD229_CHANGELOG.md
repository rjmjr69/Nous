# Build229 Changelog — Trusted Intent and Observation Boundary

**NOUS 1.10.183 / versionCode 229**

- Added host-created task intent lock bound to original user request, task ID and owner session.
- Replaced planner-generated task IDs with host-generated UUIDs in the orchestrator.
- Blocked plan-goal drift before tool execution.
- Passed the latest user-authored chat turn into the OpenRouter tool execution runtime.
- Suppressed tool availability when no bounded original user intent exists.
- Added metadata-only observation envelopes with content hashes, source classification and parent lineage.
- Prevented model summaries from upgrading untrusted source material.
- Captured verified external tool output provenance.
- Added a static production-source audit against general-purpose shell/process execution.
- Added negative tests for intent drift, owner/session binding and observation trust.

**CI:** Run #653 pending; previous #639 compile failure was corrected in the patcher. Not yet verified.
