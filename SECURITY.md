# Security Policy

## Supported development line

Security reports are welcome for the current NOUS development line in this repository.

## Reporting a vulnerability

Please do not publish exploitable details, credentials, tokens, private conversation data, or proof-of-concept attacks in a public issue.

Use GitHub's **Report a vulnerability** option on the repository's Security tab if private vulnerability reporting is enabled. If it is not available, contact the repository owner privately through a verified channel and provide only the minimum information needed to investigate.

Please include:
- A concise description and potential impact.
- Affected app version/build and Android version, if known.
- Reproduction steps that do not expose real user data.
- Any suggested mitigation.

## Secrets and credentials

- Never commit provider API keys, OAuth tokens, signing keystores, passwords, or production credentials.
- Treat any credential accidentally committed to Git history as compromised: revoke/rotate it, then remove it from repository history as appropriate.
- Do not paste secrets into issues, pull requests, workflow logs, or chat.
- Release-signing material must be backed up securely and handled only during planned release preparation.

## AI provider safety

NOUS is intended to default to free-only provider use. A paid provider must not be selected or invoked automatically; explicit user authorization is required. Quota exhaustion or provider failure must not silently cause paid usage.
