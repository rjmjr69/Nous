# Pollinations credential durability — 2026-12-23

## Problem
The Pollinations device-authorization flow validated the issued key's Quest-only policy and then updated only the in-memory providerKeys state. It did not persist the credential through SecureKeyVault or read it back before showing a connected success state. The connection could therefore appear successful and disappear after restart.

## Change
- Load the latest encrypted provider-key map first; this fails closed if the existing vault cannot be read and avoids overwriting credentials saved by another provider flow while Pollinations authorization was pending.
- Merge the issued Pollinations key into that latest map and save through SecureKeyVault.saveProviderKeys.
- Reload it through SecureKeyVault.loadProviderKeys.
- Require SecureKeyVault.providerKeyMapsMatch to confirm the issued Pollinations key is present and unchanged before updating UI state or reporting success.
- A save/read-back failure remains a visible connection failure; it does not silently claim durable connection.

## Regression coverage
Added SecureKeyVaultProviderKeyMapsMatchTest for exact credential read-back, missing/mismatched values, and preservation of unrelated provider credentials.

## Validation
- Branch: fix/pollinations-vault-readback-20261224.
- Parent: PR #210 exact head b981df741be7a544c9dcabe3ad1aa1430961b79e.
- Exact-head Full/Lite, process-death, Docs and Agent Continuity checks are pending.
- This PR changes only the Pollinations connection block in MainActivity and a focused SecureKeyVault read-back test. It does not overlap the FreeAI attempt-generation block in PR #316.

## Safety
The Pollinations credential remains encrypted in the existing Android Keystore-backed vault. No credential values are logged. Quest-only / Free Only eligibility checks remain mandatory before persistence; no paid balance is enabled and no paid fallback is added.
