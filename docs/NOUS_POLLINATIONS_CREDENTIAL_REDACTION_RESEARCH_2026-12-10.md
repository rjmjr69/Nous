# Pollinations credential-safe diagnostics research — December 10, 2026

## Finding
Pollinations device authorization returns an `sk_` secret token, while `pk_` is an application identifier. NOUS must never show or persist the secret token in provider-controlled error details. The existing shared diagnostic redactor covered `sk-` OpenRouter/OpenAI-style keys and Google `AIza` keys, but did not recognize Pollinations' underscore-prefixed `sk_` credential.

Image generation error diagnostics also included up to 480 raw characters from the provider response body and raw request/model response headers. Even if the provider normally returns safe messages, those values are external input and could echo credentials.

## Implemented in Build326
- Redactor now recognizes both `sk-` and `sk_` provider-key prefixes.
- Public `pk_` application identifiers remain visible because they are not bearer secrets.
- Pollinations image error bodies are sanitized before error-code parsing and display.
- Request ID and actual-model headers are sanitized and length-bounded before being included.
- Tests cover `sk_` redaction in free text, provider error JSON, request-ID and model headers while preserving useful HTTP/error context and `pk_`.

## Security boundaries
- No secret key is copied to diagnostics, chat error messages or docs.
- No key is rotated, transmitted to a new destination or modified.
- Sanitization is defense in depth; secrets must still never be intentionally placed in provider errors or logs.

## Official Pollinations references
- API documentation: https://gen.pollinations.ai/docs
- OpenAPI schema: https://gen.pollinations.ai/openapi.json
- BYOP guide: https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md
- Pollen FAQ: https://github.com/pollinations/pollinations/blob/main/enter.pollinations.ai/POLLEN_FAQ.md

## Validation
Build326 exact-head CI is pending. The tests are regression coverage; physical-device real image generation remains a separate acceptance gate.
