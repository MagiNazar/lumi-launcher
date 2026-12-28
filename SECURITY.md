# Lumi Launcher security

## Current status

AVG for Android displayed an initial suspicious app alert during testing. Upon expanding the alert, AVG’s own App Insights reported “No issues found” and “You’re unlikely to be at risk.” This behavior was consistently observed across every tested build, including RC1.

The signed RC1 APK also received zero detections from 66 [VirusTotal](https://www.virustotal.com/gui/file/01ba36e913d144aeb88782e3f4f9aa9c2c1269d1797a69c2e97bf86da193c1bb) engines, including AVG, Avast and Avast Mobile. A suspected false positive has been submitted to AVG for clarification.

The scan ran on 28 December 2026 at 14:14:50 UTC. Seven additional engines could not process the file type. The review is pending.

APK SHA-256 — `01ba36e913d144aeb88782e3f4f9aa9c2c1269d1797a69c2e97bf86da193c1bb`

The v0.1.2 APK is a deprecated historical prototype signed with a test key.

You can help by reviewing the [permissions](PRIVACY.md), [RC1 security review](docs/SECURITY-REVIEW.md) or source without installing an APK.

## Report a scanner alert

1. Keep protection enabled and pause testing the flagged build. Follow the scanner’s guidance. You can report the warning without running Lumi again.
2. Save the detection name and ID, scanner version, Android version, APK source and Lumi version. If you still have the original APK, record its SHA-256 as shown below. Redact personal information from screenshots.
3. If you suspect an incorrect detection, [ask AVG to review a possible false positive](https://support.avg.com/SupportArticleView?l=en&urlname=avg-submit-file-url). Use the exact file that triggered the warning if you have permission to share it. A different build cannot identify what happened to the original.
4. Share the details privately with the maintainer using the steps below. Include any vendor reply. If you no longer have the APK, the alert ID and date still help.

## Reading scan results

For each release, look for the APK SHA-256, signing certificate fingerprint, scan date and link to the full report. Match the APK hash before comparing findings. Scanner results can change over time. Even zero detections cannot guarantee safety. [VirusTotal shares reports and may share submitted files](https://docs.virustotal.com/docs/how-it-works). Keep private builds and signing material out of public submissions.

## Report a security issue

1. Open [Security advisories](https://github.com/MagiNazar/tishari-launcher/security/advisories). If **Report a vulnerability** is available, use that private form.
2. If the private form is unavailable, open a [public issue](https://github.com/MagiNazar/tishari-launcher/issues/new) asking the maintainer for a private channel. Omit sensitive details until that channel is available.
3. Privately include the version, source of the APK, Android version, observed behavior, expected behavior and minimal reproduction steps. For scanner alerts include the scanner version, detection name, alert ID and APK SHA-256 if known.

Never send private keys, passwords, account tokens, conversations or unredacted notifications. Do not post working exploits publicly.

## Before installing a release

Use the [official releases page](https://github.com/MagiNazar/tishari-launcher/releases). Confirm the exact version and package. On a trusted PC with Android SDK Build Tools, use PowerShell and the Android verifier, substituting your downloaded filename.

~~~powershell
Get-FileHash -Algorithm SHA256 ./Lumi.apk
apksigner verify --verbose --print-certs ./Lumi.apk
~~~

Compare the file digest with that release's checksum and the signer certificate SHA-256 with an independently trusted record. Stop if either differs or a scanner flags the file. A signature establishes integrity and signing identity. It cannot establish that the app is harmless.

Preview and production use separate package names. Android updates normally require the same signing identity. Moving from the original test key to a new production key may require uninstalling the previous prototype, which clears local settings. Check the signing plan before removing an installation.

[Release checklist](docs/RELEASE.md) · [Android signing](https://developer.android.com/studio/publish/app-signing) · [APK verification](https://developer.android.com/tools/apksigner)
