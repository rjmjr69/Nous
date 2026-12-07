# Build301 — OpenRouter credential redirect hardening

**Version:** 1.10.288  
**Version code:** 301  
**Base:** Build300 OpenRouter privacy disclosure

## Security changes

- Disable HTTP redirects and HTTPS-to-HTTP redirects for the authenticated OpenRouter model catalog client.
- Apply the same fail-closed redirect policy to the authenticated per-model provider endpoint catalog client.
- Preserve existing connection, read and call timeouts.
- Unexpected 3xx responses remain unsuccessful and are handled by existing request error paths; bearer credentials are not forwarded to a redirect destination.
- The OpenRouter key metadata/quota client and chat-completion client already disable redirects; this closes the remaining two catalog-client gaps found in the source audit.

## Regression tests

- Assert the model catalog client's OkHttp configuration has both redirect flags disabled.
- Assert the endpoint catalog client's OkHttp configuration has both redirect flags disabled.

## Safety / compatibility

- No API key scope, routing eligibility, pricing policy, Free Only behavior, fallback ordering or privacy setting changes.
- No new Android permission, background task, external write or paid API use.
- Existing catalog endpoints and timeout budgets remain unchanged.

## Validation required

- Exact-head Full/Lite unit tests.
- Full/Lite Android Lint.
- Full/Lite debug APK assembly and metadata verification.
- Source archive and diagnostics artifacts.
- Review the full Build300→Build301 stacked diff.
- Physical-device network behavior remains a separate acceptance gate.
