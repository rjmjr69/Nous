# NOUS Status Report — Build281 / Source Migration

**Date:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Current integration candidate:** `migration/build280-source-tree-ci`

## Executive status

NOUS now has a committed Android source-tree build path separate from the historical Build178 ZIP. Main's legacy workflow is manual-only, the root ZIP has been removed from main, and the Build178 snapshot is preserved on an archive branch.

The Build280 baseline direct-source CI run #1178 passed. Main was synchronized into the migration branch and the current draft PR #7 is mergeable. A source archive plus SHA-256 manifest has been added to the workflow; post-sync runs #1190/#1191 are the current validation gates.

Parallel feature work continues:
- Build277: CI #1176 passed.
- Build278: patcher-generated test import defect corrected; run #1193 is validating.
- Build281: Pollinations Quest-only key verification, live model eligibility, fallback and image MIME work implemented; run #1194 is queued.
- Build279: Figma Signal Loom prototype active.
- Penpot plugin and bridge diagnostics: tests passed; workspace install remains.
- Dropbox archive automation: branch workflow tests passed; connector-based artifact uploads verified separately.

## CI status

| Track | Branch | Latest evidence | Status |
|---|---|---|---|
| Build280 baseline | `migration/build280-source-tree-ci` | Run #1178 | Passed |
| Build280 after main sync + source archive | `migration/build280-source-tree-ci` | Runs #1190/#1191 | Pending/in progress |
| Build277 routing/accessibility | `feature/build277-adaptive-accessibility-router-security` | Run #1176 | Passed |
| Build278 security | `security/build278-route-and-tool-registry-hardening` | Run #1193 | Retesting patcher import fix |
| Build281 Pollinations | `feature/build281-pollinations-quest-only-image-fallback` | Run #1194 | Queued |
| Penpot read-only plugin | `feature/penpot-readonly-plugin` | Run #14 | Passed |
| Penpot bridge diagnostics | `feature/penpot-bridge-diagnostics` | Run #19 | Passed |
| Dropbox archive branch | `feature/dropbox-build-archive` | Run #1022 | Workflow checks passed; secret-backed upload not yet independently verified |

## Source-of-truth repair

- Main is manual-only and has no root-level `NOUS-*.zip`.
- Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
- Build280 contains committed `AetherAI/` source and builds directly with Gradle 9.3.1/Java 21.
- The direct-source workflow runs Full/Lite unit tests, Lint and APK assembly.
- The source verifier rejects root ZIPs and legacy patcher workflow logic.
- The workflow now produces a committed-source ZIP via `git archive`, a SHA-256 file and a build manifest.
- PR #7 is draft and unmerged; owner review is required.
- PR #6 is the older, unmergeable source-recovery attempt and is superseded. Do not merge it.

## Build281 Pollinations work

The official Pollinations API key-status endpoint is checked before image generation. NOUS requires a valid `sk_` secret key with `questPollenOnly=true`, permitted image model(s), a usable key budget and no key/machine administration permissions. Paid-enabled keys are blocked before the request.

The live official image catalog is parsed for canonical IDs, aliases, `paid_only`, health and Pollen price. Current snapshot:
- `black-forest-labs/flux.1-schnell`: healthy, Quest-eligible, 0.002 Pollen/image.
- `tongyi-mai/z-image-turbo`: healthy, Quest-eligible, 0.004 Pollen/image.

Quest-only consumes Quest Pollen but never paid balance. If Quest balance is insufficient, generation must stop. The app records the actual model from `x-model-used`, preserves supported JPEG/PNG/WebP MIME, and shows estimated Quest cost. Device acceptance remains outstanding.

## Dropbox artifact status

Build280 run #1178 Full/Lite APK and diagnostics artifacts have been uploaded:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The source archive is included in the next post-sync run. After it passes, upload the source ZIP, SHA-256 and manifest to `/NOUS/Builds/Source-Archives`, then verify the Dropbox listing and hashes.

## GUI and design tools

Owner approval review UI planning branch `feature/build277-owner-approval-review-ui` currently contains a plan only; source-based Build282 implementation has not started.

Build279 Figma prototype:
- Dark phone idle chat, node `16:422`.
- Dark expanded Work Center, node `16:464`.
- Next: active-conversation phone state, responsive variants and Compose implementation tasks.

Penpot read-only plugin:
- CI #14 passed.
- Pinned raw manifest: https://raw.githubusercontent.com/rjmjr69/Nous/d9a4a14240d04978999e14e9dc76f4ead6410f46/penpot-readonly-plugin/dist/manifest.json
- No OAuth client or offline permission is involved. It is online, uses a user-supplied least-privilege MCP key, and requires a workspace installation/connection test.

## Release status

No production release is approved. Current APKs are debug artifacts. Physical-device acceptance, Free Only/provider tests, image generation, backup/restore, SBOM/provenance, release signing and keystore recovery remain separate gates. Signing secrets and key rotation require owner approval.

## Next actions

1. Complete Build280 post-sync CI and inspect source archive, APK and diagnostics artifacts.
2. Complete Build278 and Build281 CI repairs without weakening security assertions.
3. Upload and verify the next Build280 source archive in Dropbox.
4. Continue Build279 active-chat GUI and source-based Compose implementation planning.
5. Verify Penpot plugin installation and real read-only session.
6. Perform owner-controlled Android device acceptance before any release preparation.


> **CANONICAL STATUS OVERRIDE — December 6, 2026 (Build292)**
>
> This section supersedes older build numbers and pending-run statements elsewhere in this document. The latest documented engineering milestone is Build292 (version 1.10.279), not Build281. Feature PRs remain separate drafts; a higher build number does not imply that sibling branches have been combined into one APK.
>
> **Verified exact-head CI:** Build289 PR #13 run #1364 (574 Full + 574 Lite tests); Build290 PR #14 run #1382; Build291 PR #16 run #1381; Build292 PR #17 run #1410. Build290–292 validation includes Full/Lite tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics. Build292 run #1410 also covers strict-privacy state in Live Context and Copy Diagnostics.
>
> **Other verified work:** Penpot hardening PR #15 run #43 passed plugin build/tests, bundle validation and guarded publication; Pages deployment was skipped because Pages is not enabled. PR #7 source-migration follow-ups passed run #1411; later attachment-preview, Penpot token-cap, OpenRouter reasoning accumulator and connector-helper fixes are reported in exact-head runs #1428/#1429, whose final status must be checked before claiming completion.
>
> **Open owner/device gates:** Build287 response zoom and Build289/291 private-note flows need phone acceptance; OpenRouter provider/model attribution and strict-privacy routing need a real request; PR #7 still needs remaining CodeRabbit reconciliation and exact-head confirmation; PR #15 current head needs confirmation after its generated bundle commit. No merge, release signing or paid-provider authorization has occurred.
>
> **Integration topology:** Build289 and Build290 are siblings off Build288; Build291 continues Build289; Build292 continues Build290. Build287 continues Build286. A combined release baseline must explicitly reconcile these branches and pass a fresh full CI run. Do not equate independent PR success with a combined application.
>
> **Current owner safeguards:** Free Only remains default; paid routes require explicit owner authorization and budget preflight; strict OpenRouter privacy is opt-in and is not a legal compliance guarantee; no automatic paid fallback; model output never grants execution authority; consequential local writes require exact owner approval; no production signing or merge without explicit owner approval.
