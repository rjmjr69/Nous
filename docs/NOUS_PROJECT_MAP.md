# NOUS Project Map

**Updated:** December 6, 2026

## Repository and branch topology

```text
main (documentation + coordination only)
  ├── migration/build280-source-tree-ci
  │     └── committed AetherAI/ Gradle source; direct CI; review candidate
  ├── feature/build277-adaptive-accessibility-router-security
  │     └── routing, security, owner-session and adaptive navigation work
  ├── design/build279-living-interface-prototype
  │     └── Figma prototype, responsive behavior and visual system
  └── archive/build178-snapshot-2026-12-06
        └── immutable historical rollback baseline
```

## Architecture map

| Layer | Responsibility | Key invariants |
|---|---|---|
| Presentation | Compose chat, navigation, Work Center, responsive layouts | Idle and active chat states differ; response-only zoom; accessible touch targets |
| Assistant orchestration | Intent, context, task planning and durable task state | Models propose; app-owned policy decides |
| Provider routing | Gemini, OpenRouter and modular providers | Free Only by default; actual model IDs; modality and quota awareness |
| Tool execution | App-authored schemas and trusted handlers | Active owner session, strict args, scoped grants, approvals |
| Data/workspace | Conversation, memory, research and local state | Encryption, bounded access and provenance |
| Backup/restore | Portable authenticated backup and transactional restore | Integrity checks, owner control, rollback |
| Image capabilities | Image generation vs image input/understanding | Treat as separate capabilities; never infer support from provider name |
| Diagnostics | Provider attribution, route, model, quota and errors | Honest metadata; redact secrets |
| Release pipeline | Source, tests, lint, APKs, checksums and device validation | CI ≠ device acceptance; signing owner-controlled |

## Source-of-truth policy

- Main is not the Android build source. It contains project documents and a manual-only coordination health check.
- Build280 is the source-tree migration candidate.
- Build277 remains the feature-development line until its changes are integrated through review.
- Build279 remains the design/prototype line until owner review authorizes Compose implementation.
- Build178 is archive-only and must not be restored as main's build input.
- Dropbox stores verified release artifacts and continuity copies; GitHub stores code and canonical technical docs.

## Current integrations and provider rules

- OpenRouter: OpenAI-compatible API endpoint; model IDs are catalog IDs, not display aliases.
- Model capabilities must be read from current catalog metadata.
- Quota logic distinguishes account-level exhaustion from upstream provider limits where metadata supports it.
- Free Only rejects unverified paid routes; explicit paid authorization is separate from ordinary tool permission.
- Pollinations/image generation must be tested end-to-end; login success does not prove generation success.

## Quality gates

1. Source verifier.
2. Full and Lite unit tests.
3. Full and Lite Android Lint.
4. Full and Lite APK assembly.
5. APK metadata and SHA-256.
6. Physical-device install/launch.
7. Provider, image, permission and backup acceptance.
8. Dropbox upload and independent verification.
9. Owner review and explicit merge/release approval.

## Active documents

- [Current status](../README.md)
- [Universal Assistant roadmap](NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](NOUS_MASTER_HANDOFF.md)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build history](NOUS_BUILD_HISTORY.md)
- [Research standards](NOUS_RESEARCH_STANDARDS.md)

## December 6, 2026 — current parallel branch map

| Branch | Responsibility | Latest verified state |
|---|---|---|
| `main` | Documentation/coordination | Manual-only check; no Android source tree or root ZIP |
| `migration/build280-source-tree-ci` | Direct Gradle source-tree build | Run #1191 passed; PR #7 draft/open |
| `feature/build277-adaptive-accessibility-router-security` | Routing, owner security, adaptive layout | Run #1176 passed |
| `security/build278-route-and-tool-registry-hardening` | Route and tool-registry security | Run #1193 passed |
| `feature/build281-pollinations-quest-only-image-fallback` | Quest-only image generation | Run #1195 passed; device validation pending |
| `design/build279-living-interface-prototype` | Signal Loom design/Figma | Prototype documented; Compose implementation pending |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserve unchanged |

Build280 PR #7 is a 321-file source migration candidate and remains draft/unmerged pending owner review. Build277/278/281 CI passes do not imply that their changes have been integrated into Build280 or main. Treat these as isolated branches until their ancestry and diffs are reviewed.

### Current evidence links

- Build280 run #1191: https://github.com/rjmjr69/Nous/actions/runs/47609719127
- Build277 run #1176: https://github.com/rjmjr69/Nous/actions/runs/47607205142
- Build278 run #1193: https://github.com/rjmjr69/Nous/actions/runs/47609820949
- Build281 run #1195: https://github.com/rjmjr69/Nous/actions/runs/47610408618
- Build280 PR #7: https://github.com/rjmjr69/Nous/pull/7

The Dropbox Project Control Center also contains the Build281 Quest-only policy and Gmail routing milestone. Verify artifact uploads independently before marking new APKs archived.
