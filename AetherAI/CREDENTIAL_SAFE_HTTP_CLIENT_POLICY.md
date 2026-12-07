# Credential-safe HTTP redirect policy

## Finding
The mainline code had redirect protections spread across Pollinations auth, key-policy and image-generation clients, but the image-model catalog client did not consistently disable redirects. The older Build297 branch also added redirect-disable calls to ImageGeneratorService and then called `followRedirects(true)` later in the same builder chain, which re-enabled redirects and defeated the intended policy.

## Change
Introduce `CredentialSafeHttpClient.build { ... }`. It applies caller timeout configuration first, then unconditionally applies:
- `followRedirects(false)`
- `followSslRedirects(false)`

Refactor:
- Pollinations device-code/token client.
- Pollinations secret-key policy inspection client.
- Pollinations live image-model catalog client.
- Image generation client (which carries Pollinations secret keys).

## Tests
- Default clients reject HTTP and HTTPS redirects.
- Even if a caller tries to enable redirects inside the builder configuration, the final client remains fail-closed.
- Timeout configuration remains intact.

## Security impact
Credential-bearing requests cannot automatically forward authorization headers to redirected destinations. Unexpected 3xx responses flow through existing error handling and fail closed. No credentials, scopes, billing settings, model selection or paid balance behavior change.

## Related
Older PR #29 is not a safe merge candidate: its ImageGeneratorService builder ends with `followRedirects(true)`, overriding the earlier false setting. This new main-based branch centralizes the policy and removes that footgun.
