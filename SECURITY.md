# Security Policy

## Supported versions

Security fixes are developed against the current default branch. Older APKs and branches may contain known issues; use only a release whose source commit and APK digest are published together.

## Reporting a vulnerability

Please do not publish exploit details, credentials, personal data, or a working attack against an owner device in a public issue.

Use GitHub's **Report a vulnerability** action on this repository to submit a private GitHub Security Advisory. If private vulnerability reporting is not enabled for this repository, contact the repository owner through their GitHub profile and ask for a private disclosure channel before sending technical details.

Include the affected commit or APK version, Android version/device class, impact, reproducible steps that do not expose real secrets, and any suggested mitigation. Do not include API keys, backup passphrases, PINs, tokens, or private user data.

## Security expectations

- Credential reads must fail closed; corruption or Keystore errors must never be treated as an empty credential store.
- Risky actions require owner authorization scoped to the exact action.
- Update APKs must have a published SHA-256 digest and pass Android signing continuity.
- CI must use least-privilege permissions and must not expose release-signing material to untrusted pull requests.
- Security claims must describe tested controls and residual risks. NOUS is not "hack proof."

## Response

The maintainer will acknowledge reports when practical, assess severity, coordinate a fix, and publish an advisory after a safe release is available.
