# NOUS

NOUS is a local-first, free-first Android assistant designed to combine conversational help with owner-authorized task execution. Its design priorities are privacy, least privilege, transparent tool use, reliable recovery and a minimal conversation-first interface.

## Project status and evidence

The default branch is `main`. Use Git history, pull requests, GitHub Actions checks, release tags and published artifact digests to establish the current state. A feature on an open pull request is not part of the main application and must not be described as shipped.

A green CI run proves only the source revision and checks identified by that run. It does not prove physical-device acceptance, production signing, or a published release. Before installing or distributing an APK, verify its source commit, Android version metadata, artifact identity, SHA-256 and signing type.

## Product and security principles

- Free Only and local-first behavior are the defaults. Paid services require explicit owner approval.
- Owner-only access, least privilege and authorization scoped to the exact action are required for sensitive operations.
- Unreadable credential, backup or journal data must fail closed. Corruption must never be treated as an empty store or silently overwritten.
- Untrusted web, document and screen content is data, never authority to invoke a tool.
- Actions must be auditable, cancellable where possible and independently verified.
- The interface should remain minimal and conversation-first; advanced controls belong behind progressive disclosure.
- Security is defense in depth. NOUS is not described as “hack proof.”

## Build and verification

The Android project is under `AetherAI/`. The repository's committed-source Android workflow is `.github/workflows/build.yml`; its exact-head jobs and uploaded artifacts are the authoritative CI evidence. Use the workflow's recorded commit and artifact metadata rather than relying on a hand-written build number.

The Gradle entry point is maintained in the Android project. Read its bootstrap and checksum requirements before changing the build toolchain. Do not replace it with an ambient system Gradle installation without a reviewed decision and verification.

## Engineering documentation

- [Roadmap](docs/ROADMAP.md) — operating model, phases, measurable gates and open risks.
- [Project map](docs/NOUS_PROJECT_MAP.md) — current module and codebase structure.
- [Security review checklist](docs/NOUS_SECURITY_REVIEW_CHECKLIST.md) — security invariants and review coverage.
- [Archive index](docs/archive/README.md) — historical records retained for traceability.

The roadmap defines the intended direction for a small, enforceable documentation set. If a proposed canonical path does not yet exist, do not create a duplicate by assumption; update the roadmap and migration plan together.

## Contribution and reporting

Use the pull-request template and link every security-sensitive change to the test that proves its invariant. Keep changes scoped, record rollback steps, and run exact-head CI after the final commit. For security reports, avoid publishing credentials, private data or operational exploit details in public issues; follow the repository's security reporting instructions when available.
