# Build243 Research Note — Owner-Led Adaptation and Truthful Activity

**Date:** 2026-12-04  
**Decision area:** adaptive presentation and user-visible agent activity.

## Existing project evidence
The Build242 source already records five local aggregate interaction counters (messages, voice, tools, attachments and image generation) and has an AgentJobStore with encrypted status transitions and bounded event summaries. The existing adaptive recommendation text said an action "has moved" or "has been prioritized" despite only calculating a recommendation; source inspection showed no call sites applying the ordering. This is a source-level correctness issue: the app must not announce a UI change that did not happen.

## Research findings already captured in the project
The Build242 GUI research report reviews:
- Yigitbas et al. (2020), *Integrated model-driven development of self-adaptive user interfaces*, Software and Systems Modeling, DOI 10.1007/s10270-020-00777-7. Supports separating UI rendering, context observation and adaptation rules; also documents conflict/privacy risks and intrusive feedback concerns.
- 2026 arXiv preprint 2603.19196, *Exploring the Role of Interaction Data to Empower End-User Decision-Making in UI Personalization*. Exploratory interviews (N=12) support inspectable suggestions, user control and gradual adaptation; synthetic data and small sample limit generalization.
- Elahimanesh et al. (2026), arXiv 2610.24640, *Say It or Grab It? Conversational Control of UI Adaptations in Mixed Reality*. Study evidence favors combining conversational adaptation with direct manipulation and undo; mixed-reality and short-duration study limits Android transfer.
- Android official accessibility and adaptive navigation guidance, including 48dp targets, scalable text, contrast, semantic labels, reduced gesture dependence and window-size-aware navigation.
- NOUS agent design uses app-owned durable state; model output is not authoritative proof of execution or completion.

## Build243 engineering interpretation
1. Presentation modes are explicit owner choices, not model-inferred mood or emotional state.
2. Usage learning remains local and aggregate; owner can disable it.
3. A model may suggest a layout/shortcut adjustment but cannot claim the change was applied.
4. Activity presentation is a projection of app-owned task/job status plus recorded event summary. It cannot invent progress percentages or claim an action is happening when there is no corresponding runtime state.
5. Waiting for owner, approval, interrupted/review, failure and partial completion must be distinct states.
6. Presentation choices cannot alter authorization, paid provider policy, Free Only, or task approval.

## Further research queue
- Evaluate Jetpack Compose adaptive layout APIs and Material 3 adaptive navigation for foldables/tablets without changing phone-first chat behavior.
- Compare Figma, tldraw, Penpot and standalone HTML/Compose previews as independent mockup workflows; do not make a plugin quota a dependency.
- Prototype the dark NOUS design as a separate artifact and test layout variants at narrow phone and expanded window widths.
- Add device accessibility checks and user testing before any production GUI implementation.

## Evidence limits
This note combines direct source inspection and previously documented research. It does not claim that a new UI has been implemented or that a physical device was tested. Academic preprints are labeled as such; the mixed-reality findings are design analogies, not Android performance evidence.
