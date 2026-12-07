> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 / verified:** Main = `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; Android metadata remains Build285 / 1.10.251 / code285. Build303 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341 (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780 (598 Full/Lite each, 101 suites each, Lint and APKs). Build301 passed both events (596 each).
>
> **PR #46 — preferred integration:** branch `integration/build303-mainline-port-v3`, head `451c5864c60984330c3cf6781daaeeef58032ddc`, 27 ahead / 0 behind main, 25 files. Includes Build296–303 selected ports, Work Center 2×2 responsive/accessibility work, welcome heading and action labels. Both exact-head push #47728421558 (1726) and PR #47728426389 (1727) passed source verification, Full/Lite tests, Lint, debug APK assembly, metadata, source archive, diagnostics and artifact uploads. Draft/open; owner review/device acceptance remain.
>
> **PR #47 — Fastest routing:** head `ec54ea00afee9b8dacea963060654451e4b0aefe`; PR run #47728063425 (1725) passed Full/Lite tests, Lint, debug APKs, metadata and artifact uploads. Wires Fastest to OpenRouter latency sort while preserving Free Only allowlist/no-fallback/zero-price controls.
>
> **PR #49 — actual provider attribution:** head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`; PR run #47728781818 (1731) passed all workflow steps and artifact uploads. Sends OpenRouter-only `X-OpenRouter-Metadata: enabled`, parses selected endpoint provider, preserves actual model/request ID/usage/cost and merges terminal streaming metadata.
>
> **PR #50 — credential-safe HTTP:** head `c191c48bd65872d08e5d3d46328506b7f33bae6c`; PR run #47728996265 (1732) passed all workflow steps and artifact uploads. Centralizes no-redirect HTTP clients for Pollinations auth, key policy, live model catalog and image generation; tests prove caller configuration cannot re-enable HTTP/HTTPS redirects.
>
> **PR #48 — documentation synchronization:** 19 GitHub project documents updated, including root/AetherAI entry points, Master Handoffs, roadmaps, branch inventory, agent design, OpenRouter research, build history and session log. Draft/open.
>
> **Superseded / unsafe:** PR #44 v2 is 24 ahead / 31 behind main and superseded by #46. PR #45 GUI-only changes are included in #46. PR #29 is unsafe as-is because ImageGeneratorService calls `followRedirects(true)` after false; PR #50 replaces it. Do not merge #44, #45 separately or #29.
>
> **Dropbox:** Three current Paper docs are populated and re-read after edits: Master Handoff, Universal Assistant Roadmap and Build/Integration History. The three old Markdown recovery copies remain unmodified because Paper reports “Document is unavailable” for edits.
>
> **Agent:** Main already propagates cancellation, bounds approval/step/verification waits, verifies results, records encrypted checkpoints and exposes interrupted work for owner review. WorkManager is a bounded review wake-up, not autonomous background execution.
>
> **Pollinations:** Quest-only server-attested policy and actual image attribution exist on feature line; phone image generation remains unverified. PR #50's redirect policy passed CI.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 / GitHub verified:** Main = `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; Android metadata remains Build285 / 1.10.251 / code285. Build303 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341 (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780 (598 Full/Lite each, 101 suites each, Lint and APKs). Build301 passed both events (596 each).
>
> **PR #46 — preferred integration:** branch `integration/build303-mainline-port-v3`, head `451c5864c60984330c3cf6781daaeeef58032ddc`, 27 ahead / 0 behind main, 25 files. Includes Build296–303 selected ports, Work Center 2×2 responsive/accessibility work, welcome heading and action labels. Both exact-head push #47728421558 (1726) and PR #47728426389 (1727) passed all steps: source verification, Full/Lite tests, Lint, debug APK assembly, metadata, source archive, diagnostics and artifact uploads. Draft/open; owner review/device acceptance remain.
>
> **PR #47 — Fastest routing:** head `ec54ea00afee9b8dacea963060654451e4b0aefe`; PR run #47728063425 (1725) passed all workflow steps, including Full/Lite tests, Lint, debug APKs and artifacts. Wires Fastest to OpenRouter latency sort while preserving Free Only allowlist/no-fallback/zero-price controls.
>
> **PR #49 — actual provider attribution:** latest head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`; PR run #47728781818 (1731) is in progress. Sends OpenRouter-only `X-OpenRouter-Metadata: enabled`, parses selected endpoint provider, preserves actual model/request ID/usage/cost and merges terminal streaming metadata.
>
> **PR #50 — credential-safe HTTP:** head `c191c48bd65872d08e5d3d46328506b7f33bae6c`; PR run #47728996265 (1732) is in progress. Centralizes no-redirect HTTP clients for Pollinations auth, key policy, live model catalog and image generation; tests prove caller configuration cannot re-enable HTTP/HTTPS redirects.
>
> **PR #48 — documentation synchronization:** 19 GitHub project documents updated, including root/AetherAI entry points, master handoffs, roadmaps, branch inventory, agent design, OpenRouter research, build history and session log. Draft/open.
>
> **Superseded / unsafe:** PR #44 v2 is 24 ahead / 31 behind main and superseded by #46. PR #45 GUI-only changes are included in #46. PR #29 is unsafe as-is because ImageGeneratorService calls `followRedirects(true)` after false; PR #50 replaces it. Do not merge #44, #45 separately or #29.
>
> **Dropbox:** Three current Paper docs (Master Handoff, Universal Assistant Roadmap, Build/Integration History) are populated and verified at revision 5 in Handoffs, Roadmap and Build-History. The three old Markdown recovery copies remain unmodified because Paper reports “Document is unavailable” for edits.
>
> **Agent:** Main already propagates cancellation, bounds approval/step/verification waits, verifies results, records encrypted checkpoints and exposes interrupted work for owner review. WorkManager is a bounded review wake-up, not autonomous background execution.
>
> **Pollinations:** Quest-only server-attested policy and actual image attribution exist on feature line; phone image generation remains unverified. PR #50 addresses redirect policy centrally.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 / current GitHub state:** Main = `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; Android metadata remains Build285 / 1.10.251 / code285. Build303 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341 (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780 (598 Full/Lite each, 101 suites each, Lint and APKs). Build301 passed both events (596 each).
>
> **PR #46 — preferred integration:** branch `integration/build303-mainline-port-v3`, latest head `451c5864c60984330c3cf6781daaeeef58032ddc`, 27 ahead / 0 behind main, 25 files. Includes Build296–303 selected ports, Work Center 2×2 responsive/accessibility work, welcome heading and action labels. Latest push #47728421558 (1726) and PR #47728426389 (1727) in progress. Draft/open.
>
> **PR #47 — Fastest routing:** head `ec54ea00afee9b8dacea963060654451e4b0aefe`; PR run #47728063425 (1725) in progress. Wires Fastest to OpenRouter latency sort while preserving Free Only allowlist/no-fallback/zero-price controls.
>
> **PR #49 — actual provider attribution:** latest head `1911e50dea06c11bcfad9dc1cf53f8b592eb6dc7`; PR run #47728781818 (1731) pending at last check. Sends OpenRouter-only `X-OpenRouter-Metadata: enabled`, parses selected endpoint provider, preserves actual model/request ID/usage/cost and merges terminal streaming metadata.
>
> **PR #50 — credential-safe HTTP:** head `c191c48bd65872d08e5d3d46328506b7f33bae6c`; PR run #47728996265 (1732) in progress. Centralizes no-redirect HTTP clients for Pollinations auth, key policy, live model catalog and image generation. Tests prove caller configuration cannot re-enable HTTP/HTTPS redirects.
>
> **PR #48 — documentation synchronization:** 15 GitHub docs updated, research record added; draft/open. Repository branch discovery returned 151 branches across paginated results; many are historical and not active work.
>
> **Superseded / unsafe:** PR #44 v2 is 24 ahead / 31 behind main and superseded by #46. PR #45 GUI-only changes are included in #46. PR #29 is unsafe as-is because ImageGeneratorService calls `followRedirects(true)` after false; PR #50 replaces it. Do not merge #44, #45 separately or #29.
>
> **Dropbox:** Three current Paper docs (Master Handoff, Universal Assistant Roadmap, Build/Integration History) are populated and verified at revision 4 in Handoffs, Roadmap and Build-History. The three old Markdown recovery copies remain unmodified because Paper reports “Document is unavailable” for edits.
>
> **Agent:** Main already propagates cancellation, bounds approval/step/verification waits, verifies results, records encrypted checkpoints and exposes interrupted work for owner review. WorkManager is a bounded review wake-up, not autonomous background execution.
>
> **Pollinations:** Quest-only server-attested policy and actual image attribution exist on feature line; phone image generation remains unverified. PR #50 addresses redirect policy centrally.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 / GitHub verification:** Current `main` = `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; Android metadata on main remains Build285 / 1.10.251 / code285. Build303 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341 (602 Full/Lite tests each, 103 suites each, Lint and debug APKs). Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780 (598 Full/Lite tests each, 101 suites each, Lint and APKs). Build301 passed both events (596 Full/Lite each).
>
> **PR #46 — preferred refreshed integration:** `integration/build303-mainline-port-v3`, latest head `451c5864c60984330c3cf6781daaeeef58032ddc`; 27 ahead / 0 behind main, 25 files, 946 additions / 54 deletions at last compare. Includes Build296–303 selected ports, Work Center 2×2 layout, semantic headings, TalkBack labels, touch targets, status presentation, optional host timestamps, plus welcome screen semantic heading and accessible action labels. Latest exact-head push #47728421558 (run 1726) and PR #47728426389 (run 1727) are in progress. Draft/open; no merge.
>
> **PR #44 v2:** head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; its original PR run #47716339061 passed, but it is 24 ahead / 31 behind main. Superseded by #46; do not merge or force-push.
>
> **PR #45 GUI precursor:** head `09138c1df5786a7d2f6f8901a287d7022f1a8920`; PR run #47727678495 in progress. Its GUI code is included and extended in #46; reconcile duplicate state after #46 validates.
>
> **PR #47 OpenRouter Fastest routing fix:** head `ec54ea00afee9b8dacea963060654451e4b0aefe`; PR run #47728063425 (1725) in progress. Wires the existing Fastest-to-latency policy into the Free Only request config, preserving allowlist/no-fallback/zero-price controls.
>
> **PR #49 selected-provider attribution:** latest head `722d656855693e2523de49f305c4cc514cc9daf7`. Adds the documented `X-OpenRouter-Metadata: enabled` header for OpenRouter only, parses the explicitly selected endpoint provider from `openrouter_metadata.endpoints.available`, preserves response model/request ID/usage/cost, and merges terminal streaming metadata. A new exact-head run had not yet been returned at this checkpoint; poll before claiming validation.
>
> **PR #48 documentation synchronization:** branch `docs/2026-12-06-live-sync-build303-pr44-research`, 15 files changed including research. Draft/open; documentation only. Branch discovery returned 151 repository branches across paginated results; do not assume every historical branch is active.
>
> **Dropbox:** Three new current Paper docs were created in Handoffs, Roadmap and Build-History and populated (revision 3). The three old recovery Markdown copies remain unmodified because the Paper edit service reports “Document is unavailable.”
>
> **Agent:** Current main already propagates cancellation, bounds approval/step/verification waits, verifies results, records encrypted checkpoints and exposes interrupted work for owner review. WorkManager is a bounded review wake-up, not autonomous background execution.
>
> **Pollinations:** Quest-only server-attested key/model policy and redirect hardening exist on the feature line. Physical-phone image generation and MIME verification remain open.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 / current GitHub state:** Main is `cd8c5cbef80cf54dd0a249710c083f1c7d581856`; Android Gradle metadata on main remains Build285 / 1.10.251 / code285. Build303 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341 (602 Full/Lite tests each, 103 suites each, Lint and debug APK assembly). Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780 (598 Full/Lite tests each, 101 suites each, Lint and APK assembly). Build301 passed both events (596 Full/Lite each).
>
> **Current integration candidate — PR #46:** `integration/build303-mainline-port-v3`, head `a55683db35200fbdf07bcae81233676981c201e7`, based on current main (via GUI branch PR #45). Current compare: **27 commits ahead / 0 behind**, 25 files, 946 additions / 54 deletions. It selectively ports Build296–303 Work Center/OpenRouter functionality and includes the GUI accessibility polish from PR #45. Exact-head PR CI #47727968604 / run #1724 is in progress; push #47727942566 / run #1723 is pending. Draft/open; do not merge until both exact-head events pass, full diff review completes and owner/device gates are satisfied.
>
> **PR #44 v2 is stale:** head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; its PR run #47716339061 passed all 16 steps, but current compare is 24 ahead / 31 behind. It is superseded by PR #46. Do not merge or force-push it.
>
> **GUI PR #45:** `feature/signal-loom-accessibility-responsive-polish`, head `09138c1df5786a7d2f6f8901a287d7022f1a8920`, PR CI #47727678495 / run #1699 in progress. Its code is included and extended in PR #46; reconcile duplicate PR state only after #46 validates.
>
> **OpenRouter routing fix — PR #47:** `fix/openrouter-fastest-routing-policy`, head `ec54ea00afee9b8dacea963060654451e4b0aefe`, PR CI #47728063425 / run #1725 in progress. Research/code audit found `sortForRoutingMode()` mapped “Fastest” to OpenRouter `sort: latency` but the Free Only request builder did not pass it into the provider config. The fix wires the selected sort through while preserving verified provider allowlist, `allow_fallbacks=false` and zero max-price caps.
>
> **Agent status:** The current main source already propagates coroutine cancellation, bounds approval/step/verification waits, verifies results, checkpoints owner tasks and makes interrupted work review-only. WorkManager is a bounded wake-up for owner review, not autonomous background execution. Continue recovery/provenance and owner/guest security; do not claim full autonomous execution.
>
> **Pollinations:** Server-attested Quest-only key policy, live model catalog, actual `x-model-used` attribution and redirect hardening are documented/implemented on the feature line. Real image generation on the owner's phone remains unverified; do not claim it works end-to-end until a real image and MIME are verified.
>
> **Dropbox:** The three legacy recovery Markdown files are readable through Dropbox fetch/list, but Paper edit reports “Document is unavailable.” GitHub docs are being synchronized; do not claim those Dropbox copies were updated. GitHub Actions artifacts are not considered Dropbox backups until uploaded and independently re-listed.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; actual provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 (verified against GitHub):** Current `main` is `cd8c5cbef80cf54dd0a249710c083f1c7d581856` (“docs: record Build301-303 feature stack validation”). Mainline Gradle metadata still reports Build285 / 1.10.251 / versionCode 285. Build303 feature head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed push #47715399345 and PR #47715405341; each passed 602 Full + 602 Lite tests across 103 suites per variant, Lint and Full/Lite debug APK assembly. Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780; each passed 598 Full/Lite tests across 101 suites per variant, Lint and APK assembly. Build301 passed both events (596 Full/Lite each).
>
> **PR #44 correction:** `integration/build303-mainline-port-v2` head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1` passed PR CI #47716339061 (all 16 job steps succeeded). A fresh compare against current `main` now reports **24 commits ahead / 31 behind**, not 24 ahead / 0 behind. “0 behind” was true only at branch creation. PR #44 remains draft/open and is not ready to merge until the 31-commit mainline delta is reconciled and exact-head CI reruns. Do not force-push, merge wholesale, or treat the earlier green CI as validation of a rebased result.
>
> **Integration/release distinction:** PR #44 is not merged. Main remains Build285. Build303 is a validated feature-branch build, not the current main APK. Generated APKs are debug artifacts, not release-signed or device-accepted.
>
> **Active open draft PRs at inspection:** #44 integration; #43 Build303 health UI; #42 Build302 endpoint health/cache; #41 Build301 redirect hardening; #40 Build295 version metadata; #39 Build300 privacy; #37 Build299 Work Center polish; #34 Build298 navigation; #31 Build296 selective Work Center/Welcome; #29 Build297 Pollinations redirect hardening; #28 older Welcome Workspace alternative (do not merge as-is: whole-chat zoom); #16 Build291 chat-approved private notes; #13 Build289 encrypted owner-approved notes; #11 Build287 response-only zoom. #38/#35 are superseded metadata alternatives. Verify live state before action.
>
> **Next:** reconcile PR #44 against current main; keep GUI accessibility/adaptive polish moving on a fresh main-based branch; continue OpenRouter attribution/free-price guardrails; advance agent recovery/security, Pollinations image generation, backup/restore and Penpot/MCP independently.
>
> **Invariants:** Free Only default; no automatic paid provider/fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved permissions/background execution; actual provider/model attribution only from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health remains informational until separately approved and tested as routing policy; preserve response-only zoom and truthful Work Center activity.

---

> **AUTHORITATIVE LIVE CHECKPOINT — December 6, 2026 (verified against GitHub):** Current `main` is `cd8c5cbef80cf54dd0a249710c083f1c7d581856` (commit: “docs: record Build301-303 feature stack validation”). Mainline Android Gradle metadata still reports Build285 / 1.10.251 / versionCode 285. Build303 feature head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` passed both exact-head events: push #47715399345 and PR #47715405341; each passed 602 Full + 602 Lite tests across 103 suites per variant, Lint and Full/Lite debug APK assembly. Build302 exact head `4b3f30a7156a48d32413677baee5394ad4064262` passed push #47714720766 and PR #47714725780; each passed 598 Full/Lite tests across 101 suites per variant, Lint and APK assembly. Build301 passed both events (596 Full/Lite each).
>
> **PR #44 correction:** `integration/build303-mainline-port-v2` head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1` passed PR CI run #47716339061 (all 16 job steps succeeded; source verification, Full/Lite tests, Lint, debug APK assembly, metadata and artifact uploads). However, a fresh compare against current `main` now reports **24 commits ahead / 31 behind**, not 24 ahead / 0 behind. The earlier “0 behind” statement was true only at branch creation. PR #44 remains draft/open and is not ready to merge until the 31-commit mainline delta is reconciled and exact-head CI is rerun. Do not force-push, merge wholesale, or treat the earlier green CI as validation of a rebased result.
>
> **Integration / release distinction:** PR #44 is an integration candidate, not merged. Main remains Build285. Build303 is a validated feature-branch build, not the current main APK. All generated APKs discussed here are debug artifacts, not release-signed or device-accepted.
>
> **Active open draft PRs at this inspection:** #44 (selective Build303 mainline integration), #43 (Build303 health UI), #42 (Build302 endpoint health/cache), #41 (Build301 redirect hardening), #40 (Build295 version metadata), #39 (Build300 privacy disclosure), #37 (Build299 Work Center polish), #34 (Build298 navigation), #31 (Build296 selective Work Center/Welcome integration), #29 (Build297 Pollinations redirect hardening), #28 (older Welcome Workspace alternative; do not merge as-is because it uses whole-chat zoom), #16 (Build291 chat-approved private notes), #13 (Build289 encrypted owner-approved notes), and #11 (Build287 response-only zoom). #38 and #35 are superseded Build295 metadata alternatives. Verify current PR state before taking action.
>
> **Immediate next work:** (1) reconcile PR #44 against current main without disturbing the historical stack; (2) update docs and branch inventory; (3) continue GUI accessibility/adaptive polish on a fresh main-based feature branch; (4) continue OpenRouter actual request attribution, cost/Free Only guardrails and catalog security; (5) independently advance agent recovery/security, Pollinations image generation, backup/restore and Penpot/MCP. Physical-phone tests and owner approval remain separate gates.
>
> **Product invariants:** Free Only default; no automatic paid provider or paid fallback; exact-action owner approval for writes; owner/guest separation; no model self-authorization; no unapproved new permissions/background execution; actual provider/model attribution must come from response/host metadata; request-level ZDR does not prove account-level ZDR-only; endpoint health is informational until separately approved and tested as routing policy; preserve response-only pinch zoom and truthful Work Center activity.

---

# NOUS Master Handoff — December 6, 2026 — Build303

Live status: NOUS_STATUS_2026-12-06_BUILD303.md  
Repository: https://github.com/rjmjr69/Nous  
Current frontier: Build303 — OpenRouter endpoint health in Model Manager  
Version: 1.10.290 / code 303  
PR: https://github.com/rjmjr69/Nous/pull/43  
Exact head: c7c9f1d28e2f352bf66a0fefd69092410e9936f1  
Base: Build302 branch head 4b3f30a7156a48d32413677baee5394ad4064262.

## Mission and invariants

NOUS remains a lightweight, free-first, owner-controlled Android universal assistant. The app owns permissions and execution policy; model output cannot grant itself authority.

- Free Only default; paid APIs never automatic fallbacks.
- Exact-action owner approvals, owner/guest separation and one-use grants.
- External writes, new permissions, background execution, signing and publication remain owner gates.
- Actual provider/model attribution must come from execution metadata.
- OpenRouter request-level ZDR flags do not prove account-level ZDR-only.
- Preserve response-only zoom, chat-first UI and truthful Work Center activity.
- Build from committed AetherAI source, never the stale Build178 root ZIP.
- Exact-head CI required; debug APKs are not release-signed.

## Build303 UI changes

Model Manager now shows provider health beneath the OpenRouter model catalog:
- raw status code;
- 30-minute uptime;
- p50 latency and throughput;
- up to four endpoint rows;
- unavailable/stale text if no current snapshot exists.

Presentation helper: OpenRouterEndpointHealthPresentation. Tests verify that status code 0 is displayed literally (not interpreted as healthy) and missing health metrics are reported as unavailable.

Build303 exact-head CI:
- push #47715399345 in progress;
- PR #47715405341 in progress.
Do not claim pass until both complete.

## Build302 data foundation

Build302 PR #42 adds optional endpoint health metadata to OpenRouterEndpointCatalog:
- provider status code;
- uptime 5m/30m/1d;
- p50/p75/p90/p99 latency and throughput;
- persistence and restore;
- backwards compatibility for cache entries without health object;
- range checks.

Health is informational only; no route ranking, eligibility or fallback changes. Build302 CI:
- push #47714720766 in progress;
- PR #47714725780 passed (598 Full/Lite tests each across 101 suites, Lint and APK assembly).

## Build301 completed

Build301 PR #41 passed exact-head push #47713572635 and PR #47713578141:
596 Full + 596 Lite tests across 101 suites each, zero failures/errors, Lint, debug APK assembly, source verification, metadata, source archive, diagnostics and artifact uploads.

It disables HTTP and HTTPS redirects for the authenticated OpenRouter model and endpoint catalog clients while preserving required Bearer authentication and timeouts. Official endpoint docs: https://openrouter.ai/docs/api/api-reference/endpoints/list-endpoints.

## Earlier validation

- Build300 PR #39 passed 594 Full/Lite tests each, 100 suites.
- Build299 PR #37 passed 592 Full/Lite tests each, 100 suites.
- Build298 PR #34 passed 590 Full/Lite tests each, 100 suites.
- Build295 metadata PR #40 passed; version 1.10.282 / code 295.
- Build296 selective integration PR #31 passed both PR and push events.
- Build297 Pollinations redirect hardening PR #29 passed; phone image generation remains unverified.

## Branch map

GUI/provider stack:
#29 Build297 → #34 Build298 → #37 Build299 → #39 Build300 → #41 Build301 → #42 Build302 → #43 Build303.

Mainline:
- PR #32 merged Work Center component; run #1618 passed 590 Full/Lite tests, Lint and debug APKs.
- PR #36 merged trusted-intent positive-control test.
- PR #40 Build295 metadata passed CI but remains draft/open.
- PR #41 Build301 passed both exact-head CI events but remains draft/open.

Selective integration:
- PR #31 Build296 selective integration passed both events; compare against the GUI chain before selecting integration.

Source migration:
- PR #7 is 202 ahead / 34 behind, 325 files, mergeable=false. See NOUS_PR7_SOURCE_MIGRATION_REVIEW_DISPOSITION_2026-12-06.md. Do not merge or force-push wholesale.

Owner approvals / notes / zoom:
- PR #16 Build291 push #1381 passed, 23 ahead / 0 behind.
- PR #13 Build289 push #1364 passed, 24 ahead / 1 behind.
- PR #11 Build287 response-only zoom push #1352 passed, 20 ahead / 14 behind.
Keep separate pending ancestry reconciliation.

## Parallel work

Continue OpenRouter catalog/model intelligence and route attribution; agent execution/security; Pollinations image generation; Work Center GUI/accessibility; encrypted backup/restore; Dropbox artifact verification; Penpot/MCP; PR #7 selective reconciliation.

## Immediate actions

1. Poll Build302 and Build303 exact-head push/PR CI.
2. Verify backward-compatible endpoint cache restore.
3. Review Model Manager health text and compact phone layout.
4. Keep health informational; no route ranking until separately designed and validated.
5. Keep other workstreams moving in parallel.

## Owner gates

Physical device, image generation, actual provider attribution, ZDR-only account settings, paid API use, new permissions, external writes, signing and publication require owner intervention.


## Build302 PR-event validation milestone — December 6, 2026, approximately 6:35 PM EST

Build302 exact-head PR run #47714725780 (run #1692) **passed**:
- Full unit tests: 598/598 across 101 suites; zero failures/errors.
- Lite unit tests: 598/598 across 101 suites; zero failures/errors.
- Full/Lite Android Lint passed.
- Full/Lite debug APK assembly passed.
- Source verification, APK metadata, committed source archive, diagnostics, test/lint reports and artifact uploads passed.
- Version metadata: 1.10.289 / code 302.
- Full APK SHA-256: `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`.
- Lite APK SHA-256: `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Debug only; not release-signed.

Build302 push run #47714720766 remains in progress.

## Build303 head / CI refresh — December 6, 2026, approximately 6:35 PM EST

After adding Robolectric persistence coverage for health metadata round-trip and legacy cached endpoint records without a health object, Build303 PR #43 advanced to exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`.
- push run #47715399345 (run #1696) in progress;
- PR run #47715405341 (run #1697) in progress.
The prior Build303 runs on the older head were superseded by this exact-head validation. The new persistence tests are part of the current PR diff.


## Build302 complete exact-head CI milestone — December 6, 2026, approximately 6:40 PM EST

Both Build302 workflow events passed on exact head `4b3f30a7156a48d32413677baee5394ad4064262`:
- PR run #47714725780 / #1692: success.
- Push run #47714720766 / #1691: success.
- Each passed source verification, Full/Lite tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 598/598 across 101 suites; Lite 598/598 across 101 suites; zero failures/errors.
- PR run #1692 Full APK SHA-256 `2a6648620b0f28b3ff1d77d2ead5a378e3b70cbadc7523f47b14a6f3530d3cdf`; Lite `5239dd9aeb38e2c96329c551620a616fdc0c5bb843c85ebab2793781583b481b`.
- Push run #1691 Full APK SHA-256 `74802b92a66a21cc55e183f0fbf845e8dc8727af969b74919c619b91f8a5566b`; Lite `ee6648c7b8b400dd2ae21892846cd770d8e860266682fea58cd49957aeddd121`.
- Debug APKs only; not release-signed. GitHub Actions artifacts have not been copied to Dropbox or physically installed.

Build303 current head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1` is validating with added Robolectric cache persistence and legacy-cache tests. Push #47715399345 and PR #47715405341 are in progress.


## Mainline integration candidate — PR #44 (December 6, 2026)

A clean branch based on current main was created: `integration/build303-mainline-port-v2`, PR #44. Base `38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678`; head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; 24 commits ahead / 0 behind at creation; 24 changed files, 889 additions, 43 deletions; app version 1.10.290 / code 303. GitHub reports mergeable=true. PR run #47716339061 / #1698 is in progress; no push-event run returned at latest query.

This branch selectively ports Build296 Welcome Workspace, Build298 dedicated Work Center navigation, Build299 Work Center activity polish, Build300 privacy disclosure, Build301 authenticated endpoint redirect rejection, Build302 endpoint health/cache support and Build303 Model Manager health UI. It does not merge the divergent historical feature stack wholesale. The current main already had the Work Center component from PR #32 but not MainActivity navigation integration.

See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [integration handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md). Exact-head validation of PR #44 is mandatory; green feature-stack runs do not validate this clean integration result. Keep PR draft/open pending owner review and physical-device acceptance.


## Build303 complete exact-head CI milestone — December 6, 2026, approximately 6:50 PM EST

Both Build303 workflow events passed on exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`:
- PR run #47715405341 / #1697: success.
- Push run #47715399345 / #1696: success.
- Each passed source verification, Full/Lite unit tests, Full/Lite Android Lint, Full/Lite debug APK assembly, APK metadata, source archive, diagnostics/test/lint reports and artifact uploads.
- Each run: Full 602/602 across 103 suites; Lite 602/602 across 103 suites; zero failures/errors.
- Push run #1696 Full APK SHA-256 `bfa0a44471afe19235ead7a95d2bd07a674fe8e74aafd407e95911470b437576`; Lite `2390ecc8e84f80f2b0ffd7b011fb1fc644bc00ddf621dfb1c5cc5b7f62587c5e`.
- PR run #1697 Full APK SHA-256 `dfd1d0204f8adaf2f637653b231525a526b7304fa28adbd77d1089995007fb01`; Lite `36854d91010c313d0a66bb91c34331fb67d5e2df750ac2b76a26b57f9614b1aa`.
- Debug APKs only; not release-signed.

## Mainline integration PR #44 validation

Clean main-based PR #44 is now the integration candidate. Exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`, 24 commits ahead / 0 behind at creation, 24 changed files. PR run #47716339061 / #1698 remains in progress. Feature-stack CI does not validate this integration result.
