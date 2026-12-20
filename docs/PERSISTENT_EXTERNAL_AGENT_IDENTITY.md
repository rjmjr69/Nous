# Persistent external-agent identity and session continuity

**Decision:** [ADR-0001](decisions/0001-persistent-external-agent-identity.md)  
**Implementation branch:** `feature/persistent-external-agent-sessions`  
**Status:** secure persistence/policy foundation implemented; provider adapters and UI remain pending.

## Two identities, two trust boundaries

### Human owner identity

- NOUS uses `OwnerAccessController` as the authority for the local owner session.
- The new session registry creates a random, installation-local owner profile namespace only while that owner session is active.
- The namespace survives owner lock/unlock on the same installation and isolates records. It is not a password, bearer credential, proof of personhood, advertising identifier, or cross-device identity.
- Locked and guest sessions cannot enumerate, read, write, or resume owner agent sessions.

### External agent account identity

- A provider adapter must authenticate through the provider's supported mechanism.
- Prefer OIDC: validate issuer, audience, signature, nonce/state and expiry; use the issuer + subject pair as the stable account identity. Where OIDC is unavailable, use the provider's official authenticated “current user” endpoint.
- Email address and display name are presentation only; they are not stable account keys.
- The store persists a SHA-256 digest of issuer + subject, not the raw subject. Display labels are bounded metadata.
- An external agent is not identified by NOUS inventing a fingerprint. It is identified by a provider-issued account identity and a provider-validated conversation reference.

## Browser return recognition

Android WebView maintains its own cookie store. `AgentWebViewSessionHints` can test whether any cookies exist for a clean HTTPS origin and flush the WebView cookie store after a successful sign-in. It returns only a Boolean; it never returns or logs cookie values.

Cookie presence means only “there may be a prior web session.” It does not prove:
- which account is signed in;
- that the cookie is still valid;
- that the session has the required permissions;
- that the remote agent conversation still exists.

NOUS must navigate to the provider and validate identity/session with the provider before offering authenticated continuation. Custom Tabs use the external browser's cookie store; NOUS cannot inspect that store through Android WebView's CookieManager. Use an OAuth/deep-link callback or provider API to confirm identity instead.

## Persisted session record

`ExternalAgentSessionStore` stores bounded, purpose-separated AEAD-encrypted records:
- local session ID and installation-local owner profile ID;
- provider ID and issuer;
- one-way account-key hash and display label;
- authentication method and HTTPS origin;
- optional provider-documented non-secret conversation locator;
- linked NOUS task ID and timestamps;
- expiry, last identity-verification time and lifecycle state.

The registry does **not** store:
- cookies or WebStorage contents;
- passwords, OAuth codes, PKCE verifier/state;
- access/refresh tokens or API keys;
- owner approval grants, capability grants or tool arguments.

The optional remote conversation locator is restricted to an opaque identifier character set; URL-shaped or credential-bearing links are rejected. Providers whose resume URLs are bearer capabilities must not pass them into this store. They must use an opaque non-authorizing identifier or require a fresh provider navigation.

## Safe return/resume sequence

1. User opens NOUS; owner unlock is checked by `OwnerAccessController`.
2. NOUS loads only the owner's encrypted session metadata.
3. If WebView cookies exist, show a return-to-provider hint, not an authenticated state.
4. Provider adapter validates the current account using OIDC or its official identity endpoint.
5. NOUS compares the fresh issuer/subject digest to the stored account key.
6. Provider adapter validates the remote conversation locator and current session expiry/revocation.
7. If all checks pass, NOUS may reopen the conversation. Otherwise require reauthentication or start a new session.
8. If a linked task was interrupted, show its checkpoint for owner review. Never restore old approval grants or automatically replay tool calls.

## Current implementation

- `ExternalAgentSessionStore.kt`: encrypted owner-scoped registry, account subject hashing, bounded record validation, fail-closed reads, expiry, revocation and interruption states.
- `AgentWebViewSessionHints.kt`: HTTPS-only WebView cookie-presence hint and cookie flush; raw cookies remain private to CookieManager.
- `ExternalAgentResumePolicy`: owner, account identity, expiry and remote-validation gates; interrupted sessions require owner review.
- Read/modify/write operations use a process-wide lock across store instances, preventing concurrent saves from losing session records.
- Revocation is terminal. Expired records (including revoked tombstones) are purged so the bounded registry cannot fill permanently.
- Persisted issuer values are revalidated with the same strict HTTPS parser used for fresh provider identities.
- Tests: `ExternalAgentSessionStoreTest.kt`.

## Remaining integration work

1. Add provider adapters for agents that actually expose supported identity and conversation-resume APIs. Research and document each provider's API, authentication model, scope, retention and rate limits before enabling it.
2. Add an Agent Connections UI that shows provider/account, last verification, session status and explicit Disconnect / Reauthenticate / Resume actions.
3. Wire the session registry to `AgentJobStore` and task checkpoints using local task IDs only; do not let a remote conversation restore a NOUS approval grant.
4. Add process-death and owner-lock tests around resume, plus WebView/Custom Tabs physical-device tests.
5. Record providers without a resumable API as “sign-in remembered; conversation resume unsupported,” rather than promising seamless continuation.

## Security and privacy requirements

- No browser/device fingerprinting for identity.
- No hidden cross-site tracking or cookie copying.
- No automatic paid agent usage; preserve NOUS Free Only and explicit owner approval.
- Use provider-minimal scopes and HTTPS; never expose tokens in logs, diagnostics, screenshots or task summaries.
- Disconnect must revoke with the provider where supported, clear local session metadata, and clear only NOUS-controlled WebView data for that provider origin after explicit owner confirmation. It must not clear the user's entire external browser profile.
- Session restoration is not action authorization. Owner approval remains scoped to the exact current task/tool/arguments and is reissued when required.


## Architecture alignment update — 2026-12-20

This document describes a provisional session metadata foundation, not a complete identity or external-agent integration. Do not wire it into production until reconciled with [Jarvis runtime framework research (2026-12-20)](RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md).

- Local owner unlock remains governed by OwnerAccessController. The installation-local namespace is a partition key, not a cross-device identity.
- Provider identity should use native OAuth/OIDC through AppAuth-Android, Custom Tabs and PKCE when the provider supports it. Persist OAuth state only in SecureKeyVault. Do not use WebView cookies as authentication; cookie presence is at most a non-authoritative UI hint.
- Use MCP for tools/context and A2A for remote-agent tasks where supported. A2A contextId/taskId are locators, not credentials.
- Keep approvals and action checkpoints in NOUS-owned task stores. A resumed provider conversation cannot restore approvals or replay side effects.
- Prefer existing native libraries/standards to a custom provider-neutral browser-session system. Remove or demote the WebView cookie helper after a compatibility review if no justified UX use remains.



## 2026-12-20 research update — frameworks, existing auth and free-first safeguards

See docs/RESEARCH_JARVIS_RUNTIME_FRAMEWORKS_2026-12-20.md. ADK Kotlin 2.2.0 and Koog 1.4.0 are being compared in isolated Draft PRs #247 and #248. Kiora is a useful Android-first architecture reference but has no stable release; LangGraph4j is JVM-only; Spring AI Agent is experimental/server-centric. No production framework is selected.

NOUS already has SecureKeyVault (Tink AES-256-GCM / Android Keystore), encrypted LinkedProviderAccount storage, ProviderAccountLinker PKCE, AgentJobStore, AgentTaskCheckpointStore and MCP Kotlin client 0.16.0. Do not create a second credential vault or task-recovery authority. PR #246's new session registry is provisional pending reconciliation with those stores.

OpenRouter identity/security work is tracked in issue #249: preserve returned user_id as a privacy-preserving account identity hash, correct the misleading Google badge, use exact constant-time OAuth-state comparison, verify callback URI support, preserve Free Only/BYOK/zero-price safeguards and confirm free-router quota accounting. AppAuth is for standard OIDC providers, not a blind replacement for OpenRouter's provider-specific PKCE key-minting flow.

NOUS remains Jarvis. A framework is only a replaceable workflow engine; NOUS retains owner authority, provider routing, Android permissions, allowlisted tools, task-scoped approvals, encrypted persistence, verification and no-replay recovery. Free Only remains mandatory; no paid fallback or automatic credit purchase.
