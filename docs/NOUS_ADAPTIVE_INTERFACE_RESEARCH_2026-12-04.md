# NOUS Adaptive Interface Research and Concept Specification — 2026-12-04

**Status:** Research and design exploration; not an approved production UI change.  
**Working concept:** Adaptive Minimalist Interface (AMI), provisional name.  
**Visual study:** [NOUS — GUI Concept Studies (Non-Production)](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-%E2%80%94-GUI-Concept-Studies-%28Non-Production%29).  
**Scope:** Chat home, Task Center and Research workspace concept screens. No Android source files were changed for this study.

## 1. Product intent

The owner describes a sleek, minimalist interface in which controls, shortcuts, iconography, color and layout appear contextually rather than requiring the owner to navigate dense menus. As NOUS learns the owner's habits, the interface may become more useful and more personal while remaining calm, legible and predictable.

This is not simply a theme switcher. It is a host-controlled adaptive presentation system that can:

- Reveal a small set of relevant actions when the current task or context makes them useful.
- Promote frequently used, owner-approved shortcuts and quietly demote rarely used ones.
- Adjust information density, grouping, icon emphasis and navigation prominence.
- Offer light/dark palettes and restrained accent variations based on explicit preference, time/context settings or an owner-selected mood.
- Express NOUS's operational state with subtle visual feedback: listening, thinking, working, waiting, completed, uncertain or blocked.
- Keep the familiar chat experience as the stable center of the app.
- Adapt without changing the meaning, safety, permission or availability of an action.

The interface should feel like it is revealing the right affordance at the right time—not rearranging itself unpredictably.

## 2. Evidence reviewed

### 2.1 In-situ adaptive interfaces — ACM IUI 2026

**Paper:** *In-Situ Adaptive Interfaces for Online Browsing: Design Dimensions and User Experiences*  
**DOI:** https://doi.org/10.1145/3742413.3789092  
**Primary source:** https://dl.acm.org/doi/10.1145/3742413.3789092

The paper describes ReLay, an adaptive browsing probe that changes information hierarchy, information granularity and session-based ordering in response to inferred browsing intent. Its two-phase study included 10 participants. Participants welcomed changes when they were transparent, consistent and easily reversible; they used controls to calibrate adaptation before relying on it.

**Evidence strength and limit:** This is directly relevant recent HCI research, but the study is small (n=10), domain-specific and exploratory. It supports design hypotheses and usability testing, not a claim that every user will prefer automatic layout changes.

**NOUS translation:** Adaptations must be visible enough to understand, consistent in their rules, reversible, and easy to pin or disable. Start with low-risk emphasis/order changes rather than wholesale navigation replacement.

### 2.2 User context models for adaptive mobile interfaces — IEEE Access 2021

**Paper:** *User Context Ontology for Adaptive Mobile-Phone Interfaces*  
**DOI:** https://doi.org/10.1109/ACCESS.2021.3095300

This work discusses modeling context for mobile interface adaptation and the distinction between automatically adaptive interfaces and user-directed customization.

**NOUS translation:** Keep a structured context model separate from the UI renderer. It should represent task, interaction history, time/context preferences, device constraints and explicit owner preferences. It must not turn inferred context into permission.

### 2.3 Context-aware adaptive interface framework — Sensors 2016

**Paper:** *A Framework for the Development of Context-Adaptable User Interfaces for Ubiquitous Computing Systems*  
**DOI:** https://doi.org/10.3390/s16071049

This research explores model-based UI plasticity and adaptation across user, system and environmental context.

**NOUS translation:** Use a small declarative set of layout variants and adaptation rules. Do not let a model emit arbitrary Compose layout code or directly mutate production UI structure. The renderer should select among host-authored, tested presentation options.

### 2.4 MindMirror: local-first state-aware support — arXiv 2026

**Paper:** *MindMirror: A Local-First Multimodal State-Aware Support System for Digital Workers*  
**arXiv:** https://arxiv.org/abs/2605.11700  
**Full text:** https://arxiv.org/html/2605.11700

The prototype combines facial-expression cues, text, optional speech, local model responses and reflection. Importantly, it treats detected affect as an initial cue, allows the user to manually confirm or correct it, and does not present itself as a diagnostic system. Its evaluation includes a benchmark and a formative study with six workers; those small-scale results should not be generalized to all users.

**NOUS translation:** If the owner later opts into mood-aware presentation, the UI should treat a mood estimate as uncertain and user-correctable. Prefer an explicit mood selector or owner-authored preference. Never assume a face, voice, text sentiment or device sensor proves how the owner feels.

### 2.5 Emotional data, privacy and consent — arXiv 2025

**Paper:** *Affective Computing and Emotional Data: Challenges and Implications in Privacy Regulations, the AI Act, and Ethics in Large Language Models*  
**arXiv:** https://arxiv.org/abs/2509.20153  
**Full text:** https://arxiv.org/html/2509.20153v1

This paper reviews emotional data, implicit collection, consent, privacy and autonomy concerns. It is a preprint and legal commentary, not a substitute for jurisdiction-specific legal advice or a binding standard.

**NOUS translation:** Mood-related data must be optional, purpose-limited, local-first where feasible, visible to the owner and deletable. No passive camera, microphone, heart-rate or wearable monitoring by default. No mood inference for ads, persuasion, pricing, permission decisions or task authorization.

### 2.6 Android accessibility — official platform guidance

**Source:** https://developer.android.com/develop/ui/compose/accessibility

Android Compose guidance covers semantics, traversal order, scalable content, merging/clearing semantics and accessibility testing.

**NOUS translation:** Dynamic shortcuts and changing icon shapes must retain stable accessible names, semantic roles and predictable traversal. Do not communicate status through color alone. Respect system text scaling and TalkBack. User-requested response-only zoom remains separate from global UI scale.

## 3. Proposed adaptive interface architecture

### Layer A — Stable shell

The core shell remains familiar:
- Conversation is the primary screen.
- Composer stays anchored and easy to reach.
- Main navigation remains stable and discoverable.
- Task Center and Research are clear destinations.
- Empty-state welcome disappears after the conversation begins.
- The UI remains usable with all adaptation disabled.

### Layer B — Context and habit model

Maintain a small local preference model containing only what is useful:
- Owner-pinned shortcuts and layout preferences.
- Confirmed action frequency and recency.
- Current explicit task/context category.
- Time-of-day or device context only when useful and permitted.
- Explicit theme and mood choices.
- Accessibility settings and fixed layout constraints.

Do not store raw conversations, raw biometrics or sensitive inferences merely to personalize the layout. Use aggregate counters and bounded recency where possible. The owner can inspect, reset or disable learning.

### Layer C — Adaptation policy engine

A deterministic host-owned policy decides which approved UI variation is eligible. The model may recommend a change, but it cannot apply arbitrary UI code or alter safety boundaries.

Possible policy:
1. Gather low-sensitivity interaction signals.
2. Compute a confidence score for a proposed shortcut/layout.
3. Require repeated evidence before promoting an unfamiliar control.
4. Show a subtle preview or temporary suggestion for uncertain changes.
5. Commit a learned preference only under owner-configured rules.
6. Preserve Undo, Pin, Hide and Reset controls.
7. Never hide safety, privacy, provider, approval or account controls.

### Layer D — Declarative UI renderer

Render only from a host-authored catalogue of tested components, layout variants, icon families, colors and motion tokens. The model can select a valid option ID; it cannot generate executable UI code or bypass accessibility checks.

### Layer E — Owner controls

Expose:
- Adaptation: Off / Suggest / Automatic (owner-controlled).
- Pin this layout.
- Undo last change.
- Hide this shortcut.
- Reset learned layout.
- Preview theme.
- Explicit mood choice, if the owner wants it.
- Inspect why an element appeared: e.g. “Shown because you used Research 8 times this week.”

## 4. Interaction concepts

### 4.1 Contextual shortcuts that appear “from thin air”

A small row or floating cluster of 1–3 actions can fade/slide into the available space when a task begins. Examples:
- When researching: Search, Save source, Compare.
- When drafting: Rewrite, Tone, Copy.
- When a task is running: Progress, Pause, Review.
- When a device question is active: Camera/attach, Troubleshoot, Save vehicle/device profile.

Do not flood the screen. The initial concept should show at most three contextual actions, with a “More” path. Shortcuts must be explicit, labeled to accessibility services, and never silently execute on appearance.

### 4.2 Adaptive iconography

A restrained icon language can evolve:
- Shape and fill indicate action availability or state.
- Subtle animation signals active work, not emotion.
- Stable icon meanings across screens.
- Color is redundant with text/shape/state labels.
- Owner can reduce motion or choose static icons.

### 4.3 NOUS expressive state indicator

The owner suggested a small “heartbeat” or expressive NOUS marker—perhaps a smile when things are going well and a questioning/sad expression when NOUS is uncertain.

Recommended interpretation:
- A pulsing dot/ring can represent NOUS's operational heartbeat: idle, listening, thinking, working, waiting, completed, uncertain or blocked.
- A friendly smile can represent a successful/positive interaction state, not a claim that the AI literally feels happiness.
- A question/neutral face can represent uncertainty or a request for clarification.
- A subdued/concerned face can indicate a blocked task or an error requiring attention.
- Do not claim to know the owner's mood. If owner mood personalization is enabled, use explicit owner input or a user-confirmed signal, and show uncertainty.

### 4.4 Theme and color adaptation

Offer curated palettes rather than arbitrary continuous color generation:
- Calm neutral baseline.
- High-contrast/accessibility palette.
- Warm/bright owner-selected mood.
- Low-stimulation/night palette.
- Optional accent color variation.

Theme changes should be previewable and reversible. Keep status colors consistent and do not use color as the only status cue.

## 5. Guardrails

- UI personalization is not authorization.
- No shortcut may appear as a pre-approved action.
- No adaptation may hide or weaken owner approval, paid-use confirmation, free-only routing, privacy settings or security notices.
- Do not infer sensitive traits or emotional state from camera/microphone/heart-rate by default.
- Do not add a heartbeat/health monitor without an explicit, separate owner request and a clear data-source/permission explanation.
- Avoid collecting or retaining biometric/affective data for cosmetic theme selection.
- Changes must be undoable, inspectable and bounded.
- Accessibility semantics and touch targets must survive every variant.
- Adaptation must degrade to the stable shell when context is missing or confidence is low.

## 6. Implementation sequence — separate from current feature branches

This document is a design/research track only; no production GUI commit is authorized by this study.

1. **GUI-0 concept validation:** compare the three editable Figma concepts with the owner's existing ChatGPT-like layout preference.
2. **GUI-1 component catalogue:** define stable Compose tokens and a small host-authored component/layout catalogue.
3. **GUI-2 contextual shortcut suggestions:** deterministic rules, owner pin/hide/undo, no learned automatic rearrangement.
4. **GUI-3 local habit learning:** bounded counters, confidence thresholds, owner inspection/reset, tests.
5. **GUI-4 reversible adaptive layout:** suggest-first, then optional automatic mode.
6. **GUI-5 expressive operational indicator:** state-driven icon/pulse, accessible labels, reduced-motion support.
7. **GUI-6 explicit mood/theme preference:** owner-selected mood and palettes; no passive affective sensing.
8. **GUI-7 optional multimodal state awareness:** only after separate consent, threat model, privacy review, local-first implementation and owner correction; not part of initial release.

## 7. Validation plan

- Layout remains stable with learning disabled.
- Repeated interactions can promote a shortcut only after the configured threshold.
- Single accidental tap cannot permanently change layout.
- Owner pin/hide/undo/reset overrides learned ranking.
- No low-confidence adaptation is silently committed.
- Safety/privacy/approval controls never disappear.
- Shortcut appearance never invokes the action.
- Accessibility labels and traversal remain correct across variants.
- System font scaling, TalkBack, contrast and reduced-motion tests pass.
- Mood/biometric signals are absent unless explicit opt-in is present.
- Process restart preserves only intended local preferences.
- Corrupt or missing preference data falls back to the stable default.

## 8. Open design questions for owner review

These are future review questions, not blockers for current engineering:
- Should the NOUS expressive indicator be a simple geometric glyph, a tiny face, or a shape that morphs by operational state?
- Should contextual shortcuts appear near the composer, in a small floating cluster, or as a dynamic action row?
- Should automatic layout learning start in Suggest mode and require an owner tap to accept?
- Which palette family best matches the intended minimalist aesthetic?

## 9. Research limitations

- ReLay's user study is small and browser-specific; its results are suggestive, not definitive for a mobile assistant.
- MindMirror is an arXiv preprint/prototype with a small formative study; its benchmark accuracy is not proof of real-world emotion inference reliability.
- The 2025 emotional-data paper is a preprint and legal commentary; verify current law and standards independently before implementation.
- The IEEE context ontology and Sensors framework inform architecture but do not prove that a particular adaptive interface improves NOUS outcomes.
- Android guidance is authoritative for platform accessibility APIs, but NOUS still needs device-level testing.

## 10. Sources

1. ACM IUI 2026, ReLay adaptive browsing study: https://doi.org/10.1145/3742413.3789092
2. IEEE Access 2021, User Context Ontology for Adaptive Mobile-Phone Interfaces: https://doi.org/10.1109/ACCESS.2021.3095300
3. Sensors 2016, Context-Adaptable User Interfaces: https://doi.org/10.3390/s16071049
4. Luo et al., MindMirror (arXiv:2605.11700, 2026): https://arxiv.org/abs/2605.11700
5. Fabiano, Emotional Data and Affective Computing (arXiv:2509.20153, 2025): https://arxiv.org/abs/2509.20153
6. Android Developers, Accessibility in Jetpack Compose: https://developer.android.com/develop/ui/compose/accessibility

**Research tooling used:** Scite literature discovery and citation-context metadata; Firecrawl search and full-page extraction; official Android documentation retrieval. Firecrawl search results were assessed for relevance and not rated negatively merely to seek credits.


## Visual study extension — December 4, 2026

The Figma study now includes a fourth editable screen: **Adaptive Chat / Contextual Interface**. It shows a minimalist chat shell with a small task-aware shortcut row (Search sources, Compare, Save note), a reason for why those actions appeared, an undoable theme suggestion, and a small NOUS operational status marker.

A companion state strip illustrates Listening, Thinking, Needs clarification, Completed and Blocked. The glyphs are intentionally defined as operational states, not literal AI emotions or a diagnosis of the owner's mood. The screen keeps shortcuts inert until selected and includes an explanation and undo path for adaptations.

The new screen was visually reviewed and its text wrapping corrected. The Figma file remains an editable concept study only; no Android production source or repository GUI implementation was changed.


## Visual study extension — owner-controlled adaptive preferences

The Figma study now includes a fifth editable screen, **Adaptive Preferences / Owner Control**. It explores three learning modes (Suggest, Adaptive, Manual), transparent habit observations, Pin/Hide/Keep/Undo controls, curated Calm/Focus/Warm/Night palettes, selectable NOUS indicator shapes, and pause/reset controls for local preference history.

The design intentionally begins in Suggest mode. A habit observation is visible and explainable before any change is applied. The owner can pin or hide individual shortcuts, undo a change, pause learning, inspect/reset learned preferences, and choose a theme. System accessibility/contrast preferences take priority over mood palettes. The NOUS glyph is a configurable operational-state indicator; it must not claim to know the owner's emotions or represent the model as literally happy/sad.

The screen is a scrollable settings concept and remains design-only. No production Android UI source was changed.
