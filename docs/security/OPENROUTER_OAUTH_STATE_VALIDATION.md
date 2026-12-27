# OpenRouter OAuth State Validation

**Status:** Current-main implementation and regression tests have been ported to `security/openrouter-oauth-exact-state-mainline-20261227`. Exact-head Android Full/Lite, Docs Hygiene, Agent Continuity, independent review, and mainline integration are pending.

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

This change addresses state comparison only. It does **not** establish that the existing custom URI callback is safe, add a loopback callback listener, authenticate the callback sender, persist OpenRouter's returned account identity, implement key expiry/revocation handling, or establish physical-device acceptance. Those remain separate security and integration tasks under issue #249.

No credentials, OAuth codes, verifiers, state values, or tokens are recorded in this document. Build380 and owner-installed applications are untouched.

## Acceptance

Do not mark this fix complete until:
1. Android Full/Lite, Docs Hygiene and Agent Continuity pass on the final PR head;
2. an independent reviewer confirms the implementation and tests;
3. the merge commit is verified on main and exact-main CI passes.

Physical-device OAuth callback acceptance remains a separate gate for the wider OpenRouter sign-in workstream.
