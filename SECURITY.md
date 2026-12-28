# Lumi Launcher security

## Current status

The review target is the v0.5.0 source on `main`. The v0.1.2 APK is a historical test-signed prototype. Preview builds are for testing. There is no production-signed v0.5.0 APK published at the time of this review.

**Unresolved AVG alert.** AVG flagged a Lumi Preview installation as suspicious. A separate App Insights screen showed no issues. The screenshots do not identify the exact APK hash or establish a false positive. Keep protections enabled. Stop using a flagged build and follow the scanner's guidance. Do not whitelist Lumi to bypass a warning.

See the [review and limitations](docs/SECURITY-REVIEW.md) and [permission guide](PRIVACY.md).

## Report a security issue

1. Open [Security advisories](https://github.com/MagiNazar/lumi-launcher/security/advisories). If **Report a vulnerability** is available, use that private form.
2. If the private form is unavailable, open a [public issue](https://github.com/MagiNazar/lumi-launcher/issues/new) asking the maintainer for a private channel. Omit sensitive details until that channel is available.
3. Privately include the version, source of the APK, Android version, observed behavior, expected behavior and minimal reproduction steps. For scanner alerts include the scanner version, detection name, alert ID and APK SHA-256 if known.

Never send private keys, passwords, account tokens, conversations or unredacted notifications. Do not post working exploits publicly.

## Before installing a release

Use the [official releases page](https://github.com/MagiNazar/lumi-launcher/releases). Confirm the exact version and package. On a trusted PC with Android SDK Build Tools, use PowerShell and the Android verifier, substituting your downloaded filename.

~~~powershell
Get-FileHash -Algorithm SHA256 ./Lumi.apk
apksigner verify --verbose --print-certs ./Lumi.apk
~~~

Compare the file digest with that release's checksum and the signer certificate SHA-256 with an independently trusted record. Stop if either differs or a scanner flags the file. A signature establishes integrity and signing identity. It cannot establish that the app is harmless.

Preview and production use separate package names. Android updates normally require the same signing identity. Moving from the original test key to a new production key may require uninstalling the previous prototype, which clears local settings. Check the signing plan before removing an installation.

[Release checklist](docs/RELEASE.md) · [Android signing](https://developer.android.com/studio/publish/app-signing) · [APK verification](https://developer.android.com/tools/apksigner)
