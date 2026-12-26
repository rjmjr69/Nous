# OpenRouter OAuth State Validation

**Status:** Implemented on branch `security/openrouter-oauth-exact-state-20261226`; pending exact-head CI and independent review.  
**Source checkpoint:** `b1a036244cadbfd9f186e63c4476075d6d8ce308` (main, 2026-12-26).

## Security invariant

The OAuth `state` value is an opaque, single-flow correlation value. The returned value must match the pending session value exactly. NOUS must not trim, normalize, case-fold, decode, or otherwise transform either value before comparison.

`ProviderAccountLinker.validateOAuthState` rejects a missing session, a blank expected state, a null or blank returned state, and any byte-level mismatch. It compares the original UTF-8 encodings with `MessageDigest.isEqual`.

## Regression coverage

`ProviderAccountLinkerTest.oauthStateValidationRequiresExactOpaqueStateMatch` covers:
- exact matching state;
- ordinary mismatch;
- leading and trailing whitespace mutations;
- case mutation;
- shorter and longer values;
- missing returned value or session;
- empty and whitespace-only expected state.

## Scope and limitations

This change addresses state comparison only. It does **not** establish that the existing custom URI callback is safe, add a loopback callback listener, persist OpenRouter's returned account identity, implement key expiry/revocation handling, or establish physical-device acceptance. Those remain separate security and integration tasks under issue #249.

No credentials, OAuth codes, verifiers, state values, or tokens are recorded in this document. Build380 and owner-installed applications are untouched.

## Acceptance

Do not mark this fix complete until:
1. Android Full/Lite exact-head CI passes for the final PR head;
2. an independent reviewer confirms the implementation and tests;
3. the merge commit is verified on main and exact-main CI passes.

Physical-device OAuth callback acceptance remains a separate gate for the wider OpenRouter sign-in workstream.
