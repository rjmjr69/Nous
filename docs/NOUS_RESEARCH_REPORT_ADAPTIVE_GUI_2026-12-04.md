# NOUS Adaptive Interface Research Report — December 4, 2026

**Branch:** `feature/build230-adaptive-expressive-interface-design`  
**Purpose:** Research before implementation; no production UI code is authorized by this report.  
**Research standard:** `docs/NOUS_RESEARCH_STANDARDS.md`.

## Executive finding

The best starting point is not an AI-generated, continuously rearranging interface. It is a stable minimalist chat surface with a small, optional contextual action shelf, owner-steerable personalization and an optional NOUS state indicator. Existing HCI research shows that naive frequency-based adaptation can impose relearning costs and surprise. Recent generative-UI work suggests that preferences are individual and difficult to infer from generic design scores. Android already supplies the essential layout, semantics and dynamic-color primitives.

The project should therefore reuse Android's existing UI system and begin with deterministic local ranking, explicit owner feedback and low-risk visual changes. Reinforcement learning, cloud personalization, sensor-driven emotion inference and arbitrary generated layouts are not justified for the first implementation.

## 1. Questions investigated

- How can NOUS surface useful shortcuts without cluttering the chat screen?
- How can it learn owner preferences without making the interface unpredictable?
- How should themes respond to intent or mood without surveillance?
- Can NOUS have a recognizable expressive identity without implying it has human feelings?
- Which Android primitives and open-source projects already solve parts of this problem?

## 2. Primary HCI research

### 2.1 Adaptive interface changes must account for relearning cost

**Todi, Kashyap; Bailly, Gilles; Leiva, Luis A.; Oulasvirta, Antti.** “Adapting User Interfaces with Model-based Reinforcement Learning.” Proceedings of CHI 2021. DOI: https://doi.org/10.1145/3411764.3445497

- Peer-reviewed CHI conference paper; research team includes Aalto University, Sorbonne Université/CNRS and University of Luxembourg.
- Firecrawl read the full arXiv HTML text, including methods, evaluation and limitations. Scite's record returned the abstract only, not licensed full text.
- The paper models sequences of interface adaptations and explicitly includes costs such as surprise and relearning. Its adaptive-menu study compares a model-based planning approach with static and frequency-based baselines.
- In the qualitative results, participants described frequency-based reordering as confusing and harmful to remembering item locations; the planned adaptation condition better preserved useful grouping.
- Limitations: the demonstrated task is adaptive menus, not a complete Android assistant; the approach depends on predictive interaction models and adds computational complexity. The paper itself notes that accurate models of short- and long-term effects are required.
- **NOUS consequence:** do not reorder core navigation or controls simply because they are used frequently. Keep stable anchors; test optional suggestions in a reserved area. Do not start with reinforcement learning.

### 2.2 An existing implementation is available—but it is a research prototype

**Aalto University implementation:** https://github.com/aalto-ui/chi21adaptive

The repository describes a Python adaptive-menu application from the CHI 2021 paper. It includes menu/user state, adaptation definitions, Monte Carlo Tree Search, user-oracle models and example histories; its stated dependencies include Ray and TensorFlow.

- Reuse opportunity: study the adaptation sequence model and its explicit no-change action.
- Non-reuse warning: it is not an Android/Compose component, and its Python/ML dependencies would be inappropriate to embed in a small Android app without a separate justification.
- License and maintenance status must be checked directly before copying any code. The repository's presence is not itself permission to reuse it.
- **NOUS consequence:** borrow the design principle and test cases first; implement a small deterministic Kotlin ranker locally rather than porting the research stack.

### 2.3 Generated UI preference is personal and noisy

**Peng, Yi-Hao; Bigham, Jeffrey P.; Wu, Jason.** “Efficient Personalization of Generative User Interfaces.” arXiv:2604.09876 (2026 preprint). https://arxiv.org/abs/2604.09876

- Firecrawl read methods, results and limitations passages from the paper.
- The study collected pairwise preferences from 20 designers over 600 pairs of mobile interfaces (12,000 labels). The paper reports average Cohen's kappa of 0.25 between participants, indicating substantial disagreement.
- An online follow-up with 12 new users found preferences for interfaces personalized by the studied method over its baselines.
- Limitations: small participant samples; the preference dataset centers on designers; eight onboarding comparisons were used in the study; real-world willingness to provide feedback and long-term behavior remain open. It is a preprint, not peer-reviewed evidence.
- **NOUS consequence:** don't impose a generic "good UI" model on the owner. Ask simple pairwise questions occasionally (e.g. compact vs spacious, muted vs expressive) and treat choices as preferences with confidence, not universal truths.

### 2.4 Transparency and control should be embedded but not overwhelming

**“Rethinking User Empowerment in AI Recommender System: Innovating Transparent and Controllable Interfaces.”** arXiv:2509.11098 (preprint). https://arxiv.org/abs/2509.11098

- Firecrawl read study, discussion and limitation passages.
- The paper describes a 19-participant provotype study and discusses embedded controls, clear cause/effect feedback and progressive disclosure.
- Participants valued being able to understand and influence personalization; the paper also reports tensions: more data disclosure can increase privacy concern, and too many controls can create cognitive overload.
- The provotype was non-executable, so it did not establish long-term behavior or real-world performance.
- **NOUS consequence:** suggestions should carry a small “Why this?” explanation and offer direct pin/hide/snooze controls. Keep advanced personalization settings behind progressive disclosure.

### 2.5 User/device/environment context should be modeled deliberately

**Iqbal et al.** “User Context Ontology for Adaptive Mobile-Phone Interfaces.” IEEE Access 9 (2021), 96751–96762. DOI: https://doi.org/10.1109/ACCESS.2021.3095300

- Scite served full text; the first 8,000-character page was read.
- The work models user, device, environment and activity concepts and their relationships for adaptive mobile interfaces.
- Its broad context taxonomy is useful as a modeling reference, not a mandate to collect all context signals.
- **NOUS consequence:** represent only the minimum context needed for a UI decision (e.g. current in-app task category, selected theme, device window size). Avoid background location, microphone, camera, contacts or biometric collection for UI personalization.

### 2.6 Human-AI interaction guidance

**Amershi et al.** “Guidelines for Human-AI Interaction.” CHI 2019. DOI: https://doi.org/10.1145/3290605.3300233

- Scite metadata and citation record were retrieved; its full text was not served in this session.
- Scite reported 1,695 citing publications in its record (68 supporting, 1 contrasting, 1,620 mentioning). These counts are discovery metadata, not a quality score or proof of consensus.
- **NOUS consequence:** use this as a foundational reference for a future full-text review, not as a source for specific guideline quotations in this report.

## 3. Emotion and expressive status

A 2024 Sensors article, **“Facial Expression Recognition for Measuring Jurors’ Attention in Acoustic Jury Tests,”** DOI https://doi.org/10.3390/s24072298, surfaced relevant excerpts describing cultural and individual variability and the need for contextual interpretation. The retrieved excerpts are not a comprehensive validation of emotion recognition, and the paper's task is not a general-purpose personal assistant.

For NOUS, owner mood must not be inferred from camera, microphone, facial expression, typing speed, location or biometrics. A mood/intent palette should be explicitly selected by the owner or explicitly stated in conversation, with a clear “don't adapt” option.

The optional NOUS mark should express **known application state**, not pretend to possess emotions:
- idle / ready
- listening
- thinking
- tool running
- waiting for owner approval
- completed
- error
- uncertain / needs clarification

A pulse may indicate active processing only. It must never resemble a medical heartbeat monitor or imply heart-rate measurement. Every visual state must also have a text/semantics label.

## 4. Existing Android capabilities to reuse

Official Android documentation retrieved through Firecrawl:

- Compose adaptive layouts: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Window size classes: https://developer.android.com/develop/ui/compose/layouts/adaptive/window-size-classes
- Compose semantics: https://developer.android.com/develop/ui/compose/accessibility/semantics
- Material 3 and dynamic color: https://developer.android.com/develop/ui/compose/designsystems/material3

Implementation implications:
- Use app-window size classes, not device model assumptions; support compact, medium and expanded layouts.
- Reuse Material 3 color roles and Android 12+ dynamic color where available, with stable fallback palettes.
- Use Compose semantics for every icon-only shortcut and state indicator; preserve scalable text, contrast and assistive technology behavior.
- Avoid a custom layout engine or color system unless a concrete gap is demonstrated.

## 5. Recommended NOUS design and implementation model

### Visual hierarchy
1. Quiet chat canvas and readable response area.
2. Stable composer and navigation anchors.
3. Optional contextual shelf with at most two suggestions.
4. Progressive disclosure for advanced tools and settings.
5. Optional NOUS state mark, never required to understand the UI.

### Local preference model
Keep a small local record containing action identifier, coarse in-app context category, recency bucket, count, explicit pin/dismiss state and owner-selected presentation preferences. Do not store raw conversation text or unrelated app activity for this purpose. Retain only what is needed and make reset deterministic.

### Suggestion policy
- Rank from in-app history and explicit feedback only.
- Require repeated evidence before suggesting a shortcut.
- Do not automatically move core controls.
- Never surface more than two suggestions at once.
- Show “Why this?” and support pin, hide, snooze, undo, freeze and reset.
- Keep suggestion display independent from the authorization path. Protected operations still require the host authorization reference monitor and exact owner approval.

### Theme policy
- Offer a few owner-selected palettes and intent modes (e.g. focus, calm, high-contrast).
- Allow the owner to lock a theme.
- Use dynamic color only as an optional starting point.
- Do not automatically change colors during typing or an active task.
- Check contrast and semantic color roles.

### Expressive identity
- Optional, user-configurable shape/icon system tied to explicit host states.
- No claim that NOUS is happy, sad, worried or emotionally aware.
- Owner can choose a playful style or disable expression entirely.
- Text and accessibility semantics remain authoritative.

## 6. Concept studies

- Figma: https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production
- MagicPath private concept lab: https://www.magicpath.ai/files/479465882926596096

Three MagicPath directions are currently represented:
- Quiet Core
- Context Appears
- Quiet Signal

These are low-fidelity exploration artifacts. They are not validated layouts and are not production implementation.

## 7. Acceptance tests before production adoption

- Layout anchors do not move while the owner is typing or a task is active.
- Suggestions are optional, explainable, limited and reversible.
- Pin/hide/snooze/freeze/reset behavior is deterministic.
- No emotion inference or camera/microphone/biometric permission is introduced.
- No new telemetry or cloud preference profile is introduced.
- UI changes never authorize or execute protected operations.
- TalkBack/Compose semantics, font scaling, contrast, touch target and reduced-motion behavior pass.
- Dynamic color fallback and compact/expanded window layouts are tested.
- Screenshot comparison and a short owner usability review show no regression in the stable chat experience.

## 8. Evidence limitations and open research

- CHI 2021 provides a strong HCI method but studies adaptive menus, not a universal assistant.
- The 2026 GenUI and 2025 agency papers are preprints and have limited sample sizes.
- The IEEE context ontology is a modeling contribution; it does not establish that NOUS should collect the modeled data.
- The 2024 facial-expression excerpt is task-specific and cannot justify mood detection.
- Scite citation counts and stance classifiers are navigation aids, not evidence grades.
- Before production implementation, inspect the existing NOUS Compose source and dependencies, compare the Figma/MagicPath options, and run a small usability experiment.

## 9. Research tool accounting (point-in-time)

- Firecrawl: 1,023 credits remaining; two targeted searches were submitted with honest positive feedback, each refunded one credit; four total credits refunded by the team today, daily cap 100.
- Scite: 115 of 250 plan calls used; 135 remaining; pay-as-you-go limit and usage both zero.
- MagicPath: 16 of 50 weekly tool calls used; 34 remaining.

Recheck balances before further intensive work.

## 7. Additional research pass — December 4, 2026

This pass deliberately used both Scite and Firecrawl. Full-text availability is distinguished from metadata/abstract-only retrieval; preprints are not presented as peer-reviewed results.

### 7.1 User-led adaptation: combine conversational intent with direct control

**Elahimanesh et al.** “Say It or Grab It? Conversational Control of UI Adaptations in Mixed Reality.” arXiv:2610.24640 (2026 preprint). https://arxiv.org/abs/2610.24640

- Firecrawl retrieved multiple in-body sections, including related work, the direct-manipulation baseline, study, results and limitations.
- Formative study N=19; within-subject study N=24. The prototype compared conversational adaptation, direct manipulation and a combined condition.
- Participants frequently clarified requests, refined/replaced applied changes, repeated them or reverted them after seeing the outcome. The combined condition was preferred overall; direct manipulation supported precision while conversation offered reach and expressive breadth.
- A 90-minute study cannot establish long-term habit formation. It was conducted in mixed reality, not Android chat.
- **NOUS consequence:** add an owner-led adaptation loop: suggest → explain why → preview → owner accepts or edits → undo/revert. Keep direct pin/hide/reorder controls alongside natural-language requests such as “keep these shortcuts near the composer” or “make the interface quieter.” Do not equate more adaptation actions with success; they may represent correction effort.

### 7.2 Personalized interfaces are a reliability problem for agents, not just a visual design problem

**Park, Shim & Gong.** “Can Agents Work for Everyone? Cross-User Reliability for Mobile GUI Agents in Personalized User Interfaces.” arXiv:2610.07972 (2026 preprint). https://arxiv.org/abs/2610.07972

- Firecrawl retrieved full-text passages covering experiment setup, quantitative results, failure analysis and limitations.
- The PAIR benchmark evaluates six GUI agents across user-conditioned app states. Task/subgoal success dropped in personalized contexts; the paper reports an average 12.1 percentage-point subgoal-achievement gap, with personal targets particularly difficult. Failures often involved selecting a semantically similar but incorrect item, especially before the intended target was exposed.
- RePAIR improves the tested agents' performance after cross-user-aware training, but the result is a benchmark/model training finding, not a guarantee for arbitrary apps.
- **NOUS consequence:** a learned UI must not make controls unpredictable to NOUS's own automation. Keep stable semantic identifiers, explicit labels and accessibility semantics. Avoid moving targets during an active task. UI-agent tests must include user-specific shortcuts, reordered/hidden controls, decoy controls and target-not-yet-visible cases. A visual icon alone is never an action identifier.

### 7.3 Interaction data can empower personalization decisions when made legible

**Alves et al.** “Exploring the Role of Interaction Data to Empower End-User Decision-Making in UI Personalization.” CHI 2026. DOI: https://doi.org/10.1145/3772318.3791022

- Scite confirmed bibliographic metadata and citation context but did not provide full-text excerpts in this session. Firecrawl search indexed the ACM paper description/abstract.
- The study interviewed 12 participants using vignettes. Participants could identify useful personalization opportunities and preferred visual suggestions supported by interaction data, helping them reflect on the value and effort of a change.
- **NOUS consequence:** make the reason for a suggestion inspectable (“you used Save source four times recently”), but expose only coarse in-app signals. Do not reveal raw conversation content in the suggestion rationale. The owner decides whether to accept.

### 7.4 Explain the change at the right moment

**EXAD: Framework for Designing Explanations in Adaptive User Interfaces.** IEEE ICHORA 2025. DOI: https://doi.org/10.1109/ICHORA65333.2025.11017085

- Web search returned the conference abstract, not the full paper. It reports a mixed-methods study with 42 participants and compares explanation timing for content, layout and interaction adaptations.
- The abstract reports proactive explanations as strongest for trust in layout adaptation, while progressive explanations balance transparency and efficiency.
- **NOUS consequence:** explain layout/shortcut changes before applying them; keep routine low-risk suggestions compact and progressively reveal more detail on request. Do not interrupt the conversation for every ranking adjustment.

### 7.5 Adaptation should be accessible and reversible

**Kristić et al.** “Machine Learning for Adaptive Accessible User Interfaces: Overview and Applications.” Applied Sciences 15(23), 12538 (2025). DOI: https://doi.org/10.3390/app152312538

- Web search returned the systematic review abstract: 57 studies (2018–2025), with 24 explicitly describing ML-based adaptive interfaces. The authors propose user-approved, time-delayed adaptations and identify gaps in accessibility and universal-design integration.
- **NOUS consequence:** keep adaptation opt-in, allow delayed application, respect Android reduced-motion and font/contrast settings, and test TalkBack/semantics and touch-target behavior. Do not assume color or animation alone communicates state.

### 7.6 Recent adaptive UI evaluations show benefits but not a universal best menu

- **Gaspar et al.**, “Adaptive GUI Customizations to Enhance User Experience,” International Journal of Human–Computer Interaction (published online 18 Feb 2026), DOI https://doi.org/10.1080/10447318.2026.2623542. Web search abstract reports a literature review of 52 references and an experiment with 47 participants completing 25 tasks across five scenarios; customizations significantly improved effectiveness, efficiency and UX in that study. It is not proof that every adaptive change helps every user.
- **“User experience with adaptive user interfaces: Comparing performance and preferences,”** Journal of Systems and Software 231 (Jan 2026), DOI https://doi.org/10.1016/j.jss.2025.112598. Web search abstract reports 40 participants and 20 adaptive menus, measuring both selection performance and EEG-derived UX indicators. The paper explicitly notes the lack of consensus on replacing static menus with adaptive ones.
- **NOUS consequence:** evaluate both task completion and subjective preference. Do not optimize only click count, speed or engagement. Retain a stable default layout and a clear no-change action.

### 7.7 Reuse existing Android primitives rather than porting a research stack

Firecrawl developer search retrieved current Android Developers documentation and AOSP source references:

- Jetpack Compose adaptive apps: https://developer.android.com/develop/ui/compose/build-adaptive-apps. Use window size classes and posture to adapt layouts; do not invent device-size breakpoints.
- Compose Material3 Adaptive WindowAdaptiveInfo: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/WindowAdaptiveInfo. Existing AndroidX type exposes window size class and posture.
- Compose AdaptStrategy.Reflow: https://developer.android.com/reference/kotlin/androidx/compose/material3/adaptive/layout/AdaptStrategy.Reflow. Existing pane adaptation behavior can reflow or hide panes when layout constraints change.
- Android app shortcuts: https://developer.android.com/develop/ui/compose/system/shortcuts and best practices https://developer.android.com/develop/ui/compose/system/shortcuts/best-practices. Android recommends a small number of launcher shortcuts (typically four); usage reporting maintains history. Update an existing shortcut only when its meaning is retained; create a new shortcut when its meaning changes.
- Aalto University’s CHI21 adaptive-menu repository: https://github.com/aalto-ui/chi21adaptive. Firecrawl read the README and policy-network docs; the repository is MIT-licensed, Python-based, depends on Ray/TensorFlow and has not been updated since 2021. It is useful for studying explicit no-change planning and adaptation costs, but is not a suitable Android runtime dependency. No code was copied.

### 7.8 Revised NOUS design decisions

1. Stable chat shell and composer; contextual actions occupy a reserved region and never displace the current target.
2. Suggestions explain their trigger using bounded, local, coarse usage signals.
3. Every suggestion supports accept, dismiss, snooze, pin, hide, “why this?” and undo/revert where applicable.
4. Conversational customization and direct manipulation are complementary, not competing modes.
5. Adaptations are proposed/previewed first; the owner chooses when to apply them. Core navigation and active-task targets do not silently move.
6. Stable accessibility labels/semantic IDs are separate from visual icons and positions; this protects both TalkBack and future NOUS UI automation.
7. Mood palettes are explicitly owner-selected or explicitly stated in conversation. No camera, microphone, biometric, cross-app, or inferred-emotion personalization.
8. The NOUS presence mark communicates only host-observed application state; pulse means activity, not a medical heartbeat.
9. Use AndroidX Compose adaptive APIs, Material semantics, dynamic color and existing shortcut APIs where suitable. Do not embed the Aalto Python/Ray/TensorFlow research stack.
10. First implementation remains a design/mockup option. Production code, dependencies and runtime preference storage require a separate owner-approved implementation decision.

## 8. MagicPath concept-lab expansion

A fifth comparison frame was added: **Direction E — Owner-Led Adaptation**. It demonstrates the research-backed interaction loop with a reason for the suggestion, a pair of contextual actions, PIN/HIDE/NOT NOW/WHY controls, preview/apply and undo, plus a local-only/resettable preference statement. It is a wireframe study, not production UI.

Concept board: https://www.magicpath.ai/files/479465882926596096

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


### Firecrawl feedback ledger — December 4
A separate official AndroidX release-note search returned no web hits and consumed 0 credits. I submitted an honest BAD feedback record describing the missing official release-note/BOM results; the service confirmed 0 credits refunded for that search (no credit had been consumed). No results were fabricated or repeatedly down-rated. The current Firecrawl balance remains 777/1,000.
