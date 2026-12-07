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

> **Authoritative continuation — December 6, 2026, approximately 6:50 PM EST:** Build303 PR #43 passed both exact-head events (#47715399345/#47715405341), 602 Full + 602 Lite tests across 103 suites each, Lint and debug APK assembly. Build302 PR #42 passed both events, 598 Full/Lite each. Build301 #41 passed both events, 596 Full/Lite each. Clean mainline integration PR #44 is current; PR run #47716339061 in progress. See [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md).

> **Authoritative continuation — December 6, 2026, approximately 6:45 PM EST:** Clean mainline integration PR #44 is current: branch `integration/build303-mainline-port-v2`, base main at `38fcb8d01fdf27aa9b75ff1f44deccf7bbba0678`, head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`, 24 commits ahead / 0 behind at creation, 24 files changed. PR run #47716339061 is in progress. Read [mainline integration status](NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [integration handoff](NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md) before attempting a merge. Feature-stack PRs remain separate and green CI does not validate the mainline integration.

> **Authoritative live checkpoint — December 6, 2026, approximately 6:40 PM EST:** Build303 PR #43 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; push #47715399345 and PR #47715405341 in progress. Build302 PR #42 passed both exact-head events with 598 Full + 598 Lite tests across 101 suites each, Lint and APK assembly. Build301 both exact-head events passed (596 Full + 596 Lite). Build300/299/298/295 metadata and Build296 selective integration passed. PR #7 remains divergent and unmergeable. See [Build303 status](NOUS_STATUS_2026-12-06_BUILD303.md) and [Build303 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md).

> **Authoritative live checkpoint — December 6, 2026, approximately 6:35 PM EST:** Build303 PR #43 exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; push #47715399345 and PR #47715405341 in progress. Build302 PR run #47714725780 passed 598 Full/Lite tests each across 101 suites, Lint and APK assembly; push #47714720766 in progress. Build301 both exact-head events passed. Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains divergent and unmergeable. See [Build303 status](NOUS_STATUS_2026-12-06_BUILD303.md) and [Build303 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md).

> **Authoritative live checkpoint — December 6, 2026, approximately 6:30 PM EST:** Build303 PR #43 is current, exact head `aa651b8cc60536d56ac2e042e5f936d1f4757d2d`, push #47715066618 and PR #47715079160 in progress. Build302 PR #42 push #47714720766 and PR #47714725780 in progress. Build301 PR #41 passed both exact-head CI events (596 Full + 596 Lite tests across 101 suites each). Build300/299/298/295 metadata passed; Build296 selective integration #31 passed both events. PR #7 remains divergent and unmergeable. Read [Build303 status](NOUS_STATUS_2026-12-06_BUILD303.md), [Build303 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD303.md).

> **Authoritative live checkpoint — December 6, 2026, approximately 6:25 PM EST:** Build302 PR #42 is current, exact head `4b3f30a7156a48d32413677baee5394ad4064262`; push #47714720766 pending and PR #47714725780 queued. Build301 PR #41 fully passed push/PR CI with 596 Full + 596 Lite tests across 101 suites each. Build300/299/298/295 metadata passed; Build296 selective integration #31 passed both events. PR #7 is 202 ahead / 34 behind and unmergeable. Read [Build302 status](NOUS_STATUS_2026-12-06_BUILD302.md), [Build302 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD302.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD302.md). Older sections are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, approximately 6:20 PM EST:** Build301 PR #41 fully passed exact-head push #47713572635 and PR #47713578141: 596 Full + 596 Lite tests, 101 suites each, Lint and debug APK assembly. Build300/299/298/295 metadata CI passed; Build296 selective integration PR #31 passed both events. PR #7 is 202 ahead / 34 behind, 325-file divergent and unmergeable. Read [Build301 status](NOUS_STATUS_2026-12-06_BUILD301.md), [Build301 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md). Older sections are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, approximately 6:15 PM EST:** Build301 PR #41 exact-head PR run #47713578141 passed 596 Full + 596 Lite tests across 101 suites each, Lint and APK assembly; push #47713572635 is still in progress. Build300/299/298/295 metadata CI passed; Build296 selective integration PR #31 passed both events. PR #7 is 202 ahead / 34 behind, 325-file divergent and unmergeable. Read [Build301 status](NOUS_STATUS_2026-12-06_BUILD301.md), [Build301 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md). Older sections are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, approximately 6:10 PM EST:** Build301 PR #41 is current, exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`, push #47713572635 and PR #47713578141 in progress. Build300 PR #39 passed both exact-head events (594 Full + 594 Lite, 100 suites each); Build299 PR #37 passed #47713019584 (592 Full + 592 Lite); Build298 PR #34 passed #47712991348 (590 Full + 590 Lite); Build295 metadata PR #40 passed #47712827374. Build296 selective integration PR #31 passed both events. PR #7 is 202 ahead / 34 behind, 325-file divergent and unmergeable. Read [Build301 status](NOUS_STATUS_2026-12-06_BUILD301.md), [Build301 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md). Older sections are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, 6:05 PM EST:** Current feature frontier Build301, PR #41, version 1.10.288 / code 301, head `ab37d27251fac0909c582eaa6cc35709aa4fe341`; push #47713572635 and PR #47713578141 in progress. Build300 PR #39 passed both exact-head CI events (594 Full + 594 Lite, Lint and APKs). Build295 metadata PR #40 passed #47712827374. Build296 PR #31 passed both CI events. PR #7 is 202 ahead / 34 behind, 325-file divergent and unmergeable; do not merge as-is. Read [Build301 status](NOUS_STATUS_2026-12-06_BUILD301.md), [Build301 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md). Older sections below are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, 5:55 PM EST:** The current feature frontier is Build300, PR #39, version 1.10.287 / code 300, exact head `e05e319abed12d742508938c01d3a5891750720a`; PR #47713044919 and push #47713039431 are in progress. Build299 PR #37 run #47713019584 and Build298 PR #34 run #47712991348 are in progress. Build296 selective integration PR #31 passed #47711370504 and #47711364709. Build295 metadata PR #40 is the current v3 candidate; run #47712827374 is in progress; #38/#35 are superseded. Read [Build300 status](NOUS_STATUS_2026-12-06_BUILD300.md), [Build300 handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD300.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06_BUILD300.md). Older sections below are historical snapshots.

> **Authoritative live checkpoint — December 6, 2026, 5:45 PM EST:** Build295 Work Center component PR #32 and trusted-intent test PR #36 are merged to `main`. Mainline Gradle metadata still reports Build285; PR #38 is the replacement Build295 version alignment (1.10.282 / code 295), pending exact-head validation. Current GUI chain: PR #29 Build297 passed run #1648; PR #34 Build298 has run #1656 in progress and GitHub reports `mergeable=false`; PR #37 Build299 has runs #1657/#1658 in progress. PR #31 is the selective Build296 source-tree integration path (PR run #1651 passed; push #1650 in progress). See [live status](NOUS_STATUS_2026-12-06_BUILD299.md), [Build299 master handoff](NOUS_MASTER_HANDOFF_2026-12-06_BUILD299.md), and [resume order](NOUS_RESUME_READ_ORDER_2026-12-06.md). All older checkpoints below are historical snapshots.


> **Authoritative continuation checkpoint — December 6, 2026:** Build294 is the latest feature integration candidate, and Build295 GUI work is now underway. Mainline delivery chain: PR #7 (committed-source CI), #22 (Build285 Signal Loom/Model Manager/Quest image route), #24 (Build294 owner approvals/private notes/privacy/response zoom). New GUI PR #25 adds the adaptive Signal Loom Work Center foundation; it is not yet wired into MainActivity. Current exact-head CI runs: #1531/#1533/#1534 and #1519; check their final conclusions before claiming success. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [Build295 GUI design](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md).


> **Authoritative continuation checkpoint — December 6, 2026, 3:49 PM EST:** Build294 is the latest feature integration candidate (1.10.281 / versionCode 294), but the source-tree delivery chain is still in progress. Active PRs: #7 source-tree CI (fix commit e2b3212 under run #1517), #22 Build285 Signal Loom/Model Manager/Quest image port, and #24 Build294 owner approvals/private notes/privacy/response zoom. Do not confuse feature-branch merges with mainline release. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Latest CI failure root cause and fix are documented in those files; run #1517 is not yet verified green.

## Current canonical handoff — 6 December 2026

Use [NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md](NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md) as the current operational handoff and [NOUS_STATUS_2026-12-06_BUILD294.md](NOUS_STATUS_2026-12-06_BUILD294.md) as the current status source. Earlier handoffs remain historical.

Current branch sequence: PR #20 → #18 → #17 → #14 → #12 merged through Build286; PR #10 awaits CI #1510. PR #7 source migration and PR #22 Build285 port remain draft and must be integrated before Android features are merged to main.

OpenRouter request-level privacy filters are not a zero-retention guarantee unless account-level Safety Retention is also disabled by the owner.

# NOUS Master Handoff

> **Current canonical snapshot — December 6, 2026:** Build292 (1.10.279) is the latest documented completed milestone. Build293 (1.10.280) is now in development on draft PR #18; CI run #1438 is in progress, not yet passed. Build286–292 feature PRs are separate dependency branches, not one combined APK. See [current status](docs/NOUS_STATUS_2026-12-06_BUILD292.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD292.md).


**Updated:** December 6, 2026  
**Repository:** https://github.com/rjmjr69/Nous  
**Main branch role:** documentation and coordination only

## Current branch map

| Branch | Purpose | Latest known state |
|---|---|---|
| `main` | Docs/coordination | Manual-only workflow; no Android source or root ZIP |
| `migration/build280-source-tree-ci` | Option 3 source-tree migration | Build280 #1178 passed; post-sync/source-archive runs #1190/#1191 pending; draft PR #7 |
| `feature/build277-adaptive-accessibility-router-security` | Routing, security, adaptive navigation | CI #1176 passed; device acceptance remains |
| `security/build278-route-and-tool-registry-hardening` | Route/tool security | Patcher import newline corrected; CI #1193 running |
| `feature/build281-pollinations-quest-only-image-fallback` | Image generation reliability | Quest-only policy/model fallback implemented; CI #1194 queued |
| `design/build279-living-interface-prototype` | GUI/Figma | Dark Signal Loom phone and Work Center prototypes |
| `feature/penpot-readonly-plugin` | Penpot plugin | CI #14 passed; workspace install test pending |
| `feature/penpot-bridge-diagnostics` | Penpot bridge | CI #19 passed |
| `feature/dropbox-build-archive` | Dropbox automation | CI #1022 passed; connector uploads verified separately |
| `archive/build178-snapshot-2026-12-06` | Historical rollback | Preserve unchanged |

### Important integration warning

PR #7 is the current Build280 committed-source integration review: [Draft PR #7](https://github.com/rjmjr69/Nous/pull/7). Main was synchronized into the migration branch, preserving the direct-source workflow; GitHub now reports the branch mergeable. The PR remains a draft and is not merged. Post-sync CI and owner review are still required.

PR #6 points to the older `chore/github-ci-foundation` head and is superseded for current source migration. It remains open and unmerged, with earlier review findings. Do not merge PR #6. Do not merge PR #7 until the owner has reviewed the complete diff and explicitly approved.

## Completed in this work session

1. Verified main is manual-only and has no root-level `NOUS-*.zip` or Android source tree.
2. Verified Build178 is preserved on `archive/build178-snapshot-2026-12-06`.
3. Created and validated the Build280 committed `AetherAI/` source-tree branch.
4. Replaced ZIP selection/fallback with source verification and direct Gradle 9.3.1/Java 21 build.
5. Build280 run #1178 passed Full/Lite unit tests, Android Lint and APK assembly.
6. Synchronized current main into the Build280 migration branch while preserving the direct-source workflow; PR #7 is now mergeable and remains draft.
7. Added a committed-source ZIP artifact and SHA-256 manifest to the Build280/Build281 direct-source workflows.
8. Uploaded Build280 run #1178 Full/Lite APK artifact and diagnostics artifact to Dropbox; source archive is being added to the next run.
9. Build277 run #1176 passed after correcting the owner-session fixture and replacing unsupported Robolectric/Espresso UI-rule tests with pure policy tests.
10. Corrected Build278's generated Kotlin import block after CI exposed a literal escaped newline; run #1193 is validating the fix.
11. Started Build281 Pollinations reliability work: server-attested Quest-only key verification, live model catalog, healthy/non-paid model filtering, fallback, actual model attribution, MIME preservation and Quest Pollen cost estimate.
12. Updated Pollinations device-flow metadata and tests to reflect the new Quest-only authorization mode.
13. Updated the Dropbox Project Control Center with current CI, source migration, image and email-routing milestones.
14. Updated the private Dropbox Project Control Center with the latest milestones, CI results and handoff actions.
15. Reviewed Penpot plugin and bridge branches: tests passed (#14 and #19); workspace installation and connection remain owner acceptance gates.

## Current CI pointers

- [Build280 migration runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build277 feature runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild277-adaptive-accessibility-router-security)
- [Build278 security runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Asecurity%2Fbuild278-route-and-tool-registry-hardening)
- [Build281 Pollinations runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fbuild281-pollinations-quest-only-image-fallback)
- [Penpot plugin runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-readonly-plugin)
- [Penpot bridge diagnostics runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Afeature%2Fpenpot-bridge-diagnostics)
- [Build280 migration record](NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Build281 Pollinations implementation](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

## Source-tree migration decisions

- The Build178 ZIP is a rollback artifact, not the current source of truth.
- Build280 builds `AetherAI/` directly.
- Main is manual-only; documentation pushes do not run the known-bad Build178 build.
- The legacy custom `gradlew` script lacks a standard wrapper JAR. CI installs exactly Gradle 9.3.1 through the Gradle setup action and invokes `gradle -p AetherAI`.
- The historical Build178 Compose patcher expects versionCode 178/versionName 1.10.132 and produces Build179. The Build244 patcher expects Build243/versionName 1.10.197. Build277 already contains `ColumnScope.ChatTabContent()` and explicit OpenRouter `limit_source` handling. Do not replay these patchers against newer source.
- Version-locked patchers are not replayed against a newer committed source tree. The committed verifier rejects root ZIPs and legacy patcher workflow logic.

## Build281 Pollinations policy

- `GET /account/key` must attest `valid=true`, `type=secret`, and `questPollenOnly=true` before image generation.
- Publishable `pk_` keys are rejected; request credentials must be user-authorized `sk_` keys.
- The live official image catalog is filtered for healthy models with `paid_only=false`.
- Current catalog snapshot: Flux.1 Schnell 0.002 Pollen/image; Z-Image Turbo fallback 0.004 Pollen/image. The app reads pricing dynamically.
- Quest-only consumes Quest Pollen but never paid balance. Insufficient Quest balance must fail closed.
- Actual model comes from `x-model-used`; supported response MIME is preserved.
- No owner secret key has been used in CI. Physical-device positive/negative tests remain required.

## GUI handoff

Figma file: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP

- Node `16:422`: dark phone idle chat.
- Node `16:464`: dark expanded Work Center.
- Dark tokens live in `NOUS Signal Loom Dark Tokens`; existing Light collections/frames were preserved.
- Next: active conversation phone screen, response-only zoom behavior and Compose implementation tasks.
- The idle greeting belongs only to the empty state. The active conversation state must not show it.
- Actual provider/model metadata must come from runtime; placeholder values must be visibly marked as not reported.
- Penpot read-only plugin and diagnostics are separate optional design-tool tracks. The plugin does not require team-level OAuth or an offline permission; it uses an owner-issued least-privilege MCP key.

## Dropbox continuity

Existing Build269, Build270 and Build271 APK/source/diagnostic backups were verified. Build280 run #1178 Full/Lite APK and diagnostics artifacts have now been uploaded to:
- `/NOUS/Builds/APK/NOUS-Build280-Full-Lite-APKs-run1178.zip`
- `/NOUS/Builds/Diagnostics/NOUS-Build280-diagnostics-run1178.zip`

The next direct-source run adds a source ZIP and SHA-256 manifest. After it passes:
1. Download GitHub artifacts.
2. Upload APK, source and diagnostics to the corresponding `/NOUS/Builds/` subfolders.
3. List destination folders again.
4. Verify filenames, byte sizes and SHA-256.
5. Update the Dropbox Project Control Center and build history.

## Product/security invariants

- Free Only is default.
- Paid providers require explicit owner authorization.
- Pollinations image generation requires server-verified Quest-only policy; paid balance is never an automatic fallback.
- Never let model output authorize a tool.
- Owner-session and exact-scope permission gates remain fail-closed.
- Keep credentials out of logs and diagnostics.
- Debug APKs are not production-signed.
- Device acceptance is separate from CI.
- Do not change signing secrets or merge branches without explicit owner approval.

## Immediate next actions

1. Complete Build280 post-sync CI #1190/#1191; verify source archive, APK and diagnostics artifacts.
2. Complete Build278 run #1193 after the patcher import correction.
3. Complete Build281 run #1194 and resolve any remaining test failures.
4. Continue Build279 GUI development and create a source-based Compose implementation track.
5. Verify Penpot plugin installation/connection in the owner's workspace.
6. Upload the next verified Build280/281 artifacts to Dropbox and confirm SHA-256.
7. Complete device acceptance and backup/restore tests before release preparation.
8. Keep production signing deferred until the owner approves keystore reuse/recovery, secrets and secure backup.


## December 6 continuation checkpoint — 00:12 ET

**Receiving-chat directive:** Continue seven independent workstreams. Do not restart the Build178 investigation or repeat completed research. The dedicated continuation document is `docs/NOUS_HANDOFF_2026-12-06_CONTINUATION.md`.

### Corrected live state
- PR #7 remains open, draft and unmerged. Current reported head is `5563f998427b998fb23bb196674589c75a3cbc0e`; GitHub reports 327 files, 42,758 additions, 20 deletions, 81 commits and `mergeable=false`. No formal reviews/review threads were returned. Investigate mergeability and run CI against this exact head; Build280 #1191 validated earlier head `0a91da05fc82713f584e7f300a48f300a17e436e`, not the current head.
- PR #6 remains open/unmerged and is superseded for current migration. Do not merge PR #6 or #7 without explicit owner approval.
- Build277 #1176, Build278 #1193, Build280 #1191 and Build281 #1195 are documented successful CI runs. Build280 source archive #1190 also passed.
- Build281 #1195 GitHub artifacts: Full/Lite ZIP 61,960,095 bytes (artifact digest `dc4f918643ce081611cb92e3610f4d061c899a89098beaa52aa3e237cd8d7870`); diagnostics 509,520 bytes (digest `0669cf3e244554531028f427e700d5e67a4d001435c037a534d4e2a3cdacc9f`); source archive 2,038,773 bytes (digest `bfec09318d7103abf8d1bd948f6d00186b0d35d464ee790aa3fa4af4962caef9`). GitHub artifacts expire 2027-01-05.
- Build280 #1191 GitHub artifacts: APK ZIP 61,926,061 bytes (digest `b0ee8b7bf39feaebf07e17b1c861d894c89a498e0305d7b02792c5527c1c38a3`); diagnostics 500,311 bytes (digest `82097849aaa230b47fca99dd964b0ca4f17b59c9cbbc16a5bd5cfc4eb744a950`); source archive 2,010,201 bytes (digest `be0c92111fa464ecef44a62ccf964ab1f6284a6a0affb9410b03ca8cb4b33bdb`). These artifacts are also tied to earlier head `0a91da05fc`.
- Dropbox currently contains Build280 #1178 APK (61,926,059 bytes) and diagnostics (500,044 bytes), plus Build269–271 artifacts. Current folder listings did not show #1191 or #1195 uploads. Verify/upload those exact builds before marking archived.

### Parallel workstream ownership
1. Source migration: PR #7 review, mergeability repair, exact-head CI and owner review.
2. OpenRouter/provider intelligence: live catalog, capability, pricing, quota, route and model attribution.
3. Agent execution/security: durable tasks, scoped approvals, owner-session, bounded tools, cancellation and recovery.
4. Build281: physical-device Quest-only image acceptance; Quest Pollen is metered, no paid fallback.
5. Build279: Signal Loom GUI and source-based Compose implementation; do not wait for Penpot.
6. Penpot: read-only plugin/bridge, workspace install and owner connection test.
7. Dropbox: verify exact archive contents, APK metadata, file sizes and SHA-256; update Project Control Center.

### Email notification follow-up
The existing Gmail label and daily sorter are a scheduled workaround, not a real-time Gmail filter. Recheck their current state; do not change GitHub notification preferences without owner direction.

Keep Free Only, owner authorization, least privilege, secret redaction, no automatic merges/releases and device acceptance gates unchanged.


## Engineering continuation update — 00:18 ET

### New agent-security work
- Created isolated branch `security/agent-cancellation-propagation` from Build281 commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a concrete cancellation-propagation defect in `AgentTaskExecutor`: the result-verifier call caught all `Exception` values, which also swallowed coroutine `CancellationException`. This could report a failed verification instead of a cancelled task when cancellation occurred during verification.
- Fixed the catch order to rethrow `CancellationException` before handling ordinary verifier exceptions; added regression test `cancellationDuringResultVerificationIsReportedAndPropagated`.
- Commits: `c3741d68e66fc0fa8d5bec60bb44a3b06da9e974` (fix), `847ebcce17e2d69b8b5f4cf0142e2e195fbd4c8c` (test). CI is not yet verified; the source workflow's push filter does not include this branch. Do not call this fix CI-passed until a supported test run executes.

### PR #7 source review findings
- Comparing current `main` with `migration/build280-source-tree-ci` reports `diverged`: 81 commits ahead, 22 behind. The merge base is `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`; current main is `99561806a78ac1cab57edef93f23f406db49bf8a`. This explains the current `mergeable=false` state; it is not evidence of a Build178 regression.
- Root `.github/workflows/build.yml` is the intended direct-source workflow: Java 21, Gradle 9.3.1, source verifier, Full/Lite tests, Lint, debug APKs, source archive and diagnostics. It does not select a ZIP or run patchers.
- Review identified a second workflow at `AetherAI/.github/workflows/build.yml`. GitHub does not activate workflows from this nested path, so it is currently inert. It is stale/confusing: Java 17, Gradle setup action v5, `actions: write`, push-to-main trigger, and optional signed release using signing secrets. Decide whether to remove it or clearly document it as inert before final PR approval; do not copy it to the repository root.
- PR #7 latest head remains `5563f998427b998fb23bb196674589c75a3cbc0e`; run #1191 validated earlier head `0a91da05fc`, not the current head. No PR review or review-thread records were returned. Keep draft/unmerged.

### GUI/Compose source inspection
- Build280 source already contains `ColumnScope.ChatTabContent()` extraction and the empty-state `ChatScreenPolicy.shouldShowWelcome(messages.size,busy)` gate; the welcome greeting is already conditional on empty/idle state.
- Existing Compose code has six functional navigation destinations (Chat, Research, Explore, History, Tasks, Tools), a bottom NavigationBar and an adaptive NavigationRail. Figma compact design notes specify four primary items (Talk, Work, Research, Tools) with a 72dp bar and 48dp minimum hit areas. Compose work must preserve access to Explore and History rather than silently dropping destinations.
- Keep response-only text zoom and actual runtime provider/model attribution as explicit acceptance criteria. No Figma node was changed in this continuation.

### Current Dropbox verification remains unchanged
- Dropbox has Build280 #1178 APK and diagnostics plus earlier Build269–271 backups. The checked destination listings did not show Build280 #1191 or Build281 #1195 uploads. Preserve the GitHub artifacts before 2027-01-05 and verify actual Dropbox contents before claiming archive completion.


## 00:22 ET status delta

- Agent cancellation branch now has latest commit `dea185f5feb94cd5551e2ad58c5bc127d00a86cc`. Earlier commits: executor fix `c3741d68`, regression test `847ebcce`, CI branch filter `8233a3bd`, change note `dea185f5`. The branch's root workflow now includes the branch in its push filter, but GitHub returned no workflow run for the latest commit; CI remains pending/unverified.
- Dropbox source-archive folder inspection confirms Build269–271 source backups and older archives, but no Build280 #1191 or Build281 #1195 source archives. The source folder likewise has no #1191/#1195 entries.
- Build279 Compose work remains a design-to-source task, not a completed implementation. Existing code already gates the idle welcome state and has a six-destination nav; the four-primary-item design must preserve Explore/History access.


## 00:26 ET — OpenRouter OAuth and migration security review

- Created isolated branch `security/openrouter-oauth-state-fail-closed` from Build281 source commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Found a fail-open edge case in `ProviderAccountLinker.validateOAuthState`: a blank expected state returned true. The normal PKCE start method generates a state token, but a blank/corrupt/legacy pending session could bypass callback state validation.
- Changed validation to reject missing or blank expected/returned state and compare the exact opaque UTF-8 values with `MessageDigest.isEqual`; no trimming/normalization. Added tests for blank expected state and exact opaque comparison.
- Commits: `62decd496b18742598bc6804e07b6c76a4369540` (fix), `b022d6ce8cc240e78cbbbbe293cbf21d3dbdee9c` (tests), `abc977466f25568cc1a564fedef22b297501f822` (change note). CI has not run; do not mark tested/verified.
- Android manifest review: FileProvider and notification/accessibility services are non-exported; MainActivity is exported for launcher/ASSIST/OAuth/share intents. Manifest declares high-impact optional permissions (SMS, phone, contacts, camera, microphone, location, local network) and `REQUEST_INSTALL_PACKAGES`; preserve explicit runtime owner consent and verify each capability's need before release. `largeHeap=true` also deserves measurement against the lightweight/storage/battery requirement; do not remove without profiling.
- Agent registry review shows owner-session checks before execution, guest-session blocking, exact approval grant consumption, live permission/paid-use rechecks before dispatch, and generic handler error redaction. Keep these as security invariants.


## 00:30 ET — downloaded artifact verification completed

- Created canonical evidence report: `docs/NOUS_ARTIFACT_VERIFICATION_2026-12-06.md`.
- Downloaded all six Build280 #1191 / Build281 #1195 GitHub artifact ZIPs and recomputed SHA-256. All six ZIP hashes exactly match GitHub artifact digests.
- Parsed JUnit XML from diagnostics: Build280 Full 1,006 + Lite 503 = 1,509 tests, zero failures/errors/skips; Build281 Full 1,032 + Lite 516 = 1,548 tests, zero failures/errors/skips. Both runs report Full/Lite tests, Lint and APK assembly passed.
- Verified inner APK hashes against each diagnostics `apk-metadata.txt`; all four match. Verified inner source ZIP SHA-256 against the included .sha256 file for both builds.
- Build280 source manifest: Build 277 / 1.10.231, source commit in run manifest `9598810221d55beecf29a34cefcbd7f8a737e599`, PR head at run `0a91da05fc`; it is not validation of today's later PR #7 head.
- Build281 source manifest: Build 281 / 1.10.235, commit `fc24e6a42710eb71e918492b2b613fe09fdb45c0`.
- Extracted Build281 debug APKs for physical-device testing: Full 48,955,468 bytes, SHA-256 `abf9337cee2d1c079bd3ebd68b33000565608cf0b8d48691ffebf9afb7f44b67`; Lite 26,141,582 bytes, SHA-256 `acfb86916adde439c4472e50b3cd54e4426cf281f882b0de1b678f05cb82f85b`.
- Dropbox verification is still pending for these six artifacts: current listings did not show #1191/#1195 in APK, diagnostics or source folders. GitHub artifacts expire 2027-01-05. APKs are debug builds, not production-signed; device acceptance remains outstanding.


## Development continuation — December 6, 2026 (current session)

### Parallel engineering progress

**Agent execution/security — CI verified**
- Branch: `security/agent-cancellation-propagation`, latest tested commit `dea185f5feb94cd5551e2ad58c5bc127d00a86cc`.
- Fixed the broad `Exception` catch around the suspending result verifier so coroutine `CancellationException` propagates to the task-cancelled path. Added regression coverage that asserts `TASK_CANCELLED` and no `TASK_FAILED` event.
- Direct-source workflow run #1197 passed all steps, including Full/Lite unit tests, Lint, APK assembly and all artifact uploads. JUnit XML independently parsed: Full 517 tests, Lite 517 tests; zero failures/errors/skips in both.
- Build281 debug APKs are available from run #1197: Full SHA-256 `b48521511df797134ecf715a3dc770434239e30a89f5414820bbc54d468cc108`; Lite SHA-256 `d7f455b2769bebb9b7772ac263c9d1c10d784f92d62d374f924f3763c6e11253`. These remain debug APKs and require owner device acceptance.

**Build282 — Compose Signal Loom navigation**
- Branch: `feature/build282-signal-loom-compose`, target versionCode 282 / versionName `1.10.239`; latest CI run #1198 is in progress.
- Replaced the six-item compact bottom bar with four primary destinations (Chat, Tasks, Research, Tools) plus a clearly labeled More overflow menu for Explore and History. All six destinations remain available in adaptive rail/drawer layouts; no feature was removed.
- Added `NousNavigationPolicy` and unit tests for primary destinations, secondary reachability, overflow selection and unknown destinations.
- Files: `AetherAI/app/src/main/java/com/aetherai/app/MainActivity.kt`, `AetherAI/app/src/main/java/com/aetherai/app/data/NousNavigationPolicy.kt`, `AetherAI/app/src/test/java/com/aetherai/app/NousNavigationPolicyTest.kt`.
- MainActivity change commit `1933f533`; test commit `e89b609f`; version commit `111c5481`; workflow commit `c11b90b2`.

**Build283 — OpenRouter capability intelligence**
- Branch: `feature/build283-openrouter-capability-intelligence`, target versionCode 283 / versionName `1.10.243`; latest CI run #1200 is in progress.
- Extended the fresh model catalog to preserve verified input/output modalities, context length, maximum completion tokens and whether the model ID is a `:free` variant, alongside pricing, image and tool capability. Added stale-catalog fail-closed accessors and tests for multimodal metadata/context limits.
- This supports model selection based on actual capabilities rather than model-name heuristics. It does not relax the no-paid-without-owner-authorization rule.
- Main implementation commit `18b291eb`; test commit `07c2dbf1`; version commit `ee899007`; workflow commit `270d756a`.

**OpenRouter OAuth hardening — CI running**
- Branch: `security/openrouter-oauth-state-fail-closed`; latest commit `f245fdf52351ec0cd702ff4c98d78360f98bf203`; run #1199 in progress.
- Blank or missing expected OAuth state now fails closed. Comparison uses exact opaque UTF-8 bytes with `MessageDigest.isEqual`; no trimming or normalization. Added blank-state and exact-match regression tests.
- Fix commit `62decd49`; test commit `b022d6ce`; CI branch-filter commit `f245fdf5`. CI result remains pending.

### Research and Penpot correction
- OpenRouter official Models API documents `architecture.input_modalities`, `architecture.output_modalities`, `context_length`, `top_provider.max_completion_tokens` and `supported_parameters`; Build283 now parses and retains those fields. Reference: https://openrouter.ai/docs/api/api-reference/models/get-models
- OpenRouter documents that the standard free tier's `:free` variants are limited to 20 requests/minute and 50/day; failures count toward the daily cap. Other zero-dollar models may still require a funded account. Keep the account-scoped quota guard on `:free` model IDs and never substitute a paid model when free quota is exhausted. Reference: https://openrouter.ai/collections/free-models
- Penpot official docs require independently hosted plugin assets and suitable CORS headers. Workflow #14 on `feature/penpot-readonly-plugin` passed build, upstream plugin tests, read-only bundle validation, artifact upload and generated static bundle commit. GitHub Pages setup succeeded but Pages upload/deploy were skipped because Pages is not enabled. The raw-GitHub manifest route remains the install path.
- Fixed a documentation pin mismatch: `penpot-readonly-plugin/README.md` now uses the exact commit `b743058ca4bb4d470ac3265687bac614a3337c37` enforced by `PenpotBridgeManifestChecker`. The former pin `d9a4a14240d04978999e14e9dc76f4ead6410f46` resolved to identical manifest/plugin/icon Git blobs, but the app's enforced pin is now consistently documented. README correction commit `dbd90e43`.
- Penpot install URL: https://raw.githubusercontent.com/rjmjr69/Nous/b743058ca4bb4d470ac3265687bac614a3337c37/penpot-readonly-plugin/dist/manifest.json
- Still requires owner installation, direct entry of a dedicated read-only Penpot MCP key into the plugin (never into ChatGPT/GitHub/Dropbox), explicit session-ID selection in NOUS and a real read-only inspection test. Do not claim end-to-end Penpot operation yet.

### Source migration and Dropbox
- PR #7 remains draft/open/unmerged. Latest head remains `5563f998427b998fb23bb196674589c75a3cbc0e`; comparison against main is diverged (81 ahead / 39 behind). The additional behind count includes the documentation continuity commits; resolve deliberately and run CI against the exact current head. No merge authorization.
- Build281 run #1197 source archive, diagnostics and APK artifacts are uploaded to GitHub Actions and expire 2027-01-05. Build280/281 previous artifact evidence remains in `docs/NOUS_ARTIFACT_VERIFICATION_2026-12-06.md`.
- Dropbox folder checks have not yet found the new Build281 #1197 APK/diagnostics/source archive. Dropbox archival is still outstanding. Do not report it as complete.
- Build281 device testing remains owner-dependent; Full/Lite APKs were extracted and their SHA-256 values match the run diagnostics. They are debug APKs, not production-signed packages.


## CI completion update — December 6, 2026 (05:45 UTC)

The parallel engineering builds have now completed successfully. Independent JUnit XML parsing was performed from each uploaded diagnostics artifact, not inferred from the green workflow badge alone.

| Workstream | Run | Version | Full tests | Lite tests | Result |
|---|---:|---|---:|---:|---|
| Agent cancellation propagation | [#1197](https://github.com/rjmjr69/Nous/actions/runs/47612689756) | Build281 / 1.10.235 | 517 | 517 | Passed |
| Build282 compact Compose navigation | [#1203](https://github.com/rjmjr69/Nous/actions/runs/47613718422) | Build282 / 1.10.239 | 520 | 520 | Passed |
| OpenRouter capability intelligence | [#1200](https://github.com/rjmjr69/Nous/actions/runs/47613573840) | Build283 / 1.10.243 | 518 | 518 | Passed |
| OpenRouter OAuth state hardening | [#1199](https://github.com/rjmjr69/Nous/actions/runs/47613504311) | Build281 / 1.10.235 | 518 | 518 | Passed |

All four runs: zero JUnit failures, zero errors, zero skipped; direct-source verifier, Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly and artifact uploads succeeded. Build282 initially failed because its More `NavigationBarItem` was outside Compose `RowScope`; moved the dropdown into the item's icon slot, then run #1203 passed. The failed earlier attempts remain historical CI failures, not the current branch state.

### APK identities (debug only; not release signed)
- Build282 Full: `NOUS-v1.10.239-full-debug.apk`, 48,971,852 bytes, SHA-256 `50810ee46ba18928f32ec635ebbe0732674dcffca468cf69a9546577269979ff`.
- Build282 Lite: `NOUS-v1.10.239-lite-debug.apk`, 26,157,962 bytes, SHA-256 `f493ca2c5a9d823344c8d6a4a67f70751b7d188ccc3902a87c0350d2f2b91ee1`.
- Build283 Full: `NOUS-v1.10.243-full-debug.apk`, 48,955,468 bytes, SHA-256 `63cda6a2ce52c7d8e5a9f3231a9b46cee344cfa664d206c2289a6e7077cdabc1`.
- Build283 Lite: `NOUS-v1.10.243-lite-debug.apk`, 26,157,966 bytes, SHA-256 `11abb82018c78009d1f09a37587db73d2c377791092e5cfd4da665b6cdb1002b`.
- Agent cancellation Build281 Full: `NOUS-v1.10.235-full-debug.apk`, SHA-256 `b48521511df797134ecf715a3dc770434239e30a89f5414820bbc54d468cc108`; Lite SHA-256 `d7f455b2769bebb9b7772ac263c9d1c10d784f92d62d374f924f3763c6e11253`.
- OAuth state hardening Build281 Full SHA-256 `2ac651da18dcd9eb97589a0b3cb7ac27d357289602ea1b8b91c7bad14a2b630c`; Lite SHA-256 `786fc57f4972afec4ab102d10dcf4609f6fc22b88c7efe1b52f1341f9f78528c`.
- GitHub artifact IDs: Build282 APK 15972453343, diagnostics 15972328862, source 15972239220; Build283 APK 15972263712, diagnostics 15972397989, source 15972258714; OAuth Build281 APK 15972223835, diagnostics 15972891466, source 15972273692; Agent Build281 APK 15972257502, diagnostics 15972591115, source 15972441820. Expiry: 2027-01-05.

### PR #7 review update
- Triggered CodeRabbit's full review manually; CodeRabbit acknowledged that the full review was triggered and reported it is processing the current PR diff. No completed findings have been returned yet.
- PR #7 remains draft/open/unmerged, head `5563f998427b998fb23bb196674589c75a3cbc0e`. Latest compare with main is diverged, 81 ahead / 43 behind (merge base `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`). The behind count has grown as main documentation commits continue; reconcile only after review. No merge authorization.

### Email notification housekeeping
- Found 14 existing GitHub failed-run notification threads and filed them under Gmail label `NOUS/GitHub Actions/Failed Runs`, removed Inbox and Unread labels (archived and marked read).
- The connected Gmail actions expose label/archive/read operations but no create-filter operation. Thus existing notices are filed; a future-notification auto-filter has not been created. User can create a Gmail filter using sender `notifications@github.com` plus repository/workflow subject criteria, with action Skip Inbox, Mark as read, and Apply label `NOUS/GitHub Actions/Failed Runs`.

### Remaining acceptance gates
- Install/test the debug APK on the owner's Android phone; exercise Build282 navigation (Chat/Tasks/Research/Tools/More -> Explore/History), orientation, keyboard and TalkBack; verify Build283 catalog data on a live OpenRouter account without permitting paid use.
- Penpot install, key entry and real read-only selected-session check still require owner action.
- Dropbox archival of Build280/281/282/283 artifacts remains outstanding; GitHub artifacts are present but not copied to Dropbox.


## PR #7 CodeRabbit remediation — December 6, 2026 (CI pending)

A full CodeRabbit review was completed for PR #7. It reported one critical finding and a large backlog of major/minor findings. The critical finding was a non-exhaustive `when` over the Penpot inspection operation enum; this was fixed with an explicit `HIERARCHY_TREE` branch. The initial review also found release signing checks blocking unsigned tests/lint; those checks now run only at release APK packaging, and local `setup_and_build.sh` runs tests/lint/debug APKs without a keystore, adding signed release assembly only when all signing inputs and the keystore file are present.

Additional verified security/correctness remediations on the same source-migration branch:
- **OpenRouter pricing classification:** all fields in the model pricing object are examined. Any nonzero additional component (including reasoning or future pricing fields) classifies the model as paid; malformed/negative fields classify unknown. Tests cover reasoning and future surcharge fields.
- **OpenRouter free-model quota:** quota acquisition now runs for every model ID ending `:free`, even when paid routes are separately authorized. The account free-model daily and 20-RPM controls cannot be bypassed by disabling Free Only mode.
- **OpenRouter paid spend guard:** paid-model dispatch now refreshes `GET /api/v1/key` immediately before each paid request and fails closed if current monthly usage, key remaining limit or effective budget cannot be verified; checks local configured monthly budget against the greater of local recorded spend and authoritative OpenRouter monthly usage. Explicit paid authorization remains required; free-priced models are not incorrectly treated as paid by the guard.
- **Model-level image support:** router dispatch now prefers the selected route/model's explicit `supportsImages` value over provider-wide capability flags in both streaming and non-streaming paths.
- **Public research isolation / SSRF:** public page retrieval now delegates to Research Workspace's DNS-pinned, redirect-by-redirect public URL validator. Public research no longer attaches authenticated social WebView cookies; the legacy social scrape entry point delegates to cookie-free public retrieval.
- **Agent execution deadlines:** result verification is now bounded by both the step timeout and remaining task-wide budget. Timeout and parent cancellation are distinguished; parent cancellation propagates. Added regression test.
- **Backup restore boundary:** imported preference filenames are restricted to the current exporter-owned allowlist and secret/token/password/credential keys are rejected. Conversation history read errors now abort backup/restore/rollback instead of being treated as empty data. Successful rollback writes a durable `ROLLED_BACK` terminal marker before journal cleanup so interrupted cleanup cannot replay an already completed rollback over later legitimate writes. Added tests for preference allowlisting, set-valued preference restoration, real import outcome counts, and terminal-marker recovery.
- **Usage ledger:** monthly spend and request totals are now persisted independently of the capped 1,000-entry recent history, preventing history trimming from understating monthly spend and allowing budget checks to remain correct. Request IDs are separately deduplicated with a bounded per-month set.

### Current validation status
- Latest PR #7 source branch head: `270208c6a1b8f67c548af09b22cdaf5c95101dd4` at the last status check; the latest test commit is expected to supersede it as additional fixes land. The exact current branch head and latest CI run must be rechecked before merge decisions.
- Root workflow now includes Full/Lite debug and release unit tests, Full/Lite debug and release Lint, and Full/Lite debug APK assembly. No signing secrets are required for tests or lint; release APK signing is guarded only at package tasks.
- Latest workflow run after the initial security patches was #1233 and was pending; later commits may have superseded it. Do not claim these new PR #7 remediations pass until the latest-head run completes.
- PR #7 remains draft/open/unmerged. No merge authorization. CodeRabbit should be asked for a fresh review after current-head CI passes.

### OpenRouter source research
- OpenRouter's current `GET /api/v1/key` response exposes `usage_monthly`, nullable `limit_remaining`, `budgets`, and `effective_budget.remaining_usd`; the app now uses these authoritative fields before paid requests. Reference: https://openrouter.ai/docs/api/api-reference/api-keys/get-current-key and https://github.com/OpenRouterTeam/docs/blob/main/api_reference/limits.mdx
- OpenRouter documents `:free` model rate caps as 20 requests/minute and 50/day for accounts below the paid-credit threshold, with higher daily allowance after qualifying purchases; failed attempts count toward the daily cap. The app uses the account-specific `free_model_daily_requests` response instead of hardcoding the daily count. Reference: https://openrouter.ai/collections/free-models


### Follow-up corrections — December 6, 2026
- PR #7 exact latest branch head is `c9864e8b89bc5c65493f64f6a866c348255d5316`. Run #1233/#1234 exposed a workflow task-name issue: this Android project does not create `testFullReleaseUnitTest` / `testLiteReleaseUnitTest` tasks (its unit-test build type is Debug). Those unavailable tasks were removed. Release Lint variants remain in CI to verify release configuration does not require signing secrets. Latest-head run #1237 is queued; do not treat it as passed.
- Gmail housekeeping count corrected to **15** existing GitHub failed-run threads, all filed under `NOUS/GitHub Actions/Failed Runs`, archived and marked read (0 unread). Gmail connector does not expose filter creation, so future auto-filing still requires a manual Gmail filter.


### PR #7 divergence reconciliation plan
- Latest comparison after the December 6 documentation commits: PR branch is 115 commits ahead / 55 behind main, merge base `3cf81bc155aa570d5de3836735cea2fcf8af5e9e`. The 55 main-only commits affect README and 11 documentation files; the PR-only 300-file diff has **no filename overlap** with those 12 main-only files. After exact-head CI and fresh CodeRabbit review, the safe next step is a two-parent merge commit that preserves the PR source tree and adds the 12 non-overlapping main documentation files. This will resolve graph divergence without rebasing or force-pushing source history. Do not merge PR #7 itself without explicit owner approval.


## Build284 and Build285 artifact verification — December 6, 2026

Both integrated feature builds completed Full/Lite tests, Lint and debug APK assembly. Artifact ZIPs were downloaded independently; outer ZIP sizes/SHA-256 digests match GitHub artifact metadata. APK SHA-256 values match the diagnostics manifest. Inner source archive SHA-256 values match their embedded `.sha256` files.

### Build284 — Model Manager capability cards
- Branch: `feature/build284-model-manager-capability-cards`; commit: `ae1be2f83663a44844ebeb93151fc549c567de44`; versionCode 284 / versionName `1.10.247`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616583612
- Tests: Full 521, Lite 521; total 1,042; failures/errors/skips 0. Lint and APK assembly passed.
- Source manifest: 130 source files. Inner source ZIP: 2,153,118 bytes; SHA-256 `6ce7454b9ec2fc07768ac48321584c3e276f77caeb47545ff234cab81ec4b231`.
- APKs: Full 48,971,852 bytes, SHA-256 `e84927e73d1ed7cad5324b5c2b6bf702e847f2e30ba3efa0b278719adf56cfe3`; Lite 26,157,966 bytes, SHA-256 `7f58fed4599b706ee45082b980a5bdf95300fb667a275eedf4062da3e21c4f8e`.
- Outer artifact ZIPs: diagnostics 514,552 bytes / `3b9183333634a12679e342b27da9e1b5f980a01a5e4555f646979d4a3b9022be`; APKs 61,981,563 bytes / `838070a43ea687bf0a11a5f2be738ad9737dd01864e1a6bf43428ed37318bf0a`; source 2,042,676 bytes / `bd68ac35a458b2623efe82c9bd2bd7994f928a7bb9ce3100ab724922739f789d`.

### Build285 — integrated Signal Loom + Model Manager
- Branch: `feature/build285-integrated-navigation-model-manager`; commit: `cb3e5e91cf02b35d91bea0a067af2f13474baa7f`; versionCode 285 / versionName `1.10.251`.
- Run: https://github.com/rjmjr69/Nous/actions/runs/47616896054
- Tests: Full 525, Lite 525; total 1,050; failures/errors/skips 0. Lint and APK assembly passed.
- Integrated Build282 compact navigation with Build283 model catalog intelligence and Build284 capability cards. Explore and History remain available in More and adaptive rail/drawer navigation.
- Source manifest: 131 source files. Inner source ZIP: 2,154,477 bytes; SHA-256 `3e7a433a0950298eb71d8ecccc0b6049b2babf06089f43964de356f5d9463f9c`.
- APKs: Full 48,971,852 bytes, SHA-256 `2a580920543e3fd5c19023f5be83a788f0af7dfc4c7ed70860fb9f51fd5e7de9`; Lite 26,157,966 bytes, SHA-256 `a38142900827295a7a6632830dd805cfa8f7928af3f90de624f65753882e900b`.
- Outer artifact ZIPs: diagnostics 518,259 bytes / `11ab28b74b49ede52f00ec1b7d7d52b2b13698f616e82b54100e2c415f9d7a5d`; APKs 61,995,423 bytes / `197030948ef2329ba3fd35b39dd2b7d02fb752a84cb41275b9a98f8fc9f6813f`; source 2,043,622 bytes / `d8688601a32eff9506985ff740d9580cd13f2609d471e3581bd473ed3397c084`.

**Release status:** These are debug APKs, not production-signed release APKs. Physical-device acceptance is still outstanding. Build284 and Build285 are separate branches; Build285 is the integrated build. Dropbox archival of these newly verified artifact ZIPs is still outstanding.


## Penpot read-only bridge — Build280 hierarchy compatibility update
- Penpot bridge workflow #27 passed: https://github.com/rjmjr69/Nous/actions/runs/47617598762. It rebuilt the standalone static plugin against five pinned Build280 read-only scripts, including hierarchy-tree inspection; the validator checks the exact five script hashes and rejects Penpot write API calls in the allowlisted scripts.
- Generated bundle commit: `b3427385b1ac37bc61bc12049e3fa7c988482953`. Plugin artifact: 21,533 bytes; SHA-256 `3d51d5f5688f28369e8be713b113e3dad66d2c53576ee588b8035750961aa8cc`. Manifest permissions remain exactly `user:read`, `content:read`, `library:read`.
- Updated the app's `PenpotBridgeManifestChecker` and its tests to pin that exact commit; updated plugin README install URL. GitHub Pages deployment is still skipped because Pages is not enabled in repository settings. Raw GitHub manifest is the current installation route, but actual Penpot browser CORS and phone installation must still be confirmed by the checker/device test.
- This standalone bridge uses a user-supplied Penpot MCP key held in JavaScript memory; it does not use OAuth and is not offline. The key is sent to Penpot's WebSocket endpoint over TLS; use a dedicated least-privilege key and revoke after testing if needed.


### Penpot bridge clean-branch correction — December 6
- The original `feature/penpot-readonly-plugin` branch is historically divergent (1,290 ahead / 157 behind main) and is **not** the merge candidate. A clean branch from main was created instead: `feature/penpot-readonly-bridge-clean`, with draft PR #8: https://github.com/rjmjr69/Nous/pull/8.
- Clean-branch Penpot workflows #34 and #35 passed; #35: https://github.com/rjmjr69/Nous/actions/runs/47618281505. Artifact size 21,533 bytes; SHA-256 `b81ede8ca6f199befaeb5961d3dd116f1f9d7398649f3818794954ae1336230f`. Manifest, plugin.js, icon.svg and built web assets were verified in the ZIP. The manifest carries only `user:read`, `content:read`, `library:read`.
- Current clean-branch generated bundle commit and manifest pin: `743f56289283a3e0dadabc788e14465c44936512`. The app checker and setup guide now pin this commit. PR #8 is draft, up to date with main, and not merged. Actual browser CORS/device acceptance remains outstanding; GitHub Pages is still disabled.


## PR #7 source-migration and security validation — December 6
- Exact reviewed branch head: `816849febfe31b101183c41a4ddd16f933448c15`; PR #7 remains draft/unmerged. CI run #1270 passed: https://github.com/rjmjr69/Nous/actions/runs/47618199969.
- Full tests: 523 passed; Lite tests: 523 passed; total 1,046; failures/errors/skips 0. Android Lint and Full/Lite debug APK assembly passed.
- Artifact ZIPs independently downloaded and verified against GitHub digests: diagnostics 576,728 bytes / SHA-256 `24308cd352887625e2add6405a939416e1164ee9efe87e420358d39da59b874d`; APKs 61,956,895 bytes / `0cf8de0ba382b53d2cd999ce3c2026bc3178a47ecc2d894d5b911acb3fdcd699`; source 2,024,840 bytes / `35cac11e65bd3241e0127f5157e30fa18212d3690f71615ce9fecd58a3a58f94`.
- Full APK `NOUS-v1.10.231-full-debug.apk`: 48,955,468 bytes, SHA-256 `8f49dfbac84527420a4f5440d4acb6b20cfdf043e7e04095f0843c84e9bddc5c`; Lite: 26,141,582 bytes, SHA-256 `9ba861b29e370327a5fcfc6c708466c4f5290b07917cd2a10da4cb0a29069767`. Inner source archive 2,133,995 bytes; SHA-256 `7a27e8242cfa75160da47987351eff8e0032f28ce0cb04d61f0fd437ac915443`, matching its embedded checksum. This migrated source manifest is Build277 / versionName `1.10.231`.
- Additional review fixes in this validated head: process-wide AgentJobStore transaction locking with concurrent-instance regression; checkpoint retention now preserves the submitted checkpoint and evicts history to fit the UTF-8 payload limit; task deadline is enforced before result verification; approval grant expiry is capped at its authorization envelope; declared action targets/destinations must be valid strings; blocked tools cannot resolve through ready siblings; read-only tools cannot declare approval-gated destinations; scheduler failures preserve saved inbox requests and do not block cancellation; public source preview requires HTTPS.
- Next: reconcile main's documentation commits into PR #7, obtain a fresh CodeRabbit review on the exact merged head, run CI again, inspect remaining findings. PR #7 is not merged.


## December 6 canonical continuation — Build285 and latest PR state

Use docs/NOUS_STATUS_2026-12-06_BUILD285.md as the single current engineering snapshot. This section supersedes older pending-run notes above; retain them as historical chronology.

- Integrated candidate: Build285 / 1.10.251, versionCode 285, branch feature/build285-integrated-navigation-model-manager, commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- CI run #1248 passed 525 Full + 525 Lite tests, Android Lint and Full/Lite debug APK assembly. No device acceptance or production signing is claimed.
- PR #7 latest head 6ac6bcd5aff428684a83d7c9c2db93f93b719474, run #1271 passed; draft/open/unmerged. Fresh review and owner approval required.
- PR #8 clean Penpot bridge head 9a3072622d90a4f2804995fd5a96c8975cd4641a; workflow #35 passed; draft/open. Actual browser/device acceptance remains open.
- Dropbox connected integration works; Build269 archive is verified. Latest integrated candidate artifacts still require connector upload and independent destination verification.

## Immediate execution queue

1. Keep PR #7 review and source migration moving; never merge without owner approval.
2. Start Build286 from Build285 as an isolated owner approval review-center increment; do not base it on the divergent legacy patcher line.
3. Continue OpenRouter model intelligence and free/paid policy tests independently of UI work.
4. Continue Signal Loom active-chat and Work Center Compose work independently of approval logic.
5. Validate Pollinations end-to-end and Penpot on-device rather than declaring either fixed from CI alone.
6. Archive the verified Full/Lite APK, source and diagnostics ZIPs to Dropbox; verify each destination after upload.
7. Keep physical-device acceptance and production signing as explicit gates.

## Research references

- OpenRouter limits and current free-model catalog: https://openrouter.ai/pricing and https://openrouter.ai/collections/free-models.
- Android security guidance: https://developer.android.com/privacy-and-security/security-tips and https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges.
- OWASP mobile verification controls: https://mas.owasp.org/MASVS/03-Using_the_MASVS/.


## Build286 / Build287 parallel development — December 6

- Build286 branch: feature/build286-owner-approval-review-center; draft PR #10 against Build285. It selectively ports security hardening from PR #7 into the Build285 feature baseline and adds an owner approval review surface.
- Branch ancestry is divergent: Build285 is 42 commits ahead and PR #7 is 164 commits ahead from common merge base 6e0ad68f2647e3b845000881bbd83a118b26b7c6. Do not blind-merge.
- Build286 run #1300 failed on integration contract mismatches. The request model now carries paidUseAuthorized, OpenRouterFreeQuotaManager paid budget status is ported, and restore-read errors are checked. Latest Build286 run #1313 is in progress against commit caefb40ce6a9c9ce142abdf5baaab71cec3a5fd1.
- Build287 branch: feature/build287-response-only-zoom; draft PR #11 based on Build286. It removes global LazyColumn zoom and confines pinch/double-tap zoom to individual assistant response text. Run #1315 is pending.
- Both branches are debug-only work. No merge, release signing or device acceptance is authorized or claimed.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Latest CI and review update — December 6

- Build286 run #1313 failed only at unit-test compilation on a missing assertFalse import in the new route-capability test. Import corrected; run #1319 is now validating source commit 09f8930469af34a2e73edf9a2ccf07a243f12fe2.
- PR #7's explicit Penpot hierarchy dispatch review finding has been addressed and the thread resolved; run #1318 is validating the updated PR branch.
- Build287 response-only zoom CI run #1315 is pending.
- Preserve the rule: no candidate is called green until its exact source head completes Full/Lite tests, Lint and APK assembly.


## Dropbox archive inventory

Fresh listing confirms Build280 is the newest integrated artifact set currently in Dropbox. Build269/270/271 also remain present. Build284/285/286/287 are not archived in the inspected APK/source/diagnostics folders. Do not report backup complete until the connected integration uploads each artifact class and a fresh listing confirms exact filename and size.


## OS backup security correction

Build286 now explicitly declares Android 12+ data extraction rules and legacy full-backup rules. Both cloud and device-to-device transfer exclude all app-private data domains, while android:allowBackup remains false. This replaces the previous XML rules that included settings and AetherAI files. NOUS's own encrypted export/import remains the supported backup path. See the Android Auto Backup documentation: https://developer.android.com/identity/data/autobackup


## Next development increment — Build288

Proposed next increment after Build286/Build287 validation: connect AgentTaskExecutor to an in-memory owner approval inbox and AgentApprovalGrantManager, then execute one app-authored LOCAL_WRITE action that creates a note in the encrypted private workspace. No external connector, network action, paid API or background execution is enabled. Full execution sequence and security acceptance tests: docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md.


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


## Build286 latest validation — run #1333

Build286 run #1333 passed against source commit 9623680f79401301fedd50101fd04468cffa28ed:
- Full: 559 tests passed, 0 failures/errors/skips.
- Lite: 559 tests passed, 0 failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- The previous DataExtractionRules warning is gone after explicit Android 12+ cloud/device-transfer exclusions and legacy backup exclusions.
- APK SHA-256: Full 40eb31c0409d94d68dc6f63dfa9fd5456a1a51909997038a91dea53e3e4e25cf; Lite fd5f4641af0ddc3d0cd19979d5aacceb54548174d58c9728b8eab44e287b7048.
- These remain debug APKs; phone installation and production signing are outstanding.

Build287 run #1338 reached unit tests and failed only because the test expected a NaN current scale combined with a valid zoom factor to remain at 100%; the correct safe behavior is to default the current scale to 100% and apply the valid zoom. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued. The test now uses both invalid inputs for the reset case. Latest run #1343 is queued.


## Latest Build287/Build288 checkpoint — December 6

- Build287: the stale global zoom reference and test imports are corrected. Run #1338 found one incorrect test expectation for NaN current scale combined with valid zoom; the test now verifies the both-invalid fallback. Run #1347 is in progress.
- Build288: the owner approval inbox now re-evaluates AgentApprovalReviewPolicy at grant issuance, requires a fresh positive paid-budget verification callback for paid actions, and fails closed if owner/guest state checks throw. Run #1349 is in progress.
- Build288 remains an inbox foundation only. Build289 will wire the encrypted private-note action and Compose approval UI.


## Paid-action approval hardening — December 6

AgentApprovalReviewPolicy now treats explicit paid authorization as a paid action even when estimated cost is zero/unknown. Paid actions with unknown cost are blocked; paid actions with a known positive cost require both explicit owner authorization and a fresh positive budget-verification result. This policy is re-evaluated inside AgentApprovalInboxController at grant issuance, not only in the Compose card.

Exact-head CI after this change:
- Build286 run #1345 in progress.
- Build287 run #1347 in progress.
- Build288 run #1349 queued.


## Build287 gesture refinement

Response zoom now consumes only two-finger pinch gestures. One-finger scrolling and text selection remain available inside assistant responses. Double-tap resets the response to 100%; the zoom state remains independent per assistant message. Latest exact-head validation run #1351 is pending.


## Build288 validation — run #1349

Build288 owner approval inbox foundation passed against source commit bec1923414743e01403042a5a0663f003ef293aa:
- Full: 570 tests passed, zero failures/errors/skips.
- Lite: 570 tests passed, zero failures/errors/skips.
- Full/Lite Android Lint passed with 181 non-blocking warnings per variant.
- Full/Lite debug APKs, source archive and diagnostics were produced.
- Full APK SHA-256: 5b66b7b547f2a27fad4445d3f66a90b9e1248e939f7a311607f004037469f7e0.
- Lite APK SHA-256: 69fc9abddb67caac9a0b332f834429b67b1c65b00965a574100f911062ae6b26.
- This is the approval-inbox foundation only; no actual local or external action is wired. Build289 owns the first encrypted local-note action and Compose connection.


## Build287 CI correction

Run #1351 failed at Kotlin compilation because the detectTransformGestures import was removed while the separate image-preview zoom still uses it. The import has been restored; assistant response zoom continues to use the dedicated two-finger-only gesture handler. Latest exact-head run #1352 is queued.

## December 6 — parallel development checkpoint

### Validated feature branches
- Build286 / 1.10.255 — PR #10. Run #1345 passed; Full/Lite tests, lint and debug APK artifacts completed. This line contains the selective security reconciliation and owner approval review.
- Build287 — PR #11. Run #1352 passed after restoring the image-preview transform import. Assistant-response pinch zoom is per-message; only two-finger pinch is consumed, preserving one-finger scroll and selection.
- Build288 — PR #12. Run #1353 passed after removing duplicate approval cards. The process-local inbox remains bounded to eight requests/two minutes, revalidates the exact request at grant issuance, and fails closed on owner/guest errors. This is an inbox foundation, not an action executor.

### Active build branches
- Build289 / 1.10.267 — PR #13, branch `feature/build289-owner-approved-local-note`. Run #1364 is validating the first end-to-end owner-approved local action: one fixed LOCAL_WRITE tool creates a private note in app-private encrypted storage. The exact title, body and fixed destination are shown before approval; body is capped at 700 characters so the full content fits the approval preview. The Tasks Work Center displays saved notes after verified write. No network, external connector, paid API, shell, arbitrary path or background execution.
- Build290 / 1.10.271 — PR #14, branch `feature/openrouter-provider-intelligence`. Run #1356 is validating OpenRouter routing changes: free-only uses `provider.only` without forced `provider.order`, preserving adaptive provider selection inside the verified free allowlist; Smart leaves OpenRouter's adaptive router alone; Fastest explicitly requests latency sorting. `X-OpenRouter-Metadata: enabled` is parsed to attribute the selected provider/model when top-level metadata omits it.

### Penpot bridge security follow-up
- PR #8 remains the original read-only bridge draft with outstanding review findings.
- PR #15 stacks a hardening branch on PR #8: unconditional 48 KiB task-response cap, per-connection response binding to prevent stale task replies crossing reconnects, library deduplication before the eight-library cap, real SHA-256 tamper tests, read-only build job separated from privileged publication, and source-freshness gating before Pages deployment. Latest workflow run #43 is pending; prior runs #36–#41 exposed and corrected build-script issues.

### Source migration and coordination
- PR #7 remains draft. Run #1332 passed, and current source includes the exhaustive Penpot hierarchy branch, release-signing checks at signed package execution rather than Gradle configuration, preference restore allowlists, conversation read-error checks, and durable restore terminal markers. Code review state still needs a fresh review/owner disposition; do not merge solely on the green run.
- PR #9 remains documentation-only and keeps all feature branches isolated. PR #10–#15 remain draft and require review/explicit owner approval before merge.
- Dropbox's inspected build-artifact folders still lag GitHub: Build280 was the newest archived artifact set in the folders inspected; newer build outputs are available as GitHub Actions artifacts and have not yet been mirrored there.

### Safety and release
- All Android CI runs above produce debug artifacts only. No production signing, keystore rotation, release publication or merge was performed.
- Paid providers remain owner-authorized only; Build289's local note action is free/local and has no external side effects.

### Research references
- OpenRouter provider selection: https://openrouter.ai/docs/guides/routing/provider-selection
- OpenRouter adaptive-routing design update: https://openrouter.ai/blog/announcements/how-we-rebuilt-provider-routing/
- OpenRouter Chat Completions routing metadata header and response schema: https://openrouter.ai/docs/api/api-reference/chat/send-chat-completion-request

## Build289/Build290 validation results

- Build289 / 1.10.267 — PR #13, branch feature/build289-owner-approved-local-note. Run #1364 PASSED: Full 574/574 and Lite 574/574, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. The first owner-approved encrypted local note is wired into Tasks/Work Center with exact title/body preview, fixed destination and saved-note listing. Lite APK SHA-256 290985700f3d99acfecdeae1b8f1adcea2ddf2662e5b0ea0b8aeaf5f1d2281c7; Full APK SHA-256 d639309ebf3fe372fdd94e40fc904459da2fbc7bbf6a3cd7c43b2aad1ae0256d.
- Build290 / 1.10.271 — PR #14, branch feature/openrouter-provider-intelligence. Run #1356 PASSED: Full 573/573 and Lite 573/573, zero failures/errors/skips; Android Lint and Full/Lite debug APK assembly passed. Free Only now preserves OpenRouter adaptive selection within the verified allowlist; Smart uses the default router; Fastest requests latency sorting; selected endpoint metadata populates provider attribution. Lite APK SHA-256 27e89e24fdd52bb6fb29db4b9b488e3630ae9008b0b48f8feed399ad05e6f601; Full APK SHA-256 a1e9e18476ab1c4eb40558631909f2a33b17e5b9ebe0e83705d8e076e3818835.


## Build291 — chat-requested private note (December 6)

- Draft PR #16, branch `feature/build291-chat-approved-local-note`, version 1.10.275 / code 291, stacked on Build289.
- Chat advertises the local-note tool only for an explicit note request; negative or unrelated messages do not receive the tool schema. The runtime independently checks the same intent gate.
- The model can propose title/body, but the full content and fixed NOUS encrypted private-notes destination must be approved by the owner. Build289's encrypted store and exact-action single-use grant remain the only write path.
- Owner denial/timeout/session change stops the current tool loop without retry. At most one note is created per user request. All other write-capable tools remain excluded.
- Full/Lite CI is pending on the latest exact head. Physical-device acceptance remains required.
- Specification: [NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md](NOUS_BUILD291_CHAT_NOTE_TOOL_SPEC.md).


## December 6 — latest parallel development checkpoint

- **Build289 / PR #13:** encrypted private-note action passed exact-head run #1364. Full/Lite: 574 tests each, zero failures/errors/skips; Lint and debug APK assembly passed. This is a draft feature branch, not merged or device-accepted.
- **Build290 / PR #14:** OpenRouter adaptive provider routing and actual provider/model attribution passed run #1356. Full/Lite: 573 tests each; Lint and debug APK assembly passed. Free Only retains verified zero-price endpoint allowlisting, no fallback and BYOK owner attestation.
- **Build291 / PR #16:** explicit-intent chat integration for one owner-approved encrypted note passed exact-head run #1372. Full/Lite CI, Lint, debug APKs and artifacts succeeded. Other write tools remain excluded; denial/timeout stops the tool loop.
- **Penpot / PR #15:** security-hardening workflow run #43 passed pinned upstream build, plugin tests, bundle validation and guarded publication job. Pages deployment was skipped because Pages is not enabled.
- **Build292 / PR #17:** in progress on `feature/build292-openrouter-privacy-routing`. Adds an explicit owner-controlled OpenRouter privacy option requesting `zdr: true` and `data_collection: "deny"`, while preserving Free Only allowlists, zero-price caps, no-fallback and Fastest sorting. It is opt-in and fails closed if no eligible endpoint exists. Latest CI run #1380 is pending.

### Current gates
1. Complete Build292 Full/Lite CI and inspect exact-head diagnostics.
2. Perform owner-controlled phone acceptance for Build287 response zoom and Build289/291 private-note approval; verify real OpenRouter provider/model attribution.
3. Validate the current PR #15 head after its workflow-generated bundle commit; keep Pages deployment unclaimed until repository Pages is enabled.
4. Keep PRs #7–#17 separate; no merge, production signing or paid-provider authorization without owner approval.


## Additional review work — December 6

- PR #7 source migration: fixed the backup export boundary so the AES-GCM 16-byte authentication tag is included in the ciphertext/Base64 size cap; removed disabled automatic vault-mirroring callers that still eagerly serialized conversation history despite an empty passphrase; launch backup discovery now recognizes v4 and reads candidates through a bounded streaming reader. New boundary/discovery tests were added. Exact-head Full/Lite CI run #1392 is in progress.
- Build292: strict OpenRouter privacy request policy passed run #1380 on source head 50aa023de37afdc31b5d9ca0c865d86c234327981b; a changelog-only follow-up is being validated in run #1393.


### Exact-head revalidation — December 6
- Build290 follow-up current PR head 049655341118ef23446b46e6a07ac6c44d8a3129 passed run #1382 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).
- Build291 follow-up current PR head 4f60dedc2f48438818e63bc7cb0a84f90f46c60d passed run #1381 (Full/Lite tests, Lint, debug APKs, source archive and diagnostics).


## PR #7 source-migration review follow-up — current scope

- Added an explicit Android Network Security Configuration: cleartext is denied by default and permitted only for localhost/loopback hosts; external HTTP remains blocked.
- Updated Android Studio minimum guidance to Panda 3 (2025.3.3 Patch 1) or newer for the API 37 / AGP 9.1.1 baseline.
- Source verifier now rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Restore rollback now journals each imported conversation ID before its file write and deletes only those IDs. A concurrent owner chat created during restore is not inferred as an import and is preserved.
- The same transaction-aware import callback is used for both encrypted system backups and legacy workspace bundles. Added regression coverage for concurrent chats and interrupted restore recovery.
- Exact-head Full/Lite CI run #1408 is in progress; the Windows Gradle bootstrap and remaining review findings are still open.


### Build292 exact-head validation complete
- Current PR #17 head 2bb33a7bad1e7e66903874e67beb02eacac2dbba passed run #1393. Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, source archive and diagnostics succeeded. Real OpenRouter endpoint acceptance and handset UI acceptance remain open.


### Build292 diagnostics refinement — December 6
- Live Context and Copy Diagnostics now include the OpenRouter strict-privacy setting state (ZDR and data-collection denial requested) alongside actual provider/model, routing mode, eligible routes, Free Only and fallback state. This makes the owner-controlled privacy constraint visible in the same diagnostic artifact used to inspect route attribution.
- Exact-head validation of the diagnostics UI and changelog is pending in run #1410; previous Build292 source and docs head passed run #1393.


### Build292 diagnostics validation complete
- Exact PR #17 head 433f3144f2d28b8e38f8496a74e92c6cd5f48d1a passed run #1410. Strict-privacy state is visible in Live Context and Copy Diagnostics beside actual provider/model, route mode, eligible route order, Free Only and fallback state. Full/Lite tests, Lint, APK assembly, source archive and diagnostics passed.


## Build280 source-migration review reconciliation
See [NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md) for the fixes now implemented, the remaining CodeRabbit findings, current CI heads and explicit merge gate.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Feature branch dependency map — verified December 6

| PR | Build | Base branch | Integration note |
|---|---|---|---|
| #10 | 286 | Build285 integrated navigation/model-manager branch | Security/approval review base |
| #11 | 287 | Build286 | Response-only zoom; sibling of Build288 |
| #12 | 288 | Build286 | Owner approval inbox foundation |
| #13 | 289 | Build288 | Encrypted private-note storage/action |
| #14 | 290 | Build288 | OpenRouter provider intelligence; sibling of Build289 |
| #16 | 291 | Build289 | Chat request → one owner-approved private note |
| #17 | 292 | Build290 | Strict OpenRouter privacy routing |

**Integration rule:** keep sibling branches separate while they are under review. Build289 and Build290 both descend from Build288; Build291 descends from Build289; Build292 descends from Build290. To produce a combined release, first integrate/rebase Build289 and Build290 onto one reviewed baseline, then rebase Build291 and Build292 onto that combined baseline and run full Full/Lite CI. Do not merge Build291 and Build292 as if they were a single linear stack. Build287 is an independent UI child of Build286. PR #15 is a follow-up to Penpot bridge PR #8. PR #7 remains a source-migration path to main, with its own review reconciliation.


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


## Build293 active development — PR #18

**Branch:** feature/build293-openrouter-privacy-response-zoom  
**Base:** feature/build292-openrouter-privacy-routing  
**Version:** 1.10.280 / versionCode 293  
**CI:** Run #1438 is currently in progress; no passing result is claimed.

Build293 carries Build292's OpenRouter strict-privacy routing into a candidate that also includes Build287's assistant-response-only pinch zoom. The implementation uses independent saveable state per assistant response, clamps zoom to 80%–240%, and double-tap resets the selected response. User-message size, composer, app chrome, one-finger scrolling, text selection and image-preview gestures are intended to remain unaffected. Regression tests cover zoom bounds and invalid inputs.

Build289/291 encrypted private-note functionality is not included in Build293 and remains on its own branch. This PR is draft only; no merge, release signing or paid-provider authorization has occurred. Physical-device acceptance remains required.
