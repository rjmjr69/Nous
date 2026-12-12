# Build367 — custom endpoint DNS rebinding and SSRF hardening

**Branch:** `security/build367-custom-endpoint-dns-pinning`  
**Base:** current main after Build366 documentation checkpoint  
**Scope:** provider connection DNS policy and regression tests. No new permission, provider, recurring service or app version change.

## Threat and correction

HTTPS scheme validation and redirect disabling do not prevent a custom hostname from resolving to a private, loopback, link-local, reserved or mixed set of addresses. A hostname could also change answers between validation and connection.

- Added `NousEndpointDnsPolicy` to validate every resolved address list at the OkHttp DNS boundary.
- The exact validated address list is returned to OkHttp for that connection attempt.
- Any mixed public/private or special-use answer set is rejected as a whole.
- Private IPv4/ULA addresses are allowed only when the owner explicitly configures a custom endpoint as an IP literal; hostnames resolving to private addresses remain blocked.
- Loopback is limited to explicit custom/local-device IP literals and the exact `localhost` name; localhost must resolve exclusively to loopback.
- IPv4-mapped IPv6 receives the same checks as IPv4.
- Automatic redirects remain disabled. System HTTP proxies are disabled for this provider client so proxy-side DNS cannot bypass the validation boundary.
- TLS trust and hostname verification remain enforced by OkHttp/system trust anchors.

## Regression coverage

Tests cover public IPv4/global IPv6, private hostname answers, mixed DNS answers, explicit private custom IP literals, provider restrictions, loopback/localhost, link-local/shared/documentation/benchmark/multicast ranges, IPv6 ULA/documentation/non-global ranges, IPv4-mapped loopback and empty DNS answers.

## Acceptance gates

- Exact-head Full/Lite unit tests and Android Lint.
- Full/Lite APK assembly and size budget; Lite remains <= 29,360,128 bytes.
- Confirm all built-in provider hosts resolve successfully under the policy.
- Verify custom HTTPS public endpoints and explicit private IP-literal LAN endpoints.
- Verify loopback local inference endpoint.
- Verify redirects remain rejected and no proxy path bypasses DNS policy.
- Device acceptance remains required for local LAN endpoint behavior.

## Security caveats

This is defense in depth, not a claim of being hack-proof. Explicitly configuring a private custom IP literal is an owner trust decision. The change does not add certificate pinning, and it does not make a compromised device or trusted root CA harmless. Any future proxy support must preserve target DNS validation at the actual connection boundary.

- Expanded IPv6 special-use filtering (IETF assignments, 6to4, ORCHID, benchmarking and current documentation ranges); IP literal parsing accepts ASCII digits only.
- Exact localhost hostname is permitted only when every returned address is loopback; mixed localhost answers fail closed.
