# NOUS Adaptive Interface and Affective UI Research — 2026-12-04

**Purpose:** Translate the owner's new GUI direction into a research-backed, reversible design exploration.  
**Status:** Research and editable mockups only; no production GUI implementation or source-code change is authorized by this report.  
**Tools used:** Firecrawl web search (2 credits per search call), Scite literature search (three focused queries), Figma editable design file.  
**Research standard:** `docs/NOUS_RESEARCH_STANDARDS.md`.

## 1. Design direction

The intended experience is a sleek, minimalist assistant whose interface can change with the owner's habits, current task and explicit preferences. Controls should appear contextually when useful rather than occupying permanent screen space. Shortcuts, action affordances, navigation emphasis, color and visual state indicators may adapt over time. The design must remain understandable, reversible, accessible and owner-controlled.

The core product concept is **ambiently adaptive, not unpredictably self-changing**:
- Start with a calm, low-clutter chat surface.
- Reveal a small number of relevant actions when a task or usage pattern makes them useful.
- Learn repeated interaction patterns locally where possible; ask before promoting a pattern to a persistent shortcut.
- Keep a stable path to core features even when adaptive recommendations change.
- Explain why a control appeared and let the owner dismiss, pin, reset or disable adaptation.
- Offer explicit themes and owner-set mood/appearance preferences. Do not assume that emotion can be reliably inferred from text, typing, face or biometrics.
- Use a subtle NOUS status glyph to communicate system state (working, thinking, waiting, needs clarification, completed, paused, error), not to imply consciousness or unverified feelings.

## 2. Firecrawl research discovery

Two focused searches were run. Each used 2 credits (4 credits total).

### Search A — adaptive mobile interfaces and personalization

- A. Carrera-Rivera et al. (2024), *A Framework for the development of Adaptive User Interfaces in Smart Product-Service Systems*, Springer. DOI: [10.1007/s11257-024-09414-0](https://doi.org/10.1007/s11257-024-09414-0). Search metadata reported 63 citations. Search snippet describes an adaptive-UI development framework using ontologies; full text was not retrieved in this pass.
- M. Ali et al. (2024), *A conceptual framework for context-driven self-adaptive intelligent user interface based on Android*. DOI: [10.1007/s10111-023-00749-z](https://doi.org/10.1007/s10111-023-00749-z). Search snippet identifies Android context-driven adaptation. Treat as a lead pending full-paper review.
- *Contextual Adaptive User Interface For Android Devices* (ResearchGate-hosted PDF). This is an older proposal for adapting mobile interfaces by context. Repository/source provenance and publication details require further checking before relying on it.
- *Towards the design of personalized adaptive user interfaces for smart TV users* (2023), ScienceDirect. Useful as adjacent-device research, not direct Android evidence.

### Search B — human control, trust and adaptive UI

- ACM CHI 2026 companion proceedings, *The Adaptive Turn in User Interfaces*, DOI: [10.1145/3807968.3816240](https://doi.org/10.1145/3807968.3816240). Search result frames adaptation as changing structure, behavior or content to match user, task and interaction context. Full text should be examined before translating detailed claims.
- ACM, *Attention-centered Generative User Interfaces for All*, DOI: [10.1145/3772363.3799191](https://doi.org/10.1145/3772363.3799191). Relevant to attention-aware adaptation and ethical expectations for generative interfaces.
- ACM, *In-Situ Adaptive Interfaces for Online Browsing: Design Dimensions ...*, DOI: [10.1145/3742413.3789092](https://doi.org/10.1145/3742413.3789092). Search excerpt notes that users' goals can evolve while exploring, so they may not know in advance what to customize. This supports progressive, contextual controls rather than a large up-front settings burden.
- *Designing Trustworthy User Interfaces* (arXiv:2202.12915). A useful preprint lead; peer-review status and full claims must be checked before treating it as established evidence.

## 3. Scite literature review

Scite was used to find relevant papers and inspect abstracts, citation context and excerpts. Citation tallies below are Scite's indexed citation-context counts, not a guarantee of paper quality or causal evidence.

### Mobile adaptive UI foundations

**Iqbal, Ahmad & Shahzad (2021), “User Context Ontology for Adaptive Mobile-Phone Interfaces,” IEEE Access 9, 96751–96762.** DOI: [10.1109/ACCESS.2021.3095300](https://doi.org/10.1109/ACCESS.2021.3095300). Scite returned an abstract and excerpts. The paper models user, device, environment (including location/time) and activity as context elements. An excerpt distinguishes user-driven static customization from more automated dynamic personalization. This provides a useful conceptual model for a context engine, but it does not justify silently inferring sensitive states or changing high-impact UI behavior without user control.

### User control and personalization

**Esanov & Dahanayake (2022), “Personalized Virtual Campus Journey Adaptation to User Controlled Experience.”** DOI: [10.3233/FAIA210494](https://doi.org/10.3233/FAIA210494). Scite surfaced metadata and a publisher access link but marked full text restricted in the tool result. Treat as metadata-only until the paper is retrieved.

**“User-controllable personalization: A case study with SetFusion” (2015), International Journal of Human-Computer Studies.** DOI: [10.1016/j.ijhcs.2015.01.007](https://doi.org/10.1016/j.ijhcs.2015.01.007). Scite returned an abstract and citation-context excerpts. It directly studies controllability in a personalized recommender interface. This is a useful reason to make adaptive behavior owner-adjustable rather than an opaque algorithm.

**“User Perspectives on the News Personalisation Process: Agency, Trust and Utility as Building Blocks” (2020).** DOI: [10.1080/21670811.2020.1773291](https://doi.org/10.1080/21670811.2020.1773291). Scite returned abstract and citation tally. The focus is news personalization, so transfer to an assistant GUI is indirect; agency, trust and utility are useful evaluation dimensions, not a direct UI prescription.

**“Adaptive User Interfaces for People with Cognitive Disabilities within the Easy Reading Framework” (2020).** DOI: [10.1007/978-3-030-58805-2_7](https://doi.org/10.1007/978-3-030-58805-2_7). Scite excerpts distinguish adaptive interfaces (automatic runtime changes) from adaptable interfaces (settings controlled by the user). This reinforces the need for stable manual overrides and accessible change communication.

### Mood, emotion and biometric cues

Scite search surfaced:
- *Ethical Considerations in Emotion Recognition Research* (2025), DOI: [10.3390/psycholint7020043](https://doi.org/10.3390/psycholint7020043). Excerpts emphasize privacy, informed consent, user autonomy and emotional privacy.
- *Emotionally adaptive support: a narrative review of affective computing for mental health* (2025), DOI: [10.3389/fdgth.2025.1657031](https://doi.org/10.3389/fdgth.2025.1657031). The excerpt describes multimodal signals such as voice, facial expression and physiological signals. This is a review in a mental-health context, not validation of emotion detection for NOUS.
- *Evaluating the Validity of Automated Emotion Detection from Spontaneous Expressions across Modalities* (2024), OSF preprint DOI: [10.31234/osf.io/skru2](https://doi.org/10.31234/osf.io/skru2). This is a preprint lead and requires full methods/results review.
- *How you type is what you type: Keystroke dynamics correlate with affective content* (2019), DOI: [10.1109/ACII.2019.8925460](https://doi.org/10.1109/ACII.2019.8925460). It notes limitations and intrusiveness of some conventional affect measurement approaches; correlation is not a reliable per-person emotional diagnosis.

**Conclusion:** Mood-like NOUS expression should initially be an owner-selected presentation preference or a playful status metaphor. It should not claim to detect the owner's mood. A future opt-in sensor integration would need separate consent, transparent data use, local processing where possible, a clear off switch and no use in consequential decisions.

## 4. Product design proposal

### 4.1 Progressive reveal / contextual affordances

Use a stable base layout with contextual overlays:
1. **Baseline:** conversation, composer, one subtle NOUS status mark and a compact navigation affordance.
2. **Task context:** surface only actions relevant to the current task (e.g., compare, save, share, schedule, attach).
3. **Habit suggestion:** after a repeated pattern, offer a one-tap “Pin this shortcut?” suggestion. Do not silently move core controls.
4. **Owner-confirmed adaptation:** after acceptance, adjust shortcut order or optional chips. Record the preference and allow undo.
5. **Quiet mode:** hide nonessential suggestions on request.

### 4.2 Adaptive layout model

Keep adaptation data separate from content and execution permissions. Candidate local preference signals:
- Repeated explicit navigation choices.
- Frequently used actions and their task context.
- Owner-pinned shortcuts and dismissals.
- Chosen theme, accent and density.
- Explicit accessibility preferences.

Do not use:
- Message sentiment as proof of the owner's mood.
- Heart rate as a mood label or authorization signal.
- Location, microphone, camera or notification content without a clear permission and purpose.
- Model-generated guesses as durable owner preferences.

The preference engine may recommend presentation changes; only the host UI applies them. A model or add-on must not rewrite owner preferences or permission policy.

### 4.3 NOUS visual state language

Proposed state mapping (labels are semantic, glyph/color are optional):
- Idle: quiet neutral mark.
- Working: subtle pulse or progress ring.
- Considering: soft halo or animated dots.
- Needs clarification: question mark or gently highlighted prompt.
- Waiting for owner: clear pause/approval indicator.
- Completed: restrained check.
- Error: accessible warning mark and explanation.

A smile or frown can be explored as an optional personality skin, but must not imply the assistant has human emotions or has inferred the owner's emotional state. State should be driven by explicit runtime events, not sentiment classification.

### 4.4 Heartbeat / pulse indicator

A decorative heartbeat-like animation can represent NOUS activity (workload, active task or a “still here” pulse) without reading the owner's body. If a future wearable or health platform is connected, heart-rate data must be opt-in, clearly labeled as measured data, never inferred from an animated glyph, and never used to approve actions or make psychological claims. The user should be able to disable it.

### 4.5 Theme and color

- Offer a small set of high-quality neutral themes, with optional owner-selected accents.
- Let task modes influence subtle accent treatment (research, writing, focus, maintenance) only when this remains legible and predictable.
- Preserve contrast and status semantics across themes.
- Avoid color-only meaning; pair all status color with text/icon/semantics.
- Provide immediate “undo/reset” and a stable manual theme override.

## 5. Implementation plan — separate, non-blocking workstream

This research is intentionally not committed as a production UI patch. Continue the existing feature branches independently.

Suggested sequence:
- **Build230:** permission necessity and capability provenance; keep personalization signals local and scoped.
- **Build231:** action trajectory verification and completion evidence.
- **Build232:** multi-turn task drift and UI observation tests.
- **GUI exploration track (design-only until approved):** create alternative Figma frames for adaptive affordances, NOUS status language, quiet mode, owner theme settings and an explicit shortcut-learning confirmation. Do not merge UI implementation into unrelated OpenRouter or security branches.
- **Later GUI implementation branch:** after review, implement one small reversible slice: local usage counters + owner-pinned shortcuts + a single contextual suggestion, with feature flag and reset.
- **Future biometric/sensor integration:** separate opt-in feature, no inference by default.

## 6. Accessibility and acceptance criteria

- WCAG 2.2 AA contrast targets for text and non-text UI, verified for every theme.
- Android TalkBack names and state descriptions for all dynamic controls.
- Motion reduction / no-motion setting; respect system animator scale.
- Dynamic text sizing and reflow; no fixed-size layout that clips when enlarged.
- Stable touch targets and predictable navigation.
- Contextual suggestions are dismissible and do not obscure chat.
- No core control disappears permanently; owner can reset layout.
- No surprise layout reordering during active input or an approval.
- Every adaptive change has a visible reason and undo path.
- No mood, heartbeat or emotion claim without explicit user-provided input or an authorized real sensor source.

## 7. Limitations and confidence

- This is a research discovery report, not a systematic review.
- Firecrawl results were search metadata/snippets; most papers were not downloaded or fully read in this pass.
- Scite returned abstracts/excerpts and citation contexts, not complete full-text review for every source.
- Citation counts are discovery signals, not evidence grades.
- The evidence supports exploring user-controlled, context-aware adaptation and caution around emotion inference. It does not prove that automatic layout changes improve NOUS usability.
- Confidence: **medium** for the high-level design principles; **low-to-medium** for specific UI treatments until user testing and direct paper review.
- Next research: read the full ACM 2026 adaptive interface papers, retrieve the IEEE Access paper, inspect Android adaptive-layout/accessibility guidelines, and evaluate current Compose APIs through Context7 and upstream docs.

## 8. Design artifact

Editable concept file: [NOUS GUI Concept Studies — Non-Production](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production).

The current file initially contained three editable mobile frames:
- Chat Home (empty state)
- Task Center
- Research Workspace

These are early concept screens, not a final design system. Next iteration should add an adaptive shortcut “appears when useful” transition, a NOUS activity/status glyph study, and a mood/theme control panel. No production app code was changed by creating these frames.


## Design artifact extension — December 4, 2026

The editable Figma file now contains five screens, not three:
1. Chat Home (empty state)
2. Task Center
3. Research Workspace
4. Adaptive Chat — contextual shortcuts emerge in a reserved area, with reason, dismiss and pin controls
5. Presence & Appearance — owner-selected Calm/Focused/Warm presentation, a NOUS activity-state indicator and explicit privacy language

The two new screens were visually inspected and corrected for text wrapping and shortcut sizing. The presence pulse is explicitly labeled as NOUS activity, not the owner's heartbeat. Mood palettes are owner-selected, not inferred. This remains a design-only study; no production GUI code was committed. The dedicated design branch is `feature/build230-adaptive-expressive-interface-design`.


## 9. Full-text review and claim checks — December 4, 2026

This section upgrades the earlier discovery-only review with actual indexed full-text reading via Scite. Full-text access was available for the IEEE Access 2021 context-ontology paper, the 2020 Easy Reading adaptive-UI chapter and the 2025 emotion-recognition ethics review. The 2015 SetFusion paper was publisher-restricted in Scite; only its abstract was served and it is explicitly not treated as a full-text review.

### 9.1 Iqbal et al. (2021) — User Context Ontology for Adaptive Mobile-Phone Interfaces

DOI: [10.1109/ACCESS.2021.3095300](https://doi.org/10.1109/ACCESS.2021.3095300). Scite returned full text (31,810 characters indexed). The paper develops a user-context ontology for mobile interfaces using OWL. It models user context, device parameters, environment (including location/time) and activity, with semantic relationships and constraints. It describes the use of context elements to map interface behavior to a context model and positions the work within user-centered design.

**What this supports:** A future NOUS preference/adaptation engine should use an explicit, structured context model rather than ad-hoc sentiment triggers. A useful minimum schema is current task, recent explicit actions, device/configuration, owner preferences and approved context.

**What it does not establish:** It is an ontology/modeling contribution, not evidence that autonomous layout changes improve usability or that location, biometrics or emotion inference should be collected. Its literature review includes prior adaptive menu work with mixed task selection results; the paper does not establish that more adaptation is always better.

### 9.2 Heumader et al. (2020) — Adaptive User Interfaces for People with Cognitive Disabilities within the Easy Reading Framework

DOI: [10.1007/978-3-030-58805-2_7](https://doi.org/10.1007/978-3-030-58805-2_7). Scite returned full text (14,535 characters indexed).

The paper distinguishes:
- **Adaptable/manual:** the person makes the changes.
- **Adaptable with system support:** the person chooses while the system assists.
- **Adaptive with user control/approval:** the system proposes/initiates a change under user supervision.
- **Fully adaptive:** the system decides and applies changes based on a preference model.

It explicitly warns that fully dynamic interfaces can create inconsistency and unpredictability, and that even seemingly helpful changes (such as increasing font size) can create secondary layout/scrolling and cognitive-load effects. It also notes that interface consistency is particularly important for people with cognitive disabilities. Its Easy Reading case study uses a profile and tracking/usage statistics; it describes optional eye-tracking and smartwatch heart-rate/HRV signals for focus/stress estimation.

**NOUS implication:** The best initial point on this spectrum is *adaptive with owner approval*, not fully adaptive. Offer context-aware changes and let the owner accept/pin/undo them. Keep the baseline layout stable and test any adaptation against a static baseline. The fact that the research system uses eye/heart signals is a description of that system, not a recommendation that NOUS should copy it. NOUS should not introduce such sensing without a separate explicit opt-in and a clear benefit.

### 9.3 Barker et al. (2025) — Ethical Considerations in Emotion Recognition Research

DOI: [10.3390/psycholint7020043](https://doi.org/10.3390/psycholint7020043). Scite returned full text. This is a conceptual/review treatment, not an empirical validation of an emotion detector. It discusses facial, voice and physiological signal inputs, and highlights consent, privacy, algorithmic/cultural bias, surveillance, emotional manipulation and the psychological effects of continuous monitoring.

**NOUS implication:** Do not silently infer mood. An owner-selected theme or explicit “calm/focused/warm” setting is much safer and more reliable than a model guessing the owner's emotional state. Any future biometric feature must be independently enabled, locally scoped where possible, visibly labeled and easy to disable.

### 9.4 Parra et al. (2015) — User-controllable personalization: A case study with SetFusion

DOI: [10.1016/j.ijhcs.2015.01.007](https://doi.org/10.1016/j.ijhcs.2015.01.007). Scite could provide only the abstract due to publisher licensing; full text was not available. The abstract describes a user study with 40 participants examining control over combining recommendation algorithms, including inspecting and filtering recommendations. This is useful support for investigating user control, but the full methods and results were not inspected. It is therefore a lead, not a basis for a strong causal claim.

### 9.5 Scite claim-check and reference verification

A focused Scite claim-check was run against the four papers above for:
- Whether adaptive interfaces can create inconsistency/unpredictability.
- Whether owner-controlled or owner-approved adaptation is preferable to fully automatic adaptation.
- Whether emotion recognition from facial, voice or physiological signals raises privacy, consent, bias and autonomy risks.

The tool found relevant source statements for each claim, but this is a lexical evidence check, not a formal meta-analysis or proof of causal effect. No retraction/editorial notice was returned for these four records. A separate verification pass checked six references: all six were matched to records; no editorial notices or predatory-journal flags were returned, and one reference had a potentially contrasting citing statement that should be read before using it for stronger claims.

### 9.6 Official Android design constraints

Firecrawl retrieved the current Android Developers accessibility and layout/navigation guidance; official web search independently confirmed the accessibility requirements:
- Body text should not be smaller than 12sp; use scalable pixels so owners can enlarge text.
- Normal text contrast should be at least 4.5:1; non-text elements/surfaces should maintain at least 3:1 where applicable.
- Interactive touch targets should be at least 48dp by 48dp.
- Compose semantics and TalkBack descriptions are required for meaningful controls/icons; decorative visuals should not be announced.
- Gestures must not be the only way to complete a task; provide accessible actions and stable navigation.
- Android recommends familiar navigation pairings; the navigation bar supports three to five peer-level destinations.

Official references:
- [Android Developers — Accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility)
- [Android Developers — Make apps more accessible](https://developer.android.com/guide/topics/ui/accessibility/apps)
- [Android Developers — Layouts and navigation patterns](https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-and-nav-patterns)

These are now explicit acceptance requirements for any later production GUI implementation, not just visual suggestions.

## 10. Updated recommendation

Build the adaptive experience in stages:
1. Static minimalist base, stable navigation, accessibility and explicit theme controls.
2. Local bounded action-use counters and owner-pinned shortcuts.
3. Contextual shortcut suggestions with a visible “why this appeared” explanation.
4. Owner approval before any suggestion becomes a persistent layout change.
5. Optional adaptive theme suggestions, always overridable.
6. Only after measured user testing, consider automatic adaptation for low-impact cosmetic details. Never adapt permissions, security, approval flow or protected actions.

Success criteria must include task completion time/error rate, shortcut discovery, dismissal/undo frequency, perceived predictability, accessibility results and resource cost. If automatic adaptation harms predictability or creates repeated undo, fall back to owner-approved suggestions.


## 11. Newer adaptive-UI literature and Android adaptive layout research

### 11.1 Additional Scite full-text and abstract leads

- **Machine Learning for Adaptive Accessible User Interfaces: Overview and Applications** (2025), DOI [10.3390/app152312538](https://doi.org/10.3390/app152312538). Scite returned full text (54,295 characters indexed). The paper is a broad overview focused on accessible interfaces and people with disabilities. It surveys intelligent/adaptive UI concepts and potential ML applications. It is useful as a map of techniques and accessibility contexts, but the paper's scope includes educational/serious-game and emerging display technologies; do not treat every example as appropriate for a personal assistant or as proof of user benefit.
- **An initial user model design for adaptive interface development in learning management system based on cognitive load** (2024), DOI [10.1007/s10111-024-00772-8](https://doi.org/10.1007/s10111-024-00772-8). Scite served only the abstract, not full text. It reports interviews with four cognitive-domain experts and a proposed user model involving working-memory capacity, task performance, learning behavior, laboratory physiological measures and self-report. This is an early model proposal, not a validated production-ready inference model. It reinforces that cognitive-load sensing requires research and user validation.
- **Putting a Human Face on the Algorithm: Co-Designing Recommender Personae to Democratize News Recommender Systems** (2022), DOI [10.1080/21670811.2022.2097101](https://doi.org/10.1080/21670811.2022.2097101). Scite returned full text. The paper describes a two-phase qualitative co-design study with 27 Belgian and Dutch news readers, exploring user-selected recommender personae to improve transparency and agency. It is a useful analogy for giving NOUS owner-selectable interaction styles or modes, but it concerns news recommendation and does not validate emotional state inference.
- **The effects of controllability and explainability in a social recommender system** (2020), DOI [10.1007/s11257-020-09281-5](https://doi.org/10.1007/s11257-020-09281-5). Scite could not provide readable full text or an abstract in this pass. It remains a retrieval lead only; do not use it as evidence until the paper is obtained.

### 11.2 Citation graph screening

Scite citation graph was run in the forward direction from four seed papers with 50 edges requested. It returned 50 edges and was **truncated**. Coverage was 35 direct citing edges for the SetFusion paper, 15 for the Easy Reading chapter, and zero for the IEEE Access context ontology and emotion-recognition ethics paper. The two zero-coverage seeds are explicitly low-coverage: their graph is incomplete and cannot support conclusions about influence or consensus.

The graph surfaced these newer follow-up leads:
- **Toward Adaptive User Interface Design Strategies for Older Adults: A Thematic Analysis** (2026), DOI [10.1109/ACCESS.2026.3675691](https://doi.org/10.1109/ACCESS.2026.3675691).
- **Exploring UX Frustration Recognition Using Stress Recognition Models and Lightweight Biosignal Features** (2026), DOI [10.1007/978-3-032-27235-5_20](https://doi.org/10.1007/978-3-032-27235-5_20).
- **Method for context-aware adaptation of a visual user interface based on estimating the distance to the user** (2026), DOI [10.30837/2522-9818.2026.2.005](https://doi.org/10.30837/2522-9818.2026.2.005).
- **Intervention Design at the Intersection of Accessibility and Digital Wellbeing** (2026), DOI [10.1145/3748522.3779978](https://doi.org/10.1145/3748522.3779978).
- **Machine Learning for Adaptive Accessible User Interfaces: Overview and Applications** (2025), DOI [10.3390/app152312538](https://doi.org/10.3390/app152312538).

These are candidates for further reading, not validated recommendations. The citation graph is not complete enough to claim field consensus, and a citation edge labelled “mentioning” is not support for a claim. The next research pass should read the 2026 accessibility/digital-wellbeing and older-adult studies, check their methods, and compare their findings against the adaptive-UI and privacy literature.

### 11.3 Android adaptive layouts: new production constraint

Firecrawl search and independent official Android documentation lookup found that current Android adaptive design is based on the **app window size**, not merely the physical device model. Android recommends window size classes (compact, medium, expanded), Compose Material 3 Adaptive APIs, responsive layout changes, and support for multi-window, foldables, landscape and external input.

Key official guidance:
- [Adaptive do's and don'ts](https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts): use current window size classes; avoid locked orientation/aspect ratio; use Compose Material 3 Adaptive components such as `NavigationSuiteScaffold`, `ListDetailPaneScaffold` and `SupportingPaneScaffold`; do not stretch controls across wide windows.
- [Get started with adaptive apps](https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps): compact/medium windows usually use one pane; expanded windows can show multiple related panes; `NavigationSuiteScaffold` can switch bottom navigation to a navigation rail.
- [Adapt layouts](https://developer.android.com/design/ui/mobile/guides/layout-and-content/adapt-layout): use reflow, reveal and presentation changes; don't lock to portrait-only.
- [Support different display sizes](https://developer.android.com/develop/adaptive-apps/guides/support-different-display-sizes): preserve continuity through window-size and posture changes.

**NOUS implementation implication:** the adaptive experience must have two independent adaptation layers:
1. *Device/window adaptation* (system-driven, deterministic, accessible): reflow and pane/navigation changes based on window size classes.
2. *Owner habit adaptation* (personalization-driven, local and reversible): contextual shortcuts, optional ordering, density and owner-selected theme.

Do not conflate them. Device/window adaptation should follow platform APIs; owner habit adaptation must be explainable and under owner control. Neither layer may change permissions or security decisions. The Figma study is currently phone-first; a medium/expanded tablet concept should be added before production implementation.
