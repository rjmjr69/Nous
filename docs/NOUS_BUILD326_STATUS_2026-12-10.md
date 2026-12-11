# Build326 status — December 10, 2026

- PR #79: https://github.com/rjmjr69/Nous/pull/79
- Branch: `security/build326-pollinations-secret-redaction`
- Base: Build320 PR #72
- Version: 1.10.313 / code326
- Change: shared redactor now recognizes Pollinations `sk_` tokens as well as `sk-`; Pollinations image HTTP error bodies and request-ID/model headers are sanitized and length-bounded. Public `pk_` identifiers remain visible.
- Validation: PR CI #2264 in progress. No Pollinations secret was requested or exposed.
- Device gate: real Quest-only image generation remains unverified.
- Draft only; no merge, signing or distribution.
