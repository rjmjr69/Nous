# Build291 — Chat-requested owner-approved private note

**Status:** Implemented in draft PR #16; exact-head Full/Lite CI is pending.  
**Version:** 1.10.275 / versionCode 291.  
**Base:** Build289 owner-approved encrypted note foundation.

## Objective

Allow NOUS to propose the first harmless local write from a chat request while retaining a mandatory owner approval boundary. The model can propose a note title/body, but it cannot write, approve, choose a destination, or bypass the owner review card.

## Intent gate

The chat note tool is advertised only when the latest user message explicitly asks NOUS to make/create/save/write down/remember a note. Ordinary queries and negative requests do not receive the note tool schema. The runtime independently rechecks the explicit-intent policy before dispatch.

The intent gate is a conservative advertisement filter, not a security authority. Exact-action owner approval remains mandatory.

## Allowed capability

- One app-authored tool: nous.notes.create.
- Risk: LOCAL_WRITE.
- Fixed destination: NOUS encrypted private notes.
- Title: maximum 120 characters.
- Body: maximum 700 characters; full content must fit the owner-visible approval preview.
- Storage: Build289 OwnerLocalNoteStore, Android Keystore/Tink-backed encryption, ciphertext-only SharedPreferences, read-back verification and fail-closed corrupt-store behavior.
- Result: verified note ID, title and content hash.

All other write-capable tools remain excluded from chat schemas. The schema builder has an explicit allowlist for this exact tool and validates its risk, cost, destination argument and preview fields.

## Execution path

1. MainActivity passes the latest user message into the chat tool schema gate.
2. Only an explicit note request receives the note tool definition.
3. OpenRouter may propose a title/body/destination tool call. The app treats all model arguments as untrusted.
4. executeChatToolCall checks the original user intent, owner session, guest state, bounded flat JSON, exact tool schema and fixed destination.
5. AgentTaskExecutor creates an immutable task and requests owner approval through Build288's in-memory approval inbox.
6. Tasks/Work Center displays the exact title/body preview and fixed destination. No write occurs until explicit owner approval.
7. Owner approval issues a single-use grant. AgentToolRegistry revalidates the exact action and dispatches the fixed local handler.
8. OwnerLocalNoteStore writes encrypted content and verifies read-back. The task executor verifies exact title/body/hash before success.
9. MainActivity refreshes the saved-note list after the chat tool loop completes.

## Denial and retry behavior

- Owner denial, timeout, cancellation, logout, guest activation, session change or invalid action returns no grant and no write.
- A denied/expired note action stops the current tool loop. NOUS does not automatically retry it.
- Maximum one private note creation per user request, even if the model returns multiple note calls.
- Pending approvals and grants remain process-local; process death discards them.
- If the tool is not advertised for the current user request, any model attempt to call it is rejected before dispatch.

## Regression tests

- Positive and negative note-intent matching.
- Chat schema exposes only read-only tools unless explicit note intent is present.
- Only the exact app-authored note tool is added; arbitrary local and external writes remain excluded.
- Approved note result allows a bounded assistant continuation.
- Denial/timeout stops the tool loop without retry.
- Multiple note proposals in one turn execute at most one action.
- Full and Lite variants run the same test suite.

## Out of scope

Chat-triggered email, SMS, calendar, contacts, calls, arbitrary file access, shell/command execution, browser automation, external app actions, paid APIs, background work and general model-directed local writes.

## Acceptance gate

CI success is necessary but not sufficient. Before this capability is merged or enabled for broad use, physical-device acceptance must confirm the chat tool proposal, Tasks navigation, exact approval preview, owner approval, encrypted note persistence and denial/no-retry behavior.
