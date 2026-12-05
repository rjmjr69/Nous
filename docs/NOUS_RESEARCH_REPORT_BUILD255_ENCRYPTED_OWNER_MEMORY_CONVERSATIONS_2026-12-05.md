# NOUS Research Report — Build255 Encrypted Owner Memory and Conversations

**Date:** 2026-12-05  
**Branch:** `feature/build255-encrypted-owner-memory-conversations`  
**Version target:** 1.10.209 (versionCode 255)  
**Base:** Build253 integrated source archive; Build254 Scorecard branch retained in history  
**Status:** Patch application passed, but run #873 failed the source validator because a stale write reverted the portable-memory backup additions. The stale write was removed; run #878 is pending. Gradle/unit tests, CodeQL, lint and APK stages are not yet verified.

## 1. Why this work exists

The Build253 patched source archive was downloaded and inspected directly. The existing security checklist's owner-memory/conversation protection requirement was not satisfied by the previously completed Research Workspace and agent-job encryption work:

- `NousMemoryStore.kt` stored persistent memory facts as JSON in the `nous_persistent_memory` SharedPreferences file.
- `ConversationStore.kt` stored the conversation index and per-conversation message JSON as plaintext files.
- `MainActivity` initially loaded memory facts during Compose state initialization, before the owner lock state had been unlocked.
- The owner-data gate was initially permissive until Compose enabled enforcement, while startup conversation reads occurred before that point.

This was a source-confirmed gap, not an inferred issue from documentation.

## 2. Existing primitives reused

No new cryptographic library or paid service was added. Build255 reuses the already-integrated `SecureKeyVault.encryptLocalData/decryptLocalData` helper, which uses the app's existing Android Keystore/Tink AEAD foundation and purpose-specific associated data.

This avoids duplicating the encryption implementation already used by the Research Workspace and durable task checkpoint store.

## 3. Build255 implementation

### Persistent memory

- Store facts under `facts_encrypted_v1` using purpose `nous_memory_v1`.
- Keep the non-sensitive memory-enabled boolean separate.
- Migrate legacy `facts_json` only after schema validation, encryption, cipher round-trip and persisted read-back verification.
- Remove legacy plaintext only after the encrypted copy is verified.
- If ciphertext is unreadable, malformed or unauthenticated, raise a typed read error and preserve the original stored value; do not fall back to an empty list and overwrite it.
- Load memory into app state only after owner unlock; clear in-memory facts on lock or guest mode.
- Attach persistent memory to model context only when owner-unlocked, memory-enabled and not in guest mode.
- Surface memory-storage failures in settings instead of silently claiming a successful save.

### Conversation history

- Encrypt the conversation index using `conversation_index_v1`.
- Encrypt each conversation file using a unique purpose, `conversation_file_<UUID>`, so ciphertext cannot be swapped between conversation IDs without AEAD authentication failure.
- Migrate legacy plaintext index and message files only after JSON validation, encryption round-trip and persisted read-back verification.
- Preserve old file bytes if migration verification fails.
- Add bounded index/file sizes and record counts.
- Fail closed on corrupt ciphertext; expose a read error and refuse overwrites.
- Make backup serialization fail closed if any conversation cannot be authenticated and read.
- Preserve the existing passphrase-encrypted System Backup path: conversation plaintext is serialized only inside the outer user-passphrase AES-GCM envelope and re-encrypted under the destination device Keystore key on restore.

### Owner access boundary

- Make `OwnerDataAccessGate` deny by default.
- Enable the gate and set its startup owner state before creating/reading the conversation store.
- Defer startup restore-journal recovery and legacy history migration until the owner unlocks.
- Do not load initial conversation messages while the gate is closed.
- Guest mode cannot list, read, rename, delete or save owner conversation history.
- Legacy `chat_history` is removed only after encrypted save and read-back verification.

### Android backup behavior

Conversation files are device-bound Keystore ciphertext. They are excluded from Android Auto Backup rather than copying ciphertext to another device without its device-bound key. The explicit passphrase-encrypted NOUS System Backup remains the portable path.

Persistent memory is now exported as plaintext only inside the outer passphrase-encrypted backup envelope. The device-bound `facts_encrypted_v1` value is not copied into portable backup preferences. Restore writes the facts through the destination device's Keystore encryption path. Compatibility code migrates older backups containing legacy `facts_json` and ignores intermediate device-bound ciphertext.

## 4. Regression coverage added

- Conversation data and index are not stored as readable plaintext.
- Legacy conversation files migrate and remain readable.
- Corrupt conversation ciphertext is preserved and backup serialization fails closed.
- Guest/locked access cannot read or mutate owner history.
- Legacy memory migrates to encrypted preferences and plaintext is removed only after verification.
- Corrupt encrypted memory cannot be overwritten.
- Portable backup memory restore replaces facts and re-encrypts locally.
- Owner-data gate starts denied until owner unlock.
- Existing restore-transaction tests use an injected test cipher rather than depending on a real Keystore in JVM tests.

## 5. Important limitations and follow-up

- The legacy `chat_history` key in `aether_settings` remains until the first successful owner unlock and verified migration. New conversation files are excluded from Android Auto Backup; the old key is removed after migration. This is an upgrade-path caveat for installations that still contain that legacy value.
- Provider credentials and linked-account data are still loaded by the current startup path before the owner gate is shown, although their stored form remains encrypted. A separate follow-up should audit and defer credential decryption/state hydration until owner unlock. Build255 does not claim that all owner data is now withheld from process memory before authentication.
- Android Auto Backup excludes device-bound conversation ciphertext; the user must use the explicit passphrase-protected System Backup for portable conversation history and memory.
- Physical device acceptance remains required for Keystore behavior, upgrade migration, lock/guest transitions, and backup restore.
- No paid provider calls, paid AI service, new runtime dependency, GUI redesign, merge to main or production signing was performed.

## 6. Free-use and security posture

- Reuses Android Keystore/Tink already in the project.
- No paid service or new external dependency.
- No model or add-on receives authority to decrypt storage or approve actions.
- Owner authorization remains app-owned; the model only proposes content/actions.
- Free Only and paid-provider consent behavior are unchanged.

## 7. Existing MCP integration and Penpot reuse findings

The Build253 source audit found that NOUS already has a generic MCP connector in `NousSkillPackEngine.kt`: Context7 is built in; custom HTTPS MCP/GET/POST connectors exist; connector bearer tokens use Android Keystore/Tink AEAD; read-only mode is restricted to `tools/list`; and mutating calls require an owner-approved pending action with a preview and audit record. The current implementation is a limited one-shot JSON-RPC client, not a complete Streamable HTTP MCP client. It lacks the observed MCP initialize/initialized handshake, protocol-version/session headers, event-stream response handling, schema-driven tool arguments and browser OAuth/PKCE. Do not build a Penpot-specific MCP client. The follow-up is to upgrade the existing generic connector once using the official Kotlin MCP SDK 0.16.0 (Apache-2.0; Kotlin 2.4.21 matches NOUS; Ktor 3.6.1), after a dependency-only Android/OkHttp/Ktor compatibility spike, then add Penpot as a connector profile and reusable Skill Pack. The SDK covers MCP protocol/transport; OAuth/PKCE authorization remains a separate integration.

The community `ar27111994/penpot-mcp` repository is an MIT-licensed agent skill, not a transport/server. It is a candidate reference for READ → PLAN → WRITE → VERIFY, small write batches and structural verification; preserve its license if content is reused. Penpot's hosted remote MCP has four tools; local-only `import_image` is not available remotely. ChatGPT Free does not support custom MCP connections, so this is not a direct in-chat Penpot bridge today.

## 8. Evidence classification

- **Source-confirmed before change:** plaintext memory and conversation persistence; startup memory hydration before owner unlock; owner gate permissive until later startup.
- **Implemented on feature branch:** purpose-separated AEAD storage, validated legacy migration, fail-closed corruption behavior, owner-gated hydration, portable passphrase backup conversion.
- **CI evidence so far:** Build255 patch application passed; the validator exposed a patcher stale-write bug in run #873. The patcher was corrected and run #878 is pending; Gradle tests, CodeQL, lint and APK artifacts have not yet completed.
- **Not yet verified:** physical-device Keystore tests, actual user-data upgrade migration, real backup restore on a second device, and production acceptance.


## Build257 update — 2026-12-05

The source-level follow-through found that NOUS already contains a generic MCP connector in `NousSkillPackEngine.kt`. The correct next step is to upgrade that connector with the official Kotlin MCP SDK, not to maintain a separate Penpot-specific transport.

- Build256 is now treated as a compatibility experiment only. Its dedicated `PenpotMcpClient` is not the intended permanent architecture.
- Build257 adds the official Kotlin SDK Streamable HTTP client to the existing connector and reuses the existing encrypted connector-token store.
- Context7 receives a host-authored resolve-library → query-docs read-only workflow.
- Penpot receives an overview-first read-only profile. The raw `execute_code` tool is never exposed, and all MCP writes remain disabled until exact schema arguments can be bound to owner approval.
- The SDK 0.16.0 client supports protocol versions through 2025-11-25. Penpot's current server has a legacy compatibility path, but the exact hosted endpoint still needs live verification.
- OAuth discovery, PKCE callback and token lifecycle are deferred to a later build; no token should be pasted into chat.
- See `docs/NOUS_MCP_GENERIC_CONNECTOR_RESEARCH_BUILD257_2026-12-05.md`.

