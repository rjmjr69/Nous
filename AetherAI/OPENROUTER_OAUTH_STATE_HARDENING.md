# OpenRouter OAuth state validation hardening

- Reject callbacks when the stored expected state is blank or the returned state is missing.
- Treat OAuth state as an opaque value: do not trim or normalize it before comparison.
- Compare exact UTF-8 state bytes with `MessageDigest.isEqual`.
- Add tests for blank expected state and exact opaque matching.
- Keep the existing PKCE verifier and challenge flow unchanged.
