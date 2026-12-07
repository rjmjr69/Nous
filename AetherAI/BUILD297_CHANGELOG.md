# Build297 — Pollinations API redirect hardening

**Version:** 1.10.284 / versionCode 297  
**Base:** Build296 welcome workspace dashboard

## Changes
- Disable automatic HTTP and HTTPS redirects for Pollinations device-code and token endpoints.
- Disable redirects for Pollinations secret-key policy inspection.
- Disable redirects for the live official image-model catalog.
- Disable redirects for image generation requests carrying the user's scoped secret key.
- Unexpected 3xx responses now fail through the existing explicit error handling instead of following a redirect.

## Rationale
Current Pollinations documentation distinguishes the public App Key (pk_) used as an OAuth client identifier from the user-authorized secret key (sk_) used for API calls. Mobile clients should keep scoped secret keys out of untrusted redirect destinations. The documented API gateway is https://gen.pollinations.ai; the official documentation describes it as the recommended short base URL and documents OAuth authorization-code + PKCE and device-flow options.

## Safety
- Does not change key scopes, balances, Quest-only eligibility or provider selection.
- Does not follow API redirects while a bearer key is attached.
- Does not authorize paid balance, add account-management scopes, or expose credentials.
- The existing device flow remains in place; authorization-code + PKCE is a separate future integration requiring a registered App Key and exact callback URI.
- Full/Lite CI and real device generation verification remain required.
