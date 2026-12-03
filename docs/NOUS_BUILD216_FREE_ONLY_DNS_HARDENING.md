# NOUS Build216 — Free Only and source-preview security hardening

Date: 2026-12-03  
Branch: `feature/build216-free-only-security-hardening`  
Target: NOUS 1.10.170 / versionCode 216

## Why this build exists

The completed CodeRabbit review of PR #5 was a changed-file review, not a whole-application audit. It selected 11 changed files, all workflow, patcher and documentation files; the Android source is extracted from a versioned ZIP during CI. PR #4 contained documentation only and CodeRabbit's final review attempt failed because that PR had already been closed.

The independent source review therefore inspected the extracted Kotlin application and prioritized security-sensitive paths. It is a targeted first-pass audit, not a claim that every line has received manual review.

## Live validation note — 2026-12-03

- Build216's first workflow attempt (#532) applied the Kotlin changes but the second-pass validator found that the billing-classifier insertion was duplicated. The patcher now normalizes duplicates and is intended to be idempotent.
- The original Build216 CI run [#569](https://github.com/rjmjr69/Nous/actions/runs/47090811002) passed 213 unit tests, CodeQL and advisory Android Lint. Follow-up [run #578](https://github.com/rjmjr69/Nous/actions/runs/47175232737) includes explicit IANA IPv6 exclusions and IPv6-literal normalization. It passed Build214/215/216 source validation, APK compilation, 216 unit tests, CodeQL, advisory Android Lint and artifact upload.
- Run #535 passed both patch validators but exposed two compile errors: the older Build215 patch chain left the Canvas helper unqualified, and OkHttp's Kotlin `Dns` interface does not support SAM construction. Both are corrected in the current branch; the DNS resolver now uses an explicit object implementation and a shared 20-second HTTP deadline across redirect hops. The Build215 patcher now normalizes both Canvas patch passes and adds a public Maven Central mirror fallback. Build214 remains the latest verified APK; no artifacts from failed runs #532/#535 are eligible for installation.

## Build216 changes

1. **Free Only fails closed for account-billed API providers.** A model name or static preset flag cannot prove the billing tier of the API account/key. Gemini, Mistral, Groq, Cerebras and Pollinations are classified UNKNOWN until account-level free-tier verification exists. UNKNOWN is not eligible in Free Only. OpenRouter remains eligible only when its live model catalog is fresh and explicitly reports zero pricing; local on-device models remain free. The secondary Gemini fallback must use the same classifier as the primary route.
2. **Research source previews pin DNS results.** The app resolves and validates all A/AAAA answers once for each URL hop, rejects mixed or non-public results, and configures the request-scoped OkHttp client to connect only to those validated addresses. Redirects remain manual and each redirect destination is independently resolved and pinned. The URL hostname remains in the request so normal Host, TLS SNI and certificate verification continue to apply. The request also has a shared 20-second HTTP deadline across all redirect hops and does not delegate target resolution to an HTTP proxy.

## Research basis

- Mistral's current billing documentation states that Free mode includes Vibe/Studio allowances but not API usage; API usage requires pay-as-you-go. The API pricing catalog lists prices for normal chat models.
- Groq distinguishes its Free tier from its pay-as-you-go Developer tier; Developer tier requires a valid payment method.
- Cerebras' Developer API tier is pay-per-token; the promotional $5 credit requires a valid payment method and is not an automatic paid enrollment.
- Pollinations' API uses account/key balances and per-model pricing; requests can draw from Quest or paid balances. A static alias is not proof that a request is zero-priced.
- OWASP's SSRF guidance warns that validating DNS and then allowing a second lookup during connection leaves a DNS-rebinding/TOCTOU gap. The validated address must be the address actually used for the connection, and every redirect must be revalidated.

## Primary references

- Mistral billing and API allowance: https://docs.mistral.ai/admin/billing-usage
- Mistral API model pricing: https://docs.mistral.ai/inference/pricing?currency=usd
- Groq Free vs Developer tier billing: https://console.groq.com/docs/billing-faqs
- Cerebras Developer pricing and promotional-credit conditions: https://www.cerebras.ai/pricing
- Pollinations API authentication, balances and model pricing: https://gen.pollinations.ai/
- OWASP SSRF Prevention Cheat Sheet: https://cheatsheetseries.owasp.org/cheatsheets/Server_Side_Request_Forgery_Prevention_Cheat_Sheet.html

## Additional findings retained for follow-up

- Notification reply handles are stored in an unbounded map and are not removed when notifications disappear. Add removal cleanup, expiry, bounded storage and owner-session checks at the final send boundary.
- Scheduled heartbeat can read notification previews while the owner session is locked. Background processing should skip private notification context unless explicitly authorized.
- The app PIN currently acts primarily as a UI/session gate; conversations and memory are not yet encrypted at rest with a Keystore-backed key. Move owner-data loading behind the gate and evaluate authenticated encryption.
- Google Play restricts SMS permissions to default SMS/Assistant handlers or approved exceptions. Verify the complete RoleManager assistant/permission flow before Play Store distribution.
- OpenRouter's streaming tool-call parser should reject an over-limit or malformed call batch as a whole rather than silently truncating/merging excess calls.
- MainActivity remains a large monolith; continue incremental modularization after security correctness.

## Validation requirements

- Build216 patcher syntax and deterministic/idempotent generated-source validation.
- Unit tests prove account-billed provider tiers are UNKNOWN and cannot pass Free Only.
- Unit tests prove the request-scoped DNS resolver returns only the validated address set and rejects a different hostname.
- Full Gradle unit-test suite, APK assembly, CodeQL against the extracted post-patch Kotlin/Android source, and advisory Android Lint.
- The IPv6 follow-up is verified: 216 tests passed, CodeQL and advisory Android Lint passed, and the uploaded APK SHA-256 was verified as `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.

## Final Build216 result — 2026-12-03

- [CI run #569](https://github.com/rjmjr69/Nous/actions/runs/47090811002) completed successfully.
- 213 unit tests passed; CodeQL analysis and advisory Android Lint completed successfully.
- Debug APK: 46,028,786 bytes (43.90 MiB); SHA-256: `0db1f0ce82823ebf143327bde2065ab3efa1e8c4fbd1a2199ddc79ead5dd21df`.
- This is an installable debug APK, not a release-signed build. The lint task completed, but findings remain advisory until the baseline is reviewed.

## IANA references
- [IANA IPv6 Special-Purpose Address Space](https://www.iana.org/assignments/iana-ipv6-special-registry) — current special-purpose assignments and reachability attributes.
- [IANA IPv6 Global Unicast Address Space](https://www.iana.org/assignments/ipv6-unicast-address-assignments) — 2000::/3 allocation context.

### Verified Build216 run #578 artifact
- APK size: 46,028,786 bytes (43.90 MiB); debug build, not release-signed.
- SHA-256: `9a3da1159e2485d711e6a264801aa9ef1a35cfadce99d2422fa8c2c8e6f1263d`.
