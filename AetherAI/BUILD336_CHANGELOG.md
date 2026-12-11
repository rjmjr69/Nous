# Build336 changelog — encrypted journal corruption fail-closed

- Classifies empty persisted journal bytes, ciphertext/decryption failures, malformed decrypted payloads, unsupported schema and oversized encrypted journal data as DataStore `CorruptionException`.
- Retains DataStore's default rethrow corruption behavior; no replacement/empty-snapshot handler is configured.
- Prevents unreadable journal evidence such as `DISPATCH_STARTED` / `OUTCOME_UNKNOWN` from being silently replaced with an empty snapshot that could make an external side effect replayable.
- Adds tampered-ciphertext preservation, malformed payload, unsupported schema and empty stream regression tests.
- Ordinary stream read errors remain ordinary I/O failures.
- No new tool, provider, permission, network behavior, paid use, retry, auto-resume, or external-write capability.
