# Launcher 1.0 release checklist

Preview 15 is the source baseline. The standalone production build targets Lumi Launcher 1.0.0 (code 19), with output named `Lumi-1.0.0.apk`. Gradle and the default standalone build produce Lumi Preview 0.5.0-preview15 (code 18).

## Unsigned rehearsal

- Track the earlier AVG warning separately. Preserve the detection details and request review of the original sample if available. A new signature cannot resolve an earlier alert.
- Review the [security assessment](SECURITY-REVIEW.md) and the [device checklist](TESTING.md).
- Use a clean checkout on a trusted PC with PowerShell 7, a JDK (17 or 21 recommended, 25 used for preview builds), Android SDK Platform 35 and Build Tools 35.0.0. Set ANDROID_HOME. Use the standalone script for this release. Gradle remains configured for the preview package.
- Run the packaging rehearsal without a key. Its output is unsigned and must stay private.

~~~powershell
./build.ps1 -UnsignedReleaseCheck
~~~

## Signing a private candidate on the maintainer’s PC

Check the rehearsal output and review the source before signing. Stop if the candidate triggers a warning. For a public prerelease, disclose incomplete testing and unresolved findings in the release notes.

First check for an existing production identity and any Play App Signing enrollment. Never replace an existing release key. If this is the first self-managed production key, run `./Initialize-LumiSigning.ps1` once. Keep the PKCS12 file outside the repository, back it up securely, and store its password separately. Record the public SHA-256 certificate fingerprint from keytool independently of the APK.

The old v0.1.2 APK used a local test certificate. A production APK signed with a different key will generally require removing that prototype first, which clears its settings. Explain this before distributing an update. Lumi Preview has a separate package.

~~~powershell
$expected = Read-Host 'Public SHA-256 certificate fingerprint from your signing record'
./build.ps1 -Release -ExpectedSignerSha256 $expected
~~~

Enter the signing password only at the local signing tool prompt. The build calls the verifier automatically. Record the exact resulting path, SHA-256 and certificate fingerprint. To repeat the check on that same signed file, run

~~~powershell
$file = Read-Host 'Full path to Lumi-1.0.0.apk'
./Verify-Lumi.ps1 -Apk $file -ExpectedSignerSha256 $expected
~~~

## Record scan results

- Keep the historical AVG case separate from the release candidate. Record the original detection ID, build and hash where known. [Request AVG review](../SECURITY.md#report-a-scanner-alert) and record its response. Leave missing details marked unknown.
- Calculate SHA-256 on the final signed APK. Search [VirusTotal](https://www.virustotal.com/gui/home/search) by that hash first. If there is no report, submit only an APK cleared for public distribution. [Submissions may be shared](https://docs.virustotal.com/docs/how-it-works).
- In the GitHub release notes, include the version, filename, SHA-256, public signer fingerprint, UTC analysis date, detection count with total engines, any outstanding findings and the full report link. Note failed or unsupported scans separately. Never treat the count as a safety guarantee.
- If the APK changes, including re-signing, repeat verification and scanning for the new hash. Keep signing keys and private material local.

## Before publishing a stable release

Review the phone alert alongside the scan report and any AVG response. Record the evidence, remaining uncertainty and release decision. A vendor reply has no fixed deadline. Continue preparation in parallel. Keep protection enabled and stop testing on a device that flags the file.

1. Confirm `io.github.maginazar.lumi`, version `1.0.0`, code 19, label **Lumi Launcher**, the intended signer and the expected permissions. Inspect any unexpected changes. The verifier checks the standalone package layout and assets. The behavior tests run against the checked-out Java code.
2. Scan and test the exact signed file on Android. Stop if a security product flags it. Check installation, overlay permission revocation, notification controls, gestures, idle behavior and ChatGPT launching.
3. Prepare the release from the reviewed commit. Attach only the verified signed APK, its checksum and the intended public license or assets. Include the public signer fingerprint, upgrade notes, [changelog](../CHANGELOG.md), [privacy](../PRIVACY.md) and [security](../SECURITY.md) links.
4. Verify a fresh download against the recorded hash and signing certificate. Never upload keystores, local debug material, passwords or unsigned packages.
