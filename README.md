# NOUS — Current Project Status

**Status date:** December 13, 2026  
**Repository:** [rjmjr69/Nous](https://github.com/rjmjr69/Nous)  
**Default branch:** `main`  
**Latest integrated app milestone:** Build376 — minimal welcome/navigation GUI merged through PR #153; Android version 1.10.322 / versionCode 335  
**Latest successful Android mainline CI:** [run #2742](https://github.com/rjmjr69/Nous/actions/runs/49006859064), on app source SHA `8e55ac3ed4d22be073891e35b7aa8b18297fa292`

> **Mandatory agent entry point:** Read [AGENTS.md](AGENTS.md), then [the Agent Continuity Protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), [the Integration and Acceptance Policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md), and [the machine-readable resume ledger](docs/agent-state.json) before any work. The state ledger is the resume pointer; always reconcile it with live GitHub before acting.

## Current verified state

- Main remains at `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`; latest integrated app is Build376, version 1.10.322 / versionCode 335, source SHA `8e55ac3ed4d22be073891e35b7aa8b18297fa292`. Android mainline CI #2742 passed on that source. The historical Full/Lite artifact archive IDs are recorded in the state ledger; APK hashes remain explicitly unknown until the archive is extracted and independently hashed.
- **Single Build378 integration candidate:** [PR #171](https://github.com/rjmjr69/Nous/pull/171), branch `integration/build377-appfunctions-mcp`, code head before this ledger update `e71192b21381f7455efa81a43a7575a074755452`, based on main, 135 commits ahead / 0 behind. Do not merge PR #166, #169 or #170 separately. PR #172's crossfade is already included in #171 and must not be merged separately.
- Build378 is version 1.10.324 / versionCode 378. The candidate combines the active-chat GUI, restore/vault security, Android AppFunctions read-only research bridge, encrypted MCP trust registry, and the CI/release pipeline.
- **Current exact-head checks:** Agent Continuity #75 passed; Release workflow validation #10 passed; Android CI #3000, Penpot #176 and process-death #283 are running. Earlier Android CI #2998/#2999 failed before Gradle because `ci/verify_committed_source.py` still expected the old direct ChatTabContent call. The verifier was corrected to require the current full-height Crossfade plus Column layout; #3000 is the fresh validation. Do not call those earlier failures compile failures.
- The release workflow is branch-only. It is configured to publish tagged Full/Lite installable preview APKs after successful committed-source CI on main, with package/version/signature checks, checksums and provenance. Release workflow syntax/action-pin validation #10 passed. No GitHub Release or permanent Build378 APK download exists until the candidate merges and main CI triggers the release workflow.
- CodeRabbit is configured as advisory with `reviews.request_changes_workflow: false`. Its previous 16-finding review belongs to superseded head `e47ddea`; the valid findings have been fixed or covered with tests, and a fresh review is still required. The prior config warning was caused by an unsupported `instructions` property, which has been removed.
- The connected GitHub integration cannot read or change branch protection (administration endpoint returns 403; no admin mutation tool is available). Required approvals, required checks, conversation resolution and admin enforcement remain owner-admin settings and are **not claimed as changed**.
- Dropbox's latest verified APK archive remains Build376. No Build378 APK has been archived or delivered to Dropbox yet. Physical ARM64 device acceptance remains a separate owner gate.

## Agent continuity and delivery rules

- Every agent must follow [AGENTS.md](AGENTS.md), [the continuity protocol](docs/AGENT_CONTINUITY_PROTOCOL.md), and [the integration acceptance policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md).
- [docs/agent-state.json](docs/agent-state.json) records the exact resume point, active PR heads, evidence gaps, owner gates and next action.
- A feature is delivered only after integration into `main`, exact-main CI, artifact provenance and applicable device acceptance.
- Never report a PR branch, stale CI, artifact filename, or planned action as a completed release.
- Every session ends with an updated state ledger and living handoff containing exact commit SHAs, evidence, unresolved issues and one executable next action.

## Product and security invariants

- Free Only is the default. Paid services, models, APIs and fallbacks require explicit owner approval.
- Owner-only access, least privilege, exact-action approval, bounded capability grants, durable idempotency and independent result verification remain mandatory.
- Credential, backup, journal and durable-agent state must fail closed on unreadable or unauthenticated data; never interpret corruption as an empty store or overwrite recoverable data.
- Provider networking must retain SSRF/DNS-rebinding protections, redirect restrictions and secret redaction.
- GUI direction is minimal, conversation-first, adaptive and context-revealed. Specialist destinations stay behind progressive disclosure.
- No claim of “hack-proof” security is made; use defense-in-depth and evidence-based security gates.

## Start here

1. [Mandatory agent instructions](AGENTS.md)
2. [Agent continuity protocol](docs/AGENT_CONTINUITY_PROTOCOL.md)
3. [Integration and acceptance policy](docs/INTEGRATION_ACCEPTANCE_POLICY.md)
4. [Machine-readable resume ledger](docs/agent-state.json)
5. [Current universal assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
6. [GUI research and acceptance direction](docs/GUI_RESEARCH_AND_DIRECTION.md)
7. [Project map](docs/NOUS_PROJECT_MAP.md)
8. [Living Dropbox handoff](https://www.dropbox.com/home/NOUS/Documentation/Handoffs)

## Build and release evidence

Build376 is the latest integrated app milestone recorded here; its CI validates source SHA `8e55ac3`, not later docs-only commits. Build377 remains a PR candidate. Build from the resulting integrated main SHA after the GUI/security integration gates pass. Record source SHA, workflow run, artifact ID, package identity, versionCode, Full/Lite variant, size and SHA-256. Physical ARM64 acceptance is separate from CI.

Historical checkpoints are historical evidence, not current status. Update canonical records rather than creating another competing status document.


## Delivery pipeline remediation — Build378 integration

**Live audit: 2026-12-13 UTC.** Main remains `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0` with Build376 (1.10.322 / code 335) as its latest integrated app source. PR [#171](https://github.com/rjmjr69/Nous/pull/171) is the single Build378 candidate on `integration/build377-appfunctions-mcp`. Its prior exact-head SHA `e47ddea23d6b7c8ec7ef69bddb77751c6ed468b9` passed Android CI #2970, Agent Continuity #61, Penpot #162 and process-death #269. Those results do not validate later commits.

- Added `.github/workflows/release.yml`: after successful committed-source Android CI on main, it downloads that run's Full/Lite APKs, verifies package/version identity and APK signatures, writes SHA-256 and build provenance, and publishes a tagged GitHub prerelease. A manual dispatch builds/tests Full/Lite debug variants and publishes the same evidence.
- Release assets are explicitly labelled installable debug-variant previews unless a configured owner signing identity is present; they are not represented as Play Store production releases. The release tag binds the app version/build and source SHA. Existing tags are checked before assets are replaced on rerun.
- Added `.coderabbit.yaml` with `reviews.request_changes_workflow: false`. CodeRabbit continues to comment, but its review state is advisory. Findings still require independent disposition; CI and security acceptance remain mandatory.
- The connected GitHub integration cannot read or mutate branch-protection settings (the protection endpoint returns 403). No protection setting was silently changed. The owner must verify required exact-head CI checks, required conversation resolution, approval count zero for the solo-maintainer workflow, and admin enforcement in repository settings.

The release workflow is still branch-only until PR #171 merges. No GitHub Release or permanent APK download is claimed until the workflow runs successfully on a validated main commit.


### Current Build378 integration checkpoint (2026-12-13 UTC)

PR #171 is the single integration candidate; current exact head `fbc28518870ec37262830670446c9e6c46c94e53` is not yet merged. The release workflow is hardened to accept only same-repository successful pushes to main, and manual publication requires an exact-SHA successful main CI run. Full/Lite APKs, source archive, CycloneDX SBOM and supply-chain evidence are published together with checksums and provenance. Current exact-head validation runs: Android CI #3010, continuity #85, Penpot #186, process-death #293, release validation #20. Check their exact SHA before claiming success. See the Build378 combined handoff and universal roadmap for blockers and owner gates.


### Build378 security follow-up — 2026-12-13 UTC

PR #171 remains the sole integration candidate. Latest source before the ledger refresh is `f3a52769aac7fac8978bdf363e8bb096ec757291`. Additional fixes serialize AppFunctions revocation and enable commits, block ordinary credential writes while restore rollback can replay, correct credential-read versus journal-health reporting, avoid documentation-only Android rebuilds, and structurally verify the active Chat destination. Fresh exact-head CI is required after every commit; see the combined handoff and roadmap for run IDs and merge gates.


## GitHub integration and cleanup — 2026-12-13

Build378 work is consolidated in [PR #171](https://github.com/rjmjr69/Nous/pull/171). Sixteen superseded PRs have been closed after their changes were verified as ported, superseded or redundant. Five unique workstreams remain open: #171 integration, #168 docs hygiene, #163 OpenRouter OAuth atomicity, #159 Phase 0 plans and #151 background lifecycle. See [the cleanup and active-workstream audit](docs/NOUS_GITHUB_CLEANUP_2026-12-13.md) and [the machine-readable agent state](docs/agent-state.json). Closed PR branches are retained; branch-ref deletion requires a separate maintainer action after dependency review.
