# Active NOUS Agent Handoff

**Status:** PENDING MAIN MERGE — this candidate pointer is on PR #168 and is not yet the central successor handoff.
**Updated:** 2026-12-13 15:03 UTC
**Authority:** Latest owner direction: continue all active NOUS workstreams in parallel; do not let one blocked build stop progress elsewhere.
**Dropbox mirror:** PENDING. GitHub is the current remote source of truth; Dropbox status must not be represented as current until independently verified.

## Current mainline

- Default branch: `main`
- Last observed main SHA: `d4e5adbcf14ac20e2be0045ac2134fd35b4acea0`
- Latest integrated Android build: Build376, versionName `1.10.322`, versionCode `335`
- Build378 is not merged. Do not label branch previews as mainline releases.

## Latest owner direction checkpoint

- Branch: `chore/archive-legacy-docs-merge-ready`
- Commit carrying this direction: `d8db0e348f769bedc021cd3304be5a747fde992f`
- PR: [#168](https://github.com/rjmjr69/Nous/pull/168)
- This checkpoint records the instruction to progress other branches/projects while PR #171 continues independently.

## Active workstreams

| Workstream | PR / branch | Verified state | Next action |
|---|---|---|---|
| Build378 integration | [#171](https://github.com/rjmjr69/Nous/pull/171) / `integration/build377-appfunctions-mcp` | Head `9c0a583343787fe9d6e2a61f9d7247ba9af7572b`; Android CI #49124188724 and process-death #49124188806 were still running at last observation; release validation, continuity and Penpot passed. Not merged. | Inspect exact-head build, size report, artifacts and fresh review; keep moving other streams meanwhile. |
| Docs archive/hygiene | [#168](https://github.com/rjmjr69/Nous/pull/168) / `chore/archive-legacy-docs-merge-ready` | Docs hygiene #49125083878 passed on `c0831dc`; latest protocol/ledger commits are newer and require fresh exact-head checks. | Verify latest docs and Android checks, resolve valid review findings, then integrate. |
| Process-death recovery | [#151](https://github.com/rjmjr69/Nous/pull/151) / `security/build369-process-death-mainline-sync` | 20 ahead / 18 behind; merge conflicts; Android CI passed on old head, process-death test was cancelled. | Selectively port unique scheduler/lifecycle/trigger changes onto a fresh current-mainline branch with tests. |
| Process-death workflow coverage | [#175](https://github.com/rjmjr69/Nous/pull/175) / `ci/process-death-coverage-paths` | Workflow-only path-filter expansion; exact-head emulator process-death check queued. | Verify process-death and Android CI; merge only on exact-head success. |
| OpenRouter OAuth atomic persistence | [#163](https://github.com/rjmjr69/Nous/pull/163) / `security/openrouter-oauth-atomic-persistence` | 54 ahead / 17 behind; stale Android build failed against changed vault API. AtomicFile credential-pair journal is not in #171. | Port only the journal and atomic credential-pair behavior/tests onto the current vault API; do not merge the stale PR wholesale. |
| Phase 0 implementation plans | [#159](https://github.com/rjmjr69/Nous/pull/159) / `docs/phase-0-plans` | 8 ahead / 17 behind; docs reference stale PR #156 and old source snapshots; major review findings require correction. | Refresh the index and plan drift checks against current main and #171 before reusing any plan. |
| GUI / Compose | [#171](https://github.com/rjmjr69/Nous/pull/171) plus historical GUI branches | Build378 candidate contains current conversation-header polish, rounded surfaces, logo halo/glints and reduced-motion handling. Older Build279 prototype branch is heavily diverged and must not be merged wholesale. | Continue on the current candidate; review older GUI work only for isolated, still-useful concepts. |
| Penpot | PR #171 workflow | Penpot Read-Only Bridge passed on #171 head `9c0a583`. | Keep connector read-only and verify latest exact-head result after changes. |

## Recent verified work on this checkpoint

- PR #168: fixed Markdown fenced-code opening/closing marker parsing so tilde fences may contain backticks in their info string; added regression test.
- PR #168: strengthened agent continuity start sequence so a reachable but superseded main pointer does not hide a newer owner-directed handoff.
- Docs hygiene run #49125083878 passed on commit `c0831dc8104c2f4b0ff7f63d9e47d35199a476a0`; that is not the latest branch head after subsequent commits.
- PR #171 Lite-size work: lossless WebP transform and pixel-integrity tests were added; damaged adaptive foreground PNG was restored from the verified mainline asset. The projected size saving is not an actual APK measurement yet.

## Non-negotiable integration and delivery rules

- Do not merge a stale/diverged branch wholesale when it overlaps newer mainline code.
- Port unique behavior onto a fresh base, add regression tests, run exact-head CI, inspect security and artifact evidence.
- Do not raise the 28 MiB Lite budget to hide an overage.
- Do not claim a build or APK is delivered until the exact source SHA, workflow, artifact ID, package identity, byte size and SHA-256 are verified.
- Keep owner-device acceptance explicit; no GUI, backup/restore or Android platform feature is device-accepted without testing the exact APK on the owner's phone.
- Keep owner-only settings, signing material, secret deletion/rotation and irreversible actions gated.

## Next exact action

Continue parallel execution: verify PR #175's exact-head process-death emulator check and PR #168's latest docs/Android runs; then review the isolated OAuth transaction code from PR #163 for a bounded port onto the current vault API. Keep #171 size/build validation running independently. Do not wait for one workflow to finish before advancing another safe workstream.

## Resume procedure

1. Read this file and `docs/agent-state.json` from the branch named above only after verifying its remote head.
2. Query live main, PRs #171/#168/#151/#163/#159, and exact-head checks; reconcile any moved refs.
3. Start with the next exact action unless new owner direction supersedes it.
4. Update this handoff and state ledger together with each durable checkpoint.
