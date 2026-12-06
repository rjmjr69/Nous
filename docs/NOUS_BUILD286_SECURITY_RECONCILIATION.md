# Build286 Security Reconciliation — December 6, 2026

## Why this work was necessary

A GitHub comparison of the Build285 integration branch and PR #7 source-migration branch found genuine history divergence from merge base 6e0ad68f2647e3b845000881bbd83a118b26b7c6:

- Build285 branch: 42 commits ahead of PR #7.
- PR #7 branch: 164 commits ahead of Build285.
- Comparison status: diverged.

This is not a safe direct-merge situation. Build285 contains later GUI/model capability work; PR #7 contains important security and reliability fixes. Neither branch should be discarded or merged wholesale into the other without reconciliation.

## Selective security changes ported to Build286

| Area | Ported correction |
|---|---|
| AgentJobStore | Process-wide lock around read-modify-write transactions |
| AgentTaskCheckpointStore | Preserve the checkpoint being saved while evicting older records to stay within encrypted payload limits |
| AgentTaskExecutor | Bound result verification by remaining step and task-wide deadlines; propagate parent cancellation |
| AgentToolRegistry | Validate read-only destination handling and capability resolution against exact descriptors |
| AgentActionAuthorizationEnvelope | Reject missing/non-string declared target and destination values |
| AgentApprovalGrantManager | Validate request time and clamp grant expiry to the authorization envelope; require minimum usable lifetime |
| NousAgentToolRuntime | Keep committed owner-review jobs visible if WorkManager wake scheduling fails; cancellation cleanup is best-effort |
| McpOAuthSecurity | Compare-and-set pending OAuth request so stale/forged callbacks cannot consume a newer authorization |
| OpenRouterFreeQuotaManager | Add live paid spend, key-limit and effective-budget verification |
| OpenRouterUsageLedger | Persist monthly spend/request totals independently of the capped recent-history list; bounded request-ID deduplication |
| OpenAiCompatibleProvider | Block paid OpenRouter dispatch when pricing/account budget cannot be verified; use explicit route image capability |
| OpenRouterModelCatalog | Treat every catalog pricing component as potentially billable; unknown/malformed new price fields fail closed while retaining Build285 modality/context metadata |
| SocialHubHelper / WebSearchHelper | Remove authenticated WebView cookies from public research; delegate public fetch to DNS-pinned, redirect-validated Research Source Intelligence |
| SecureKeyVault | Restrict backup restore to exporter-owned preference files and non-secret keys; abort on unreadable conversation history; write durable COMMITTED/ROLLED_BACK markers and verify rollback completion |

## Regression tests added or ported

- Agent job-store process-lock and encrypted state tests.
- Checkpoint retention and payload-size tests.
- Task executor result-verification deadline and cancellation tests.
- Tool registry destination/capability tests.
- Authorization-envelope target/destination tests.
- Approval-grant expiry, changed-argument and revoked-owner-session tests.
- OAuth stale callback tests.
- OpenRouter daily quota, paid spend/budget and monthly usage ledger tests.
- OpenRouter model capability and provider routing tests.
- Backup preference allowlist and secret-key rejection tests.
- Restore terminal-marker/recovery tests.
- Public research cookie/SSRF regression tests.
- Build286 owner approval review policy tests.

## Preserved Build285 capabilities

The reconciliation intentionally retains Build285's:
- Signal Loom Compose navigation.
- OpenRouter input/output modalities, context limits and capability metadata.
- Model Manager capability cards.
- Pollinations image and other Build281+ product work.
- Build286 owner approval review card and fail-closed review policy.

## Validation state

GitHub Actions run #1300 failed on two integration contract mismatches: AgentApprovalRequest did not carry the paidUseAuthorized bit from the immutable envelope, and the OpenRouter paid-spend guard was ported before its OpenRouterFreeQuotaManager API. Both were corrected; restore read-error checks were also completed. Run #1313 then reached test compilation and failed because the added route-capability assertions omitted the assertFalse import. The import is fixed. The Penpot hierarchy dispatch now has the explicit unreachable HIERARCHY_TREE branch requested by review. Latest run #1319 is in progress against commit 09f8930469af34a2e73edf9a2ccf07a243f12fe2. Do not call it passed until Full/Lite tests, Lint and APK assembly complete successfully.

Further changes after this run require another latest-head run. Physical device testing and artifact verification remain separate gates.

## Remaining reconciliation risks

1. SecureKeyVault's portable Research Workspace snapshot path must be revalidated together with the new preference-file allowlist and restore journal behavior.
2. OpenRouter paid spend preflight must be tested with mocked live key metadata, including null limit_remaining, no effective budget, depleted budget, unknown model pricing and free variants.
3. Social/public research must be checked for no cookie forwarding and redirect/DNS revalidation.
4. The approval review card remains an optional presentation surface. The current runtime's execution path is read-only and uses a null approval requester; no consequential action is newly executable.
5. Do not merge PR #7 or PR #8 without explicit owner approval. Reconcile source history by tested selective integration, not a blind merge.

## References

- PR #7 source migration: https://github.com/rjmjr69/Nous/pull/7
- Build285 candidate CI: https://github.com/rjmjr69/Nous/actions/runs/47616896054
- Build286 latest CI at record time: https://github.com/rjmjr69/Nous/actions/runs/47626693173
- OpenRouter key limits: https://github.com/OpenRouterTeam/docs/blob/main/api_reference/limits.mdx
- Android WebView security: https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges
- OWASP MASVS: https://mas.owasp.org/MASVS/03-Using_the_MASVS/


## Android OS backup boundary hardening

The Build285 source already declared android:allowBackup=false, but Android Lint still warned that the deprecated attribute does not fully express Android 12+ cloud and device-to-device transfer rules. The previous XML resources included aether_settings.xml and AetherAI files. Although allowBackup=false disabled cloud backup, Android documentation notes that some OEMs may still permit device-to-device transfer.

Build286 now explicitly declares android:dataExtractionRules and android:fullBackupContent. Both modern cloud/device-transfer rules and legacy full-backup rules exclude all app-private domains (root, file, database, shared preferences, external and device-protected variants). NOUS's own encrypted export/import remains the supported backup path.

References:
- https://developer.android.com/identity/data/autobackup
- https://developer.android.com/about/versions/12/behavior-changes-12#backup-restore

Build286 run #1333 confirmed the DataExtractionRules warning is gone. Full and Lite each passed 559 tests with zero failures/errors/skips; Android Lint passed with 181 non-blocking warnings per variant; Full/Lite debug APKs and source/diagnostics artifacts were produced.
