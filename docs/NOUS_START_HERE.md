# NOUS Documentation — Start Here

This folder contains the project continuity, planning, decision, and audit records.

1. **[Master Project Handoff](NOUS_MASTER_HANDOFF.md)** — read first at the start of every new development chat; verify live GitHub state before acting.
2. **[Universal Assistant Vision and Roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)** — product vision, phases, architecture, and non-negotiable principles.
3. **[Build and CI History](NOUS_BUILD_HISTORY.md)** — chronological build outcomes, workflow links, APK hashes, tests, and caveats.
4. **[Consolidated Conversation Archive](NOUS_CONVERSATION_ARCHIVE.md)** — project ideas, requirements, decisions, experiments, and unresolved questions consolidated from accessible prior NOUS discussions. This is a knowledge digest, not a verbatim transcript export.
5. **[Engineering Change Log](NOUS_CHANGELOG.md)** — timestamped record of what changed, why, who changed it, who requested/approved it, and how it was verified.

The engineering source of truth also includes the repository-root file NOUS_PROJECT_BLUEPRINT.md.

## Required documentation practice

- Every meaningful source, configuration, workflow, or documentation change must have a change-log entry with timestamp/timezone, changed-by attribution, requester/approver, reason, affected files, verification, status, and related commit/build.
- Update the build history for build/CI/APK events.
- Update the handoff and roadmap when project state or priorities materially change.
- Add newly recovered conversation ideas to the conversation archive, with date/source and status (accepted, proposed, deferred, implemented, rejected, unresolved).
- Preserve historical entries; append corrections rather than silently rewriting history.
- Never store API keys, OAuth tokens, passwords, keystore data, or signing-secret values in project documentation.

- [Performance, APK size and modular delivery strategy](NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md) — measured APK footprint, compression research, optional feature delivery and optimization plan.


## Continuity and history
- [Master handoff](NOUS_MASTER_HANDOFF.md) — current branches, verified builds, signing and next actions.
- [Conversation archive](NOUS_CONVERSATION_ARCHIVE.md) — consolidated project ideas, earlier requirements and recovered history (not a verbatim transcript export).
- [Build history](NOUS_BUILD_HISTORY.md) — workflow runs, tests, APK hashes and signing fingerprints.
- [Changelog](NOUS_CHANGELOG.md) — timestamped changes, reasons and contributors.
- [Universal assistant roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md) — phases and milestones.
- [Performance and size strategy](NOUS_PERFORMANCE_AND_SIZE_STRATEGY.md) — Android prior art, compression, modular delivery and APK measurements.

- [Trusted agent execution design](NOUS_AGENT_EXECUTION_DESIGN.md) — provider-neutral planning, typed tools, approval, recovery and verification.

## Build206 capability catalog — December 4, 2026

Build206 is CI-verified at 1.10.160 / versionCode 206 on feature/build206-capability-manager. Capability-gap analysis now reads the real trusted AgentToolRegistry, carries cost/connections/permissions and informs task-plan validation. Run #643 passed 167 tests, CodeQL and Android Lint. APK SHA-256: e8b9562f38d4cbe0efbcfc022f84af403686658e6f630bddcdaec08bbf30086c. Dropbox archive paths are in docs/NOUS_BUILD206_STATUS.md.

Before any research or implementation, read docs/NOUS_RESEARCH_STANDARDS.md. The capability catalog is a host-owned diagnostic; it is not an owner approval system and does not yet include a user-facing Capability Explorer.
