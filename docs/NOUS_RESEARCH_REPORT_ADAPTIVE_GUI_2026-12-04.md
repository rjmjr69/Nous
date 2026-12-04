# Research Report — Adaptive Minimalist NOUS GUI

**Date:** 2026-12-04  
**Purpose:** Assess the owner's proposed minimalist, habit-aware, context-adaptive GUI and expressive NOUS status identity.  
**Status:** Design research; no production GUI code authorized.  
**Tools used:** Scite for literature discovery, metadata and citation context; Firecrawl for primary full-text extraction and official Android documentation.

## Executive findings

The strongest design direction is **user-led adaptation**, not a UI that silently rearranges itself based on opaque predictions.

Evidence from a 2026 user-interface personalization preprint suggests people value system-generated visual suggestions when they can inspect the interaction data and retain control over the final change. A 2026 mixed-reality preprint found that natural-language adaptation and direct manipulation are complementary: conversational control is useful for broad/complex requests, while direct controls remain more precise and predictable. A 2020 peer-reviewed self-adaptive UI paper supports separating context observation, adaptation rules and UI rendering, but also identifies conflicts between adaptation rules, privacy issues and the risk of intrusive feedback.

For NOUS this means:

- Let contextual shortcuts emerge, but do not silently relocate the main navigation or remove stable controls.
- Show why a shortcut appeared and allow pin/hide/undo/freeze/reset.
- Preview material layout/theme changes and apply them gradually.
- Combine system suggestions with direct controls rather than replacing one with the other.
- Treat mood-like visuals as optional owner-selected expression. Do not infer emotion or health.
- Make adaptation state visible, reversible and predictable.
- Keep all authorization, approvals and paid-provider restrictions independent from GUI personalization.

## 1. Primary source: model-driven self-adaptive interfaces

**Yigitbas, Enes; Jovanovikj, Ivan; Biermeier, Kai; Sauer, Stefan; Engels, Gregor (2020).** “Integrated model-driven development of self-adaptive user interfaces.” *Software and Systems Modeling*, 19, 1057–1081. DOI: [10.1007/s10270-020-00777-7](https://doi.org/10.1007/s10270-020-00777-7). Open-access Springer article; full PDF/HTML extracted with Firecrawl.

### What it contributes

The paper separates UI modeling, context-of-use modeling and adaptation-rule modeling, then connects them in a rule-based execution environment. It uses ContextML and AdaptML alongside IFML. The context-of-use includes user, platform and environment. This is a useful architecture analogy for NOUS: keep the view layer, preference/context model and adaptation policy distinct rather than embedding ad hoc behavior throughout the screen.

The paper reports two case studies (a university library and an email application) and a one-week usability experiment with 23 participants. It reports 104,404 context changes, 37,465 adaptation triggers and 663 explicit feedback events. Of those 663 events, 616 were positive and 47 negative (about 93% of submitted feedback was positive).

### Important caveats and counter-evidence

- The authors explicitly say their approach does not analyze or resolve conflicting adaptation rules; priority levels do not remove the complexity and error-proneness of manually specifying a sound rule set.
- Users could ignore feedback prompts; absence of feedback must not be treated as satisfaction.
- The authors flag privacy concerns from context collection and note that frequent instant feedback prompts can become intrusive.
- Their example used camera-based facial recognition for detecting a “sad mood” and changing feedback UI. NOUS should **not** adopt this approach. It creates privacy and reliability risks and is not needed to deliver adaptive shortcuts or theme choices.
- The 93% positive figure is among the 663 feedback submissions, not all 37,465 adaptations or all context changes. It should not be presented as a 93% global acceptance rate.

**NOUS implication:** use explicit, limited context signals and deterministic owner preferences; resolve conflicts centrally; ask for feedback sparingly; do not interpret silence as approval.

## 2. Primary source: end-user agency and interaction data

**“Exploring the Role of Interaction Data to Empower End-User Decision-Making In UI Personalization” (2026).** arXiv preprint: [arXiv:2603.19196](https://arxiv.org/html/2603.19196v1). Full HTML extracted with Firecrawl.

### Methods

The study used semi-structured interviews with 12 participants (ages 26–60), supported by fictional vignettes and synthetic interaction data. It is an exploratory interview study, not a longitudinal deployment or controlled field trial.

### Findings relevant to NOUS

Participants could identify personalization opportunities from interaction data, but preferred system support through visual suggestions. They wanted to inspect the data behind suggestions, control data collection/sharing, and decide which changes to accept. They noted that changes can initially disrupt established habits and make users slower until new routines are learned. Participants favored gradual suggestions, high-confidence/subtle initial changes and explanations of why a change might help.

The authors recommend transparent, informative suggestions introduced gradually, with access to underlying data so users can review the rationale. This strongly supports a “suggest → preview → owner chooses → learn from correction” flow rather than automatic large-scale rearrangement.

### Limitations

The study uses synthetic data and fictional personas. The authors state this may limit discussion of real-world routines and privacy concerns; an in-the-wild study is needed. The sample is small and cannot establish population-wide preferences.

**NOUS implication:** make adaptation inspectable and owner-led. Learn from repeated usage locally, but show the signals/rationale, avoid collecting unnecessary interaction data and preserve a stable layout until the owner accepts a change.

## 3. Primary source: conversational control and direct manipulation

**Elahimanesh, Sina; Belo, João Marcelo Evangelista; Jeknić, Isidora; Koller, Alexander; Feit, Anna Maria (2026).** “Say It or Grab It? Conversational Control of UI Adaptations in Mixed Reality.” arXiv preprint [arXiv:2610.24640v1](https://arxiv.org/html/2610.24640v1), posted 17 October 2026. Full HTML extracted with Firecrawl. This is a mixed-reality study, so its findings are design evidence rather than direct Android validation.

### Methods and findings

A formative study (N=19) informed a system that translated spoken requests into adaptation objectives and constraints. A within-subject user study (N=24) compared conversational control, direct manipulation and a combined method.

The combined method scored highest across the reported usability items. Participants preferred direct manipulation for simple, subtle, precise changes and conversational requests for larger or more complex changes. Conversational-only interaction required more correction time than direct manipulation. Participants valued clear summaries of what the system understood and changed, clarification when confidence was low, and explicit undo. Users often refined, replaced or reverted an adaptation after seeing it; the authors characterize this as an iterative user-led adaptation loop.

The system applied high-confidence changes with an explanation and an undo path; low-confidence or ambiguous requests triggered clarification before applying a change. It retained adaptation rules but allowed newer owner requests to supersede older ones.

### Risks and limitations

- One failed interaction could reduce trust and make a participant return to manual controls.
- Participants could not always tell what conversational adaptation supported, whereas menus made available options visible.
- Speaking aloud was less suitable in public or privacy-sensitive contexts.
- Participants reported extra time correcting conversational mistakes.
- The study lasted only 90 minutes, used a compact controlled room and a bounded adaptation domain; the authors call for longer-term and more varied field studies.

**NOUS implication:** natural-language requests and automatic shortcut suggestions should complement visible direct controls. Expose available actions, confirm what changed, offer undo and clarification, and keep the interface predictable. Never make a conversational suggestion the only way to find a capability.

## 4. Supporting source: adaptive UI framework for older adults

**Machado, Eduardo; Singh, Deepika; Cruciani, Federico; Chen, Liming; Hanke, Sten; Salvago, Fernando (2018).** “A Conceptual framework for Adaptive User Interfaces for older adults.” IEEE PerCom Workshops. DOI: [10.1109/PERCOMW.2018.8480407](https://doi.org/10.1109/PERCOMW.2018.8480407).

Scite supplied metadata/abstract and citation context; Firecrawl extracted the IEEE abstract and introductory material. Full paper text remained access-restricted in this session, so this is supporting context only, not a full-text review. The paper frames accessibility barriers around vision and cognitive changes and proposes real-time adaptation. NOUS should treat this as motivation to preserve accessibility and owner-specific choices, not as evidence to infer an individual's abilities or health.

## 5. Official Android platform guidance

Firecrawl extracted current official Android design guidance (accessibility page last updated 30 November 2026):

- Touch targets should be at least 48dp.
- Body text should not be smaller than 12sp and should use scalable pixels.
- Text contrast should be at least 4.5:1; non-text elements/icons should have at least 3:1 contrast.
- Meaningful icons need textual descriptions and Compose semantics for TalkBack.
- Do not rely on gestures as the only way to complete actions; provide accessible actions/visible affordances.
- Use adaptive navigation based on window size; do not blindly retain phone bottom navigation on large screens. Use a navigation rail where appropriate.
- Less-frequent actions can be placed in overflow menus, but essential actions need visible affordances.

Sources:
- [Android accessibility design](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility)
- [Android layout and navigation patterns](https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-and-nav-patterns)
- [Material 3 accessible color system](https://m3.material.io/styles/color/the-color-system/accessibility)

## 6. Scite use and evidence limitations

Scite was used to discover papers, inspect bibliographic metadata and request supporting/contrasting citation statements. For some publisher records, Smart Citation snippets/full-text excerpts were withheld by licensing/entitlement. A zero returned supporting/contrasting result is not proof that no criticism exists. Firecrawl then retrieved the full Springer article and the two arXiv HTML preprints directly; IEEE access remained partial. These access differences are explicitly reflected above.

## 7. Design recommendation for NOUS

Adopt a gradual, user-led adaptive interface with four layers:

1. **Stable shell:** Chat, Tasks, Research, Settings remain consistently discoverable; no opaque automatic navigation reshuffle.
2. **Contextual suggestions:** 1–3 small actions appear near the composer/response based on the current task and locally observed, repeated owner behavior. Every suggestion has a short rationale.
3. **Preview and owner choice:** preview material layout, shortcut or theme changes; owner can accept, adjust, dismiss, pin, freeze, undo or restore defaults.
4. **Learning loop:** record minimal local preference outcomes (accepted, edited, dismissed, pinned) and update deterministic ranking. Do not infer mood/health or collect camera/microphone/biometric signals.

Suggested first prototype: surface a contextual “action constellation” for research, compare, summarize, save and schedule; keep a permanent “More” affordance; keep all security and provider diagnostics available. Do not move primary navigation automatically.

### NOUS-specific expression

- A subtle pulse may appear only while NOUS is actively processing a task.
- Icon states may express app status (working, waiting, uncertain, completed) but must not imply actual emotions.
- A user-selected mood/theme may adjust palette, but must be optional, visible and reversible.
- No heart-rate display unless the owner explicitly connects a supported health sensor with clear consent; even then, it must be labelled as sensor data and never used to infer permission or task intent.

## 8. Sources and further reading

1. Yigitbas et al. (2020), *Integrated model-driven development of self-adaptive user interfaces*. [Springer full text](https://link.springer.com/article/10.1007/s10270-020-00777-7) · [DOI](https://doi.org/10.1007/s10270-020-00777-7).
2. *Exploring the Role of Interaction Data to Empower End-User Decision-Making In UI Personalization* (2026 preprint). [arXiv HTML](https://arxiv.org/html/2603.19196v1).
3. Elahimanesh et al. (2026), *Say It or Grab It? Conversational Control of UI Adaptations in Mixed Reality*. [arXiv HTML](https://arxiv.org/html/2610.24640v1).
4. Machado et al. (2018), *A Conceptual framework for Adaptive User Interfaces for older adults*. [DOI](https://doi.org/10.1109/PERCOMW.2018.8480407) · [IEEE Xplore](https://ieeexplore.ieee.org/document/8480407).
5. Android Developers, [Accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility) and [Layout/navigation patterns](https://developer.android.com/design/ui/mobile/guides/layout-and-content/layout-and-nav-patterns).
\n\n## 9. Research-plugin quality and credit log — 2026-12-04\n\n- **Scite** was used to discover relevant literature, inspect bibliographic metadata and request supporting/contrasting citation statements. Publisher licensing withheld some citation excerpts/full-text segments; this is recorded as an access limitation, not interpreted as absence of criticism.\n- **Firecrawl** was used to retrieve primary full text from Springer and arXiv, and official Android developer documentation. Two search-feedback records were submitted after reviewing actual result quality: one `good` for useful official Android accessibility/adaptive-layout sources, and one `partial` for an academic search that returned a secondary/loosely related result set while omitting the primary papers. The partial record identified the missing topics and linked the useful primary sources that were not in the results.\n- Both eligible first-feedback submissions refunded 1 credit each. The team's daily refunded count reported 9/100 at the time of the second submission (including earlier submissions); Firecrawl current balance was 791 of 1,000 plan credits as of this check. These are point-in-time account values and will change with usage/billing.\n- Feedback was not fabricated: the useful search was marked good, and the weak academic search was marked partial with concrete missing content. Do not submit duplicate feedback for the same search ID; the API is idempotent. Do not create intentionally poor searches to seek refunds.\n