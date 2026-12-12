# Build367 security and adaptive GUI research — December 12, 2026

## Executive summary

The code review found that NOUS already had HTTPS-only external endpoint validation, disabled automatic redirects, encrypted provider credentials with Tink AES-256-GCM and Android Keystore, encrypted capability grants, owner-bound short-lived single-use approval objects, and a restrictive Android network security configuration. However, URL validation was not connected to DNS resolution at the actual socket-connection boundary. Build367 adds an OkHttp DNS policy and regression coverage to close that gap.

This work is defense in depth, not a claim that any Android app can be made “hack-proof.” Continue using OWASP MASVS/MASTG as a living verification baseline and require real-device testing for the controls that cannot be established by unit tests.

## 1. Findings from current source inspection

### Existing controls observed
- `SecureKeyVault` uses Tink AES-256-GCM with an Android Keystore-backed master keyset and purpose-specific associated data for local encrypted state.
- `NousCapabilityGrantSerializer` encrypts bounded grant state and treats empty/corrupt/unsupported existing grant stores as corruption rather than silently replacing owner policy.
- `AgentApprovalGrantManager` binds short-lived, process-local, single-use grants to exact action, argument digest, target, destination, risk and owner session.
- `network_security_config.xml` denies cleartext by default and scopes cleartext exceptions to loopback names/addresses.
- `OpenAiCompatibleProvider` already disables automatic redirects.
- Manifest review: app backup is disabled, FileProvider is not exported, notification-listener and accessibility services are not exported, and MainActivity is the only component observed as exported. Sensitive manifest declarations include install-package request, location, phone, SMS, camera, microphone, contacts, Bluetooth and local-network permissions; each must remain tied to a documented owner-visible feature and runtime/policy gate.

### Gap found
`NousSecurityHardening.validateCustomEndpointUrl` validates URL syntax and scheme, but `OpenAiCompatibleProvider` previously passed the host directly to OkHttp's default DNS resolver. A hostile or compromised DNS answer could resolve a hostname to private, loopback, link-local, reserved or mixed addresses. HTTPS alone does not stop that class of server-side request forgery / network-boundary escape. A configured HTTP proxy could also perform target resolution outside an application DNS policy.

Build367 adds:
- Per-lookup DNS answer validation in `NousEndpointDnsPolicy`.
- Rejection of mixed answer sets and private/reserved answers for hostnames.
- An explicit owner-configured custom IP-literal exception for private LAN endpoints.
- Loopback-only support for custom/local-device literal endpoints and exact `localhost`.
- IPv4-mapped IPv6 handling.
- No system HTTP proxy on this provider client; redirects remain disabled.
- Regression tests for public/private/mixed/loopback/link-local/shared/documentation/benchmark/multicast/ULA/mapped-address cases.

The code does not claim certificate pinning. HTTPS still relies on normal platform trust and hostname verification. Future proxy support must preserve DNS policy at the actual connection boundary. The private IP literal exception is a conscious trust decision, not a general allowance for hostnames resolving to LAN addresses.

## 2. Security baseline and next audits

Use OWASP MASVS control groups as the release checklist:
- STORAGE: encrypted provider keys, grants, conversations, backups, logs, screenshots, keyboard caches and process memory.
- CRYPTO: Android Keystore key properties, Tink keyset lifecycle, authenticated encryption, purpose separation, migration and corruption recovery.
- AUTH: owner session, guest isolation, permission intersection, exact-action approval, expiry, replay prevention and revocation.
- NETWORK: TLS, hostname verification, DNS answer policy, redirects, proxies, custom endpoints, OAuth callbacks and untrusted MCP servers.
- PLATFORM: exported components, intents, FileProvider, notification/accessibility services, permissions and URI grants.
- CODE: dependency updates, lint, static scans, supply-chain SBOM, release signing and update integrity.
- RESILIENCE: R8, tamper detection and safe behavior on rooted/hooked devices; do not treat obfuscation as a security boundary.
- PRIVACY: data minimization, provenance, redaction, retention and owner controls.

High-priority follow-up audit items:
1. Test credential-store failure semantics: `SecureKeyVault.loadProviderKeys` and `loadLinkedAccountsJson` currently return empty/default values if keyset initialization or decrypt fails. Verify the UI clearly distinguishes “no credentials” from “secure storage unavailable/corrupt” and never overwrites recoverable encrypted/legacy data during that state.
2. Audit backup exclusions and restore transaction rollback with current Android backup/data-extraction behavior; owner lock, grants, keysets, provider credentials and active approvals must not be restored as authority.
3. Reconcile every manifest permission against a live feature, exact runtime request, owner capability, test and distribution policy. Keep SMS/install-package permissions separately justified; do not remove them blindly if supported phone actions depend on them.
4. Add exported-component and deep-link negative tests; OAuth callback state/PKCE, replay, host/scheme/path exactness and intent spoofing require explicit tests.
5. Verify all network stacks—not just OpenAI-compatible providers—apply equivalent DNS, redirect, proxy and TLS rules (MCP, browser, OAuth, image generation, local endpoints).
6. Add runtime tests for log/diagnostic redaction, clipboard, screenshots, notification previews, backup files and memory snapshots.

## 3. Android adaptive GUI research

Official Android guidance emphasizes app-window size, not physical device identity or raw screen size. Compact, medium and expanded window width classes should drive navigation and pane decisions. The current `NousAdaptiveWindowLayoutPolicy` uses 600dp and 840dp navigation thresholds and a 1200dp context-inspector threshold, which align with the common width-class boundaries. Keep the policy pure and testable.

The current Android guidance recommends `currentWindowAdaptiveInfoV2()` (replacing deprecated `currentWindowAdaptiveInfo()`) and the Compose Material 3 Adaptive library components such as `NavigationSuiteScaffold`, `ListDetailPaneScaffold` and `SupportingPaneScaffold`. Android's October 7, 2026 release notes list stable Compose Material 3 Adaptive 1.3.0 and alpha 1.4.0-alpha03.

Do not add the library automatically: NOUS previously rejected the dependency on APK-size grounds. First measure a minimal isolated dependency experiment in Full and Lite, inspect transitive artifacts, and compare against the current custom policy. If added, use it for window-aware navigation/panes while preserving NOUS's simpler Chat/Tasks primary navigation and More overflow. Test resizing, split-screen, landscape, tablets, foldables/posture changes, keyboard open/closed, accessibility font scaling and touch/keyboard/mouse input.

## 4. Device trust and Play Integrity

Play Integrity standard requests are intended for server-verified checks of sensitive server actions. The app prepares a token provider and sends a request-bound integrity token to its backend; the backend decrypts/verifies the verdict and makes the policy decision. A client-only app cannot securely validate the verdict by itself.

Because NOUS is free-first, supports sideloaded debug APKs and local-device operation, do not make Play Integrity a hard dependency for all app functionality. Consider an optional server-side risk signal only for sensitive cloud-side operations where a trusted backend exists. Never use a Play Integrity verdict as a substitute for owner approval, local Android permissions, Keystore key authorization or server authorization.

Android Keystore supports hardware-backed KeyMint and optional StrongBox on some devices. StrongBox offers stronger isolation but is slower and supports fewer algorithms/operations. Treat hardware backing as a capability to query and record; use a safe software/TEE fallback according to threat model, and do not promise StrongBox availability on every handset.

## 5. Research sources

- Android app security and privacy: https://developer.android.com/security
- Android security checklist: https://developer.android.com/privacy-and-security/security-tips
- Android security best practices: https://developer.android.com/privacy-and-security/security-best-practices
- Android Keystore / StrongBox: https://developer.android.com/privacy-and-security/keystore
- Play Integrity overview: https://developer.android.com/google/play/integrity/overview
- Play Integrity standard requests: https://developer.android.com/google/play/integrity/standard
- OWASP MASVS: https://mas.owasp.org/MASVS/
- OWASP MASTG tests: https://mas.owasp.org/MASTG/tests/
- OWASP storage integrity checks: https://mas.owasp.org/MASTG/best-practices/MASTG-BEST-0066/
- OWASP cryptographic key storage: https://mas.owasp.org/MASTG/knowledge/android/MASVS-STORAGE/MASTG-KNOW-0047/
- Android adaptive app guide: https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps
- Android adaptive do's and don'ts: https://developer.android.com/develop/adaptive-apps/guides/adaptive-dos-and-donts
- Compose Material 3 Adaptive releases: https://developer.android.com/jetpack/androidx/releases/compose-material3-adaptive

