## MagicPath concept-lab update — December 4

The editable concept board now has four directions in `NOUS Adaptive Interface — Concept Lab`: (A) Quiet Core, (B) Context Appears, (C) Quiet Signal, and (D) Adaptive Presence States.

Direction D explores a small presence mark with honest states: ready, listening/thinking/researching, needs clarification, and completed. The pulse is a visual progress/state cue, not a literal health heartbeat. Color and icon shape describe NOUS's actual system state; they must not pretend to know the owner's emotions.

Adaptation principles shown in the mockup: learn layout/shortcuts/theme from repeated use and explicit owner feedback; explain why a control appeared; let the owner pin, hide or reset it; never diagnose feelings from text/behavior; never hide safety controls; suggestions stay optional; protected actions never gain authorization automatically.

Mockup only — no production GUI code has been changed by the MagicPath work. Open the concept board: https://www.magicpath.ai/files/479465882926596096

---

# NOUS Adaptive & Expressive Interface — Design Research and Build Plan

**Date:** 2026-12-04  
**Status:** Exploration / architecture proposal only. No production Kotlin, Compose, manifest, dependency, theme, navigation or runtime changes are authorized by this document.  
**Branch:** `feature/build230-adaptive-expressive-interface-design`  
**Visual study:** [NOUS GUI Concept Studies (Figma)](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production)  
**Baseline:** Build229 passed CI on `feature/build229-intent-observation-boundary`; Build226 endpoint routing is separately being re-run after patch integrity repair.

## 1. Product intent

NOUS should feel sleek, calm, minimal and unusually responsive to its owner. The interface should not require the owner to navigate a large fixed collection of menus. Instead, useful actions, shortcuts, status indicators and presentation choices can gently emerge when relevant, as the system learns stable habits and understands the current task.

The design goal is not a dashboard crowded with AI widgets. It is a quiet, adaptive assistant surface whose complexity appears only when useful.

The owner's concept includes:
- Controls and shortcuts that seem to appear naturally when they become useful.
- A layout that can evolve around recurring habits and preferred actions.
- Themes and accent colors that can respond to an owner's explicit mood choice, task context or chosen environment.
- A subtle NOUS identity indicator: shape, icon, animation or expression that can communicate a system state or conversational tone.
- Optional heartbeat-like activity feedback, provided it is clearly understood as an activity/availability visualization and never presented as a real biometric or emotional measurement.
- A minimal chat-first experience that remains familiar and usable when adaptation is disabled.

## 2. Proposed design principles

1. **Minimal by default, capable on demand.** Keep the chat surface visually quiet. Surface one or two relevant actions rather than a permanent grid of controls.
2. **Predictable, not magical in a confusing way.** New controls may fade or slide into a reserved region, but should not move the user's current target, cover text, or appear without a short label/first-use explanation.
3. **Owner-owned adaptation.** The owner can pin, hide, reorder, reset, freeze, or disable any learned shortcut or layout change.
4. **Learn preferences, not secrets.** Learn from local interaction signals such as repeated use, explicit pinning, dismissal, task context and preferred theme. Do not infer sensitive traits, monitor unrelated app activity, or use camera/microphone/biometrics to guess mood.
5. **Suggestions are not permissions.** A shortcut may appear based on habit. Its appearance never authorizes sending, sharing, purchasing, changing security settings, accessing private data or invoking a protected capability.
6. **No silent destructive adaptation.** Preserve familiar navigation anchors and provide a clear undo/reset route. Avoid rearranging controls during an active task.
7. **Accessible before expressive.** Motion, color, shape and emoji are supplementary signals. Status and actions must remain understandable via text, semantics, contrast and assistive technology.
8. **Low-resource and offline-first.** Prefer deterministic local ranking and small preference records over a continuously running model, cloud profile or high-frequency inference.
9. **Privacy by design.** Adaptation profile remains local and owner-controlled by default. No analytics upload or remote training without separate explicit consent.
10. **No emotional deception.** NOUS may use a playful icon as a conversational metaphor (e.g. a smile for a positive/affirming interaction) but must not claim to feel happiness, sadness, worry or heartbeat. Prefer explicit interaction tone and task state over guessed owner emotion.

## 3. Adaptive surface model

### Layer A — Stable foundation
- Familiar ChatGPT-like conversation as the primary surface.
- Composer and essential navigation remain in consistent locations.
- Existing owner requirements remain: empty-state greeting only before the first message; response-window pinch zoom only; readable persistent tips; diagnostics available without clutter.
- The chat surface remains usable with adaptation turned off.

### Layer B — Contextual action shelf
A reserved, non-disruptive region near the composer or below the current response can display a small number of contextual actions. Examples:
- After a research question: Sources, Compare papers, Save to workspace.
- During a vehicle troubleshooting discussion: Identify engine, Check firing order, Save repair notes.
- During a project task: View progress, Copy diagnostics, Open task center.
- After a repeated action: offer a pin-able shortcut.

Actions are ranked from a transparent local signal model. First-use items are labeled. Repeated use may promote an item; dismissals reduce its rank. The owner can always pin or remove it.

### Layer C — Adaptive presentation
- Theme selection: owner-selected static theme first; optional Android dynamic color; optional user-approved mood palette.
- Context palettes: restrained, semantic, and contrast-safe. Never use red/green alone to indicate status.
- Layout density: compact / comfortable, owner-controlled.
- Icon/shape vocabulary: a restrained NOUS mark can change expression to indicate system states such as idle, listening, working, waiting for approval, completed or paused. It must not imply an internal subjective feeling.
- Motion: subtle opacity/position transition, respect system reduced-motion preferences, no continuous pulsing except a user-enabled activity indicator.
- "Heartbeat" concept: if used, call it an activity pulse or presence indicator. It represents an explicit app state (e.g. background task active), not heart rate, biological vitality, or emotional state.

### Layer D — Task and research surfaces
- Task Center makes running, paused, blocked, approval-required, completed and failed jobs legible.
- Approval UI shows the exact operation, destination, arguments/data summary, cost and expiry. Review and reject remain separate explicit actions.
- Research surface distinguishes peer-reviewed papers, preprints, official documentation, source code, practitioner reports, conflicting evidence and unverified leads.
- Provenance and evidence confidence remain inspectable.

## 4. Owner preference model (proposal)

Use a small, versioned local model. Potential fields:
- `pinnedActions`: explicitly pinned capability/action identifiers.
- `hiddenActions`: owner-dismissed identifiers.
- `actionUseCounts`: bounded counts with decay/recency rather than indefinite raw event history.
- `lastUsedAt`: coarse local timestamp for ranking.
- `preferredDensity`: compact or comfortable.
- `themeMode`: system, light, dark, owner palette.
- `accentPaletteId`: only owner-selected or approved palette IDs.
- `adaptiveActionsEnabled`, `adaptiveLayoutEnabled`, `expressiveMarkEnabled`.
- `reducedMotion` and accessibility overrides.
- `profileVersion` and migration marker.

Do not store raw conversation text, inferred emotional states, location trails, microphone/camera data, biometrics or broad cross-app behavior in this profile. Do not upload it by default. Reuse existing encrypted owner-data storage only after its backup/export/recovery story is validated. Build228's current device-bound encryption has a known portable-recovery limitation; the profile must not become an unrecoverable single copy.

## 5. Deterministic adaptation before machine learning

Initial implementation should not require an LLM or reinforcement learning. Use a transparent, deterministic ranking model:
- Explicit pin: strongest owner preference.
- Repeated successful use: gradually raises relevance.
- Recent task-context match: raises relevance only for the active context.
- Explicit hide/dismiss: suppresses the item until the owner restores it.
- Staleness/low use: gradual decay.
- Never infer that an action is authorized because it is frequently used.
- Do not change the position of controls while the owner is interacting with them.
- Offer a preview/undo for layout changes and a global "Freeze layout" control.

Only consider on-device learning after measurable benefit is demonstrated and owner controls, privacy, energy, memory and rollback are validated.

## 6. Expression and mood model

Treat the NOUS expression as a brand/interaction signal, not an emotion detector.

Allowed state signals:
- Idle / ready.
- Listening (microphone visibly active).
- Working (task actually running).
- Waiting for owner approval.
- Paused / blocked.
- Completed.
- Error / needs attention.

Optional conversational tone:
- Positive/affirming interaction can use a subtle smile-like mark.
- Ambiguous or unresolved question can use a neutral/thoughtful mark.
- Error or blocked task uses a clear status symbol, not a sad face that implies NOUS is emotionally hurt.
- Owner may select a visual mood/theme manually. Do not infer owner mood from face, voice, typing patterns or other sensitive signals.
- A "happy" expression must not imply the system has feelings or that the owner should care for its emotional state.

## 7. Research findings and limits

### Primary and official sources read

**User Context Ontology for Adaptive Mobile-Phone Interfaces** (IEEE Access, 2021), DOI: [10.1109/ACCESS.2021.3095300](https://doi.org/10.1109/ACCESS.2021.3095300). Scite full text was read in multiple sections. It models user, device, environment, location/time and activity context, and argues for extensible context structures and mappings to adaptive UI behavior. Useful for separating context categories and avoiding ad-hoc preference fields. Limitation: ontology design is not proof that automatic adaptation improves real-world usability; the paper's model must not justify invasive sensing.

**Mobile User Interface Adaptation Based on Usability Reward Model and Multi-Agent Reinforcement Learning** (Multimodal Technologies and Interaction, 2024), DOI: [10.3390/mti8040026](https://doi.org/10.3390/mti8040026). Scite full text was read across multiple sections. It discusses interface adaptation by layout, element position, size, color and behavior, and identifies failure risks including mismatch, disruption, lack of prediction/explanation/engagement and confidentiality. It proposes task/usability reward components and evaluation metrics. Use as a research lead, not an implementation mandate: NOUS should not begin with RL or autonomous layout mutation. The paper's benchmark/task environment and reward model need independent scrutiny before drawing production conclusions.

**Human-Computer Interaction to Human-Computer-Context Interaction: Towards a Conceptual Framework for Conducting User Studies for Shifting Interfaces** (2018), DOI: [10.1007/978-3-319-91797-9_20](https://doi.org/10.1007/978-3-319-91797-9_20). Scite full text was read. It argues that context and latent interactions matter to user experience, and that laboratory efficiency alone may not predict field satisfaction. Implication: evaluate NOUS adaptation in realistic daily tasks, not only screenshot aesthetics or click counts.

**Official Android adaptive UI guidance:** [Build adaptive apps](https://developer.android.com/develop/ui/compose/layouts/adaptive/get-started-with-adaptive-apps). Firecrawl retrieved the official page. It covers window size classes, content panes, Material 3 Adaptive, configuration continuity and input beyond touch. Relevant even for a phone-first design: preserve continuity as screen size, fold state, keyboard, orientation and input modality change.

**Official Jetpack Compose accessibility guidance:** [Accessibility in Compose](https://developer.android.com/develop/ui/compose/accessibility). Firecrawl retrieved the official page. It emphasizes semantics, traversal order, scalable content and inspection/debugging. Dynamic controls must have meaningful semantics and predictable traversal.

**Material 3 color system:** [Material color system](https://m3.material.io/styles/color/system). Firecrawl retrieved the official guidance. It uses color roles, paired contrast relationships, light/dark schemes and dynamic color. NOUS should use semantic roles and verify contrast rather than simply changing arbitrary colors.

### Research cautions

- Scite search found both peer-reviewed and preprint work. A 2026 Research Square preprint on multimodal mobile UI personalization is not peer reviewed; treat it as a lead only.
- A 2026 paper on dynamic anthropomorphism/empathy was surfaced, but a full-text review and independent validation are not yet complete. Do not treat its abstract as established evidence.
- Some studies in the literature use small samples, simulated interfaces or task-specific reward models. Their results may not generalize to a personal assistant used across varied real-world contexts.
- Scite citation counts and Smart Citation classifications are discovery aids, not quality scores or proof of consensus.

## 8. Evaluation plan before production rollout

Build a user-controlled experiment and measure:
- Task completion time and success/error rate.
- Number of taps/steps to common actions.
- Shortcut discovery and first-use comprehension.
- Undo, hide, pin and freeze frequency.
- Mis-taps after layout changes.
- User-reported predictability, comfort and perceived control.
- Battery/CPU/memory impact.
- Accessibility audit: TalkBack traversal, font scaling, contrast, touch target size, reduced motion, landscape/foldable/keyboard.
- Whether users can explain why a shortcut appeared and how to remove it.

Compare static baseline against adaptive actions. Require a meaningful improvement without reduced predictability or accessibility before enabling adaptation by default.

## 9. Security and trust boundaries

- Adaptation can rearrange presentation, not expand capability permissions.
- Model-generated recommendations are untrusted proposals.
- The app host owns the preference store and adaptation policy.
- An add-on cannot pin itself, alter ranking weights, hide permission prompts or make its own action appear owner-approved.
- A protected action still goes through the host reference monitor and exact-operation approval flow.
- Background task state is not owner approval.
- User data is not sent to Firecrawl, Scite, Figma, analytics or other external systems as part of adaptation without separate consent.

## 10. Proposed staged work

**Stage 0 — visual review (current):** Figma mockups only. No production app changes. Confirm the overall visual direction and the distinction between system-state expression and false emotional claims.

**Stage 1 — stable design system:** define spacing, type, semantic color roles, surfaces, icons, motion and accessibility tokens; preserve the current chat structure.

**Stage 2 — contextual action shelf:** add a bounded, deterministic, owner-controlled action suggestion region. No automatic navigation or side effects.

**Stage 3 — preference learning:** local, versioned, encrypted preferences, with pin/hide/reset/freeze and explicit explanations.

**Stage 4 — expressive NOUS mark:** optional system-state visual with text labels and accessibility semantics. No emotion inference.

**Stage 5 — adaptive layouts:** only after usability testing; preserve stable anchors and undo.

**Stage 6 — optional advanced personalization:** only if local-first, measurable and owner-controlled. Any machine learning must be separately evaluated for energy, privacy, drift and safety.

## 11. Open questions for future owner review

- Should the NOUS mark be a minimal geometric symbol, a small face-like icon, or a shape that can subtly morph between states?
- Should the contextual action shelf live above the composer, below the latest answer, or appear in both locations depending on context?
- Should color adaptation be automatic only within a small owner-approved palette, or should all color changes be manual?
- Should the activity pulse be visible only while a task is actually running, or also when NOUS is listening/processing?
- How much layout change is comfortable: shortcuts only, sections reorderable, or full adaptive layouts?

These are review questions, not blockers for unrelated engineering work.


### Additional evidence on expression, anthropomorphism and owner control

**How anthropomorphism affects trust in intelligent personal assistants** (2021), DOI [10.1108/IMDS-12-2020-0761](https://doi.org/10.1108/imds-12-2020-0761). Scite could provide only the abstract because of publisher access restrictions. The reported structural-equation study used 263 consumers and found that anthropomorphism did not directly induce trust; social and task attraction mediated the relationship. Do not claim a cute face directly makes NOUS more trustworthy.

**When Digital Human Avatars Emote, Users Pull Back** (2025), DOI [10.1002/MAR.70088](https://doi.org/10.1002/mar.70088). Abstract-only access. The abstract reports three experiments in health and tourism contexts and says emotional expressiveness reduced app-use intention through reduced trust for some participants. It concerns digital human avatars, not small status icons, so it is a caution rather than a direct prediction for NOUS.

**How Perceptions of Trust and Intrusiveness Affect the Adoption of Voice Activated Personal Assistants** (2022), DOI [10.1109/ACCESS.2022.3224236](https://doi.org/10.1109/access.2022.3224236). Scite full text was retrieved. It discusses user reluctance, interaction repair burden, black-box failures, privacy/security concerns and trust. This supports making NOUS status and failures legible, minimizing intrusive sensing and explaining what it is doing.

A Scite claim check surfaced both supporting and contrasting statements around anthropomorphism and trust. The evidence does not support a simple rule that more human-like expression produces more trust. Accordingly, Build230 favors a small expressive brand mark with explicit state labels over an animated face that pretends to have feelings.

### Reference verification and tool usage

Scite verified all six cited research DOIs above: 6 verified, 0 unverified, 0 with editorial notices and 0 flagged as predatory in this verification response. Scite's citation/claim classifier is still a discovery aid and does not replace reading the original methods or limitations.

At the time of this research session, Scite usage reported 97/250 calls used and 153 remaining, with reset at 2026-12-11 UTC; Firecrawl reported 1,025 credits remaining against 1,000 plan credits (25 additional/granted credits). These are point-in-time readings, not guaranteed future balances.


## 12. Research addendum and concept lab — December 4, 2026

### New private visual exploration
A separate MagicPath project was created for non-production wireframes: [NOUS Adaptive Interface — Concept Lab](https://www.magicpath.ai/files/479465882926596096). It contains three first-pass directions:
- **Quiet Core:** minimal chat-first canvas with a persistent, calm composer.
- **Context Appears:** one or two optional, context-relevant action suggestions with a visible explanation affordance.
- **Quiet Signal:** an optional NOUS mark for explicit application states (working, waiting, ready), with text labels and a disable option.

The existing Figma study remains separate: [NOUS GUI Concept Studies](https://www.figma.com/design/hTohsme2uru1kP5M3vDXxP/NOUS-GUI-Concept-Studies-Non-Production). Neither project is production source or an APK. No production Compose/Kotlin, manifest, navigation, theme or dependency change is included in this branch.

### Research-backed design conclusions
1. **Do not reorder familiar controls just because they are frequently used.** Todi et al. (CHI 2021) model adaptation sequences and include relearning/surprise costs. Their results show why naive frequency-only menu reordering can make recall harder. NOUS should begin with a stable layout and a small contextual shelf, not continuous menu rearrangement.
2. **Ask for preference with low-friction comparisons.** The 2026 arXiv preprint *Efficient Personalization of Generative User Interfaces* reports 20 designers comparing 600 pairs of generated mobile screens; agreement was low (average Cohen's kappa 0.25), and an online follow-up involved 12 new users. This is a preprint with small samples, not a production validation. It supports asking the owner to choose between concrete alternatives rather than assuming a universal aesthetic rubric.
3. **Make personalization steerable and observable.** The 2025 arXiv preprint *Rethinking User Empowerment in AI Recommender System* describes a 19-participant provotype study. Its findings support embedded controls and visible cause/effect, while also warning that excessive controls and data disclosure can create cognitive overload and privacy concerns. The provotype was non-executable; reported perceptions are not long-term product outcomes.
4. **Use context sparingly and explicitly.** Iqbal et al. (IEEE Access 2021) model user, device, environment and activity context. NOUS should use only context that materially improves a current UI decision, prefer app-local signals and owner choices, and avoid collecting every possible sensor/context field.
5. **Use Android's existing adaptive and accessibility primitives.** Official Compose guidance already provides window-size classes, adaptive navigation/panes, semantics and Material 3 dynamic color. Reuse these rather than inventing a layout engine or color system.
6. **Do not infer emotion from face, voice or biometrics.** A 2024 Sensors paper excerpt discusses cultural and individual variability and the importance of context in facial-expression interpretation. The NOUS mood palette should be owner-selected; an optional face/shape mark should communicate explicit NOUS runtime state, not claim to detect the owner's mood or represent an actual emotional state.

### Recommended implementation sequence after owner review
- Stage 0: keep this branch documentation/mockup-only.
- Stage 1: implement a stable, non-adaptive chat baseline using the current app components; establish screenshot and accessibility baselines.
- Stage 2: add a local, deterministic suggestion ranker using only in-app action use, recency, explicit pin/dismiss and coarse task category. Do not upload interaction history.
- Stage 3: show at most two suggestions in a reserved shelf; never move the composer, active message, navigation anchors or current target. Explain each suggestion and provide pin, hide, snooze, undo and freeze/reset controls.
- Stage 4: add owner-selected palettes and optional intent modes. Apply Material 3 semantic color roles, contrast validation and Android dynamic-color fallback; never auto-switch during active typing or an in-flight task.
- Stage 5: add an optional NOUS state mark driven only by explicit host states (idle/listening/thinking/tool-running/waiting-for-owner/completed/error/uncertain). Pair every state with text/semantics. Respect reduced-motion settings and provide a disable switch.
- Stage 6: run usability comparisons with the owner and a small opt-in cohort before considering broader adaptive learning.

### Open questions and acceptance gates
- Does the owner prefer shortcuts as small icon chips above the composer, an edge/side shelf, or contextual inline cards?
- Which navigation anchors must remain fixed at all times?
- Should owner mood/intent be selected manually, inferred only from explicit natural-language statements, or omitted entirely?
- Acceptance requires: stable layout under uncertainty; no movement during an active task; explainable suggestions; deterministic reset; no camera/microphone/biometric permission; no analytics upload; accessibility semantics; contrast checks; and proof that suggestion visibility never grants action authorization.

### Source and evidence ledger
- Todi, Bailly, Leiva & Oulasvirta, “Adapting User Interfaces with Model-based Reinforcement Learning,” CHI 2021, DOI: https://doi.org/10.1145/3411764.3445497. Firecrawl read the full arXiv HTML text; Scite returned metadata/abstract only for this DOI.
- Aalto implementation: https://github.com/aalto-ui/chi21adaptive. Python research code for adaptive menus using MCTS, user models, Ray and TensorFlow. Reference implementation only; not a drop-in Android dependency. Review its license and current maintenance before any reuse.
- Peng, Bigham & Wu, “Efficient Personalization of Generative User Interfaces,” arXiv:2604.09876 (2026 preprint): https://arxiv.org/abs/2604.09876. Firecrawl read methods/results/limitations passages.
- “Rethinking User Empowerment in AI Recommender System: Innovating Transparent and Controllable Interfaces,” arXiv:2509.11098 (preprint): https://arxiv.org/abs/2509.11098. Firecrawl read study and discussion/limitations passages.
- Iqbal et al., “User Context Ontology for Adaptive Mobile-Phone Interfaces,” IEEE Access 9 (2021), DOI: https://doi.org/10.1109/ACCESS.2021.3095300. Scite served full text; read first 8,000-character page.
- Amershi et al., “Guidelines for Human-AI Interaction,” CHI 2019, DOI: https://doi.org/10.1145/3290605.3300233. Scite metadata/citation record only; full text not served.
- Generosi et al., “Facial Expression Recognition for Measuring Jurors’ Attention in Acoustic Jury Tests,” Sensors 24(7), 2298 (2024), DOI: https://doi.org/10.3390/s24072298. Scite surfaced relevant full-text excerpts; this is not a general-purpose emotion-recognition validation study.
- Android Compose adaptive layouts: https://developer.android.com/develop/ui/compose/layouts/adaptive
- Android Compose window size classes: https://developer.android.com/develop/ui/compose/layouts/adaptive/window-size-classes
- Compose semantics: https://developer.android.com/develop/ui/compose/accessibility/semantics
- Material 3 Compose color and dynamic color: https://developer.android.com/develop/ui/compose/designsystems/material3

Research tool accounting updated December 4: Firecrawl 783 credits remaining of 1,000 for the current billing period. Historical endpoint usage reports 250 scrape credits and 79 search credits used today; the meter cannot attribute use to individual jobs. Four honest feedback submissions were attempted, but individual refund events were not confirmed. Scite 145/250 used, 105 remaining, zero pay-as-you-go usage. MagicPath 38/50 calls used, 12 remaining. Recheck before further intensive research; use Firecrawl sparingly until the next billing reset.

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
