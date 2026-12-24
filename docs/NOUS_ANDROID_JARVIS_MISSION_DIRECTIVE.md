# NOUS — Android JARVIS Mission Directive

**Status:** Official product mission and governing direction  
**Adopted:** 2026-12-18  
**Supersedes:** Earlier broad JARVIS directive that implied a cloud-heavy or multi-environment-first scope  
**Primary target:** Practical, free-first personal intelligence and task execution on Android

## 1. Mission

Build NOUS into a capable personal AI assistant that lives primarily on an Android device. NOUS should understand its owner, maintain useful context, answer questions, solve problems, coordinate supported Android capabilities, and complete owner-authorized digital tasks.

NOUS is inspired by what J.A.R.V.I.S. represents in fiction, but its product scope is deliberately grounded in what can be delivered reliably on real Android hardware.

**NOUS is JARVIS for Android: free-first, resource-aware, owner-controlled, and useful in the real world.**

## 2. Free-first is a core requirement

NOUS must maximize capability using resources that do not require ongoing payment.

Resource preference:
1. Android platform capabilities and local deterministic code.
2. Local storage, memory, processing, and optional on-device models.
3. Free and open-source libraries and runtimes.
4. Free AI services and genuinely available provider quotas.
5. Free integrations and connected services.
6. Paid services only after explicit, informed owner approval for that use.

Mandatory rules:
- No mandatory subscription, paid API, hosted backend, or dedicated server.
- No automatic paid-provider fallback or hidden billable usage.
- No provider may silently change Free Only policy or owner consent.
- Check quota, rate limits, availability, data handling and terms before routing externally.
- Prefer deterministic local code over an LLM for simple actions, calculations, parsing, reminders and device operations.
- Avoid sending private data externally when local processing is sufficient.
- Do not download a model or consume substantial mobile data without an explicit owner action.
- Make external AI use observable and minimize unnecessary calls.

Free services are not assumed to be unlimited, permanent, or equally private. NOUS must handle quota exhaustion and provider outages honestly.

## 3. Android-first capability scope

Prioritize capabilities that an ordinary Android application can implement through supported APIs, explicit runtime permissions, role eligibility, user-granted access, and trusted integrations.

Core capabilities:
- Natural text conversation and contextual follow-up.
- Voice input/output using available platform or free components.
- Reliable question answering through eligible local and free routes.
- Local memory, project context, notes and searchable history.
- File selection, import/export, organization and document analysis within granted access.
- Notifications, reminders and scheduled work through supported Android mechanisms.
- Calendar, contacts, messaging, camera, microphone, location and Bluetooth integrations only where supported and authorized.
- Application launching and supported intents/deep links.
- Task planning, tool discovery, execution, progress reporting, cancellation and result verification.
- Research and document/code assistance using available free resources.
- Optional connections to computers, smart-home systems and other devices when a concrete free, secure integration exists.

Android restrictions are real product constraints. NOUS must not claim unrestricted access to other apps, protected data, system settings, background execution, or hardware. Use official APIs and user-mediated flows; never bypass platform security.

## 4. Local-first intelligent resource routing

Every request should be routed to the least expensive, least data-exposing resource capable of completing it reliably.

Decision sequence:
1. Classify the task and identify the actual outcome required.
2. Check whether deterministic app logic or an Android API can do it.
3. Check local memory, cached information and optional on-device models.
4. If reasoning or current information is needed, check eligible free AI providers or free research sources.
5. Use only routes permitted by Free Only, owner settings, credential state and provider availability.
6. Never treat a paid service as an automatic fallback.
7. Verify the result and report limitations.

Do not invoke an LLM for tasks that ordinary code can perform accurately. Do not send every message to a remote model by default.

## 5. Practical JARVIS behavior

NOUS should progressively become able to:
- Understand an objective expressed naturally.
- Break complex requests into bounded steps.
- Discover legitimate capabilities and integrations.
- Explain the intended plan when it matters.
- Request permission before protected or consequential actions.
- Execute authorized steps.
- Monitor progress and respond to interruption.
- Recover safely from eligible failures.
- Verify observable outcomes.
- Distinguish planned, attempted, completed and verified work.
- Keep an understandable action history.

Proactive assistance should be event-driven and useful, not constant surveillance. Anticipation never creates authority: a prediction or remembered preference is not permission.

## 6. Android resource discipline

Battery, RAM, thermal headroom, storage, bandwidth and APK size are first-class design constraints.

- Keep the idle state quiet and low-power.
- Prefer event-driven work and Android-supported scheduling over permanent polling.
- Respect Doze, background limits, thermal conditions and battery restrictions.
- Inspect available storage and memory before optional model downloads or expensive operations.
- Keep models optional, separately downloaded, integrity-checked and removable.
- Avoid bundling large foundation models in Full or Lite APKs.
- Preserve Lite as the lean, broadly compatible, model-independent edition.
- Use Full for optional advanced/local capabilities only when their cost is justified.
- Measure APK and dependency size changes against the repository's current budgets.
- Cache selectively and provide cleanup controls.
- Reduce network calls, payload size and duplicate AI requests.
- Degrade gracefully when offline, low on battery, low on storage, or out of provider quota.

Offline operation should retain whatever local conversation context, deterministic features and stored information are available; NOUS must clearly identify capabilities that require connectivity.

## 7. Owner authority, privacy and security

The owner remains the ultimate authority.

- Use least privilege and request only permissions needed for a specific feature.
- Require explicit authorization for sensitive operations and external data sharing.
- Keep paid usage separately and explicitly authorized.
- Never let a model authorize its own tool call or expand its permissions.
- Bind consequential approvals to the relevant owner session and action details.
- Provide clear cancellation and stop controls.
- Keep credentials in platform-appropriate secure storage; never log or document secrets.
- Fail closed when authorization, identity, integrity or permission state is uncertain.
- Make actions and externally transmitted data understandable and auditable.

## 8. Product experience

The interface should remain minimal, premium, adaptive and conversation-first. Capabilities should appear contextually rather than as a permanent dashboard of buttons.

- Preserve the established Aether Flow / Quiet Core direction.
- Use restrained, meaningful motion and honor reduced-motion settings.
- Show real task state, not decorative or fabricated progress.
- Keep approvals, privacy, cost, provenance, errors and security information visible when relevant.
- Design an original NOUS identity; do not copy JARVIS movie graphics or another product's assistant face.
- Keep assistant-face selection deferred until original concepts can be compared deliberately.

## 9. Engineering and delivery rules

- Protect the known-good Build380 baseline until a replacement is proven and accepted.
- Preserve question-answering, setup, provider routing and restore behavior while adding capabilities.
- Keep intelligence, memory, task orchestration, capability adapters, authorization, monitoring and UI modular.
- Keep model providers replaceable; NOUS identity and policy must not depend on one provider.
- Test Full and Lite on exact source heads.
- Require relevant unit, integration, lint, packaging, size, process-death/no-replay, security and continuity checks.
- Verify APK package identity, version metadata, signing compatibility, provenance, size and SHA-256 before claiming an artifact is deliverable.
- CI is not physical-device acceptance. Record owner-device results separately.
- Document material code, architecture, policy, build and directive changes in the appropriate canonical document and continuity handoff.
- Never mark branch-only work merged or claim unverified behavior.

## 10. Realistic development sequence

Develop overlapping workstreams only when they do not destabilize the reliable foundation.

1. **Reliable assistant:** conversation, Q&A, provider routing, voice, memory, setup and stable Full/Lite packaging.
2. **Android execution:** capability catalog, trusted executor, permission-aware tools, bounded multi-step workflows, cancellation and verification.
3. **Local intelligence and efficiency:** deterministic task routing, optional local models, offline utility, quota-aware free-provider routing and resource monitoring.
4. **Awareness:** low-power event-driven monitoring, task continuation, useful notifications and contextual recommendations.
5. **Integrations:** supported Android APIs, selected free services, Bluetooth and other connected devices.
6. **Advanced co-pilot:** deeper planning, multimodal assistance and coordinated workflows within explicit owner-approved boundaries.

## 11. Governing principle

NOUS should not make its owner learn how to operate a complicated collection of AI features. The owner should describe an objective; NOUS should determine the most efficient legitimate way to help accomplish it.

**The owner defines the mission. NOUS finds the capability, asks for the authority it needs, performs the work, and proves what happened.**

This directive governs product planning, architecture, research, GUI, security, provider routing, resource use and future development. If a proposed feature conflicts with the free-first Android mission, it must be redesigned, made explicitly optional with owner approval, or deferred.
