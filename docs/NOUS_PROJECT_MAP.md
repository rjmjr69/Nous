# NOUS Project Map

**Updated:** December 6, 2026

## Repository and branch topology

```text
main (documentation + coordination; manual-only health workflow)
  ├── migration/build280-source-tree-ci
  │     └── committed AetherAI/ source; direct Gradle CI; draft PR #7
  ├── feature/build277-adaptive-accessibility-router-security
  │     └── routing, owner-session security and adaptive navigation; CI #1176 passed
  ├── security/build278-route-and-tool-registry-hardening
  │     └── stricter route eligibility and tool registry; patcher test repair in CI
  ├── feature/build277-owner-approval-review-ui
  │     └── owner approval review UI implementation plan; source-based implementation not started
  ├── feature/build281-pollinations-quest-only-image-fallback
  │     └── server-attested Quest-only key policy, live image catalog and fallback
  ├── design/build279-living-interface-prototype
  │     └── Figma Signal Loom tokens, phone chat and Work Center prototypes
  ├── feature/penpot-readonly-plugin
  │     └── least-privilege Penpot read-only plugin; tests passed
  ├── feature/penpot-bridge-diagnostics
  │     └── MCP bridge diagnostics and connection checks; CI #19 passed
  ├── feature/dropbox-build-archive
  │     └── refresh-token uploader research/automation; CI #1022 passed
  └── archive/build178-snapshot-2026-12-06
        └── immutable historical rollback baseline
```

PR #7 is the current source-tree integration review. It remains a draft and is not merged. PR #6 points to the older `chore/github-ci-foundation` branch and is superseded for current source migration; do not merge it.

## Architecture map

| Layer | Responsibility | Key invariants |
|---|---|---|
| Presentation | Compose chat, navigation, Work Center, responsive layouts | Idle and active chat states differ; response-only zoom; accessible touch targets |
| Assistant orchestration | Intent, context, task planning and durable task state | Models propose; app-owned policy decides |
| Provider routing | Gemini, OpenRouter and modular providers | Free Only by default; exact model IDs; modality and quota awareness |
| Tool execution | App-authored schemas and trusted handlers | Active owner session, strict args, scoped grants, approvals |
| Data/workspace | Conversation, memory, research and local state | Encryption, bounded access and provenance |
| Backup/restore | Portable authenticated backup and transactional restore | Integrity checks, owner control, rollback |
| Image capabilities | Image generation vs image input/understanding | Treat as separate capabilities; verify each model from live metadata |
| Diagnostics | Provider attribution, route, model, quota and errors | Honest metadata; redact secrets; show actual model |
| Release pipeline | Source, tests, lint, APKs, source archive, checksums and device validation | CI ≠ device acceptance; signing owner-controlled |

## Source-of-truth policy

- Main is the documentation and coordination branch. Its workflow is manual-only; it has no Android source tree and no root-level `NOUS-*.zip`.
- Build280 is the committed-source migration candidate. The source tree builds directly; baseline run #1178 passed Full/Lite tests, Lint and APK assembly. Post-main-sync runs #1190/#1191 are pending with source-archive generation added.
- PR #7 is a draft integration review. Main was synchronized into the migration branch while preserving its direct-source workflow. Owner review and explicit approval are required before merge.
- Build277 remains the verified feature baseline; CI #1176 passed. Physical Compose/device acceptance remains open.
- Build278 continues independently; its patcher-generated Kotlin import newline defect has been corrected and is being retested.
- Build281 continues independently; it enforces Pollinations Quest-only policy and model-level image eligibility.
- Build279 remains the design/prototype line until owner review authorizes Compose implementation.
- Build178 is archive-only and must not be restored as main's build input.
- Dropbox stores verified build artifacts and continuity copies; GitHub stores code and canonical technical docs.

## Current integrations and provider rules

- OpenRouter: OpenAI-compatible API endpoint; model IDs are catalog IDs, not display aliases.
- Model capabilities must be read from current catalog metadata.
- Quota logic distinguishes account-level exhaustion from upstream provider limits where metadata supports it.
- Free Only rejects unverified paid routes; explicit paid authorization is separate from ordinary tool permission.
- Pollinations image generation requires a valid secret key with `questPollenOnly=true`; paid-enabled keys are blocked before image requests.
- Pollinations image selection reads the live official catalog and admits only healthy models marked `paid_only=false`; the actual model is captured from `x-model-used`.
- Quest-only does not mean zero-cost: image requests consume Quest Pollen. If Quest balance is insufficient, generation fails rather than using paid balance.
- Image response MIME is preserved for supported raster formats; unsupported formats fail clearly.
- Penpot plugin access is read-only and least-privilege; owner-issued MCP credentials stay in memory and are never committed.

## Quality gates

1. Committed-source verifier; reject root ZIP and legacy patcher workflow inputs.
2. Full and Lite unit tests.
3. Full and Lite Android Lint.
4. Full and Lite APK assembly.
5. APK metadata and SHA-256.
6. Committed source archive and SHA-256 manifest.
7. Physical-device install/launch.
8. Provider, image, permission, task and backup acceptance.
9. Dropbox upload and independent verification.
10. Owner review and explicit merge/release approval.
11. Before production release: SBOM/provenance, release signing and keystore recovery/backup review.

## Active documents

- [Current status](../README.md)
- [Universal Assistant roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](NOUS_MASTER_HANDOFF.md)
- [Start here](NOUS_START_HERE.md)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Research standards](NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Build281 Pollinations implementation](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)
- [Current status report](NOUS_STATUS_2026-12-06_BUILD281.md)


## December 6 continuation — live branch and evidence map (00:12 ET)

| Branch/PR | Responsibility | Current verified evidence | Next action |
|---|---|---|---|
| `main` | Docs/coordination only | Manual-only health workflow; no Android source or root ZIP | Keep coordination-only |
| `migration/build280-source-tree-ci` / PR #7 | Build280 source migration | PR head `5563f998`, 327 files, draft/open, mergeable=false; #1191 passed on earlier `0a91da05fc` | Resolve mergeability, run exact-head CI, review; no merge without owner |
| `chore/github-ci-foundation` / PR #6 | Older source migration candidate | Open/unmerged, mergeable=false; superseded | Do not merge by default |
| `feature/build277-adaptive-accessibility-router-security` | Routing/security/adaptive layout | CI #1176 passed | Device/instrumented UI and integration review |
| `security/build278-route-and-tool-registry-hardening` | Route/tool security | CI #1193 passed | Continue independent review and source-based integration planning |
| `feature/build281-pollinations-quest-only-image-fallback` | Quest-only image | CI #1195 passed; GitHub APK/source/diagnostics artifacts exist | Physical-device acceptance and Dropbox archive |
| `design/build279-living-interface-prototype` | Figma GUI | Dark idle chat node 16:422; Work Center 16:464 | Active conversation + responsive specs; Compose implementation separate |
| `feature/penpot-readonly-plugin` | Penpot plugin | Test #14 documented passed | Workspace installation/owner acceptance |
| `feature/penpot-bridge-diagnostics` | Penpot bridge | CI #19 documented passed | Live connection acceptance |
| `feature/dropbox-build-archive` | Dropbox uploader | CI #1022 documented passed | Verify actual connector uploads; do not infer |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserved | Immutable |

## Dropbox evidence map
- Root: `/NOUS`.
- Folders: `Builds/APK`, `Builds/Diagnostics`, `Builds/Source`, `Builds/Source-Archives`, `Documentation/Handoffs`, `Documentation/Roadmap`, `Documentation/Build-History`.
- Verified current APK folder includes Build280 run #1178 ZIP (61,926,059 bytes) and prior Build269–271 artifacts.
- Verified current diagnostics folder includes Build280 run #1178 (500,044 bytes).
- Checked listings did not contain Build280 #1191 or Build281 #1195 artifacts. Their GitHub artifacts expire 2027-01-05.
- Dropbox Paper Project Control Center: `/NOUS/NOUS Project Control Center — Must-Do, Must-Read & Progress Log.paper`.

The receiving chat must use `NOUS_HANDOFF_2026-12-06_CONTINUATION.md` as the exact start point. Build178 investigation is closed; do not restart it.
