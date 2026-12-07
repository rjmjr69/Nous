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

> **Live checkpoint — December 6, 2026, approximately 6:50 PM EST:** Build303 and Build302 feature-stack CI passed both events; Build301 passed both. Clean mainline integration PR #44 is now in CI (#47716339061). Do not merge divergent historical branches wholesale. See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md).

> **Live checkpoint — December 6, 2026, approximately 6:45 PM EST:** PR #44 is the clean main-based integration candidate for Build296–303 features; PR CI #47716339061 is in progress. Do not merge divergent historical feature branches wholesale. Read [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md).

> **Live checkpoint — December 6, 2026, approximately 6:35 PM EST:** Build303 PR #43 is validating current head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; Build302 PR-event CI passed, push event active; Build301 both events passed. Build300/299/298/295 metadata and Build296 selective integration passed. PR #7 remains divergent and unmergeable. See [Build303 live status](NOUS_STATUS_2026-12-06_BUILD303.md).

> **Live checkpoint — December 6, 2026, approximately 6:30 PM EST:** Build303 PR #43 adds Model Manager endpoint health display; Build302 PR #42 captures endpoint health. Both are in CI. Build301 PR #41 passed both exact-head CI events; Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains divergent and unmergeable. See [Build303 live status](NOUS_STATUS_2026-12-06_BUILD303.md).

> **Live checkpoint — December 6, 2026, approximately 6:25 PM EST:** Build302 PR #42 is validating OpenRouter endpoint health metadata. Build301 PR #41 passed both exact-head CI events; Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains divergent and unmergeable. See [Build302 live status](NOUS_STATUS_2026-12-06_BUILD302.md).

> **Live checkpoint — December 6, 2026, approximately 6:20 PM EST:** Build301 PR #41 passed exact-head push and PR CI (596 Full/Lite tests each, Lint and APK assembly). Build300/299/298/295 exact-head CI passed and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md).

> **Live checkpoint — December 6, 2026, approximately 6:15 PM EST:** Build301 PR #41 pull-request CI passed 596 Full/Lite tests, Lint and APK assembly; its push run remains in progress. Build300/299/298/295 exact-head CI passed and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md).

> **Live checkpoint — December 6, 2026, approximately 6:10 PM EST:** Build301 PR #41 is validating credential redirect hardening. Build300/299/298/295 exact-head CI passed, and Build296 selective integration passed both events. PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for current gates.

> **Live checkpoint — December 6, 2026, 6:05 PM EST:** Build301 PR #41 is validating OpenRouter authenticated catalog redirect hardening. Build300 and Build295 metadata exact-head CI passed. Build296 integration PR #31 passed both CI events. Source migration PR #7 remains divergent and unmergeable; no blind merge. See [Build301 live status](NOUS_STATUS_2026-12-06_BUILD301.md) for current gates.

> **Live checkpoint — December 6, 2026, 5:55 PM EST:** Build300 privacy disclosure PR #39 is open and awaiting exact-head CI. PR #40 is the latest Build295 metadata alignment candidate; PR #31 source-tree integration CI passed both events. Current GUI chain #34/#37/#39 remains stacked; device acceptance and source-tree integration are separate gates. See [Build300 live status](NOUS_STATUS_2026-12-06_BUILD300.md) for exact runs and next actions.

# NOUS Roadmap to Completion — December 6, 2026

This roadmap is the delivery plan from the original Android AI assistant concept through the current Build294 source-tree integration and the remaining path to a dependable personal universal assistant.

## Product destination

NOUS is a lightweight, owner-controlled Android personal assistant with a familiar chat surface, modular free-first AI providers, a trustworthy capability/agent execution layer, persistent encrypted owner knowledge, and modular integrations. The assistant may plan and research broadly, but only app-owned policy can authorize execution. Free use is the default; paid services require explicit owner authorization.

## Delivery principles

1. **One source of truth:** committed `AetherAI/` Gradle project; no stale root ZIP selection.
2. **Feature branches stay independent until validated:** each workstream has its own PR, tests and clear integration point.
3. **Build numbers are not releases:** a feature branch passing CI is not a signed APK or a production release.
4. **Evidence before merge:** exact-head Full/Lite tests, lint, APK build, source archive and diagnostics.
5. **Owner control:** no paid API, external write, broad permission, production signing or release without explicit approval.
6. **No silent degradation:** provider, privacy, capability and approval failures must be visible and fail closed.
7. **Phone-first acceptance:** automated CI is necessary but does not prove touch gestures, installation, battery use or actual provider behavior.

## Milestone map

| Era | Work | Outcome | Remaining gate |
|---|---|---|---|
| Initial Aether AI / NOUS | Gemini-first Android assistant, chat UI, image and provider ambitions | Product concept and early Android app | Consolidate into committed source |
| Builds 140–186 | Gemini quota resilience, fallback routing, chat UX, response zoom requirements, image generation fixes | Requirements and iterative app fixes | Verify actual provider attribution and image generation |
| Builds 206–214 | Capability manager, research workspace, OpenRouter tool calling and trusted tool runtime | App-owned tool schemas and bounded model tool loop | Integration, exact approvals and security review |
| Builds 215–239 | Task coordinator/jobs/checkpoints, provenance, permission necessity, OpenRouter universal provider | Agent orchestration and provider foundation | Recovery/replay and endpoint eligibility validation |
| Builds 240–255 | Provider hardening, diagnostics, backup/restore, encrypted workspace and owner memory | Security, portability and observability foundations | Independent fixtures, restore exclusions, phone testing |
| Builds 256–280 | Generic MCP, OAuth/PKCE, Penpot session/inspection, owner approvals, source-tree CI migration | Read-only integration and committed source delivery | PR #7 CI/review and phone acceptance |
| Builds 281–285 | Quest-only Pollinations image route, Signal Loom, adaptive navigation, capability intelligence and Model Manager | GUI/provider/image feature set | PR #22 source-tree CI and device acceptance |
| Builds 286–294 | Owner approval review/inbox, response zoom, encrypted notes, chat note tool, strict privacy | Current Build294 feature candidate | PR #24 source-tree port and end-to-end integration |
| Build295+ | GUI completion, agent capability safety, provider quality, backup and integrations | A coherent usable assistant | Milestone gates below |

## Current delivery chain (do not reorder)

### Gate 1 — PR #7: source tree and CI
- Base: `main`; head: `migration/build280-source-tree-ci`.
- Current latest known head at handoff: `beeec457b5a4dca64cf77314ad41a151b304fc5a`; fix commit `e2b32125a5426e35853a6a6e40a03920ac0572ec` is under run #1517.
- Earlier PR run #1511 failed because the state machine did not allow the executor's intentional `PLANNING -> BLOCKED` trusted-intent mismatch path.
- Exit criteria: #1517 and updated PR CI green; no unresolved critical review comments; workflow builds only committed source; diagnostics and artifacts retained.

### Gate 2 — PR #22: Build285 GUI/provider/image port
- Base: PR #7 source migration branch.
- Scope: Signal Loom composition, responsive navigation, Model Manager capability cards, OpenRouter capability formatter, Pollinations Quest-only image route/key policy.
- Earlier run #1515 failed on the same state-machine bug inherited from PR #7.
- Exit criteria: sync to fixed PR #7, Full/Lite tests, lint and Full/Lite APK builds green; verify UI policy and image key/Quest boundaries.

### Gate 3 — PR #24: Build294 security/agent integration port
- Base: PR #22 integration branch.
- Scope: owner approval review/inbox, trusted intent, encrypted owner notes, chat note tool, strict-privacy OpenRouter routing and response-only zoom.
- Exact-head PR workflow had not yet been returned at handoff.
- Exit criteria: sync from validated #22; no dropped source files; tests cover owner intent binding, guest isolation, approval exactness, note encryption, zoom behavior, strict-privacy endpoint failure and no paid fallback; Full/Lite CI green.

### Gate 4 — mainline consolidation
- Merge PR #7, then #22, then #24 in dependency order only after exact-head checks.
- Re-run the full workflow on main after each merge or use a merge queue if available.
- Update README, project map, branch inventory, build history, status and handoff at each merge.
- Preserve the archive branch; do not merge old Build178 ZIP snapshots.

For current OpenRouter and Pollinations API behavior, use [provider privacy and Pollinations authentication research](NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md).

## Parallel workstreams after the source integration gates

### A. GUI / Signal Loom (highest visible product priority)
- Audit current Compose screens and navigation after PR #22.
- Complete empty-chat welcome state: visible only when no conversation exists and idle; disappears on first message.
- Make chat the default and keep navigation predictable across phone widths and accessibility/font settings.
- Work Center should present tasks, approvals, recent research and saved notes without cluttering chat.
- Provider/model route card should show actual provider, exact model ID, routing mode, eligibility and privacy status.
- Approval UI should show exact action, target, arguments summary, risk, expiry and deny/approve controls; no ambiguous bulk approval.
- Response-only pinch zoom: 0.8x–2.4x, per assistant message, double-tap reset; preserve one-finger scroll, text selection and image preview.
- Add loading/empty/error/offline states and accessibility semantics.
- Exit criteria: screenshot/visual review plus Full/Lite CI and phone acceptance.

### B. Agent execution and security
- Maintain the untrusted planner / trusted executor boundary.
- Ensure every tool is backed by a real handler and schema; no phantom tools.
- Bind task ID, owner session, original user intent, tool name and exact arguments into approval.
- Test stale, expired, replayed, mismatched and guest-session grants.
- Test planner goal drift, provenance injection and malicious external content.
- Add bounded concurrency, step count, timeouts, payload sizes and cancellation recovery.
- Ensure durable checkpoints cannot replay an already executed external action.
- Keep external writes disabled unless separately designed, permissioned and explicitly approved.
- Exit criteria: adversarial tests, review of security-sensitive diffs, Full/Lite CI and documented threat model.

### C. Provider intelligence / OpenRouter
- Parse current catalog data rather than relying on static assumptions.
- Validate model IDs, supported parameters, context, modalities and current pricing.
- Free Only must require a verified zero-price model/endpoint; max price ceilings remain zero and fallback is disabled.
- BYOK must require fresh owner confirmation; storing a key alone is not permission.
- Strict privacy filters endpoints and fails closed when none qualify.
- Report actual provider/model, routing mode and fallback/eligibility reason.
- Redact credentials from logs, diagnostics and crash reports.
- Add tests for malformed/stale catalog, changed pricing, unsupported modalities, unavailable models and provider 429/quota recovery.
- Exit criteria: deterministic policy tests and a real low-risk live request from the phone, with owner approval for any paid use.

### D. Image generation
- Keep Pollinations Quest-only authentication separate from anonymous routes.
- Verify key retrieval, secure storage, no key leakage, correct endpoint/model IDs, MIME parsing, response validation and fallback behavior.
- Display a truthful error when no eligible image route exists.
- Add size/dimension/time limits and duplicate request protection.
- Exit criteria: generate an image from the phone, inspect actual result, verify diagnostics and no paid fallback.

### E. Backup, restore and private memory
- Independent encrypted fixtures for each backup version; test wrong passphrase, tampered AAD, invalid KDF parameters and truncated payload.
- Verify provider credentials round-trip while transient owner unlock/approval grants do not.
- Test note encryption, deletion, export policy and guest isolation.
- Ensure backup import is transactional and corruption cannot partially overwrite a working vault.
- Exit criteria: full round-trip tests and owner-approved phone restore test.

### F. MCP / Penpot and future integrations
- Penpot remains read-only; test installation, OAuth callback, PKCE, token storage, disconnect, session replacement and stale connection replies.
- Keep fixed allowlisted templates, bounded response sizes, no arbitrary code and no write methods.
- Add integrations only with least privilege, explicit owner consent, clear permission explanation and revocation.
- Pages hosting remains a separate optional setup; no public deployment is claimed while Pages is disabled.

### G. CI, release and artifact delivery
- Keep direct-source CI authoritative.
- Full and Lite variants must both build and test.
- Upload debug APKs, metadata, test/lint reports, source archive and diagnostics on success.
- Upload diagnostic reports on failure.
- Pin/upgrade GitHub Actions responsibly and address Node runtime deprecation notices.
- Keep release signing separate from debug builds.
- Decide whether to reuse or recover the existing keystore; back it up safely; only then configure signing secrets.
- Exit criteria: reproducible signed APK, checksum, changelog, release notes, installation/upgrade test and owner approval.

## Definition of done

NOUS is ready for a first dependable owner release when all are true:

- One canonical main branch contains the complete reviewed Android source.
- Main CI is green for Full and Lite and produces installable debug artifacts.
- Phone acceptance passes core chat, GUI, provider, image, approvals, private notes, backup/restore and guest isolation.
- Free Only and strict privacy are accurately represented and fail closed.
- Actual provider/model attribution is visible and diagnostics redact secrets.
- Owner approvals are exact, scoped, expiring and replay-resistant.
- No unapproved paid API, external write or broad permission is enabled.
- Release signing is configured only with owner approval; key backup/recovery is documented.
- Current roadmap, project map, branch inventory, build history and master handoff agree.

## Not a release blocker for first usable build (but keep on roadmap)

- Additional provider integrations beyond the stable free-first core.
- Advanced autonomous background jobs.
- More MCP connectors beyond read-only Penpot.
- Optional public Penpot plugin hosting.
- Deep adaptive personalization beyond basic responsive/accessibility behavior.

## First 5 actions when work resumes

1. Inspect run #1517 and PR #7 latest head.
2. Fix/sync PR #22 and rerun CI.
3. Sync and validate PR #24.
4. Create Build295 GUI branch with screenshot-reviewable Work Center/Signal Loom improvements.
5. Update every canonical doc with verified run IDs, PR heads, artifact links and phone acceptance state.
