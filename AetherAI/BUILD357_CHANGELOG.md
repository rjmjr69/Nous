# Build357 — clean-mainline minimal conversation-first GUI

**Branch:** `ui/build357-minimal-gui-clean-mainline`
**Base:** main at `e42fa507a889a438902f1f105ff852694cd16be8`
**Scope:** selective GUI port; no capability, permission, provider-routing or owner-authorization behavior removed.

- Chat and Tasks remain the only primary navigation destinations; specialist destinations remain under More.
- Empty chat is simplified to a quiet NOUS mark, short greeting and existing composer.
- Attachment and phone-tool actions share one compact add menu.
- Provider/model/route diagnostics collapse behind Response details; attribution and Copy Diagnostics remain available.
- Welcome action cards and redundant navigation labels are removed.
- Existing navigation policy and destination completeness are preserved.

Validation: Full/Lite tests, UI tests, lint, R8, APK size and physical ARM64 phone acceptance. Draft until exact-head CI and owner device inspection pass.
