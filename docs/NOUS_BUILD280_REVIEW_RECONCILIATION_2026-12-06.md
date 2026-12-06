# Build280 source-migration review reconciliation — December 6, 2026

## Verified implementation fixes

- Release signing validation is deferred to signed packaging tasks. Full/Release unit tests and lint do not require a keystore. `setup_and_build.sh` runs tests and debug assembly by default and adds release assembly only when all required signing values are present.
- AES-GCM backup export size checks reserve the 16-byte authentication tag inside the Base64 ciphertext cap.
- Launch discovery recognizes v4 and legacy backup formats and reads local, linked SAF and Downloads candidates through a bounded streaming reader.
- Disabled auto-mirror callers were removed so an empty passphrase cannot trigger eager full-history serialization.
- Restore rollback now journals each imported conversation ID before writing it and deletes only those IDs. Concurrent owner-created conversations are not inferred from a before/after list difference.
- Android network security denies cleartext by default and allows it only for exact localhost/loopback hosts. External HTTP remains blocked.
- Source verification rejects root-level NOUS ZIP inputs and legacy ZIP/patcher workflow references.
- Android Studio compatibility guidance updated for API 37 / AGP 9.1.1.
- Windows and Unix Gradle bootstrap scripts read the pinned distribution and verify the official SHA-256 before extraction. The 9.3.1 binary distribution checksum is pinned in gradle-wrapper.properties.
- Attachment previews default to empty; Penpot token enumeration stops at its cap; OpenRouter reasoning accumulation is incremental and stops on incomplete data; removed the unused connector approval helper.

## Validation

- Run #1411 passed on source head `a7329afd0fd1059e71beff62f1ed60a508b2cb03`: Full/Lite unit tests, Android Lint, debug APK assembly, source archive and diagnostics succeeded.
- Wrapper bootstrap/checksum follow-up current source head `ecf323bb8b48301c12b2ac738371cbb6ca2a1339` was queued in run #1418. The additional attachment/privacy, Penpot token-cap and OpenRouter reasoning-size fixes are being validated in latest exact-head run #1420.

## Remaining CodeRabbit findings to reconcile

These are test-quality or performance findings, not automatically accepted as defects. Verify the production behavior and improve the tests where the concern is valid:

1. Independent AES-GCM AAD fixture for backup v4.
2. KDF out-of-range test should assert the range-specific error rather than any decryption failure.
3. Backup restore report tests should call the restore function and verify imported/duplicate/malformed/failed counts.
4. Authorization-envelope tests should assert concrete target/destination fields and isolate provenance-only policy behavior.
5. Trusted-intent drift tests should use a valid free tool plan and include a matching-intent control.
6. Tool schema tests should use an active owner ID and distinguish registered handlers from missing handlers.
7. **Fixed:** Penpot token inventory now iterates only the prefix that fits the 30-token output budget; regression test asserts the bound.
8. **Fixed:** OpenRouter reasoning-detail accumulation tracks encoded size incrementally, keeps the exact final serialized-size check, and stops processing once incomplete; regression tests cover aggregation and oversized deltas.
9. MCP OAuth tests should isolate HTTP redirect rejection from authorization-endpoint query rejection.
10. Penpot hierarchy negative fixtures should start from valid payloads and mutate only the tested property.
11. Free-only route tests should provide credentials for paid routes and enable the BYOK-disabled confirmation when testing endpoint allowlist rejection.
12. **Fixed:** attachment preview data now defaults to empty; explicit thumbnail values remain supported and a privacy regression test covers the default.
13. **Fixed:** removed the unused conflicting connector approval helper; the active UI uses the single reviewed approved-connector execution path.
14. Skill-pack HTTPS tests should call the production connector validation path with HTTP and HTTPS controls.
15. Provider-account serialization tests should round-trip distinct nonblank access and refresh tokens.

## Merge gate

PR #7 remains draft. Do not merge until run #1418 passes, remaining review findings are reconciled or explicitly dispositioned, the complete diff is reviewed, and the owner approves. No release signing or merge was performed.

## References

- [Gradle official release checksums](https://gradle.org/release-checksums/)
- [Gradle wrapper distribution integrity guidance](https://docs.gradle.org/current/userguide/securing_build_tool.html)
- [Android network security configuration](https://developer.android.com/privacy-and-security/security-config)
