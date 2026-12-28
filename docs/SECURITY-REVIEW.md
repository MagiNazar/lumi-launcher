# Lumi v0.5.0 pre-release review

**Status on December 27, 2026** — Preview 11 passed the checks below. The AVG alert is unresolved. The production APK still needs signing and verification.

## Evidence

The [reviewed source](https://github.com/MagiNazar/lumi-launcher/tree/0e32db31aa195dafd9ad036ecb759ea48748f6d2) corresponds to the local Preview 11 build examined here. The screenshots alone cannot identify which build AVG flagged.

| Item | Observed value |
| --- | --- |
| Package | `io.github.maginazar.lumi.preview` |
| Version | `0.5.0-preview11` (14) |
| Preview APK SHA-256 | `2516fd5edae811fb277d3b40f14b77195c7ca7c63abbf84b27d4cd129d110f1c` |
| Preview signer certificate SHA-256 | `62a15472ae569a8aafaebead4294dda05c243733f3f602f3ee3a206cfc762e30` |
| Android | Minimum API 26, target API 35 |

The fingerprint above identifies a **test** certificate. Never use it as the expected production identity.

## Findings

- Android Build Tools verified v2 and v3 signatures with one signer and passed the four-byte alignment check. A clean ECJ, AAPT2 and D8 rebuild matched all nine non-signature ZIP entries byte for byte, including the executable DEX, compiled manifest, resources and five assets. This comparison excludes signing data and archive metadata.
- DEX inspection showed classes from the five Lumi source families and their generated helpers. The APK contained one DEX and no native libraries. The source review found no dynamic code downloads, shell invocation, analytics SDK or direct network client.
- The packaged manifest exposed the launcher activity and kept the overlay service private. Notification actions use immutable pending intents. The launcher builds fixed destinations without forwarding incoming intent data. The app declares three [overlay and service permissions](../PRIVACY.md), disables backup and disallows cleartext traffic.
- The overlay remains interactive while faded. Dismissing the menu by tapping outside can also activate the underlying app. Hide Lumi on sensitive screens. The review found no storage of outside touches or screen contents.
- Preview 11 and the v0.1.2 prototype have different test certificates. The release script previously retained preview version text. Release preparation now sets the production package, version and label, reads the displayed label and version from the installed app, and checks the signed file against a separately supplied public fingerprint.

## Test boundaries

The PowerShell 7 rehearsal used Linux, JDK 21 and Android SDK 35. The unsigned production build passed package, permission, component, asset, alignment and behavior checks. The verifier also passed the signed preview and rejected an incorrect fingerprint, a known test signer in production mode and an unsigned file in signed mode. The [release checklist](RELEASE.md) covers the pending Windows signing run and device checks.

This was a source and artifact review, not an independent malware assessment. No production signing key, final signed production APK, scanner verdict or Android runtime trace was available. Repeat the checks after signing. A matching rebuild does not rule out issues in the reviewed code itself.
