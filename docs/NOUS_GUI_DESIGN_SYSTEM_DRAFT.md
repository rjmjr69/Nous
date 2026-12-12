> **Status correction — 2026-12-12:** This is an exploratory design-system draft, not an implementation gate or current approved specification. The owner has explicitly authorized the Build377 minimal conversation-first implementation. Follow `GUI_RESEARCH_AND_DIRECTION.md` and live owner feedback; do not block implementation on the old Section 10 pre-implementation checklist. Keep this draft as historical design exploration and do not infer passive mood/health states.

# NOUS GUI Design System Draft — Dark Fluid Adaptive Experience

**Status:** Design specification only; not production UI code  
**Owner direction:** Dark, slick, light-modern futuristic, fluid and owner-adaptive  
**Updated:** 2026-12-05  
**Rule:** This document and future prototypes must remain separate from Android application source until explicit owner approval.

## 1. Experience identity

NOUS should feel like a capable personal assistant with a calm, confident presence. The visual system is premium and futuristic, but the product should not resemble a dashboard full of controls. The assistant is the center; tools and status appear when relevant.

Visual reference characteristics selected by the owner:
- Near-black/charcoal canvas and layered dark surfaces.
- Restrained luminous accents, not rainbow gradients everywhere.
- Strong, legible typography with deliberate spacing.
- A distinctive abstract NOUS identity element, which may change presentation state without pretending to be sentient.
- A single obvious primary chat action.
- Capability cards that are useful shortcuts, not permanent clutter.

## 2. Draft design tokens

These are proposal tokens, not production resource values. They should be checked for WCAG contrast and Android dynamic color behavior before implementation.

| Token | Draft value | Purpose |
|---|---|---|
| `nous.canvas` | `#0B0D11` | Main background |
| `nous.surface` | `#14171D` | Primary cards and panels |
| `nous.surfaceRaised` | `#1C2028` | Composer, overlays and selected surfaces |
| `nous.surfaceMuted` | `#242A33` | Secondary controls |
| `nous.textPrimary` | `#F4F6FA` | Primary text |
| `nous.textSecondary` | `#A9B1BF` | Supporting text |
| `nous.outline` | `#343B47` | Dividers and boundaries |
| `nous.accent` | `#B9C8FF` | Restrained cool luminous accent |
| `nous.accentSecondary` | `#82D7D0` | Secondary state accent |
| `nous.warning` | `#F3C77B` | Warning, not decoration |
| `nous.error` | `#FF8F98` | Error and failed state |

Use accent colors sparingly. State must never be conveyed by color alone; pair it with text/icon and semantic descriptions. Validate all foreground/background combinations before implementation.

## 3. Layout primitives

### Compact phone
- Single primary column.
- Welcome/home view appears only when the conversation is empty.
- Central NOUS visual is modest enough not to push the composer below the fold.
- Two-column capability tiles only when they fit without crowding; otherwise use horizontal cards or a compact list.
- Chat composer remains anchored and easy to reach.
- Navigation is discoverable but does not compete with conversation.

### Medium window
- Preserve the same chat hierarchy.
- Allow a compact supporting panel for task status or contextual capabilities when the current task warrants it.
- Do not reserve permanent width for an empty panel.

### Expanded window
- Use a primary chat pane plus optional supporting pane for source list, document preview, task steps or tool results.
- The owner can collapse/resize the supporting pane.
- Never split a simple chat into multiple panes without a useful reason.

### Dynamic resize
- Recompute layout from current window size class, not device model.
- Preserve selected conversation, scroll position, composer draft and task state across resize.
- Test split-screen, fold/unfold and rotation transitions.

## 4. Core screen states

| State | Main visual | Supporting UI | Primary action |
|---|---|---|---|
| Empty / idle | Distinctive NOUS visual and greeting | Small relevant capability cards | Start chatting |
| Active conversation | Conversation transcript | Contextual shortcuts | Composer send |
| Research | Conversation plus truthful research step | Sources and citations | Review/continue |
| Document work | Conversation and document context | Preview/outline when useful | Continue editing |
| Image creation | Conversation and image-task state | Image options only when relevant | Generate/approve |
| Voice session | Focused voice surface | Mic/session controls | Speak/end |
| Task execution | Conversation plus active step | Step list, cancel and details | Pause/cancel if supported |
| Waiting for owner | Clear approval panel | Exact action, target, destination, data and cost | Approve/deny |
| Paused/recovery | Honest paused state | Resume/review/cancel choices | Owner decision |
| Failed/uncertain | Clear failure state | What succeeded, failed, and remains unknown | Retry/recover |

## 5. Adaptive presence and mood/presentation

Owner-selectable presentation modes:
- Balanced (default)
- Calm
- Focused
- Energetic
- Creative
- Quiet

Modes may adjust visual density, motion intensity, accent treatment, and progress verbosity. The owner may choose a mode for a session or set a durable default. NOUS must not infer mental health, emotional state, fatigue, or mood from text sentiment, voice, face, typing cadence, biometrics or other passive signals.

The system may learn stable interface preferences from explicit choices and bounded local aggregate use counts. Any suggested rearrangement must be previewed and explicitly accepted before applying. The owner must be able to freeze learning, undo a change and restore defaults.

Personalization is a presentation-only subsystem. It must not:
- Grant or broaden tool permissions.
- Approve an action.
- Change Free Only, provider/model eligibility or paid-use authorization.
- Hide warnings, error details, provenance or approval prompts.
- Alter security settings or suppress confirmation requirements.

## 6. Honest activity language

Activity labels must map to app-owned task/runtime states:
- Queued — accepted, not executing.
- Scheduled — eligible for later execution, not necessarily running.
- Working — a specific operation is executing.
- Searching / Reading — sources are actively being retrieved or inspected.
- Waiting for you — a required owner decision is pending.
- Paused — execution is stopped or waiting.
- Ready for review — output exists but needs owner inspection.
- Completed — verified outcome only.
- Partially completed — explicitly list completed and incomplete work.
- Could not complete — state failure and known recovery options.

No fake percentages, fake typing, decorative spinner presented as proof, or simulated background progress. If a task has no recorded details, say so rather than inventing a step.

## 7. Motion and sensory design

- Prefer subtle opacity/scale/position transitions over continuous movement.
- Reduce or remove nonessential motion when system reduced-motion preference is enabled.
- Activity animation runs only while a real active state is present.
- Avoid haptics as a substitute for meaningful feedback.
- Preserve a calm static appearance for Quiet mode.

## 8. Accessibility and interaction requirements

- Target size: at least 48dp for primary touch targets.
- Support Android font scaling and response-only pinch zoom without changing the entire app.
- TalkBack labels for every icon-only action and state indicator.
- Keyboard/focus order for external keyboard and large-screen use.
- Contrast checks for all text and semantic states.
- Do not rely on gesture-only controls; provide visible alternatives.
- Error, approval, cost and provenance information must be readable and not truncated.

## 9. Prototype and review deliverables

Create prototypes independently of app source:
1. Compact idle home screen.
2. Compact active chat screen.
3. Research/reading state.
4. Task execution and approval/waiting states.
5. Medium/expanded chat plus supporting pane.
6. Owner presentation-mode chooser and preview/undo controls.
7. Reduced-motion and accessibility contrast review.

Candidate directions remain:
- Quiet Core — premium dark chat foundation.
- Context Appears — relevant capabilities appear when needed.
- Quiet Signal — truthful activity and task states.
- Adaptive Presence — layouts change with task and window size.
- Owner-Led Mood & Preference — explicit presentation selection and reversible learning.

Recommended synthesis: Quiet Core + Context Appears + Quiet Signal + Adaptive Presence + Owner-Led Mood & Preference.

## 10. Exit criteria before app implementation

- Owner selects a concept and confirms the design system.
- Screen-state map and interaction flows are reviewed.
- Native component/API compatibility is verified against installed Compose versions.
- Compact, medium and expanded layouts are specified.
- Accessibility and reduced-motion checks are documented.
- Runtime activity events and task state semantics are mapped to actual app-owned sources.
- No security, provider or approval control is obscured by personalization.
- Implementation occurs only on a separate GUI feature branch after explicit owner approval.
