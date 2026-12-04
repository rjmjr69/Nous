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
- Firecrawl: 796/1,000 credits remaining. Historical endpoint split today: 250 scrape + 79 search credits used; no per-job attribution is available. Four honest feedback submissions were attempted, but individual refund events were not confirmed.
- Scite: 143/250 used; 107 remaining; pay-as-you-go 0.
- MagicPath: 31/50 used; 19 remaining.
- Avoid further heavy Firecrawl scraping/research calls until the next billing period unless necessary. Prefer targeted Scite literature retrieval and official docs; verify balances before additional intensive work.
