# ADR-0001: Persistent external-agent identity and session continuity

**Status:** Accepted for implementation in the owner-controlled NOUS agent architecture  
**Date:** 2026-12-20  
**Author:** NOUS project engineering assistant

## Context

NOUS needs to recognize both (1) its authorized human owner when the app is reopened and (2) the same external AI-agent account/conversation when a delegated task is revisited. A browser cookie, device fingerprint, email address, or display name alone is not proof of identity. A returning website session may be a convenience, but the provider must revalidate the account and remote conversation before NOUS treats it as authenticated.

Existing foundations include `OwnerAccessController`, encrypted `SecureKeyVault` local-data encryption, provider-linked accounts, encrypted agent task/job stores, and process-death recovery. The missing piece is a provider-neutral registry for external agent account identity and remote conversation locators.

## Decision

1. Use the current NOUS owner session as the local authorization gate. Persist a random local owner-profile namespace across unlocks on the same installation; it is a partition key, not a credential or a cross-device identity.
2. Obtain external account identity only from a provider-specific verified OIDC identity response or official provider identity API. Derive a stable SHA-256 account key from issuer plus subject; do not persist the raw subject.
3. Store bounded external-agent session metadata using purpose-separated `SecureKeyVault` AEAD encryption. Store only a provider-documented, non-secret remote conversation identifier. Never store cookies, passwords, OAuth authorization codes, PKCE verifiers, or bearer/refresh tokens in the session registry.
4. For embedded Android WebView sessions, cookie presence may offer a “return to site” prompt only. Raw cookies are never exposed, persisted by this helper, or logged. Cookies do not establish account identity. Custom Tabs use the external browser's cookie jar and cannot be inspected by this WebView helper.
5. Before resuming, require: active NOUS owner session, fresh matching provider identity, unexpired local session record, and successful remote-session validation. A mismatch or expiry requires reauthentication.
6. Restoring an agent conversation never restores approval grants and never replays unfinished tool actions. Interrupted tasks require owner review and a fresh plan.
7. Keep providers independent. Each provider adapter must document identity endpoint/issuer, account-subject semantics, scopes, session validation, revocation and whether its conversation locator is non-secret.

## Consequences

- Returning users can be offered continuity without relying on fingerprinting or treating cookies as authentication.
- Session metadata is encrypted at rest, owner-scoped, bounded and fail-closed on corrupt ciphertext.
- Existing provider sign-in remains provider-specific; not every website offers OIDC, a public identity API, or resumable conversation APIs. Unsupported sites must fall back to interactive sign-in and cannot claim seamless resumption.
- This first implementation provides the secure persistence and policy foundation. A provider adapter and user-facing Agent Connections / Resume UI are separate integration steps.
- The local owner-profile namespace is installation-specific. Cross-device recognition requires an explicit external identity provider or NOUS account service; it must not be inferred from device fingerprints.

## Validation

- `AetherAI/app/src/test/java/com/aetherai/app/agent/ExternalAgentSessionStoreTest.kt`
- Android Full/Lite CI and docs/continuity gates on the exact feature-branch head.
- Physical-device checks remain required for WebView cookie persistence and actual provider login/session renewal.


## Reassessment — 2026-12-20

This ADR's encrypted metadata-store ideas remain provisional, but its WebView cookie-hint implementation is not the preferred identity path. The broader Jarvis framework research now directs NOUS to reuse AppAuth-Android / OAuth-OIDC / PKCE for provider identity and A2A/MCP SDKs for agent/tool interoperability. Cookie presence must never be authentication. The ADR does not authorize a bespoke identity framework or production wiring; reconcile the candidate PR with [Jarvis runtime framework research](../RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md) and validate the ADK Kotlin 2.2.0 candidate separately.


## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

See docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. ADK Kotlin 2.2.0 and Koog 1.4.0 are being compared in isolated Draft PRs #247 and #248. Kiora is a useful Android-first architecture reference but has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected.

NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not create a second credential vault or task-recovery authority. PR #246's new session registry is provisional pending reconciliation with those stores.

OpenRouter identity/security work is tracked in issue #249: preserve returned user_id as a privacy-preserving account identity hash, correct the misleading Google badge, use exact constant-time OAuth-state comparison, verify callback URI support, preserve Free Only/BYOK/zero-price safeguards and confirm free-router quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. Free Only remains mandatory; no paid fallback or automatic credit purchase.
