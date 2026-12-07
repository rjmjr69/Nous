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

> **Current project checkpoint — December 6, 2026, approximately 6:50 PM EST:** Build303 PR #43 fully passed both exact-head events on `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`: 602 Full + 602 Lite tests across 103 suites each, zero failures/errors, Lint and debug APK assembly. Build302 PR #42 passed both events (598 Full/Lite each); Build301 #41 passed both (596 each). Clean mainline integration PR #44 is now the candidate; exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`, PR run #47716339061 in progress. See [mainline integration status](docs/NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md) and [handoff](docs/NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md).

> **Current project checkpoint — December 6, 2026, approximately 6:45 PM EST:** Clean mainline integration PR #44 is open on `integration/build303-mainline-port-v2`, based on current main, 24 commits ahead / 0 behind at creation, 24 files changed. Exact head `81fad346e25406e98d1397c1bc9ef406b5ec5ee1`; PR CI #47716339061 in progress. It selectively ports Build296–303 Work Center and OpenRouter features without merging divergent branch ancestry. Build302 passed both feature-stack CI events (598 Full/Lite tests each); Build301 passed both events (596 each). See [mainline integration status](docs/NOUS_MAINLINE_INTEGRATION_STATUS_2026-12-06.md), [integration handoff](docs/NOUS_MAINLINE_INTEGRATION_HANDOFF_2026-12-06.md), and [Build303 status](docs/NOUS_STATUS_2026-12-06_BUILD303.md).

> **Current project checkpoint — December 6, 2026, approximately 6:40 PM EST:** Build303 PR #43 current exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; push #47715399345 and PR #47715405341 in progress. Build302 PR #42 fully passed both exact-head events (#47714720766/#47714725780): 598 Full + 598 Lite tests across 101 suites each, zero failures/errors, Lint and debug APK assembly. Build301 #41 passed both events (596 Full + 596 Lite). Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains 202 ahead / 34 behind and unmergeable. See [Build303 status](docs/NOUS_STATUS_2026-12-06_BUILD303.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md).

> **Current project checkpoint — December 6, 2026, approximately 6:35 PM EST:** Build303 PR #43 current exact head `c7c9f1d28e2f352bf66a0fefd69092410e9936f1`; push #47715399345 and PR #47715405341 are in progress after adding cache persistence/legacy restore tests. Build302 PR #42 PR run #47714725780 passed 598 Full + 598 Lite tests across 101 suites, Lint and APK assembly; push #47714720766 is still running. Build301 PR #41 passed both events (596 Full + 596 Lite). Build300/299/298/295 metadata passed; Build296 selective integration passed both events. PR #7 remains 202 ahead / 34 behind and unmergeable. See [Build303 status](docs/NOUS_STATUS_2026-12-06_BUILD303.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md).

> **Current project checkpoint — December 6, 2026, approximately 6:30 PM EST:** Build303 PR #43 surfaces OpenRouter endpoint health in Model Manager; exact head `aa651b8cc60536d56ac2e042e5f936d1f4757d2d`; push #47715066618 and PR #47715079160 in progress. Build302 PR #42 adds/persists endpoint health; push #47714720766 and PR #47714725780 in progress. Build301 PR #41 passed both exact-head CI events (596 Full + 596 Lite tests, 101 suites each). Build300/299/298/295 metadata passed; Build296 selective integration #31 passed both events. PR #7 remains 202 ahead / 34 behind and unmergeable. Read [Build303 status](docs/NOUS_STATUS_2026-12-06_BUILD303.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD303.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD303.md).

> **Current project checkpoint — December 6, 2026, approximately 6:25 PM EST:** Build302 PR #42 adds OpenRouter endpoint health metadata; exact head `4b3f30a7156a48d32413677baee5394ad4064262`; push #47714720766 pending and PR #47714725780 queued. Health is informational only and does not alter routing or Free Only. Build301 PR #41 passed both exact-head CI events (596 Full + 596 Lite tests, 101 suites each); Build300/299/298/295 metadata passed; Build296 selective integration #31 passed both events. PR #7 remains 202 ahead / 34 behind and unmergeable. Read [Build302 status](docs/NOUS_STATUS_2026-12-06_BUILD302.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD302.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD302.md).

> **Current project checkpoint — December 6, 2026, approximately 6:20 PM EST:** Build301 PR #41 is fully green on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`: push #47713572635 and PR #47713578141 both passed, each with 596 Full + 596 Lite tests across 101 suites, zero failures/errors, Lint and debug APK assembly. Build300/299/298/295 metadata CI passed; Build296 selective integration #31 passed both events. PR #7 remains 202 ahead / 34 behind and unmergeable; do not merge as-is. Read [Build301 status](docs/NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md).

> **Current project checkpoint — December 6, 2026, approximately 6:15 PM EST:** Build301 PR #41 exact-head PR run #47713578141 passed: 596 Full + 596 Lite tests across 101 suites each, zero failures/errors, Lint and debug APK assembly. Push run #47713572635 is still in progress. Build300 #39 passed 594 Full/Lite each; Build299 #37 passed 592 each; Build298 #34 passed 590 each; Build295 metadata #40 passed. Build296 selective integration #31 passed both CI events. PR #7 remains 202 ahead / 34 behind and unmergeable; do not merge as-is. Read [Build301 status](docs/NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md).

> **Current project checkpoint — December 6, 2026, approximately 6:10 PM EST:** Build301 PR #41 remains in progress on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`; push #47713572635 and PR #47713578141 are running Full/Lite tests, Lint and APK assembly. Build300 PR #39 passed both exact-head CI events (594 Full + 594 Lite, 100 suites each). Build299 PR #37 passed run #47713019584 (592 Full + 592 Lite); Build298 PR #34 passed run #47712991348 (590 Full + 590 Lite). Build295 metadata PR #40 passed run #47712827374. Build296 selective integration PR #31 passed both CI events. PR #7 remains 202 ahead / 34 behind and unmergeable; do not merge as-is. Read [Build301 status](docs/NOUS_STATUS_2026-12-06_BUILD301.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md).

> **Current project checkpoint — December 6, 2026, 6:05 PM EST:** Build301 PR #41 is open on exact head `ab37d27251fac0909c582eaa6cc35709aa4fe341`; push #47713572635 and PR #47713578141 are in progress. Build300 PR #39 passed both exact-head runs #47713044919/#47713039431 with 594 Full + 594 Lite tests, Lint and APKs. Build295 metadata PR #40 passed run #47712827374. Build298 #47712991348 and Build299 #47713019584 remain in progress. Build296 selective integration PR #31 passed both CI events. PR #7 remains 202 ahead / 34 behind and unmergeable; do not merge as-is. Read [Build301 status](docs/NOUS_STATUS_2026-12-06_BUILD301.md), [Build301 handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD301.md), and [Build301 resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD301.md). Older checkpoints are historical.

> **Current project checkpoint — December 6, 2026, 5:55 PM EST:** Build300 privacy disclosure PR #39 is open on exact head `e05e319abed12d742508938c01d3a5891750720a`; PR #47713044919 and push #47713039431 are in progress. Build299 PR #37 run #47713019584, Build298 PR #34 run #47712991348, and Build295 metadata PR #40 run #47712827374 are also in progress. Build296 selective integration PR #31 passed both #47711370504 and #47711364709. PR #40 supersedes #38/#35. Read [Build300 live status](docs/NOUS_STATUS_2026-12-06_BUILD300.md), [Build300 master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD300.md), and [Build300 resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06_BUILD300.md). Earlier checkpoints below are historical.

> **Current project checkpoint — December 6, 2026, 5:45 PM EST:** Build295 Work Center component PR #32 and trusted-intent test PR #36 are merged to `main`. Mainline Gradle metadata still reports Build285; PR #38 is the refreshed Build295 version alignment. Build297 PR #29 passed run #1648; Build298 PR #34 has run #1656 in progress and reports `mergeable=false`; Build299 PR #37 has runs #1657/#1658 in progress. Build296 selective integration PR #31 has PR run #1651 passed and push #1650 in progress. Read [live status](docs/NOUS_STATUS_2026-12-06_BUILD299.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD299.md), and [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md). Older checkpoints below are historical snapshots.


> **Authoritative continuation checkpoint — December 6, 2026:** Build294 is the latest feature integration candidate, and Build295 GUI work is now underway. Mainline delivery chain: PR #7 (committed-source CI), #22 (Build285 Signal Loom/Model Manager/Quest image route), #24 (Build294 owner approvals/private notes/privacy/response zoom). New GUI PR #25 adds the adaptive Signal Loom Work Center foundation; it is not yet wired into MainActivity. Current exact-head CI runs: #1531/#1533/#1534 and #1519; check their final conclusions before claiming success. Read [provider privacy and Pollinations authentication research](docs/NOUS_PROVIDER_PRIVACY_AND_POLLINATIONS_AUTH_RESEARCH_2026-12-06.md), [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [Build295 GUI design](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_DESIGN.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md).


> **Authoritative continuation checkpoint — December 6, 2026, 3:49 PM EST:** Build294 is the latest feature integration candidate (1.10.281 / versionCode 294), but the source-tree delivery chain is still in progress. Active PRs: #7 source-tree CI (fix commit e2b3212 under run #1517), #22 Build285 Signal Loom/Model Manager/Quest image port, and #24 Build294 owner approvals/private notes/privacy/response zoom. Do not confuse feature-branch merges with mainline release. Read [resume order](docs/NOUS_RESUME_READ_ORDER_2026-12-06.md), [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), [completion roadmap](docs/NOUS_ROADMAP_TO_COMPLETION_2026-12-06.md), [current status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), and [branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Latest CI failure root cause and fix are documented in those files; run #1517 is not yet verified green.

> **Current checkpoint — 6 December 2026:** Penpot read-only bridge is merged to main. The Build294 Android feature stack is merged down through Build286; PR #10 is awaiting exact-head CI. PR #7 (committed-source migration) and PR #22 (Build285 feature port onto that source tree) remain draft integration gates. No Android feature stack is merged to main yet. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md) and [master handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md).


## Build294 integration merge — PR #20

- PR #20 passed both exact-head runs #1456 and #1457 and was squash-merged into `feature/build293-openrouter-privacy-response-zoom` as commit `5810701d0489b672f3732744f770b34e733ee64d`.
- The merged Build293 branch now contains the Build294 encrypted owner-note and chat-approved local-write integration.
- Updated branch CI runs #1471 (push) and #1472 (PR) are in progress; do not merge PR #18 into Build292 until these complete successfully.
- PR #7 latest source/security head `fc42e1fb4e84e4c5c0275c8c50cd8c2cde65aedd` is under run #1469 after a second compile issue in the owner approval callback was corrected.


## Build294 integration checkpoint

- PR #20 is the deliberate conflict-resolved integration of Build289/291 owner-approved private notes with Build293 OpenRouter strict privacy and response-only zoom.
- Exact-head push run #1456 passed committed-source verification, Full/Lite unit tests, Android Lint, debug APK assembly, APK metadata, source archive, diagnostics and artifact uploads. PR run #1457 remains pending.
- Build294's chat path preserves the original explicit user request in the trusted approval intent. The Tasks-screen local-note action uses a separate owner-initiated intent. Owner approval remains mandatory; guest sessions cannot create notes.
- PR #7 has added owner-lock restore exclusion, durable owner credential rotation, guest-hidden approval queue, connector redirect protection and Penpot selection rechecks. Its latest exact-head run #1467 is in progress; merge remains blocked on successful CI and remaining review reconciliation.
- PR #9 is merged. No feature PR has been merged to main in this checkpoint.


## Build293 exact-head validation — run #1438

- PR #18 (`feature/build293-openrouter-privacy-response-zoom`) passed all workflow jobs on head `1e60cc443d8810b7e5da5b40a57e787ec602ca0f`.
- Full/Lite unit tests, Android Lint, Full/Lite debug APK assembly, APK metadata, committed source archive, diagnostics/reports and artifact uploads all succeeded.
- Build293 combines Build292 OpenRouter strict-privacy routing with assistant-response-only pinch zoom (0.8x–2.4x, double-tap reset per response). This is CI validation only; phone gesture acceptance and a real OpenRouter request remain open.
- PR #18 remains draft/unmerged pending review and device acceptance. Build289/291 encrypted note work remains a sibling branch and is not in this APK.

# NOUS — Project Status

> **Canonical checkpoint — December 6, 2026:** PR #9 docs synchronization is merged to `main` (squash commit `c66d236`). Build293 passed its original exact-head CI #1438. Build294's exact-head Full/Lite tests, Android Lint, Full/Lite APK assembly and artifact uploads passed in runs #1456 and #1457; PR #20 is now squash-merged into the Build293 feature branch as `5810701`. The updated Build293 branch is running CI #1471 (push) and #1472 (PR). Source-migration PR #7's latest security-fix head is running CI #1469. See [Build294 status](docs/NOUS_STATUS_2026-12-06_BUILD294.md), [continuation handoff](docs/NOUS_MASTER_HANDOFF_2026-12-06_BUILD294.md), and [Build295 Signal Loom Work Center proposal](docs/NOUS_BUILD295_SIGNAL_LOOM_WORK_CENTER_SPEC.md).


**Updated:** December 6, 2026  
**Project direction:** Universal, owner-controlled assistant for Android  
**Repository:** https://github.com/rjmjr69/Nous

> **Current truth:** `main` is the documentation and coordination branch. Android source builds run from isolated source/feature branches. No feature branch is merged automatically.

## Current workstreams

| Workstream | Branch | Status |
|---|---|---|
| Committed Android source migration | `migration/build280-source-tree-ci` | Baseline CI #1178 passed; main synchronized; post-sync CI #1190/#1191 pending |
| Adaptive routing and accessibility | `feature/build277-adaptive-accessibility-router-security` | CI #1176 passed; device rendering acceptance pending |
| Route/tool security hardening | `security/build278-route-and-tool-registry-hardening` | Test-import defect corrected; CI #1193 running |
| Owner approval review UI plan | `feature/build277-owner-approval-review-ui` | Design/implementation plan only; source-based Build282 implementation not started |
| Pollinations image reliability | `feature/build281-pollinations-quest-only-image-fallback` | Quest-only key guard, live model catalog and fallback implemented; CI #1194 queued |
| Living interface prototype | `design/build279-living-interface-prototype` | Figma prototype expanded; Compose implementation and owner review pending |
| Penpot read-only plugin | `feature/penpot-readonly-plugin` | Plugin tests passed (#14); workspace installation/owner connection test pending |
| Penpot bridge diagnostics | `feature/penpot-bridge-diagnostics` | CI #19 passed; deployment remains optional |
| Dropbox build archive automation | `feature/dropbox-build-archive` | CI #1022 passed; connector-based archive path is verified separately |
| Build178 rollback snapshot | `archive/build178-snapshot-2026-12-06` | Preserved |

### Source migration — Build280

The Build280 migration branch contains the recovered `AetherAI/` Gradle project as normal, reviewable files. Its direct-source workflow builds Full and Lite, runs unit tests and Android Lint, and no longer selects a root ZIP or replays historical patchers.

- [Build280 migration branch](https://github.com/rjmjr69/Nous/tree/migration/build280-source-tree-ci)
- [Build280 CI runs](https://github.com/rjmjr69/Nous/actions?query=branch%3Amigration%2Fbuild280-source-tree-ci)
- [Build280 migration record](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Draft integration PR #7](https://github.com/rjmjr69/Nous/pull/7)

Run #1178 passed the direct-source Full/Lite tests, Lint and APK assembly. Main was synchronized into the migration branch while preserving its direct-source workflow. The latest post-sync run is pending. PR #7 is a draft and is not merged; owner review is required. Older PR #6 uses the superseded `chore/github-ci-foundation` head and must not be merged.

Main's legacy workflow is manual-only. The Build178 ZIP was removed from main and preserved on the archive branch.

### Build277 and Build278 — routing, accessibility and security

Build277's latest source tests passed in run #1176. Its production owner-session gate remains fail-closed; pure policy tests replace Robolectric/Espresso UI-rule tests where the Android input-manager bridge is unavailable.

Build278 continues separately on the legacy patcher line. Its latest failure exposed a patcher-generated literal newline in Kotlin test imports. The patcher was corrected to emit actual newlines and validate its required imports; run #1193 is testing that correction.

- [Build277 branch](https://github.com/rjmjr69/Nous/tree/feature/build277-adaptive-accessibility-router-security)
- [Build278 branch](https://github.com/rjmjr69/Nous/tree/security/build278-route-and-tool-registry-hardening)

### Build281 — Pollinations image reliability

The Build281 feature branch adds server-attested Pollinations key-policy checks before image generation. It requires a valid secret key with `questPollenOnly=true`, permitted image-model access and a usable key budget. Keys that can spend paid balance are blocked before the image request.

The app reads the live official image catalog, selects only healthy models marked `paid_only=false`, uses a controlled fallback, records the actual model from `x-model-used`, and preserves JPEG/PNG/WebP MIME types. Captions include the actual model and estimated Quest Pollen cost.

Quest-only is not zero-cost per request: it consumes Quest Pollen, never paid balance. If Quest balance is insufficient, generation stops.

- [Build281 branch](https://github.com/rjmjr69/Nous/tree/feature/build281-pollinations-quest-only-image-fallback)
- [Build281 implementation and research record](https://github.com/rjmjr69/Nous/blob/feature/build281-pollinations-quest-only-image-fallback/docs/NOUS_BUILD281_POLLINATIONS_QUEST_ONLY_IMAGE_ROUTING_2026-12-06.md)

### GUI progress

The Build279 Figma file includes a dedicated dark Signal Loom token collection and two editable screens:
- Dark compact phone chat / idle state — node `16:422`
- Dark expanded Work Center — node `16:464`

[Open the NOUS Figma prototype](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP)

These are design prototypes, not production Android UI. Existing Light-mode frames remain intact. Next GUI gate: define the active-conversation phone state and translate approved tokens/components into Compose.

### Penpot integration

The read-only plugin and bridge diagnostics have passing CI runs. The plugin uses an owner-supplied, least-privilege MCP key held in memory; it does not require a team-level OAuth application or an offline permission. GitHub Pages is not enabled, so the documented raw-GitHub manifest installation route remains the deployment path. Actual installation and connection in the owner's Penpot workspace remain acceptance gates.

## Main branch build policy

- Main contains no Android source tree and no root-level `NOUS-*.zip`.
- Main's workflow is manual-only and verifies that the coordination branch stays free of legacy build inputs.
- Do not run an Android APK build from main.
- Build APKs from the migration/feature source branches.
- The Build280 direct-source workflow produces Full/Lite APKs, diagnostics and a committed-source ZIP with SHA-256 metadata.

## Non-negotiable product and security rules

- Free Only is the default.
- Paid providers must never be selected automatically; explicit owner authorization is required.
- Pollinations image generation requires a server-verified Quest-only key; paid balance is never an automatic fallback.
- Model output is an untrusted proposal, never execution authority.
- Sensitive tool actions require app-owned permission and approval checks.
- Device access and signing secrets remain owner-controlled.
- CI debug APKs are not production-signed or device-accepted.
- Never merge or overwrite a feature branch without explicit owner review.

## Project documents

- [Project map](docs/NOUS_PROJECT_MAP.md)
- [Universal Assistant roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md)
- [Master handoff](docs/NOUS_MASTER_HANDOFF.md)
- [Start here](docs/NOUS_START_HERE.md)
- [Build history](docs/NOUS_BUILD_HISTORY.md)
- [Build280 migration](docs/NOUS_BUILD280_SOURCE_TREE_MIGRATION.md)
- [Research standards](docs/NOUS_RESEARCH_STANDARDS.md)
- [Branch inventory](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md)
- [Current status report](docs/NOUS_STATUS_2026-12-06_BUILD281.md)

## Immediate next gates

1. Complete post-sync Build280 CI and verify the new source archive, APK and diagnostics artifacts.
2. Get Build278's corrected patcher/import tests green.
3. Get Build281's Quest-only policy and image tests green, then perform owner-controlled device acceptance.
4. Continue Build279's active-conversation GUI and Compose implementation plan.
5. Verify Penpot plugin installation/connection and Dropbox artifact archiving.
6. Complete phone install/launch, real-provider and backup/restore acceptance before release preparation.
7. Keep production signing deferred until the owner approves keystore reuse/recovery, GitHub secrets and secure backup.


## Current verified status — December 6, 2026 (supersedes older status notes)

- **Integrated Android candidate:** Build285, version 1.10.251 / versionCode 285, branch feature/build285-integrated-navigation-model-manager, commit cb3e5e91cf02b35d91bea0a067af2f13474baa7f.
- **Build285 CI:** run #1248 passed Full 525 + Lite 525 tests (1,050 total), Lint and Full/Lite debug APK assembly. This is CI evidence, not device acceptance or a signed release.
- **Source migration:** PR #7 remains draft/open/unmerged. Current head 6ac6bcd5aff428684a83d7c9c2db93f93b719474; latest-head run #1271 passed. Fresh review, full diff review and owner approval remain required.
- **Penpot:** clean branch feature/penpot-readonly-bridge-clean, draft PR #8; workflow #35 passed. Browser CORS and phone installation remain unverified.
- **Dropbox:** connected account works; Build269 archive is verified. Build284/285 latest artifacts still need connector upload and fresh destination verification.
- **Release:** debug artifacts only. Physical-device acceptance and production signing remain outstanding; signing stays owner-controlled.

See [canonical current status](docs/NOUS_STATUS_2026-12-06_BUILD285.md), [project map](docs/NOUS_PROJECT_MAP.md), [roadmap](docs/NOUS_UNIVERSAL_ASSISTANT_ROADMAP.md), and [master handoff](docs/NOUS_MASTER_HANDOFF.md).


## Active development branches — December 6, 2026

- **Build286:** draft PR #10, owner approval review surface plus selective security reconciliation from PR #7. Latest CI run #1313 is in progress.
- **Build287:** draft PR #11, assistant-response-only pinch zoom, independent scale per response. Latest CI run #1315 is pending.
- Build285 remains the last integrated candidate with a fully verified successful CI run. Do not treat Build286/287 as passed until their latest-head CI completes.
- See the canonical status and master handoff for the branch ancestry warning and integration controls.


OpenRouter deep research (December 6, 2026): see [NOUS_OPENROUTER_RESEARCH_2026-12-06.md](docs/NOUS_OPENROUTER_RESEARCH_2026-12-06.md) for live key metadata, free-tier quotas, dynamic alias/provider routing, paid spend guards, model capability metadata and release test requirements.


## Next development increment — Build288

Proposed next increment after Build286/Build287 validation: connect AgentTaskExecutor to an in-memory owner approval inbox and AgentApprovalGrantManager, then execute one app-authored LOCAL_WRITE action that creates a note in the encrypted private workspace. No external connector, network action, paid API or background execution is enabled. Full execution sequence and security acceptance tests: docs/NOUS_BUILD289_FIRST_OWNER_APPROVED_LOCAL_ACTION_SPEC.md.


## Build288 development — December 6

- Branch: feature/build288-owner-approval-inbox; draft PR #12 based on Build286.
- Adds a bounded, process-local AgentApprovalInboxController exposing pending exact-action requests through StateFlow.
- Explicit Approve creates a single-use grant through AgentApprovalGrantManager; Deny, timeout, task cancellation, owner logout, guest activation, process cancellation and owner/guest state callback errors fail closed.
- Pending approvals are not persisted; process death cannot resume an action. Queue maximum is eight; wait maximum is two minutes.
- This is the approval-inbox foundation only. It does not yet connect a real action, external connector or paid API. The next increment wires one app-authored LOCAL_WRITE encrypted-note action and Compose UI.
- Latest CI run #1337 is pending against commit 5c395de96819db911c0b6f0310347a1a5e7fa1da.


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


## Build280 wrapper and restore review update
- Windows and Unix Gradle bootstrap scripts now read the pinned Gradle distribution URL and verify the official SHA-256 before extraction; the Gradle 9.3.1 binary checksum is pinned. See [Build280 review reconciliation](NOUS_BUILD280_REVIEW_RECONCILIATION_2026-12-06.md).
- Run #1411 passed the backup/restore, v4 discovery, loopback network and source-verifier changes on source head a7329afd0fd1059e71beff62f1ed60a508b2cb03. Wrapper/checksum follow-up source head ecf323bb8b48301c12b2ac738371cbb6ca2a1339 is pending exact-head run #1418.


## Additional PR #7 review fixes — December 6
- Attachment previews now default to empty, preventing accidental persistence of full Base64 image payloads when a producer omits the thumbnail.
- Penpot token inventory enumerates only the remaining prefix that fits the 30-token output cap.
- OpenRouter reasoning-detail accumulation tracks encoded size incrementally, preserves exact final-size validation and stops immediately when the reasoning stream becomes incomplete.
- Removed the unused conflicting connector approval helper; the active approved-connector execution path remains unchanged.
- Added regression tests for attachment preview privacy, bounded Penpot token enumeration and OpenRouter reasoning delta aggregation/oversize rejection. Latest exact-head CI run #1420 is pending.


## Branch integration guidance
The verified Build286–Build292 dependency graph and safe integration sequence are in [NOUS_PROJECT_MAP.md](docs/NOUS_PROJECT_MAP.md) and [NOUS_BRANCH_INVENTORY_2026-12-06.md](docs/NOUS_BRANCH_INVENTORY_2026-12-06.md). Build289/290 and Build291/292 are sibling branches; they must be reconciled before a combined release rather than merged as one linear stack.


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
