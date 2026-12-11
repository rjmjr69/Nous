# Pollinations credential redaction research — December 10, 2026

Pollinations device authorization uses `sk_` secret access tokens and `pk_` public app identifiers. The shared redactor previously covered `sk-` and Google `AIza` formats but missed `sk_`. Pollinations image error handling also displayed provider-controlled body text and response headers without sanitizing them first.

Build326 adds `sk_` redaction, sanitizes error bodies before error-code parsing/display, and sanitizes/length-bounds request-ID and actual-model headers. Tests cover secret echoes in free text, JSON error bodies and headers while preserving `pk_` identifiers and useful error context.

No secret is requested, copied, rotated or written to documentation. Real Quest-only image generation remains a separate device test.

Official sources:
- https://gen.pollinations.ai/docs
- https://gen.pollinations.ai/openapi.json
- https://github.com/pollinations/pollinations/blob/main/BRING_YOUR_OWN_POLLEN.md
- https://github.com/pollinations/pollinations/blob/main/enter.pollinations.ai/POLLEN_FAQ.md
