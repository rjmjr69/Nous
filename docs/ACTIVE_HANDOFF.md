# Active NOUS Agent Handoff

**Status:** Build378 is merged to `main`; validate the exact merge SHA before declaring the integrated delivery complete.
**Updated:** 2026-12-14 00:12 UTC
**Authority:** Continue all active NOUS workstreams in parallel. Do not let one blocked build stop progress elsewhere.
**Dropbox mirror:** NOT VERIFIED CURRENT. GitHub is the source of truth until the Dropbox copy is independently checked.

## Current mainline

- Default branch: `main`
- Latest main SHA at handoff: `1cf563ad3f7f58e58a0bc3bf077f2d53027b6ecf` (includes the Build378 merge and this ledger/handoff update; re-query live main before continuing).
- Build378 app integration: versionName `1.10.324`, versionCode `378`.
- Build378 merge commit: `186d407fd4a24458b1f9cadb58fdb7493cd984c2`.
- PR #171: merged.
- Exact PR-head Android CI run `49181146197`: passed Full/Lite unit tests, lint, APK assembly, R8/build, SBOM and OSV.
- Exact PR-head process-death run `49181146222`: passed.
- Exact PR-head docs hygiene, Penpot read-only bridge, continuity, release-workflow validation and CodeRabbit checks: passed.
- Mainline validation on merge SHA `186d407...`: docs hygiene, Penpot and continuity passed; Android CI run `49183136360` and process-death run `49183136384` were in progress at the last observation. Ledger/handoff commits may create newer mainline runs; always verify the newest exact SHA.

## Build378 debug APK evidence

The APK archive came from exact PR-head run `49181146197`, then PR #171 was merged without source-tree changes. These are debug APKs, not a signed public release.

| Edition | File | Size | SHA-256 |
|---|---|---:|---|
| Full | `NOUS-v1.10.324-full-debug.apk` | 51,749,938 bytes (49.35 MiB) | `53a968c79b9611b8af310cefe9f2773adf493ffc62fedab302eacda9eaa246a3` |
| Lite | `NOUS-v1.10.324-lite-debug.apk` | 28,919,948 bytes (27.58 MiB) | `a899f65ec6ee9315aff2d1934a8e0836287ce3969b71955a8ae58f0c26da48cd` |

Lite is 440,180 bytes below the 28 MiB budget (29,360,128 bytes). Workflow artifact archive ID: `16705126345`; artifact archive SHA-256: `941a104e95ed019ef480fe1ea914d3445a15eebb50885aac8240a34eade7208`. Source archive ID: `16705425064`; supply-chain evidence ID: `16704644230`; diagnostics ID: `16704274618`.

## Active workstreams

| Workstream | PR / branch | Verified state | Next action |
|---|---|---|---|
| Build378 integration | [#171](https://github.com/rjmjr69/Nous/pull/171) | Merged as `186d407fd4a24458b1f9cadb58fdb7493cd984c2`. | Verify latest mainline CI and process-death checks; then owner device acceptance. |
| Process-death / background lifecycle | [#151](https://github.com/rjmjr69/Nous/pull/151) | Open, stale base. #175 workflow path coverage is already merged; #171 contains lifecycle and owner guard work. | Compare #151 against latest main; port only unique background lifecycle/heartbeat/trigger behavior with focused tests. |
| Phase 0 plans | [#159](https://github.com/rjmjr69/Nous/pull/159) | Open, stale docs snapshot and base. | Refresh plan sources, PR references and drift checks against current main. Preserve owner-only settings steps. |
| OpenRouter OAuth atomicity | [#163](https://github.com/rjmjr69/Nous/pull/163) | Draft, intentionally stacked on an older security base; OAuth transaction journal is not established as merged by #171. | Port bounded AtomicFile credential-pair journal onto the current SecureKeyVault API, with rollback/read-back tests; do not merge stale PR wholesale. |
| GUI / Compose | #171 merged | Build378 contains rounded luminous header, reduced-motion-aware logo halo/glints, luminous composer edge, softer assistant reply surfaces and destination transition refinements. | Owner must install and inspect the exact APK on the Android phone; collect feedback before further UI changes. |
| Penpot | workflow | Read-only bridge passed on exact Build378 head. | Keep read-only and revalidate on any code changes. |

## Non-negotiable integration and delivery rules

- Do not merge a stale/diverged branch wholesale when it overlaps newer mainline code.
- Port unique behavior onto a fresh base, add regression tests, run exact-head CI, inspect security and artifact evidence.
- Do not raise the 28 MiB Lite budget to hide an overage.
- Do not claim a build or APK is delivered until exact source SHA, workflow, artifact ID, package identity, byte size and SHA-256 are verified.
- Keep owner-device acceptance explicit; CI is not device acceptance.
- Keep owner-only settings, signing material, secret deletion/rotation and irreversible actions gated.
- Never claim Dropbox is current without verifying its file metadata and checksums.

## Immediate resume sequence

1. Query current `main` SHA and newest exact-SHA Android CI, process-death, docs, continuity and Penpot checks.
2. If a mainline check fails, inspect the failing job/log/artifact and fix the root cause on a focused branch.
3. Compare #151, #159 and #163 against current main. Continue parallel work by porting only unique, still-valid behavior.
4. Keep owner-device acceptance separate: install Build378 Full/Lite as appropriate and test active-chat GUI, question routing, backup/restore, keyboard/landscape/resizing and owner security.
5. Do not report Dropbox archival as complete until independently verified.

