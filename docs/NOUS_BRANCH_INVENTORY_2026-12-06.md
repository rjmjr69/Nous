> **NOUS mainline checkpoint — December 7, 2026:** Merged to main: #46 Build303 integration, #47 OpenRouter Fastest routing, #49 actual serving-provider attribution, #50 credential-safe Pollinations HTTP, #52 Build304 owner-session privacy and verified-step checkpoints. Build305 PR #54 now targets main at version 1.10.292 / code 305; encrypted DataStore idempotency journal is implemented, registry dispatch integration remains pending. Exact-head PR CI #1938 is running. Keep automatic retries, external-write expansion, release signing and distribution disabled until the corresponding safety gates pass.

> **Current NOUS checkpoint — December 6, 2026:** Main remains Build285 / versionCode 285; Build303 and Build302 feature heads passed both exact-head push/PR CI (602 and 598 Full/Lite tests per variant respectively), and Build301 passed both (596 each). PR #46 v3 is 28 ahead / 0 behind current main; both push #47728421558 and PR #47728426389 passed tests, Lint, debug APKs, metadata, source archive and diagnostics. It includes the Build296–303 selected port plus Work Center and welcome accessibility improvements.
> **Independent hardening:** PR #47 Fastest-to-latency routing, PR #49 OpenRouter selected-provider metadata, and PR #50 credential-safe no-redirect clients all passed their exact-head PR workflows and uploaded debug/source/diagnostic artifacts. PR #48 synchronizes 19 project documents. All remain draft/open; no merge or release approval is implied.
> **Superseded branches:** PR #44 v2 is 24 ahead / 31 behind and replaced by #46. PR #45 GUI-only work is included in #46. PR #29 is unsafe because a later followRedirects(true) overrides its false setting; PR #50 replaces it.
> **Other gates:** Mainline agent cancellation, owner approvals, encrypted checkpoints and review-only recovery are present; WorkManager is not autonomous execution. Pollinations physical-phone image generation remains unverified. Three current Dropbox Paper docs have been created, populated and re-read; legacy Markdown recovery copies remain unmodified because Paper reports they are unavailable for editing.
> **Invariants:** Free Only default, no automatic paid provider/fallback, exact-action owner approval, owner/guest isolation, no model self-authorization, no unapproved permissions/background execution, truthful provider/model/cost attribution, accurate ZDR caveat, endpoint health informational, response-only zoom.

---

## Current branch and pull-request inventory — December 6, 2026

GitHub branch discovery returned 151 branch refs across paginated results. This includes historical build branches; branch existence does not imply active development.

| PR | Branch / workstream | Current disposition |
|---|---|---|
| #46 | integration/build303-mainline-port-v3 | Preferred current integration; 28 ahead / 0 behind main; both exact-head push and PR CI passed; draft |
| #47 | fix/openrouter-fastest-routing-policy | Free Only Fastest -> latency sort; PR CI passed; draft |
| #48 | docs/2026-12-06-live-sync-build303-pr44-research | 19-document handoff/roadmap/research sync; draft |
| #49 | feature/openrouter-selected-provider-attribution | OpenRouter selected-endpoint metadata; PR CI passed; draft |
| #50 | security/credential-safe-http-client-policy | Credential-safe no-redirect clients; PR CI passed; draft |
| #44 | integration/build303-mainline-port-v2 | Superseded; 24 ahead / 31 behind; do not merge |
| #45 | feature/signal-loom-accessibility-responsive-polish | GUI precursor included in #46; avoid duplicate merge |
| #29 | feature/build297-pollinations-redirect-hardening | Unsafe as-is: followRedirects(true) overrides false; replaced by #50 |

Other open historical feature-stack PRs (#43, #42, #41, #40, #39, #37, #34, #31, #28, #16, #13 and #11) remain separate from the current main-based integration. Verify their exact heads and base relationships before any merge; do not merge the divergent stack wholesale. PRs #38 and #35 are superseded metadata alternatives.

# Historical Branch Inventory snapshot — December 6, 2026, 5:45 PM EST

**Live status:** [NOUS_STATUS_2026-12-06_BUILD299.md](NOUS_STATUS_2026-12-06_BUILD299.md)

## Mainline merges

| PR | Branch / scope | Destination | Evidence / remaining gate |
|---|---|---|---|
| #32 | Build295 Signal Loom Work Center component | `main` | Merged; run #1618 passed 590/590 Full and Lite tests, 101 suites each, Lint, debug APKs and artifacts; phone acceptance remains |
| #36 | Trusted-intent matching positive-control test | `main` | Merged; test-only, production authorization unchanged |

## Active / current PRs

| PR | Branch | Base | Build / role | State |
|---|---|---|---|---|
| #38 | `release/build295-version-alignment-v2` | `main` | Build295 app version metadata 1.10.282 / code 295 | Draft/open; no exact-head run returned at inspection |
| #37 | `feature/build299-work-center-activity-polish` | `feature/build298-work-center-navigation` | Build299 status labels, icons, attention states, timestamps | Draft/open; push #1657 and PR #1658 in progress |
| #34 | `feature/build298-work-center-navigation` | `feature/build297-pollinations-redirect-hardening` | Build298 Work Center navigation and host-state wiring | Draft/open; push #1656 in progress; GitHub reports mergeable=false |
| #31 | `feature/build296-work-center-and-welcome-mainline` | `integration/build294-onto-build285-source-tree` | Selective Build296 Welcome Workspace + Work Center integration | Draft/open; PR #1651 success; push #1650 in progress |
| #29 | `feature/build297-pollinations-redirect-hardening` | `feature/build296-welcome-workspace-dashboard` | Build297 fail-closed Pollinations redirects | Draft/open; exact-head run #1648 success; phone image test remains |
| #28 | `feature/build296-welcome-workspace-dashboard` | `feature/openrouter-provider-intelligence` | Initial Build296 Welcome Workspace | Draft/open; older alternative; do not merge as-is due whole-chat zoom conflict |
| #35 | `release/build295-version-alignment` | stale `main` SHA | Superseded Build295 metadata alignment | Leave open until #38 validates; do not merge |

## Branch dependency sketch

```text
main
  ├── PR #32 merged: Build295 Work Center component
  ├── PR #36 merged: trusted-intent positive-control test
  └── PR #38: Build295 version metadata alignment (pending)

Source-tree integration alternative:
integration/build294-onto-build285-source-tree
  └── PR #31: Build296 selective Work Center + Welcome Workspace port

GUI feature chain:
feature/openrouter-provider-intelligence
  └── PR #28: Build296 Welcome Workspace (older whole-chat-zoom variant)
       └── PR #29: Build297 Pollinations redirect hardening
            └── PR #34: Build298 Work Center navigation (mergeable=false)
                 └── PR #37: Build299 Work Center activity polish
```

## Archived / independent workstreams

Preserve the Build178 archive branch unchanged. Continue independent provider intelligence, agent/security, backup/restore, Penpot/MCP and GUI work where dependencies permit. See live status and project map for current heads; do not infer that every historical branch is active or integrated.
