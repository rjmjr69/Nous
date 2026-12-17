# 0001 — NOUS Interoperable Agent Orchestrator

**Status:** ACCEPTED — binding owner-approved product and engineering decision  
**Date:** 2026-12-17  
**Applies to:** all branches, PRs, builds, runtime integrations, documentation and future agents working in rjmjr69/Nous.

## Context
The owner wants an install-and-use Android assistant with one front-facing conversation experience. NOUS should draw on legitimate local models, online models, Android capabilities, remote agents and external tools without requiring the owner to open separate chatbot apps or manually configure provider keys. Consumer Gemini and ChatGPT apps do not expose supported free background inference APIs to third-party apps.

## Decision
NOUS is the sole user-facing assistant and trusted orchestration authority. It selects and coordinates legitimate capabilities behind one interface. External models, chatbots, agent frameworks, MCP servers and remote services are replaceable collaborators, never competing front ends or authorization authorities.

## Binding requirements
1. Install-and-use first: normal installation must not require the owner to create, paste or manage model API keys. Setup is limited to essential visual choices and just-in-time Android permission grants.
2. Local/free-first: probe Android AICore / ML Kit GenAI at runtime; use only when actually supported. Preserve LiteRT-LM as the portable opt-in local fallback. Never promise Gemini Nano on every handset.
3. One front end: all provider and agent responses return to NOUS chat; do not require Gemini, ChatGPT or another assistant app to open for normal inference.
4. No consumer-app impersonation: no chatbot UI automation, accessibility scraping of consumer app screens, session-cookie reuse, private endpoints or reverse-engineered protocols.
5. Cloud is explicit and bounded: Firebase AI Logic + Gemini Developer API Spark is the preferred official Gemini cloud POC only after developer project setup, production App Check, privacy disclosure, cloud-egress consent, model allowlisting, quota limits and enforceable no-billing/zero-Blaze guardrails.
6. Optional hosted providers: OpenRouter free variants and Cloudflare Workers AI require owner-authorized account/service setup, free-model allowlists, quota/cost caps, credential isolation and diagnostics. Free labels do not authorize spend.
7. Remote local hosts: Ollama, llama.cpp, LM Studio and Open WebUI may be paired as private-LAN resources. Pair explicitly; authenticate and encrypt where possible; never scan arbitrary networks or expose unauthenticated endpoints.
8. Agent interoperability is core: reuse NOUS provider abstractions, MCP client, AppFunctions foundation and app-owned capability catalog. Add A2A or another bridge only for a measured gap; do not duplicate agent runtimes.
9. NOUS alone authorizes actions: models/agents return untrusted proposals. Execution must pass AgentToolRegistry / AgentTaskExecutor, exact capability re-resolution, argument validation, active owner-session checks, risk policy, approvals, idempotency/cancellation and independent result verification. No model self-authorization.
10. Least privilege/privacy: minimize prompt context; sensitive content stays local by default; disclose and obtain consent before cloud egress. No permission sweep, resident agent loop, polling or wake lock. Background work is scheduled, bounded and owner-controlled.
11. No hidden cost or secrets: never embed provider secrets in APK/repository. Free Only is default. Paid APIs require separate explicit owner approval and never serve as silent fallback.
12. Small modular delivery: model weights remain outside APK and downloads are explicit, hashed, cancellable and license-reviewed. Keep Lite free of unnecessary heavy runtimes. Measure APK size, RAM, startup, thermal and battery impact before adding dependencies.
13. Evidence governs claims: test availability, privacy, authorization, fallback, cancellation, quotas and result verification. Delivery requires merge to main, exact-main CI, verified artifact provenance and applicable device acceptance.

## Preferred capability order
1. Supported keyless Gemini Nano / AICore through ML Kit.
2. Existing optional LiteRT-LM local models; FunctionGemma only as a specialized proposal router after held-out evaluation.
3. Firebase AI Logic + Gemini Developer API Spark, gated as above.
4. Owner-enabled OpenRouter free variants / Cloudflare Workers AI with hard quota and credential controls.
5. Owner-paired Ollama / llama.cpp / LM Studio / Open WebUI host.
6. Other official APIs, including OpenAI API, only after separate owner approval and billing consent. ChatGPT subscription is not API entitlement.

This is a preference, not blind failover: sensitivity, availability, capability fit, quota, latency and owner policy decide each route. If no permitted route exists, NOUS explains the limitation.

## External project adoption
Study Knotwork, Mobile Agent, PokeClaw, EdgeCat, PalmClaw, Kiora, Jandal AI, Droy, MagicPhone, Mobilerun and MCP-Phone-Use for patterns and tests. Do not copy code or add dependencies without license, security, maintenance, APK-size and device-performance review. PalmClaw is AGPL-3.0 dual-licensed; Mobilerun is MIT but hosted phone usage can cost money. Other projects have independent license and maturity constraints. Prefer ideas implemented against NOUS-owned interfaces.

## Implementation gates
- G0: inventory all branches and preserve existing work; no duplicate frameworks.
- G1: complete Build380 provider/capability foundation and execution bridge with exact-head tests.
- G2: runtime-probe the owner's handset for AICore; measure LiteRT-LM and download UX.
- G3: Firebase Spark-only POC behind AiProvider, production App Check and no-billing tests; disabled until owner authorizes project/privacy setup.
- G4: complete AppFunctions inbound exposure; evaluate A2A and paired local-host adapters.
- G5: evaluate FunctionGemma and specialist models on held-out tests; not default general chat.
- G6: exact-main CI, security/review gates, artifact checksums/SBOM, install compatibility and device acceptance.

## Enforcement
This decision is binding across all branches and supersedes conflicting integration suggestions. Any exception requires a new explicit owner decision in a numbered record. See [Free AI Backends and Chatbot Interoperability Research](../FREE_AI_BACKENDS_AND_CHATBOT_INTEROP_RESEARCH_2026-12-17.md) and [Universal Intelligence & Android Agent Bridge](../ANDROID_AGENT_BRIDGE_RESEARCH.md).
