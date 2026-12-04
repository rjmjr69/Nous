## MagicPath concept-lab update — December 4

The editable concept board now has four directions in `NOUS Adaptive Interface — Concept Lab`: (A) Quiet Core, (B) Context Appears, (C) Quiet Signal, and (D) Adaptive Presence States.

Direction D explores a small presence mark with honest states: ready, listening/thinking/researching, needs clarification, and completed. The pulse is a visual progress/state cue, not a literal health heartbeat. Color and icon shape describe NOUS's actual system state; they must not pretend to know the owner's emotions.

Adaptation principles shown in the mockup: learn layout/shortcuts/theme from repeated use and explicit owner feedback; explain why a control appeared; let the owner pin, hide or reset it; never diagnose feelings from text/behavior; never hide safety controls; suggestions stay optional; protected actions never gain authorization automatically.

Mockup only — no production GUI code has been changed by the MagicPath work. Open the concept board: https://www.magicpath.ai/files/479465882926596096

---

# Build230 — Adaptive & Expressive Interface Exploration

**Branch:** `feature/build230-adaptive-expressive-interface-design`  
**Base:** Build229 successful line, initial base commit `dbd5ce6564a1049adebf92e086ba735af33c83f8`  
**Current purpose:** design research and editable mockups only  
**Production app code:** no changes  
**APK/Gradle build:** intentionally not run; this is not a software build candidate.

## Deliverables

- `docs/NOUS_ADAPTIVE_EXPRESSIVE_INTERFACE_DESIGN.md` — research-backed design and architecture proposal.
- [Figma concept file](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production) — editable Chat Home, Task Center and Research Workspace concepts; shared design tokens and exploration notes.
- README, Start Here, Master Handoff, Universal Assistant Roadmap and Research Standards refreshed on this branch.

## Direction under consideration

Minimal chat-first surface; contextual shortcuts that emerge when useful; local owner-controlled preference learning; theme/palette customization; optional NOUS mark for explicit system states; subtle task activity indicator; clear Task Center and Research surfaces.

## Guardrails

- No inference of owner mood from camera, microphone, biometrics, location history or unrelated app behavior.
- No claim that NOUS has feelings. The expressive mark communicates app state, not inner emotion.
- A pulse indicates app activity only, never a biological heartbeat.
- Shortcut appearance never grants permission or bypasses the host reference monitor.
- Owner can pin, hide, reorder, freeze, reset or disable adaptations.
- Preserve stable navigation and a complete static fallback.
- No production code or merge until owner review.

## Research status

Scite full text read for three open-access papers (2021 adaptive context ontology, 2024 usability reward model, 2018 shifting-interface HCI framework) and one 2022 voice-assistant trust/intrusiveness paper. Two relevant 2021/2025 anthropomorphism papers were available only as abstracts. Scite verified six DOIs with no editorial notices or predatory-journal flags in the returned verification. Firecrawl retrieved official Android adaptive layout, Compose accessibility and Material 3 color guidance.

## Acceptance criteria for any future implementation branch

- No regression to the familiar chat experience.
- Explicit owner controls for every adaptation.
- No layout movement during active interaction.
- Contextual actions are suggestions only and pass through existing authorization.
- TalkBack, scalable content, contrast, reduced-motion and configuration continuity tests.
- Measured improvement in task completion and perceived predictability against a static baseline.
- Privacy, storage, energy and recovery review completed.


## Research tool accounting — December 4 refresh
- Firecrawl: 783/1,000 credits remaining. Historical endpoint split today: 250 scrape + 79 search credits used; no per-job attribution is available. Four honest feedback submissions were attempted, but individual refund events were not confirmed.
- Scite: 145/250 used; 105 remaining; pay-as-you-go 0.
- MagicPath: 38/50 used; 12 remaining.
- Avoid further heavy Firecrawl scraping/research calls until the next billing period unless necessary. Prefer targeted Scite literature retrieval and official docs; verify balances before additional intensive work.

## December 4 — GUI research expansion and fifth concept

The research report now includes a second Scite/Firecrawl pass covering user-led adaptation, personalized GUI-agent reliability, explainable changes, accessibility, and existing Android primitives. New findings are translated into design decisions: owner-led suggestions with previews/undo; direct manipulation alongside natural-language requests; stable semantic IDs/accessibility labels; no moving active targets; coarse local usage explanations; and user-approved/time-delayed adaptation.

The MagicPath concept board now includes a fifth option, **Direction E — Owner-Led Adaptation**. It shows why a suggestion appeared, two contextual actions, PIN/HIDE/NOT NOW/WHY controls, preview/apply and undo, and a local/resettable preference note. It is a wireframe only; no production Kotlin, Compose, dependencies, navigation or runtime preference changes were made.

Open the editable board: https://www.magicpath.ai/files/479465882926596096

Research report: docs/NOUS_RESEARCH_REPORT_ADAPTIVE_GUI_2026-12-04.md

## 9. AndroidX API and dependency compatibility check — December 4

Context7 retrieved current AndroidX Compose reference documentation; Firecrawl read the official Compose Material3 Adaptive release notes and BOM mapping.

**Current app baseline:** the verified Build233 source uses Compose BOM 2024.12.01 and Material3. The app does not currently declare the separate Material3 Adaptive artifacts.

**Current adaptive API facts:**
- androidx.compose.material3.adaptive:adaptive 1.3.0 is stable (released August 12, 2026); the release page was updated October 7, 2026.
- currentWindowAdaptiveInfoV2() is the current API and supports large/extra-large window classes by default. The old currentWindowAdaptiveInfo() is deprecated in 1.3.0.
- ListDetailPaneScaffold, SupportingPaneScaffold and navigable variants provide ready-made multi-pane behavior and predictive-back integration.
- Material3 Adaptive 1.3.0 is mapped to current Compose BOM 2026.11.01. The existing app BOM is 2024.12.01, so adding 1.3.0 is not a safe drop-in dependency. It would require a deliberate Compose/Material3 compatibility upgrade and regression test pass.
- The adaptive APIs are valuable for future tablet/foldable layouts, but NOUS's immediate target is a phone-first, single-column chat shell. A multi-pane library would add unnecessary dependency and migration risk for the present mockup.

**Implementation recommendation:**
1. Keep the existing Material3 dependency set for the first phone-first GUI iteration; build the contextual action shelf and owner-controlled adaptation state using existing Compose primitives.
2. Preserve a stable chat/composer region and stable semantics IDs; do not add a multi-pane dependency just to animate shortcuts.
3. Before tablet/foldable support, upgrade Compose BOM and Material3 in a dedicated branch, add the stable Adaptive 1.3.x artifacts, then use currentWindowAdaptiveInfoV2 and pane scaffolds with full accessibility/navigation tests.
4. Use Android launcher dynamic shortcuts only for a small number of stable, high-value owner actions (Android guidance typically recommends up to four). In-app contextual actions are a separate feature; do not flood the launcher with every adaptive suggestion.
5. Do not update an existing launcher shortcut if its meaning changes. Use a new shortcut when the semantic action changes.

Official references:
- Compose Material3 Adaptive release notes: https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive
- Compose BOM mapping: https://developer.android.com/develop/ui/compose/bom/bom-mapping
- currentWindowAdaptiveInfoV2: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/currentWindowAdaptiveInfoV2.composable
- SupportingPaneScaffold: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/layout/SupportingPaneScaffold.composable
- Android app shortcut best practices: https://developer.android.com/develop/ui/compose/system/shortcuts/best-practices

No dependency was added and no production Compose code was modified in this research pass.
