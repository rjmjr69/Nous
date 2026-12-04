# NOUS Universal Assistant Roadmap

**Last updated:** December 4, 2026  
**Product direction:** Everything a personal assistant should be able to understand, coordinate or safely execute—"think big in a small package." Keep the Android app lightweight, free-first/local-first and owner-controlled.

## Product pillars

1. **Universal assistant:** one conversational entry point for research, planning, communication, device workflows and task execution.
2. **Real task execution:** typed tools, durable jobs, observable outcomes, retries and recovery—not just text that claims work was done.
3. **Modular add-ons:** declarative, permission-scoped integrations and workflows; AI may propose them but cannot approve or privilege itself.
4. **Persistent knowledge:** encrypted Research Workspace, provenance-aware sources, project memory and recoverable owner-controlled backups.
5. **Universal routing:** provider-neutral catalog, free-only routing, explicit paid authorization, tool calling and transparent provider/model diagnostics.
6. **Trust and safety:** immutable user intent, untrusted observation provenance, least privilege, exact approval, trajectory verification and audit records.
7. **Efficiency:** small APK, minimal dependencies, local capabilities first, bounded storage/network/battery use and no paid provider use without explicit consent.

## Verified build baseline and current branches

| Build | Branch | Version | State |
|---|---|---|---|
| 225 | feature/build225-agent-job-store-integrity | 1.10.179 / code 225 | Verified baseline; 268 tests passed; CodeQL and Android Lint completed |
| 226 | feature/build226-openrouter-endpoint-routing | 1.10.180 / code 226 | Blocked: compressed patch trailer/ISIZE mismatch; no source patch safely applied |
| 227 | feature/build227-action-provenance-envelope | 1.10.181 / code 227 | Full CI passed; APK generated; physical-device acceptance pending |
| 228 | feature/build228-encrypted-research-workspace | 1.10.182 / code 228 | Full CI passed; APK generated; real-device migration and portable export/import pending |

Build227 APK SHA-256: b224f30315f1397443972ea538def0e583b2d3390876b1bae578b1f536a644cb.  
Build228 APK SHA-256: d837f77e652f09815be980cbe911d790346e0f0545531dfed69b7752b751933b.

Dropbox archival of the latest Build227/228 artifacts remains pending. CI verification is not physical-device acceptance.

## Near-term build sequence

### Build226 — OpenRouter endpoint-aware Free Only routing

**Status:** Blocked by malformed compressed patch metadata. The decoder reaches the DEFLATE end marker but the stored uncompressed-size trailer does not match the decoded payload. The recovery path correctly fails closed; do not weaken CRC/ISIZE checks to force application.

Next:
- Regenerate the source patch from a clean verified baseline.
- Add a pinned SHA-256 for the uncompressed patch, zero-fuzz application and source validator.
- Enforce provider endpoint allowlists, no paid fallback, max_price zero and explicit paid-use authorization.
- Fail closed when no eligible free endpoint exists.

### Build229 — Trusted Intent Lock and Observation Trust Boundary

**Next priority; design grounded in the December 4 device-agent security research.**

- Freeze the original user request in host-owned task state before model planning.
- Bind plans, jobs, tools and approvals to the immutable task-intent identifier/hash.
- Classify accessibility nodes, screenshots/OCR, notifications, clipboard, app content, web pages and tool outputs as untrusted observations by default.
- Record source app/package, UI surface, visibility, timestamp, content hash and sensitivity.
- Prevent observed content or model-generated summaries from silently changing the task goal.
- Keep shell execution out of model-facing production tools; add static guards against arbitrary ADB/OS command sinks.
- Add negative tests for task-goal drift, multi-turn escalation, low-salience instructions and poisoned UI/tool observations.

### Build230 — Permission Necessity Broker

- Bind permission requests to the exact task step, package, capability, data type, scope and duration.
- Distinguish required from optional permissions.
- Model may explain/recommend but cannot grant permissions or authorize itself.
- Owner confirmation remains authoritative; changed scope invalidates approval.
- Add over-granting and false-refusal metrics.

### Build231 — Trajectory Verifier and Outcome Taxonomy

- Deterministic host checks for package identity, target, recipient, permission scope, approval binding and final state.
- Contextual judge only for ambiguous cases; never an authority.
- Track exposed/unexposed, executed, partial, defended, stalled, run failed and unverified outcomes.
- Record unauthorized side effects independently of task completion.
- Verify the actual final state before reporting success.

### Build232 — Multi-turn and Screen-Perception Red-Team Suite

- Four-turn escalation and low-salience prompt injection.
- Accessibility-tree metadata, hidden text, screenshot overlays and TOCTOU swaps.
- Notifications, messages, calendar/contact records, webpages and tool-output injection.
- Cross-app data transfer via typing, clipboard, share sheet and URI grants.
- Permission over-granting and nested-workflow scope expansion.
- Repeat runs and condition results on whether the malicious content was actually observed.

### Build233 — Portable encrypted Research Workspace backup/restore

- Owner-authorized encrypted export/import.
- Passphrase or separately protected recovery key; no silent cloud key export.
- Validate integrity, version migration and rollback behavior.
- Test device replacement, Keystore invalidation and restore failure.
- Never erase unreadable ciphertext automatically.

### Build234 — Device-control command boundary audit

- No model-facing arbitrary shell execution.
- Typed Android APIs and narrow host operations only.
- Static scans for Runtime.exec, ProcessBuilder, adb shell and unsafe command construction.
- Negative tests for argument injection and tool capability escalation.
- Development-only shell access must not enter production APK registration.

## Parallel workstreams to preserve

- Build206 capability-aware task intake and capability-gap integration.
- Build207/208 Research Workspace and source intelligence.
- Build209/214/215 OpenRouter provider-neutral catalog, tool loop and diagnostics.
- Build210/212 encrypted backup/restore.
- Build216/217 free-only and security hardening.
- Build223 Agent Task Center.
- Build224 durable agent jobs and WorkManager wake/reconciliation.
- Build225 job-store integrity.
- Build226 endpoint routing.
- Build227 action provenance.
- Build228 encrypted Research Workspace.

Do not let one hardening task freeze feature work. Use independent branches, one writer per branch, and integrate only after base/head comparison and CI.

## Research and development rules

Every chat and branch must read docs/NOUS_RESEARCH_STANDARDS.md before research or code changes. The standard requires:
- primary standards, official docs, peer-reviewed papers, preprints, university labs, source code, issues/PRs, industry/manufacturer material and practitioner/community posts;
- reading linked source material and relevant comments, not only search snippets;
- preserving low-profile and contradictory evidence as leads and verifying it;
- explicit evidence classes, limitations and confidence;
- tests and implementation consequences for material findings.

Current research reports:
- docs/NOUS_RESEARCH_REPORT_MOBILE_AGENT_EXFILTRATION_AND_TRAJECTORY_TESTING_2026-12-04.md
- docs/NOUS_RESEARCH_REPORT_AGENT_SECURITY_AND_DEVICE_TRUST_2026-12-04.md

## Release gates

1. Source validator and patch integrity.
2. Kotlin/Android compilation.
3. Complete unit test task and targeted security regression tests.
4. CodeQL and Android Lint.
5. APK versionCode/versionName, size and SHA-256 verified.
6. Source and diagnostics archives stored with provenance.
7. Physical-device acceptance for permissions, lifecycle, encryption migration, background jobs and actual UI behavior.
8. Release signing only after owner-approved key custody and protected CI secrets.


## Build229 opened

Branch feature/build229-intent-observation-boundary is now created from the verified Build227 baseline, target 1.10.183 / code 229. This is a design-only step; no runtime source changes or APK are claimed. The design and test plan are in that branch. Next: audit actual Build227 source, write failing tests, implement the intent lock and observation provenance boundary, then run full CI.
